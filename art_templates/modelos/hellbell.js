// Hellbell, la serpiente de dos colas. Es una de las cinco Calamidades de la serie, y se ve entera, así que aquí no se inventa el cuerpo: enroscada en un travesaño, la piel
// rota en trozos con venas negras, las dos colas con su nudo y su aguja, un bulto negro y redondo como una campana, y de ahí a la cabeza un cuello de arrugas sin escamas; la
// boca abierta, dos colmillos como garfios y los ojos redondos con la pupila de gato. Nuestro es el color, el travesaño, que es un hueso colgado del badajo de la guarida, y
// cómo pelea: toca la campana con las agujas, y el cuello se estira como un fuelle.
//
// Va al doble en el juego. El travesaño queda justo debajo del badajo; todo lo demás cuelga por encima de tu cabeza.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas');
const m = new Model('hellbell', [512, 320]);
const RAD = Math.PI / 180, sin = a => Math.sin(a * RAD), cos = a => Math.cos(a * RAD);
m.paint = {
    mosaic: ['0c0709', '241519', '55413a', '9a8467', 'cdbb95', 'f1e8cd'],
    wrinkle: ['1c0d14', '44232f', '7a4650', 'ab7474', 'd3a59a', 'f0d3c2'],
    jet: ['020104', '0a0810', '16121f', '2b2539', '5a5072', 'c9c2e0'],
    bone: ['241c16', '54473a', '8c7a63', 'b8a68a', 'dccfb0', 'f5eed8'],
    iron: ['0b0a10', '1b1a24', '32313f', '565669', '8d8da3', 'd5d6e6'],
    hair: ['1a100b', '3b2617', '66462b', '967046', 'c6a273'],
    maw: ['08010a', '1f0410', '4a0a1c', '7d1a2a', 'b13c3c'],
    glow: ['5a1a04', 'b9540a', 'f2a51d', 'ffe06a', 'fffbe0'],
    wave: ['3a2160', '6b3fb0', 'a77bef', 'd9c0ff', 'ffffff'],
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 128, 0]); // todo cuelga del badajo

// ── El travesaño: un hueso atravesado, atado con una soga ────────────────────
const BY = 104;
m.box('body', 'rope', [-2, 110, -2], [4, 16, 4], 'hair', { r: [0, 20, 0], sheet: 'beam' });
m.box('body', 'rope_knot', [-3, 116, -3], [6, 5, 6], 'hair', { r: [0, 45, 0], sheet: 'beam', opt: { shade: 0.06 } });
m.box('body', 'lash', [-4, BY - 8, -8], [8, 16, 16], 'hair', { i: -0.4, sheet: 'beam', opt: { shade: -0.05 } });
[[-45, 14, 12, -5], [-31, 17, 13, -2.5], [-14, 28, 14, 0], [14, 17, 13, 2.5], [31, 14, 12, 5]].forEach(([x, w, h, r], i) => {
    const y = BY - h / 2 + Math.abs(x + w / 2) * 0.05;
    m.box('body', `beam_${i + 1}`, [x, y, -h / 2], [w, h, h], 'bone', { r: [0, 0, r], o: [x + w / 2, BY, 0], i: -0.05 * i, sheet: 'beam', opt: { shade: -0.08 + 0.02 * (i % 2) } });
    m.box('body', `beam_edge_${i + 1}`, [x, y + 1.5, -h / 2], [w, h - 3, h], 'bone', { r: [45, 0, r], o: [x + w / 2, BY, 0], i: -0.6, sheet: 'beam', opt: { shade: -0.12 } });
});
[-45.6, 43.6].forEach((x, i) => m.box('body', `beam_head_${i + 1}`, [x - (i ? 0 : 3), BY - 6 + 1.6, -8], [5, 13, 16], 'bone', { r: [0, 0, i ? 8 : -8], o: [x, BY, 0], sheet: 'beam', opt: { shade: 0.02 } }));

// ── Piezas: un tramo de cuerpo, redondo a fuerza de cruzar dos cajas ─────────
const tube = (bone, name, at, L, w, mat, o = {}) => {
    const cut = Math.max(1, Math.round(w * 0.22)), len = Math.ceil(L + w * 0.32), from = k => [at[0] - k / 2, at[1], at[2] - L - (len - L) / 2];
    m.box(bone, name, [from(w)[0], at[1] - (w - 2 * cut) / 2, from(w)[2]], [w, w - 2 * cut, len], mat, { ...o, sheet: o.sheet || 'snake' });
    m.box(bone, `${name}_b`, [at[0] - (w - 2 * cut) / 2, at[1] - w / 2, from(w)[2]], [w - 2 * cut, w, len], mat, { ...o, i: (o.i || 0) - 0.04, sheet: o.sheet || 'snake' });
};
const laid = (bone, name, a, b, w, mat, opt, sheet) => { // un tramo quieto, de a a b
    const v = c.less(b, a), d = c.one(v), r = [Math.asin(d[1]) / RAD, -Math.atan2(d[0], -d[2]) / RAD, 0];
    tube(bone, name, a, c.far(v), w, mat, { r, o: a, opt, sheet });
};

// ── Lo que está enroscado: el cuerpo pasa por encima, se parte en dos y cada cola da sus vueltas ─
const ring = (x, a, r) => [x, BY + r * sin(a), -r * cos(a)]; // a: 0 delante, 90 arriba, 180 detrás
const over = [[23, 100, -13.5], ring(23, 38, 13.6), ring(22, 78, 13.6), ring(20, 118, 13.4), ring(17, 156, 12.6)];
for (let i = 0; i < over.length - 1; i++) laid('body', `over_${i + 1}`, over[i], over[i + 1], 11, 'mosaic', { shade: 0.02 }, 'snake');
const wind = (side, x0, x1, a0, a1, n, w0, w1) => { // una hélice por el travesaño; cada vuelta, un hueso
    const at = Array.from({ length: n + 1 }, (_, i) => ring(x0 + (x1 - x0) * i / n, a0 + (a1 - a0) * i / n, 7 + (w0 + (w1 - w0) * i / n) / 2 - 0.6)), turns = Math.ceil(Math.abs(a1 - a0) / 360);
    for (let k = 1; k <= turns; k++) m.bone(`${side}_coil_${k}`, 'body', [x0 + (x1 - x0) * (k - 0.5) / turns, BY, 0]);
    for (let i = 0; i < n; i++) laid(`${side}_coil_${1 + Math.floor(i / n * turns)}`, `${side}_wind_${i + 1}`, at[i], at[i + 1], Math.round(w0 + (w1 - w0) * (i + 0.5) / n), 'mosaic', { shade: -0.02 }, 'coil');
    return at[n];
};
const fork = ring(17, 156, 12.6);
laid('body', 'fork', [19, BY + 8, 9], [9, BY + 5, 11.5], 9, 'mosaic', { shade: -0.04 }, 'coil');
laid('body', 'fork_2', [10, BY + 5, 11.5], [-8, BY + 3, 11], 8, 'mosaic', { shade: -0.04 }, 'coil');
const LEFT = wind('left', -7, -38, 164, 164 + 540, 13, 8, 7), RIGHT = wind('right', 19, 38, 150, 150 + 390, 9, 8, 7);

// ── El cuerpo que cuelga: baja, da la vuelta y sube hasta la campana ─────────
const TOP = [23, 101, -13.5], LEN = 8, LOOP = 19, NECK = 8, FOLD = 5.4, BELL = [-4, 84, -20];
const hang = (bell = BELL, out = 0) => { // el bucle siempre mide lo mismo: si la campana baja, sube él
    const path = low => [TOP, [25, (TOP[1] + low) / 2 + 4, -14 - out], [22, low + 5, -13 - out], [16, low, -13.5 - out], [10.5, low + 6, -14.5 - out], [bell[0] + 13, (low + bell[1]) / 2 + 4, -16 - out], [bell[0] + 11, bell[1] - 2, bell[2] + 2], [bell[0] + 7, bell[1] + 7, bell[2] + 1], bell];
    let a = -80, b = bell[1] - 6;
    for (let i = 0; i < 30; i++) { const mid = (a + b) / 2; if (c.length(c.spline(path(mid))) > LOOP * LEN) a = mid; else b = mid; }
    return c.follow(path((a + b) / 2), LOOP, LEN);
};
// El cuello sale de la campana y acaba en la cabeza. points: por dónde va, contado desde la campana. look: hacia dónde mira la cabeza.
const pose = ({ bell = BELL, out = 0, neck, look }) => ({ dirs: [...hang(bell, out), ...c.follow([[0, 0, 0], ...neck], NECK, FOLD), c.way(look)], look, twist: 9 });
const REST = pose({ neck: [[-5, -9, -6], [-8, -20, -9], [-8, -30, -13], [-5, -42, -20]], look: [-16, 6, 0] });
const all = LOOP + NECK + 1;
const names = c.build(m, {
    name: 'snake', parent: 'body', from: TOP, len: i => i < LOOP ? LEN : FOLD, rest: REST,
    draw: (i, bone, at, L) => {
        if (i < LOOP) return tube(bone, `loop_${i + 1}`, at, L, i > LOOP - 4 ? 10 : 11, 'mosaic', { i: -0.04 * (i % 2), opt: { shade: 0.03 - 0.02 * (i % 3) } });
        const k = i - LOOP, [x, y, z] = at;
        if (k === NECK) return head(bone, at);
        if (!k) bell(bone, at);
        // Un pliegue: el aro, el de debajo, girado, y el fuelle de dentro, que asoma cuando se estira
        const w = [13, 12, 12, 11, 11, 11, 12, 13][k];
        m.box(bone, `gut_${k + 1}`, [x - 4, y - 4, z - 9], [8, 8, 12], 'wrinkle', { i: -0.1, sheet: 'neck', opt: { shade: -0.22 } });
        m.box(bone, `fold_${k + 1}`, [x - w / 2, y - w / 2 + 1.5, z - 4.6], [w, w - 3, 3], 'wrinkle', { r: [k % 2 ? 7 : -5, k % 3 * 5 - 5, 0], o: at, sheet: 'neck', opt: { shade: 0.02 * (k % 3) } });
        m.box(bone, `fold_b_${k + 1}`, [x - w / 2 + 1.5, y - w / 2, z - 4.4], [w - 3, w, 3], 'wrinkle', { r: [k % 2 ? 7 : -5, k % 3 * 5 - 5, 0], o: at, i: 0.05, sheet: 'neck', opt: { shade: 0.03 * (k % 3) - 0.03 } });
        m.box(bone, `fold_c_${k + 1}`, [x - w / 2 + 1, y - w / 2 + 1, z - 2.4], [w - 2, w - 2, 2], 'wrinkle', { r: [k % 2 ? -6 : 8, 4 - k % 3 * 4, 45], o: at, i: -0.1, sheet: 'neck', opt: { shade: -0.08 } });
    },
});

// ── La campana: el bulto negro. No es de nada: suena ─────────────────────────
function bell(bone, [x, y, z]) {
    m.bone('bell', bone, [x, y, z + 1]);
    const o = [x, y, z + 1];
    m.box('bell', 'bell_core', [x - 8, y - 8, z - 7], [16, 16, 16], 'jet', { sheet: 'bell', opt: { shade: 0.02 } });
    m.box('bell', 'bell_x', [x - 11, y - 6, z - 5], [22, 12, 12], 'jet', { sheet: 'bell' });
    m.box('bell', 'bell_y', [x - 6, y - 11, z - 5], [12, 22, 12], 'jet', { sheet: 'bell', opt: { shade: 0.04 } });
    m.box('bell', 'bell_z', [x - 6, y - 6, z - 10], [12, 12, 22], 'jet', { sheet: 'bell', opt: { shade: -0.04 } });
    m.box('bell', 'bell_d', [x - 8.5, y - 8.5, z - 4], [17, 17, 10], 'jet', { i: 0.4, sheet: 'bell', opt: { shade: -0.02 } });
    m.box('bell', 'bell_neck', [x - 6, y - 6, z + 9], [12, 12, 4], 'wrinkle', { sheet: 'bell', opt: { shade: -0.1 } });
    for (const k of [1, 2]) { // el sonido, cuando sale
        m.bone(`ring_${k}`, 'bell', o);
        m.plate(`ring_${k}`, `ring_${k}`, [x - 15, y - 0.5 + (k - 1.5) * 0.3, z + 1 - 15], [30, 1, 30], 'sonar', { sheet: 'ring', opt: { paint: 'wave', rings: [[0.86, 0.99], [0.7, 0.74]] } });
    }
}

// ── La cabeza ────────────────────────────────────────────────────────────────
function head(bone, [x, y, z]) {
    const box = (b, n, f, size, mat, o = {}) => m.box(b, n, [x + f[0], y + f[1], z + f[2]], size, mat, { sheet: 'head', ...o, o: o.o && [x + o.o[0], y + o.o[1], z + o.o[2]] });
    m.bone('head', bone, [x, y, z]);
    box('head', 'nape', [-7, -6, -6], [14, 13, 8], 'wrinkle', { opt: { shade: -0.04 } });
    box('head', 'skull', [-8, -2, -17], [16, 9, 14], 'wrinkle', { opt: { shade: 0.02 } });
    box('head', 'skull_top', [-6, 6, -15], [12, 3, 13], 'wrinkle', { r: [-5, 0, 0], o: [0, 7, -4], opt: { shade: 0.08 } });
    box('head', 'snout', [-6.5, -2, -26], [13, 7, 10], 'wrinkle', { r: [-6, 0, 0], o: [0, 0, -16], opt: { shade: 0.05 } });
    box('head', 'snout_tip', [-5, -1.6, -30], [10, 5, 5], 'wrinkle', { r: [-10, 0, 0], o: [0, 0, -16], opt: { shade: 0.1 } });
    box('head', 'lip', [-7, -3.4, -27], [14, 2, 20], 'wrinkle', { r: [-6, 0, 0], o: [0, 0, -16], i: 0.1, opt: { shade: -0.12 } });
    box('head', 'palate', [-5.5, -4.2, -26], [11, 2, 23], 'maw', { r: [-6, 0, 0], o: [0, 0, -16] });
    box('head', 'right_brow', [2.4, 6, -19], [6, 3, 9], 'wrinkle', { r: [12, -14, -14], o: [5, 6, -12], opt: { shade: 0.1 } });
    box('head', 'right_cheek', [6, -5, -13], [4, 9, 10], 'wrinkle', { r: [0, 8, 8], o: [7, 0, -8], opt: { shade: -0.03 } });
    // Los pliegues que le cuelgan alrededor de la boca, como una piel que le viene grande
    [[8, -7, -11, 6, 9, -14], [7.4, -8, -5, 5, 8, 6], [6.6, -5, -18, 5, 6, -22]].forEach(([a, b, d, w, h, r], i) => box('head', `right_flap_${i + 1}`, [a - 1, b - 2, d - w / 2], [2, h, w], 'wrinkle', { r: [0, r, 10 - i * 4], o: [a, 2, d], sheet: 'flap', opt: { shade: 0.03 * i } }));
    m.bone('right_eye', 'head', [x + 7, y + 2.5, z - 15]);
    box('right_eye', 'right_eye', [3.8, -0.5, -18.4], [6, 6, 6], 'jet', { r: [0, -34, -6], o: [7, 2.5, -15], opt: { shade: 0.3 } });
    box('head', 'right_eye_ring', [3, -1.4, -17], [8, 8, 5], 'wrinkle', { r: [0, -34, -6], o: [7, 2.5, -15], opt: { shade: -0.14 } });
    // Los colmillos: tres tramos que se cierran hacia atrás, como un garfio
    const F = [4, -4, -24];
    box('head', 'right_gum', [2.4, -5.4, -26], [4, 3, 4], 'maw', { sheet: 'tooth', opt: { shade: 0.16 } });
    m.bone('right_fang', 'head', [x + F[0], y + F[1], z + F[2]]);
    box('right_fang', 'right_fang_1', [F[0] - 1, F[1] - 6, F[2] - 1], [2, 7, 2], 'bone', { r: [22, 0, 5], o: F, i: 0.25, sheet: 'tooth', opt: { shade: 0.12 } });
    box('right_fang', 'right_fang_2', [F[0] - 1 + 0.5, F[1] - 11.4, F[2] - 3.4], [2, 6, 2], 'bone', { r: [-8, 0, 3], o: [F[0], F[1] - 6, F[2] - 2.4], sheet: 'tooth', opt: { shade: 0.18 } });
    box('right_fang', 'right_fang_3', [F[0] - 0.5 + 0.8, F[1] - 15.6, F[2] - 2.6], [1, 5, 1], 'bone', { r: [-38, 0, 0], o: [F[0], F[1] - 11, F[2] - 2], i: 0.1, sheet: 'tooth', opt: { shade: 0.24 } });
    [[2, -21], [5.4, -18], [5.8, -13]].forEach(([a, d], i) => box('head', `right_tooth_${i + 1}`, [a - 0.5, -7 + i * 0.4, d], [1, 3, 1], 'bone', { r: [14, 0, 0], o: [a, -4, d], sheet: 'tooth', opt: { shade: 0.14 } }));
    m.bone('jaw', 'head', [x, y - 3, z - 3], [-34, 0, 0]);
    box('jaw', 'jaw', [-6, -8, -22], [12, 4, 20], 'wrinkle', { opt: { shade: -0.02 } });
    box('jaw', 'jaw_tip', [-4.5, -7.6, -26], [9, 3, 5], 'wrinkle', { opt: { shade: 0.04 } });
    box('jaw', 'jaw_hinge', [-7, -8, -7], [14, 7, 8], 'wrinkle', { opt: { shade: -0.1 } });
    box('jaw', 'jaw_in', [-4.5, -5, -23], [9, 2, 20], 'maw', { opt: { shade: 0.06 } });
    [[3.6, -24, 4], [4.8, -18, 3], [5, -12, 2]].forEach(([a, d, h], i) => box('jaw', `right_low_tooth_${i + 1}`, [a - 0.5, -4.4, d], [1, h, 1], 'bone', { r: [-8, 0, -4], o: [a, -4, d], sheet: 'tooth', opt: { shade: 0.14 } }));
    m.bone('tongue_1', 'jaw', [x, y - 3, z - 14]);
    m.plate('tongue_1', 'tongue_1', [x - 1.5, y - 3.4, z - 26], [3, 1, 12], 'maw', { sheet: 'tooth', opt: { shade: 0.34 } });
    m.bone('tongue_2', 'tongue_1', [x, y - 3, z - 26]);
    m.plate('tongue_2', 'right_tongue_2', [x, y - 3.3, z - 34], [1, 1, 9], 'maw', { r: [0, -14, 0], o: [x + 0.4, y - 3, z - 26], sheet: 'tooth', opt: { shade: 0.44 } });
    m.plate('tongue_2', 'left_tongue_2', [x - 1, y - 3.3, z - 34], [1, 1, 9], 'maw', { r: [0, 14, 0], o: [x - 0.4, y - 3, z - 26], sheet: 'tooth', opt: { shade: 0.44 } });
}

// ── Las dos colas: seis tramos, el nudo y la aguja ───────────────────────────
const TAIL = 7, TL = 7;
const tail = (side, from, points) => {
    const rest = { dirs: c.follow([from, ...points], TAIL, TL) };
    const list = c.build(m, {
        name: `${side}_tail`, parent: 'body', from, len: TL, rest,
        draw: (i, bone, at, L) => {
            if (i < TAIL - 1) return tube(bone, `${side}_tail_${i + 1}`, at, L, [7, 7, 6, 6, 5, 4][i], 'mosaic', { i: -0.03 * (i % 2), sheet: 'coil', opt: { shade: 0.02 * (i % 2) } });
            const [x, y, z] = at;
            m.box(bone, `${side}_knot`, [x - 2.5, y - 2.5, z - 5], [5, 5, 5], 'jet', { r: [0, 0, 45], o: at, sheet: 'needle', opt: { shade: 0.08 } });
            m.box(bone, `${side}_knot_2`, [x - 1.5, y - 1.5, z - 9], [3, 3, 5], 'iron', { sheet: 'needle', opt: { shade: -0.1 } });
            m.box(bone, `${side}_knot_3`, [x - 2, y - 2, z - 8.4], [4, 4, 2], 'jet', { r: [0, 0, 20], o: at, sheet: 'needle', opt: { shade: 0.12 } });
            m.box(bone, `${side}_needle`, [x - 1, y - 1, z - 19], [2, 2, 12], 'iron', { i: -0.2, sheet: 'needle', opt: { shade: 0.06 } });
            m.box(bone, `${side}_needle_tip`, [x - 0.5, y - 0.5, z - 27], [1, 1, 9], 'iron', { i: -0.05, sheet: 'needle', opt: { shade: 0.2 } });
        },
    });
    return { from, rest, names: list };
};
const left = tail('left', LEFT, [[-40, 88, -9], [-40, 74, -7], [-38, 62, -8], [-37, 50, -10]]);
const right = tail('right', RIGHT, [[41, 88, -8], [41, 72, -9], [37, 60, -11], [30, 60, -13], [26, 70, -14]]);
// Solo la cabeza es igual por los dos lados, así que se copia a mano lo suyo: lo demás ya tiene su derecha y su izquierda.
const flip = n => n.replace('right', 'left'), neg = v => v === 0 ? 0 : -v, X = m.bones.find(b => b.name === 'head').pivot[0];
for (const b of m.bones.filter(b => /^right_(eye|fang)$/.test(b.name))) m.bone(flip(b.name), b.parent, [2 * X - b.pivot[0], b.pivot[1], b.pivot[2]]);
for (const q of m.cubes.filter(q => /^right_/.test(q.name) && /^(head|jaw|right_eye|right_fang)$/.test(q.bone))) m.cubes.push({ ...q, bone: flip(q.bone), name: flip(q.name), from: [2 * X - q.from[0] - q.size[0], q.from[1], q.from[2]], rot: [q.rot[0], neg(q.rot[1]), neg(q.rot[2])], origin: q.origin && [2 * X - q.origin[0], q.origin[1], q.origin[2]], opt: { ...q.opt, mirrored: true } });

const used = m.pack([/^bell$/, /^beam$/, /^snake$/, /^ring$/, /^head$/, /^neck$/, /^coil$/, /^flap$/, /^needle$/, /^tooth$/]);
require('./hellbell_mueve')(m, { names, REST, pose, BELL, left, right, TAIL, TL, LOOP, NECK, FOLD });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
