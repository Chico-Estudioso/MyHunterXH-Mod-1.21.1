// El Kraken fundido contigo: su cabeza en punta de capucha, con los ojos en las sienes; tus brazos, vendados con los suyos; dos manos grandes que te salen
// de los hombros y caen a los lados, y cuatro brazos que cuelgan de la cintura como un faldón. Ocho en total. Y los aros de lo que ha ido quitando.
// Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que se mueve solo cuelga de ellos. Nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const s = require('./serpiente'), ring = require('./tentaculos');
const m = new Model('kraken_fusion', [144, 144]);
const HIDE = (shade, o = {}) => ({ shade, ...o });

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Capucha: la cabeza en punta, los ojos en las sienes y dos brazos cortos que te enmarcan la cara ─
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.4, -4], [8, 3, 8], 'slick', { i: 1.2, opt: HIDE(-0.2) });
m.box('hood', 'cowl_back', [-4, 24.6, 1.4], [8, 5, 3], 'slick', { i: 1.18, opt: HIDE(-0.34) });
m.box('hood', 'visor', [-3, 30.4, -7], [6, 3, 4], 'slick', { r: [-12, 0, 0], o: [0, 32, -4], i: 0.2, opt: HIDE(-0.12) });
m.box('hood', 'right_socket', [3.4, 28.2, -5.4], [3, 6, 6], 'slick', { r: [0, 34, 0], o: [5, 31, -2.6], i: 0.1, opt: HIDE(-0.32) });
m.box('hood', 'right_eye', [5.8, 28.8, -4.8], [2, 5, 5], 'slick', { r: [0, 34, 0], o: [5, 31, -2.6], i: 0.05, opt: HIDE(-0.42) });
m.bone('right_lid', 'hood', [6, 34.2, -3]);
m.box('right_lid', 'right_lid', [5.2, 32.8, -5.4], [3, 2, 6], 'slick', { r: [0, 34, 0], o: [5, 31, -2.6], i: 0.12, opt: HIDE(-0.1) });
const POINT = [[46, 0], [30, 0], [10, 0], [-10, 0]];
s.build(m, { name: 'point', parent: 'hood', from: [0, 30.6, 1], sign: 1, len: i => [5, 6, 6, 5][i], rest: POINT, draw: (i, bone, [, y, z], L) => {
    const w = [9, 8, 6, 3][i], h = [8, 7, 5, 3][i];
    m.box(bone, bone, [-w / 2, y - h / 2, z - 1.2], [w, h, L + 2], 'slick', { i: i % 2 ? 0 : 0.1, sheet: 'point', opt: HIDE(-0.26 - i * 0.04, { spot: 3 }) });
    if (i < 2) m.box(bone, bone + '_shell', [[1.4, -2.6][i], y + h / 2 - 0.6, z + 2], [2, 2, 2], 'beak', { r: [0, 30, 14 - i * 28], o: [[2.4, -1.6][i], y + h / 2, z + 3], i: -0.1, sheet: 'point', opt: { shade: 0.16 } });
} });
m.bone('right_ear', 'point_3', [2.6, 30.6, 13]);
[[-2, 5, 4], [2, 6, 4]].forEach(([dz, w, d], i) => m.plate('right_ear', `right_ear_${i + 1}`, [2, 30.1, 13 + dz], [w, 1, d], 'skin', { r: [0, -16 - i * 14, 0], o: [2.6, 30.6, 14 + dz], i: i * 0.04, opt: { shade: 0.04 - i * 0.06 } }));

// ── Tronco: piel oscura y un brazo que te cruza el pecho en banda ────────────
m.bone('wrap', 'body', [0, 22, 0]);
m.box('wrap', 'coat', [-4, 12.8, -2], [8, 11, 4], 'slick', { i: 1.15, opt: HIDE(-0.44) });
[[3, 21.4, 34], [0, 18.9, 38], [-3, 16.3, 42]].forEach(([x, y, a], i) => {
    m.box('wrap', `sash_${i + 1}`, [x - 2.5, y - 1.5, -4.3], [5, 3, 1], 'sucker', { r: [0, 0, a], o: [x, y, -4], i: 0.25, opt: { shade: 0.02 } });
    m.box('wrap', `sash_edge_${i + 1}`, [x - 2.5, y + 0.9, -4.6], [5, 1, 1], 'slick', { r: [0, 0, a], o: [x, y, -4], i: 0.25, opt: HIDE(-0.1) });
});
m.box('wrap', 'right_collar', [1.6, 22.6, -3.4], [5, 2, 6], 'slick', { r: [0, 0, -16], o: [2, 24, 0], i: 0.3, opt: HIDE(-0.16) });
m.box('wrap', 'core', [-1.2, 21.8, -4.8], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [-0.2, 22.8, -4.4], i: 0.1, opt: { glow: 1 } });
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 11.2, -2], [8, 2, 4], 'slick', { i: 1.34, opt: HIDE(-0.2) });
m.box('belt', 'buckle', [-1.5, 10.8, -4.2], [3, 3, 1], 'gold', { r: [0, 0, 45], o: [0, 12.3, -3.8], i: 0, opt: { shade: 0.04 } });
m.bone('loot', 'belt', [2.6, 11.4, -3.6]);
[[2.4, 7.6, 0], [3.6, 6.8, 14]].forEach(([x, y, a], i) => m.box('loot', `loot_${i + 1}`, [x - 1, y, -4.4 + i * 0.4], [2, 4, 1], 'gold', { r: [0, 0, a], o: [2.6, 11.4, -3.8], i: -0.1 + i * 0.05, opt: { shade: 0.02 - i * 0.1 } }));

// ── Los brazos sueltos: cuatro de faldón y dos manos ─────────────────────────
const LEN = [4, 3, 3, 3, 3], THICK = [4, 4, 3, 3, 2], HANG = [[-34, 0], [-74, 4], [-86, 6], [-64, -10], [-6, -34]];
const REACH = [5, 5, 5, 4, 4, 3], HAND = [[52, 0], [28, 8], [-16, 14], [-56, 10], [-64, 0], [16, -20]];
const arms = {}, spec = {
    skirt_a: { yaw: 84, at: [4.4, 12.6, -0.4], len: LEN, shape: HANG, parent: 'belt', pivot: [0, 12, 0] },
    skirt_b: { yaw: 150, at: [2.4, 12.6, 2.8], len: LEN, shape: HANG.map(([r, a]) => [r + 6, a]), parent: 'belt', pivot: [0, 12, 0] },
    hand: { yaw: 106, at: [3.2, 20.4, 3], len: REACH, shape: HAND, parent: 'wrap', pivot: [0, 12, 0] },
};
for (const id in spec) for (const side of ['right', 'left']) arms[`${side}_${id}`] = ring.arm({ ...spec[id], name: `${side}_${id}`, curl: [], at: [spec[id].at[0] * (side === 'right' ? 1 : -1), spec[id].at[1], spec[id].at[2]] });
for (const id in spec) {
    const o = spec[id], name = 'right_' + id, hand = id === 'hand', [x, y] = o.at;
    m.bone(name + '_root', o.parent, o.at, [0, -o.yaw, 0]);
    s.build(m, { name, parent: name + '_root', from: o.at, sign: -1, len: i => o.len[i], rest: arms[name].rest, draw: (i, bone, [, , z], L) => {
        if (hand && i > 3) {
            const w = i === 4 ? 6 : 4;
            m.box(bone, bone, [x - w / 2, y - 1, z - L - 0.6], [w, 2, L + 2], 'slick', { i: 0.12, sheet: name, opt: HIDE(-0.08) });
            m.plate(bone, bone + '_pad', [x - w / 2, y - 2, z - L - 0.4], [w, 1, L + 1], 'sucker', { i: 0.06, sheet: name, opt: { shade: 0.1 } });
            if (i === 4) for (const e of [1, -1]) m.box(bone, `${bone}_hook_${e > 0 ? 1 : 2}`, [x + e * 3 - 0.5, y - 3.2, z - L + 0.6], [1, 3, 1], 'beak', { r: [16, 0, e * 14], o: [x + e * 3, y - 0.6, z - L + 1], i: 0.05, sheet: name, opt: { shade: 0.24, tip: 1, flow: 'down' } });
            return;
        }
        const t = hand ? [4, 4, 3, 3][i] : THICK[i];
        m.box(bone, bone, [x - t / 2, y - t / 2, z - L - 0.8], [t, t, L + 2], 'slick', { i: i % 2 ? 0 : 0.1, sheet: name, opt: HIDE(-0.3 + i * 0.04) });
        if (t > 2) m.plate(bone, bone + '_pad', [x - (t - 1) / 2, y - t / 2 - 0.5, z - L - 0.4], [t - 1, 1, L + 1], 'sucker', { i: 0.05, sheet: name, opt: { shade: 0.08 } });
        if (!hand && i < 2) m.plate(bone, bone + '_web', [x - t / 2 - 1, y - 0.6, z - L], [t + 2, 1, L + 1], 'skin', { i: 0.05 * i, sheet: name, opt: { shade: -0.12 } });
    } });
}

// ── Tus brazos, vendados: tres vueltas en espiral y la punta, que se te enrosca en el puño ─
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
m.box('right_pauldron', 'right_sleeve', [4, 16, -2], [4, 8, 4], 'slick', { i: 1.15, opt: HIDE(-0.42) });
m.box('right_pauldron', 'right_cap', [3.6, 22, -3], [5, 3, 6], 'slick', { r: [0, 0, -14], o: [6, 23, 0], i: 0.6, opt: HIDE(-0.16) });
m.box('right_pauldron', 'right_cap_shell', [6.6, 24.6, -1.4], [2, 2, 2], 'beak', { r: [0, 24, -20], o: [7.6, 25, -0.4], i: 0, opt: { shade: 0.16 } });
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 11, -2], [4, 6, 4], 'slick', { i: 1.17, opt: HIDE(-0.36) });
[[17, 15], [14.2, 13], [11.4, 11]].forEach(([y, a], i) => {
    m.box('right_gauntlet', `right_coil_${i + 1}`, [4, y - 1, -2], [4, 2, 4], 'slick', { r: [a * 0.6, 0, a], o: [6, y, 0], i: 1.5 + i * 0.12, opt: HIDE(-0.1 + i * 0.03) });
});
m.box('right_gauntlet', 'right_band', [4, 12.4, -2], [4, 1, 4], 'gold', { r: [0, 0, 4], o: [6, 12.8, 0], i: 1.42, opt: { shade: 0.02 } });
m.box('right_gauntlet', 'right_grip', [4, 9.6, -4.2], [4, 3, 1], 'sucker', { i: 0.3, opt: { shade: 0.06 } });
const WHIP = [[-78, 0], [-60, 0], [-14, 0], [40, 0]];
s.build(m, { name: 'right_whip', parent: 'right_gauntlet', from: [6.6, 10.6, -1.6], sign: -1, len: i => [3, 3, 3, 2][i], rest: WHIP, draw: (i, bone, [x, y, z], L) => {
    const t = [3, 3, 2, 1][i];
    m.box(bone, bone, [x - t / 2, y - t / 2, z - L - 0.6], [t, t, L + 1], 'slick', { i: i === 3 ? 0.25 : 0.05, sheet: 'right_gauntlet', opt: HIDE(-0.14 + i * 0.04) });
} });

// ── Piernas ──────────────────────────────────────────────────────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_thigh', [1.1, 7.4, -2], [3, 4, 4], 'slick', { i: 1.12, opt: HIDE(-0.44, { inner: 1 }) });
m.box('right_greave', 'right_shin', [1.1, 3, -2], [3, 5, 4], 'slick', { i: 1.18, opt: HIDE(-0.28, { inner: 1 }) });
m.box('right_greave', 'right_leg_coil', [1.1, 5, -2], [3, 2, 4], 'slick', { r: [0, 0, -12], o: [2.6, 6, 0], i: 1.5, opt: HIDE(-0.1, { inner: 1 }) });
m.box('right_greave', 'right_anklet', [1.1, 2.8, -2], [3, 1, 4], 'gold', { i: 1.36, opt: { shade: -0.04 } });
m.box('right_greave', 'right_foot', [1.15, 1.2, -2.6], [3, 1, 5], 'slick', { i: 1.18, opt: HIDE(-0.22, { inner: 1 }) });
for (let i = 0; i < 3; i++) {
    m.box('right_greave', `right_toe_${i + 1}`, [0.2 + i * 1.8, 0.2, -6.8], [2, 2, 4], 'slick', { r: [0, 10 - i * 10, 0], o: [2.8, 1, -3], i: -0.1, opt: HIDE(-0.12) });
    m.box('right_greave', `right_toe_tip_${i + 1}`, [0.7 + i * 1.8, 1, -8.6], [1, 1, 3], 'slick', { r: [40, 10 - i * 10, 0], o: [1.2 + i * 1.8, 1.2, -6.6], i: 0.15, opt: HIDE(-0.02) });
}
m.mirror();
const eye = 'parte_eye';
m.locator('head', eye, [7.4, 31.2, -4]);
m.locator('body', 'parte_core', [0, 22, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), { mix } = s, R = v => Math.round(v * 1000) / 1000;
const ALL = Object.keys(arms), SKIRT = ALL.filter(n => n.includes('skirt')), HANDS = ['right_hand', 'left_hand'], every = (list, f) => Object.assign({}, ...list.map(f));
const PH = { right_skirt_a: 0, left_skirt_a: 0.5, right_skirt_b: 0.22, left_skirt_b: 0.72, right_hand: 0.1, left_hand: 0.55 };
const wag = (l, e, a) => l.map(([x, y], i) => [x + e * i / (l.length - 1), y + a * i / (l.length - 1)]);
const flow = (n, L, turns, each, shape, e, a) => arms[n].fixed(Array.from({ length: each * turns + 1 }, (_, j) => { const v = turns * (j % (each * turns)) / (each * turns) + PH[n]; return [R(L * j / (each * turns)), shape.map(([x, y], i) => [x + e * (0.3 + i * 0.25) * sin(v - i * 0.1), y + a * (0.3 + i * 0.25) * sin(v + 0.25 - i * 0.1)])]; }));
const point = (L, amp, turns, base = POINT) => s.flow(s.names('point', 4), 1, POINT, L, t => base.map(([e], i) => [e + amp * sin(turns * t / L - i * 0.13), amp * 1.3 * sin(turns * t / L - i * 0.13 + 0.3)]), { turns, each: 12 });
const lids = (...l) => both({ right_lid: { scale: keys(...l.map(([t, k, e]) => [t, 1, 0.6 + 2.3 * k, 1, e])) } });
const ears = (L, amp, turns, lift = 0) => both({ right_ear: { rotation: wave(L, [0, 0, amp], { turns, base: [0, 0, lift] }) } });
const WHIPS = L => (e, a, turns) => ({ ...s.flow(s.names('right_whip', 4), -1, WHIP, L, t => WHIP.map(([x], i) => [x + e * sin(turns * t / L - i * 0.14), a * (i + 1) / 4 * sin(turns * t / L - i * 0.14 + 0.3)]), { turns, each: 8 }), ...s.flow(s.names('left_whip', 4), -1, WHIP, L, t => WHIP.map(([x], i) => [x + e * sin(turns * t / L - i * 0.14 + 0.5), a * (i + 1) / 4 * sin(turns * t / L - i * 0.14 + 0.8)]), { turns, each: 8 }) });
const FLARE = [[-6, 0], [-20, 4], [-34, 8], [-20, -10], [16, -30]], UPH = [[70, 0], [56, -10], [30, -30], [14, -60], [0, -84], [20, -96]];

{
    const L = 4;
    const COUNT = wag(HAND, 0, 0), look = [[50, -6], [34, -14], [0, -40], [-20, -80], [-30, -112], [-10, -130]]; // se la pone delante y se la mira
    add('idle', L, true, {
        ...every(SKIRT, n => flow(n, L, 2, 10, HANG, 9, 9)), ...flow('left_hand', L, 2, 10, HAND, 7, 8),
        ...arms.right_hand.fixed([[0, HAND], [0.7, wag(HAND, -10, 8), 'easeInOutSine'], [1.3, HAND, 'easeInOutSine'], [1.9, look, 'easeInOutSine'], [2.05, wag(look, 16, 0), 'easeInQuad'], [2.2, look, 'easeOutQuad'], [2.35, wag(look, 16, 0), 'easeInQuad'], [2.5, look, 'easeOutQuad'], [2.8, wag(look, 6, -8), 'easeInOutSine'], [3.5, wag(HAND, 8, 6), 'easeInOutSine'], [L, HAND, 'easeInOutSine']]),
        ...point(L, 5, 1), ...lids([0, 0.25], [1.8, 0.25], [1.88, 1, 'easeInQuad'], [2, 0.6, 'easeOutQuad'], [2.8, 0.6], [2.9, 1], [3.02, 0.25], [L, 0.25]), ...ears(L, 8, 2), ...WHIPS(L)(6, 12, 2),
        loot: { rotation: wave(L, [2, 0, 3], { turns: 2 }) },
    });
}
add('walk', 0.8, true, { ...every(SKIRT, n => flow(n, 0.8, 1, 12, HANG.map(([x, y]) => [x + 6, y]), 13, 9)), ...every(HANDS, n => flow(n, 0.8, 1, 12, HAND, 10, 8)), ...point(0.8, 5, 1), ...lids([0, 0.2], [0.8, 0.2]), ...ears(0.8, 9, 1), ...WHIPS(0.8)(10, 10, 1), loot: { rotation: wave(0.8, [8, 0, 6], {}) } });
add('air', 0.8, true, { ...every(SKIRT, n => flow(n, 0.8, 1, 12, FLARE, 10, 6)), ...every(HANDS, n => flow(n, 0.8, 1, 12, [[66, 0], [56, 6], [40, 10], [20, 6], [0, 0], [30, -10]], 10, 6)), ...point(0.8, 5, 1, [[62, 0], [54, 0], [40, 0], [26, 0]]), ...lids([0, 0], [0.8, 0]), ...ears(0.8, 12, 1, 14), ...WHIPS(0.8)(10, 10, 1), loot: { rotation: wave(0.8, [8, 0, 6], { base: [-30, 0, 0] }) } });
{ // un manotazo con cada una; el faldón, abierto, les da el peso
    const L = 0.3, WIND = [[60, 14], [70, 20], [60, 30], [40, 20], [20, 0], [40, 0]], SLAP = [[30, -40], [12, -64], [0, -92], [-6, -104], [-10, -110], [-10, -116]];
    const one = [[0, WIND], [0.06, SLAP, 'easeInQuad'], [0.1, wag(SLAP, 0, -24)], [0.2, HAND, 'easeOutQuad'], [L, WIND, 'easeInOutSine']], two = [[0, wag(HAND, 0, 0)], [0.05, HAND], [0.15, WIND, 'easeInOutSine'], [0.21, SLAP, 'easeInQuad'], [0.25, wag(SLAP, 0, -24)], [L, HAND, 'easeOutQuad']];
    add('rush', L, true, { ...arms.right_hand.fixed(one), ...arms.left_hand.fixed(two), ...every(SKIRT, n => flow(n, L, 1, 10, mix(HANG, FLARE, 0.6), 14, 12)), ...point(L, 6, 1), ...lids([0, 0], [L, 0]), ...ears(L, 12, 1, 8), ...WHIPS(L)(16, 14, 1), loot: { rotation: wave(L, [10, 0, 8], {}) } });
}

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 te ha caído encima y te ha envuelto (animación fuse de kraken): estás atado, aprieta dos veces, y de pronto se abre todo a la vez.
{
    const L = 2, HIT = 1.0, UP = 1.56, pop = (t, over = 1.12) => keys([0, 0, 0, 0], [t, 0, 0, 0], [t + 0.12, over, over, over, 'easeOutCubic'], [t + 0.28, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    const TIED = [[-60, 30], [-86, 60], [-90, 90], [-86, 110], [-80, 130]], BOUND = [[10, -60], [-30, -90], [-60, -120], [-70, -150], [-70, -170], [-60, -190]];
    const grow = (n, tied, open, rest, t) => { const o = arms[n].fixed([[0, tied], [t, tied], [1.26, wag(tied, 0, 16), 'easeInOutSine'], [1.36, tied, 'easeInOutSine'], [1.49, wag(tied, 0, 26), 'easeInOutSine'], [UP + 0.02, open, 'easeOutQuad'], [1.68, wag(open, 14, 10), 'easeInOutSine'], [1.82, wag(rest, 10, -8), 'easeInOutSine'], [L, rest, 'easeInOutSine']]); o[n + '_1'].scale = pop(t, 1.1); return o; };
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.86, 0, 0, 0], [HIT + 0.05, 0, -1.6, 0, 'easeInQuad'], [1.2, 0, -0.8, 0, 'easeOutQuad'], [1.48, 0, -2.2, 0, 'easeInOutSine'], [UP + 0.04, 0, 2.4, 0, 'easeOutBack'], [1.8, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
        body: { rotation: keys([0, 0, 0, 0], [0.86, 0, 0, 0], [HIT + 0.05, -10, 0, 0, 'easeInQuad'], [1.16, -4, 0, 0, 'easeOutQuad'], [1.26, -8, 9, 0, 'easeInOutSine'], [1.36, -6, -9, 0, 'easeInOutSine'], [1.49, -20, -28, 0, 'easeInOutSine'], [UP + 0.04, 10, 26, 0, 'easeOutBack'], [1.78, 6, 12, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [0.86, 24, 0, 0, 'easeInOutSine'], [HIT + 0.05, -20, 0, 0, 'easeInQuad'], [1.26, -10, -14, 0, 'easeInOutSine'], [1.36, -10, 14, 0, 'easeInOutSine'], [1.49, -26, 10, 0, 'easeInOutSine'], [UP + 0.04, 14, 0, 0, 'easeOutBack'], [1.78, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [0.86, -30, 0, 60, 'easeInOutSine'], [HIT + 0.04, 0, 0, -4, 'easeInQuad'], [1.26, 6, 0, -6], [1.49, 16, 0, -8, 'easeInOutSine'], [UP + 0.02, -10, 0, 78, 'easeOutBack'], [1.76, -16, 0, 60, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            right_leg: { rotation: keys([0, 0, 0, 0], [0.9, 0, 0, 0], [HIT + 0.04, 0, 0, -2, 'easeInQuad'], [1.49, 0, 0, -2], [UP + 0.02, 0, 0, 14, 'easeOutBack'], [1.76, 0, 0, 10], [L, 0, 0, 0, 'easeInOutSine']) },
            right_gauntlet: { scale: pop(HIT + 0.04, 1.14) }, right_pauldron: { scale: pop(HIT + 0.08, 1.1) }, right_greave: { scale: pop(HIT + 0.1, 1.12) },
            right_ear: { rotation: keys([0, 0, 0, -40], [1.5, 0, 0, -40], [UP + 0.04, 0, 0, 30, 'easeOutBack'], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
        hood: { scale: pop(HIT, 1.12) }, wrap: { scale: pop(HIT + 0.02) }, belt: { scale: pop(HIT + 0.06) },
        ...every(SKIRT, (n, i) => grow(n, TIED, wag(FLARE, 20, 0), HANG, R(1.08 + i * 0.02))), ...every(HANDS, (n, i) => grow(n, BOUND, UPH.map(([x, y]) => [x, y * 0.3]), HAND, R(1.12 + i * 0.03))),
        ...s.poses(s.names('point', 4), 1, POINT, [[0, POINT], [1.1, wag(POINT, -40, 0)], [1.49, wag(POINT, -50, 0), 'easeInOutSine'], [UP + 0.04, wag(POINT, 50, 0), 'easeOutBack'], [L, POINT, 'easeInOutSine']]),
        ...lids([0, 1], [1.5, 1], [UP, 0, 'easeOutQuad'], [1.84, 0], [L, 0.25, 'easeInOutSine']),
    });
}

const used = m.pack([/^(hood|.*_(lid|ear))$/, /^point/, /^(wrap|belt|loot)$/, /^right_hand/, /^left_hand/, /^right_skirt_a/, /^left_skirt_a/, /^right_skirt_b/, /^left_skirt_b/, /right_(pauldron|gauntlet|greave)/, /left_(pauldron|gauntlet|greave)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
