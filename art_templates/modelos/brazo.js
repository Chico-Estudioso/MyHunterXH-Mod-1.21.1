// Qué giros llevan una mano a un sitio: al corazón, a la sien, a la cadera. Así no se busca a ojo.
//
//     node brazo.js pouf_body right 1.5,43.5,-6 [codo] [dedos] [desde=40,10,20,90]      punto de la muñeca; si se quiere, por dónde va el codo y hacia dónde caen los dedos, en píxeles y con el cuerpo recto
//
// desde: la postura de la que viene (arm y codo), para que la nueva sea la de al lado y el brazo no dé un rodeo. Con - se salta el codo o los dedos.
// Da lo que hay que poner en la postura: right_arm y right_forearm. Si el cuerpo se dobla, la mano va con él.
'use strict';
const path = require('path'), { bones } = require('./leer');
const D = Math.PI / 180;
const turn = ([x, y, z], v) => { // primero x, luego y y luego z, como en Blockbench
    let [a, b, c] = v; const r = (p, q, t) => [p * Math.cos(t) - q * Math.sin(t), p * Math.sin(t) + q * Math.cos(t)];
    [b, c] = r(b, c, x * D); [c, a] = r(c, a, y * D); [a, b] = r(a, b, z * D);
    return [a, b, c];
};
const less = (a, b) => a.map((v, i) => v - b[i]), plus = (a, b) => a.map((v, i) => v + b[i]), far = (a, b) => Math.hypot(...less(a, b));

// size: lo que lleva m.size. Devuelve { arm, forearm, miss }
const reach = ({ shoulder: S, elbow: E, wrist: W, fingers: F }, side, goal, elbow = null, tips = null, from = null) => {
    const k = side === 'right' ? 1 : -1, m = v => v && [v[0] * k, v[1], v[2]], [to, bend, point] = [goal, elbow, tips].map(m);
    const end = f => { const arm = f.slice(0, 3), low = v => plus(plus(S, turn(arm, less(E, S))), turn(arm, turn([f[3], 0, 0], less(v, E)))); return { elbow: plus(S, turn(arm, less(E, S))), wrist: low(W), tip: low(plus(F, less(F, W))) }; };
    const cost = f => { const e = end(f); return far(e.wrist, to) ** 2 + (bend ? far(e.elbow, bend) ** 2 * 0.15 : 0) + (point ? far(e.tip, point) ** 2 * 0.1 : 0) + f.reduce((s, v) => s + v * v, 0) * 1e-5; };
    let best = null;
    for (const start of from ? [[from[0], from[1] * k, from[2] * k, from[3]]] : [[20, 30, 10, 90], [60, 0, 20, 60], [40, -30, 20, 110], [90, 30, 10, 40], [-10, 0, 40, 60]]) {
        let f = start, c = cost(f);
        for (let step = 24; step > 0.05; step *= 0.7) for (let again = true; again;) {
            again = false;
            for (let i = 0; i < 4; i++) for (const s of [step, -step]) { const g = f.slice(); g[i] += s; if (i === 3 && (g[3] < 0 || g[3] > 140) || i < 3 && Math.abs(g[i]) > 170) continue; const d = cost(g); if (d < c - 1e-9) { f = g; c = d; again = true; } }
        }
        if (!best || c < best.c) best = { f, c };
    }
    const [x, y, z, w] = best.f.map(v => Math.round(v));
    return { arm: [x, y * k, z * k], forearm: [w, 0, 0], miss: +far(end(best.f).wrist, to).toFixed(1) };
};
module.exports = { reach };

if (require.main === module) {
    const [id, side, ...spots] = process.argv.slice(2).filter(v => !v.startsWith('desde=')), near = process.argv.find(v => v.startsWith('desde=')), all = bones(path.join(__dirname, `../../src/main/resources/assets/myhunterxh/geo/entity/${id}.geo.json`)), spot = n => all.get(n).pivot;
    const r = reach({ shoulder: spot('right_arm'), elbow: spot('right_forearm'), wrist: spot('right_hand'), fingers: spot('right_fingers') }, side, ...[0, 1, 2].map(i => spots[i] && spots[i] !== '-' ? spots[i].split(',').map(Number) : null), near && near.slice(6).split(',').map(Number));
    console.log(`${side}_arm: [${r.arm}], ${side}_forearm: [${r.forearm}]   se queda a ${r.miss} px`);
}
