"""Split an already-obfuscated Fabric release into a login bootstrap and cloud runtime.

Imported by obfuscate-southside.py; not a diagnostic or test launcher.
"""
import copy
import hashlib
import secrets
import stat
import json
import re
import struct
import zipfile
from pathlib import Path


# A ZIP directory entry may carry data. Java 25 ZipFile resolves a class lookup
# without the final slash; Fabric's Knot URL loader uses that same lookup.
# This is an archive-level obstacle, not encryption or a custom ClassLoader.
SEALED_MAGIC = b'SSCR\x00\x01\r\n'


def class_directory(entry):
    result = copy.copy(entry) if isinstance(entry, zipfile.ZipInfo) else zipfile.ZipInfo(entry)
    result.filename += '/'
    result.create_system = 3
    result.external_attr = ((stat.S_IFDIR | 0o755) << 16) | 0x10
    result.compress_type = zipfile.ZIP_DEFLATED
    return result


def seal_runtime(payload, work):
    # Build-only dependency. The game and server use the standard Java crypto API.
    from cryptography.hazmat.primitives.ciphers.aead import AESGCM
    key = secrets.token_bytes(32)
    nonce = secrets.token_bytes(12)
    clear = payload.read_bytes()
    encrypted = SEALED_MAGIC + nonce + AESGCM(key).encrypt(nonce, clear, SEALED_MAGIC)
    if AESGCM(key).decrypt(nonce, encrypted[20:], SEALED_MAGIC) != clear:
        raise RuntimeError('Cloud encryption round-trip failed')
    sealed = work / 'cloud-runtime.bin'
    sealed.write_bytes(encrypted)
    return sealed, key, hashlib.sha256(clear).hexdigest(), len(clear)


def references(parsed):
    result = {parsed.utf[index] for index in parsed.classes.values()}
    for value in parsed.utf.values():
        result.update(re.findall(r'L([^;<]+)', value))
    return result


def hierarchy(parsed):
    result = {parsed.super_name} if parsed.super_name else set()
    pos = parsed.cp_end + 6
    count = struct.unpack_from('>H', parsed.data, pos)[0]
    for i in range(count):
        index = struct.unpack_from('>H', parsed.data, pos + 2 + 2 * i)[0]
        result.add(parsed.utf[parsed.classes[index]])
    for group in parsed.member_signatures():
        for _, _, descriptor in group:
            result.update(re.findall(r'L([^;]+);', descriptor))
    return result


def split_release(full_jar, source_classes, mapping, reference_repairs, parser, output_dir, work, artifact_name):
    # The early login closure must be complete even after encrypted reflective
    # calls remove their target from the transformed class's constant pool.
    early = {name for name in source_classes if name.startswith('dev/southside/cloud/')}
    early.add('dev/southside/bootstrap/NativeWebsocketClient')
    pending = list(early)
    while pending:
        parsed = source_classes[pending.pop()]
        for dependency in references(parsed) & source_classes.keys():
            if dependency not in early:
                early.add(dependency)
                pending.append(dependency)
    forbidden = [name for name in early if name.startswith(('dev/southside/module/', 'dev/southside/render/'))
                 or name == 'dev/southside/Southside']
    if forbidden:
        raise RuntimeError('Login bootstrap still depends on game implementation: ' + str(forbidden[:8]))
    local = set(early)
    local.update(name for name in source_classes if name.startswith('dev/southside/mixin/'))
    pending = list(local - early)
    while pending:
        parsed = source_classes[pending.pop()]
        for dependency in hierarchy(parsed) & source_classes.keys():
            if dependency not in local:
                local.add(dependency)
                pending.append(dependency)
    mapped_local = {mapping[name] for name in local}
    with zipfile.ZipFile(full_jar) as archive:
        transformed = {entry.filename[:-6]: parser(archive.read(entry)) for entry in archive.infolist()
                       if entry.filename.endswith('.class')}
        # Manufactured resolver/key classes referenced by the early closure
        # must also exist before the authenticated runtime is installed.
        pending = [mapping[name] for name in early]
        visited = set(pending)
        while pending:
            owner = pending.pop()
            for dependency in references(transformed[owner]) & transformed.keys():
                if dependency not in visited:
                    mapped_local.add(dependency)
                    visited.add(dependency)
                    pending.append(dependency)
        remote = set(transformed) - mapped_local
        original_remote = {name for name in source_classes if mapping[name] in remote}
        original_reflective = {name for name in source_classes if mapping[name] in reference_repairs}
        application = {name for name in source_classes if name.startswith(('dev/southside/', 'wtf/southside/'))}
        coverage = {}
        for label, population in [('allTopLevelClasses', set(source_classes)), ('southsideClasses', application)]:
            reflected = len(population & original_reflective)
            relocated = len(population & original_remote)
            coverage[label] = {'total': len(population), 'reflectionClasses': reflected,
                               'reflectionRatio': reflected / len(population),
                               'cloudClasses': relocated, 'cloudRatio': relocated / len(population)}
            if reflected * 2 < len(population):
                raise RuntimeError('Actual reflection coverage is below 50%: ' + label)
            if relocated * 2 < len(population):
                raise RuntimeError('Actual cloud class coverage is below 50%: ' + label)
        payload = work / 'cloud-runtime.jar'
        with zipfile.ZipFile(payload, 'w', zipfile.ZIP_DEFLATED) as target:
            for name in sorted(remote):
                target.writestr(class_directory(name + '.class'), archive.read(name + '.class'))
        sealed, key, payload_hash, payload_size = seal_runtime(payload, work)
        size = sealed.stat().st_size
        if size > 64 * 1024 * 1024:
            raise RuntimeError('Cloud runtime exceeds the server download limit')
        build = hashlib.sha256(sealed.read_bytes()).hexdigest()
        descriptor = f'format=sealed-v1\nbuild={build}\nbytes={size}\nclasses={len(remote)}\n'
        bootstrap = work / artifact_name
        with zipfile.ZipFile(bootstrap, 'w', zipfile.ZIP_DEFLATED) as target:
            for entry in archive.infolist():
                if entry.filename.endswith('.class') and entry.filename[:-6] in remote:
                    continue
                if entry.filename == 'southside-cloud.properties':
                    raise RuntimeError('Input is already a cloud bootstrap')
                target.writestr(class_directory(entry) if entry.filename.endswith('.class') else entry, archive.read(entry))
            target.writestr('southside-cloud.properties', descriptor)
    with zipfile.ZipFile(bootstrap) as local_zip, zipfile.ZipFile(payload) as remote_zip, zipfile.ZipFile(full_jar) as full_zip:
        if local_zip.testzip() or remote_zip.testzip():
            raise RuntimeError('Split archive integrity failure')
        local_names = {name[:-1] for name in local_zip.namelist() if name.endswith('.class/')}
        remote_names = {name[:-1] for name in remote_zip.namelist()}
        for archive in (local_zip, remote_zip):
            if any(entry.filename.endswith('.class') for entry in archive.infolist()):
                raise RuntimeError('An unmasked top-level class remains')
            for entry in archive.infolist():
                if entry.filename.endswith('.class/') and (not entry.is_dir() or entry.file_size < 8):
                    raise RuntimeError('Invalid class directory entry')
        if local_names & remote_names or local_names | remote_names != {name + '.class' for name in transformed}:
            raise RuntimeError('Class partition is incomplete or overlapping')
        mod = json.loads(local_zip.read('fabric.mod.json'))
        for value in mod['entrypoints']['preLaunch']:
            if value.replace('.', '/') + '.class' not in local_names:
                raise RuntimeError('Prelaunch entrypoint was moved out of bootstrap')
        for config in mod['mixins']:
            config = config if isinstance(config, str) else config['config']
            mixins = json.loads(local_zip.read(config))
            for group in ('mixins', 'client', 'server'):
                for name in mixins.get(group, []):
                    if (mixins['package'] + '.' + name).replace('.', '/') + '.class' not in local_names:
                        raise RuntimeError('Mixin was moved out of bootstrap')
        for name in local_names:
            if local_zip.read(name + '/') != full_zip.read(name):
                raise RuntimeError('Bootstrap split changed transformed class bytes')
        for entry in local_zip.infolist():
            if key in local_zip.read(entry):
                raise RuntimeError('Server-only runtime key leaked into the bootstrap')
        for name in remote_names:
            if remote_zip.read(name + '/') != full_zip.read(name):
                raise RuntimeError('Cloud split changed transformed class bytes')
    report = {'build': build, 'runtimeSha256': build, 'runtimeBytes': size,
              'format': 'sealed-v1', 'encryption': 'AES-256-GCM',
              'payloadSha256': payload_hash, 'payloadBytes': payload_size,
              'classDirectories': {'bootstrap': len(mapped_local), 'runtime': len(remote)},
              'runtimeClasses': len(remote), 'bootstrapClasses': len(mapped_local),
              'coverage': coverage, 'earlyClasses': sorted(early), 'bootstrapOriginalClasses': sorted(local),
              'cloudOriginalClasses': sorted(original_remote),
              'verification': 'Disjoint class partition, byte identity, class directory layout, AES-GCM round-trip, framework entries and >=50% coverage checked.',
              'runtimeVerification': 'No complete authenticated game run has been performed.'}
    runtime_dir = output_dir / 'cloud-runtime'
    runtime_dir.mkdir(parents=True, exist_ok=True)
    destination = runtime_dir / (build + '.bin')
    if destination.exists() and hashlib.sha256(destination.read_bytes()).hexdigest() != build:
        raise RuntimeError('Existing immutable runtime has different content')
    destination.write_bytes(sealed.read_bytes())
    key_file = runtime_dir / (build + '.key')
    if key_file.exists() and key_file.read_bytes() != key:
        raise RuntimeError('Existing immutable runtime key differs')
    key_file.write_bytes(key)
    report['runtime'] = str(destination)
    report['serverKeyFile'] = str(key_file)
    (runtime_dir / (build + '.json')).write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    return bootstrap, report
