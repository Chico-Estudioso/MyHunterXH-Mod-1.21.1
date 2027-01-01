// La forma de los caníbales: Rampage. Encorvado, 2,2 bloques de alto, con los brazos casi hasta el suelo y seis mollogones a la espalda que llegan a cuatro. Media cara cubierta de hueso; en
// la otra media, un ojo encendido. limb_1, 3 y 5 son los de la derecha, de arriba abajo; 2, 4 y 6, los de la izquierda. En la punta del primero, grip. Hecho al doble.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('form_rampage', [512, 384]); m.detail = 1;
const P = require('./persona')(m, { flesh: 'burr', rag: 'cloth', bone: 'husk', limb: 'burr', claw: 'husk' }), { cube, limb, sides, skeleton, tan, ramp } = P;
m.paint = { flesh: ramp('2c1c24'), rag: ramp('3c2430'), bone: ramp('e6dfd0'), limb: ramp('b4243a'), claw: ramp('e05060'), dark: ramp('14080c'), eye: ramp('ff3a30'), glow: ramp('ff3a30'), skin: ramp('b08a78') };
skeleton({ hip: [4.6, 33, 0], knee: [5.4, 18, -1], ankle: [5.6, 4, 1], chest: 41, neck: [0, 55, -2], jaw: [0, 58, -2], shoulder: [10.5, 52, 0], elbow: [13, 37, 0], wrist: [14, 21, -1] });
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm', H = n + '_hand', T = n + '_leg', S = n + '_shin', F = n + '_foot';
    cube(A, 'shoulder', at([11.6, 51.4, 0]), [10, 9, 11], 'flesh', [0, 0, -k * 12]); limb(A, 'upper', at([11.4, 50, 0]), at([13, 36, 0]), 7, 7, 'flesh'); limb(B, 'forearm', at([13, 38, 0]), at([14, 21, -1]), 7, 8, 'flesh');
    cube(H, 'palm', at([14.2, 17.6, -1]), [4, 6, 7], 'flesh'); [-3, -0.4, 2.2].forEach((z, i) => { limb(H, 'finger', at([14.4, 16, z]), at([13.6, 9.6, z * 1.3 - 1]), 2, 2, 'flesh'); limb(H, 'nail', at([13.7, 10.4, z * 1.3 - 1]), at([12.6, 5.4, z * 1.4 - 2]), 1, 2, 'claw'); });
    limb(T, 'thigh', at([4.8, 35, 0]), at([5.4, 17, -1]), 9, 10, 'rag'); limb(S, 'shin', at([5.4, 19, -1]), at([5.6, 4, 1]), 7, 7, 'rag'); cube(F, 'foot', at([5.8, 2, -2.4]), [7, 4, 12], 'flesh');
});
cube('body', 'pelvis', [0, 34, 0], [13, 7, 9], 'rag'); cube('body', 'belly', [0, 39, -0.4], [11, 7, 8], 'flesh'); cube('chest', 'ribs', [0, 46.6, -0.4], [19, 12, 12], 'flesh'); cube('chest', 'hump', [0, 51.6, 3], [15, 9, 10], 'flesh', [-16, 0, 0]);
limb('chest', 'neck', [0, 51, -2], [0, 58, -3.4], 7, 7, 'flesh');
cube('head', 'skull', [0, 62.4, -4.4], [11, 11, 12], 'skin'); cube('head', 'mask', [3.2, 62, -10], [6, 12, 3], 'bone'); cube('jaw', 'chin', [0, 56, -6.4], [8, 3, 8], 'skin');
cube('head', 'hair', [0, 66.4, -3], [11, 4, 11], 'dark', [-6, 0, 0], { mat: 'hair' }); limb('head', 'horn', [4, 66, -7], [10.6, 73, -7.4], 4, 4, 'bone'); limb('head', 'horn_tip', [10, 71.6, -7.4], [11, 81, -9.6], 3, 3, 'bone'); limb('head', 'stub', [-4, 66, -7], [-10, 71.4, -7.4], 4, 4, 'limb'); limb('head', 'stub_tip', [-9.4, 70.4, -7.4], [-10.4, 76, -8.4], 2, 2, 'limb');
// Los mollogones. Un rumbo es [sube, lado]: 0 de lado es hacia atrás, 90 a su lado y 180 hacia delante. Salen hacia fuera y caen en arco, como garfios: la cabeza y los cuernos se quedan solos
// arriba. Con los primeros alzados parecía una araña. Cada lado lleva los suyos, de otro largo y con otra curva; los de arriba son los más largos y los de abajo, cortos, cuelgan por detrás
const PATHS = [
    [[26, 66], [42, 82], [18, 95], [-32, 112], [-64, 134]], [[20, 62], [34, 80], [30, 90], [-12, 112], [-58, 140]],
    [[2, 58], [8, 84], [-18, 100], [-54, 112], [-72, 134]], [[8, 54], [2, 82], [-28, 98], [-60, 108], [-50, 146]],
    [[-26, 36], [-30, 62], [-50, 78], [-66, 84], [-34, 110]], [[-20, 32], [-38, 60], [-60, 80], [-50, 96], [-20, 116]],
], BASE = [[6, 53, 5], [5.6, 48, 6.4], [4.6, 42.6, 6]], LEN = [16, 15, 13, 14, 10, 11], THICK = [9, 8, 7, 5, 3];
PATHS.forEach((path, j) => {
    const k = j % 2 ? -1 : 1, n = `limb_${j + 1}`, base = BASE[j >> 1], from = [base[0] * k, base[1], base[2]];
    m.bone(n, 'chest', from);
    const end = s.build(m, { name: n, parent: n, from, sign: 1, len: LEN[j], rest: path.map(([up, side]) => [up, side * k]), draw: (i, bone, [x, y, z], L) => {
        const t = THICK[i];
        m.box(bone, bone, [x - t / 2, y - t / 2, z - 1], [t, t, L + 2], 'burr', { i: i % 2 ? 0 : 0.2, sheet: 'limb', opt: { paint: 'limb', shade: -0.06 + i * 0.04 } });
        if (i === 4) m.box(bone, bone + '_claw', [x - 1, y - 3, z + L - 1], [2, 5, 8], 'husk', { r: [16, 0, 0], o: [x, y, z + L], sheet: 'limb', opt: { paint: 'claw' } });
    } });
    if (n === 'limb_1') m.bone('grip', end.last, end.end);
});
m.pack([/limb/, /./]);
m.animations.silueta = { length: 1, loop: true, bones: {
    root: { position: [[0, [0, -4, 0]]] }, body: { rotation: [[0, [-8, 0, 0]]] }, chest: { rotation: [[0, [-18, 0, 0]]] }, head: { rotation: [[0, [28, 0, 0]]] }, right_arm: { rotation: [[0, [34, 0, 22]]] }, left_arm: { rotation: [[0, [26, 0, -26]]] },
    right_forearm: { rotation: [[0, [24, 0, -10]]] }, left_forearm: { rotation: [[0, [32, 0, 12]]] }, right_leg: { rotation: [[0, [34, 0, 20]]] }, left_leg: { rotation: [[0, [26, 0, -20]]] }, right_shin: { rotation: [[0, [-52, 0, 0]]] }, left_shin: { rotation: [[0, [-44, 0, 0]]] }, right_foot: { rotation: [[0, [18, 0, -20]]] }, left_foot: { rotation: [[0, [18, 0, 20]]] },
} };
m.save(process.argv[2]);
