"""Regression for live display occlusion in the custom phone geometry."""
import json,sys,zipfile
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'src/main/resources/assets/cinebloco/models/item'
native=7.72 # official CineBloco quad: 8-(0.27+0.01)
names=('perafone','perafone_ligado','perafone_corpo','perafone_corpo_ligado')
for n in names:
    d=json.loads((root/(n+'.json')).read_text());e=d['elements']
    assert all(el['from'][2]>native for el in e),n
    assert e[4]['from']==[5.125,1.875,7.73] and e[4]['to']==[10.875,14.125,7.74]
    assert len(e)==(12 if 'corpo' in n else 14)
for n,a,b in [('perafone_botao_liga',[4.875,9.5,7.875],[5,10.75,8.125]),('perafone_botao_vol',[4.875,11.25,7.875],[5,13,8.125])]:
    d=json.loads((root/(n+'.json')).read_text());assert d['elements'][0]['from']==a and d['elements'][0]['to']==b,n
if len(sys.argv)>1:
    with zipfile.ZipFile(sys.argv[1]) as z:
        assert 'assets/cinebloco/textures/item/perafone_tela.png' in z.namelist()
print('Four phone models clear the native live display quad; both power/volume buttons aligned.')
