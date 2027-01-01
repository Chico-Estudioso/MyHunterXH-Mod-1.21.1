// La forma de los caníbales: Rampage. Encorvado, 2,2 bloques de alto, con los brazos casi hasta el suelo y seis mollogones a la espalda que llegan a cuatro. De lejos parece una araña; de cerca
// es un monstruo: carne casi negra que se abre en grietas encendidas, media cara de hueso con la cuenca vacía y, en la otra media, un ojo que arde y una boca que no cierra. Sin sangre: lo que da miedo
// es de qué está hecho. limb_1, 3 y 5 son los de la derecha, de arriba abajo; 2, 4 y 6, los de la izquierda. En la punta del primero, grip. Hecho al doble.
'use strict';
const { Model } = require('./taller');
const m = new Model('form_rampage', [512, 384]); m.detail = 1;
const P = require('./persona')(m, { flesh: 'gash', rag: 'cloth', bone: 'bone', claw: 'bone', dark: 'maw' }), { cube, spot, limb, sides, skeleton, tan, lock, ramp } = P;
const TONES = ['5e141f', '7c1a27', '9c212f', 'bd2b37', 'dc3a40'];
m.paint = {
    flesh: ramp('35222b', { dark: 0.2, light: 1.7 }), rag: ramp('33202c'), band: ramp('8e1f2c'), bone: ['2c1a1a', '5c4238', '8c7462', 'bba78c', 'dccdb2', 'f2e8d2'], claw: ['1c060a', '4a0c14', '86141e', 'c8242a', 'f04438', 'ff8a6a'], crack: ['2a050a', '5a0a12', '8a141c', 'b42026', 'd83030', 'f05040'],
    dark: ramp('1a0a10'), glow: ['6a080c', '9c1014', 'd01c1a', 'f83020', 'ff5638', 'ffae78'], hair: ['0c060a', '160a10', '22101a', '321826', '4a2436', '6a3448'], ...Object.fromEntries(TONES.map((c, i) => ['limb_' + (i + 1), ramp(c, { dark: 0.14 })])),
};
const old = (shade, more = {}) => tan(shade, { worn: 1, ...more });
const meat = (shade, more = {}) => tan(shade, { seam: 'crack', lit: 0.3, open: 0.34, ...more });
skeleton({ hip: [4.6, 33, 0], knee: [5.4, 18, -1], ankle: [5.6, 4, 1], chest: 41, neck: [0, 55, -2], jaw: [0, 58, -2], shoulder: [10.5, 52, 0], elbow: [13, 37, 0], wrist: [14, 21, -1] });

sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm', H = n + '_hand', T = n + '_leg', S = n + '_shin', F = n + '_foot';
    cube(A, 'shoulder', at([11.6, 51.4, 0]), [10, 9, 11], 'flesh', [0, 0, -k * 12], meat(0.04)); limb(A, 'upper', at([11.4, 50, 0]), at([13, 36, 0]), 7, 7, 'flesh', meat(-0.02));
    limb(B, 'forearm', at([13, 38, 0]), at([14.1, 19.6, -1.1]), 7, 8, 'flesh', meat(0, { open: 0.5, lit: 0.4 })); cube(B, 'elbow', at([13.2, 37, 3.4]), [4, 5, 3], 'bone', [24, 0, 0], tan(-0.12));
    limb(B, 'spur', at([15.6, 35, 3.6]), at([17, 27, 5.4]), 2, 3, 'bone', tan(-0.1));
    cube(H, 'palm', at([14.2, 17.6, -1]), [4, 6, 7], 'flesh', [0, 0, 0], meat(0.04));
    [-3.2, -0.5, 2.2].forEach((z, i) => {
        limb(H, 'finger', at([14.6, 16, z]), at([14.2, 11.4, z * 1.3 - 1.2]), 2, 2, 'flesh', tan(0.06)); cube(H, 'knuckle', at([15.4, 14.6, z * 1.1 - 0.3]), [1, 2, 2], 'bone', [0, 0, 0], tan(-0.1));
        limb(H, 'nail', at([14.3, 12.2, z * 1.3 - 1.1]), at([13.6, 7.6, z * 1.45 - 2.2]), 2, 2, 'claw', tan(-0.04)); limb(H, 'nail_tip', at([13.8, 8.4, z * 1.45 - 2]), at([12, 4.6, z * 1.4 - 2.2]), 1, 1, 'claw', tan(0.14));
    });
    limb(H, 'thumb', at([12.6, 18, -3.4]), at([11.2, 13.6, -5]), 2, 2, 'flesh', tan(0.04)); limb(H, 'nail', at([11.3, 14, -4.9]), at([11.6, 9.4, -5.8]), 1, 2, 'claw', tan(0.06));
    limb(T, 'thigh', at([4.8, 35, 0]), at([5.4, 17, -1]), 9, 10, 'rag', tan(0.02)); cube(T, 'rip', at([5, 27, -5.4]), [5, 8, 1], 'flesh', [4, 0, k * 8], meat(-0.08, { open: 0.6, lit: 0.5, big: 3.4 }));
    cube(S, 'knee', at([5.4, 18, -1.2]), [8, 4, 9], 'band', [0, 0, 0], { mat: 'cloth', opt: { shade: 0.06 } }); cube(S, 'kneecap', at([5.4, 18.4, -5.8]), [4, 5, 2], 'bone', [-8, 0, 0], old(-0.08));
    limb(S, 'shin', at([5.4, 17, -1]), at([5.6, 3, 1]), 6, 6, 'flesh', meat(-0.04)); cube(S, 'hem', at([5.5, 13, -0.4]), [8, 8, 8], 'rag', [-7, 0, 0], tan(-0.02, { torn: 'down', whole: 1 }));
    cube(F, 'foot', at([5.8, 2, -2]), [7, 4, 10], 'flesh', [0, 0, 0], tan(0)); [-2.4, 0, 2.4].forEach(x => { cube(F, 'toe', at([5.8 + x, 1.4, -7.4]), [2, 3, 3], 'flesh', [0, 0, 0], tan(0.08)); cube(F, 'toe_nail', at([5.8 + x * 1.08, 1, -9.6]), [1, 2, 3], 'claw', [10, 0, 0], tan(0)); });
});

cube('body', 'pelvis', [0, 34, 0], [13, 7, 9], 'rag'); cube('body', 'sash', [0, 37, 0], [14, 3, 10], 'band', [0, 0, 3], { mat: 'cloth', opt: { shade: 0.05 } }); cube('body', 'belly', [0, 40, -0.4], [11, 7, 8], 'flesh', [0, 0, 0], meat(-0.04, { open: 0.6 }));
cube('chest', 'ribs', [0, 46.6, -0.4], [19, 12, 12], 'flesh', [0, 0, 0], meat(0)); cube('chest', 'hump', [0, 51.6, 3], [15, 9, 10], 'flesh', [-16, 0, 0], meat(0.06));
// El hueso le ha salido por fuera: el esternón y unas costillas que lo abrazan, más por el lado de la máscara
cube('chest', 'sternum', [0.2, 47.6, -7], [2, 9, 2], 'bone', [4, 0, 0], tan(-0.02));
[[51, 9], [48, 9], [45, 8]].forEach(([y, w], i) => { limb('chest', 'rib', [1, y, -6.6], [1 + w * 0.55, y + 0.8 - i * 0.4, -7], 2, 1, 'bone', tan(-0.04)); limb('chest', 'rib', [0.6 + w * 0.55, y + 0.8 - i * 0.4, -7], [9.6, y - 2.4, -6.2], 2, 1, 'bone', tan(-0.1)); limb('chest', 'rib', [9.8, y - 1.8, -6.4], [10, y - 3.4 - i * 0.4, -0.6 - i], 1, 2, 'bone', tan(-0.18)); });
[[50.4, -5, 0.4], [47.4, -3.4, -0.8]].forEach(([y, x, dy]) => limb('chest', 'rib', [-0.6, y, -6.6], [x, y + dy, -7], 2, 1, 'bone', tan(-0.14))); // las de este lado, rotas
cube('chest', 'plate', [12.6, 55.6, 0], [9, 3, 10], 'bone', [0, 0, -14], old(-0.06)); limb('chest', 'plate_horn', [15, 55, -1], [20, 61, -2], 3, 3, 'bone', tan(0)); limb('chest', 'plate_tip', [19.4, 60, -1.9], [20.6, 65, -3.4], 1, 2, 'bone', tan(0.1));
[[56.4, 4.4, 5], [52.4, 8, 6], [47.6, 8.6, 5], [43, 7, 4]].forEach(([y, z, l]) => limb('chest', 'spine', [0, y, z - 1], [0, y + l * 0.55, z + l], 2, 3, 'bone', tan(-0.06)));

// La cabeza. De x = 0 a su derecha, hueso; a su izquierda, carne
limb('chest', 'neck', [0, 51, -2], [0, 58, -3.4], 7, 7, 'flesh', meat(-0.06, { open: 0.7 }));
cube('head', 'skull', [0, 63, -4.2], [11, 10, 12], 'flesh', [0, 0, 0], meat(-0.02, { big: 3.6, open: 0.5, lit: 0.4 })); cube('head', 'gullet', [0, 58, -4.6], [9, 2, 10], 'dark', [0, 0, 0], tan(-0.02));
cube('head', 'brow_bone', [3.3, 66, -10.2], [6, 4, 3], 'bone', [0, 0, 0], old(0.08)); cube('head', 'temple', [5.4, 63, -6.6], [2, 10, 7], 'bone', [0, 0, 0], old(-0.08)); cube('head', 'cheek', [3.6, 60.4, -10.4], [6, 3, 3], 'bone', [0, 0, -6], old(0.02)); cube('head', 'nose', [0.9, 62.8, -10.6], [1, 4, 2], 'bone', [0, 0, 8], tan(0.02));
spot('head', 'pit', [3.6, 63, -9.9], [5, 3, 1], 'dark'); [[4.6, 67, 20], [3.9, 65.2, -30]].forEach(([x, y, r]) => cube('head', 'split', [x, y, -11.3], [1, 2, 1], 'dark', [0, 0, r], { mat: 'light', opt: { shade: -0.5 } }));
cube('head', 'brow', [-3.1, 65.6, -10.4], [6, 3, 2], 'flesh', [0, 0, 14], tan(0.1)); cube('head', 'cheekbone', [-3.8, 60.6, -10.2], [4, 2, 2], 'flesh', [0, 0, 16], tan(0.08));
spot('head', 'socket', [-3, 63.1, -10.2], [5, 3, 1], 'dark', [0, 0, 10]); spot('head', 'eye', [-2.9, 63.1, -10.5], [4, 2, 1], 'glow', [0, 0, 10], { opt: { glow: true, shade: -0.02 } }); spot('head', 'iris', [-2.5, 63.1, -10.7], [2, 1, 1], 'glow', [0, 0, 10], { opt: { glow: true, shade: 0.34 } });
// Los dientes: los de hueso, rectos; los de carne, cada uno por su lado
[[1, 3], [2.8, 2], [4.6, 3]].forEach(([x, h]) => cube('head', 'tooth', [x, 59.4 - h / 2, -10.6], [1, h, 1], 'bone', [0, 0, 0], tan(0.14))); [[-0.8, 2, 4], [-2.6, 4, -6], [-4.4, 3, 10]].forEach(([x, h, r]) => cube('head', 'fang', [x, 60 - h / 2, -10.3], [1, h, 1], 'bone', [0, 0, r], tan(0.1)));
cube('jaw', 'chin', [0, 55.4, -6.2], [9, 3, 9], 'flesh', [0, 0, 0], meat(-0.02, { big: 3.4 })); cube('jaw', 'chin_bone', [2.6, 55, -10.4], [5, 3, 2], 'bone', [0, 0, 6], old(-0.02)); cube('jaw', 'tongue', [0, 57, -6], [5, 1, 7], 'dark', [0, 0, 0], tan(0.1));
[[3.6, 2, 0], [1.8, 3, 4], [0, 2, 0], [-1.8, 4, -4], [-3.6, 3, 8]].forEach(([x, h, r]) => cube('jaw', 'low_tooth', [x, 56.4 + h / 2, -10.1], [1, h, 1], 'bone', [0, 0, r], tan(0.06)));
// Cuernos: el de hueso, entero; el otro, roto a medio crecer
limb('head', 'horn', [4, 66, -7], [9.6, 71.6, -7.4], 5, 4, 'bone', old(-0.02)); limb('head', 'horn', [9, 70.4, -7.3], [11, 76.6, -8.2], 4, 3, 'bone', old(0.04)); limb('head', 'horn', [10.9, 75.6, -8.1], [10.4, 82, -10.2], 2, 2, 'bone', old(0.12));
limb('head', 'stub', [-4, 66, -7], [-9.4, 71, -7.4], 4, 4, 'limb_3', { mat: 'gash', opt: { shade: 0.02, seam: 'crack', lit: 0.8 } }); limb('head', 'stub', [-9, 70, -7.4], [-10.4, 75, -8.2], 2, 3, 'limb_5', { mat: 'gash', opt: { shade: 0.06 } });
// El pelo, a mechones hacia atrás
[[-4, 67.6, -7, -6.4, 69, 4, -7, 65, 9], [-1.4, 68.4, -8, -2, 71, 3, -2.4, 68, 10], [1.8, 68, -7, 2.4, 70.4, 3.4, 2.6, 67, 9.4], [4.4, 67, -4, 6, 67.6, 4, 6, 63, 8]].forEach(([a, b, c, d, e, f, g, h, i]) => lock('head', [[a, b, c], [d, e, f], [g, h, i]], 4, 'hair', 0.02, 3));
cube('head', 'mane', [0, 64, 2], [11, 8, 3], 'hair', [0, 0, 0], { mat: 'hair', opt: { torn: 'down', whole: 1 } });

// Los mollogones. Un rumbo es [sube, lado]: 0 de lado es hacia atrás, 90 a su lado y 180 hacia delante. Salen hacia fuera y caen en arco, como garfios: la cabeza y los cuernos se quedan solos
// arriba. Con los primeros alzados parecía una araña. Cada lado lleva los suyos, de otro largo y con otra curva; los de arriba son los más largos y los de abajo, cortos, cuelgan por detrás
const PATHS = [
    [[26, 66], [42, 82], [18, 95], [-32, 112], [-64, 134]], [[20, 62], [34, 80], [30, 90], [-12, 112], [-58, 140]],
    [[2, 58], [8, 84], [-18, 100], [-54, 112], [-72, 134]], [[8, 54], [2, 82], [-28, 98], [-60, 108], [-50, 146]],
    [[-26, 36], [-30, 62], [-50, 78], [-66, 84], [-34, 110]], [[-20, 32], [-38, 60], [-60, 80], [-50, 96], [-20, 116]],
], BASE = [[6, 53, 5], [5.6, 48, 6.4], [4.6, 42.6, 6]], LEN = [16, 15, 13, 14, 10, 11], THICK = [9, 8, 7, 5, 4];
const REST = PATHS.map((path, j) => path.map(([up, side]) => [up, side * (j % 2 ? -1 : 1)]));
REST.forEach((rest, j) => {
    const k = j % 2 ? -1 : 1, n = `limb_${j + 1}`, [x, y, z] = BASE[j >> 1], from = [x * k, y, z];
    m.bone(n, 'chest', from);
    const end = require('./garfio')(m, { name: n, parent: n, from, len: LEN[j], thick: THICK, rest, tones: TONES.map((_, i) => 'limb_' + (i + 1)), spine: 'bone', blade: j < 4 ? 1 : 0.75 });
    if (!j) m.bone('grip', end.last, end.end);
});
m.pack([/limb/, /./]);
const TIP = (L, d) => [0, -d[1], L - 1 + d[2]]; // la punta de la uña, contada desde el último codo
require('./form_rampage_mueve')(m, { rest: REST, len: LEN, tips: LEN.map((L, j) => TIP(L, require('./garfio').nail(j < 4 ? 1 : 0.75))) });
m.save(process.argv[2]);
