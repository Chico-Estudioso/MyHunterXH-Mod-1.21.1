// Hisoka, como en la serie: alto, ancho de hombros y con la cintura muy estrecha. Chaquetilla celeste con las mangas abombadas y los cuatro palos de la baraja, faja y vendas rosas, un pañuelo
// amarillo atado a la cadera, zapatos de punta vuelta, el pelo rojo hacia arriba como una llama, y la estrella y la lágrima en la cara.
'use strict';
const { Model } = require('./taller');
const m = new Model('hisoka_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, rings, lock, mark, SUITS, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { top: 'cloth', scarf: 'cloth', band: 'cloth', navy: 'husk', plum: 'hair' });
m.paint = {
    skin: ramp('ecdfe2', { dark: 0.42, light: 1.1 }), hair: ramp('d8304a', { dark: 0.26, light: 1.4 }), plum: ramp('4c2f7c', { dark: 0.28 }), top: ramp('a6d4ea', { dark: 0.36, light: 1.16 }), scarf: ramp('ecd95e', { dark: 0.36 }), band: ramp('d9718f', { dark: 0.34 }), navy: ramp('2c3f70', { dark: 0.3 }),
    dark: ['1c0e14', '2c1620', '3c2030', '4e2c40', '623a52'], white: ['c8ccd4', 'dfe2e8', 'f0f2f6', 'fafbfd', 'ffffff'], maw: ['2a0a14', '4a1424', '6e2236', '94384c', 'b85466'], lip: ['7a4654', '9a5e6c', 'b67884', 'cc929c', 'e0b0b8'], nail: ['5e4a62', '7c667e', '9a849a', 'b8a4b6', 'd6c6d2'],
    ink: ['241638', '33204e', '432c66', '553a80', '6a4c98'], red: ['7a0c20', 'a0122c', 'c41c38', 'dc3a50', 'ee6070'], star: ['c01860', 'd82474', 'ee3a8c', 'f862a6', 'ff90c4'], drop: ['1c8a66', '2ca87c', '40c494', '68dab0', '98eccc'],
    eye: ['6a4808', '94680e', 'c08c1c', 'e6b43a', 'fcd870'], gum: ['c42a78', 'e0428e', 'f860a4', 'ff8cc0', 'ffb8da'], glow: ['c42a78', 'e0428e', 'f860a4', 'ff8cc0', 'ffb8da'],
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
skeleton({
    hip: [3.6, 36, 0], knee: [4, 20.8, -0.5], ankle: [4.2, 5.2, 0.8], chest: 41.6, neck: [0, 51.4, 0], jaw: [0, 54, 0],
    shoulder: [8, 48.4, 0], elbow: [10, 38.8, 0.2], wrist: [11, 29.8, -0.8], index: [11.4, 26, -2.2], fingers: [11.4, 26, -0.2], thumb: [10.5, 28.4, -2.6],
});
m.bone('flame', 'head', [0, 61, 0]); m.bone('scarf_back', 'body', [0, 37, 4]); sides((n, k, at) => m.bone(n + '_tie', 'body', at([0.8, 36.6, -4.4])));

// ── Las piernas: bombachos recogidos en el tobillo, vendas y zapatos de punta ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', y = [0, -k * 7, 0];
    limb(T, 'thigh', at([3.8, 37, 0.1]), at([4.1, 19.8, -0.4]), 7, 8, 'top'); limb(T, 'thigh_out', at([5.6, 34.6, 0.2]), at([5.8, 22.6, -0.2]), 4, 6, 'top', tan(0.05)); limb(T, 'fold', at([3.4, 32.6, -3.9]), at([5.4, 25, -4]), 1, 1, 'top', tan(-0.14)); limb(T, 'fold', at([5.2, 24, -4]), at([3, 21.6, -4]), 1, 1, 'top', tan(-0.18));
    cube(T, 'knee', at([4, 20.8, -0.7]), [6, 5, 7], 'top', [0, 0, 0], tan(0.03));
    limb(S, 'shin', at([4, 21.6, -0.3]), at([4.2, 10.6, 0.6]), 7, 8, 'top', tan(-0.02)); limb(S, 'calf', at([5.2, 18.4, 1.6]), at([5.4, 11.4, 1.8]), 5, 6, 'top', tan(0.02)); limb(S, 'fold', at([5.4, 19, -3.9]), at([3.4, 14.4, -3.4]), 1, 1, 'top', tan(-0.15));
    cube(S, 'puff', at([4.2, 9.8, 0.7]), [8, 3, 9], 'top', [0, 0, 0], tan(0.05)); cube(S, 'gather', at([4.2, 7.9, 0.8]), [6, 1, 7], 'top', [0, 0, 0], tan(-0.2)); rings(S, 'ankle', at([4.2, 7.6, 0.8]), at([4.2, 3.8, 0.8]), 5, 6, 'band', 3);
    cube(F, 'heel', at([4.2, 2.6, 2.2]), [5, 4, 6], 'navy', y); cube(F, 'stack', at([4.2, 0.6, 3.4]), [4, 1, 4], 'navy', y, tan(-0.24)); cube(F, 'vamp', at([4.4, 2, -3.2]), [5, 4, 6], 'navy', [10, -k * 7, 0], tan(0.05)); cube(F, 'point', at([4.8, 1.4, -8]), [4, 3, 5], 'navy', [4, -k * 7, 0], tan(0.08));
    cube(F, 'curl', at([5.1, 1.8, -11]), [3, 2, 3], 'navy', [-26, -k * 7, 0], tan(0.12)); cube(F, 'curl', at([5.3, 3.4, -12.6]), [2, 3, 2], 'navy', [-10, -k * 7, 0], tan(0.16)); cube(F, 'curl', at([5.3, 5.2, -12]), [1, 2, 1], 'navy', [34, -k * 7, 0], tan(0.22));
});

// ── La cadera: el pañuelo atado delante, con el pico por detrás ──────────────
cube('body', 'pelvis', [0, 35.4, 0.2], [11, 5, 8], 'top', [0, 0, 0], tan(-0.04)); cube('body', 'scarf', [0, 37.8, 0.1], [11, 3, 9], 'scarf'); cube('body', 'scarf_fold', [0, 38.6, 0.1], [12, 1, 9], 'scarf', [0, 0, 0], tan(0.1));
[[36.4, 12, 3, 4.6, 0], [34, 10, 3, 5, -0.03], [31.8, 7, 3, 5.3, -0.06], [29.8, 4, 2, 5.5, -0.1], [28.4, 2, 1, 5.6, -0.14]].forEach(([y, w, h, z, sh]) => cube('scarf_back', 'corner', [0, y, z], [w, h, 1], 'scarf', [-4, 0, 0], tan(sh)));
sides((n, k, at) => {
    cube('body', 'scarf_side', at([5.4, 35.8, 0.6]), [2, 5, 9], 'scarf', [0, 0, k * 8], tan(-0.03)); cube('body', 'scarf_front', at([3.6, 36.4, -4.3]), [6, 3, 1], 'scarf', [0, 0, k * 24], tan(0.03)); cube('body', 'scarf_front', at([4.6, 34.4, -4.1]), [4, 3, 1], 'scarf', [0, 0, k * 32], tan(-0.06));
    cube('body', 'bow', at([1.9, 37.8, -5.2]), [3, 2, 2], 'scarf', [0, k * 14, k * 16], tan(0.08)); limb(n + '_tie', 'tie', at([0.7, 37, -5.1]), at([2, 32, -5.4]), 3, 1, 'scarf', tan(0.04)); limb(n + '_tie', 'tie', at([1.8, 32.8, -5.4]), at([3, k > 0 ? 26.4 : 28.4, -5.2]), 2, 1, 'scarf', tan(0.09));
});
cube('body', 'knot', [0, 37.6, -5.4], [2, 3, 2], 'scarf', [0, 0, 0], tan(0.14));

// ── El tronco: la faja a rayas y la chaquetilla corta ────────────────────────
rings('body', 'waist', [0, 43.4, 0.1], [0, 38.6, 0.1], 9, 7, 'band', 5);
cube('chest', 'ribs', [0, 46.8, 0.1], [14, 7, 8], 'top', [0, 0, 0], tan(-0.03)); cube('chest', 'hem', [0, 43.4, 0], [13, 1, 9], 'top', [0, 0, 0], tan(-0.14)); cube('chest', 'yoke', [0, 50.2, 0.3], [13, 2, 7], 'top', [0, 0, 0], tan(0.05)); cube('chest', 'back', [0, 47, 4], [13, 6, 2], 'top', [-3, 0, 0], tan(-0.02));
sides((n, k, at) => { cube('chest', 'pec', at([3.7, 47, -3.8]), [7, 6, 2], 'top', [6, k * 6, 0], tan(0.05)); cube('chest', 'lat', at([6.6, 45.4, 0.4]), [2, 5, 8], 'top', [0, 0, -k * 10], tan(-0.06)); limb('chest', 'fold', at([6.4, 45, -4.2]), at([3.8, 43.8, -4.8]), 1, 1, 'top', tan(-0.12)); });
for (const [z, tilt] of [[-4.6, 1], [4.7, -1]]) [[50.4, 5, 2], [48.8, 3, 2], [47.2, 1, 2]].forEach(([y, w, h], i) => cube('chest', 'neckline', [0, y, z - tilt * i * 0.14], [w, h, 1], 'navy', [tilt * 4, 0, 0], tan(0.02 * i)));
rings('chest', 'collar', [0, 54, 0.2], [0, 50.6, 0.3], 6, 6, 'band', 3); limb('chest', 'neck', [0, 56, 0.2], [0, 53, 0.2], 4, 4, 'skin', tan(-0.12));
// Los cuatro palos: trébol y pica delante; corazón y rombo detrás
mark('chest', 'club', [3.9, 47.2, -4.9], SUITS.club, 0.8, 'ink', [6, 6, 0]); mark('chest', 'spade', [-3.9, 47.2, -4.9], SUITS.spade, 0.8, 'ink', [6, -6, 0]);
mark('chest', 'heart', [-3.6, 47.4, 5], SUITS.heart, 0.8, 'red', [-3, 0, 0]); mark('chest', 'diamond', [3.6, 47.4, 5], SUITS.diamond, 0.8, 'red', [-3, 0, 0]);

// ── Los brazos: la manga como un globo, y el antebrazo al aire ───────────────
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    for (const [size, sh] of [[[8, 9, 7], 0.06], [[9, 6, 9], 0], [[11, 5, 7], 0.04], [[7, 6, 10], 0.02]]) cube(A, 'balloon', at([10, 47.4, 0]), size, 'top', [0, 0, -k * 10], tan(sh)); limb(A, 'sleeve', at([10, 45.6, 0]), at([10.6, 42.2, 0.2]), 7, 8, 'top', tan(-0.08));
    for (const [z, x] of [[-4.7, 9], [-4.6, 11.4], [4.7, 10.2]]) limb(A, 'pleat', at([x, 48.6, z]), at([10.5 + (x - 10) * 0.4, 43, z * 0.86]), 1, 1, 'top', tan(-0.13));
    rings(A, 'cuff', at([10.2, 43, 0.1]), at([10.6, 39.8, 0.2]), 7, 8, 'band', 3); limb(A, 'arm', at([9.6, 42, 0]), at([10.1, 38, 0.2]), 5, 6, 'skin', tan(-0.05));
    cube(B, 'elbow', at([10.1, 38.6, 0.5]), [5, 4, 5], 'skin', [0, 0, 0], tan(-0.03)); limb(B, 'forearm', at([10, 39.4, 0.2]), at([10.6, 33, -0.5]), 5, 6, 'skin'); limb(B, 'brawn', at([11.5, 38.2, -0.6]), at([11.6, 33.8, -0.8]), 3, 4, 'skin', tan(0.05)); limb(B, 'forearm_low', at([10.6, 34, -0.4]), at([11, 30, -0.8]), 4, 5, 'skin', tan(-0.03));
    rings(B, 'wrist', at([10.7, 33.4, -0.5]), at([11, 30, -0.8]), 5, 6, 'band', 3);
    hand(n, { long: 7, wide: 5, claw: 1.6 });
});

// ── La cabeza: larga, de barbilla fina, con los ojos entornados ──────────────
const EYE = 56.8;
cube('head', 'skull', [0, 57.8, 0.2], [8, 7, 8], 'skin'); cube('head', 'muzzle', [0, 54.4, -1.8], [6, 3, 4], 'skin', [0, 0, 0], tan(-0.01)); cube('jaw', 'chin', [0, 52.8, -2.2], [3, 2, 4], 'skin', [-4, 0, 0], tan(-0.02)); cube('jaw', 'jawbone', [0, 53.4, 0.2], [6, 2, 5], 'skin', [0, 0, 0], tan(-0.08));
cube('head', 'mouth', [0, 53.7, -1.8], [4, 1, 3], 'maw'); limb('head', 'nose', [0, 57.4, -3.9], [0, 54.9, -4.7], 1, 1, 'skin', tan(0.08)); spot('head', 'lips', [0, 53.7, -3.95], [2, 0.4, 1], 'lip', [0, 0, 0], tan(-0.3));
sides((n, k, at) => {
    spot('head', 'smirk', at([1.4, 53.9, -3.93]), [1, 0.4, 1], 'lip', [0, 0, k * 28], tan(-0.3)); cube('head', 'cheekbone', at([3.1, 55.9, -2.9]), [2, 1, 2], 'skin', [0, 0, 0], tan(0.06)); cube('head', 'ear', at([4.4, 57, 0.8]), [1, 3, 2], 'skin', [0, k * 14, 0], tan(-0.05));
    spot('head', 'white', at([2.4, EYE, -3.8]), [3, 1.3, 1], 'white', [0, 0, k * 9], tan(-0.1)); spot('head', 'iris', at([2.1, EYE, -4]), [1, 1.2, 1], 'eye', [0, 0, 0], tan(0.2)); spot('head', 'pupil', at([2.1, EYE - 0.05, -4.12]), [0.4, 0.8, 1], 'dark', [0, 0, 0], tan(-0.3));
    spot('head', 'lid', at([2.4, EYE + 0.75, -4.05]), [3.4, 0.5, 1], 'dark', [0, 0, k * 8]); spot('head', 'lash', at([4, EYE + 1, -3.8]), [0.8, 0.4, 1], 'dark', [0, 0, k * 34]); spot('head', 'under', at([2.6, EYE - 0.8, -3.85]), [2, 0.25, 1], 'dark', [0, 0, k * 8], tan(0.4));
    spot('head', 'brow', at([1.9, EYE + 2.3, -3.9]), [2.2, 0.4, 1], 'dark', [0, 0, k * 36], tan(0.1)); spot('head', 'brow', at([3.4, EYE + 2.65, -3.85]), [1.4, 0.4, 1], 'dark', [0, 0, -k * 34], tan(0.1));
});
mark('head', 'star', [2.6, 54.8, -3.5], SUITS.star, 0.52, 'star', [0, 0, 8]); mark('head', 'tear', [-2.7, 54.7, -3.5], SUITS.drop, 0.5, 'drop');

// ── El pelo: una llama roja que sube y se va hacia atrás; por debajo, morado ──
cube('head', 'scalp', [0, 61.2, 0.5], [9, 2, 9], 'hair', [0, 0, 0], tan(-0.06)); cube('head', 'scalp_back', [0, 58.6, 4.2], [8, 6, 2], 'plum'); cube('head', 'nape', [0, 55.2, 3.8], [6, 2, 1], 'plum', [0, 0, 0], tan(-0.1)); cube('head', 'hairline', [0, 60.9, -3.8], [8, 1, 1], 'hair', [0, 0, 0], tan(0.02));
const FLAME = [ // ancho, tono y por dónde pasa: sube recto, se echa atrás y acaba en punta
    [3, 0.04, [0.3, 61.4, -3], [0.6, 65, -3.8], [-0.5, 68.4, -2.4], [0.6, 72.4, 0.6]], [3, -0.02, [2.2, 61.4, -3.1], [2.8, 64.6, -3.8], [2, 67.6, -2.6], [3.2, 71, 0]], [3, 0.02, [-1.9, 61.4, -3.1], [-2.3, 65, -3.9], [-3.2, 67.8, -2.4], [-2.3, 71.8, 0.4]], [3, 0, [3.7, 61, -2.4], [4.8, 64, -3], [4.4, 66.8, -1.8], [6, 69.6, 0.6]], [3, 0.03, [-3.6, 61, -2.4], [-4.4, 64.2, -3.1], [-5.2, 66.8, -1.6], [-4.6, 70, 0.8]],
    [3, -0.05, [4, 60.8, -0.6], [5.8, 63, -0.8], [5.8, 65.6, 0.8], [7.8, 67.6, 3]], [3, -0.05, [-4, 60.8, -0.6], [-5.6, 63.2, -1], [-6.4, 65.4, 0.8], [-7.6, 68, 3]], [4, 0.05, [1.2, 61.4, 0], [1.8, 65.2, -0.2], [0.8, 69, 1.8], [2.4, 72.8, 5.2]], [4, 0.01, [-1.6, 61.4, 0], [-1.8, 65.4, 0], [-3, 68.6, 2.4], [-2, 72, 6]],
    [4, -0.04, [3.4, 61, 1.4], [5, 64, 1.8], [4.6, 67, 4], [6.6, 69.4, 7]], [4, -0.03, [-3.4, 61, 1.4], [-4.8, 64.2, 2], [-5.6, 66.6, 4.2], [-6.4, 69.6, 7.2]], [4, 0.02, [0.8, 61, 3], [1.4, 64.4, 4.6], [0.4, 67.4, 7], [2, 69.4, 10.6]], [3, -0.02, [-1.8, 61, 3.2], [-2.8, 63.8, 5.4], [-2.6, 66.4, 7.8], [-4, 67.8, 10.8]], [3, 0, [3.2, 61, 3.4], [4.2, 63.4, 5.6], [4, 65.4, 8], [5.6, 66.4, 10.4]],
];
FLAME.forEach(([w, sh, ...pts]) => lock('flame', pts, w, 'hair', sh, w - 1));
const PLUM = [[4, 0, [4, 60, 0.6], [5.4, 61.4, 2.4], [5.8, 62.8, 4.8], [7.4, 63.4, 7.2]], [4, -0.04, [3.4, 58.4, 3.6], [4.6, 59.2, 5.6], [4.8, 60.8, 7.6], [6.2, 61.2, 9.4]], [3, -0.08, [2.6, 56, 4], [3.2, 56.4, 5.8], [3.4, 58, 7.4], [4.6, 58.4, 8.8]]];
sides((n, k, at) => { PLUM.forEach(([w, sh, ...pts], i) => lock('flame', pts.map(at).map((p, j) => [p[0], p[1] + (k < 0 ? j * 0.3 : 0), p[2]]), w, 'plum', sh)); cube('head', 'temple', at([4.2, 59.6, 1.4]), [1, 4, 6], 'plum', [0, 0, 0], tan(-0.04)); cube('head', 'temple_front', at([4.1, 60.2, -2.2]), [1, 2, 3], 'hair', [0, 0, 0], tan(-0.08)); limb('head', 'sideburn', at([4.3, 59.4, -0.8]), at([4.1, 56, -1.2]), 1, 2, 'plum', tan(0.04)); });
lock('flame', [[0, 59, 4.4], [0.4, 60, 6.6], [-0.2, 62, 8.6], [0.6, 62.8, 11]], 4, 'plum', 0.02);

// ── Las cartas: en abanico entre los dedos, y las del castillo ───────────────
const PIP = ['heart', 'spade', 'diamond', 'club', 'heart'], CARD = [3.6, 5.4];
const card = (bone, [x, y, z], i, r = [0, 0, 0], o = [x, y, z]) => {
    m.flat(bone, 'card_' + bone + i, [x - CARD[0] / 2, y - CARD[1] + 0.8, z - 0.15], [...CARD, 0.3], 'light', { r, o, sheet: 'light', opt: { paint: 'white', shade: 0 } });
    m.flat(bone, 'back_' + bone + i, [x - CARD[0] / 2 + 0.5, y - CARD[1] + 1.3, z - 0.25], [CARD[0] - 1, CARD[1] - 1, 0.2], 'light', { r, o, sheet: 'light', opt: { paint: 'red', shade: -0.1 } });
};
const F = require('./abanico'), fans = ['right', 'left'].map(side => F.of(m, { side, many: 5, shown: side === 'right' ? [0, 1, 1] : [0, 0, 1], draw: (bone, p, k, i) => { card(bone, p, i); mark(bone, 'pip', [p[0], p[1] - 1.9, p[2] - 0.25], SUITS[PIP[i]], 0.36, i % 2 ? 'ink' : 'red'); } }));
const gum = require('./cuerda').of(m, { bone: 'gum', long: 12, draw: (bone, [x, y, z], L) => { limb(bone, 'gum', [x, y, z], [x, y - L, z], 1.6, 1.6, 'gum', { flat: true, opt: { glow: true } }); } });

// El castillo de naipes, que solo sale cuando se sienta: tres pisos, y la carta de arriba, que la pone él
const TOWER = [15, 0, -17]; m.bone('tower', 'root', TOWER); m.bone('tower_top', 'tower', [TOWER[0], 14.8, TOWER[2]]);
let n = 0; const flat = (bone, y, dx = 0) => m.flat(bone, 'deck_' + ++n, [TOWER[0] + dx - 2.7, y, TOWER[2] - 1.8], [5.4, 0.3, 3.6], 'light', { sheet: 'light', opt: { paint: n % 2 ? 'white' : 'red', shade: -0.05 } });
[3, 2, 1].forEach((many, floor) => {
    for (let i = 0; i < many; i++) for (const k of [1, -1]) { const x = TOWER[0] + (i - (many - 1) / 2) * 4.4, y = floor * 4.9; m.flat('tower', 'deck_' + ++n, [x - 0.15, y, TOWER[2] - 1.8], [0.3, 4.9, 3.6], 'light', { r: [0, 0, k * 22], o: [x, y + 4.8, TOWER[2]], sheet: 'light', opt: { paint: k > 0 ? 'white' : 'red', shade: k > 0 ? -0.08 * i : 0.06 * i } }); }
    for (let i = 0; i < many - 1; i++) flat('tower', floor * 4.9 + 4.6, (i - (many - 2) / 2) * 4.4);
});
flat('tower_top', 14.6);

m.pack([/^skin$/, /^(hair|plum)$/, /^top$/, /^(scarf|band)$/, /^navy$/, /^maw$/, /^light$/, /./]);
require('./hisoka_body_mueve')(m, { fans, gum });
m.save(process.argv[2]);
