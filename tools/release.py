"""Run from a clean checkout after gradlew clean build. Never publish third-party binaries."""
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import zipfile

root = Path(__file__).resolve().parents[1]
out = root / 'dist'
jar, = (root / 'build/libs').glob('phongloixi-*.jar')
revision = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip()
if subprocess.check_output(['git','status','--porcelain','--','src','art','build.gradle','gradle','config'],cwd=root):
    raise SystemExit('Commit source, art, Gradle and config before packaging')
with zipfile.ZipFile(jar) as z:
    names = z.namelist()
    assert z.testzip() is None
    meta = json.loads(z.read('fabric.mod.json'))
    assert jar.stem == 'phongloixi-'+meta['version']
    assert set(meta['entrypoints']) == {'main','client'}
    assert meta['entrypoints']['client']==['vn.plx.Wings']
    assert meta['entrypoints']['main']==['vn.plx.Storm']
    for entry in names:
        assert not entry.startswith('references/') and not entry.endswith(('.jpg','.mp4','.jar'))
        assert not any(x in entry for x in ('Showcase','Bench.class','TunnelTest','SurvivalTest'))
    for cfg in ('phongloixi.mixins.json','phongloixi.client.json'):
        spec=json.loads(z.read(cfg))
        mappings=json.loads(z.read(spec['refmap']))['mappings']
        for key in ('mixins','client'):
            for mixin in spec.get(key,[]):
                clazz=(spec['package']+'.'+mixin).replace('.','/')
                assert clazz in mappings and clazz+'.class' in names, clazz
    assert b'net/minecraft/class_' in z.read('vn/plx/Flight.class')
    assert b'net/minecraft/class_' in z.read('vn/plx/Plumage.class')
    assets='assets/phongloixi/'
    for locale in ('en_us','vi_vn'):
        assert json.loads(z.read(assets+'lang/'+locale+'.json'))['item.phongloixi.seal']
    for image in ('wing','veins','vortex','item/seal'):
        assert z.read(assets+'textures/'+image+'.png').startswith(b'\x89PNG')
    assert z.read(assets+'textures/vortex.png') == (root/'src/main/resources'/assets/'textures/vortex.png').read_bytes()
    assert 'vn/plx/BlinkRing.class' in names
    events=json.loads(z.read(assets+'sounds.json'))
    assert len(events)==10
    for sound in events:
        assert z.read(assets+'sounds/'+sound+'.ogg').startswith(b'OggS')
    assert json.loads(z.read('data/phongloixi/recipe/seal.json'))['result']['id']=='phongloixi:seal'
    print('Verified',len(names),'entries with both refmaps and',len(events),'Vorbis events')
out.mkdir(exist_ok=True)
for file in [jar,root/'LICENSE',root/'NOTICE.md',root/'config/stack.lock.json',root/'docs/INSTALL.vi.md',root/'docs/RELEASE_NOTES.vi.md']:
    shutil.copyfile(file,out/file.name)
shutil.copytree(root/'config/presets',out/'presets',dirs_exist_ok=True)
(out/'SOURCE.txt').write_text('https://github.com/VOVANNAM2812/phong-loi-xi-minecraft/tree/'+revision+'\n',encoding='utf8',newline='\n')
lines=[]
for item in sorted(out.rglob('*')):
    if item.is_file() and item.name!='SHA256SUMS.txt':
        assert item.suffix not in ('.zip','.jpg','.mp4')
        if item.suffix=='.jar':
            assert item.name==jar.name
        lines.append(hashlib.sha256(item.read_bytes()).hexdigest()+'  '+item.relative_to(out).as_posix())
(out/'SHA256SUMS.txt').write_text('\n'.join(lines)+'\n',encoding='ascii',newline='\n')
print(next(line for line in lines if line.endswith('.jar')))
