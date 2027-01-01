// El tigre blanco, la alfa de la sierra: todo el peso delante. Hombros de oso, brazos como columnas, unas manos enormes y las caderas bajas; cola de leopardo de las nieves, larga y
// gorda, con la punta hacia arriba. El pelo de los hombros se le ha helado en púas, y las uñas son de hielo: las lleva medio guardadas y las saca cuando va a pegar. Ese es su aviso.
'use strict';
const { Model } = require('./taller');
const m = new Model('alpha_tiger', [160, 144]);
m.paint = {
    fur: ['161e2c', '33415a', '72859f', 'a9bad0', 'dbe5f0', 'ffffff'],
    face: ['161e2c', '33415a', '7d90aa', 'b6c5d8', 'e4ecf5', 'ffffff'],
    muzzle: ['18202e', '47546a', 'a2afbf', 'd6dfe8', 'f4f8fb', 'ffffff'],
    hair: ['161e2c', '3d4d66', '8296b0', 'b4c5d8', 'e0e9f3', 'ffffff'],
    ice: ['12486e', '2474a8', '4aaee0', '86d6f8', 'c8f2ff', 'ffffff'],
    nose: ['2a1a22', '4a2c38', '7a4a58', 'a86c7a', 'cc929c', 'e8b8be'],
    maw: ['14080e', '2a0f18', '4a1a26', '742c38', 'a04850', 'c87078'],
    beak: ['0a0e16', '141b28', '222c3e', '34415a', '55668a', '8c9cb8'],
    bone: ['54463a', '86745e', 'b5a184', 'd8c8a6', 'efe4c8', 'fffaea'],
    light: ['1a5f9c', '2f93d6', '78c8f0', 'c4efff', 'ffffff'],
    glow: ['1a5f9c', '2f93d6', '78c8f0', 'c4efff', 'ffffff'],
};
const S = (shade = 0, stripes) => ({ opt: { shade, ...(stripes ? { stripes } : {}) } }), BODY = { along: 'z', step: 3.8, wide: 1.9, reach: 0.85 }, LEG = { along: 'y', step: 3.2, wide: 1.5, reach: 0.9 };

// ── El tronco: cae desde los hombros hasta la cola ───────────────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 19, 2]);
m.box('body', 'barrel', [-5, 12.6, -4], [10, 11, 11], 'fur', { r: [-3, 0, 0], o: [0, 18, 2], ...S(-0.1, BODY) });
m.box('body', 'belly', [-3.5, 11.4, -5], [7, 2, 12], 'muzzle', { i: 0.1, ...S(0.02) });
m.bone('chest', 'body', [0, 20, -4]);
m.box('chest', 'ribs', [-5.5, 12, -14], [11, 13, 11], 'fur', { i: 0.15, ...S(-0.08, BODY) });
m.box('chest', 'hump', [-4, 23, -13], [8, 5, 9], 'fur', { r: [-9, 0, 0], o: [0, 24, -9], i: 0.1, ...S(-0.06, BODY) });
m.box('chest', 'breast', [-4, 11, -16.4], [8, 11, 4], 'muzzle', { r: [-7, 0, 0], o: [0, 17, -14], i: 0.1, ...S(0.06) });
m.bone('hips', 'body', [0, 19, 6]);
m.box('hips', 'loin', [-4.5, 12.8, 5.6], [9, 9, 9], 'fur', { r: [4, 0, 0], o: [0, 18, 8], i: 0.1, ...S(-0.1, BODY) });
m.box('hips', 'rump', [-3.5, 13.4, 13], [7, 7, 3], 'fur', { r: [12, 0, 0], o: [0, 18, 13], i: 0.1, ...S(0.02) });
// El pelo helado: tres hileras de púas, de las paletillas al lomo. La de delante, la más alta
[[1, 'chest', 27, -11.6, [[0, 7, 42, 0], [2.4, 6, 36, 24], [-2.4, 6, 38, -28], [1.2, 4, 62, 10], [-1.3, 5, 58, -8]]], [2, 'chest', 26, -7.4, [[0.4, 7, 30, 4], [2.6, 5, 26, 26], [-2.5, 6, 24, -22], [-0.8, 4, 50, -6]]],
    [3, 'body', 23.4, -2.4, [[0, 5, 26, -3], [2.1, 4, 22, 22], [-2.2, 4, 20, -24]]]].forEach(([i, up, y, z, spikes]) => {
    const b = `mane_${i}`;
    m.bone(b, up, [0, y - 1.4, z]);
    spikes.forEach(([x, len, lift, turn], n) => {
        const o = [x, y - 1, z + n % 2 * 0.8], id = `${b}_${'abcde'[n]}`;
        m.box(b, id, [x - 1, y - 2, o[2]], [2, 2, Math.ceil(len * 0.6)], 'ice', { r: [-lift, turn, 0], o, i: 0.05, opt: { shade: -0.42 - n * 0.03 } });
        m.box(b, id + '_tip', [x - 0.5, y - 1.5, o[2] + len * 0.5], [1, 1, Math.ceil(len * 0.6)], 'ice', { r: [-lift, turn, 0], o, i: 0.12, opt: { shade: -0.18 } });
    });
});

// ── Cuello y cabeza: se hacen de pie y los tumban los huesos ─────────────────
const [NY, NZ] = [21, -12], TILT = [-62, -84, -2];
m.bone('neck', 'chest', [0, NY, NZ], [TILT[0], 0, 0]);
m.box('neck', 'neck_base', [-4, NY - 3, NZ - 4], [8, 8, 9], 'fur', { i: 0.1, ...S(0.02) });
const topY = NY + 4;
m.bone('neck_top', 'neck', [0, topY, NZ], [TILT[1] - TILT[0], 0, 0]);
m.box('neck_top', 'neck_upper', [-3.5, topY - 1, NZ - 3.6], [7, 5, 8], 'fur', { i: 0.1, ...S(0.04) });
const HY = topY + 3.8, HZ = NZ - 0.3;
m.bone('head', 'neck_top', [0, HY, HZ], [TILT[2] - TILT[1], 0, 0]);
m.box('head', 'skull', [-4.5, HY - 3, HZ - 6.4], [9, 8, 8], 'face', { i: 0.1, ...S(0.04, { along: 'z', step: 2.6, wide: 1.1, reach: 0.5 }) });
m.box('head', 'crown', [-3, HY + 4.4, HZ - 5.6], [6, 1, 6], 'face', { r: [4, 0, 0], o: [0, HY + 5, HZ - 3], i: 0.1, ...S(0.06, { along: 'z', step: 2.2, wide: 1, reach: 1 }) });
m.box('head', 'bridge', [-1.5, HY + 0.2, HZ - 10.6], [3, 3, 6], 'face', { r: [-9, 0, 0], o: [0, HY + 1.6, HZ - 5], i: 0.15, ...S(0.06) });
m.box('head', 'nose', [-1, HY + 1.3, HZ - 11.2], [2, 1, 1], 'maw', { r: [-9, 0, 0], o: [0, HY + 1.6, HZ - 5], i: 0.3, opt: { paint: 'nose', shade: 0.1 } });
for (const k of [1, -1]) {
    const s = k > 0 ? 'right' : 'left', x = (a, w) => k > 0 ? a : -a - w, mir = k < 0 ? { mirrored: true } : {};
    m.box('head', s + '_lip', [x(0.1, 3), HY - 2.8, HZ - 10.8], [3, 3, 5], 'muzzle', { r: [-4, k * 5, 0], o: [k * 1.5, HY - 1, HZ - 7], i: 0.1, ...S(0.12) });
    m.box('head', s + '_sabre', [x(1.9, 1), HY - 5.8, HZ - 10.9], [1, 4, 1], 'bone', { r: [-6, 0, k * 4], o: [k * 2.4, HY - 3, HZ - 10.4], i: 0.14, ...S(0) });
    m.box('head', s + '_sabre_tip', [x(1.9, 1), HY - 7.4, HZ - 10.7], [1, 2, 1], 'bone', { r: [-15, 0, k * 4], o: [k * 2.4, HY - 3, HZ - 10.4], i: -0.1, ...S(0.1) });
    // Las patillas del tigre: mechones sueltos que salen de la mejilla hacia fuera y hacia atrás, cada uno a su aire. Uno sí y otro no, oscuro en la punta
    [[3, 4, 30, 30, 0.1], [1.4, 6, 12, 44, -0.02], [-0.2, 5, 2, 36, 0.06], [-1.6, 7, -12, 50, -0.58], [-3, 5, -24, 28, -0.1], [-4.4, 6, -46, 36, 0.06]].forEach(([y, len, drop, turn, sh], n) =>
        m.plate('head', `${s}_ruff_${n + 1}`, [x(3.9, 1), HY + y - 1, HZ - 4.4 + n * 0.25], [1, n % 2 ? 3 : 2, len], 'hair', { r: [drop, k * turn, 0], o: [k * 4.4, HY + y, HZ - 4.2 + n * 0.25], opt: { flow: 'z', tip: 1, shade: sh, ...mir } }));
    [[2, 5, 16, 62, -0.16], [-0.6, 6, -4, 68, -0.6], [-3, 5, -30, 58, -0.2]].forEach(([y, len, drop, turn, sh], n) =>
        m.plate('head', `${s}_ruff_back_${n + 1}`, [x(3.5, 1), HY + y - 1.5, HZ - 1.6 + n * 0.3], [1, 3, len], 'hair', { r: [drop, k * turn, 0], o: [k * 4, HY + y, HZ - 1.4 + n * 0.3], opt: { flow: 'z', tip: 1, shade: sh, ...mir } }));
    m.box('head', s + '_brow', [x(1, 3), HY + 2.4, HZ - 7.1], [3, 1, 3], 'face', { r: [12, k * -12, k * -18], o: [k * 2.4, HY + 2.8, HZ - 5], i: 0.2, ...S(0.12) });
    m.flat('head', s + '_socket', [x(1.6, 2.5), HY + 0.6, HZ - 6.75], [2.5, 1.8, 1], 'beak', { opt: { shade: -0.5 } });
    m.flat('head', s + '_tear', [x(1.6, 0.6), HY - 0.9, HZ - 6.72], [0.6, 1.8, 1], 'beak', { opt: { shade: -0.45 } });
    for (const [n, a] of [[1, 8], [2, -7], [3, -22]]) m.flat('head', `${s}_whisker_${n}`, [x(2.6, 4), HY - 1.2 - n * 0.55, HZ - 9.2], [4, 0.2, 0.2], 'muzzle', { r: [0, k * 28, k * a], o: [k * 2.6, HY - 1.2 - n * 0.55, HZ - 9], opt: { shade: 0.3 } });
    const e = [k * 3.4, HY + 4.3, HZ - 2.2];
    m.bone(s + '_ear', 'head', e, [-8, k * -26, k * -24]);
    m.box(s + '_ear', s + '_ear', [e[0] - 1.5, e[1] - 0.6, e[2] - 0.5], [3, 3, 1], 'face', { i: 0.15, ...S(-0.06) });
    m.box(s + '_ear', s + '_ear_top', [e[0] - 1, e[1] + 2.2, e[2] - 0.5], [2, 1, 1], 'face', { i: 0.12, ...S(0) });
    m.flat(s + '_ear', s + '_ear_in', [e[0] - 1, e[1], e[2] - 0.75], [2, 2, 0.5], 'maw', { opt: { paint: 'nose', shade: 0 } });
    m.flat(s + '_ear', s + '_ear_back', [e[0] - 1.1, e[1] + 0.4, e[2] + 0.4], [2.2, 2, 0.4], 'beak', { opt: { shade: -0.3 } });
}
m.bone('eyes', 'head', [0, HY + 1.45, HZ - 6.6]);
for (const k of [1, -1]) {
    const s = k > 0 ? 'right' : 'left', o = [k * 2.8, HY + 1.45, HZ - 6.5];
    m.flat('eyes', s + '_eye', [o[0] - 0.75, o[1] - 0.55, o[2] - 0.5], [1.5, 1.1, 0.9], 'light', { r: [0, 0, k * 12], o, opt: { glow: true, shade: -0.12 } });
    m.flat('eyes', s + '_pupil', [o[0] - 0.2, o[1] - 0.5, o[2] - 0.6], [0.4, 1, 0.9], 'beak', { r: [0, 0, k * 12], o, opt: { shade: -0.6 } });
}
m.bone('jaw', 'head', [0, HY - 2.4, HZ - 4.6]);
m.box('jaw', 'jaw', [-1.5, HY - 4.6, HZ - 9.8], [3, 2, 7], 'muzzle', { r: [2, 0, 0], o: [0, HY - 3, HZ - 4.6], i: 0.1, ...S(-0.06) });
m.box('jaw', 'tongue', [-1, HY - 3, HZ - 9.2], [2, 1, 6], 'maw', { i: 0.05, ...S(0.1) });
m.plate('jaw', 'beard', [-1, HY - 6.8, HZ - 8.8], [2, 3, 1], 'hair', { r: [14, 0, 0], o: [0, HY - 4.6, HZ - 8.6], opt: { flow: 'down', tip: 1, shade: 0 } });
for (const k of [1, -1]) m.box('jaw', (k > 0 ? 'right' : 'left') + '_tusk', [k * 1 - 0.5, HY - 3.1, HZ - 9.7], [1, 2, 1], 'bone', { r: [2, 0, 0], o: [0, HY - 3, HZ - 4.6], i: -0.1, ...S(0.08) });

// ── Las patas ────────────────────────────────────────────────────────────────
// Las uñas van en su propio hueso: se encogen al guardarlas y crecen al sacarlas. grow: lo largas que son
const paw = (bone, n, x, z, w, grow) => {
    m.box(bone, n + '_paw', [x - w / 2, 0, z - 4], [w, 3, w], 'fur', { i: 0.1, ...S(0.02) });
    const nails = n.replace('_right', '_right_nails'), gap = (w - 0.9) / 3;
    m.bone(nails, bone, [x, 0.9, z - 5.4]);
    for (let i = 0; i < 4; i++) {
        const cx = x - w / 2 + 0.45 + i * gap, mid = i === 1 || i === 2 ? 0.7 : 0;
        m.box(bone, `${n}_toe_${i + 1}`, [cx - 0.5, 0, z - 5.5 - mid], [1, 2, 2], 'fur', { i: 0.22, ...S(0.08 - i % 2 * 0.05) });
        m.box(nails, `${n}_claw_${i + 1}`, [cx - 0.5, 0.7, z - 5.4 - mid - grow], [1, 1, grow + 1], 'ice', { r: [-4, (i - 1.5) * -5, 0], o: [cx, 1.2, z - 5.2 - mid], i: 0.08, ...S(-0.46) });
        m.box(nails, `${n}_hook_${i + 1}`, [cx - 0.5, 0.7, z - 6.9 - mid - grow], [1, 1, 2], 'ice', { r: [-30, (i - 1.5) * -5, 0], o: [cx, 1.5, z - 5.4 - mid - grow], i: -0.1, ...S(-0.24) });
    }
};
const FX = 5, FZ = -10.6;
m.bone('front_right_leg', 'chest', [FX, 21, FZ]);
m.box('front_right_leg', 'front_right_blade', [FX - 2, 18, FZ - 3], [4, 9, 7], 'fur', { r: [10, 0, 9], o: [FX, 20, FZ], i: 0.1, ...S(0.08, { ...LEG, step: 3.6 }) });
m.box('front_right_leg', 'front_right_shoulder', [FX - 2, 11, FZ - 3.4], [5, 10, 7], 'fur', { r: [6, 0, 0], o: [FX, 20, FZ], i: 0.1, ...S(-0.02, LEG) });
m.plate('front_right_leg', 'front_right_elbow', [FX - 1, 8, FZ + 2.6], [3, 6, 1], 'hair', { r: [-24, 0, 0], o: [FX, 14, FZ + 2.6], opt: { flow: 'down', tip: 1, shade: -0.1 } });
m.bone('front_right_shin', 'front_right_leg', [FX, 12, FZ + 0.2]);
m.box('front_right_shin', 'front_right_forearm', [FX - 2, 4, FZ - 2.4], [5, 9, 5], 'fur', { i: 0.1, ...S(0.02, LEG) });
m.box('front_right_shin', 'front_right_wrist', [FX - 2, 1.6, FZ - 2.2], [5, 3, 5], 'fur', { i: 0.3, ...S(0.06) });
m.bone('front_right_hoof', 'front_right_shin', [FX + 0.5, 2.8, FZ + 0.2]);
paw('front_right_hoof', 'front_right', FX + 0.5, FZ, 6, 3);
const BX = 4, BZ = 11.4;
m.bone('back_right_leg', 'hips', [BX, 18.6, BZ]);
m.box('back_right_leg', 'back_right_thigh', [BX - 2, 9.6, BZ - 4.4], [4, 10, 8], 'fur', { r: [12, 0, -2], o: [BX, 18, BZ], i: 0.15, ...S(0.03, { ...LEG, wide: 1.8 }) });
m.bone('back_right_shin', 'back_right_leg', [BX, 11, BZ - 2.4]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 1.5, 5, BZ - 4], [3, 8, 4], 'fur', { r: [-34, 0, 0], o: [BX, 11, BZ - 2.4], i: 0.2, ...S(-0.02, LEG) });
m.bone('back_right_foot', 'back_right_shin', [BX, 6.8, BZ + 1.8]);
m.box('back_right_foot', 'back_right_hock', [BX - 1.5, 1.6, BZ + 0.2], [3, 7, 3], 'fur', { r: [3, 0, 0], o: [BX, 7, BZ + 1.8], i: 0.1, ...S(0.02) });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.6, BZ + 1.8]);
paw('back_right_hoof', 'back_right', BX, BZ + 2, 4, 1);

// ── La cola: gorda y larga, con anillos; cae y se vuelve a levantar en la punta ─
const TURN = [58, -12, -24, -28, -26, -20], W = [3, 3, 4, 4, 4, 3];
let z = 15, up = 'hips';
TURN.forEach((turn, i) => {
    const b = `tail_${i + 1}`, w = W[i], y = 19.6;
    m.bone(b, up, [0, y, z], [turn, 0, 0]);
    m.box(b, b, [-w / 2, y - w / 2, z - 0.8], [w, w, 6], 'fur', { i: 0.1 - i % 2 * 0.06, ...S(0.04, { along: 'z', step: 4.2, wide: 1.9, ring: true }) });
    z += 5; up = b;
});
m.box('tail_6', 'tail_tip', [-1, 18.6, z - 0.4], [2, 2, 2], 'fur', { i: 0.3, ...S(-0.66) });
m.mirror();

m.locator('front_right_nails', 'parte_claw', [FX + 0.5, 0.8, FZ - 8]);
m.locator('hips', 'parte_hide', [0, 22, 9]);
m.locator('head', 'parte_fang', [1.8, HY - 6, HZ - 10]);
m.locator('head', 'parte_eye', [2.6, HY + 1.1, HZ - 7]);
m.locator('chest', 'parte_core', [0, 16, -16]);

const used = m.pack([/^(body|chest|hips)$/, /^(mane_.*)$/, /^(neck|neck_top|head|jaw|eyes|right_ear|left_ear)$/, /^tail/, /_right_(leg|shin|foot|hoof|nails)$/, /_left_(leg|shin|foot|hoof|nails)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./alpha_tiger_mueve')(m);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
