"""Build the release obfuscation artifact; leave the source project and input JAR intact.

Python 3.10+, Java 25 and the local Gradle dependency cache are required.
The default max profile adds keyed method parameters and Object[] parameter hiding.
"""
from __future__ import annotations
import argparse
import collections
import contextlib
import datetime
import hashlib
import json
import os
from pathlib import Path
import re
import struct
import subprocess
import sys
import uuid
import secrets
import shutil
import zipfile

U2 = lambda n: struct.pack('>H', n)
U4 = lambda n: struct.pack('>I', n)
SERIALIZED = 'Lcom/google/gson/annotations/SerializedName;'

class ClassFile:
    def __init__(self, data):
        self.data = data
        self.count = struct.unpack_from('>H', data, 8)[0]
        self.utf = {}
        self.classes = {}
        self.pool = {}
        pos, index = 10, 1
        while index < self.count:
            entry_start, entry_index = pos, index
            tag = data[pos]
            pos += 1
            if tag == 1:
                length = struct.unpack_from('>H', data, pos)[0]
                pos += 2
                self.utf[index] = data[pos:pos + length].decode('utf-8', errors='replace')
                pos += length
            elif tag in (7, 8, 16, 19, 20):
                if tag == 7:
                    self.classes[index] = struct.unpack_from('>H', data, pos)[0]
                pos += 2
            elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                pos += 4
            elif tag in (5, 6):
                pos += 8
                index += 1
            elif tag == 15:
                pos += 3
            else:
                raise ValueError(f'Unknown constant-pool tag {tag}')
            self.pool[entry_index] = (tag, data[entry_start + 1:pos])
            index += 1
        self.cp_end = pos
        self.access, this_class, super_class = struct.unpack_from('>HHH', data, pos)
        self.name = self.utf[self.classes[this_class]]
        self.super_name = self.utf[self.classes[super_class]] if super_class else None
        self.additions = bytearray()

    def add_utf(self, value):
        for index, existing in self.utf.items():
            if existing == value:
                return index
        raw = value.encode('utf-8')
        index = self.count
        self.count += 1
        self.utf[index] = value
        self.additions += b'\x01' + U2(len(raw)) + raw
        return index

    def attrs(self, pos):
        count = struct.unpack_from('>H', self.data, pos)[0]
        pos += 2
        attributes = []
        for _ in range(count):
            index, length = struct.unpack_from('>HI', self.data, pos)
            pos += 6
            attributes.append((index, self.data[pos:pos + length]))
            pos += length
        return attributes, pos

    def members(self, pos):
        count = struct.unpack_from('>H', self.data, pos)[0]
        pos += 2
        members = []
        for _ in range(count):
            flags, name, descriptor = struct.unpack_from('>HHH', self.data, pos)
            attributes, pos = self.attrs(pos + 6)
            members.append((flags, name, descriptor, attributes))
        return members, pos

    def member_signatures(self):
        pos = self.cp_end + 6
        interface_count = struct.unpack_from('>H', self.data, pos)[0]
        fields, pos = self.members(pos + 2 + interface_count * 2)
        methods, pos = self.members(pos)
        return [[(flags, self.utf[name], self.utf[desc])
                 for flags, name, desc, _ in entries] for entries in (fields, methods)]

    @staticmethod
    def pack_attrs(attributes):
        return U2(len(attributes)) + b''.join(U2(i) + U4(len(b)) + b for i, b in attributes)

    def prepare(self):
        pos = self.cp_end + 6
        interface_count = struct.unpack_from('>H', self.data, pos)[0]
        fields_start = pos + 2 + interface_count * 2
        fields, fields_end = self.members(fields_start)
        methods, methods_end = self.members(fields_end)
        class_attrs, class_end = self.attrs(methods_end)
        assert class_end == len(self.data)
        serial_index = self.add_utf(SERIALIZED)
        value_index = self.add_utf('value')
        visible_index = self.add_utf('RuntimeVisibleAnnotations')
        serialized_marker = U2(serial_index)
        out_fields, added = [], 0
        for flags, name, descriptor, attributes in fields:
            if not self.name.startswith('dev/southside/mixin/') and not flags & (0x0008 | 0x0080 | 0x1000):
                existing = next((b for i, b in attributes if self.utf[i] == 'RuntimeVisibleAnnotations'), None)
                # Existing SerializedName metadata takes precedence, including alternate names.
                if existing is None or serialized_marker not in existing:
                    annotation = U2(serial_index) + U2(1) + U2(value_index) + b's' + U2(name)
                    if existing is None:
                        attributes = attributes + [(visible_index, U2(1) + annotation)]
                    else:
                        replacement = U2(struct.unpack_from('>H', existing)[0] + 1) + existing[2:] + annotation
                        attributes = [(i, replacement if self.utf[i] == 'RuntimeVisibleAnnotations' else b) for i, b in attributes]
                    added += 1
            out_fields.append(U2(flags) + U2(name) + U2(descriptor) + self.pack_attrs(attributes))
        class_attrs = [(i, b) for i, b in class_attrs if self.utf[i] not in {'SourceFile', 'SourceDebugExtension'}]
        body = (self.data[self.cp_end:fields_start] + U2(len(fields)) + b''.join(out_fields)
                + self.data[fields_end:methods_end] + self.pack_attrs(class_attrs))
        return self.data[:8] + U2(self.count) + self.data[10:self.cp_end] + self.additions + body, added



def bytecode_instructions(code):
    """Walk instruction boundaries while preserving offsets and stack-map frames."""
    two = {16, 18, *range(21, 26), *range(54, 59), 169, 188}
    three = {17, 19, 20, 132, *range(153, 169), *range(178, 185), 187, 189, 192, 193, 198, 199}
    pos = 0
    while pos < len(code):
        opcode = code[pos]
        if opcode > 201:
            raise ValueError('Invalid JVM opcode in release class')
        if opcode in (170, 171):
            base = (pos + 4) & ~3
            if opcode == 170:
                low, high = struct.unpack_from('>ii', code, base + 4)
                size = base + 12 + (high - low + 1) * 4 - pos
            else:
                pairs = struct.unpack_from('>i', code, base + 4)[0]
                size = base + 8 + pairs * 8 - pos
        elif opcode == 196:
            size = 6 if code[pos + 1] == 132 else 4
        else:
            size = 2 if opcode in two else 3 if opcode in three else 5 if opcode in (185, 186, 200, 201) else 4 if opcode == 197 else 1
        if size <= 0 or pos + size > len(code):
            raise ValueError('Invalid JVM instruction length')
        yield pos, opcode
        pos += size


def repair_reference_class_loading(data, generated_resolvers):
    """Keep ZKM reference resolution from initializing descriptor/declaring types.

    ZKM's generated Class resolvers call Class.forName(String). Resolving
    a field type this way can run an interface initializer while its singleton
    owner is still under construction. Use the original caller's class loader
    and initialize=false, preserving all reference obfuscation and application
    Class.forName calls. Candidates must be marked Manufactured in the ZKM map,
    including max-profile resolvers with extra key parameters. Replacement
    instructions have exactly the same size.
    """
    parsed = ClassFile(data)
    pool = parsed.pool
    def method_ref(index):
        tag, payload = pool[index]
        if tag not in (10, 11):
            return None
        owner, nat = struct.unpack('>HH', payload)
        name, desc = struct.unpack('>HH', pool[nat][1])
        return parsed.utf[parsed.classes[owner]], parsed.utf[name], parsed.utf[desc]

    class_for_name = {i for i, (tag, _) in pool.items() if tag == 10 and method_ref(i) ==
                      ('java/lang/Class', 'forName', '(Ljava/lang/String;)Ljava/lang/Class;')}
    if not class_for_name:
        return data, 0
    start = parsed.cp_end + 8 + struct.unpack_from('>H', data, parsed.cp_end + 6)[0] * 2
    fields, fields_end = parsed.members(start)
    methods, methods_end = parsed.members(fields_end)
    sites = []
    for method_index, (flags, name, desc, attrs) in enumerate(methods):
        if flags & 0x000a != 0x000a:
            continue
        if (parsed.utf[name], parsed.utf[desc]) not in generated_resolvers:
            continue
        for attr_index, (kind, body) in enumerate(attrs):
            if parsed.utf[kind] != 'Code':
                continue
            length = struct.unpack_from('>I', body, 4)[0]
            code = body[8:8 + length]
            for offset, opcode in bytecode_instructions(code):
                if opcode == 184 and struct.unpack_from('>H', code, offset + 1)[0] in class_for_name:
                    sites.append((method_index, attr_index, 8 + offset + 1))
    if not sites:
        return data, 0

    def constant(tag, payload):
        for index, entry in pool.items():
            if entry == (tag, payload):
                return index
        index = parsed.count
        parsed.count += 1
        parsed.additions.extend(bytes([tag]) + payload)
        pool[index] = (tag, payload)
        return index
    def reference(owner, name, desc, tag=10):
        owner_class = constant(7, U2(parsed.add_utf(owner)))
        nat = constant(12, U2(parsed.add_utf(name)) + U2(parsed.add_utf(desc)))
        return constant(tag, U2(owner_class) + U2(nat))

    helper_name = ''.join(secrets.choice('Il') for _ in range(24))
    while any(parsed.utf[name] == helper_name for _, name, _, _ in methods):
        helper_name = ''.join(secrets.choice('Il') for _ in range(24))
    desc = '(Ljava/lang/String;)Ljava/lang/Class;'
    helper = reference(parsed.name, helper_name, desc, 11 if parsed.access & 0x0200 else 10)
    loader = reference('java/lang/Class', 'getClassLoader', '()Ljava/lang/ClassLoader;')
    resolve = reference('java/lang/Class', 'forName', '(Ljava/lang/String;ZLjava/lang/ClassLoader;)Ljava/lang/Class;')
    this_class = struct.unpack_from('>H', data, parsed.cp_end + 2)[0]
    code = b'\x2a\x03\x13' + U2(this_class) + b'\xb6' + U2(loader) + b'\xb8' + U2(resolve) + b'\xb0'
    code_body = U2(3) + U2(1) + U4(len(code)) + code + U2(0) + U2(0)
    methods.append((0x100a, parsed.add_utf(helper_name), parsed.add_utf(desc), [(parsed.add_utf('Code'), code_body)]))
    for method_index, attr_index, offset in sites:
        kind, body = methods[method_index][3][attr_index]
        body = bytearray(body)
        body[offset:offset + 2] = U2(helper)
        methods[method_index][3][attr_index] = kind, bytes(body)
    packed_methods = U2(len(methods)) + b''.join(U2(flags) + U2(name) + U2(desc) + parsed.pack_attrs(attrs)
                                               for flags, name, desc, attrs in methods)
    result = (data[:8] + U2(parsed.count) + data[10:parsed.cp_end] + parsed.additions +
              data[parsed.cp_end:fields_end] + packed_methods + data[methods_end:])
    # Validate the rebuilt member table before publishing the release.
    ClassFile(result).member_signatures()
    return result, len(sites)


def zpath(path):
    return str(Path(path).resolve()).replace('\\', '/')


def read_mapping(path):
    mapping = {}
    for line in path.read_text(encoding='utf-8-sig').splitlines():
        if not line.startswith('Class: '):
            continue
        if '\t=>\t' in line:
            left, new = line.split('\t=>\t', 1)
            old = left.split()[-1]
            mapping[old.replace('.', '/')] = new.split()[0].replace('.', '/')
        elif 'NameNotChanged' in line:
            old = line.split('\t')[0].split()[-1]
            mapping[old.replace('.', '/')] = old.replace('.', '/')
    return mapping


def read_parameter_metadata(path, mapping):
    """Read actual parameter transformations and identify ZKM-only Class resolvers."""
    primitives = {'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S', 'int': 'I',
                  'long': 'J', 'float': 'F', 'double': 'D', 'void': 'V'}
    def parameter_descriptor(parameters):
        result = ''
        for value in parameters.split(',') if parameters else []:
            value = value.strip()
            depth = 0
            while value.endswith('[]'):
                value, depth = value[:-2], depth + 1
            name = value.replace('.', '/')
            result += '[' * depth + primitives.get(value, 'L' + mapping.get(name, name) + ';')
        return '(' + result + ')'

    resolvers = collections.defaultdict(set)
    changes, hidden, checked = 0, 0, []
    owner, in_methods = None, False
    for line in path.read_text(encoding='utf-8-sig').splitlines():
        if line.startswith('Class: '):
            old = line.split('\t')[0].split()[-1].replace('.', '/')
            owner, in_methods = mapping.get(old), False
        elif line.startswith('\tMethodsOf: '):
            in_methods = True
        elif line.startswith('\tFieldsOf: '):
            in_methods = False
        elif owner and in_methods and line.startswith('\t\t'):
            signatures = re.findall(r'([^\s(]+)\(([^)]*)\)', line)
            if not signatures:
                continue
            final_name, final_args = signatures[-1]
            final_descriptor = parameter_descriptor(final_args)
            if 'Manufactured:' in line:
                if re.match(r'\s*private static java\.lang\.Class ', line):
                    resolvers[owner].add((final_name, final_descriptor + 'Ljava/lang/Class;'))
                continue
            original_descriptor = parameter_descriptor(signatures[0][1])
            keyed = len(signatures) > 1 and parameter_descriptor(signatures[1][1]) != original_descriptor
            packed = len(signatures) > 2 and final_args == 'java.lang.Object[]'
            changes += keyed
            hidden += packed
            if keyed or packed:
                checked.append((owner, final_name, final_descriptor))
    stats = {'methodsWithChangedParameters': changes, 'methodsWithObjectArrayParameters': hidden,
             'generatedReferenceResolvers': sum(map(len, resolvers.values()))}
    return stats, dict(resolvers), checked


def rewrite_json(value, mapping):
    def rename(text):
        if text in mapping:
            return mapping[text]
        dotted = text.replace('.', '/')
        if dotted in mapping:
            return mapping[dotted].replace('/', '.')
        return re.sub(r'L([^;]+);', lambda m: 'L' + mapping.get(m[1], m[1]) + ';', text)
    if isinstance(value, dict):
        return {rename(k): rewrite_json(v, mapping) for k, v in value.items()}
    if isinstance(value, list):
        return [rewrite_json(v, mapping) for v in value]
    return rename(value) if isinstance(value, str) else value


def patch_jni_exports(data, new_internal):
    """Rename unsigned PE export strings without moving code or changing native behavior."""
    result = bytearray(data)
    pe = struct.unpack_from('<I', result, 0x3c)[0]
    if result[pe:pe+4] != b'PE\0\0':
        raise ValueError('Not a PE image')
    sections = struct.unpack_from('<H', result, pe + 6)[0]
    optional_size = struct.unpack_from('<H', result, pe + 20)[0]
    optional = pe + 24
    magic = struct.unpack_from('<H', result, optional)[0]
    directory = optional + (112 if magic == 0x20b else 96)
    certificate_offset, certificate_size = struct.unpack_from('<II', result, directory + 4 * 8)
    if certificate_offset or certificate_size:
        raise ValueError('Refusing to modify a signed native image')
    section_table = optional + optional_size
    def offset(rva):
        for index in range(sections):
            section = section_table + 40 * index
            virtual_size, virtual_address, raw_size, raw_pointer = struct.unpack_from('<IIII', result, section + 8)
            if virtual_address <= rva < virtual_address + max(virtual_size, raw_size):
                return raw_pointer + rva - virtual_address
        raise ValueError(f'Unmapped PE RVA {rva:x}')
    export_rva, export_size = struct.unpack_from('<II', result, directory)
    export = offset(export_rva)
    count = struct.unpack_from('<I', result, export + 24)[0]
    names = offset(struct.unpack_from('<I', result, export + 32)[0])
    prefix = b'Java_dev_southside_bootstrap_NativeWebsocketClient_'
    def jni_mangle(name):
        return ''.join('_' if c == '/' else '_1' if c == '_' else c for c in name)
    replacement = ('Java_' + jni_mangle(new_internal) + '_').encode('ascii')
    changes, sorted_names, original_exports = [], [], []
    for index in range(count):
        pos = offset(struct.unpack_from('<I', result, names + index * 4)[0])
        end = result.index(0, pos)
        old = bytes(result[pos:end])
        if old.startswith(prefix):
            original_exports.append(old[len(prefix):].decode("ascii"))
        new = replacement + old[len(prefix):] if old.startswith(prefix) else old
        if len(new) > len(old):
            raise ValueError('New JNI export exceeds its allocated PE string slot')
        if old != new:
            result[pos:end+1] = new + b'\0' * (len(old) + 1 - len(new))
            changes.append((old.decode(), new.decode()))
        sorted_names.append(new)
    required_exports = {'create0', 'showLogin0', 'reconnect0', 'onOpen0', 'receive0', 'disconnected0',
                        'authenticated0', 'release0', 'chat0', 'presence0'}
    if (not required_exports.issubset(original_exports) or len(changes) != len(original_exports)
            or sorted_names != sorted(sorted_names)):
        raise ValueError('The native JNI exports or their sorted order were not preserved')
    struct.pack_into('<I', result, optional + 64, 0)
    return bytes(result), changes


def codexus_reflective_method(owner, name):
    return owner.startswith('codexus/') and (
        name in {'value', 'fromValue'} or name.startswith(('get', 'set', 'is'))
        or owner.startswith('codexus/game/launcher/utils/MemoryOptimizer$'))


def codexus_member_contracts(classes):
    """Keep wire fields, Jackson hooks and JNA calls while renaming their classes."""
    fields, methods = {}, {}
    for owner, parsed in classes.items():
        if not owner.startswith('codexus/'):
            continue
        pos = parsed.cp_end + 6
        count = struct.unpack_from('>H', parsed.data, pos)[0]
        raw_fields, pos = parsed.members(pos + 2 + count * 2)
        raw_methods, pos = parsed.members(pos)
        jackson = {index for index, text in parsed.utf.items()
                   if text.startswith('Lcom/fasterxml/jackson/annotation/')}
        def annotated(attributes):
            return any(parsed.utf[index] in {'RuntimeVisibleAnnotations', 'RuntimeInvisibleAnnotations'}
                       and any(U2(marker) in body for marker in jackson) for index, body in attributes)
        fields[owner] = [(parsed.utf[name], parsed.utf[desc]) for flags, name, desc, attrs in raw_fields
                         if flags & 0x0001 or annotated(attrs)]
        methods[owner] = [(parsed.utf[name], parsed.utf[desc]) for flags, name, desc, attrs in raw_methods
                          if codexus_reflective_method(owner, parsed.utf[name]) or annotated(attrs)]
    return fields, methods


def verify_codexus_contracts(archive, classes, mapping, fields, methods, index_names, service_entries):
    checked_fields = checked_methods = 0
    descriptor = lambda text: re.sub(r'L([^;]+);', lambda m: 'L' + mapping.get(m[1], m[1]) + ';', text)
    for owner in fields:
        actual = ClassFile(archive.read(mapping[owner] + '.class'))
        actual_fields, actual_methods = actual.member_signatures()
        field_set = {(name, desc) for _, name, desc in actual_fields}
        method_set = {(name, desc) for _, name, desc in actual_methods}
        for name, desc in fields[owner]:
            if (name, descriptor(desc)) not in field_set:
                raise RuntimeError('Codexus wire/JNA field changed: ' + owner + '.' + name)
            checked_fields += 1
        for name, desc in methods[owner]:
            if (name, descriptor(desc)) not in method_set:
                raise RuntimeError('Codexus reflective method changed: ' + owner + '.' + name)
            checked_methods += 1
        # RPC decoding enumerates public fields in declaration order.
        original_order = [name for flags, name, _ in classes[owner].member_signatures()[0] if flags & 0x0001]
        actual_order = [name for flags, name, _ in actual_fields if flags & 0x0001 and name in original_order]
        if original_order != actual_order:
            raise RuntimeError('Codexus public field order changed: ' + owner)
    if index_names:
        actual_index = archive.read('META-INF/codexus/classes').decode('utf-8').splitlines()
        if actual_index != sorted(mapping[name].replace('/', '.') for name in index_names):
            raise RuntimeError('Codexus discovery index is incomplete or stale')
    for resource, implementations in service_entries.items():
        if archive.read(resource).decode('utf-8').splitlines() != implementations:
            raise RuntimeError('Codexus service provider descriptor mismatch: ' + resource)
        for implementation in implementations:
            parsed = ClassFile(archive.read(implementation.replace('.', '/') + '.class'))
            if not any(flags & 0x0001 and name == '<init>' and desc == '()V'
                       for flags, name, desc in parsed.member_signatures()[1]):
                raise RuntimeError('Service provider lost its public no-argument constructor: ' + implementation)
    return {'classes': len(fields), 'fields': checked_fields, 'methods': checked_methods,
            'indexedClasses': len(index_names), 'serviceDescriptors': len(service_entries), 'publicFieldOrder': 'passed'}


def virtual_method_contracts(classes, dependencies, java_home, rename_internal=False):
    """Resolve virtual method families and interface callbacks that must share method names."""
    with contextlib.ExitStack() as stack:
        archives = []
        for path in list(dependencies) + list((java_home / 'jmods').glob('*.jmod')):
            archive = stack.enter_context(zipfile.ZipFile(path))
            archives.append((archive, set(archive.namelist()), 'classes/' if path.suffix == '.jmod' else ''))
        resolved = dict(classes)
        missing = set()

        def load(name):
            if name in resolved:
                return resolved[name]
            for archive, names, prefix in archives:
                entry = prefix + name + '.class'
                if entry in names:
                    resolved[name] = ClassFile(archive.read(entry))
                    return resolved[name]
            missing.add(name)
            resolved[name] = None
            return None

        def hierarchy(name):
            seen, pending = set(), [name]
            while pending:
                current = pending.pop()
                if current in seen:
                    continue
                seen.add(current)
                parsed = load(current)
                if parsed is None:
                    continue
                yield current, parsed
                if parsed.super_name:
                    pending.append(parsed.super_name)
                pos = parsed.cp_end + 6
                count = struct.unpack_from('>H', parsed.data, pos)[0]
                pending.extend(parsed.utf[parsed.classes[struct.unpack_from('>H', parsed.data, pos + 2 + i * 2)[0]]]
                               for i in range(count))

        signatures = {}
        def methods(name, parsed):
            if name not in signatures:
                signatures[name] = parsed.member_signatures()[1]
            return signatures[name]

        contracts = collections.defaultdict(set)
        parents, fixed = {}, set()
        def find(node):
            parents.setdefault(node, node)
            if parents[node] != node:
                parents[node] = find(parents[node])
            return parents[node]
        def union(left, right):
            a, b = find(left), find(right)
            if a != b:
                parents[b] = a

        for owner in classes:
            chain = list(hierarchy(owner))
            inherited = collections.defaultdict(set)
            external = set()
            for node, parsed in chain:
                for flags, name, desc in methods(node, parsed):
                    if flags & (0x0002 | 0x0008) or name.startswith('<'):
                        continue
                    key = (name, desc.split(')')[0])
                    inherited[key].add(node)
                    if node not in classes:
                        external.add(key)
            local_families = collections.defaultdict(list)
            for node, parsed in chain:
                if node not in classes:
                    continue
                for flags, name, desc in methods(node, parsed):
                    if flags & (0x0002 | 0x0008) or name.startswith('<'):
                        continue
                    key = (name, desc.split(')')[0])
                    if key in external or len(inherited[key]) > 1 or flags & 0x0400 or parsed.access & 0x0200:
                        contracts[node].add((name, desc))
                        member = (node, name, desc)
                        find(member)
                        local_families[key].append(member)
                        if (key in external or node.startswith('dev/southside/mixin/')
                                or node.startswith('dev/southside/input/WindowsTextInput$')
                                or parsed.access & 0x2000 or parsed.super_name == 'java/lang/Record' or flags & 0x0100
                                or codexus_reflective_method(node, name)
                                or name in {'readObject', 'writeObject', 'readResolve', 'writeReplace'}
                                or node == 'dev/southside/bootstrap/NativeWebsocketClient' and name in
                                   {'connectTransport', 'sendServerMessage', 'receiveApplicationPacket'}):
                            fixed.add(member)
            for family in local_families.values():
                for member in family[1:]:
                    union(family[0], member)
        blocked = {find(member) for member in fixed}
        groups = collections.defaultdict(list)
        for member in parents:
            groups[find(member)].append(member)
        renamed, used = {}, set()
        for root, family in sorted(groups.items()):
            if not rename_internal or root in blocked:
                continue
            new_name = ''.join(secrets.choice('Il') for _ in range(24))
            while new_name in used:
                new_name = ''.join(secrets.choice('Il') for _ in range(24))
            used.add(new_name)
            for member in family:
                renamed[member] = new_name
        if missing:
            raise RuntimeError('Missing hierarchy dependencies: ' + ', '.join(sorted(missing)))
        stats = {'protectedSignatures': sum(map(len, contracts.values())),
                 'renamedInternalSignatures': len(renamed), 'renamedInternalFamilies': len(used),
                 'fixedSignatures': sum(map(len, contracts.values())) - len(renamed)}
        print('Virtual method families: ' + json.dumps(stats), flush=True)
        return dict(contracts), renamed, stats


def mixin_parameter_boundaries(classes):
    """Keep direct Mixin calls free of parameter-key fields and initializers.

    Excluding the Mixin methods themselves is insufficient: ZKM can add a key
    field to an excluded caller when a callee gains a key parameter. Inspect
    method references (including those used by bootstrap method handles), then
    protect the target declarations while retaining their name obfuscation.
    """
    targets = set()
    signatures = {name: {(method, desc) for _, method, desc in parsed.member_signatures()[1]}
                  for name, parsed in classes.items()}
    for name, parsed in classes.items():
        if not name.startswith('dev/southside/mixin/'):
            continue
        for tag, payload in parsed.pool.values():
            if tag not in (10, 11):
                continue
            owner, nat = struct.unpack('>HH', payload)
            method, desc = struct.unpack('>HH', parsed.pool[nat][1])
            method, desc = parsed.utf[method], parsed.utf[desc]
            pending, seen = [parsed.utf[parsed.classes[owner]]], set()
            while pending:
                owner = pending.pop()
                if owner in seen or owner not in classes:
                    continue
                seen.add(owner)
                target = classes[owner]
                if (method, desc) in signatures[owner]:
                    targets.add((owner, method, desc))
                if target.super_name:
                    pending.append(target.super_name)
                pos = target.cp_end + 6
                count = struct.unpack_from('>H', target.data, pos)[0]
                pending.extend(target.utf[target.classes[struct.unpack_from('>H', target.data, pos + 2 + i * 2)[0]]]
                               for i in range(count))
    return sorted(targets)


def verify_framework_contracts(original, transformed, classes, mapping, mod, method_contracts, method_renames):
    def descriptor(value):
        return re.sub(r'L([^;]+);', lambda match: 'L' + mapping.get(match[1], match[1]) + ';', value)

    mixin_count = 0
    for name, parsed in classes.items():
        if not name.startswith('dev/southside/mixin/'):
            continue
        actual = ClassFile(transformed.read(mapping[name] + '.class')).member_signatures()
        expected = [[(flags, member, descriptor(desc)) for flags, member, desc in group]
                    for group in parsed.member_signatures()]
        if [sorted(group) for group in expected] != [sorted(group) for group in actual]:
            raise RuntimeError('Mixin member name, descriptor or access changed: ' + name)
        mixin_count += 1

    checked_entrypoints = []
    for kind, values in mod.get('entrypoints', {}).items():
        for entry in values:
            value = entry if isinstance(entry, str) else entry['value']
            if '::' in value or isinstance(entry, dict) and entry.get('adapter', 'default') != 'default':
                continue
            name = value.replace('.', '/')
            parsed = ClassFile(transformed.read(name + '.class'))
            constructors = [item for item in parsed.member_signatures()[1] if item[1] == '<init>']
            if not any(flags & 1 and desc == '()V' for flags, _, desc in constructors):
                raise RuntimeError('Fabric entrypoint lost its public no-argument constructor: ' + value)
            checked_entrypoints.append(kind + ':' + value)

    override_count = 0
    for owner, expected in method_contracts.items():
        actual = ClassFile(transformed.read(mapping[owner] + '.class')).member_signatures()[1]
        signatures = {(name, desc) for _, name, desc in actual}
        for name, desc in expected:
            final_name = method_renames.get((owner, name, desc), name)
            if (final_name, descriptor(desc)) not in signatures:
                raise RuntimeError('Polymorphic method contract changed: ' + owner + '.' + name + desc)
            override_count += 1

    bridge = 'dev/southside/bootstrap/NativeWebsocketClient'
    before = classes[bridge].member_signatures()[1]
    after = ClassFile(transformed.read(mapping[bridge] + '.class')).member_signatures()[1]
    native_before = {(name, descriptor(desc)) for flags, name, desc in before if flags & 0x100}
    native_after = {(name, desc) for flags, name, desc in after if flags & 0x100}
    if native_before != native_after:
        raise RuntimeError('JNI native method names or signatures changed')
    callbacks = {'connectTransport', 'sendServerMessage', 'receiveApplicationPacket'}
    callback_before = {(name, descriptor(desc)) for flags, name, desc in before if name in callbacks}
    if not callback_before.issubset({(name, desc) for flags, name, desc in after}):
        raise RuntimeError('JNI callback names or signatures changed')
    return {'mixinClassesChecked': mixin_count, 'mixinMemberShapes': 'passed',
            'fabricEntrypointConstructors': checked_entrypoints, 'jniMethodSignatures': 'passed',
            'polymorphicMethodSignaturesChecked': override_count}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    project_default = Path(__file__).resolve().parent.parent
    parser.add_argument('--project', type=Path, default=project_default)
    parser.add_argument('--input', type=Path, help='Defaults to PROJECT/build/libs/southside-3.0.0.jar.')
    parser.add_argument('--output-dir', type=Path, help='Defaults to the input JAR directory.')
    parser.add_argument('--zkm', type=Path, default=Path(r'C:\Users\winme\Desktop\git\zkm26crk\ZKM26.jar'))
    parser.add_argument('--java-home', type=Path, default=Path(r'C:\Program Files\Zulu\zulu-25'))
    parser.add_argument('--work-dir', type=Path, help='Defaults to PROJECT/build/obfuscation.')
    parser.add_argument('--profile', choices=['stable', 'strong', 'max', 'cloud'], default='max')
    parser.add_argument('--candidate-only', action='store_true', help='Keep the checked candidate in the work directory without replacing the release JAR.')
    args = parser.parse_args()
    if args.profile == 'cloud':
        try:
            from cryptography.hazmat.primitives.ciphers.aead import AESGCM
        except ImportError:
            parser.error('The cloud build requires the Python cryptography package for AES-256-GCM packaging.')
    strong = args.profile != 'stable'
    maximum = args.profile in ('max', 'cloud')
    prefix = 'southside-zkm' + ('-' + args.profile if strong else '')
    project = args.project.resolve()
    source = (args.input or project / 'build/libs/southside-3.0.0.jar').resolve()
    output_dir = (args.output_dir or source.parent).resolve()
    for required in (source, args.zkm, args.java_home / 'bin/java.exe', project / '.gradle/loom-cache/remapClasspath.txt'):
        if not required.is_file():
            parser.error('Required input not found: ' + str(required))
    output_dir.mkdir(parents=True, exist_ok=True)
    work = (args.work_dir or project / 'build/obfuscation').resolve() / uuid.uuid4().hex
    work.mkdir(parents=True)
    stage = work / 'obfuscated'
    stage.mkdir()
    prepared = work / 'annotated.jar'
    config = output_dir / (prefix + '.zkm')
    mapping_path = output_dir / (prefix + '-change-log.txt')
    log = output_dir / (prefix + '.log')
    artifact_name = source.stem + ('-obfuscated-' + args.profile if strong else '-obfuscated') + '.jar'
    final = output_dir / artifact_name
    original_hash = hashlib.sha256(source.read_bytes()).hexdigest()
    cp_file = project / '.gradle/loom-cache/remapClasspath.txt'
    dependencies = [Path(p) for p in cp_file.read_text().strip().split(os.pathsep) if p]
    cache = Path(r'C:\Users\winme\.gradle\caches\modules-2\files-2.1')
    dependencies = [p for p in dependencies if 'org.jetbrains' not in str(p)]
    dependencies += list((cache / 'org.jetbrains/annotations/26.0.2').rglob('*.jar'))
    dependencies += list((cache / 'com.google.code.findbugs/jsr305/3.0.2').rglob('*.jar'))
    dependencies += list((cache / 'net.fabricmc/sponge-mixin/0.16.5+mixin.0.8.7').rglob('*.jar'))
    for artifact in ['asm', 'asm-tree', 'asm-analysis', 'asm-util', 'asm-commons']:
        dependencies += list((cache / 'org.ow2.asm' / artifact / '9.8').rglob('*.jar'))
    dependencies = list(dict.fromkeys(p.resolve() for p in dependencies if p.is_file() and not p.name.endswith('-sources.jar')))
    classes, annotations_added = {}, 0
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(prepared, 'w', zipfile.ZIP_DEFLATED) as dst:
        for entry in src.infolist():
            data = src.read(entry)
            if entry.filename.endswith('.class'):
                parsed = ClassFile(data)
                classes[parsed.name] = parsed
                data, count = parsed.prepare()
                annotations_added += count
            elif entry.filename.startswith('META-INF/jars/') and entry.filename.endswith('.jar'):
                dep = work / Path(entry.filename).name
                dep.write_bytes(data)
                dependencies.append(dep)
                continue
            dst.writestr(entry, data)
    if not any('minecraft-merged-intermediary' in str(p) for p in dependencies):
        raise RuntimeError('The intermediary Minecraft dependency was not found.')
    codexus_fields, codexus_methods = codexus_member_contracts(classes)
    method_contracts, method_renames, family_stats = virtual_method_contracts(classes, dependencies, args.java_home, strong)
    records = {name: parsed for name, parsed in classes.items() if parsed.super_name == 'java/lang/Record'}
    for name, parsed in records.items():
        method_contracts.setdefault(name, set()).update((method, desc) for _, method, desc in parsed.member_signatures()[1])
    # Flatten all Mixin packages before ZKM, keeping a namespace reserved for Mixin.
    # Every class is matched explicitly: package wildcards must not miss subpackages.
    mixin_package = 'm' + secrets.token_hex(3)
    mixin_names = sorted(n for n in classes if n.startswith('dev/southside/mixin/'))
    pre_mapping = {name: mixin_package + '/M' + str(i) for i, name in enumerate(mixin_names)}
    tiny = work / 'mixin-pre-map.tiny'
    mapping_lines = ['tiny\t2\t0\toriginal\tprepared\n']
    for old in sorted(set(pre_mapping) | {owner for owner, _, _ in method_renames}):
        mapping_lines.append('c\t' + old + '\t' + pre_mapping.get(old, old) + '\n')
        for (owner, name, desc), new_name in sorted(method_renames.items()):
            if owner == old:
                mapping_lines.append('\tm\t' + desc + '\t' + name + '\t' + new_name + '\n')
    tiny.write_text(''.join(mapping_lines), encoding='utf-8')
    family_map = output_dir / (prefix + '-method-families.json')
    family_map.write_text(json.dumps([{'owner': owner, 'name': name, 'descriptor': desc, 'newName': new}
                                    for (owner, name, desc), new in sorted(method_renames.items())], indent=2) + '\n', encoding='utf-8')
    remapper_cp = []
    for artifact in ['net.fabricmc/tiny-remapper/0.11.1', 'net.fabricmc/mapping-io/0.7.1']:
        remapper_cp += list((cache / artifact).rglob('*.jar'))
    remapper_cp += [p for p in dependencies if 'org.ow2.asm' in str(p) and '\\9.8\\' in str(p)]
    remapper_cp = [p for p in remapper_cp if not p.name.endswith('-sources.jar')]
    relocated = work / 'prepared.jar'
    java = args.java_home / 'bin/java.exe'
    remap_args = ['-Xmx3G', '-cp', os.pathsep.join(map(str, remapper_cp)),
                  'net.fabricmc.tinyremapper.Main', str(prepared), str(relocated), str(tiny), 'original', 'prepared']
    if strong:
        remap_args += list(map(str, dependencies))
    remap_argfile = work / 'remapper.args'
    remap_argfile.write_text('\n'.join(json.dumps(arg.replace('\\', '/')) for arg in remap_args) + '\n', encoding='utf-8')
    subprocess.run([str(java), '@' + str(remap_argfile)], cwd=work, check=True)
    prepared = relocated
    exclude_defaults = output_dir / (prefix + '-default-excludes.txt')
    exclude_defaults.write_text('', encoding='utf-8')
    names_file = output_dir / (prefix + '-class-names.txt')
    random_names = set()
    while len(random_names) < max(1800, len(classes) * 2):
        random_names.add(''.join(secrets.choice('Il') for _ in range(24)))
    names_file.write_text('\n'.join(sorted(random_names, key=lambda _: secrets.token_bytes(8))) + '\n', encoding='utf-8')
    excludes = [
        mixin_package + '.',
        '*.* native *(*)',
        'dev.southside.bootstrap.NativeWebsocketClient connectTransport(java.lang.String)',
        'dev.southside.bootstrap.NativeWebsocketClient sendServerMessage(java.lang.String)',
        'dev.southside.bootstrap.NativeWebsocketClient receiveApplicationPacket(int, byte[])',
        'annotation *.* *(*)', '*.* enum *',
        '*.* values()', '*.* valueOf(java.lang.String)', '*.* serialVersionUID',
        '*.* readObject(java.io.ObjectInputStream)', '*.* writeObject(java.io.ObjectOutputStream)',
        '*.* readResolve()', '*.* writeReplace()',
        '*.* @cc.polyfrost.oneconfig.config.annotations.* *',
        'dev.southside.input.WindowsTextInput$* *(*)',
        'dev.southside.input.WindowsTextInput$* *',
        'cc.polyfrost.oneconfig.config.options.Option value',
        'dev.southside.Southside onInitializeClient()',
        'dev.southside.bootstrap.CloudBootstrap onPreLaunch()',
    ]
    for owner, fields in codexus_fields.items():
        excludes.extend(owner.replace('/', '.') + ' ' + name for name, _ in fields)
    for owner, methods in codexus_methods.items():
        excludes.extend(owner.replace('/', '.') + ' ' + name + '(*)' for name, _ in methods)
    for owner, signatures in method_contracts.items():
        excludes.extend(pre_mapping.get(owner, owner).replace('/', '.') + ' ' + name + '(*)'
                        for name in sorted({method_renames.get((owner, name, desc), name) for name, desc in signatures}))
    # Record accessors and fields must agree with Record metadata and Gson's canonical constructor.
    for owner in records:
        excludes.extend([owner.replace('/', '.') + ' *(*)', owner.replace('/', '.') + ' *'])
    flat_mixins = [name.replace('/', '.') for name in pre_mapping.values()]
    for name in flat_mixins:
        excludes += [name + ' *(*)', name + ' *']
    mixin_spec = ' and\n    '.join(flat_mixins)
    signature_excludes = [name + ' *(*)' for name in flat_mixins] + [
        '*.* <init>(*)', '*.* <clinit>()',
        '*.* values()', '*.* valueOf(java.lang.String)',
        '*.* readObject(java.io.ObjectInputStream)', '*.* writeObject(java.io.ObjectOutputStream)',
        '*.* readResolve()', '*.* writeReplace()',
        'dev.southside.Southside <init>()',
        'dev.southside.Southside onInitializeClient()',
        '*.* @dev.southside.orbit.EventHandler *(*)',
        'annotation *.* *(*)', '*.* native *(*)',
        'dev.southside.input.WindowsTextInput$* *(*)',
        'dev.southside.bootstrap.NativeWebsocketClient connectTransport(java.lang.String)',
        'dev.southside.bootstrap.NativeWebsocketClient sendServerMessage(java.lang.String)',
        'dev.southside.bootstrap.NativeWebsocketClient receiveApplicationPacket(int, byte[])',
    ]
    for owner, methods in codexus_methods.items():
        signature_excludes.extend(owner.replace('/', '.') + ' ' + name + '(*)' for name, _ in methods)
    # Polymorphic families retain descriptors, including external SDK callbacks and record accessors.
    for owner, signatures in method_contracts.items():
        signature_excludes.extend(pre_mapping.get(owner, owner).replace('/', '.') + ' '
                                  + method_renames.get((owner, name, desc), name) + '(*)'
                                  for name, desc in signatures)
    parameter_boundaries = mixin_parameter_boundaries(classes)
    for owner, name, desc in parameter_boundaries:
        signature_excludes.append(pre_mapping.get(owner, owner).replace('/', '.') + ' '
                                  + method_renames.get((owner, name, desc), name) + '(*)')
    signature_excludes = sorted(set(signature_excludes))
    print(f'Protected {len(parameter_boundaries)} direct Mixin method targets from parameter changes.', flush=True)
    cloud_bootstrap = []
    if args.profile == 'cloud':
        cloud_bootstrap = [name.replace('/', '.') for name in classes
                           if name.startswith(('dev/southside/cloud/', 'dev/southside/bootstrap/NativeWebsocketClient',
                                               'dev/southside/bootstrap/WebsocketClient', 'dev/southside/bootstrap/ApplicationPackets'))
                           or name == 'dev/southside/bootstrap/WebsocketState']
        signature_excludes += [name + ' *(*)' for name in cloud_bootstrap]
    # Reference obfuscation is limited to internal static methods and never runs
    # inside Mixin classes or on transplanted Mixin members.
    reference_targets = [name.replace('/', '.') + ' static *(*)' for name in classes
                         if not name.startswith('dev/southside/mixin/')
                         and name != 'dev/southside/bootstrap/NativeWebsocketClient']
    member_names = output_dir / (prefix + '-member-names.txt')
    if strong:
        identifiers = set()
        member_count = sum(sum(len(items) for items in parsed.member_signatures()) for parsed in classes.values())
        while len(identifiers) < max(10000, member_count * 2):
            identifiers.add(''.join(secrets.choice('Il') for _ in range(24)))
        member_names.write_text('\n'.join(sorted(identifiers)) + '\n', encoding='utf-8')
        reference_targets = []
        for name in classes:
            if name.startswith('dev/southside/mixin/') or name == 'dev/southside/bootstrap/NativeWebsocketClient':
                continue
            owner = name.replace('/', '.')
            reference_targets.extend([owner + ' !native *(*)', owner + ' !final *'])
    startup_body_exclusions = mixin_spec + ((' and\n    ' + ' and\n    '.join(cloud_bootstrap)) if cloud_bootstrap else '')
    reference_exclusions = ['containedIn{' + name + ' *(*)} *.* *(*)' for name in [mixin_package + '.*'] + cloud_bootstrap]
    reference_exclusions += ['containedIn{' + name + ' *(*)} *.* *' for name in [mixin_package + '.*'] + cloud_bootstrap]
    extra_name_options = ('          newMethodNameFile="' + zpath(member_names) + '"\n'
                          '          newFieldNameFile="' + zpath(member_names) + '"\n'
                          '          aggressiveMethodRenaming=true\n') if strong else ''
    cp = '\n          '.join('"' + zpath(p) + '"' for p in dependencies)
    script = ('// Generated by obfuscate-southside.py. All top-level package roots are processed.\n'
              '// Nested runtime dependency JARs remain intact (including LWJGL JNI bindings).\n'
              'classpath ' + cp + ';\n\nopen "' + zpath(prepared) + '";\n\n'
              'exclude ' + '\n    and '.join(excludes) + ';\n\n'
              '// Mixin members must retain their names and bytecode shape.\n'
              'obfuscateFlowExclude ' + startup_body_exclusions + ';\n'
              'stringEncryptionExclude ' + startup_body_exclusions + ';\n'
              'integerEncryptionExclude ' + startup_body_exclusions + ';\n'
              'longEncryptionExclude ' + startup_body_exclusions + ';\n'
              'methodParameterChangesExclude ' + ' and\n    '.join(signature_excludes) + ';\n'
              'methodParameterObfuscationExclude ' + ' and\n    '.join(signature_excludes) + ';\n'
              'obfuscateReferencesInclude ' + ' and\n    '.join(reference_targets) + ';\n'
              'obfuscateReferencesExclude ' + ' and\n    '.join(reference_exclusions) + ';\n\n'
              'obfuscate changeLogFileOut="' + zpath(mapping_path) + '"\n'
              '          collapsePackagesWithDefault=""\n'
              '          newClassNameFile="' + zpath(names_file) + '"\n'
              + extra_name_options +
              '          obfuscateFlow=aggressive\n'
              '          encryptStringLiterals=enhanced\n'
              '          encryptIntegerConstants=aggressive\n'
              '          encryptLongConstants=normal\n'
              '          obfuscateReferences=normal\n'
              '          obfuscateReferenceStructures=inReferencingClasses\n'
              '          exceptionObfuscation=' + ('heavy' if strong else 'none') + '\n'
              '          autoReflectionHandling=normal\n'
              '          methodParameterChanges=' + ('flowObfuscate' if maximum else 'none') + '\n'
              '          obfuscateParameters=' + ('normal' if maximum else 'none') + '\n'
              '          keepInnerClassInfo=true\n'
              '          keepGenericsInfo=true\n'
              '          lineNumbers=delete\n'
              '          localVariables=delete\n'
              '          methodParameters=delete\n'
              '          mixedCaseClassNames=false\n'
              '          randomize=true;\n\n'
              'saveAll archiveCompression=all "' + zpath(stage) + '";\n')
    config.write_text(script, encoding='utf-8')
    print(f'Prepared {len(classes)} classes; preserved {annotations_added} Gson field names.', flush=True)
    java = args.java_home / 'bin/java.exe'
    command = [str(java), '-Xmx4G', '-DZKM_TREAT_EXCEPTION_OBFUSCATION_AS_FLOW_OBFUSCATION=true', '-DZKM_RANDOMIZE_OBFUSCATION=true', '-jar', str(args.zkm), '-de', str(exclude_defaults), '-l', str(log), str(config)]
    console = output_dir / (prefix + '-console.log')
    with console.open('w', encoding='utf-8') as capture:
        process = subprocess.Popen(command, cwd=work, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, encoding='utf-8', errors='replace')
        for line in process.stdout:
            capture.write(line)
            if not line.startswith(('[Patch]', '[OverrideGuard]')):
                print(line.rstrip(), flush=True)
        if process.wait() != 0:
            raise RuntimeError(f'ZKM failed; see {console}')
    stage_mapping = read_mapping(mapping_path)
    parameter_stats, generated_resolvers, changed_methods = read_parameter_metadata(mapping_path, stage_mapping)
    mapping = {old: stage_mapping[pre_mapping.get(old, old)] for old in classes}
    (output_dir / (prefix + '-class-map.json')).write_text(json.dumps(mapping, indent=2) + '\n', encoding='utf-8')
    if set(classes) - set(mapping):
        raise RuntimeError('Missing class mappings: ' + str(sorted(set(classes) - set(mapping))[:10]))
    resource_updates = {}
    binary_updates = {}
    moved_resources = {}
    jni_changes = []
    codexus_index, codexus_services = [], {}
    with zipfile.ZipFile(source) as src:
        if codexus_fields:
            codexus_index = [name.replace('.', '/') for name in src.read('META-INF/codexus/classes').decode('utf-8').splitlines() if name]
            if set(codexus_index) != set(codexus_fields) or len(codexus_index) != len(codexus_fields):
                raise RuntimeError('Codexus source index does not match packaged source classes')
            binary_updates['META-INF/codexus/classes'] = ('\n'.join(sorted(mapping[name].replace('/', '.') for name in codexus_index)) + '\n').encode('utf-8')
            for entry in src.infolist():
                if not entry.filename.startswith('META-INF/services/codexus.'):
                    continue
                service = entry.filename.removeprefix('META-INF/services/').replace('.', '/')
                renamed_resource = 'META-INF/services/' + mapping[service].replace('/', '.')
                providers = [line.split('#', 1)[0].strip() for line in src.read(entry).decode('utf-8').splitlines()]
                providers = [mapping[name.replace('.', '/')].replace('/', '.') for name in providers if name]
                moved_resources[entry.filename] = renamed_resource
                binary_updates[entry.filename] = ('\n'.join(providers) + '\n').encode('utf-8')
                codexus_services[renamed_resource] = providers
        mod = json.loads(src.read('fabric.mod.json'))
        native_name = mapping['dev/southside/bootstrap/NativeWebsocketClient']
        new_package = native_name.rpartition('/')[0]
        moved_resources['dev/southside/bootstrap/auth-ca.pem'] = (new_package + '/' if new_package else '') + 'auth-ca.pem'
        dll_path = 'native/windows-x86_64/southside_auth.dll'
        binary_updates[dll_path], jni_changes = patch_jni_exports(src.read(dll_path), native_name)
        for kind, values in mod.get('entrypoints', {}).items():
            for i, value in enumerate(values):
                if isinstance(value, str):
                    cls, sep, member = value.partition('::')
                    values[i] = mapping.get(cls.replace('.', '/'), cls.replace('.', '/')).replace('/', '.') + (sep + member if sep else '')
                elif isinstance(value, dict):
                    cls, sep, member = value['value'].partition('::')
                    value['value'] = mapping.get(cls.replace('.', '/'), cls.replace('.', '/')).replace('/', '.') + (sep + member if sep else '')
        resource_updates['fabric.mod.json'] = mod
        for cfg in mod.get('mixins', []):
            name = cfg if isinstance(cfg, str) else cfg['config']
            data = json.loads(src.read(name))
            package = data.get('package', '')
            names = []
            for group in ['mixins', 'client', 'server']:
                for value in data.get(group, []):
                    old = ((package + '.') if package else '') + value
                    names.append(mapping[old.replace('.', '/')].replace('/', '.'))
            common = os.path.commonprefix([n.rsplit('.', 1)[0] + '.' for n in names]).rstrip('.')
            if not common or any(not n.startswith(common + '.') for n in names):
                raise RuntimeError('Mixin classes did not converge to a shared package.')
            for group in ['mixins', 'client', 'server']:
                data[group] = [mapping[(((package + '.') if package else '') + value).replace('.', '/')].replace('/', '.')[len(common) + 1:]
                               for value in data[group]] if group in data else []
                if not data[group]:
                    data.pop(group, None)
            for old, renamed in mapping.items():
                if renamed.replace('/', '.').startswith(common + '.') and not old.startswith('dev/southside/mixin/'):
                    raise RuntimeError('Mixin package also contains an ordinary class: ' + old)
            data['package'] = common
            if data.get('plugin'):
                data['plugin'] = mapping[data['plugin'].replace('.', '/')].replace('/', '.')
            resource_updates[name] = data
            if data.get('refmap'):
                resource_updates[data['refmap']] = rewrite_json(json.loads(src.read(data['refmap'])), mapping)
    intermediate = stage / 'prepared.jar'
    if not intermediate.exists():
        raise RuntimeError('ZKM did not create its output JAR.')
    reference_repairs = {}
    temp_output = work / 'final.jar'
    with zipfile.ZipFile(source) as original, zipfile.ZipFile(intermediate) as transformed, zipfile.ZipFile(temp_output, 'w', zipfile.ZIP_DEFLATED) as dst:
        for entry in original.infolist():
            if entry.is_dir() or entry.filename.endswith('.class'):
                continue
            content = binary_updates.get(entry.filename, original.read(entry))
            if entry.filename in resource_updates:
                content = (json.dumps(resource_updates[entry.filename], ensure_ascii=False, indent=2) + '\n').encode('utf-8')
            if entry.filename in moved_resources:
                dst.writestr(moved_resources[entry.filename], content)
            else:
                dst.writestr(entry, content)
        for entry in transformed.infolist():
            if entry.filename.endswith('.class'):
                content, repaired = repair_reference_class_loading(
                    transformed.read(entry), generated_resolvers.get(entry.filename[:-6], set()))
                if repaired:
                    reference_repairs[entry.filename[:-6]] = repaired
                dst.writestr(entry, content)
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(temp_output) as dst:
        if dst.testzip() is not None:
            raise RuntimeError('Output ZIP integrity check failed.')
        actual_classes = {n[:-6] for n in dst.namelist() if n.endswith('.class')}
        missing = set(mapping.values()) - actual_classes
        if missing:
            raise RuntimeError('Output classes missing: ' + repr(missing))
        for entry in src.infolist():
            if not entry.is_dir() and not entry.filename.endswith('.class') and entry.filename not in resource_updates and entry.filename not in binary_updates and entry.filename not in moved_resources:
                if src.read(entry) != dst.read(entry.filename):
                    raise RuntimeError('An unrelated resource changed: ' + entry.filename)
        for name, data in resource_updates.items():
            if name.endswith('mixins.json'):
                for group in ['mixins', 'client', 'server']:
                    for cls in data.get(group, []):
                        qualified = (data['package'] + '.' + cls).replace('.', '/')
                        if qualified not in actual_classes:
                            raise RuntimeError('Missing Mixin class: ' + qualified)
        for value in mod['entrypoints']['client']:
            if value.replace('.', '/') not in actual_classes:
                raise RuntimeError('Missing client entrypoint: ' + value)
        final_signatures = {}
        for owner, name, params in changed_methods:
            if owner not in final_signatures:
                final_signatures[owner] = {(method, desc.split(')')[0] + ')') for _, method, desc in
                                           ClassFile(dst.read(owner + '.class')).member_signatures()[1]}
            if (name, params) not in final_signatures[owner]:
                raise RuntimeError('Changed parameter signature missing from output: ' + owner + '.' + name + params)
        framework_checks = verify_framework_contracts(src, dst, classes, mapping, mod, method_contracts, method_renames)
        codexus_checks = verify_codexus_contracts(dst, classes, mapping, codexus_fields, codexus_methods, codexus_index, codexus_services)
    if hashlib.sha256(source.read_bytes()).hexdigest() != original_hash:
        raise RuntimeError('The source JAR changed during the build.')
    candidate = work / artifact_name
    candidate.write_bytes(temp_output.read_bytes())
    cloud_report = None
    if args.profile == 'cloud':
        import importlib.util
        cloud_spec = importlib.util.spec_from_file_location('southside_cloud_release', Path(__file__).with_name('cloud-release.py'))
        cloud_module = importlib.util.module_from_spec(cloud_spec)
        cloud_spec.loader.exec_module(cloud_module)
        candidate, cloud_report = cloud_module.split_release(temp_output, classes, mapping, reference_repairs,
                                                            ClassFile, output_dir, work, artifact_name)
    published = not args.candidate_only
    if published:
        pending = output_dir / (final.name + '.pending')
        shutil.copyfile(candidate, pending)
        pending.replace(final)
    output = final if published else candidate
    groups = collections.defaultdict(lambda: [0, 0])
    for old in classes:
        group = ('OneConfig' if old.startswith('cc/polyfrost/oneconfig/') else
                 'Meteor discordipc' if old.startswith('meteordevelopment/') else
                 'Orbit' if old.startswith('dev/southside/orbit/') else
                 'Codexus source modules' if old.startswith('codexus/') else
                 'Mixin' if old.startswith('dev/southside/mixin/') else
                 'Southside/native bridge' if old.startswith('wtf/southside/') else 'Southside')
        groups[group][0] += 1
        groups[group][1] += old != mapping[old]
    report = {
        'profile': args.profile,
        'cloudRelease': cloud_report,
        'strength': {'internalMethodFamilies': family_stats, 'exceptionObfuscation': 'heavy' if strong else 'none',
                     'referenceTargets': 'internal methods and non-final fields' if strong else 'internal static methods',
                     'methodParameterChanges': 'flowObfuscate' if maximum else 'none',
                     'obfuscateParameters': 'normal' if maximum else 'none',
                     'recordContractsProtected': len(records),
                     'parameterExclusions': len(signature_excludes),
                     'mixinParameterBoundaries': len(parameter_boundaries),
                     'verifiedParameterTransforms': parameter_stats},
        'created': datetime.datetime.now(datetime.timezone(datetime.timedelta(hours=8))).isoformat(),
        'input': str(source), 'output': str(output), 'candidate': str(candidate), 'publishTarget': str(final), 'published': published, 'inputSha256': original_hash,
        'outputSha256': hashlib.sha256(candidate.read_bytes()).hexdigest(),
        'inputClasses': len(classes), 'outputClasses': len(actual_classes),
        'renamedClasses': sum(old != new for old, new in mapping.items()),
        'packageLayout': 'All ordinary classes in the unnamed package; all Mixins in one separate random package.',
        'mixinPackage': mixin_package,
        'nativeBridgeClass': mapping['dev/southside/bootstrap/NativeWebsocketClient'],
        'jniExportsRebound': len(jni_changes),
        'movedResources': moved_resources,
        'coverage': {key: {'classes': value[0], 'renamed': value[1]} for key, value in groups.items()},
        'serializedNameAnnotationsAdded': annotations_added,
        'rewrittenResources': list(resource_updates),
        'archiveAndResourceValidation': 'passed',
        'frameworkContracts': framework_checks,
        'codexusContracts': codexus_checks,
        'referenceClassLoading': {'mode': 'resolve without class initialization using the referencing class loader',
                                  'classesRepaired': len(reference_repairs), 'resolverCallsRepaired': sum(reference_repairs.values())},
        'mixinMemberNames': 'All Mixin members explicitly excluded from renaming and shape-changing transformations.',
        'nestedDependencyJars': 'preserved byte-for-byte; no embedded Java/native dependency was renamed',
        'runtimeValidation': 'Not run for this build. Login and gameplay require an interactive authenticated game session.',
        'workDirectory': str(work),
    }
    (output_dir / (prefix + '-report.json')).write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    metadata = work / 'metadata'
    metadata.mkdir(exist_ok=True)
    for artifact in [config, mapping_path, log, console, exclude_defaults, names_file,
                     output_dir / (prefix + '-class-map.json'), output_dir / (prefix + '-report.json')]:
        shutil.copyfile(artifact, metadata / artifact.name)
    for artifact in [family_map, member_names]:
        if artifact.exists(): shutil.copyfile(artifact, metadata / artifact.name)
    print(json.dumps(report, ensure_ascii=True, indent=2), flush=True)

if __name__ == '__main__':
    main()
