from pathlib import Path

# Rounded 24dp action glyphs. Reproducible sources live beside the vectors.
root = Path(__file__).resolve().parents[2]
res = root / 'TMessagesProj/src/main/res/drawable'
art = root / 'miugram/design-reference/interface/menu-actions'
art.mkdir(parents=True, exist_ok=True)
icons = {
    'secret': [
        'M6.1 10.2 L6.1 8.2 Q6.1 6.7 7.2 5.7 L7 3.8 L9.1 4.7 Q12 3.8 14.9 4.7 L17 3.8 L16.8 5.7 Q17.9 6.7 17.9 8.2 L17.9 10.2',
        'M5.1 10.2 L18.9 10.2 Q19.7 10.2 19.7 11.2 L19.7 19 Q19.7 20 18.7 20 L5.3 20 Q4.3 20 4.3 19 L4.3 11.2 Q4.3 10.2 5.1 10.2 Z',
        'M12 14.1 L12 16.9'],
    'translate': [
        'M3.5 5.2 L13.7 5.2 M8.6 3.5 L8.6 5.2 M12.2 5.5 Q11 10.3 5.3 13.3 M5.6 7.3 Q7.3 10.7 12.8 13.1',
        'M12.7 19.6 L16.4 11.6 L20.2 19.6 M14.1 17 L18.8 17',
        'M17.8 4 L17.8 6.7 M16.4 5.4 L19.2 5.4'],
    'replies': [
        'M3.7 8.4 Q3.7 6.5 5.3 5.7 L5.1 3.8 L7.9 5 Q9.4 4.6 11.3 4.6 Q13.3 4.6 14.7 5 L17.5 3.8 L17.3 5.7 Q18.9 6.5 18.9 8.4 L18.9 13.2 Q18.9 15.7 16.6 15.7 L10.2 15.7 L6.1 18.5 L6.4 15.7 Q3.7 15.7 3.7 13.2 Z',
        'M8.4 10.4 L14.8 10.4 M10.7 8.2 L8.4 10.4 L10.7 12.6'],
    'topic': [
        'M3.8 8.3 Q3.8 6.5 5.3 5.7 L5.1 3.9 L7.8 5 Q9.6 4.5 12 4.5 Q14.4 4.5 16.2 5 L18.9 3.9 L18.7 5.7 Q20.2 6.5 20.2 8.3 L20.2 14.2 Q20.2 16.6 17.8 16.6 L10.2 16.6 L6.2 19.2 L6.5 16.6 Q3.8 16.6 3.8 14.2 Z',
        'M10.4 8.1 L9.7 13.8 M14.1 8.1 L13.4 13.8 M8.5 9.8 L15.4 9.8 M8.2 12.2 L15.1 12.2'],
    'tag_add': [
        'M4.1 5.3 Q4.1 4.2 5.2 4.2 L12.7 4.2 L20 11.5 Q20.8 12.3 20 13.1 L13.1 20 Q12.3 20.8 11.5 20 L4.2 12.7 Z',
        'M8 7.4 L8 7.5 M12.3 10.5 L12.3 15.4 M9.8 13 L14.8 13'],
    'tag_edit': [
        'M4.1 5.3 Q4.1 4.2 5.2 4.2 L12.7 4.2 L20 11.5 Q20.8 12.3 20 13.1 L13.1 20 Q12.3 20.8 11.5 20 L4.2 12.7 Z',
        'M8 7.4 L8 7.5 M10.2 15.4 L10.6 13.4 L14.4 9.6 L16 11.2 L12.2 15 Z'],
    'admins': [
        'M9.2 4.3 A3.1 3.1 0 1 0 9.2 10.5 A3.1 3.1 0 1 0 9.2 4.3',
        'M3.6 19 L3.6 17.4 Q3.6 13.3 9.1 13.3 Q11.2 13.3 12.5 14.2',
        'M17.6 12.2 L18.5 14 L20.6 14.3 L19.1 15.8 L19.5 17.9 L17.6 16.9 L15.7 17.9 L16.1 15.8 L14.6 14.3 L16.7 14 Z'],
    'mention': [
        'M19.4 14.4 Q19.4 15.7 18 15.7 Q16.6 15.7 16.6 14.1 L16.6 9.2',
        'M16.4 10.7 A3.7 3.7 0 1 0 9 10.7 A3.7 3.7 0 1 0 16.4 10.7',
        'M19.4 14.2 L19.4 10.7 Q19.4 4.1 12.2 4.1 Q4.5 4.1 4.5 11.7 Q4.5 19.3 12.2 19.3 Q14.9 19.3 16.6 18.4'],
    'premium': [
        'M12 3.3 L14.3 8 L19.4 8.7 L15.7 12.4 L16.6 17.5 L12 15.1 L7.4 17.5 L8.3 12.4 L4.6 8.7 L9.7 8 Z',
        'M19.2 3.5 L19.2 6.3 M17.8 4.9 L20.6 4.9']}
for name, paths in icons.items():
    svg = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><g fill="none" stroke="#fff" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round">' + ''.join(f'<path d="{p}"/>' for p in paths) + '</g></svg>\n'
    (art / f'{name}.svg').write_text(svg)
    body = '\n'.join(f'    <path android:fillColor="@android:color/transparent" android:strokeColor="#FFFFFFFF" android:strokeWidth="1.65" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="{p}" />' for p in paths)
    (res / f'miugram_menu_{name}.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">\n' + body + '\n</vector>\n')
print('Generated', len(icons), 'menu icons')
