// El Bloop fundido contigo: miras el mundo desde dentro de su boca. El morro te hace de capucha, con los dientes colgando por delante, y la mandíbula, de
// cuello alto; por la espalda te baja su piel como una capa, acabada en cola de ballena, que en el aire se abre como una raya. En los puños, dos tambores
// que suenan al pegar, y en la cadera la campana sin badajo.
// Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que se mueve solo cuelga de ellos. Nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys } = require('./gestos');
const s = require('./serpiente');
const m = new Model('bloop_fusion', [160, 144]);
const HIDE = (shade, o = {}) => ({ shade, ...o });

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── De los ojos para arriba: la mitad de la boca que llevas en la cabeza ─────
m.bone('hood', 'head', [0, 29.6, 4]);
m.box('hood', 'cowl', [-5, 29.8, -4], [10, 4, 9], 'whale', { i: 0.35, opt: HIDE(-0.26) });
m.box('hood', 'cowl_back', [-5, 24.6, 2], [10, 6, 3], 'whale', { i: 0.3, opt: HIDE(-0.3) });
m.box('hood', 'right_jowl', [4, 26.4, -1.4], [2, 5, 6], 'whale', { r: [0, 0, 4], o: [4.6, 31, 1], i: 0.2, opt: HIDE(-0.2) });
m.box('hood', 'snout', [-5, 31, -11], [10, 3, 8], 'whale', { r: [-3, 0, 0], o: [0, 32, -4], i: 0.15, opt: HIDE(-0.2) });
m.box('hood', 'forehead', [-4, 33, -9.4], [8, 2, 8], 'whale', { r: [-12, 0, 0], o: [0, 34, -3], i: 0.1, opt: HIDE(-0.26) });
m.box('hood', 'crown', [-4, 33.6, -4], [8, 2, 8], 'whale', { r: [4, 0, 0], o: [0, 34, 0], i: 0.2, opt: HIDE(-0.33) });
[[36, -3, 2], [36.2, 0.4, 2], [35.8, 3.6, 2]].forEach(([y, z, w], i) => m.box('hood', `hood_knuckle_${i + 1}`, [-w / 2, y - 1, z - 1], [w, 1, 2], 'whale', { i: 0.25 - i * 0.05, r: [4, 0, 0], o: [0, y, z], opt: HIDE(-0.08) }));
m.box('hood', 'rostrum', [-4, 31, -13], [8, 3, 3], 'whale', { r: [-3, 0, 0], o: [0, 32, -4], i: 0.05, opt: HIDE(-0.14) });
m.box('hood', 'upper_lip', [-4, 30.6, -13.4], [8, 1, 2], 'whale', { r: [-3, 0, 0], o: [0, 32, -4], i: 0.25, opt: HIDE(0.1) });
m.box('hood', 'hood_nape', [-2, 25, 4.8], [4, 7, 1], 'whale', { r: [6, 0, 0], o: [0, 32, 5], i: 0.2, opt: HIDE(-0.2) });
m.box('hood', 'right_lip', [4.6, 30.6, -11.2], [1, 1, 11], 'whale', { r: [-3, 0, 0], o: [0, 32, -4], i: 0.3, opt: HIDE(0.06) });
m.plate('hood', 'palate', [-5, 30.2, -11], [10, 1, 8], 'maw', { r: [-3, 0, 0], o: [0, 32, -4], i: 0.05, opt: { shade: 0.06 } });
m.box('hood', 'right_orbit', [4.2, 31.6, -9], [2, 3, 5], 'whale', { r: [0, 10, 0], o: [5, 33, -6], i: 0.15, opt: HIDE(-0.12) });
m.bone('right_lid', 'hood', [5.6, 34, -6.5]);
m.box('right_lid', 'right_lid', [4.2, 34, -9.4], [2, 1, 5], 'whale', { r: [0, 10, 0], o: [5, 33, -6], i: 0.3, opt: HIDE(-0.36) });
const FANG = (bone, name, at, len, thick, up, r) => { // up: 1 los de abajo, -1 los que cuelgan
    const y0 = up > 0 ? at[1] - 1 : at[1] - (thick > 1 ? len - 1 : len);
    m.box(bone, name, [at[0] - thick / 2, y0, at[2] - thick / 2], [thick, thick > 1 ? len : len + 1, thick], 'beak', { r, o: at, i: thick > 1 ? -0.25 : -0.05, sheet: 'teeth', opt: { shade: 0.2 } });
    if (thick > 1) m.box(bone, name + '_tip', [at[0] - 0.5, up > 0 ? at[1] + len - 1.6 : at[1] - len - 0.4, at[2] - 0.5], [1, 2, 1], 'beak', { r, o: at, i: 0, sheet: 'teeth', opt: { shade: 0.32 } });
};
[[3.6, -12.6, 3, 2], [1.2, -12.8, 1, 1], [5.1, -9.6, 2, 1], [5.2, -6.4, 3, 1], [5.2, -3.4, 1, 1]].forEach(([x, z, len, thick], i) => FANG('hood', `right_fang_${i + 1}`, [x, 30.6, z], len, thick, -1, [i % 2 ? 5 : -3, 0, i > 1 ? 5 : 2]));

// Las orejas, más pequeñas que las suyas: giran solas hacia lo que suena
const EAR = [6, 32.6, 0.6];
m.bone('right_ear', 'hood', EAR, [0, -26, 26]);
m.box('right_ear', 'right_ear_root', [4.4, 31.6, -0.4], [4, 2, 2], 'whale', { i: 0.2, sheet: 'fin', opt: HIDE(-0.18) });
m.bone('right_ear_tip', 'right_ear', [8.2, 32.6, 0.6]);
[[34, 5, -1], [6, 8, 0], [-24, 6, 1]].forEach(([yaw, len, dz], i) => {
    m.box('right_ear_tip', `right_ray_${i + 1}`, [7.4, 32.1, 0.1 + dz], [len, 1, 1], 'beak', { r: [0, yaw, 0], o: [8.2, 32.6, 0.6 + dz], i: -0.15, sheet: 'fin', opt: { shade: 0.02 } });
    if (i < 2) m.plate('right_ear_tip', `right_web_${i + 1}`, [7.6, 32.1, -0.3 + dz], [[6, 6][i], 1, 3], 'skin', { r: [0, yaw - 14, 0], o: [8.2, 32.6, 0.6 + dz], i: -0.25 + i * 0.03, sheet: 'fin', opt: { shade: 0.14 } });
});

// ── La mandíbula, de cuello ──────────────────────────────────────────────────
m.bone('jaw', 'body', [0, 24, 4]);
m.box('jaw', 'right_gum', [4.8, 23.6, -7.6], [2, 3, 11], 'whale', { r: [0, 3, 0], o: [5.8, 25, 3], i: 0.2, opt: HIDE(-0.12) });
m.box('jaw', 'chin', [-4, 22.8, -10.4], [8, 3, 3], 'whale', { i: 0.25, opt: HIDE(-0.04) });
m.box('jaw', 'right_chin', [3.4, 23, -9.8], [3, 3, 3], 'whale', { r: [0, 36, 0], o: [4.8, 24, -8.2], i: 0.2, opt: HIDE(-0.08) });
m.box('jaw', 'jaw_floor', [-5, 23, -8.6], [10, 1, 7], 'maw', { i: 0.1, opt: { shade: 0.08 } });
m.box('jaw', 'nape', [-5, 22.4, 2.4], [10, 3, 2], 'whale', { i: 0.25, opt: HIDE(-0.3) });
m.bone('pouch', 'jaw', [0, 22.6, -4]);
m.box('pouch', 'pouch', [-5, 21, -9.4], [10, 2, 7], 'pleat', { r: [8, 0, 0], o: [0, 22.6, -4], i: 0.2, sheet: 'jaw', opt: { shade: 0.06 } });
m.box('pouch', 'pouch_neck', [-4, 20.2, -5.4], [8, 3, 4], 'pleat', { r: [-6, 0, 0], o: [0, 21, -3], i: 0.2, sheet: 'jaw', opt: { shade: -0.02 } });
[[4.8, -9.4, 3, 2, 8], [6.2, -6.4, 2, 1, 9], [6.1, -3.6, 3, 1, 7]].forEach(([x, z, len, thick, out], i) => FANG('jaw', `right_tusk_${i + 1}`, [x, i ? 26.6 : 25.6, z], len, thick, 1, [i % 2 ? -5 : 4, 0, -out]));

// ── Tronco: la garganta de ballena, un chaleco de piel y el eco dentro ───────
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'coat', [-4, 12.8, -2], [8, 11, 4], 'pleat', { i: 1.15, opt: { shade: -0.1 } });
m.box('mantle', 'right_vest', [3.4, 12.8, -3.7], [2, 11, 1], 'whale', { r: [0, 0, -4], o: [4.4, 23.8, -3.2], i: 0.15, opt: HIDE(-0.36) });
m.box('mantle', 'vest_back', [-4, 13, 2], [8, 10, 1], 'whale', { i: 0.5, opt: HIDE(-0.32) });
m.box('mantle', 'pit', [-2, 15, -3.9], [4, 4, 1], 'maw', { i: 0.4, opt: { shade: 0.02 } });
m.bone('core', 'mantle', [0, 17, -4.6]);
m.plate('core', 'core', [-2, 15, -5.1], [4, 4, 1], 'sonar', { i: 0.1, opt: { rings: [[0, 0.3], [0.64, 1]] } });
// Tres aros más, que en reposo no se ven: son lo que sale cuando abres la boca
[[10, -9], [14, -10], [18, -11]].forEach(([w, z], i) => { m.bone(`ring_${i + 1}`, 'body', [0, 27.5, z + 0.5]); m.plate(`ring_${i + 1}`, `ring_${i + 1}`, [-w / 2, 27.5 - w / 2, z], [w, w, 1], 'sonar', { i: -0.3, sheet: 'ring', opt: { rings: [[0.8 + i * 0.03, 0.98]] } }); });
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 12, -2], [8, 1, 4], 'hair', { i: 1.28, opt: { shade: -0.62 } });
m.bone('right_fauld', 'belt', [4.6, 12.6, 0]);
[[-2.8, 6, -12], [0.2, 7, 7]].forEach(([z, len, a], i) => m.plate('right_fauld', `right_fauld_${i + 1}`, [4.8, 12.8 - len, z], [1, len, 3], 'whale', { r: [a, 0, 16 + i * 4], o: [5.4, 12.8, z + 1.5], i: 0.1 + 0.03 * i, opt: HIDE(-0.3 + i * 0.08) }));

// ── La capa: su lomo y su cola ───────────────────────────────────────────────
const CAPE = [[-66, 0], [-76, 0], [-78, 0], [-64, 0]], RAY = [[-20, 0], [-14, 0], [-6, 0], [6, 0]], CLEN = [5, 5, 5, 4], WIDE = [10, 8, 7, 5], FOLD = -17;
m.box('mantle', 'yoke', [-5, 20.8, 2.6], [10, 3, 2], 'whale', { i: 0.35, sheet: 'cape', opt: HIDE(-0.28) });
const cape = s.build(m, { name: 'cape', parent: 'mantle', from: [0, 22.4, 4.4], sign: 1, len: i => CLEN[i], rest: CAPE, draw: (i, bone, [x, y, z], L) => {
    const w = WIDE[i];
    m.box(bone, bone, [-w / 2, y - 0.5, z - 0.8], [w, 1, L + 2], 'whale', { i: 0.12 - i * 0.03, sheet: 'cape', opt: HIDE(-0.4 + i * 0.05) });
    m.box(bone, bone + '_knuckle', [-1, y + 0.2, z + 1], [2, 1, 3], 'whale', { i: 0.2 - i * 0.05, sheet: 'cape', opt: HIDE(-0.2) });
    if (i > 2) return;
    const f = `right_flap_${i + 1}`, fx = w / 2 - 0.6; // los lados: doblados hacia dentro cuando cuelga, abiertos en el aire
    m.bone(f, bone, [fx, y, z], [0, 0, FOLD]);
    const strip = (x0, z0, yaw, len) => m.plate(f, f + '_edge', [x0 - 4, y - 0.5, z0], [4, 1, len], 'whale', { r: [0, yaw, 0], o: [x0, y, z0], i: 0.05, sheet: 'cape', opt: HIDE(-0.28) }); // sigue el borde: sale, y vuelve a la cola
    if (i === 0) strip(5, z - 0.4, 50, 8);
    if (i === 1) m.plate(f, f, [fx - 0.4, y - 0.5, z - 0.6], [8, 1, L + 1], 'whale', { i: 0.02, sheet: 'cape', opt: HIDE(-0.33) });
    if (i === 2) { strip(11, z - 0.2, -46, 8); m.plate(f, f, [fx - 0.4, y - 0.5, z - 0.6], [3, 1, L + 1], 'whale', { i: 0, sheet: 'cape', opt: HIDE(-0.33) }); }
} });
m.bone('right_fluke', 'cape_4', [0.4, cape.end[1], cape.end[2]], [-14, 0, 0]);
let fx = -0.6, fz = cape.end[2] - 0.6;
[[4, 5, 8], [4, 4, 26], [4, 3, 46], [2, 2, 64]].forEach(([w, d, back], i) => {
    m.plate('right_fluke', `right_fluke_${i + 1}`, [fx - 0.6, cape.end[1] - 0.5, fz], [w + 1, 1, d], 'whale', { r: [0, -back, 0], o: [fx, cape.end[1], fz], i: i * 0.04, sheet: 'cape', opt: HIDE(-0.14 + i * 0.1) });
    fx += w * Math.cos(back * Math.PI / 180); fz += w * Math.sin(back * Math.PI / 180);
});

// ── Los brazos: un remo por hombrera y un tambor por puño ────────────────────
m.bone('right_pauldron', 'right_arm', [6, 22.6, 0]);
m.box('right_pauldron', 'right_sleeve', [4, 16, -2], [4, 7, 4], 'whale', { i: 1.15, opt: HIDE(-0.42) });
m.box('right_pauldron', 'right_cap', [5.4, 21, -3], [4, 3, 6], 'whale', { r: [0, 0, -18], o: [6, 22.6, 0], i: 0.4, opt: HIDE(-0.2) });
// El remo del hombro: una aleta de orca, que se estrecha y se va hacia atrás
const RAD = Math.PI / 180, HANG = -58;
[[4, 5, 4, -0.24], [4, 4, 24, -0.14], [3, 2, 46, 0]].reduce(([x, y, z], [len, wide, back, shade], i) => {
    m.box('right_pauldron', `right_blade_${i + 1}`, [x - 1, y - 0.5, z], [len + 1, 1, wide], 'whale', { r: [0, -back, HANG], o: [x, y, z], i: 0.3 - i * 0.1, opt: HIDE(shade) });
    const out = len * Math.cos(back * RAD);
    return [x + out * Math.cos(HANG * RAD), y + out * Math.sin(HANG * RAD), z + len * Math.sin(back * RAD)];
}, [9, 22.4, -2.8]);
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 12, -2], [4, 5, 4], 'whale', { i: 1.17, opt: HIDE(-0.4) });
m.box('right_gauntlet', 'right_drum', [3.5, 9.8, -2.5], [5, 4, 5], 'whale', { i: 0.5, opt: HIDE(-0.2) });
m.box('right_gauntlet', 'right_drum_turn', [3.5, 9.8, -2.5], [5, 4, 5], 'whale', { r: [0, 45, 0], o: [6, 11.8, 0], i: 0.2, opt: HIDE(-0.28) });
m.box('right_gauntlet', 'right_rope', [3.5, 14.2, -2.5], [5, 1, 5], 'hair', { i: 0.7, opt: { shade: -0.6 } });
m.plate('right_gauntlet', 'right_side_echo', [8.7, 9.8, -2], [1, 4, 4], 'sonar', { i: 0.1, opt: { rings: [[0, 0.3], [0.66, 1]] } });
m.bone('right_skin', 'right_gauntlet', [6, 9.2, 0]);
m.plate('right_skin', 'right_membrane', [3, 8.9, -3], [6, 1, 6], 'pleat', { i: 0, opt: { shade: -0.3 } });
m.plate('right_skin', 'right_echo', [3, 8.6, -3], [6, 1, 6], 'sonar', { i: 0.03, opt: { rings: [[0, 0.24], [0.6, 0.9]] } });

// ── Piernas: piel lisa, una aleta en la pantorrilla y pies de remo ───────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_thigh', [1.1, 6.6, -2], [3, 5, 4], 'whale', { i: 1.12, opt: HIDE(-0.46, { inner: 1 }) });
m.box('right_greave', 'right_shin', [1.1, 1.4, -2], [3, 6, 4], 'whale', { i: 1.16, opt: HIDE(-0.36, { inner: 1 }) });
m.box('right_greave', 'right_shin_front', [1.6, 2, -3.6], [2, 5, 1], 'pleat', { i: 0.3, opt: { shade: -0.26 } });
[[3, 4, 4], [5, 3, 3]].forEach(([y, h, len], i) => m.plate('right_greave', `right_calf_fin_${i + 1}`, [3.4, y - 1, 2.4], [1, h, len], 'skin', { r: [-38, 28, 0], o: [3.9, y + 1, 2.6], i: 0.03 + i * 0.03, opt: { shade: -0.04 + i * 0.06 } }));
m.box('right_greave', 'right_instep', [1.1, 0.8, -4.6], [3, 2, 3], 'whale', { i: 0.5, opt: HIDE(-0.24, { inner: 1 }) });
[[-1.5, 13, 4], [0, 0, 5], [1.5, -13, 4]].forEach(([dx, yaw, len], i) => {
    m.box('right_greave', `right_toe_${i + 1}`, [2.4 + dx, 0.3, -4.4 - len], [1, 1, len], 'beak', { r: [0, yaw, 0], o: [2.9 + dx, 0.8, -4.4], i: 0.05, opt: { shade: -0.02 } });
    if (i < 2) m.plate('right_greave', `right_toe_web_${i + 1}`, [2.6 + dx, 0.25, -7.6], [2, 1, 4], 'skin', { r: [0, yaw - 6, 0], o: [2.9 + dx, 0.8, -4.4], i: -0.05 + i * 0.03, opt: { shade: 0.14 } });
});
m.mirror();
// La campana que se tragó: solo una, atada a la cadera izquierda
m.bone('bell', 'belt', [-4.2, 11.4, -3.8]);
m.box('bell', 'bell_loop', [-4.7, 9.6, -4.3], [1, 3, 1], 'hair', { opt: { shade: -0.1 } });
m.box('bell', 'bell', [-5.7, 6.8, -5.3], [3, 3, 3], 'gold', { opt: { shade: -0.06 } });
m.box('bell', 'bell_rim', [-6.2, 5.8, -5.8], [4, 1, 4], 'gold', { i: 0.05, opt: { shade: 0 } });
m.locator('head', 'parte_eye', [6.2, 33, -7]);
m.locator('body', 'parte_core', [0, 17, -5]);
m.locator('head', 'parte_fang', [4.5, 28, -11.2]);
m.locator('body', 'parte_hide', [0, 22, 5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), NONE = [0.001, 0.001, 0.001];
const bump = (t, a, b, c, d) => { const q = v => { v = Math.max(0, Math.min(1, v)); return v * v * (3 - 2 * v); }; return q((t - a) / (b - a)) * (1 - q((t - c) / (d - c))); };
// La capa: open = 0 colgando, 1 abierta como una raya; una onda la recorre de arriba abajo, y los lados van detrás
const cloak = (L, turns, open, amp, each = 8, sway = 0) => {
    const k = typeof open === 'function' ? open : () => open, n = turns * each, times = Array.from({ length: n + 1 }, (_, i) => [L * i / n, L * (i % n) / n]);
    const out = s.flow(s.names('cape', 4), 1, CAPE, L, t => s.mix(CAPE, RAY, k(t)).map(([e], i) => [e + amp * (0.4 + i * 0.4) * sin(turns * t / L - i * 0.14), sway * (0.3 + i * 0.35) * sin(turns / 2 * t / L - i * 0.1)]), { turns, each });
    for (const [d, f] of [['right', 1], ['left', -1]]) {
        for (let i = 0; i < 3; i++) out[`${d}_flap_${i + 1}`] = { rotation: times.map(([t, q]) => [t, [0, 0, f * (k(q) * (-FOLD + 8) + (4 + 16 * k(q)) * amp / 8 * sin(turns * q / L - 0.2 - i * 0.12))], 'smooth']) };
        out[`${d}_fluke`] = { rotation: times.map(([t, q]) => [t, [amp * 1.2 * sin(turns * q / L - 0.62), 0, f * (4 + 6 * k(q)) * sin(turns * q / L - 0.5)], 'smooth']) };
    }
    return out;
};
const mouth = (...l) => ({ hood: { rotation: keys(...l.map(([t, k, , e]) => [t, k + 7, 0, 0, e])) }, jaw: { rotation: keys(...l.map(([t, , k, e]) => [t, k - 9, 0, 0, e])) } }); // en reposo, abierta: se te ve la cara
const faulds = (L, amp, turns, out = 0) => Object.fromEntries([['right', 0, 1], ['left', 0.4, -1]].map(([d, phase, f]) => [d + '_fauld', { rotation: wave(L, [amp, 0, amp * 0.5], { turns, phase, base: [0, 0, out * f] }) }]));
const pulse = (L, turns, amp) => Object.fromEntries([['core', 0], ['right_skin', 0.25], ['left_skin', 0.25]].map(([b, phase]) => [b, { scale: wave(L, [amp, b === 'core' ? amp : 0, b === 'core' ? 0 : amp], { turns, phase, base: [1, 1, 1] }) }]));
const quiet = () => Object.fromEntries([1, 2, 3].map(i => [`ring_${i}`, { scale: [[0, NONE]] }]));
const ears = (right, left) => ({ right_ear: { rotation: keys(...right) }, left_ear: { rotation: keys(...left.map(([t, x, y, z, e]) => [t, x, -y, -z, e])) } });

{ // escucha: una oreja va hacia lo que suena y luego la otra; la capucha baja un poco, como quien no quiere hacer ruido
    const L = 4;
    add('idle', L, true, { ...cloak(L, 2, 0, 4, 8, 5), ...faulds(L, 3, 2), ...pulse(L, 4, 0.12), ...quiet(),
        ...mouth([0, 0, 0], [0.9, -3, 2, 'easeInOutSine'], [2.0, 2, -2, 'easeInOutSine'], [2.7, -4, 3, 'easeInOutSine'], [3.3, -3, 2], [L, 0, 0, 'easeInOutSine']),
        pouch: { scale: wave(L, [0.03, 0.12, 0.03], { turns: 2, base: [1.02, 1.04, 1.02] }) }, bell: { rotation: wave(L, [4, 0, 7], { turns: 2 }) },
        ...ears([[0, 0, 0, 0], [0.4, 0, 0, 0], [0.62, -10, 46, 16, 'easeOutQuad'], [1.0, -10, 46, 16], [1.12, -4, 38, 10], [1.24, -10, 48, 16], [1.7, 0, 0, 0, 'easeInOutSine'], [2.7, 0, -8, -6, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']],
            [[0, 0, 0, 0], [1.6, 0, 0, 0], [1.84, -10, 46, 16, 'easeOutQuad'], [2.3, -10, 48, 16], [2.44, -4, 38, 10], [2.58, -10, 46, 16], [3.1, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]]),
        ...both({ right_ear_tip: { rotation: wave(L, [0, 0, 7], { turns: 2, phase: 0.2 }) }, right_lid: { position: keys([0, 0, -0.5, 0], [0.9, 0, -0.9, 0, 'easeInOutSine'], [2, 0, -0.3, 0, 'easeInOutSine'], [2.7, 0, -1, 0, 'easeInOutSine'], [L, 0, -0.5, 0, 'easeInOutSine']) } }) });
}
const back = (L, turns, amp) => both({ right_ear: { rotation: wave(L, [0, 0, amp], { turns, base: [0, -34, -10] }) }, right_ear_tip: { rotation: wave(L, [0, 0, amp], { turns, phase: 0.2, base: [0, -8, 0] }) } });
add('walk', 0.8, true, { ...cloak(0.8, 1, 0.42, 6, 8), ...faulds(0.8, 9, 1), ...pulse(0.8, 1, 0.1), ...quiet(), ...back(0.8, 1, 6), hood: { rotation: wave(0.8, [1.6, 0, 0], { turns: 2, base: [6, 0, 0] }) }, jaw: { rotation: wave(0.8, [1.6, 0, 0], { turns: 2, phase: 0.3, base: [-8, 0, 0] }) }, bell: { rotation: wave(0.8, [16, 0, 9], { turns: 1 }) } });
add('air', 1.0, true, { ...cloak(1.0, 1, 1, 9, 12), ...faulds(1.0, 8, 1, 22), ...pulse(1.0, 1, 0.14), ...quiet(), ...back(1.0, 1, 10), hood: { rotation: wave(1.0, [2, 0, 0], { base: [9, 0, 0] }) }, jaw: { rotation: wave(1.0, [2, 0, 0], { phase: 0.4, base: [-12, 0, 0] }) }, bell: { rotation: wave(1.0, [12, 0, 12], { turns: 1, base: [26, 0, 0] }) } });
{ // muerde con él: abre y cierra la boca a cada golpe, y los tambores suenan
    const L = 0.3, chomp = [[0, 14, -10], [0.05, -20, 15, 'easeInQuad'], [0.09, -17, 13], [0.15, 14, -10, 'easeOutQuad'], [0.2, -20, 15, 'easeInQuad'], [0.24, -17, 13], [L, 14, -10, 'easeOutQuad']];
    const hit = a => ({ scale: keys([0, 1, 1, 1], [a, 1, 1, 1], [a + 0.03, 1.35, 1, 1.35, 'easeOutQuad'], [a + 0.12, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) });
    add('rush', L, true, { ...cloak(L, 1, 0.62, 12, 8), ...faulds(L, 12, 1, 10), ...quiet(), ...back(L, 1, 14), ...mouth(...chomp), core: { scale: wave(L, [0.2, 0.2, 0], { turns: 2, base: [1.1, 1.1, 1] }) }, right_skin: hit(0.02), left_skin: hit(0.16), bell: { rotation: wave(L, [18, 0, 14], { turns: 1 }) } });
}

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 se te ha tragado desde abajo (animación fuse de bloop). Estás dentro de una boca cerrada, encogido y a oscuras: tiembla, te tapas los oídos.
// Entonces la abres tú, con los dos brazos, y sale todo el ruido que había dentro.
{
    const L = 2, HIT = 1.0, UP = 1.56, pop = (t, over = 1.12) => keys([0, 0, 0, 0], [t, 0, 0, 0], [t + 0.12, over, over, over, 'easeOutCubic'], [t + 0.28, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    const shake = [1.14, 1.2, 1.26, 1.32, 1.38, 1.44].map((t, i) => [t, i % 2 ? 1 : -1]);
    const bones = {
        root: { position: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [HIT + 0.05, 0, 3, 0, 'easeOutQuad'], [1.14, 0, -2, 0, 'easeInQuad'], ...shake.slice(1).map(([t, d]) => [t, d * 0.25, -2.2, 0]), [UP - 0.04, 0, -2.6, 0, 'easeInOutSine'], [UP + 0.08, 0, 0.6, 0, 'easeOutBack'], [1.8, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        body: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [HIT + 0.05, 6, 0, 0, 'easeOutQuad'], [1.14, -26, 0, 0, 'easeInQuad'], [UP - 0.04, -32, 0, 0, 'easeInOutSine'], [UP + 0.08, 14, 0, 0, 'easeOutQuad'], [1.78, 10, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [0.92, -24, 0, 0, 'easeInOutSine'], [HIT + 0.05, 10, 0, 0, 'easeOutQuad'], [1.14, -18, 0, 0, 'easeInQuad'], ...shake.slice(1).map(([t, d]) => [t, -18, d * 2.5, 0]), [UP - 0.04, -22, 0, 0, 'easeInOutSine'], [UP + 0.08, 14, 0, 0, 'easeOutQuad'], [1.78, 10, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [HIT + 0.05, 20, 0, 60, 'easeOutQuad'], [1.16, 150, 0, 22, 'easeInOutSine'], ...shake.slice(1).map(([t, d]) => [t, 152, 0, 20 + d * 2]), [UP - 0.05, 138, 0, 12, 'easeInOutSine'], [UP + 0.08, 172, 0, 46, 'easeOutBack'], [1.76, 166, 0, 50], [L, 0, 0, 0, 'easeInOutSine']) },
            right_leg: { rotation: keys([0, 0, 0, 0], [0.96, 0, 0, 0], [1.14, 14, 0, 6, 'easeInQuad'], [UP - 0.04, 18, 0, 7, 'easeInOutSine'], [UP + 0.08, -4, 0, 9, 'easeOutQuad'], [1.78, -3, 0, 8], [L, 0, 0, 0, 'easeInOutSine']) },
            right_greave: { scale: pop(HIT + 0.2, 1.1) }, right_fauld: { scale: pop(HIT + 0.24) }, right_pauldron: { scale: pop(HIT + 0.3, 1.1) }, right_gauntlet: { scale: pop(HIT + 0.36, 1.1) },
            right_ear: { scale: pop(UP - 0.04, 1.25), rotation: keys([0, 0, 0, 0], [UP, 0, 20, -60], [UP + 0.12, 0, -10, 22, 'easeOutBack'], [1.8, 0, -6, 14], [L, 0, 0, 0, 'easeInOutSine']) },
            right_lid: { position: keys([0, 0, -2, 0], [UP, 0, -2, 0], [UP + 0.08, 0, 0.6, 0, 'easeOutQuad'], [1.8, 0, 0.4, 0], [L, 0, -0.5, 0, 'easeInOutSine']) },
            right_skin: { scale: keys([0, 0, 1, 0], [UP, 0, 1, 0], [UP + 0.06, 1.4, 1, 1.4, 'easeOutQuad'], [UP + 0.24, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) },
        }),
        // La boca llega cerrada, con los dientes cruzados por delante de tu cara
        hood: { scale: keys([0, 0, 0, 0], [0.98, 0, 0, 0], [HIT + 0.02, 1.08, 1.08, 1.08], [1.14, 1, 1, 1, 'easeOutQuad'], [L, 1, 1, 1]), rotation: keys([0, 34, 0, 0], [HIT, 34, 0, 0], [1.1, -21, 0, 0, 'easeInQuad'], ...shake.slice(1).map(([t, d]) => [t, -20 + d * 1.6, 0, 0]), [UP - 0.05, -23, 0, 0, 'easeInOutSine'], [UP + 0.07, 34, 0, 0, 'easeOutBack'], [1.76, 28, 0, 0], [L, 7, 0, 0, 'easeInOutSine']) },
        jaw: { scale: keys([0, 0, 0, 0], [0.98, 0, 0, 0], [HIT + 0.02, 1.08, 1.08, 1.08], [1.14, 1, 1, 1, 'easeOutQuad'], [L, 1, 1, 1]), rotation: keys([0, -30, 0, 0], [HIT, -30, 0, 0], [1.1, 9, 0, 0, 'easeInQuad'], ...shake.slice(1).map(([t, d]) => [t, 8 - d * 1.4, 0, 0]), [UP - 0.05, 10, 0, 0, 'easeInOutSine'], [UP + 0.07, -22, 0, 0, 'easeOutBack'], [1.76, -20, 0, 0], [L, -9, 0, 0, 'easeInOutSine']) },
        pouch: { scale: keys([0, 1, 1, 1], [1.14, 1, 1, 1], [UP - 0.05, 1.12, 1.5, 1.1, 'easeInOutSine'], [UP + 0.08, 0.96, 0.8, 1, 'easeOutQuad'], [1.8, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) },
        belt: { scale: pop(HIT + 0.16) }, mantle: { scale: pop(HIT + 0.1, 1.08) }, bell: { rotation: keys([0, 0, 0, 0], [UP, 0, 0, 0], [UP + 0.08, 50, 0, 20, 'easeOutQuad'], [1.78, -24, 0, -10, 'easeInOutSine'], [1.9, 10, 0, 4, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        core: { scale: keys([0, 0, 0, 1], [1.2, 0, 0, 1], [UP - 0.05, 1.3, 1.3, 1, 'easeInQuad'], [UP + 0.06, 1.6, 1.6, 1, 'easeOutQuad'], [1.8, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) },
        ...cloak(L, 2, t => 0.95 * bump(t, UP - 0.06, UP + 0.12, 1.74, 1.99), 7, 16),
    };
    [[UP, 0.3, 14], [UP + 0.07, 0.3, 11], [UP + 0.14, 0.28, 8]].forEach(([t, len, far], i) => { bones[`ring_${i + 1}`] = { scale: keys([0, ...NONE], [t, ...NONE], [t + 0.03, 0.4, 0.4, 1], [t + len * 0.8, 1.9, 1.9, 1, 'easeOutQuad'], [t + len, ...NONE, 'easeInQuad'], [L, ...NONE]), position: keys([0, 0, 0, 4], [t, 0, 0, 4], [t + len, 0, 2, -far, 'easeOutQuad'], [L, 0, 2, -far]) }; });
    add('fuse', L, 'hold', bones);
}

const used = m.pack([/^(hood|right_lid|left_lid)$/, /^jaw$/, /fin/, /^(mantle|belt|core|bell|.*_fauld)$/, /cape/, /^teeth$/, /right_(pauldron|gauntlet|skin|greave)/, /left_(pauldron|gauntlet|skin|greave)/, /^ring$/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
