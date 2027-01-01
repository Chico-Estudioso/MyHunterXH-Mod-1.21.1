// Zobae, la enfermedad que no deja morir. Es una de las cinco Calamidades de la serie. Allí no se la ve a ella, sino a quien la tiene: alguien sentado en el suelo, con las
// rodillas abiertas, la piel ennegrecida, la ropa hecha jirones y el pelo largo y rizado tapándole la cara, que se muerde su propio brazo y vuelve a crecer. Así es la nuestra.
// Lo inventado: los mordiscos se cierran con luz, y esa luz es la que dice qué postura te pide. El altar queda entre sus piernas.
//
// Se diseña en pequeño y se pasa por S. En el juego va, además, al doble.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas'), s = require('./serpiente');
const { arm } = require('./brazos');
const m = new Model('zobae', [256, 400]);
const S = 1.25, RAD = Math.PI / 180, P = v => v.map(x => x * S), N = v => Math.max(1, Math.round(v * S));
m.paint = {
    scorch: ['08070a', '151116', '251d22', '3a2d30', '554444', '7a6660'],
    stalk: ['4a2220', '7a3c36', 'a85c50', 'cb8674', 'e4ae98', 'f6d6c2'],
    hair: ['040406', '0a0a0f', '13131b', '1e1f2b', '30323f', '50545f'],
    cloth: ['1d1a1a', '332e2c', '4e4742', '6d645b', '8f8577', 'b4aa98'],
    bone: ['5a4a34', '8a7650', 'b8a47a', 'dccca4', 'f2e8cc'],
    maw: ['0a0204', '1a0508', '340a10', '561420', '7a2430'],
    glow: ['6a7c8c', 'a4bccb', 'd2e4ee', 'eef8fc', 'ffffff'],
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 0, 0]);

// Una pieza de a a b, w de ancho y d de fondo, y lo que va pegado a ella, contado desde a: x, lo que baja y z
const frame = (a, b) => {
    const v = c.less(b, a), L = c.far(v), n = v.map(x => -x / L), k = 1 / (1 + Math.max(n[1], -0.9999)), [x, , z] = n;
    return { a: P(a), L: L * S, r: s.euler([[1 - x * x * k, x, -x * z * k], [-x, n[1], -z], [-x * z * k, z, 1 - z * z * k]]) };
};
const limb = (bone, name, a, b, w, d, mat, o = {}) => { const f = frame(a, b), W = N(w), D = N(d); m.box(bone, name, [f.a[0] - W / 2, f.a[1] - Math.ceil(f.L), f.a[2] - D / 2], [W, Math.ceil(f.L), D], mat, { r: f.r, o: f.a, ...o }); return f; };
const cube = (bone, name, mid, size, mat, r = [0, 0, 0], o = {}) => { const z = size.map(N), p = P(mid); m.box(bone, name, p.map((v, i) => v - z[i] / 2), z, mat, { r, o: p, ...o }); };
const dark = (sheet, shade = 0, sun = 1.5) => ({ sheet, opt: { shade, sun } }), lit = { sheet: 'light', opt: { paint: 'glow', glow: true } };

// Un mordisco: la carne nueva, clara, y alrededor las marcas de los dientes, que brillan. at: el centro, sobre la cara que mira a −z (o a +x, con side)
const BITES = []; // hacia dónde sale la luz de cada uno: 2, hacia delante; 1, hacia arriba
let bites = 0;
// La luz que se le sale: cuatro puntas a ras de piel, que se estiran
const flare = (id, p, r, axis, k = 1) => { m.bone('flare_' + id.slice(5), id, p, r); [[0, 0, 0.2], [-2.6, 1.8, -0.2], [2.4, 0.6, 0], [0.4, -2.8, -0.3]].forEach(([u, v, d], i) => m.box('flare_' + id.slice(5), `${id}_ray_${i + 1}`, axis === 2 ? [p[0] + u - 0.5, p[1] + v - 0.5, p[2] - 0.8 - d] : [p[0] + u - 0.5, p[1] - 0.5 + (d + 0.3) * k, p[2] + v - 0.5], [1, 1, 1], 'light', { ...lit, i: 0.2 })); BITES.push(axis); };
const bite = (bone, f, x, down, z, side = 0) => {
    const id = `bite_${++bites}`, p = [f.a[0] + x, f.a[1] - down, f.a[2] + z], put = (name, u, v, w, h, mat, o) => m.box(id, name, side ? [p[0] - (side < 0 ? 0.6 : 0.4), p[1] + v, p[2] + u] : [p[0] + u, p[1] + v, p[2] - 0.45], side ? [1, h, w] : [w, h, 1], mat, { r: f.r, o: f.a, ...o });
    m.bone(id, bone, spot(f, p));
    put(id + '_new', -2, -2, 4, 4, 'stalk', { sheet: 'new', i: -0.2 });
    [[-2, 2], [0, 3], [2, 2], [-2, -3], [0, -4], [2, -3]].forEach(([u, v], i) => put(`${id}_tooth_${i + 1}`, u - 0.5, v, 1, 1, 'light', { ...lit, i: 0.12 }));
    flare(id, spot(f, p), f.r, 2);
};
const spot = (f, p) => { const M = s.matrix(f.r), v = p.map((x, i) => x - f.a[i]); return M.map((r, i) => f.a[i] + r[0] * v[0] + r[1] * v[1] + r[2] * v[2]); };

// ── Sentada: caderas, piernas abiertas y pies descalzos ──────────────────────
cube('body', 'pelvis', [0, 7, 17], [16, 13, 13], 'cloth', [0, 0, 0], dark('cloth', -0.05));
const SOLE = [15, 0, -16], LEG = [[7, 9, 15], [22, 29, -5], [15, 4, -16]];
for (const n of ['right_', 'left_']) { const k = n === 'right_' ? 1 : -1; m.bone(n + 'leg', 'body', P([k * SOLE[0], 0, SOLE[2]])); m.bone(n + 'toes', 'body', P([k * 17.4, 1.4, -23])); }
{
    const [hip, knee, ankle] = LEG, n = 'right_', torn = (shade = 0) => ({ sheet: 'cloth', opt: { shade, torn: 'down' } });
    limb('right_leg', n + 'thigh', hip, knee, 7, 7, 'scorch', dark('leg'));
    limb('right_leg', n + 'shorts', [6, 8, 16], [14.6, 19.4, 5], 9, 9, 'cloth', torn(0.02));
    limb('right_leg', n + 'shorts_rag_1', [12, 15.4, 5.6], [14.4, 5, 3.6], 4, 1, 'cloth', torn(-0.08));
    limb('right_leg', n + 'shorts_rag_2', [16.4, 21, 10.6], [18.6, 11, 9.8], 3, 1, 'cloth', torn(-0.04));
    cube('right_leg', n + 'knee', knee, [8, 7, 8], 'scorch', [35, -30, -20], dark('leg', 0.06));
    limb('right_leg', n + 'shin', knee, ankle, 6, 6, 'scorch', dark('leg', -0.02));
    limb('right_leg', n + 'shin_bone', [21.2, 26, -8], [16, 8, -18], 2, 2, 'scorch', dark('leg', 0.10));
    limb('right_leg', n + 'calf', [22, 25, -4], [17.6, 12, -10], 5, 5, 'scorch', dark('leg', -0.05));
    cube('body', n + 'heel', [15, 2.4, -15], [6, 5, 6], 'scorch', [0, -18, 0], dark('leg', 0));
    cube('body', n + 'foot', [16.4, 1.6, -19.6], [6, 3, 9], 'scorch', [0, -18, 0], dark('leg', 0.03));
    for (let i = 0; i < 5; i++) cube('right_toes', `${n}toe_${i + 1}`, [15.7 + i * 1.08, 1, -25 + i * 0.4 + (i > 2) * 0.5], [1, 2, 3], 'scorch', [0, -18 - i * 3, 0], dark('leg', 0.08));
}
// Los mordiscos no van a pares: cada pierna tiene los suyos
const other = v => [-v[0], v[1], v[2]];
bite('right_leg', frame(LEG[0], LEG[1]), 0, 17 * S, -3.5 * S); bite('right_leg', frame(LEG[1], LEG[2]), -0.6, 9 * S, -3 * S);
bite('left_leg', frame(other(LEG[1]), other(LEG[2])), 0.4, 17 * S, -3 * S);

// ── El tronco, doblado sobre sí mismo ────────────────────────────────────────
const HINGE = [0, 11, 16];
m.bone('torso', 'body', P(HINGE));
limb('torso', 'belly', [0, 29, 20], [0, 9, 18], 12, 9, 'scorch', dark('torso', -0.06));
limb('torso', 'shirt', [0, 31, 19.6], [0, 8, 18], 14, 11, 'cloth', { sheet: 'cloth', opt: { torn: 'up' } });
limb('torso', 'shirt_side', [-4.4, 40, 16], [-3.6, 26, 19.4], 9, 11, 'cloth', { sheet: 'cloth', opt: { torn: 'up', shade: -0.05 }, i: 0.1 });
[[-5, 9], [2, 12], [6, 8]].forEach(([x, h], i) => limb('body', `shirt_rag_${i + 1}`, [x, 13, 11 - i * 0.4], [x * 1.1, 13 - h, 9.6 - i], 4, 1, 'cloth', { sheet: 'cloth', opt: { shade: -0.06 * (i % 2), torn: 'down' } }));
m.bone('ribs', 'torso', P([0, 34, 18]));
const chest = limb('ribs', 'chest', [0, 43, 13], [0, 25, 19], 17, 11, 'scorch', dark('torso'));
for (let i = 0; i < 4; i++) for (const x of [-1, 1]) m.box('ribs', `rib_${i + 1}_${x < 0 ? 'l' : 'r'}`, [chest.a[0] + (x < 0 ? -N(8.4) : 1), chest.a[1] - (6 + i * 3.4) * S, chest.a[2] - 5.9 * S], [N(8.4) - 1, 2, 2], 'scorch', { r: chest.r, o: chest.a, i: -0.1 * i, ...dark('torso', 0.10) });
cube('torso', 'yoke', [0, 42.5, 11.5], [25, 7, 8], 'scorch', [-30, 0, 0], dark('torso', 0.03));
cube('torso', 'strap', [-6, 41.6, 11.2], [4, 9, 10], 'cloth', [-30, 0, 6], { sheet: 'cloth', opt: { shade: 0.02, torn: 'down' } }); // de la camisa le queda un tirante
[[44, 16.4], [40, 20.6], [36, 23.2], [32, 25], [28, 26], [23, 26.2], [18, 25.6]].forEach(([y, z], i) => cube('torso', `spine_${i + 1}`, [0, y, z], [3, 3, 3], 'scorch', [-30 + i * 8, 0, 45], dark('torso', 0.12)));
bite('ribs', chest, 6 * S, 3 * S, -5.5 * S);

// ── La cabeza, casi toda pelo ────────────────────────────────────────────────
const NECK = [0, 44, 8];
m.bone('head', 'torso', P(NECK));
limb('head', 'neck', [0, 48, 4], [0, 41, 11], 6, 6, 'scorch', dark('torso', -0.08));
cube('head', 'skull', [0, 48.5, -0.5], [10, 10, 11], 'scorch', [-14, 0, 0], dark('torso', -0.10));
cube('head', 'upper_jaw', [0, 43.4, -4.2], [7, 3, 6], 'maw', [-14, 0, 0], dark('light', 0));
m.bone('jaw', 'head', P([0, 42.6, -0.4]));
cube('jaw', 'jaw_hinge', [0, 42.2, -1.4], [6, 4, 3], 'scorch', [-14, 0, 0], dark('torso', -0.08));
cube('jaw', 'lower_jaw', [0, 40.6, -3.4], [7, 2, 6], 'scorch', [-14, 0, 0], dark('torso', 0));
for (let i = 0; i < 6; i++) {
    cube('head', `tooth_${i + 1}`, [-2.75 + i * 1.1, 41.8, -6.8], [1, 2, 1], 'bone', [-14, 0, 0], { sheet: 'light', i: -0.15 });
    cube('jaw', `tooth_low_${i + 1}`, [-2.75 + i * 1.1, 41.3, -6], [1, 1, 1], 'bone', [-14, 0, 0], { sheet: 'light', i: -0.15 });
}
for (const [x, n] of [[2.5, 'right'], [-2.5, 'left']]) { m.bone(n + '_eye', 'head', P([x, 46.6, -6])); cube(n + '_eye', n + '_eye', [x, 46.6, -6.6], [2, 1, 2], 'light', [-14, 0, 0], lit); }
let curls = 0;
const rnd = i => { const v = Math.sin(i * 127.1 + 3.7) * 43758.5453; return v - Math.floor(v); };
const curl = (bone, mid, size, r, shade = 0) => cube(bone, `curl_${++curls}`, mid, size, 'hair', r, { sheet: 'hair', opt: { shade: shade - 0.16 } });
curl('head', [0, 53, 1.5], [13, 5, 12], [-10, 0, 0], 0.06); curl('head', [0, 49, 5], [14, 9, 7], [-14, 0, 0], -0.04);
for (let i = 0; i < 16; i++) { const a = i * 137.5 * RAD, h = 1 - i / 16, q = Math.sqrt(1 - h * h * 0.8); curl('head', [Math.cos(a) * 6.8 * q, 49.5 + 6 * h, 1 + Math.sin(a) * 6.4 * q], [4 + i % 2, 4 + i % 3, 4], [rnd(i) * 50 - 25, rnd(i + 40) * 80, rnd(i + 80) * 50 - 25], 0.10 * rnd(i + 9)); }
// Un mechón rizado: baja por sus puntos dando vueltas. Cada tramo lleva cuatro cubos que van alrededor de la línea, cada uno torcido hacia el siguiente
const LOCKS = {};
let turnOf = 0;
const lock = (name, points, w) => {
    let up = 'head', step = turnOf += 1.7;
    LOCKS[name] = points.length - 1;
    points.slice(0, -1).forEach((a, i) => {
        const b = points[i + 1], bone = `${name}_${i + 1}`, g = c.less(b, a), W = Math.max(2.2, w - i * 0.3), T = i / (points.length - 1), r = 0.7 + 0.8 * T;
        m.bone(bone, up, P(a)); up = bone;
        const at = k => { const q = step + k * 1.75; return a.map((v, j) => v + g[j] * (k / 4) + (j === 0 ? Math.cos(q) * r : j === 2 ? Math.sin(q) * r : 0)); };
        for (let k = 0; k < 4; k++) { const p = at(k), q = at(k + 1), d = c.less(q, p); limb(bone, `${bone}_${k + 1}`, p.map((v, j) => v - d[j] * 0.22), q.map((v, j) => v + d[j] * 0.22), W, W - 0.4, 'hair', { sheet: 'hair', opt: { shade: [-0.16, -0.05, -0.12, -0.24][k] } }); }
        step += 4 * 1.75;
    });
};
lock('fringe_1', [[-0.6, 54, -5], [-0.8, 48.6, -8.6], [-0.2, 43.4, -8.4]], 3);          // lo que le tapa la cara acaba encima del brazo
for (const [k, n] of [[1, 'right_'], [-1, 'left_']]) {
    lock(n + 'fringe', [[k * 3.4, 54, -4.6], [k * 5.4, 48.4, -7.6], [k * 5.8, 42.6, -7.6]], 3.8);
    lock(n + 'lock', [[k * 6, 53, -2], [k * 8, 46, -4.6], [k * 9.2, 38, -5.2], [k * 9, 31, -3], [k * 9.8, 24, -1.6]], 4.2);
    lock(n + 'back', [[k * 5.4, 53, 5], [k * 8.4, 47, 14], [k * 9, 38, 21.6], [k * 9.6, 28, 25.4], [k * 9, 19, 26.6], [k * 10.4, 10, 27.4]], 5);
    lock(n + 'mane', [[k * 2, 54.6, 6], [k * 3, 49.4, 16], [k * 3.4, 40, 24], [k * 4, 29, 28.4], [k * 3.2, 19.6, 29], [k * 4, 10, 28.6]], 5.2);
}

// ── Los brazos. El derecho se lo está comiendo; el izquierdo lo sujeta ────────
const right = arm({ name: 'right_arm', at: P([12.5, 42, 10]), pivot: P(HINGE), len: [23, 26, 10], hint: [1, -0.7, -0.2] }), left = arm({ name: 'left_arm', at: P([-12.5, 42, 10]), pivot: P(HINGE), len: [23, 26, 10], hint: [-1, -0.7, -0.2] });
const HOLD = { R: P([-8, 41.6, -12.5]), H: [-24, -70], L: P([11, 29.6, -10.5]), K: [16, 64] };
for (const [a, hand, dir, k] of [[right, 'R', 'H', 1], [left, 'L', 'K', -1]]) {
    const n = k > 0 ? 'right_' : 'left_';
    s.build(m, { name: a.name, parent: 'torso', from: a.at, sign: -1, len: i => a.len[i], rest: a.aim(HOLD[hand], HOLD[dir]), draw: (i, b, f, L) => {
        const put = (name, x, y, z, w, h, d, shade = 0, mat = 'scorch') => m.box(b, n + name, [f[0] + x - w / 2, f[1] + y - h / 2, f[2] - z - d], [w, h, d], mat, dark('arm', shade, 0.7));
        const eaten = (z, up) => { const id = `bite_${++bites}`; m.bone(id, b, [f[0], f[1] + up, f[2] - z]); m.box(id, id + '_new', [f[0] - 2, f[1] + up - (up > 0 ? 0.3 : 0.7), f[2] - z - 2], [4, 1, 4], 'stalk', { sheet: 'new', i: -0.1 }); [[-2, 2], [0, 3], [2, 2], [-2, -3], [0, -4], [2, -3]].forEach(([u, v], j) => m.box(id, `${id}_tooth_${j + 1}`, [f[0] + u - 0.5, f[1] + up - (up > 0 ? 0.3 : 0.7), f[2] - z + v], [1, 1, 1], 'light', { ...lit, i: 0.12 })); flare(id, [f[0], f[1] + up, f[2] - z], [0, 0, 0], 1, Math.sign(up)); };
        if (i === 0) { put('shoulder', 0, 0, -4, 9, 9, 9, 0.04); put('upper', 0, 0, 3, 7, 7, L - 4); put('biceps', 0, 1.6, 6, 6, 6, 11, 0.05); eaten(11, 4.6); }
        if (i === 1) { put('elbow', 0, 0, -3.5, 7, 7, 7, 0.06); put('forearm', 0, 0, 1, 7, 7, 14, 0.02); put('wrist', 0, 0, 13, 5, 5, L - 12, -0.02); put('tendon', 0, 2.6, 8, 2, 2, L - 9, 0.10); eaten(8, 3.5); eaten(11, -3.5); }
        if (i === 2) {
            put('hand', 0, 0, -1, 7, 4, 9, 0.04);
            for (let j = 0; j < 4; j++) {
                const x = (j - 1.5) * 1.9, q = f[2] - 7.4 + Math.abs(j - 1.4) * 0.6, l = [5, 6, 6, 4][k > 0 ? j : 3 - j];
                m.bone(`${n}finger_${j + 1}`, b, [f[0] + x, f[1], q]); m.box(`${n}finger_${j + 1}`, `${n}finger_${j + 1}`, [f[0] + x - 1, f[1] - 1, q - l], [2, 2, l], 'scorch', { i: -0.12, ...dark('arm', 0.06) });
                m.bone(`${n}finger_${j + 1}_tip`, `${n}finger_${j + 1}`, [f[0] + x, f[1], q - l + 0.4]); m.box(`${n}finger_${j + 1}_tip`, `${n}finger_tip_${j + 1}`, [f[0] + x - 1, f[1] - 1, q - l * 2 + 0.6], [2, 2, l], 'scorch', { i: -0.3, ...dark('arm', 0.10) });
            }
            m.bone(n + 'thumb', b, [f[0] - k * 3, f[1], f[2] - 2], [0, k * 34, 0]); m.box(n + 'thumb', n + 'thumb', [f[0] - k * 3 - 1, f[1] - 1, f[2] - 9], [2, 2, 7], 'scorch', { i: -0.1, ...dark('arm', 0.06) });
        }
    } });
}
{ // La pierna izquierda es la derecha, del revés
    const keep = m.cubes.filter(b => b.name.startsWith('right_') && (b.bone === 'body' || b.bone === 'right_leg' || b.bone === 'right_toes')), flip = v => -v || 0, swap = n => n.replace('right_', 'left_');
    for (const b of keep) m.cubes.push({ ...b, bone: swap(b.bone), name: swap(b.name), from: [-b.from[0] - b.size[0], b.from[1], b.from[2]], rot: [b.rot[0], flip(b.rot[1]), flip(b.rot[2])], origin: b.origin && [flip(b.origin[0]), b.origin[1], b.origin[2]], opt: { ...b.opt, mirrored: true } });
}
const used = m.pack([/^torso$/, /^hair$/, /^cloth$/, /^leg$/, /^arm$/, /^new$/, /^light$/]);
require('./zobae_mueve')(m, { right, left, HOLD, LOCKS, BITES, P });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
