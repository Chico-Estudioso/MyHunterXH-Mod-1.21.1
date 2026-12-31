// PilarDeath, quien te hace renacer la segunda vez. Un pilar blanco y liso. Dentro hay alguien muy alto, vendado de arriba abajo: cuando despierta, la piedra se abre en dos
// hojas, asoma de cintura para arriba y ahí se queda, atado al pilar por las mismas vendas que lo cubren. No tiene piernas ni anda. No enseña heridas: enseña remiendos, y se
// los cose. Dos brazos larguísimos hacen el trabajo y dos cortos, delante, no sueltan nunca la aguja. El pecho lo lleva cerrado con puntadas, y detrás está lo que se le ve
// cuando se queda sin fuerzas.
//
// Entre venda y venda se le ve la luz: en la cara, el cuello, el pecho, los brazos, los dedos y el hueco del pilar. Es lo que dice en qué postura está. Con la luz apagada,
// ahí solo se ve oscuro. Se enciende y se apaga cambiando de tamaño, así que no hace falta otra textura. Lo que se le sale en el Ren son lenguas aparte (flare_…).
//
// Va al doble en el juego. El eje del pilar es el centro del modelo.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const { arm } = require('./brazos');
const m = new Model('pilardeath', [256, 512]);
m.paint = {
    cloth: ['2d261d', '5a4f40', '8c7f69', 'b5a98f', 'd3c9b1', 'eee7d3'],
    dark: ['040609', '0b1016', '141c24', '202b35', '32414d'],
    bisque: ['5b6163', '8d9496', 'b7bcbb', 'd8dad6', 'ecece6', 'fbfaf4'],
    blue: ['141a22', '27323f', '40505f', '5e7181', '8496a2', 'b2c0c6'],
    ochre: ['241707', '4a3211', '775420', 'a07a35', 'c49f58', 'e3cb92'],
    wine: ['1c0709', '3a1115', '5e1f22', '823536', 'a65a54', 'cb9185'],
    thread: ['3a080a', '6d1215', 'a02423', 'c9423a', 'ea7c6b'],
    iron: ['1a2026', '38434c', '66747e', '98a6ae', 'c8d2d7', 'f6fbfd'],
    maw: ['020304', '070a0e', '0f151b', '1a242c', '2a3842'],
    light: ['0e5f8c', '1c9ccf', '56d3f2', 'b2f2ff', 'ffffff'],
    glow: ['0e5f8c', '1c9ccf', '56d3f2', 'b2f2ff', 'ffffff'],
};
const LIT = shade => ({ glow: true, shade }), RAD = Math.PI / 180;
const HIP = [0, 44, 0], AXIS = 8; // el pilar tiene el eje ocho píxeles por detrás de la persona
m.bone('root', null, [0, 0, AXIS]);

// ── El pilar: ocho caras, liso ───────────────────────────────────────────────
m.bone('pillar', 'root', [0, 0, AXIS]);
const stone = (bone, name, at, size, o = {}) => m.box(bone, name, at, size, 'bisque', { ...o, sheet: 'stone', opt: { whole: true, shade: o.shade || 0, ...(o.share ? { share: o.share } : {}) } });
// Un tambor de ocho caras: cuatro cajas cruzadas. R: del eje a cada cara
const drum = (bone, name, R, y, h, shade, paint = null, tilt = null) => {
    const side = Math.round(R * 0.83);
    for (let k = 0; k < 4; k++) m.box(bone, `${name}_${k + 1}`, [-R, y, AXIS - side / 2], [2 * R, h, side], paint || 'bisque', { r: [0, 45 * k, 0], o: [0, y + h / 2, AXIS], i: 0.01 * k, sheet: 'stone', opt: { whole: true, shade, share: 1 } });
};
stone('pillar', 'foot', [-19, 0, AXIS - 19], [38, 4, 38], { shade: -0.05 });
drum('pillar', 'base', 17, 4, 4, 0.02);
drum('pillar', 'shaft', 14, 8, 34, -0.02);
drum('pillar', 'lip', 15, 41, 4, 0.05);
for (const a of [90, 135, 180, 225, 270]) { // la mitad de atrás, que no se abre: el hueco en el que está metido
    const n = `back_${a}`;
    stone('pillar', n, [-6, 45, AXIS - 14], [12, 72, 3], { r: [0, a, 0], o: [0, 45, AXIS], shade: -0.02, share: 1 });
}
m.flat('pillar', 'hollow', [-10, 45, 16], [20, 72, 1], 'maw', { sheet: 'dark', opt: { shade: 0.1 } });
drum('pillar', 'neck', 15, 116, 4, 0.03);
drum('pillar', 'echinus', 17, 120, 3, 0);
stone('pillar', 'abacus', [-19, 123, AXIS - 19], [38, 6, 38], { shade: 0.05 });
stone('pillar', 'broken_1', [-15, 129, AXIS - 14], [19, 4, 27], { shade: 0.02 }); // arriba se partió: aguantaba algo
stone('pillar', 'broken_2', [-13, 133, AXIS - 6], [11, 5, 17], { r: [0, 6, 0], shade: 0.05 });
stone('pillar', 'broken_3', [6, 129, AXIS + 2], [9, 3, 11], { r: [0, -14, 0], shade: 0 });
// Las dos hojas: cada una, una cara en esquina y media de delante. Cerradas, el pilar está entero
const EDGE = 14 / Math.cos(22.5 * RAD), HINGE = [EDGE * Math.sin(67.5 * RAD) - 0.6, 45, AXIS - EDGE * Math.cos(67.5 * RAD)], OPEN = -204;
for (const [k, n] of [[1, 'right'], [-1, 'left']]) {
    m.bone(`${n}_door`, 'pillar', [HINGE[0] * k, HINGE[1], HINGE[2]], [0, OPEN * k, 0]);
    stone(`${n}_door`, `${n}_door_side`, [-6, 45, AXIS - 14], [12, 71, 3], { r: [0, -45 * k, 0], o: [0, 45, AXIS], shade: 0 });
    stone(`${n}_door`, `${n}_door_front`, [k > 0 ? 0 : -6, 45, AXIS - 14.02], [6, 71, 3], { shade: 0.03 });
}
// El fondo del hueco: la luz le hace de corona a toda la figura
m.bone('seam_slab', 'pillar', [0, 81, 16.2]);
m.flat('seam_slab', 'halo', [-9.5, 47, 15.2], [19, 68, 1], 'light', { sheet: 'lit', opt: LIT(-0.2) });

// ── Las vendas que lo atan: dan la vuelta al pilar, suben por encima del borde y se le meten en la cintura ─
m.bone('bind', 'pillar', [0, 26, AXIS]);
[[11, 4, 5, 0], [18, 3, -7, 1], [23.5, 5, 4, 2], [31, 3, -5, 3], [36, 4, 7, 4]].forEach(([y, h, tilt, k]) => {
    m.bone(`bind_${k + 1}`, 'bind', [0, y + h / 2, AXIS], [k % 2 ? 3 : -3, 0, tilt]);
    for (let j = 0; j < 4; j++) m.box(`bind_${k + 1}`, `bind_${k + 1}_${j + 1}`, [-15, y, AXIS - 6], [30, h, 12], 'cloth', { r: [0, 45 * j, 0], o: [0, y, AXIS], i: -0.4 + 0.1 * (k % 3) + 0.01 * j, sheet: 'wrap', opt: { shade: [0.02, -0.06, 0.05, -0.03, 0][k], share: 1 } });
});
m.bone('ties', 'pillar', [0, 44, 0]); // las que cruzan del pilar al cuerpo, por delante
[[-7, 22, 5, 0.1], [-3, 9, 4, -0.3], [2.5, -12, 5, -0.2], [6.5, -25, 4, 0.2]].forEach(([x, tilt, w, dz], i) => {
    m.bone(`tie_${i + 1}`, 'ties', [x, 40, -7.2], [14, 0, -tilt]);
    m.plate(`tie_${i + 1}`, `tie_${i + 1}`, [x - w / 2, 33, -7.6 + dz], [w, 19, 1], 'cloth', { sheet: 'ribbon', opt: { shade: [0.03, -0.04, 0.05, 0][i] } });
});
// Los cabos sueltos: cuelgan pegados a la piedra y alguno llega a la peana
const LOOSE = [[24, 37, 4, [10, 9, 8, 6]], [66, 25, 3, [6, 6, 5, 4]], [128, 38, 4, [10, 10, 8, 6]], [196, 30, 3, [8, 7, 6, 5]], [238, 38, 4, [9, 8, 7, 5]], [300, 36, 4, [9, 9, 8, 6]], [338, 22, 3, [5, 5, 4, 4]]];
const HANG = [[-84, 0], [-80, 14], [-66, -16], [-34, 24]], hang = a => HANG.map(([rise, off]) => [rise, a + off]);
LOOSE.forEach(([a, y, w, len], k) => s.build(m, { name: `trail_${k + 1}`, parent: 'bind', from: [14.6 * Math.sin(a * RAD), y, AXIS - 14.6 * Math.cos(a * RAD)], sign: -1, len: i => len[i], rest: hang(a), draw: (i, b, f, L) =>
    m.plate(b, b, [f[0] - w / 2, f[1] - 0.5, f[2] - L - 0.5], [w, 1, L + 1], 'cloth', { i: 0.03 * (i % 2), sheet: 'ribbon', opt: { shade: 0.03 * (k % 3) - 0.04 * i, ...(i === 3 ? { torn: 'down' } : {}) } }) }));

// ── El cuerpo ────────────────────────────────────────────────────────────────
m.bone('spin', 'root', [0, 0, 0]);
m.bone('body', 'spin', HIP);
// Una vuelta de venda detrás de otra, cada una torcida a su manera. Entre vuelta y vuelta queda la rendija por la que se ve la luz.
const wraps = (bone, name, [x, z], [w, d], list) => list.forEach(([y, h, rz, rx, g = 0], i) =>
    m.box(bone, `${name}_${i + 1}`, [x - w / 2 - g, y, z - d / 2 - g], [w + 2 * g, h, d + 2 * g], 'cloth', { r: [rx, 0, rz], o: [x, y + h / 2, z], i: 0.7 + 0.06 * (i % 3), sheet: 'wrap', opt: { shade: [0, -0.05, 0.04, -0.02][i % 4] } }));
// Un remiendo cosido con hilo rojo, por la cara de delante. z: por donde va lo que remienda
const patch = (bone, name, [x, y, z], [w, h], paint, tilt, seams) => {
    m.plate(bone, name, [x, y, z - 0.8], [w, h, 1], 'cloth', { r: [0, 0, tilt], o: [x + w / 2, y + h / 2, z], sheet: 'patch', opt: { paint } });
    seams.forEach(([dx, dy, flat], i) => m.box(bone, `${name}_stitch_${i + 1}`, [x + dx - (flat ? 1 : 0), y + dy - (flat ? 0 : 1), z - 1.1], flat ? [3, 1, 1] : [1, 3, 1], 'cloth', { r: [0, 0, tilt + (i % 2 ? 9 : -7)], o: [x + w / 2, y + h / 2, z], i: -0.12, sheet: 'thread', opt: { paint: 'thread', shade: 0.05 * (i % 3) } }));
};
m.box('body', 'waist', [-5, 30, -4], [10, 42, 8], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
m.box('body', 'chest', [-8, 70, -5], [16, 26, 10], 'cloth', { sheet: 'dark', opt: { paint: 'dark', shade: 0.02 } });
m.bone('seam_body', 'body', [0, 68, 0]);
m.box('seam_body', 'seam_waist', [-5, 32, -4], [10, 38, 8], 'light', { i: 0.35, sheet: 'lit', opt: LIT(-0.06) });
m.box('seam_body', 'seam_chest', [-8, 71, -5], [16, 24, 10], 'light', { i: 0.35, sheet: 'lit', opt: LIT(-0.02) });
wraps('body', 'waist_wrap', [0, 0], [10, 8], [[38, 3, -4, 2, 1], [43, 3, 5, 3, 1], [48, 3, -8, -2], [53, 3, 5, 4], [58, 3, -6, -3], [63, 3, 8, 2], [67.5, 3, -4, 3]]);
wraps('body', 'chest_wrap', [0, 0], [16, 10], [[70.5, 3, -5, 3], [75.5, 3, 6, -3], [80.5, 3, -7, 2], [85.5, 3, 6, 3], [90.4, 4, -4, -2]]);
m.box('body', 'collar', [-6, 94, -5], [12, 3, 10], 'cloth', { r: [0, 0, 3], sheet: 'wrap', opt: { shade: 0.03 } });
patch('body', 'patch_3', [-4, 56, -4.7], [6, 7], 'wine', 4, [[0, 2], [0, 5], [5, 4], [3, 0, 1]]);
patch('body', 'patch_4', [-1, 47, -4.7], [5, 6], 'blue', -9, [[0, 3], [4, 2], [2, 5, 1]]);

// El pecho, cosido: dos paños que se cierran por el medio. Detrás, un hueco con lo que guarda
m.flat('body', 'chest_hole', [-5, 73, -6.1], [10, 18, 1], 'maw', { sheet: 'dark' });
for (const k of [1, -1]) for (let i = 0; i < 4; i++) m.box('body', `rib_${k > 0 ? 'right' : 'left'}_${i + 1}`, [k > 0 ? 2.6 : -5.6, 75 + i * 4, -6.5], [3, 1, 1], 'bisque', { r: [0, 0, -14 * k], o: [5 * k, 75.5 + i * 4, -6], sheet: 'patch', opt: { whole: true, shade: -0.1, share: 1 } });
m.bone('core', 'body', [0, 82, -6]);
m.box('core', 'core', [-2.5, 79.5, -7], [5, 5, 2], 'light', { r: [0, 0, 45], sheet: 'lit', opt: LIT(0.1) });
m.box('core', 'core_cross', [-1, 76.5, -6.7], [2, 11, 1], 'light', { sheet: 'lit', opt: LIT(0) });
for (const [k, n] of [[1, 'right'], [-1, 'left']]) {
    m.bone(`${n}_flap`, 'body', [6.8 * k, 82, -6.2]);
    m.box(`${n}_flap`, `${n}_flap`, [k > 0 ? 0 : -7, 72, -6.9], [7, 20, 1], 'cloth', { r: [0, 0, -3 * k], o: [3.5 * k, 82, -7], i: 0.1, sheet: 'wrap', opt: { shade: 0.05 } });
}
m.bone('stitches', 'body', [0, 82, -7.4]);
for (let i = 0; i < 6; i++) m.box('stitches', `stitch_${i + 1}`, [-2, 73.4 + i * 3.1, -7.3], [4, 1, 2], 'cloth', { r: [0, 0, i % 2 ? 24 : -20], i: -0.14, sheet: 'thread', opt: { paint: 'thread', shade: 0.04 * (i % 3) } });

// ── La cabeza: vendada del todo. Lo ancho de la rendija es la mirada; la costura, la boca ─
m.bone('head', 'body', [0, 97, 0]);
m.box('head', 'throat', [-3, 95, -3], [6, 6, 6], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
m.box('head', 'skull', [-5, 99, -6], [10, 14, 10], 'cloth', { sheet: 'dark', opt: { paint: 'dark', shade: 0.02 } });
m.bone('seam_head', 'head', [0, 105, -1]);
m.box('seam_head', 'seam_throat', [-3, 95, -3], [6, 5, 6], 'light', { i: 0.35, sheet: 'lit', opt: LIT(-0.04) });
m.box('seam_head', 'seam_skull', [-5, 100, -6], [10, 12, 10], 'light', { i: 0.35, sheet: 'lit', opt: LIT(0.04) });
wraps('head', 'head_wrap', [0, -1], [10, 10], [[99, 5, -4, 2], [107.6, 2, -9, 2], [110.4, 3, 5, -4]]);
m.box('head', 'head_cross', [-6, 108, -7], [12, 2, 12], 'cloth', { r: [0, 0, 27], o: [0, 109, -1], i: 0.02, sheet: 'wrap', opt: { shade: 0.06 } });
m.box('head', 'crown', [-4, 112.6, -5], [8, 2, 8], 'cloth', { r: [0, 20, 4], sheet: 'wrap', opt: { shade: 0.02 } });
for (let i = 0; i < 5; i++) m.box('head', `mouth_${i + 1}`, [-3.5 + i * 1.5, 100 + (i % 2) * 0.4, -7.1], [1, 3, 1], 'cloth', { r: [0, 0, i % 2 ? 14 : -12], o: [-3 + i * 1.5, 101.5, -7], i: -0.18, sheet: 'thread', opt: { paint: 'thread' } });
for (const [k, n] of [[1, 'right'], [-1, 'left']]) { // dos cabos sueltos, por detrás
    s.build(m, { name: `${n}_tail`, parent: 'head', from: [k * 3, 107, 3], sign: 1, len: i => [7, 8, 7][i], rest: [[10, 50 * k], [-52, 72 * k], [-74, 60 * k]], draw: (i, b, f, L) =>
        m.plate(b, b, [f[0] - 1.5, f[1] - 0.5, f[2] - 0.5], [3, 1, L + 1], 'cloth', { i: 0.02 * i, sheet: 'ribbon', opt: { shade: 0.03 - 0.04 * i } }) });
}

// ── Los brazos largos ───────────────────────────────────────────────────────
const right = arm({ name: 'right_arm', at: [12, 91, -2], pivot: HIP, len: [27, 26, 9], hint: [1, -0.15, 0.55] });
const left = arm({ name: 'left_arm', at: [-12, 91, -2], pivot: HIP, len: [27, 26, 9], hint: [-1, -0.15, 0.55] });
const HOLD = { R: [20, 48, -9], H: [-72, -8], L: [-20, 50, -11], K: [-66, 10] };
for (const [a, k, n, at, hand] of [[right, 1, 'right', HOLD.R, HOLD.H], [left, -1, 'left', HOLD.L, HOLD.K]]) {
    m.bone(`${n}_girdle`, 'body', a.at); // el hombro entero se recoge hacia dentro para caber en el pilar
    m.box(`${n}_girdle`, `${n}_shoulder`, [k > 0 ? 7 : -17, 87, -6], [10, 7, 9], 'cloth', { r: [0, 0, -12 * k], o: [12 * k, 91, -2], sheet: 'wrap', opt: { shade: 0.02 } });
    m.box(`${n}_girdle`, `${n}_pauldron`, [k > 0 ? 10 : -20, 93, -8], [10, 3, 12], 'bisque', { r: [0, 0, -16 * k], o: [12 * k, 91, -2], sheet: 'stone', opt: { shade: 0.04, whole: true } }); // cáscara del pilar, que se le ha quedado pegada
    m.box(`${n}_girdle`, `${n}_pauldron_chip`, [k > 0 ? 17 : -20, 87, -6], [3, 7, 8], 'bisque', { r: [0, 0, -16 * k], o: [12 * k, 91, -2], sheet: 'stone', opt: { shade: -0.02, whole: true } });
    s.build(m, { name: `${n}_arm`, parent: `${n}_girdle`, from: a.at, sign: -1, len: i => a.len[i], rest: a.aim(at, hand), draw: (i, b, f, L) => {
        const w = [6, 5, 0][i];
        if (i < 2) {
            m.box(b, b, [f[0] - w / 2, f[1] - w / 2, f[2] - L - 1], [w, w, L + 2], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
            m.bone(`${n}_seam_${i + 1}`, b, [f[0], f[1], f[2] - L / 2]);
            m.box(`${n}_seam_${i + 1}`, `${n}_seam_${i + 1}`, [f[0] - w / 2, f[1] - w / 2, f[2] - L], [w, w, L], 'light', { i: 0.35, sheet: 'lit', opt: LIT(-0.02) });
            const step = L / 5;
            for (let j = 0; j < 5; j++) m.box(b, `${b}_wrap_${j + 1}`, [f[0] - w / 2, f[1] - w / 2, f[2] - j * step - 3.6], [w, w, 3], 'cloth', { r: [(j % 2 ? 9 : -7), (j % 3 - 1) * 8, 0], o: [f[0], f[1], f[2] - j * step - 2.1], i: 0.7 + 0.08 * (j % 2), sheet: 'wrap', opt: { shade: [0, -0.05, 0.05, -0.02, 0.03][j] } });
            if (i === 1) m.plate(b, `${n}_arm_patch`, [f[0] - 2, f[1] - 1.6, f[2] - 1.4], [4, 4, 1], 'cloth', { sheet: 'patch', opt: { paint: k > 0 ? 'ochre' : 'blue' } });
            return;
        }
        m.box(b, `${n}_wrist`, [f[0] - 3, f[1] - 2.5, f[2] - 3], [6, 5, 4], 'cloth', { i: 0.35, sheet: 'wrap', opt: { shade: 0.05 } });
        m.box(b, `${n}_palm`, [f[0] - 4, f[1] - 2, f[2] - L - 1], [8, 4, 8], 'cloth', { sheet: 'dark', opt: { paint: 'dark', shade: 0.03 } });
        m.box(b, `${n}_palm_wrap`, [f[0] - 4, f[1] - 2, f[2] - L + 1], [8, 4, 3], 'cloth', { r: [0, 12 * k, 0], i: 0.6, sheet: 'wrap' });
        m.bone(`${n}_seam_3`, b, [f[0], f[1], f[2] - 6]);
        m.box(`${n}_seam_3`, `${n}_seam_3`, [f[0] - 4, f[1] - 2, f[2] - L], [8, 4, 7], 'light', { i: 0.35, sheet: 'lit', opt: LIT(0.06) });
        for (let j = 0; j < 4; j++) {
            const x = f[0] - 3.3 + j * 2.2, B = `${n}_finger_${j + 1}`, z = f[2] - L - 0.6, l = [7, 8, 8, 6][j];
            m.bone(B, b, [x, f[1], z], [-6, (1.5 - j) * 6, 0]);
            m.box(B, B, [x - 1, f[1] - 1, z - l], [2, 2, l + 1], 'cloth', { i: 0.12, sheet: 'wrap', opt: { shade: 0.02 * (j % 2) } });
            m.bone(`${B}_tip`, B, [x, f[1], z - l + 0.5], [-16, 0, 0]);
            m.box(`${B}_tip`, `${B}_tip`, [x - 1, f[1] - 1, z - 2 * l + 1], [2, 2, l], 'cloth', { i: -0.05, sheet: 'dark', opt: { paint: 'dark', shade: 0.06 } });
            m.bone(`${n}_nail_${j + 1}`, `${B}_tip`, [x, f[1], z - 1.5 * l + 0.8]); // la luz llega hasta los dedos
            m.box(`${n}_nail_${j + 1}`, `${n}_nail_${j + 1}`, [x - 1, f[1] - 1, z - 2 * l + 2], [2, 2, l - 2], 'light', { i: 0.1, sheet: 'lit', opt: { ...LIT(0.06), share: 2 } });
        }
        m.bone(`${n}_thumb`, b, [f[0] - 3.6 * k, f[1], f[2] - 3], [-10, 40 * -k, 0]);
        m.box(`${n}_thumb`, `${n}_thumb`, [f[0] - 3.6 * k - 1, f[1] - 1, f[2] - 11], [2, 2, 9], 'cloth', { i: 0.1, sheet: 'wrap', opt: { shade: -0.03 } });
    } });
}

// ── Lo que se le sale en el Ren: lenguas de luz. Con la luz normal no están ─
const flare = (name, parent, at, rot, w, h, shade = 0) => {
    m.bone(name, parent, at, rot);
    m.plate(name, name, [at[0] - w / 2, at[1], at[2] - 0.5], [w, h, 1], 'lick', { sheet: 'flare', opt: { paint: 'light', glow: true, shade } });
};
flare('flare_1', 'head', [0, 111, 0], [0, 0, 0], 10, 24, 0.05);
flare('flare_2', 'right_girdle', [13, 94, -4], [0, 10, -40], 12, 32); flare('flare_3', 'left_girdle', [-13, 94, -4], [0, -10, 40], 12, 32);
flare('flare_4', 'head', [5, 107, 1], [0, 8, -14], 7, 19); flare('flare_5', 'head', [-5, 107, 1], [0, -8, 14], 7, 19);
flare('flare_6', 'body', [4.5, 60, -3], [0, 14, -66], 11, 32, -0.05); flare('flare_7', 'body', [-4.5, 60, -3], [0, -14, 66], 11, 32, -0.05);

for (const [k, n, i] of [[1, 'right', 8], [-1, 'left', 9]]) for (const [j, b, y] of [[0, 2, 2.6], [2, 3, 1.6]]) { // y del antebrazo y de la mano, hacia arriba y hacia fuera
    const at = m.bones.find(q => q.name === `${n}_arm_${b}`).pivot;
    flare(`flare_${i + j}`, `${n}_arm_${b}`, [at[0], at[1] + y, at[2] - (b === 2 ? 15 : 5)], [b === 2 ? -34 : -52, 90 * k, 0], b === 2 ? 11 : 9, b === 2 ? 24 : 16);
}

// ── Los brazos cortos: la aguja y el hilo ───────────────────────────────────
const sewR = arm({ name: 'right_sew', at: [6, 72, -5], pivot: HIP, len: [11, 11, 4], hint: [1, -0.8, -0.1] });
const sewL = arm({ name: 'left_sew', at: [-6, 72, -5], pivot: HIP, len: [11, 11, 4], hint: [-1, -0.8, -0.1] });
const SEW = { R: [6, 69, -15], H: [-6, -58], L: [-6, 65, -13], K: [16, 66] }, STITCH = [0, 74, -5.9];
for (const [a, k, n, at, hand] of [[sewR, 1, 'right', SEW.R, SEW.H], [sewL, -1, 'left', SEW.L, SEW.K]]) {
    s.build(m, { name: `${n}_sew`, parent: 'body', from: a.at, sign: -1, len: i => a.len[i], rest: a.aim(at, hand), draw: (i, b, f, L) => {
        if (i < 2) {
            m.box(b, b, [f[0] - 1.5, f[1] - 1.5, f[2] - L], [3, 3, L + 1], 'cloth', { sheet: 'dark', opt: { paint: 'dark' } });
            [1, 5, 8].forEach((z, j) => m.box(b, `${b}_wrap_${j + 1}`, [f[0] - 1.5, f[1] - 1.5, f[2] - z - 2], [3, 3, 2], 'cloth', { r: [j % 2 ? 10 : -8, 0, 0], o: [f[0], f[1], f[2] - z - 1], i: 0.45, sheet: 'wrap', opt: { shade: 0.03 * j } }));
            m.bone(`${n}_seam_sew_${i + 1}`, b, [f[0], f[1], f[2] - L / 2]);
            m.box(`${n}_seam_sew_${i + 1}`, `${n}_seam_sew_${i + 1}`, [f[0] - 1.5, f[1] - 1.5, f[2] - L], [3, 3, L], 'light', { i: 0.2, sheet: 'lit', opt: { ...LIT(-0.04), share: 1 } });
            return;
        }
        m.box(b, `${b}_hand`, [f[0] - 2, f[1] - 1.5, f[2] - L], [4, 3, 5], 'cloth', { i: 0.1, sheet: 'wrap', opt: { shade: 0.04 } });
        for (let j = 0; j < 3; j++) m.box(b, `${b}_finger_${j + 1}`, [f[0] - 1.9 + j * 1.4, f[1] - 1.3, f[2] - L - 3], [1, 2, 4], 'cloth', { r: [16, 0, 0], o: [f[0], f[1], f[2] - L], sheet: 'wrap', opt: { shade: -0.02 } });
        if (k < 0) return;
        const o = [f[0], f[1], f[2] - L - 1]; // la aguja, larga como un antebrazo y un poco curva, cruzada en la mano
        m.bone('needle', b, o, [8, -20, 0]);
        m.box('needle', 'needle_mid', [o[0] - 5, o[1] - 0.5, o[2] - 0.5], [10, 1, 1], 'iron', { i: 0.12, sheet: 'iron', opt: { shade: 0.06 } });
        m.box('needle', 'needle_tip', [o[0] - 12, o[1] - 0.5, o[2] - 0.5], [8, 1, 1], 'iron', { r: [0, -16, 0], o: [o[0] - 5, o[1], o[2]], i: -0.1, sheet: 'iron', opt: { shade: 0.12 } });
        m.box('needle', 'needle_eye_top', [o[0] + 4.6, o[1] + 0.5, o[2] - 0.5], [4, 1, 1], 'iron', { sheet: 'iron' });
        m.box('needle', 'needle_eye_low', [o[0] + 4.6, o[1] - 1.5, o[2] - 0.5], [4, 1, 1], 'iron', { sheet: 'iron', opt: { shade: -0.06 } });
        m.box('needle', 'needle_eye_end', [o[0] + 8, o[1] - 1.5, o[2] - 0.5], [1, 3, 1], 'iron', { sheet: 'iron', opt: { shade: 0.04 } });
    } });
}
s.build(m, { name: 'thread', parent: 'body', from: STITCH, sign: -1, len: 10, rest: [[0, 0]], draw: (i, b, f, L) => m.box(b, b, [f[0] - 0.5, f[1] - 0.5, f[2] - L], [1, 1, L], 'cloth', { i: -0.2, sheet: 'thread', opt: { paint: 'thread', shade: 0.08 } }) });

const used = m.pack([/^stone$/, /^dark$/, /^wrap$/, /^lit$/, /^flare$/, /^ribbon$/, /^patch$/, /^thread$/, /^iron$/]);
require('./pilardeath_mueve')(m, { right, left, HOLD, sewR, sewL, SEW, STITCH, LOOSE, HANG, hang, OPEN });
// Todo está dibujado alrededor de la persona; el centro del modelo es el del pilar, que es lo que pisa el suelo.
for (const b of m.bones) b.pivot = [b.pivot[0], b.pivot[1], b.pivot[2] - AXIS];
for (const c of m.cubes) { c.from = [c.from[0], c.from[1], c.from[2] - AXIS]; if (c.origin) c.origin = [c.origin[0], c.origin[1], c.origin[2] - AXIS]; }
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
