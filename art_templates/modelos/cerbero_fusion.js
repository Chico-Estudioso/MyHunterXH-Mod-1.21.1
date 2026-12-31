// El Cerbero fundido contigo: tres cabezas, como él. La de en medio es tu yelmo y las otras dos, tus manos: dos perros que muerden por ti. Melena al
// cuello, un collar de hierro con la cadena rota y nada de alas. Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que se mueve solo
// cuelga de ellos en huesos aparte. Va por fuera de la armadura (1): nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, chain } = require('./gestos');
const m = new Model('cerbero_fusion', [128, 128]);

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Yelmo: la cabeza de en medio, con el morro de visera y los colmillos por delante. La cara queda libre ─
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.4, -4], [8, 3, 8], 'face', { i: 1.18, opt: { shade: 0.06 } });
m.box('hood', 'cowl_back', [-4, 24.6, 1.6], [8, 5, 3], 'fur', { i: 1.18 });
m.box('hood', 'muzzle', [-2, 30.2, -10], [4, 3, 6], 'face', { r: [-6, 0, 0], o: [0, 32, -5], i: 0.2, opt: { shade: 0.04 } });
m.box('hood', 'nose', [-1, 31.8, -11], [2, 2, 1], 'hoof', { r: [-6, 0, 0], o: [0, 32, -5], i: 0.2, opt: { shade: -0.3 } });
m.box('hood', 'brow', [-3, 33.2, -6.4], [6, 1, 4], 'face', { r: [-12, 0, 0], o: [0, 33.6, -4], i: 0.35, opt: { shade: 0.12 } });
m.box('hood', 'right_fang', [0.9, 28, -9.4], [1, 3, 1], 'beak', { r: [-6, 0, 0], o: [0, 32, -5], i: 0.05, opt: { shade: 0.3, tip: 1, flow: 'down' } });
m.box('hood', 'right_eye', [2.6, 31.2, -6.2], [2, 1, 1], 'gem', { r: [0, -18, 0], o: [3.6, 31.6, -5.6], i: 0.12, opt: { glow: 1 } });
m.plate('hood', 'right_cheek_a', [4.7, 24.4, -3], [1, 7, 6], 'hair', { r: [-10, 14, 4], o: [5.2, 30, -2], opt: { flow: 'z', tip: 1, shade: 0 } });
m.plate('hood', 'right_cheek_b', [4.2, 22.8, -1], [1, 6, 7], 'hair', { r: [-18, 26, 6], o: [5, 28, 0], opt: { flow: 'z', tip: 1, shade: -0.1 } });
m.bone('right_ear', 'hood', [3.2, 33.4, 0.4], [14, -12, -16]);
m.box('right_ear', 'right_ear_a', [1.8, 33, -0.2], [3, 4, 1], 'face', { i: 0.15, opt: { shade: -0.04 } });
m.box('right_ear', 'right_ear_b', [2.3, 36.8, -0.2], [2, 2, 1], 'face', { i: 0.05, opt: { shade: -0.14 } });
m.box('right_ear', 'right_ear_c', [2.8, 38.6, -0.2], [1, 2, 1], 'face', { i: 0, opt: { shade: -0.22 } });

// ── Melena, collar y pecho ───────────────────────────────────────────────────
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'coat', [-4, 14.4, -2], [8, 8, 4], 'fur', { i: 1.15, opt: { shade: -0.24 } });
m.box('mantle', 'yoke', [-4.5, 21.6, -2], [9, 2, 4], 'fur', { i: 1.3, opt: { shade: -0.12 } });
m.box('mantle', 'collar', [-3.5, 22.6, -3], [7, 2, 6], 'iron', { i: 0.95, opt: { shade: 0.02 } });
[[-2.4, 1], [0, 0], [2.4, 1]].forEach(([x], i) => m.box('mantle', `collar_stud_${i + 1}`, [x - 0.5, 23.1, -5.6], [1, 1, 2], 'beak', { i: 0.12, opt: { shade: 0.16, tip: 1 } }));
[[20.6, 0, 4, 6], [17.4, 0, 3, 5]].forEach(([y, x, w, h], i) => m.plate('mantle', `bib_${i + 1}`, [x - w / 2, y - h, -3.95 + i * 0.25], [w, h, 1], 'hair', { r: [-7 + i * 2, 0, 0], o: [x, y, -3.5], opt: { flow: 'down', tip: 1, shade: 0.06 - i * 0.08 } }));
m.plate('mantle', 'right_bib', [0.9, 15.4, -3.85], [3, 6, 1], 'hair', { r: [-6, 0, 10], o: [2.4, 21, -3.4], opt: { flow: 'down', tip: 1 } });
m.bone('chain_1', 'mantle', [0, 22.6, -5]);
m.box('chain_1', 'chain_1', [-1.5, 19.4, -5.4], [3, 4, 1], 'iron', { i: 0.08, opt: { shade: 0.1 } });
m.bone('chain_2', 'chain_1', [0, 20, -4.9]);
m.box('chain_2', 'chain_2', [-0.5, 16.6, -6.4], [1, 4, 3], 'iron', { i: 0.08, opt: { shade: 0.04 } });
m.bone('chain_3', 'chain_2', [0, 17.2, -4.9]);
m.box('chain_3', 'chain_3', [-1.5, 15.2, -5.4], [2, 2, 1], 'iron', { r: [0, 0, 24], o: [0, 17, -4.9], i: 0.08, opt: { shade: 0.1 } });
// La melena: tres hileras por la espalda, que se erizan, y una gorguera de pelo a los lados
[[23.6, 9, 9, 40], [20.4, 8, 8, 34], [16.8, 6, 8, 28]].forEach(([y, w, h, out], i) => {
    m.bone(`mane_${i + 1}`, 'mantle', [0, y, 2.8]);
    m.plate(`mane_${i + 1}`, `mane_${i + 1}_a`, [-w / 2, y - h, 2.6], [w, h, 1], 'hair', { r: [-out, 0, 0], o: [0, y, 3.1], opt: { flow: 'down', tip: 1, shade: -0.04 - i * 0.05 } });
    m.plate(`mane_${i + 1}`, `mane_${i + 1}_b`, [-(w - 3) / 2, y - h + 1, 2.6], [w - 3, h, 1], 'hair', { r: [-out - 20, 0, 0], o: [0, y + 0.4, 3.1], opt: { flow: 'down', tip: 1, shade: -0.12 - i * 0.04 } });
});
m.bone('right_ruff', 'mantle', [4, 23.6, 0]);
[[-0.2, 30, 4]].forEach(([zz, out, h], i) => m.plate('right_ruff', `right_ruff_${i + 1}`, [4.2, 24 - h, zz - 2.5], [1, h, 5], 'hair', { r: [0, 0, out], o: [4.7, 24.2, zz], opt: { flow: 'down', tip: 1, shade: 0.02 - i * 0.08 } }));
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 11.8, -2], [8, 2, 4], 'iron', { i: 1.17, opt: { shade: -0.1 } });
m.box('belt', 'buckle', [-1.5, 11.4, -4], [3, 3, 1], 'iron', { i: 0.1, opt: { shade: 0.14 } });
m.bone('right_fauld', 'belt', [4.8, 12.6, 0]);
[[-2.2, 4, 12], [0.6, 5, 16]].forEach(([zz, h, out], i) => m.plate('right_fauld', `right_fauld_${i + 1}`, [4.7, 12.4 - h, zz - 0.4], [1, h, 3], 'hair', { r: [i * -6, 0, out], o: [5.1, 12.4, zz + 1], i: 0.1, opt: { flow: 'down', tip: 1, shade: -0.04 - i * 0.08 } }));

// ── Cola corta y erizada ─────────────────────────────────────────────────────
let z = 2.6;
[[34, 4], [8, 4], [-20, 4], [-26, 4]].forEach(([turn, len], i) => {
    const b = `tail_${i + 1}`, w = [3, 3, 2, 2][i];
    m.bone(b, i ? `tail_${i}` : 'belt', [0, 12.6, z + (i ? 0.2 : 0)], [turn, 0, 0]);
    m.box(b, b, [-w / 2, 12.6 - w / 2, z - 0.2], [w, w, len + 1], 'fur', { i: 0.1, sheet: 'tail' });
    if (i) for (const k of [1, -1]) m.plate(b, `${b}_brush_${k > 0 ? 1 : 2}`, [-1.5, 12.1 + k * 0.6, z], [3, 1, 5], 'hair', { r: [k * -16, 0, 0], o: [0, 12.6 + k * 0.6, z], opt: { flow: 'z', tip: 1, shade: k > 0 ? 0 : -0.1 }, sheet: 'tail' });
    z += len;
});

// ── Brazos: una cabeza en cada puño. El brazo cuelga, así que el morro mira al suelo; al levantarlo, mira a quien tienes delante ─
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
m.box('right_pauldron', 'right_sleeve', [4, 17, -2], [4, 7, 4], 'fur', { i: 1.15, opt: { shade: -0.12 } });
[[-1.4, 4, 40], [1.2, 5, 52]].forEach(([zz, h, out], i) => m.plate('right_pauldron', `right_tuft_${i + 1}`, [8.4, 24.4 - h, zz - 2], [1, h, 4], 'hair', { r: [0, 0, out], o: [8.6, 24.6, zz], i: 0.1, opt: { flow: 'down', tip: 1, shade: -0.02 - i * 0.08 } }));
m.bone('right_gauntlet', 'right_arm', [6, 17, 0]);
m.box('right_gauntlet', 'right_cuff', [4, 15.4, -2], [4, 2, 4], 'iron', { i: 1.35, opt: { shade: 0 } });
m.box('right_gauntlet', 'right_skull', [4, 10, -2], [4, 5, 4], 'face', { i: 1.4, opt: { shade: 0.04 } });
m.box('right_gauntlet', 'right_muzzle', [4.5, 3.4, -3.2], [3, 6, 3], 'face', { r: [4, 0, 0], o: [6, 10, -2], i: 0.3, opt: { shade: 0.2 } });
m.box('right_gauntlet', 'right_snout', [5, 2.5, -3.7], [2, 1, 2], 'hoof', { r: [4, 0, 0], o: [6, 10, -2], i: 0.15, opt: { shade: -0.3 } });
m.box('right_gauntlet', 'right_ridge', [3.5, 11, -4.2], [5, 1, 1], 'face', { r: [0, 0, 0], o: [6, 11, -4], i: 0.25, opt: { shade: -0.14 } });
for (const k of [1, -1]) {
    m.box('right_gauntlet', `right_glint_${k > 0 ? 1 : 2}`, [6 + k * 2.4 - 1, 9.4, -3.9], [2, 1, 1], 'gem', { i: 0.16, opt: { glow: 1 } });
    m.box('right_gauntlet', `right_tooth_${k > 0 ? 1 : 2}`, [6 + k * 1.3 - 0.5, 3.4, -0.6], [1, 1, 2], 'beak', { r: [4, 0, 0], o: [6, 10, -2], i: 0.05, opt: { shade: 0.3 } });
    m.box('right_gauntlet', `right_lobe_${k > 0 ? 1 : 2}`, [6 + k * 2.4 - 1, 13, -4.6], [2, 4, 1], 'face', { r: [22, 0, k * -14], o: [6 + k * 2.4, 13, -3.6], i: 0.1, opt: { shade: -0.12 } });
}
m.bone('right_maw', 'right_gauntlet', [6, 9.6, 1.2]); // la mandíbula
m.box('right_maw', 'right_maw_jaw', [4.5, 3.8, 0.8], [3, 6, 2], 'muzzle', { r: [-4, 0, 0], o: [6, 10, 1.4], i: 0.12, opt: { shade: 0.1 } });
m.box('right_maw', 'right_maw_throat', [5, 6.2, 0.1], [2, 3, 1], 'gem', { r: [-4, 0, 0], o: [6, 10, 1.4], i: 0.02, opt: { glow: 1 } });
for (const k of [1, -1]) m.box('right_maw', `right_maw_fang_${k > 0 ? 1 : 2}`, [6 + k - 0.5, 4.6, -0.8], [1, 1, 2], 'beak', { r: [-4, 0, 0], o: [6, 10, 1.4], i: 0, opt: { shade: 0.3 } });

// ── Piernas de lobo y zarpas ─────────────────────────────────────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_shin_fur', [1.1, 3.4, -2], [3, 6, 4], 'fur', { i: 1.17, opt: { shade: -0.06, inner: 1 } });
m.plate('right_greave', 'right_calf_a', [4.9, 2.4, -1.8], [1, 6, 4], 'hair', { r: [0, 0, 14], o: [5.1, 8.4, 0], i: 0.05, opt: { flow: 'down', tip: 1 } });
m.plate('right_greave', 'right_calf_b', [1.4, 2.4, 2.9], [3, 6, 1], 'hair', { r: [-16, 0, 4], o: [2.8, 8, 3.2], i: 0.05, opt: { flow: 'down', tip: 1, shade: -0.08 } });
m.box('right_greave', 'right_shackle', [1.1, 2.8, -2], [3, 1, 4], 'iron', { i: 1.3, opt: { shade: 0.02, inner: 1 } });
m.box('right_greave', 'right_paw', [1.15, 1.2, -2.6], [3, 1, 5], 'fur', { i: 1.18, opt: { shade: 0.1, inner: 1 } });
for (let i = 0; i < 3; i++) {
    m.box('right_greave', `right_toe_${i + 1}`, [0.1 + i * 1.75, 0.15, -6], [2, 2, 3], 'fur', { i: -0.14, opt: { shade: 0.2 - (i % 2) * 0.06 } });
    m.box('right_greave', `right_toe_claw_${i + 1}`, [0.6 + i * 1.75, 0.15, -7.4], [1, 1, 2], 'beak', { i: 0.05, opt: { shade: -0.28, tip: 1 } });
}

m.mirror();
const COAT = { fur: -0.22, face: -0.13, muzzle: -0.2, hair: -0.2 }; // el pelaje, tan oscuro como el suyo
for (const c of m.cubes) if (COAT[c.mat]) c.opt = { ...c.opt, shade: (c.opt.shade || 0) + COAT[c.mat] };
m.locator('head', 'parte_eye', [0, 30, -5.6]);
m.locator('body', 'parte_core', [0, 21, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const tail = (length, amp, turns, lift) => chain('tail', 4, length, amp, turns, lift);
const links = (length, amp, turns, base = 0) => Object.fromEntries([1, 2, 3].map(i => [`chain_${i}`, { rotation: wave(length, [amp, 0, amp * 0.6], { turns, phase: i * 0.14, base: [i === 1 ? base : 0, 0, 0] }) }]));
// El pelo: k, lo erizado que está, de 0 a 1.
const fur = (length, amp, turns, k = 0) => ({
    ...Object.fromEntries([1, 2, 3].map(i => [`mane_${i}`, { rotation: wave(length, [amp, 0, 0], { turns, phase: i * 0.12, base: [-30 * k, 0, 0] }) }])),
    ...both({ right_ruff: { rotation: wave(length, [0, 0, amp * 0.7], { turns, phase: 0.1, base: [0, 0, 18 * k] }) }, right_fauld: { rotation: wave(length, [amp, 0, amp * 0.6], { turns, phase: 0.3, base: [0, 0, 14 * k] }) } }),
});
// Las manos muerden: por cada momento, lo abierta que está la boca, de 0 a 1.
const maw = (s, ...list) => ({ [`${s}_maw`]: { rotation: list.map(([t, k, e]) => [t, [-46 * k, 0, 0], e]) } });
const ear = (s, ...list) => ({ [`${s}_ear`]: { rotation: list.map(([t, k, e]) => [t, [34 * k, 0, 0], e]) } });

add('idle', 4, true, { // también aquí cada una va a lo suyo
    ...fur(4, 2, 2), ...tail(4, 8, 1), ...links(4, 4, 2),
    ...maw('right', [0, 0.1], [1.1, 0.1], [1.2, 0.7, 'easeOutQuad'], [1.3, 0, 'easeInQuad'], [2.6, 0.16, 'easeInOutSine'], [4, 0.1, 'easeInOutSine']),
    ...maw('left', [0, 0.1], [1, 0.24, 'easeInOutSine'], [1.2, 0.16], [1.4, 0.26], [1.6, 0.16], [2.6, 0.2], [2.72, 0.9, 'easeOutQuad'], [2.82, 0, 'easeInQuad'], [4, 0.1, 'easeInOutSine']),
    ...ear('right', [0, 0], [1.2, 0], [1.3, 0.6, 'easeOutQuad'], [1.7, 0, 'easeInOutSine'], [4, 0]), ...ear('left', [0, 0], [2.7, 0], [2.8, 0.6, 'easeOutQuad'], [3.3, 0, 'easeInOutSine'], [4, 0]),
});
add('walk', 0.8, true, { ...fur(0.8, 5, 2, 0.1), ...tail(0.8, 10, 1, -8), ...links(0.8, 12, 2), ...maw('right', [0, 0.1], [0.4, 0.3, 'easeInOutSine'], [0.8, 0.1, 'easeInOutSine']), ...maw('left', [0, 0.3], [0.4, 0.1, 'easeInOutSine'], [0.8, 0.3, 'easeInOutSine']) });
add('air', 0.8, true, { ...fur(0.8, 7, 2, 0.8), ...tail(0.8, 9, 1, -26), ...links(0.8, 16, 1, 30), ...maw('right', [0, 0.7], [0.4, 0.5], [0.8, 0.7]), ...maw('left', [0, 0.5], [0.4, 0.7], [0.8, 0.5]), ...ear('right', [0, 0.9], [0.8, 0.9]), ...ear('left', [0, 0.9], [0.8, 0.9]) });
// La ráfaga: las dos manos muerden por turnos, a la vez que el Cerbero por delante. Dura mientras dure.
add('rush', 0.3, true, { ...fur(0.3, 6, 1, 1), ...tail(0.3, 6, 1, -26), ...links(0.3, 14, 1, 20), ...maw('right', [0, 1], [0.06, 0.8], [0.08, 0, 'easeInQuad'], [0.15, 0.1], [0.3, 1, 'easeInOutSine']), ...maw('left', [0, 0.1], [0.15, 1, 'easeInOutSine'], [0.21, 0.8], [0.23, 0, 'easeInQuad'], [0.3, 0.1]), ...ear('right', [0, 0.8], [0.3, 0.8]), ...ear('left', [0, 0.8], [0.3, 0.8]) });

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 el Cerbero (animación fuse de cerbero) te muerde la cabeza y los dos brazos: tiran cada uno hacia su lado, y al final aúllan los tres.
{
    const L = 2, HIT = 1.0, UP = 1.46, pop = (at, over = 1.12) => keys([0, 0, 0, 0], [at, 0, 0, 0], [at + 0.12, over, over, over, 'easeOutCubic'], [at + 0.28, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.06, 0, -1.6, -2, 'easeOutQuad'], [1.28, 0, -2, -1, 'easeInOutSine'], [UP, 0, 0.6, 0, 'easeOutBack'], [1.7, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        body: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.06, -24, 0, 0, 'easeOutQuad'], [1.14, -20, 14, 0, 'easeInOutSine'], [1.24, -24, -14, 0, 'easeInOutSine'], [1.32, -22, 0, 0, 'easeInOutSine'], [UP, 14, 0, 0, 'easeOutBack'], [1.74, 12, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.06, -20, 0, 0, 'easeOutQuad'], [1.14, -16, -22, 0, 'easeInOutSine'], [1.24, -20, 22, 0, 'easeInOutSine'], [1.32, -24, 0, 0, 'easeInOutSine'], [UP, 34, 0, 0, 'easeOutBack'], [1.74, 32, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        // cada mano tira hacia un lado, a destiempo; luego las dos arriba, a aullar
        right_arm: { rotation: keys([0, 0, 0, 0], [0.86, 0, 0, 6], [HIT + 0.06, -34, 0, 34, 'easeOutQuad'], [1.14, 10, 0, 62, 'easeInOutSine'], [1.24, -20, 0, 30, 'easeInOutSine'], [1.32, 14, 0, 14, 'easeInOutSine'], [UP, 140, 0, 30, 'easeOutBack'], [1.74, 136, 0, 34], [L, 0, 0, 0, 'easeInOutSine']) },
        left_arm: { rotation: keys([0, 0, 0, 0], [0.86, 0, 0, -6], [HIT + 0.06, -20, 0, -46, 'easeOutQuad'], [1.14, -30, 0, -24, 'easeInOutSine'], [1.24, 20, 0, -64, 'easeInOutSine'], [1.34, 14, 0, -14, 'easeInOutSine'], [UP + 0.04, 132, 0, -36, 'easeOutBack'], [1.74, 130, 0, -38], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({ right_leg: { rotation: keys([0, 0, 0, 0], [0.9, 0, 0, 0], [HIT + 0.06, 8, 0, 9, 'easeOutQuad'], [1.32, 8, 0, 10], [UP, 0, 0, 7, 'easeInOutSine'], [1.74, 0, 0, 7], [L, 0, 0, 0, 'easeInOutSine']) } }),
        hood: { scale: pop(HIT, 1.1) }, mantle: { scale: pop(HIT + 0.1) }, belt: { scale: pop(HIT + 0.16) }, tail_1: { scale: pop(HIT + 0.2, 1.1), rotation: keys([0, 0, 0, 0], [1.3, 6, 0, 0], [1.5, -34, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        ...Object.fromEntries([1, 2, 3].map(i => [`mane_${i}`, { rotation: keys([0, 0, 0, 0], [1.32, 0, 0, 0], [UP + 0.02 + i * 0.03, -42, 0, 0, 'easeOutBack'], [1.76, -34, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) }])),
        chain_1: { rotation: keys([0, 0, 0, 0], [1.3, 24, 0, 0], [1.5, -10, 0, 0, 'easeOutQuad'], [1.7, 8, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        ...maw('right', [0, 1], [HIT, 1], [HIT + 0.06, 0, 'easeInQuad'], [1.36, 0], [UP + 0.04, 1, 'easeOutBack'], [1.78, 0.9], [L, 0.1, 'easeInOutSine']), ...maw('left', [0, 1], [HIT, 1], [HIT + 0.06, 0, 'easeInQuad'], [1.4, 0], [UP + 0.08, 1, 'easeOutBack'], [1.78, 0.9], [L, 0.1, 'easeInOutSine']),
        ...both({
            right_ear: { rotation: keys([0, 0, 0, 0], [HIT, 30, 0, 0], [1.36, 30, 0, 0], [1.5, 16, 0, 0, 'easeOutBack'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_ruff: { rotation: keys([0, 0, 0, 0], [1.32, 0, 0, 0], [UP + 0.04, 0, 0, 26, 'easeOutBack'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_gauntlet: { scale: pop(HIT - 0.02, 1.12) }, right_pauldron: { scale: pop(HIT + 0.08, 1.08) }, right_greave: { scale: pop(HIT + 0.16, 1.12) },
        }),
    });
}

const used = m.pack([/^(hood|.*_ear)$/, /^(mantle|belt|mane_.*|chain_.*|.*_ruff|.*_fauld)$/, /^tail/, /right_(pauldron|gauntlet|maw|greave)/, /left_(pauldron|gauntlet|maw|greave)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
