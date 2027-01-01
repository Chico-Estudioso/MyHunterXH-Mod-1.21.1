// Neferpitou, como en la serie: piernas largas, chaqueta azul de doble botonadura que se abre en la cadera, pantalón corto a rayas, medias a rayas hasta debajo de la rodilla, y la rodilla
// al aire, con una bola como la de un muñeco. Pelo blanco lleno de rizos, dos orejas de gato, los ojos rojos y una cola larga y fina que sube por detrás y acaba en gancho.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('neferpitou_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, sides, skeleton, hand, tan, rnd, ramp } = require('./persona')(m, { navy: 'cloth', stripe: 'stripe', shoe: 'husk', tail: 'stalk', inner: 'stalk' });
m.paint = {
    skin: ramp('efd3cc'), hair: ramp('b2c4da', { dark: 0.42, light: 1.22 }), tail: ramp('b2c4da', { dark: 0.42, light: 1.22 }), navy: ramp('28306e'), stripe: ramp('a65846'), shoe: ramp('1c2250'), gold: ramp('dcb64a'), inner: ramp('dd9a98'), claw: ramp('b9a8a0'),
    dark: ['0a0610', '120c18', '1c1424', '281e32', '342840'], white: ['c8ccd4', 'dfe2e8', 'f0f2f6', 'fafbfd', 'ffffff'], maw: ['1c0408', '3a0a12', '5e1420', '86202e', 'aa3040'],
    eye: ['7a0810', 'a80e18', 'd61c22', 'f44636', 'ff8a70'], glow: ['8a0a12', 'b81018', 'e0242a', 'ff5a48'],
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
skeleton({
    hip: [3.3, 34, 0], knee: [3.9, 19.6, -0.5], ankle: [4.2, 4, 0.8], chest: 39.6, neck: [0, 48.4, 0], jaw: [0, 51, 0],
    shoulder: [6.8, 46.2, 0], elbow: [8.7, 37.4, 0.2], wrist: [9.8, 29, -0.8], index: [10.2, 25.6, -2.2], fingers: [10.2, 25.6, -0.2], thumb: [9.4, 27.8, -2.4],
});
m.bone('mane', 'head', [0, 54.4, 4.4]); m.bone('mane_tip', 'mane', [0, 52, 6.4]);
m.bone('back_skirt', 'body', [0, 36.4, 2.8]);
sides((n, k, at) => { m.bone(n + '_ear', 'head', at([3, 58.6, 0.4])); m.bone(n + '_skirt', 'body', at([3, 36.4, -2.4])); m.bone(n + '_bang', 'head', at([3.8, 56, -3.8])); });

// ── Las piernas ──────────────────────────────────────────────────────────────
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot';
    limb(T, 'shorts', at([3.4, 33.4, 0.2]), at([3.9, 24, -0.2]), 7, 8, 'stripe'); limb(T, 'hem', at([3.8, 25.4, -0.1]), at([3.9, 23.2, -0.2]), 7, 8, 'stripe', tan(-0.16));
    limb(T, 'seat', at([3.2, 33.6, 2.4]), at([3.7, 27, 1.8]), 6, 5, 'stripe', tan(-0.04));
    limb(T, 'thigh', at([3.8, 26, -0.1]), at([3.9, 20.4, -0.5]), 5, 5, 'skin', tan(-0.1));
    // La rodilla: una bola, con su junta arriba y abajo
    cube(T, 'knee', at([3.9, 19.6, -0.6]), [5, 4, 5], 'skin', [0, 0, 0], tan(0.06)); cube(T, 'knee_cap', at([3.9, 19.6, -3.1]), [3, 3, 1], 'skin', [0, 0, 0], tan(0.12));
    cube(T, 'joint', at([3.9, 21.7, -0.5]), [4, 1, 4], 'skin', [0, 0, 0], tan(-0.42)); cube(S, 'joint', at([3.9, 17.5, -0.4]), [4, 1, 4], 'skin', [0, 0, 0], tan(-0.42));
    limb(S, 'shin', at([3.9, 18, -0.4]), at([4, 13.4, 0]), 4, 5, 'skin', tan(-0.04));
    limb(S, 'sock_top', at([4, 15.6, -0.2]), at([4, 13.6, -0.1]), 6, 7, 'stripe', tan(-0.14)); limb(S, 'sock', at([4, 14.6, -0.1]), at([4.2, 2.8, 0.8]), 5, 5, 'stripe'); limb(S, 'calf', at([4, 13.8, 1.8]), at([4.1, 7.6, 2]), 5, 4, 'stripe', tan(0.03));
    // El mocasín
    cube(F, 'sole', at([4.2, 0.5, -2]), [5, 1, 13], 'shoe', [0, -k * 4, 0], tan(-0.24)); cube(F, 'heel', at([4.2, 2.2, 2]), [5, 4, 5], 'shoe', [0, -k * 4, 0], tan(-0.02));
    cube(F, 'vamp', at([4.4, 2, -3.4]), [5, 3, 7], 'shoe', [7, -k * 4, 0], tan(0.04)); cube(F, 'toe', at([4.8, 1.6, -7]), [4, 2, 3], 'shoe', [0, -k * 4, 0], tan(0.08)); cube(F, 'tongue', at([4.3, 4, -1.8]), [4, 2, 2], 'shoe', [-18, -k * 4, 0], tan(0.14));
});

// ── La chaqueta ──────────────────────────────────────────────────────────────
cube('body', 'pelvis', [0, 33.4, 0.2], [9, 5, 7], 'stripe'); cube('body', 'waist', [0, 37.6, 0.1], [9, 5, 6], 'navy', [0, 0, 0], tan(-0.05)); cube('body', 'belt', [0, 36, 0.1], [12, 2, 8], 'navy', [0, 0, 0], tan(-0.1));
cube('chest', 'ribs', [0, 43.4, 0.1], [11, 8, 7], 'navy'); cube('chest', 'bust', [0, 43.6, -2.6], [9, 5, 3], 'navy', [6, 0, 0], tan(0.04)); cube('chest', 'yoke', [0, 47, 0.2], [12, 2, 6], 'navy', [0, 0, 0], tan(0.05)); cube('chest', 'low', [0, 40.2, 0.1], [9, 3, 6], 'navy', [0, 0, 0], tan(-0.03));
limb('chest', 'seam_front', [0.3, 45.4, -4.2], [0.3, 39.4, -3.3], 1, 1, 'navy', tan(-0.26)); limb('chest', 'seam_back', [0, 47.4, 3.5], [0, 39, 3.1], 1, 1, 'navy', tan(-0.18));
limb('chest', 'neck', [0, 51.4, 0.2], [0, 47, 0.4], 4, 4, 'skin', tan(-0.12)); cube('chest', 'throat', [0, 46.6, -3], [4, 4, 2], 'skin', [-6, 0, 0], tan(-0.04));
sides((n, k, at) => {
    const K = n + '_skirt';
    limb('chest', 'lapel', at([3.3, 49, -2.5]), at([1.2, 43.8, -4.6]), 3, 1, 'navy', { opt: { shade: 0.16 } }); cube('chest', 'lapel_tip', at([4, 46.4, -3.9]), [3, 2, 1], 'navy', [0, k * 8, -k * 26], tan(0.2));
    cube('chest', 'collar', at([3, 49, 0.6]), [1, 3, 6], 'navy', [0, 0, -k * 18], tan(0.1));
    for (let i = 0; i < 2; i++) spot('chest', 'button', at([2.4 - i * 0.2, 42.6 - i * 2.7, -4.35 + i * 0.75]), [1, 1, 1], 'gold', [0, 0, 0], tan(0.2));
    spot('body', 'button', at([2.1, 37.7, -3.2]), [1, 1, 1], 'gold', [0, 0, 0], tan(0.2));
    // Los faldones, que se abren desde la cintura
    cube(K, 'skirt', at([3.2, 33.6, -4.2]), [6, 6, 1], 'navy', [-16, k * 6, k * 3], tan(0.02)); cube(K, 'skirt_side', at([6.6, 33.6, -1]), [1, 6, 7], 'navy', [0, 0, k * 15], tan(0.05));
    cube('back_skirt', 'skirt_side', at([6.5, 33.6, 3]), [1, 6, 4], 'navy', [6, 0, k * 15], tan(0)); cube('back_skirt', 'skirt', at([3.1, 33.4, 4.9]), [7, 6, 1], 'navy', [16, 0, k * 3], tan(-0.04));
});
cube('chest', 'collar_back', [0, 49.2, 3.2], [6, 3, 1], 'navy', [-14, 0, 0], tan(0.06));

// ── Los brazos ───────────────────────────────────────────────────────────────
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'shoulder', at([6.9, 46, 0]), [4, 4, 5], 'navy', [0, 0, -k * 16], tan(0.06)); limb(A, 'upper', at([7.3, 46, 0]), at([8.7, 36.6, 0.2]), 4, 5, 'navy', tan(0.01));
    limb(B, 'forearm', at([8.6, 38.2, 0.2]), at([9.7, 30.6, -0.6]), 4, 5, 'navy'); cube(B, 'elbow', at([8.7, 37.4, 1]), [4, 3, 4], 'navy', [0, 0, 0], tan(-0.1));
    limb(B, 'cuff', at([9.5, 32.4, -0.5]), at([9.9, 29.4, -0.8]), 5, 6, 'navy', tan(0.1)); spot(B, 'cuff_button', at([12.4, 31, -2]), [1, 1, 1], 'gold', [0, 0, 0], tan(0.2));
    hand(n, { palm: 'skin', digits: 'skin', nail: 'claw', long: 6, wide: 4 });
});

// ── La cabeza ────────────────────────────────────────────────────────────────
cube('head', 'skull', [0, 54.4, 0.2], [8, 7, 8], 'skin'); cube('head', 'muzzle', [0, 51.4, -1.8], [6, 2, 4], 'skin', [0, 0, 0], tan(0)); cube('jaw', 'chin', [0, 50.2, -1.9], [4, 1, 4], 'skin', [-4, 0, 0], tan(-0.03)); cube('jaw', 'jawbone', [0, 50.7, 0.6], [6, 2, 5], 'skin', [0, 0, 0], tan(-0.08));
cube('head', 'mouth', [0, 50.7, -1.8], [4, 1, 3], 'maw'); spot('head', 'nose', [0, 52.4, -3.95], [1, 1, 1], 'skin', [0, 0, 0], tan(-0.18));
spot('head', 'lips', [0, 51, -3.9], [2, 1, 1], 'inner', [0, 0, 0], tan(-0.45));
sides((n, k, at) => {
    // Los ojos: grandes, con la raya de arriba que se alarga, y la pupila de gato
    spot('head', 'white', at([2.3, 53.9, -3.8]), [3, 2, 1], 'white', [0, 0, 0], tan(-0.06)); spot('head', 'iris', at([2, 53.9, -4]), [2, 2, 1], 'eye', [0, 0, 0], { opt: { glow: true } }); spot('head', 'pupil', at([1.9, 53.9, -4.15]), [0.6, 2, 1], 'maw', [0, 0, 0], tan(-0.3));
    spot('head', 'lash', at([2.4, 55.2, -4.05]), [4, 1, 1], 'dark', [0, 0, -k * 5]); spot('head', 'lash_tip', at([4, 54.4, -3.75]), [1, 2, 1], 'dark'); spot('head', 'lid', at([2.3, 52.6, -3.75]), [2, 1, 1], 'skin', [0, 0, 0], tan(-0.24));
    spot('jaw', 'fang', at([1.1, 50.9, -3.2]), [1, 1, 1], 'white');
    // La oreja: ancha abajo, en punta y vuelta un poco hacia fuera, rosa por dentro
    const E = n + '_ear';
    const TURN = [0, -k * 20, -k * 12];
    [[59.6, 5, 3, 0], [61, 4, 3, 0.02], [62.2, 3, 2, 0.05], [63.3, 2, 2, 0.08], [64.3, 1, 1, 0.12]].forEach(([y, w, d, sh], i) => cube(E, 'ear', at([3.5 + i * 0.42, y, 0.7]), [w, 2, d], 'hair', TURN, tan(sh)));
    [[60.2, 3], [61.5, 2], [62.6, 1]].forEach(([y, w], i) => cube(E, 'ear_in', at([3 + i * 0.42, y, -0.9 + i * 0.1]), [w, 2, 1], 'inner', TURN, tan(i * 0.05)));
});

// ── El pelo: rizos. Cada uno baja pegado a la cabeza y en la punta se da la vuelta hacia fuera ──
cube('head', 'scalp', [0, 57.6, 0.6], [9, 3, 9], 'hair', [0, 0, 0], tan(-0.04)); cube('head', 'crown', [0, 59.2, 0.8], [7, 2, 7], 'hair', [0, 0, 0], tan(0.04)); cube('head', 'scalp_back', [0, 54.6, 3.8], [9, 7, 3], 'hair', [0, 0, 0], tan(-0.12));
const curl = (bone, pts, wide, shade = 0) => pts.slice(1).forEach((b, i) => { const a = pts[i], w = Math.max(1, wide - i); limb(bone, 'curl', a, b.map((v, j) => v + (v - a[j]) * 0.12), w, Math.max(1, w - (i > 1)), 'hair', { opt: { shade: shade + i * 0.045, share: 6 } }); });
sides((n, k, at) => {
    const C = (bone, list, w, sh) => curl(bone, list.map(at), w, sh);
    // El flequillo, partido en medio, y los dos mechones que enmarcan la cara
    C('head', [[0.5, 60, -3], [1.6, 58.2, -5], [2.9, 56.6, -5.1], [2.6, 55.9, -5.6]], 3, 0.02); C('head', [[2.4, 60, -2.6], [4, 58, -4.4], [5, 56, -4.5]], 3, 0);
    C(n + '_bang', [[4.4, 58, -3.2], [5.1, 54, -4.2], [4.7, 50.6, -4.4], [5.7, 48.6, -4.8], [6.8, 49, -5]], 3, 0.04);
    // Por los lados
    C('head', [[4, 58.6, -0.8], [5.3, 55.6, -1.4], [5.1, 52.2, -1], [6.4, 50.8, -1.2], [7.4, 51.8, -1.4]], 3, -0.03); C('head', [[4, 58.8, 2], [5.6, 56, 2.4], [5.6, 52.8, 3], [7, 51.6, 3.4], [7.8, 53, 3.4]], 4, -0.05);
    // Coronilla: los que se escapan hacia arriba y hacia los lados
    C('head', [[2.4, 59.4, 2.4], [5, 58.8, 3.4], [6.8, 56.8, 3.8], [8, 57.8, 4]], 3, 0.04); C('head', [[0.8, 60, -1.4], [1.8, 61.2, -3], [1.2, 60.8, -5]], 2, 0.08);
    // La nuca
    C('mane', [[2.4, 57, 4.4], [3.6, 53.8, 5.8], [3.4, 51.2, 5.8], [4.8, 49.8, 6.8], [5.6, 50.8, 7.6]], 4, -0.05); C('mane', [[1.4, 59, 3.6], [2.2, 57, 6.4], [2.2, 54.6, 7.4], [3.4, 53.8, 8.8], [4, 55, 9.4]], 4, 0);
    C('mane_tip', [[1, 53, 6], [1.6, 50.2, 7], [1.4, 48.4, 7.2], [2.4, 47.4, 8.4], [3, 48.4, 9]], 3, -0.03);
});
curl('head', [[0.2, 60, 0], [-0.8, 61.8, -0.6], [0.4, 62.8, -1.6], [1.2, 62, -2.2]], 2, 0.1); curl('mane', [[0, 59, 4], [0, 56.4, 6.8], [0.2, 53.4, 7.8], [-0.6, 51.8, 9.2]], 4, -0.02);

// ── La cola ──────────────────────────────────────────────────────────────────
const T = require('./neferpitou_body_cola');
cube('body', 'tail_root', [0, 34.6, 4.2], [4, 4, 3], 'tail', [-30, 0, 0], tan(-0.14));
s.build(m, { name: 'tail', parent: 'body', from: [0, 34.4, 4.6], sign: 1, len: T.len, rest: T.rest, draw: (i, bone, at, L) => { const w = i < 9 ? 3 : 2; cube(bone, 'tail', [0, at[1], at[2] + L / 2], [w, w, 6], 'tail', [0, 0, 0], tan(i * 0.012 - 0.06)); if (i === T.N - 1) cube(bone, 'tail_end', [0, at[1], at[2] + L + 1], [1, 1, 2], 'tail', [0, 0, 0], tan(0.14)); } });

m.pack([/^skin$/, /^hair$/, /^navy$/, /^stripe$/, /^shoe$/, /^tail$/, /^maw$/, /^light$/, /./]);
require('./neferpitou_body_mueve')(m);
m.save(process.argv[2]);
