const fs = require('fs'), path = require('path'), sharp = require('sharp');
const root = path.resolve(__dirname, '../..');
const names = ['input_mic','input_mic_pressed','input_video','input_video_pressed'];
const densities = [['mdpi',28], ['hdpi',42], ['xhdpi',56], ['xxhdpi',84]];
(async () => {
  for (const name of names) for (const [density, size] of densities) {
    const source = fs.readFileSync(path.join(root,'miugram/design-reference/interface',`${name}.svg`));
    const output = path.join(root,'TMessagesProj/src/main/res',`drawable-${density}`,`${name}.webp`);
    await sharp(source,{density:72 * size/28}).resize(size,size).webp({lossless:true}).toFile(output);
  }
  console.log('Generated four recording icons at Android densities.');
})().catch(error => { console.error(error); process.exit(1); });
