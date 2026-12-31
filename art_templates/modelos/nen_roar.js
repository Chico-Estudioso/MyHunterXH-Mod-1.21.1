// La cabeza de una fiera hecha de aura: ceño, hocico ancho, colmillos y una melena de mechones en dos vueltas. La mandíbula tiene el pivote atrás, para abrirse; cada mechón, en su raíz, para erizarse.
'use strict';
const { Model } = require('./taller');
const m = new Model('nen_roar', [256, 256]), slab = require('./losas')(m, [0, 32, 0], 'light');
m.bone('root', null, [0, 0, 0]);
const both = f => [-1, 1].flatMap(f), core = { mat: 'core', glow: 1 };
slab('skull', [0, 0, 0], [0, 0, 0], [[0, 5, 5], [22, 15, 18]], [[0, 13, 4], [16, 3, 14], null, { shade: 0.12 }], [[0, 11, -3], [6, 6, 8], [18, 0, 0], { shade: 0.18 }],
    ...both(x => [
        [[x * 6.4, 9.4, -7], [11, 4, 6], [8, 0, x * 20], { shade: 0.20 }],         // la ceja, caída hacia el hocico
        [[x * 6.4, 5.2, -6.2], [6, 4, 3], [0, 0, x * 14], core],                   // el ojo
        [[x * 9.8, -0.5, -3], [6, 10, 11], [0, x * 12, 0], { shade: 0.06 }],       // el carrillo
        [[x * 4.6, -1.4, -14.4], [7, 7, 7], [0, x * -8, x * 6], { shade: 0.12 }],  // el belfo
        [[x * 6.4, -8, -14.6], [3, 9, 3], [6, 0, x * -4], { shade: 0.32 }],        // el colmillo
        [[x * 2.6, -5.8, -17], [2, 4, 2], null, { shade: 0.30 }], [[x * 7.2, -6, -9.4], [2, 5, 3], null, { shade: 0.28 }], [[x * 7.6, -5.6, -5], [2, 4, 3], null, { shade: 0.26 }]]),
    [[0, 3, -11], [11, 8, 12], [10, 0, 0], { shade: 0.02 }], [[0, 4.4, -17.4], [8, 5, 4], null, { shade: -0.22 }], [[0, -4.4, -7], [11, 2, 17], null, core]);
slab('jaw', [0, -4, 5], [0, 0, 0], [[0, -5, -9], [15, 5, 19], null, { shade: -0.02 }], [[0, -6, -18.4], [11, 6, 5], null, { shade: 0.10 }], [[0, -2.2, -9], [8, 2, 17], null, core],
    ...both(x => [[[x * 5.0, -0.6, -19], [3, 8, 3], [-6, 0, x * 5], { shade: 0.32 }], [[x * 1.9, -2, -19.8], [2, 4, 2], null, { shade: 0.28 }], [[x * 6.6, -1.4, -13], [2, 5, 3], null, { shade: 0.28 }], [[x * 7.8, -4.4, -4], [4, 8, 11], [0, x * 8, 0], { shade: 0.06 }],
        [[x * 4.4, -11.4, -15.4], [4, 9, 4], [16, 0, x * 10], { shade: 0.14 }]]), [[0, -13, -17], [5, 12, 4], [14, 0, 0], { shade: 0.20 }]);
both(x => [x]).forEach((x, i) => slab('ear_' + (i + 1), [x * 10, 13, 3], [0, 0, 0], [[x * 1.4, 3.4, 0], [6, 8, 4], [-14, 0, x * -24], { shade: 0.16 }], [[x * 1.6, 3.2, -1.2], [3, 5, 3], [-14, 0, x * -24], { shade: -0.14 }]));
let n = 0;
[[12, 12.5, 6, [[9, 9, 6], [7, 8, 5], [4, 6, 4]], 0.02], [12, 13.5, 11, [[10, 10, 6], [8, 9, 5], [5, 7, 4]], -0.10], [11, 11.5, 16, [[10, 10, 6], [8, 9, 5], [5, 8, 4]], -0.20]].forEach(([many, r, z, steps, shade], ring) => {
    for (let i = 0; i < many; i++) {
        const deg = (i + ring * 0.5) * 360 / many, a = deg * Math.PI / 180, big = 1 + 0.16 * (((i * 5 + ring) % 3) - 1), parts = [];
        if (ring === 0 && Math.cos(a) < -0.75) continue; // por debajo está la mandíbula
        let y = 0;
        steps.forEach(([w, h, d], k) => { const H = Math.round(h * big); parts.push([[((i + k) % 2 ? 0.8 : -0.8) * k, y + H / 2, k * 1.6], [w, H, d], [k * 7, 0, ((i + k) % 2 ? 5 : -5) * k], { shade: shade + 0.12 * k }]); y += H - 2; });
        slab('mane_' + ++n, [Math.sin(a) * r, Math.cos(a) * r * 0.92 + 2, z], [0, 0, -deg], ...parts);
    }
});
m.pack([/./]);
m.save(process.argv[2]);
