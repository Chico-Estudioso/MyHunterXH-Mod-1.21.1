// El Fénix fundido contigo: tus brazos son sus alas. Del antebrazo te salen cuatro plumas largas que arden hacia arriba y se abren al planear; en la cabeza, una
// capucha de plumón con el pico sobre la frente y tres llamas por cresta; y de la cintura, tres cintas de fuego que flotan. A la espalda no lleva nada.
// Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que se mueve solo cuelga de ellos. Nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys } = require('./gestos');
const s = require('./serpiente');
const m = new Model('fenix_fusion', [144, 144]);
const DOWN = (shade, o = {}) => ({ soft: 0.7, dark: 1, shade: shade - 0.2, ...o }), FIRE = (a, b, shade = -0.1, o = {}) => ({ flow: 'z', tip: 1, heat: [a, b], shade, ...o });

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Capucha: el pico encima de la frente, los ojos casi cerrados en las sienes y la cresta de fuego ─
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.4, -4], [8, 3, 8], 'scales', { i: 1.2, opt: DOWN(-0.12) });
m.box('hood', 'cowl_back', [-4, 24.6, 1.4], [8, 5, 3], 'scales', { i: 1.18, opt: DOWN(-0.26) });
m.box('hood', 'brow', [-3, 31.4, -6.6], [6, 2, 4], 'scales', { r: [-14, 0, 0], o: [0, 32, -4], i: 0.3, opt: DOWN(-0.02) });
m.box('hood', 'cere', [-1.5, 30.8, -7.8], [3, 3, 2], 'beak', { r: [-6, 0, 0], o: [0, 32, -6], i: 0.1, opt: { shade: -0.04 } });
m.box('hood', 'beak', [-1, 30.6, -10.4], [2, 2, 4], 'beak', { r: [-16, 0, 0], o: [0, 32, -7], i: 0.1, opt: { shade: -0.12 } });
m.box('hood', 'beak_tip', [-0.5, 27.6, -10.4], [1, 3, 1], 'beak', { r: [-24, 0, 0], o: [0, 30.4, -9.8], i: 0.15, opt: { shade: -0.24, tip: 1 } });
m.box('hood', 'right_eye', [4.4, 30.2, -4.6], [1, 2, 4], 'gem', { r: [0, 8, 0], o: [4.8, 31, -2.6], i: 0.1, opt: { glow: 1 } });
m.bone('right_lid', 'hood', [5.2, 32.6, -2.6]);
m.box('right_lid', 'right_lid', [4.4, 30.6, -4.8], [1, 2, 4], 'face', { r: [0, 8, 0], o: [4.8, 31, -2.6], i: 0.3, opt: { shade: -0.26 } });
m.plate('hood', 'right_lash', [4.6, 31, -2.4], [1, 2, 9], 'flame', { r: [-22, 18, 0], o: [5.2, 32, -2], i: 0.03, opt: FIRE(0.1, 1.2) });
[[26.4, 7, 30], [24.4, 6, 44]].forEach(([y, len, drop], i) => m.plate('hood', `right_cheek_${i + 1}`, [4.4, y, -3.4 + i * 1.2], [1, 3, len], 'flame', { r: [drop - 40, 14, 0], o: [5, y + 1.5, -3 + i * 1.2], i: 0.05 + i * 0.03, opt: FIRE(-0.2, 1.1, -0.2) }));
const CREST = [[62, 0], [44, 0], [58, 0]], SIDE = [[44, 26], [26, 18], [46, 8]];
const plume = (name, from, rest, len, wide) => s.build(m, { name, parent: 'hood', from, sign: 1, len: i => len[i], rest, draw: (i, bone, [x, y, z], L) => {
    const last = i === rest.length - 1, w = wide[i];
    m.plate(bone, bone, [x - w / 2, y - 0.5, z - 0.8], [w, 1, last ? L + 4 : L + 2], 'flame', { i: i % 2 * 0.05, sheet: 'crest', opt: { flow: 'z', tip: last ? 1 : 0, run: i ? 1 : 0, heat: [[-0.1, 0.45], [0.3, 0.85], [0.7, 1.4]][i], shade: -0.08 } });
    if (i === 1) m.plate(bone, bone + '_rib', [x - 0.5, y - 1.4, z - 0.4], [1, 3, L + 3], 'flame', { sheet: 'crest', opt: FIRE(0.2, 1.2) }); // un nervio de canto: de lado también tiene cuerpo
} });
plume('crest', [0, 33.4, -2.6], CREST, [5, 5, 5], [2, 4, 4]);
plume('right_crest', [2.6, 33, -1.6], SIDE, [4, 4, 4], [2, 3, 3]);

// ── Tronco: plumón oscuro, la pechera en uve y el ascua dentro ───────────────
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'coat', [-4, 12.8, -2], [8, 11, 4], 'scales', { i: 1.15, opt: DOWN(-0.5) });
[[14.6, 0, 5, 6], [16.6, 2, 4, 6], [18.6, 0, 5, 7], [20.2, 2.8, 4, 7]].forEach(([y, x, w, len], i) => {
    const put = (name, cx) => m.plate('mantle', name, [cx - w / 2, y - len + 3, -4.1], [w, len, 1], 'flame', { r: [-9, 0, cx * 7], o: [cx, y + 3, -3.6], i: 0.02 + i * 0.03, opt: { flow: 'down', tip: 1, heat: [0.05, 1.45], shade: -0.06 } });
    if (x) put(`right_bib_${i + 1}`, x); else put(`bib_${i + 1}`, 0);
});
m.box('mantle', 'core', [-1, 21.4, -4.9], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [0, 22.4, -4.4], i: 0.15, opt: { glow: 1 } });
m.box('mantle', 'right_collar', [1.4, 22.8, -3.2], [4, 2, 6], 'scales', { r: [0, 0, -18], o: [2, 24, 0], i: 0.3, opt: DOWN(-0.14) });
[[-1.6, 0, 9], [1.2, 1.8, 8]].forEach(([, x, len], i) => { // por la espalda, plumas en fila
    const put = (name, cx) => m.plate('mantle', name, [cx - 2, 22.6 - len - i * 3, 3], [4, len, 1], 'flame', { r: [7 + i * 4, 0, cx * 4], o: [cx, 22.6 - i * 3, 3.4], i: 0.03 * i, opt: { flow: 'down', tip: 1, heat: [-0.4, 0.9], shade: -0.3 + i * 0.05 } });
    if (x) { put(`right_nape_${i + 1}`, x); } else put(`nape_${i + 1}`, 0);
});
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 11.4, -2], [8, 2, 4], 'scale', { i: 1.34, opt: { shade: -0.3 } });
m.box('belt', 'buckle', [-1, 11.4, -4.2], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [0, 12.4, -3.8], i: 0.1, opt: { glow: 1 } });
m.bone('right_fauld', 'belt', [4.6, 12.6, 0]);
[[-2.6, 6, -14], [0.4, 7, 6]].forEach(([z, len, a], i) => m.plate('right_fauld', `right_fauld_${i + 1}`, [4.8, 12.8 - len, z], [1, len, 3], 'flame', { r: [a, 0, 16 + i * 4], o: [5.4, 12.8, z + 1.5], i: 0.03 * i, opt: { flow: 'down', tip: 1, heat: [-0.25, 1.05], shade: -0.2 } }));

// ── Las cintas de la cola: flotan, más largas que tú ─────────────────────────
const MIDDLE = [[-24, 0], [-42, 0], [-34, 0], [-16, 0], [2, 0], [18, 0], [30, 0]], WINGED = [[-16, 26], [-32, 38], [-24, 36], [-8, 24], [10, 12], [24, 4], [34, 0]];
const TRAINS = { train: [MIDDLE, 0], right_train: [WINGED, 0.14], left_train: [WINGED.map(([e, a]) => [e, -a]), 0.34] };
const ribbon = (name, from, rest) => s.build(m, { name, parent: 'belt', from, sign: 1, len: 4, rest, draw: (i, bone, [x, y, z], L) => {
    const n = rest.length, sheet = 'train';
    if (i === n - 1) {
        m.plate(bone, bone, [x - 2.5, y - 0.5, z - 1], [5, 1, 9], 'flame', { sheet, opt: { flow: 'z', tip: 1, run: 1, heat: [0.6, 1.35] } });
        m.box(bone, bone + '_eye', [x - 0.5, y - 0.5, z + 1.6], [1, 1, 3], 'gem', { i: 0.25, sheet, opt: { glow: 1 } });
        return;
    }
    const heat = [i / n * 0.95 - 0.12, (i + 1) / n * 0.95 - 0.12];
    m.plate(bone, bone, [x - 1.5, y - 0.5, z - 0.6], [3, 1, L + 1], 'flame', { i: i % 2 * 0.04, sheet, opt: { flow: 'z', run: 1, heat, shade: -0.24 } });
    if (i % 2) for (const [k, e] of name.includes('right') ? [['barb_a', 1], ['barb_b', -1]] : [['right_barb', 1]]) m.plate(bone, `${bone}_${k}`, [x + e * 1.5 - 1, y - 0.35, z + 0.6], [2, 1, 5], 'flame', { r: [-6, e * 28, 0], o: [x + e * 1.5, y, z + 0.6], sheet, opt: FIRE(heat[0], heat[1] + 0.5, -0.18) });
} });
ribbon('train', [0, 13, 3.4], MIDDLE);
ribbon('right_train', [2.4, 13.2, 3], WINGED);

// ── Los brazos, que son las alas ─────────────────────────────────────────────
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
m.box('right_pauldron', 'right_sleeve', [4, 16, -2], [4, 8, 4], 'scales', { i: 1.15, opt: DOWN(-0.44) });
m.box('right_pauldron', 'right_cap', [3.8, 22.4, -2.6], [5, 3, 5], 'scales', { r: [0, 0, -14], o: [6, 23, 0], i: 0.5, opt: DOWN(-0.18) });
[[128, 7, -8, -1.6], [92, 8, -16, 0], [54, 9, -26, 1.6]].forEach(([yaw, len, lift, z], i) => m.plate('right_pauldron', `right_epaulette_${i + 1}`, [5.4, 24.4, z], [4, 1, len], 'flame', { r: [lift, yaw, 0], o: [7.4, 24.9, z], i: 0.02 + i * 0.03, opt: FIRE(-0.1, 1.15, -0.12) }));
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 11.4, -2], [4, 6, 4], 'scales', { i: 1.17, opt: DOWN(-0.3) });
m.box('right_gauntlet', 'right_cuff', [4, 16.4, -2], [4, 1, 4], 'scale', { r: [0, 0, 5], o: [6, 17, 0], i: 1.42, opt: { shade: -0.16 } });
for (let i = 0; i < 3; i++) m.box('right_gauntlet', `right_claw_${i + 1}`, [4.1 + i * 1.4, 8.4, -3.4], [1, 3, 1], 'beak', { r: [16, 0, (i - 1) * -7], o: [4.6 + i * 1.4, 11, -3], i: 0.1, opt: { shade: -0.2, tip: 1, flow: 'down' } });
// Cerradas, suben pegadas al brazo, como un fuego; abiertas, un ala. x: hacia dónde apunta cada una, con el brazo caído
const SHUT = [-66, -58, -50, -42], OPEN = [34, 10, -14, -38], OUT = [40, 46, 52, 60], SPLAY = [22, 28, 34, 42];
[[12, 12, 8], [13.8, 13, 8], [15.6, 12, 8], [17.4, 10, 7]].forEach(([y, len, tip], i) => {
    const b = `right_quill_${i + 1}`, e = `right_ember_${i + 1}`, x = 6.6 - i * 0.4;
    m.bone(b, 'right_gauntlet', [x, y, 2.6], [SHUT[i], OUT[i], 0]);
    m.plate(b, b, [x - 2, y - 0.5, 2.2], [4, 1, len], 'flame', { r: [0, 0, 34 - i * 6], o: [x, y, 2.6], sheet: 'quill', opt: { flow: 'z', heat: [-0.2, 0.7], shade: -0.24 + (i % 2) * 0.1 } });
    m.bone(e, b, [x, y, 1.6 + len], [10, 0, 0]);
    m.plate(e, e, [x - 2.5, y - 0.5, 1 + len], [5, 1, tip], 'flame', { r: [0, 0, 34 - i * 6], o: [x, y, 1.6 + len], sheet: 'quill', opt: { flow: 'z', tip: 1, run: 1, heat: [0.5, 1.35], shade: -0.1 } });
});
[[13.4, 7], [16.4, 7]].forEach(([y, len], i) => m.plate('right_gauntlet', `right_cover_${i + 1}`, [7.9, y, -2.6], [1, 4, len], 'feather', { r: [-34, 12, 0], o: [8.2, y + 2, -2.4], i: 0.04 * i, sheet: 'quill', opt: { flow: 'z', shade: -0.4 + i * 0.06 } }));

// ── Piernas de pájaro: calzón de plumas hasta la rodilla y escamas debajo ────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_thigh', [1.1, 6.4, -2], [3, 5, 4], 'scales', { i: 1.12, opt: DOWN(-0.46, { inner: 1 }) });
[[[1.1, 3.4, -3.9], [3, 5, 1], [-10, 0, 0], [2.6, 8.2, -3.4]], [[1.1, 2.6, 2.9], [3, 6, 1], [12, 0, 0], [2.6, 8.4, 3.4]], [[4.4, 3, -1.5], [1, 5, 3], [0, 0, 12], [4.9, 8, 0]]].forEach(([at, size, r, o], i) => m.plate('right_greave', `right_breech_${i + 1}`, at, size, 'flame', { r, o, i: 0.12, opt: { flow: 'down', tip: 1, heat: [-0.2, 1.05], shade: -0.2 } }));
m.box('right_greave', 'right_shin', [1.1, 1.6, -2], [3, 6, 4], 'scale', { i: 1.15, opt: { shade: -0.34, inner: 1 } });
m.box('right_greave', 'right_foot', [1.15, 1.2, -2.6], [3, 1, 5], 'scale', { i: 1.18, opt: { shade: -0.14, inner: 1 } });
for (let i = 0; i < 3; i++) {
    m.box('right_greave', `right_toe_${i + 1}`, [0.2 + i * 1.8, 0.2, -6.8], [2, 2, 4], 'scale', { r: [0, 10 - i * 10, 0], o: [2.8, 1, -3], i: -0.1, opt: { shade: -0.06 } });
    m.box('right_greave', `right_talon_${i + 1}`, [0.7 + i * 1.8, 0.7, -8.8], [1, 1, 3], 'beak', { r: [-10, 10 - i * 10, 0], o: [1.2 + i * 1.8, 1.2, -6.6], i: 0.1, opt: { shade: -0.26, tip: 1 } });
}
m.box('right_greave', 'right_spur', [2.1, 1, 2.8], [1, 1, 3], 'beak', { r: [-14, 0, 0], o: [2.6, 1.5, 2.8], i: 0.1, opt: { shade: -0.24, tip: 1 } });
m.mirror();
// La misma ala que le está volviendo a salir a la bestia: aquí, una pluma quemada en tu brazo izquierdo
for (const c of m.cubes) {
    if (c.name === 'left_quill_3') c.opt = { ...c.opt, shade: -0.52, heat: [-0.6, 0.2] };
    if (c.name === 'left_ember_3') { c.opt = { ...c.opt, shade: -0.4, heat: [-0.2, 0.75] }; c.size = [c.size[0], 1, 4]; }
}
m.locator('head', 'parte_eye', [5.2, 31, -4]);
m.locator('body', 'parte_core', [0, 22.4, -5]);
m.locator('right_ember_2', 'parte_feather', m.bones.find(b => b.name === 'right_ember_2').pivot);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), R = v => Math.round(v * 1000) / 1000;
const bump = (t, a, b, c, d) => { const q = v => { v = Math.max(0, Math.min(1, v)); return v * v * (3 - 2 * v); }; return q((t - a) / (b - a)) * (1 - q((t - c) / (d - c))); };
// Las plumas del brazo: k = 0 cerradas, 1 abiertas. list: [t, k, curva]; cada una llega un poco después que la anterior
const quills = (side, list, lag = 0.02) => Object.fromEntries(SHUT.map((a, i) => [`${side}_quill_${i + 1}`, { rotation: list.map(([t, k, e]) => [t === 0 || t === list[list.length - 1][0] ? t : R(Math.min(list[list.length - 1][0] - 0.001, t + i * lag)), [(OPEN[i] - a) * k, (SPLAY[i] - OUT[i]) * k * (side === 'right' ? 1 : -1), 0], e]) }]));
const wings = (list, lag) => ({ ...quills('right', list, lag), ...quills('left', list, lag) });
const breathe = (L, turns, k0, k1) => wings(Array.from({ length: turns * 8 + 1 }, (_, i) => [R(L * i / (turns * 8)), (k0 + k1) / 2 + (k1 - k0) / 2 * sin(i / 8), 'smooth']), 0);
const plumes = (L, turns, amp, k = 0, fall = 0) => Object.assign({}, ...[['crest', CREST, 0, 0], ['right_crest', SIDE, 0.2, 1], ['left_crest', SIDE.map(([e, a]) => [e, -a]), 0.45, -1]].map(([n, rest, p, d]) => s.flow(s.names(n, 3), 1, rest, L, t => rest.map(([e, a], i) => {
    const up = typeof k === 'function' ? k(t) : k; return [e + (86 - e) * up * 0.6 - fall * (0.6 + i * 0.3) + amp * (0.5 + i * 0.5) * sin(turns * t / L - i * 0.18 - p), a + amp * 0.7 * (i + 1) / 2 * sin(turns * t / L - i * 0.18 - p + 0.3) + d * 6 * up];
}), { turns, each: 8 })));
const trains = (L, turns, rise, side, each, bend = h => h) => Object.assign({}, ...Object.entries(TRAINS).map(([name, [rest, p]]) => s.flow(s.names(name, 7), 1, rest, L, t => rest.map((h, i) => {
    const [e, a] = bend(h, i, t, name.startsWith('left') ? -1 : name === 'train' ? 0 : 1), k = 0.3 + 0.7 * i / 7;
    return [e + rise * k * sin(turns * t / L - i * 0.11 - p), a + side * k * sin(turns * t / L - i * 0.11 - p + 0.25)];
}), { turns, each })));
const burn = (L, turns, amp = 1) => Object.assign({}, ...[1, 2, 3, 4].flatMap(i => [['right', 0], ['left', 0.37]].map(([d, p]) => ({ [`${d}_ember_${i}`]: { rotation: wave(L, [12 * amp, 0, 8 * amp], { turns, phase: i * 0.16 + p }) } }))));
const lids = (...l) => both({ right_lid: { scale: keys(...l.map(([t, k, e]) => [t, 1, 0.15 + 1.2 * k, 1, e])) } });
const faulds = (L, amp, turns, out = 0) => Object.fromEntries([['right', 0, 1], ['left', 0.4, -1]].map(([d, phase, f]) => [d + '_fauld', { rotation: wave(L, [amp, 0, amp * 0.5], { turns, phase, base: [0, 0, out * f] }) }]));

{ // respira: las plumas suben y bajan. A mitad las abre despacio, como quien se estira, y la cresta arde más alta
    const L = 4, up = t => bump(t, 1.7, 2.3, 2.7, 3.4);
    add('idle', L, true, { ...wings([[0, 0], [0.5, 0.05, 'easeInOutSine'], [1.0, 0, 'easeInOutSine'], [1.5, 0.05, 'easeInOutSine'], [1.75, 0, 'easeInOutSine'], [2.3, 0.62, 'easeInOutSine'], [2.7, 0.56, 'easeInOutSine'], [3.3, 0, 'easeInOutSine'], [L, 0]], 0.05), ...plumes(L, 5, 7, up), ...trains(L, 2, 9, 10, 14, (h, i, t) => [h[0] + 12 * up(t) * (1 - i / 7), h[1]]), ...burn(L, 5), ...faulds(L, 4, 2),
        ...lids([0, 0.78], [1.7, 0.78], [2.2, 0.2, 'easeInOutSine'], [2.7, 0.2], [3.2, 0.78, 'easeInOutSine'], [L, 0.78]) });
}
add('walk', 0.8, true, { ...breathe(0.8, 1, 0, 0.12), ...plumes(0.8, 1, 8, 0, 10), ...trains(0.8, 1, 9, 12, 12, h => [h[0] * 0.8 + 4, h[1]]), ...burn(0.8, 2), ...faulds(0.8, 9, 1), ...lids([0, 0.6], [0.8, 0.6]) });
add('air', 0.8, true, { ...breathe(0.8, 1, 0.94, 1.06), ...plumes(0.8, 1, 8, 0.5), ...trains(0.8, 1, 9, 10, 12, (h, i) => [h[0] * 0.5 + 34 - i * 4, h[1] * 1.1]), ...burn(0.8, 2, 1.2), ...faulds(0.8, 8, 1, 24), ...lids([0, 0.3], [0.8, 0.3]) });
{ // un ala y la otra: cada una se abre al pasar
    const L = 0.3;
    add('rush', L, true, { ...quills('right', [[0, 0.1], [0.06, 1.1, 'easeOutQuad'], [0.13, 0.9], [0.24, 0.1, 'easeInOutSine'], [L, 0.1]], 0.008), ...quills('left', [[0, 0.7], [0.08, 0.1, 'easeInOutSine'], [0.15, 0.1], [0.21, 1.1, 'easeOutQuad'], [0.27, 0.9], [L, 0.7, 'easeInOutSine']], 0.004),
        ...plumes(L, 1, 10, 0, 26), ...trains(L, 1, 12, 14, 10, h => [h[0] * 0.5 + 12, h[1] * 1.2]), ...burn(L, 1, 1.4), ...faulds(L, 12, 1, 10), ...lids([0, 0], [L, 0]) });
}

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 te ha entrado un ascua por la espalda (animación fuse de fenix): te encoges sobre ella, y se te va encendiendo el cuerpo de los pies a la
// cabeza, sin prisa. Abres los brazos, subes un poco y bajas flotando.
{
    const L = 2, HIT = 1.0, UP = 1.56, pop = (t, over = 1.12) => keys([0, 0, 0, 0], [t, 0, 0, 0], [t + 0.16, over, over, over, 'easeOutCubic'], [t + 0.34, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    const bones = {
        root: { position: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [HIT + 0.06, 0, -1.4, -1.4, 'easeOutQuad'], [1.24, 0, -1.6, 0, 'easeInOutSine'], [UP, 0, 3.6, 0, 'easeInOutSine'], [1.7, 0, 3.8, 0, 'easeOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        body: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [HIT + 0.06, 8, 0, 0, 'easeOutQuad'], [1.22, -22, 0, 0, 'easeInOutSine'], [UP, 10, 0, 0, 'easeInOutSine'], [1.74, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.6, 0, 0, 0], [0.9, -14, 0, 0, 'easeInOutSine'], [HIT + 0.06, 16, 0, 0, 'easeOutQuad'], [1.24, -34, 0, 0, 'easeInOutSine'], [UP, 24, 0, 0, 'easeInOutSine'], [1.74, 20, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [HIT + 0.06, -14, 0, 16, 'easeOutQuad'], [1.24, 48, 0, -26, 'easeInOutSine'], [UP, -8, 0, 84, 'easeInOutSine'], [1.74, -6, 0, 78, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_greave: { scale: pop(HIT + 0.06, 1.1) }, right_fauld: { scale: pop(HIT + 0.18), rotation: keys([0, 0, 0, 0], [1.3, 0, 0, 0], [UP, 0, 0, 40, 'easeInOutSine'], [1.76, 0, 0, 34], [L, 0, 0, 0, 'easeInOutSine']) },
            right_pauldron: { scale: pop(HIT + 0.34, 1.1) }, right_gauntlet: { scale: pop(HIT + 0.4, 1.1) },
        }),
        right_leg: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [1.24, 16, 0, 2, 'easeInOutSine'], [UP, -10, 0, 3, 'easeInOutSine'], [1.74, -8, 0, 3], [L, 0, 0, 0, 'easeInOutSine']) },
        left_leg: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [1.24, 6, 0, -2, 'easeInOutSine'], [UP, 12, 0, -3, 'easeInOutSine'], [1.74, 10, 0, -3], [L, 0, 0, 0, 'easeInOutSine']) },
        belt: { scale: pop(HIT + 0.14) }, mantle: { scale: pop(HIT + 0.26, 1.08) }, hood: { scale: pop(HIT + 0.42, 1.1) },
        ...wings([[0, 0], [1.4, 0], [UP + 0.04, 1.1, 'easeOutQuad'], [1.74, 1, 'easeInOutSine'], [L, 0, 'easeInOutSine']], 0.02), ...plumes(L, 4, 8, t => 0.9 * bump(t, 1.4, 1.6, 1.74, 1.99)),
        ...trains(L, 2, 10, 12, 14, (h, i, t, d) => { const f = bump(t, 1.2, 1.56, 1.72, 1.99); return [h[0] + 22 * f * (1 - i / 9), h[1] + 16 * d * f]; }), ...burn(L, 6, 1.3),
        ...lids([0, 1], [1.46, 1], [1.6, 0, 'easeOutQuad'], [1.76, 0.05], [L, 0.78, 'easeInOutSine']),
    };
    for (const [name, t] of [['train', 1.16], ['right_train', 1.2], ['left_train', 1.24]]) bones[name + '_1'] = { ...bones[name + '_1'], scale: pop(t, 1.1) };
    for (const [name, t] of [['crest', 1.5], ['right_crest', 1.54], ['left_crest', 1.54]]) bones[name + '_1'] = { ...bones[name + '_1'], scale: pop(t, 1.2) };
    add('fuse', L, 'hold', bones);
}

const used = m.pack([/^(hood|.*_lid)$/, /crest/, /^(mantle|belt|.*_fauld)$/, /train/, /quill|ember/, /right_(pauldron|gauntlet|greave)/, /left_(pauldron|gauntlet|greave)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
