// El gusano reptante, la alfa del altiplano: está hecho de la misma piedra que pisa, en capas, y con el ámbar que se le ha ido quedando dentro. Anda con las costillas, que le asoman a los
// lados. No tiene ojos. La cabeza son cuatro pétalos de piedra: cerrados, un taladro; abiertos, una flor de encías con todos los colmillos mirando hacia dentro.
'use strict';
const { Model } = require('./taller');
const m = new Model('alpha_worm', [256, 224]);
m.paint = {
    sand: ['6a4826', '87602f', 'a37c42', 'bf985a', 'd8b578', 'f2d8a4'],
    dune: ['4e2e18', '683f22', '82532f', '9b6a40', 'b68657', 'd6ac7e'],
    hide: ['1c110a', '362213', '54371e', '755030', '9c724a', 'c8a278'],
    belly: ['4a3420', '725434', '9c7a50', 'c2a274', 'e0c89c', 'f8ecd0'],
    bone: ['4a4434', '7c735a', 'aaa080', 'cec6a4', 'e8e2c8', 'fbf8ea'],
    gum: ['300a12', '5a1822', '8c3038', 'b85652', 'dc8c80', 'f8c8b8'],
    dark: ['080404', '120a08', '1e100c', '2e1a12', '44281c', '64402c'],
    light: ['6a3408', 'b06a10', 'eea428', 'ffd060', 'fff2b8'],
    glow: ['6a3408', 'b06a10', 'eea428', 'ffd060', 'fff2b8'],
};
const P = (paint, shade = 0, more = {}) => ({ paint, shade, ...more });
const at = (bone, name, mid, size, mat, paint, o = {}) => { const { shade, more = {}, sheet = paint, ...rest } = o; return m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { o: mid, sheet, ...rest, opt: P(paint, shade, more) }); };
const glow = (bone, name, mid, size, shade = -0.1, o = {}) => m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, 'light', { o: mid, sheet: 'light', ...o, opt: { glow: true, shade } });

// ── El cuerpo: doce tramos, de la cola a la cabeza, en S y con el cuello en alto. La cola nace en el centro: si no, lo de un lado no casaría con lo del otro ─
const THICK = [4, 6, 8, 10, 11, 12, 13, 14, 14, 13, 12, 12], lens = [5, 6, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7];
const W = require('./reptar')({ lens, look: [-6, 0], rest: [[0, 2.9, 33], [10, 3.6, 31], [15, 4.7, 23], [8, 5.8, 15], [-4, 6.5, 13], [-12, 6.8, 5], [-7, 7.6, -4], [-1, 12, -8], [0, 17, -13], [0, 19, -19]] });
const [X, Y, Z] = W.from;
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', W.from);
const CRYSTALS = { 4: [[0.6, 2, 5, -10, 12]], 5: [[-1.4, 2, 6, -16, -14], [2, 2, 4, 8, 20]], 6: [[0.4, 3, 8, -18, 6], [-3, 2, 5, 4, -28]], 7: [[1.6, 3, 9, -12, 16], [-2.4, 2, 7, -22, -20]], 8: [[-0.8, 3, 8, -20, -8], [3, 2, 5, 2, 26]], 9: [[0.8, 2, 7, -14, 10], [-2.6, 2, 4, -4, -24]], 10: [[-0.4, 2, 5, -18, -6]] };
const { end } = W.build(m, 'body', (i, b, [x, y, z], L) => {
    const T = THICK[i], mid = z - L / 2, H = Math.max(3, Math.round(T * 0.84)), low = y - H / 2;
    at(b, b + '_core', [x, y, mid], [T, H, L + 2], 'husk', 'hide', { i: -0.05 * (i % 2), shade: -0.06 });
    if (i < 2) return;
    const wide = Math.round(T * 0.72), half = Math.max(3, Math.round(T * 0.5)), paint = i % 3 === 1 ? 'dune' : 'sand', lift = -7 - (i % 2) * 2;
    at(b, b + '_back', [x, y + H / 2 + 0.3, mid + 0.5], [wide, 2, L + 2], 'rock', paint, { r: [lift, 0, 0], shade: (i % 2) * 0.05 });
    at(b, `right_${b}_slab`, [x + T * 0.43, y + H * 0.3, mid + 0.5], [half, 2, L + 1], 'rock', paint, { r: [lift * 0.6, 0, -48], shade: -0.05 + (i % 2) * 0.05 });
    at(b, `right_${b}_flank`, [x + T / 2 + 0.2, y - H * 0.12, mid + 0.4], [2, Math.round(H * 0.5), L], 'rock', paint, { r: [0, 0, 8], shade: -0.1 });
    at(b, b + '_belly', [x, low + 0.4, mid], [Math.round(T * 0.8), 2, L + 1], 'husk', 'belly', { shade: -0.06 - (i % 2) * 0.05 });
    (CRYSTALS[i] || []).forEach(([dx, w, h, rx, rz], n) => {
        m.box(b, `${b}_amber_${n + 1}`, [x + dx - w / 2, y + H / 2 - 0.5, mid - w / 2], [w, h, w], 'light', { r: [rx, 20 * n, rz], o: [x + dx, y + H / 2, mid], sheet: 'light', opt: { paint: 'light', glow: true, shade: -0.16 - n * 0.06 } });
    });
    if (i < 3) return;
    // Las costillas: dos huesos curvados que salen del costado y se apoyan en el suelo
    const r = `right_rib_${i - 2}`, big = i > 4 && i < 10 ? 1 : 0, o = [x + T / 2 - 0.6, low + 3 + (i === 3 ? 1.6 : i === 4 || i === 7 || i === 8 ? 0.5 : 0), mid];
    m.bone(r, b, o);
    at(r, r, [o[0] + 2.4 + big * 0.5, o[1] + 0.3, mid], [5 + big, 2, 2], 'bone', 'bone', { r: [0, 0, 14], shade: -0.1, more: { share: 3 } });
    at(r, r + '_bend', [o[0] + 5.6 + big, o[1] - 0.4, mid], [3, 3, 2], 'bone', 'bone', { r: [0, 0, -42], i: 0.06, shade: -0.02, more: { share: 3 } });
    at(r, r + '_tip', [o[0] + 6.8 + big, o[1] - 2.2, mid], [1, 4, 1], 'bone', 'bone', { r: [0, 0, 8], i: 0.25, shade: 0.06, more: { share: 3 } });
});
// La cola acaba en un cascabel de piedra y un aguijón
m.bone('rattle', 'seg_1', [X, Y, Z]);
[[5, 1.6], [4, 4.2], [3, 6.8]].forEach(([w, z], i) => at('rattle', `rattle_${i + 1}`, [X, Y, Z + z], [w, w, 3], 'rock', i % 2 ? 'dune' : 'sand', { r: [0, 0, 45 * (i % 2)], shade: 0.04 * i }));
at('rattle', 'sting', [X, Y + 0.4, Z + 9.8], [2, 2, 5], 'bone', 'bone', { r: [-16, 0, 0], i: -0.2, shade: 0.04 });

// ── La cabeza ────────────────────────────────────────────────────────────────
const [hx, hy, hz] = end;
m.bone('head', `seg_${lens.length}`, end, W.headRest().map(v => Math.round(v * 1000) / 1000));
at('head', 'collar', [hx, hy, hz - 2], [12, 11, 7], 'husk', 'hide', { shade: -0.04 });
[[0, 6, 0, 10], [0, -5.6, 0, 9]].forEach(([dx, dy, rz, w], i) => at('head', `collar_slab_${i + 1}`, [hx + dx, hy + dy, hz - 2.4], [w, 2, 6], 'rock', i ? 'belly' : 'dune', { r: [i ? 6 : -8, 0, rz], shade: 0 }));
at('head', 'right_collar_slab', [hx + 6.2, hy + 0.4, hz - 2.4], [2, 9, 6], 'rock', 'dune', { r: [0, 8, 0], shade: -0.03 });
at('head', 'right_collar_corner', [hx + 5, hy + 4.8, hz - 2.2], [5, 2, 6], 'rock', 'sand', { r: [-4, 4, -45], shade: 0.02 });
at('head', 'right_collar_corner_low', [hx + 4.8, hy - 4.4, hz - 2.2], [5, 2, 6], 'rock', 'sand', { r: [4, 4, 45], shade: -0.08 });
m.bone('right_sac', 'head', [hx + 6.6, hy - 2.6, hz + 0.6]);
glow('right_sac', 'right_sac', [hx + 6.8, hy - 2.6, hz + 0.4], [3, 4, 4], -0.14, { r: [0, 0, 20] });
m.bone('throat', 'head', [hx, hy, hz - 5]);
at('throat', 'gullet', [hx, hy, hz - 5.6], [9, 9, 1], 'maw', 'gum', { shade: -0.16 });
glow('throat', 'throat', [hx, hy, hz - 5.9], [5, 5, 1], 0);
// Los cuatro pétalos. Se dibujan igual, cada uno hacia su lado: u, hacia fuera; v, a lo ancho
m.bone('drill', 'head', [hx, hy, hz - 5]);
const petal = (name, dir, axis) => {
    const k = axis === 1 ? dir : 1, put = (u, v, z) => axis ? [hx + v, hy + u * k, hz + z] : [hx + u, hy + v, hz + z], dims = (u, v, z) => axis ? [v, u, z] : [u, v, z], lean = a => axis ? [-a * k, 0, 0] : [0, a, 0]; // lean: la punta hacia el centro
    const tilt = (a, side) => axis ? [-a * k, -side, 0] : [side, a, 0];
    m.bone(name, 'drill', put(5, 0, -5), lean(7));
    at(name, name + '_base', put(5.2, 0, -8), dims(3, 9, 7), 'rock', 'sand', { r: lean(2), shade: 0 });
    at(name, name + '_ridge', put(6.6, 0, -8.4), dims(2, 4, 6), 'rock', 'dune', { r: lean(5), shade: 0.06 });
    at(name, name + '_mid', put(4.4, 0, -13.4), dims(3, 7, 6), 'rock', 'dune', { r: lean(10), shade: -0.02 });
    at(name, name + '_point', put(3, 0, -17.8), dims(3, 4, 5), 'rock', 'sand', { r: lean(18), shade: 0.03 });
    at(name, name + '_gum', put(3.5, 0, -10.6), dims(1, 7, 10), 'maw', 'gum', { r: lean(5), shade: 0 });
    at(name, name + '_gum_tip', put(2, 0, -16.6), dims(1, 4, 4), 'maw', 'gum', { r: lean(16), shade: 0.05 });
    // El colmillo de la punta, curvado hacia dentro, que es el que se lleva quien lo caza; y cuatro más por dentro
    at(name, name + '_fang', put(2.1, 0, -21), dims(2, 2, 5), 'bone', 'bone', { r: lean(12), shade: 0.02, more: { share: 2 } });
    at(name, name + '_fang_tip', put(1.1, 0, -24), dims(1, 1, 3), 'bone', 'bone', { r: lean(24), i: 0.1, shade: 0.12, more: { share: 2 } });
    [[2.2, -8.6, 3], [2.4, -12.6, 2], [-2.2, -8.6, 3], [-2.4, -12.6, 2]].forEach(([v, z, len], i) => at(name, `${name}_tooth_${i + 1}`, put(3 - len / 2, v, z), dims(len, 1, 1), 'bone', 'bone', { r: tilt(26, 0), i: 0.12, shade: 0.06, more: { share: 2 } }));
};
petal('petal_top', 1, 1); petal('petal_low', -1, 1); petal('right_petal', 1, 0);
// Por los lados, tres hoyos con los que nota los pasos
[[6.9, -7], [6.5, -10.4], [5.6, -13.6]].forEach(([u, z], i) => glow('right_petal', `right_pit_${i + 1}`, [hx + u - 0.2, hy + 2.6, hz + z], [1, 2, 2], -0.1 - i * 0.05, { r: [0, 8, 0], i: -0.1 * i }));
m.mirror();

m.locator('petal_top', 'parte_fang', [hx, hy + 2, hz - 22]);
m.locator('seg_9', 'parte_scale', [X, Y + 7, Z - 55]);
m.locator('right_sac', 'parte_gland', [hx + 8.4, hy - 2.6, hz + 0.4]);
m.locator('right_rib_5', 'parte_bone', [X + 12, Y - 4, Z - 48]);
m.locator('seg_8', 'parte_core', [X, Y, Z - 48]);

const used = m.pack([/^(sand|dune)$/, /^hide$/, /^light$/, /^(belly|gum|dark)$/, /^bone$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./alpha_worm_mueve')(m, W);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}. La cabeza nace en ${end.map(v => v.toFixed(1))} y queda en ${W.end.map(v => v.toFixed(1))}`);
