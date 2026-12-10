#!/usr/bin/env python3
"""Verify the offline selector pack. Requires Pillow for WebP decoding."""
import json
from pathlib import Path

from PIL import Image


def unique_object(pairs):
    result = {}
    for key, value in pairs:
        assert key not in result, f"Clave JSON duplicada: {key}"
        result[key] = value
    return result


def verify(directory):
    data = json.loads((directory / "selector.json").read_text(), object_pairs_hook=unique_object)
    cards, pools, effects = (data[key] for key in ("cards", "pools", "effects"))
    assert (data["schemaVersion"], data["gameVersion"]) == (1, "7.2")
    assert (len(cards), len(pools), len(effects)) == (371, 23, 31)
    ids = {card["id"] for card in cards.values()}
    assert len(ids) == len(cards)
    images = set()
    art_only = set()
    for key, card in cards.items():
        assert key == str(card["id"]) and card["nameEs"] and card["nameEn"], key
        assert card["art"] == f"art/{key}.webp", key
        images.add(card["art"])
        if card["fullEs"] is None:
            art_only.add(card["id"])
        else:
            assert card["fullEs"] == f"full/ES/{key}.webp", key
            images.add(card["fullEs"])
    assert art_only == {1315, 303216, 303217, 303218, 303219}
    for name, pool in pools.items():
        assert pool and len(pool) == len(set(pool)) and set(pool) <= ids, name
    for key, effect in effects.items():
        assert int(key) in ids and effect["steps"], key
        for step in effect["steps"]:
            mode = step["mode"]
            if mode == "physical":
                assert "pool" not in step and "destination" not in step and step["note"], key
                continue
            pool = pools[step["pool"]]
            fixed = step.get("additionalFixed", [])
            assert set(fixed) <= ids and not set(fixed).intersection(pool), key
            assert step["destination"] in {"hand", "deck", "support", "supportBoth", "summon", "enemyField"}, key
            if step["destination"] == "hand":
                assert not (set(pool) | set(fixed)).intersection(art_only), key
            if mode == "choose":
                assert 1 <= step["take"] <= step["show"] <= len(pool), key
                if step.get("fixed"):
                    assert step["show"] == len(pool), key
            else:
                assert mode == "generate" and 1 <= step["count"] <= len(pool), key
                assert isinstance(step["allowsRepeats"], bool), key
    actual = {str(path.relative_to(directory)) for path in directory.rglob("*") if path.is_file()}
    assert len(images) == 737 and actual == images | {"selector.json"}, actual.symmetric_difference(images)
    for path in sorted(images):
        with Image.open(directory / path) as image:
            assert image.format == "WEBP" and min(image.size) > 0, path
            image.load()
    print("31 efectos, 23 conjuntos, 371 entradas y 737 WebP verificados.")


if __name__ == "__main__":
    verify(Path(__file__).resolve().parents[1] / "app/src/main/assets/selector")
