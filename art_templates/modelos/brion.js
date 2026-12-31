// Brion, el arma vegetal que guarda las ruinas de la Ciudad Laberinto. Es una de las cinco Calamidades de la serie, y allí se ve poco: el cuerpo de una persona, desnudo y
// fuerte, con los brazos caídos y una costura en el pecho, y en vez de cabeza una bola enorme cubierta de pelusa. Eso se respeta tal cual. De las caderas para abajo no se ve
// nunca, y ahí empieza lo nuestro: los muslos se le abren en raíces que se agarran al suelo y a los ladrillos rojos, con el altar en medio; por la espalda le baja la raíz de la
// bola, que es la que manda; y la bola, que parece maciza, son ocho gajos: solo se abre cuando te pide Ren, y dentro hay luz.
//
// Va al doble en el juego. El altar queda entre las piernas, de 16 a 24 de alto en el taller, y tiene que verse.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas'), { euler } = require('./serpiente');
const m = new Model('brion', [256, 352]);
const RAD = Math.PI / 180;
m.paint = {
    stalk: ['2a3022', '4d5639', '7d865a', 'aeb485', 'd6d8b0', 'f2f2da'],
    burr: ['060b08', '0d1711', '172a1b', '274326', '476a34', '93b45c'],
    bark: ['1c120e', '35231a', '553a28', '7a573a', 'a0794f', 'c49c6c'],
    petal: ['3a0610', '6c0f1c', 'a51f2a', 'd4483c', 'f08a5c', 'ffcf90'],
    rock: ['3a120e', '6a2119', '93372a', 'b5523c', 'd17a5a', 'e8a582'],
    maw: ['120206', '2c0610', '560e1c', '8c1c2a', 'bc3a3a'],
    hair: ['10100a', '20200f', '34341c', '4c4a2c', '6c683f'],
    glow: ['7a2a08', 'd86a12', 'ffb428', 'ffe884', 'fffbe0'],
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 0, 0]);

// Una pieza de a a b: w de ancho, d de fondo
const limb = (bone, name, a, b, w, d, mat, o = {}) => {
    const v = c.less(b, a), L = c.far(v), n = v.map(x => -x / L), k = 1 / (1 + Math.max(n[1], -0.9999)), [x, , z] = n; // de «hacia arriba» a la dirección contraria
    const M = [[1 - x * x * k, x, -x * z * k], [-x, n[1], -z], [-x * z * k, z, 1 - z * z * k]];
    m.box(bone, name, [a[0] - w / 2, a[1] - Math.ceil(L), a[2] - d / 2], [w, Math.ceil(L), d], mat, { r: euler(M), o: a, ...o });
};
// Sobre el altar cuelga un capullo, con la punta a 13 bloques: lo que sobra de alto se le quita a las raíces, y al final baja todo entero
const LOW = 6;
const both = f => { f(1, 'right_'); }; // lo del lado izquierdo lo copia mirror()

// ── De cintura para abajo: caderas, muslos y raíces ──────────────────────────
m.box('body', 'pelvis', [-7, 40, -4], [14, 7, 8], 'stalk', { sheet: 'torso', opt: { shade: -0.05 } });
m.box('body', 'pelvis_low', [-5, 37, -3], [10, 5, 6], 'bark', { sheet: 'root', opt: { shade: -0.04 } });
both((k, s) => {
    m.box('body', s + 'hip', [3, 37, -5], [6, 9, 10], 'stalk', { r: [0, 0, -10], o: [6, 42, 0], sheet: 'torso', opt: { shade: -0.03 } });
    limb('body', s + 'thigh', [6, 43, 0], [12, 27, -1], 9, 9, 'stalk', { sheet: 'torso' });
    limb('body', s + 'thigh_front', [6.6, 40, -3], [11.6, 29, -3.6], 6, 4, 'stalk', { sheet: 'torso', opt: { shade: 0.05 } });
    // La corteza le sube desde la rodilla, cada hebra hasta donde ha llegado
    [[[8.6, 38, -5.4], [10, 27, -6], 1], [[12.4, 35, -5], [13, 26, -5.6], 2], [[14.6, 39, -1], [16, 27, -2], 2], [[7, 33, 2], [8.4, 25, 2], 2], [[11, 40, 4.6], [13, 27, 3.6], 1]].forEach(([a, b, w], i) => limb('body', `${s}climb_${i + 1}`, a, b, w, w, 'bark', { i: w === 1 ? 0.3 : 0, sheet: 'root', opt: { shade: 0.05 } }));
    m.box('body', s + 'knee', [7.5, 23, -5], [9, 7, 9], 'bark', { r: [4, 12, -14], o: [12, 27, -1], sheet: 'root', opt: { shade: 0.04 } });
    // La pierna se abre en cinco raíces: ninguna va hacia el altar
    [[[12, 26, -3], [15, 12, -9], [17, 0, -15], 4], [[14, 26, -1], [20, 13, -3], [25, 0, -4], 5], [[13, 26, 2], [18, 12, 8], [22, 0, 13], 4], [[11, 26, 2], [11, 12, 8], [12, 0, 14], 4], [[11, 25, -2], [11, 12, -4], [11, 0, -8], 3]].forEach(([a, b, d, w], i) => {
        limb('body', `${s}root_${i + 1}`, a, b, w, w, 'bark', { sheet: 'root', opt: { shade: -0.02 * i } });
        limb('body', `${s}root_low_${i + 1}`, [b[0], b[1] + 1, b[2]], [d[0], LOW + 2, d[2]], w - 1, w - 1, 'bark', { sheet: 'root', opt: { shade: -0.04 - 0.02 * i } });
        const out = c.one([d[0] - 9, 0, d[2]]);
        m.box('body', `${s}toe_${i + 1}`, [d[0] - 1.5, LOW + 0.1, d[2] - 7], [3, 2, 8], 'bark', { r: [0, Math.atan2(-out[0], -out[2]) / RAD, 0], o: [d[0], 0, d[2]], sheet: 'root', opt: { shade: -0.08 } });
    });
    m.box('body', s + 'root_knot', [16, 10, -7], [6, 5, 6], 'bark', { r: [10, 30, 20], o: [19, 12, -4], sheet: 'root', opt: { shade: 0.05 } });
});
// Lo que ha ido agarrando del laberinto
[[[17.5, 14, -11], [8, 5, 5], [8, 24, 18]], [[-24, 9, 2], [8, 5, 5], [-10, 60, -14]], [[-19, 16, 5], [6, 4, 5], [12, -20, 24]], [[20, 8, 8], [8, 5, 5], [0, -38, 8]]].forEach(([p, sz, r], i) => m.box('body', `brick_${i + 1}`, p, sz, 'rock', { r, o: p.map((v, j) => v + sz[j] / 2), sheet: 'brick', opt: { shade: 0.05 * (i % 2) } }));

// ── El tronco. Se gira por la cintura, como un tallo: los pies no se mueven ──
m.bone('waist', 'body', [0, 45, 0]);
m.box('waist', 'waist_core', [-5, 43, -3.5], [10, 9, 7], 'stalk', { sheet: 'torso', opt: { shade: -0.12 } });
[[0, 0], [24, 1], [-20, 2]].forEach(([r, i]) => m.box('waist', `waist_vine_${i + 1}`, [-6.5, 45 + i * 1.6, -5], [13, 1, 10], 'bark', { r: [r / 4, 0, r / 3], o: [0, 46 + i, 0], sheet: 'root', opt: { shade: 0.04 * i } }));
m.bone('belly', 'waist', [0, 49, 0]);
m.box('belly', 'belly', [-6, 46, -4], [12, 13, 8], 'stalk', { sheet: 'torso', opt: { shade: -0.04 } });
both((k, s) => {
    m.box('belly', s + 'oblique', [4.4, 46, -3.5], [4, 13, 7], 'stalk', { r: [0, 0, -9], o: [6, 47, 0], sheet: 'torso', opt: { shade: -0.02 } });
    [0, 1, 2].forEach(i => m.box('belly', `${s}ab_${i + 1}`, [0.2, 47 + i * 3.7, -5.2 - i * 0.2], [5, 3, 2], 'stalk', { r: [0, -8, 0], o: [0, 48, -4], i: 0.15, sheet: 'torso', opt: { shade: 0.07 } }));
});
m.bone('chest', 'belly', [0, 58, 0]);
m.box('chest', 'ribs', [-8, 55, -4.5], [16, 10, 9], 'stalk', { sheet: 'torso', opt: { shade: -0.03 } });
m.box('chest', 'chest', [-9, 60, -5], [18, 9, 10], 'stalk', { sheet: 'torso', opt: { shade: -0.06 } });
m.box('chest', 'neck', [-4, 67, -4], [8, 4, 8], 'stalk', { sheet: 'torso', opt: { shade: -0.12 } });
both((k, s) => {
    m.box('chest', s + 'pec', [0.3, 60.4, -7], [10, 8, 4], 'stalk', { r: [-7, -7, 5], o: [5, 65, -5], sheet: 'torso', opt: { shade: 0.08 } });
    m.box('chest', s + 'pec_low', [1.4, 59, -6.4], [8, 3, 3], 'stalk', { r: [6, -7, 7], o: [5, 60, -5], sheet: 'torso', opt: { shade: 0.0 } });
    m.box('chest', s + 'rib_1', [5.4, 56.6, -5.2], [4, 2, 4], 'stalk', { r: [0, -20, 16], o: [7, 57, -4], sheet: 'torso', opt: { shade: 0.04 } });
    m.box('chest', s + 'lat', [6, 53, -3], [5, 14, 7], 'stalk', { r: [0, 0, -13], o: [9, 66, 0], sheet: 'torso', opt: { shade: -0.05 } });
    m.box('chest', s + 'trap', [0.6, 67, -3.6], [11, 4, 8], 'stalk', { r: [0, 0, -17], o: [2, 71, 0], sheet: 'torso', opt: { shade: 0.03 } });
    m.box('chest', s + 'clavicle', [1.6, 68.6, -6], [10, 2, 2], 'stalk', { r: [0, -9, 5], o: [2, 69, -5], sheet: 'torso', opt: { shade: 0.12 } });
    m.box('chest', s + 'scapula', [1.4, 59, 3.6], [9, 10, 3], 'stalk', { r: [4, 8, -6], o: [5, 64, 5], sheet: 'torso', opt: { shade: 0.02 } });
    limb('chest', s + 'nerve', [3, 72, 4.6], [9.6, 62, 7], 2, 2, 'bark', { sheet: 'root', opt: { shade: 0.03 } });
    limb('chest', s + 'nerve_2', [8.8, 63, 6.6], [6, 55, 5], 1, 1, 'bark', { i: 0.2, sheet: 'root' });
    limb('chest', s + 'nerve_3', [4, 72, -4.6], [9, 68.6, -6.2], 1, 1, 'bark', { i: 0.25, sheet: 'root', opt: { shade: 0.06 } });
});
// La costura del pecho
m.box('chest', 'seam', [-0.5, 57, -7.8], [1, 12, 1], 'hair', { r: [-6, 0, 0], o: [0, 63, -7], sheet: 'orb', opt: { shade: -0.1 } });
[0, 1, 2, 3, 4, 5].forEach(i => m.box('chest', `stitch_${i + 1}`, [-1.5, 57.6 + i * 2, -8.2 + (i > 3 ? 0.3 * (i - 3) : 0)], [3, 1, 1], 'hair', { r: [0, 0, i % 2 ? 14 : -10], o: [0, 58 + i * 2, -7.6], i: -0.15, sheet: 'orb', opt: { shade: 0.14 } }));
// El trago: un bulto que le baja por dentro
m.bone('gulp', 'chest', [0, 68, -3]);
m.box('gulp', 'gulp', [-3, 65, -5], [6, 6, 5], 'light', { sheet: 'core', opt: { paint: 'glow', glow: true } });
// La raíz de la bola, por la espalda
[[72, 5.4, 4], [66, 6.4, 4], [60, 6, 3], [54, 4.6, 3]].forEach(([y, z, w], i) => limb(i < 2 ? 'chest' : i === 2 ? 'chest' : 'belly', `spine_${i + 1}`, [0, y, z], [i % 2 ? 0.8 : -0.8, y - 7, z + (i < 1 ? 1 : -0.8)], w, w, 'bark', { sheet: 'root', opt: { shade: 0.05 } }));

// ── Los brazos ───────────────────────────────────────────────────────────────
both((k, s) => {
    m.bone(s + 'arm', 'chest', [12.6, 67, 0], [0, 0, 5]);
    m.box(s + 'arm', s + 'deltoid', [9.4, 59, -4.5], [7, 9, 9], 'stalk', { r: [0, 0, -9], o: [12.6, 67, 0], sheet: 'arm', opt: { shade: 0.04 } });
    m.box(s + 'arm', s + 'deltoid_top', [9.6, 65, -3.5], [5, 4, 7], 'stalk', { r: [0, 0, -24], o: [12.6, 67, 0], sheet: 'arm', opt: { shade: 0.1 } });
    m.box(s + 'arm', s + 'deltoid_side', [14.4, 60, -3], [3, 7, 6], 'stalk', { r: [0, 0, -6], o: [15, 66, 0], sheet: 'arm', opt: { shade: 0.0 } });
    m.box(s + 'arm', s + 'arm', [10, 48, -3], [6, 14, 6], 'stalk', { sheet: 'arm', opt: { shade: -0.04 } });
    m.box(s + 'arm', s + 'biceps', [10.5, 51, -4.6], [5, 9, 3], 'stalk', { sheet: 'arm', opt: { shade: 0.06 } });
    m.box(s + 'arm', s + 'triceps', [10.4, 52, 1.6], [5, 9, 3], 'stalk', { sheet: 'arm', opt: { shade: -0.02 } });
    m.bone(s + 'forearm', s + 'arm', [13, 49, 0], [12, 0, -3]);
    m.box(s + 'forearm', s + 'elbow', [10.4, 46, -2.6], [5, 6, 6], 'stalk', { sheet: 'arm', opt: { shade: -0.06 } });
    m.box(s + 'forearm', s + 'forearm', [10, 38, -3.4], [6, 10, 7], 'stalk', { sheet: 'arm', opt: { shade: 0.02 } });
    m.box(s + 'forearm', s + 'wrist', [10.8, 32, -2.5], [4, 8, 5], 'stalk', { sheet: 'arm', opt: { shade: -0.02 } });
    limb(s + 'forearm', s + 'arm_vine', [15.6, 47, 2], [10.6, 39, 4], 1, 1, 'bark', { i: 0.2, sheet: 'root' });
    limb(s + 'forearm', s + 'arm_vine_2', [10.6, 40, 3.8], [10, 33, -2.6], 1, 1, 'bark', { i: 0.2, sheet: 'root' });
    m.bone(s + 'hand', s + 'forearm', [12.8, 32.6, 0]);
    m.box(s + 'hand', s + 'palm', [11, 26, -3.5], [4, 7, 7], 'stalk', { sheet: 'arm', opt: { shade: 0.02 } });
    m.bone(s + 'fingers', s + 'hand', [12.6, 27, 0]);
    m.bone(s + 'fingers_low', s + 'fingers', [12.2, 23.4, 0]);
    [0, 1, 2, 3].forEach(i => {
        const z = -3.5 + i * 1.8, L = [4, 5, 5, 4][i];
        m.box(s + 'fingers', `${s}finger_${i + 1}`, [11.2, 23, z], [2, 5, 2], 'stalk', { i: -0.12, sheet: 'arm', opt: { shade: 0.05 - 0.03 * (i % 2) } });
        m.box(s + 'fingers_low', `${s}finger_low_${i + 1}`, [11.2, 23.6 - L, z], [2, L, 2], 'bark', { i: -0.3, sheet: 'root', opt: { shade: 0.08 } }); // las puntas ya son raíz
    });
    m.bone(s + 'thumb', s + 'hand', [11.6, 31, -3], [-18, 0, -12]);
    m.box(s + 'thumb', s + 'thumb', [10.6, 25, -4.4], [2, 6, 2], 'stalk', { sheet: 'arm', opt: { shade: 0.06 } });
});

// ── La bola ──────────────────────────────────────────────────────────────────
const RB = 13, C = [0, 83, -0.5], LAT = [-76, -40, -4, 34, 76], W = [8, 11, 11, 8];
m.bone('orb', 'chest', [0, 71, 0]);
m.box('orb', 'collar', [-5, 69, -5], [10, 4, 10], 'burr', { r: [0, 45, 0], o: [0, 71, -0.5], sheet: 'orb', opt: { shade: -0.12 } });
m.box('orb', 'collar_2', [-4, 70, -4.5], [8, 3, 8], 'bark', { sheet: 'root', opt: { shade: -0.06 } });
m.box('orb', 'core_stem', [-2, 70, -2.5], [4, 8, 4], 'maw', { sheet: 'core', opt: { shade: 0.04 } });
m.bone('core', 'orb', C);
m.box('core', 'core', [C[0] - 5, C[1] - 8, C[2] - 5], [10, 14, 10], 'maw', { sheet: 'core', opt: { shade: 0.0 } });
m.box('core', 'core_wide', [C[0] - 7, C[1] - 6, C[2] - 7], [14, 9, 14], 'maw', { sheet: 'core', opt: { shade: 0.08 } });
m.bone('seed', 'core', C);
[0, 30, 60].forEach((r, i) => m.box('seed', `seed_${i + 1}`, [C[0] - 3, C[1] - 1, C[2] - 3], [6, 10 - i, 6], 'light', { r: [0, r, 0], o: C, sheet: 'core', opt: { paint: 'glow', glow: true } }));
m.box('seed', 'seed_tip', [C[0] - 2, C[1] + 7, C[2] - 2], [4, 4, 4], 'light', { r: [0, 45, 0], o: C, sheet: 'core', opt: { paint: 'glow', glow: true } });
const at = (lat, r = RB) => [0, C[1] + r * Math.sin(lat * RAD), C[2] - r * Math.cos(lat * RAD)];
for (let k = 1; k <= 8; k++) {
    m.bone(`gore_${k}`, 'orb', C, [0, (k - 1) * 45 + 8, 0]);
    let up = `gore_${k}`;
    const face = Math.cos(((k - 1) * 45 + 8 - 30) * RAD); // un solo brillo, arriba y a un lado
    for (let i = 0; i < 4; i++) {
        const a = at(LAT[i]), b = at(LAT[i + 1]), dy = b[1] - a[1], dz = b[2] - a[2], L = Math.hypot(dy, dz), th = Math.atan2(dz, dy) / RAD, mid = [0, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2], bone = `gore_${k}_${i + 1}`;
        m.bone(bone, up, a);
        up = bone;
        const long = Math.ceil(L) + 1, light = [-0.16, -0.06, 0.02, 0.0][i] + (i > 1 ? 0.24 : 0.08) * Math.max(0, face) ** 3;
        m.box(bone, `rind_${k}_${i + 1}`, [-W[i] / 2, mid[1] - long / 2, mid[2] - 1], [W[i], long, 3], 'burr', { r: [th, 0, 0], o: mid, i: -0.03 * ((k + i) % 2), sheet: 'orb', opt: { shade: light } });
        if (i > 0) m.plate(bone, `flesh_${k}_${i + 1}`, [-W[i] / 2 + 0.6 - (W[i] % 2 ? 0.1 : 0), mid[1] - long / 2 + 0.4, mid[2] + 1.4], [W[i] - 1, long - 1, 1], 'petal', { r: [th, 0, 0], o: mid, sheet: 'flesh', opt: { shade: 0.08 * (i - 1) } });
        if (i === 1 || i === 2) m.box(bone, `drop_${k}_${i}`, [-1, mid[1] - 2 + i, mid[2] + 1.8], [2, 3, 2], 'light', { r: [th, 0, 0], o: mid, sheet: 'core', opt: { paint: 'glow', glow: true } });
        // La pelusa: mechones cortos, todos peinados hacia arriba, y púas que solo se notan cuando se eriza
        const tuft = (n, x, y, w) => m.plate(bone, `tuft_${k}_${i + 1}_${n}`, [x - w / 2, mid[1] + y, mid[2] - 1.6], [w, 4, 1], 'burr', { r: [th - 24, n % 2 ? 6 : -6, n % 2 ? 9 : -9], o: [x, mid[1] + y, mid[2] - 0.8], sheet: 'orb', opt: { shade: light + 0.08 } });
        if (i < 3 || k % 2) { tuft(1, W[i] * 0.24, -1 + (k % 3), 3); if (i) tuft(2, -W[i] * 0.24, 0.4 - (k % 2) * 1.6, 3); }
        if (i > 0) {
            m.bone(`spike_${k}_${i}`, bone, [0, mid[1], mid[2] - 1], [th, 0, 0]);
            [[-W[i] * 0.22, 2], [W[i] * 0.26, -2]].forEach(([x, y], n) => m.box(`spike_${k}_${i}`, `spike_${k}_${i}_${n + 1}`, [x - 0.5, mid[1] + y, mid[2] - 2], [1, 1, 2], 'burr', { r: [n ? -8 : 10, n ? -10 : 10, 0], o: [x, mid[1] + y, mid[2] - 1], sheet: 'orb', opt: { shade: 0.3 } }));
        }
    }
}

for (const b of m.bones) if (b.name !== 'root' && b.name !== 'body') b.pivot = [b.pivot[0], b.pivot[1] - LOW, b.pivot[2]];
for (const b of m.cubes) { b.from = [b.from[0], b.from[1] - LOW, b.from[2]]; if (b.origin) b.origin = [b.origin[0], b.origin[1] - LOW, b.origin[2]]; }
m.mirror();
const used = m.pack([/^orb$/, /^flesh$/, /^core$/, /^torso$/, /^arm$/, /^root$/, /^brick$/]);
require('./brion_mueve')(m, require('./gestos'));
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
