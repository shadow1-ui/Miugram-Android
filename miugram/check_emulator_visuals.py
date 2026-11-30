#!/usr/bin/env python3
"""Small objective checks on the logged-out emulator; not an end-to-end test."""
import sys
from PIL import Image

if len(sys.argv) != 4 or sys.argv[1] != 'system-bars':
    raise SystemExit('Usage: check_emulator_visuals.py system-bars LIGHT.png DARK.png')

def sample(path):
    with Image.open(path) as image:
        image = image.convert('RGB')
        # Outside the gesture handle, near the middle of the navigation inset.
        return image.getpixel((max(1, image.width // 100), image.height - 10))

light, dark = sample(sys.argv[2]), sample(sys.argv[3])
print('Navigation inset RGB (light, dark):', light, dark)
assert min(light) > 160, 'Navigation inset should be light in light mode'
assert max(dark) < 96, 'Navigation inset should be dark after returning to dark mode'
