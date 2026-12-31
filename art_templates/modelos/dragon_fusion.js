// El Dragón fundido contigo: un señor con yelmo de cuernos, las alas de manto y un horno en el pecho que se ve por las rendijas de las placas. Ancho y
// pesado, donde el Grifo es tieso y el Pegaso ligero. Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que se mueve solo cuelga de
// ellos en huesos aparte. Va por fuera de la armadura (1): nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, fan, chain } = require('./gestos');
const m = new Model('dragon_fusion', [144, 112]);
const S = (shade, more) => ({ shade, big: 1.5, ...more });

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Yelmo: el cráneo del Dragón por encima del tuyo, con la mandíbula abierta de marco. La cara queda libre ─
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.4, -4], [8, 3, 8], 'scale', { i: 1.18, opt: S(-0.02) });
m.box('hood', 'cowl_back', [-4, 24.6, 1.6], [8, 5, 3], 'scale', { i: 1.18, opt: S(-0.1) });
m.box('hood', 'snout', [-2.5, 30.2, -9.4], [5, 2, 5], 'scale', { r: [-7, 0, 0], o: [0, 32, -5], i: 0.2, opt: S(0.02) });
m.box('hood', 'snout_ridge', [-1.5, 32.2, -9.6], [3, 1, 6], 'beak', { r: [-10, 0, 0], o: [0, 32.6, -4.6], i: 0.15, opt: { shade: -0.08 } });
m.box('hood', 'nose_horn', [-0.5, 32.4, -10], [1, 3, 2], 'beak', { r: [26, 0, 0], o: [0, 32.6, -9], i: 0.15, opt: { shade: -0.24, tip: 1 } });
m.box('hood', 'right_fang', [1.7, 28.4, -9.2], [1, 2, 1], 'beak', { r: [-7, 0, 0], o: [2, 30.4, -8.8], i: 0.1, opt: { shade: 0.28, tip: 1, flow: 'down' } });
m.box('hood', 'right_brow', [1.4, 31.6, -7.2], [4, 2, 6], 'beak', { r: [-14, -14, -12], o: [3.2, 32.4, -3.6], i: 0.1, opt: { shade: -0.1 } });
m.box('hood', 'right_eye', [4.7, 29.8, -4.8], [1, 1, 3], 'gem', { r: [-12, 0, 0], o: [5.2, 30.4, -3.4], i: 0.1, opt: { glow: 1 } });
m.box('hood', 'right_cheek', [4.4, 24.4, -3.4], [1, 5, 4], 'beak', { r: [14, 0, 3], o: [5, 29.6, -1.6], i: 0.3, opt: { shade: 0.02 } });
m.box('hood', 'right_tusk', [4.6, 23.2, -6.6], [1, 1, 4], 'beak', { r: [22, 8, 0], o: [5, 24, -2.8], i: 0.2, opt: { shade: -0.2, tip: 1 } });
m.box('hood', 'right_horn_a', [2.8, 32.4, -0.6], [2, 2, 6], 'beak', { r: [-24, 18, 0], o: [3.8, 33.2, 0], i: 0.4, opt: { shade: -0.16 } });
m.box('hood', 'right_horn_b', [4.6, 35, 4.6], [2, 2, 5], 'beak', { r: [-46, 6, 0], o: [5.6, 35.8, 4.8], i: 0.12, opt: { shade: -0.22 } });
m.box('hood', 'right_horn_c', [5.4, 38.6, 7.8], [1, 1, 5], 'beak', { r: [-74, -8, 0], o: [5.9, 39, 8.2], i: 0.22, opt: { shade: -0.32, tip: 1 } });
m.bone('right_ear', 'hood', [4.8, 28.6, 1]); // la gola del Dragón, abierta detrás de la mandíbula
[[4, -20, 5], [22, -4, 6], [40, 12, 5]].forEach(([turn, dip, len], i) =>
    m.plate('right_ear', `right_frill_${i + 1}`, [4.4, 28.4 - i * 1.3, 0.8], [1, 2, len], i % 2 ? 'beak' : 'skin', { r: [dip, 66 - turn, 0], o: [4.9, 29 - i * 1.2, 1], i: 0.12, opt: { flow: 'z', shade: i % 2 ? -0.1 : 0.04 } }));

// ── Pecho: el horno, y tres placas que se levantan como agallas ──────────────
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'cuirass', [-4, 13.6, -2], [8, 9, 4], 'scale', { i: 1.15, opt: S(-0.29) });
m.box('mantle', 'yoke', [-4.5, 21.6, -2], [9, 2, 4], 'scale', { i: 1.3, opt: S(0) });
m.box('mantle', 'furnace', [-2.5, 13.4, -4.1], [5, 9, 1], 'gem', { i: 0.1, opt: { glow: 1 } });
[[19.7, 7, 3], [15.6, 6, 3], [12.7, 5, 2]].forEach(([y, w, h], i) => { // cada una cuelga de su borde de arriba, y entre una y otra se ve el horno
    m.bone(`plate_${i + 1}`, 'mantle', [0, y + h, -4]);
    m.box(`plate_${i + 1}`, `plate_${i + 1}`, [-w / 2, y, -5], [w, h, 1], 'beak', { r: [-4 + i * 2, 0, 0], o: [0, y + h, -4], i: 0.05, sheet: 'mantle', opt: { shade: -0.04 - i * 0.05 } });
});
m.box('mantle', 'right_collar', [1.2, 22.6, 2.6], [4, 5, 1], 'beak', { r: [18, -20, -16], o: [3, 23, 3], i: 0.15, opt: { shade: -0.12 } });
[[22, 4, 4], [18.4, 4, 3], [15, 3, 3]].forEach(([y, h, l], i) => m.plate('mantle', `spike_${i + 1}`, [-0.5, y - 1, 3], [1, h, l], 'beak', { r: [-24, 0, 0], o: [0, y, 3.4], i: 0.1, opt: { shade: -0.24, tip: 1 } }));
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 11.6, -2], [8, 2, 4], 'beak', { i: 1.2, opt: { shade: -0.2 } });
m.box('belt', 'buckle', [-1, 11.6, -4.1], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [0, 12.6, -3.6], i: 0.1, opt: { glow: 1 } });
m.bone('tabard', 'belt', [0, 11.8, -3.4]);
m.plate('tabard', 'tabard_a', [-1.5, 7.4, -4.2], [3, 4, 1], 'beak', { o: [0, 11.8, -3.6], i: 0.12, opt: { shade: 0.06 } });
m.plate('tabard', 'tabard_b', [-1, 4.4, -3.9], [2, 4, 1], 'beak', { o: [0, 8, -3.4], i: 0.05, opt: { shade: -0.04, tip: 1, flow: 'down' } });
m.bone('right_fauld', 'belt', [4.8, 12.6, 0]);
m.box('right_fauld', 'right_fauld_a', [4.4, 8.4, -2.5], [1, 5, 5], 'scale', { r: [0, 0, 9], o: [5, 12.6, 0], i: 0.15, opt: S(-0.2) });

// ── Alas de manto y la cola con su maza ──────────────────────────────────────
m.box('mantle', 'right_wing_root', [1.4, 18.6, 2.8], [3, 4, 2], 'scale', { i: 0.2, sheet: 'wing', opt: S(-0.12) });
require('./alas_membrana')(m, 'body', [3.4, 21.4, 4.4], 0.95);
let z = 2.4;
const W = [4, 4, 3, 3, 2, 2];
[[24, 5], [10, 5], [-6, 5], [-16, 4], [-12, 4], [-4, 3]].forEach(([turn, len], i) => {
    const b = `tail_${i + 1}`, w = W[i];
    m.bone(b, i ? `tail_${i}` : 'belt', [0, 12.6, z + (i ? 0.4 : 0)], [turn, 0, 0]);
    m.box(b, b, [-w / 2, 12.6 - w / 2, z], [w, w, len + 1], 'scale', { i: 0.12, sheet: 'tail', opt: S(-0.06) });
    if (i < 5) m.plate(b, `tail_spike_${i + 1}`, [-0.5, 12.6 + w / 2 - 0.8, z + len * 0.4], [1, 3, 3], 'beak', { r: [42, 0, 0], o: [0, 12.6 + w / 2, z + len * 0.5], i: 0.06, opt: { shade: -0.24, tip: 1 }, sheet: 'tail' });
    z += len;
});
m.box('tail_6', 'tail_club', [-1.5, 11.1, z - 1], [3, 3, 4], 'beak', { i: 0.3, opt: { shade: -0.12 }, sheet: 'tail' });
m.box('tail_6', 'tail_point', [-0.5, 12.1, z + 2.4], [1, 1, 5], 'beak', { i: 0.25, opt: { shade: -0.32, tip: 1 }, sheet: 'tail' });
[[0, 60, 5], [1.8, 38, 4]].forEach(([dz, out, len], i) => m.box('tail_6', `right_tail_barb_${i + 1}`, [0.6, 12.1, z - 0.4 + dz], [1, 1, len], 'beak', { r: [0, out, 0], o: [1, 12.6, z + dz], i: 0.28 - i * 0.06, opt: { shade: -0.3, tip: 1 }, sheet: 'tail' }));

// ── Brazos: hombrera con dos cuernos y una zarpa más grande que tu puño ──────
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
m.box('right_pauldron', 'right_pauldron_top', [4.4, 21.8, -3], [6, 3, 6], 'scale', { r: [0, 0, -16], o: [6, 24, 0], i: 0.35, opt: S(0.04) });
m.box('right_pauldron', 'right_pauldron_low', [7.4, 17.8, -2.5], [2, 5, 5], 'scale', { r: [0, 0, 10], o: [8, 22.4, 0], i: 0.3, opt: S(-0.08) });
[[-1.8, -14], [1.8, 16]].forEach(([zz, lean], i) => {
    m.box('right_pauldron', `right_spike_${i + 1}`, [7.6, 23.8, zz - 1], [2, 3, 2], 'beak', { r: [lean, 0, -40], o: [8.4, 24, zz], i: 0.15, opt: { shade: -0.18 } });
    m.box('right_pauldron', `right_spike_tip_${i + 1}`, [8.1, 26.6, zz - 0.5], [1, 4 - i, 1], 'beak', { r: [lean, 0, -40], o: [8.4, 24, zz], i: 0.2, opt: { shade: -0.3, tip: 1 } });
});
m.box('right_pauldron', 'right_sleeve', [4, 15.6, -2], [4, 6, 4], 'scale', { i: 1.15, opt: S(0) }); // más clara que el pecho: así el brazo no se funde con él
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 10.6, -2], [4, 5, 4], 'scale', { i: 1.2, opt: S(0.02) });
m.box('right_gauntlet', 'right_guard', [8.2, 10.8, -2], [1, 6, 4], 'beak', { r: [0, 0, 9], o: [9, 16.4, 0], i: 0.35, opt: { shade: -0.12 } });
m.plate('right_gauntlet', 'right_elbow_fin', [5.5, 12.4, 2.8], [1, 5, 5], 'beak', { r: [-26, 0, 0], o: [6, 13, 3], i: 0.1, opt: { shade: -0.22, tip: 1 } });
m.bone('right_talons', 'right_gauntlet', [6, 10.4, -1]);
m.box('right_talons', 'right_palm', [4, 8.2, -2], [4, 3, 4], 'scale', { i: 0.8, opt: S(-0.12) });
[[3.6, -2.2, -10], [6, -2.8, 0], [8.4, -2.2, 10]].forEach(([x, zz, out], i) => { // tres delante y el pulgar detrás
    m.box('right_talons', `right_finger_${i + 1}`, [x - 1, 5.6, zz - 1], [2, 3, 2], 'scale', { r: [14, 0, out], o: [x, 8.4, zz], i: 0.15, opt: S(-0.12) });
    m.box('right_talons', `right_claw_${i + 1}`, [x - 0.5 + out * 0.07, 2.2, zz - 1.8], [1, 4, 1], 'beak', { r: [-16, 0, out], o: [x + out * 0.07, 6, zz - 1.2], i: 0.32, opt: { shade: -0.32, tip: 1, flow: 'down' } });
});
m.box('right_talons', 'right_thumb', [3.2, 6.4, 1], [2, 3, 2], 'scale', { r: [-10, 0, -16], o: [4.4, 9, 2], i: 0.1, opt: S(-0.14) });
m.box('right_talons', 'right_thumb_claw', [3.4, 3.8, 1.5], [1, 3, 1], 'beak', { r: [-4, 0, -12], o: [4.2, 6.6, 2], i: 0.22, opt: { shade: -0.32, tip: 1, flow: 'down' } });

// ── Piernas: columnas de escamas y pies de tres garras ───────────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_shin_scale', [1.1, 3, -2], [3, 5, 4], 'scale', { i: 1.17, opt: S(-0.12, { inner: 1 }) });
m.box('right_greave', 'right_shin_plate', [1.2, 3, -4.2], [3, 6, 1], 'beak', { r: [-3, 0, 0], o: [2.7, 6, -3.6], i: 0.12, opt: { shade: 0.02 } });
m.box('right_greave', 'right_knee', [1.7, 8.2, -5.2], [2, 3, 2], 'beak', { r: [-24, 0, 0], o: [2.7, 8.4, -3.8], i: 0.1, opt: { shade: -0.16, tip: 1 } });
m.plate('right_greave', 'right_calf_spike', [2.2, 4, 3], [1, 3, 4], 'beak', { r: [-24, 0, 0], o: [2.7, 5, 3.2], i: 0.1, opt: { shade: -0.24, tip: 1 } });
m.box('right_greave', 'right_foot', [1.15, 1.2, -2.6], [3, 1, 5], 'scale', { i: 1.18, opt: S(0, { inner: 1 }) });
for (let i = 0; i < 3; i++) {
    m.box('right_greave', `right_toe_${i + 1}`, [0.1 + i * 1.75, 0.15, -6], [2, 2, 3], 'scale', { i: -0.12, opt: S(0.02 - (i % 2) * 0.06) });
    m.box('right_greave', `right_toe_claw_${i + 1}`, [0.6 + i * 1.75, 0.2, -8.2], [1, 1, 3], 'beak', { i: 0.14, opt: { shade: -0.32, tip: 1 } });
}

m.mirror();
m.locator('head', 'parte_eye', [0, 30, -5.6]);
m.locator('body', 'parte_core', [0, 18, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const tail = (length, amp, turns, lift) => chain('tail', 6, length, amp, turns, lift);
// De manto: las muñecas por encima de los hombros, algo abiertas, y los dedos cayendo casi hasta el suelo.
const WING = [12, -34, 64], MID = [0, 2, -122], TIP = [0, -20, -14], SHUT = 0.3;
const wings = (length, amp, turns, [w, d, t], open) => both({
    right_wing: { rotation: wave(length, [0, amp * 0.6, amp], { turns, phase: 0.08, base: w }) },
    right_wing_mid: { rotation: wave(length, [0, amp * 0.4, amp * 0.6], { turns, phase: 0.18, base: d }) },
    right_wing_tip: { rotation: wave(length, [0, amp * 0.6, amp * 0.8], { turns, phase: 0.28, base: t }) },
    ...fan([[0, open], [length, open]]),
});
const plates = (length, amp, turns, lift = 0) => ({
    tabard: { rotation: wave(length, [amp, 0, 0], { turns, phase: 0.2, base: [lift, 0, 0] }) },
    ...both({
        right_pauldron: { rotation: wave(length, [0, 0, amp * 0.6], { turns, phase: 0.1, base: [0, 0, lift * 0.6] }) },
        right_fauld: { rotation: wave(length, [amp, 0, amp * 0.6], { turns, phase: 0.3, base: [0, 0, lift] }) },
        right_talons: { rotation: wave(length, [amp, 0, 0], { turns, phase: 0.4, base: [lift * 0.6, 0, 0] }) },
    }),
});
// Las rendijas del pecho y la gola, de 0 (cerradas) a 1 (abiertas del todo): se ve el horno.
const vent = (...list) => ({
    ...Object.fromEntries([1, 2, 3].map(i => [`plate_${i}`, { rotation: list.map(([t, k, e]) => [t, [30 * k, 0, 0], e]) }])),
    ...both({ right_ear: { rotation: list.map(([t, k, e]) => [t, [0, 44 * k, 0], e]) } }),
});

add('idle', 4, true, { ...wings(4, 1.6, 2, [WING, MID, TIP], SHUT), ...plates(4, 1.6, 2), ...tail(4, 6, 1), ...vent([0, 0.1], [1, 0.34, 'easeInOutSine'], [2, 0.1, 'easeInOutSine'], [3, 0.34, 'easeInOutSine'], [4, 0.1, 'easeInOutSine']) });
add('walk', 0.8, true, { ...wings(0.8, 2.6, 2, [WING, MID, TIP], SHUT), ...plates(0.8, 5, 2, 4), ...tail(0.8, 7, 1, -5), ...vent([0, 0.15], [0.8, 0.15]) });
// En el aire: aletazos hondos, de bicho que pesa.
add('air', 1, true, {
    ...both({
        right_wing: { rotation: wave(1, [6, 8, 38], { base: [-6, -10, 18] }) },
        right_wing_mid: { rotation: wave(1, [0, 4, 20], { phase: 0.14, base: [0, 6, -2] }) },
        right_wing_tip: { rotation: wave(1, [0, 4, 24], { phase: 0.28, base: [0, 0, 0] }) },
        ...fan([[0, 1], [1, 1]]),
    }),
    ...plates(1, 5, 1, 12), ...tail(1, 6, 1, -12), ...vent([0, 0.2], [0.5, 0.5, 'easeInOutSine'], [1, 0.2, 'easeInOutSine']),
});
// La ráfaga: las alas abiertas y echadas hacia delante, con el horno a la vista, mientras el Dragón muerde. Dura mientras dure.
add('rush', 0.3, true, { ...wings(0.3, 4, 1, [[8, 4, 40], [0, 6, -14], [0, 2, 8]], 1), ...plates(0.3, 5, 1, 12), ...tail(0.3, 4, 1, -14), ...vent([0, 1], [0.15, 0.8], [0.3, 1]) });

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 el Dragón (animación fuse de dragon) te ha cerrado las alas alrededor: te quedas encogido dentro, el horno prende y las abres de golpe.
{
    const L = 2, HIT = 1.0, OPEN = 1.44, pop = (t, over = 1.12) => keys([0, 0, 0, 0], [t, 0, 0, 0], [t + 0.14, over, over, over, 'easeOutCubic'], [t + 0.3, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    const HUG = [[74, 58, 10], [0, 6, -74], [0, 8, -56]];
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [HIT, 0, -1, 0, 'easeInOutSine'], [1.28, 0, -1.8, 0, 'easeInOutSine'], [OPEN, 0, 0.7, 0, 'easeOutBack'], [1.6, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        body: { rotation: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [HIT, -16, 0, 0, 'easeInOutSine'], [1.28, -26, 0, 0, 'easeInOutSine'], [OPEN, 14, 0, 0, 'easeOutBack'], [1.68, 9, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [HIT, -24, 0, 0, 'easeInOutSine'], [1.28, -32, 0, 0, 'easeInOutSine'], [OPEN, 26, 0, 0, 'easeOutBack'], [1.7, 20, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({ // los brazos cruzados sobre el pecho, y abiertos con las palmas al frente
            right_arm: { rotation: keys([0, 0, 0, 0], [0.7, 6, 0, 4, 'easeInOutSine'], [HIT, 62, 0, -30, 'easeInOutSine'], [1.28, 74, 0, -38, 'easeInOutSine'], [OPEN, 22, 0, 52, 'easeOutBack'], [1.7, 20, 0, 44], [L, 0, 0, 0, 'easeInOutSine']) },
            right_leg: { rotation: keys([0, 0, 0, 0], [HIT, 0, 0, 0], [1.28, 0, 0, 3, 'easeInOutSine'], [OPEN, 0, 0, 11, 'easeOutBack'], [1.7, 0, 0, 10], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
        mantle: { scale: pop(HIT) }, belt: { scale: pop(HIT + 0.06) }, hood: { scale: pop(HIT + 0.12, 1.1) },
        tail_1: { scale: pop(HIT + 0.1, 1.08), rotation: keys([0, 0, 0, 0], [1.28, 10, 0, 0], [1.5, -26, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        tail_3: { rotation: keys([0, 0, 0, 0], [1.28, 4, 0, 0], [1.58, -20, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        tabard: { rotation: keys([0, 0, 0, 0], [1.28, 8, 0, 0], [1.5, 34, 0, 0, 'easeOutCubic'], [1.76, -4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        ...vent([0, 0], [1.12, 0], [1.3, 0.3, 'easeInOutSine'], [OPEN + 0.02, 1.3, 'easeOutBack'], [1.74, 1], [L, 0.1, 'easeInOutSine']),
        ...both({
            right_pauldron: { scale: pop(HIT + 0.04, 1.08), rotation: keys([0, 0, 0, 0], [1.3, 0, 0, 0], [1.5, 0, 0, 16, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_gauntlet: { scale: pop(HIT + 0.08, 1.08) }, right_greave: { scale: pop(HIT + 0.1, 1.12) },
            right_talons: { rotation: keys([0, 0, 0, 0], [1.28, -16, 0, 0], [OPEN + 0.02, 30, 0, 0, 'easeOutBack'], [1.72, 22, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            right_wing: { scale: pop(HIT - 0.04, 1.04), rotation: keys([0, ...HUG[0]], [1.14, ...HUG[0]], [1.3, 78, 64, 12, 'easeInOutSine'], [OPEN + 0.02, -6, -6, 40, 'easeOutBack'], [1.68, -6, -8, 46], [L, ...WING, 'easeInOutSine']) },
            right_wing_mid: { rotation: keys([0, ...HUG[1]], [1.14, ...HUG[1]], [1.3, 0, 6, -80, 'easeInOutSine'], [OPEN + 0.05, 0, 4, 14, 'easeOutBack'], [1.7, 0, 4, 10], [L, ...MID, 'easeInOutSine']) },
            right_wing_tip: { rotation: keys([0, ...HUG[2]], [1.3, 0, 8, -60], [OPEN + 0.08, 0, 4, 14, 'easeOutBack'], [1.72, 0, 4, 10], [L, ...TIP, 'easeInOutSine']) },
            ...fan([[0, 0.7], [1.3, 0.75], [OPEN + 0.08, 1, 'easeOutBack'], [1.76, 1], [L, SHUT, 'easeInOutSine']]),
        }),
    });
}

const used = m.pack([/^(hood|.*_ear)$/, /^(mantle|belt|tabard|.*_fauld)$/, /^tail/, /right_(pauldron|gauntlet|talons|greave)/, /left_(pauldron|gauntlet|talons|greave)/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
