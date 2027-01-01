// La máquina que vigila la Caldera apagada: una caldera de cobre con patas de hierro. Dentro del horno le queda fuego, y por eso sigue andando sola. Por cabeza lleva un farol de mina, colgado de un cuello de grúa: la trampilla
// de abajo es la boca y la visera, el párpado. En un brazo, la pala del carbón; el otro acaba en una mano enorme y abierta, la misma del sello de la fábrica: una rueda dentada con una mano abierta dentro. Es original.
'use strict';
const { Model } = require('./taller');
const m = new Model('caldera_vigia_body', [256, 256]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
const P = require('./persona')(m, { iron: 'metal', soot: 'metal', copper: 'copper', patina: 'copper', brass: 'gold', coal: 'rock', enamel: 'light', glow: 'light', needle: 'light', smoke: 'light' });
const { cube, spot, limb, mark, sides, skeleton, hand, tan, rnd, ramp } = P;
m.paint = {
    iron: ramp('565e6a', { dark: 0.3 }), soot: ramp('35353e', { dark: 0.36 }), copper: ramp('a9603c', { dark: 0.3, light: 1.34 }), patina: ramp('5c9684', { dark: 0.34 }), brass: ramp('cf9f42', { dark: 0.3 }), coal: ramp('2a2a31', { dark: 0.4 }),
    enamel: ['c4bca8', 'd6cfbc', 'e6e0d0', 'f2eee2', 'fbf9f2'], dark: ['0e0c10', '16131a', '1e1a22', '28232c', '342e38'], needle: ['8c1a1a', 'a82222', 'c42c2c', 'd84040', 'e86060'], smoke: ['8a888c', '9c9a9e', 'b0aeb2', 'c4c2c6', 'd8d6da'],
    glow: ['c8480e', 'f07818', 'ffab30', 'ffd468', 'fff4c4'],
};
skeleton({
    hip: [7, 30, 0], knee: [8, 17.5, -1], ankle: [8, 5, 0.6], chest: 36, neck: [0, 80, -11], jaw: [0, 66.4, -16.2],
    shoulder: [18, 56, 0], elbow: [21, 43, 1], wrist: [21.5, 29, -0.6], index: [22, 22.6, -5], fingers: [22, 22.6, -1.7], thumb: [18.8, 26.4, -5.6],
});
const mast = { name: 'mast', parent: 'chest', pivot: [0, 63, 5], rot: [0, 0, 0] }; m.bones.splice(m.bones.findIndex(b => b.name === 'head'), 0, mast); m.bones.find(b => b.name === 'head').parent = 'mast';
const LIT = { opt: { glow: true } }, hot = s => ({ opt: { glow: true, shade: s } });
// Lo redondo, de ocho lados: cuatro cajas cruzadas
const drum = (bone, name, [x, y0, z], y1, wide, paint, shade = 0) => { const f = Math.max(1, Math.round(wide * 0.414)), h = Math.round(y1 - y0); for (const r of [0, 45]) for (const s of [[wide, h, f], [f, h, wide]]) cube(bone, name, [x, (y0 + y1) / 2, z], s, paint, [0, r, 0], tan(shade, { share: 1 })); };

// ── Las patas: dos pistones y una plancha para pisar ──
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot';
    cube(T, 'hip', at([7.4, 30, 0]), [7, 7, 8], 'soot', [0, 0, 0], tan(0)); cube(T, 'hip_cap', at([11, 30, 0]), [2, 5, 5], 'brass', [45, 0, 0], tan(0.05));
    limb(T, 'thigh', at([7.4, 28, 0]), at([8, 17, -1]), 5, 6, 'iron', tan(0.03)); limb(T, 'piston', at([8, 27, 3.4]), at([8.4, 18, 2.6]), 2, 2, 'brass', tan(0.06));
    cube(S, 'knee', at([8, 17.5, -1]), [7, 5, 6], 'soot', [45, 0, 0], tan(0.02)); cube(S, 'knee_cap', at([8, 17.5, -4.6]), [5, 6, 2], 'copper', [-6, 0, 0], tan(0.08));
    limb(S, 'shin', at([8, 16.5, -0.8]), at([8, 5, 0.6]), 6, 7, 'iron', tan(0)); limb(S, 'greave', at([8, 14.6, -4.4]), at([8, 7, -3.4]), 6, 1, 'copper', tan(0.02)); limb(S, 'rod', at([8, 16, 4]), at([8, 6.4, 4.4]), 2, 2, 'brass', tan(0));
    cube(F, 'ankle', at([8, 5, 0.6]), [7, 4, 7], 'soot', [0, 0, 0], tan(-0.04)); cube(F, 'sole', at([8.4, 2, -1.6]), [11, 4, 14], 'iron', [0, -k * 4, 0], tan(-0.02)); cube(F, 'toe', at([8.8, 2.4, -9]), [9, 3, 3], 'copper', [0, -k * 4, 0], tan(0.05));
    for (const x of [5, 11.6]) cube(F, 'bolt', at([x, 4.2, -5]), [2, 1, 2], 'brass', [0, 0, 0], tan(0.1));
});

// ── El cuerpo: la caldera, con dos zunchos de hierro y la cúpula ──
cube('body', 'pelvis', [0, 32.4, 0], [17, 6, 11], 'soot', [0, 0, 0], tan(0)); cube('body', 'axle', [0, 30, 0], [13, 4, 5], 'iron', [0, 0, 0], tan(-0.06)); drum('body', 'waist', [0, 34, 0], 38, 20, 'iron', -0.08);
drum('chest', 'boiler', [0, 37, 0], 62, 27, 'copper'); drum('chest', 'hoop', [0, 38, 0], 40, 29, 'iron', 0.04); drum('chest', 'hoop', [0, 58, 0], 60, 29, 'iron', 0.08); drum('chest', 'dome', [0, 61.6, 0], 65, 22, 'copper', 0.1); drum('chest', 'crown', [0, 64.6, 0], 67, 14, 'brass', 0.04);
for (let i = 0; i < 8; i++) { const a = (i + 0.5) * Math.PI / 4; if (i !== 5 && i !== 6) for (const y of [39, 59]) cube('chest', 'rivet', [Math.sin(a) * 14.6, y, Math.cos(a) * 14.6], [1, 1, 1], 'brass', [0, a * 180 / Math.PI, 0], tan(0.12)); }
for (const [x, y, z, w, h, d, r] of [[9.9, 46, 9.9, 7, 6, 1, 45], [-9.9, 53, -9.9, 6, 5, 1, 45], [13.7, 51, 0, 1, 5, 7, 0]]) cube('chest', 'patch', [x, y, z], [w, h, d], 'patina', [0, r, 0], tan(0.02)); // parches: la han arreglado muchas veces

// El horno: dentro, el fuego; delante, la puerta con su reja, que se abre hacia un lado
cube('chest', 'mouth', [0, 44, -13.4], [13, 10, 2], 'dark', [0, 0, 0], { flat: false, mat: 'light', ...tan(0) }); m.bone('light_fire', 'chest', [0, 42.6, -12.6]);
spot('light_fire', 'fire', [0, 41, -14], [11, 3.4, 1.2], 'glow', [0, 0, 0], hot(-0.42));
// Las llamas: rombos, cada vez más claros hacia dentro
for (const [x, y, w, s, z] of [[-3.8, 42.6, 3.6, -0.42, 0], [0, 43.6, 4.6, -0.42, 0], [3.8, 42.4, 3.4, -0.42, 0], [-1.9, 44.4, 2, -0.3, 0.1], [2.1, 45, 1.8, -0.3, 0.1], [-3.7, 41.8, 2.2, -0.16, -0.3], [0.1, 42.4, 3, -0.16, -0.3], [3.7, 41.6, 2, -0.16, -0.3], [0.1, 41.6, 1.6, 0.25, -0.6]]) spot('light_fire', 'tongue', [x, y, -14 + z], [w, w, 1.2], 'glow', [0, 0, 45], hot(s));
for (const [x, y, w, h] of [[0, 49.6, 17, 2], [0, 38.6, 17, 2], [7.6, 44, 2, 9], [-7.6, 44, 2, 9]]) cube('chest', 'frame', [x, y, -14.6], [w, h, 3], 'soot', [0, 0, 0], tan(0.06));
m.bone('door', 'chest', [-6.8, 44, -16]);
for (const y of [47.6, 44.2, 40.8]) cube('door', 'bar', [0, y, -16], [13, 2, 1], 'iron', [0, 0, 0], tan(0.06)); for (const x of [-5.8, 0, 5.8]) cube('door', 'post', [x, 44.1, -16.2], [2, 9, 1], 'iron', [0, 0, 0], tan(0)); cube('door', 'latch', [6.4, 44.2, -17], [2, 4, 1], 'brass', [0, 0, 0], tan(0.1));
for (const y of [47, 41]) cube('door', 'hinge', [-6.8, y, -16.2], [2, 3, 2], 'brass', [0, 0, 0], tan(-0.04));

// El sello de la fábrica, en el pecho
const cog = (r0, teeth) => Array.from({ length: 17 }, (_, j) => Array.from({ length: 17 }, (_, i) => { const x = i - 8, y = j - 8, r = Math.hypot(x, y), a = ((Math.atan2(y, x) * 180 / Math.PI + 360 + 22.5) % 45) - 22.5; return r <= r0 || teeth && r <= 8.5 && Math.abs(a) < 11 ? '#' : '.'; }).join(''));
const PALM = ['...#.#.#.', '.#.#.#.#.', '.#.#.#.#.', '.#.#.#.#.', '.#######.', '#.######.', '########.', '.#######.', '..#####..', '...###...'];
cube('chest', 'plaque', [0, 54.6, -13.6], [13, 9, 2], 'soot', [0, 0, 0], tan(0)); mark('chest', 'cog', [0, 54.8, -14.9], cog(6.9, true), 0.62, 'brass'); mark('chest', 'hub', [0, 54.8, -15.2], cog(5.2, false), 0.62, 'dark'); mark('chest', 'hand', [0, 54.8, -15.5], PALM, 0.56, 'enamel');
// El manómetro: la aguja sube con la presión
cube('chest', 'dial_back', [10.4, 56, -10.4], [7, 7, 2], 'brass', [0, -45, 0], tan(0.06)); spot('chest', 'dial', [11.2, 56, -11.2], [5, 5, 1], 'enamel', [0, -45, 0]); m.bone('needle', 'chest', [11.6, 55, -11.6], [0, -45, 0]); m.flat('needle', 'needle', [11.3, 55, -12.1], [0.7, 2.6, 0.6], 'light', { sheet: 'light', opt: { paint: 'needle' } });

// ── La espalda: la tolva del carbón y la chimenea ──
cube('chest', 'hopper', [3.4, 47, 16.6], [15, 15, 8], 'soot', [6, 0, 0], tan(0)); cube('chest', 'hopper_rim', [3.4, 54.4, 17.4], [17, 2, 10], 'iron', [6, 0, 0], tan(0.08)); cube('chest', 'hopper_foot', [3.4, 39.8, 15], [9, 4, 6], 'iron', [14, 0, 0], tan(-0.08));
[[-1.4, 56, 16], [3, 57, 18.4], [7.6, 56, 16.4], [5, 56.4, 14.6], [0.6, 56, 19.6], [8, 55.8, 19.6]].forEach((p, i) => cube('chest', 'coal', p, [5, 3, 4], 'coal', [rnd(i) * 30, rnd(i + 9) * 90, rnd(i + 5) * 30], tan((i % 3) * 0.06)));
for (const y of [43.4, 51]) cube('chest', 'hopper_band', [3.4, y, 17 + (y - 47) * 0.1], [16, 2, 9], 'iron', [6, 0, 0], tan(0.06)); cube('chest', 'hopper_door', [3.4, 47, 20.8], [7, 5, 1], 'copper', [6, 0, 0], tan(0.04)); cube('chest', 'hopper_pull', [3.4, 47, 21.6], [3, 1, 1], 'brass', [6, 0, 0], tan(0.1)); // la trampilla por donde coge ella misma el carbón
drum('chest', 'flue', [-9, 52, 12], 82, 6, 'soot', 0); drum('chest', 'flue_ring', [-9, 66, 12], 68, 8, 'brass', 0); drum('chest', 'flue_top', [-9, 80, 12], 84, 9, 'iron', 0.06); cube('chest', 'flue_elbow', [-8, 53, 11], [7, 6, 7], 'copper', [0, 20, 0], tan(-0.04));
const SMOKE = [1, 2, 3, 4].map(i => { const b = 'smoke_' + i; m.bone(b, 'chest', [-9, 83, 12]); spot(b, 'puff', [-9, 83, 12], [5, 5, 5], 'smoke', [20 * i, 45 * i, 10], tan(0.1 * (i % 2))); spot(b, 'puff', [-7.4, 84.4, 13], [3, 3, 3], 'smoke', [45, 20 * i, 0], tan(0.16)); return b; });
limb('chest', 'whistle', [6, 64, 4], [6, 71, 4], 2, 2, 'brass', tan(0.08)); cube('chest', 'whistle_top', [6, 71.4, 4], [3, 2, 3], 'brass', [0, 45, 0], tan(0.14));

// ── El cuello de grúa y el farol ──
cube('mast', 'foot', [0, 66.6, 5], [7, 4, 7], 'iron', [0, 0, 0], tan(0)); limb('mast', 'post', [0, 67, 5], [0, 79, 3.4], 4, 4, 'iron', tan(0.04)); cube('mast', 'joint', [0, 80, 3], [5, 5, 5], 'brass', [45, 0, 0], tan(0.02)); limb('mast', 'boom', [0, 80.4, 3], [0, 82.4, -11], 3, 4, 'iron', tan(0.06)); limb('mast', 'stay', [0, 71, 3], [0, 80.4, -6], 2, 2, 'copper', tan(0)); cube('mast', 'pulley', [0, 82, -11], [4, 4, 4], 'brass', [45, 0, 0], tan(0.06));
cube('head', 'ring', [0, 79.4, -11], [2, 4, 4], 'iron', [0, 0, 0], tan(0.06)); cube('head', 'cap', [0, 77.4, -11], [6, 2, 6], 'brass', [0, 0, 0], tan(0.1)); cube('head', 'roof', [0, 75.6, -11], [11, 3, 11], 'copper', [0, 0, 0], tan(0.06)); cube('head', 'base', [0, 65, -11], [11, 2, 11], 'copper', [0, 0, 0], tan(-0.06)); cube('head', 'burner', [0, 63.6, -11], [6, 2, 6], 'brass', [0, 0, 0], tan(-0.1));
cube('head', 'core', [0, 70, -10.6], [7, 9, 7], 'soot', [0, 0, 0], tan(-0.14)); m.bone('light_lamp', 'head', [0, 70, -11]); spot('light_lamp', 'glass', [0, 70, -11], [8.4, 8.6, 8.4], 'glow', [0, 0, 0], hot(-0.14)); spot('light_lamp', 'eye', [0, 70.2, -15.2], [4.4, 4.4, 0.8], 'glow', [0, 0, 45], hot(0.3));
sides((n, k, at) => { for (const z of [-15.4, -6.6]) cube('head', 'post', at([4.4, 70, z]), [1.6, 8.6, 1.6].map(Math.round), 'iron', [0, 0, 0], tan(0.04)); cube('head', 'side_bar', at([4.9, 70, -11]), [1, 9, 2], 'iron', [0, 0, 0], tan(-0.02)); });
cube('jaw', 'shutter', [0, 67.6, -16.8], [8, 3, 1], 'brass', [0, 0, 0], tan(0.02)); m.bone('lid', 'head', [0, 74.4, -16]); cube('lid', 'visor', [0, 72, -16.8], [10, 5, 1], 'copper', [0, 0, 0], tan(0.12)); cube('lid', 'visor_edge', [0, 69.8, -17], [10, 1, 1], 'brass', [0, 0, 0], tan(0.1));

// ── Los brazos ──
limb('chest', 'yoke', [-18, 56, 0], [18, 56, 0], 6, 6, 'soot', tan(0.02));
sides((n, k, at) => {
    const U = n + '_arm', L = n + '_forearm'; cube(U, 'shoulder', at([18.4, 56.4, 0]), [9, 9, 10], 'copper', [0, 0, -k * 8], tan(0.06)); cube(U, 'shoulder_cap', at([23, 56, 0]), [2, 6, 6], 'brass', [45, 0, 0], tan(0.04)); cube(U, 'shoulder_band', at([18.6, 52, 0]), [10, 2, 11], 'iron', [0, 0, -k * 8], tan(0));
    limb(U, 'arm', at([18.8, 53, 0]), at([21, 42.6, 1]), 5, 6, 'iron', tan(0)); limb(U, 'arm_rod', at([20.6, 52, 4]), at([21.4, 44, 4.4]), 2, 2, 'brass', tan(0.04)); cube(L, 'elbow', at([21, 43, 1]), [7, 6, 6], 'soot', [45, 0, 0], tan(0.02));
});
// El derecho: cada vez más gordo, hasta la mano
limb('right_forearm', 'forearm', [21, 41, 0.9], [21.5, 29.6, -0.6], 8, 9, 'copper', tan(0)); limb('right_forearm', 'cuff', [21.4, 33, -0.2], [21.5, 29, -0.6], 10, 11, 'iron', tan(0.06)); limb('right_forearm', 'pipe', [25.6, 41, 1], [26.4, 32, -0.4], 2, 2, 'brass', tan(0.08));
hand('right', { palm: 'iron', digits: 'iron', back: 'copper', long: 11, thick: 3, wide: 11, wristlet: 'brass' });
m.bone('light_palm', 'right_hand', [20.4, 25.6, -0.8]); spot('light_palm', 'palm', [20, 25.6, -0.8], [1, 4, 4], 'glow', [45, 0, 0], hot(0));
// El izquierdo: la pala, encajada donde iría la mano
limb('left_forearm', 'forearm', [-21, 41, 0.9], [-21.5, 30, -0.6], 6, 7, 'iron', tan(0)); limb('left_forearm', 'sleeve', [-21.3, 37, 0.2], [-21.5, 30, -0.6], 7, 8, 'copper', tan(0.02));
cube('left_hand', 'socket', [-21.6, 28.6, -0.6], [6, 4, 7], 'brass', [0, 0, 0], tan(0)); limb('left_hand', 'shaft', [-21.6, 28, -0.6], [-21.8, 18, -0.8], 3, 3, 'soot', tan(0.06)); cube('left_hand', 'neck', [-21.8, 18.4, -0.8], [4, 3, 6], 'iron', [0, 0, 0], tan(-0.04));
cube('left_hand', 'blade', [-22.2, 11.6, -0.8], [1, 12, 13], 'iron', [0, 0, 0], tan(0.1)); cube('left_hand', 'edge', [-22.2, 5.4, -0.8], [1, 2, 9], 'iron', [0, 0, 0], tan(0.2)); for (const z of [-7.4, 5.8]) cube('left_hand', 'rim', [-21.2, 12, z], [3, 11, 1], 'iron', [0, 0, 0], tan(0)); cube('left_hand', 'grime', [-21.5, 9.6, -0.6], [1, 6, 9], 'soot', [0, 0, 0], tan(-0.06));
for (const b of ['left_index', 'left_fingers', 'left_thumb']) m.bones.splice(m.bones.findIndex(x => x.name === b), 1);

// ── Lo que cuelga: el manojo con las tres llaves del vapor ──
const CHAINS = []; cube('body', 'hook', [-10, 34.6, -4.6], [3, 3, 3], 'brass', [0, 0, 0], tan(0));
m.bone('keys_1', 'body', [-10.4, 33.6, -6.4]); cube('keys_1', 'ring', [-10.4, 32, -6.4], [4, 4, 1], 'iron', [0, 0, 45], tan(0.1)); m.bone('keys_2', 'keys_1', [-10.4, 30, -6.4]);
[[-1.6, 10], [0, 0], [1.6, -10]].forEach(([x, r], i) => { cube('keys_2', 'key', [-10.4 + x * 0.7, 27.6, -6.4 - i * 0.5], [1, 6, 1], ['brass', 'copper', 'iron'][i], [0, 0, r], tan(0.08)); cube('keys_2', 'bit', [-10.4 + x * 1.1 + 0.8, 25.4, -6.4 - i * 0.5], [2, 2, 1], ['brass', 'copper', 'iron'][i], [0, 0, r], tan(0.02)); });
CHAINS.push([['keys_1', 'keys_2'], [-10.4, 24, -6.4], { soft: 0.9, weight: 300, air: 3, wind: 8, thick: 1 }]);

m.pack([/^copper$/, /^iron$/, /^soot$/, /^brass$/, /^patina$/, /^coal$/, /^dark$/, /^light$/, /./]);
require('./caldera_vigia_body_mueve')(m, { chains: CHAINS, smoke: SMOKE });
m.save(process.argv[2]);
