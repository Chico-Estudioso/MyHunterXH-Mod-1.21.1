// Uvogin, como en la serie: el más grande de todos. Piel curtida y vello en brazos y pecho, melena gris de púas echada hacia atrás, patillas, cejas gordas, falda y polainas de
// piel de oso, pantalón corto con dos rayas y, en los riñones, la araña con el 11.
// 32 px son un bloque. Los siete huesos se llaman como los de nen_npc, pero están en su sitio de él: es mucho más ancho que una persona.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas'), s = require('./serpiente');
const m = new Model('uvogin_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const RAD = Math.PI / 180;
m.paint = {
    skin: ['341c12', '54311f', '77492c', '976039', 'b47c4e', 'd19c6c'],
    hair: ['0f1011', '1a1c1d', '292c2d', '3b3f40', '53585a', '787e7f'],
    pelt: ['120e07', '20190c', '33290f', '473a1a', '62522a', '83703f'],
    navy: ['0d1217', '172028', '23303b', '32434f', '465965', '64798a'],
    shoe: ['211f15', '343124', '4c4836', '666148', '817b5d', 'a09a78'],
    maw: ['0a0204', '1a0508', '340a10', '561420', '7a2430'],
    ivory: ['8e8672', 'b4ac96', 'd6cfbb', 'ece7d8', 'fbf9f1'],
    dark: ['070608', '0c0a0e', '141118', '1e1a22', '2a2630'],
    fuzz: ['140d0a', '1e1410', '2a1d17', '382820', '48362b'],
    ink: ['0c0716', '150c26', '201338', '2e1c4c', '402a66'],
    glow: ['ffd050', 'ffe48a', 'fff4c4', 'ffffff'],
    eye: ['b8b8b0', 'd8d8d2', 'eeeeea', 'fafaf8', 'ffffff'],
};
const rnd = i => { const v = Math.sin(i * 127.1 + 9.1) * 43758.5453; return v - Math.floor(v); };
const mir = (v, k) => [v[0] * k, v[1], v[2]];
const UP = 5, LOW = /_(leg|shin|foot)$/, lift = (bone, v) => LOW.test(bone) ? v : [v[0], v[1] + UP, v[2]];

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 38 + UP, 0]);
m.bone('head', 'body', [0, 63 + UP, 0]);
m.bone('jaw', 'head', [0, 68 + UP, 0.5]);
for (const [n, k] of [['right', 1], ['left', -1]]) {
    m.bone(n + '_arm', 'body', [14 * k, 58 + UP, 0]); m.bone(n + '_forearm', n + '_arm', [19 * k, 46 + UP, 0.4]); m.bone(n + '_hand', n + '_forearm', [20.4 * k, 32.6 + UP, -2.6]);
    m.bone(n + '_leg', 'root', [6.4 * k, 42, 0]); m.bone(n + '_shin', n + '_leg', [8.6 * k, 25, -0.6]); m.bone(n + '_foot', n + '_shin', [9.4 * k, 4, 0.8]);
    m.bone(n + '_pelt', 'body', [10 * k, 40 + UP, 0]);
}
m.bone('front_pelt', 'body', [0, 40 + UP, -6]); m.bone('back_pelt', 'body', [0, 40 + UP, 6]);
m.bone('mane_top', 'head', [0, 75 + UP, 0]); m.bone('mane_right', 'head', [5, 71 + UP, 1]); m.bone('mane_left', 'head', [-5, 71 + UP, 1]);
m.bone('mane_back', 'head', [0, 73 + UP, 5]); m.bone('mane_tail', 'mane_back', [0, 64 + UP, 11]);

// ── Las piezas ───────────────────────────────────────────────────────────────
let count = 0;
const MAT = { skin: 'stalk', hair: 'hair', pelt: 'burr', navy: 'cloth', shoe: 'cloth', maw: 'maw', ivory: 'bone', ink: 'light', dark: 'light', fuzz: 'light', eye: 'light' };
const id = name => `${name}_${++count}`;
const opts = (paint, o) => ({ ...o, sheet: o.sheet || paint, opt: { paint, ...o.opt } });
const cube = (bone, name, mid, size, paint, r = [0, 0, 0], o = {}) => { mid = lift(bone, mid); m.box(bone, id(name), mid.map((v, i) => v - size[i] / 2), size, o.mat || MAT[paint], { r, o: mid, ...opts(paint, o) }); };
const spot = (bone, name, mid, size, paint, r = [0, 0, 0], o = {}) => { mid = lift(bone, mid); m.flat(bone, id(name), mid.map((v, i) => v - size[i] / 2), size, 'light', { r, o: mid, ...opts(paint, { sheet: 'light', ...o }) }); };
const frame = (a, b) => { const v = c.less(b, a), L = c.far(v), q = v.map(x => -x / L), k = 1 / (1 + Math.max(q[1], -0.9999)), [x, , z] = q; return { L, r: s.euler([[1 - x * x * k, x, -x * z * k], [-x, q[1], -z], [-x * z * k, z, 1 - z * z * k]]) }; };
const limb = (bone, name, a, b, w, d, paint, o = {}) => { a = lift(bone, a); b = lift(bone, b); const f = frame(a, b), L = Math.max(1, Math.round(f.L)); m[o.flat ? 'flat' : 'box'](bone, id(name), [a[0] - w / 2, a[1] - L, a[2] - d / 2], [w, L, d], o.flat ? 'light' : o.mat || MAT[paint], { r: f.r, o: a, ...opts(paint, o), ...(o.flat ? { sheet: 'light' } : {}) }); };
const tan = shade => ({ opt: { shade } });

// ── Las piernas ──────────────────────────────────────────────────────────────
for (const [n, k] of [['right', 1], ['left', -1]]) {
    const at = v => mir(v, k), T = n + '_leg', S = n + '_shin', F = n + '_foot';
    limb(T, 'thigh', at([6.4, 43, 0]), at([8.6, 24, -0.8]), 11, 12, 'skin', tan(-0.02));
    limb(T, 'quad', at([8.8, 38, -5]), at([9.8, 26, -4.6]), 6, 4, 'skin', tan(0.05));
    limb(T, 'quad_in', at([4.6, 37, -4.6]), at([6, 27, -4.4]), 4, 4, 'skin', tan(0.02));
    limb(T, 'shorts', at([6.6, 44, 0]), at([8, 32, -0.4]), 13, 14, 'navy');
    for (const z of [-3, 0.6]) limb(T, 'stripe', at([13.1, 43, z]), at([14.3, 31.8, z - 0.4]), 1, 2, 'eye', { flat: true, opt: { shade: -0.14 } });
    cube(T, 'knee', at([8.7, 24.8, -4]), [7, 6, 5], 'skin', [8, 0, 0], tan(0.06));
    limb(S, 'shin', at([8.6, 26, -0.4]), at([9.4, 3, 1]), 9, 10, 'skin', tan(-0.05));
    limb(S, 'calf', at([9, 24, 2.8]), at([9.4, 16, 3]), 8, 6, 'skin', tan(-0.02));
    // Las polainas: un tubo de piel y mechones que caen, arriba y abajo
    limb(S, 'gaiter', at([9, 19.6, 0.4]), at([9.4, 5, 1]), 11, 12, 'pelt');
    for (let i = 0; i < 11; i++) {
        const a = i / 11 * 360 * RAD, sx = Math.sin(a), cz = Math.cos(a), up = rnd(i + 3), into = sx < -0.3 ? 0.86 : 1, p = [9 + sx * 5.4 * into, 20.6 + up * 2.2, 0.6 + cz * 5.8], q = [9.2 + sx * 6.6 * into, 12.4 - up * 1.4, 0.8 + cz * 7.2];
        limb(S, 'tuft', at(p), at(q), 4, 2, 'pelt', { opt: { shade: (i % 3 - 1) * 0.07, torn: 'down', share: 5 } });
        limb(S, 'tuft_low', at([9.2 + sx * 5.6 * into, 12.6 - up, 0.8 + cz * 6]), at([9.5 + sx * 6.8 * into, 3.4 + up * 1.8, 1 + cz * 7.2]), 4, 2, 'pelt', { opt: { shade: (i % 3 - 1) * 0.07 - 0.04, torn: 'down', share: 5 } });
    }
    cube(F, 'heel', at([9.4, 2.6, 2]), [9, 5, 9], 'shoe', [0, -k * 6, 0]);
    cube(F, 'foot', at([10.2, 2, -6]), [10, 4, 11], 'shoe', [0, -k * 10, 0], { opt: { shade: 0.05 } });
    cube(F, 'toe', at([11, 1.8, -11.6]), [8, 3, 4], 'shoe', [6, -k * 10, 0], { opt: { shade: 0.08 } });
}

// ── El tronco ────────────────────────────────────────────────────────────────
cube('body', 'pelvis', [0, 37, 0], [22, 9, 13], 'navy', [0, 0, 0], { opt: { shade: -0.05 } });
limb('body', 'waist', [0, 50, 0], [0, 38, 0], 18, 12, 'skin', tan(-0.05));
limb('body', 'chest', [0, 62, 0.6], [0, 53, 0.2], 28, 14, 'skin'); limb('body', 'ribs', [0, 54, 0.2], [0, 46, 0], 23, 13, 'skin', tan(-0.03));
for (const k of [1, -1]) {
    const at = v => mir(v, k);
    limb('body', 'lat', at([13, 58, 2]), at([7.4, 42, 1.6]), 5, 10, 'skin', tan(-0.05));
    limb('body', 'pec_top', at([7.4, 61.6, -4.8]), at([7, 55, -7.6]), 12, 4, 'skin', tan(0.05)); cube('body', 'pec', at([6.7, 54.4, -7]), [12, 6, 5], 'skin', [10, k * 7, -k * 5], tan(0.03));
    limb('body', 'trap', at([2.6, 65.6, 1.6]), at([14.4, 60, 1]), 8, 9, 'skin', tan(0.02));
    limb('body', 'collar', at([2, 61.8, -6.4]), at([12.6, 62, -5]), 2, 2, 'skin', tan(0.09));
    for (let i = 0; i < 3; i++) cube('body', 'abs', at([2.9, 48.4 - i * 3.7, -6 - (i === 1) * 0.3]), [5, 3, 3], 'skin', [0, k * 5, 0], tan(0.05 - i * 0.02));
    for (let i = 0; i < 3; i++) cube('body', 'oblique', at([7.6 - i * 0.3, 48.6 - i * 3, -5]), [4, 2, 3], 'skin', [0, k * 24, -k * 22], tan(0.01));
    cube('body', 'shoulder_blade', at([7.6, 56, 7.6]), [10, 11, 3], 'skin', [4, -k * 8, -k * 8], tan(0.03));
    limb('body', 'spine_muscle', at([2.8, 55, 6.4]), at([3, 40, 5.6]), 4, 3, 'skin', tan(0.02));
    // Vello del pecho
    for (let i = 0; i < 9; i++) { const x = 1.2 + (i % 5) * 2 + (i > 4) * 1, y = 58.6 - (i > 4) * 2.6 - rnd(i + 20) * 1.4 - (i % 5) * 0.3; limb('body', 'fuzz', at([x, y + 1, -8.7 + (y - 57) * 0.4]), at([x + 0.5, y - 0.6, -9.0 + (y - 57) * 0.4]), 1, 1, 'fuzz', { flat: true }); }
}
// La araña de la espalda, con su 11
{
    const Z = 7.6, ink = (name, a, b, w = 1) => limb('body', name, [...a, Z], [...b, Z], w, 1, 'ink', { flat: true });
    spot('body', 'spider', [0.6, 46.6, Z + 0.1], [6, 4, 1], 'ink'); spot('body', 'spider', [-3.8, 46.8, Z + 0.1], [3, 3, 1], 'ink');
    for (const k of [1, -1]) for (let i = 0; i < 4; i++) { const x = -3.4 + i * 1.9, out = [-7.6, -3.8, 2.6, 7.2][i]; ink('leg', [x, 46.6 + k * 1.6], [(x + out) / 2, 46.6 + k * 4.4]); ink('leg', [(x + out) / 2, 46.6 + k * 4.4], [out, 46.6 + k * (i % 3 ? 5.4 : 2.4)]); }
    for (const x of [-0.2, 1.8]) spot('body', 'eleven', [x, 46.6, Z + 0.4], [1, 3, 1], 'eye');
}
// La falda de piel: un cinturón de mechones y, debajo, los que cuelgan. Delante y detrás bajan en punta; por los lados se ve el pantalón
for (let i = 0; i < 28; i++) {
    const a = i / 28 * 360, sx = Math.sin(a * RAD), cz = Math.cos(a * RAD), side = Math.abs(sx), bone = side > 0.72 ? (sx > 0 ? 'right_pelt' : 'left_pelt') : cz < 0 ? 'front_pelt' : 'back_pelt';
    const low = 26 + side * side * 6 + rnd(i) * 2.4, mid = 33.8 + rnd(i + 9) * 1.4;
    limb(bone, 'skirt', [sx * 10, 41.4, cz * 6.6], [sx * 13.2, mid, cz * 9.4], 5, 2, 'pelt', { opt: { shade: (i % 3 - 1) * 0.06 + 0.04, torn: 'down', share: 5 } });
    limb(bone, 'skirt_low', [sx * 12.2, 36.4, cz * 8.4], [sx * 14.6, low, cz * 10.8], 5, 2, 'pelt', { opt: { shade: (i % 3 - 1) * 0.06 - 0.05, torn: 'down', share: 5 } });
}

// ── Los brazos ───────────────────────────────────────────────────────────────
for (const [n, k] of [['right', 1], ['left', -1]]) {
    const at = v => mir(v, k), A = n + '_arm', B = n + '_forearm', H = n + '_hand';
    cube(A, 'deltoid', at([16.6, 58, 0.2]), [11, 11, 12], 'skin', [0, 0, -k * 16], tan(0.04));
    limb(A, 'upper', at([17, 59, 0.2]), at([19, 45, 0.4]), 9, 10, 'skin', tan(-0.03));
    limb(A, 'biceps', at([17.6, 54.6, -3.4]), at([18.8, 46.6, -3]), 7, 5, 'skin', tan(0.05));
    limb(A, 'triceps', at([18, 55, 4]), at([19.2, 46, 3.6]), 7, 5, 'skin', tan(-0.02));
    limb(B, 'forearm', at([19, 47.4, 0.6]), at([20.4, 32, -2.6]), 9, 10, 'skin');
    limb(B, 'forearm_top', at([20.6, 46.8, -0.8]), at([21, 36.6, -2.8]), 8, 9, 'skin', tan(0.05));
    // Vello, por fuera y a contrapelo
    for (let i = 0; i < 7; i++) { const u = rnd(i + 50), y = 45 - i * 1.7, x = 25.3 - (45 - y) * 0.03, z = -4.6 + u * 6; limb(B, 'fuzz', at([x - 0.7, y, z]), at([x, y - 2, z - 0.8]), 1, 1, 'fuzz', { flat: true }); }
    for (let i = 0; i < 6; i++) { const y = 62 - i * 1.6 - (i > 3 ? 1.4 : 0), z = -3.6 + rnd(i + 70) * 7; limb(A, 'fuzz', at([i > 3 ? 21.1 : 21.2 + i * 0.2, y, z]), at([i > 3 ? 21.4 : 21.9 + i * 0.2, y - 2, z]), 1, 1, 'fuzz', { flat: true }); }
    // El puño: palma, cuatro dedos doblados y el pulgar por delante
    cube(H, 'palm', at([20.6, 28.8, -3.4]), [7, 8, 9], 'skin', [10, 0, 0], tan(-0.02));
    for (let i = 0; i < 4; i++) {
        const z = -7.4 + i * 2.35;
        cube(H, 'knuckle', at([21.8, 25.6 + (i % 3 === 0) * 0.4, z + 0.6]), [6, 3, 2], 'skin', [10, 0, k * 8], tan(0.06));
        cube(H, 'finger', at([17.4, 27.4, z + 0.2]), [2, 5, 2], 'skin', [10, 0, 0], tan(-0.06));
    }
    limb(H, 'thumb', at([18.6, 31, -8]), at([17.4, 26.4, -8.6]), 3, 3, 'skin', tan(0.04));
}

// ── La cabeza ────────────────────────────────────────────────────────────────
limb('head', 'neck', [0, 68, 0], [0, 60, 1], 10, 10, 'skin', tan(-0.08));
cube('head', 'skull', [0, 72, 0], [11, 9, 12], 'skin');
cube('head', 'upper_lip', [0, 68.2, -2.8], [9, 3, 7], 'skin', [0, 0, 0], tan(-0.02));
cube('head', 'maw', [0, 66.4, -2.6], [7, 3, 6], 'maw');
cube('jaw', 'jaw', [0, 64.6, -1.2], [10, 3, 10], 'skin', [0, 0, 0], tan(-0.03));
cube('jaw', 'chin', [0, 63.4, -5], [6, 4, 3], 'skin', [-8, 0, 0], tan(0.03));
cube('jaw', 'lip', [0, 65.4, -5.6], [8, 1, 2], 'skin', [0, 0, 0], tan(-0.14));
cube('head', 'brow_ridge', [0, 73.4, -6], [11, 2, 2], 'skin', [0, 0, 0], tan(0.04));
limb('head', 'nose', [0, 72.8, -6.2], [0, 68.6, -8], 2, 2, 'skin', tan(0.07));
cube('head', 'nostrils', [0, 68.9, -7.3], [4, 1, 2], 'skin', [0, 0, 0], tan(-0.04));
for (let i = 0; i < 6; i++) { // sonríe enseñándolos todos
    spot('head', 'tooth', [-2.75 + i * 1.1, 66.7, -6.35], [1, 1, 1], 'ivory', [0, 0, 0], { opt: { shade: 0.08 } });
    spot('jaw', 'tooth_low', [-2.75 + i * 1.1, 66, -6.1], [1, 1, 1], 'ivory', [0, 0, 0], { opt: { shade: -0.02 } });
}
for (const k of [1, -1]) {
    const at = v => mir(v, k);
    cube('head', 'cheek', at([4, 69.8, -5.4]), [4, 3, 3], 'skin', [0, k * 10, 0], tan(0.04));
    spot('head', 'socket', at([3, 71.6, -5.7]), [4, 2, 1], 'dark');
    spot('head', 'white', at([3.1, 71.5, -5.95]), [3, 1, 1], 'eye', [0, 0, k * -8]);
    spot('head', 'pupil', at([2.7, 71.45, -6.2]), [1, 1, 1], 'dark');
    limb('head', 'eyebrow', at([0.9, 73, -7.2]), at([4.6, 74.6, -6.8]), 2, 2, 'hair', { opt: { shade: -0.1 } });
    limb('head', 'eyebrow_tip', at([4, 74.4, -6.8]), at([7.4, 76.4, -5.6]), 1, 2, 'hair', { opt: { shade: -0.06 } });
    cube('head', 'ear', at([6.2, 70.6, 0.4]), [2, 4, 3], 'skin', [0, -k * 16, 0], tan(-0.02));
    // Las patillas, que apuntan hacia la boca
    [[72.4, -2.4, 66.8, -4.4, 3], [71, -1.4, 64.8, -3, 3], [69.6, -0.4, 63.4, -1, 3]].forEach(([y, z, y2, z2, w], i) => limb('head', 'sideburn', at([5.8, y, z]), at([6 - i * 0.2, y2, z2]), 2, w, 'hair', { opt: { shade: -0.05 + i * 0.04 } }));
}

// ── La melena: púas que salen de la frente hacia atrás y se abren como un abanico; por detrás, cae hasta media espalda ──
const spike = (bone, a, dir, len, w, drop = 0, shade = 0) => {
    const d = c.one(dir), on = (u, y = 0) => a.map((v, i) => v + d[i] * len * u - (i === 1 ? y : 0)), P = [a, on(0.36), on(0.7, drop * 0.35), on(1, drop)];
    [w, w - 2, 1].forEach((q, i) => limb(bone, 'spike', P[i], P[i + 1].map((v, j) => v + (P[i + 1][j] - P[i][j]) * 0.08), q, Math.max(1, q - 1), 'hair', { opt: { shade: shade + i * 0.045, share: 6 } }));
};
cube('head', 'scalp', [0, 75.8, 1.2], [12, 4, 11], 'hair', [-8, 0, 0], { opt: { shade: -0.12 } });
cube('head', 'scalp_back', [0, 71.4, 5.4], [12, 11, 4], 'hair', [0, 0, 0], { opt: { shade: -0.14 } });
const side = a => Math.abs(a) < 38 ? 'mane_top' : a > 0 ? 'mane_right' : 'mane_left';
[[-3.4, 11, 0.5, 16, 5], [-0.4, 10, 0.95, 18, 5], [2.6, 11, 1.5, 18, 5], [4.6, 8, 2.6, 17, 5]].forEach(([z, many, back, len, w], row) => {
    for (let i = 0; i < many; i++) {
        const a = -108 + 216 * (i + 0.5) / many + (rnd(i * 7 + row) - 0.5) * 9, sx = Math.sin(a * RAD), cy = Math.cos(a * RAD), j = rnd(i * 3 + row * 31);
        spike(side(a), [sx * 5, 72 + cy * 4.4, z + Math.abs(sx) * 1.6], [sx, cy * 0.92 + 0.1, back + (j - 0.4) * 0.4], len * (0.78 + j * 0.42) - Math.abs(sx) * 2, w, 2.4 * Math.abs(sx) + row * 0.6, (j - 0.5) * 0.12 - 0.02);
    }
});
for (let i = 0; i < 11; i++) { // lo que cae, en punta y hacia el centro
    const u = i - 5, j = rnd(i + 200), far = 1 - Math.abs(u) / 7, P = [[u * 1.05, 75.5, 4.6 + far], [u * 1.7, 66.5 - j, 9.6 + far * 2.4], [u * 1.5 + (j - 0.5) * 2, 59 - j * 2 + (1 - far) * 2, 10.6 + far * 1.6], [u * 1.1 + (j - 0.5) * 3, 53.6 - j * 3 + (1 - far) * 5, 10.2 + far * 2.6]];
    [[5, 4], [4, 3], [2, 2]].forEach(([w, d], q) => limb(q ? 'mane_tail' : 'mane_back', 'fall', P[q], P[q + 1].map((v, k) => v + (P[q + 1][k] - P[q][k]) * 0.1), w, d, 'hair', { opt: { shade: (j - 0.5) * 0.14 - 0.05 + q * 0.04, share: 5 } }));
}

m.pack([/^skin$/, /^hair$/, /^pelt$/, /^navy$/, /^shoe$/, /^maw$/, /^light$/, /./]);
require('./uvogin_body_mueve')(m);
m.save(process.argv[2]);
