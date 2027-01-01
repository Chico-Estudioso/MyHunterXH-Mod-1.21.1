// El Corazón Escarlata: todo él es un corazón. La capa hace los dos lóbulos sobre los hombros y se cierra en punta a media pierna; de la espalda le salen dos tubos, como las arterias, que le
// pasan por encima de los hombros y le llenan el broche del pecho. Flaco, blanco y peinado hacia atrás: lo único rojo que lleva se lo ha quitado a otros. Es original: no sale en la serie.
'use strict';
const { Model } = require('./taller');
const m = new Model('carmesi_corazon_body', [256, 256]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, lock, mark, SUITS, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { coat: 'cloth', lining: 'cloth', vest: 'cloth', shirt: 'cloth', pants: 'cloth', silk: 'cloth', glove: 'cloth', spat: 'cloth', shoe: 'husk', glass: 'husk', bark: 'husk', lid: 'husk', vein: 'light', glow: 'light' });
m.paint = {
    skin: ramp('dcc2b2', { dark: 0.4, light: 1.1 }), hair: ramp('cfcdd8', { dark: 0.36, light: 1.16 }), coat: ramp('c31a2c', { dark: 0.26 }), lining: ramp('4f2170', { dark: 0.3 }), vest: ramp('2b2530', { dark: 0.3 }), shirt: ramp('e6ddd6', { dark: 0.42, light: 1.08 }),
    pants: ramp('2a242e', { dark: 0.32 }), silk: ramp('a81226', { dark: 0.3 }), glove: ramp('9c1224', { dark: 0.3 }), spat: ramp('d9cfc8', { dark: 0.42 }), shoe: ramp('221c26', { dark: 0.35 }), glass: ramp('6e0d20', { dark: 0.35, light: 1.5 }), bark: ramp('5a6a3c', { dark: 0.3 }), lid: ramp('8c0f22', { dark: 0.3 }),
    violet: ['2c0c50', '48188a', '6a2cc0', '8e52e0', 'b890f4'], vein: ['4a0814', '5e0a1a', '740e20', '8a1226', 'a0182c'], dark: ['120c12', '1a1218', '241a22', '30242c', '3e3038'], white: ['c4c2c8', 'dad8de', 'eeecf0', 'f8f7fa', 'ffffff'], maw: ['1e060c', '340a14', '50101e', '701a2a', '8c2838'], lip: ['7a4a4c', '946064', 'ac7a7a', 'c09490', 'd0a8a2'],
    eye: ['7a0a16', 'a01020', 'c81a2c', 'ea3a44', 'ff7a76'], gold: ['7c5410', 'a8781a', 'd09e2a', 'eec450', 'ffe792'], glow: ['8c0616', 'b80a1e', 'e0142a', 'ff2c38', 'ff6e5c'],
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
skeleton({
    hip: [3.4, 36.4, 0], knee: [3.8, 20.8, -0.5], ankle: [4, 5.2, 0.8], chest: 42, neck: [0, 51.6, 0], jaw: [0, 54.4, 0],
    shoulder: [7.8, 48.4, 0], elbow: [9.4, 38.6, 0.2], wrist: [10.3, 29.6, -0.8], index: [10.7, 25.8, -2.2], fingers: [10.7, 25.8, -0.2], thumb: [9.8, 28.2, -2.6],
});
// La capa: tres columnas de tres tramos, que mueve cloak, y los dos lóbulos, que se levantan con el brazo
m.bone('coat', 'chest', [0, 50, 4.6]); m.bone('coat_mid', 'coat', [0, 36, 6.8]); m.bone('coat_tip', 'coat_mid', [0, 22, 7.8]);
sides((n, k, at) => { m.bone(n + '_mantle', 'chest', at([5.4, 51, 0.6])); m.bone(n + '_coat', 'chest', at([10, 47, 3.6])); m.bone(n + '_coat_mid', n + '_coat', at([9.6, 35.6, 5.4])); m.bone(n + '_coat_tip', n + '_coat_mid', at([6.4, 22, 7])); });

// ── Las piernas: pantalón negro con la raya roja por fuera, polainas y zapato de charol ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', y = [0, -k * 7, 0];
    limb(T, 'thigh', at([3.5, 37.4, 0.1]), at([3.8, 20, -0.4]), 6, 7, 'pants'); limb(T, 'thigh_out', at([4.7, 35.4, 0.2]), at([4.6, 24.4, -0.1]), 4, 6, 'pants', tan(0.05)); limb(T, 'crease', at([3.3, 35.6, -3.5]), at([3.8, 22, -3.9]), 1, 1, 'pants', tan(0.12));
    limb(T, 'stripe', at([6.5, 36.2, 0.1]), at([6.5, 21.4, -0.3]), 0.6, 2, 'silk', { flat: true, opt: { shade: 0.02 } }); cube(T, 'knee', at([3.8, 20.9, -0.7]), [5, 4, 6], 'pants', [0, 0, 0], tan(0.04));
    limb(S, 'shin', at([3.8, 21.6, -0.3]), at([4, 8.6, 0.6]), 5, 6, 'pants', tan(-0.02)); limb(S, 'calf', at([4.1, 18.8, 1.5]), at([4.2, 11.6, 1.4]), 4, 5, 'pants', tan(0.03)); limb(S, 'crease', at([3.8, 20, -3.4]), at([4, 9.4, -2.6]), 1, 1, 'pants', tan(0.12)); limb(S, 'stripe', at([6.3, 20.4, -0.1]), at([6.5, 9.4, 0.6]), 0.6, 2, 'silk', { flat: true });
    limb(S, 'hem', at([4, 9.6, 0.7]), at([4, 7.2, 0.7]), 6, 7, 'pants', tan(-0.1)); limb(S, 'sock', at([4, 8, 0.8]), at([4, 4, 0.8]), 4, 5, 'spat', tan(-0.06));
    cube(F, 'sole', at([4.1, 0.5, -1.6]), [5, 1, 12], 'silk', y, tan(-0.1)); cube(F, 'heel', at([4, 2, 2.3]), [5, 2, 5], 'shoe', y, tan(-0.04)); cube(F, 'spat', at([4, 4, 1]), [5, 3, 6], 'spat', y, tan(0.02)); cube(F, 'spat_front', at([4.3, 3.2, -2.4]), [5, 2, 3], 'spat', [16, -k * 7, 0], tan(0.06));
    cube(F, 'vamp', at([4.3, 1.9, -3.6]), [5, 2, 5], 'shoe', [4, -k * 7, 0], tan(0.06)); cube(F, 'toe', at([4.7, 1.5, -7.4]), [4, 2, 4], 'shoe', [4, -k * 7, 0], tan(0.14)); cube(F, 'tip', at([4.9, 1.1, -9.4]), [2, 1, 2], 'shoe', [6, -k * 7, 0], tan(0.18));
    for (let i = 0; i < 3; i++) spot(F, 'button', at([6.6, 2.8 + i * 1.2, 1.4 - i * 0.2]), [0.5, 0.7, 0.7], 'gold', y);
});

// ── La cadera y el chaleco negro cruzado, con las dos puntas ─────────────────
cube('body', 'pelvis', [0, 36, 0.2], [11, 5, 7], 'pants', [0, 0, 0], tan(-0.03)); cube('body', 'seat', [0, 35, 2], [9, 4, 5], 'pants', [0, 0, 0], tan(-0.05));
cube('body', 'waist', [0, 40.6, 0.1], [9, 5, 6], 'vest', [0, 0, 0], tan(-0.04)); cube('body', 'waist_low', [0, 38.8, 0], [11, 3, 7], 'vest', [0, 0, 0], tan(0.02));
sides((n, k, at) => { limb('body', 'point', at([2.6, 39.6, -3.3]), at([2.2, 35.4, -3.9]), 4, 1, 'vest', tan(0.05)); cube('body', 'point_tip', at([2, 35.2, -3.9]), [2, 2, 1], 'vest', [0, 0, 45], tan(0.02)); });
limb('body', 'chain', [-3.4, 40.2, -3.9], [0.4, 38.6, -4.4], 0.6, 0.6, 'gold', { flat: true }); limb('body', 'chain', [0.4, 38.6, -4.4], [3.6, 40.6, -3.9], 0.6, 0.6, 'gold', { flat: true });
cube('chest', 'ribs', [0, 46.8, 0.1], [12, 8, 7], 'vest', [0, 0, 0], tan(-0.03)); cube('chest', 'yoke', [0, 50.4, 0.2], [13, 2, 6], 'vest', [0, 0, 0], tan(0.04)); cube('chest', 'back', [0, 47, 3.4], [12, 7, 2], 'vest', [-3, 0, 0], tan(-0.03)); cube('chest', 'neck', [0, 53, 0.1], [4, 5, 4], 'skin', [0, 0, 0], tan(-0.12));
sides((n, k, at) => {
    cube('chest', 'pec', at([3.9, 47.2, -3.3]), [5, 7, 2], 'vest', [5, k * 6, 0], tan(0.05)); cube('chest', 'lat', at([5.5, 45.4, 0.2]), [2, 4, 7], 'vest', [0, 0, -k * 8], tan(-0.05));
    limb('chest', 'lapel', at([3.8, 51.4, -3.6]), at([1.2, 43.4, -4.7]), 2, 1, 'vest', tan(0.16)); limb('chest', 'lapel_trim', at([4.9, 50.4, -3.9]), at([2.2, 43.4, -4.9]), 0.5, 0.5, 'gold', { flat: true });
    for (const [x, y] of [[3, 42], [2.8, 40], [2.6, 38]]) spot(y > 41.5 ? 'chest' : 'body', 'button', at([x, y, y > 41.5 ? -3.8 : -3.6]), [1, 1, 0.8], 'gold', [0, 0, 45]);
    // El cuello de la camisa, alto y de puntas vueltas
    cube('chest', 'collar', at([2.3, 53, 0]), [1, 3, 5], 'shirt', [0, 0, -k * 6], tan(0.02)); cube('chest', 'collar_front', at([1.9, 52.8, -2.5]), [2, 3, 1], 'shirt', [0, -k * 24, 0], tan(0.07)); limb('chest', 'collar_wing', at([2.4, 54, -2.9]), at([3.6, 51.8, -3.5]), 2, 1, 'shirt', tan(0.1));
});
cube('chest', 'collar_back', [0, 53, 2.4], [5, 3, 1], 'shirt'); cube('chest', 'cravat_knot', [0, 51.8, -3.2], [3, 2, 2], 'silk', [0, 0, 0], tan(0.1)); limb('chest', 'cravat', [0, 51.4, -3.7], [0, 47.6, -4.7], 3, 1, 'silk', tan(0.02)); limb('chest', 'cravat_fold', [-0.9, 51.2, -4.2], [-0.5, 48, -5.1], 1, 1, 'silk', tan(0.16));

// ── Los brazos: la camisa blanca, el brazalete y los guantes rojos ───────────
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'shoulder', at([8.4, 47.8, 0]), [5, 5, 6], 'shirt', [0, 0, -k * 12], tan(0.03)); limb(A, 'sleeve', at([8.4, 47, 0]), at([9.3, 38.2, 0.2]), 5, 6, 'shirt'); limb(A, 'sleeve_out', at([9.6, 45.6, 0]), at([10, 40, 0.2]), 4, 5, 'shirt', tan(0.06));
    limb(A, 'band', at([8.9, 42.9, 0.1]), at([9, 41.5, 0.1]), 6, 7, 'silk', tan(0.02)); limb(A, 'band_gold', at([11.9, 42.7, 0.1]), at([12, 41.7, 0.1]), 0.6, 1.6, 'gold', { flat: true }); limb(A, 'crease', at([7, 46, -3]), at([10.6, 43.4, -3]), 1, 1, 'shirt', tan(-0.16));
    cube(B, 'elbow', at([9.4, 38.5, 0.4]), [5, 4, 5], 'shirt', [0, 0, 0], tan(-0.03)); limb(B, 'forearm', at([9.4, 39, 0.2]), at([10, 32.4, -0.6]), 5, 5, 'shirt'); limb(B, 'crease', at([7.6, 37.6, -2.2]), at([11, 35.8, -2.5]), 1, 1, 'shirt', tan(-0.16)); limb(B, 'cuff', at([10, 33.4, -0.5]), at([10.2, 31, -0.7]), 5, 6, 'shirt', tan(0.08));
    spot(B, 'cufflink', at([12.8, 32.2, -0.6]), [0.6, 1.2, 1.2], 'gold'); const g = k > 0 ? 'glove' : 'skin'; // la izquierda, sin guante: se lo ha quitado para tomarse el pulso
    limb(B, 'glove_cuff', at([10.1, 31.8, -0.7]), at([10.3, 29.6, -0.8]), k > 0 ? 5 : 4, k > 0 ? 5 : 4, g, tan(k > 0 ? 0.08 : -0.06)); hand(n, { palm: g, digits: g, long: 7, wide: 5 });
    for (const [i, z] of [-2.2, -0.9, 0.4].entries()) limb(n + '_hand', 'seam', at([12.2, 28.4 - i * 0.2, z * 0.9 - 0.3]), at([12.2, 26.4, z]), 0.5, 0.4, k > 0 ? 'dark' : 'vein', { flat: true }); // las costuras del guante, o las venas
});

// ── La cabeza: larga, hundida de mejillas y muy blanca ───────────────────────
const EYE = 57.7;
cube('head', 'skull', [0, 58.8, 0.2], [8, 8, 8], 'skin'); cube('head', 'muzzle', [0, 55, -1.9], [5, 3, 4], 'skin', [0, 0, 0], tan(-0.01)); cube('jaw', 'chin', [0, 53.4, -2.4], [3, 2, 4], 'skin', [-4, 0, 0], tan(-0.02)); cube('jaw', 'jawbone', [0, 54, 0.1], [6, 2, 6], 'skin', [0, 0, 0], tan(-0.08));
cube('head', 'mouth', [0, 54.5, -1.9], [3, 1, 3], 'maw'); spot('head', 'lips', [0, 54.5, -4.0], [2.2, 0.35, 1], 'lip', [0, 0, 0], tan(-0.3)); limb('head', 'nose', [0, 58.4, -3.9], [0, 55.9, -4.9], 1, 1, 'skin', tan(0.07)); limb('head', 'nose_side', [0, 57, -4], [0, 55.8, -4.2], 2, 1, 'skin', tan(-0.04));
sides((n, k, at) => {
    cube('head', 'ear', at([4.4, 57.8, 0.8]), [1, 3, 2], 'skin', [0, k * 14, 0], tan(-0.06)); cube('head', 'cheek', at([2.9, 56.4, -3.6]), [2, 1, 1], 'skin', [0, 0, k * 14], tan(0.06)); limb('head', 'hollow', at([3.3, 56, -3.55]), at([2.4, 54.2, -3.5]), 1, 1, 'skin', tan(-0.26));
    spot('head', 'socket', at([2.1, EYE + 0.1, -3.72]), [3.2, 2.2, 1], 'dark', [0, 0, k * 7], tan(0.3)); spot('head', 'white', at([2.2, EYE, -3.86]), [2.4, 1.3, 1], 'white', [0, 0, k * 7], tan(-0.1)); spot('head', 'iris', at([1.95, EYE, -4]), [1.1, 1.3, 1], 'glow', [0, 0, 0], { opt: { glow: true } }); spot('head', 'pupil', at([1.95, EYE, -4.1]), [0.4, 0.7, 1], 'maw');
    spot('head', 'lid', at([2.15, EYE + 0.85, -4.08]), [3.1, 0.6, 1], 'skin', [0, 0, k * 8], tan(-0.14)); limb('head', 'brow', at([1, EYE + 1.7, -4.2]), at([4.1, EYE + 2.9, -3.6]), 1, 1, 'hair', tan(-0.05)); spot('head', 'bag', at([2.2, EYE - 1.15, -3.78]), [2, 0.3, 1], 'dark', [0, 0, k * 7], tan(0.5));
    limb('head', 'moustache', at([0.2, 55.3, -4.3]), at([2.1, 54.9, -4.1]), 0.6, 0.6, 'hair', { flat: true, opt: { shade: 0.02 } }); limb('head', 'moustache_tip', at([2, 54.9, -4.1]), at([3, 55.5, -3.8]), 0.5, 0.5, 'hair', { flat: true, opt: { shade: 0.1 } });
});
lock('jaw', [[0, 53.6, -4.2], [0, 52.2, -4.9], [0, 50.9, -5.2]], 2, 'hair', 0.02, 1); // la perilla

// ── El pelo: blanco, hacia atrás y abierto en la nuca ────────────────────────
cube('head', 'scalp', [0, 62.9, 0.7], [8, 2, 8], 'hair', [0, 0, 0], tan(-0.03)); cube('head', 'crown', [0, 64, 1.1], [6, 2, 6], 'hair', [-4, 0, 0], tan(0.04)); cube('head', 'nape', [0, 59.4, 4.3], [8, 7, 2], 'hair', [0, 0, 0], tan(-0.06)); cube('head', 'peak', [0, 62.9, -3.8], [2, 2, 1], 'hair', [0, 0, 45], tan(0.06));
for (const [x, b, sh] of [[-2.7, -2.1, 0], [-0.9, -0.5, 0.08], [0.9, 0.5, 0.02], [2.7, 2.1, 0.09]]) { limb('head', 'comb', [x, 62.9, -3.9], [b, 65.2, -0.2], 2, 1, 'hair', tan(sh)); limb('head', 'comb_back', [b, 65.1, -0.5], [b * 1.3, 63.2, 4.8], 2, 1, 'hair', tan(sh + 0.03)); }
limb('head', 'streak', [1.9, 63.2, -4.2], [1.5, 65.7, -0.2], 1, 1, 'silk', tan(0.1)); limb('head', 'streak', [1.5, 65.6, -0.4], [2.2, 63.4, 5.2], 1, 1, 'silk', tan(0.14)); // un mechón rojo
sides((n, k, at) => {
    cube('head', 'temple', at([4.1, 61, 0.6]), [1, 4, 7], 'hair', [0, 0, 0], tan(-0.03)); limb('head', 'sweep', at([4.3, 61.8, -3]), at([4.6, 59, 3.6]), 1, 2, 'hair', tan(0.05)); limb('head', 'sideburn', at([4.2, 59.6, -1.2]), at([4, 56.6, -1.6]), 1, 1, 'hair', tan(-0.02));
    lock('head', [[3.2 * k, 58.6, 4.6], [3.9 * k, 55.8, 5.8], [5.4 * k, 54.6, 7.2]], 3, 'hair', 0.02); lock('head', [[1.2 * k, 58, 5], [1.5 * k, 55, 6.4], [2.4 * k, 53.6, 8.2]], 3, 'hair', 0.06);
});

// ── La capa. Los lóbulos ─────────────────────────────────────────────────────
sides((n, k, at) => {
    const M = n + '_mantle';
    cube(M, 'lobe', at([8.8, 50.8, 0.8]), [10, 4, 11], 'coat', [0, 0, -k * 12], tan(0.04)); cube(M, 'lobe_top', at([7.9, 52.7, 1.2]), [7, 3, 8], 'coat', [0, 0, -k * 8], tan(0.1)); cube(M, 'lobe_out', at([12.2, 48.4, 1]), [5, 7, 10], 'coat', [0, 0, -k * 26], tan(0)); cube(M, 'lobe_low', at([13.4, 44.6, 1.4]), [3, 6, 8], 'coat', [0, 0, -k * 2], tan(-0.06));
    cube(M, 'under', at([10.6, 47.6, 1]), [5, 5, 9], 'lining', [0, 0, -k * 22], tan(-0.06));
    // El ribete de oro, y el cuello vuelto
    for (const [a, b] of [[[4.3, 52.9, -3.6], [9.6, 51.5, -4.9]], [[9.6, 51.5, -4.9], [13.4, 47.6, -4.1]], [[13.4, 47.6, -4.1], [14.4, 41.8, -2.6]]]) limb(M, 'trim', at(a), at(b), 1, 1, 'gold', { flat: true });
    limb(M, 'trim_low', at([14.5, 41.8, -2.4]), at([14.4, 41.6, 5.2]), 1, 1, 'gold', { flat: true });
    cube('chest', 'stand', at([4.5, 54, 3.4]), [1, 5, 6], 'coat', [0, k * 18, -k * 14], tan(0.05)); cube('chest', 'stand_in', at([3.8, 54, 3.2]), [1, 5, 5], 'lining', [0, k * 18, -k * 14], tan(0.05)); limb('chest', 'stand_trim', at([5.2, 56.5, 0.8]), at([3.9, 56.7, 6.2]), 1, 0.8, 'gold', { flat: true });
    cube(M, 'clasp', at([4.6, 51.4, -4.1]), [2, 2, 1], 'gold', [0, 0, 45], { mat: 'gold' });
});
cube('chest', 'stand_back', [0, 54.4, 5.9], [8, 6, 1], 'coat', [-10, 0, 0], tan(0.04)); cube('chest', 'stand_back_in', [0, 54.2, 5.2], [7, 5, 1], 'lining', [-10, 0, 0], tan(0.04)); spot('chest', 'stand_trim', [0, 57.4, 6.4], [8, 0.8, 1], 'gold', [-10, 0, 0]);
limb('chest', 'chain', [-4.4, 51.2, -4.6], [0, 49.9, -5.2], 0.7, 0.7, 'gold', { flat: true }); limb('chest', 'chain', [0, 49.9, -5.2], [4.4, 51.2, -4.6], 0.7, 0.7, 'gold', { flat: true });
// La espalda: se estrecha hasta la punta. Por dentro, púrpura, como visten los suyos
const pane = (bone, name, a, b, w, sh, twist = 0, o = {}) => { limb(bone, name, a, b, w, 2, 'coat', { opt: { shade: sh, ...o } }); limb(bone, name + '_in', [a[0], a[1] - 0.3, a[2] - 1.2], [b[0], b[1] + 0.3, b[2] - 1.2], w - 1, 1, 'lining', tan(-0.02)); };
pane('coat', 'back', [0, 51.6, 4.8], [0, 35.4, 7], 13, 0.02); pane('coat_mid', 'back', [0, 36.4, 6.9], [0, 21.4, 7.9], 11, 0); pane('coat_tip', 'back', [0, 22.4, 7.8], [0, 14, 8], 8, -0.02); pane('coat_tip', 'back', [0, 15, 8], [0, 9.6, 8.1], 5, -0.04); limb('coat_tip', 'point', [0, 10.4, 8.1], [0, 6, 8.2], 2, 1, 'coat', tan(-0.04));
sides((n, k, at) => {
    const A = n + '_coat', B = A + '_mid', C = A + '_tip';
    limb(A, 'side', at([9.8, 49.6, 4.4]), at([9.6, 35, 6]), 9, 2, 'coat', tan(-0.02)); limb(A, 'side_in', at([9.8, 49, 3.2]), at([9.6, 35.4, 4.8]), 8, 1, 'lining', tan(-0.04)); limb(A, 'flank', at([13.6, 45.6, 3.4]), at([12.8, 35.4, 4.6]), 2, 5, 'coat', tan(0.05)); limb(A, 'edge', at([14.4, 44, 1]), at([13.4, 35.2, 2.4]), 1, 1, 'gold', { flat: true });
    limb(B, 'side', at([9.2, 36, 5.9]), at([6, 21.6, 7.4]), 9, 2, 'coat', tan(-0.03)); limb(B, 'side_in', at([9.2, 35.6, 4.7]), at([6, 22, 6.2]), 8, 1, 'lining', tan(-0.04)); limb(B, 'flank', at([12.6, 36, 4.6]), at([9.4, 22.4, 6.6]), 2, 3, 'coat', tan(0.05)); limb(B, 'edge', at([13.4, 35.8, 2.8]), at([10.2, 22, 5.6]), 1, 1, 'gold', { flat: true });
    limb(C, 'side', at([5.8, 22.6, 7.3]), at([2.6, 12.4, 7.8]), 6, 2, 'coat', tan(-0.05)); limb(C, 'side_in', at([5.8, 22, 6.2]), at([2.8, 13.6, 6.7]), 5, 1, 'lining', tan(-0.04)); limb(C, 'edge', at([9.4, 22.6, 6]), at([3.6, 11.4, 7.4]), 1, 1, 'gold', { flat: true }); limb(C, 'edge', at([3.8, 12, 7.5]), at([0.9, 7.4, 8.1]), 1, 1, 'gold', { flat: true });
});
// Bordadas en oro, las arterias de un corazón de verdad: no son iguales a los dos lados
const sew = (bone, pts, w = 0.8) => pts.slice(1).forEach((b, i) => limb(bone, 'sewn', pts[i], b, w, 0.5, 'gold', { flat: true, opt: { shade: -0.04 } }));
sew('coat', [[1.2, 49, 6.3], [-0.6, 45, 6.9], [1, 40.6, 7.4], [-0.4, 36.2, 8]], 1); sew('coat', [[-0.6, 45, 6.9], [-3.4, 43, 7.1], [-5, 39.4, 7.6]]); sew('coat', [[1, 40.6, 7.4], [3.8, 39.6, 7.6], [5.6, 36.6, 8]]); sew('coat', [[-3.4, 43, 7.1], [-5.6, 44.2, 7]], 0.6);
sew('coat_mid', [[-0.4, 36, 8.1], [1.2, 31, 8.4], [-0.5, 26.4, 8.7], [0.3, 22, 9]], 1); sew('coat_mid', [[1.2, 31, 8.4], [4, 28.6, 8.6]], 0.7); sew('coat_mid', [[-0.5, 26.4, 8.7], [-3.4, 23.6, 8.9]], 0.7); sew('coat_tip', [[0.3, 21.8, 9], [-0.4, 16, 9.2], [0, 11, 9.3]], 0.8);
sew('right_coat', [[6.6, 43, 6.2], [9, 41, 6.4], [11.6, 42.4, 6.2]]); sew('right_coat', [[9, 41, 6.4], [10.4, 36.8, 6.9]], 0.6); sew('left_coat', [[-6.2, 40, 6.5], [-9.4, 38.4, 6.7], [-11.4, 39.6, 6.6]]); sew('left_coat', [[-6.8, 46.4, 5.8], [-10.4, 46.2, 5.8]], 0.6);

// ── Las arterias: dos tubos de cristal con anillos de oro. Los latidos corren por dentro ──
const TUBES = { left: [3, [[-3.9, 47.4, -5], [-7.2, 53.4, -5.6], [-9.6, 58, -2.4], [-9.8, 59.2, 2.6], [-7.8, 56.2, 7.4], [-3.4, 51, 8.6]]], right: [2, [[3.9, 47.4, -5], [7.4, 52.8, -5.4], [9.4, 55.8, -1.2], [8.4, 55.2, 4.6], [3.2, 51, 8.6]]] }, BEADS = {};
for (const [n, [w, pts]] of Object.entries(TUBES)) {
    const T = n + '_tube'; BEADS[n] = []; m.bone(T, 'chest', pts[0]);
    pts.slice(1).forEach((b, i) => {
        const a = pts[i], mid = a.map((v, j) => (v + b[j]) / 2);
        limb(T, 'tube', a, b.map((v, j) => v + (v - a[j]) * 0.08), w, w, 'glass', tan(0.02 + (i % 2) * 0.05)); limb(T, 'shine', [a[0], a[1] + w / 2 + 0.1, a[2]], [b[0], b[1] + w / 2 + 0.1, b[2]], 0.6, 0.6, 'glow', { flat: true });
        if (i) cube(T, 'ring', a, [w + 1, 1, w + 1], 'gold', [0, 1, 2].map(j => [i === 1 ? -14 : i === 2 ? -62 : i === 3 ? 118 : 150, 0, (n === 'left' ? 24 : -24) * (i < 2 ? 1 : 0.5)][j]), { mat: 'gold' });
        const bead = `${n}_beat_${i + 1}`; m.bone(bead, T, mid); BEADS[n].push(bead); // del final al principio: de la espalda al broche
        const q = (a, t) => a.map((v, j) => v + (b[j] - v) * t); limb(bead, 'beat', q(a, 0.16), q(a, 0.84), w + 0.8, w + 0.8, 'glow', { flat: true, opt: { glow: true } });
    });
    sides((s, k) => { if (s === n) cube('chest', 'socket', [3.9 * k, 47.2, -4.7], [w + 1, 2, 2], 'gold', [10, 0, k * 20], { mat: 'gold' }); });
}
// El izquierdo tiene cinco tramos y el derecho, cuatro: uno vacío, para que cada hueso tenga su pareja
m.bone('right_beat_5', 'right_tube', TUBES.right[1][4]);
cube('chest', 'pump', [0, 50.6, 8], [9, 4, 2], 'gold', [-6, 0, 0], { mat: 'gold' }); cube('chest', 'pump_core', [0, 50.6, 8.8], [4, 2, 1], 'glow', [-6, 0, 0], { mat: 'light', opt: { glow: true } });

// ── El broche: un corazón encerrado en oro ───────────────────────────────────
m.bone('heart', 'chest', [0, 45.6, -4.6]);
cube('chest', 'brooch', [0, 45.6, -4.4], [7, 7, 1], 'vest', [0, 0, 45], tan(-0.14)); for (const [a, b] of [[[0, 51, -4.9], [5.4, 45.6, -4.9]], [[5.4, 45.6, -4.9], [0, 40.2, -4.9]], [[0, 40.2, -4.9], [-5.4, 45.6, -4.9]], [[-5.4, 45.6, -4.9], [0, 51, -4.9]]]) limb('chest', 'brooch_ring', a, b, 1, 1.4, 'gold', { flat: true });
mark('heart', 'heart', [0, 45.6, -5.3], SUITS.heart, 0.9, 'glow', [0, 0, 0], { opt: { glow: true } }); spot('heart', 'heart_shine', [-1.5, 46.9, -5.9], [1, 1, 0.5], 'white');

// ── El Ojo de Aura, el talismán: el que se clava en el pecho y el que saca con la mano ──
// El mismo que se lleva en la mochila (ojo_de_aura): blanco, acabado en punta a los lados, con el iris rojo por fuera y violeta por dentro
const talisman = (bone, iris, [x, y, z], s, palm = false) => { // palm: mira hacia fuera de la mano, no hacia delante
    const flat = (b, name, dx, dy, dz, size, paint, o = {}) => spot(b, name, palm ? [x - dz * s, y + dy * s, z + dx * s] : [x + dx * s, y + dy * s, z - dz * s], (palm ? [size[2], size[1], size[0]] : size).map(v => v * s), paint, palm ? [0, 0, 0] : o.turn || [0, 0, 0], { opt: { shade: o.shade || 0, glow: o.glow } });
    for (const [w, h, d, sh] of [[6, 7, 5, 0.04], [9, 5, 4.4, 0], [12, 3, 3.4, -0.06], [14, 1, 2.4, -0.14]]) flat(bone, 'ball', 0, 0, 0, [w, h, d], 'white', { shade: sh });
    for (const d of [1, -1]) { flat(bone, 'rim', d * 7.2, 0, 0, [1, 1, 2.8], 'silk'); flat(bone, 'red', d * 4.6, d * 0.7, 2.1, [1.8, 0.5, 0.5], 'vein', { turn: [0, 0, 24] }); }
    flat(iris, 'ring', 0, 0, 2.6, [5, 3.4, 0.8], 'glow', { glow: true }); flat(iris, 'ring', 0, 0, 2.6, [3.4, 5, 0.8], 'glow', { glow: true }); flat(iris, 'iris', 0, 0, 2.9, [3.2, 3.2, 0.8], 'violet'); flat(iris, 'pupil', 0, 0, 3.2, [1.4, 1.8, 0.8], 'maw'); flat(iris, 'glint', 0.9, 1, 3.4, [0.9, 0.9, 0.6], 'white', { shade: 0.3 });
};
m.bone('eye', 'chest', [0, 45.6, -4.6]); m.bone('eye_iris', 'eye', [0, 45.6, -7]); m.bone('eye_top', 'eye', [0, 49, -6]); m.bone('eye_low', 'eye', [0, 42.2, -6]); talisman('eye', 'eye_iris', [0, 45.6, -6], 0.9);
for (const [b, k] of [['eye_top', 1], ['eye_low', -1]]) { m.flat(b, 'lid', [-3, k > 0 ? 45.6 : 42.2, -9.4], [6, 3.4, 5], 'husk', { opt: { paint: 'lid', shade: 0.05 * k } }); m.flat(b, 'lid_wide', [-5.4, k > 0 ? 45.6 : 43.2, -9.1], [10.8, 2.4, 4.4], 'husk', { opt: { paint: 'lid', shade: 0.02 * k } }); }
m.bone('palm_eye', 'right_hand', [9.8, 26.4, -1.2]); talisman('palm_eye', 'palm_eye', [8, 25.8, -1.2], 0.66, true);

// ── Los nodos: las venas que lleva pintadas, y lo que se enciende encima cuando se abren ──
const net = (bone, at, lines) => lines.forEach(([w, ...pts]) => pts.slice(1).forEach((b, i) => limb(bone, 'node', at(pts[i]), at(b), w, 0.6, 'glow', { flat: true, opt: { glow: true } })));
const dot = (bone, at, p, s) => spot(bone, 'node_dot', at(p), [s, s, 0.8], 'glow', [0, 0, 45], { opt: { glow: true, shade: 0.2 } });
m.bone('chest_nodes', 'chest', [0, 45.6, -4]); m.bone('head_nodes', 'head', [0, 54.8, -2.4]);
net('head_nodes', v => v, [[0.5, [-1.6, 52.6, -2.8], [-3.3, 54.6, -3.6], [-3.2, 56.4, -4.1], [-3.9, 59.6, -3.9], [-3.1, 62, -4]], [0.4, [-3.2, 56.4, -4.1], [-1.5, 56.2, -4.2]], [0.4, [-3.9, 59.6, -3.9], [-4.5, 60.8, -1.4]], [0.4, [1.6, 52.6, -2.8], [3, 54.8, -3.7], [3.4, 56.8, -4]]]);
limb('head', 'vein', [-3.3, 54.6, -3.5], [-3.2, 56.4, -4], 0.4, 0.5, 'vein', { flat: true }); limb('head', 'vein', [-3.2, 56.4, -4], [-3.9, 59.6, -3.8], 0.4, 0.5, 'vein', { flat: true }); limb('head', 'vein', [-3.9, 59.6, -3.8], [-3.1, 62, -3.9], 0.4, 0.5, 'vein', { flat: true });
sides((n, k, at) => {
    for (const b of ['arm', 'forearm', 'hand', 'leg', 'shin']) { const up = m.bones.find(x => x.name === `${n}_${b}`); m.bone(`${n}_${b}_nodes`, up.name, up.pivot); }
    net('chest_nodes', at, [[0.7, [4.6, 46.6, -4.9], [6, 48.6, -4.4], [7, 48.8, -3.6]], [0.7, [4, 43.8, -4.8], [5.2, 42, -4]], [0.5, [6, 48.6, -4.4], [5.4, 50.6, -4.2]]]);
    net(`${n}_arm_nodes`, at, [[0.8, [8, 47.6, -3.2], [9.6, 45, -3.4], [8.4, 42.2, -3.6], [9.4, 38.8, -3]], [0.6, [9.6, 45, -3.4], [11.6, 43.8, -2.6]], [0.6, [11.7, 46, 0.6], [12.3, 43, 0], [12.2, 39.2, 0.6]]]); dot(`${n}_arm_nodes`, at, [9.5, 45, -3.5], 1.8);
    net(`${n}_forearm_nodes`, at, [[0.8, [9.4, 38.8, -2.7], [10.6, 35.8, -3.2], [9.4, 33, -3.6], [10.3, 30, -3.6]], [0.6, [12.2, 38.4, 0.4], [12.8, 34.6, -0.4], [13, 31, -0.4]]]); dot(`${n}_forearm_nodes`, at, [10.5, 35.8, -3.3], 1.6);
    net(`${n}_hand_nodes`, at, [[0.5, [12.7, 29.4, -0.8], [12.7, 27.4, -0.8], [12.5, 25.8, -2]], [0.5, [12.7, 27.4, -0.8], [12.5, 25.8, 0.4]]]); m.flat(`${n}_hand_nodes`, `${n}_node_palm`, [(k > 0 ? 12.3 : -13.1), 27, -1.5], [0.8, 1.4, 1.4], 'light', { sheet: 'light', r: [45, 0, 0], o: at([12.7, 27.7, -0.8]), opt: { paint: 'glow', glow: true } });
    net(`${n}_leg_nodes`, at, [[0.8, [2.6, 35.8, -3.9], [4.8, 31.6, -4.1], [3, 27, -4.2], [4.2, 21.6, -4.2]], [0.6, [4.8, 31.6, -4.1], [6.4, 29.4, -3.4]]]); dot(`${n}_leg_nodes`, at, [4.7, 31.6, -4.2], 1.8);
    net(`${n}_shin_nodes`, at, [[0.8, [4.2, 20.4, -3.7], [3, 16.4, -3.5], [4.8, 12.4, -3.1], [3.9, 8.4, -2.8]], [0.5, [3, 16.4, -3.5], [1.7, 14.6, -2.8]]]); dot(`${n}_shin_nodes`, at, [3.1, 16.4, -3.6], 1.6);
});

// ── Las raíces de la semilla: le salen por la espalda y se clavan en el suelo ─
sides((n, k, at) => {
    const grow = (bone, pts, w) => { m.bone(bone, 'chest', at(pts[0])); pts.slice(1).forEach((b, i) => { const a = pts[i]; limb(bone, 'root', at(a), at(b.map((v, j) => v + (v - a[j]) * 0.06)), Math.max(1, Math.round(w - i * 0.6)), Math.max(1, Math.round(w - i * 0.6)), 'bark', tan(i % 2 ? 0.05 : -0.04)); if (i && i < 4) limb(bone, 'thorn', at(b), at([b[0] + 1.2, b[1] + 1.8, b[2] + 1.4]), 1, 1, 'bark', tan(0.16)); }); limb(bone, 'sap', at([pts[1][0], pts[1][1] + w / 2, pts[1][2]]), at([pts[2][0], pts[2][1] + w / 2 - 0.3, pts[2][2]]), 0.5, 0.5, 'glow', { flat: true }); };
    grow(n + '_root_high', [[3, 46, 3.4], [8, 57, 12], [15.6, 60, 12], [21.6, 50, 9], [24.4, 30, 7.4], [25.4, 8, 6.6], [25.6, 0.6, 6.4]], 5); grow(n + '_root_low', [[3, 44, 3.4], [9, 46, 14], [15, 42, 17], [17.6, 26, 17.6], [18.4, 8, 18], [18.6, 0.6, 18]], 4);
});

m.pack([/^skin$/, /^(hair|shirt)$/, /^coat$/, /^lining$/, /^(vest|pants)$/, /^(shoe|spat|glove|silk)$/, /^(glass|bark|lid)$/, /^light$/, /./]);
require('./carmesi_corazon_body_mueve')(m, { beads: BEADS });
m.save(process.argv[2]);
