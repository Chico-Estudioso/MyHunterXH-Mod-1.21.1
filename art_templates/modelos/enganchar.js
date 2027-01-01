// Lo que hay que escribir en entity/NpcBody para enganchar un cuerpo de gente sencilla: su tamaño (scale de su _body.js), lo que avanza en una vuelta de piernas y hasta dónde llega, pelo incluido.
//     node enganchar.js kuin_lila_body machi_body …      ← add("kuin_lila", 1, 27.9F, 2.2F);
// Quien flota no pisa: su paso es lo que recorre en lo que dura su walk, y BodyTests no lo puede sacar de sus piernas. Sale marcado.
'use strict';
const fs = require('fs'), path = require('path'), L = require('./leer'), RAD = Math.PI / 180;
const ROOT = path.join(__dirname, '../../src/main/resources/assets/myhunterxh/');
const mul = (A, B) => A.map(r => B[0].map((_, j) => r.reduce((s, v, k) => s + v * B[k][j], 0))), turn = ([x, y, z]) => {
    const [a, b, c] = [x, y, z].map(v => v * RAD), C = Math.cos, S = Math.sin;
    return mul([[C(c), -S(c), 0], [S(c), C(c), 0], [0, 0, 1]], mul([[C(b), 0, S(b)], [0, 1, 0], [-S(b), 0, C(b)]], [[1, 0, 0], [0, C(a), -S(a)], [0, S(a), C(a)]]));
};
const put = (M, p, v) => M.map((r, i) => p[i] + r.reduce((s, k, j) => s + k * (v[j] - p[j]), 0)), num = v => Number.isInteger(v) ? String(v) : v + 'F', round = (v, n = 1) => Math.round(v * 10 ** n) / 10 ** n;
for (const id of process.argv.slice(2)) {
    const geo = [ROOT + `geo/entity/${id}.geo.json`, ROOT + `geo/${id}.geo.json`].find(f => fs.existsSync(f)), clips = [ROOT + `animations/entity/${id}.animation.json`, ROOT + `animations/${id}.animation.json`].find(f => fs.existsSync(f));
    const opt = (k, d, who = id) => { // lo que no diga una versión (version.js) lo dice el cuerpo del que sale
        const js = fs.readFileSync(path.join(__dirname, who + '.js'), 'utf8').replace(/^\s*\/\/.*$/gm, ''), g = js.match(new RegExp(`\\b${k}: ([\\d.]+)`)), from = js.match(/'\.\/version'\)\('(\w+)'/);
        return g ? +g[1] : from ? opt(k, d, from[1]) : d;
    };
    const bones = L.bones(geo), walk = L.animations(clips).walk;
    let top = 0;
    for (const b of bones.values()) for (const c of b.cubes) for (let n = 0; n < 8; n++) {
        let v = put(turn(c.rot), c.pivot, c.mid.map((m, k) => m + (n >> k & 1 ? 1 : -1) * c.half[k]));
        for (let q = b; q; q = bones.get(q.parent)) v = put(turn(q.rot), q.pivot, v);
        top = Math.max(top, v[1]);
    }
    const size = opt('scale', 1), flota = opt('flota', 0), speed = opt('speed', 0.28), open = Math.max(...walk.tracks.right_leg.rotation.map(k => Math.abs(k[1][0])));
    const step = flota ? speed * speed / 0.454 * 20 * 16 * walk.length / size : 4 * bones.get('right_leg').pivot[1] * Math.sin(open * RAD);
    console.log(`add("${id.replace(/_body$/, '')}", ${num(size)}, ${num(round(step))}, ${num(round((top + flota) * size / 16, 2))});${flota ? '  // flota' : ''}`);
}
