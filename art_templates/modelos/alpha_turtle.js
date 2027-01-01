// La tortuga de guerra, la alfa de la costa: un baluarte con patas. El caparazón es una muralla de placas sueltas, con almenas en el lomo, y las puede levantar: por debajo lleva la luz
// del mar. Lleva clavados los arpones de quienes lo intentaron antes, con la cuerda podrida colgando, y algas y percebes de todos los años que lleva ahí. La cabeza, un ariete con pico.
'use strict';
const { Model } = require('./taller');
const m = new Model('alpha_turtle', [224, 192]);
m.paint = {
    shell: ['0c1a1a', '183430', '28544a', '427a66', '6fa88a', 'b4dcb8'],
    scute: ['10221e', '20443a', '38695a', '5c9478', '92c4a0', 'd2eecc'],
    belly: ['3a3322', '5f5538', '8a7d54', 'b4a677', 'd6caa0', 'f2ead0'],
    hide: ['121c16', '24382a', '3c5840', '5c7c58', '88a678', 'bcd0a0'],
    horn: ['2c2618', '54482e', '857450', 'b4a27a', 'dccea8', 'f8f0d8'],
    wood: ['1c130c', '38281a', '5a4430', '80664a', 'a88c68', 'd0b890'],
    iron: ['161416', '2c2628', '4a3c38', '70584c', '947868', 'bca494'],
    rope: ['2e281c', '524834', '7c6e50', 'a49470', 'c8b892', 'e8dcbc'],
    weed: ['0a1a14', '12301f', '1f4a2c', '386a3a', '5e904a', '98bc68'],
    husk: ['3e3c38', '68645c', '98928a', 'c2bcb0', 'e2dccc', 'fcf8ec'],
    maw: ['12080c', '281018', '4a1e28', '743844', 'a05a62', 'c88a8a'],
    dark: ['04080a', '081214', '0e1e20', '18302e', '28483e', '40665a'],
    light: ['0c5a58', '1a9488', '4cd0b0', 'a4f4d8', 'ffffff'],
    glow: ['0c5a58', '1a9488', '4cd0b0', 'a4f4d8', 'ffffff'],
};
const RAD = Math.PI / 180, P = (paint, shade = 0, more = {}) => ({ paint, shade, ...more });
const at = (bone, name, mid, size, mat, paint, o = {}) => { const { shade, more = { share: 4 }, sheet = paint, ...rest } = o; return m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { o: mid, sheet, ...rest, opt: P(paint, shade, more) }); };

// ── El caparazón: cinco placas en el lomo y cinco a cada lado, en dos alturas. Cada una en su hueso, con la bisagra arriba: se pueden levantar ─
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('shell', 'body', [0, 12, 0]);
at('shell', 'plastron', [0, 9, 0.5], [20, 3, 26], 'husk', 'belly', { shade: -0.04 });
at('shell', 'plastron_keel', [0, 7.4, 0.5], [12, 1, 20], 'husk', 'belly', { i: 0.2, shade: -0.14 });
m.bone('glow', 'shell', [0, 15, 0]);
m.box('glow', 'glow_low', [-9, 10, -6], [18, 5, 15], 'light', { sheet: 'light', opt: { glow: true, shade: -0.3 } });
m.box('glow', 'glow_high', [-6, 14, -5], [12, 5, 12], 'light', { sheet: 'light', opt: { glow: true, shade: -0.18 } });
// El espinazo: de él cuelgan todas las placas, cada una con su ligamento, así que al levantarse no queda ninguna en el aire
at('shell', 'backbone', [0, 18.6, 0.5], [5, 4, 21], 'husk', 'belly', { shade: -0.3 });
const tie = (bone, name, [x, y, z], size = [1, 6, 1]) => at(bone, name, [x, y, z], size, 'husk', 'maw', { i: 0.2, shade: 0, sheet: 'belly' });
// Una espina en tres trozos, cada vez más finos y más echados hacia atrás
const spine = (bone, name, [x, y, z], tilt, [a, b, c], shade = 0) => {
    const o = [x, y, z];
    at(bone, name + '_1', [x, y + 0.9, z], [a, 3, a + 1], 'husk', 'shell', { r: [tilt, 0, 0], o, shade: shade + 0.06 });
    at(bone, name + '_2', [x, y + 3.2, z + 0.4], [b, 2, b + 1], 'husk', 'horn', { r: [tilt + 7, 0, 0], o, i: 0.1, shade: shade - 0.26 });
    at(bone, name + '_3', [x, y + 5, z + 1], [c, 2, c + 1], 'husk', 'horn', { r: [tilt + 13, 0, 0], o, i: 0.05, shade: shade - 0.1 });
    at(bone, name + '_4', [x, y + 6.7, z + 1.8], [1, 2, 1], 'husk', 'horn', { r: [tilt + 19, 0, 0], o, i: 0.1, shade: shade + 0.12 });
};
[[-10.4, 20.4, -30, 8, 7], [-5.4, 22.6, -13, 9, 6], [0.5, 23.2, 0, 10, 7], [6.4, 22.4, 14, 9, 6], [11.6, 19.8, 32, 8, 7]].forEach(([z, y, pitch, w, len], i) => {
    const b = `top_${i + 1}`, mid = [0, y - 1, z], n = [0, Math.cos(pitch * RAD), Math.sin(pitch * RAD)];
    m.bone(b, 'shell', [0, y - 3, z]);
    at(b, b, mid, [w, 3, len], 'husk', 'shell', { r: [pitch, 0, 0], shade: -0.1 - (i % 2) * 0.04 });
    at(b, b + '_scute', [0, mid[1] + n[1] * 1.9, z + n[2] * 1.9], [w - 1, 1, len - 1], 'scute', 'scute', { r: [pitch, 0, 0], more: {} });
    tie(b, b + '_tie', [0, y - 4, Math.max(-9, Math.min(10, z))]);
    spine(b, b + '_spine', [0, mid[1] + n[1] * 2.2, z + n[2] * 2.2], pitch + 10, i === 0 || i === 4 ? [3, 2, 1] : [4, 3, 2]);
});
// Los costados, de delante a detrás: hacia dónde mira cada placa. Un hueso girado deja dibujarlas todas como si miraran hacia atrás
const ANGLES = [150, 118, 88, 57, 24], HUB = a => [Math.sin(a * RAD) * 3.4, 22, 0.5 + Math.cos(a * RAD) * 5.6];
const HIGH = { tilt: 38, len: 10, mid: 4.6 }, LOW = { tilt: 64, len: 8, from: 9 };
// Un punto de una placa de costado: lo que se aparta a un lado, lo que baja por ella y lo que sobresale
const spot = (n, side, across, down, out) => {
    const a = ANGLES[n - 1], h = HUB(a), t = HIGH.tilt * RAD;
    return [side * h[0] + across, h[1] - Math.sin(t) * down + Math.cos(t) * out, h[2] + Math.cos(t) * down + Math.sin(t) * out];
};
ANGLES.forEach((a, i) => {
    const s = `right_side_${i + 1}`, h = HUB(a), W = [7, 8, 8, 8, 8][i], sh = -0.1 - (i % 2) * 0.05;
    m.bone(s, 'shell', h, [0, a, 0]);
    const put = (name, down, out, size, mat, paint, o) => at(s, s + name, spot(i + 1, 1, 0, down, out), size, mat, paint, { r: [HIGH.tilt, 0, 0], ...o });
    put('_high', HIGH.mid, -0.6, [W, 2, HIGH.len], 'husk', 'shell', { shade: sh });
    put('_high_scute', HIGH.mid + 0.3, 0.9, [W - 1, 1, HIGH.len - 1], 'scute', 'scute', { more: {}, shade: -0.02 - (i % 2) * 0.03 });
    const boss = spot(i + 1, 1, 0, HIGH.mid + 0.8, 1.6);
    at(s, s + '_boss', boss, [3, 2, 3], 'husk', 'shell', { r: [HIGH.tilt - 8, 0, 0], shade: 0.04 });
    at(s, s + '_boss_tip', [boss[0], boss[1] + 1.5, boss[2] + 0.7], [2, 2, 2], 'husk', 'horn', { r: [HIGH.tilt - 20, 0, 0], shade: -0.08 });
    tie(s, s + '_tie', [h[0], h[1] - 2, h[2] - 1.6], [1, 2, 6]);
    if (i === 0) return; // delante no llega al suelo: por ahí sale la cabeza
    const e = spot(i + 1, 1, 0, LOW.from, -0.4), t = LOW.tilt * RAD, low = d => out => [e[0], e[1] - Math.sin(t) * d + Math.cos(t) * out, e[2] + Math.cos(t) * d + Math.sin(t) * out];
    at(s, s + '_low', low(3.4)(-0.5), [W + 1, 2, LOW.len], 'husk', 'shell', { r: [LOW.tilt, 0, 0], shade: sh - 0.06 });
    at(s, s + '_low_scute', low(3.6)(0.9), [W, 1, LOW.len - 2], 'scute', 'scute', { r: [LOW.tilt, 0, 0], more: {}, shade: -0.1 - (i % 2) * 0.03 });
});
// El borde: dientes de sierra todo alrededor, menos delante, por donde asoma la cabeza
const R = a => 15.4 * 16.4 / Math.hypot(16.4 * Math.sin(a * RAD), 15.4 * Math.cos(a * RAD));
[13, 36, 59, 82, 105, 128, 148].forEach((a, i) => {
    const o = [0, 11.6, 0.5];
    m.box('shell', `right_rim_${i + 1}`, [-3, 9.8, 0.5 + R(a) - 3.2], [6, 3, 4], 'husk', { r: [4, a, 0], o, sheet: 'shell', i: (i % 2) * 0.1, opt: P('shell', -0.04 - (i % 2) * 0.06, { share: 3 }) });
    m.box('shell', `right_rim_tooth_${i + 1}`, [-1.5, 9.9, 0.5 + R(a) - 0.2], [3, 2, 2], 'husk', { r: [5, a, 0], o, sheet: 'horn', opt: P('horn', -0.14, { share: 3 }) });
    m.box('shell', `right_rim_point_${i + 1}`, [-0.5, 10.2, 0.5 + R(a) + 1.2], [1, 1, 2], 'husk', { r: [7, a, 0], o, sheet: 'horn', opt: P('horn', 0.04, { share: 3 }) });
});
at('shell', 'brow', [0, 16.4, -13.8], [14, 3, 4], 'husk', 'shell', { r: [-34, 0, 0], i: 0.1, shade: -0.02 });
at('shell', 'brow_edge', [0, 15.2, -15.6], [11, 2, 2], 'husk', 'horn', { r: [-34, 0, 0], shade: -0.18 });

// ── Cuello y cabeza: se hacen de pie y los tumban los huesos. El cuello se mete entero en el caparazón ─
const [NY, NZ] = [12, -10], TILT = [-84, -68, -4];
m.bone('neck', 'body', [0, NY, NZ], [TILT[0], 0, 0]);
m.box('neck', 'neck_base', [-3.5, NY - 5, NZ - 3.2], [7, 10, 7], 'wrinkle', { sheet: 'hide', opt: P('hide', -0.12) });
const topY = NY + 4;
m.bone('neck_top', 'neck', [0, topY, NZ], [TILT[1] - TILT[0], 0, 0]);
m.box('neck_top', 'neck_upper', [-3, topY - 1, NZ - 3], [6, 6, 6], 'wrinkle', { i: 0.15, sheet: 'hide', opt: P('hide', -0.04) });
m.bone('throat', 'neck_top', [0, topY + 2, NZ - 2.4]);
m.box('throat', 'throat', [-2, topY - 0.4, NZ - 4], [4, 5, 3], 'wrinkle', { i: 0.1, sheet: 'hide', opt: P('belly', -0.1) });
const HY = topY + 4.6, HZ = NZ - 0.2;
m.bone('head', 'neck_top', [0, HY, HZ], [TILT[2] - TILT[1], 0, 0]);
const H = (bone, name, from, size, mat, paint, o = {}) => { const { shade = 0, ...rest } = o; return m.box(bone, name, [from[0], HY + from[1], HZ + from[2]], size, mat, { sheet: 'head', ...rest, ...(rest.o ? { o: [rest.o[0], HY + rest.o[1], HZ + rest.o[2]] } : {}), opt: P(paint, shade, mat === 'scale' ? { big: 1.3 } : {}) }); };
H('head', 'skull', [-4, -3, -6.4], [8, 7, 8], 'scale', 'hide', { shade: 0.04 });
H('head', 'helm', [-3.5, 3.4, -6.8], [7, 2, 7], 'husk', 'horn', { r: [-5, 0, 0], o: [0, 4, -3], i: 0.1, shade: -0.06 });
H('head', 'beak_ridge', [-1.5, 1.6, -12], [3, 3, 6], 'husk', 'horn', { r: [-16, 0, 0], o: [0, 3, -6], i: 0.1 });
H('head', 'beak', [-2.5, -2, -11.6], [5, 4, 6], 'husk', 'horn', { r: [-4, 0, 0], o: [0, 0, -6], shade: -0.06 });
H('head', 'beak_hook', [-1.5, -4.6, -12.6], [3, 5, 2], 'husk', 'horn', { r: [-6, 0, 0], o: [0, 0, -11], i: 0.1, shade: 0.02 });
H('head', 'beak_point', [-0.5, -6.2, -12], [1, 2, 1], 'husk', 'horn', { r: [-10, 0, 0], o: [0, 0, -11], i: 0.15, shade: 0.1 });
for (const k of [1, -1]) {
    const s = k > 0 ? 'right' : 'left', x = (a, w) => k > 0 ? a : -a - w;
    H('head', s + '_brow', [x(1.4, 3), 2.4, -8], [3, 2, 5], 'husk', 'horn', { r: [8, k * -14, k * -14], o: [k * 3, 3, -5], i: 0.1, shade: -0.02 });
    H('head', s + '_horn', [x(3, 2), 2.6, -1.6], [2, 2, 5], 'husk', 'horn', { r: [18, k * 22, 0], o: [k * 4, 3.4, -1], shade: -0.04 });
    H('head', s + '_horn_tip', [x(3.5, 1), 3.1, 2.8], [1, 1, 3], 'husk', 'horn', { r: [30, k * 26, 0], o: [k * 4, 3.4, -1], i: 0.15, shade: 0.08 });
    H('head', s + '_cheek', [x(3.4, 1), -3.6, -5.4], [1, 5, 6], 'scale', 'hide', { r: [0, k * 6, k * 6], o: [k * 4, 0, -2], i: 0.1, shade: -0.06 });
    m.flat('head', s + '_socket', [x(2.15, 2.2), HY + 0.4, HZ - 6.9], [2.2, 1.8, 1.2], 'husk', { sheet: 'head', opt: P('dark', -0.3) });
}
m.bone('eyes', 'head', [0, HY + 1.2, HZ - 6.6]);
for (const k of [1, -1]) m.flat('eyes', (k > 0 ? 'right' : 'left') + '_eye', [k * 3.1 - 0.8, HY + 0.7, HZ - 7.15], [1.5, 1.1, 1.3], 'light', { r: [0, 0, k * 14], o: [k * 3.1, HY + 1.2, HZ - 6.6], sheet: 'light', opt: { glow: true, shade: 0.05 } });
m.bone('jaw', 'head', [0, HY - 1.8, HZ - 4]);
H('jaw', 'jaw', [-3, -4.6, -9.6], [6, 2, 9], 'husk', 'horn', { r: [3, 0, 0], o: [0, -2, -4], shade: -0.14 });
H('jaw', 'chin', [-2, -6, -7.6], [4, 2, 6], 'wrinkle', 'belly', { r: [3, 0, 0], o: [0, -2, -4], i: -0.1, shade: -0.06 });
H('jaw', 'tongue', [-2, -3, -9], [4, 1, 7], 'maw', 'maw', { r: [3, 0, 0], o: [0, -2, -4], i: 0.05, shade: 0.05 });

// ── Las patas: cortas, gordas y abiertas ─────────────────────────────────────
m.bone('chest', 'body', [0, 12, -6]);
m.bone('hips', 'body', [0, 12, 7]);
const foot = (bone, n, x, z, w) => {
    m.box(bone, n + '_foot', [x - w / 2, 0, z - 3], [w, 3, 6], 'scale', { i: 0.15, sheet: 'limb', opt: P('hide', -0.02, { big: 1.4 }) });
    for (let i = 0; i < 3; i++) { const cx = x - w / 2 + 1 + i * (w - 2) / 2; m.box(bone, `${n}_claw_${i + 1}`, [cx - 0.5, 0, z - 5], [1, 2, 3], 'husk', { r: [8, (i - 1) * -9, 0], o: [cx, 1, z - 2.4], i: 0.15, sheet: 'horn', opt: P('horn', -0.06, { share: 4 }) }); }
};
const FX = 11, FZ = -9.6;
m.bone('front_right_leg', 'chest', [FX - 1, 10.4, FZ]);
m.box('front_right_leg', 'front_right_shoulder', [FX - 4, 5, FZ - 3.4], [6, 6, 7], 'scale', { r: [4, 0, 9], o: [FX - 1, 10, FZ], sheet: 'limb', opt: P('hide', -0.06, { big: 1.4 }) });
m.bone('front_right_shin', 'front_right_leg', [FX, 7, FZ + 0.4]);
m.box('front_right_shin', 'front_right_forearm', [FX - 2.5, 1.6, FZ - 2.6], [5, 7, 6], 'scale', { i: 0.1, sheet: 'limb', opt: P('hide', 0, { big: 1.4 }) });
m.box('front_right_shin', 'front_right_guard', [FX + 1.8, 2.4, FZ - 2], [1, 6, 5], 'husk', { r: [0, 0, -4], o: [FX + 2, 5, FZ], i: 0.15, sheet: 'horn', opt: P('scute', -0.04) });
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.6, FZ + 0.4]);
foot('front_right_hoof', 'front_right', FX, FZ, 6);
const BX = 10, BZ = 9.4;
m.bone('back_right_leg', 'hips', [BX - 1, 10.4, BZ]);
m.box('back_right_leg', 'back_right_thigh', [BX - 3.5, 5, BZ - 3.6], [5, 6, 7], 'scale', { r: [6, 0, 8], o: [BX - 1, 10, BZ], sheet: 'limb', opt: P('hide', -0.08, { big: 1.4 }) });
m.bone('back_right_shin', 'back_right_leg', [BX, 7.6, BZ - 1.4]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 2, 3.4, BZ - 3], [4, 5, 5], 'scale', { r: [-16, 0, 0], o: [BX, 7.6, BZ - 1.4], i: 0.15, sheet: 'limb', opt: P('hide', -0.04, { big: 1.4 }) });
m.bone('back_right_foot', 'back_right_shin', [BX, 4.6, BZ + 0.8]);
m.box('back_right_foot', 'back_right_cannon', [BX - 2, 1.2, BZ - 1.2], [4, 4, 4], 'scale', { i: 0.25, sheet: 'limb', opt: P('hide', -0.02, { big: 1.4 }) });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.4, BZ + 1]);
foot('back_right_hoof', 'back_right', BX, BZ + 0.6, 5);

// ── La cola: corta y gorda, con su cresta ────────────────────────────────────
let z = 13, up = 'hips';
[[28, 5, 5], [-4, 4, 5], [-10, 3, 5], [-10, 2, 4]].forEach(([turn, w, len], i) => {
    const b = `tail_${i + 1}`, y = 10.4;
    m.bone(b, up, [0, y, z], [turn, 0, 0]);
    m.box(b, b, [-w / 2, y - w / 2, z - 0.8], [w, w, len + 1], 'scale', { i: 0.1, sheet: 'hide', opt: P('hide', -0.04 * i, { big: 1.2 }) });
    m.box(b, b + '_crest', [-1, y + w / 2 - 0.6, z + 0.6], [2, 2, 3], 'husk', { r: [-16, 0, 0], o: [0, y + w / 2, z + 1], i: -0.05 * i, sheet: 'horn', opt: P('horn', -0.1) });
    z += len; up = b;
});
m.mirror();

// ── Lo que se le ha ido pegando: no es igual por los dos lados ───────────────
// Percebes: un cono corto con la boca oscura
[[2, 1, -2.4, 6.4, 3], [2, 1, 1.9, 8, 2], [2, 1, 2.6, 2.4, 2], [4, -1, 2, 7.4, 3], [4, -1, -1, 8.4, 2], [4, -1, 2.6, 4.2, 2], [1, -1, -1.8, 6.6, 2], [5, 1, -2.4, 6.8, 2]].forEach(([n, side, across, down, big], i) => {
    const b = `${side > 0 ? 'right' : 'left'}_side_${n}`, o = spot(n, side, across, down, 2.2), r = [HIGH.tilt, 0, 0];
    m.box(b, `barnacle_${i + 1}`, [o[0] - big / 2, o[1] - 1, o[2] - big / 2], [big, 2, big], 'husk', { r, o, sheet: 'horn', opt: P('husk', -0.04, { share: 3 }) });
    m.flat(b, `barnacle_${i + 1}_mouth`, [o[0] - big / 4, o[1] + 0.55, o[2] - big / 4], [big / 2, 0.55, big / 2], 'husk', { r, o, sheet: 'horn', opt: P('dark', -0.3) });
});
// Arpones: astil, virola y la cuerda que cuelga derecha, mire como mire el arpón
const mul = (a, b) => a.map(r => b[0].map((_, j) => r.reduce((t, v, k) => t + v * b[k][j], 0)));
const turn = ([x, y, z]) => { const [a, b, c] = [x, y, z].map(v => v * RAD), [X, Y, Z] = [[[1, 0, 0], [0, Math.cos(a), -Math.sin(a)], [0, Math.sin(a), Math.cos(a)]], [[Math.cos(b), 0, Math.sin(b)], [0, 1, 0], [-Math.sin(b), 0, Math.cos(b)]], [[Math.cos(c), -Math.sin(c), 0], [Math.sin(c), Math.cos(c), 0], [0, 0, 1]]]; return mul(Z, mul(Y, X)); };
const undo = M => [Math.atan2(M[1][2], M[2][2]), Math.asin(-M[0][2]), Math.atan2(M[0][1], M[0][0])].map(v => v / RAD); // los giros de la vuelta atrás
[[3, 1, 2.4, 3.4, [14, 0, -16], 15], [2, -1, -1.6, 5, [26, 0, 20], 12], [5, -1, 1.4, 5.4, [20, 0, 10], 13]].forEach(([n, side, across, down, r, len], i) => {
    const b = `harpoon_${i + 1}`, up = `${side > 0 ? 'right' : 'left'}_side_${n}`, [x, y, z] = spot(n, side, across, down, 0.6);
    m.bone(b, up, [x, y, z], r);
    m.box(b, b + '_socket', [x - 1, y - 0.6, z - 1], [2, 3, 2], 'metal', { i: 0.15, sheet: 'wood', opt: P('iron', -0.06) });
    m.box(b, b + '_shaft', [x - 0.5, y + 2, z - 0.5], [1, len, 1], 'bark', { i: 0.1, sheet: 'wood', opt: P('wood', -0.04 * i) });
    m.box(b, b + '_knot', [x - 1, y + 5, z - 1], [2, 2, 2], 'bark', { i: -0.1, sheet: 'wood', opt: P('rope', 0) });
    m.bone(`rope_${i + 1}`, b, [x, y + 6, z], undo(mul(turn([0, side * ANGLES[n - 1], 0]), turn(r))));
    m.plate(`rope_${i + 1}`, `rope_${i + 1}`, [x - 1, y + 6 - 7 - i, z + 0.6], [2, 7 + i, 1], 'hair', { sheet: 'wood', opt: P('rope', -0.2, { flow: 'down', tip: 1 }) });
});
// Algas: cuelgan del borde
[[1, 62, 7], [1, 78, 9], [-1, 70, 8], [-1, 100, 6], [1, 128, 8], [-1, 142, 7]].forEach(([k, a, len], i) => {
    const b = `weed_${i + 1}`, y = 11.4, r = R(a) + 0.5, at = [k * Math.sin(a * RAD) * r, y, 0.5 + Math.cos(a * RAD) * r];
    m.bone(b, 'shell', at, [0, k * a, 0]);
    [[0, 3, 0], [1.6, 2, 2], [-1.7, 2, 3]].forEach(([dx, w, less], n) => m.plate(b, `${b}_${n + 1}`, [at[0] + dx - w / 2, y - len + less, at[2] - 0.5 + n * 0.3], [w, len - less, 1], 'hair', { r: [0, 0, dx * -4], o: at, sheet: 'weed', opt: P('weed', -0.24 - n * 0.06, { flow: 'down', tip: 1 }) }));
});

m.locator('top_3', 'parte_shell', [0, 29, 2]);
m.locator('head', 'parte_eye', [3.1, HY + 1.2, HZ - 7.2]);
m.locator('head', 'parte_bone', [0, HY - 4, HZ - 12.4]);
m.locator('front_right_shin', 'parte_scale', [FX + 3, 5, FZ]);
m.locator('glow', 'parte_core', [0, 15, 0]);

const used = m.pack([/^shell$/, /^scute$/, /^(light|belly)$/, /^(head|hide)$/, /^limb$/, /^horn$/, /^(wood|weed)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./alpha_turtle_mueve')(m);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
