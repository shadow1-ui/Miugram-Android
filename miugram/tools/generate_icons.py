#!/usr/bin/env python3
"""Generate Android icon layers from the user-supplied full-size concept sheet.

Requires Pillow. Review real launcher masking and switches before release.
"""
from pathlib import Path
from PIL import Image, ImageDraw

root = Path(__file__).resolve().parents[2]
source = root / 'miugram/design-reference/logos/original-four-concepts.png'
image = Image.open(source).convert('RGB')
boxes = [(295, 91, 658, 454), (894, 91, 1257, 454),
         (295, 545, 658, 908), (894, 545, 1257, 908)]
concepts = [('plane', 'ic_launcher'), ('sleep', 'icon_6_launcher'),
            ('ears', 'icon_4_launcher'), ('envelope', 'icon_3_launcher')]
densities = [('mdpi', 108, 48), ('hdpi', 162, 72), ('xhdpi', 216, 96),
             ('xxhdpi', 324, 144), ('xxxhdpi', 432, 192)]
lib = root / 'TMessagesProj/src/main/res'
standalone = root / 'TMessagesProj_AppStandalone/src/main/res'
for i, (name, alias) in enumerate(concepts):
    tile = image.crop(boxes[i]).resize((316, 316), Image.Resampling.LANCZOS)
    canvas = Image.new('RGB', (432, 432), (151, 111, 119) if i == 1 else (27, 24, 30))
    canvas.paste(tile, (58, 58))
    center = canvas.crop((72, 72, 360, 360))
    for density, layer_size, legacy_size in densities:
        layer = canvas.resize((layer_size, layer_size), Image.Resampling.LANCZOS)
        layer_path = lib / f'mipmap-{density}' / f'miugram_{name}_foreground.png'
        layer.save(layer_path, optimize=True)
        # The fallback icon uses the same visible central artwork with rounded corners.
        size = legacy_size * 4
        legacy = center.resize((size, size), Image.Resampling.LANCZOS).convert('RGBA')
        mask = Image.new('L', (size, size)); draw = ImageDraw.Draw(mask)
        draw.rounded_rectangle((0, 0, size-1, size-1), radius=round(size * .22), fill=255)
        legacy.putalpha(mask)
        legacy = legacy.resize((legacy_size, legacy_size), Image.Resampling.LANCZOS)
        for resroot, suffixes in ((lib, ('', '_round')), (standalone, ('_sa',))):
            for suffix in suffixes:
                legacy.save(resroot / f'mipmap-{density}' / f'{alias}{suffix}.png', optimize=True)
print('Generated Android launcher layers and legacy resources for four concepts.')
