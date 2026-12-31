// Ai, el gas que concede y cobra. Es una de las cinco Calamidades de la serie. Allí se la ve como varios bultos redondos, negros del todo y de borde borroso, con dos ojos
// más negros todavía y unas patitas cortas; los hay de varios tamaños y alguno está medio hundido. Eso está tal cual.
// Lo inventado: que son ocho y se mueven como uno solo, que el pelo es humo y sube como una llama, y que al soltarse desaparecen y solo quedan los ojos.
// Van en corro, por fuera del círculo en el que se aguanta: si estuvieran en medio taparían los huecos del gas, que es justo lo que hay que encontrar. El grande queda enfrente
// de quien toca el altar. En el juego va a 2,6 veces este tamaño.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas'), s = require('./serpiente');
const m = new Model('ai', [256, 256]);
const RAD = Math.PI / 180;
m.paint = {
    hair: ['030305', '08080d', '0f0e16', '1a1824', '2b2839', '4a4560'],
    soot: ['09090e', '0f0e16', '15141e'],
    void: ['000000', '000000', '000000'],
    rim: ['262334', '322e42', '3f3a53'],
    glow: ['b9a8ff', 'dcd2ff', 'f6f2ff', 'ffffff'],
};
const rnd = i => { const v = Math.sin(i * 91.7 + 4.1) * 43758.5453; return v - Math.floor(v); };
const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const strip = (bone, name, a, b, n, w, o) => {
    const Y = c.one(c.less(a, b)), X = c.one(cross(Y, n.map(v => -v))), Z = cross(X, Y), L = Math.max(3, Math.round(c.far(c.less(a, b)) / 3) * 3);
    m.plate(bone, name, [b[0] - w / 2, b[1], b[2] - 0.5], [w, L, 1], 'hair', { r: s.euler([0, 1, 2].map(i => [X[i], Y[i], Z[i]])), o: b, ...o });
};
const smoke = shade => ({ sheet: 'fur', opt: { shade: shade - 0.42, tip: 3.6, share: 5, torn: 'up', whole: true } });
const flat = (bone, name, mid, size, paint, o = {}) => m.flat(bone, name, mid.map((v, i) => v - size[i] / 2), size, 'light', { o: mid, sheet: 'light', opt: { paint, ...(paint === 'glow' ? { glow: true } : {}) }, ...o });

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 0, 0]);
// [dónde del corro (grados desde detrás del altar), radio, cuánto está hundido]. Todos miran al centro, y dentro de NEAR no hay nada
const NEAR = 82, BLOBS = [[0, 27, 0.02], [-57, 16, 0.05], [60, 17, 0.02], [-150, 10, 0.04], [157, 9, 0.05], [-104, 8, 0.55], [109, 7, 0.6]].map(([a, R, sunk]) => [Math.sin(a * RAD) * (NEAR + R), Math.cos(a * RAD) * (NEAR + R), R, sunk, a]);
BLOBS.push([6, BLOBS[0][1] - 1, 7.5, 0, -6]);
const IN = 3, TOP = 52; // a esta altura va sentado el octavo, encima del grande
BLOBS.forEach(([X, Z, R, sunk, yaw], k) => {
    const n = `ai_${k + 1}`, y0 = k === 7 ? TOP : 0, C = [X, y0 + R * (0.97 - 2 * sunk * 0.9), Z];
    m.bone(n, 'body', [X, y0, Z], [0, yaw, 0]);
    m.bone(n + '_lean', n, [X, y0, Z]); // aquí se inclina y se gira; el de arriba solo dice dónde está
    m.bone(n + '_body', n + '_lean', [X, y0, Z]);
    m.bone(n + '_top', n + '_body', [X, C[1] + R * 0.55, Z]);
    m.bone(n + '_face', n + '_lean', [X, y0, Z]);
    const at = (up, a, f = 1) => [C[0] + Math.cos(up * RAD) * Math.cos(a * RAD) * R * 1.03 * f, C[1] + Math.sin(up * RAD) * R * 0.96 * f, C[2] + Math.cos(up * RAD) * Math.sin(a * RAD) * R * f];
    const nose = a => Math.abs(((a + 90 + 540) % 360) - 180); // lo que se aparta de delante
    // Por dentro, tres cajas cruzadas por cada capa: redondo sin esquinas
    const layers = R > 12 ? [[-0.82, 0.55], [-0.45, 0.88], [0, 0.99], [0.45, 0.88], [0.78, 0.6]] : [[-0.6, 0.78], [0, 0.98], [0.6, 0.78]], tall = R > 12 ? 0.46 : 0.66;
    layers.forEach(([h, f], i) => { for (const [x, z, j] of R > 20 ? [[0.9, 0.42, 'a'], [0.67, 0.72, 'b'], [0.4, 0.9, 'c']] : [[0.9, 0.5, 'a'], [0.55, 0.88, 'b']]) flat(n + '_body', `${n}_core_${i + 1}${j}`, [C[0], C[1] + h * R * 0.92, C[2]], [Math.round(R * f * x) * 2, Math.max(2, Math.round(R * tall)), Math.round(R * f * z) * 2], 'soot'); });
    // El humo: tiras que suben, con la punta despegada
    let q = 0;
    const ring = (bone, count, up1, up2, f2, w, shade, keep = () => true) => { for (let i = 0; i < count; i++) { const id = k * 100 + ++q, a = -90 + 360 * (i + (count % 2 ? 0 : 0.5)) / count + 8 * (rnd(id) - 0.5); if (!keep(a)) continue; const e = rnd(id + 40); strip(bone, `${n}_wisp_${q}`, at(up2 + 8 * (e - 0.5), a + 8 * (rnd(id + 70) - 0.5), f2 + (id % 5 ? 0.03 : 0.12) * e), at(up1, a, 1.0), c.one([Math.cos(a * RAD), 0.15, Math.sin(a * RAD)]), Math.max(3, Math.round(w * R) + (id % 3) - 1), smoke(shade + 0.10 * (rnd(id + 90) - 0.5))); } };
    const big = R > 20, mid = R > 12, FRONT = big ? 0.99 : mid ? 1.02 : 1.06;
    // [hueso, cuántas, de qué altura a cuál (en grados), cuánto se despega la punta, ancho, tono]
    const RINGS = big ? [['_body', 14, -72, -38, 1.06, 0.38, -0.08], ['_body', 18, -48, -12, 1.07, 0.38, -0.04], ['_body', 19, -22, 16, 1.07, 0.37, 0], ['_top', 17, 6, 42, 1.08, 0.37, 0.04], ['_top', 12, 32, 66, 1.12, 0.36, 0.09], ['_top', 7, 56, 82, 1.22, 0.34, 0.14]]
        : mid ? [['_body', 10, -70, -28, 1.07, 0.5, -0.06], ['_body', 12, -38, 4, 1.07, 0.48, -0.01], ['_top', 11, -6, 36, 1.09, 0.46, 0.04], ['_top', 8, 26, 62, 1.14, 0.44, 0.10], ['_top', 4, 52, 82, 1.36, 0.36, 0.16]]
            : [['_body', 8, -60, -8, 1.08, 0.66, -0.04], ['_top', 8, -18, 30, 1.10, 0.62, 0.03], ['_top', 5, 20, 62, 1.18, 0.6, 0.10], ['_top', 3, 48, 80, 1.5, 0.45, 0.16]];
    for (const [b, count, up1, up2, f2, w, shade] of RINGS) ring(n + b, count, up1, up2, f2, w, shade);
    // La niebla del suelo, que se queda aunque salte o se hunda
    m.bone(n + '_mist', 'body', [X, 0, Z]);
    if (k < 7) for (let i = 0; i < (mid ? 9 : 6); i++) { const id = k * 50 + i + 900, a = 360 * i / (mid ? 9 : 6) + 20 * rnd(id), r = R * (sunk > 0.3 ? 0.95 : 0.80) + 1; if (sunk < 0.3 && nose(a) < 48) continue; const p = [X + Math.cos(a * RAD) * r, 0, Z + Math.sin(a * RAD) * r]; strip(n + '_mist', `${n}_mist_${i + 1}`, [p[0] + Math.cos(a * RAD) * 5, 2.6 + 2 * rnd(id + 3), p[2] + Math.sin(a * RAD) * 5], [p[0], 0.1, p[2]], [Math.cos(a * RAD), 0.4, Math.sin(a * RAD)], Math.round(5 + R * 0.22), smoke(0.14)); }
    // La cara: dos huecos más negros que él, con el borde apenas marcado
    const ew = Math.max(2, Math.round(R * 0.26)), eh = Math.max(3, Math.round(R * 0.36)), ex = R * 0.36, ey = C[1] + R * (sunk > 0.3 ? 0.42 : 0.16), ez = Z - R * (sunk > 0.3 ? FRONT - 0.04 : FRONT);
    for (const [side, d] of [['right', 1], ['left', -1]]) {
        const b = `${n}_${side}_eye`, p = [X + d * ex, ey, ez];
        m.bone(b, n + '_face', p, [0, -d * 18, 0]);
        if (mid) { flat(b, b + '_rim_1', [p[0], p[1], p[2] + 0.5], [ew + 2, eh, 3], 'rim', { i: -0.3 }); flat(b, b + '_rim_2', [p[0], p[1], p[2] + 0.5], [ew, eh + 2, 3], 'rim', { i: -0.3 }); }
        flat(b, b + '_1', [p[0], p[1], p[2] + 0.5], [ew, eh, 3], 'void'); if (mid) flat(b, b + '_2', [p[0], p[1], p[2] + 0.5], [ew + 1, eh - 2, 3], 'void', { i: 0.05 });
        // La luz del fondo del ojo: de pie va escondida detrás; las animaciones la sacan
        m.bone(b + '_glint', b, [p[0], p[1], p[2] + IN]);
        const g = Math.max(1, Math.round(R * 0.1)); flat(b + '_glint', b + '_glint', [p[0], p[1], p[2] + IN], [g, g, 1], 'glow', { i: -0.1 });
    }
    const my = ey - eh * 0.5 - R * 0.2, mw = Math.max(2, Math.round(R * 0.34));
    m.bone(n + '_mouth', n + '_face', [X, my, ez + R * 0.5]); // la boca, igual: metida dentro hasta que concede
    if (mid) flat(n + '_mouth', n + '_mouth_rim', [X, my, ez + R * 0.5 + 0.5], [mw + 2, Math.round(R * 0.16) + 2, 1], 'rim'); flat(n + '_mouth', n + '_mouth_1', [X, my, ez + R * 0.5], [mw, Math.max(1, Math.round(R * 0.16)), 1], 'void');
    // Bracitos y patitas
    const aw = Math.max(2, Math.round(R * 0.24)), al = Math.max(3, Math.round(R * 0.62));
    for (const [side, d] of [['right', 1], ['left', -1]]) {
        const b = `${n}_${side}_arm`, p = [X + d * R * 0.86, C[1] - R * (sunk > 0.3 ? -0.05 : 0.12), Z - R * 0.42];
        m.bone(b, n + '_body', p, [-24, 0, d * 58]);
        m.box(b, b, [p[0] - aw / 2, p[1] - al, p[2] - aw / 2], [aw, al, aw], 'hair', { sheet: 'limb', opt: { shade: -0.18, share: 1, flow: 'down', tip: 2 } });
        if (sunk < 0.3) { const g = `${n}_${side}_leg`, f = [X + d * R * 0.42, y0 + Math.max(2, Math.round(R * 0.2)), Z - R * 0.76], h = Math.max(2, Math.round(R * 0.2)), w = Math.max(2, Math.round(R * 0.3)); m.bone(g, n + '_lean', f); m.box(g, g, [f[0] - w / 2, y0 + 0.05, f[2] - w * 0.9], [w, h, Math.round(w * 1.4)], 'hair', { sheet: 'limb', opt: { shade: -0.10, share: 1, flow: 'z', tip: 1 } }); }
    }
});
const used = m.pack([/^fur$/, /^limb$/, /^light$/]);
require('./ai_mueve')(m, { BLOBS, TOP, IN });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
