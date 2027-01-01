// El acechador, la alfa del pantano. Echado es un islote: musgo, setas, cañas y un árbol seco con dos capullos de seda colgando. Cuando alguien lo pisa, el islote se levanta sobre ocho patas.
// La mandíbula es de hueso, en U y con los cinco dientes por fuera: es su trofeo. Por dentro es todo veneno, y le brilla en las glándulas y en la rendija entre el caparazón y el musgo.
'use strict';
const { Model } = require('./taller');
const m = new Model('alpha_stalker', [256, 224]);
m.paint = {
    shell: ['090b06', '15190d', '242b17', '394325', '5b673c', '929c68'],
    limb: ['0b0b08', '191a12', '2b2e20', '444a33', '6c7353', 'a8ad88'],
    band: ['2c2c1c', '4e4f34', '767750', '9c9c70', 'c0be94', 'e4e0c0'],
    belly: ['14140a', '2a2a18', '46452a', '686641', '928e60', 'c2bc90'],
    moss: ['101a0a', '203214', '35501f', '52722c', '7c9c42', 'b6cc74'],
    wood: ['19130b', '302618', '4b3d29', '6d5b3f', '968260', 'c8b894'],
    bone: ['4a4434', '7c735a', 'aaa080', 'cec6a4', 'e8e2c8', 'fbf8ea'],
    silk: ['5e645c', '8e968a', 'b4bcae', 'd4dacb', 'eaeee2', 'ffffff'],
    cap: ['2c0c08', '581a12', '8c2e1e', 'ba5034', 'de8a64', 'f8d0b0'],
    dark: ['050604', '0a0c07', '12150c', '1c2013', '2c321e', '454c30'],
    light: ['2a4c06', '5a9210', '8ccc26', 'b6ea54', 'eaffae'],
    glow: ['2a4c06', '5a9210', '8ccc26', 'b6ea54', 'eaffae'],
};
const RAD = Math.PI / 180, P = (paint, shade = 0, more = {}) => ({ paint, shade, ...more });
const at = (bone, name, mid, size, mat, paint, o = {}) => { const { shade, more = {}, sheet = paint, ...rest } = o; return m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { o: mid, sheet, ...rest, opt: P(paint, shade, more) }); };
const glow = (bone, name, mid, size, shade = -0.1, o = {}) => m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, 'light', { o: mid, sheet: 'light', ...o, opt: { glow: true, shade } });
// Musgo que cuelga de un borde: un hueso arriba, para que se meza. turn: hacia dónde mira
const drape = (bone, name, [x, y, z], w, len, turn = 0, shade = 0, rot = [0, 0, 0]) => {
    m.bone(name, bone, [x, y, z], rot);
    m.plate(name, name, [x - w / 2, y - len, z - 0.5], [w, len, 1], 'hair', { r: [0, turn, 0], o: [x, y, z], sheet: 'moss', opt: P('moss', shade - 0.2, { flow: 'down', torn: 'down', whole: true }) });
};

// ── El pecho: bajo y ancho, que de ahí salen las ocho patas ──────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 11, 0]);
at('body', 'chest', [0, 11, -5], [12, 6, 16], 'husk', 'shell', { shade: -0.04 });
at('body', 'chest_top', [0, 14.4, -5.4], [10, 2, 13], 'husk', 'shell', { shade: 0.06 });
at('body', 'sternum', [0, 7.6, -5], [7, 2, 12], 'husk', 'belly', { shade: -0.1 });
at('body', 'chest_ridge', [0, 15.8, -4], [3, 2, 9], 'husk', 'shell', { r: [-4, 0, 0], shade: 0.12 });
at('body', 'chest_moss', [-2.6, 15.8, -6], [6, 2, 7], 'fur', 'moss', { r: [2, 14, 5], shade: -0.06 });
at('body', 'chest_moss_2', [3.2, 15.3, -2.4], [5, 2, 6], 'fur', 'moss', { r: [-3, -20, -8], i: -0.1, shade: -0.02 });

// ── La cabeza: dos ojos grandes de frente, otros seis repartidos y la mandíbula ─
m.bone('head', 'body', [0, 12, -11.5]);
at('head', 'skull', [0, 12.4, -15], [10, 6, 8], 'husk', 'shell', { shade: 0, sheet: 'head' });
at('head', 'brow', [0, 15.9, -16], [11, 2, 7], 'husk', 'shell', { r: [14, 0, 0], shade: 0.1, sheet: 'head' });
at('head', 'right_cheek', [5, 11.4, -14.6], [2, 5, 6], 'husk', 'shell', { r: [0, -10, 8], shade: -0.04, sheet: 'head' });
at('head', 'palate', [0, 9.3, -14.6], [7, 1, 8], 'maw', 'dark', { shade: -0.05, sheet: 'head' });
at('head', 'nose', [0, 11.2, -19], [2, 3, 1], 'husk', 'shell', { shade: 0.08, sheet: 'head' });
at('head', 'right_socket', [2.9, 13, -18.8], [5, 4, 1], 'husk', 'dark', { r: [0, -8, 0], shade: -0.1, sheet: 'head' });
m.bone('eyes', 'head', [0, 13, -18.6]);
glow('eyes', 'right_eye', [2.9, 13, -19], [4, 3, 2], -0.04, { r: [0, -8, 0] });
glow('eyes', 'right_eye_2', [5.6, 13.2, -17], [2, 2, 2], -0.14, { r: [0, -36, 0] });
glow('eyes', 'right_eye_3', [6, 13.8, -13.8], [1, 2, 2], -0.2);
glow('eyes', 'right_eye_4', [1.6, 16.9, -18.8], [2, 1, 1], -0.14, { r: [14, 0, 0], i: -0.1 });
m.bone('pupils', 'eyes', [0, 13, -20]);
at('pupils', 'right_pupil', [2.9, 13, -19.7], [1, 3, 1], 'skin', 'dark', { r: [0, -8, 0], i: -0.12, shade: -0.3, sheet: 'head' });
at('head', 'hood', [0.4, 17.6, -16.2], [11, 2, 8], 'fur', 'moss', { r: [10, -4, 2], shade: -0.04 });
drape('head', 'fringe_1', [-4.2, 18.2, -19.8], 4, 4, 6, -0.02, [-8, 0, 0]);
drape('head', 'fringe_2', [0.6, 18.3, -20], 4, 2, 0, 0.04, [-10, 0, 0]);
drape('head', 'fringe_3', [5, 18, -19.4], 4, 5, -16, -0.06, [-8, 0, 0]);

m.bone('throat', 'head', [0, 9.6, -13]);
glow('throat', 'throat', [0, 9, -12.6], [5, 2, 4], -0.1);
m.bone('jaw', 'head', [0, 9.4, -11.6], [-4, 0, 0]);
at('jaw', 'right_ramus', [4.7, 9.4, -12.2], [2, 5, 3], 'bone', 'bone', { r: [-12, 0, 0], shade: -0.12 });
at('jaw', 'right_mandible', [4.6, 7.8, -16], [2, 3, 8], 'bone', 'bone', { r: [0, 6, 0], shade: -0.04 });
at('jaw', 'right_jaw_corner', [3.2, 7.4, -20], [4, 3, 3], 'bone', 'bone', { r: [0, 30, 0], i: 0.05, shade: 0 });
at('jaw', 'chin', [0, 7, -21], [5, 4, 2], 'bone', 'bone', { i: 0.1, shade: 0.04 });
at('jaw', 'tongue', [0, 7.4, -15.6], [6, 1, 8], 'maw', 'dark', { shade: 0.1, sheet: 'head' });
// Los cinco dientes: uno en medio y dos por lado, por fuera del morro
at('jaw', 'tooth', [0, 10, -21.2], [2, 4, 2], 'bone', 'bone', { r: [-6, 0, 0], i: -0.1, shade: 0.16 });
at('jaw', 'right_tooth_1', [2.9, 10.2, -20.7], [2, 4, 2], 'bone', 'bone', { r: [-5, 20, -5], i: -0.15, shade: 0.14 });
at('jaw', 'right_tooth_2', [5, 10.6, -18.2], [2, 5, 2], 'bone', 'bone', { r: [0, 40, -9], i: -0.1, shade: 0.12 });
m.bone('right_palp', 'head', [5.4, 9.8, -14], [0, 62, 0]);
at('right_palp', 'right_palp', [9, 9.8, -14], [8, 2, 2], 'husk', 'limb', { shade: 0.04 });
m.bone('right_palp_tip', 'right_palp', [12.6, 9.8, -14], [0, 24, -58]);
at('right_palp_tip', 'right_palp_tip', [15.4, 9.8, -14], [7, 2, 2], 'husk', 'band', { i: -0.1, shade: 0 });

// ── El vientre, que es el islote ─────────────────────────────────────────────
m.bone('abdomen', 'body', [0, 12, 2], [-5, 0, 0]);
at('abdomen', 'waist', [0, 11.6, 3.4], [7, 6, 5], 'husk', 'limb', { shade: -0.1 });
at('abdomen', 'hump', [0, 12.6, 13], [16, 10, 18], 'husk', 'shell', { shade: 0 });
at('abdomen', 'right_side', [8.6, 12.4, 13], [3, 7, 14], 'husk', 'shell', { r: [0, 0, 6], shade: 0.05 });
at('abdomen', 'hump_back', [0, 12.2, 22.8], [11, 8, 3], 'husk', 'shell', { shade: 0.04 });
at('abdomen', 'hump_front', [0, 13.6, 4.4], [11, 7, 3], 'husk', 'shell', { shade: 0.03 });
at('abdomen', 'belly', [0, 7.2, 13], [11, 2, 15], 'husk', 'belly', { shade: -0.08 });
m.bone('glands', 'abdomen', [0, 9, 13]);
[[7.4, 8.8, 7.4, 4], [8, 8.8, 13, 5], [7.2, 8.8, 18.8, 4]].forEach(([x, y, z, s], i) => glow('glands', `right_gland_${i + 1}`, [x, y, z], [4, s, s], -0.2 + i * 0.03, { r: [0, 0, -8] }));
m.bone('glow', 'abdomen', [0, 17.4, 13]);
glow('glow', 'seam', [0, 17.6, 13], [15, 2, 17], -0.02);
m.bone('spinner', 'abdomen', [0, 10.4, 23.6]);
at('spinner', 'spinneret', [0, 10.4, 25.2], [4, 3, 4], 'husk', 'limb', { shade: 0 });
at('spinner', 'right_spinneret', [2.3, 9.4, 26], [2, 2, 5], 'husk', 'band', { r: [14, 14, 0], shade: -0.02 });
m.bone('thread', 'spinner', [0, 10.2, 27.2]);
m.plate('thread', 'thread', [-1, 2.4, 26.8], [2, 8, 1], 'hair', { sheet: 'silk', opt: P('silk', 0, { flow: 'down', tip: 1 }) });

// La capa de musgo: cuelga del borde y lleva encima todo lo demás. Es un hueso aparte: cuando se enfada se le levanta
m.bone('cap', 'abdomen', [0, 18.4, 5]);
at('cap', 'peat', [0, 16.6, 13], [10, 4, 12], 'bark', 'wood', { shade: -0.2 }); // lo que lo une al lomo
at('cap', 'turf', [0, 19.4, 13], [18, 3, 19], 'fur', 'moss', { shade: -0.1 });
at('cap', 'turf_2', [-1.4, 21.4, 13.6], [13, 2, 14], 'fur', 'moss', { r: [0, 9, 0], shade: -0.03 });
at('cap', 'turf_3', [1.8, 22.8, 14.4], [8, 2, 9], 'fur', 'moss', { r: [0, -14, 0], shade: 0.05 });
at('cap', 'stone', [-6.2, 21.6, 7.6], [5, 3, 4], 'rock', 'limb', { r: [6, 24, -8], shade: 0.1 });
[[9, 9, 7, 6], [9.2, 14.4, 6, 8], [8.8, 19.4, 6, 6]].forEach(([x, z, w, len], i) => { drape('cap', `right_moss_${i + 1}`, [x, 19.4, z], w, len, 90, -0.06 + i * 0.03); });
drape('cap', 'moss_back', [-2.4, 19.2, 22.6], 8, 7, 0, 0); drape('cap', 'moss_back_2', [5, 19.4, 22.8], 6, 4, 0, 0.05);

// El árbol seco, y lo que cuelga de él
m.bone('tree', 'cap', [3, 22, 15], [-10, 0, -9]);
const wood = (name, mid, size, r, shade = 0, i = 0) => at('tree', name, mid, size, 'bark', 'wood', { r, i, shade });
wood('trunk', [3, 26.4, 15], [4, 10, 4], [0, 12, 0], -0.04);
wood('root_1', [5.2, 22.8, 13.8], [5, 2, 2], [0, 24, -24], -0.08); wood('root_2', [1, 22.8, 16.6], [5, 2, 2], [0, 40, 24], -0.1);
wood('trunk_2', [3.9, 33.6, 15.6], [3, 7, 3], [8, 0, -14], 0.02);
wood('bough', [-0.8, 32.6, 15], [8, 2, 2], [0, 10, -30], 0.02); wood('bough_2', [-5.6, 36.4, 15.6], [2, 5, 2], [0, 0, 22], 0.06, -0.1);
wood('bough_3', [8, 36.4, 17.2], [7, 2, 2], [0, -24, 24], 0.04); wood('twig', [5, 39.2, 16.4], [1, 6, 1], [12, 0, -6], 0.1); wood('twig_2', [11.6, 39.4, 18.8], [1, 5, 1], [10, 0, -24], 0.1); wood('twig_3', [-3.2, 36.6, 14.8], [1, 5, 1], [-14, 0, 14], 0.1); wood('splinter', [3.7, 37.4, 15.4], [1, 3, 1], [0, 0, 10], 0.08);
[[-4.4, 34.2, 15.4, 3, 5], [9.4, 36.6, 17.9, 5, 6]].forEach(([x, y, z, drop, len], i) => {
    const b = `cocoon_${i + 1}`;
    m.bone(b, 'tree', [x, y, z], [10, 0, 9]);
    at(b, b + '_string', [x, y - drop / 2, z], [1, drop + 1, 1], 'hair', 'silk', { i: -0.25, shade: 0.06 });
    at(b, b, [x, y - drop - len / 2, z], [4, len, 4], 'cloth', 'silk', { r: [0, 20, 0], shade: -0.08 });
    at(b, b + '_end', [x, y - drop - len - 0.6, z], [2, 2, 2], 'cloth', 'silk', { r: [0, 20, 0], shade: -0.12 });
});
// Setas a un lado y cañas al otro
[[-5.6, 22, 17.4, 4, 5], [-7.4, 20.6, 13.6, 3, 3], [-3.4, 22.4, 20, 2, 3]].forEach(([x, y, z, tall, w], i) => {
    at('cap', `stem_${i + 1}`, [x, y + tall / 2, z], [i ? 1 : 2, tall, i ? 1 : 2], 'skin', 'silk', { r: [0, 0, 6 - i * 5], shade: -0.1 });
    at('cap', `mushroom_${i + 1}`, [x - 0.2, y + tall + 0.4, z], [w, 2, w], 'skin', 'cap', { r: [0, 0, 6 - i * 5], shade: -0.16 });
    at('cap', `mushroom_top_${i + 1}`, [x - 0.3, y + tall + 1.7, z], [w - 2, 1, w - 2], 'skin', 'cap', { r: [0, 0, 6 - i * 5], shade: -0.02 });
});
m.bone('reeds', 'cap', [6.4, 21, 8]);
[[6.4, 8, 11, 8, -6], [7.8, 9.8, 8, -4, -14], [4.8, 7, 7, 14, 6]].forEach(([x, z, tall, rx, rz], i) => {
    m.box('reeds', `reed_${i + 1}`, [x - 0.5, 20.4, z - 0.5], [1, tall, 1], 'stalk', { r: [rx, 0, rz], o: [x, 20.4, z], i: -0.15, sheet: 'moss', opt: P('moss', 0.08) });
    if (i < 2) m.box('reeds', `reed_head_${i + 1}`, [x - 1, 20.4 + tall - 3, z - 1], [2, 4, 2], 'fur', { r: [rx, 0, rz], o: [x, 20.4, z], i: -0.15, sheet: 'wood', opt: P('wood', -0.06) });
});

// ── Las patas: ocho, de rodilla muy alta. Las de delante llevan un peine de púas para segar ─
const legs = require('./muchas_patas')(m, 'body');
[[[5.5, 10.6, -11.4], [15, -32], [4, 18, 24]], [[6, 10.6, -7.6], [27, -15], [4, 18, 24]], [[6, 10.6, -3.4], [28, 5], [4, 18, 24]], [[5.5, 10.6, 0.4], [20, 23], [4, 18, 25]]].forEach(([hip, foot, parts], i) => legs.leg(`right_leg_${i + 1}`, { hip, foot, parts }, ({ coxa, femur, tibia, tip }) => {
    const n = `right_leg_${i + 1}`, [, f, t] = parts, big = i ? 0 : 1, bend = legs.legs.at(-1).rest[1];
    at(n, n + '_coxa', [coxa[0] + 1.6, coxa[1], coxa[2]], [6, 5, 5], 'husk', 'limb', { shade: -0.1 });
    at(n + '_femur', n + '_femur', [femur[0] + f * 0.34, femur[1], femur[2]], [Math.round(f * 0.72), 4, 4], 'husk', 'limb', { i: big * 0.25, shade: 0 });
    at(n + '_femur', n + '_band', [femur[0] + f * 0.68, femur[1], femur[2]], [5, 4, 4], 'husk', 'band', { i: 0.12 + big * 0.25, shade: -0.06 });
    at(n + '_femur', n + '_femur_end', [femur[0] + f * 0.9, femur[1], femur[2]], [4, 4, 4], 'husk', 'limb', { i: -0.1 + big * 0.2, shade: 0.02 });
    at(n + '_tibia', n + '_knee', [tibia[0] + 0.2, tibia[1], tibia[2]], [4, 4, 4], 'husk', 'limb', { i: 0.3, shade: -0.08 });
    at(n + '_tibia', n + '_tibia', [tibia[0] + t * 0.24, tibia[1], tibia[2]], [Math.round(t * 0.4), 3, 3], 'husk', 'limb', { i: 0.1 + big * 0.2, shade: 0.03 });
    at(n + '_tibia', n + '_tibia_band', [tibia[0] + t * 0.5, tibia[1], tibia[2]], [5, 3, 3], 'husk', 'band', { shade: -0.04 });
    at(n + '_tibia', n + '_shin', [tibia[0] + t * 0.7, tibia[1], tibia[2]], [Math.round(t * 0.36), 2, 2], 'husk', 'limb', { i: 0.15, shade: 0.06 });
    at(n + '_tibia', n + '_tip', [tip[0] - 2.5, tip[1], tip[2]], [5, 1, 1], 'bone', 'bone', { i: 0.18, shade: -0.1, more: { share: 2 } });
    if (big) [[0.16, 4], [0.28, 5], [0.4, 6], [0.52, 5], [0.64, 4], [0.76, 3]].forEach(([k, len], j) => m.box(n + '_tibia', `${n}_comb_${j + 1}`, [tibia[0] + t * k - 0.5, tibia[1] - 1 - len, tibia[2] - 0.5], [1, len, 1], 'bone', { r: [0, 0, 24], o: [tibia[0] + t * k, tibia[1] - 1, tibia[2]], i: 0.08, sheet: 'bone', opt: P('bone', -0.02, { share: 2 }) }));
    else {
        at(n + '_femur', n + '_moss', [femur[0] + f * 0.42, femur[1] + 2.5, femur[2]], [[8, 9, 7][i - 1], 2, 5], 'fur', 'moss', { shade: -0.08 + i * 0.02 });
        drape(n + '_femur', n + '_drape', [femur[0] + f * 0.44, femur[1] + 2, femur[2] + (i === 3 ? 2.6 : -2.6)], [7, 8, 6][i - 1], [7, 9, 6][i - 1], 0, -0.02, [0, 0, -bend]);
    }
}));
m.mirror();

m.locator('jaw', 'parte_fang', [0, 10, -21]);
m.locator('spinner', 'parte_silk', [0, 10, 27]);
m.locator('glands', 'parte_gland', [9.6, 7.8, 13]);
m.locator('head', 'parte_eye', [2.9, 13, -20]);
m.locator('glow', 'parte_core', [0, 14, 13]);

const used = m.pack([/^(shell|head)$/, /^moss$/, /^light$/, /^limb$/, /^(band|belly|wood|dark)$/, /^(bone|silk|cap)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./alpha_stalker_mueve')(m, legs);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
