"""将 Blockbench 动作转换为动画资源，校准髓形体倒地时的地面高度。"""
from itertools import product
from math import cos, radians, sin


def rotate(point, pivot, angles):
    x, y, z = (point[i] - pivot[i] for i in range(3))
    ax, ay, az = map(radians, angles)
    x, y = x * cos(az) - y * sin(az), x * sin(az) + y * cos(az)
    x, z = x * cos(ay) + z * sin(ay), z * cos(ay) - x * sin(ay)
    y, z = y * cos(ax) - z * sin(ax), y * sin(ax) + z * cos(ax)
    return (x + pivot[0], y + pivot[1], z + pivot[2])


def sample(frames, t, default):
    if not frames:
        return default
    points = sorted((float(k), v['vector']) for k, v in frames.items())
    if t <= points[0][0]:
        return points[0][1]
    for (before, a), (after, b) in zip(points, points[1:]):
        if t <= after:
            f = (t - before) / (after - before)
            return [x + (y - x) * f for x, y in zip(a, b)]
    return points[-1][1]


def flip_rotation(angles):
    return [-angles[0], -angles[1], angles[2]]


def pose_bounds(geometry, clip, t):
    animated = clip['bones']
    transforms = {}
    low = [float('inf')] * 3
    high = [-float('inf')] * 3
    for bone in geometry:
        name = bone['name']
        px, py, pz = bone['pivot']
        pivot = (-px, py, pz)
        channels = animated.get(name, {})
        static = flip_rotation(bone.get('rotation', [0, 0, 0]))
        angles = [a + b for a, b in zip(static, sample(channels.get('rotation'), t, [0, 0, 0]))]
        scale = sample(channels.get('scale'), t, [1, 1, 1])
        translation = sample(channels.get('position'), t, [0, 0, 0])
        transforms[name] = [(pivot, angles, scale, translation)] + transforms.get(bone.get('parent'), [])
        for cube in bone.get('cubes', []):
            x, y, z = cube['origin']
            origin = (-x - cube['size'][0], y, z)
            inflate = cube.get('inflate', bone.get('inflate', 0))
            corner_axes = [(v - inflate, v + size + inflate) for v, size in zip(origin, cube['size'])]
            for point in product(*corner_axes):
                if 'rotation' in cube:
                    cx, cy, cz = cube.get('pivot', [0, 0, 0])
                    point = rotate(point, (-cx, cy, cz), flip_rotation(cube['rotation']))
                for center, rotation, size, offset in transforms[name]:
                    point = [c + (v - c) * s for v, c, s in zip(point, center, size)]
                    point = [v + d for v, d in zip(rotate(point, center, rotation), offset)]
                low = [min(a, b) for a, b in zip(low, point)]
                high = [max(a, b) for a, b in zip(high, point)]
    return low, high


def add_marrow_attacks(animations):
    idle = animations['idle']['bones']
    for name, duration, jaw, head in (
        ('charge', 2.0, {'0': 12.5, '0.7': -9, '2': -21}, {}),
        ('fire', 0.65, {'0': -12, '0.18': -31, '0.65': 12.5}, {'0': 0, '0.22': 9, '0.65': 0}),
    ):
        bones = {bone: {channel: next(iter(frames.values()))['vector'] for channel, frames in channels.items()}
                 for bone, channels in idle.items()}
        for bone, curve in (('下巴', jaw), ('头', head)):
            if curve:
                bones.setdefault(bone, {})['rotation'] = {t: flip_rotation([x, 0, 0]) for t, x in curve.items()}
        animations[name] = {'animation_length': duration, 'bones': bones}


def convert_animations(animations, geometry, marrow=False):
    if marrow:
        # 原模型的尾巴垂在根骨骼下方，飞行姿势统一从脚底计算高度。
        standing_y = 52
        for name in ('idle', 'roar', 'fall', 'down', 'rise'):
            clip = animations[name]
            root = clip['bones']['bone']['position']
            adjusted = {}
            duration = clip['animation_length']
            if name in ('fall', 'down', 'rise'):
                # 每个游戏刻都测量模型底部，不只补偿根骨骼原有的几个关键帧。
                frames = sorted({float(t) for t in root} | {i / 20 for i in range(int(duration * 20) + 1)} | {duration})
                for t in frames:
                    x, y, z = sample(root, t, [0, 0, 0])
                    low, _ = pose_bounds(geometry, clip, t)
                    foot_gap = 0.35 if name == 'down' else 0.35 + 2.15 * (
                        max(0, 1 - t / duration) if name == 'fall' else t / duration)
                    adjusted[str(t)] = {'vector': [x, round(y + foot_gap - low[1], 5), z], 'easing': 'linear'}
            else:
                for time, frame in root.items():
                    x, y, z = frame['vector']
                    adjusted[time] = {**frame, 'vector': [x, round(y + standing_y, 5), z]}
            clip['bones']['bone']['position'] = adjusted
    # 与几何导出使用相同的坐标约定。缩放值不受坐标轴翻转影响。
    for clip in animations.values():
        for channels in clip['bones'].values():
            for frame in channels.get('rotation', {}).values():
                frame['vector'] = flip_rotation(frame['vector'])
            for frame in channels.get('position', {}).values():
                frame['vector'][0] = -frame['vector'][0]
