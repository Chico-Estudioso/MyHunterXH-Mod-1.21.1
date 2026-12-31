// Lee un modelo y sus animaciones tal como los guarda el juego. El archivo lleva la x al revés; lo que sale de aquí, como en Blockbench.
'use strict';
const fs = require('fs');
const read = f => JSON.parse(fs.readFileSync(f, 'utf8'));

const bones = file => {
    const out = new Map(), geo = read(file)['minecraft:geometry'][0];
    const turn = r => r ? [-r[0], -r[1], r[2]] : [0, 0, 0], flip = p => [-p[0], p[1], p[2]];
    for (const b of geo.bones) {
        out.set(b.name, {
            name: b.name, parent: b.parent || null, pivot: flip(b.pivot), rot: turn(b.rotation), locators: Object.keys(b.locators || {}),
            cubes: (b.cubes || []).map((c, i) => {
                const g = c.inflate || 0, from = [-c.origin[0] - c.size[0], c.origin[1], c.origin[2]];
                return { name: `${b.name}#${i + 1}`, mid: from.map((v, k) => v + c.size[k] / 2), half: c.size.map(v => v / 2 + g), rot: turn(c.rotation), pivot: flip(c.pivot || [0, 0, 0]) };
            }),
        });
    }
    return out;
};

const animations = file => {
    const out = {};
    if (fs.existsSync(file)) for (const [name, a] of Object.entries(read(file).animations)) {
        const tracks = {};
        for (const [bone, channels] of Object.entries(a.bones || {})) for (const [channel, keys] of Object.entries(channels)) {
            const value = v => { const o = v && v.post ? v.post : v, w = o && o.vector ? o.vector : o; return Array.isArray(w) ? w.map(Number) : [+w, +w, +w]; };
            const list = Array.isArray(keys) || typeof keys !== 'object' || keys.vector ? [['0', keys]] : Object.entries(keys);
            const sign = channel === 'rotation' ? [-1, -1, 1] : channel === 'position' ? [-1, 1, 1] : [1, 1, 1];
            (tracks[bone] = tracks[bone] || {})[channel] = list.flatMap(([t, v]) => v && v.pre && v.post ? [[+t - 0.001, v.pre], [t, v.post]] : [[t, v]]).map(([t, v]) => [+t, value(v).map((n, k) => n * sign[k]), v.lerp_mode === 'catmullrom' ? 'smooth' : v.easing || 'linear']).sort((x, y) => x[0] - y[0]);
        }
        out[name] = { length: a.animation_length, loop: a.loop === true, hold: a.loop === 'hold_on_last_frame', tracks };
    }
    return out;
};

module.exports = { read, bones, animations };
