// La forma de los vampiros: un murciélago rojo oscuro, todo orejas. 1,5 bloques de ala a ala y 0,7 de alto como mucho, también volando: tiene que caber por un hueco. Hecho al doble.
//
// Se modela de pie. El ala abierta es la de alas_membrana.js; plegada es otra pieza (right_shut), una capa con el forro rojo, y se cambia una por otra como en el cuervo (wings).
// «hook» está en el techo de su hueco, y de ahí se balancea cuando cuelga. «shoulders» no tiene dibujo: deja las alas llanas aunque el cuerpo vuele tumbado.
'use strict';
const { Model } = require('./taller');
const m = new Model('form_bat', [144, 112]); m.detail = 1;
const LINING = ['3f0610', '6d0b1b', '9c1429', 'c5213a', 'e24656', 'ff8a88'];
m.paint = {
    fur: ['1d060a', '330b12', '4b121b', '661b26', '842a34', 'a8454a'], face: ['14060a', '220a10', '341018', '481820', '60242b', '82383c'], ruff: ['2c0a10', '461219', '621c23', '7f2a2f', '9e4140', 'c4685c'],
    skin: ['12050a', '200911', '320d19', '481323', '641d31', '8a3347'], lining: LINING, scale: ['1a070c', '2c0c14', '40121d', '591b28', '772a36', '9c444a'], beak: ['1c0b0e', '2f1317', '4a1f23', '6c3235', '93504d', 'c48a7c'],
    bone: ['8f8478', 'b8ab9a', 'd8ccb8', 'ebe2d2', 'f7f2e8', 'ffffff'], sonar: ['7a0e1e', 'b81c33', 'e83a4c', 'ff7a78', 'ffc2b8'], glow_cian: ['0a5f8f', '0c86bd', '12a9e0', '1cc8f5', '5fe0ff'], light: ['c40e2a', 'e01432', 'f01c3a', 'ff2440', 'ff5a60'], glow: ['c40e2a', 'e01432', 'f01c3a', 'ff2440', 'ff5a60'],
};
const LINED = [{ paint: 'lining', lining: true }];
const CYAN = { paint: 'glow_cian', glow: true }; // su toque de color: solo en cosas pequeñas, y da un poco de luz
m.bone('root', null, [0, 0, 0]);
m.bone('hook', 'root', [0, 22.2, 0]);
m.bone('body', 'hook', [0, 7.4, 0]);
m.box('body', 'trunk', [-3, 3.4, -2.6], [6, 7, 5], 'fur', { r: [-6, 0, 0], o: [0, 7, 0], i: 0.1, sheet: 'torso' });
m.box('body', 'hump', [-2.5, 7, -0.4], [5, 4, 4], 'fur', { r: [16, 0, 0], o: [0, 9, 1], i: 0.05, sheet: 'torso', opt: { shade: -0.06 } });
m.box('body', 'belly', [-2, 2.6, -3.1], [4, 6, 2], 'fur', { r: [-6, 0, 0], o: [0, 7, 0], sheet: 'torso', opt: { paint: 'ruff', shade: -0.1 } });
// El collar de pelo: más claro, y de punta
m.box('body', 'ruff_front', [-2.5, 8.2, -4.1], [5, 3, 2], 'fur', { r: [22, 0, 0], o: [0, 10, -3], i: 0.25, sheet: 'torso', opt: { paint: 'ruff', shade: 0.06 } });
m.box('body', 'right_ruff', [1.5, 8.4, -2.8], [2, 3, 5], 'fur', { r: [0, 0, -16], o: [2.4, 10, 0], i: 0.15, sheet: 'torso', opt: { paint: 'ruff', shade: -0.02 } });
m.box('body', 'ruff_back', [-2, 9, 1.2], [4, 3, 2], 'fur', { r: [-26, 0, 0], o: [0, 10, 2], i: 0.1, sheet: 'torso', opt: { paint: 'ruff', shade: -0.08 } });
m.plate('body', 'tail_web', [-2, 1.4, 1.6], [4, 3, 1], 'skin', { r: [24, 0, 0], o: [0, 4, 2], sheet: 'legs', opt: { hangs: true, zones: LINED } });

// ── La cabeza. El cuello endereza la postura y la cabeza hace los gestos: así el eco vale encima de cualquiera de los otros ─
m.bone('neck', 'body', [0, 10.4, -0.4]);
m.bone('head', 'neck', [0, 10.6, -1]);
m.box('head', 'skull', [-3, 10, -4.4], [6, 5, 5], 'face', { i: 0.15 });
m.box('head', 'right_cheek', [1.7, 9.6, -4.6], [2, 2, 3], 'fur', { r: [0, 0, -22], o: [2.6, 10.6, -3], i: 0.05, opt: { paint: 'ruff', shade: -0.04 } });
m.box('head', 'snout', [-1.5, 10.3, -6], [3, 2, 2], 'face', { i: 0.02, opt: { shade: 0.12 } });
m.plate('head', 'nose', [-0.5, 11.5, -6.4], [1, 2, 1], 'skin', { r: [-18, 0, 0], o: [0, 12, -5.8], i: 0.12, opt: { paint: 'ruff', shade: 0.06, hangs: true } }); // la hoja de la nariz
m.flat('head', 'right_nostril', [0.3, 11.3, -6.25], [1, 1, 1], 'face', { i: -0.24, opt: { shade: -0.4 } });
m.flat('head', 'right_socket', [0.85, 11.4, -4.7], [2, 2, 1], 'face', { r: [0, 0, 10], o: [2, 12.4, -4.4], i: 0.05, opt: { shade: -0.4 } });
m.flat('head', 'right_eye', [1, 11.7, -4.92], [2, 1, 1], 'light', { r: [0, 0, 14], o: [2, 12.2, -4.4], i: 0.02, opt: { glow: true } });
m.box('head', 'right_brow', [0.7, 13, -5.1], [3, 1, 1], 'fur', { r: [0, 0, 16], o: [2, 13.4, -4.6], i: 0.02, opt: { shade: -0.04 } });
m.bone('right_lid', 'head', [2, 13.4, -4]);
m.flat('right_lid', 'right_lid', [1, 13, -4.62], [2, 1, 1], 'fur', { r: [0, 0, 14], o: [2, 13.4, -4], i: 0.08, opt: { shade: -0.1 } }); // descansa dentro de la frente; al parpadear baja y sale
m.box('head', 'tuft', [-1, 14.5, -4.2], [2, 1, 4], 'fur', { r: [-20, 0, 0], o: [0, 15, -2.6], i: 0.15, opt: { paint: 'ruff', shade: -0.06 } });
m.bone('jaw', 'head', [0, 10.4, -3.6]);
m.box('jaw', 'jaw', [-1, 9.3, -5.7], [2, 1, 3], 'face', { i: 0.1, opt: { shade: -0.06 } });
m.flat('jaw', 'tongue', [-0.5, 9.9, -5.4], [1, 1, 2], 'skin', { i: -0.1, opt: { paint: 'lining', shade: 0.1 } });
m.flat('head', 'right_fang', [0.55, 9.4, -6], [1, 2, 1], 'bone', { i: -0.28 });
// Las orejas: más altas que la cabeza, anchas abajo y en punta, con el forro rojo y su hoja por dentro
m.bone('right_ear', 'head', [2, 14, -1.6], [2, -16, -20]);
const ear = (bone, name, at, size, o = {}) => m.plate(bone, name, at, size, 'skin', { ...o, sheet: 'ear', opt: { hangs: true, shade: 0.04, ...o.opt } });
ear('right_ear', 'right_ear_low', [0, 13.2, -2], [5, 3, 1], { i: 0.1 });
ear('right_ear', 'right_ear_mid', [0.5, 16, -2], [4, 3, 1], { i: 0 });
ear('right_ear', 'right_ear_inner', [1, 13.6, -2.3], [3, 5, 1], { i: -0.12, opt: { paint: 'lining', shade: -0.04 } });
m.flat('right_ear', 'right_ear_leaf', [0.8, 13.6, -3], [1, 2, 1], 'light', { r: [-14, 0, 0], o: [1, 14, -2.4], i: -0.16, opt: CYAN });
m.bone('right_ear_tip', 'right_ear', [2.6, 18.9, -1.5]);
ear('right_ear_tip', 'right_ear_tip', [1.4, 18.8, -2], [2, 2, 1], { i: 0.02 });
ear('right_ear_tip', 'right_ear_point', [1.9, 20.6, -2], [1, 1, 1], { i: -0.08, opt: { shade: -0.04 } });

// ── Las alas ─────────────────────────────────────────────────────────────────
m.bone('shoulders', 'body', [0, 9, -0.6]);
require('./alas_membrana')(m, 'shoulders', [2.4, 9, -0.6], 0.68, { bite: 4, skin: -0.02, tips: CYAN });
for (const c of m.cubes) if (/_web/.test(c.name) && /wing|quill/.test(c.name)) c.opt = { ...c.opt, zones: LINED };
// Plegada, una capa: el hombro con su garra, el costado, la parte de atrás y, en su bisagra, la de delante, que casi se cierra sobre el pecho
m.bone('right_shut', 'body', [3.2, 10.6, 1]);
const cape = (bone, name, at, size, r, o, opt) => m.plate(bone, name, at, size, 'skin', { r, o, sheet: 'cape', opt: { hangs: true, shade: -0.02, zones: LINED, ...opt } });
const rib = (bone, name, at, len, r, o) => {
    m.plate(bone, name, at, [1, len, 1], 'beak', { r, o, i: -0.18, sheet: 'cape', opt: { shade: -0.12 } });
    m.flat(bone, name + '_tip', at, [1, 1, 1], 'light', { r, o, i: -0.1, sheet: 'cape', opt: CYAN });
};
m.box('right_shut', 'right_wrist', [2.9, 9.4, -3.8], [2, 2, 5], 'scale', { r: [10, 0, -8], o: [3.6, 10.4, 0], i: 0.05, sheet: 'cape', opt: { shade: -0.04 } });
m.flat('right_shut', 'right_claw', [3.5, 11, -4.2], [1, 2, 1], 'bone', { r: [-24, 0, -14], o: [4, 11, -3.6], i: -0.2 });
cape('right_shut', 'right_cape_side', [3.3, 0.9, -3.2], [1, 9, 6], [0, 0, 5], [3.8, 10, 0]);
cape('right_shut', 'right_cape_back', [1.2, 1.6, 2.3], [3, 8, 1], [6, -24, 3], [3.8, 10, 2.6], { shade: -0.06 });
rib('right_shut', 'right_rib_1', [4, 0.1, 0.9], 10, [0, 0, 5], [3.8, 10, 0]);
rib('right_shut', 'right_rib_2', [4, 0.1, -1.6], 10, [0, 0, 5], [3.8, 10, 0]);
m.bone('right_shut_front', 'right_shut', [4.2, 6, -3.2]);
cape('right_shut_front', 'right_cape_front', [0.5, 0.6, -4.1], [4, 9, 1], [-5, 0, 3], [3.6, 9.6, -3.4]);
rib('right_shut_front', 'right_rib_3', [3.6, -0.1, -4.4], 10, [-5, 0, 3], [3.6, 9.6, -3.4]);
rib('right_shut_front', 'right_rib_4', [1.9, -0.1, -4.4], 10, [-5, 0, 0], [3.6, 9.6, -3.4]);
m.plate('right_shut_front', 'right_hem', [0, 0.9, -4.3], [1, 8, 1], 'skin', { r: [-5, 0, 3], o: [3.6, 9.6, -3.4], i: 0.06, sheet: 'cape', opt: { hangs: true, paint: 'lining', shade: 0.1 } }); // el canto vuelto, que enseña el forro

// ── Las patas ────────────────────────────────────────────────────────────────
m.bone('right_leg', 'body', [1.5, 3.8, 0.2]);
m.box('right_leg', 'right_thigh', [0.6, 2.2, -0.8], [2, 2, 2], 'fur', { i: 0.05, sheet: 'legs', opt: { shade: -0.06 } });
m.box('right_leg', 'right_shank', [1, 0.6, -0.3], [1, 2, 1], 'beak', { i: 0.12, sheet: 'legs' });
m.bone('right_foot', 'right_leg', [1.5, 0.6, 0.2]);
[-1, 0, 1].forEach(i => m.box('right_foot', `right_toe_${i + 2}`, [1 + i * 0.7, 0, -1.8], [1, 1, 2], 'beak', { r: [0, i * -16, 0], o: [1.5, 0.5, 0], i: -0.14, sheet: 'legs', opt: { shade: 0.1, tip: 1 } }));

// ── El eco: dos aros que salen de la boca. Solo se ven en «echo» ─────────────
for (const i of [1, 2]) {
    m.bone(`ring_${i}`, 'head', [0, 10.8, -7]);
    m.plate(`ring_${i}`, `ring_${i}`, [-3, 7.8, -7.5], [6, 6, 1], 'sonar', { i: -0.3, sheet: 'ring', opt: { rings: [[i === 1 ? 0.74 : 0.8, 0.98]], ...(i === 2 && { paint: 'glow_cian' }) } });
}
m.mirror();
m.pack([/torso/, /wing|quill/, /cape/, /./]);
require('./form_bat_mueve')(m);
m.save(process.argv[2]);
