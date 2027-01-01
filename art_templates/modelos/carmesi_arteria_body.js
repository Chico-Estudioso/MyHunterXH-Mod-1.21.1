// La Arteria Carmesí, segunda al mando: frena y debilita. Todo en ella es un torniquete: las cintas rojas que le suben por la falda, las que lleva atadas en los brazos y las dos largas que te
// echa encima y aprieta. En negro, un reloj de arena con un sombrero enorme ladeado. Viste para una subasta. Es original: no sale en la serie.
'use strict';
const { Model } = require('./taller'), { euler } = require('./serpiente');
const m = new Model('carmesi_arteria_body', [256, 256]); m.detail = 1; // hecha al doble y dibujada a la mitad: 32 píxeles por bloque
const { cube, spot, limb, lock, mark, SUITS, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { gown: 'cloth', deep: 'cloth', fold: 'cloth', silk: 'cloth', glove: 'cloth', lace: 'cloth', felt: 'cloth', shoe: 'husk', glow: 'light', lip: 'light' });
m.paint = {
    skin: ramp('e3c8bd', { dark: 0.42, light: 1.1 }), hair: ramp('3a1236', { dark: 0.34, light: 1.2 }), gown: ramp('6a2f92', { dark: 0.26 }), deep: ramp('43205f', { dark: 0.3 }), fold: ramp('8c1428', { dark: 0.28 }), silk: ramp('c41c30', { dark: 0.3 }), glove: ramp('2a1f30', { dark: 0.34 }),
    lace: ramp('1e1624', { dark: 0.4 }), felt: ramp('3a1c52', { dark: 0.3 }), shoe: ramp('7e1224', { dark: 0.34 }), dark: ['120c14', '1a121e', '241a2a', '302438', '3e3048'], white: ['c8c2cc', 'dcd6e0', 'eeeaf0', 'f8f6fa', 'ffffff'], lip: ['7a0c1c', '9a1226', 'bc1a30', 'd83044', 'ee6470'],
    gold: ['7c5410', 'a8781a', 'd09e2a', 'eec450', 'ffe792'], glow: ['5a14a0', '7a24cc', '9b30ff', 'b868ff', 'dcb0ff'],
};
skeleton({
    hip: [2.9, 38, 0], knee: [3.1, 22, -0.4], ankle: [3.3, 6.6, 1.2], chest: 43, neck: [0, 52.6, 0], jaw: [0, 55.4, 0],
    shoulder: [6.4, 49.2, 0], elbow: [7.8, 39.6, 0.2], wrist: [8.5, 31, -0.6], index: [8.8, 27.4, -1.8], fingers: [8.8, 27.4, -0.2], thumb: [8.1, 29.6, -2.1],
});

// ── Las piernas: medias negras con la costura roja y zapato de tacón. Solo se ven al andar y al caer ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', y = [0, -k * 5, 0];
    limb(T, 'thigh', at([2.9, 39, 0]), at([3.1, 21.4, -0.3]), 5, 6, 'lace'); cube(T, 'knee', at([3.1, 22, -0.5]), [4, 4, 5], 'lace', [0, 0, 0], tan(0.06)); limb(S, 'shin', at([3.1, 22.6, -0.3]), at([3.3, 7, 1]), 4, 5, 'lace', tan(0.02)); limb(S, 'calf', at([3.2, 20, 1.3]), at([3.3, 13, 1.5]), 3, 4, 'lace', tan(0.06));
    limb(S, 'seam', at([3.2, 21, 3.5]), at([3.3, 7.4, 3.6]), 0.5, 0.5, 'silk', { flat: true });
    limb(F, 'instep', at([3.3, 6.8, 1]), at([3.7, 2.4, -4.4]), 4, 3, 'shoe', tan(0.04)); cube(F, 'toe', at([3.8, 1.2, -5.6]), [3, 2, 5], 'shoe', y, tan(0.1)); cube(F, 'tip', at([4, 0.9, -8.4]), [2, 1, 2], 'shoe', y, tan(0.16)); limb(F, 'heel', at([3.2, 5.4, 3.2]), at([3.1, 0.2, 3.4]), 1, 1, 'shoe', tan(-0.1)); cube(F, 'counter', at([3.3, 5.4, 2.4]), [4, 3, 3], 'shoe', y, tan(-0.02)); limb(F, 'strap', at([1.2, 7.2, 0.2]), at([5.4, 7.2, 0.2]), 1, 1, 'gold', { flat: true });
});

// ── La falda: ocho paños de tres tramos, con el forro rojo asomando entre uno y otro. La mueve tela.js ──
const RING = [[41.6, 4.8], [29, 8.6], [15, 11.8], [3.2, 15]], DEEP = 0.88, PANES = ['skirt_front', 'right_skirt_front', 'right_skirt_side', 'right_skirt_back', 'skirt_back', 'left_skirt_back', 'left_skirt_side', 'left_skirt_front'];
const radius = y => { const i = Math.max(0, Math.min(2, RING.findIndex((r, j) => j < 3 && y >= RING[j + 1][0]))), [[a, r0], [b, r1]] = [RING[i], RING[i + 1]]; return r0 + (r1 - r0) * (a - y) / (a - b); };
const on = (f, y, far = 0) => [Math.sin(f) * (radius(y) + far), y, -Math.cos(f) * (radius(y) * DEEP + far)]; // un punto de la campana: su rumbo (0, delante), su altura y lo que sobresale
const pane = (bone, name, f, ya, yb, w, d, paint, { far = 0, shade = 0, roll = 0, flat = false } = {}) => { // una pieza pegada a la campana, de canto hacia fuera
    const a = on(f, ya, far), b = on(f, yb, far), v = a.map((x, i) => x - b[i]), L = Math.hypot(...v), U = v.map(x => x / L), T = [Math.cos(f), 0, Math.sin(f)], N = [T[1] * U[2] - T[2] * U[1], T[2] * U[0] - T[0] * U[2], T[0] * U[1] - T[1] * U[0]], c = Math.cos(roll), s = Math.sin(roll);
    const X = T.map((x, i) => x * c + U[i] * s), Y = U.map((x, i) => x * c - T[i] * s), h = flat ? L : Math.round(L * 1.05), mid = a.map((x, i) => (x + b[i]) / 2);
    m[flat ? 'flat' : 'box'](bone, `${name}_${bone}_${Math.round(ya * 10)}`, [mid[0] - w / 2, mid[1] - h / 2, mid[2] - d / 2], [w, h, d], flat ? 'light' : 'cloth', { r: euler([0, 1, 2].map(i => [X[i], Y[i], N[i]])), o: mid, sheet: flat ? 'light' : paint, opt: { paint, shade } });
};
PANES.forEach((n, i) => {
    const f = i * Math.PI / 4; let up = 'body';
    RING.slice(0, 3).forEach(([y, r], j) => { const b = `${n}_${j + 1}`; m.bone(b, up, on(f, y)); up = b; const low = RING[j + 1][0], tone = (i % 2 ? -0.05 : 0.02) + j * 0.01;
        pane(b, 'fold', f, y + 0.2, low - (j < 2 ? 0.6 : 0.2), [7, 11, 15][j], 1, 'fold', { far: -1.1, shade: -0.06 }); pane(b, 'pane', f, y, low - (j < 2 ? 0.3 : 0), [5, 8, 11][j], 1, 'gown', { shade: tone }); pane(b, 'crease', f, y - 0.6, low + 0.4, [1, 2, 3][j], 0.5, 'deep', { far: 0.55, shade: tone - 0.02, flat: true });
        if (j === 0) { pane(b, 'peplum', f, 41.8, 33.8, 6, 1, 'deep', { far: 1, shade: 0.05 - (i % 2) * 0.05 }); pane(b, 'peplum_hem', f, 34.4, 33.4, 6.4, 1.3, 'gold', { far: 1.1, flat: true }); }
        if (j === 2) pane(b, 'hem', f, 4.7, 3.2, 11.4, 1.3, 'silk', { far: 0.1, flat: true, shade: -0.1 }); });
});
// La cinta que le sube en espiral, de los pies a la cintura: dos vueltas
for (let q = 0; q < 17; q++) { const i = q % 8, y = 32 - q * 1.75, j = y > 29 ? 1 : y > 15 ? 2 : 3, w = 2 * radius(y) * Math.tan(Math.PI / 8) + 0.9; pane(`${PANES[i]}_${j}`, 'wind', i * Math.PI / 4, y + 1.1, y - 1.1, w, 0.8, 'silk', { far: 0.9, roll: -Math.atan2(1.75, w), flat: true, shade: 0.04 }); }

// ── El cuerpo: corpiño cerrado hasta el cuello, atado con la misma cinta ─────
cube('body', 'hips', [0, 38.6, 0.2], [9, 5, 7], 'deep'); cube('body', 'waist', [0, 42, 0.1], [7, 4, 5], 'deep', [0, 0, 0], tan(0.03));
cube('chest', 'ribs', [0, 45.4, 0], [8, 5, 6], 'gown', [0, 0, 0], tan(-0.02)); cube('chest', 'bodice', [0, 48.6, -0.2], [11, 5, 7], 'gown', [0, 0, 0], tan(0.03)); cube('chest', 'yoke', [0, 51, 0], [11, 2, 6], 'deep', [0, 0, 0], tan(0.06)); cube('chest', 'neck', [0, 53.4, 0], [3, 5, 3], 'skin', [0, 0, 0], tan(-0.1));
cube('chest', 'busk', [0, 46, -3.4], [3, 8, 1], 'deep', [3, 0, 0], tan(0.02)); sides((n, k, at) => { limb('chest', 'bone', at([3.4, 50.4, -3.7]), at([1.9, 42.6, -3]), 1, 1, 'deep', tan(0.1)); limb('chest', 'bone_back', at([3.2, 50.4, 3.2]), at([1.8, 42.6, 2.8]), 1, 1, 'deep', tan(0.06)); });
for (let i = 0; i < 4; i++) { const y = 49 - i * 1.9; for (const d of [1, -1]) limb('chest', 'lacing', [1.5 * d, y, -4.15 + i * 0.1], [-1.5 * d, y - 1.5, -4.05 + i * 0.1], 0.6, 0.5, 'silk', { flat: true, opt: { shade: d * 0.05 } }); }
cube('chest', 'collar', [0, 54, 0.2], [5, 3, 5], 'deep', [0, 0, 0], tan(0.06)); cube('chest', 'choker', [0, 53.4, 0.1], [6, 1, 6], 'silk', [0, 0, 0], tan(0.06)); spot('chest', 'drop', [0, 51.6, -3.9], [1.6, 2.2, 0.8], 'glow', [0, 0, 0], { opt: { glow: true } }); spot('chest', 'drop_top', [0, 52.8, -3.7], [1, 1, 0.9], 'gold');
sides((n, k, at) => { limb('chest', 'collar_wing', at([2.3, 55, -1.8]), at([3.3, 56.4, 1.8]), 1, 2, 'deep', tan(0.12)); limb('body', 'sash', at([0, 41.6, -3.6]), at([4, 41, -3]), 2, 1, 'silk', tan(0.02)); });
cube('body', 'knot', [0, 41.5, -3.9], [2, 2, 1], 'silk', [0, 0, 45], tan(0.12));

// ── Los brazos: mangas abullonadas, torniquete por encima del codo y guante largo ──
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'puff', at([7.8, 48.8, 0]), [7, 6, 7], 'gown', [0, 0, -k * 14], tan(0.05)); cube(A, 'puff_out', at([9.4, 47.2, 0]), [5, 6, 6], 'gown', [0, 0, -k * 22], tan(0)); cube(A, 'puff_top', at([7.4, 51.4, 0]), [5, 2, 5], 'gown', [0, 0, -k * 16], tan(0.1)); for (const z of [-3.4, 3.4]) limb(A, 'pleat', at([7.4, 51.4, z * 0.9]), at([9.6, 45.4, z]), 1, 1, 'deep', tan(-0.02));
    limb(A, 'sleeve', at([7.1, 46.4, 0]), at([7.8, 39.4, 0.2]), 4, 5, 'deep'); cube(A, 'bind', at([7.4, 43.6, 0]), [5, 2, 6], 'silk', [0, 0, -k * 6], tan(0.04)); cube(A, 'bind_knot', at([10.2, 43.6, -0.6]), [2, 2, 2], 'silk', [0, 0, 45], tan(0.1)); limb(A, 'bind_tail', at([10.6, 43.2, -0.8]), at([12.4, 39.8, -1.4]), 1.4, 0.6, 'silk', { flat: true }); limb(A, 'bind_tail', at([10.6, 43.2, -0.2]), at([11.4, 38.9, 1.4]), 1.4, 0.6, 'silk', { flat: true, opt: { shade: -0.08 } });
    cube(B, 'elbow', at([7.8, 39.6, 0.3]), [4, 3, 4], 'glove'); limb(B, 'glove', at([7.8, 40, 0.2]), at([8.4, 31.2, -0.5]), 4, 4, 'glove'); limb(B, 'glove_top', at([7.8, 41.2, 0.2]), at([7.9, 39.8, 0.2]), 5, 5, 'glove', tan(0.1));
    for (let i = 0; i < 4; i++) { const y = 38 - i * 1.9, x = 7.95 + i * 0.13, z = 0.05 - i * 0.14, s = k * (i % 2 ? 1 : 1); limb(B, 'wrap', [(x - 2.2 * s * k) * k, y + 0.5, z - 2.3], [(x + 2.2 * s * k) * k, y - 0.7, z - 2.3], 1, 0.5, 'silk', { flat: true }); limb(B, 'wrap_out', at([x + 2.3, y - 0.7, z - 2.2]), at([x + 2.3, y - 1.2, z + 2.2]), 0.5, 1, 'silk', { flat: true, opt: { shade: -0.06 } }); }
    hand(n, { palm: 'glove', digits: 'glove', long: 7, wide: 4, wristlet: 'silk' });
});

// ── La cabeza: un ojo a la vista y el otro detrás del pelo ───────────────────
const EYE = 58;
cube('head', 'skull', [0, 59, 0.2], [7, 8, 8], 'skin'); cube('head', 'muzzle', [0, 55.6, -2], [4, 3, 4], 'skin', [0, 0, 0], tan(0.01)); cube('jaw', 'chin', [0, 54.5, -2.6], [2, 2, 3], 'skin', [-4, 0, 0], tan(0.02)); cube('jaw', 'jawbone', [0, 55, 0.1], [5, 2, 6], 'skin', [0, 0, 0], tan(-0.06));
spot('head', 'lips', [0, 55.7, -4.1], [1.8, 0.5, 0.8], 'lip', [0, 0, 0], tan(0.05)); spot('jaw', 'lips_low', [0, 55.2, -4.05], [1.3, 0.5, 0.8], 'lip', [0, 0, 0], tan(-0.1)); limb('head', 'nose', [0, 58.4, -3.8], [0, 56.7, -4.5], 1, 1, 'skin', tan(0.08));
sides((n, k, at) => {
    cube('head', 'ear', at([3.9, 58, 0.8]), [1, 3, 2], 'skin', [0, k * 14, 0], tan(-0.05)); spot('head', 'earring', at([4.4, 55.2, 0.6]), [0.8, 1.8, 0.8], 'gold'); spot('head', 'earring_drop', at([4.4, 53.9, 0.6]), [1.1, 1.1, 1.1], 'silk', [0, 0, 45]);
    spot('head', 'shadow', at([1.95, EYE + 0.7, -3.76]), [2.8, 1.5, 1], 'glow', [0, 0, k * 12], tan(-0.5)); spot('head', 'white', at([1.95, EYE, -3.9]), [2.2, 1, 1], 'white', [0, 0, k * 10]); spot('head', 'iris', at([1.75, EYE, -4.02]), [1, 1.1, 1], 'glow', [0, 0, 0], { opt: { glow: true } });
    limb('head', 'lash', at([0.8, EYE + 0.45, -4.35]), at([3.3, EYE + 1, -4.1]), 0.5, 0.5, 'dark', { flat: true }); limb('head', 'lash_tip', at([3.2, EYE + 0.9, -4.1]), at([4, EYE + 1.6, -3.7]), 0.4, 0.4, 'dark', { flat: true }); limb('head', 'brow', at([0.9, EYE + 2, -4]), at([3.4, EYE + 2.6, -3.7]), 0.5, 0.6, 'hair', { flat: true });
});
mark('head', 'tear', [2.5, 56.2, -4.05], SUITS.drop, 0.34, 'lip');
// El pelo: corto, recto y con las puntas hacia delante. Por la izquierda le tapa el ojo
cube('head', 'scalp', [0, 63, 0.6], [8, 2, 8], 'hair', [0, 0, 0], tan(-0.02)); cube('head', 'crown', [0, 64, 0.9], [6, 1, 6], 'hair', [0, 0, 0], tan(0.06)); cube('head', 'nape', [0, 58.8, 4.3], [8, 9, 2], 'hair', [0, 0, 0], tan(-0.04)); cube('head', 'nape_low', [0, 55, 4.2], [7, 3, 2], 'hair', [-8, 0, 0], tan(0.02));
sides((n, k, at) => { cube('head', 'side', at([4.1, 59.6, 1]), [1, 8, 7], 'hair', [0, 0, 0], tan(0)); cube('head', 'temple', at([3.9, 61.4, -2.6]), [1, 5, 3], 'hair', [0, 0, 0], tan(0.03)); cube('head', 'bob', at([4.4, 56.2, 0.4]), [2, 4, 7], 'hair', [0, 0, -k * 5], tan(0.05)); lock('head', [[4.3 * k, 57, -2.4], [4 * k, 54.4, -4], [3 * k, 52.8, -5]], 3, 'hair', 0.06); });
lock('head', [[1.4, 63, -3.9], [-1.6, 60.2, -5], [-3.4, 56.6, -4.9], [-2.8, 54, -4.8]], 4, 'hair', 0.03); lock('head', [[0.4, 63, -3.8], [-2.6, 61, -4.6], [-4, 58, -4.2]], 3, 'hair', 0.1); lock('head', [[1.2, 63.2, -3.8], [3.2, 61.4, -4.3], [4.2, 59.2, -3.4]], 3, 'hair', 0.08);

// ── El sombrero: un plato enorme, ladeado, con su alfiler ────────────────────
m.bone('hat', 'head', [-0.6, 63.4, 0.6], [9, 0, 13]);
[[28, 12, 0], [12, 28, 0.06], [22, 22, 0.12], [26, 17, 0.18], [17, 26, 0.24]].forEach(([w, d, up], i) => cube('hat', 'brim', [-0.6, 63.4 + up, -0.6], [w, 1, d], 'felt', [0, 0, 0], tan(0.03 - i * 0.015)));
[[20, 8, 0], [8, 20, 0.05], [16, 16, 0.1]].forEach(([w, d, up]) => cube('hat', 'brim_under', [-0.6, 62.8 - up, -0.6], [w, 1, d], 'fold', [0, 0, 0], tan(-0.08)));
cube('hat', 'crown', [-0.4, 66, 0.2], [10, 5, 10], 'felt', [0, 0, 0], tan(0.05)); cube('hat', 'crown_top', [-0.4, 69, 0.2], [8, 2, 8], 'felt', [0, 0, 0], tan(0.1)); cube('hat', 'crown_dent', [-0.4, 70, 0.2], [4, 1, 7], 'deep', [0, 0, 0], tan(0.02)); cube('hat', 'band', [-0.4, 65, 0.2], [11, 2, 11], 'silk', [0, 0, 0], tan(0.02));
for (const [x, y, z, r] of [[7, 67, 2.4, 30], [7, 63.8, 3.4, -30]]) cube('hat', 'bow', [x - 1.4, y - 0.4, z], [2, 4, 5], 'silk', [r, 0, 0], tan(0.08)); cube('hat', 'bow_knot', [5.8, 65, 2.8], [2, 3, 3], 'silk', [0, 0, 0], tan(0.14));
limb('hat', 'pin', [-8.6, 68.6, -5.4], [7.4, 66.2, 3.4], 0.5, 0.5, 'gold', { flat: true }); spot('hat', 'pin_head', [-8.9, 68.7, -5.6], [1.8, 1.8, 1.8], 'glow', [0, 20, 45], { opt: { glow: true } });

// ── Las cintas: dos largas, que le salen de las muñecas, y las dos del lazo ──
const ribbon = (names, parent, from, step, w, tone) => { let at0 = from, up = parent; names.forEach((b, i) => { const to = at0.map((v, j) => v + step[j]), last = i === names.length - 1; m.bone(b, up, at0); up = b;
    limb(b, 'ribbon', at0, to.map((v, j) => v + step[j] * 0.1), w, 0.7, 'silk', { flat: true, opt: { shade: tone + (i % 2 ? -0.05 : 0.03) } }); limb(b, 'thread', at0, to, 0.5, 1, 'glow', { flat: true, opt: { glow: true } });
    if (last) for (const d of [1, -1]) limb(b, 'fork', to.map((v, j) => v - step[j] * 0.1), to.map((v, j) => v + step[j] * 0.45 + (j === 0 ? d * w * 0.3 : 0)), w * 0.4, 0.6, 'silk', { flat: true, opt: { shade: tone } });
    at0 = to; }); return at0; };
const count = (name, n) => Array.from({ length: n }, (_, i) => `${name}_${i + 1}`), CHAINS = [];
sides((n, k, at) => {
    const R = count(n + '_ribbon', 10), B = count(n + '_bow', 3); CHAINS.push([R, ribbon(R, n + '_hand', at([10.4, 31, 0]), [2.2 * k, -3, 5], 3, 0), { soft: 1, weight: 300, air: 4, wind: 80, lie: 2.4, over: 2.8, error: 1 }]);
    CHAINS.push([B, ribbon(B, 'hat', [5.6 + (k > 0 ? 0.6 : -0.6), 64, 4 + (k > 0 ? 0 : 1)], [0.6 * k, -4.4, 1.6], 2, 0.04), { soft: 1, weight: 200, air: 3.5, wind: 40, lie: 1.4, over: 2, fold: 44, error: 1 }]);
});
PANES.forEach((n, i) => CHAINS.push([count(n, 3), on(i * Math.PI / 4, 3.2), { soft: 0, back: 7, weight: 120, air: 4, wind: 14, level: 0.85, thick: 0.8, lie: 2.9, fold: 80, sewn: ['falda', 1.2], side: [Math.cos(i * Math.PI / 4) * 3.6, 0, Math.sin(i * Math.PI / 4) * 3.6], error: 0.7, key: n }]));

m.pack([/^skin$/, /^hair$/, /^gown$/, /^(deep|felt)$/, /^(fold|shoe)$/, /^(glove|lace)$/, /^silk$/, /^light$/, /./]);
require('./carmesi_arteria_body_mueve')(m, { chains: CHAINS });
m.save(process.argv[2]);
