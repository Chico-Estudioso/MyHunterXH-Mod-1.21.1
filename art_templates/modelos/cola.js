// Una cola larga que va por rumbos (Meruem, Neferpitou). Cada postura es una lista de rumbos [subida, lado], como en serpiente.js: subida +, hacia arriba; lado 0, atrás; 90, a su derecha.
//     const C = require('./cola')({ parts: 12, len: 5.2, end: 9 });     module.exports = { ...C, rest: C.spread([[-28, 0], [30, 62], [100, 48]]), … };
'use strict';
const s = require('./serpiente');
module.exports = ({ parts: N, len: L, end = L, name = 'tail' }) => ({
    N, len: i => i === N - 1 ? end : L, names: s.names(name, N),
    // De unos pocos rumbos a los de todos los tramos: los de en medio salen solos
    spread: list => Array.from({ length: N }, (_, i) => { const u = i / (N - 1) * (list.length - 1), n = Math.min(list.length - 2, Math.floor(u)), k = u - n; return list[n].map((v, j) => v + (list[n + 1][j] - v) * k); }),
    other: p => p.map(([rise, side]) => [rise, -side]), // la misma, por el otro lado
    // La cola que no para: cada tramo sigue al de delante. base, de qué postura sale; up y side, cuánto
    sway: (length, base, { up = 4, side = 8, turns = 1, lag = 0.06, grow = 0.08 } = {}) => t => base.map(([a, b], i) => { const u = 2 * Math.PI * (turns * t / length - i * lag), g = 1 + i * grow; return [a + Math.sin(u) * up * g, b + Math.sin(u + 1.1) * side * g]; }),
});
