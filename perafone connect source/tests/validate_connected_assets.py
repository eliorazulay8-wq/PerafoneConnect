"""Resolve new blockstate models, recipe result ids, and local ingredient ids."""
import json
from pathlib import Path
root=Path(__file__).resolve().parents[1]
assets=root/'src/main/resources/assets/perafone_calls'
data=root/'src/main/resources/data/perafone_calls'
java=(root/'src/main/java/com/perafone/calls/PerafoneContent.java').read_text()
ids=('pera_fold','pera_watch','pera_tablet','smart_camera','smart_doorbell','smart_lamp','smart_lock_relay')
for name in ids:
    assert f'"{name}"' in java, name
    model=json.loads((assets/'models/item'/f'{name}.json').read_text())
    recipe=json.loads((data/'recipe'/f'{name}.json').read_text())
    assert recipe['result']['id']==f'perafone_calls:{name}'
    keys={ch for row in recipe['pattern'] for ch in row if ch!=' '}
    assert keys==set(recipe['key'])
    for ingredient in recipe['key'].values():
        ns,key=ingredient['item'].split(':')
        if ns=='perafone_calls':
            assert (assets/'models/item'/f'{key}.json').is_file(), ingredient
    if name.startswith('smart_'):
        states=json.loads((assets/'blockstates'/f'{name}.json').read_text())['variants']
        assert set(states)=={f'active={active},facing={facing}' for active in ('true','false') for facing in ('north','south','east','west')}
        for state in states.values():
            ns,path=state['model'].split(':')
            assert ns=='perafone_calls' and (assets/'models'/f'{path}.json').exists()
        assert (data/'loot_table/blocks'/f'{name}.json').exists()
print('PASS: 7 new device/block registrations, item models, recipe ingredients, state model references and loot tables')
