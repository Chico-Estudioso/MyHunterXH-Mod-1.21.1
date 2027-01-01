// El Sangrador, del Corazón Carmesí: dirige el taller donde se saca el aura. Alto, encorvado y ordenado. A la espalda, seis tubos en abanico, cada uno con su etiqueta y de un color: «cada frasco es una persona».
// En la mano, un portasueros como un cayado, con el frasco al que le llega lo que dan las máquinas. Conjura su instrumental. Es original: no sale en la serie.
'use strict';
const { Model } = require('./taller');
const m = new Model('carmesi_sangrador_body', [256, 256]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, lock, mark, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { coat: 'cloth', fold: 'cloth', shirt: 'cloth', pants: 'cloth', hide: 'husk', silk: 'cloth', glove: 'husk', boot: 'husk', hose: 'husk', grin: 'husk', glass: 'husk', rim: 'husk', cork: 'bark', paper: 'light', glow: 'light' });
const AURAS = { right_1: 'gold', left_1: 'red', right_2: 'blue', left_2: 'purple', right_3: 'green', left_3: 'pink' }; // los seis tipos de Nen, uno en cada tubo
m.paint = {
    skin: ramp('b9a7a4', { dark: 0.4, light: 1.14 }), hair: ramp('8f8a9c', { dark: 0.4, light: 1.25 }), coat: ramp('53348c', { dark: 0.28 }), fold: ramp('2f1d52', { dark: 0.34 }), shirt: ramp('8a82a6', { dark: 0.36 }), pants: ramp('272038', { dark: 0.36 }), hide: ramp('6e2234', { dark: 0.3 }), silk: ramp('c41c30', { dark: 0.3 }),
    glove: ramp('2b2534', { dark: 0.36, light: 1.5 }), boot: ramp('352636', { dark: 0.32 }), hose: ramp('9a1a30', { dark: 0.34, light: 1.5 }), grin: ramp('dcd8e6', { dark: 0.5, light: 1.08 }), glass: ramp('1b1630', { dark: 0.4, light: 1.5 }), rim: ramp('a9b8d0', { dark: 0.5, light: 1.2 }), cork: ramp('9a6e44', { dark: 0.4 }),
    gold: ['5c3c14', '80581e', 'a87a2c', 'cc9e44', 'ecc878'], dark: ['0c0a12', '13101c', '1b1726', '261f34', '322a42'], white: ['c8c2cc', 'dcd6e0', 'eeeaf0', 'f8f6fa', 'ffffff'], ink: ['3a2c34', '463640', '54424c', '625058', '705e66'], paper: ['b4a684', 'ccbe9c', 'e2d6b6', 'efe6cc', 'f8f2e0'],
    glow: ['8a6ad8', 'b094f4', 'd2c0ff', 'eae0ff', 'ffffff'],
    glow_gold: ['a86a00', 'd89a08', 'ffc81e', 'ffde5c', 'fff3b0'], glow_red: ['8c0616', 'b80a1e', 'e8182e', 'ff4450', 'ff9a8c'], glow_blue: ['0c4ca8', '1670dc', '2e98ff', '6cbcff', 'c0e4ff'], glow_purple: ['5a14a0', '7a24cc', '9b38ff', 'b868ff', 'dcb0ff'], glow_green: ['0f7a1e', '1ea22e', '38cc40', '74e46c', 'c4f8b0'], glow_pink: ['b0246c', 'd83e8e', 'ff62b0', 'ff94cc', 'ffd0e8'],
};
skeleton({
    hip: [3, 41, 0], knee: [3.2, 23.6, -0.6], ankle: [3.4, 6.4, 1.2], chest: 46, neck: [0, 57, -0.6], jaw: [0, 60, -1],
    shoulder: [7.2, 53.4, 0], elbow: [8.7, 42, 0.3], wrist: [9.5, 31.6, -0.6], index: [9.8, 27.6, -1.8], fingers: [9.8, 27.6, -0.2], thumb: [9.1, 29.9, -2.2],
});

// ── Las piernas: pantalón oscuro y botas de faena ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', y = [0, -k * 7, 0];
    limb(T, 'thigh', at([3, 42, 0]), at([3.2, 23, -0.5]), 5, 6, 'pants'); cube(T, 'knee', at([3.2, 23.6, -0.8]), [4, 4, 5], 'pants', [0, 0, 0], tan(0.05)); limb(S, 'shin', at([3.2, 24, -0.4]), at([3.4, 12, 0.8]), 4, 5, 'pants', tan(0.02));
    limb(S, 'boot', at([3.3, 15.4, 0.6]), at([3.4, 6, 1.1]), 5, 6, 'boot', tan(0)); limb(S, 'cuff', at([3.25, 16.6, 0.5]), at([3.3, 14.6, 0.6]), 6, 7, 'boot', tan(0.1)); cube(S, 'buckle', at([3.3, 12.4, -2.6]), [3, 1, 1], 'gold', [0, 0, 0], { mat: 'gold' });
    cube(F, 'ankle', at([3.4, 5.8, 1.1]), [4, 3, 5], 'boot', [0, 0, 0], tan(-0.06)); cube(F, 'heel', at([3.4, 3.4, 2.4]), [5, 5, 4], 'boot', y, tan(-0.04)); cube(F, 'vamp', at([3.7, 3.4, -2]), [5, 4, 6], 'boot', [8, -k * 7, 0], tan(0.03)); cube(F, 'toe', at([4, 2.4, -6]), [5, 3, 4], 'boot', y, tan(0.08)); cube(F, 'sole', at([3.7, 0.6, -1.9]), [6, 1, 13], 'dark', y, { mat: 'husk' });
});

// ── La bata, abierta por delante, y el mandil de cuero, que asoma por la abertura. Cuelgan a la vez: los mueve tela.js ──
const PANES = ['apron', 'right_apron', 'right_coat_side', 'right_coat_back', 'coat_back', 'left_coat_back', 'left_coat_side', 'left_apron'], SKIRT = require('./falda')(m, { ring: [[44.6, 5], [33, 6.8], [20, 8.6], [8.6, 10.2]], deep: 0.9, names: PANES, mat: 'cloth' }), { pane } = SKIRT;
SKIRT.bones((b, { f, i, j, y, low }) => {
    const hide = i === 0, open = i === 1 || i === 7, tone = (i % 2 ? -0.05 : 0.02) + j * 0.01;
    pane(b, 'fold', f, y + 0.2, low - (j < 2 ? 0.6 : 0.2), [6, 8, 9][j], 1, 'fold', { far: -1, shade: -0.04 });
    if (hide) { pane(b, 'hide', f, y, low - (j < 2 ? 0.3 : -2), [7, 8, 9][j], 1, 'hide', { far: 0.5, shade: tone }); for (const e of [-1, 1]) pane(b, 'stitch', f + e * [0.5, 0.42, 0.4][j], y - 0.5, low + (j < 2 ? 0 : 2.4), 0.5, 1.2, 'gold', { far: 0.3, flat: true }); if (j === 2) pane(b, 'hide_hem', f, low + 3.4, low + 1.8, 9.4, 1.3, 'gold', { far: 0.55, flat: true, shade: -0.1 }); }
    else { pane(b, 'coat', f + (open ? (i === 1 ? 0.1 : -0.1) : 0), y, low - (j < 2 ? 0.3 : 0), [5, 6, 8][j] - (open ? 1 : 0), 1, 'coat', { far: open ? 0.9 : 0.1, shade: tone }); if (j === 2) pane(b, 'coat_hem', f + (open ? (i === 1 ? 0.1 : -0.1) : 0), low + 1.6, low - 0.1, open ? 7.4 : 8.4, 1.3, 'silk', { far: open ? 0.95 : 0.15, flat: true, shade: -0.1 }); }
});
// Los bolsillos del mandil, con su instrumental
pane('apron_1', 'pocket', 0, 40.4, 35.6, 5, 1, 'hide', { far: 1.3, shade: 0.06 }); for (const [x, h, c] of [[-1.5, 3, 'gold'], [0, 2, 'rim'], [1.5, 3.6, 'gold']]) m.flat('apron_1', `tool_${x}`, [x - 0.5, 40, -7.2], [1, h, 0.9], 'light', { sheet: 'light', opt: { paint: c } });

// ── El tronco: estrecho y con chepa, el peto de cuero y la faja roja ──
cube('body', 'hips', [0, 42, 0], [9, 5, 7], 'coat', [0, 0, 0], tan(-0.06)); limb('body', 'sash', [-5.4, 44.8, 0], [5.4, 44.8, 0], 4, 9, 'silk', tan(0)); cube('body', 'sash_fold', [0, 45.6, -4.6], [9, 1, 1], 'silk', [0, 0, 4], tan(0.08)); cube('body', 'knot', [4.6, 44.4, -4.4], [3, 3, 2], 'silk', [0, 0, 20], tan(0.06));
cube('chest', 'waist', [0, 47.8, -0.2], [8, 4, 6], 'shirt', [0, 0, 0], tan(-0.04)); cube('chest', 'ribs', [0, 51, -0.2], [10, 5, 7], 'shirt'); cube('chest', 'top', [0, 54.4, 0], [12, 4, 7], 'shirt', [0, 0, 0], tan(0.04)); cube('chest', 'neck', [0, 57.4, -0.8], [4, 5, 4], 'skin', [-14, 0, 0], tan(-0.1));
cube('chest', 'bib', [0, 51.2, -4.2], [8, 9, 1], 'hide', [3, 0, 0], tan(0.03)); cube('chest', 'bib_top', [0, 55.6, -4.1], [6, 1, 1], 'gold', [3, 0, 0], { mat: 'gold' }); cube('chest', 'bib_label', [-1.9, 52.6, -4.9], [3, 2, 0.6].map(Math.ceil), 'grin', [3, 0, -4], tan(0.1)); for (const y of [53, 52.2]) spot('chest', 'bib_line', [-1.9, y, -5.5], [2, 0.35, 0.5], 'ink', [3, 0, -4]);
cube('chest', 'hump', [0, 54, 3.6], [11, 7, 3], 'coat', [-12, 0, 0], tan(0.02)); cube('chest', 'back', [0, 48.8, 3.4], [10, 6, 2], 'coat', [0, 0, 0], tan(-0.04));
sides((n, k, at) => {
    cube('chest', 'coat_front', at([5, 50.6, -3.4]), [3, 9, 2], 'coat', [2, k * 10, k * 3], tan(0.02)); cube('chest', 'lapel', at([3.9, 53, -4.5]), [2, 5, 1], 'fold', [3, k * 8, k * 14], tan(0.1)); cube('chest', 'coat_side', at([5.9, 50, 0.4]), [1, 9, 7], 'coat', [0, 0, -k * 4], tan(-0.05)); cube('chest', 'yoke', at([4.6, 56.2, 0.4]), [6, 2, 7], 'coat', [0, 0, -k * 16], tan(0.08));
    limb('chest', 'strap', at([2.8, 55.6, -4.4]), at([3, 58, 0.6]), 1, 1, 'hide', tan(0.1)); cube('chest', 'collar', at([2.9, 58.4, -0.2]), [1, 4, 6], 'coat', [-10, k * 6, -k * 16], tan(0.08));
});
cube('chest', 'collar_back', [0, 58.6, 2.8], [6, 4, 1], 'coat', [-20, 0, 0], tan(0.06));

// ── El abanico: una bomba de latón en la espalda y los seis tubos. Dentro, lo que queda de cada uno (su nivel sube y baja con full, en _mueve.js) ──
const HUB = [0, 51, 7.4], LEVELS = [];
cube('chest', 'plate', [0, 51, 5.4], [8, 8, 2], 'boot', [0, 0, 0], tan(0.04)); cube('chest', 'pump', HUB, [6, 6, 3], 'gold', [0, 0, 0], { mat: 'gold' }); cube('chest', 'pump', HUB, [6, 6, 3], 'gold', [0, 0, 45], { mat: 'gold', opt: { shade: -0.04 } });
for (let i = 0; i < 8; i++) { const a = i * Math.PI / 4 + Math.PI / 8; cube('chest', 'tooth', [Math.cos(a) * 4.5, 51 + Math.sin(a) * 4.5, 7.4], [2, 2, 2], 'gold', [0, 0, a * 180 / Math.PI], { mat: 'gold', opt: { shade: 0.05 } }); }
mark('chest', 'seal', [0, 51, 9], ['.#.#.', '.#.##', '#####', '.####', '..##.'], 0.8, 'dark'); // la mano dentro de la rueda: el sello de quien hace las máquinas
// Un frasco: aro, cristal en las cuatro esquinas, lo oscuro del fondo y, delante, lo que lleva. pivot: su base; h: lo que mide; W: la mitad de lo ancho
const label = (bone, [x, y, z], back) => { const s = back ? 1 : -1; spot(bone, 'label', [x, y, z], [3, 3.4, 0.5], 'paper', [0, 0, back ? 4 : -5]); for (const d of [0.9, 0.1, -0.7]) spot(bone, 'line', [x + (d < 0 ? -0.4 : 0), y + d, z + s * 0.2], [d < 0 ? 1.2 : 2, 0.35, 0.4], 'ink', [0, 0, back ? 4 : -5]); };
sides((n, k) => [[16, 19], [41, 17], [66, 15]].forEach(([a, h], i) => {
    const b = `${n}_tube_${i + 1}`, c = `${n}_level_${i + 1}`, r = a * Math.PI / 180, p = [k * Math.sin(r) * 6.4, 51 + Math.cos(r) * 6.4, 8.2], glow = 'glow_' + AURAS[`${n}_${i + 1}`], [x, y, z] = p;
    m.bone(b, 'chest', p, [14, 0, -k * a]); m.bone(c, b, [x, y + 2, z]); LEVELS.push(c);
    cube(b, 'socket', [x, y + 0.6, z], [5, 3, 5], 'gold', [0, 0, 0], { mat: 'gold' }); limb(b, 'pipe', [x, y + 0.4, z], [x - k * Math.sin(r) * 0.2, y - 3.4, z - 0.6], 2, 2, 'hose', tan(0)); spot(b, 'dark', [x, y + 1 + h / 2, z], [2.6, h - 1, 2.6], 'glass');
    for (const [u, v] of [[1, 1], [1, -1], [-1, 1], [-1, -1]]) spot(b, 'glass', [x + u * 1.9, y + 1 + h / 2, z + v * 1.9], [0.7, h, 0.7], 'rim', [0, 0, 0], tan(0.1)); cube(b, 'ring', [x, y + 1 + h, z], [5, 1, 5], 'gold', [0, 0, 0], { mat: 'gold' }); cube(b, 'cork', [x, y + 2.2 + h, z], [3, 2, 3], 'cork', [0, 0, 0], tan(0.04)); cube(b, 'band', [x, y + 1 + h * 0.46, z], [5, 1, 5], 'gold', [0, 0, 0], { mat: 'gold', opt: { shade: -0.05 } });
    const full = Math.round(h * [0.86, 0.74, 0.8][(i + (k > 0 ? 0 : 1)) % 3]); cube(c, 'aura', [x, y + 2 + full / 2, z], [3, full, 3], glow, [0, 0, 0], { mat: 'light', opt: { glow: true } }); spot(c, 'top', [x, y + 2.2 + full, z], [3.3, 0.6, 3.3], glow, [0, 0, 0], { opt: { glow: true, shade: 0.25 } });
    label(b, [x, y + 1 + h * 0.7, z + 2.4], true); label(b, [x, y + 1 + h * 0.7, z - 2.4], false);
}));

// ── Los brazos: la camisa remangada, guantes de goma hasta el codo y, por el izquierdo, el tubo de la bomba ──
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'cap', at([7.9, 53.6, 0]), [5, 5, 6], 'coat', [0, 0, -k * 12], tan(0.07)); limb(A, 'sleeve', at([7.5, 53, 0]), at([8.6, 43.4, 0.3]), 4, 5, 'coat', tan(0.01)); limb(A, 'roll', at([8.35, 45.6, 0.2]), at([8.7, 42.6, 0.3]), 5, 6, 'shirt', tan(0.04)); cube(A, 'elbow', at([8.7, 42, 0.3]), [3, 3, 4], 'skin', [0, 0, 0], tan(-0.04));
    limb(B, 'forearm', at([8.7, 42.4, 0.2]), at([9.4, 32, -0.5]), 3, 4, 'glove', tan(0.02)); limb(B, 'gauntlet', at([8.95, 38.6, 0]), at([9.5, 31.4, -0.5]), 4, 5, 'glove', tan(0.05)); limb(B, 'gauntlet_hem', at([8.85, 40, 0.1]), at([8.97, 38.4, 0]), 5, 6, 'glove', tan(0.12));
    hand(n, { palm: 'glove', digits: 'glove', long: 7, wide: 4 });
});
const pipe = (bone, pts) => pts.slice(1).forEach((b, i) => { const a = pts[i]; limb(bone, 'hose', a, b.map((v, j) => v + (v - a[j]) * 0.1), 2, 2, 'hose', tan(i % 2 ? 0.05 : 0)); });
pipe('chest', [[-2.6, 53, 7.6], [-6, 56.6, 7], [-8, 57.6, 3.4], [-8.6, 55.8, 1.6]]); pipe('left_arm', [[-8.6, 56, 1.6], [-10.8, 53, 2], [-10.9, 48, 2.4], [-10.6, 42.4, 2.4]]); pipe('left_forearm', [[-10.6, 42.4, 2.4], [-11.4, 37.6, 1.6], [-11.6, 32.6, 0.6]]);
cube('left_forearm', 'clamp', [-9.5, 33.4, -0.4], [6, 2, 6], 'gold', [0, 0, 0], { mat: 'gold' }); cube('left_hand', 'tap', [-11.5, 29.6, -0.5], [2, 3, 3], 'gold', [0, 0, 0], { mat: 'gold' }); cube('left_hand', 'valve', [-13, 30, -0.5], [1, 1, 4], 'silk', [20, 0, 0], tan(0.08)); limb('left_hand', 'spout', [-11.6, 28.6, -0.6], [-11.9, 26.4, -1.6], 1, 1, 'gold', { mat: 'gold' });
cube('right_forearm', 'gauge', [11.4, 35.4, -0.2], [1, 3, 3], 'gold', [0, 0, 4], { mat: 'gold' }); spot('right_forearm', 'dial', [11.95, 35.4, -0.2], [0.4, 2, 2], 'paper', [0, 0, 4]); spot('right_forearm', 'needle', [12.2, 35.6, -0.3], [0.4, 1.2, 0.35], 'silk', [30, 0, 4]);

// ── La cabeza: el gorro del taller, un ojo cansado, una lupa en el otro y una mascarilla con los dientes de todos los suyos ──
const Z = -1.8;
cube('head', 'skull', [0, 62.4, Z], [8, 8, 8], 'skin'); cube('head', 'face', [0, 59.4, Z - 2], [6, 4, 4], 'skin', [0, 0, 0], tan(-0.03)); cube('jaw', 'chin', [0, 57.8, Z - 2.4], [4, 2, 4], 'skin', [0, 0, 0], tan(-0.06));
cube('head', 'cap', [0, 67, Z + 0.3], [9, 4, 9], 'coat', [-4, 0, 0], tan(0.02)); cube('head', 'cap_top', [0, 69.2, Z + 0.9], [7, 1, 7], 'coat', [-4, 0, 0], tan(0.08)); cube('head', 'cap_back', [0, 65.4, Z + 4.6], [7, 5, 2], 'coat', [-10, 0, 0], tan(-0.06)); cube('head', 'cap_band', [0, 65.4, Z + 0.1], [10, 2, 10], 'silk', [-4, 0, 0], tan(0)); cube('head', 'cap_tie', [0, 64.2, Z + 5.8], [3, 3, 1], 'silk', [0, 0, 45], tan(0.06));
spot('head', 'socket', [2, 62.4, Z - 3.8], [3.4, 2.2, 0.8], 'dark', [0, 0, 10]); spot('head', 'eye', [2, 62.2, Z - 4.1], [2.4, 1, 0.6], 'glow', [0, 0, 14], { opt: { glow: true, shade: 0.2 } }); spot('head', 'iris', [1.7, 62.1, Z - 4.3], [0.7, 1, 0.6], 'dark'); limb('head', 'brow', [0.7, 63.1, Z - 4.2], [4, 64.4, Z - 4], 1, 1, 'hair', tan(0.06)); spot('head', 'bag', [2.1, 60.8, Z - 3.9], [2.6, 0.5, 0.6], 'ink', [0, 0, -6]);
cube('head', 'loupe_base', [-2.1, 62.2, Z - 4], [5, 5, 1], 'glove', [0, 0, 0], tan(0.04)); cube('head', 'loupe', [-2.1, 62.2, Z - 5.6], [4, 4, 3], 'gold', [0, 0, 0], { mat: 'gold' }); cube('head', 'loupe_ring', [-2.1, 62.2, Z - 7.4], [5, 5, 1], 'gold', [0, 0, 0], { mat: 'gold', opt: { shade: 0.06 } }); spot('head', 'loupe_dark', [-2.1, 62.2, Z - 7.7], [3.6, 3.6, 0.8], 'dark'); spot('head', 'loupe_lens', [-2.1, 62.2, Z - 7.9], [2.6, 2.6, 0.8], 'glow', [0, 0, 0], { opt: { glow: true } }); spot('head', 'loupe_shine', [-2.7, 62.8, Z - 8.1], [0.9, 0.9, 0.7], 'white');
limb('head', 'loupe_strap', [-4.4, 62.4, Z - 4], [-4.5, 63, Z + 4], 1, 2, 'glove', tan(0)); limb('head', 'loupe_strap', [0, 64, Z - 4.2], [4.3, 64.8, Z - 3.6], 1, 1, 'glove', tan(0)); limb('head', 'pencil', [4.9, 64.4, Z - 4.4], [5.1, 62.8, Z + 3.4], 1, 1, 'gold', { flat: true }); spot('head', 'pencil_tip', [4.9, 64.5, Z - 4.8], [0.6, 0.6, 1], 'ink');
cube('head', 'mask', [0, 58.6, Z - 4.6], [6, 5, 3], 'glove', [0, 0, 0], tan(0.06)); cube('head', 'mask_bridge', [0, 61, Z - 4.6], [2, 2, 2], 'glove', [-16, 0, 0], tan(0.1)); cube('head', 'teeth', [0, 58.3, Z - 6.2], [5, 3, 1], 'grin', [0, 0, 0], tan(0.04)); for (const x of [-1.9, -0.95, 0, 0.95, 1.9]) spot('head', 'gap', [x, 58.3, Z - 6.5], [0.35, 2.4, 0.7], 'dark'); spot('head', 'bite', [0, 58.3, Z - 6.52], [5, 0.35, 0.7], 'dark');
sides((n, k, at) => {
    cube('head', 'filter', at([4, 57.4, Z - 4.8]), [3, 3, 3], 'gold', [0, -k * 34, 0], { mat: 'gold' }); spot('head', 'filter_hole', at([4.8, 57.4, Z - 5.9]), [1.8, 1.8, 0.8], 'dark', [0, -k * 34, 0]); cube('head', 'teeth_side', at([3, 58.5, Z - 5.3]), [1, 2, 2], 'grin', [0, -k * 20, 0], tan(-0.02)); limb('head', 'mask_strap', at([3.4, 59, Z - 3.6]), at([4.3, 61.6, Z + 3.6]), 1, 1, 'glove', tan(0.02));
    cube('head', 'ear', at([4.4, 61.4, Z + 0.4]), [1, 3, 2], 'skin', [0, k * 16, 0], tan(0.02)); lock('head', [[4.2, 63.8, Z + 1.6], [4.7, 61.4, Z + 3], [5, 58.6, Z + 4.4], [6.2, 57, Z + 6]].map(at), 2, 'hair', 0); lock('head', [[2.2, 62.6, Z + 4.2], [2.8, 59.4, Z + 5], [3, 56.8, Z + 6.8]].map(at), 3, 'hair', 0.04);
});
cube('head', 'nape', [0, 60.6, Z + 4.2], [7, 5, 1], 'hair', [-6, 0, 0], tan(-0.06));

// ── El portasueros. Cuelga de la mano tumbado, como pide held (jefe.js): la punta hacia -z y el delante hacia -y ──
const G = [7.2, 29.8, -0.8], on = (u, f, x = 0) => [G[0] + x, G[1] - f, G[2] - u]; // u: hacia arriba; f: hacia delante
m.bone('staff', 'right_hand', G);
for (const [a, b, w, c] of [[-43.4, -20, 2, 'boot'], [-20, 4, 2, 'boot'], [4, 32, 2, 'boot']]) limb('staff', 'pole', on(a, 0), on(b, 0), w, w, c, tan(a < -40 ? -0.04 : 0.03));
for (const u of [-42.6, -20, 5.4, 18, 31]) cube('staff', 'joint', on(u, 0), [3, 3, 2], 'gold', [0, 0, 0], { mat: 'gold' }); limb('staff', 'grip', on(-5, 0), on(4, 0), 3, 3, 'silk', tan(-0.06));
const BEND = [[32, 0], [37.4, 0.6], [41.6, 3.6], [43, 8], [41.4, 12.2], [38, 13]]; BEND.slice(1).forEach(([u, f], i) => { const [a, b] = BEND[i]; limb('staff', 'crook', on(a, b), on(u + (u - a) * 0.08, f + (f - b) * 0.08), i > 3 ? 1 : 2, 2, 'gold', { mat: 'gold' }); });
limb('staff', 'hook', on(38, 0), on(44.6, -3), 1, 1, 'gold', { mat: 'gold' }); limb('staff', 'brace', on(27, 0), on(39.6, 5), 1, 1, 'gold', { mat: 'gold', opt: { shade: -0.05 } });
// El frasco grande: lo que sacan las máquinas, todo junto y sin nombre
const LAMP = ['lamp_1', 'lamp_2'], tip = on(37.4, 13), low = on(33.4, 13), end = on(21.4, 13);
m.bone('lamp_1', 'staff', tip); m.bone('lamp_2', 'lamp_1', low); m.bone('lamp_level', 'lamp_2', on(22.6, 13)); limb('lamp_1', 'chain', tip, low, 1, 1, 'gold', { mat: 'gold' }); cube('lamp_1', 'eye', on(35.4, 13), [2, 1, 2], 'gold', [0, 0, 0], { mat: 'gold' });
cube('lamp_2', 'neck', on(32.8, 13), [3, 3, 3], 'gold', [0, 0, 0], { mat: 'gold' }); cube('lamp_2', 'shoulder', on(30.8, 13), [6, 6, 1], 'gold', [0, 0, 0], { mat: 'gold', opt: { shade: 0.05 } }); cube('lamp_2', 'base', on(21.8, 13), [6, 6, 2], 'gold', [0, 0, 0], { mat: 'gold' }); cube('lamp_2', 'drip', on(20.2, 13), [2, 2, 2], 'gold', [0, 0, 0], { mat: 'gold', opt: { shade: -0.06 } });
spot('lamp_2', 'dark', on(26.4, 13), [3.6, 3.6, 8], 'glass'); for (const [u, v] of [[1, 1], [1, -1], [-1, 1], [-1, -1]]) spot('lamp_2', 'glass', on(26.4, 13 + u * 2.7, v * 2.7), [0.8, 0.8, 8.6], 'rim', [0, 0, 0], tan(0.1)); cube('lamp_2', 'hoop', on(26.4, 13), [7, 7, 1], 'gold', [0, 0, 0], { mat: 'gold', opt: { shade: -0.04 } });
cube('lamp_level', 'aura', on(26.4, 13), [5, 5, 7], 'glow_red', [0, 0, 0], { mat: 'light', opt: { glow: true } });

const CHAINS = [...SKIRT.chains({ half: 3, soft: 0, back: 8, weight: 130, air: 4, wind: 8, level: 0.85, thick: 0.8, lie: 1.6, fold: 80, error: 0.7 }), [LAMP, end, { soft: 1, weight: 440, air: 4, wind: 14, thick: 3, lie: 3, over: 0.1, fold: 40, error: 0.6, key: 'lamp' }]];
m.pack([/^skin$/, /^hair$/, /^coat$/, /^(hide|shirt)$/, /^(pants|fold|silk)$/, /^(glove|boot)$/, /^(gold|grin|cork|hose)$/, /^light$/, /./]);
require('./carmesi_sangrador_body_mueve')(m, { chains: CHAINS, levels: LEVELS });
m.save(process.argv[2]);
