#!/usr/bin/env python3
"""Check two logged-out intro captures for the original saturated motif colors.

This is a narrow image regression check, not a substitute for visual review.
The images are programmatic captures after each native intro page has settled.
"""
import sys
from PIL import Image

if len(sys.argv) != 3:
    raise SystemExit('Usage: check_intro_palette.py CLOUD_CHATS.png DEVICES.png')

for path, background in zip(sys.argv[1:], ((184, 138, 151), (196, 156, 168))):
    with Image.open(path) as image:
        image = image.convert('RGB')
        width, height = image.size
        # Center artwork area: excludes headings, controls and system bars.
        crop = image.crop((int(width * .26), int(height * .17),
                           int(width * .74), int(height * .40)))
        counts = {'background': 0, 'plum': 0, 'saturated': 0}
        for r, g, b in crop.getdata():
            if max(abs(r-background[0]), abs(g-background[1]), abs(b-background[2])) <= 5:
                counts['background'] += 1
            if max(abs(r-76), abs(g-57), abs(b-68)) <= 5:
                counts['plum'] += 1
            if (r > 150 and r > g * 1.55 and r > b * 1.4) or (b > 145 and b > r * 1.3 and b > g * 1.12):
                counts['saturated'] += 1
        area = crop.width * crop.height
        print(path, counts, 'area', area)
        assert counts['background'] > area * .05, 'Expected rose artwork not found'
        assert counts['plum'] > area * .01, 'Expected plum motifs not found'
        assert counts['saturated'] < area * .005, 'Saturated red or blue motifs remain'
