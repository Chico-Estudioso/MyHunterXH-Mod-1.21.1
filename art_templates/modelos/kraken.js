// El Kraken suelto: práctico, cuenta lo que tiene y lo que le falta. Una cabeza en punta echada hacia atrás, ojos de rendija con el párpado a medias, y ocho
// brazos: seis en corro, que son los que pisan, y dos más largos delante, que son sus manos. Lleva puestos los aros de lo que ha ido quitando.
// Los brazos se modelan derechos: la postura sale de los rumbos (serpiente.js) y de dónde apoya cada uno (tentaculos.js).
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const s = require('./serpiente'), ring = require('./tentaculos');
const m = new Model('kraken', [192, 160]);
const HIDE = (shade, o = {}) => ({ shade, ...o }), PIVOT = [0, 13, 0];

// ── Cuerpo: poco más que el sitio del que salen los brazos ───────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', PIVOT);
m.box('body', 'crown', [-5, 9.6, -5], [10, 5, 10], 'slick', { i: 0.1, opt: HIDE(-0.2) });
m.bone('beak', 'body', [0, 10.4, -1]);
m.box('beak', 'beak_top', [-1.5, 6.8, -3], [3, 4, 2], 'beak', { r: [16, 0, 0], o: [0, 10.6, -2], i: 0.1, opt: { shade: -0.24, tip: 1, flow: 'down' } });
m.bone('beak_low', 'beak', [0, 10.4, 0]);
m.box('beak_low', 'beak_low', [-1, 7.6, -1.6], [2, 3, 2], 'beak', { r: [-14, 0, 0], o: [0, 10.4, 0], i: 0.1, opt: { shade: -0.34, tip: 1, flow: 'down' } });

// ── Cabeza: gorda y baja, con los ojos en dos bultos ─────────────────────────
m.bone('head', 'body', [0, 14, 0]);
m.box('head', 'face', [-6, 13, -7], [12, 9, 11], 'slick', { i: 0.1, opt: HIDE(-0.24) });
m.box('head', 'forehead', [-4, 20.4, -7.4], [8, 4, 9], 'slick', { r: [-14, 0, 0], o: [0, 21, -6], i: 0.05, opt: HIDE(-0.18) });
m.box('head', 'chin', [-4, 11.4, -7.6], [8, 4, 5], 'slick', { r: [10, 0, 0], o: [0, 13, -5], i: 0, opt: HIDE(-0.02) });
m.box('head', 'right_socket', [2.6, 14.4, -7.4], [4, 8, 8], 'slick', { r: [0, 40, 0], o: [5.6, 18.4, -3.4], i: 0, opt: HIDE(-0.3) });
m.bone('right_eye', 'head', [5.6, 18.4, -3.4]);
m.box('right_eye', 'right_eye', [5.8, 15.4, -6.4], [3, 6, 6], 'slick', { r: [0, 40, 0], o: [5.6, 18.4, -3.4], i: 0.05, opt: HIDE(-0.42) });
m.bone('right_lid', 'head', [6.6, 22.4, -4.2]);
m.box('right_lid', 'right_lid', [5.4, 20.4, -6.9], [4, 2, 7], 'slick', { r: [0, 40, 0], o: [5.6, 18.4, -3.4], i: 0.12, opt: HIDE(-0.12) });
m.bone('siphon', 'head', [6.4, 13, 1.4]);
m.box('siphon', 'siphon_root', [4.4, 11, -0.4], [4, 4, 4], 'slick', { r: [0, -20, 0], o: [6.4, 13, 1.4], i: 0, opt: HIDE(-0.22) });
m.box('siphon', 'siphon_tube', [5, 11.6, -5], [3, 3, 5], 'slick', { r: [8, -20, 0], o: [6.4, 13, 1.4], i: 0, opt: HIDE(-0.04) });
m.box('siphon', 'siphon_ring', [5, 11.6, -5.6], [3, 3, 1], 'slick', { r: [8, -20, 0], o: [6.4, 13, 1.4], i: 0.35, opt: HIDE(-0.34) });

// ── El manto: la punta, echada hacia atrás, con dos aletas ───────────────────
const MANTLE = [[66, 0], [52, 0], [34, 0], [14, 0]], WIDE = [12, 12, 9, 5], TALL = [11, 10, 8, 4];
const mantle = s.build(m, { name: 'mantle', parent: 'head', from: [0, 18, 0.6], sign: 1, len: i => [6, 7, 7, 6][i], rest: MANTLE, draw: (i, bone, [, y, z], L) => {
    m.box(bone, bone, [-WIDE[i] / 2, y - TALL[i] / 2, z - 1.6], [WIDE[i], TALL[i], L + 3], 'slick', { i: i % 2 ? 0 : 0.1, sheet: 'mantle', opt: HIDE(-0.26 - i * 0.04, { spot: 3.4 }) });
    if (i < 3) m.box(bone, bone + '_ridge', [-1.5, y + TALL[i] / 2 - 0.6, z - 0.4], [3, 1, L + 1], 'slick', { i: 0.1, sheet: 'mantle', opt: HIDE(-0.1) });
    if (i === 3) m.box(bone, bone + '_tip', [-1, y - 1, z + L], [2, 2, 4], 'slick', { r: [-12, 0, 0], o: [0, y, z + L], i: 0.1, sheet: 'mantle', opt: HIDE(-0.42) });
    // Percebes: es viejo
    [[[2, 1.4], [-3, 3.6]], [[3, 4]], [[-2, 2.4]], []][i].forEach(([x, dz], j) => m.box(bone, `${bone}_shell_${j + 1}`, [x - 1, y + TALL[i] / 2 - 0.6, z + dz - 1], [2, 2, 2], 'beak', { r: [0, 30, x > 0 ? -14 : 14], o: [x, y + TALL[i] / 2, z + dz], i: -0.1, sheet: 'mantle', opt: { shade: 0.16 } }));
} });
m.bone('right_fin', 'mantle_3', [4, 18, 16.4]);
[[-4, 7, 5], [0, 9, 5], [5, 6, 4]].forEach(([dz, w, d], i) => m.plate('right_fin', `right_fin_${i + 1}`, [3.6, 17.5, 14.4 + dz], [w, 1, d], 'skin', { r: [0, -14 - i * 12, 4], o: [4, 18, 15.4 + dz], i: i * 0.04, opt: { shade: 0.02 - i * 0.05 } }));

// ── Los brazos ───────────────────────────────────────────────────────────────
// yaw: hacia dónde salen, desde delante. shape: el arco con el que andan; el pie lo coloca tentaculos.js.
const LEN = [6, 6, 5, 5, 4, 4], THICK = [6, 5, 4, 4, 3, 2], SHAPE = [[20, 34], [-20, 12], [-60, -22], [-70, -44]], CURL = [[2, -56], [34, -96]];
const HAND = [[-14, 50], [10, 34], [30, 6], [10, -28], [-20, -46], [-40, -46], [14, -30]], REACH = [6, 6, 5, 5, 5, 4, 4];
const RING = { a: [50, 17], b: [98, 16.5], c: [146, 17.5] }, sin = v => Math.sin(v * Math.PI / 180), cos = v => Math.cos(v * Math.PI / 180);
const arms = {}, spec = {};
for (const k in RING) {
    const [yaw, far] = RING[k];
    spec['arm_' + k] = { yaw, at: [4 * sin(yaw), 11.4, -4 * cos(yaw)], foot: [far * sin(yaw + 5), 2.1, -far * cos(yaw + 5)], len: LEN, shape: SHAPE, curl: CURL };
}
spec.hand = { yaw: 14, at: [2.4, 12, -4.4], len: REACH, shape: HAND, curl: [] };
for (const id in spec) for (const side of ['right', 'left']) {
    const o = spec[id], k = side === 'right' ? 1 : -1, name = `${side}_${id}`;
    arms[name] = ring.arm({ ...o, name, pivot: PIVOT, at: [o.at[0] * k, o.at[1], o.at[2]], foot: o.foot && [o.foot[0] * k, o.foot[1], o.foot[2]] });
}
for (const id in spec) {
    const o = spec[id], name = 'right_' + id, hand = id === 'hand', [x, y] = o.at;
    m.bone(name + '_root', 'body', o.at, [0, -o.yaw, 0]);
    s.build(m, { name, parent: name + '_root', from: o.at, sign: -1, len: i => o.len[i], rest: arms[name].rest, draw: (i, bone, [, , z], L) => {
        if (hand && i > 4) { // la palma: ancha, con ventosas y garfios
            const w = i === 5 ? 5 : 3;
            m.box(bone, bone, [x - w / 2, y - 1, z - L - 0.6], [w, 2, L + 2], 'slick', { i: 0.1, sheet: name, opt: HIDE(-0.1) });
            m.plate(bone, bone + '_pad', [x - w / 2, y - 1.9, z - L - 0.4], [w, 1, L + 1], 'sucker', { i: 0.05, sheet: name, opt: { shade: 0.1 } });
            if (i === 5) for (const e of [1, -1]) m.box(bone, `${bone}_hook_${e > 0 ? 1 : 2}`, [x + e * 2.6 - 0.5, y - 3, z - L + 0.4], [1, 3, 1], 'beak', { r: [18, 0, e * 14], o: [x + e * 2.6, y - 0.6, z - L + 1], i: 0.05, sheet: name, opt: { shade: 0.24, tip: 1, flow: 'down' } });
            return;
        }
        const t = hand ? 3 : THICK[i];
        m.box(bone, bone, [x - t / 2, y - t / 2, z - L - 0.8], [t, t, L + 2], 'slick', { i: hand ? (i % 2 ? -0.2 : -0.05) : i % 2 ? 0 : 0.1, sheet: name, opt: HIDE(-0.32 + i * 0.03) });
        if (t > 2) m.plate(bone, bone + '_pad', [x - (t - 1) / 2, y - t / 2 - 0.5, z - L - 0.4], [t - 1, 1, L + 1], 'sucker', { i: 0.05, sheet: name, opt: { shade: 0.08 } });
        if (!hand && i < 2) m.plate(bone, bone + '_web', [x - t / 2 - 2 + i, y - 0.6, z - L], [t + 4 - i * 2, 1, L + 1], 'skin', { i: 0.05 * i, sheet: name, opt: { shade: -0.12 - i * 0.05 } });
    } });
}
m.mirror();
// Lo que ha ido quitando: aros de distinto dueño, y ninguno donde el otro lado
const band = (bone, name, wide, thick) => {
    const c = m.cubes.find(v => v.name === bone), mid = [0, 1].map(k => c.from[k] + c.size[k] / 2);
    m.box(bone, name, [mid[0] - thick / 2, mid[1] - thick / 2, c.from[2] + 2], [thick, thick, wide], 'gold', { i: 0.28, sheet: 'loot', opt: { shade: 0.02 } });
};
band('left_hand_3', 'ring_1', 1, 3); band('left_hand_4', 'ring_2', 2, 3); band('right_hand_4', 'ring_3', 1, 3); band('right_arm_a_3', 'ring_4', 1, 4); band('left_arm_b_4', 'ring_5', 2, 3); band('left_arm_a_4', 'ring_6', 1, 3);
m.box('mantle_3', 'earring', [3.4, 20.6, 18.4], [1, 3, 3], 'gold', { r: [0, 0, -20], o: [3.8, 21.4, 19.4], i: 0, sheet: 'loot', opt: { shade: 0.04 } });

m.locator('head', 'parte_eye', [7.8, 18.4, -5.2]);
m.locator('beak', 'parte_fang', [0, 7, -3]);
m.locator('body', 'parte_core', [0, 12, 0]);
m.locator('mantle_2', 'parte_hide', [0, 22, 11]);

const used = m.pack([/^(body|head|beak.*|siphon|.*_(eye|lid|fin))$/, /^mantle/, /^right_hand/, /^left_hand/, /^right_arm_a/, /^left_arm_a/, /^right_arm_b/, /^left_arm_b/, /^right_arm_c/, /^left_arm_c/, /^loot/]);
require('./kraken_mueve')(m, { both, keys, ramp, wave }, s, arms, { MANTLE, PIVOT, CURL });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
