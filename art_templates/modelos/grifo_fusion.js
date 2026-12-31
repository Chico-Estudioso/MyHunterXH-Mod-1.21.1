// El Grifo fundido contigo: un juez con yelmo de águila, gorguera alta, garras y cola de león. Los seis huesos del jugador son los de nen_npc,
// sueltos bajo root; lo que se mueve solo cuelga de ellos en huesos aparte. Va por fuera de la armadura (1): nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, fan, chain, ramp } = require('./gestos');
const m = new Model('grifo_fusion', [128, 176]);

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Yelmo: la cabeza del Grifo por encima de la tuya, con el pico de visera. La cara queda libre ─
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.4, -4], [8, 3, 8], 'face', { i: 1.18, opt: { shade: 0.2 } });
m.box('hood', 'cowl_back', [-4, 25, 1.6], [8, 5, 3], 'scales', { i: 1.18, opt: { soft: 0.55, shade: 0.1 } });
m.box('hood', 'cere', [-2, 29.8, -7], [4, 3, 2], 'beak', { i: 0.3, opt: { shade: 0.12 } });
m.box('hood', 'beak', [-1.5, 29.8, -10.4], [3, 3, 4], 'beak', { r: [-14, 0, 0], o: [0, 32.6, -6.8], i: 0.25, opt: { shade: -0.08 } });
m.box('hood', 'beak_hook', [-1, 27.2, -11.2], [2, 4, 2], 'beak', { r: [-24, 0, 0], o: [0, 31, -10], i: 0.1, opt: { shade: -0.22, tip: 1 } });
m.box('hood', 'right_brow', [1.2, 31.2, -7.4], [4, 1, 6], 'face', { r: [-14, -18, -10], o: [3, 31.6, -4], i: 0.25, opt: { shade: 0.3 } });
m.box('hood', 'right_eye', [4.8, 29.8, -4.4], [1, 1, 2], 'gem', { r: [-12, 0, 0], o: [5.2, 30.4, -3.4], i: 0.1, opt: { glow: 1 } });
m.bone('right_ear', 'hood', [3.6, 32.2, 0], [62, -26, -30]);
m.plate('right_ear', 'right_ear_a', [2.6, 31.8, -0.5], [2, 6, 1], 'feather', { o: [3.6, 32.2, 0], i: 0.15, opt: { flow: 'y', tip: 1, shade: 0.08 } });
m.plate('right_ear', 'right_ear_b', [3.4, 31.6, 0.2], [2, 5, 1], 'feather', { r: [16, 0, -20], o: [4.2, 32, 0.6], i: 0.1, opt: { flow: 'y', tip: 1, shade: -0.06 } });
[['crest_1', 0, 0, 9, 18], ['right_crest', 2.2, 16, 7, 10]].forEach(([b, x, turn, len, dip]) => {
    m.bone(b, 'hood', [x, 32.8, 1]);
    m.plate(b, b, [x - 1.5, 32.6, 0.8], [3, 1, len], 'feather', { r: [dip, turn, 0], o: [x, 33, 1], opt: { flow: 'z', tip: 1, shade: 0.06 } });
});

// ── Cuerpo: coraza de plumas y una gorguera que se levanta por detrás de la cabeza ─
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'coat', [-4, 13.8, -2], [8, 8, 4], 'fur', { i: 1.15, opt: { shade: -0.3 } });
m.box('mantle', 'yoke', [-4, 21.4, -2], [8, 2, 4], 'scales', { i: 1.2, opt: { soft: 0.55 } });
[[24.2, 2.3, 4, 5], [21, 0, 5, 5], [18, 2, 3, 5]].forEach(([y, x, w, h], i) => { // la pechera, por filas
    const put = (name, cx) => m.plate('mantle', name, [cx - w / 2, y - h, -4.3 + i * 0.2], [w, h, 1], 'feather', { r: [-5 + i, 0, 0], o: [cx, y, -3.8], opt: { flow: 'down', tip: 1, shade: 0.03 - i * 0.05 } });
    if (x) put(`right_bib_${i + 1}`, x); else put(`bib_${i + 1}`, 0);
});
m.box('mantle', 'clasp', [-1, 22.4, -5.4], [2, 2, 1], 'metal', { r: [0, 0, 45], o: [0, 23.4, -4.9], i: 0.3 });
m.box('mantle', 'core', [-0.5, 22.9, -5.9], [1, 1, 1], 'gem', { r: [0, 0, 45], o: [0, 23.4, -5.4], i: 0.25, opt: { glow: 1 } });
m.bone('ruff', 'mantle', [0, 23.4, 2.6]);
m.plate('ruff', 'ruff_mid', [-1.5, 23, 2.6], [3, 8, 1], 'feather', { r: [30, 0, 0], o: [0, 23.4, 3], opt: { flow: 'y', tip: 1, shade: 0.08 } });
m.bone('right_ruff', 'mantle', [2.6, 23.4, 2]);
[[2.6, 2.6, 28, -16, 8], [4.2, 1.8, 24, -36, 8], [5.4, 0.2, 14, -56, 7]].forEach(([x, z, back, out, len], i) =>
    m.plate('right_ruff', `right_ruff_${i + 1}`, [x - 1.5, 23, z], [3, len, 1], 'feather', { r: [back, -10 - i * 18, out], o: [x, 23.4, z + 0.5], opt: { flow: 'y', tip: 1, shade: i % 2 ? 0.02 : 0.08 } }));
m.plate('mantle', 'back_mid', [-1.5, 14.6, 3.2], [3, 9, 1], 'feather', { r: [4, 0, 0], o: [0, 23.6, 3.7], opt: { flow: 'down', tip: 1 } });
m.plate('mantle', 'right_back', [0.6, 15.6, 3.45], [3, 8, 1], 'feather', { r: [4, 0, 14], o: [1.8, 23.6, 3.9], opt: { flow: 'down', tip: 1, shade: -0.04 } });
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 11.8, -2], [8, 2, 4], 'fur', { i: 1.15 });
m.box('belt', 'buckle', [-1.5, 11.6, -3.9], [3, 3, 1], 'metal', { r: [0, 0, 45], o: [0, 13.1, -3.4], i: 0.05 });
m.bone('right_fauld', 'belt', [4.8, 12.6, 0]);
m.plate('right_fauld', 'right_fauld_a', [4.7, 6.6, -2.5], [1, 6, 5], 'fur', { r: [0, 0, 11], o: [5, 12.6, 0], i: 0.1 });
m.plate('right_fauld', 'right_fauld_b', [2, 6.8, 2.6], [3, 6, 1], 'fur', { r: [-10, 0, 5], o: [3.4, 12.6, 3], i: 0.1, opt: { shade: -0.05 } });

// ── Alas, y la cola de león ──────────────────────────────────────────────────
m.box('mantle', 'right_wing_root', [1.4, 18.6, 2.6], [3, 4, 2], 'fur', { i: 0.1, sheet: 'wing' });
require('./alas')(m, 'body', [3.2, 21, 4.2], 0.95, { long: -0.26, quill: -0.38 });
let z = 2.6;
[[-4, 5], [-26, 5], [-6, 4], [26, 4], [34, 4]].forEach(([turn, len], i) => {
    const b = `tail_${i + 1}`;
    m.bone(b, i ? `tail_${i}` : 'belt', [0, 12.4, z + (i ? 0.4 : 0)], [-turn, 0, 0]);
    m.box(b, b, [-1, 11.4, z], [2, 2, len + 1], 'fur', { i: 0.2 - i * 0.06, sheet: 'tail' });
    z += len;
});
m.box('tail_5', 'tail_knot', [-1.5, 10.9, z - 0.6], [3, 3, 4], 'hair', { i: 0.15, opt: { flow: 'z' }, sheet: 'tail' });
m.box('tail_5', 'tail_tuft', [-1, 11.4, z + 3], [2, 2, 3], 'hair', { i: 0.15, opt: { flow: 'z', tip: 1, shade: -0.06 }, sheet: 'tail' });

// ── Brazos: hombrera de plumas y la garra del Grifo por encima del puño ──────
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
[[8.9, 16.4, 7, 5, 10], [8.8, 18, 6, 5, 34], [7.6, 19.6, 6, 4, 64]].forEach(([x, y, h, w, out], i) =>
    m.plate('right_pauldron', `right_pauldron_${i + 1}`, [x, y, -w / 2], [1, h, w], 'feather', { r: [0, 0, out], o: [x, y + h, 0], opt: { flow: 'down', tip: 1, shade: -0.08 + i * 0.07 } }));
m.box('right_pauldron', 'right_sleeve', [4, 16, -2], [4, 8, 4], 'fur', { i: 1.15, opt: { shade: -0.3 } });
m.plate('right_pauldron', 'right_pauldron_top', [4.6, 24.9, -2.5], [4, 1, 5], 'scales', { opt: { soft: 0.55, shade: 0.1 } });
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 10.8, -2], [4, 5, 4], 'scale', { i: 1.15, opt: { shade: -0.24 } });
[[-2.9, 0], [-0.2, 0.05], [2.4, 0]].forEach(([zz, up], i) => // el borde de plumas del que sale la garra, como los pantalones de un águila
    m.plate('right_gauntlet', `right_cuff_${i + 1}`, [8.9, 12.4 + up, zz - 1.3], [1, 5, 3], 'feather', { r: [i * 4 - 4, 0, 14], o: [9.1, 17.2, zz], i: 0.05, opt: { flow: 'down', tip: 1, shade: 0.06 - (i % 2) * 0.06 } }));
m.plate('right_gauntlet', 'right_cuff_f', [4.2, 13, -4.2], [4, 4, 1], 'feather', { r: [-12, 0, 0], o: [6, 16.8, -3.6], i: 0.1, opt: { flow: 'down', tip: 1, shade: 0.04 } });
m.plate('right_gauntlet', 'right_cuff_b', [4.2, 13, 3.2], [4, 4, 1], 'feather', { r: [12, 0, 0], o: [6, 16.8, 3.6], i: 0.1, opt: { flow: 'down', tip: 1, shade: 0.04 } });
m.bone('right_talons', 'right_gauntlet', [6, 10.4, -1]);
[[3.9, -2.5, -13], [6, -3.2, 0], [8.1, -2.5, 13]].forEach(([x, zz, out], i) => { // tres delante y el espolón detrás
    m.box('right_talons', `right_finger_${i + 1}`, [x - 1, 7, zz - 1], [2, 4, 2], 'scale', { r: [16, 0, out], o: [x, 10.6, zz], i: 0.05, opt: { shade: -0.12 } });
    m.box('right_talons', `right_claw_${i + 1}`, [x - 0.5 + out * 0.06, 3.4, zz - 1.9], [1, 4, 1], 'beak', { r: [-12, 0, out], o: [x + out * 0.06, 7.4, zz - 1.4], i: 0.25, opt: { shade: -0.3, tip: 1, flow: 'down' } });
});
m.box('right_talons', 'right_spur', [5, 8, 1.2], [2, 4, 2], 'scale', { r: [-20, 0, 0], o: [6, 11, 2.4], i: 0.05, opt: { shade: -0.12 } });
m.box('right_talons', 'right_spur_claw', [5.5, 5.8, 2.1], [1, 3, 1], 'beak', { r: [6, 0, 0], o: [6, 8, 3], i: 0.15, opt: { shade: -0.3, tip: 1, flow: 'down' } });

// ── Piernas: calza de pelo y zarpa de león ───────────────────────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_thigh', [1.1, 7.4, -2], [3, 4, 4], 'fur', { i: 1.12, opt: { shade: -0.3, inner: 1 } });
m.box('right_greave', 'right_shin_fur', [1.1, 3.4, -2], [3, 4, 4], 'fur', { i: 1.15, opt: { shade: -0.1, inner: 1 } });
m.plate('right_greave', 'right_calf_a', [4.9, 2.6, -2], [1, 6, 4], 'fur', { r: [0, 0, 13], o: [5.1, 8.4, 0], i: 0.1, opt: { shade: 0.04 } });
m.plate('right_greave', 'right_calf_b', [1.4, 2.8, 2.9], [3, 5, 1], 'fur', { r: [-13, 0, 4], o: [2.8, 7.8, 3.2], i: 0.1, opt: { shade: -0.02 } });
m.plate('right_greave', 'right_knee', [1.3, 6, -4], [3, 3, 1], 'fur', { r: [-10, 0, 0], o: [2.8, 8.8, -3.4], i: 0.1, opt: { shade: 0.1 } });
m.box('right_greave', 'right_paw', [1.15, 1.2, -2.6], [3, 1, 5], 'fur', { i: 1.18, opt: { shade: 0.06, inner: 1 } });
for (let i = 0; i < 3; i++) { // tres dedos gordos, separados, cada uno con su uña
    m.box('right_greave', `right_toe_${i + 1}`, [0.1 + i * 1.75, 0.15, -6], [2, 2, 3], 'fur', { i: -0.16, opt: { shade: 0.2 - (i % 2) * 0.05 } });
    m.box('right_greave', `right_toe_claw_${i + 1}`, [0.6 + i * 1.75, 0.15, -7.2], [1, 1, 2], 'beak', { i: 0, opt: { shade: -0.3, tip: 1 } });
}

m.mirror();
m.locator('head', 'parte_eye', [0, 30, -5.6]);
m.locator('body', 'parte_core', [0, 21, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const tail = (length, amp, turns, lift) => chain('tail', 5, length, amp, turns, lift);
// Plegadas como en un escudo: la muñeca por encima del hombro y las plumas cayendo como una capa.
const WING = [8, -46, 74], MID = [0, 4, -128], TIP = [0, -26, -10], SHUT = 0.22;
const wings = (length, amp, turns, [w, d, t], open) => both({
    right_wing: { rotation: wave(length, [0, amp * 0.6, amp], { turns, phase: 0.08, base: w }) },
    right_wing_mid: { rotation: wave(length, [0, amp * 0.4, amp * 0.6], { turns, phase: 0.18, base: d }) },
    right_wing_tip: { rotation: wave(length, [0, amp * 0.6, amp * 0.8], { turns, phase: 0.28, base: t }) },
    ...fan([[0, open], [length, open]]),
});
const plumage = (length, amp, turns, lift = 0) => both({
    right_pauldron: { rotation: wave(length, [0, 0, amp], { turns, phase: 0.1, base: [0, 0, lift] }) },
    right_fauld: { rotation: wave(length, [amp, 0, amp], { turns, phase: 0.3, base: [0, 0, lift] }) },
    right_talons: { rotation: wave(length, [amp, 0, 0], { turns, phase: 0.4, base: [lift * 0.6, 0, 0] }) },
});
// La cresta y la gorguera, de 0 (quietas) a 1 (abiertas del todo).
const plume = (crest, ruff = crest) => ({
    crest_1: { rotation: keys(...crest.map(([t, k, e]) => [t, -58 * k, 0, 0, e])) },
    ruff: { rotation: keys(...ruff.map(([t, k, e]) => [t, 14 * k, 0, 0, e])) },
    ...both({ right_crest: { rotation: keys(...crest.map(([t, k, e]) => [t, -44 * k, 22 * k, 0, e])) }, right_ruff: { rotation: keys(...ruff.map(([t, k, e]) => [t, 8 * k, 0, -14 * k, e])) } }),
});

add('idle', 4, true, {
    ...wings(4, 2, 2, [WING, MID, TIP], SHUT), ...plumage(4, 2, 2), ...tail(4, 10, 1),
    ...plume([[0, 0], [2.6, 0], [2.7, 0.6, 'easeOutQuad'], [3.3, 0, 'easeInOutSine'], [4, 0]], [[0, 0], [1, 0.2, 'easeInOutSine'], [2, 0, 'easeInOutSine'], [2.72, 0.5, 'easeOutQuad'], [4, 0, 'easeInOutSine']]),
    right_ear: { rotation: keys([0, 0, 0, 0], [1.1, 0, 0, 0], [1.2, -14, 0, 6, 'easeOutQuad'], [1.6, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
    left_ear: { rotation: keys([0, 0, 0, 0], [2.6, 0, 0, 0], [2.7, -14, 0, -6, 'easeOutQuad'], [3.2, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
});
add('walk', 0.8, true, { ...wings(0.8, 3, 2, [WING, MID, TIP], SHUT), ...plumage(0.8, 5, 2, 4), ...tail(0.8, 11, 1, -10), ...plume([[0, 0.05], [0.8, 0.05]]) });
// En el aire: abiertas del todo, con golpes largos.
add('air', 0.8, true, {
    ...both({
        right_wing: { rotation: wave(0.8, [6, 8, 36], { base: [-6, -10, 18] }) },
        right_wing_mid: { rotation: wave(0.8, [0, 4, 18], { phase: 0.14, base: [0, 6, -2] }) },
        right_wing_tip: { rotation: wave(0.8, [0, 4, 24], { phase: 0.28, base: [0, 0, 0] }) },
        ...fan([[0, 1], [0.8, 1]]),
    }),
    ...plumage(0.8, 5, 1, 12), ...tail(0.8, 9, 1, -26), ...plume([[0, -0.1], [0.8, -0.1]], [[0, 0.3], [0.8, 0.3]]),
});
// La ráfaga: las alas en alto, como en un estandarte, mientras el Grifo araña por delante. Dura mientras dure.
add('rush', 0.3, true, { ...wings(0.3, 5, 1, [[-4, -26, 52], [0, 6, 20], [0, -4, 16]], 1), ...plumage(0.3, 6, 1, 14), ...tail(0.3, 6, 1, -26), ...plume([[0, 1], [0.15, 0.85], [0.3, 1]]) });

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 el Grifo (animación fuse de grifo) le cae encima desde arriba: lo clava de rodillas, y se levanta abriendo las garras.
{
    const L = 2, HIT = 1.0, pop = (at, over = 1.18) => keys([0, 0, 0, 0], [at, 0, 0, 0], [at + 0.14, over, over, over, 'easeOutCubic'], [at + 0.3, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.6, 0, 0, 0], [0.92, 0, -0.6, 0, 'easeInOutSine'], [HIT + 0.05, 0, -3, 0.6, 'easeOutQuad'], [1.2, 0, -2.8, 0.6], [1.42, 0, 0.8, 0, 'easeOutBack'], [1.66, 0, 0.3, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        body: { rotation: keys([0, 0, 0, 0], [0.7, 8, 0, 0, 'easeInOutSine'], [0.92, 10, 0, 0], [HIT + 0.05, -40, 0, 0, 'easeOutQuad'], [1.2, -38, 0, 0], [1.42, 10, 0, 0, 'easeOutBack'], [1.66, 6, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.5, 34, 0, 0, 'easeInOutSine'], [0.92, 40, 0, 0], [HIT + 0.05, -30, 0, 0, 'easeOutQuad'], [1.2, -26, 0, 0], [1.3, 20, 0, 0, 'easeOutQuad'], [1.44, -6, 0, 0, 'easeInOutSine'], [1.7, -6, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.92, 16, 0, 10, 'easeInOutSine'], [HIT + 0.05, 66, 0, -6, 'easeOutQuad'], [1.16, 78, 0, -24, 'easeInOutSine'], [1.24, 82, 0, -28], [1.42, 10, 0, 58, 'easeOutBack'], [1.68, 14, 0, 46], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
        right_leg: { rotation: keys([0, 0, 0, 0], [0.92, 6, 0, 4, 'easeInOutSine'], [HIT + 0.05, 42, 0, 6, 'easeOutQuad'], [1.2, 40, 0, 6], [1.42, 10, 0, 8, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        left_leg: { rotation: keys([0, 0, 0, 0], [0.92, -6, 0, -4, 'easeInOutSine'], [HIT + 0.05, -36, 0, -6, 'easeOutQuad'], [1.2, -34, 0, -6], [1.42, -10, 0, -8, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        mantle: { scale: pop(HIT) }, belt: { scale: pop(HIT + 0.06) }, hood: { scale: pop(HIT + 0.2, 1.12) },
        tail_1: { scale: pop(HIT + 0.1, 1.1), rotation: keys([0, 0, 0, 0], [HIT + 0.1, 30, 0, 0], [1.46, -44, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        tail_3: { rotation: keys([0, 0, 0, 0], [HIT + 0.1, 20, 0, 0], [1.54, -24, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        ...plume([[0, 0], [1.3, 0], [1.46, 1.2, 'easeOutBack'], [1.72, 1], [L, 0, 'easeInOutSine']]),
        ...both({
            right_ear: { rotation: keys([0, 0, 0, 0], [1.3, 24, 0, 0], [1.5, -10, 0, 0, 'easeOutBack'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_pauldron: { scale: pop(HIT + 0.05, 1.08), rotation: keys([0, 0, 0, 0], [1.4, 0, 0, 26, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_gauntlet: { scale: pop(HIT + 0.08, 1.12) }, right_greave: { scale: pop(HIT + 0.1, 1.2) },
            right_talons: { rotation: keys([0, 0, 0, 0], [1.2, -20, 0, 0], [1.42, 34, 0, 0, 'easeOutBack'], [1.7, 26, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            right_wing: { scale: pop(HIT, 1.06), rotation: keys([0, 10, -70, 40], [HIT + 0.02, 10, -70, 40], [1.2, 14, -60, 58], [1.42, -6, -8, 46, 'easeOutBack'], [1.62, -6, -8, 50], [1.8, 2, -30, 62, 'easeInOutSine'], [L, ...WING, 'easeInOutSine']) },
            right_wing_mid: { rotation: keys([0, 0, 0, -130], [HIT + 0.04, 0, 0, -130], [1.22, 0, 0, -124], [1.46, 0, 4, 18, 'easeOutBack'], [1.64, 0, 4, 14], [L, ...MID, 'easeInOutSine']) },
            right_wing_tip: { rotation: keys([0, 0, -30, -10], [1.24, 0, -30, -10], [1.52, 0, 4, 18, 'easeOutBack'], [1.68, 0, 4, 12], [L, ...TIP, 'easeInOutSine']) },
            ...fan([[0, 0], [1.24, 0], [1.52, 1, 'easeOutBack'], [1.74, 0.95], [L, SHUT, 'easeInOutSine']]),
        }),
    });
}

const used = m.pack([/^(hood|.*_ear|.*crest.*)$/, /^(mantle|belt|.*ruff|.*_fauld)$/, /^tail/, /right_(pauldron|gauntlet|talons|greave)/, /left_(pauldron|gauntlet|talons|greave)/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
