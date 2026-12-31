// El hielo: cinco racimos de púas con el pivote en la base, un cepo que agarra los pies y un copo grande de seis puntas, tumbado de cara a -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('frost_nova', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'ice');
m.bone('root', null, [0, 0, 0]);
// Una púa: tres prismas que se estrechan, girados a un octavo de vuelta. at: su pie; tilt: hacia dónde se inclina.
const spike = (at, big, tilt, shade = 0) => {
    const [ax, , az] = tilt.map(v => v * Math.PI / 180), up = [-Math.sin(az), Math.cos(az) * Math.cos(ax), Math.sin(ax)], out = [];
    [[7, 12, 0], [5, 10, 10], [3, 9, 18]].forEach(([w, h, y], k) => { const H = h * big, Y = (y + h / 2 - 2) * big; out.push([[at[0] + up[0] * Y, at[1] + up[1] * Y, at[2] + up[2] * Y], [w * Math.sqrt(big), H, w * Math.sqrt(big)], [tilt[0], tilt[1] + 45, tilt[2]], { shade: shade + 0.10 * k }]); });
    return out;
};
slab('spike_1', [0, 0, 0], [0, 0, 0], ...spike([0, 0, 0], 1.25, [0, 0, 0]), ...spike([5, 0, 1], 0.7, [8, 0, -26], -0.06), ...spike([-5, 0, 2], 0.6, [14, 0, 24], -0.02));
slab('spike_2', [0, 0, 0], [0, 0, 0], ...spike([0, 0, 0], 1.0, [0, 10, 6]), ...spike([-5, 0, -2], 0.75, [-14, 0, 22], -0.08));
slab('spike_3', [0, 0, 0], [0, 0, 0], ...spike([-2, 0, 0], 0.85, [0, 0, 10], 0.04), ...spike([3, 0, 0], 1.05, [6, 20, -10], -0.04), ...spike([0, 0, 5], 0.5, [30, 0, 0], 0.06));
slab('spike_4', [0, 0, 0], [0, 0, 0], ...spike([0, 0, 0], 0.7, [0, 0, 0], 0.06), ...spike([4, 0, 3], 0.45, [20, 0, -20]));
slab('spike_5', [0, 0, 0], [0, 0, 0], ...spike([0, 0, 0], 1.45, [0, 0, 0], -0.02), ...spike([6, 0, 0], 0.9, [0, 0, -20], 0.04), ...spike([-6, 0, 0], 0.85, [0, 0, 20], -0.06), ...spike([0, 0, 6], 0.7, [24, 0, 0], 0.02));
slab('shackle', [0, 0, 0], [0, 0, 0], [[0, 3, 0], [15, 7, 13], null, { shade: -0.05 }], [[0, 7.4, 0], [11, 4, 10], [0, 24, 0], { shade: 0.05 }], ...spike([7, 0, 4], 0.55, [16, 0, -24], 0.06), ...spike([-7, 0, 3], 0.62, [12, 0, 22], 0.02), ...spike([2, 0, -7], 0.5, [-24, 0, -6], 0.08), ...spike([-3, 0, 7], 0.48, [24, 0, 4]));
const bars = [];
for (let k = 0; k < 6; k++) { const a = k * 60, r = a * Math.PI / 180, at = d => [Math.sin(r) * d, Math.cos(r) * d, 0]; bars.push([at(6), [2, 11, 2], [0, 0, -a], { shade: 0.14 }]); for (const [d, w] of [[7, 5], [10.5, 4]]) for (const t of [-1, 1]) { const u = r + t * 0.9, p = at(d); bars.push([[p[0] + Math.sin(u) * w * 0.4, p[1] + Math.cos(u) * w * 0.4, 0], [1, w, 1], [0, 0, -(a + t * 52)], { shade: 0.20 }]); } }
slab('flake', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 2], [0, 0, 30], { shade: 0.25 }], ...bars);
m.pack([/./]);
m.save(process.argv[2]);
