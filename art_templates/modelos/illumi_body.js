// Illumi, como en la serie: alto y delgado, el pelo negro y liso hasta los muslos, la frente despejada y unos ojos enormes sin brillo. Chaleco verde corto de cuello alto, con cordones crema y mangas
// abullonadas; una faja crema, pantalón ceñido y zapatos planos. Los botones de oro son las cabezas de sus agujas: de ahí las saca.
'use strict';
const { Model } = require('./taller');
const m = new Model('illumi_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, lock, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { top: 'cloth', puff: 'cloth', pants: 'cloth', cream: 'cloth', shoe: 'husk', pin: 'gold' });
m.paint = {
    skin: ramp('f0dfd4', { dark: 0.44, light: 1.08 }), hair: ['09080e', '100e17', '181622', '211e2d', '2c283b', '3b364d'], top: ramp('23705f', { dark: 0.3 }), puff: ramp('3f9f7e', { dark: 0.34 }), pants: ramp('2b7d70', { dark: 0.32 }), cream: ramp('e6dca0', { dark: 0.42, light: 1.14 }), shoe: ramp('1c5a46', { dark: 0.3 }), pin: ramp('e6b93a', { dark: 0.36, light: 1.3 }),
    dark: ['08070c', '0e0c14', '15121d', '1d1928', '272234'], white: ['c2c4cc', 'd8dae0', 'eceef2', 'f8f9fb', 'ffffff'], maw: ['2a0a14', '4a1424', '6e2236', '94384c', 'b85466'], lip: ['8a5c5e', 'a87674', 'c4928c', 'd8aca4', 'e8c6be'], nail: ['8a7068', 'aa8e84', 'c8aea2', 'e0cabe', 'f2e2d8'],
    eye: ['050408', '08070c', '0e0c14', '15121d', '1d1928'], steel: ['6a7480', '8a96a2', 'aab6c0', 'ccd6de', 'eef4f8'], gold: ['8a6412', 'b4861e', 'd8a82e', 'f2cc50', 'ffe88c'], glow: ramp('9b30ff'),
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
skeleton({
    hip: [3.3, 36, 0], knee: [3.7, 20.8, -0.5], ankle: [3.9, 5.2, 0.8], chest: 41.6, neck: [0, 51, 0], jaw: [0, 53.6, 0],
    shoulder: [7.4, 48, 0], elbow: [9, 38.4, 0.2], wrist: [9.9, 29.6, -0.8], index: [10.3, 25.8, -2.2], fingers: [10.3, 25.8, -0.2], thumb: [9.4, 28.2, -2.6],
});
// El pelo cae en tres cortinas de tres tramos: lo mueve mane, en jefe.js
const MANE = { mane: 0, right_mane: 1, left_mane: -1 };
for (const [n, k] of Object.entries(MANE)) { m.bone(n, 'head', [3.6 * k, 58, 4]); m.bone(n + '_mid', n, [5.4 * k, 46, 6.2]); m.bone(n + '_tip', n + '_mid', [5.6 * k, 35, 6.6]); }

// ── Las piernas: pantalón ceñido, calcetín crema y zapato plano con su botón ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', y = [0, -k * 6, 0];
    limb(T, 'thigh', at([3.4, 37, 0.1]), at([3.7, 20, -0.4]), 6, 7, 'pants'); limb(T, 'thigh_out', at([4.6, 34.8, 0.2]), at([4.5, 24.6, -0.1]), 4, 6, 'pants', tan(0.05)); limb(T, 'fold', at([2, 34.4, -3.4]), at([5, 31.4, -3.5]), 1, 1, 'pants', tan(-0.14)); limb(T, 'fold', at([5.2, 23.6, -3.4]), at([2.6, 21.8, -3.5]), 1, 1, 'pants', tan(-0.16));
    cube(T, 'knee', at([3.7, 20.8, -0.7]), [5, 4, 6], 'pants', [0, 0, 0], tan(0.05));
    limb(S, 'shin', at([3.7, 21.4, -0.3]), at([3.9, 9.4, 0.6]), 5, 6, 'pants', tan(-0.02)); limb(S, 'calf', at([4, 18.6, 1.6]), at([4.1, 12, 1.5]), 4, 5, 'pants', tan(0.03)); limb(S, 'fold', at([5, 19, -3]), at([2.6, 16.6, -2.7]), 1, 1, 'pants', tan(-0.15));
    cube(S, 'gather', at([3.9, 10.4, 0.7]), [6, 2, 7], 'pants', [0, 0, 0], tan(0.06)); cube(S, 'band', at([3.9, 8.9, 0.8]), [5, 1, 6], 'pants', [0, 0, 0], tan(-0.2)); limb(S, 'sock', at([3.9, 9, 0.8]), at([3.9, 3.8, 0.8]), 4, 5, 'cream', tan(-0.04));
    cube(F, 'sole', at([4, 0.5, -1.4]), [5, 1, 12], 'shoe', y, tan(-0.26)); cube(F, 'heel', at([3.9, 2.2, 2.2]), [5, 3, 5], 'shoe', y); cube(F, 'vamp', at([4.2, 1.9, -3]), [5, 2, 6], 'shoe', [6, -k * 6, 0], tan(0.05)); cube(F, 'toe', at([4.5, 1.5, -7]), [4, 2, 3], 'shoe', [4, -k * 6, 0], tan(0.08));
    cube(F, 'tongue', at([4, 3.5, -1.7]), [4, 1, 3], 'cream', [20, -k * 6, 0], tan(-0.06)); cube(F, 'button', at([4.2, 3.2, -4.2]), [2, 1, 2], 'pin', [8, -k * 6, 0]);
});

// ── La cadera y la faja, enrollada desde las costillas ───────────────────────
cube('body', 'pelvis', [0, 35.6, 0.2], [11, 5, 7], 'pants', [0, 0, 0], tan(-0.03)); cube('body', 'seat', [0, 34.6, 2], [9, 4, 5], 'pants', [0, 0, 0], tan(-0.06)); cube('body', 'belt', [0, 38, 0.1], [10, 1, 7], 'pants', [0, 0, 0], tan(-0.2));
cube('body', 'sash', [0, 40.4, 0.1], [9, 5, 6], 'cream', [0, 0, 0], tan(-0.06)); cube('body', 'sash_low', [0, 39, 0.1], [10, 2, 7], 'cream', [0, 0, 3], tan(0.02)); cube('body', 'sash_mid', [0, 41, 0.1], [9, 1, 7], 'cream', [0, 0, -5], tan(0.05)); cube('body', 'sash_high', [0, 42.6, 0.1], [10, 1, 7], 'cream', [0, 0, 3], tan(0.01));
limb('body', 'sash_fold', [-4.4, 41.8, -3.6], [4.2, 39.4, -3.6], 1, 1, 'cream', tan(-0.2)); limb('body', 'sash_fold', [4.4, 42.2, -3.5], [-1.6, 40.6, -3.7], 1, 1, 'cream', tan(-0.14));

// ── El chaleco: corto, con ribete crema, los cordones cruzados y sus agujas ──
cube('chest', 'ribs', [0, 47, 0.1], [12, 8, 7], 'top', [0, 0, 0], tan(-0.04)); cube('chest', 'yoke', [0, 50.2, 0.2], [12, 2, 6], 'top', [0, 0, 0], tan(0.05)); cube('chest', 'back', [0, 47.2, 3.4], [12, 7, 2], 'top', [-3, 0, 0], tan(-0.02)); cube('chest', 'hem_back', [0, 43.4, 3.2], [12, 1, 2], 'cream');
cube('chest', 'placket', [0, 47.2, -3.4], [3, 7, 2], 'puff', [5, 0, 0], tan(-0.06)); cube('chest', 'neck', [0, 52.6, 0.1], [4, 5, 4], 'skin', [0, 0, 0], tan(-0.1));
sides((n, k, at) => {
    cube('chest', 'pec', at([3.9, 47.6, -3.4]), [5, 6, 2], 'top', [5, k * 6, 0], tan(0.05)); cube('chest', 'lat', at([5.6, 45.6, 0.2]), [2, 4, 7], 'top', [0, 0, -k * 8], tan(-0.05)); cube('chest', 'point', at([3.2, 43.9, -3.4]), [5, 2, 2], 'top', [3, k * 4, -k * 12], tan(0.02)); cube('chest', 'hem', at([3.2, 43, -3.5]), [6, 1, 2], 'cream', [3, k * 4, -k * 12], tan(0.02)); cube('chest', 'hem_side', at([5.7, 43.5, 0]), [2, 1, 7], 'cream');
    limb('chest', 'edge', at([1.6, 51, -3.9]), at([1.6, 43.4, -4.5]), 1, 1, 'cream', tan(0.04));
    for (let i = 0; i < 4; i++) { const y = 50.6 - i * 1.9; limb('chest', 'lace', at([1.3, y, -4.5 - i * 0.14]), at([-1.3, y - 1.9, -4.64 - i * 0.14]), 0.5, 0.4, 'cream', { flat: true, opt: { shade: k > 0 ? 0.06 : -0.08 } }); }
    for (const [x, y] of [[4.5, 49.8], [4.3, 47.2], [3.9, 44.8]]) { cube('chest', 'button', at([x, y, -4.8]), [2, 2, 1], 'pin', [4, k * 6, 0], tan(0.02)); spot('chest', 'shine', at([x - 0.35 * k, y + 0.4, -5.35]), [0.8, 0.7, 0.3], 'gold', [4, k * 6, 0], tan(0.3)); } // cada botón, la cabeza de una aguja
    // El cuello alto, abierto por delante
    cube('chest', 'collar', at([3.1, 52, 0.4]), [1, 3, 6], 'top', [0, 0, -k * 8], tan(0.04)); cube('chest', 'collar_front', at([2.5, 51.8, -2.6]), [2, 3, 1], 'top', [0, -k * 26, -k * 6], tan(0.07)); cube('chest', 'collar_trim', at([3.3, 53.7, 0.4]), [1, 1, 6], 'cream', [0, 0, -k * 8]); cube('chest', 'collar_trim', at([2.6, 53.5, -2.7]), [2, 1, 1], 'cream', [0, -k * 26, -k * 6]); cube('chest', 'collar_pin', at([2.5, 52, -3.3]), [1, 1, 1], 'pin', [0, -k * 26, 0], tan(0.06));
});
cube('chest', 'collar_back', [0, 52.2, 3.2], [6, 3, 1], 'top', [0, 0, 0], tan(0.02)); cube('chest', 'collar_trim', [0, 53.8, 3.2], [6, 1, 1], 'cream');

// ── Los brazos: la manga abullonada hasta medio brazo; el resto, al aire ─────
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    for (const [size, sh] of [[[4, 8, 5], 0.06], [[6, 7, 6], 0], [[8, 4, 5], 0.03], [[5, 4, 8], 0.02]]) cube(A, 'balloon', at([8.4, 47.4, 0]), size, 'puff', [0, 0, -k * 12], tan(sh)); limb(A, 'sleeve', at([8.4, 46, 0]), at([8.8, 43.2, 0.1]), 5, 6, 'puff', tan(-0.07));
    for (const [z, x] of [[-3.2, 7.6], [-3.1, 9.4], [3.2, 8.6]]) limb(A, 'pleat', at([x, 48.4, z]), at([8.7 + (x - 8.6) * 0.5, 44, z * 0.9]), 1, 1, 'puff', tan(-0.14));
    limb(A, 'cuff', at([8.8, 43.8, 0.1]), at([8.9, 42.6, 0.1]), 5, 6, 'cream'); limb(A, 'arm', at([8.6, 43.4, 0]), at([9, 37.8, 0.2]), 4, 5, 'skin', tan(-0.05)); limb(A, 'biceps', at([8.7, 42.4, -0.8]), at([8.9, 39.6, -0.6]), 4, 4, 'skin', tan(0.02));
    cube(B, 'elbow', at([9, 38.2, 0.4]), [4, 3, 4], 'skin', [0, 0, 0], tan(-0.03)); limb(B, 'forearm', at([9, 39, 0.2]), at([9.5, 33, -0.5]), 4, 5, 'skin'); limb(B, 'brawn', at([10, 37.6, -0.4]), at([10, 34, -0.6]), 3, 4, 'skin', tan(0.04)); limb(B, 'forearm_low', at([9.5, 34, -0.4]), at([9.9, 29.6, -0.8]), 3, 4, 'skin', tan(-0.02));
    hand(n, { long: 7, wide: 5, claw: 0.9 });
});

// ── La cabeza: cara larga y quieta, y los ojos enormes, negros y sin una luz ──
const EYE = 56.9;
cube('head', 'skull', [0, 58, 0.2], [8, 8, 8], 'skin'); cube('head', 'muzzle', [0, 54.3, -1.8], [6, 3, 4], 'skin', [0, 0, 0], tan(-0.01)); cube('jaw', 'chin', [0, 52.9, -2.2], [3, 2, 4], 'skin', [-4, 0, 0], tan(-0.02)); cube('jaw', 'jawbone', [0, 53.4, 0], [6, 2, 5], 'skin', [0, 0, 0], tan(-0.08));
cube('head', 'mouth', [0, 53.8, -1.8], [3, 1, 3], 'maw'); limb('head', 'nose', [0, 57.4, -3.9], [0, 55, -4.6], 1, 1, 'skin', tan(0.07)); spot('head', 'lips', [0, 53.8, -3.95], [2, 0.35, 1], 'lip', [0, 0, 0], tan(-0.25));
sides((n, k, at) => {
    cube('head', 'ear', at([4.4, 57, 0.8]), [1, 3, 2], 'skin', [0, k * 14, 0], tan(-0.05));
    spot('head', 'white', at([2.3, EYE, -3.8]), [3, 2.1, 1], 'white', [0, 0, k * 5], tan(-0.04)); spot('head', 'iris', at([2.2, EYE + 0.05, -4]), [1.5, 1.9, 1], 'eye'); spot('head', 'iris_wide', at([2.2, EYE + 0.05, -3.98]), [1.8, 1.3, 1], 'eye');
    spot('head', 'lid', at([2.35, EYE + 1.15, -4.1]), [3.3, 0.4, 1], 'dark', [0, 0, k * 5]); spot('head', 'lash', at([3.95, EYE + 1.1, -3.85]), [0.6, 0.5, 1], 'dark', [0, 0, k * 20]); spot('head', 'under', at([2.4, EYE - 1.15, -3.95]), [2.2, 0.22, 1], 'dark', [0, 0, k * 4], tan(0.3));
    spot('head', 'brow', at([2.5, EYE + 2.9, -3.85]), [2.7, 0.35, 1], 'dark', [0, 0, k * 2], tan(0.1));
});

// ── El pelo: peinado hacia atrás, liso y pesado ──────────────────────────────
cube('head', 'scalp', [0, 62, 0.6], [8, 2, 8], 'hair', [0, 0, 0], tan(-0.02)); cube('head', 'crown_wide', [0, 62.9, 0.9], [7, 1, 7], 'hair', [0, 0, 0], tan(0.02)); cube('head', 'crown', [0, 63.3, 1.1], [5, 2, 5], 'hair', [0, 0, 0], tan(0.06)); cube('head', 'scalp_back', [0, 58.4, 4], [9, 9, 2], 'hair', [0, 0, 0], tan(-0.08)); cube('head', 'hairline', [0, 61.7, -3.6], [7, 1, 1], 'hair', [0, 0, 0], tan(0.04));
for (const [x, b, w, sh] of [[0.2, 0.5, 3, 0.1], [2.1, 2.2, 2, 0.03], [-1.8, -2, 2, 0.06]]) limb('head', 'comb', [x, 62, -3.9], [b, 63.6, 1.4], w, 1, 'hair', tan(sh)); // los surcos del peine
sides((n, k, at) => {
    cube('head', 'temple', at([4.1, 60.3, 0.6]), [1, 4, 7], 'hair', [0, 0, 0], tan(-0.03)); cube('head', 'temple_front', at([3.9, 61, -2.8]), [1, 2, 2], 'hair', [0, 0, 0], tan(0.02)); limb('head', 'behind_ear', at([4, 60.4, 1.6]), at([4.4, 53.6, 3.8]), 2, 4, 'hair', tan(-0.05)); limb('head', 'swept', at([3.5, 61.6, -2.6]), at([4.6, 58.8, 3]), 1, 2, 'hair', tan(0.07));
});
lock('head', [[-1.6, 62, -3.9], [-2.9, 61.6, -5], [-4.7, 58.8, -4.7], [-4.9, 55.4, -4.2]], 2, 'hair', 0.06, 1); // el mechón suelto de la frente
// Las cortinas: cada mechón, de la coronilla a la punta. bones: el tramo del que cuelga cada trozo
const strand = (n, w, sh, [a, b, c, d]) => { const o = s => ({ opt: { shade: sh + s, share: 6 } }); limb(n, 'strand', a, b.map((v, i) => v + (b[i] - a[i]) * 0.1), w, 2, 'hair', o(0)); limb(n + '_mid', 'strand', b, c.map((v, i) => v + (c[i] - b[i]) * 0.1), w, 2, 'hair', o(0.02)); limb(n + '_tip', 'strand', c, [(c[0] + d[0]) / 2, (c[1] + d[1]) / 2 - 0.5, (c[2] + d[2]) / 2], w, 2, 'hair', o(0.03)); limb(n + '_tip', 'strand', [(c[0] + d[0]) / 2, (c[1] + d[1]) / 2, (c[2] + d[2]) / 2], d, Math.max(1, w - 2), 1, 'hair', o(0.07)); };
for (const [w, sh, ...p] of [[4, -0.1, [-1.8, 60, 4.2], [-2.2, 46, 6], [-2.2, 35, 6.4], [-1.6, 27.6, 6.6]], [4, 0.02, [1.8, 60, 4.2], [2, 46, 6], [2, 35, 6.4], [2.6, 28.8, 6.6]], [3, 0.16, [0, 60.6, 4.8], [-0.2, 46, 7], [-0.1, 35, 7.3], [-0.4, 26, 7.2]]]) strand('mane', w, sh, p);
sides((n, k, at) => { for (const [w, sh, ...p] of [[4, -0.06, [3.2, 59.6, 4.2], [5, 46, 6], [5, 35, 6.4], [4.4, 28.4 + k * 0.6, 6.6]], [3, 0.08, [4, 59, 3.6], [6.8, 46, 5.6], [6.9, 35, 6], [6.2, 30 - k * 0.8, 6.2]], [3, 0.2, [2.6, 60, 4.9], [3.6, 46, 7], [3.7, 35, 7.2], [3.4, 27 - k * 0.5, 7.2]]]) strand(n + '_mane', w, sh, p.map(at)); });

// ── Las agujas: con cabeza de oro, una entre cada dos dedos ──────────────────
const F = require('./abanico'), needles = ['right', 'left'].map(side => F.of(m, { side, name: 'needles', many: 4, gap: 1.3, shown: side === 'right' ? [0, 1, 2] : [0, 0, 1], draw: (bone, [x, y, z]) => {
    limb(bone, 'needle', [x, y + 2.4, z], [x, y - 7, z], 0.5, 0.5, 'steel', { flat: true }); m.flat(bone, bone + '_head', [x - 0.9, y + 1.8, z - 0.9], [1.8, 1.8, 1.8], 'light', { sheet: 'light', opt: { paint: 'gold', shade: 0.05 } });
} }));

m.pack([/^skin$/, /^hair$/, /^(top|puff)$/, /^(pants|cream)$/, /^shoe$/, /^(maw|pin)$/, /^light$/, /./]);
require('./illumi_body_mueve')(m, { needles });
m.save(process.argv[2]);
