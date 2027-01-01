// Dónde queda un punto de un hueso en un momento dado: para que algo que no cuelga de una mano vaya con ella. Con esto se hace el hueso vacío que dice dónde está la persona
// que alguien lleva cogida, y se lleva una mano o una boca justo adonde haga falta.
//
//     const d = require('./donde');
//     d.where(m, bones, 1.2, 'right_hand', [4, 10, -2])          → ese punto del modelo de pie, colocado como esté el hueso en ese momento
//     d.frame(m, bones, 1.2, 'right_arm')                        → { m, o }: su giro y su sitio. d.inside(frame, p) pasa un punto de fuera a dentro
//     d.reach(m, bones, 1.2, { name: 'right_arm_a', n: 7, len: 9, root: 'right_arm_a_root', grip }, [0, 7, -46])   → los rumbos del brazo para que la mano llegue ahí
//     d.put(m, bones, 1.2, 'hat', [14, 1, -4], [0, 30, 0])          → { position, rotation } para que ese hueso esté ahí, se mueva lo que se mueva
//     const S = d.shed(m, 'hat')                                 → algo que lleva puesto y se le cae. S.own va en own y S.dress(out, times) en dress; en la postura, hat: [0 puesto, 1 donde diga hat_at], hat_at y hat_turn
//     m.bone('hold', 'root', [0, 0, 0]); { hold: { position: d.path(times, t => …) } }   → con el pivote en el suelo, su posición es directamente dónde está
'use strict';
const { matrix } = require('./serpiente'), { at } = require('./patas'), { round } = require('./taller');
const UNIT = [[1, 0, 0], [0, 1, 0], [0, 0, 1]];
const mul = (A, B) => A.map(r => [0, 1, 2].map(k => r[0] * B[0][k] + r[1] * B[1][k] + r[2] * B[2][k])), go = (A, v) => A.map(r => r[0] * v[0] + r[1] * v[1] + r[2] * v[2]);
const frame = (m, bones, t, name) => {
    if (!name) return { m: UNIT, o: [0, 0, 0] };
    const b = m.bones.find(b => b.name === name);
    if (!b) throw Error(`donde: no hay hueso ${name}`);
    const up = frame(m, bones, t, b.parent), tr = bones[name] || {}, r = at(tr.rotation, t), p = at(tr.position, t), s = tr.scale ? at(tr.scale, t) : [1, 1, 1];
    const M = mul(up.m, matrix(b.rot.map((v, k) => v + r[k]))).map(row => row.map((v, k) => v * s[k])), piv = go(up.m, b.pivot.map((v, k) => v + p[k])).map((v, k) => v + up.o[k]), back = go(M, b.pivot);
    return { m: M, o: piv.map((v, k) => v - back[k]) };
};
const out = (f, p) => go(f.m, p).map((v, k) => v + f.o[k]);
const inside = (f, p) => { const d = p.map((v, k) => v - f.o[k]), n = [0, 1, 2].map(k => f.m[0][k] ** 2 + f.m[1][k] ** 2 + f.m[2][k] ** 2); return [0, 1, 2].map(k => (f.m[0][k] * d[0] + f.m[1][k] * d[1] + f.m[2][k] * d[2]) / n[k]); };
const where = (m, bones, t, name, p) => out(frame(m, bones, t, name), p);
// Dejar un hueso en un sitio del mundo aunque aquel del que cuelga se mueva: un sombrero que se cae. to: dónde va su pivote; r: cómo queda girado. Devuelve lo que hay que poner en position y rotation
const put = (m, bones, t, name, to, r = [0, 0, 0]) => {
    const { euler, under } = require('./serpiente'), b = m.bones.find(b => b.name === name), up = frame(m, bones, t, b.parent);
    return { position: inside(up, to).map((v, k) => round(v - b.pivot[k], 2)), rotation: euler(under(up.m, matrix(r))).map((v, k) => round(v - b.rot[k], 1)) };
};
const shed = (m, name) => {
    const NONE = [0, 0, 0], own = { [name]: NONE, [name + '_at']: NONE, [name + '_turn']: NONE };
    const dress = (out, times) => {
        const on = out[name], spot = out[name + '_at'], turn = out[name + '_turn']; for (const k of Object.keys(own)) delete out[k];
        if (!on || !on.some(k => k[1][0])) return;
        const all = times.map(t => { const w = at(on, t)[0], p = put(m, out, t, name, at(spot, t), at(turn, t)); return [t, p.position.map(v => v * w), p.rotation.map(v => v * w)]; });
        out[name] = { position: all.map(([t, p]) => [t, p]), rotation: all.map(([t, , r]) => [t, r]) };
    };
    return { own, dress };
};
const path = (times, f) => times.map(t => [round(t, 3), f(t).map(v => round(v, 2))]);
const every = (from, to, step) => { const n = Math.round((to - from) / step); return Array.from({ length: n + 1 }, (_, i) => round(from + (to - from) * i / n, 3)); };

// Un brazo de tramos (de serpiente.js) que lleva la mano a un sitio. Devuelve los rumbos de cada tramo para una postura, contados como los pide serpiente.js. bulge: hacia
// dónde hace la barriga lo que sobra de brazo. grip: el punto que tiene que llegar, del último tramo. Si no alcanza, se estira recto hacia allí.
const reach = (m, bones, t, { name, n, len, root, grip }, to, bulge = [0, 1, 0]) => {
    const F = frame(m, bones, t, root), base = m.bones.find(b => b.name === `${name}_1`).pivot, from = out(F, base), extra = Math.hypot(...grip.map((v, k) => v - m.bones.find(b => b.name === `${name}_${n}`).pivot[k])) - len;
    const c = require('./curvas'), whole = n * len + extra;
    let goal = to.slice(), dirs;
    for (let turn = 0; turn < 12; turn++) {
        const mid = h => [0, 1, 2].map(k => (from[k] + goal[k]) / 2 + bulge[k] * h), line = h => [from, mid(h), goal];
        let a = 0, b = whole;
        for (let i = 0; i < 30; i++) { const h = (a + b) / 2; if (c.length(c.spline(line(h))) < whole) a = h; else b = h; }
        dirs = c.follow(line(a), n, len);
        const end = c.places(from, dirs, len)[n].map((v, k) => v + dirs[n - 1][k] * extra), off = to.map((v, k) => v - end[k]);
        if (Math.hypot(...off) < 0.05) break;
        goal = goal.map((v, k) => v + off[k] * 0.8);
    }
    const local = dirs.map(d => [0, 1, 2].map(k => F.m[0][k] * d[0] + F.m[1][k] * d[1] + F.m[2][k] * d[2])), deg = v => round(v * 180 / Math.PI, 2);
    return local.map(d => [deg(Math.asin(Math.max(-1, Math.min(1, d[1])))), deg(Math.atan2(d[0], -d[2]))]);
};
module.exports = { frame, where, out, inside, put, shed, path, every, reach, mul, go };

// A mano, para quien programa:   node donde.js kolumflower catch hold 2     → en qué sitio está ese hueso en cada tic, en bloques: a su derecha, hacia arriba y hacia
// delante. El último número, cuánto se agranda el modelo en el juego.
if (require.main === module) {
    const [, , id, name, bone, scale = 1] = process.argv, { Model } = require('./taller');
    let m = null;
    Model.prototype.save = function () { m = this; };
    const say = console.log;
    console.log = () => {};
    require('./' + id);
    console.log = say;
    const a = m.animations[name], still = m.bones.find(b => b.name === bone).pivot, n = v => (Math.round(v * scale / 16 * 100) / 100 || 0).toFixed(2).padStart(6);
    for (let t = 0; t <= Math.round(a.length * 20); t++) { const [x, y, z] = where(m, a.bones, t / 20, bone, still); console.log(`${String(t).padStart(3)}  ${n(x)} ${n(y)} ${n(-z)}`); }
}
