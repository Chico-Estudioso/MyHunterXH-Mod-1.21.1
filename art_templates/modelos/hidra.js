// La Hidra suelta: rencorosa, lleva la cuenta de cada golpe. Un cuerpo bajo y ancho de pantano, patas cortas y palmeadas, cola de tritón y cinco cuellos en
// abanico. Dos salen del mismo muñón cicatrizado: donde le cortaron una, le crecieron dos. La de en medio manda; la d es la más joven, y aún no tiene cuernos.
// Los cuellos se modelan derechos hacia delante: la postura sale de los rumbos (serpiente.js).
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const s = require('./serpiente');
const m = new Model('hidra', [192, 160]);
const HIDE = (shade, o = {}) => ({ shade, big: 1.4, ...o });

// ── Tronco: ancho y bajo, con el lomo cubierto de placas ─────────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 11.5, 0]);
m.box('body', 'barrel', [-6, 5.4, -5], [12, 9, 11], 'scale', { i: 0.1, opt: HIDE(-0.34) });
m.plate('body', 'belly', [-4, 4.8, -5], [8, 1, 10], 'scales', { i: 0.1, opt: { soft: 0.4, shade: -0.02 } });
m.bone('chest', 'body', [0, 11.5, -3]);
m.box('chest', 'ribs', [-7, 5, -12], [14, 10, 9], 'scale', { opt: HIDE(-0.32) });
m.box('chest', 'withers', [-5, 13.4, -11.4], [10, 3, 8], 'scale', { r: [10, 0, 0], o: [0, 14, -7], i: 0.05, opt: HIDE(-0.26) });
m.box('chest', 'brisket', [-4, 5.4, -13], [8, 7, 3], 'scales', { r: [-10, 0, 0], o: [0, 8, -11], opt: { soft: 0.4, shade: -0.06 } });
m.bone('hips', 'body', [0, 11.5, 4]);
m.box('hips', 'loin', [-5.5, 5.8, 4.4], [11, 8, 8], 'scale', { r: [5, 0, 0], o: [0, 11, 4], i: 0.05, opt: HIDE(-0.34) });
// Las placas: una fila en medio y otra a cada lado, como tejas
[['chest', -6.6, 16.4, 6], ['body', -1.6, 14.8, 6], ['body', 3, 14.4, 6], ['hips', 7.4, 13.8, 5]].forEach(([bone, z, y, w], i) => {
    m.box(bone, `scute_${i + 1}`, [-w / 2, y - 0.6, z - 2.5], [w, 2, 6], 'beak', { r: [-14, 0, 0], o: [0, y, z - 2], i: 0.05, opt: { shade: -0.3 - i * 0.02 } });
    m.box(bone, `right_scute_${i + 1}`, [w / 2 - 0.6, y - 1.8, z - 2], [4, 2, 5], 'beak', { r: [-12, 0, -30], o: [w / 2, y - 0.4, z - 2], i: 0, opt: { shade: -0.38 - i * 0.02 } });
});
// El muñón: ancho, más claro, con el borde de la cicatriz
m.box('chest', 'stump', [-8, 9.6, -13], [6, 6, 5], 'scales', { r: [0, 24, 10], o: [-5, 12.4, -10], i: 0, opt: { soft: 0.3, shade: 0 } });
m.box('chest', 'stump_ring', [-8, 9.6, -13.4], [6, 6, 1], 'beak', { r: [0, 24, 10], o: [-5, 12.4, -10], i: 0.4, opt: { shade: 0.06 } });

// ── Los cinco cuellos ────────────────────────────────────────────────────────
// El último rumbo es el de la cabeza. big: la que manda; young: la joven.
const NECKS = {
    '': { at: [0, 14.6, -8.4], len: 7, thick: [7, 6, 5, 5], rest: [[72, 0], [102, 0], [82, 0], [24, 0], [-8, 0]], big: true },
    _a: { at: [4.2, 13.4, -9.6], len: 5, thick: [5, 5, 4, 4], rest: [[26, 42], [62, 38], [66, 24], [12, 6], [-12, 0]] },
    _b: { at: [-4.6, 13.2, -10], len: 5, thick: [5, 4, 4, 4], rest: [[40, -34], [84, -46], [76, -44], [26, -28], [-2, -16]] },
    _c: { at: [5.4, 10.2, -9.8], len: 5, thick: [5, 5, 4, 4], rest: [[4, 66], [28, 64], [46, 46], [8, 22], [-12, 12]] },
    _d: { at: [-5.6, 11, -10], len: 4, thick: [4, 4, 3, 3], rest: [[8, -72], [40, -70], [54, -46], [8, -16], [-14, -8]], young: true },
};
for (const [k, n] of Object.entries(NECKS)) {
    const [x] = n.at, hue = n.young ? 0.12 : k === '_b' ? 0.04 : 0;
    const neck = s.build(m, { name: 'neck' + k, parent: 'chest', from: n.at, sign: -1, len: n.len, rest: n.rest.slice(0, -1), draw: (i, bone, [, y, z], L) => {
        const t = n.thick[i];
        m.box(bone, bone, [x - t / 2, y - t / 2, z - L - 1.2], [t, t, L + 3], 'scale', { i: i % 2 ? 0 : 0.1, sheet: 'neck' + k, opt: HIDE(-0.34 + hue + i * 0.03) });
        m.plate(bone, bone + '_belly', [x - (t - 2) / 2, y - t / 2 - 0.5, z - L - 0.6], [t - 2, 1, L + 1], 'scales', { i: 0.04, sheet: 'neck' + k, opt: { soft: 0.4, shade: hue } });
        m.plate(bone, bone + '_fin', [x - 0.5, y + t / 2 - 0.6, z - L], [1, n.big ? 4 : 3, L], 'skin', { r: [n.big ? 10 : 8, 0, 0], o: [x, y + t / 2, z - L], sheet: 'neck' + k, opt: { flow: 'z', shade: 0.1 - (i % 2) * 0.1 } });
    } });
    // La cabeza de víbora: ancha por detrás, por las bolsas del veneno, y chata por delante
    const y = n.at[1], z = neck.end[2], B = n.big ? 1 : 0, turn = s.angles(-1, n.rest)[4].map(v => Math.round(v * 1000) / 1000);
    const head = 'head' + k, box = (name, from, size, mat, o = {}) => m.box(head, name + k, [x + from[0], y + from[1], z + from[2]], size, mat, { ...o, o: o.o && [x + o.o[0], y + o.o[1], z + o.o[2]] });
    m.bone(head, neck.last, neck.end, turn);
    box('skull', [-2.5 - B * 0.5, -1.8, -5], [5 + B, 4, 6], 'scale', { i: n.young ? -0.1 : 0.1, opt: HIDE(-0.04 + hue * 0.5) });
    box('snout', [-1.5 - B * 0.5, -1.6, -9.6], [3 + B, 3, 5], 'scale', { r: [-7, 0, 0], o: [0, 1, -4.6], i: 0.1, opt: HIDE(0.04 + hue * 0.5) });
    box('gullet', [-1, -1.9, -8.6], [2, 1, 6], 'gem', { i: 0.05, opt: { glow: 1 } }); // lo que se ve al abrir la boca
    for (const e of [1, -1]) {
        const j = e > 0 ? 1 : 2, w = 2.5 + B * 0.5;
        box(`gland_${j}`, [e * (w + 0.2) - 1, -1.7, -3.4], [2, 3, 4], 'scale', { r: [0, e * 16, e * 8], o: [e * w, 0, 0], i: 0, opt: HIDE(-0.1 + hue * 0.5) });
        if (!n.young) box(`brow_${j}`, [e * (w - 0.6) - 1, 1.6, -5.6], [2, 1, 5 + B], 'beak', { r: [-14, e * -10, e * -10], o: [e * w, 2, -3], i: 0.1, opt: { shade: -0.3 } });
        if (!(k === '_a' && e < 0)) box(`fang_${j}`, [e * (0.9 + B * 0.4) - 0.5, -4.4, -9], [1, 3, 1], 'beak', { r: [-7, 0, 0], o: [0, 1, -4.6], i: 0, opt: { shade: 0.34, tip: 1, flow: 'down' } });
        // Las aletas de la nuca: se abren cuando se enfada
        const fin = `frill${k}_${j}`, at = [x + e * w, y + 0.6, z - 1.4];
        m.bone(fin, head, at);
        (B ? [[34, 6, 5], [4, 7, 4], [-24, 5, 3]] : n.young ? [[6, 4, 4]] : [[20, 5, 4], [-14, 4, 3]]).forEach(([up, len, h], i) =>
            m.plate(fin, `${fin}_${i + 1}`, [at[0] - 0.5, at[1] - h / 2, at[2]], [1, h, len], 'skin', { r: [-up, e * 40, 0], o: at, i: 0.04, opt: { flow: 'z', shade: 0.16 - (i % 2) * 0.1 } }));
        m.plate(fin, `${fin}_spine`, [at[0] - 0.5, at[1] - 0.5, at[2]], [1, 1, B ? 8 : n.young ? 5 : 6], 'beak', { r: [-14, e * 40, 0], o: at, i: 0.12, opt: { shade: -0.2, tip: 1 } });
    }
    if (B) [[0, 5, 34], [1.6, 4, 28], [-1.6, 4, 28]].forEach(([dx, len, up], i) => box(`horn_${i + 1}`, [dx - 0.5, 1.6, -2], [1, 1, len], 'beak', { r: [-up, dx * 9, 0], o: [dx, 2, -2], i: 0.25, opt: { shade: -0.26, tip: 1 } }));
    const jaw = 'jaw' + k;
    m.bone(jaw, head, [x, y - 1.6, z - 1.6]);
    m.box(jaw, jaw, [x - 1.5 - B * 0.5, y - 3.3, z - 9.2], [3 + B, 1, 8], 'scales', { r: [3, 0, 0], o: [x, y - 2.4, z - 1.6], i: 0.2, opt: { soft: 0.4, shade: -0.02 + hue } });
}

// ── Patas cortas, abiertas hacia fuera, y pies palmeados ─────────────────────
const foot = (bone, n, x, z) => {
    m.box(bone, n + '_palm', [x - 2.5, 0, z - 2.6], [5, 2, 5], 'scale', { i: 0.1, opt: HIDE(-0.24) });
    m.plate(bone, n + '_web', [x - 3, 0.2, z - 5.6], [6, 1, 4], 'skin', { i: -0.05, opt: { flow: 'z', shade: 0 } });
    [-1, 0, 1].forEach((e, i) => {
        m.box(bone, `${n}_toe_${i + 1}`, [x + e * 2 - 0.5, 0.2, z - 5.6], [1, 1, 4], 'scale', { r: [0, -e * 14, 0], o: [x + e * 1.6, 1, z - 2], i: 0.28, opt: HIDE(-0.2) });
        m.box(bone, `${n}_claw_${i + 1}`, [x + e * 2 - 0.5, 0.1, z - 7.4], [1, 1, 2], 'beak', { r: [0, -e * 14, 0], o: [x + e * 1.6, 1, z - 2], i: 0.08, opt: { shade: -0.3, tip: 1 } });
    });
};
const FX = 8, FZ = -7;
m.bone('front_right_leg', 'chest', [FX - 1.4, 11.6, FZ]);
m.box('front_right_leg', 'front_right_shoulder', [FX - 3, 5.4, FZ - 4.2], [5, 7, 6], 'scale', { r: [-14, 0, 12], o: [FX - 1, 11.6, FZ], i: 0.1, opt: HIDE(-0.26) });
m.box('front_right_leg', 'front_right_plate', [FX + 0.6, 7.4, FZ - 3.6], [2, 5, 5], 'beak', { r: [-14, 0, 2], o: [FX, 11.6, FZ], i: 0, opt: { shade: -0.36 } });
m.bone('front_right_shin', 'front_right_leg', [FX, 6.4, FZ - 2]);
m.box('front_right_shin', 'front_right_cannon', [FX - 2, 1.4, FZ - 2.6], [4, 6, 4], 'scale', { r: [16, 0, 0], o: [FX, 4, FZ - 1], i: 0, opt: HIDE(-0.28) });
m.plate('front_right_shin', 'front_right_fin', [FX - 0.5, 2.6, FZ + 0.6], [1, 4, 3], 'skin', { r: [14, 0, 0], o: [FX, 4, FZ], opt: { flow: 'z', shade: -0.04 } });
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.2, FZ]);
foot('front_right_hoof', 'front_right', FX, FZ);
const BX = 6.8, BZ = 8.6;
m.bone('back_right_leg', 'hips', [BX - 1.4, 11.6, BZ - 0.6]);
m.box('back_right_leg', 'back_right_thigh', [BX - 3, 5.6, BZ - 5], [5, 8, 7], 'scale', { r: [-10, 0, 10], o: [BX - 1, 11.6, BZ], i: 0.1, opt: HIDE(-0.26) });
m.box('back_right_leg', 'back_right_plate', [BX + 0.8, 8, BZ - 4], [2, 5, 5], 'beak', { r: [-10, 0, 0], o: [BX, 11.6, BZ], i: 0, opt: { shade: -0.38 } });
m.bone('back_right_shin', 'back_right_leg', [BX, 7.2, BZ - 3]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 2, 3, BZ - 3.6], [4, 5, 5], 'scale', { r: [-28, 0, 0], o: [BX, 6.6, BZ - 2.4], i: -0.05, opt: HIDE(-0.28) });
m.bone('back_right_foot', 'back_right_shin', [BX, 4.6, BZ + 1]);
m.box('back_right_foot', 'back_right_cannon', [BX - 1.5, 1.4, BZ - 0.8], [3, 4, 3], 'scale', { i: 0.15, opt: HIDE(-0.28) });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.2, BZ + 0.4]);
foot('back_right_hoof', 'back_right', BX, BZ + 0.4);

// ── Cola de tritón: gruesa en la raíz, con una vela por arriba y otra por abajo ─
const TAIL = [[-18, 0], [-15, 0], [-4, 8], [3, 14], [6, 8], [9, -8], [12, -20]], THICK = [7, 6, 5, 4, 4, 3, 2], LONG = [6, 6, 6, 6, 5, 5, 5];
const tail = s.build(m, { name: 'tail', parent: 'hips', from: [0, 10.8, 11.6], sign: 1, len: i => LONG[i], rest: TAIL, draw: (i, bone, [, y, z], L) => {
    const t = THICK[i];
    m.box(bone, bone, [-t / 2, y - t / 2, z - 1.4], [t, t, L + 3], 'scale', { i: i % 2 ? 0 : 0.1, sheet: 'tail', opt: HIDE(-0.32 - i * 0.01) });
    m.plate(bone, bone + '_sail', [-0.5, y + t / 2 - 0.5, z - 0.4], [1, [2, 3, 5, 6, 7, 6, 4][i], L + 1], 'skin', { r: [-7, 0, 0], o: [0, y + t / 2, z], sheet: 'tail', opt: { flow: 'z', shade: 0.1 - (i % 2) * 0.1 } });
    if (i > 2) m.plate(bone, bone + '_keel', [-0.5, y - t / 2 - [2, 3, 3, 3][i - 3] + 0.6, z - 0.4], [1, [2, 3, 3, 3][i - 3], L + 1], 'skin', { r: [5, 0, 0], o: [0, y - t / 2, z], sheet: 'tail', opt: { flow: 'z', shade: -0.08 + (i % 2) * 0.06 } });
} });
m.plate(tail.last, 'tail_tip', [-0.5, 10.8 - 2.5, tail.end[2] - 0.6], [1, 5, 6], 'skin', { r: [0, 0, 0], sheet: 'tail', opt: { flow: 'z', shade: 0.06 } });
m.mirror();

m.locator('head', 'parte_eye', [0, 14.6, -45]);
m.locator('head', 'parte_fang', [1.4, 11.6, -45]);
m.locator('chest', 'parte_core', [0, 10, -10]);
m.locator('body', 'parte_scale', [0, 15.6, 0]);
m.locator('front_right_hoof', 'parte_claw', [FX, 0.6, -13]);

const used = m.pack([/^(body|chest|hips)$/, /^(neck|head|jaw|frill_\d)$/, /^(neck|head|jaw|frill)_a/, /^(neck|head|jaw|frill)_b/, /^(neck|head|jaw|frill)_c/, /^(neck|head|jaw|frill)_d/, /^tail/, /_right_(leg|shin|foot|hoof)$/, /_left_(leg|shin|foot|hoof)$/]);
require('./hidra_mueve')(m, { both, keys, ramp, wave }, s, Object.fromEntries(Object.entries(NECKS).map(([k, n]) => [k, n.rest])), TAIL);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
