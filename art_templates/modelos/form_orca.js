// La forma de la gente del agua: una orca, un torpedo blanco y negro. 4,2 bloques de largo y 1,5 de alto con la aleta. Nada con todo el cuerpo: de la cabeza a la cola va por tramos.
// De su raza le quedan la luz de los ojos y las branquias encendidas detrás de la cabeza, del mismo color que en su piel (art_templates/races).
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('form_orca', [288, 224]);
m.paint = {
    whale: ['0a0c13', '131722', '1d2331', '2a3244', '3d475c', '5b6a82'], pale: ['a9b8c7', 'd2dce5', 'eaf0f4', 'f8fafb', 'ffffff', 'ffffff'], saddle: ['1c242f', '2b3542', '3d4a5a', '52627a', '6b7c92', '8b9bae'],
    pleat: ['8997a8', 'aebac7', 'cfd8e0', 'e6ecf1', 'f5f8fa', 'ffffff'], maw: ['2a0f16', '5c2530', '8a3f4c', 'b0616c', 'd08d94', 'ecc0c2'], skin: ['5c2530', '8a3f4c', 'b0616c', 'c97c86', 'e0a3a8', 'f0c8c8'], beak: ['05070b', '0b0e14', '141924', '202836', '36425a', '566a8a'],
    violet: ['2e1657', '4a2390', '6a35c0', '8a55dc', 'ab7df0', 'd0b2ff'], bone: ['8f8a78', 'b8b29c', 'd8d3bf', 'ebe7d8', 'f7f4ea', 'ffffff'], water: ['3f8fb8', '66b3d2', '92d0e4', 'bde6f1', 'e0f5f9', 'ffffff'], light: ['1c6f7c', '36a8ae', '62d8d2', 'a4faec', 'e6fffa'], glow: ['1c6f7c', '36a8ae', '62d8d2', 'a4faec', 'e6fffa'],
};
const Y = 8;
// Las franjas moradas: nacen en el lomo, caen hacia atrás y se afilan antes de llegar al blanco. Cada una con su largo: [z, arriba, abajo, ancho]
const SLASH = { paint: 'violet', lean: 24, slash: [[-20.5, 13.4, 9.6, 1.6], [-12.6, 15, 8.6, 1.9], [-4.6, 15, 5.4, 2.2], [-0.8, 15, 7.4, 1.7], [3, 15, 9, 1.5], [13.4, 13.6, 8.6, 2], [17.6, 13, 7.2, 1.7], [22.6, 12, 6.6, 1.6], [26.4, 11.5, 6.6, 1.3]] };
// El dibujo de una orca, de una vez para todo el cuerpo: la silla gris tras la aleta, la panza blanca y el brazo blanco que sube por el costado
const ZONES = [
    { paint: 'saddle', oval: [6.6, 13.6, 4.6, 2.6, -14], above: true }, SLASH,
    { paint: 'pale', under: [[-30, 6.6], [-25, 5.2], [-20, 4.3], [-13, 3.6], [-6, 2.6], [1, 2.8], [6, 4], [12, 4.4], [18, 5], [24, 5.6], [34, 6]] },
    { paint: 'pale', oval: [10.5, 6.2, 8, 2.3, 17] },
];
const HIDE = (shade = 0) => ({ shade, zones: ZONES }), DARK = (shade = 0) => ({ shade });
// Un tramo redondo: uno ancho y bajo, otro estrecho y alto y el de en medio. Con tres ya no se ve la caja
const round = (bone, name, z, len, w, h, sheet = bone, y = Y) => {
    const put = (n, W, H, k) => m.box(bone, `${name}_${n}`, [-W / 2, y - H / 2, z], [W, H, len], 'whale', { i: 0.05 * k, sheet, opt: HIDE() });
    put('a', w - 2, h - 2, 2); put('b', w, h - 6 > 2 ? h - 6 : h - 4, 1); put('c', w - 6 > 2 ? w - 6 : w - 4, h, 0);
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, Y, 2]);
round('body', 'trunk', -12, 16, 15, 14, 'torso');
// Las branquias, encendidas
[[-10.6, 4, 12], [-8.9, 5, 10], [-7.2, 4, 8]].forEach(([z, h, lean], i) => m.flat('body', `right_gill_${i + 1}`, [6.85, Y - h / 2 + 0.6, z], [1, h, 1], 'light', { r: [lean, 0, 0], o: [7, Y, z], i: -0.2, opt: { glow: true, shade: 0 } }));

// ── La cabeza: ancha y roma, con la boca hasta debajo del ojo ────────────────
m.bone('head', 'body', [0, Y, -11]);
round('head', 'skull', -17, 6, 14, 13, 'head');
m.box('head', 'face', [-5.5, Y - 3.4, -25], [11, 7, 9], 'whale', { i: 0.1, opt: HIDE() });
m.box('head', 'face_wide', [-6.5, Y - 2.4, -23], [13, 5, 7], 'whale', { i: 0, opt: HIDE() });
m.box('head', 'forehead', [-5, Y - 1.4, -25.4], [10, 7, 10], 'whale', { r: [-20, 0, 0], o: [0, Y + 2, -20.4], i: 0.05, opt: HIDE() });
m.box('head', 'snout', [-4, Y - 3.4, -28], [8, 6, 6], 'whale', { r: [-22, 0, 0], o: [0, Y - 0.6, -25], i: 0, opt: HIDE() });
m.box('head', 'palate', [-3.5, Y - 4.2, -25.6], [7, 1, 11], 'maw', { i: 0 });
m.flat('head', 'right_socket', [5.55, Y - 0.6, -20.6], [1, 2, 2], 'beak', { i: 0 });
m.box('head', 'right_eye', [5.75, Y - 0.1, -20.1], [1, 1, 1], 'light', { i: 0.08, opt: { glow: true, shade: 0.1 } });
// La mancha de detrás del ojo, de una pieza y tumbada sobre el escalón del cráneo: pintada entre varias salía rota
[[6, 2, 0], [4, 3, 0.1]].forEach(([len, h, i], k) => m.box('head', `right_patch_${k + 1}`, [5.75, Y + 3.8 - h / 2, -17.6 - len / 2], [1, h, len], 'whale', { r: [14, 0, 24], o: [6.25, Y + 3.8, -17.6], i: 0.05 + i, sheet: 'head', opt: { shade: 0.06, paint: 'pale' } }));
m.bone('right_lid', 'head', [6.6, Y + 1.4, -19.6]);
m.box('right_lid', 'right_lid', [5.75, Y + 1, -21], [1, 2, 3], 'whale', { i: 0.05, opt: DARK(0.02) });
m.bone('jaw', 'head', [0, Y - 3, -15]);
m.box('jaw', 'jaw', [-4, Y - 6.4, -26.6], [8, 3, 12], 'pleat', { r: [7, 0, 0], o: [0, Y - 3, -15], i: 0, sheet: 'head' });
m.box('jaw', 'jaw_end', [-3, Y - 6, -28], [6, 2, 3], 'pleat', { r: [7, 0, 0], o: [0, Y - 3, -15], i: -0.1, sheet: 'head' });
m.box('jaw', 'tongue', [-2.5, Y - 4, -24.6], [5, 1, 9], 'skin', { r: [7, 0, 0], o: [0, Y - 3, -15], i: -0.15, sheet: 'head' });
// Dientes de orca: gordos y separados, los de arriba entre los de abajo
for (let i = 0; i < 4; i++) {
    m.flat('head', `right_fang_${i + 1}`, [3.1 - (i === 0 ? 0.6 : 0), Y - 4.5, -26.4 + i * 2.3], [1, 1, 1], 'bone', { i: -0.12 });
    m.flat('jaw', `right_tooth_${i + 1}`, [2.9 - (i === 0 ? 0.5 : 0), Y - 3.9, -25.8 + i * 2.3], [1, 1, 1], 'bone', { r: [7, 0, 0], o: [0, Y - 3, -15], i: -0.12 });
}

// ── La aleta del lomo: un filo tumbado por delante y otro casi recto por detrás. Con una mella: no es la primera vez que pelea ─
m.bone('dorsal', 'body', [0, Y + 6.4, -3]);
[[11, 4, 32, -6.6], [8, 4, 10, -2.6], [5, 3, 4, 0]].forEach(([h, len, lean, z], i) => m.box('dorsal', `dorsal_${i + 1}`, [-1, Y + 5.4, z], [2, h, len], 'whale', { i: [0.1, -0.1, -0.2][i], r: [lean, 0, 0], o: [0, Y + 5.6, z + len / 2], sheet: 'fins', opt: { shade: 0.02 * i, zones: [[-4, 16.4], [-2, 20.2]].map(([z, y]) => ({ paint: 'violet', oval: [z, y, 9, 0.85, -26] })) } }));
m.bone('seat', 'body', [0, Y + 7, -10]);
// Los remos: cortos, anchos y redondos
m.bone('right_fin', 'body', [5.6, Y - 4, -9], [0, 26, -18]);
m.box('right_fin', 'right_fin_root', [4.6, Y - 5, -12], [6, 2, 7], 'whale', { i: 0.05, sheet: 'fins', opt: DARK() });
m.bone('right_fin_tip', 'right_fin', [10.2, Y - 4, -8.6]);
m.box('right_fin_tip', 'right_fin_blade', [9.8, Y - 5, -12.4], [6, 2, 8], 'whale', { i: -0.15, sheet: 'fins', opt: DARK() });
m.box('right_fin_tip', 'right_fin_end', [15.2, Y - 5, -11.4], [3, 2, 6], 'whale', { i: -0.3, sheet: 'fins', opt: DARK(0.03) });
// ── De la barriga a la cola: cuatro tramos, cada vez más finos, y las dos palas, blancas por debajo ─
const REST = [[1, 0], [2, 0], [0, 0], [-2, 0]];
const tail = s.build(m, { name: 'tail', parent: 'body', from: [0, Y, 3.4], sign: 1, len: i => [8, 8, 6, 5][i], rest: REST, draw: (i, bone, [, y, z], L) => {
    const [w, h] = [[13, 12], [10, 10], [7, 7], [4, 5]][i];
    if (i < 2) round(bone, bone, z - 1, L + 2, w, h, 'tail', y); else m.box(bone, bone, [-w / 2, y - h / 2, z - 1], [w, h, L + 2], 'whale', { sheet: 'tail', i: 0.1, opt: HIDE() });
} });
m.bone('fluke', tail.last, tail.end);
const [, FY, FZ] = tail.end, BELOW = { shade: 0, zones: [{ paint: 'pale', under: [[0, FY - 0.9], [60, FY - 0.9]] }] };
m.bone('right_fluke', 'fluke', [0.6, FY, FZ], [0, -24, 0]);
m.box('right_fluke', 'right_fluke_root', [0, FY - 1, FZ - 1], [7, 2, 6], 'whale', { i: 0, sheet: 'fins', opt: BELOW });
m.box('right_fluke', 'right_fluke_blade', [6, FY - 1, FZ - 0.2], [4, 2, 5], 'whale', { r: [0, -14, 0], o: [6, FY, FZ], i: -0.2, sheet: 'fins', opt: BELOW });
m.box('right_fluke', 'right_fluke_end', [9.2, FY - 0.5, FZ + 1.4], [3, 1, 3], 'whale', { r: [0, -26, 0], o: [9, FY, FZ + 1], i: 0, sheet: 'fins', opt: DARK(0.02) });

// ── El soplo: el agujero de arriba y el chorro, que solo se ve en «blow» ─────
const SZ = -14;
m.flat('head', 'blowhole', [-1, Y + 5.75, SZ - 0.5], [2, 1, 1], 'beak', { i: -0.05 });
m.bone('spout', 'head', [0, Y + 6.4, SZ]);
m.bone('spout_top', 'spout', [0, Y + 17, SZ]);
[0, 90].forEach((turn, i) => {
    m.plate('spout', `spout_${i + 1}`, [-1.5, Y + 6.2, SZ - 0.5], [3, 12, 1], 'water', { r: [0, turn + 20, 0], o: [0, Y + 6, SZ], sheet: 'water', opt: { torn: 'up', whole: true, shade: 0.1 } });
    m.plate('spout_top', `plume_${i + 1}`, [-5.5, Y + 15, SZ - 0.5], [11, 10, 1], 'water', { r: [0, turn + 60, 0], o: [0, Y + 15, SZ], sheet: 'water', opt: { torn: 'up', whole: true, shade: 0.2 } });
});
const DROPS = [[3.4, 0], [-3, 1.6], [1.4, -3.2], [-2, -2.6], [0.6, 3.4]].map(([x, z], i) => {
    m.bone(`drop_${i + 1}`, 'head', [0, Y + 15, SZ]);
    m.flat(`drop_${i + 1}`, `drop_${i + 1}`, [-0.5, Y + 14.5, SZ - 0.5], [1, 1, 1], 'water', { r: [0, i * 30, 0], o: [0, Y + 15, SZ], i: 0.1, sheet: 'water', opt: { shade: 0.25 } });
    return [x, z];
});
m.mirror();
m.pack([/torso/, /head/, /./]);
require('./form_orca_mueve')(m, s, { REST, DROPS });
m.save(process.argv[2]);
