// El Forzado: no tenía Nen, y le abrieron los nodos a golpes. Es un chico con su único traje, el que se puso para una entrevista de trabajo, y todavía lleva el número de candidato. El aura no le cabe: le ha hinchado el brazo
// derecho hasta reventar la manga, y se le va en llamas por las grietas. En la espalda le quedan los grifos de la máquina del Sangrador. Grietas de luz, nunca sangre. Es original: no sale en la serie.
'use strict';
const { Model } = require('./taller');
const m = new Model('forzado_body', [256, 256]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const P = require('./persona')(m, { coat: 'cloth', lining: 'cloth', pants: 'cloth', shirt: 'cloth', tie: 'cloth', wrap: 'cloth', hose: 'cloth', shoe: 'husk', burnt: 'husk', brass: 'gold', paper: 'light', glow: 'light', lip: 'light', bag: 'light' });
const { cube, spot, limb, rings, lock, mark, sides, skeleton, hand, eyes, tan, rnd, ramp } = P;
m.paint = {
    skin: ramp('d8b49c', { dark: 0.42, light: 1.14 }), hair: ramp('5a3c2c', { dark: 0.32, light: 1.3 }), coat: ramp('56607e', { dark: 0.3 }), lining: ramp('343a52', { dark: 0.34 }), pants: ramp('464e6a', { dark: 0.3 }), shirt: ramp('dcd8d2', { dark: 0.5, light: 1.08 }), tie: ramp('d8708a', { dark: 0.36 }), wrap: ramp('e6d8bc', { dark: 0.48, light: 1.08 }),
    hose: ramp('b01c2c', { dark: 0.3 }), shoe: ramp('3c2e2c', { dark: 0.34 }), burnt: ramp('5c4064', { dark: 0.3, light: 1.35 }), brass: ramp('c89a3c', { dark: 0.3 }), paper: ['cfc8b8', 'dcd6c8', 'e8e4d8', 'f2efe6', 'fbfaf4'], dark: ['120c10', '1c1418', '281c22', '34262c', '403036'], white: ['c8c2c0', 'dcd6d2', 'eeeae6', 'f8f6f2', 'ffffff'], eye: ['2c4450', '3c5c6c', '507688', '6890a2', '84aabc'], lip: ['8a5c50', '9c6c5e', 'ae7c6c', 'be8c7c', 'ce9c8c'], bag: ['94706c', 'a27c76', 'b08880', 'bc948a', 'c8a096'], ink: ['1c1a22', '24222c', '2c2a36', '363440', '403e4a'],
    glow: ['d87a18', 'f6a62a', 'ffd050', 'ffeb9e', 'fffbe6'],
};
skeleton({
    hip: [2.8, 34, 0], knee: [3, 19.6, -0.4], ankle: [3.1, 5.4, 0.8], chest: 38.4, neck: [0, 48, 0], jaw: [0, 51, 0],
    shoulder: [6.2, 44.8, 0], elbow: [7.4, 35.4, 0.2], wrist: [8, 26.6, -0.4], index: [8.3, 22.8, -1.7], fingers: [8.3, 22.8, -0.1], thumb: [7.6, 25.2, -2],
});
const GLOW = { flat: true, opt: { glow: true } }, count = (name, n) => Array.from({ length: n }, (_, i) => `${name}_${i + 1}`);
const line = (bone, name, pts, w = 0.6) => pts.slice(1).forEach((b, i) => { const a = pts[i]; limb(bone, name, a, b.map((v, j) => v + (v - a[j]) * 0.08), w, w, 'glow', GLOW); });
// Lo que da luz va en su propio hueso, encima de algo oscuro: al encogerlo un poco se mete dentro, y se apaga
const LIGHTS = [], light = (name, parent, at) => { m.bone('light_' + name, parent, at); LIGHTS.push('light_' + name); return 'light_' + name; };

// ── Las piernas: el pantalón bueno, roto por la derecha. Un zapato; el otro lo ha perdido ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot', bare = k > 0;
    limb(T, 'thigh', at([2.9, 35.4, 0]), at([3.1, 19, -0.3]), 5, 6, 'pants', tan(0.02)); limb(T, 'crease', at([3, 33.6, -2.7]), at([3.1, 20.4, -3]), 1, 1, 'pants', tan(0.14)); cube(T, 'knee', at([3.1, 19.8, -0.6]), [5, 4, 5], 'pants', [0, 0, 0], tan(-0.05));
    if (bare) {
        limb(S, 'torn', at([1.4, 19.8, -2.2]), at([0.9, 15.8, -3.2]), 2, 1, 'pants', tan(0.05)); limb(S, 'torn', at([4.4, 19.8, -2.2]), at([4.9, 16.6, -3.2]), 2, 1, 'pants', tan(-0.04)); limb(S, 'torn', at([3.1, 20, 1.8]), at([3.2, 15.6, 3.4]), 4, 1, 'pants', tan(0));
        limb(S, 'shin', at([3, 19.6, -0.4]), at([3.1, 5.2, 0.7]), 4, 4, 'skin', tan(0)); limb(S, 'calf', at([3.1, 17.8, 1.4]), at([3.1, 11.6, 2]), 3, 3, 'skin', tan(0.05)); rings(S, 'bandage', at([3.1, 11, 0.5]), at([3.1, 6.2, 0.7]), 5, 5, 'wrap', 5);
        cube(F, 'ankle', at([3.1, 4.6, 0.9]), [4, 4, 4], 'skin'); cube(F, 'instep', at([3.2, 2.8, -2]), [4, 3, 6], 'skin', [10, 0, 0], tan(0.03)); cube(F, 'ball', at([3.3, 1.5, -5.2]), [5, 2, 4], 'skin', [2, -k * 4, 0], tan(0.05)); cube(F, 'heel', at([3.1, 2, 2.4]), [4, 4, 3], 'skin', [0, 0, 0], tan(-0.06)); cube(F, 'strap', at([3.2, 2.9, -1.6]), [5, 3, 2], 'wrap', [12, 0, 0], tan(0.02));
        for (const [i, x] of [1.7, 2.8, 3.8, 4.8].entries()) cube(F, 'toe', at([x, 1.1, -7.7 + i * 0.5]), [1, 2, 2], 'skin', [0, 0, 0], tan(i % 2 ? 0 : 0.08));
    } else {
        limb(S, 'shin', at([3, 19.8, -0.4]), at([3.1, 5, 0.7]), 5, 5, 'pants', tan(0)); cube(S, 'hem', at([3.1, 5.8, 0.6]), [6, 2, 6], 'pants', [0, 0, 0], tan(-0.1)); cube(S, 'fold', at([3.1, 8, 0.2]), [6, 1, 6], 'pants', [6, 0, 0], tan(0.06));
        cube(F, 'ankle', at([3.1, 4.6, 0.9]), [4, 4, 4], 'shirt', [0, 0, 0], tan(-0.1)); cube(F, 'shoe', at([3.2, 2.6, -1.4]), [5, 4, 9], 'shoe', [0, -k * 3, 0], tan(0.02)); cube(F, 'toecap', at([3.4, 1.9, -6.2]), [5, 3, 3], 'shoe', [0, -k * 3, 0], tan(0.1)); cube(F, 'sole', at([3.3, 0.6, -2]), [5, 1, 11], 'lining', [0, -k * 3, 0], tan(-0.1)); cube(F, 'heel', at([3.1, 1, 2.6]), [5, 2, 3], 'lining'); cube(F, 'lace', at([3.2, 4.8, -2.6]), [3, 1, 2], 'wrap', [16, 0, 0], tan(0.05));
    }
});

// ── El tronco: camisa abierta por el primer botón, la chaqueta que le queda grande y la corbata floja ──
cube('body', 'hips', [0, 34.6, 0.1], [9, 4, 6], 'pants'); cube('body', 'belly', [0, 37.8, 0], [8, 4, 5], 'shirt', [0, 0, 0], tan(-0.04)); limb('body', 'belt', [-4.6, 36.2, 0], [4.6, 36.2, 0], 1, 7, 'shoe', tan(0)); cube('body', 'buckle', [0, 36.2, -3.6], [2, 2, 1], 'brass'); cube('body', 'shirt_out', [-2, 34.8, -3.2], [3, 3, 1], 'shirt', [0, 0, 6], tan(0.04));
cube('chest', 'ribs', [0, 41, 0], [8, 6, 6], 'shirt', [0, 0, 0], tan(0)); cube('chest', 'top', [0, 44.6, -0.1], [10, 4, 6], 'shirt', [0, 0, 0], tan(0.04)); cube('chest', 'neck', [0, 48.8, 0], [3, 5, 3], 'skin', [0, 0, 0], tan(-0.1)); cube('chest', 'yoke', [0, 46.8, 0.4], [10, 2, 6], 'coat', [0, 0, 0], tan(0.05));
cube('chest', 'back', [0, 42.6, 3.5], [11, 8, 1], 'coat', [0, 0, 0], tan(0)); cube('chest', 'collar_back', [0, 48, 3], [7, 3, 1], 'coat', [-14, 0, 0], tan(0.08)); cube('body', 'back_low', [0, 36.4, 3.6], [11, 5, 1], 'coat', [3, 0, 0], tan(-0.05)); cube('body', 'vent', [0, 33.6, 3.9], [5, 3, 1], 'coat', [4, 0, 0], tan(0.03));
sides((n, k, at) => {
    cube('chest', 'flank', at([5.4, 42, 0]), [1, 8, 7], 'coat', [0, 0, -k * 2], tan(-0.06)); cube('chest', 'front', at([4.2, 42.4, -3.5]), [3, 8, 1], 'coat', [0, k * 6, k * 3], tan(0.03)); limb('chest', 'lapel', at([3.2, 47.2, -3.6]), at([1.9, 40.6, -4.4]), 2, 1, 'lining', tan(0.1)); cube('chest', 'shirt_collar', at([1.9, 47.6, -2.7]), [3, 2, 1], 'shirt', [0, k * 14, -k * 24], tan(0.08)); cube('chest', 'collar_side', at([3.3, 47.8, 0.6]), [1, 3, 5], 'coat', [0, k * 6, -k * 20], tan(0.06));
    cube('body', 'skirt_side', at([5.4, 35.6, 0]), [1, 6, 7], 'coat', [0, 0, k * 5], tan(-0.04)); cube('body', 'skirt_front', at([3.8, 35.4, -3.6]), [4, 7, 1], 'coat', [-2, k * 8, k * 5], tan(0.02)); cube('body', 'pocket', at([4, 35.2, -4.1]), [3, 1, 1], 'lining', [-2, k * 8, k * 5], tan(0.05));
});
// El nodo del pecho: se le transparenta la camisa, y de ahí salen las grietas
cube('chest', 'scorch', [0.6, 42.6, -2.8], [3, 4, 1], 'burnt', [0, 0, 12], tan(-0.1));
const LC = light('chest', 'chest', [0.6, 42.6, -2.4]); spot(LC, 'node', [0.6, 42.8, -3.3], [1.6, 2, 0.8], 'glow', [0, 0, 20], { opt: { glow: true } });
for (const pts of [[[0.8, 43.6, -3.3], [1.9, 44.8, -3.3], [1.6, 46, -3.2]], [[0, 42.6, -3.3], [-1.6, 43.2, -3.3], [-2.4, 42.2, -3.2], [-3.4, 42.8, -3.1]], [[0.4, 41.8, -3.3], [-0.6, 40.2, -3.2], [0.2, 39, -3.2]], [[1.2, 42.4, -3.3], [2.4, 41.4, -3.3], [2.2, 40, -3.2]]]) line(LC, 'crack', pts, 0.5);

// La corbata y el número de candidato, que cuelgan
const CHAINS = [], chain = (id, parent, pts, o, draw) => { const names = count(id, pts.length - 1); let up = parent; names.forEach((b, i) => { m.bone(b, up, pts[i]); up = b; draw(b, pts[i], pts[i + 1], i); }); CHAINS.push([names, pts[pts.length - 1], o]); return names; };
cube('chest', 'knot', [0.3, 46.2, -3.4], [2, 2, 1], 'tie', [0, 0, 14], tan(0.08));
chain('tie', 'chest', [[0.3, 45.6, -3.8], [-0.2, 42.2, -4.7], [-0.5, 38.6, -4.9], [-0.6, 34.6, -5]], { soft: 0.75, weight: 210, air: 3.4, wind: 26, thick: 0.8, fold: 50 }, (b, p, q, i) => { limb(b, 'tie', p, q.map((v, j) => v + (v - p[j]) * 0.08), [2, 3, 3][i], 1, 'tie', tan([0.02, 0.06, 0][i])); if (i < 2) limb(b, 'stripe', p.map((v, j) => v + (q[j] - v) * 0.4 - (j === 2 ? 0.2 : 0)), p.map((v, j) => v + (q[j] - v) * 0.62 - (j === 2 ? 0.2 : 0)), [2, 3][i], 1, 'wrap', tan(0)); else cube(b, 'tie_tip', [-0.6, 34.4, -5], [2, 2, 1], 'tie', [0, 0, 45], tan(0.04)); });
chain('tag', 'chest', [[-3.9, 45.4, -4.1], [-4.1, 39.6, -4.7]], { soft: 0.5, weight: 260, air: 3, wind: 30, thick: 0.9 }, b => { limb(b, 'string', [-3.9, 45.6, -4.2], [-4, 44, -4.5], 0.4, 0.4, 'ink', { flat: true }); cube(b, 'paper', [-4, 41.8, -4.7], [5, 5, 1], 'wrap', [0, 0, 0], tan(0.1)); spot(b, 'sheet', [-4, 41.8, -4.95], [4.4, 4.4, 0.8], 'paper'); mark(b, 'no', [-4, 42.1, -5.1], ['#.#..#.', '#.#..##', '###..#.', '#....#.', '#...###'], 0.5, 'ink'); spot(b, 'bar', [-4, 40.2, -5.1], [3.6, 0.5, 0.9], 'ink'); });

// ── La espalda: los dos grifos de la máquina, con una manguera arrancada, y la grieta que va de uno a otro ──
cube('chest', 'plate', [0, 43, 4.3], [7, 4, 1], 'burnt', [0, 0, 0], tan(-0.04)); const LB = light('back', 'chest', [0, 43, 3.6]); line(LB, 'crack', [[0, 46, 4.3], [-0.7, 44.4, 5], [0.6, 43, 5], [-0.5, 41.4, 5], [0.3, 39.6, 4.2], [-0.4, 38.2, 4.2]], 0.7); line(LB, 'crack', [[-0.7, 44.4, 5], [-2, 45, 5], [-3.2, 44.2, 4.6]], 0.5); line(LB, 'crack', [[0.6, 43, 5], [1.8, 42.4, 5], [3.2, 43.2, 4.6]], 0.5);
sides((n, k, at) => { limb('chest', 'tap', at([2.3, 43, 4.2]), at([2.5, 43.4, 7.6]), 2, 2, 'brass', tan(0.02)); cube('chest', 'flange', at([2.3, 43, 5]), [3, 3, 1], 'brass', [0, 0, 45], tan(-0.06)); cube('chest', 'valve', at([2.5, 45, 6.6]), [1, 2, 1], 'brass', [0, 0, 0], tan(0.08)); cube('chest', 'handle', at([2.5, 46.2, 6.6]), [3, 1, 1], 'hose', [0, k * 26, 0], tan(0.08)); });
chain('hose', 'chest', [[-2.5, 43.4, 7.8], [-3.2, 39, 9.4], [-3.4, 34.4, 9], [-3, 30, 8.4]], { soft: 0.85, weight: 420, air: 3, wind: 20, thick: 1.4, fold: 46 }, (b, p, q, i) => { limb(b, 'hose', p, q.map((v, j) => v + (v - p[j]) * 0.1), 2, 2, 'hose', tan(i * 0.03)); if (i === 2) { limb(b, 'torn', [-3.6, 30, 8], [-4.2, 28, 7.6], 1, 1, 'hose', tan(0.1)); limb(b, 'torn', [-2.4, 30, 8.8], [-1.9, 27.4, 9.2], 1, 1, 'hose', tan(0)); } });

// ── El brazo izquierdo, el suyo: la manga le llega a los nudillos ──
limb('left_arm', 'sleeve', [-6.3, 45, 0], [-7.4, 35, 0.2], 5, 6, 'coat', tan(0)); cube('left_arm', 'cap', [-6.6, 45.4, 0], [5, 4, 7], 'coat', [0, 0, 14], tan(0.07)); cube('left_arm', 'elbow', [-7.4, 35.8, 0.6], [6, 3, 6], 'coat', [0, 0, 4], tan(-0.07));
limb('left_forearm', 'sleeve', [-7.4, 35.8, 0.1], [-8, 27, -0.4], 5, 5, 'coat', tan(0.03)); cube('left_forearm', 'cuff', [-8, 26.8, -0.4], [6, 2, 6], 'coat', [0, 0, 3], tan(0.1)); cube('left_forearm', 'shirt_cuff', [-8.1, 25.6, -0.4], [5, 1, 5], 'shirt', [0, 0, 3], tan(0.06)); for (const z of [-1, 0.6]) spot('left_forearm', 'button', [-10.9, 27, z], [0.6, 0.8, 0.8], 'brass');
hand('left', { nail: 'lip', long: 6, wide: 4 });

// ── El brazo derecho: lo de dentro es luz, y encima la piel quemada, partida en trozos que se separan ──
const SHELLS = [];
const shell = (id, parent, a, b, r, rows, seed) => {
    const mid = a.map((v, i) => (v + b[i]) / 2), name = 'shell_' + id; m.bone(name, parent, mid); SHELLS.push(name);
    limb(parent, 'core', a, b, 2 * r - 2, 2 * r - 2, 'burnt', tan(-0.16)); const L = light(id, parent, mid); limb(L, 'core', a.map((v, i) => v + (b[i] - v) * 0.08), a.map((v, i) => v + (b[i] - v) * 0.84), 2 * r - 1.3, 2 * r - 1.3, 'glow', { flat: true, opt: { glow: true, shade: -0.3 } });
    const f = P.frame(a, b), all = rows.reduce((x, y) => x + y, 0), gap = (f.L - all) / (rows.length + 1), T = b.map((v, i) => (v - a[i]) / f.L); let down = gap;
    rows.forEach((h, j) => {
        const c = a.map((v, i) => v + T[i] * (down + h / 2)); down += h + gap;
        for (let q = 0; q < 4; q++) {
            const W = 2 * r, one = 2 + Math.floor(rnd(seed + j * 7.1 + q * 3.3) * (W - 4)), two = W - 1 - one, out = [[0, -1], [1, 0], [0, 1], [-1, 0]][q];
            for (const [w, mid2] of [[one, -W / 2 + one / 2], [two, W / 2 - two / 2]]) {
                const v = rnd(seed + j * 3.7 + q * 11.9 + w), x = out[0] * (r - 0.5) + (out[0] ? 0 : mid2), z = out[1] * (r - 0.5) + (out[1] ? 0 : mid2);
                cube(name, 'plate', [c[0] + x, c[1] + (v - 0.5) * 0.8, c[2] + z], out[0] ? [2, h, w] : [w, h, 2], 'burnt', [f.r[0] + out[1] * (v - 0.4) * 16, 0, f.r[2] - out[0] * (v - 0.4) * 16], tan((v - 0.5) * 0.22));
            }
        }
    });
};
shell('arm', 'right_arm', [8.2, 46, 0], [9.5, 35.6, 0.2], 4, [3, 2, 3], 1.3); shell('forearm', 'right_forearm', [9.5, 36.6, 0.1], [10.3, 26, -0.4], 5, [3, 3, 2], 8.9);
cube('right_arm', 'yoke', [8, 46.6, 0], [9, 2, 9], 'coat', [0, 0, -10], tan(0.08));
for (const [x, z, dx, dz, w, L, s] of [[6.6, -4.3, 0.2, -1.2, 3, 6, 0.04], [10, -4.2, 0.9, -1.6, 2, 4, -0.04], [11.9, -2, 1.9, -0.4, 3, 5, 0.07], [11.9, 1.8, 2.1, 0.6, 3, 7, 0], [9.2, 4.3, 0.5, 1.5, 3, 5, -0.03], [5.9, 4.2, 0, 1.2, 2, 7, 0.05]]) limb('right_arm', 'rag', [x, 46.9, z], [x + dx, 46.9 - L, z + dz], w, 1, 'coat', tan(s)); // lo que queda de la manga
// La mano, enorme: la misma de siempre, con otras medidas
const SMALL = m.size, BIG = { ...SMALL, wrist: [10.3, 26.4, -0.4], index: [10.7, 20.6, -4.4], fingers: [10.7, 20.6, -1.4], thumb: [8.8, 24, -4.8] }; for (const b of ['index', 'fingers', 'thumb']) m.bones.find(x => x.name === 'right_' + b).pivot = BIG[b];
m.size = BIG; hand('right', { palm: 'burnt', digits: 'burnt', nail: 'dark', long: 9, thick: 3, wide: 10 }); m.size = SMALL;
cube('right_hand', 'joint', [10.3, 26.2, -0.4], [9, 9, 9], 'burnt', [0, 0, 0], tan(0)); cube('right_hand', 'meat', [10.3, 23.8, -0.2], [6, 6, 9], 'burnt', [0, 0, 0], tan(-0.06)); cube('right_hand', 'knuckles', [11.2, 21.4, -0.2], [5, 2, 10], 'burnt', [0, 0, -6], tan(0.12));
const LH = light('hand', 'right_hand', [10.6, 23.4, 0]); line(LH, 'crack', [[13.4, 26, -2.4], [13.6, 24, -1.2], [13.8, 22.6, -2.6], [13.6, 20.8, -2]], 0.6); line(LH, 'crack', [[13.6, 24, -1.2], [13.7, 23, 1], [13.8, 21.2, 1.8]], 0.6); line(LH, 'crack', [[13.4, 26, 2.4], [13.7, 23, 1]], 0.5);

// ── La cabeza: vendada, con un ojo fuera. Debajo de la venda, el otro da luz ──
cube('head', 'skull', [0, 54.6, 0.2], [7, 8, 8], 'skin'); cube('head', 'muzzle', [0, 51.2, -2], [4, 3, 4], 'skin', [0, 0, 0], tan(0.01)); cube('jaw', 'chin', [0, 50.1, -2.6], [3, 2, 3], 'skin', [-4, 0, 0], tan(0.02)); cube('jaw', 'jawbone', [0, 50.6, 0.1], [6, 2, 6], 'skin', [0, 0, 0], tan(-0.06)); spot('head', 'mouth', [0, 51.1, -3.9], [2.2, 0.7, 0.6], 'dark'); spot('jaw', 'lip', [0, 50.6, -3.95], [2, 0.5, 0.6], 'lip');
limb('head', 'nose', [0, 53.6, -3.8], [0, 52.3, -4.4], 1, 1, 'skin', tan(0.08)); eyes({ at: [1.9, 54.2, -3.6], tilt: -8, size: [2.8, 2.6], iris: 'eye', look: -0.2 }); sides((n, k, at) => cube('head', 'ear', at([3.7, 53.8, 0.6]), [1, 3, 2], 'skin', [0, k * 14, 0], tan(-0.04)));
spot('head', 'bag', [-1.9, 52.6, -3.75], [2.4, 0.5, 0.6], 'bag', [0, 0, -4]); limb('head', 'brow', [-0.9, 56.9, -3.9], [-3, 56, -3.8], 0.7, 0.6, 'hair', { flat: true });
cube('head', 'wrap_top', [0, 57.8, 0.2], [8, 2, 9], 'wrap', [0, 0, -5], tan(0.05)); cube('head', 'wrap_crown', [0.4, 59.2, 0.4], [7, 1, 7], 'wrap', [0, 0, -5], tan(0.08)); cube('head', 'wrap_eye', [1.9, 54.6, -3.9], [5, 3, 2], 'wrap', [0, 0, 16], tan(0)); cube('head', 'wrap_eye_low', [2.4, 52.9, -3.5], [4, 1, 2], 'wrap', [0, 0, 24], tan(-0.1)); cube('head', 'wrap_side', [3.5, 55, 0.6], [1, 5, 7], 'wrap', [6, 0, 0], tan(-0.03)); cube('head', 'wrap_back', [0, 55.2, 4.2], [7, 5, 1], 'wrap', [0, 0, 6], tan(-0.05)); cube('head', 'wrap_left', [-3.6, 56.2, 1.4], [1, 2, 6], 'wrap', [-10, 0, 0], tan(0.02)); cube('head', 'wrap_chin', [2.9, 51.6, 0.8], [2, 5, 3], 'wrap', [0, 0, -10], tan(0.04)); cube('head', 'wrap_knot', [1.4, 55.6, 5], [2, 2, 1], 'wrap', [0, 0, 30], tan(0.1));
const LF = light('face', 'head', [1.9, 54.4, -2.6]); spot(LF, 'eye', [1.9, 54.7, -4.7], [1.6, 1.6, 0.8], 'glow', [0, 0, 45], { opt: { glow: true } }); line(LF, 'crack', [[2, 53.8, -4.9], [1.5, 52.4, -4.5], [2, 51, -3.8]], 0.5); line(LF, 'crack', [[2.6, 55.6, -4.9], [2, 57.4, -4.5], [2.9, 58.6, -4.3]], 0.5); line(LF, 'crack', [[2.8, 54.6, -4.8], [4.3, 54.4, -3.2], [4.3, 53, -1.4]], 0.5);
lock('head', [[-1.4, 59, -2.6], [-2.6, 61.4, -3.6], [-4.6, 61.6, -4.4], [-5.6, 59.8, -5.2]], 3, 'hair', 0.04); lock('head', [[0.6, 59.4, -1], [1, 62.4, -1.6], [3, 63.6, -2.4]], 3, 'hair', 0.08); lock('head', [[-0.6, 59.4, 2], [-1.2, 62.2, 3], [-0.4, 63.8, 5.2]], 3, 'hair', 0.02); lock('head', [[-3.4, 57.4, -2.6], [-4.6, 56.4, -3.6], [-4.6, 54, -4.2]], 2, 'hair', 0); lock('head', [[-3.2, 54, 3.4], [-4, 52, 4.4], [-3.6, 50.2, 5.6]], 3, 'hair', -0.04); lock('head', [[2, 53.6, 3.8], [2.6, 50.6, 5]], 4, 'hair', -0.06);

// ── Las vendas sueltas: las levanta el aura, y cuando se apaga, caen ──
const strip = { soft: 1, weight: 165, air: 4, wind: 44, thick: 0.8, fold: 50 };
const ribbon = (id, parent, pts, w) => chain(id, parent, pts, strip, (b, p, q, i) => limb(b, 'strip', p, q.map((v, j) => v + (v - p[j]) * 0.08), w, 1, 'wrap', tan([0.04, -0.04, 0.06, 0][i])));
ribbon('band_head', 'head', [[1.6, 55.4, 5], [2.6, 56, 9.6], [2, 57.6, 14], [3, 60, 17.6]], 2); ribbon('band_arm', 'right_forearm', [[13.4, 29.6, 2.4], [16.4, 29, 6], [17.6, 30.6, 10.4], [17, 33.6, 14]], 2); cube('right_forearm', 'strap', [10.1, 28.6, -0.3], [12, 2, 12], 'wrap', [0, 0, 8], tan(0)); cube('right_forearm', 'strap_low', [9.7, 34, 0], [12, 1, 12], 'wrap', [0, 0, -10], tan(-0.06));

// ── Las llamas: nacen dentro del cuerpo y caen hacia arriba ──
const FLAMES = [];
for (const [id, parent, at, high, w] of [['shoulder', 'right_arm', [9.4, 46, 1], [6, 6, 6], 4], ['elbow', 'right_arm', [10.4, 37, 4], [5, 5, 4], 3], ['forearm', 'right_forearm', [13.6, 33, -1], [5, 5, 5], 3], ['hand', 'right_hand', [11, 24, 1], [5, 5, 4], 4], ['back', 'chest', [0.4, 43.6, 4.4], [6, 6, 5], 3], ['head', 'head', [2.6, 57, -1.6], [4, 4, 4], 2], ['nape', 'chest', [-4, 45.6, 2.4], [3, 4], 2]]) {
    const pts = [at]; for (const h of high) { const p = pts[pts.length - 1]; pts.push([p[0], p[1] + h, p[2]]); }
    FLAMES.push(chain('flame_' + id, parent, pts, { soft: 1, weight: -230, air: 4.4, wind: 150, hit: false, fold: 44, error: 1.6 }, (b, p, q, i) => {
        const end = i === high.length - 1, W = w * [0.85, 0.75, 0.4][i], o = s => ({ flat: true, opt: { glow: true, shade: s } }), L = q[1] - p[1], go = (dx, dz, y0, y1, a, s) => limb(b, 'flame', [p[0] + dx * 0.6, p[1] + y0 * L, p[2] + dz * 0.6], [p[0] + dx, p[1] + y1 * L, p[2] + dz], a, a, 'glow', o(s));
        go(0, 0, 0, 1.12, W, [-0.1, -0.02, -0.24][i]); if (!end) { go(W * 0.62, W * 0.2, 0.1, 0.9, W * 0.6, -0.3); go(-W * 0.6, W * 0.3, 0.3, 1.25, W * 0.5, -0.36); go(W * 0.1, -W * 0.55, 0.2, 1.05, W * 0.55, -0.32); }
    })[0]);
}

m.pack([/^skin$/, /^hair$/, /^(coat|lining)$/, /^pants$/, /^(shirt|wrap)$/, /^(tie|hose)$/, /^(shoe|burnt)$/, /^brass$/, /^light$/, /./]);
require('./forzado_body_mueve')(m, { chains: CHAINS, flames: FLAMES, lights: LIGHTS, shells: SHELLS });
m.save(process.argv[2]);
