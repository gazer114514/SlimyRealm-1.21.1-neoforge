"""原样接入用户的几何与贴图；只从工程模型提取动画关键帧。"""
import json
import shutil
import sys
from pathlib import Path
from shoggoth_animation import add_marrow_attacks, convert_animations

uploads = Path(sys.argv[1])
root = Path(__file__).resolve().parents[1] / 'src/main/resources'
ns = 'slimyrealm'
assets = root / 'assets' / ns


def copy(src, dest):
    out = assets / dest
    out.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(uploads / src, out)


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2, separators=(',', ': ')) + '\n', encoding='utf-8')


for id, source, geo, names in [
    ('marrow', '大型修格斯', '大型修格斯_-_Converted', {'待机': 'idle', '吼叫': 'roar', '待机到倒地': 'fall', '倒地状态': 'down', '倒地到待机': 'rise'}),
    ('tentacle', '修格斯触手', '修格斯触手l', {'待机': 'idle', '攻击': 'attack', '出现': 'appear', '死亡': 'death'}),
    ('minion', '修格斯仆从', '修格斯仆从', {'待机': 'idle'}),
    ('bolt', '修格斯弹', '修格斯弹-2', {}),
]:
    id = 'shoggoth_' + id
    copy(geo + '.geo.json', f'geo/{id}.geo.json')
    copy(source + '.png', f'textures/entity/{id}.png')
    model = json.loads((uploads / ((geo if id == 'shoggoth_tentacle' else source) + '.bbmodel')).read_text(encoding='utf-8'))
    animations = {}
    for clip in model.get('animations', []):
        if clip['name'] not in names:
            continue
        bones = {}
        for animator in clip['animators'].values():
            for frame in sorted(animator.get('keyframes', []), key=lambda f: f['time']):
                channel = frame['channel']
                assert len(frame['data_points']) == 1, frame
                vector = [float(str(frame['data_points'][0][axis]).strip() or '0') for axis in 'xyz']
                bones.setdefault(animator['name'], {}).setdefault(channel, {})[str(frame['time'])] = {
                    'vector': vector, 'easing': frame['interpolation'],
                }
        animations[names[clip['name']]] = {
            'loop': {'loop': True, 'hold': 'hold_on_last_frame', 'once': False}[clip['loop']],
            'animation_length': clip['length'], 'bones': bones,
        }
    geometry = json.loads((assets / f'geo/{id}.geo.json').read_text(encoding='utf-8'))['minecraft:geometry'][0]['bones']
    convert_animations(animations, geometry, marrow=id == 'shoggoth_marrow')
    if id == 'shoggoth_marrow':
        add_marrow_attacks(animations)
    write(assets / 'animations' / f'{id}.animation.json', {'format_version': '1.8.0', 'animations': animations})

for src, dest in {
    '修格斯弹-飞行.png': 'entity/shoggoth_bolt_flight', '修格斯弹-落地.png': 'entity/shoggoth_bolt_ground',
    '脑蚀.png': 'mob_effect/brain_erosion', '手-小.png': 'gui/brain_hand_small',
    '手-中.png': 'gui/brain_hand_medium', '手-大.png': 'gui/brain_hand_large',
    '修格斯完全体血条.png': 'gui/shoggoth_bar', '修格斯完全体血条填充条.png': 'gui/shoggoth_bar_fill',
    '邪恶神经元.png': 'item/evil_neuron', '生成修格斯仆从.png': 'item/shoggoth_minion_spawn_egg',
    '生成类修格斯触手.png': 'item/shoggoth_tentacle_spawn_egg', '生成类修格斯-髓形体.png': 'item/shoggoth_marrow_spawn_egg',
}.items():
    copy(src, f'textures/{dest}.png')
    if dest.startswith('item/'):
        write(assets / 'models' / f'{dest}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{ns}:{dest}'}})

for id, drops in {
    'marrow': [('evil_sludge', 18, 32), ('evil_neuron', 9, 16)],
    'minion': [('evil_sludge', 1, 4)],
    'tentacle': [('evil_sludge', 1, 4)],
}.items():
    write(root / 'data' / ns / 'loot_table/entities' / f'shoggoth_{id}.json', {
        'type': 'minecraft:entity', 'pools': [
            {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{ns}:{item}', 'functions': [
                {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': low, 'max': high}},
            ]}]} for item, low, high in drops
        ],
    })
