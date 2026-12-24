#!/usr/bin/env python3
"""Validate the 432 deity-specific combat abilities before Android packaging."""
import json
from collections import Counter
from pathlib import Path

MANIFEST = Path("app/src/main/assets/models/mythic_model_manifest.json")
data = json.loads(MANIFEST.read_text(encoding="utf-8"))
deities = data.get("deities", [])
assert len(deities) == 144, f"Expected 144 deities, got {len(deities)}"

abilities = []
for deity in deities:
    profiles = deity.get("abilityProfiles", [])
    assert len(profiles) == 3, f"{deity.get('deity')}: expected 3 abilities"
    phases = {item.get("phase") for item in profiles}
    assert phases == {1, 2, 3}, f"{deity.get('deity')}: phases must be 1, 2, 3"
    for item in profiles:
        assert item.get("name", "").strip(), f"{deity.get('deity')}: missing ability name"
        assert item.get("effect", "").strip(), f"{deity.get('deity')}: missing tactical effect"
        assert item.get("role") in {"ASSAUT", "CONTRÔLE", "DÉFENSE", "MOBILITÉ", "SOUTIEN"}, (
            f"{deity.get('deity')}: invalid role {item.get('role')}"
        )
        assert item.get("activation") == "manual", f"{deity.get('deity')}: invalid activation mode"
        assert isinstance(item.get("cooldownSeconds"), int) and item["cooldownSeconds"] > 0
        assert isinstance(item.get("energyCost"), int) and item["energyCost"] > 0
        abilities.append((deity["deity"], item))

names = [item["name"] for _, item in abilities]
effects = [item["effect"] for _, item in abilities]
assert len(abilities) == 432, f"Expected 432 abilities, got {len(abilities)}"
duplicates = [name for name, count in Counter(names).items() if count > 1]
assert not duplicates, f"Duplicate ability names: {duplicates}"
duplicate_effects = [effect for effect, count in Counter(effects).items() if count > 1]
assert not duplicate_effects, f"Generic/duplicate ability effects: {duplicate_effects[:5]}"
for deity_name, item in abilities:
    assert deity_name in item["effect"], f"Effect is not deity-specific: {deity_name}/{item['name']}"
    assert item["name"] in item["effect"], f"Effect does not describe its ability: {deity_name}/{item['name']}"

print("MYTHIC ABILITY VALIDATION PASSED: 144 deities, 432 distinct named abilities, "
      "432 deity-specific tactical effects, 5 valid tactical roles.")
