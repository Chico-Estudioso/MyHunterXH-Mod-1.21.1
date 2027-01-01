// La Vena, primera teniente del Corazón Carmesí: la más rápida. Aparece a tu espalda, y antes salta una chispa. Es una corredora: cuchillas de correr en los pies, una coleta que es un rayo y las venas
// encendidas por encima de la ropa. Lleva una máscara con la línea de su pulso, y debajo una cara de persona cansada que nadie ha visto. Es original: no sale en la serie.
'use strict';
const { Model } = require('./taller');
const m = new Model('carmesi_vena_body', [256, 256]); m.detail = 1; // hecha al doble y dibujada a la mitad: 32 píxeles por bloque
const { cube, spot, limb, lock, mark, SUITS, sides, skeleton, hand, eyes, tan, ramp } = require('./persona')(m, { suit: 'cloth', coat: 'cloth', lining: 'cloth', silk: 'cloth', shoe: 'husk', plate: 'husk', grin: 'husk', blade: 'metal', glass: 'husk', glow: 'light', lip: 'light', freckle: 'light' });
m.paint = {
    skin: ramp('cdb6c4', { dark: 0.42, light: 1.12 }), hair: ramp('2a1c5c', { dark: 0.34, light: 1.3 }), suit: ramp('261f44', { dark: 0.36, light: 1.25 }), coat: ramp('5b34a8', { dark: 0.28 }), lining: ramp('8c1428', { dark: 0.28 }), silk: ramp('c41c30', { dark: 0.3 }), shoe: ramp('3a2a72', { dark: 0.32 }), plate: ramp('7a52cc', { dark: 0.3 }),
    grin: ramp('dcd8e6', { dark: 0.5, light: 1.08 }), blade: ramp('8f98b4', { dark: 0.3 }), glass: ramp('171230', { dark: 0.4, light: 1.5 }), dark: ['0c0a16', '131022', '1b1730', '26203e', '32294e'], white: ['c8c2cc', 'dcd6e0', 'eeeaf0', 'f8f6fa', 'ffffff'], eye: ['2a1c4c', '3e2a6c', '56408c', '7258ac', '9078c8'], lip: ['7c5468', '92667a', 'a87a8c', 'b88c9c', 'c89eac'], freckle: ['8a6478', '98708a', 'a47c94', 'b0889e', 'bc96aa'],
    glow: ['1466c8', '2a92ee', '5cc0ff', 'a4e2ff', 'eafaff'],
};
skeleton({
    hip: [2.8, 36, 0], knee: [3.1, 20.8, -0.6], ankle: [3.2, 8.4, 1.6], chest: 40.6, neck: [0, 50.6, 0], jaw: [0, 53.4, 0],
    shoulder: [6, 47.4, 0], elbow: [7.2, 38.2, 0.2], wrist: [7.8, 29.8, -0.6], index: [8.1, 26.2, -1.8], fingers: [8.1, 26.2, -0.2], thumb: [7.4, 28.4, -2.1],
});
// Una línea de luz que pasa por esos puntos: las venas, la línea del pulso y las chispas
const line = (bone, name, pts, w = 0.6, paint = 'glow') => pts.slice(1).forEach((b, i) => { const a = pts[i]; limb(bone, name, a, b.map((v, j) => v + (v - a[j]) * 0.08), w, w, paint, { flat: true, opt: { glow: paint === 'glow' } }); });

// ── Las piernas y las cuchillas: un muelle que sale del talón, da la vuelta por detrás y pisa por delante ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', go = (b, name, pts, w) => line(b, name, pts.map(at), w);
    limb(T, 'thigh', at([2.9, 37.4, 0]), at([3.1, 20.4, -0.5]), 5, 6, 'suit', tan(0.02)); limb(T, 'quad', at([3, 34, -2.4]), at([3.1, 23.6, -2.8]), 4, 2, 'suit', tan(0.07)); limb(T, 'guard', at([5.4, 35.4, 0.2]), at([5.5, 24.6, -0.2]), 1, 4, 'coat', tan(0.02));
    cube(T, 'knee', at([3.1, 20.8, -0.9]), [4, 4, 5], 'suit'); cube(S, 'kneepad', at([3.1, 20, -2.6]), [4, 4, 1], 'plate', [-6, 0, 0], tan(0.08)); cube(S, 'kneepad_low', at([3.1, 17.4, -2.2]), [3, 2, 1], 'plate', [8, 0, 0], tan(-0.04));
    limb(S, 'shin', at([3.1, 21, -0.4]), at([3.2, 8.6, 1.4]), 4, 4, 'suit', tan(0.02)); limb(S, 'calf', at([3.2, 19.4, 1.6]), at([3.2, 13, 2.4]), 3, 3, 'suit', tan(0.05)); cube(S, 'band', at([3.2, 11.4, 1.2]), [5, 2, 5], 'silk', [0, 0, 0], tan(0.02));
    cube(F, 'collar', at([3.2, 8.8, 1.5]), [5, 3, 5], 'shoe', [0, 0, 0], tan(-0.04)); limb(F, 'instep', at([3.2, 8.4, 0.6]), at([3.6, 4, -4]), 4, 4, 'shoe', tan(0.04)); cube(F, 'toe', at([3.7, 2.9, -5.6]), [4, 3, 4], 'shoe', [8, -k * 4, 0], tan(0.08)); cube(F, 'toecap', at([3.8, 2.6, -7.8]), [3, 2, 1], 'plate', [8, -k * 4, 0], tan(0.06)); cube(F, 'heel', at([3.2, 7.4, 3.8]), [4, 4, 2], 'plate', [10, 0, 0], tan(0)); limb(F, 'lace', at([1.4, 7.6, -1.6]), at([5.6, 7.6, -1.6]), 1, 1, 'silk', { flat: true });
    const C = [[3.2, 8.6, 4.4], [3.2, 7, 8.2], [3.25, 3.6, 8.6], [3.3, 0.9, 5.2], [3.5, 0.6, -1], [3.7, 0.6, -6.6], [3.8, 1.6, -9]]; C.slice(1).forEach((b, i) => { const a = C[i]; limb(F, 'blade', at(a), at(b.map((v, j) => v + (v - a[j]) * 0.07)), 3, 1, 'blade', tan([0.12, 0.04, -0.06, 0, 0.04, 0.1][i])); });
    cube(F, 'sole', at([3.6, 1.6, -4.8]), [3, 2, 3], 'glass'); go(F, 'edge', C.slice(0, 5).map(([x, y, z]) => [x + 1.6, y, z]), 0.5);
    // Las venas: de la cadera al tobillo, con dos ramas
    go(T, 'vein', [[5.9, 35.8, -1.6], [6.1, 31.6, 0.6], [6.1, 28.8, -0.6], [6, 24.4, 0.4], [5.3, 21, -0.6]], 0.6); go(T, 'branch', [[6.1, 31.6, 0.6], [4.8, 29.2, -4], [3.4, 26.4, -4.3]], 0.5); go(S, 'vein', [[5.2, 21.2, -0.6], [5.3, 18, 1], [5.3, 15.4, -0.2], [5.3, 12.2, 1]], 0.6); go(S, 'branch', [[5.3, 18, 1], [4.4, 16.4, 3.6], [3.4, 13.8, 4.2]], 0.5);
});

// ── El tronco: mono ceñido, y encima una chaqueta corta abierta con dos faldones de golondrina ──
cube('body', 'hips', [0, 36.6, 0.1], [9, 4, 6], 'suit'); cube('body', 'waist', [0, 40, 0], [6, 5, 5], 'suit', [0, 0, 0], tan(0.03)); limb('body', 'belt', [-4.6, 38.4, 0], [4.6, 38.4, 0], 2, 7, 'silk', tan(-0.02)); cube('body', 'buckle', [0, 38.4, -3.6], [2, 2, 1], 'plate', [0, 0, 45], tan(0.12));
cube('chest', 'ribs', [0, 43.4, 0], [8, 5, 6], 'suit', [0, 0, 0], tan(-0.02)); cube('chest', 'top', [0, 46.8, -0.2], [10, 4, 7], 'suit', [0, 0, 0], tan(0.04)); cube('chest', 'yoke', [0, 49, 0], [10, 2, 5], 'suit', [0, 0, 0], tan(0.05)); cube('chest', 'neck', [0, 51.2, 0], [3, 5, 3], 'skin', [0, 0, 0], tan(-0.1)); cube('chest', 'throat', [0, 50.4, 0], [5, 2, 5], 'suit', [0, 0, 0], tan(0.02));
line('chest', 'vein', [[0, 50, -2.9], [0.5, 48, -4], [-0.6, 46, -4], [0.3, 43.6, -3.3], [0, 41, -3.2]], 0.6); line('body', 'vein', [[0, 41.2, -2.8], [-0.5, 39.8, -2.8]], 0.6);
cube('chest', 'back', [0, 46, 3.6], [11, 7, 1], 'coat', [0, 0, 0], tan(0)); cube('chest', 'back_top', [0, 49.6, 2.8], [10, 2, 2], 'coat', [0, 0, 0], tan(0.06)); cube('chest', 'back_low', [0, 42.2, 3.5], [8, 2, 1], 'coat', [0, 0, 0], tan(-0.06));
sides((n, k, at) => {
    cube('chest', 'front', at([4.4, 46, -3.8]), [3, 7, 1], 'coat', [0, k * 8, k * 4], tan(0.03)); cube('chest', 'lapel', at([2.9, 47.4, -4.1]), [1, 6, 1], 'lining', [0, 0, k * 10], tan(0.06)); cube('chest', 'flank', at([5.3, 45.4, 0]), [1, 7, 7], 'coat', [0, 0, -k * 3], tan(-0.06)); limb('chest', 'vein', at([0.4, 47.2, -4.1]), at([2.6, 48.8, -4.3]), 0.5, 0.5, 'glow', { flat: true, opt: { glow: true } }); cube('chest', 'shoulder', at([4.6, 50, 0]), [4, 1, 6], 'coat', [0, 0, -k * 14], tan(0.08));
    cube('chest', 'collar_side', at([3.9, 51.8, 0.4]), [1, 5, 6], 'coat', [0, k * 6, -k * 14], tan(0.05)); cube('chest', 'collar_in', at([3.2, 51.8, 0.4]), [1, 4, 5], 'lining', [0, k * 6, -k * 14], tan(0)); cube('chest', 'collar_tip', at([4.1, 52.4, -3]), [1, 4, 2], 'coat', [0, -k * 24, -k * 12], tan(0.1));
});
cube('chest', 'collar_back', [0, 52, 3.4], [7, 5, 1], 'coat', [-12, 0, 0], tan(0.04)); cube('chest', 'collar_back_in', [0, 51.8, 2.8], [6, 4, 1], 'lining', [-12, 0, 0]);
// La vena grande de la espalda, que se abre hacia los dos lados
line('chest', 'spine', [[0, 50.4, 4.1], [-0.8, 48, 4.4], [0.7, 45.8, 4.4], [-0.3, 43, 4.4], [0, 41.2, 4.2]], 0.8); sides((n, k, at) => line('chest', 'spine_branch', [[0, 47.4, 4.4], [2.2, 48.4, 4.4], [3.2, 47, 4.4], [5, 48.6, 4.2]].map(at), 0.5));

// Los faldones
const TAILS = [], count = (name, n) => Array.from({ length: n }, (_, i) => `${name}_${i + 1}`);
sides((n, k, at) => {
    const names = count(n + '_tail', 3), P = [[2.6, 41.6, 3.9], [3.2, 35.4, 4.8], [3.9, 29, 6], [4.8, 21.6, 7.8]]; let up = 'chest';
    names.forEach((b, i) => { const a = P[i], e = P[i + 1], low = e.map((v, j) => v + (v - a[j]) * 0.06); m.bone(b, up, at(a)); up = b; limb(b, 'tail', at(a), at(low), [5, 4, 2][i], 1, 'coat', tan(0.02 - i * 0.03)); limb(b, 'tail_in', at([a[0], a[1], a[2] - 0.7]), at([low[0], low[1], low[2] - 0.7]), [4.4, 3.4, 1.6][i], 0.5, 'lining', { flat: true }); limb(b, 'tail_edge', at([a[0] + [2.3, 1.8, 0.9][i], a[1], a[2]]), at([e[0] + [1.8, 0.9, 0.2][i], e[1], e[2]]), 0.5, 1.2, 'glow', { flat: true, opt: { glow: true } }); });
    TAILS.push([names, at(P[3]), { soft: 0.55, weight: 130, air: 3.5, wind: 20, lie: 1, over: 0.3, error: 0.8, side: [1.6, 0, 0] }]);
});

// ── Los brazos: la manga subida hasta el codo, y el antebrazo al aire, con las venas encendidas ──
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm', go = (b, name, pts, w) => line(b, name, pts.map(at), w);
    cube(A, 'cap', at([6.9, 47.8, 0]), [5, 4, 6], 'coat', [0, 0, -k * 12], tan(0.07)); limb(A, 'sleeve', at([6.5, 47.4, 0]), at([7.1, 39.4, 0.2]), 4, 5, 'coat', tan(0)); limb(A, 'sleeve_fold', at([7, 42.4, 0.1]), at([7.2, 39.4, 0.2]), 5, 6, 'coat', tan(-0.06)); limb(A, 'cuff', at([7.1, 40, 0.2]), at([7.25, 37.8, 0.2]), 6, 6, 'lining', tan(0.04)); go(A, 'vein', [[8.9, 46.6, -1.4], [9.2, 44, 0.6], [9.7, 41.4, -0.4]], 0.6);
    limb(B, 'forearm', at([7.2, 38.8, 0.1]), at([7.8, 30, -0.5]), 3, 4, 'skin'); limb(B, 'muscle', at([7.5, 37.6, 0.2]), at([7.8, 33, -0.2]), 4, 3, 'skin', tan(0.05)); for (const y of [32, 30.4]) cube(B, 'tape', at([7.7, y, -0.4]), [4, 1, 5], 'silk', [0, 0, k * (y > 31 ? 8 : -6)], tan(0.02));
    go(B, 'vein', [[9.5, 38, -0.4], [9.7, 35.6, 1], [9.6, 33.6, -0.8], [9.6, 31.4, 0.2]], 0.6); go(B, 'branch', [[9.7, 35.6, 1], [8.6, 34.2, -2.2], [7.6, 32.2, -2.8]], 0.5); go(n + '_hand', 'vein', [[9.5, 30, 0], [9.9, 27.8, -1.2], [9.6, 26.4, -0.6]], 0.5);
    hand(n, { palm: 'suit', digits: 'skin', nail: 'dark', long: 6, wide: 4, wristlet: 'suit' });
});
cube('left_arm', 'armband', [-7, 44.6, 0], [6, 3, 6], 'silk', [0, 0, 4], tan(0.06)); cube('left_arm', 'armband_drop', [-10.1, 44.4, 0], [1, 2, 2], 'grin', [45, 0, 0], tan(0.06));

// ── La cara: joven, con ojeras y pecas, los ojos muy abiertos. Solo se ve cuando se le cae la máscara ──
cube('head', 'skull', [0, 57, 0.2], [7, 8, 8], 'skin'); cube('head', 'muzzle', [0, 53.6, -2], [4, 3, 4], 'skin', [0, 0, 0], tan(0.01)); cube('jaw', 'chin', [0, 52.5, -2.6], [2, 2, 3], 'skin', [-4, 0, 0], tan(0.02)); cube('jaw', 'jawbone', [0, 53, 0.1], [5, 2, 6], 'skin', [0, 0, 0], tan(-0.06));
spot('head', 'lips', [0, 53.6, -4], [1.8, 0.5, 0.7], 'lip'); limb('head', 'nose', [0, 56, -3.8], [0, 54.8, -4.3], 1, 1, 'skin', tan(0.08)); eyes({ at: [1.9, 56.5, -3.5], tilt: 2, size: [2.8, 2.6], iris: 'eye', look: -0.2 });
sides((n, k, at) => { spot('head', 'bag', at([1.9, 54.9, -3.7]), [2.2, 0.5, 0.6], 'freckle', [0, 0, -k * 6]); limb('head', 'brow', at([0.9, 58.9, -3.9]), at([3.2, 58.5, -3.7]), 0.6, 0.6, 'hair', { flat: true }); for (const [x, y] of [[1.2, 54.4], [2.3, 54.2], [3, 54.7]]) spot('head', 'freckle', at([x, y, -3.75]), [0.4, 0.4, 0.5], 'freckle', [0, 0, 0], tan(-0.1)); line('head', 'vein', [[3.3, 59.4, -3.9], [3, 58, -4], [3.5, 57.2, -3.9]].map(at), 0.35); });

// ── La máscara: arriba, un cristal oscuro con la línea del pulso; abajo, los dientes que llevan todos los suyos ──
m.bone('mask', 'head', [0, 55.6, -4.6]);
cube('mask', 'glass', [0, 56.9, -5.3], [6, 6, 1], 'glass', [0, 0, 0], tan(0.02)); cube('mask', 'teeth', [0, 52.6, -5.2], [5, 3, 1], 'grin', [0, 0, 0], tan(0.04)); cube('mask', 'chin', [0, 50.9, -4.7], [3, 1, 2], 'grin', [0, 0, 0], tan(-0.06)); cube('mask', 'crest', [0, 60.2, -4.9], [5, 1, 2], 'grin', [0, 0, 0], tan(0.08)); cube('mask', 'crest_tip', [0, 61.2, -5], [1, 2, 1], 'silk', [-10, 0, 0], tan(0.1));
sides((n, k, at) => { cube('mask', 'glass_side', at([3.6, 56.9, -4.5]), [2, 6, 1], 'glass', [0, -k * 38, 0], tan(-0.04)); cube('mask', 'teeth_side', at([3.1, 53, -4.5]), [2, 3, 1], 'grin', [0, -k * 38, k * 12], tan(0)); cube('mask', 'rim', at([3.3, 60, -4.2]), [2, 1, 2], 'grin', [0, -k * 30, k * 8], tan(0.04)); cube('mask', 'strap', at([4.3, 56.6, -2]), [1, 2, 4], 'grin', [0, 0, 0], tan(-0.04)); });
for (const x of [-1.9, -0.95, 0, 0.95, 1.9]) spot('mask', 'gap', [x, 52.7, -5.5], [0.35, 2.4, 0.7], 'dark'); spot('mask', 'bite', [0, 52.7, -5.52], [5, 0.35, 0.7], 'dark'); line('mask', 'flat', [[-2.9, 56.8, -5.9], [2.9, 56.8, -5.9]], 0.5); sides((n, k, at) => line('mask', 'flat', [[2.9, 56.8, -5.85], [4.5, 56.8, -4.6]].map(at), 0.5));
m.bone('pulse', 'mask', [0, 56.8, -5.9]); line('pulse', 'beat', [[-2.4, 56.8, -6], [-1.7, 57.8, -6], [-1.1, 56.8, -6], [-0.5, 56.2, -6], [0.1, 59.4, -6], [0.7, 54.7, -6], [1.2, 56.8, -6], [1.8, 57.6, -6], [2.4, 56.8, -6]], 0.55);

// ── El pelo: todo hacia atrás, como si ya estuviera corriendo, y la coleta en rayo ──
cube('head', 'scalp', [0, 61, 0.8], [8, 2, 8], 'hair', [0, 0, 0], tan(-0.02)); cube('head', 'crown', [0, 62, 1.4], [6, 1, 6], 'hair', [0, 0, 0], tan(0.05)); cube('head', 'nape', [0, 57.2, 4.2], [8, 7, 2], 'hair', [0, 0, 0], tan(-0.04)); cube('head', 'nape_low', [0, 53.4, 4], [6, 2, 2], 'hair', [-10, 0, 0], tan(-0.08));
sides((n, k, at) => { cube('head', 'side', at([4.1, 57.4, 1]), [1, 8, 7], 'hair', [0, 0, 0], tan(0)); lock('head', [[2.6, 60.8, -3.6], [4.4, 62.4, 0.4], [5, 62.6, 4.4], [5.4, 64.6, 8.4]].map(at), 3, 'hair', 0.04); lock('head', [[4.1, 59.4, -2.4], [5, 59.6, 1.6], [5.2, 58, 5.4], [6, 58.6, 9]].map(at), 3, 'hair', 0); lock('head', [[4.2, 60, -3], [5, 56.6, -4.4], [4.6, 52.6, -4.6], [5.4, 49.4, -5.6]].map(at), 2, 'hair', 0.08); });
lock('head', [[0.4, 61, -3.8], [-0.4, 63.4, -0.6], [0.2, 64, 3.6], [-0.6, 66.6, 8]], 4, 'hair', 0.08); cube('head', 'tie', [0, 60.4, 5.8], [4, 4, 2], 'silk', [-20, 0, 0], tan(0.06));
const MANE = count('mane', 6), M = [[0, 60.4, 6], [0.8, 63.2, 11.4], [-0.6, 57.2, 13], [0.8, 58.2, 19.2], [-0.6, 50.4, 20.4], [0.8, 50.8, 26], [0, 41.6, 29]], WIDTH = [4, 4, 4, 3, 3, 2]; let up = 'head';
MANE.forEach((b, i) => { const a = M[i], e = M[i + 1]; m.bone(b, up, a); up = b; const L = Math.hypot(...e.map((v, j) => v - a[j])), out = e.map((v, j) => v + (v - a[j]) / L * [1.4, 1.2, 1.2, 1, 0.8, 0][i]); limb(b, 'bolt', a, out, 3, WIDTH[i], 'hair', tan(i % 2 ? -0.06 : 0.08)); if (i === 5) limb(b, 'bolt_tip', e.map((v, j) => v - (v - a[j]) * 0.1), e.map((v, j) => v + (v - a[j]) / L * 3), 1, 1, 'hair', tan(0.1)); for (const d of [1, -1]) limb(b, 'thread', [a[0] + 1.6 * d, a[1], a[2]], [e[0] + (i === 5 ? 0.6 : 1.6) * d, e[1], e[2]], 0.4, 0.7, 'glow', { flat: true, opt: { glow: true } }); });

// ── Las chispas: no se ven hasta que se carga. Nacen dentro del cuerpo, para que nunca queden sueltas ──
const SPARKS = [], spark = (name, parent, pts) => { m.bone(name, parent, pts[0]); line(name, 'spark', pts, 1); SPARKS.push(name); };
sides((n, k, at) => {
    spark(n + '_chest_spark', 'chest', [[4.6, 48.6, 2], [7.4, 52, 4.4], [6.8, 53.4, 2.4], [10.4, 57.6, 5]].map(at)); spark(n + '_head_spark', 'head', [[3.4, 59, -1], [6.4, 61.4, -2.6], [6, 63, -1], [8.6, 66.4, -3]].map(at)); spark(n + '_arm_spark', n + '_arm', [[7.6, 45, 1], [10.8, 46.2, 3.4], [10.6, 44, 4.8], [14, 45.4, 7.4]].map(at)); spark(n + '_forearm_spark', n + '_forearm', [[8, 35.6, 0], [11, 34.4, -2.4], [10.4, 32.2, -2.2], [13.4, 29.6, -4.6]].map(at));
    spark(n + '_hand_spark', n + '_hand', [[8.2, 28, -1], [10.8, 26, -3], [10, 24.4, -2.2], [12, 20.8, -4]].map(at)); spark(n + '_leg_spark', n + '_leg', [[4.6, 30, 0], [7.6, 29, -3], [7, 26.8, -2.6], [9.8, 24, -5]].map(at)); spark(n + '_shin_spark', n + '_shin', [[4, 16, 1], [7, 15, 3.4], [6.4, 12.8, 3], [9, 10, 5.6]].map(at)); spark(n + '_foot_spark', n + '_foot', [[3.6, 4, 7.6], [6.2, 5, 10], [5.8, 2.8, 11], [8, 1.2, 14.6]].map(at));
});

const CHAINS = [...TAILS, [MANE, M[6], { soft: 0.22, weight: 90, air: 3, wind: 16, fold: 104, lie: 1.6, over: 0.3, error: 1 }]];
m.pack([/^skin$/, /^hair$/, /^suit$/, /^coat$/, /^(lining|silk)$/, /^(shoe|plate|glass)$/, /^(grin|blade)$/, /^light$/, /./]);
require('./carmesi_vena_body_mueve')(m, { chains: CHAINS, sparks: SPARKS });
m.save(process.argv[2]);
