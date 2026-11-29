from pathlib import Path
import struct
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
images = list((root / 'miugram/design-reference').rglob('*.png'))
assert len(images) == 8, f'Expected eight reference images, got {len(images)}'
for image in images:
    with image.open('rb') as f:
        header = f.read(24)
    assert header[:8] == b'\x89PNG\r\n\x1a\n', image
    width, height = struct.unpack('>II', header[16:24])
    assert width > 0 and height > 0, image
for lang in ('values', 'values-ru'):
    path = root / 'TMessagesProj/src/main/res' / lang / 'strings.xml'
    xml = ET.parse(path).getroot()
    for key in ('MiugramSettings', 'MiugramAccountInfoSubtitle', 'MiugramUnavailable',
                'MiugramUnofficial', 'MiugramAccountId', 'MiugramCurrentDc'):
        assert len(xml.findall(f"string[@name='{key}']")) == 1, (lang, key)
# Parse the native theme and verify key text/background contrast pairs.
theme = root / 'TMessagesProj/src/main/assets/miugram.attheme'
colors = {}
for line in theme.read_text(encoding='utf-8').splitlines():
    if '=' not in line:
        continue
    key, value = line.split('=', 1)
    colors[key] = ((int(value[1:], 16) | (0xff000000 if len(value) == 7 else 0))
                   if value.startswith('#') else int(value) & 0xffffffff)
assert len(colors) >= 500, 'Native theme is unexpectedly incomplete'
def luminance(color):
    components = [((color >> shift) & 255) / 255 for shift in (16, 8, 0)]
    components = [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in components]
    return .2126 * components[0] + .7152 * components[1] + .0722 * components[2]
for foreground, background in (
    ('windowBackgroundWhiteBlackText', 'windowBackgroundWhite'),
    ('chat_messageTextIn', 'chat_inBubble'), ('chat_messageTextOut', 'chat_outBubble'),
    ('chat_inTimeText', 'chat_inBubble'), ('chat_outTimeText', 'chat_outBubble'),
    ('chats_name', 'windowBackgroundWhite'), ('chats_message', 'windowBackgroundWhite'),
    ('chats_date', 'windowBackgroundWhite'),
):
    a, b = luminance(colors[foreground]), luminance(colors[background])
    ratio = (max(a, b) + .05) / (min(a, b) + .05)
    assert ratio >= 4.5, (foreground, background, ratio)
print('Reference images, XML, and basic theme contrast: OK (this is not a build).')
