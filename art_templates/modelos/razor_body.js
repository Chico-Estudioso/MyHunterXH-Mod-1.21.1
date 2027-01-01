// Razor, como en la serie: enorme y tranquilo. Camiseta blanca muy ajustada, pantalón corto granate con la franja en zigzag, zapatillas de lona verde y amarilla, el pelo morado de punta
// y los ojos cerrados, siempre sonriendo. Los abre cuando va en serio. Lleva un balón de voleibol hecho con su aura, y otro más para el doble saque.
'use strict';
const { Model } = require('./taller');
const m = new Model('razor_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const { cube, spot, limb, sides, skeleton, hand, tan, ramp } = require('./persona')(m, { shirt: 'cloth', shorts: 'cloth', lime: 'husk', teal: 'cloth', ball: 'husk', band: 'husk' });
m.paint = {
    skin: ramp('e2b592', { dark: 0.3 }), hair: ramp('35275a', { light: 1.45 }), shirt: ramp('dcdedf', { dark: 0.36, light: 1.14 }), shorts: ramp('9c2440', { dark: 0.3 }), lime: ramp('b9cc4a', { dark: 0.32 }), teal: ramp('1f8f88', { dark: 0.3 }), panel: ramp('eceeec', { dark: 0.5, light: 1.08 }),
    ball: ramp('f0ece0', { dark: 0.42, light: 1.08 }), band: ramp('e8762e', { dark: 0.36 }), dark: ['140e1c', '20162c', '2e213e', '3e2e52', '523e6a'], white: ['c8ccd4', 'dfe2e8', 'f0f2f6', 'fafbfd', 'ffffff'], maw: ['2a0a10', '4a1420', '6e2230', '94384a', 'b85464'],
    lip: ['7a4a3c', '9a6250', 'b67c68', 'cc9682', 'e0b2a0'], eye: ['3a1c08', '6a3408', 'a8560c', 'e0862a', 'ffb860'], glow: ['a8560c', 'e0862a', 'ffb860', 'ffe0a8'],
};

// ── El esqueleto ─────────────────────────────────────────────────────────────
skeleton({
    hip: [4.9, 36, 0], knee: [5.6, 21, -0.5], ankle: [6, 5, 0.8], chest: 42, neck: [0, 55, 0.2], jaw: [0, 57.6, 0],
    shoulder: [10.6, 52, 0], elbow: [13.6, 41.6, 0.3], wrist: [14.8, 31, -1], index: [15.2, 26.8, -2.8], fingers: [15.2, 26.8, -0.6], thumb: [14, 29.4, -3.2],
});
m.bone('eyes_shut', 'head', [0, 60.2, -4]); m.bone('eyes_open', 'head', [0, 60.2, -4]);
const S = require('./suelto'), BALL = 5.5, balls = [S.of(m, { bone: 'ball', radius: BALL }), S.of(m, { bone: 'ball_2', radius: BALL, side: 'left', shown: false })];

// ── Las piernas, al aire: muslo, rodilla y gemelo ────────────────────────────
sides((n, k, at) => {
    const T = n + '_leg', C = n + '_shin', F = n + '_foot';
    limb(T, 'thigh', at([5, 34, 0]), at([5.6, 20.4, -0.5]), 8, 8, 'skin', tan(-0.04)); limb(T, 'quad', at([6.2, 30, -3.4]), at([6.4, 22.6, -3.6]), 5, 3, 'skin', tan(0.05)); limb(T, 'quad_in', at([3.4, 29, -2.8]), at([4, 23, -3]), 3, 3, 'skin', tan(0.02));
    limb(T, 'shorts', at([5, 38, 0]), at([5.3, 27, 0]), 10, 11, 'shorts'); limb(T, 'cuff', at([5.3, 28, 0]), at([5.4, 26.4, 0]), 11, 12, 'shorts', tan(-0.1)); limb(T, 'zigzag', at([10.2, 38, 0]), at([10.7, 26.6, 0]), 1, 9, 'shorts', { mat: 'zigzag', opt: { band: 'teal', line: 'panel' } });
    cube(T, 'knee', at([5.6, 21, -2.6]), [6, 5, 4], 'skin', [6, 0, 0], tan(0.06)); cube(T, 'kneecap', at([5.6, 20.6, -4.4]), [4, 3, 1], 'skin', [10, 0, 0], tan(0.1));
    limb(C, 'shin', at([5.6, 21.4, -0.4]), at([6, 5, 0.8]), 6, 7, 'skin', tan(-0.02)); limb(C, 'calf', at([6.2, 18.6, 2.2]), at([6.2, 10, 2.6]), 5, 4, 'skin', tan(0.02)); limb(C, 'calf_in', at([4.2, 17, 1.6]), at([4.6, 11, 1.8]), 3, 4, 'skin', tan(-0.04)); limb(C, 'bone', at([5.4, 18, -3.6]), at([5.8, 7, -2.6]), 2, 1, 'skin', tan(0.08));
    // Las zapatillas: suela gorda, lona verde y las tiras amarillas por encima
    const y = [0, -k * 6, 0];
    cube(F, 'sole', at([6.2, 1, -2.6]), [8, 2, 17], 'lime', y, tan(-0.08)); cube(F, 'heel', at([6, 3.4, 2.8]), [8, 4, 7], 'lime', y); cube(F, 'collar', at([6, 6, 1.4]), [8, 2, 8], 'lime', y, tan(0.08)); cube(F, 'tongue', at([6.1, 6.2, -2.2]), [5, 3, 2], 'teal', [-24, -k * 6, 0], tan(0.08));
    cube(F, 'vamp', at([6.4, 3.4, -4]), [7, 3, 8], 'teal', [7, -k * 6, 0]); cube(F, 'toe', at([6.8, 2.4, -9]), [7, 2, 4], 'lime', [4, -k * 6, 0], tan(0.04)); cube(F, 'toe_mark', at([6.9, 3.4, -9]), [4, 1, 2], 'teal', y, tan(-0.06));
    for (const z of [-2.8, -5.8]) cube(F, 'strap', at([6.3 - z * 0.02, 4.4 + (z + 2.8) * 0.18, z]), [8, 3, 1], 'lime', [7, -k * 6, k * 6], tan(0.1));
    cube(F, 'swoosh', at([9.9, 3.8, 1.4]), [1, 2, 5], 'teal', [24, -k * 6, 0]); cube(F, 'swoosh_in', at([2.2, 3.8, 1.4]), [1, 2, 5], 'teal', [24, -k * 6, 0]);
});

// ── El tronco: cintura estrecha, espalda enorme y la camiseta marcando ───────
cube('body', 'pelvis', [0, 37.4, 0], [16, 5, 10], 'shorts', [0, 0, 0], tan(-0.03)); cube('body', 'belly', [0, 41, 0], [13, 5, 9], 'shirt', [0, 0, 0], tan(-0.03)); cube('body', 'hem', [0, 39, 0], [15, 2, 11], 'shirt', [0, 0, 0], tan(-0.08)); limb('body', 'crease', [-3.6, 41.6, -4.6], [2.4, 40.6, -4.8], 1, 1, 'shirt', tan(-0.16));
cube('chest', 'waist', [0, 44, 0.1], [15, 5, 10], 'shirt', [0, 0, 0], tan(-0.1)); cube('chest', 'ribs', [0, 49, 0.3], [19, 8, 11], 'shirt', [0, 0, 0], tan(-0.1)); cube('chest', 'back', [0, 49.4, 5], [15, 7, 3], 'shirt', [-4, 0, 0], tan(-0.05));
sides((n, k, at) => {
    cube('chest', 'pec', at([4.7, 49.6, -5.2]), [8, 6, 3], 'shirt', [9, k * 7, k * 5], tan(0.07)); cube('chest', 'pec_under', at([4.6, 46.6, -5.2]), [7, 1, 2], 'shirt', [0, k * 6, k * 8], tan(-0.2)); cube('chest', 'lat', at([8.4, 45.8, 0.8]), [4, 7, 9], 'shirt', [0, 0, k * -16], tan(-0.03)); for (const y of [44.4, 41.8]) cube(y > 43 ? 'chest' : 'body', 'abs', at([2.5, y, -4.9]), [4, 2, 1], 'shirt', [0, 0, 0], tan(0.04)); limb('chest', 'fold', at([7, 46, -5]), at([4.6, 43.6, -5]), 1, 1, 'shirt', tan(-0.14));
    limb('chest', 'trap', at([2.4, 55, 1]), at([9, 52.4, 0.6]), 4, 7, 'shirt', tan(0.03)); limb('chest', 'collar', at([3.4, 55, -1.2]), at([1.7, 52.6, -5]), 2, 1, 'panel', tan(0.06)); limb('chest', 'collar_back', at([3, 55, -1.6]), at([2.2, 55, 3.6]), 1, 2, 'panel', tan(0));
});
limb('chest', 'neck', [0, 58, 0.6], [0, 52, 0.6], 7, 7, 'skin', tan(-0.1)); cube('chest', 'throat', [0, 53.4, -2.9], [4, 3, 3], 'skin', [30, 0, 0], tan(-0.06)); cube('chest', 'collar_mid', [0, 52, -5.9], [4, 1, 1], 'panel', [0, 0, 0], tan(0.06)); cube('chest', 'collar_nape', [0, 54.8, 3.8], [6, 2, 1], 'panel', [-14, 0, 0], tan(0));

// ── Los brazos: el hombro llena la manga, y el antebrazo es casi igual de gordo ──
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'deltoid', at([11.6, 51, 0]), [7, 7, 9], 'shirt', [0, 0, -k * 18], tan(0.05)); limb(A, 'sleeve', at([11.4, 52, 0]), at([13.2, 44, 0.2]), 9, 10, 'shirt', tan(0.02)); limb(A, 'sleeve_hem', at([13, 45, 0.2]), at([13.3, 43.4, 0.2]), 10, 11, 'shirt', tan(-0.1));
    limb(A, 'arm', at([12.2, 47, 0]), at([13.7, 40.4, 0.3]), 7, 8, 'skin', tan(-0.04)); limb(A, 'biceps', at([13, 45.6, -3]), at([13.6, 41.4, -3]), 5, 3, 'skin', tan(0.06)); limb(A, 'triceps', at([13.4, 45.4, 3.4]), at([14, 41.4, 3]), 5, 3, 'skin', tan(-0.02));
    cube(B, 'elbow', at([13.8, 41.2, 1]), [6, 5, 6], 'skin', [0, 0, 0], tan(-0.03)); limb(B, 'forearm', at([13.6, 42, 0.2]), at([14.4, 34.6, -0.5]), 7, 7, 'skin'); limb(B, 'brawn', at([15.2, 41, -1.4]), at([15.4, 35.4, -1.6]), 4, 5, 'skin', tan(0.05)); limb(B, 'forearm_low', at([14.3, 35.6, -0.4]), at([14.8, 30.6, -1]), 6, 6, 'skin', tan(-0.03));
    hand(n, { long: 7, wide: 6, thick: 2 });
});

// ── La cabeza: mandíbula cuadrada, ojos cerrados y media sonrisa ─────────────
cube('head', 'skull', [0, 61, 0.2], [8, 7, 8], 'skin'); cube('head', 'muzzle', [0, 58, -1.8], [7, 2, 4], 'skin'); cube('jaw', 'chin', [0, 56.4, -2.2], [5, 2, 4], 'skin', [-3, 0, 0]); cube('jaw', 'jawbone', [0, 57.2, 0.4], [8, 2, 6], 'skin', [0, 0, 0], tan(-0.05));
limb('head', 'nose', [0, 60.8, -3.9], [0, 58.7, -4.6], 2, 1, 'skin', tan(0.1)); cube('head', 'mouth', [0, 57.4, -1.9], [5, 1, 3], 'maw'); spot('head', 'smile', [0, 57.6, -3.95], [3, 0.5, 1], 'lip', [0, 0, 0], tan(-0.5));
sides((n, k, at) => {
    spot('head', 'grin', at([2, 57.95, -3.9]), [1.4, 0.5, 1], 'lip', [0, 0, k * 32], tan(-0.5)); spot('head', 'brow', at([2.3, 62.5, -3.95]), [3.4, 0.8, 1], 'dark', [0, 0, -k * 8]); cube('head', 'cheek', at([3, 59, -3]), [2, 2, 2], 'skin', [0, 0, 0], tan(0.05)); cube('head', 'ear', at([4.4, 60.2, 0.6]), [1, 3, 2], 'skin', [0, k * 14, 0], tan(-0.05));
    // Cerrados: dos arcos. Abiertos: estrechos y duros
    spot('eyes_shut', 'arc', at([2.2, 60.7, -3.95]), [2, 0.6, 1], 'dark'); spot('eyes_shut', 'arc_in', at([1, 60.4, -3.93]), [0.9, 0.6, 1], 'dark', [0, 0, k * 34]); spot('eyes_shut', 'arc_out', at([3.4, 60.4, -3.9]), [0.9, 0.6, 1], 'dark', [0, 0, -k * 34]);
    spot('eyes_open', 'white', at([2.3, 60.4, -3.8]), [3, 1.4, 1], 'white', [0, 0, k * 8], tan(-0.1)); spot('eyes_open', 'iris', at([2, 60.4, -4]), [1, 1.2, 1], 'eye', [0, 0, 0], { opt: { glow: true } }); spot('eyes_open', 'lid', at([2.3, 61.3, -4.05]), [3.6, 0.8, 1], 'dark', [0, 0, k * 10]); spot('eyes_open', 'frown', at([1.1, 62.2, -4]), [1.8, 0.8, 1], 'dark', [0, 0, k * 34]);
});

// ── El pelo: corto, de punta y todo hacia arriba ─────────────────────────────
cube('head', 'scalp', [0, 64.4, 0.6], [9, 2, 9], 'hair', [0, 0, 0], tan(-0.04)); cube('head', 'scalp_back', [0, 61.4, 4.2], [8, 5, 2], 'hair', [0, 0, 0], tan(-0.1)); cube('head', 'nape', [0, 58.6, 4], [6, 2, 1], 'hair', [0, 0, 0], tan(-0.14)); cube('head', 'hairline', [0, 64, -3.8], [8, 1, 1], 'hair', [0, 0, 0], tan(0.02));
sides((n, k, at) => { cube('head', 'temple', at([4.1, 62.4, 1]), [1, 4, 6], 'hair', [0, 0, 0], tan(-0.06)); cube('head', 'sideburn', at([4.1, 60.4, -1.6]), [1, 3, 1], 'hair', [0, 0, 0], tan(-0.1)); });
// Cada mechón, en tres tramos cada vez más finos. Los de delante, los más altos
const spike = (a, b, w, sh) => [0, 0.4, 0.72].forEach((t, i) => { const p = k => a.map((v, j) => v + (b[j] - v) * k), wide = Math.max(1, w - i); limb('head', 'spike', p(t), p([0.5, 0.8, 1][i]), wide, wide, 'hair', { opt: { shade: sh + i * 0.05, share: 6 } }); });
const TUFT = [[0, -3, 0.5, 71, -4.6, 0.05], [2.3, -2.9, 2.9, 69.6, -4.4, 0], [-2.3, -2.9, -2.6, 70.2, -4.2, 0.03], [1.3, -0.6, 1.9, 72, -1.4, 0.05], [-1.5, -0.4, -1.4, 71.4, -1, 0.02], [3.5, -0.8, 5, 69, -1.6, -0.02], [-3.5, -0.6, -4.8, 69.4, -1.2, -0.02],
    [0, 1.8, 0.2, 71, 2.4, 0.03], [2.7, 1.6, 3.9, 69.8, 2, 0], [-2.7, 1.8, -3.8, 69.4, 2.4, 0], [1.5, 3.8, 1.9, 69, 6, -0.03], [-1.5, 3.8, -1.7, 69.2, 6.2, -0.04], [3.3, 3.4, 4.7, 67.6, 5.2, -0.05], [-3.3, 3.4, -4.7, 67.8, 5, -0.05]];
TUFT.forEach(([a, c, x, y, z, sh]) => spike([a, 64.2, c], [x, y, z], 3, sh));

// ── Los balones: seis caras, y en cada una una banda que va para un lado ─────
balls.forEach(({ home: [x, y, z] }, i) => {
    const b = i ? 'ball_2' : 'ball', p = (a, c, d) => [x + a, y + c, z + d], O = { sheet: 'ball' };
    m.bone(b, 'root', [x, y, z]); cube(b, 'core', p(0, 0, 0), [9, 9, 9], 'ball', [0, 0, 0], { ...O, opt: { shade: -0.08 } });
    for (const s of [1, -1]) {
        cube(b, 'side', p(5 * s, 0, 0), [1, 7, 7], 'ball', [0, 0, 0], O); cube(b, 'band', p(5.2 * s, 0, 0), [1, 7, 3], 'band', [0, 0, 0], O);
        cube(b, 'lid', p(0, 5 * s, 0), [7, 1, 7], 'ball', [0, 0, 0], O); cube(b, 'band', p(0, 5.2 * s, 0), [3, 1, 7], 'band', [0, 0, 0], O);
        cube(b, 'face', p(0, 0, 5 * s), [7, 7, 1], 'ball', [0, 0, 0], O); cube(b, 'band', p(0, 0, 5.2 * s), [7, 3, 1], 'band', [0, 0, 0], O);
    }
});

m.pack([/^skin$/, /^hair$/, /^(shirt|panel)$/, /^shorts$/, /^(lime|teal)$/, /^ball$/, /^maw$/, /^light$/, /./]);
require('./razor_body_mueve')(m, balls);
m.save(process.argv[2]);
