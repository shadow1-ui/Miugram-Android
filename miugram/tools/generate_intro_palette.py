#!/usr/bin/env python3
"""Recolor the three upstream speedometer textures, retaining antialiasing.

Miugram resources are distinct from upstream resources so originals remain intact.
Requires Pillow; generated files are checked in for deterministic Android builds.
"""
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[2] / 'TMessagesProj/src/main/res'
assets = ('intro_fast_arrow', 'intro_fast_body', 'intro_fast_spiral')
for density in ('mdpi', 'hdpi', 'xhdpi', 'xxhdpi'):
    directory = root / ('drawable-' + density)
    for name in assets:
        source = directory / (name + '.webp')
        image = Image.open(source).convert('RGBA')
        pixels = []
        for r, g, b, a in image.getdata():
            if a == 0:
                pixels.append((0, 0, 0, 0))
            elif r > 80 and r > g * 1.3 and r > b * 1.3:
                # The original red needle and spiral become the same muted rose.
                pixels.append((197, 145, 159, a))
            elif b > r * 1.3 and b > g * 1.1 and b < 130:
                # Deep navy edging becomes warm graphite-plum.
                pixels.append((86, 65, 77, a))
            else:
                pixels.append((r, g, b, a))
        image.putdata(pixels)
        image.save(directory / ('miugram_' + name + '.webp'), 'WEBP', lossless=True, method=6)
print('Generated 12 lossless Miugram speedometer textures.')
