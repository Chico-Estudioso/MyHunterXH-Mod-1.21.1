// El lobo hueco, la alfa del bosque: un lobo con la noche dentro. Pecho hondo, melena enorme y, de ahí atrás, nada: las costillas abiertas, la columna al aire y una luz fría que late
// donde iría el corazón. Flaco, de patas largas y con la cabeza por debajo de los hombros. Lo que suelta es un Fragmento de la Noche: es eso lo que lleva.
// No hay carne ni heridas: está vacío, no roto.
'use strict';
const { Model } = require('./taller');
const m = new Model('alpha_wolf', [144, 128]);
m.paint = {
    fur: ['0e111b', '1b2030', '2e364c', '48526f', '6e799a', 'a6b1cd'],
    face: ['141825', '262c40', '414b67', '6a7592', '9ba6c3', 'd2dbf0'],
    muzzle: ['10131d', '1e2333', '343b52', '565f7c', '8089a6', 'b4bdd6'],
    hair: ['10141f', '20273a', '3b4562', '64709a', '9aa7cb', 'dfe7fb'],
    bone: ['23222c', '45434e', '76737a', 'a9a5a4', 'd5d0c8', 'f4efe2'],
    beak: ['08080d', '12121a', '20212c', '363846', '575a6a', '8a8ea0'],
    smoke: ['04060e', '090d1b', '111830', '1d2747', '303e68', '51639a'],
    night: ['03040a', '070a16', '0d1226', '1a2444', '6f8ad8', 'f0f6ff'],
    light: ['24357c', '4a68c4', '86a6f2', 'c6d9ff', 'ffffff'],
    glow: ['24357c', '4a68c4', '86a6f2', 'c6d9ff', 'ffffff'],
};
const LIT = (shade = 0) => ({ glow: true, shade });

// ── El pecho: por delante y por arriba, pelo; por los lados, costillas y la noche detrás ─
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 17.4, 2]);
m.bone('chest', 'body', [0, 17.6, -2]);
m.box('chest', 'breast', [-4, 8.4, -14], [8, 11, 5], 'fur', { r: [-6, 0, 0], o: [0, 18, -11], i: 0.1 });
m.box('chest', 'withers', [-3.5, 17.4, -13], [7, 4, 9], 'fur', { r: [5, 0, 0], o: [0, 19, -9], i: 0.1, opt: { shade: 0.06 } });
m.box('chest', 'keel', [-1.5, 8, -10.4], [3, 2, 11], 'bone', { r: [-7, 0, 0], o: [0, 9, -10], sheet: 'bones', opt: { shade: -0.1 } });
m.box('chest', 'night', [-3, 9.6, -9], [6, 8, 10], 'night', { sheet: 'night' });
m.box('chest', 'night_end', [-2, 11, 0], [4, 6, 3], 'night', { sheet: 'night' });
m.bone('heart', 'chest', [0, 13.4, -1.2]);
m.box('heart', 'heart', [-3.5, 11.4, -3.2], [7, 4, 4], 'light', { r: [45, 0, 0], o: [0, 13.4, -1.2], sheet: 'night', opt: LIT(0.3) });
// Cada costilla sale de la columna, baja por fuera y se mete hacia la quilla. Las de atrás, más cortas.
m.bone('right_ribs', 'chest', [0.8, 18, -3]);
[[-7, 1], [-4.4, 1], [-1.9, 0.9], [0.6, 0.72]].forEach(([z, k], i) => {
    const n = `right_rib_${i + 1}`, drop = Math.round(7 * k), low = 17 - drop, tilt = 8 + i * 3, o = [0.8, 18, z + 0.5];
    m.box('right_ribs', n + '_top', [0.8, 17.3, z], [4, 1, 1], 'bone', { r: [0, 0, -12], o: [0.8, 17.8, z + 0.5], i: 0.15, sheet: 'bones', opt: { shade: 0.04 } });
    m.box('right_ribs', n, [4, low, z], [1, drop, 1], 'bone', { r: [-tilt, 0, 0], o: [4.5, 17, z + 0.5], i: 0.2, sheet: 'bones', opt: { shade: -0.02 * i } });
    const foot = [4.5, 17 - drop * Math.cos(tilt * Math.PI / 180), z + 0.5 + drop * Math.sin(tilt * Math.PI / 180)];
    m.box('right_ribs', n + '_low', [foot[0] - 2.6, foot[1] - 0.6, foot[2] - 0.5], [3, 1, 1], 'bone', { r: [0, 0, 34], o: foot, i: 0.1, sheet: 'bones', opt: { shade: -0.12 } });
});
// La piel de los hombros acaba en jirones sobre las primeras costillas
[[-7, 7, 22, 0], [-5.4, 4, 34, 0.05]].forEach(([z, len, r, sh], i) => m.plate('chest', `right_rag_${i + 1}`, [3.2, 19.6 - len, z - 2], [1, len, 4], 'hair', { r: [r, 0, 10], o: [3.6, 19.6, z], opt: { flow: 'down', tip: 1, shade: -0.16 + sh } }));

// ── La cintura: la columna y nada más ────────────────────────────────────────
m.box('body', 'cord', [-0.5, 16.9, -4], [1, 1, 16], 'bone', { i: 0.1, sheet: 'bones', opt: { shade: -0.24 } }); // un cordón por dentro: al doblarse el lomo no se abre
for (let i = 0; i < 5; i++) {
    const z = 0.2 + i * 2.2;
    m.box('body', `vertebra_${i + 1}`, [-1, 16.4, z], [2, 2, 2], 'bone', { i: 0.05, sheet: 'bones', opt: { shade: -0.03 } });
    m.box('body', `spine_${i + 1}`, [-0.5, 17.8, z + 0.5], [1, 3, 1], 'bone', { r: [-26, 0, 0], o: [0, 18, z + 1], i: 0.05, sheet: 'bones', opt: { shade: 0.06 } });
}
// La noche que se le sale por detrás de las costillas, hacia atrás
m.bone('wisp_1', 'chest', [0, 13.6, 1], [0, 0, 0]);
m.bone('wisp_2', 'wisp_1', [0, 14, 5], [0, 0, 0]);
m.plate('wisp_1', 'wisp_1a', [-2, 13, 0.6], [4, 1, 6], 'smoke', { r: [-8, 0, 0], o: [0, 13.6, 1], sheet: 'night', opt: { shade: 0.05 } });
m.plate('wisp_1', 'wisp_1b', [-0.5, 11.4, 0.6], [1, 5, 6], 'smoke', { o: [0, 13.6, 1], sheet: 'night' });
m.plate('wisp_2', 'wisp_2a', [-1.5, 13.6, 4.6], [3, 1, 5], 'smoke', { r: [-10, 0, 20], o: [0, 14, 5], sheet: 'night', opt: { shade: 0.1 } });
m.plate('wisp_2', 'wisp_2b', [-0.5, 12.8, 4.6], [1, 3, 5], 'smoke', { r: [-6, 0, 20], o: [0, 14, 5], sheet: 'night', opt: { shade: 0.06 } });

// ── La cadera ────────────────────────────────────────────────────────────────
m.bone('hips', 'body', [0, 17.4, 10]);
m.box('hips', 'loin', [-3, 12.6, 10], [6, 7, 7], 'fur', { r: [-6, 0, 0], o: [0, 17, 12], i: 0.15 });
m.box('hips', 'croup', [-2.5, 17.4, 8.8], [5, 2, 7], 'fur', { r: [-9, 0, 0], o: [0, 18.4, 10], i: 0.2, opt: { shade: 0.06 } });
m.plate('hips', 'right_hip_rag', [2.2, 12.8, 7.6], [1, 5, 4], 'hair', { r: [-34, 0, 4], o: [2.7, 18, 10], opt: { flow: 'down', tip: 1, shade: -0.16 } });
// El pelo del lomo: tres hileras de mechones desiguales. La segunda salta por encima del hueco
[['mane_1', 'chest', 21, -11.4, [[0, 9, 24, 0], [1.7, 8, 15, 15], [-1.8, 7, 18, -19], [0.6, 6, 42, 6]]], ['mane_2', 'chest', 20.6, -7, [[0.3, 9, 16, -4], [1.6, 6, 10, 20], [-1.5, 7, 12, -14], [-0.4, 5, 34, 3]]],
    ['mane_3', 'hips', 19, 10, [[0, 7, 18, 3], [1.4, 5, 12, 20], [-1.5, 6, 10, -16]]]].forEach(([b, up, y, z, locks]) => {
    m.bone(b, up, [0, y - 0.6, z]);
    locks.forEach(([x, len, lift, turn], i) => m.plate(b, `${b}_${'abcd'[i]}`, [x - 1.5, y - 0.8 - i * 0.15, z - 0.4 + i * 0.6], [3, 1, len], 'hair', { r: [-lift, turn, 0], o: [x, y - 0.6, z], opt: { flow: 'z', tip: 1, shade: -0.06 - i * 0.05 } }));
});

// ── Cuello y cabeza: se hacen de pie y los tumban los huesos ─────────────────
const [NY, NZ] = [17, -11.6], TILT = [-74, -96, -4];
m.bone('neck', 'chest', [0, NY, NZ], [TILT[0], 0, 0]);
m.box('neck', 'neck_base', [-2.5, NY - 2, NZ - 2.6], [5, 8, 5], 'fur', { i: 0.15 });
const topY = NY + 5;
m.bone('neck_top', 'neck', [0, topY, NZ], [TILT[1] - TILT[0], 0, 0]);
m.box('neck_top', 'neck_upper', [-2, topY - 1, NZ - 2.4], [4, 6, 5], 'fur', { i: 0.1, opt: { shade: 0.03 } });
// La melena: dos coronas de mechones que nacen junto a la nuca y caen hacia los hombros
const lock = (bone, n, y, turn, out, w, len, shade) => m.plate(bone, n, [-w / 2, y - len, NZ + 1.6], [w, len, 1], 'hair', { r: [-out, turn, 0], o: [0, y, NZ], opt: { flow: 'down', tip: 1, shade } });
const LONG = [0, 2, -1, 1, 3, -2, 1, 0, 2, -1, 1]; // lo que se alarga o se acorta cada uno, para que el borde salga roto
[0, 33, -33, 66, -66, 99, -99, 132, -132, 165, -165].forEach((a, i) => lock('neck', `ruff_a${i + 1}`, topY + 0.6, a, 25 + i % 3 * 5, i % 2 ? 3 : 4, 9 + LONG[i] - (Math.abs(a) > 90 ? 2 : 0), -0.14 + i % 3 * 0.05));
[16, -16, 50, -50, 84, -84, 118, -118, 152, -152].forEach((a, i) => lock('neck_top', `ruff_b${i + 1}`, topY + 3.6, a, 28 + i % 3 * 5, 3, 7 + LONG[i + 1] - (Math.abs(a) > 90 ? 1 : 0), -0.02 + i % 3 * 0.05));
const HY = topY + 4.6, HZ = NZ - 0.3;
m.bone('head', 'neck_top', [0, HY, HZ], [TILT[2] - TILT[1], 0, 0]);
m.box('head', 'skull', [-2.5, HY - 2.2, HZ - 5.6], [5, 5, 7], 'face', { i: 0.25, opt: { shade: 0.04 } });
m.box('head', 'bridge', [-1.5, HY - 0.6, HZ - 11.9], [3, 3, 8], 'face', { r: [-7, 0, 0], o: [0, HY + 1, HZ - 5], i: 0.1, opt: { shade: 0.06 } });
m.box('head', 'snout', [-2, HY - 1.8, HZ - 11.2], [4, 2, 6], 'muzzle', { r: [-5, 0, 0], o: [0, HY, HZ - 5], i: -0.1 });
m.box('head', 'nose', [-1, HY + 0.5, HZ - 12.5], [2, 2, 1], 'beak', { r: [-7, 0, 0], o: [0, HY + 1, HZ - 5], i: 0.15, opt: { shade: -0.1 } });
for (const k of [1, -1]) {
    const s = k > 0 ? 'right' : 'left', x = (a, w) => k > 0 ? a : -a - w;
    [[0, 5, 5, 20, 0], [1, 4, 6, 34, -0.1]].forEach(([n, h, len, turn, sh]) => m.plate('head', `${s}_cheek_${n + 1}`, [x(2, 1), HY - 2.6 - n * 1.6, HZ - 2.6 + n * 0.8], [1, h, len], 'hair', { r: [-14 - n * 16, k * turn, 0], o: [k * 2.5, HY - n, HZ - 2.6], opt: { flow: 'z', tip: 1, shade: -0.04 + sh, ...(k < 0 ? { mirrored: true } : {}) } }));
    m.box('head', s + '_brow', [x(0.6, 3), HY + 2.3, HZ - 6.3], [3, 1, 4], 'face', { r: [10, k * -10, k * -16], o: [k * 1.6, HY + 2.6, HZ - 4], i: 0.2, opt: { shade: 0.1 } });
    m.flat('head', s + '_socket', [x(1.1, 1.85), HY + 0.4, HZ - 6], [1.85, 1.7, 1.5], 'night', { sheet: 'night', opt: { shade: -0.2 } });
    m.box('head', s + '_fang', [x(1, 1), HY - 2.9, HZ - 10.6], [1, 2, 1], 'bone', { r: [-4, 0, 0], o: [0, HY, HZ - 5], i: -0.08, sheet: 'bones', opt: { shade: 0.08 } });
    const e = [k * 1.9, HY + 2.6, HZ - 0.4]; // dos tiras que se juntan arriba: así acaba en punta
    m.bone(s + '_ear', 'head', e, [-20, k * -16, k * -14]);
    m.box(s + '_ear', s + '_ear', [e[0] - 1.5, e[1] - 0.8, e[2] - 0.5], [3, 3, 1], 'face', { i: 0.05, opt: { shade: -0.08 } });
    for (const d of [1, -1]) m.box(s + '_ear', `${s}_ear_${d > 0 ? 'a' : 'b'}`, [e[0] + d - 0.5, e[1] + 1.6, e[2] - 0.5], [1, 4, 1], 'face', { r: [0, 0, d * 13], o: [e[0] + d, e[1] + 1.8, e[2]], i: 0.06 - d * 0.02, opt: { shade: -0.14 - d * 0.05 } });
}
m.bone('eyes', 'head', [0, HY + 1.5, HZ - 5.4]);
for (const k of [1, -1]) m.flat('eyes', (k > 0 ? 'right' : 'left') + '_eye', [k * 2 - 0.55, HY + 0.9, HZ - 6.2], [1.1, 0.7, 0.9], 'light', { r: [0, 0, k * 14], o: [k * 2, HY + 1.25, HZ - 5.8], sheet: 'night', opt: LIT(0.25) });
m.bone('jaw', 'head', [0, HY - 1.6, HZ - 4.4]);
m.box('jaw', 'jaw', [-1.5, HY - 3.2, HZ - 11], [3, 2, 8], 'muzzle', { r: [3, 0, 0], o: [0, HY - 2, HZ - 4.4], opt: { shade: -0.08 } });
m.box('jaw', 'gullet', [-1, HY - 1.8, HZ - 9.8], [2, 1, 6], 'night', { i: 0.05, sheet: 'night' });
for (const k of [1, -1]) m.box('jaw', (k > 0 ? 'right' : 'left') + '_tusk', [k * 1 - 0.5, HY - 2, HZ - 10.9], [1, 2, 1], 'bone', { r: [2, 0, 0], o: [0, HY - 2, HZ - 4.4], i: -0.12, sheet: 'bones', opt: { shade: 0.08 } });

// Hasta aquí, el tronco a la altura de siempre. Sube todo de una vez: lo que lo levanta son las patas
const UP = 3;
for (const b of m.bones.slice(1)) b.pivot[1] += UP;
for (const c of m.cubes) { c.from[1] += UP; if (c.origin) c.origin = [c.origin[0], c.origin[1] + UP, c.origin[2]]; }

// ── Patas largas y finas. La paletilla asoma por encima del lomo al andar ────
const paw = (bone, n, x, z) => {
    m.box(bone, n + '_paw', [x - 1.5, 0, z - 2.6], [3, 2, 4], 'fur', { i: 0.05, opt: { shade: -0.14 } });
    for (let i = 0; i < 3; i++) {
        m.box(bone, `${n}_toe_${i + 1}`, [x - 1.9 + i * 1.4, 0, z - 3.9], [1, 1, 2], 'fur', { i: 0.2, opt: { shade: -0.06 - (i % 2) * 0.06 } });
        m.box(bone, `${n}_claw_${i + 1}`, [x - 1.9 + i * 1.4, 0, z - 5.4], [1, 1, 2], 'beak', { i: -0.1, opt: { tip: 1 } });
    }
};
const FX = 3.5, FZ = -10.4, SOCK = { opt: { shade: -0.14 } };
m.bone('front_right_leg', 'chest', [FX, 19.4, FZ]);
m.box('front_right_leg', 'front_right_blade', [FX - 1.4, 18, FZ - 1.6], [2, 7, 4], 'fur', { r: [14, 0, 5], o: [FX, 20, FZ], i: 0.15, opt: { shade: 0.1 } });
m.box('front_right_leg', 'front_right_shoulder', [FX - 1.4, 12.4, FZ - 2.4], [3, 8, 5], 'fur', { r: [8, 0, -3], o: [FX, 19, FZ], i: 0.15, opt: { shade: 0.02 } });
m.box('front_right_leg', 'front_right_arm', [FX - 1, 9.2, FZ - 1], [2, 5, 3], 'fur', { i: 0.1, opt: { shade: -0.04 } });
m.plate('front_right_leg', 'front_right_elbow', [FX - 0.5, 9.6, FZ + 1.4], [1, 5, 4], 'hair', { r: [-16, 0, 0], o: [FX, 12, FZ + 2], opt: { flow: 'z', tip: 1, shade: -0.16 } });
m.bone('front_right_shin', 'front_right_leg', [FX, 10.4, FZ + 0.2]);
m.box('front_right_shin', 'front_right_cannon', [FX - 1, 1.8, FZ - 0.8], [2, 9, 2], 'fur', { i: -0.05, ...SOCK });
m.plate('front_right_shin', 'front_right_feather', [FX - 0.5, 4.6, FZ + 0.9], [1, 5, 2], 'hair', { r: [-10, 0, 0], o: [FX, 8, FZ + 1], opt: { flow: 'z', tip: 1, shade: -0.22 } });
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.4, FZ + 0.2]);
paw('front_right_hoof', 'front_right', FX, FZ);
const BX = 3, BZ = 14;
m.bone('back_right_leg', 'hips', [BX, 20, BZ]);
m.box('back_right_leg', 'back_right_thigh', [BX - 1.5, 12.4, BZ - 3.2], [3, 9, 5], 'fur', { r: [14, 0, -2], o: [BX, 19.6, BZ], i: 0.2, opt: { shade: 0.03 } });
m.bone('back_right_shin', 'back_right_leg', [BX, 13.4, BZ - 2]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 1, 7.4, BZ - 3.2], [2, 7, 3], 'fur', { r: [-36, 0, 0], o: [BX, 13.4, BZ - 2], i: 0.1, opt: { shade: -0.05 } });
m.bone('back_right_foot', 'back_right_shin', [BX, 8.4, BZ + 2]);
m.box('back_right_foot', 'back_right_hock', [BX - 1, 7.2, BZ + 1], [2, 2, 3], 'fur', { i: 0.05, opt: { shade: -0.04 } });
m.box('back_right_foot', 'back_right_cannon', [BX - 1, 1.6, BZ + 1], [2, 7, 2], 'fur', { r: [3, 0, 0], o: [BX, 8, BZ + 2], i: -0.05, ...SOCK });
m.plate('back_right_foot', 'back_right_feather', [BX - 0.5, 5.4, BZ + 2.8], [1, 4, 4], 'hair', { r: [-20, 0, 0], o: [BX, 8.4, BZ + 3.2], opt: { flow: 'z', tip: 1, shade: -0.2 } });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.4, BZ + 2]);
paw('back_right_hoof', 'back_right', BX, BZ + 2);

// ── La cola: larga, caída y deshilachada; en la punta ya es noche ────────────
const TURN = [64, -8, -14, -16, -12], LEN = [5, 5, 5, 5, 5], W = [2, 3, 4, 3, 2];
let z = 16, up = 'hips';
TURN.forEach((turn, i) => {
    const b = `tail_${i + 1}`, w = W[i], y = 17.4 + UP;
    m.bone(b, up, [0, y, z], [turn, 0, 0]);
    m.box(b, b, [-w / 2, y - w / 2, z - 0.6], [w, w, LEN[i] + 1], 'fur', { i: 0.05, opt: { shade: -0.04 * i } });
    if (i) for (const k of [1, -1]) m.plate(b, `${b}_brush_${k > 0 ? 1 : 2}`, [-(w - 1) / 2, y - 0.5 + k * w * 0.4, z], [w - 1, 1, 7], 'hair', { r: [k * -15, 0, 0], o: [0, y + k * w * 0.4, z], opt: { flow: 'z', tip: 1, shade: k > 0 ? 0 : -0.14 } });
    z += LEN[i]; up = b;
});
m.plate('tail_5', 'tail_end', [-1.5, 16.9 + UP, z - 0.6], [3, 1, 6], 'smoke', { sheet: 'night', opt: { shade: 0.1 } });
m.plate('tail_5', 'tail_end_2', [-0.5, 15.9 + UP, z - 0.6], [1, 3, 6], 'smoke', { sheet: 'night', opt: { shade: 0.06 } });
m.mirror();

m.locator('head', 'parte_fang', [0, HY + UP - 2, HZ - 11]);
m.locator('head', 'parte_eye', [2, HY + UP + 1.3, HZ - 6]);
m.locator('chest', 'parte_core', [0, 13.4 + UP, -1.2]);
m.locator('hips', 'parte_hide', [0, 19 + UP, 12]);
m.locator('front_right_hoof', 'parte_claw', [FX, 0.5, FZ - 5]);

const used = m.pack([/^(body|chest|hips|mane_.*)$/, /^(neck|neck_top|head|jaw|right_ear|left_ear)$/, /^(bones)$/, /^(night|eyes|heart)$/, /^tail/, /_right_(leg|shin|foot|hoof)$/, /_left_(leg|shin|foot|hoof)$/]);
require('./alpha_wolf_mueve')(m);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
