// La forma de la gente del agua: una orca, un torpedo blanco y negro. 4,2 bloques de largo y 1,5 de alto con la aleta. Nada con todo el cuerpo: de la cabeza a la cola va por tramos.
'use strict';
const { Model } = require('./taller');
const { ramp } = require('./persona');
const s = require('./serpiente');
const m = new Model('form_orca', [224, 176]);
m.paint = { whale: ramp('1e222c'), pleat: ramp('dfe4ea'), maw: ramp('8a3a44'), beak: ramp('e8e4d8'), light: ramp('bfe8ff'), glow: ramp('bfe8ff') };
const Y = 8, HIDE = (shade = 0) => ({ shade });
// Un tramo redondo: uno ancho y bajo, otro estrecho y alto y el de en medio. Con tres ya no se ve la caja
const round = (bone, name, z, len, w, h, sheet = bone, y = Y, r) => {
    const put = (n, W, H, k) => m.box(bone, `${name}_${n}`, [-W / 2, y - H / 2, z], [W, H, len], 'whale', { r, o: r && [0, y, z + len / 2], i: 0.05 * k, sheet, opt: HIDE(-0.02 * k) });
    put('a', w - 2, h - 2, 2); put('b', w, h - 6 > 2 ? h - 6 : h - 4, 1); put('c', w - 6 > 2 ? w - 6 : w - 4, h, 0);
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, Y, 2]);
round('body', 'trunk', -12, 16, 15, 14, 'torso');
m.bone('head', 'body', [0, Y, -11]);
round('head', 'skull', -17, 6, 14, 13, 'head');
// El morro: un centro recto y dos cajas giradas que le redondean la frente y la punta. A cajas rectas salía una escalera
m.box('head', 'face', [-5.5, Y - 4, -25], [11, 7, 9], 'whale', { i: 0.1, opt: HIDE(0.01) });
m.box('head', 'face_wide', [-6.5, Y - 2.6, -23], [13, 5, 7], 'whale', { i: 0, opt: HIDE(0) });
m.box('head', 'forehead', [-5, Y - 1.4, -25.4], [10, 7, 10], 'whale', { r: [-20, 0, 0], o: [0, Y + 2, -20.4], i: 0.05, opt: HIDE(0.03) });
m.box('head', 'snout', [-4, Y - 3.8, -28], [8, 6, 6], 'whale', { r: [-22, 0, 0], o: [0, Y - 0.6, -25], i: 0, opt: HIDE(0.04) });
m.bone('jaw', 'head', [0, Y - 3, -15]);
m.box('jaw', 'jaw', [-4, Y - 6, -26.6], [8, 3, 12], 'pleat', { r: [7, 0, 0], o: [0, Y - 3, -15], i: 0.1, sheet: 'head' });
// La aleta del lomo, alta y en punta: un filo tumbado por delante y otro casi recto por detrás, que se juntan arriba
m.bone('dorsal', 'body', [0, Y + 6.4, -3]);
[[11, 4, 32, -6.6], [8, 4, 10, -2.6], [5, 3, 4, 0]].forEach(([h, len, lean, z], i) => m.box('dorsal', `dorsal_${i + 1}`, [-1, Y + 5.4, z], [2, h, len], 'whale', { i: [0.1, -0.1, -0.2][i], r: [lean, 0, 0], o: [0, Y + 5.6, z + len / 2], sheet: 'fins', opt: HIDE(0.02 * i) }));
m.bone('seat', 'body', [0, Y + 7, -10]);
// Los remos: cortos, anchos y redondos
m.bone('right_fin', 'body', [5.6, Y - 4, -9], [0, 26, -18]);
m.box('right_fin', 'right_fin_root', [4.6, Y - 5, -12], [6, 2, 7], 'whale', { i: 0.05, sheet: 'fins' });
m.bone('right_fin_tip', 'right_fin', [10.2, Y - 4, -8.6]);
m.box('right_fin_tip', 'right_fin_blade', [9.8, Y - 5, -12.4], [6, 2, 8], 'whale', { i: -0.15, sheet: 'fins' });
m.box('right_fin_tip', 'right_fin_end', [15.2, Y - 5, -11.4], [3, 2, 6], 'whale', { i: -0.3, sheet: 'fins' });
// De la barriga a la cola: cuatro tramos, cada vez más finos, y las dos palas
const tail = s.build(m, { name: 'tail', parent: 'body', from: [0, Y, 3.4], sign: 1, len: i => [8, 8, 6, 5][i], rest: [[1, 0], [2, 0], [0, 0], [-2, 0]], draw: (i, bone, [, y, z], L) => {
    const [w, h] = [[13, 12], [10, 10], [7, 7], [4, 5]][i];
    if (i < 2) round(bone, bone, z - 1, L + 2, w, h, 'tail', y); else m.box(bone, bone, [-w / 2, y - h / 2, z - 1], [w, h, L + 2], 'whale', { sheet: 'tail', i: 0.1 });
} });
m.bone('fluke', tail.last, tail.end);
const [, FY, FZ] = tail.end;
m.bone('right_fluke', 'fluke', [0.6, FY, FZ], [0, -24, 0]);
m.box('right_fluke', 'right_fluke_root', [0, FY - 1, FZ - 1], [7, 2, 6], 'whale', { i: 0, sheet: 'fins' });
m.box('right_fluke', 'right_fluke_blade', [6, FY - 1, FZ - 0.2], [4, 2, 5], 'whale', { r: [0, -14, 0], o: [6, FY, FZ], i: -0.2, sheet: 'fins' });
m.box('right_fluke', 'right_fluke_end', [9.2, FY - 0.5, FZ + 1.4], [3, 1, 3], 'whale', { r: [0, -26, 0], o: [9, FY, FZ + 1], i: 0, sheet: 'fins' });
m.mirror();
m.pack([/torso/, /head/, /./]);
m.animations.silueta = { length: 1, loop: true, bones: { tail_2: { rotation: [[0, [-5, 0, 0]]] }, tail_3: { rotation: [[0, [-8, 0, 0]]] }, tail_4: { rotation: [[0, [-8, 0, 0]]] }, jaw: { rotation: [[0, [0, 0, 0]]] } } };
m.save(process.argv[2]);
