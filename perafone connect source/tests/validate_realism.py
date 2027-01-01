"""Validate shipped visual resources and byte-for-byte unchanged compiled Java classes."""
import sys,json,zipfile,tomllib
from pathlib import Path
from PIL import Image
root=Path(__file__).resolve().parents[1]/'src/main/resources'
assets=root/'assets'
count=0
for f in root.rglob('*.json'):
    d=json.loads(f.read_text());count+=1
    if 'models' not in f.parts or not isinstance(d,dict):continue
    def local(id,kind,ext):
        ns,path=id.split(':',1) if ':' in id else ('minecraft',id)
        if ns=='perafone_calls':
            assert (assets/ns/kind/(path+ext)).is_file(), (f,id)
    if 'parent' in d:local(d['parent'],'models','.json')
    for k,v in d.get('textures',{}).items():
        if not v.startswith('#'):local(v,'textures','.png')
    for e in d.get('elements',[]):
        assert all(-16<=a<b<=32 for a,b in zip(e['from'],e['to'])), (f,e)
        for face in e.get('faces',{}).values():
            assert face['texture'].startswith('#') and face['texture'][1:] in d['textures'], (f,face)
            if 'uv' in face: assert len(face['uv'])==4 and all(0<=n<=16 for n in face['uv']), (f,face)
    for o in d.get('overrides',[]):local(o['model'],'models','.json')
for f in (assets/'perafone_calls/textures/item/realism').glob('*.png'):
    with Image.open(f) as im: assert im.size==(256,256); im.verify()
meta=tomllib.loads((root/'META-INF/neoforge.mods.toml').read_text())
assert meta['mods'][0]['version']=='1.12.0-neo.7-camera-startup-fix'
if len(sys.argv)>2:
    with zipfile.ZipFile(sys.argv[1]) as old,zipfile.ZipFile(sys.argv[2]) as new:
        assert new.testzip() is None
        a={n:old.read(n) for n in old.namelist() if n.endswith('.class')}
        b={n:new.read(n) for n in new.namelist() if n.endswith('.class')}
        changed={n for n in a if b.get(n)!=a[n]}
        allowed={'PeraScript','MiniRuntime','PeraStoreApp','PerafoneCalls','StoreManager','StoreRegistry','AiManager','StoreData','ClientHooks','StoreClient','DeveloperContent','LaptopStudioScreen','PeraCourse','NativeRuntimeScreen','RemoteFramebuffer','RemoteGameScreen','RfbRectangles','PerafoneNativeApps','PerafoneSpecsApp','PeraOsUpdateManager','LaptopManager','AiApi','PeraOsLaptopScreen','PeraAiConfigScreen','PeraWebLaunch','PerafoneAiApp','PerafoneContent','PowerNetwork','BatteryManager','PhoneHardware'}
        assert a and all(n in b for n in a)
        assert all(n.rsplit('/',1)[-1].split('$')[0].removesuffix('.class') in allowed for n in changed)
        assert {'com/perafone/calls/mixin/PeraScreenTouchMixin.class','com/perafone/calls/BankManager.class','com/perafone/calls/PerafoneBankApp.class','com/perafone/calls/PerafoneBrowserApp.class','com/perafone/calls/RinkuBrowserEngine.class'} <= set(b)
        print(f'{len(a)-len(changed)} previous classes preserved byte-for-byte; {len(changed)} integration classes recompiled; {len(set(b)-set(a))} new classes')
        for f in root.rglob('*'):
            if f.is_file(): assert new.read(f.relative_to(root).as_posix())==f.read_bytes(), f
print(f'{count} JSON resources validated; generated PNGs verified; metadata valid')
