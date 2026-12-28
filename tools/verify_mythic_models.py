#!/usr/bin/env python3
"""Validate the complete mythological GLB catalogue before Android packaging."""
import hashlib
import json
import math
import re
from collections import Counter
from pathlib import Path

import trimesh

ROOT = Path("app/src/main")
ASSETS = ROOT / "assets"
MANIFEST = ASSETS / "models" / "mythic_model_manifest.json"
KOTLIN_DIR = ROOT / "java" / "com" / "awakening" / "calisthenics"

manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
deities = manifest.get("deities", [])
towers = manifest.get("towers", [])
assert manifest.get("totalDeities") == 144, "Manifest totalDeities must be 144"
assert len(deities) == 144, f"Expected 144 manifest entries, got {len(deities)}"
assert len(towers) == 12, f"Expected 12 pantheons, got {len(towers)}"

tower_counts = Counter(item.get("towerId") for item in deities)
expected_towers = {item["id"] for item in towers}
assert set(tower_counts) == expected_towers, "Manifest tower IDs and deity tower IDs differ"
assert all(tower_counts[tower_id] == 12 for tower_id in expected_towers), tower_counts

required_design_fields = ("bodyPlan", "silhouetteBrief", "materialPalette", "signatureProp", "signaturePose", "animationProfile", "combatIdentity", "visualIdentity")
for item in deities:
    missing = [field for field in required_design_fields if not item.get(field)]
    assert not missing, f"Incomplete mythological design metadata for {item.get('deity')}: {missing}"
    abilities = item.get("signatureAbilities", [])
    profiles = item.get("abilityProfiles", [])
    assert len(abilities) == 3, f"Expected three signature abilities for {item.get('deity')}"
    assert len(profiles) == 3, f"Expected three tactical profiles for {item.get('deity')}"
    assert [profile.get("name") for profile in profiles] == abilities, (
        f"Ability/profile mapping mismatch for {item.get('deity')}"
    )
    for index, profile in enumerate(profiles, start=1):
        assert profile.get("role") in {"ASSAUT", "CONTRÔLE", "DÉFENSE", "SOUTIEN", "MOBILITÉ"}, (
            f"Unknown ability role for {item.get('deity')}: {profile.get('role')}"
        )
        assert profile.get("phase") == index, f"Incorrect ability phase for {item.get('deity')}"
        assert 0 < profile.get("cooldownSeconds", 0) <= 60, f"Invalid cooldown for {item.get('deity')}"
        assert 0 < profile.get("energyCost", 0) <= 100, f"Invalid energy cost for {item.get('deity')}"
        assert profile.get("effect"), f"Missing tactical effect for {item.get('deity')}"

    assert isinstance(item.get("materialPalette"), list) and len(item["materialPalette"]) >= 3, (
        f"Material palette must contain at least three entries: {item.get('deity')}"
    )

asset_paths = [item.get("asset", "") for item in deities]
assert len(set(asset_paths)) == 144, "Duplicate asset paths in manifest"

source = "\n".join(path.read_text(encoding="utf-8") for path in sorted(KOTLIN_DIR.glob("*.kt")))
runtime_paths = set(re.findall(r'"(models/deities/[^"]+\.glb)"', source))
manifest_paths = set(asset_paths)
missing_runtime = sorted(manifest_paths - runtime_paths)
extra_runtime = sorted(runtime_paths - manifest_paths)
assert not missing_runtime, f"Manifest assets missing from runtime selection: {missing_runtime}"
assert not extra_runtime, f"Runtime references assets absent from manifest: {extra_runtime}"

seen_hashes = {}
mesh_total = 0
for item in deities:
    relative = item["asset"]
    path = ASSETS / relative
    assert path.is_file(), f"Missing generated model: {relative}"
    size = path.stat().st_size
    assert size > 1800, f"Model is unexpectedly small ({size} bytes): {relative}"

    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    if digest in seen_hashes:
        raise AssertionError(f"Duplicate GLB content: {relative} == {seen_hashes[digest]}")
    seen_hashes[digest] = relative

    scene = trimesh.load(path, file_type="glb", force="scene", process=False)
    geometries = list(scene.geometry.values())
    assert geometries, f"No geometry in GLB: {relative}"
    valid_meshes = 0
    for geometry in geometries:
        vertices = getattr(geometry, "vertices", None)
        faces = getattr(geometry, "faces", None)
        if vertices is None or faces is None or len(vertices) < 3 or len(faces) < 1:
            continue
        assert all(math.isfinite(float(value)) for value in geometry.bounds.flatten()), (
            f"Non-finite bounds in {relative}"
        )
        valid_meshes += 1
    assert valid_meshes > 0, f"No valid triangle mesh in GLB: {relative}"
    mesh_total += valid_meshes

print(
    f"MYTHIC MODEL VALIDATION PASSED: {len(deities)} unique GLBs, "
    f"{len(towers)} pantheons × 12 deities, {mesh_total} valid mesh parts; "
    "manifest/runtime paths match."
)
