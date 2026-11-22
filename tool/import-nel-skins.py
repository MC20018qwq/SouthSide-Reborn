#!/usr/bin/env python3
"""Extract ONLY signed skin_cache rows from a phpMyAdmin dump into a server seed."""
import argparse
import base64
import gzip
import hashlib
import json
import re
from pathlib import Path

TOKEN = re.compile(r"\s*(?:'((?:[^'\\]|\\.|'')*)'|(-?\d+)|(NULL)|([(),;]))", re.S)
ESCAPES = {'0': '\0', 'n': '\n', 'r': '\r', 't': '\t', 'b': '\b', 'Z': '\x1a'}


def unescape(value):
    return re.sub(r"\\(.)|''", lambda m: ESCAPES.get(m[1], m[1]) if m[1] is not None else "'", value, flags=re.S)


def rows(statement):
    position, row = 0, None
    while position < len(statement):
        match = TOKEN.match(statement, position)
        if not match:
            if not statement[position:].strip():
                break
            raise ValueError('Unsupported skin_cache SQL literal')
        position = match.end()
        text, number, null, symbol = match.groups()
        if symbol == '(':
            if row is not None:
                raise ValueError('Nested SQL expression')
            row = []
        elif symbol == ')':
            if row is None:
                raise ValueError('Unbalanced SQL row')
            yield row
            row = None
        elif symbol in (',', ';'):
            continue
        elif row is not None:
            row.append(unescape(text) if text is not None else int(number) if number is not None else None)
        else:
            raise ValueError('Value outside SQL row')
    if row is not None:
        raise ValueError('Incomplete SQL row')


def extract(source):
    columns = None
    statement = []
    with source.open(encoding='utf-8-sig') as stream:
        for line in stream:
            if columns is None:
                match = re.match(r'INSERT INTO `skin_cache`\s*\((.*?)\)\s*VALUES\s*(.*)', line)
                if not match:
                    continue
                columns = re.findall(r'`([^`]+)`', match[1])
                statement = [match[2]]
            else:
                statement.append(line)
            if line.rstrip().endswith(';'):
                for row in rows(''.join(statement)):
                    if len(row) != len(columns):
                        raise ValueError('Unexpected skin_cache column count')
                    yield dict(zip(columns, row))
                columns, statement = None, []
    if columns is not None:
        raise ValueError('Incomplete skin_cache INSERT')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('sql', type=Path)
    parser.add_argument('--output', type=Path, default=Path(__file__).resolve().parents[1] / 'server/src/main/resources/skins/skin-cache.jsonl.gz')
    args = parser.parse_args()
    skins, count, mismatches, duplicates = {}, 0, 0, 0
    for row in extract(args.sql):
        count += 1
        skin_id = str(row['skin_id'])
        if not re.fullmatch(r'[A-Za-z0-9_-]{1,64}', skin_id):
            raise ValueError('Invalid skin identifier')
        value, signature = row['value'], row['signature']
        texture = json.loads(base64.b64decode(value, validate=True))['textures']['SKIN']
        if not re.fullmatch(r'https?://textures\.minecraft\.net/texture/[A-Fa-f0-9]+', texture['url']):
            raise ValueError('Unexpected signed texture URL')
        if len(base64.b64decode(signature, validate=True)) != 512:
            raise ValueError('Invalid signature length')
        mode = int(texture.get('metadata', {}).get('model') == 'slim')
        mismatches += mode != row['skin_mode']
        key = (skin_id, mode)
        duplicates += key in skins
        # The signed payload determines arm width; the SQL mode is sometimes wrong.
        skins[key] = dict(skinId=skin_id, mode=mode, value=value, signature=signature)
    if not skins:
        raise ValueError('No signed skins found')
    args.output.parent.mkdir(parents=True, exist_ok=True)
    temporary = args.output.with_suffix(args.output.suffix + '.tmp')
    with temporary.open('wb') as raw:
        with gzip.GzipFile(filename='', mode='wb', fileobj=raw, mtime=0) as archive:
            for key in sorted(skins):
                archive.write((json.dumps(skins[key], separators=(',', ':')) + '\n').encode())
    temporary.replace(args.output)
    with args.output.open('rb') as stream:
        checksum = hashlib.file_digest(stream, 'sha256').hexdigest()
    print(json.dumps(dict(sourceRows=count, exportedSkins=len(skins), duplicateKeys=duplicates,
                         correctedModelMetadata=mismatches, bytes=args.output.stat().st_size,
                         sha256=checksum), indent=2))


if __name__ == '__main__':
    main()
