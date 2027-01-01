"""Check model texture discovery using Minecraft 1.21.1's shipped atlas rules.
Usage: python tests/validate_atlas.py <minecraft-client-resource.jar> <old.jar> <new.jar> <optional-pack.zip>
"""
import json,sys,zipfile
from pathlib import PurePosixPath
mc, old, new, pack=sys.argv[1:]
with zipfile.ZipFile(mc) as z: atlas=json.loads(z.read('assets/minecraft/atlases/blocks.json')); vanilla=z.namelist()
def sprites(files):
    found=set()
    for file in files:
        parts=PurePosixPath(file).parts
        if len(parts)<4 or parts[0]!='assets' or parts[2]!='textures' or not file.endswith('.png'):continue
        name='/'.join(parts[3:])[:-4]
        for source in atlas['sources']:
            if source['type']=='directory' and name.startswith(source['source']+'/'):
                found.add(parts[1]+':'+source['prefix']+name[len(source['source'])+1:])
            if source['type']=='single':
                ident=source['resource'] if ':' in source['resource'] else 'minecraft:'+source['resource']
                if parts[1]+':'+name==ident:found.add(source.get('sprite',ident))
    return found
def inspect(path):
    with zipfile.ZipFile(path) as z:
        assert z.testzip() is None
        discovered=sprites(vanilla+z.namelist())
        refs=set()
        for n in z.namelist():
            if '/models/' not in n or not n.endswith('.json'):continue
            data=json.loads(z.read(n))
            for r in data.get('textures',{}).values():
                if not r.startswith('#') and (r.startswith('perafone_calls:') or r.startswith('minecraft:')):refs.add(r)
        return refs, refs-discovered
r,missing=inspect(old)
assert not missing,missing
print('Previous atlas-fixed release:',len(missing),'missing atlas sprites')
for f in [new,pack]:
    r,missing=inspect(f)
    assert not missing, (f,missing)
    print(f,':',len(r),'model texture references discovered; zero missing internal or vanilla atlas sprites')
