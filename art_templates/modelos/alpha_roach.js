// La cucaracha de fuego, la alfa de la pradera: un horno con patas. Por fuera, laca negra y óxido; por las juntas le asoma la brasa. Debajo de los élitros lleva las alas, que arden,
// y el vientre va por anillos: lo sube por encima de la cabeza, como un alacrán, y escupe por ahí. Las antenas, dos mechas encendidas.
'use strict';
const { Model } = require('./taller');
const m = new Model('alpha_roach', [208, 192]);
m.paint = {
    shell: ['070405', '140a0b', '261214', '3e1e1c', '663630', 'ae7a6c'],
    wing: ['2a0a06', '561608', '8c2c0e', 'c25020', 'ee8a46', 'ffd09a'],
    edge: ['3a1e0e', '6a3a18', 'a06828', 'd09a4c', 'ecc888', 'fff0cc'],
    belly: ['241008', '4a2412', '7a4422', 'a86c3c', 'd29c68', 'f2cea0'],
    limb: ['0a0506', '1a0c0c', '301614', '4e2620', '7c4434', 'c48c74'],
    horn: ['0c0606', '20100c', '3a2018', '5e3a2a', '8c6248', 'c8a080'],
    dark: ['040202', '0a0404', '140806', '201008', '30180c', '482814'],
    film: ['8a2408', 'd0480c', 'ff7a20', 'ffb04a', 'ffe29a'],
    light: ['7a1804', 'cc3e08', 'fa6e10', 'ff9a2c', 'ffe08c'],
    glow: ['7a1804', 'cc3e08', 'fa6e10', 'ff9a2c', 'ffe08c'],
};
const RAD = Math.PI / 180, P = (paint, shade = 0, more = {}) => ({ paint, shade, ...more });
const at = (bone, name, mid, size, mat, paint, o = {}) => { const { shade, more = {}, sheet = paint, ...rest } = o; return m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { o: mid, sheet, ...rest, opt: P(paint, shade, more) }); };
const fire = (bone, name, from, size, shade = -0.1, o = {}) => m.box(bone, name, from, size, 'light', { sheet: 'light', ...o, opt: { glow: true, shade: shade - 0.22 } });
// Un arco de placas: la de arriba y dos por cada lado, cada vez más tumbadas. half: solo el lado derecho
const arch = (bone, name, { z, len, w, top, h, th = 2, pitch = 0, mat = 'husk', paint = 'shell', shade = 0, half = false, edge = 0, vein = 0, gap = 0 }) => {
    const p = [[0, top], [w * 0.42, top - h * 0.08], [w * 0.8, top - h * 0.42], [w, top - h]].map(([x, y]) => [x + gap, y]), more = vein ? { vein } : {}, y = top - h * 0.04 - th / 2, n = half ? name : 'right_' + name;
    if (half) at(bone, `${n}_top`, [(p[1][0] + gap) / 2, y, z], [Math.round(p[1][0] - gap), th, len], mat, paint, { r: [pitch, 0, 0], shade, more });
    else at(bone, `${name}_top`, [0, y, z], [Math.round(p[1][0] * 2), th, len], mat, paint, { r: [pitch, 0, 0], shade, more });
    [1, 2].forEach(i => {
        const [a, b] = [p[i], p[i + 1]], s = Math.hypot(b[0] - a[0], b[1] - a[1]), turn = Math.atan2(b[1] - a[1], b[0] - a[0]) / RAD, k = th / 2;
        const mid = [(a[0] + b[0]) / 2 + Math.sin(turn * RAD) * k, (a[1] + b[1]) / 2 - Math.cos(turn * RAD) * k, z];
        at(bone, `${n}_side_${i}`, mid, [Math.round(s) + 1, th, len], mat, paint, { r: [pitch * (1 - i * 0.3), 0, turn], i: -0.04 * i, shade: shade - 0.06 * i, more });
        if (i === 2 && edge) at(bone, `${n}_edge`, [b[0] + 0.1, b[1] + 0.2, z], [2, 1, len], mat, 'edge', { r: [pitch * 0.4, 0, turn * 0.7], i: -0.1, shade: -0.06 });
    });
};

// ── El tronco ────────────────────────────────────────────────────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 8, 0]);
at('body', 'sternum', [0, 7, -4], [10, 4, 16], 'husk', 'belly', { shade: -0.14 });
at('body', 'sternum_keel', [0, 4.8, -4], [5, 2, 13], 'husk', 'belly', { shade: -0.2 });
m.bone('glow', 'body', [0, 10, 0]);
fire('glow', 'glow_core', [-5, 8, -9], [10, 5, 15], -0.2);

// ── El escudo: la mitad de ella. De borde claro, con tres quillas y una grieta que arde ─
m.bone('thorax', 'body', [0, 10, -6]);
arch('thorax', 'shield_back', { z: -7.6, len: 6, w: 11.5, top: 18, h: 9, pitch: 3, edge: 1, vein: 5 });
arch('thorax', 'shield_mid', { z: -12.6, len: 6, w: 10.6, top: 17, h: 8.4, pitch: -14, edge: 1, shade: -0.06, vein: 5 });
arch('thorax', 'shield_front', { z: -16.8, len: 5, w: 8, top: 14.4, h: 6.6, pitch: -36, edge: 1, shade: 0.02, vein: 5 });
at('thorax', 'keel', [0, 18.3, -9], [2, 2, 8], 'husk', 'horn', { r: [-4, 0, 0], shade: 0.02 });
at('thorax', 'keel_front', [0, 16.6, -15.4], [2, 2, 6], 'husk', 'horn', { r: [-30, 0, 0], i: 0.1, shade: 0.06 });
at('thorax', 'right_hook', [11.4, 9.8, -5.4], [2, 2, 5], 'husk', 'edge', { r: [-8, 24, 0], shade: -0.06 });
at('thorax', 'right_hook_tip', [12.6, 9.4, -2.2], [1, 1, 3], 'husk', 'edge', { r: [-12, 32, 0], i: 0.15, shade: 0.06 });
// Entre el escudo y los élitros, la rendija por la que respira
fire('body', 'collar', [-4, 15, -5.4], [8, 2, 3], 0.05);
fire('body', 'right_collar', [3.4, 12.6, -5.2], [6, 2, 3], -0.02, { r: [0, 0, -34], o: [4, 15, -4] });

// ── La cabeza: mira al suelo, medio escondida bajo el escudo ─────────────────
const HY = 8.4, HZ = -15;
m.bone('head', 'thorax', [0, HY + 1.4, HZ + 1.6]);
at('head', 'skull', [0, HY, HZ - 2.6], [8, 6, 6], 'husk', 'shell', { r: [24, 0, 0], shade: -0.02, sheet: 'head' });
at('head', 'brow', [0, HY + 2.8, HZ - 4.2], [6, 2, 4], 'husk', 'horn', { r: [20, 0, 0], shade: 0, sheet: 'head' });
at('head', 'snout', [0, HY - 3.4, HZ - 3.4], [5, 3, 4], 'husk', 'limb', { r: [30, 0, 0], shade: -0.04, sheet: 'head' });
m.bone('eyes', 'head', [0, HY + 0.6, HZ - 3.6]);
at('head', 'right_orbit', [3.8, HY + 0.8, HZ - 3], [3, 5, 4], 'husk', 'horn', { r: [24, -18, -8], sheet: 'head', shade: -0.14 });
fire('eyes', 'right_eye', [3.1, HY - 0.8, HZ - 5.9], [3, 3, 3], -0.02, { r: [24, -18, -8], o: [3.8, HY + 0.8, HZ - 3], i: -0.1 });
m.bone('mouth', 'head', [0, HY - 4, HZ - 4.4]);
fire('mouth', 'ember', [-1, HY - 5.2, HZ - 5.2], [2, 2, 2], -0.05);
m.bone('right_mandible', 'head', [2.4, HY - 3.6, HZ - 4.6], [26, 0, 0]);
m.box('right_mandible', 'right_mandible', [1.6, HY - 4.8, HZ - 8.8], [2, 2, 5], 'husk', { r: [0, -18, 0], o: [2.6, HY - 3.8, HZ - 4.6], sheet: 'horn', opt: P('horn', 0.02) });
m.box('right_mandible', 'right_mandible_hook', [2.5, HY - 4.6, HZ - 12], [1, 2, 4], 'husk', { r: [0, 24, 0], o: [3.4, HY - 3.8, HZ - 8.4], i: 0.1, sheet: 'horn', opt: P('edge', 0) });
m.bone('right_palp', 'head', [1.4, HY - 4.6, HZ - 3.4], [30, -14, 0]);
m.box('right_palp', 'right_palp', [0.9, HY - 7.4, HZ - 3.9], [1, 3, 1], 'husk', { i: 0.05, sheet: 'limb', opt: P('limb', 0.04) });
// Las antenas: cuatro tramos que se curvan hacia atrás, con la punta encendida
let up = 'head', ax = 2.2, ay = HY + 3.4, az = HZ - 5.2;
[[30, -40, 0, 8], [22, -6, 0, 9], [20, 10, 0, 9], [18, 16, 0, 8]].forEach(([x, y, z, len], i) => {
    const b = `right_antenna_${i + 1}`;
    m.bone(b, up, [ax, ay, az], [x, y, z]);
    if (i < 3) m.box(b, b, [ax - 0.5, ay - 0.5, az - len], [1, 1, len + (i ? 1 : 0)], 'husk', { i: -0.06 * i, sheet: 'limb', opt: P('limb', 0.1 - i * 0.04) });
    else { m.box(b, b, [ax - 0.5, ay - 0.5, az - len + 2], [1, 1, len - 1], 'husk', { i: -0.18, sheet: 'limb', opt: P('horn', 0) }); fire(b, b + '_tip', [ax - 0.5, ay - 0.5, az - len], [1, 1, 2], 0.1, { i: 0.2 }); }
    az -= len; up = b;
});

// ── El vientre: cuatro anillos y la boquilla. Entre anillo y anillo se ve la brasa ─
m.bone('abdomen_1', 'body', [0, 9, 2]);
[[2, 6, 8.6, 13.2, 7.6], [8, 6, 8.4, 13, 7.4], [14, 5, 7.4, 12.4, 6.8], [19, 4, 5.8, 11.2, 5.6]].forEach(([z, len, w, top, h], i) => {
    const b = `abdomen_${i + 1}`;
    if (i) m.bone(b, `abdomen_${i}`, [0, 9, z - 0.5]);
    arch(b, b, { z: z + len / 2, len, w, top, h, th: 2, pitch: [0, 2, 5, 12][i], paint: 'shell', shade: 0.04 - i * 0.02, vein: 5 });
    at(b, b + '_belly', [0, top - h - 0.2, z + len / 2], [Math.round(w * 1.5), 2, len], 'husk', 'belly', { r: [[0, -3, -8, -16][i], 0, 0], shade: -0.06 });
    fire(b, b + '_ember', [-Math.round(w * 0.66), top - h + 0.6, z - 0.8], [Math.round(w * 0.66) * 2, Math.round(h * 0.72), len + 1], -0.14 + i * 0.06);
});
m.bone('nozzle', 'abdomen_4', [0, 8.6, 22.6]);
at('nozzle', 'nozzle', [0, 8.6, 24], [5, 4, 4], 'husk', 'horn', { shade: -0.04 });
fire('nozzle', 'nozzle_fire', [-1, 7.6, 24.4], [2, 2, 2], 0.12);
at('nozzle', 'right_cercus', [3, 9.4, 26], [1, 1, 6], 'husk', 'limb', { r: [-10, 26, 0], i: 0.1, shade: 0.04 });

// ── Los élitros y las alas de debajo ─────────────────────────────────────────
m.bone('right_elytron', 'body', [1.6, 15, -4.6]);
[[-1.6, 7, 10.4, 16.4, 8.4, 0], [5, 7, 10.8, 16.4, 8.6, 2], [11.4, 7, 10, 15.9, 8, 7], [16.8, 5, 7.6, 14.8, 6.4, 17]].forEach(([z, len, w, top, h, pitch], i) => arch('right_elytron', `right_case_${i + 1}`, { z, len, w, top, h, pitch, paint: 'wing', shade: (i % 2 ? -0.08 : 0) - i * 0.02, half: true, gap: 0.7, edge: i < 3 ? 1 : 0 }));
fire('body', 'seam', [-1, 14.2, -4], [2, 2, 20], 0.05);
[[-0.6, 4], [3.8, 5], [8.2, 4]].forEach(([z, len], i) => fire('right_elytron', `right_vent_${i + 1}`, [6.9, 13.7, z], [1, 1, len], 0.08, { r: [0, -24, -30], o: [7.4, 14.2, z + len / 2], i: 0.1 }));
at('right_elytron', 'right_case_suture', [1.5, 16.5, 5], [1, 1, 20], 'husk', 'horn', { r: [3, 0, 0], shade: 0.02 });
m.bone('right_wing', 'body', [1.6, 14, -3.6]);
m.plate('right_wing', 'right_wing_1', [0.6, 13.2, -3.6], [6, 1, 12], 'skin', { sheet: 'film', opt: { paint: 'film', glow: true, shade: 0.02, flow: 'z' } });
m.plate('right_wing', 'right_wing_2', [1, 13.4, 7.6], [5, 1, 9], 'skin', { r: [3, 4, 0], sheet: 'film', opt: { paint: 'film', glow: true, shade: 0.1, flow: 'z' } });

// ── Las patas: seis, con espinas. Las de delante, para agarrar ───────────────
const legs = require('./muchas_patas')(m, 'body');
[[[5, 7, -9.4], [15.5, -20], [3, 9, 13]], [[5.4, 7, -3], [20.5, -2.5], [3, 10, 14]], [[5, 7, 3.4], [18.5, 16.5], [3, 11, 16]]].forEach(([hip, foot, parts], i) => legs.leg(`right_leg_${i + 1}`, { hip, foot, parts }, ({ coxa, femur, tibia, tip }) => {
    const n = `right_leg_${i + 1}`, [, f, t] = parts, o = { sheet: 'limb' };
    at(n, n + '_coxa', [coxa[0] + 1, coxa[1], coxa[2]], [5, 4, 4], 'husk', 'limb', { shade: -0.12 });
    at(n + '_femur', n + '_femur', [femur[0] + f / 2, femur[1] + 0.3, femur[2]], [f + 1, 4, 3], 'husk', 'limb', { shade: 0 });
    at(n + '_femur', n + '_plate', [femur[0] + f / 2 + 0.5, femur[1] + 2.4, femur[2]], [f - 2, 1, 2], 'husk', 'wing', { i: 0.1, shade: 0 });
    at(n + '_tibia', n + '_knee', [tibia[0] + 0.3, tibia[1], tibia[2]], [3, 3, 3], 'husk', 'horn', { i: 0.25, shade: -0.04 });
    at(n + '_tibia', n + '_tibia', [tibia[0] + t * 0.36, tibia[1], tibia[2]], [Math.round(t * 0.7), 2, 2], 'husk', 'limb', { i: 0.15, shade: 0.02 });
    [0.28, 0.5, 0.7].forEach((k, j) => [1, -1].forEach(q => m.box(n + '_tibia', `${n}_spine_${j * 2 + (q > 0 ? 1 : 2)}`, [tibia[0] + t * k, tibia[1] - 0.5, tibia[2] - 0.5], [3, 1, 1], 'husk', { r: [0, q * 52, 0], o: [tibia[0] + t * k, tibia[1], tibia[2]], i: -0.06 * j, sheet: 'edge', opt: P('edge', 0.02, { share: 2 }) })));
    at(n + '_tibia', n + '_tarsus', [tibia[0] + t * 0.82, tibia[1], tibia[2]], [Math.round(t * 0.36), 1, 1], 'husk', 'horn', { i: 0.2, shade: 0.02 });
    [1, -1].forEach(q => m.box(n + '_tibia', `${n}_hook_${q > 0 ? 1 : 2}`, [tip[0] - 1.6, tip[1] - 0.5, tip[2] - 0.5], [2, 1, 1], 'husk', { r: [0, q * 30, 0], o: [tip[0] - 1.6, tip[1], tip[2]], i: -0.1, sheet: 'edge', opt: P('edge', 0.1, { share: 2 }) }));
}));
m.mirror();

m.locator('right_elytron', 'parte_shell', [6, 17, 5]);
m.locator('right_leg_1_tibia', 'parte_claw', [5 + 3 + 9 + 11, 7, -9.4]);
m.locator('abdomen_3', 'parte_gland', [0, 9, 17]);
m.locator('head', 'parte_eye', [5.4, HY + 0.6, HZ - 4.4]);
m.locator('glow', 'parte_core', [0, 10, -1]);

const used = m.pack([/^(shell|head)$/, /^wing$/, /^(light|film)$/, /^limb$/, /^(edge|horn|belly|dark)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./alpha_roach_mueve')(m, legs);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
