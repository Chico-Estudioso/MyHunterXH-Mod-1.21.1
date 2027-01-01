// La ancha de tres bocas, la primera bestia de la flauta: un tambor con patas que se toca a sí mismo. El cuerpo es el fuste, el lomo es el parche, y la cola, que acaba en maza,
// le da el compás. Muerde con el fuste, que se abre por delante, y con dos castañuelas que lleva en los hombros.
'use strict';
const { Model } = require('./taller'), F = require('./flauta'), serpiente = require('./serpiente');
const m = new Model('flute_drum', [224, 144]);
m.paint = F.paint({
    wood: ['14090c', '2e1318', '521f24', '7c3530', 'aa5c42', 'dc9a6c'],
    hide: ['0f0c14', '201a28', '352c40', '51455e', '776a82', 'aa9cb0'],
    drum: ['54402a', '86704a', 'b49c70', 'd6c294', 'eee2be', 'fdf8e4'],
    fur: ['2c2018', '54402e', '846a4c', 'b0946c', 'd6be94', 'f4e6c4'],
});
const P = (paint, shade = 0, more = {}) => ({ paint, shade, ...more }), RAD = Math.PI / 180;
const at = (bone, name, mid, size, mat, paint, o = {}) => { const { shade, more = {}, sheet = 'small', ...rest } = o; return m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { o: mid, sheet, ...rest, opt: P(paint, shade, more) }); };

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 13, 0]);
m.bone('chest', 'body', [0, 13, -5]);
m.bone('hips', 'body', [0, 13, 6]);

// ── El fuste: ocho caras de madera en tres alturas, más ancho por el medio. Cada cara en su hueso, dibujada como si mirase al frente ─
const MID = 13, LOW = 8, TOP = 20;
at('body', 'belly', [0, 7.6, 0.6], [13, 2, 13], 'skin', 'hide', { sheet: 'body', i: 0.1, shade: -0.16 });
at('body', 'belly_turned', [0, 7.5, 0.6], [12, 2, 12], 'skin', 'hide', { sheet: 'body', r: [0, 45, 0], shade: -0.18 });
// Por dentro está lleno, menos por delante: ahí va la boca
for (const [i, a] of [0, 45, -45, 90, -90].entries()) m.box('body', `core_${i + 1}`, [-4, 8.4, 0], [8, 12, 9], 'bark', { r: [0, a, 0], o: [0, 13, 0], i: -0.02 * i, sheet: 'body', opt: P('wood', -0.34, { share: 1 }) });
at('body', 'brow', [0, 17.4, -6.2], [10, 6, 7], 'bark', 'wood', { sheet: 'body', shade: -0.34 });
const stave = (bone, angle, { front = false, half = false } = {}) => { // half: la del lado de la boca, que de ahí para dentro está abierta
    if (bone !== 'front_stave' && bone !== 'back_stave') m.bone(bone, 'body', [0, MID, 0], [0, -angle, 0]); else m.bone(bone, 'body', [0, MID, 0], [0, angle, 0]);
    const k = angle % 90 ? 0.05 : 0, odd = angle % 90 ? -0.05 : 0;
    if (half) {
        at(bone, bone + '_low', [2.4, 9.6, -8.9], [4, 4, 2], 'bark', 'wood', { sheet: 'wood', r: [-16, 0, 0], shade: -0.2 });
        at(bone, bone + '_mid', [2.4, 14, -9.7], [5, 7, 2], 'bark', 'wood', { sheet: 'wood', i: k, shade: -0.06 });
        at(bone, bone + '_high', [0, 16.4, -9.7], [9, 3, 2], 'bark', 'wood', { sheet: 'wood', shade: -0.04 });
        at(bone, bone + '_hoop', [2.4, 8.2, -9.9], [4, 2, 2], 'fibre', 'rope', { i: 0.2 + k, shade: -0.16, more: { along: 0 } });
    } else if (!front) {
        at(bone, bone + '_low', [0, 9.6, -8.9], [8, 4, 2], 'bark', 'wood', { sheet: 'wood', r: [-16, 0, 0], shade: -0.16 + odd });
        at(bone, bone + '_mid', [0, 14, -9.7], [9, 7, 2], 'bark', 'wood', { sheet: 'wood', i: k, shade: -0.02 + odd });
        // Las cuerdas que tensan el parche: en V, de la corona al aro de abajo
        for (const s of [1, -1]) m.box(bone, `${bone}_rope_${s > 0 ? 'a' : 'b'}`, [s * 2.2 - 0.5, 8.4, -11.5], [1, 11, 1], 'fibre', { r: [0, 0, s * -19], o: [s * 2.2, 14, -11], i: 0.15, sheet: 'small', opt: P('rope', -0.1 + 0.06 * s, { share: 3 }) });
        at(bone, bone + '_hoop', [0, 8.2, -9.9], [9, 2, 2], 'fibre', 'rope', { i: 0.2 + k, shade: -0.16, more: { along: 0, share: 2 } });
    } else at(bone, bone + '_mid', [0, 15.6, -9.7], [9, 4, 2], 'bark', 'wood', { sheet: 'wood', shade: 0 });
    at(bone, bone + '_top', [0, 18.3, -9.2], [8, 4, 2], 'bark', 'wood', { sheet: 'wood', r: [14, 0, 0], shade: 0.06 + odd });
    // La corona: el aro que sujeta el parche, con su latón y sus clavos, y el pelo de la piel que sobra
    at(bone, bone + '_rim', [0, 20.6, -9.3], [9, 2, 3], 'husk', 'wood', { i: 0.1 + k, shade: -0.16, more: { share: 2 } });
    at(bone, bone + '_band', [0, 20.5, -10.7], [8, 1, 1], 'copper', 'brass', { i: 0.15, more: { share: 2 } });
    for (const x of [-2.6, 0, 2.6]) m.flat(bone, `${bone}_nail_${x < 0 ? 1 : x ? 3 : 2}`, [x - 0.5, 21.6, -9.9], [1, 0.5, 1], 'husk', { sheet: 'small', opt: P('brass', 0.25) });
    if (front) return;
    const fringe = bone.replace('stave', 'fringe');
    m.bone(fringe, bone, [0, 20, -11]);
    m.plate(fringe, fringe, [-4.5, 16.4, -11.5], [9, 4, 1], 'hair', { r: [-10, 0, 0], o: [0, 20, -11], sheet: 'small', opt: P('fur', -0.06, { flow: 'down', tip: 1, torn: 'down', whole: true }) });
};
stave('front_stave', 0, { front: true });
for (const [i, a] of [45, 90, 135].entries()) stave(`right_stave_${i + 1}`, a, { half: !i });
stave('back_stave', 180);

// ── El parche: el lomo entero. Se hunde donde le dan y suelta un aro de luz ──
m.bone('skin', 'body', [0, 20.4, 0]);
for (const [i, a] of [0, 45, 90, 135].entries()) m.box('skin', `skin_${i + 1}`, [-8.5, 20, -3.5], [17, 1, 7], 'skin', { r: [0, a, 0], o: [0, 20.5, 0], i: 0.02 * i, sheet: 'skin', opt: P('drum', 0.14) });
at('skin', 'patch', [0, 21, 0], [9, 1, 9], 'skin', 'hide', { sheet: 'skin', i: -0.1, shade: -0.06 });
at('skin', 'patch_turned', [0, 21, 0], [9, 1, 9], 'skin', 'hide', { sheet: 'skin', r: [0, 45, 0], i: -0.14, shade: -0.06 });
m.bone('pulse', 'skin', [0, 21.9, 0]);
m.plate('pulse', 'pulse', [-8, 21.4, -8], [16, 1, 16], 'sonar', { sheet: 'skin', opt: { paint: 'light', glow: true, shade: -0.34, rings: [[0.84, 1], [0.66, 0.72]] } });

// ── Las clavijas: hueso, con su cuerda y su pomo. Las dos de delante son más largas: de lejos parecen cuernos ─
[[22.5, 1], [67.5, 0], [112.5, 0], [157.5, 0]].forEach(([a, big], i) => {
    const b = `right_peg_${i + 1}`, o = [Math.sin(a * RAD) * 9.9, 20.3, -Math.cos(a * RAD) * 9.9], [x, y, z] = o;
    m.bone(b, 'body', o, [big ? -20 : -15, -a, 0]);
    at(b, b + '_shaft', [x, y + (big ? 2.6 : 1.8), z], [2, big ? 7 : 6, 2], 'bone', 'horn', { i: 0.15, shade: -0.12 });
    at(b, b + '_wrap', [x, y + 2, z], [3, 2, 3], 'fibre', 'rope', { shade: -0.04, more: { along: 0, share: 1 } });
    if (big) {
        at(b, b + '_bend', [x, y + 7.4, z + 0.5], [2, 4, 2], 'bone', 'horn', { r: [18, 0, 0], i: -0.05, shade: -0.02 });
        at(b, b + '_tip', [x, y + 10.2, z + 1.9], [1, 3, 1], 'bone', 'horn', { r: [34, 0, 0], i: 0.15, shade: 0.1 });
    } else at(b, b + '_knob', [x, y + 5.3, z], [3, 2, 3], 'bone', 'horn', { i: -0.05, shade: 0.02, more: { share: 2 } });
});

// ── Los agujeros: cinco en fila por delante, debajo de la corona ─────────────
F.hole(m, 'front_stave', 'middle_hole', [0, 17.9, -10.4], 2.2, { r: [14, 0, 0], o: [0, 18.3, -9.2] });
F.hole(m, 'front_stave', 'right_hole_1', [3.3, 17.9, -10.4], 1.7, { r: [14, 0, 0], o: [0, 18.3, -9.2] });

// ── La boca del medio: el fuste abierto de lado a lado ───────────────────────
m.bone('head', 'body', [0, 13, -6]);
at('head', 'throat', [0, 10.6, -3.4], [14, 8, 2], 'maw', 'maw', { sheet: 'mouth', shade: 0.02 });
at('head', 'palate', [0, 13.6, -7], [14, 1, 8], 'maw', 'maw', { sheet: 'mouth', shade: 0.16 });
at('head', 'right_cheek', [7.3, 10.9, -6.6], [1, 6, 6], 'maw', 'maw', { sheet: 'mouth', i: 0.1, shade: 0.22 });
m.flat('head', 'throat_light', [-3, 9.6, -4.65], [6, 2.6, 0.4], 'light', { sheet: 'light', opt: P('light', -0.35, { glow: true }) });
at('head', 'lip', [0, 13.9, -11], [14, 3, 4], 'husk', 'wood', { sheet: 'mouth', r: [-6, 0, 0], i: 0.05, shade: 0.02 });
at('head', 'lip_band', [0, 15.3, -11.4], [13, 1, 4], 'copper', 'brass', { sheet: 'mouth', r: [-6, 0, 0], i: 0.1, shade: 0.02 });
at('head', 'right_lip_corner', [7.6, 13.2, -9.4], [3, 4, 5], 'husk', 'wood', { sheet: 'mouth', r: [0, -32, 10], shade: -0.06 });
const tooth = (bone, name, [x, y, z], w, h, up, lean = 0) => {
    const o = [x, y, z], k = up ? 1 : -1;
    at(bone, name, [x, y + k * h / 2, z], [w, h, w], 'bone', 'horn', { r: [0, 0, lean], o, shade: -0.06, more: { share: 3 } });
    at(bone, name + '_tip', [x, y + k * (h + 0.6), z], [1, 2, 1], 'bone', 'horn', { r: [0, 0, lean], o, i: w > 1 ? 0.1 : -0.1, shade: 0.12, more: { share: 2 } });
};
tooth('head', 'right_fang_1', [1.9, 12.8, -12], 2, 2, false, 3);
tooth('head', 'right_fang_2', [7.4, 12.2, -10.4], 1, 2, false, 6);
m.bone('jaw', 'head', [0, 8.6, -3.4]);
at('jaw', 'jaw', [0, 6.4, -8.6], [15, 3, 10], 'bark', 'wood', { sheet: 'mouth', i: 0.05, shade: -0.1, more: { flow: 'z' } });
at('jaw', 'jaw_band', [0, 7.4, -13], [16, 2, 2], 'copper', 'brass', { sheet: 'mouth', shade: -0.02 });
at('jaw', 'chin', [0, 4.9, -7.8], [11, 2, 8], 'skin', 'hide', { sheet: 'mouth', shade: -0.1 });
at('jaw', 'gum', [0, 8, -8.4], [12, 1, 8], 'maw', 'maw', { sheet: 'mouth', i: 0.05, shade: 0.28 });
at('jaw', 'tongue', [0, 8.9, -8.2], [6, 1, 8], 'maw', 'maw', { sheet: 'mouth', i: 0.1, shade: 0.55 });
tooth('jaw', 'right_tusk', [6.2, 7.6, -12.6], 3, 5, true, -8);
tooth('jaw', 'right_tooth_1', [3.4, 8, -12.8], 2, 2, true, -2);
tooth('jaw', 'middle_tooth', [0, 8, -12.9], 2, 1, true);
tooth('jaw', 'right_tooth_2', [7, 8, -8.4], 1, 2, true, -6);

// ── Las castañuelas: una en cada hombro, en un cuello corto. Dos conchas con dientes que se cierran ─
const S = [8.4, 14.8, -5.6], yaw = -46;
m.bone('right_neck', 'body', S, [14, yaw, 0]);
m.box('right_neck', 'right_neck', [S[0] - 2.5, S[1] - 2.5, S[2] - 4], [5, 5, 10], 'fibre', { i: 0.1, sheet: 'shell', opt: P('hide', -0.04, { along: 2 }) });
at('right_neck', 'right_collar', [S[0], S[1], S[2] - 2.4], [6, 6, 2], 'fibre', 'rope', { sheet: 'shell', i: 0.1, shade: -0.1, more: { along: 0 } });
const J = [S[0], S[1], S[2] - 4];
for (const [n, k] of [['upper', 1], ['lower', -1]]) {
    const b = 'right_' + n, sh = k > 0 ? 0.06 : -0.12;
    m.bone(b, 'right_neck', J, [k * 9, 0, 0]);
    const put = (name, [x, y, z], size, mat, paint, o) => at(b, b + name, [J[0] + x, J[1] + k * y, J[2] + z], size, mat, paint, { sheet: 'shell', ...o });
    put('_shell', [0, 1.3, -4], [8, 2, 6], 'husk', 'wood', { shade: sh });
    put('_shell_long', [0, 1.3, -4], [6, 2, 8], 'husk', 'wood', { i: 0.04, shade: sh });
    put('_dome', [0, 2.8, -3.9], [5, 2, 5], 'husk', 'wood', { i: 0.1, shade: sh + 0.06 });
    put('_palate', [0, 0.5, -4], [7, 1, 6], 'maw', 'maw', { i: -0.1, shade: k > 0 ? 0.1 : 0.3 });
    put('_hinge', [0, 1, -0.4], [7, 3, 2], 'copper', 'brass', { shade: -0.04 });
    for (const [i, [x, z]] of (k > 0 ? [[-3.2, -3.6], [-1.6, -7.2], [1.6, -7.2], [3.2, -3.6]] : [[-3.2, -5.6], [0, -7.5], [3.2, -5.6], [-3.2, -1.9], [3.2, -1.9]]).entries()) m.box(b, `${b}_tooth_${i + 1}`, [J[0] + x - 0.5, J[1] + (k > 0 ? -1.6 : -0.4), J[2] + z - 0.5], [1, 2, 1], 'bone', { i: 0.2, sheet: 'small', opt: P('horn', 0.02, { share: 2 }) });
}
// En la de arriba, su agujero; de la bisagra cuelga la cinta
m.bone('right_hole_2', 'right_upper', [J[0], J[1] + 3.8, J[2] - 3.9]);
m.flat('right_upper', 'right_hole_2_rim', [J[0] - 1.5, J[1] + 3.3, J[2] - 5.4], [3, 0.75, 3], 'husk', { sheet: 'light', opt: P('brass', -0.1) });
m.flat('right_upper', 'right_hole_2_dark', [J[0] - 1.1, J[1] + 3.3, J[2] - 5], [2.2, 0.87, 2.2], 'husk', { sheet: 'light', opt: P('dark', -0.35) });
m.flat('right_hole_2', 'right_hole_2', [J[0] - 0.9, J[1] + 3.3, J[2] - 4.8], [1.8, 1, 1.8], 'light', { sheet: 'light', opt: P('light', 0.1, { glow: true }) });
m.bone('right_tassel', 'right_neck', [J[0] + 3, J[1] - 2.4, J[2] + 1.4]);
m.plate('right_tassel', 'right_tassel', [J[0] + 1.5, J[1] - 8.4, J[2] + 0.9], [3, 6, 1], 'hair', { sheet: 'small', opt: P('rope', -0.04, { flow: 'down', tip: 1, torn: 'down', whole: true }) });

// ── Las patas: las de delante, dos postes con cascabeles; las de atrás, cortas ─
const limb = (bone, name, mid, size, o = {}) => at(bone, name, mid, size, 'wrinkle', 'hide', { sheet: 'limb', ...o });
const paw = (bone, n, x, z, w) => {
    limb(bone, n + '_paw', [x, 1.5, z - 0.6], [w, 3, 7], { shade: 0.02 });
    for (let i = 0; i < 3; i++) {
        const cx = x - w / 2 + 1.2 + i * (w - 2.4) / 2, r = [0, (i - 1) * -10, 0], o = [cx, 1, z - 3];
        at(bone, `${n}_toe_${i + 1}`, [cx, 1.5, z - 4.4], [2, 3, 3], 'wrinkle', 'hide', { sheet: 'limb', r, o, i: 0.1, shade: 0.06, more: { share: 2 } });
        at(bone, `${n}_claw_${i + 1}`, [cx, 1, z - 6.6], [1, 2, 3], 'beak', 'horn', { r, o, i: 0.15, shade: -0.1, more: { share: 2 } });
    }
};
const FX = 10.4, FZ = -5;
m.bone('front_right_leg', 'chest', [FX - 1, 12, FZ]);
limb('front_right_leg', 'front_right_shoulder', [FX - 0.4, 9.6, FZ], [6, 7, 7], { r: [4, 0, 7], i: 0.1, shade: -0.04 });
m.bone('front_right_shin', 'front_right_leg', [FX, 7.4, FZ + 0.4]);
limb('front_right_shin', 'front_right_forearm', [FX + 0.2, 5.2, FZ - 0.2], [7, 6, 7], { shade: 0 });
at('front_right_shin', 'front_right_guard', [FX + 0.2, 7.5, FZ - 0.2], [8, 2, 8], 'fibre', 'rope', { sheet: 'limb', shade: -0.08, more: { along: 0 } });
m.bone('front_right_bells', 'front_right_shin', [FX, 4.6, FZ]);
// Cada cascabel, con su ranura por abajo; los de un lado miran hacia fuera
[[-2.2, -4, 0], [1, -4, 0], [3.9, -2.4, 1], [3.9, 0.8, 1]].forEach(([dx, dz, side], i) => {
    const n = `front_right_bell_${i + 1}`, x = FX + 0.2 + dx, z = FZ - 0.2 + dz;
    at('front_right_bells', n, [x, 5.4, z], [2, 2, 2], 'gold', 'brass', { i: 0.12, shade: -0.3, more: { share: 2 } });
    m.flat('front_right_bells', n + '_slit', side ? [x + 0.6, 4.7, z - 0.7] : [x - 0.7, 4.7, z - 1.2], side ? [0.6, 0.5, 1.4] : [1.4, 0.5, 0.6], 'husk', { sheet: 'light', opt: P('dark', -0.35) });
});
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.6, FZ + 0.4]);
paw('front_right_hoof', 'front_right', FX + 0.2, FZ, 7);
const BX = 8, BZ = 6.6;
m.bone('back_right_leg', 'hips', [BX - 1, 11, BZ - 0.4]);
limb('back_right_leg', 'back_right_thigh', [BX - 0.4, 8.6, BZ], [5, 6, 7], { r: [6, 0, 7], i: 0.1, shade: -0.08 });
m.bone('back_right_shin', 'back_right_leg', [BX, 7.6, BZ - 1.4]);
limb('back_right_shin', 'back_right_gaskin', [BX, 5.8, BZ - 0.5], [4, 5, 5], { r: [-16, 0, 0], o: [BX, 7.6, BZ - 1.4], i: 0.15, shade: -0.06 });
m.bone('back_right_foot', 'back_right_shin', [BX, 4.6, BZ + 0.8]);
limb('back_right_foot', 'back_right_cannon', [BX, 3.4, BZ + 0.8], [4, 4, 4], { i: 0.25, shade: -0.04 });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.4, BZ + 1]);
paw('back_right_hoof', 'back_right', BX, BZ + 0.8, 5);

// ── La cola: sube por detrás y se vuelve sobre el lomo. En la punta, la maza ─
const REST = [[12, 0], [52, 0], [84, 0], [112, 0], [138, 0]], W = [5, 4, 4, 3, 2];
at('body', 'tail_root', [0, 12.4, 9.6], [7, 7, 4], 'wrinkle', 'hide', { sheet: 'limb', shade: -0.1 });
const end = serpiente.build(m, { name: 'tail', parent: 'body', from: [0, 12.6, 10], sign: 1, len: 5, rest: REST, draw: (i, b, [x, y, z], L) => {
    const w = W[i], hide = i < 3;
    m.box(b, b, [x - w / 2, y - w / 2, z - 0.8], [w, w, L + 2], hide ? 'wrinkle' : 'bark', { i: 0.1 - i * 0.02, sheet: 'limb', opt: hide ? P('hide', -0.04 * i) : P('wood', 0.1, { flow: 'z' }) });
    if (hide) at(b, b + '_spur', [x, y + w / 2 + 0.3, z + 3], [2, 2, 3], 'bone', 'horn', { r: [-18, 0, 0], i: -0.1, shade: -0.06, more: { share: 2 } });
    if (i === 3) at(b, b + '_wrap', [x, y, z + 0.6], [4, 4, 3], 'fibre', 'rope', { sheet: 'limb', shade: -0.02, more: { along: 0 } });
} });
m.bone('mallet', end.last, end.end.slice());
const [, hy, hz] = end.end;
at('mallet', 'mallet', [0, hy, hz + 2.6], [6, 6, 6], 'skin', 'drum', { sheet: 'limb', shade: 0.06 });
at('mallet', 'mallet_turned', [0, hy, hz + 2.6], [6, 6, 6], 'skin', 'drum', { sheet: 'limb', r: [0, 0, 45], i: -0.35, shade: 0.02 });
at('mallet', 'mallet_cap', [0, hy, hz + 5.8], [4, 4, 1], 'skin', 'drum', { sheet: 'limb', i: 0.1, shade: 0.12 });
at('mallet', 'mallet_rope', [0, hy, hz + 0.1], [5, 5, 2], 'fibre', 'rope', { sheet: 'limb', shade: -0.06, more: { along: 0 } });
m.mirror();

const used = m.pack([/^wood$/, /^(body|skin)$/, /^(mouth|(right|left)?_?shell|shell)$/, /^limb$/, /^(small|light)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./flute_drum_mueve')(m, { REST });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
