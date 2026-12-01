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
                'MiugramUnofficial', 'MiugramAccountId', 'MiugramCurrentDc',
                'MiugramAllowFillNumber', 'MiugramIntroTitle', 'MiugramIntroDescription', 'MiugramIntroFast',
                'MiugramIntroCloudStorage', 'MiugramIntroMedia', 'MiugramIntroPrivacy', 'MiugramIntroDevices'):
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
def composite(foreground, background):
    # Contrast must be checked against the visible composite, not an RGB value
    # that silently ignores alpha (for example, translucent white hints).
    assert background >> 24 == 255
    alpha = ((foreground >> 24) & 255) / 255
    channels = [round(alpha * ((foreground >> shift) & 255) +
                      (1 - alpha) * ((background >> shift) & 255)) for shift in (16, 8, 0)]
    return 0xff000000 | (channels[0] << 16) | (channels[1] << 8) | channels[2]
for foreground, background in (
    ('windowBackgroundWhiteBlackText', 'windowBackgroundWhite'),
    ('chat_messageTextIn', 'chat_inBubble'), ('chat_messageTextOut', 'chat_outBubble'),
    ('chat_messagePanelText', 'chat_messagePanelBackground'),
    ('chat_messagePanelHint', 'chat_messagePanelBackground'),
    ('chat_inTimeText', 'chat_inBubble'), ('chat_outTimeText', 'chat_outBubble'),
    ('chats_name', 'windowBackgroundWhite'), ('chats_message', 'windowBackgroundWhite'),
    ('chats_date', 'windowBackgroundWhite'),
    ('chats_attachMessage', 'windowBackgroundWhite'),
    ('chats_nameMessageArchived', 'windowBackgroundWhite'),
    ('chats_messageArchived', 'windowBackgroundWhite'),
    ('windowBackgroundWhiteGrayText4', 'windowBackgroundWhite'),
    ('windowBackgroundWhiteGrayText6', 'windowBackgroundWhite'),
    ('windowBackgroundWhiteGrayText8', 'windowBackgroundWhite'),
    ('chats_message_threeLines', 'windowBackgroundWhite'),
    ('actionBarDefaultSubtitle', 'actionBarDefault'),
    ('windowBackgroundWhiteHintText', 'windowBackgroundWhite'),
    ('chat_topPanelMessage', 'chat_topPanelBackground'),
    ('chat_topPanelTitle', 'chat_topPanelBackground'),
    ('featuredStickers_buttonText', 'featuredStickers_addButton'),
    ('featuredStickers_buttonText', 'featuredStickers_addButton2'),
    ('chat_msgIvButtonPrimaryInText', 'chat_msgIvButtonPrimaryIn'),
    ('chat_msgIvButtonPrimaryOutText', 'chat_msgIvButtonPrimaryOut'),
    ('chat_msgIvButtonPrimaryInText', 'chat_msgIvButtonPrimaryInPressed'),
    ('chat_msgIvButtonPrimaryOutText', 'chat_msgIvButtonPrimaryOutPressed'),
    ('chat_inAudioPerfomerText', 'chat_inBubble'),
    ('chat_inContactPhoneText', 'chat_inBubble'),
    ('chat_inFileInfoText', 'chat_inBubble'),
    ('chat_inReplyMediaMessageText', 'chat_inBubble'),
    ('chat_inVenueInfoText', 'chat_inBubble'),
    ('chat_inAudioDurationText', 'chat_inBubble'),
    ('chat_outFileInfoText', 'chat_outBubble'),
    ('dialogTextGray', 'dialogBackground'),
    ('dialogTextGray2', 'dialogBackground'),
    ('dialogTextGray3', 'dialogBackground'),
    ('dialogTextGray4', 'dialogBackground'),
    ('dialogTextHint', 'dialogBackground'),
):
    a, b = luminance(composite(colors[foreground], colors[background])), luminance(colors[background])
    ratio = (max(a, b) + .05) / (min(a, b) + .05)
    assert ratio >= 4.5, (foreground, background, ratio)
# Placeholder avatars use legible white initials on both gradient ends.
for name in ('Red', 'Orange', 'Violet', 'Green', 'Cyan', 'Blue', 'Pink'):
    for prefix in ('avatar_background', 'avatar_background2'):
        background = colors[prefix + name]
        a, b = luminance(composite(colors['avatar_text'], background)), luminance(background)
        assert (max(a, b) + .05) / (min(a, b) + .05) >= 4.5, (prefix, name)
# Recording icons retain all supported raster density variants and source art.
for name in ('input_mic', 'input_mic_pressed', 'input_video', 'input_video_pressed'):
    assert (root / 'miugram/design-reference/interface' / (name + '.svg')).is_file()
    for density in ('mdpi', 'hdpi', 'xhdpi', 'xxhdpi'):
        path = root / 'TMessagesProj/src/main/res' / ('drawable-' + density) / (name + '.webp')
        header = path.read_bytes()[:12]
        assert header[:4] == b'RIFF' and header[8:12] == b'WEBP', path
# Intro motifs stay legible on both rose backgrounds and their light detail on plum.
for foreground, background in ((0xff4c3944, 0xffb88a97), (0xff4c3944, 0xffc49ca8), (0xffe9d4d9, 0xff4c3944)):
    a, b = luminance(foreground), luminance(background)
    assert (max(a, b) + .05) / (min(a, b) + .05) >= 3.0
renderer = (root / 'TMessagesProj/jni/intro/IntroRenderer.c').read_text()
assert renderer.count('vec4(76./255.,57./255.,68./255.,p)') == 2
assert 'vec4(233./255., 212./255., 217./255., p)' in renderer
assert 'vec4(233./255.,212./255.,217./255.,p)' in renderer
# Separate speedometer assets preserve upstream files and all supported densities.
for name in ('intro_fast_arrow', 'intro_fast_body', 'intro_fast_spiral'):
    for density in ('mdpi', 'hdpi', 'xhdpi', 'xxhdpi'):
        path = root / 'TMessagesProj/src/main/res' / ('drawable-' + density) / ('miugram_' + name + '.webp')
        header = path.read_bytes()[:12]
        assert header[:4] == b'RIFF' and header[8:12] == b'WEBP', path
with (root / 'TMessagesProj/src/main/res/drawable-nodpi/miugram_intro.png').open('rb') as f:
    intro_header = f.read(24)
assert intro_header[:8] == b'\x89PNG\r\n\x1a\n' and struct.unpack('>II', intro_header[16:24]) == (512, 512)
# White setting glyphs remain distinguishable against both gradient endpoints.
for background in (0xff7d5c69, 0xff5c414f):
    assert (luminance(0xffffffff) + .05) / (luminance(background) + .05) >= 3.0
# Verify all four adaptive layers and both APK variants' legacy sizes.
lib = root / 'TMessagesProj/src/main/res'
standalone = root / 'TMessagesProj_AppStandalone/src/main/res'
icons = (('plane', 'ic_launcher'), ('sleep', 'icon_6_launcher'),
         ('ears', 'icon_4_launcher'), ('envelope', 'icon_3_launcher'))
for density, layer_size, legacy_size in (('mdpi',108,48),('hdpi',162,72),
                                        ('xhdpi',216,96),('xxhdpi',324,144),('xxxhdpi',432,192)):
    for name, alias in icons:
        expected = [(lib / f'mipmap-{density}' / f'miugram_{name}_foreground.png', layer_size),
                    (lib / f'mipmap-{density}' / f'{alias}.png', legacy_size),
                    (lib / f'mipmap-{density}' / f'{alias}_round.png', legacy_size),
                    (standalone / f'mipmap-{density}' / f'{alias}_sa.png', legacy_size)]
        for path, dimension in expected:
            with path.open('rb') as f: header = f.read(24)
            assert header[:8] == b'\x89PNG\r\n\x1a\n' and struct.unpack('>II', header[16:24]) == (dimension, dimension), path
for name, alias in icons:
    for base, suffix in ((lib,''), (lib,'_round'), (standalone,'_sa')):
        path = base / 'mipmap-anydpi-v26' / f'{alias}{suffix}.xml'
        xml = ET.parse(path).getroot()
        assert xml.tag == 'adaptive-icon', path
        assert f'@mipmap/miugram_{name}_foreground' in path.read_text(), path
for lang in ('values', 'values-ru'):
    xml = ET.parse(lib / lang / 'strings.xml').getroot()
    for key in ('MiugramIconPlane','MiugramIconSleep','MiugramIconEars','MiugramIconEnvelope'):
        assert len(xml.findall(f"string[@name='{key}']")) == 1, (lang, key)
for name in ('msg_search','msg_calls','msg_settings','msg_info','msg_gallery','msg_link2','msg_pin','msg_edit','msg_copy','msg_share','msg_delete','msg_archive','msg_unarchive','msg_mute','msg_unmute','msg_videocall','msg_input_attach2','msg_markread','settings_account','settings_chat','settings_privacy','settings_sounds','settings_data','settings_folders','settings_devices','settings_power','settings_language','settings_features','outline_groups_24','outline_saved_24','settings_ask','settings_faq','settings_policy','settings_group','settings_channel','settings_calls','settings_invite','msg_addfolder','msg_removefolder','msg_clear','msg_block','msg_markunread','msg_unpin','msg_customize','outline_header_lock_24','outline_fab_story_24','menu_day_mode_24','menu_night_mode_24','outline_header_search','msg_settings_old','msg_help','msg_fave','msg_unfave','msg_download','msg_pinnedlist','msg_report','msg_home','msg_leave','msg_callback','msg_openprofile','msg_addcontact','msg_discussion','msg_background','msg_forward', 'msg_message','msg_select','msg_calendar2','msg_zoomin','msg_zoomout','msg_video','msg_gif','tabs_link_24', 'msg_shareout','msg_close','msg_arrowright','msg_arrow_back','msg_cancel','msg_add','msg_remove','msg_openin','msg_addphoto','msg_retry','msg_user_remove','msg_channel','msg_contact_add','msg_block2','msg_link','msg_notifications','msg_groups'):
    path = lib / 'drawable' / f'{name}.xml'
    vector = ET.parse(path).getroot()
    ns = '{http://schemas.android.com/apk/res/android}'
    assert vector.tag == 'vector' and vector.get(ns + 'width') == '24dp' and vector.get(ns + 'height') == '24dp', path
    assert vector.findall('path'), path
    assert not list(lib.glob(f'drawable-*/{name}.webp')), name
    assert not list(lib.glob(f'drawable-*/{name}.png')), name
for lang in ('values', 'values-ru'):
    xml = ET.parse(lib / lang / 'strings.xml').getroot()
    for key in ('MiugramIntroFastTitle', 'MiugramIntroCloudTitle', 'MiugramIntroMediaTitle', 'MiugramIntroPrivacyTitle', 'MiugramIntroDevicesTitle', 'MiugramIntroFast', 'MiugramIntroCloudStorage', 'MiugramIntroMedia', 'MiugramIntroPrivacy', 'MiugramIntroDevices'):
        assert len(xml.findall(f"string[@name='{key}']")) == 1, (lang, key)
for path in lib.glob('values*/strings.xml'):
    xml = ET.parse(path).getroot()
    for entry in xml.findall("string[@name='AppName']"):
        assert entry.text == 'Miugram', path
# Profile-specific icons must remain renderable vectors with their original art.
profile_actions = ('message', 'mute', 'unmute', 'call', 'gift', 'video', 'member', 'edit', 'settings', 'photo', 'story', 'stop', 'voice')
for name in profile_actions:
    vector = ET.parse(lib / 'drawable' / f'miugram_profile_{name}.xml').getroot()
    assert vector.tag == 'vector' and vector.get(ns + 'width') == '24dp' and vector.findall('path'), name
    assert (root / 'miugram/design-reference/interface/profile-actions' / f'{name}.svg').exists(), name
# Mute is an action label: the icon reflects the CURRENT notification state.
profile = (root / 'TMessagesProj/src/main/java/org/telegram/ui/Components/ProfileActionsView.java').read_text()
assert 'NOTIFICATION_MUTE(R.string.ProfileButtonMute, R.drawable.miugram_profile_unmute' in profile
assert 'NOTIFICATION_UNMUTE(R.string.ProfileButtonUnmute, R.drawable.miugram_profile_mute' in profile
assert 'previousNotificationIcon' in profile and 'ValueAnimator.areAnimatorsEnabled()' in profile
assert 'R.raw.profile_muting' not in profile and 'R.raw.profile_unmuting' not in profile
for path in (lib / 'values-v31/styles.xml', lib / 'values-night/styles.xml'):
    text = path.read_text()
    assert '@drawable/miugram_splash_icon' in text and '#211f25' in text
# These real ProfileActivity settings and search icons should not silently fall
# back to the old bitmap family after an upstream merge.
profile = (root / 'TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java').read_text()
for old in ('data','discussion','battery','secret','sticker','language','help','devices','folder','policy','notifications','ask_question'):
    assert f'R.drawable.msg2_{old}' not in profile, old
assert ET.parse(lib / 'drawable/miugram_settings_sticker.xml').getroot().findall('path')
# Main surfaces share one recognisable overflow and back icon.
for screen in ('ProfileActivity', 'DialogsActivity', 'ChatActivity', 'SettingsActivity'):
    text = (root / f'TMessagesProj/src/main/java/org/telegram/ui/{screen}.java').read_text()
    assert 'R.drawable.ic_ab_other' not in text and 'R.drawable.ic_ab_back' not in text, screen
assert ET.parse(lib / 'drawable/miugram_header_more.xml').getroot().findall('path')
print('Reference images, XML, icon resources, branding, and basic theme contrast: OK (this is not a build).')

# Additional menu glyphs keep their editable sources and 24dp vector shape.
for name in ('secret', 'translate', 'replies', 'topic', 'premium', 'tag_add', 'tag_edit', 'admins', 'mention'):
    vector = ET.parse(lib / 'drawable' / f'miugram_menu_{name}.xml').getroot()
    assert vector.tag == 'vector' and vector.get(ns + 'width') == '24dp' and vector.findall('path'), name
    assert (root / 'miugram/design-reference/interface/menu-actions' / f'{name}.svg').exists(), name
