from pathlib import Path
import xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[2]
res=root/'TMessagesProj/src/main/res/drawable'
src=root/'miugram/design-reference/interface/profile-actions'
src.mkdir(parents=True,exist_ok=True)
# Each glyph keeps a recognisable action silhouette at 24dp; cat details are
# reserved for places where they don't compromise the meaning of the control.
paths={
'message':['M4 9.3 Q4 7.2 5.4 6.2 L5.2 3.5 L8.2 4.9 Q10 4.4 12 4.4 Q14 4.4 15.8 4.9 L18.8 3.5 L18.6 6.2 Q20 7.2 20 9.3 L20 14.6 Q20 17.2 17.5 17.2 L10 17.2 L6 20 L6.4 17.2 Q4 17.1 4 14.6 Z','M8.2 10.4 L15.8 10.4 M8.2 13.3 L13.8 13.3'],
'mute':['M7.3 9 Q7.3 7 8.3 6 L8 3.8 L10.1 4.8 Q12 4.3 13.9 4.8 L16 3.8 L15.7 6 Q16.7 7 16.7 9 L16.7 12.2 Q16.7 14.4 18.6 16 L18.6 16.6 L5.4 16.6 L5.4 16 Q7.3 14.4 7.3 12.2 Z','M10.1 19 Q10.7 20.1 12 20.1 Q13.3 20.1 13.9 19','M4 3.8 L20 20.2'],
'unmute':['M7.3 9 Q7.3 7 8.3 6 L8 3.8 L10.1 4.8 Q12 4.3 13.9 4.8 L16 3.8 L15.7 6 Q16.7 7 16.7 9 L16.7 12.2 Q16.7 14.4 18.6 16 L18.6 16.6 L5.4 16.6 L5.4 16 Q7.3 14.4 7.3 12.2 Z','M10.1 19 Q10.7 20.1 12 20.1 Q13.3 20.1 13.9 19'],
'call':['M6.2 3.5 C5.5 3.1 4.8 3.3 4.2 3.9 L3.5 4.6 C2.7 5.4 3.3 8.5 6.4 12.4 C9.1 15.8 12.7 18.9 16.2 20.3 C17.4 20.8 18.6 20.7 19.3 20 L20 19.3 C20.6 18.7 20.7 17.9 20.3 17.3 L18 14.8 C17.6 14.3 16.9 14.2 16.3 14.5 L14.7 15.4 C12.2 14.3 9.7 11.7 8.6 9.3 L9.5 7.7 C9.8 7.1 9.7 6.4 9.2 6 Z','M16.1 8 C14.6 6.9 13.5 6 13.5 4.9 Q13.5 3.5 14.9 3.5 Q15.7 3.5 16.1 4.3 Q16.5 3.5 17.3 3.5 Q18.7 3.5 18.7 4.9 Q18.7 6 16.1 8 Z'],
'gift':['M4.4 9.8 L19.6 9.8 L19.6 19.5 Q19.6 20.4 18.6 20.4 L5.4 20.4 Q4.4 20.4 4.4 19.5 Z','M3.5 7.1 L20.5 7.1 L20.5 10 L3.5 10 Z M12 7.1 L12 20.3','M12 7 Q8.8 7 7.3 5.8 Q6.2 4.9 7 3.7 Q7.7 2.8 8.9 3.4 Q10.7 4.1 12 7 Z','M12 7 Q15.2 7 16.7 5.8 Q17.8 4.9 17 3.7 Q16.3 2.8 15.1 3.4 Q13.3 4.1 12 7 Z'],
'video':['M4 8 Q4 6.2 5.8 6.2 L13.7 6.2 Q15.4 6.2 15.4 8 L15.4 16 Q15.4 17.8 13.7 17.8 L5.8 17.8 Q4 17.8 4 16 Z','M15.7 9.7 L19.8 7.4 Q20.5 7 20.5 8 L20.5 16 Q20.5 17 19.8 16.6 L15.7 14.3'],
'member':['M9 4.1 A3.1 3.1 0 1 0 9 10.3 A3.1 3.1 0 1 0 9 4.1','M3.8 19.1 L3.8 17.5 Q3.8 13.2 9 13.2 Q11.3 13.2 12.6 14.1','M17 12.9 L17 19.4 M13.8 16.2 L20.2 16.2'],
'edit':['M4.1 19.8 L4.7 15.7 L15.9 4.5 Q16.9 3.5 17.9 4.5 L19.5 6.1 Q20.5 7.1 19.5 8.1 L8.3 19.3 Z','M13.9 6.5 L17.5 10.1 M4.8 15.5 L8.5 19.2'],
'settings':['M12 4.1 L13.3 5.4 Q14.1 5.6 14.8 5.9 L16.6 5.6 L18.4 7.4 L18.1 9.2 Q18.4 9.9 18.6 10.7 L19.9 12 L18.6 13.3 Q18.4 14.1 18.1 14.8 L18.4 16.6 L16.6 18.4 L14.8 18.1 Q14.1 18.4 13.3 18.6 L12 19.9 L10.7 18.6 Q9.9 18.4 9.2 18.1 L7.4 18.4 L5.6 16.6 L5.9 14.8 Q5.6 14.1 5.4 13.3 L4.1 12 L5.4 10.7 Q5.6 9.9 5.9 9.2 L5.6 7.4 L7.4 5.6 L9.2 5.9 Q9.9 5.6 10.7 5.4 Z','M12 8.9 A3.1 3.1 0 1 0 12 15.1 A3.1 3.1 0 1 0 12 8.9'],
'photo':['M5.3 6.9 L7.5 6.9 L8.6 5.2 L15.4 5.2 L16.5 6.9 L18.7 6.9 Q20 6.9 20 8.3 L20 17.8 Q20 19.1 18.7 19.1 L5.3 19.1 Q4 19.1 4 17.8 L4 8.3 Q4 6.9 5.3 6.9 Z','M12 9 A3.2 3.2 0 1 0 12 15.4 A3.2 3.2 0 1 0 12 9'],
'story':['M12 3.4 A8.6 8.6 0 1 0 20.6 12','M12 8.3 L12 15.7 M8.3 12 L15.7 12','M17.8 3.9 L17.8 7.7 M15.9 5.8 L19.7 5.8'],
'voice':['M9 8.2 Q9 6.8 10 6.1 L9.8 3.8 L11.1 4.6 Q12 4.4 12.9 4.6 L14.2 3.8 L14 6.1 Q15 6.8 15 8.2 L15 11.8 Q15 14.8 12 14.8 Q9 14.8 9 11.8 Z','M7 11.8 Q7 16.6 12 16.6 Q17 16.6 17 11.8 M12 16.6 L12 20 M9.5 20 L14.5 20','M5.3 8.4 Q4 10.3 4 12.4 M18.7 8.4 Q20 10.3 20 12.4'],
'stop':['M7.1 4.4 L16.9 4.4 Q19.6 4.4 19.6 7.1 L19.6 16.9 Q19.6 19.6 16.9 19.6 L7.1 19.6 Q4.4 19.6 4.4 16.9 L4.4 7.1 Q4.4 4.4 7.1 4.4 Z','M9.2 9.2 L14.8 9.2 L14.8 14.8 L9.2 14.8 Z']}
for name,parts in paths.items():
 svg='<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><g fill="none" stroke="#fff" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round">'+''.join(f'<path d="{p}"/>' for p in parts)+'</g></svg>\n'
 (src/f'{name}.svg').write_text(svg)
 body='\n'.join(f'    <path android:fillColor="@android:color/transparent" android:strokeColor="#FFFFFFFF" android:strokeWidth="1.65" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="{p}" />' for p in parts)
 xml='<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">\n'+body+'\n</vector>\n'
 (res/f'miugram_profile_{name}.xml').write_text(xml)
print('Generated',len(paths),'profile action glyphs')
