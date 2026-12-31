// El Kukulkán fundido contigo: su cabeza de yelmo, un penacho de plumas que se abre como un sol, un pectoral de oro, su cuerpo dándote dos vueltas a la
// cintura y saliendo por detrás en una cola que no para. En los antebrazos, plumas que se abren al ir por el aire. Los seis huesos del jugador son los de
// nen_npc, sueltos bajo root; lo que se mueve solo cuelga de ellos. Va por fuera de la armadura (1): nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys } = require('./gestos');
const s = require('./serpiente');
const m = new Model('kukulkan_fusion', [128, 144]);

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Yelmo: la cabeza de la serpiente, con el hocico de visera, la diadema y los discos en las orejas ─
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.6, -4], [8, 3, 8], 'scale', { i: 1.18, opt: { shade: -0.16, big: 1.2 } });
m.box('hood', 'cowl_back', [-4, 24.8, 1.6], [8, 5, 3], 'scale', { i: 1.18, opt: { shade: -0.26, big: 1.2 } });
m.box('hood', 'snout', [-2.5, 30.2, -10.4], [5, 3, 6], 'scale', { r: [-6, 0, 0], o: [0, 32, -5], i: 0.2, opt: { shade: -0.1 } });
m.box('hood', 'lip', [-2, 30.4, -11.6], [4, 2, 2], 'scale', { r: [-6, 0, 0], o: [0, 32, -5], i: 0.2, opt: { shade: 0 } });
m.box('hood', 'right_brow', [1.6, 33.2, -7], [3, 1, 4], 'scale', { r: [-10, -14, -12], o: [3, 33.6, -5], i: 0.25, opt: { shade: 0.06 } });
m.box('hood', 'right_eye', [2.7, 31.4, -6.6], [2, 1, 1], 'gem', { r: [0, -20, 0], o: [3.7, 31.8, -6], i: 0.14, opt: { glow: 1 } });
m.box('hood', 'right_fang', [1, 27.4, -10.4], [1, 4, 1], 'beak', { r: [-6, 0, 0], o: [0, 32, -5], i: 0.05, opt: { shade: 0.3, tip: 1, flow: 'down' } });
m.box('hood', 'diadem', [-4, 33.4, -3.4], [8, 1, 2], 'metal', { i: 0.55 });
m.box('hood', 'brow_gem', [-1, 33.6, -5.4], [2, 1, 2], 'gem', { r: [0, 45, 0], o: [0, 34, -4.4], i: 0.25, opt: { glow: 1 } });
m.box('hood', 'right_spool', [5, 26.4, -1.4], [1, 3, 3], 'metal', { i: 0.35 });
m.box('hood', 'right_spool_gem', [6, 27.4, -0.4], [1, 1, 1], 'gem', { i: 0.12, opt: { glow: 1 } });

// El penacho: plumas en medio círculo, detrás de la cabeza. Dos filas, y las largas a rayas
const C = [0, 30.6, 4.4], LEAN = 24;
const ray = (bone, name, a, len, row, tone) => m.plate(bone, name, [-1.5, C[1] + 0.4, C[2] - 0.5 - row * 0.9], [3, len, 1], 'feather', { r: [LEAN - row * 5, 0, -a], o: C, opt: { flow: 'y', tip: 1, shade: tone } });
m.box('hood', 'crown_seat', [-3, 28.6, 3.6], [6, 4, 1], 'metal', { i: 0.3, opt: { shade: -0.06 } });
m.bone('crown_1', 'hood', C);
ray('crown_1', 'crown_long', 0, 15, 0, 0.06);
m.bone('right_crown_1', 'hood', C);
[[20, 15, -0.24], [40, 14, 0.06]].forEach(([a, len, tone], i) => ray('right_crown_1', `right_crown_long_${i + 1}`, a, len, 0, tone));
[[10, 8, -0.12], [30, 8, -0.3]].forEach(([a, len, tone], i) => ray('right_crown_1', `right_crown_short_${i + 1}`, a, len, 1, tone));
m.bone('right_crown_2', 'hood', C);
[[60, 13, -0.24], [80, 12, 0.06], [100, 10, -0.24]].forEach(([a, len, tone], i) => ray('right_crown_2', `right_crown_long_${i + 3}`, a, len, 0, tone));
[[50, 8, -0.12], [70, 7, -0.3], [90, 7, -0.12]].forEach(([a, len, tone], i) => ray('right_crown_2', `right_crown_short_${i + 3}`, a, len, 1, tone));

// ── Pecho: cota de escamas oscura, un cuello de plumas en abanico y el sol de oro ─
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'coat', [-4, 14.4, -2], [8, 8, 4], 'scale', { i: 1.15, opt: { shade: -0.38 } });
m.box('mantle', 'belt', [-4, 11.8, -2], [8, 2, 4], 'scale', { i: 1.16, opt: { shade: -0.38 } });
m.box('mantle', 'yoke', [-4.5, 21.8, -2], [9, 2, 4], 'scales', { i: 1.28, opt: { soft: 0.4, shade: -0.14 } });
m.box('mantle', 'torque', [-3.5, 23, -3], [7, 1, 6], 'metal', { i: 0.8 });
m.plate('mantle', 'bib_mid', [-1.5, 15.8, -4.1], [3, 7, 1], 'feather', { r: [-5, 0, 0], o: [0, 22.8, -3.6], opt: { flow: 'down', tip: 1, shade: 0.04 } });
[[26, 7, -0.24], [52, 6, 0.02], [78, 6, -0.24]].forEach(([a, len, tone], i) => m.plate('mantle', `right_bib_${i + 1}`, [-1.5, 22.8 - len, -4 + i * 0.12], [3, len, 1], 'feather', { r: [-5, 0, a], o: [0, 22.8, -3.5], opt: { flow: 'down', tip: 1, shade: tone } }));
m.box('mantle', 'sun', [-1.5, 19.2, -5.2], [3, 3, 1], 'metal', { i: 0.2 });
m.box('mantle', 'sun_turned', [-1.5, 19.2, -5], [3, 3, 1], 'metal', { r: [0, 0, 45], o: [0, 20.7, -4.5], i: 0.2, opt: { shade: -0.1 } });
m.box('mantle', 'core', [-0.5, 20.2, -5.7], [1, 1, 1], 'gem', { i: 0.3, opt: { glow: 1 } });
// La capa, de plumas largas hasta media pierna
m.bone('cape', 'mantle', [0, 22.6, 3.2]);
m.plate('cape', 'cape_mid', [-1.5, 8.6, 3.1], [3, 14, 1], 'feather', { r: [-7, 0, 0], o: [0, 22.6, 3.6], opt: { flow: 'down', tip: 1, shade: 0.04 } });
m.bone('right_cape', 'mantle', [2.4, 22.6, 3.2]);
[[2.6, 13, 6, -0.24], [4.8, 11, 15, 0.02]].forEach(([x, len, out, tone], i) => m.plate('right_cape', `right_cape_${i + 1}`, [x - 1.5, 22.6 - len, 3.3 + i * 0.15], [3, len, 1], 'feather', { r: [-8, 0, out], o: [x, 22.6, 3.8], opt: { flow: 'down', tip: 1, shade: tone } }));

// ── Su cuerpo, dándote dos vueltas a la cintura, y la cola ───────────────────
m.bone('coil_1', 'body', [0, 16.8, 0]);
m.box('coil_1', 'coil_1', [-5.5, 15.4, -3.5], [11, 3, 7], 'scale', { r: [0, 0, 10], o: [0, 16.8, 0], i: 0.22, opt: { shade: -0.04, big: 1.2 } });
[-4, -0.6, 2.8].forEach((x, i) => m.plate('coil_1', `coil_1_plume_${i + 1}`, [x - 1.5, 17.9, -4.5], [3, 3, 1], 'feather', { r: [24, 0, 10 - 26], o: [x, 18 + x * 0.17, -3.8], opt: { flow: 'y', tip: 1, shade: i % 2 ? -0.24 : 0 } }));
m.bone('coil_2', 'body', [0, 12.8, 0]);
m.box('coil_2', 'coil_2', [-5.5, 11.2, -3.5], [11, 3, 7], 'scale', { r: [0, 0, -9], o: [0, 12.7, 0], i: 0.3, opt: { shade: -0.1, big: 1.2 } });
[-3, 0.4, 3.8].forEach((x, i) => m.plate('coil_2', `coil_2_plume_${i + 1}`, [x - 1.5, 13.7, -4.6], [3, 3, 1], 'feather', { r: [24, 0, 26 - 9], o: [x, 13.9 - x * 0.16, -3.9], opt: { flow: 'y', tip: 1, shade: i % 2 ? 0 : -0.24 } }));
const REST = [[-34, 0], [-40, 14], [-16, 26], [4, 8], [18, -14], [26, -26]], THICK = [5, 5, 4, 4, 3, 2];
const tail = s.build(m, { name: 'tail', parent: 'coil_2', from: [0, 12.6, 2.6], sign: 1, len: 5, rest: REST, draw: (i, bone, [, y, z], L) => {
    const t = THICK[i];
    m.box(bone, bone, [-t / 2, y - t / 2, z - 1.5], [t, t, L + 2], 'scale', { i: i % 2 ? 0 : 0.08, sheet: 'tail', opt: { shade: -0.16 - i * 0.02 } });
    m.plate(bone, `${bone}_plume`, [-Math.max(2, t - 1) / 2, y + t / 2 - 0.3, z], [Math.max(2, t - 1), 1, 6], 'feather', { r: [-15, 0, 0], o: [0, y + t / 2, z], sheet: 'tail', opt: { flow: 'z', tip: 1, shade: i % 2 ? -0.24 : 0 } });
} });
m.bone('tail_fan', tail.last, tail.end);
m.plate('tail_fan', 'tail_fan_mid', [-1.5, 12.1, tail.end[2] - 0.5], [3, 1, 8], 'feather', { sheet: 'tail', opt: { flow: 'z', tip: 1, shade: 0.02 } });
m.plate('tail_fan', 'right_tail_fan', [-1.5, 12.3, tail.end[2] - 0.2], [3, 1, 7], 'feather', { r: [0, 30, 0], o: tail.end, sheet: 'tail', opt: { flow: 'z', tip: 1, shade: -0.24 } });

// ── Brazos: hombrera de plumas, brazaletes de oro y un abanico en el antebrazo ─
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
[[8.9, 17, 6, 5, 14, -0.24], [8.7, 18.8, 5, 5, 40, 0], [7.4, 20.4, 5, 4, 68, -0.2]].forEach(([x, y, h, w, out, tone], i) => m.plate('right_pauldron', `right_pauldron_${i + 1}`, [x, y, -w / 2], [1, h, w], 'feather', { r: [0, 0, out], o: [x, y + h, 0], opt: { flow: 'down', tip: 1, shade: tone } }));
m.box('right_pauldron', 'right_sleeve', [4, 19.8, -2], [4, 4, 4], 'scale', { i: 1.15, opt: { shade: -0.38 } });
m.box('right_pauldron', 'right_armlet', [4, 18.6, -2], [4, 1, 4], 'metal', { i: 1.25 });
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 10.8, -2], [4, 5, 4], 'scale', { i: 1.15, opt: { shade: -0.3 } });
m.box('right_gauntlet', 'right_bangle_1', [4, 15.2, -2], [4, 1, 4], 'metal', { i: 1.35 });
m.box('right_gauntlet', 'right_bangle_2', [4, 11.2, -2], [4, 1, 4], 'metal', { i: 1.35, opt: { shade: -0.06 } });
m.bone('right_vane', 'right_gauntlet', [8.8, 11.6, 0]);
[[8, 8, 0], [30, 9, -0.24], [54, 8, 0]].forEach(([back, len, tone], i) => m.plate('right_vane', `right_vane_${i + 1}`, [8.6 + i * 0.15, 11.4, -1.5], [1, len, 3], 'feather', { r: [back, 0, -14 - i * 4], o: [9, 11.6, 0], opt: { flow: 'y', tip: 1, shade: tone } }));

// ── Piernas: escama, tobilleras de oro y plumas en el talón ──────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_shin', [1.1, 3.4, -2], [3, 6, 4], 'scale', { i: 1.17, opt: { shade: -0.3, inner: 1 } });
m.box('right_greave', 'right_anklet', [1.1, 3, -2], [3, 1, 4], 'metal', { i: 1.32, opt: { inner: 1 } });
m.box('right_greave', 'right_foot', [1.15, 1.2, -3], [3, 1, 5], 'scale', { i: 1.18, opt: { shade: -0.18, inner: 1 } });
[[14, 6, 0], [44, 5, -0.24]].forEach(([out, len, tone], i) => m.plate('right_greave', `right_heel_${i + 1}`, [5.2, 3.4, 0.2 + i * 0.4], [1, len, 3], 'feather', { r: [26 + i * 14, 0, -out], o: [5.4, 3.8, 1.2], opt: { flow: 'y', tip: 1, shade: tone } }));
m.plate('right_greave', 'right_knee', [1.3, 6.4, -4.1], [3, 4, 1], 'feather', { r: [-10, 0, 0], o: [2.8, 10, -3.5], opt: { flow: 'down', tip: 1, shade: 0 } });

m.mirror();
m.locator('head', 'parte_eye', [0, 30, -5.6]);
m.locator('body', 'parte_core', [0, 21, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const TAIL = s.names('tail', 6), TAU = Math.PI * 2, sin = v => Math.sin(TAU * v);
const tail_ = (L, amp, turns, rest = REST) => s.flow(TAIL, 1, REST, L, t => rest.map(([e, a], i) => [e + amp * 0.5 * sin(turns * t / L - i * 0.14 + 0.25), a + amp * (0.5 + i * 0.12) * sin(turns * t / L - i * 0.14)]), { turns, each: 10 });
// El penacho, de -1 (echado atrás) a 0 (en reposo) y 1 (abierto como un sol).
const crown = (...list) => ({
    crown_1: { rotation: keys(...list.map(([t, k, e]) => [t, -26 * k, 0, 0, e])) },
    ...both({
        right_crown_1: { rotation: keys(...list.map(([t, k, e]) => [t, -22 * k, 13 * k, 0, e])) },
        right_crown_2: { rotation: keys(...list.map(([t, k, e]) => [t, -4 * k, 26 * k, 0, e])) },
    }),
});
const plumage = (L, amp, turns, { cape = 0, vane = 0 } = {}) => ({
    cape: { rotation: wave(L, [amp, 0, 0], { turns, base: [-cape, 0, 0] }) },
    ...both({
        right_cape: { rotation: wave(L, [amp, 0, amp * 0.6], { turns, phase: 0.1, base: [-cape, 0, cape * 0.2] }) },
        right_pauldron: { rotation: wave(L, [0, 0, amp * 0.6], { turns, phase: 0.2 }) },
        right_vane: { rotation: wave(L, [amp, 0, amp * 0.6], { turns, phase: 0.3, base: [vane * 0.5, 0, -vane] }) },
    }),
});
const breathe = L => ({ coil_1: { scale: wave(L, [0.012, 0, 0.012], { turns: 2, base: [1, 1, 1] }) }, coil_2: { scale: wave(L, [0.012, 0, 0.012], { turns: 2, phase: 0.2, base: [1, 1, 1] }) } });

add('idle', 4, true, { ...tail_(4, 12, 1), ...plumage(4, 2, 2), ...breathe(4), ...crown([0, 0], [1.6, 0.08, 'easeInOutSine'], [2.4, 0], [2.56, 0.5, 'easeOutBack'], [3.1, 0, 'easeInOutSine'], [4, 0]) });
add('walk', 0.8, true, { ...tail_(0.8, 16, 1, REST.map(([e, a]) => [e * 0.7, a])), ...plumage(0.8, 4, 2, { cape: 10 }), ...breathe(0.8), ...crown([0, -0.08], [0.4, 0.04, 'easeInOutSine'], [0.8, -0.08, 'easeInOutSine']) });
// En el aire corre en línea recta: la cola se tiende y se abren las plumas de los brazos.
add('air', 0.8, true, { ...tail_(0.8, 20, 1, REST.map((_, i) => [i ? 2 : -14, 0])), ...plumage(0.8, 5, 1, { cape: 46, vane: 34 }), ...crown([0, -0.5], [0.4, -0.38, 'easeInOutSine'], [0.8, -0.5, 'easeInOutSine']) });
add('rush', 0.3, true, { ...tail_(0.3, 18, 1, REST.map((_, i) => [i ? 6 : -10, 0])), ...plumage(0.3, 5, 1, { cape: 30, vane: 26 }), ...crown([0, 0.9], [0.15, 0.7, 'easeInOutSine'], [0.3, 0.9, 'easeInOutSine']) });

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 el Kukulkán (animación fuse de kukulkan) aprieta: te quedas con los brazos pegados al cuerpo, retorciéndote, y al abrirlos se abre el penacho.
{
    const L = 2, HIT = 1.0, UP = 1.46, pop = (at, over = 1.12) => keys([0, 0, 0, 0], [at, 0, 0, 0], [at + 0.12, over, over, over, 'easeOutCubic'], [at + 0.28, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    const squeeze = at => keys([0, 0, 0, 0], [at, 0, 0, 0], [at + 0.02, 1.5, 1, 1.5], [at + 0.16, 0.99, 1, 0.99, 'easeInQuad'], [at + 0.3, 1.02, 1, 1.02], [UP, 1.08, 1, 1.08, 'easeOutBack'], [L, 1, 1, 1, 'easeInOutSine']);
    const OPEN = REST.map((_, i) => [6 + i * 6, 0]);
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.08, 0, -1.4, 0, 'easeOutQuad'], [1.34, 0, -2, 0, 'easeInOutSine'], [UP, 0, 1.6, 0, 'easeOutBack'], [1.72, 0, 0.6, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        body: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.08, -6, 16, 5, 'easeOutQuad'], [1.18, -12, -18, -5, 'easeInOutSine'], [1.3, -20, 8, 0, 'easeInOutSine'], [1.36, -22, 0, 0], [UP, 12, 0, 0, 'easeOutBack'], [1.74, 9, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.08, 14, -10, 8, 'easeOutQuad'], [1.18, 10, 14, -8, 'easeInOutSine'], [1.34, -26, 0, 0, 'easeInOutSine'], [UP, 22, 0, 0, 'easeOutBack'], [1.74, 16, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 10], [HIT + 0.04, 4, 0, -3, 'easeInQuad'], [1.34, 14, 0, -4], [UP, -16, 0, 96, 'easeOutBack'], [1.74, -12, 0, 88], [L, 0, 0, 0, 'easeInOutSine']) },
            right_leg: { rotation: keys([0, 0, 0, 0], [0.9, 0, 0, 0], [HIT + 0.08, 0, 0, -1, 'easeOutQuad'], [1.34, 4, 0, -1], [UP, 0, 0, 9, 'easeOutBack'], [1.74, 0, 0, 8], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
        coil_2: { scale: squeeze(HIT - 0.04) }, coil_1: { scale: squeeze(HIT + 0.04) }, hood: { scale: pop(HIT + 0.08, 1.1) }, mantle: { scale: pop(HIT + 0.2) },
        tail_1: { scale: pop(HIT + 0.06, 1.1) },
        ...Object.fromEntries(Object.entries(s.poses(TAIL, 1, REST, [[0, REST], [1.34, REST.map(([e], i) => [e * 0.5, 20 + i * 44])], [UP + 0.06, OPEN, 'easeOutBack'], [1.76, OPEN], [L, REST, 'easeInOutSine']])).map(([b, v]) => [b, b === 'tail_1' ? { ...v, scale: pop(HIT + 0.06, 1.1) } : v])),
        ...crown([0, -1], [1.34, -1], [UP + 0.04, 1.15, 'easeOutBack'], [1.76, 1], [L, 0, 'easeInOutSine']),
        cape: { rotation: keys([0, 0, 0, 0], [1.34, 0, 0, 0], [UP + 0.06, -44, 0, 0, 'easeOutBack'], [1.76, -30, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_cape: { rotation: keys([0, 0, 0, 0], [1.34, 0, 0, 0], [UP + 0.08, -46, 0, 16, 'easeOutBack'], [1.76, -32, 0, 12], [L, 0, 0, 0, 'easeInOutSine']) },
            right_vane: { rotation: keys([0, -10, 0, 12], [1.34, -10, 0, 12], [UP + 0.06, 16, 0, -40, 'easeOutBack'], [1.76, 14, 0, -34], [L, 0, 0, 0, 'easeInOutSine']) },
            right_gauntlet: { scale: pop(HIT + 0.14, 1.12) }, right_pauldron: { scale: pop(HIT + 0.22, 1.08) }, right_greave: { scale: pop(HIT + 0.16, 1.12) },
        }),
    });
}

const used = m.pack([/^(hood|crown_1|right_crown_.|left_crown_.)$/, /^(mantle|coil_.|.*cape)$/, /^tail/, /right_(pauldron|gauntlet|vane|greave)/, /left_(pauldron|gauntlet|vane|greave)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
