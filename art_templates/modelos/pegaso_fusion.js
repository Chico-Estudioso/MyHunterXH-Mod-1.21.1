// El Pegaso fundido contigo: lo que se pone encima de tu cuerpo. Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que
// se mueve solo cuelga de ellos en huesos aparte. Va por fuera de la túnica (0,85) y de la armadura (1): nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, fan, chain, ripple } = require('./gestos');
const m = new Model('pegaso_fusion', [128, 128]);

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Cabeza: diadema con su joya, alas en las sienes, orejas y crin ───────────
m.bone('crown', 'head', [0, 30, 0]);
// Una losa fina que atraviesa la cabeza: por fuera se ve una banda, sin hueco aunque no se lleve casco.
m.box('crown', 'diadem', [-5, 29.8, -5], [10, 1, 10], 'metal', { i: 0.15 });
m.box('crown', 'brow', [-1.5, 28.9, -6.2], [3, 3, 1], 'metal', { r: [0, 0, 45], o: [0, 30.4, -5.7], i: 0.05 });
m.box('crown', 'gem', [-1, 29.4, -6.8], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [0, 30.4, -6.3], i: 0.1, opt: { glow: 1 } });
m.bone('right_temple', 'crown', [5.6, 30, -2.4], [0, 14, 0]);
m.plate('right_temple', 'right_temple_a', [5.4, 29.4, -2.6], [1, 2, 8], 'feather', { r: [-30, 0, 0], o: [5.2, 30, -2.4], i: 0.1, opt: { flow: 'z', tip: 1 } });
m.plate('right_temple', 'right_temple_b', [5.5, 28.6, -2.2], [1, 2, 6], 'feather', { r: [-12, 3, 0], o: [5.2, 29.4, -2.4], opt: { flow: 'z', tip: 1 } });
m.bone('right_ear', 'head', [2.9, 32.6, -0.6], [-8, -10, -14]);
m.box('right_ear', 'right_ear_low', [1.9, 32.4, -1.2], [2, 3, 1], 'face', { i: 0.15 });
m.box('right_ear', 'right_ear_tip', [2.4, 35.3, -1.2], [1, 2, 1], 'face', { i: 0.05 });

const lock = (bone, name, at, tall, l1, l2, slope, side) => {
    const r = slope * Math.PI / 180, end = [at[0] + side * 0.4, at[1] - Math.sin(r) * (l1 - 0.7), at[2] + Math.cos(r) * (l1 - 0.7)];
    m.plate(bone, name + 'a', [at[0] - 0.5, at[1] - tall / 2, at[2]], [1, tall, l1], 'hair', { r: [slope, side * 6, 0], o: at, i: 0.35, opt: { flow: 'z' } });
    m.plate(bone, name + 'b', [end[0] - 0.5, end[1] - (tall - 2) / 2, end[2]], [1, tall - 2, l2], 'hair', { r: [slope + 14, side * 10, 0], o: end, i: 0.15, opt: { flow: 'z', tip: 1 } });
};
m.bone('mane_1', 'head', [0, 32.6, -2]);
m.box('mane_1', 'mane_base_1', [-1, 32, -4], [2, 2, 8], 'hair', { i: 0.25, opt: { flow: 'z' } });
lock('mane_1', 'mane_1', [0.3, 33.6, -2.4], 4, 5, 4, -14, 1);
lock('mane_1', 'mane_2', [-0.3, 33.2, 1.2], 5, 5, 4, 8, -1);
m.bone('mane_2', 'head', [0, 31.4, 4.6]);
m.box('mane_2', 'mane_base_2', [-1, 25, 4], [2, 8, 2], 'hair', { i: 0.25, opt: { flow: 'y' } });
lock('mane_2', 'mane_3', [0.3, 30.6, 4.6], 5, 5, 4, 26, 1);
lock('mane_2', 'mane_4', [-0.3, 27, 4.8], 5, 5, 4, 46, -1);

// ── Cuerpo: manto de plumas en los hombros, joya en el pecho y cinto con faldones ─
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'yoke', [-4, 21.6, -2], [8, 2, 4], 'scales', { i: 1.12 });
// Plumas en abanico alrededor del cuello, por delante y por detrás: más largas en el centro.
for (const [side, z, lean, lens] of [['front', -4.2, -4, [6, 6, 5]], ['back', 3.2, 4, [9, 8, 6]]]) {
    lens.forEach((len, i) => {
        const o = [i * 1.7, 24.4, z + 0.5];
        m.plate('mantle', `mantle_${side}_${i ? 'right_' + i : 'mid'}`, [o[0] - 1.5, 24.6 - len, z + (i % 2 ? 0.25 : 0) * (side === 'front' ? 1 : -1)], [3, len, 1], 'feather',
            { r: [lean, 0, i * 15], o, opt: { flow: 'down', tip: 1, shade: i % 2 ? -0.04 : 0 } });
    });
}
m.plate('mantle', 'right_shoulder_top', [1.6, 24.7, -3.4], [4, 1, 7], 'scales', { r: [0, 0, -8], o: [1.6, 25, 0] });
m.box('mantle', 'clasp', [-1.5, 21.4, -5.2], [3, 3, 1], 'metal', { r: [0, 0, 45], o: [0, 22.9, -4.7], i: 0.1 });
m.box('mantle', 'core', [-1, 21.9, -5.8], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [0, 22.9, -5.3], i: 0.1, opt: { glow: 1 } });
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-5, 12.2, -3], [10, 1, 6], 'metal', { i: 0.15 });
m.bone('right_fauld', 'belt', [5, 12.4, 0]);
m.plate('right_fauld', 'right_fauld_a', [4.6, 5.8, -2], [1, 7, 4], 'feather', { r: [0, 0, 12], o: [5, 12.4, 0], opt: { flow: 'down', tip: 1 } });
m.plate('right_fauld', 'right_fauld_b', [5.4, 7.8, -2.6], [1, 5, 3], 'feather', { r: [-8, 0, 18], o: [5, 12.4, 0], opt: { flow: 'down', tip: 1 } });
m.plate('right_fauld', 'right_fauld_c', [5.4, 7.4, 0.2], [1, 5, 3], 'feather', { r: [14, 0, 18], o: [5, 12.4, 0], opt: { flow: 'down', tip: 1 } });

// ── Alas y cola ──────────────────────────────────────────────────────────────
m.box('mantle', 'right_wing_root', [1.4, 18.6, 2.6], [3, 4, 2], 'fur', { i: 0.1, sheet: 'wing' });
require('./alas')(m, 'body', [3.2, 21, 4.2], 0.9);
m.bone('tail_1', 'belt', [0, 12.6, 3], [6, 0, 0]);
m.box('tail_1', 'tail_1', [-1, 11.6, 2.4], [2, 2, 3], 'hair', { i: 0.3, opt: { flow: 'z' } });
m.bone('tail_2', 'tail_1', [0, 12.6, 5.2], [34, 0, 0]);
m.box('tail_2', 'tail_2', [-1.5, 11, 4.8], [3, 3, 4], 'hair', { i: 0.1, opt: { flow: 'z' } });
m.bone('tail_3', 'tail_2', [0, 12.6, 8.4], [24, 0, 0]);
m.box('tail_3', 'tail_3', [-1.5, 10.4, 7.8], [3, 4, 5], 'hair', { i: 0.3, opt: { flow: 'z' } });
m.bone('tail_4', 'tail_3', [0, 12.6, 12.4], [0, 0, 0]);
m.box('tail_4', 'tail_4', [-1.5, 10.8, 11.6], [3, 4, 4], 'hair', { i: 0.05, opt: { flow: 'z', tip: 0.4 } });
m.bone('tail_5', 'tail_4', [0, 12.4, 15.2], [-26, 0, 0]);
m.box('tail_5', 'tail_5', [-1, 11, 14.8], [2, 3, 3], 'hair', { i: 0.1, opt: { flow: 'z', tip: 0.7 } });
m.plate('tail_5', 'tail_tip', [-0.5, 11.2, 17.2], [1, 2, 3], 'hair', { r: [-12, 0, 0], o: [0, 12, 17.2], i: 0.15, opt: { flow: 'z', tip: 1 } });

// ── Brazos: hombrera de plumas y puño de casco ───────────────────────────────
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
m.plate('right_pauldron', 'right_pauldron_a', [8.8, 16.6, -2.5], [1, 7, 5], 'feather', { r: [0, 0, 12], o: [9, 23, 0], opt: { flow: 'down', tip: 1, shade: -0.05 } });
m.plate('right_pauldron', 'right_pauldron_b', [8.8, 18.4, -2], [1, 6, 4], 'feather', { r: [0, 0, 34], o: [8.6, 24, 0], opt: { flow: 'down', tip: 1 } });
m.plate('right_pauldron', 'right_pauldron_c', [7.8, 20, -1.5], [1, 6, 3], 'feather', { r: [0, 0, 66], o: [7.8, 25.2, 0], opt: { flow: 'down', tip: 1, shade: 0.06 } });
m.plate('right_pauldron', 'right_pauldron_top', [4.6, 24.9, -2.5], [4, 1, 5], 'scales', {});
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 13.4, -2], [4, 3, 4], 'fur', { i: 1.15, opt: { shade: 0.16 } });
// El puño es un casco: corona clara, pared oscura con su hendidura y la herradura asomando por abajo.
m.box('right_gauntlet', 'right_coronet', [4, 12.8, -2], [4, 1, 4], 'scales', { i: 1.4 });
m.box('right_gauntlet', 'right_fist', [4, 10.4, -2], [4, 1, 4], 'hoof', { i: 1.25, opt: { cleft: 1 } });
m.box('right_gauntlet', 'right_shoe', [3, 8.6, -3], [6, 1, 6], 'metal', { i: 0.35 });
m.box('right_gauntlet', 'right_knuckle', [5, 13.4, -4.2], [2, 2, 1], 'metal', { r: [0, 0, 45], o: [6, 14.4, -3.7], i: 0.05 });
m.bone('right_blades', 'right_gauntlet', [7.4, 15, 1.4]);
[[16, 8, -40], [14.4, 7, -26], [13, 5, -12]].forEach(([y, len, up], i) => {
    m.plate('right_blades', `right_blade_${i + 1}`, [8.6 - i * 0.1, y - 1, 0.6], [1, 2, len], 'feather', { r: [up, 16, 0], o: [9, y, 0.6], i: 0.1, opt: { flow: 'z', tip: 1 } });
});

// ── Piernas: caña, casco y alitas en el tobillo ──────────────────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_shin_fur', [1.1, 3.9, -2], [3, 3, 4], 'fur', { i: 1.15, opt: { shade: 0.12, inner: 1 } });
m.box('right_greave', 'right_hoof', [1.15, 1.2, -2.6], [3, 1, 5], 'hoof', { i: 1.2, opt: { cleft: 1, inner: 1 } });
// Las cernejas: el pelo que cae sobre el casco, por delante y por fuera. Separan una pierna de la otra.
m.plate('right_greave', 'right_fetlock_a', [1, 1.6, -4], [3, 3, 1], 'hair', { r: [18, 0, 4], o: [2.6, 4.6, -3.4], i: 0.1, opt: { flow: 'down', tip: 1 } });
m.plate('right_greave', 'right_fetlock_b', [5, 1.5, -2.6], [1, 3, 4], 'hair', { r: [0, 0, 20], o: [5.2, 4.6, -0.6], i: 0.1, opt: { flow: 'down', tip: 1 } });
m.plate('right_greave', 'right_ankle_a', [5.2, 3.6, 0], [1, 2, 7], 'feather', { r: [-46, 18, 0], o: [5.6, 4.4, 0], i: 0.05, opt: { flow: 'z', tip: 1 } });
m.plate('right_greave', 'right_ankle_b', [5.3, 2.6, 0.2], [1, 2, 5], 'feather', { r: [-22, 22, 0], o: [5.6, 3.4, 0.2], opt: { flow: 'z', tip: 1 } });

m.mirror();
m.locator('head', 'parte_eye', [0, 30, -5.6]);
m.locator('body', 'parte_core', [0, 21, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const tail = (length, amp, turns, lift) => chain('tail', 5, length, amp, turns, lift);
const mane = (length, amp, turns, lean) => ripple(['mane_1', 'mane_2'], length, amp, turns, lean);
const WING = [4, -34, 62], MID = [0, 16, 4], TIP = [0, -42, 2], SHUT = 0.42;
const wings = (length, amp, turns, [w, d, t], open) => both({
    right_wing: { rotation: wave(length, [0, amp * 0.5, amp], { turns, phase: 0.08, base: w }) },
    right_wing_mid: { rotation: wave(length, [0, amp * 0.7, amp * 0.6], { turns, phase: 0.18, base: d }) },
    right_wing_tip: { rotation: wave(length, [0, amp, amp * 0.8], { turns, phase: 0.28, base: t }) },
    ...fan([[0, open], [length, open]]),
});
const feathers = (length, amp, turns, lift = 0) => both({
    right_pauldron: { rotation: wave(length, [0, 0, amp], { turns, phase: 0.1, base: [0, 0, lift] }) },
    right_fauld: { rotation: wave(length, [amp, 0, amp], { turns, phase: 0.3, base: [0, 0, lift] }) },
    right_temple: { rotation: wave(length, [0, amp * 1.2, 0], { turns, phase: 0.2, base: [0, lift * 0.6, 0] }) },
    right_blades: { rotation: wave(length, [amp * 0.6, 0, 0], { turns, phase: 0.4 }) },
});

add('idle', 4, true, {
    ...wings(4, 3, 2, [WING, MID, TIP], SHUT), ...feathers(4, 2, 2), ...tail(4, 9, 1), ...mane(4, 3, 1),
    right_ear: { rotation: keys([0, 0, 0, 0], [1.1, 0, 0, 0], [1.2, -16, 12, -8, 'easeOutQuad'], [1.4, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
    left_ear: { rotation: keys([0, 0, 0, 0], [2.7, 0, 0, 0], [2.82, -18, -14, 8, 'easeOutQuad'], [3.1, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
});
add('walk', 0.8, true, { ...wings(0.8, 5, 2, [[4, -50, 46], MID, TIP], SHUT), ...feathers(0.8, 5, 2, 4), ...tail(0.8, 11, 1, -16), ...mane(0.8, 5, 2, -4) });
// En el aire: abiertas del todo y batiendo.
add('air', 0.7, true, {
    ...both({
        right_wing: { rotation: wave(0.7, [6, 8, 34], { base: [-8, -8, 16] }) },
        right_wing_mid: { rotation: wave(0.7, [0, 6, 22], { phase: 0.14, base: [0, 6, 4] }) },
        right_wing_tip: { rotation: wave(0.7, [0, 6, 26], { phase: 0.28, base: [0, -4, 2] }) },
        ...fan([[0, 0.95], [0.7, 0.95]]),
    }),
    ...feathers(0.7, 5, 1, 12), ...tail(0.7, 10, 1, -28), ...mane(0.7, 6, 1, -10),
});
// La ráfaga: las alas echadas atrás, abiertas y temblando, mientras el Pegaso pega por delante. Dura mientras dure.
add('rush', 0.3, true, { ...wings(0.3, 7, 1, [[-6, -34, 34], [0, 10, 12], [0, -10, 8]], 0.9), ...feathers(0.3, 6, 1, 14), ...tail(0.3, 6, 1, -30), ...mane(0.3, 5, 1, -12) });

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// Hasta el segundo 1 el Pegaso (animación fuse de pegaso) se le viene encima por la espalda; ahí revienta y salen las piezas.
{
    const L = 2, HIT = 1.0, pop = (at, over = 1.18) => keys([0, 0, 0, 0], [at, 0, 0, 0], [at + 0.14, over, over, over, 'easeOutCubic'], [at + 0.3, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [0.92, 0, -1.2, 0, 'easeInOutSine'], [HIT + 0.04, 0, -2.6, -2.4, 'easeOutQuad'], [1.3, 0, 1.4, 0.4, 'easeOutBack'], [1.6, 0, 0.6, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        body: { rotation: keys([0, 0, 0, 0], [0.92, 6, 0, 0, 'easeInOutSine'], [HIT + 0.04, -30, 0, 0, 'easeOutQuad'], [1.14, -28, 0, 0], [1.34, 14, 0, 0, 'easeOutBack'], [1.6, 10, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.6, 0, 26, 0, 'easeInOutSine'], [0.9, 0, 22, 0], [HIT + 0.05, -26, 0, 0, 'easeOutQuad'], [1.14, -28, 0, 0], [1.36, 22, 0, 0, 'easeOutBack'], [1.6, 18, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.9, -10, 0, 14, 'easeInOutSine'], [HIT + 0.04, 34, 0, 10, 'easeOutQuad'], [1.14, 40, -14, 4], [1.36, -26, 0, 62, 'easeOutBack'], [1.6, -22, 0, 56], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
        right_leg: { rotation: keys([0, 0, 0, 0], [0.92, 8, 0, 6, 'easeInOutSine'], [HIT + 0.04, 26, 0, 6, 'easeOutQuad'], [1.36, 8, 0, 8, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        left_leg: { rotation: keys([0, 0, 0, 0], [0.92, -10, 0, -6, 'easeInOutSine'], [HIT + 0.04, -18, 0, -6, 'easeOutQuad'], [1.36, -10, 0, -8, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        crown: { scale: pop(HIT + 0.16) }, mantle: { scale: pop(HIT) }, belt: { scale: pop(HIT + 0.06) },
        mane_1: { scale: pop(HIT + 0.18, 1.3), rotation: keys([0, 0, 0, 0], [HIT + 0.2, -20, 0, 0], [1.5, 10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        mane_2: { scale: pop(HIT + 0.22, 1.3), rotation: keys([0, 0, 0, 0], [HIT + 0.24, -24, 0, 0], [1.54, 12, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        tail_1: { scale: pop(HIT + 0.1, 1.1), rotation: keys([0, 0, 0, 0], [HIT + 0.1, 30, 0, 0], [1.42, -48, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        tail_2: { rotation: keys([0, 0, 0, 0], [HIT + 0.1, 20, 0, 0], [1.48, -28, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        tail_3: { rotation: keys([0, 0, 0, 0], [HIT + 0.1, 20, 0, 0], [1.54, -30, 0, 0, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_ear: { scale: pop(HIT + 0.24, 1.3) }, right_pauldron: { scale: pop(HIT + 0.05, 1.3), rotation: keys([0, 0, 0, 0], [1.3, 0, 0, 24, 'easeOutCubic'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_gauntlet: { scale: pop(HIT + 0.1, 1.25) }, right_greave: { scale: pop(HIT + 0.12, 1.2) },
            right_wing: { scale: pop(HIT, 1.06), rotation: keys([0, 0, -84, 0], [HIT + 0.02, 0, -84, 0], [1.32, -12, 4, 34, 'easeOutBack'], [1.5, -12, 2, 38], [1.68, -14, 6, -12, 'easeInOutSine'], [L, ...WING, 'easeInOutSine']) },
            right_wing_mid: { rotation: keys([0, 0, 60, 0], [HIT + 0.04, 0, 60, 0], [1.38, 0, 2, 12, 'easeOutBack'], [1.54, 0, 2, 12], [1.74, 0, 4, -14, 'easeInOutSine'], [L, ...MID, 'easeInOutSine']) },
            right_wing_tip: { rotation: keys([0, 0, -110, 0], [HIT + 0.06, 0, -110, 0], [1.44, 0, 4, 14, 'easeOutBack'], [1.58, 0, 4, 14], [1.8, 0, -6, -20, 'easeInOutSine'], [L, ...TIP, 'easeInOutSine']) },
            ...fan([[0, 0], [HIT + 0.08, 0], [1.44, 1, 'easeOutBack'], [1.76, 0.95], [L, SHUT, 'easeInOutSine']]),
        }),
    });
}

const used = m.pack([/^(crown|.*_temple|.*_ear|mane_)/, /^(mantle|belt|.*_fauld)$/, /^tail/, /right_(pauldron|gauntlet|blades|greave)/, /left_(pauldron|gauntlet|blades|greave)/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
