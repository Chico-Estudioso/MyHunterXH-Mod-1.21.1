// Pouf, como en la serie: alto y muy delgado, camisa blanca con el cuello de volantes y un lazo negro, pantalón negro de cintura alta, media melena rubia acabada en puntas, dos antenas que le
// salen de la frente y las alas de mariposa. Plegadas parecen una capa negra que le cuelga de los hombros; abiertas son de colores y más anchas que él alto.
'use strict';
const { Model } = require('./taller');
const W = require('./mariposa');
const m = new Model('pouf_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { shirt: 'cloth', frill: 'cloth', pants: 'cloth', sash: 'cloth', cape: 'cloth', shoe: 'husk', feeler: 'light' });
m.paint = {
    skin: ramp('e9dbe0'), hair: ramp('d0c67e', { dark: 0.36, light: 1.2 }), shirt: ramp('dfe4e6', { dark: 0.46, light: 1.12 }), frill: ramp('eef1f4', { dark: 0.52, light: 1.08 }), pants: ramp('2c2a34'), sash: ramp('3a3644'), cape: ramp('221e2c'), shoe: ramp('1e1c24'),
    feeler: ['17120f', '241c18', '332822', '45372e', '5a483c'], dark: ['1a1210', '2a1e1a', '3a2a22', '4c382c', '604838'], white: ['c8ccd4', 'dfe2e8', 'f0f2f6', 'fafbfd', 'ffffff'], maw: ['2a0a14', '4a1424', '6e2236', '94384c', 'b85466'], lip: ['8a5a68', 'a87080', 'c08a98', 'd6a4b0', 'e8c0c8'],
    eye: ['5a3410', '7e4c18', 'a86a24', 'd09040', 'f0bc70'], glow: ['5a3410', 'a86a24', 'd09040', 'f0bc70'], ...W.PAINT,
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
skeleton({
    hip: [3, 35, 0], knee: [3.5, 20, -0.5], ankle: [3.8, 4, 0.8], chest: 41, neck: [0, 49.4, 0], jaw: [0, 52, 0],
    shoulder: [6.6, 47.2, 0], elbow: [8.4, 38, 0.2], wrist: [9.5, 29.4, -0.8], index: [9.9, 25.8, -2.2], fingers: [9.9, 25.8, -0.2], thumb: [9.1, 28.2, -2.4],
});
sides((n, k, at) => { m.bone(n + '_antenna', 'head', at([1.2, 59.4, -3.8])); m.bone(n + '_antenna_tip', n + '_antenna', at([4.2, 64, -6.5])); m.bone(n + '_lock', 'head', at([4, 57, -3])); m.bone(n + '_ribbon', 'chest', at([0.8, 46.6, -4])); });
m.bone('back_hair', 'head', [0, 56, 4]);

// ── Las piernas: largas, con la raya del pantalón marcada ────────────────────
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot';
    limb(T, 'thigh', at([3.1, 36, 0.1]), at([3.5, 19.4, -0.4]), 5, 6, 'pants'); limb(T, 'thigh_in', at([2.6, 34.6, 0.5]), at([3.2, 25, 0.1]), 4, 6, 'pants', tan(-0.05)); limb(T, 'crease', at([3.3, 34, -3]), at([3.5, 20.4, -3.3]), 1, 1, 'pants', tan(0.12));
    cube(T, 'knee', at([3.5, 20, -0.8]), [4, 4, 5], 'pants', [0, 0, 0], tan(0.05));
    limb(S, 'shin', at([3.5, 20.8, -0.3]), at([3.8, 3.6, 0.8]), 4, 5, 'pants', tan(0.02)); limb(S, 'calf', at([3.6, 17.6, 1.6]), at([3.7, 9.6, 1.8]), 4, 3, 'pants', tan(-0.03)); limb(S, 'crease', at([3.5, 19.6, -2.9]), at([3.8, 5, -1.9]), 1, 1, 'pants', tan(0.12));
    limb(S, 'hem', at([3.8, 6, 0.6]), at([3.8, 3, 0.8]), 5, 6, 'pants', tan(-0.04));
    cube(F, 'heel', at([3.8, 2.2, 2]), [4, 4, 5], 'shoe', [0, -k * 5, 0]); cube(F, 'vamp', at([4, 1.8, -3]), [4, 3, 6], 'shoe', [8, -k * 5, 0], tan(0.05)); cube(F, 'point', at([4.4, 1.2, -7]), [3, 2, 4], 'shoe', [2, -k * 5, 0], tan(0.1)); cube(F, 'tip', at([4.7, 0.9, -9.4]), [2, 1, 2], 'shoe', [0, -k * 5, 0], tan(0.16)); cube(F, 'stack', at([3.8, 0.5, 3.2]), [4, 1, 3], 'shoe', [0, -k * 5, 0], tan(-0.24));
});

// ── La cintura alta y la camisa ──────────────────────────────────────────────
cube('body', 'pelvis', [0, 35, 0.2], [9, 4, 6], 'pants', [0, 0, 0], tan(-0.03)); cube('body', 'waist', [0, 38.6, 0.1], [8, 5, 6], 'sash'); cube('body', 'sash_top', [0, 41, 0.1], [9, 1, 7], 'sash', [0, 0, 0], tan(0.12)); cube('body', 'sash_low', [0, 36.6, 0.1], [9, 1, 7], 'sash', [0, 0, 0], tan(-0.1));
sides((n, k, at) => { for (let i = 0; i < 3; i++) spot('body', 'stud', at([1.4, 40 - i * 1.4, -3.15]), [1, 1, 1], 'frill', [0, 0, 0], tan(-0.1)); });
cube('chest', 'ribs', [0, 44.6, 0.1], [11, 7, 7], 'shirt'); cube('chest', 'blouse', [0, 42.2, 0], [10, 3, 8], 'shirt', [0, 0, 0], tan(-0.05)); cube('chest', 'pec', [0, 45.4, -2.8], [9, 5, 2], 'shirt', [5, 0, 0], tan(0.03)); limb('chest', 'placket', [0, 47, -4.1], [0, 41.4, -4.2], 2, 1, 'frill', tan(0.02));
for (let i = 0; i < 3; i++) spot('chest', 'button', [0, 45.6 - i * 1.6, -4.8], [1, 1, 1], 'sash', [0, 0, 0], tan(0.1));
limb('chest', 'neck', [0, 52.4, 0.2], [0, 47.6, 0.4], 4, 4, 'skin', tan(-0.12)); cube('chest', 'nape', [0, 48.6, 1.4], [6, 3, 4], 'shirt', [0, 0, 0], tan(-0.06));
// Lo negro que le cruza los hombros: de ahí nacen las alas
cube('chest', 'yoke_back', [0, 45.6, 4], [11, 5, 1], 'cape', [2, 0, 0]); cube('chest', 'yoke_low', [0, 42.6, 3.9], [7, 3, 1], 'cape', [0, 0, 0], tan(-0.06));
sides((n, k, at) => {
    cube('chest', 'yoke', at([4.2, 48.3, 0.2]), [5, 1, 8], 'cape', [0, 0, -k * 12], tan(0.06)); limb('chest', 'yoke_front', at([4, 48.4, -3.5]), at([5.2, 45, -4]), 3, 1, 'cape', tan(0.04)); cube('chest', 'yoke_corner', at([5.4, 44.6, -4]), [2, 2, 1], 'cape', [0, 0, k * 45], tan(0.1));
    // El cuello: volantes que se abren como pétalos
    [[1.3, 47.4, -3.7, 34, 8, 12, 4], [3, 48.4, -2.9, 26, 40, -10, 4], [3.9, 49.4, -0.4, 8, 82, -14, 4], [2.6, 50, 2, -14, 140, 0, 4]].forEach(([x, y, z, a, b, c, w], i) => cube('chest', 'petal', at([x, y, z]), [w, 4, 1], 'frill', [a, k * -b, k * c], tan(i * 0.02 - 0.02)));
    [[2, 45, -4.9, 30, 10, 14, 3], [4.6, 46.2, -4, 22, 42, -14, 4], [6, 48, -0.8, 10, 84, -26, 4]].forEach(([x, y, z, a, b, c, w], i) => cube('chest', 'petal_tip', at([x, y, z]), [w, 3, 1], 'frill', [a, k * -b, k * c], tan(0.05 + i * 0.02)));
    // El lazo
    cube(n + '_ribbon', 'bow', at([1.4, 46.8, -4.9]), [2, 2, 1], 'cape', [0, 0, k * 24], tan(0.14)); limb(n + '_ribbon', 'ribbon', at([0.8, 46.4, -5]), at([1.8, 41.6, -5.2]), 1, 1, 'cape', tan(0.12)); limb(n + '_ribbon', 'ribbon_end', at([1.7, 42, -5.2]), at([2.8, 39.8, -5]), 1, 1, 'cape', tan(0.18));
});
cube('chest', 'knot', [0, 46.8, -5.1], [1, 2, 1], 'cape', [0, 0, 0], tan(0.2)); cube('chest', 'petal_mid', [0, 48.8, 3], [5, 3, 1], 'frill', [-16, 0, 0], tan(-0.04));

// ── Los brazos: mangas anchas que se recogen en el puño, con volantes ────────
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'shoulder', at([6.9, 47, 0]), [4, 4, 5], 'shirt', [0, 0, -k * 14], tan(0.05)); limb(A, 'sleeve', at([7.1, 47, 0]), at([8.4, 37.4, 0.2]), 5, 6, 'shirt'); limb(A, 'fold', at([9, 45, 0.4]), at([10, 39.6, 0.6]), 2, 4, 'shirt', tan(0.06));
    limb(B, 'sleeve', at([8.3, 39, 0.2]), at([9.3, 31.6, -0.5]), 5, 6, 'shirt', tan(-0.01)); limb(B, 'puff', at([8.8, 35.8, 0.4]), at([9.3, 31.4, -0.2]), 6, 7, 'shirt', tan(0.03)); limb(B, 'cuff', at([9.3, 32, -0.5]), at([9.6, 29.8, -0.7]), 4, 5, 'cape', tan(0.06));
    [[-2.6, 0, 1], [2, 0, 1], [0, 2.7, 0], [0, -2.5, 0]].forEach(([z, x, side]) => cube(B, 'frill', at([9.6 + x, 28.8, -0.8 + z]), side ? [5, 3, 1] : [1, 3, 5], 'frill', side ? [z > 0 ? -22 : 22, 0, 0] : [0, 0, k * (x > 0 ? 22 : -22)], tan(0.02)));
    hand(n, { palm: 'skin', digits: 'skin', nail: 'lip', long: 7, wide: 4 });
});

// ── La cabeza: larga y fina ──────────────────────────────────────────────────
cube('head', 'skull', [0, 55.6, 0.2], [8, 7, 8], 'skin'); cube('head', 'muzzle', [0, 52.4, -1.8], [6, 2, 4], 'skin'); cube('jaw', 'chin', [0, 51, -2], [3, 2, 4], 'skin', [-4, 0, 0], tan(-0.02)); cube('jaw', 'jawbone', [0, 51.6, 0.4], [6, 2, 5], 'skin', [0, 0, 0], tan(-0.08));
cube('head', 'mouth', [0, 51.8, -1.8], [4, 1, 3], 'maw'); spot('head', 'lips', [0, 52, -3.95], [2, 0.6, 1], 'lip', [0, 0, 0], tan(-0.3)); limb('head', 'nose', [0, 55, -3.9], [0, 53.4, -4.5], 1, 1, 'skin', tan(0.1));
sides((n, k, at) => {
    // Ojos largos y entornados, con mucha pestaña
    spot('head', 'white', at([2.4, 55, -3.8]), [3, 2, 1], 'white', [0, 0, 0], tan(-0.12)); spot('head', 'iris', at([2.1, 55, -4]), [1.4, 2, 1], 'eye', [0, 0, 0], { opt: { glow: true } }); spot('head', 'pupil', at([2.1, 54.9, -4.15]), [0.6, 1, 1], 'dark', [0, 0, 0], tan(-0.3));
    spot('head', 'lid', at([2.4, 56.2, -4.05]), [3.4, 0.7, 1], 'dark', [0, 0, -k * 6]); spot('head', 'lash', at([4.3, 55.4, -3.9]), [0.7, 2, 1], 'dark', [0, 0, k * 24]); spot('head', 'lash_low', at([3.1, 53.8, -3.85]), [1.6, 0.4, 1], 'dark', [0, 0, 0], tan(0.2)); spot('head', 'brow', at([2.5, 57.5, -3.9]), [3, 0.6, 1], 'hair', [0, 0, -k * 12], tan(-0.5));
    // Las antenas: suben, se echan hacia fuera y acaban en maza
    const A = n + '_antenna', B = n + '_antenna_tip', line = (bone, name, a, b, w, sh) => limb(bone, name, at(a), at(b), w, w, 'feeler', { flat: true, opt: { shade: sh } });
    line(A, 'feeler', [1.2, 59, -3.6], [2, 62, -5.4], 0.8, -0.2); line(A, 'feeler', [1.9, 61.7, -5.2], [4.4, 64.2, -6.6], 0.8, -0.1); line(B, 'feeler', [4.2, 64, -6.5], [7.6, 64.6, -7.6], 0.8, 0); line(B, 'feeler', [7.3, 64.6, -7.5], [10.6, 63, -8.2], 0.8, 0.05); line(B, 'club', [10.2, 63.2, -8.1], [12.6, 60.6, -8.4], 1.2, 0.1);
});

// ── El pelo: media melena lisa, con la raya en medio y todas las puntas afiladas ──
cube('head', 'scalp', [0, 59, 0.5], [9, 3, 9], 'hair', [0, 0, 0], tan(-0.02)); cube('head', 'crown', [0, 60.6, 0.7], [7, 2, 7], 'hair', [0, 0, 0], tan(0.05)); cube('head', 'scalp_back', [0, 56, 3.9], [9, 7, 3], 'hair', [0, 0, 0], tan(-0.1));
const lock = (bone, pts, w, shade = 0, d = 2) => pts.slice(1).forEach((b, i) => { const a = pts[i], last = i === pts.length - 2; limb(bone, 'lock', a, b.map((v, j) => v + (v - a[j]) * 0.1), last ? Math.max(1, w - 2) : i ? w - 1 : w, last ? 1 : d, 'hair', { opt: { shade: shade + i * 0.04, share: 6 } }); });
sides((n, k, at) => {
    const L = (bone, list, w, sh, d) => lock(bone, list.map(at), w, sh, d);
    // El flequillo cae a los dos lados de la raya; un mechón fino le cruza hasta la nariz
    L('head', [[0.6, 61, -2.6], [1.7, 59.4, -4.6], [1.2, 57, -5], [0.5, 54.8, -5]], 3, 0.04); L('head', [[2, 60.8, -2.4], [3.8, 59, -4.2], [4.9, 56, -4.4], [4.8, 53, -4.6]], 3, 0);
    L(n + '_lock', [[4, 59.4, -2.6], [5, 56, -3.6], [5.2, 52, -3.6], [4.6, 47.6, -3.8]], 4, 0.02); L(n + '_lock', [[4.4, 59.4, -0.8], [5.6, 55.4, -1.4], [5.9, 51.6, -1.4], [6.6, 48.4, -1.8]], 4, -0.04);
    L('head', [[4.2, 59.6, 1.4], [5.6, 55.6, 1.6], [5.7, 51.8, 1.8], [6.8, 49, 2.2]], 4, -0.02); L('head', [[2.6, 61, 0.4], [4.8, 59.6, 1], [6.2, 56.4, 1], [7.6, 54.4, 1]], 3, 0.06);
    // La nuca
    L('back_hair', [[3.6, 59.4, 3.6], [4.6, 55.6, 5], [4.4, 51.4, 5.2], [5.4, 48.2, 6]], 4, -0.06); L('back_hair', [[1.6, 60.6, 3.4], [2.2, 57, 5.8], [2, 52, 6], [2.4, 48, 6.8]], 4, 0);
});
lock('back_hair', [[0, 60.8, 3], [0, 57, 5.6], [0, 51.4, 5.6], [0, 47.4, 6.2]], 4, -0.05);

// ── Las alas ─────────────────────────────────────────────────────────────────
W.build(m, { at: [1.6, 46, 4.6], parent: 'chest' });

m.pack([/^wings$/, /^skin$/, /^hair$/, /^(shirt|frill)$/, /^(pants|sash|cape)$/, /^shoe$/, /^maw$/, /^light$/, /./]);
require('./pouf_body_mueve')(m);
m.save(process.argv[2]);
