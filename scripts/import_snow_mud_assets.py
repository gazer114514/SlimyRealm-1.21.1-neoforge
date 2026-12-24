"""原样复制两份几何，从对应 Blockbench 工程提取动画。"""
import json
import shutil
import sys
from pathlib import Path

from shoggoth_animation import convert_animations

uploads = Path(sys.argv[1])
assets = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/slimyrealm'
for source, dest in {
    '雪原史莱姆.geo.json': 'geo/snow_slime.geo.json',
    '中型修格斯.geo.json': 'geo/shoggoth_mud.geo.json',
    '雪原史莱姆.png': 'textures/entity/snow_slime.png',
    '雪原史莱姆幼崽.png': 'textures/entity/snow_slime_baby.png',
    '中型修格斯2.png': 'textures/entity/shoggoth_mud.png',
    '史莱姆桶-雪原.png': 'textures/item/slime_bucket_snow.png',
    '生成类修格斯-秽泥体.png': 'textures/item/shoggoth_mud_spawn_egg.png',
    '生成雪原史莱姆.png': 'textures/item/snow_slime_spawn_egg.png',
}.items():
    shutil.copyfile(uploads / source, assets / dest)

for source, dest in [('雪原史莱姆', 'snow_slime'), ('中型修格斯', 'shoggoth_mud')]:
    geometry = json.loads((assets / f'geo/{dest}.geo.json').read_text())['minecraft:geometry'][0]['bones']
    names = {bone['name'] for bone in geometry}
    model = json.loads((uploads / f'{source}.bbmodel').read_text())
    clips = {}
    for clip in model['animations']:
        bones = {}
        for animator in clip['animators'].values():
            for frame in animator.get('keyframes', []):
                assert animator['name'] in names, animator['name']
                assert len(frame['data_points']) == 1, frame
                vector = [float(str(frame['data_points'][0][axis]).strip() or '0') for axis in 'xyz']
                bones.setdefault(animator['name'], {}).setdefault(frame['channel'], {})[str(frame['time'])] = {
                    'vector': vector, 'easing': frame['interpolation'],
                }
        name = {'待机': 'idle', '移动': 'move', '攻击': 'attack'}.get(clip['name'], clip['name'])
        clips[name] = {'loop': clip['loop'] == 'loop', 'animation_length': clip['length'], 'bones': bones}
    convert_animations(clips, geometry)
    # 秽泥体尾部沿 +Z 延伸：蓄力后向 -Z 扑击，与正面和雪原史莱姆的朝向一致。
    if dest == 'shoggoth_mud':
        assert clips['attack']['bones']['下']['position']['0.74']['vector'][2] < 0
    (assets / f'animations/{dest}.animation.json').write_text(
        json.dumps({'format_version': '1.8.0', 'animations': clips}, ensure_ascii=False, separators=(',', ':')) + '\n')
