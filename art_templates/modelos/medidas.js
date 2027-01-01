// Lo que ocupa un modelo en cada animación, en bloques del juego, para saber si cabe en su sala:
//
//     node medidas.js pilardeath 2        → el último número, cuánto se agranda en el juego
//
// ancho: de punta a punta en su momento más abierto; delante y detrás: hasta dónde llega desde el centro; y cuándo pasa. Lo que está a tamaño cero no cuenta.
'use strict';
const { Model } = require('./taller'), d = require('./donde'), { matrix } = require('./serpiente');
const [, , id, scale = 1] = process.argv, say = console.log;
let m = null;
Model.prototype.save = function () { m = this; };
console.log = () => {};
require('./' + id);
console.log = say;
const n = v => (v * scale / 16).toFixed(1).padStart(5);
say('                tics   alto  ancho  delante detrás');
for (const [name, a] of Object.entries(m.animations)) {
    const best = { up: [-1e9], left: [1e9], right: [-1e9], front: [1e9], back: [-1e9] }, wide = [0], keep = (k, v, t, low) => { if (low ? v < best[k][0] : v > best[k][0]) best[k] = [v, t]; };
    for (let t = 0; t <= a.length + 1e-6; t += 0.1) {
        const frames = new Map(); let x0 = 1e9, x1 = -1e9;
        for (const c of m.cubes) {
            if (!frames.has(c.bone)) frames.set(c.bone, d.frame(m, a.bones, t, c.bone));
            const f = frames.get(c.bone), size = [0, 1, 2].map(k => Math.hypot(f.m[0][k], f.m[1][k], f.m[2][k]));
            if (Math.min(...size) < 0.02) continue;
            const r = matrix(c.rot || [0, 0, 0]), o = c.origin || c.from.map((v, k) => v + c.size[k] / 2);
            for (let q = 0; q < 8; q++) {
                const [x, y, z] = d.out(f, d.go(r, c.from.map((v, k) => v + ((q >> k) & 1) * c.size[k] - o[k])).map((v, k) => v + o[k]));
                x0 = Math.min(x0, x); x1 = Math.max(x1, x); keep('up', y, t); keep('front', z, t, true); keep('back', z, t);
            }
        }
        if (x1 - x0 > wide[0]) { wide[0] = x1 - x0; wide[1] = t; }
    }
    const when = t => `(${t.toFixed(1)} s)`;
    say(`${name.padEnd(14)} ${String(Math.round(a.length * 20)).padStart(5)}  ${n(best.up[0])}  ${n(wide[0])} ${when(wide[1])}  ${n(-best.front[0])} ${when(best.front[1])}  ${n(best.back[0])}`);
}
