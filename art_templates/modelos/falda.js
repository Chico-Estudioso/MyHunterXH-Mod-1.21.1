// Una falda, un faldón o una bata: paños de tres tramos pegados a una campana. Aquí se colocan; lo que pesan y cómo caen es de tela.js.
//
//     const F = require('./falda')(m, { ring: [[41.6, 4.8], [29, 8.6], [15, 11.8], [3.2, 15]], deep: 0.88, names: ['skirt_front', …] });     ← ring: [altura, radio] de cada corte. deep: lo que se aplasta por delante y por detrás
//     F.bones((b, { f, i, j, y, low }) => F.pane(b, 'pane', f, y, low, 5, 1, 'gown', { far, shade, roll, flat }))                       ← una vez por tramo: f, su rumbo (0, delante); i, qué paño; j, qué tramo; y y low, de dónde a dónde
//     F.chains({ soft: 0, weight: 120, … })                                                                                               ← lo que pide T.hang, paño a paño y cosidos entre sí. half: la mitad de lo ancho
'use strict';
const { euler } = require('./serpiente');
module.exports = (m, { ring: RING, deep: DEEP = 0.88, names, parent = 'body', mat = 'cloth' }) => {
    const turn = i => i * 2 * Math.PI / names.length;
    const radius = y => { const i = Math.max(0, Math.min(2, RING.findIndex((r, j) => j < 3 && y >= RING[j + 1][0]))), [[a, r0], [b, r1]] = [RING[i], RING[i + 1]]; return r0 + (r1 - r0) * (a - y) / (a - b); };
    const on = (f, y, far = 0) => [Math.sin(f) * (radius(y) + far), y, -Math.cos(f) * (radius(y) * DEEP + far)]; // un punto de la campana: su rumbo (0, delante), su altura y lo que sobresale
    const pane = (bone, name, f, ya, yb, w, d, paint, { far = 0, shade = 0, roll = 0, flat = false, opt = {} } = {}) => { // una pieza pegada a la campana, de canto hacia fuera
        const a = on(f, ya, far), b = on(f, yb, far), v = a.map((x, i) => x - b[i]), L = Math.hypot(...v), U = v.map(x => x / L), T = [Math.cos(f), 0, Math.sin(f)], N = [T[1] * U[2] - T[2] * U[1], T[2] * U[0] - T[0] * U[2], T[0] * U[1] - T[1] * U[0]], c = Math.cos(roll), s = Math.sin(roll);
        const X = T.map((x, i) => x * c + U[i] * s), Y = U.map((x, i) => x * c - T[i] * s), h = flat ? L : Math.round(L * 1.05), mid = a.map((x, i) => (x + b[i]) / 2);
        m[flat ? 'flat' : 'box'](bone, `${name}_${bone}_${Math.round(ya * 10)}`, [mid[0] - w / 2, mid[1] - h / 2, mid[2] - d / 2], [w, h, d], flat ? 'light' : mat, { r: euler([0, 1, 2].map(i => [X[i], Y[i], N[i]])), o: mid, sheet: flat ? 'light' : paint, opt: { paint, shade, ...opt } });
    };
    const bones = draw => names.forEach((n, i) => { const f = turn(i); let up = parent; RING.slice(0, 3).forEach(([y, r], j) => { const b = `${n}_${j + 1}`; m.bone(b, up, on(f, y)); up = b; draw(b, { f, i, j, y, low: RING[j + 1][0], name: n }); }); });
    const chains = ({ half = 3.6, ...o } = {}) => names.map((n, i) => [[1, 2, 3].map(j => `${n}_${j}`), on(turn(i), RING[3][0]), { sewn: ['falda', 1.2], side: [Math.cos(turn(i)) * half, 0, Math.sin(turn(i)) * half], key: n, ...o }]);
    return { radius, on, pane, bones, chains, turn };
};
