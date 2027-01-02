// El tigre de la Tinta viva: pintado de un tirón. El lomo es un solo brochazo que sigue hasta la punta de la cola y se seca allí; lo demás, aguada, con las rayas encima.
'use strict';
const { Model } = require('./taller'), T = require('./tinta');
const m = new Model('ink_tiger', [160, 112]);
m.paint = T.PAINT;
const { stroke, blob, eye, drip } = T.of(m);
require('./cuerpo4')(m, { legs: 0.6, long: 1.1, deep: 0.8, fill: false, neck: { long: 0.5, angles: [-80, -66, -4] }, tail: { count: 0 } });
const B = Object.fromEntries(m.bones.map(b => [b.name, b.pivot])), [, Y, Z] = B.head;

// ── El cuerpo: tres manchas de aguada, con las rayas que cruzan de una a otra ─
const under = { paint: 'pale', under: [[-14, 9.4], [-3, 8.4], [4, 9], [12, 10.4]] };
const coat = { rough: 1.4, zones: [under, { paint: 'ink', lean: 14, slash: [[-10.4, 19, 10.4, 1.5], [-6.6, 19, 8.4, 2], [-2.6, 18, 10.4, 1.4], [1.2, 18, 8.6, 2], [5.2, 18, 10.4, 1.5], [9, 18, 9, 2]] }] };
blob('chest', 'ribs', [0, 12.3, -6.4], [9, 9, 9], { ...coat });
blob('chest', 'withers', [0, 15.9, -6.6], [7, 4, 7], { ...coat, r: [6, 0, 0] });
blob('body', 'barrel', [0, 12.2, 0.6], [8, 8, 9], { ...coat, i: -0.1 });
blob('hips', 'loin', [0, 12.5, 6.2], [8, 8, 7], { ...coat });
blob('hips', 'rump', [0, 13.3, 9.2], [7, 6, 5], { ...coat, r: [-18, 0, 0] });
// El brochazo del lomo
stroke('chest', 'spine_1', [0, 18, -10.4], [0, 17.8, -2.6], 4, 2, { shade: 0.03 });
stroke('body', 'spine_2', [0, 17, -3.6], [0, 16.5, 5], 3, 2, { shade: 0.02 });
stroke('hips', 'spine_3', [0, 16.6, 3.8], [0, 16.1, 11.6], 4, 2, { shade: 0.03 });
// Y los que se le escapan por los lados, secos al final
stroke('chest', 'right_flank', [4.7, 9.6, -6], [4.6, 8.6, 3.6], 1, 2, { dry: 1, from: 0.35 });
stroke('hips', 'right_haunch', [3.9, 16, 5], [3.9, 13.4, 14.6], 1, 3, { dry: 1, from: 0.3 });

// ── El cuello y la cabeza, que lleva más baja que los hombros ─
blob('neck', 'neck_base', [0, B.neck[1] + 1.4, B.neck[2] - 0.2], [7, 6, 7], { zones: [{ paint: 'ink', slash: [[-7.6, 99, 0, 1.6]] }] });
blob('neck_top', 'neck_upper', [0, B.neck_top[1] + 1.4, B.neck_top[2] - 0.3], [6, 5, 6], {});
stroke('neck', 'scruff', [0, B.neck[1] - 1, B.neck[2] + 3.6], [0, B.neck[1] + 6, B.neck[2] + 3.4], 4, 2, {});
blob('head', 'skull', [0, Y + 0.6, Z - 2.6], [8, 7, 7], { sheet: 'head', shade: 0.06 });
blob('head', 'muzzle', [0, Y - 1.2, Z - 7.3], [5, 3, 4], { sheet: 'head', paint: 'pale', shade: 0.04 });
blob('head', 'bridge', [0, Y + 0.9, Z - 6.8], [3, 2, 4], { sheet: 'head', paint: 'wash', r: [-14, 0, 0], shade: 0.1 });
blob('head', 'nose', [0, Y + 0.1, Z - 9.2], [3, 1, 1], { sheet: 'head', paint: 'ink', shade: -0.1, i: 0.15 });
blob('jaw', 'chin', [0, Y - 2.9, Z - 6.5], [4, 2, 5], { sheet: 'head', paint: 'pale', shade: -0.02 });
blob('jaw', 'tongue', [0, Y - 1.9, Z - 6.2], [3, 1, 4], { sheet: 'head', paint: 'ink', shade: -0.1, i: -0.1 });
stroke('jaw', 'beard', [0, Y - 3.4, Z - 7], [0, Y - 7, Z - 5.4], 3, 1, { sheet: 'head', dry: 1, from: 0.3 });
for (const [n, x, z, h] of [['fang', 1.7, Z - 8.7, 2]]) m.flat('head', 'right_' + n, [x - 0.45, Y - 2.6 - h + 0.6, z - 0.45], [0.9, h, 0.9], 'ink', { sheet: 'small', opt: { paint: 'tooth', shade: 0.3 } });
m.flat('jaw', 'right_low_fang', [1.1, Y - 2.1, Z - 8.9], [0.8, 1.4, 0.8], 'ink', { sheet: 'small', opt: { paint: 'tooth', shade: 0.3 } });
// Cejas, mejillas y bigotes: un trazo cada uno
stroke('head', 'right_brow', [0.8, Y + 2.1, Z - 6.6], [4.4, Y + 3.3, Z - 5.4], 1, 2, { sheet: 'head' });
stroke('head', 'right_cheek', [3.3, Y - 0.2, Z - 5.2], [6.1, Y - 2.6, Z + 1.6], 1, 4, { sheet: 'head', dry: 1, from: 0.35 });
stroke('head', 'right_cheek_low', [3, Y - 1.8, Z - 5.4], [4.7, Y - 5, Z - 0.2], 1, 3, { sheet: 'head', dry: 1, from: 0.3, paint: 'wash', shade: -0.1 });
stroke('head', 'right_whisker', [2.3, Y - 0.9, Z - 8.1], [7.6, Y - 0.3, Z - 6.8], 1, 1, { sheet: 'head', dry: 1, from: 0.5 });
stroke('head', 'right_whisker_low', [2.3, Y - 1.7, Z - 8], [7, Y - 2.7, Z - 6.6], 1, 1, { sheet: 'head', dry: 1, from: 0.5 });
eye('head', 'right_eye', [2.5, Y + 1.2, Z - 6.1], [2.2, 1.1, 0.8], [0, 0, 16]);
m.flat('head', 'right_pupil', [2, Y + 0.7, Z - 6.7], [0.6, 1.1, 0.6], 'husk', { r: [0, 0, 16], o: [2.5, Y + 1.2, Z - 6.1], sheet: 'small', opt: { paint: 'ink', shade: -0.3 } });
// La marca de la frente: tres rayas y una que las cruza
[[4, 4, -4.6], [3, 4.25, -3.1], [4, 4.3, -1.5]].forEach(([w, y, z], i) => m.flat('head', 'mark_' + (i + 1), [-w / 2, Y + y - 0.5, Z + z - 0.4], [w, 0.7, 0.8], 'husk', { sheet: 'small', opt: { paint: 'ink', shade: -0.1 } }));
m.flat('head', 'mark_cross', [-0.4, Y + 3.5, Z - 5], [0.8, 0.9, 4.2], 'husk', { sheet: 'small', opt: { paint: 'ink', shade: -0.1 } });
const [ex, ey, ez] = B.right_ear;
blob('right_ear', 'right_ear', [ex + 0.9, ey + 0.9, ez + 0.4], [3, 3, 2], { sheet: 'head', paint: 'ink', shade: 0.02 });
blob('right_ear', 'right_ear_in', [ex + 0.9, ey + 0.7, ez - 0.7], [2, 2, 1], { sheet: 'head', paint: 'pale' });

// ── Las patas: un brochazo que se apoya arriba y acaba en una gota, que es la zarpa ─
const leg = (bone, name, a, b, w, t, more) => stroke(bone, name, a, b, w, t, { paint: 'wash', sheet: 'limb', over: 1, ...more });
const paw = (bone, x, z, n) => {
    blob(bone, n + '_paw', [x, 1.2, z - 1], [4, 2, 5], { sheet: 'limb', paint: 'ink', shade: 0.05, i: 0.2 });
    for (let i = 0; i < 3; i++) m.flat(bone, `${n}_claw_${i + 1}`, [x - 1.7 + i * 1.3, 0.1, z - 4.5], [0.8, 0.9, 1.4], 'ink', { sheet: 'small', opt: { paint: 'tooth', shade: 0.2 } });
};
{
    const [x, hy, hz] = B.front_right_leg, k = B.front_right_shin, f = B.front_right_hoof;
    leg('front_right_leg', 'front_right_shoulder', [x + 0.7, 13.6, hz - 1.4], [x + 0.2, k[1] + 1, k[2]], 4, 5, { zones: [{ paint: 'ink', lean: -24, slash: [[-9.4, 14, 9.4, 1.7], [-6.4, 11, 5, 1.7]] }] });
    stroke('front_right_leg', 'front_right_elbow', [x + 1.2, k[1] + 4, k[2] + 1.4], [x + 1.6, k[1] + 0.6, k[2] + 6], 1, 2, { sheet: 'limb', dry: 1, from: 0.25 });
    leg('front_right_shin', 'front_right_forearm', [x, k[1] + 1.6, k[2]], [x, 1.6, f[2] - 0.1], 3, 4, {});
    blob('front_right_shin', 'front_right_band', [x, 4.4, k[2] - 0.05], [3, 1, 4], { sheet: 'limb', paint: 'ink', i: 0.25 });
    paw('front_right_hoof', f[0], f[2], 'front_right');
}
{
    const [x, hy, hz] = B.back_right_leg, k = B.back_right_shin, a = B.back_right_foot, f = B.back_right_hoof;
    leg('back_right_leg', 'back_right_thigh', [x + 0.5, 14.2, hz + 1], [x + 0.1, k[1] + 0.4, k[2] + 0.2], 4, 6, { zones: [{ paint: 'ink', lean: -20, slash: [[7, 15, 9.4, 1.8], [9.6, 11.4, 6, 1.8]] }] });
    leg('back_right_shin', 'back_right_gaskin', [x, k[1] + 1.2, k[2]], [x, a[1], a[2] - 0.4], 3, 4, {});
    stroke('back_right_foot', 'back_right_heel', [x, a[1] - 0.6, a[2]], [x, a[1] + 2.4, a[2] + 4.4], 1, 2, { sheet: 'limb', dry: 1, from: 0.25 });
    leg('back_right_foot', 'back_right_cannon', [x, a[1] + 0.9, a[2]], [x, 1.6, f[2] + 0.2], 3, 3, {});
    blob('back_right_foot', 'back_right_band', [x, 3.6, f[2] + 0.1], [3, 1, 3], { sheet: 'limb', paint: 'ink', i: 0.25 });
    paw('back_right_hoof', f[0], f[2], 'back_right');
}

// ── La cola: el brochazo que no se ha levantado del papel. Sube en curva y acaba a cerdas ─
const TAIL = [-34, -18, 26, 40, 34, 8];
let at = [0, 15.6, 11];
TAIL.forEach((turn, i) => {
    m.bone(`tail_${i + 1}`, i ? `tail_${i}` : 'hips', at, [turn, 0, 0]);
    const w = [3, 3, 3, 3, 4, 3][i], n = i === 5 ? 7 : 5;
    m.box(`tail_${i + 1}`, `tail_${i + 1}`, [-w / 2, at[1] - w / 2, at[2] - 0.5], [w, w, n], 'ink', { sheet: 'limb', i: i % 2 ? 0.05 : 0, opt: { paint: i % 2 && i < 4 ? 'wash' : 'ink', shade: 0.03, flow: 'z', ...(i === 5 ? { dry: 1, from: 0.2 } : {}) } });
    at = [0, at[1], at[2] + 4.2];
});
drip('chest', 1, [1.6, 7.9, -5]); drip('body', 2, [-1.4, 8.3, 1.4]); drip('hips', 3, [1, 8.6, 6]);
m.mirror();
m.pack([/body/, /head/, /limb/, /small/, /./]);
if (!process.env.SIN_MOVER) require('./ink_tiger_mueve')(m, { TAIL });
m.save(process.argv[2]);
