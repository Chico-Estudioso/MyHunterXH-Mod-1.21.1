// El ojo suelto, dos veces: encogido, mientras vuela (eye_bud, una pieza de Hatsu), y de pie (loose_eye, la criatura). Aquí, lo que es igual en los dos: cada parte, [centro, tamaño, giro]. Mira a -z, al doble de detalle, con el cero en el centro del ojo.
'use strict';
const D = Math.PI / 180, R = v => Math.round(v * 1000) / 1000;
const BALL = [[[0, 0, 0], [7, 7, 7]], [[0, 0, 0], [9, 5, 5]], [[0, 0, 0], [5, 9, 5]], [[0, 0, 0], [5, 5, 9]]];
// Un párpado: tres tiras que siguen la curva del ojo, de la línea de en medio hacia arriba (side 1) o hacia abajo (-1)
const lid = (side, many = 3) => Array.from({ length: many }, (_, k) => { const a = (14 + 32 * k) * D; return [[0, R(side * 5.5 * Math.sin(a)), R(-5.5 * Math.cos(a))], [9 - (k === 2 ? 2 : 0), 4, 1], [R(side * a / D), 0, 0]]; });
// Una pestaña de a hasta b: el centro, el largo y el giro que lleva su eje z
const hair = (a, b) => { const d = b.map((v, i) => v - a[i]), l = Math.hypot(...d); return { mid: a.map((v, i) => R((v + b[i]) / 2)), l: Math.max(1, Math.round(l + 0.6)), r: [R(-Math.asin(d[1] / l) / D), R(Math.atan2(d[0], d[2]) / D), 0] }; };
module.exports = { BALL, lid, hair };
