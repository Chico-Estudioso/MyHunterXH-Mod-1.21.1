// La que cae desde arriba, la tercera bestia de la flauta: un pájaro de patas largas que es un arpa por cada lado. Cada ala es un arpa entera, con su columna, su clavijero y sus
// cuerdas; la cola es una lira y el pico, la púa con la que se toca.
'use strict';
const { Model } = require('./taller'), F = require('./flauta'), serpiente = require('./serpiente');
const m = new Model('flute_harp', [224, 160]);
m.paint = F.paint({
    gold: ['33200e', '6c441a', 'a87428', 'd6a848', 'f2d684', 'fffbe2'],
    wood: ['14090c', '2e1318', '521f24', '7c3530', 'aa5c42', 'dc9a6c'],
    hide: ['0f0c14', '201a28', '352c40', '51455e', '776a82', 'aa9cb0'],
    plume: ['15101e', '2a2038', '463656', '6a5480', '9880ac', 'd0bcdc'],
});
const K = F.kit(m), { P, at, limb, tube } = K, beam = F.beam(K);
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 15, 0]);

// ── El cuerpo: una caja de laúd, echada hacia atrás, con la boca en el pecho ─
at('body', 'yoke', [0, 18.4, -2.4], [8, 3, 5], 'copper', 'gold', { sheet: 'body', shade: 0 });
at('body', 'keel', [0, 15.4, 1.4], [5, 6, 9], 'husk', 'wood', { sheet: 'body', shade: -0.12 });
m.bone('torso', 'body', [0, 16, 0], [26, 0, 0]);
tube('torso', 'torso', [0, 16, -6], 8, 12, 'husk', 'wood', { sheet: 'body', shade: 0, share: 2 });
tube('torso', 'chest_ring', [0, 16, -6.6], 9, 2, 'copper', 'gold', { sheet: 'body', shade: 0, share: 2 });
tube('torso', 'waist_ring', [0, 16, 1], 9, 1, 'copper', 'gold', { sheet: 'body', shade: 0, share: 2 });
tube('torso', 'rump', [0, 16, 5.6], 6, 3, 'wrinkle', 'hide', { sheet: 'body', shade: 0, share: 2 });
F.hole(m, 'torso', 'heart', [0, 14.2, -6.7], 2.8);
// Las plumas de la rabadilla, debajo de la lira
m.bone('rump', 'body', [0, 13.6, 5.4]);
[[-20, 0], [0, 0.3], [20, 0]].forEach(([turn, up], i) => m.plate('rump', `rump_${i + 1}`, [-1.5, 13.2 + up, 4.4], [3, 1, 10 - (i % 2 ? 0 : 2)], 'feather', { r: [24, turn, 0], o: [0, 13.6, 4.4], sheet: 'wing', opt: P('plume', -0.2, { flow: 'z', tip: 1 }) }));

// ── El cuello y la cabeza: la voluta de un arpa, y el pico, una púa ──────────
const NECK = [[58, 0], [102, 0], [88, 0], [46, 0], [0, 0]], NW = [6, 5, 5, 4, 4];
const neck = serpiente.build(m, { name: 'neck', parent: 'body', from: [0, 18.6, -4.4], sign: -1, len: 2.9, rest: NECK, draw: (i, b, [x, y, z], L) => {
    at(b, b, [x, y, z - L / 2], [NW[i], NW[i], 4], 'wrinkle', 'hide', { sheet: 'neck', i: 0.1, shade: -0.02 });
    at(b, b + '_ring', [x, y, z - L + 0.1], [NW[i] + 1, NW[i] + 1, 1], 'copper', 'gold', { sheet: 'neck', i: 0.1, shade: 0, more: { share: 1 } });
} });
const H = neck.end;
m.bone('head', neck.last, H.slice());
at('head', 'skull', [0, H[1] + 0.4, H[2] - 1.4], [5, 5, 5], 'husk', 'wood', { sheet: 'head', shade: 0.06 });
at('head', 'brow', [0, H[1] + 2.8, H[2] - 2], [3, 1, 6], 'copper', 'gold', { sheet: 'head', shade: 0 });
at('head', 'beak', [0, H[1] + 0.5, H[2] - 5.4], [4, 3, 4], 'beak', 'horn', { sheet: 'head', i: 0.15, r: [-4, 0, 0], shade: -0.1 });
at('head', 'beak_mid', [0, H[1] + 0.2, H[2] - 8.6], [3, 2, 4], 'beak', 'horn', { sheet: 'head', i: 0.1, r: [-8, 0, 0], shade: 0 });
at('head', 'beak_tip', [0, H[1] - 0.4, H[2] - 11.6], [1, 2, 4], 'beak', 'horn', { sheet: 'head', i: 0.05, r: [-13, 0, 0], shade: 0.1 });
m.bone('jaw', 'head', [0, H[1] - 1, H[2] - 3.4]);
at('jaw', 'jaw', [0, H[1] - 1.3, H[2] - 5.4], [3, 1, 4], 'beak', 'horn', { sheet: 'head', shade: -0.2 });
at('jaw', 'jaw_tip', [0, H[1] - 1.4, H[2] - 8.4], [1, 1, 4], 'beak', 'horn', { sheet: 'head', shade: -0.08 });
m.bone('right_port', 'head', [2.6, H[1] + 0.9, H[2] - 1.8], [0, -90, 0]);
F.hole(m, 'right_port', 'right_hole', [2.6, H[1] + 0.9, H[2] - 1.8], 1.9);
m.bone('scroll', 'head', [0, H[1] + 2.4, H[2] + 0.4]);
{
    const C = [H[1] + 5.2, H[2] + 1.8], pts = Array.from({ length: 10 }, (_, k) => { const a = (-118 + k * 52) * Math.PI / 180, r = 4.3 - k * 0.37; return [C[0] + Math.sin(a) * r, C[1] + Math.cos(a) * r]; });
    for (let k = 0; k < 9; k++) beam('scroll', `scroll_${k + 1}`, 'yz', 0, pts[k], pts[k + 1], [k < 5 ? 2 : 1, k < 5 ? 3 : 2], 'copper', 'gold', { sheet: 'head', i: 0.06 + 0.02 * (k % 2), shade: 0 + k * 0.01, more: 1 });
    at('scroll', 'scroll_gem', [0, C[0], C[1]], [3, 1, 1], 'bone', 'horn', { sheet: 'small', i: -0.1, shade: 0.1 });
}

// ── Las alas: un arpa cada una, tumbada y abierta. El brazo va hacia fuera y las cuerdas hacia atrás ─
const Y = 19, WX = 5.2;
m.bone('right_wing', 'body', [4, Y, -2.4]);
at('right_wing', 'shoulder', [4.4, Y, -2.4], [3, 3, 4], 'copper', 'gold', { sheet: 'wing', shade: 0 });
beam('right_wing', 'pillar', 'xz', Y, [WX, -3.4], [WX, 12.4], [2, 2], 'copper', 'gold', { sheet: 'wing', shade: 0 });
at('right_wing', 'pillar_foot', [WX, Y, 12.6], [4, 3, 3], 'copper', 'gold', { sheet: 'wing', shade: 0 });
at('right_wing', 'pillar_ring', [WX, Y, 5], [3, 3, 1], 'husk', 'wood', { sheet: 'wing', shade: 0.06 });
const ARC = [[WX - 0.4, -3.6], [9.4, -7.2], [14.6, -7.8], [19, -5.2], [22.4, -1.2]];
ARC.slice(1).forEach((p, i) => beam('right_wing', `yoke_${i + 1}`, 'xz', Y, ARC[i], p, [3, 2], 'copper', 'gold', { sheet: 'wing', i: 0.04 * (i % 2), shade: 0 }));
const A = [WX, 13], B = [22.4, -1.6], low = x => A[1] + (x - A[0]) * (B[1] - A[1]) / (B[0] - A[0]), high = x => { const k = ARC.findIndex(p => p[0] >= x), [a, b] = [ARC[k - 1], ARC[k]]; return a[1] + (x - a[0]) * (b[1] - a[1]) / (b[0] - a[0]); };
beam('right_wing', 'box', 'xz', Y, A, B, [3, 3], 'husk', 'wood', { sheet: 'wing', shade: 0.02 });
beam('right_wing', 'box_trim', 'xz', Y + 0.1, [A[0] - 0.4, A[1] - 0.5], [B[0] - 1, B[1] - 0.5], [1, 3], 'copper', 'gold', { sheet: 'wing', i: -0.1, shade: 0, more: -2 });
for (let i = 0; i < 6; i++) {
    const x = 8.2 + i * 2.1, z0 = high(x) + 0.6, z1 = low(x) - 0.4, len = z1 - z0;
    m.flat('right_wing', `cord_${i + 1}`, [x - 0.25, Y - 0.25, z0], [0.5, 0.5, len], 'bone', { sheet: 'light', opt: P('horn', 0.1) });
    at('right_wing', `peg_${i + 1}`, [x, Y + 1.4, high(x) + 0.1], [1, 2, 1], 'bone', 'horn', { i: 0.05, shade: 0.06, more: { share: 2 } });
    const s = `right_string_${i + 1}`;
    m.bone(s, 'right_wing', [x, Y, z0 + len / 2]);
    m.flat(s, s, [x - 0.45, Y - 0.45, z0 + 0.3], [0.9, 0.9, len - 0.6], 'light', { sheet: 'light', opt: P('light', 0, { glow: true }) });
}
// Las plumas que cuelgan de la caja
for (let i = 0; i < 6; i++) {
    const k = (i + 0.5) / 6, x = A[0] + (B[0] - A[0]) * k, z = A[1] + (B[1] - A[1]) * k, b = `right_plume_${i + 1}`, turn = 14 + i * 9;
    m.bone(b, 'right_wing', [x, Y, z], [0, turn, 0]);
    m.plate(b, b, [x - 2, Y - 0.6 + (i % 2) * 0.3, z + 0.4], [4, 1, [6, 7, 8, 9, 8, 7][i]], 'feather', { sheet: 'wing', opt: P('plume', i % 2 ? -0.14 : -0.24, { flow: 'z', tip: 1 }) });
}
// La punta: tres púas largas
m.bone('right_wing_tip', 'right_wing', [22.2, Y, -1.4]);
at('right_wing_tip', 'wrist', [22.4, Y, -1.4], [4, 3, 4], 'copper', 'gold', { sheet: 'wing', r: [0, 45, 0], shade: 0 });
[[82, 11], [56, 12], [30, 10]].forEach(([turn, len], i) => {
    const b = `right_quill_${i + 1}`, [x, z] = [22.4, -1.4], y = Y + 0.3 - i * 0.3;
    m.bone(b, 'right_wing_tip', [x, Y, z], [0, turn, 0]);
    at(b, b, [x, y, z + len / 2 + 0.6], [3, 1, len], 'beak', 'horn', { sheet: 'wing', shade: -0.1 });
    at(b, b + '_tip', [x, y, z + len + 2], [1, 1, 4], 'beak', 'horn', { sheet: 'wing', i: -0.05, shade: 0.1 });
    at(b, b + '_band', [x, y, z + 3.4], [4, 1, 1], 'husk', 'wood', { sheet: 'wing', i: -0.2, shade: 0.04 });
});

// ── La cola: una lira de pie ─────────────────────────────────────────────────
const TZ = 6.6, TY = 16;
m.bone('tail', 'body', [0, TY, TZ - 1], [32, 0, 0]);
at('tail', 'lyre_foot', [0, TY + 1.4, TZ], [5, 4, 3], 'copper', 'gold', { sheet: 'tail', shade: 0 });
at('tail', 'lyre_heart', [0, TY + 3.2, TZ], [7, 2, 2], 'husk', 'wood', { sheet: 'tail', shade: 0.02 });
m.bone('right_horn', 'tail', [2.4, TY + 3, TZ]);
const HORN = [[2.4, TY + 2.6], [5.6, TY + 5.4], [6.2, TY + 9.4], [4.6, TY + 13], [5.2, TY + 16], [8, TY + 17.2], [9.4, TY + 15.4]];
HORN.slice(1).forEach((p, i) => beam('right_horn', `horn_${i + 1}`, 'xy', TZ, HORN[i], p, [i < 3 ? 2 : i < 5 ? 2 : 1, 2], 'copper', 'gold', { sheet: 'tail', i: 0.04 * (i % 2), shade: 0 + 0.02 * i }));
at('tail', 'lyre_bar', [0, TY + 13.4, TZ], [11, 1, 2], 'husk', 'wood', { sheet: 'tail', i: 0.1, shade: 0.08 });
for (let i = 0; i < 5; i++) {
    const x = (i - 2) * 1.5, b = `lyre_${i + 1}`;
    m.flat('tail', `lyre_cord_${i + 1}`, [x - 0.25, TY + 3.6, TZ - 0.25], [0.5, 9.8, 0.5], 'bone', { sheet: 'light', opt: P('horn', 0.1) });
    m.bone(b, 'tail', [x, TY + 8.4, TZ]);
    m.flat(b, b, [x - 0.45, TY + 4.4, TZ - 0.45], [0.9, 8.4, 0.9], 'light', { sheet: 'light', opt: P('light', 0, { glow: true }) });
}

// ── Las patas: largas, de ave, con botas de latón ────────────────────────────
{
    const p = 'back_right', x = 3.8;
    m.bone(`${p}_leg`, 'body', [3.2, 14, 1.4]);
    limb(`${p}_leg`, `${p}_thigh`, [3.5, 12.2, -0.6], [4, 7, 5], { r: [44, 0, 0], i: 0.1, shade: 0 });
    m.bone(`${p}_shin`, `${p}_leg`, [x, 10.6, -2.6]);
    limb(`${p}_shin`, `${p}_drum`, [x, 9.2, 0], [3, 3, 7], { r: [27, 0, 0], i: 0.1, shade: -0.06 });
    m.bone(`${p}_foot`, `${p}_shin`, [x, 7.6, 2.8]);
    at(`${p}_foot`, `${p}_cannon`, [x, 4.6, 1.5], [2, 7, 2], 'copper', 'brass', { sheet: 'limb', r: [24, 0, 0], shade: -0.1 });
    at(`${p}_foot`, `${p}_hock`, [x, 7.4, 2.8], [3, 3, 3], 'copper', 'gold', { sheet: 'limb', r: [24, 0, 0], i: 0.1, shade: 0 });
    m.bone(`${p}_hoof`, `${p}_foot`, [x, 1.6, 0]);
    at(`${p}_hoof`, `${p}_ankle`, [x, 1.5, 0], [3, 3, 3], 'copper', 'brass', { sheet: 'limb', i: 0.1, shade: -0.06 });
    [[-26, 4], [0, 5], [26, 4], [180, 2]].forEach(([turn, len], i) => {
        const r = [0, turn, 0], o = [x, 1, 0], k = 1.2 + len / 2;
        at(`${p}_hoof`, `${p}_toe_${i + 1}`, [x, 1, -k], [2, 2, len], 'copper', 'brass', { sheet: 'limb', r, o, i: 0.05 * (i % 2), shade: -0.04 });
        at(`${p}_hoof`, `${p}_talon_${i + 1}`, [x, 1, -k - len / 2 - 0.6], [1, 2, 3], 'beak', 'horn', { r, o, i: 0.1, shade: -0.06, more: { share: 2 } });
    });
}
m.mirror();

const used = m.pack([/^wing$/, /^(body|tail)$/, /^(head|neck)$/, /^limb$/, /^(small|light)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./flute_harp_mueve')(m, { NECK });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
