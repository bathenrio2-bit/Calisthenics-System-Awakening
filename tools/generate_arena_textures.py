#!/usr/bin/env python3
"""Generate deterministic, seamless 2K PBR textures for the Awakening arena."""
from pathlib import Path
import numpy as np
from PIL import Image

OUT = Path("app/src/main/assets/textures")
OUT.mkdir(parents=True, exist_ok=True)
SIZE = 2048
rng = np.random.default_rng(20261222)

def tile_noise(size, scale):
    small = rng.random((scale, scale), dtype=np.float32)
    return np.asarray(Image.fromarray((small * 255).astype("uint8")).resize(
        (size, size), Image.Resampling.BICUBIC), dtype=np.float32) / 255.0

def basalt():
    n1, n2, n3 = tile_noise(SIZE, 32), tile_noise(SIZE, 128), tile_noise(SIZE, 512)
    yy, xx = np.mgrid[0:SIZE, 0:SIZE]
    # Seamless Voronoi-like fracture network from wrapped cellular distances.
    points = rng.integers(0, SIZE, size=(95, 2))
    nearest = np.full((SIZE, SIZE), 1e9, dtype=np.float32)
    second = np.full_like(nearest, 1e9)
    for px, py in points:
        dx = np.minimum(np.abs(xx - px), SIZE - np.abs(xx - px))
        dy = np.minimum(np.abs(yy - py), SIZE - np.abs(yy - py))
        d = dx * dx + dy * dy
        mask = d < nearest
        second = np.where(mask, nearest, np.minimum(second, d))
        nearest = np.minimum(nearest, d)
    edge = np.sqrt(second) - np.sqrt(nearest)
    cracks = np.clip((edge - 2.2) / 5.0, 0, 1)
    micro = (n1 - .5) * 13 + (n2 - .5) * 19 + (n3 - .5) * 25
    base = 54 + micro - cracks * 29
    warm = np.clip((n2 - .48) * 22, -8, 12)
    rgb = np.stack([base + warm * .52, base + warm * .30, base + warm * .12], axis=-1)
    rgb = np.clip(rgb, 13, 118).astype(np.uint8)
    Image.fromarray(rgb, "RGB").save(OUT / "arena_basalt_albedo.png", optimize=True)

    # Roughness: mostly matte, with subtle polished wear on raised mineral grain.
    rough = np.clip(226 + (n2 - .5) * 24 - (n3 - .5) * 12, 185, 250).astype(np.uint8)
    Image.fromarray(rough, "L").save(OUT / "arena_basalt_roughness.png", optimize=True)

    # Tangent-space normal map derived from the seamless height field.
    height = (n1 * .45 + n2 * .35 + n3 * .20) * 255 - cracks * 42
    gy, gx = np.gradient(height)
    nx, ny, nz = -gx * .12, -gy * .12, np.ones_like(gx) * 8
    length = np.sqrt(nx * nx + ny * ny + nz * nz)
    normal = np.stack([nx / length, ny / length, nz / length], axis=-1)
    normal = np.clip((normal * .5 + .5) * 255, 0, 255).astype(np.uint8)
    Image.fromarray(normal, "RGB").save(OUT / "arena_basalt_normal.png", optimize=True)

def iron():
    n1, n2, n3 = tile_noise(SIZE, 24), tile_noise(SIZE, 128), tile_noise(SIZE, 512)
    yy, xx = np.mgrid[0:SIZE, 0:SIZE]
    streak = (np.sin((xx * .014) + (n1 * 7)) * .5 + .5)
    patina = np.clip((n2 * .72 + n3 * .28 - .58) * 3.8, 0, 1)
    grain = (n3 - .5) * 26 + (n2 - .5) * 18
    base = 47 + grain - patina * 15
    rgb = np.stack([base + streak * 10 + patina * 18, base + streak * 11 + patina * 8, base + streak * 14 + patina * 4], axis=-1)
    Image.fromarray(np.clip(rgb, 12, 105).astype(np.uint8), "RGB").save(OUT / "arena_black_iron_albedo.png", optimize=True)
    rough = np.clip(150 + n2 * 65 + patina * 30, 130, 245).astype(np.uint8)
    Image.fromarray(rough, "L").save(OUT / "arena_black_iron_roughness.png", optimize=True)

if __name__ == "__main__":
    basalt()
    iron()
    print("Generated 2K seamless arena PBR texture set.")
