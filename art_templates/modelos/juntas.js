// ¿Casa el final de una animación con el principio de la que va detrás? Dice cuánto salta la pieza que más se mueve, en píxeles:
//
//     node juntas.js pilardeath death:sleep sleep:wake wake:idle          → parejas sueltas
//     node juntas.js pilardeath idle:ask_ten:ask_ren:idle                 → una detrás de otra, las que sean
//
// Menos de medio píxel no se ve. Lo que está a tamaño cero no cuenta.
'use strict';
const { Model } = require('./taller'), d = require('./donde'), { matrix } = require('./serpiente');
const [, , id, ...chains] = process.argv, say = console.log;
let m = null, bad = 0;
Model.prototype.save = function () { m = this; };
console.log = () => {};
require('./' + id);
console.log = say;
const corners = (name, t) => {
    const out = new Map(), frames = new Map();
    m.cubes.forEach((c, n) => {
        if (!frames.has(c.bone)) frames.set(c.bone, d.frame(m, m.animations[name].bones, t, c.bone));
        const f = frames.get(c.bone), r = matrix(c.rot || [0, 0, 0]), mid = c.from.map((v, k) => v + c.size[k] / 2), o = c.origin || mid, size = [0, 1, 2].map(k => Math.hypot(f.m[0][k], f.m[1][k], f.m[2][k]));
        if (Math.max(...size) < 0.02) return;
        out.set(n, [0, 7].map(q => d.out(f, d.go(r, c.from.map((v, k) => v + ((q >> k) & 1) * c.size[k] - o[k])).map((v, k) => v + o[k]))));
    });
    return out;
};
for (const chain of chains) {
    const names = chain.split(':');
    for (let i = 0; i + 1 < names.length; i++) {
        const a = corners(names[i], m.animations[names[i]].length), b = corners(names[i + 1], 0);
        let far = 0, who = 'nada';
        for (const [n, p] of a) if (b.has(n)) p.forEach((v, q) => { const k = Math.hypot(...v.map((x, j) => x - b.get(n)[q][j])); if (k > far) { far = k; who = m.cubes[n].name; } });
        const only = [...a.keys()].filter(n => !b.has(n)).concat([...b.keys()].filter(n => !a.has(n))).map(n => m.cubes[n].name);
        if (far > 0.5 || only.length) bad++;
        say(`${far > 0.5 || only.length ? 'SALTA' : 'casa '} ${names[i]} → ${names[i + 1]}: ${far.toFixed(2)} px (${who})${only.length ? '; aparece o desaparece ' + only.join(', ') : ''}`);
    }
}
process.exitCode = bad ? 1 : 0;
