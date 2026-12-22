#!/usr/bin/env python3
"""Tune downloaded glTF character materials for the Awakening dark-fantasy palette.

This edits only material JSON in GLB files; geometry, rigging, animations and binary
mesh data remain byte-for-byte unchanged.
"""
import json
import struct
from pathlib import Path

ROOT = Path("app/src/main/assets/models")

HERO_RULES = [
    (("steel", "iron", "plate", "armor", "armour", "metal"), (0.72, 0.78, 0.88), 0.88, 0.48),
    (("gold", "brass", "bronze", "trim"), (0.78, 0.62, 0.38), 0.74, 0.52),
    (("leather", "cloth", "fabric", "strap"), (0.78, 0.72, 0.66), 0.04, 0.88),
    (("skin", "face", "flesh"), (0.82, 0.78, 0.73), 0.0, 0.84),
    (("rune", "glow", "magic", "emissive", "gem"), (0.42, 0.66, 0.92), 0.28, 0.32),
]
ENEMY_RULES = [
    (("hide", "skin", "scale", "flesh"), (0.48, 0.62, 0.48), 0.06, 0.94),
    (("armor", "armour", "metal", "plate", "crimson"), (0.66, 0.48, 0.48), 0.72, 0.58),
    (("bone", "ivory", "horn", "tooth"), (0.82, 0.78, 0.66), 0.12, 0.72),
    (("eye", "glow", "emissive", "fire"), (1.0, 0.46, 0.22), 0.18, 0.28),
]

def read_glb(path):
    data = path.read_bytes()
    if data[:4] != b"glTF":
        raise ValueError(f"{path}: not a GLB file")
    version, total = struct.unpack_from("<II", data, 4)
    if version != 2 or total != len(data):
        raise ValueError(f"{path}: unsupported or malformed GLB")
    offset = 12
    chunks = []
    json_index = None
    while offset < len(data):
        length, kind = struct.unpack_from("<II", data, offset)
        start = offset + 8
        chunk = data[start:start + length]
        if len(chunk) != length:
            raise ValueError(f"{path}: truncated GLB chunk")
        if kind == 0x4E4F534A:
            json_index = len(chunks)
        chunks.append((kind, chunk))
        offset = start + length
    if json_index is None:
        raise ValueError(f"{path}: missing JSON chunk")
    document = json.loads(chunks[json_index][1].decode("utf-8").rstrip(" \t\r\n\0"))
    return data, chunks, json_index, document

def match_rule(name, rules):
    lowered = name.lower()
    for tokens, tint, metallic, roughness in rules:
        if any(token in lowered for token in tokens):
            return tint, metallic, roughness
    return None

def refine(path, rules, accent):
    original, chunks, json_index, doc = read_glb(path)
    materials = doc.get("materials", [])
    changed = 0
    for index, material in enumerate(materials):
        pbr = material.setdefault("pbrMetallicRoughness", {})
        name = material.get("name", f"Material {index}")
        rule = match_rule(name, rules)
        base = pbr.get("baseColorFactor", [0.72, 0.72, 0.72, 1.0])
        if rule:
            tint, metallic, roughness = rule
            # Multiply the source hue by a restrained palette tint, preserving authored variation.
            pbr["baseColorFactor"] = [
                round(max(0.0, min(1.0, base[c] * tint[c])), 4) for c in range(3)
            ] + [base[3] if len(base) > 3 else 1.0]
            pbr["metallicFactor"] = metallic
            pbr["roughnessFactor"] = roughness
            if any(word in name.lower() for word in ("rune", "glow", "magic", "emissive", "eye", "fire")):
                material["emissiveFactor"] = accent
            changed += 1
        else:
            # Unknown labels keep their hue and material class, with only a mild roughness lift.
            pbr["roughnessFactor"] = min(0.98, max(0.38, float(pbr.get("roughnessFactor", 0.7)) + 0.06))
    if not materials:
        raise ValueError(f"{path}: no materials found")
    chunks[json_index] = (chunks[json_index][0], json.dumps(doc, separators=(",", ":"), ensure_ascii=False).encode("utf-8"))
    output = bytearray(b"glTF" + struct.pack("<II", 2, 0))
    for kind, chunk in chunks:
        padding = (-len(chunk)) % 4
        if padding:
            chunk += (b" " if kind == 0x4E4F534A else b"\0") * padding
        output += struct.pack("<II", len(chunk), kind) + chunk
    struct.pack_into("<I", output, 8, len(output))
    path.write_bytes(output)
    print(f"{path}: refined {changed}/{len(materials)} named materials")

def main():
    hero = ROOT / "awakening_hero.glb"
    brute = ROOT / "mythic_brute.glb"
    for path in (hero, brute):
        if not path.is_file() or path.stat().st_size < 100_000:
            raise SystemExit(f"Missing or unexpectedly small downloaded model: {path}")
    refine(hero, HERO_RULES, [0.18, 0.34, 0.72])
    refine(brute, ENEMY_RULES, [0.85, 0.16, 0.035])
    for path in (hero, brute):
        _, _, _, document = read_glb(path)
        animations = document.get("animations", [])
        animation_names = [clip.get("name", f"Animation {index + 1}") for index, clip in enumerate(animations)]
        print(f"{path}: {len(animations)} animation clip(s): {', '.join(animation_names) if animation_names else 'none embedded'}")
        print(f"Validated GLB: {path} ({path.stat().st_size} bytes)")

if __name__ == "__main__":
    main()
