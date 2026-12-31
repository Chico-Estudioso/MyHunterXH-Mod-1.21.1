// La Hidra fundida contigo: la que manda, de yelmo; las otras cuatro te salen de la espalda y no se están quietas: dos por encima de los hombros y dos a los
// costados. Llevas sus colmillos en los nudillos y su cola de tritón. Los seis huesos del jugador son los de nen_npc, sueltos bajo root; lo que se mueve solo
// cuelga de ellos. Va por fuera de la armadura (1): nada que cubra crece menos de 1,15.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const s = require('./serpiente');
const m = new Model('hidra_fusion', [144, 144]);
const HIDE = (shade, o = {}) => ({ shade, big: 1.2, ...o });

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 12, 0]);
m.bone('head', 'body', [0, 24, 0]);
m.bone('right_arm', 'body', [5, 22, 0]);
m.bone('right_leg', 'root', [2, 12, 0]);

// ── Yelmo: su cabeza, con las aletas de la nuca abiertas a los lados ─────────
m.bone('hood', 'head', [0, 29.4, 0]);
m.box('hood', 'cowl', [-4, 29.6, -4], [8, 3, 8], 'scale', { i: 1.18, opt: HIDE(-0.08) });
m.box('hood', 'cowl_back', [-4, 24.8, 1.6], [8, 5, 3], 'scale', { i: 1.18, opt: HIDE(-0.24) });
m.box('hood', 'snout', [-2, 30.2, -10], [4, 3, 6], 'scale', { r: [-8, 0, 0], o: [0, 32, -5], i: 0.2, opt: HIDE(0.02) });
m.box('hood', 'right_gland', [2.4, 29.8, -7.4], [3, 3, 4], 'scale', { r: [-6, 18, 8], o: [4, 31, -5], i: 0.05, opt: HIDE(-0.06) });
m.box('hood', 'right_brow', [1.6, 33.2, -7.6], [3, 1, 6], 'beak', { r: [-12, -12, -14], o: [3.4, 33.6, -4], i: 0.2, opt: { shade: -0.3 } });
m.box('hood', 'right_eye', [3.6, 31.8, -7.4], [2, 1, 2], 'gem', { r: [-6, 14, 0], o: [4.4, 32, -6.4], i: 0.1, opt: { glow: 1 } });
m.box('hood', 'right_fang', [1.2, 26.6, -9.8], [1, 5, 1], 'beak', { r: [-8, 0, 0], o: [0, 32, -5], i: 0.05, opt: { shade: 0.34, tip: 1, flow: 'down' } });
m.box('hood', 'horn', [-0.5, 33.6, -1], [1, 1, 7], 'beak', { r: [-34, 0, 0], o: [0, 34, -1], i: 0.35, opt: { shade: -0.24, tip: 1 } });
m.box('hood', 'right_horn', [1.6, 33.4, -0.6], [1, 1, 6], 'beak', { r: [-27, 12, 0], o: [2, 34, -0.6], i: 0.3, opt: { shade: -0.28, tip: 1 } });
m.bone('right_frill', 'hood', [5, 29.6, -0.6]);
[[42, 7, 6], [10, 8, 5], [-22, 6, 4]].forEach(([up, len, h], i) => m.plate('right_frill', `right_frill_${i + 1}`, [4.5, 29.6 - h / 2, -0.6], [1, h, len], 'skin', { r: [-up, 58, 0], o: [5, 29.6, -0.6], i: 0.04, opt: { flow: 'z', shade: 0.16 - (i % 2) * 0.1 } }));
[[26, 9], [-6, 8]].forEach(([up, len], i) => m.plate('right_frill', `right_frill_spine_${i + 1}`, [4.5, 29.1, -0.6], [1, 1, len], 'beak', { r: [-up, 58, 0], o: [5, 29.6, -0.6], i: 0.14, opt: { shade: -0.2, tip: 1 } }));

// ── Tronco: piel oscura, vientre de placas claras y tejas por la espalda ─────
m.bone('mantle', 'body', [0, 22, 0]);
m.box('mantle', 'coat', [-4, 12.8, -2], [8, 11, 4], 'scale', { i: 1.15, opt: HIDE(-0.42) });
[[21, 7], [18.4, 6], [15.8, 6], [13.2, 5]].forEach(([y, w], i) => m.plate('mantle', `belly_${i + 1}`, [-w / 2, y - 1, -4], [w, 3, 1], 'scales', { r: [-7, 0, 0], o: [0, y + 2, -3.4], i: 0.1, opt: { soft: 0.4, shade: 0.04 - i * 0.03 } }));
m.box('mantle', 'core', [-1, 20.6, -5], [2, 2, 1], 'gem', { r: [0, 0, 45], o: [0, 21.6, -4.5], i: 0, opt: { glow: 1 } });
m.box('mantle', 'right_collar', [2, 22.8, -3], [5, 2, 6], 'beak', { r: [0, 0, -14], o: [2, 24, 0], i: 0.25, opt: { shade: -0.3 } });
[[21.4, 6], [17.6, 5], [14, 4]].forEach(([y, w], i) => m.box('mantle', `scute_${i + 1}`, [-w / 2, y - 2, 3], [w, 4, 1], 'beak', { r: [12, 0, 0], o: [0, y + 2, 3.4], i: 0.2, opt: { shade: -0.3 } }));
m.bone('belt', 'body', [0, 12.6, 0]);
m.box('belt', 'belt', [-4, 11.4, -2], [8, 2, 4], 'scales', { i: 1.3, opt: { soft: 0.4, shade: -0.16 } });
m.bone('right_fauld', 'belt', [4.6, 12.6, 0]);
m.plate('right_fauld', 'right_fauld_fin', [4.9, 7.4, -2.5], [1, 5, 5], 'skin', { r: [0, 0, 16], o: [5.2, 12.6, 0], opt: { flow: 'down', shade: 0.04 } });
m.plate('right_fauld', 'right_fauld_spine', [5.1, 6.6, -0.5], [1, 6, 1], 'beak', { r: [0, 0, 16], o: [5.2, 12.6, 0], i: 0.12, opt: { flow: 'down', shade: -0.2, tip: 1 } });

// ── Las cuatro de la espalda ─────────────────────────────────────────────────
// El primer tramo sale hacia fuera y hacia atrás; luego suben y se vienen hacia delante. El último rumbo, el de la cabeza.
const NECKS = {
    a: { at: [2.4, 21.6, 3], len: 6, rest: [[28, 116], [72, 98], [76, 62], [28, 28], [-6, 12]] },
    b: { at: [-2.4, 21.6, 3], len: 6, rest: [[14, -112], [52, -102], [78, -70], [30, -36], [0, -20]] },
    c: { at: [2.8, 15.6, 3], len: 5, rest: [[-10, 108], [6, 88], [30, 46], [8, 18], [-12, 8]] },
    d: { at: [-2.8, 15.6, 3], len: 4, rest: [[0, -108], [24, -90], [36, -48], [-4, -18], [-10, -10]], young: true },
};
for (const [k, n] of Object.entries(NECKS)) {
    const [x, y] = n.at, hue = n.young ? 0.12 : 0, up = k < 'c';
    const neck = s.build(m, { name: 'neck_' + k, parent: 'mantle', from: n.at, sign: -1, len: n.len, rest: n.rest.slice(0, -1), draw: (i, bone, [, , z], L) => {
        const t = up ? [4, 4, 3, 3][i] : [4, 3, 3, 3][i];
        m.box(bone, bone, [x - t / 2, y - t / 2, z - L - 1], [t, t, L + 2], 'scale', { i: i % 2 ? 0 : 0.1, sheet: 'neck_' + k, opt: HIDE(-0.3 + hue + i * 0.03) });
        m.plate(bone, bone + '_fin', [x - 0.5, y + t / 2 - 0.6, z - L], [1, up ? 3 : 2, L], 'skin', { r: [8, 0, 0], o: [x, y + t / 2, z - L], sheet: 'neck_' + k, opt: { flow: 'z', shade: 0.1 - (i % 2) * 0.1 } });
    } });
    const z = neck.end[2], head = 'head_' + k, turn = s.angles(-1, n.rest)[4].map(v => Math.round(v * 1000) / 1000);
    const box = (name, from, size, mat, o = {}) => m.box(head, `${name}_${k}`, [x + from[0], y + from[1], z + from[2]], size, mat, { ...o, o: o.o && [x + o.o[0], y + o.o[1], z + o.o[2]] });
    m.bone(head, neck.last, neck.end, turn);
    box('skull', [-2, -1.4, -4], [4, 3, 5], 'scale', { i: n.young ? 0 : 0.15, opt: HIDE(-0.04 + hue * 0.5) });
    box('snout', [-1.5, -1.2, -7.4], [3, 2, 4], 'scale', { r: [-6, 0, 0], o: [0, 0.6, -3.6], i: 0.05, opt: HIDE(0.04 + hue * 0.5) });
    for (const e of [1, -1]) {
        const j = e > 0 ? 1 : 2;
        box(`glint_${j}`, [e * 2 - 0.5, 0.1, -3.4], [1, 1, 2], 'gem', { i: 0, opt: { glow: 1 } });
        box(`tooth_${j}`, [e - 0.5, -3.2, -7], [1, 2, 1], 'beak', { r: [-6, 0, 0], o: [0, 0.6, -3.6], i: -0.05, opt: { shade: 0.34, tip: 1, flow: 'down' } });
        m.plate(head, `crest_${k}_${j}`, [x + e * 2 - 0.5, y - 1.4, z - 1], [1, 4, 4], 'skin', { r: [-16, e * 42, 0], o: [x + e * 2, y + 0.4, z - 1], opt: { flow: 'z', shade: 0.14 } });
    }
    m.bone('jaw_' + k, head, [x, y - 1.2, z - 1.2]);
    m.box('jaw_' + k, 'jaw_' + k, [x - 1.5, y - 2.4, z - 7], [3, 1, 6], 'scales', { r: [3, 0, 0], o: [x, y - 1.6, z - 1.2], i: 0.1, opt: { soft: 0.4, shade: hue } });
}

// ── Cola de tritón ───────────────────────────────────────────────────────────
const TAIL = [[-36, 0], [-30, 10], [-10, 18], [8, 4], [20, -16]];
const tail = s.build(m, { name: 'tail', parent: 'belt', from: [0, 12.6, 2.6], sign: 1, len: 5, rest: TAIL, draw: (i, bone, [, y, z], L) => {
    const t = [4, 4, 3, 3, 2][i];
    m.box(bone, bone, [-t / 2, y - t / 2, z - 1.2], [t, t, L + 2], 'scale', { i: i % 2 ? 0 : 0.1, sheet: 'tail', opt: HIDE(-0.32) });
    m.plate(bone, bone + '_sail', [-0.5, y + t / 2 - 0.5, z - 0.4], [1, [2, 3, 5, 5, 4][i], L + 1], 'skin', { r: [-7, 0, 0], o: [0, y + t / 2, z], sheet: 'tail', opt: { flow: 'z', shade: 0.1 - (i % 2) * 0.1 } });
    if (i > 1) m.plate(bone, bone + '_keel', [-0.5, y - t / 2 - 1.4, z - 0.4], [1, 2, L + 1], 'skin', { r: [5, 0, 0], o: [0, y - t / 2, z], sheet: 'tail', opt: { flow: 'z', shade: 0 } });
} });

// ── Brazos: tejas en el hombro, aleta en el antebrazo y dos colmillos en los nudillos ─
m.bone('right_pauldron', 'right_arm', [6, 23, 0]);
m.box('right_pauldron', 'right_sleeve', [4, 16, -2], [4, 8, 4], 'scale', { i: 1.15, opt: HIDE(-0.42) });
[[8.6, 19.4, 5, 16], [8.4, 21.8, 4, 34]].forEach(([x, y, h, out], i) => m.box('right_pauldron', `right_plate_${i + 1}`, [x, y, -2.5], [1, h, 5], 'beak', { r: [0, 0, out], o: [x, y + h, 0], i: 0.35, opt: { shade: -0.26 + i * 0.06 } }));
m.bone('right_gauntlet', 'right_arm', [6, 15, 0]);
m.box('right_gauntlet', 'right_bracer', [4, 10.6, -2], [4, 5, 4], 'scale', { i: 1.2, opt: HIDE(-0.12) });
m.box('right_gauntlet', 'right_cuff', [4, 15, -2], [4, 1, 4], 'beak', { i: 1.45, opt: { shade: -0.3 } });
m.bone('right_fin', 'right_gauntlet', [6, 14.6, 3.2]);
[[-26, 7, 5], [-52, 6, 4]].forEach(([back, len, h], i) => m.plate('right_fin', `right_fin_${i + 1}`, [5.5, 14.6 - h / 2, 3], [1, h, len], 'skin', { r: [back, 0, 0], o: [6, 14.6, 3], opt: { flow: 'z', shade: 0.12 - i * 0.1 } }));
m.plate('right_fin', 'right_fin_spine', [5.5, 14.1, 3], [1, 1, 8], 'beak', { r: [-38, 0, 0], o: [6, 14.6, 3], i: 0.14, opt: { shade: -0.2, tip: 1 } });
for (const k of [1, -1]) m.box('right_gauntlet', `right_knuckle_fang_${k > 0 ? 1 : 2}`, [6 + k * 1.5 - 0.5, 5.2, -4], [1, 6, 1], 'beak', { r: [-8, 0, 0], o: [6, 11, -3.4], i: 0.2, opt: { shade: 0.3, tip: 1, flow: 'down' } });
m.box('right_gauntlet', 'right_gum', [4, 9.8, -4.3], [4, 2, 1], 'scale', { i: 0.25, opt: HIDE(0.02) });

// ── Piernas: piel, aleta en la pantorrilla y pie palmeado ────────────────────
m.bone('right_greave', 'right_leg', [2.3, 6, 0]);
m.box('right_greave', 'right_thigh', [1.1, 7.4, -2], [3, 4, 4], 'scale', { i: 1.12, opt: HIDE(-0.42, { inner: 1 }) });
m.box('right_greave', 'right_shin', [1.1, 3.2, -2], [3, 5, 4], 'scale', { i: 1.18, opt: HIDE(-0.22, { inner: 1 }) });
m.box('right_greave', 'right_knee', [1.3, 6.8, -4.2], [3, 3, 1], 'beak', { r: [-10, 0, 0], o: [2.8, 9.8, -3.6], i: 0.15, opt: { shade: -0.3 } });
m.plate('right_greave', 'right_calf_fin', [2.4, 3, 2.8], [1, 5, 4], 'skin', { r: [-16, 0, 0], o: [2.9, 5, 3], opt: { flow: 'z', shade: 0.1 } });
m.box('right_greave', 'right_foot', [1.15, 1.2, -2.6], [3, 1, 5], 'scale', { i: 1.18, opt: HIDE(-0.12, { inner: 1 }) });
m.plate('right_greave', 'right_foot_web', [-0.1, 0.4, -6.6], [6, 1, 4], 'skin', { i: -0.05, opt: { flow: 'z', shade: 0.06 } });
for (let i = 0; i < 3; i++) m.box('right_greave', `right_toe_${i + 1}`, [0.4 + i * 1.9, 0.3, -7.4], [1, 1, 5], 'beak', { r: [0, 8 - i * 8, 0], o: [2.8, 1, -3], i: 0.2, opt: { shade: -0.14, tip: 1 } });

m.mirror();
m.locator('head', 'parte_eye', [0, 30, -5.6]);
m.locator('body', 'parte_core', [0, 21, -5]);

// ── Cómo se mueven. El cuerpo lo mueve el juego: aquí, solo lo que cuelga de él ──
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const ALL = Object.keys(NECKS), REST = Object.fromEntries(ALL.map(k => [k, NECKS[k].rest])), PHASE = { a: 0, b: 0.45, c: 0.7, d: 0.25 }, TAILS = s.names('tail', 5), TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), { mix } = s;
const names = k => [...s.names('neck_' + k, 4), 'head_' + k], every = f => Object.assign({}, ...ALL.map(f));
const jaw = (k, ...list) => ({ ['jaw_' + k]: { rotation: keys(...list.map(([t, a, e]) => [Math.round(t * 1000) / 1000, -a, 0, 0, e])) } });
const frill = (...list) => both({ right_frill: { rotation: keys(...list.map(([t, a, e]) => [t, 0, 26 * a, 0, e])) } });
const fins = (L, amp, turns, open = 0) => both({ right_fin: { rotation: wave(L, [amp, 0, 0], { turns, base: [-open, 0, 0] }) }, right_fauld: { rotation: wave(L, [amp, 0, amp * 0.6], { turns, phase: 0.2, base: [0, 0, open * 0.4] }) } });
const lash = (L, amp, turns, rest = TAIL) => s.flow(TAILS, 1, TAIL, L, t => rest.map(([e, a], i) => [e + amp * 0.4 * sin(turns * t / L - i * 0.14 + 0.25), a + amp * (0.5 + i * 0.14) * sin(turns * t / L - i * 0.14)]), { turns, each: 10 });
const OUT = { a: [[42, 82], [46, 36], [6, -6], [-10, -14], [-12, -12]], b: [[42, -82], [46, -36], [6, 6], [-10, 14], [-12, 12]], c: [[0, 96], [14, 40], [10, -4], [2, -18], [-2, -14]], d: [[0, -96], [14, -40], [10, 4], [2, 18], [-2, 14]] };
const COIL = { a: [[40, 128], [96, 100], [70, 30], [-4, 0], [-10, 0]], b: [[40, -128], [96, -100], [70, -30], [-4, 0], [-10, 0]], c: [[-4, 124], [40, 110], [60, 44], [-6, 6], [-8, 0]], d: [[-4, -124], [40, -110], [60, -44], [-6, -6], [-8, 0]] };
const FAN = { a: [[46, 100], [62, 80], [54, 62], [40, 48], [22, 36]], b: [[46, -100], [62, -80], [54, -62], [40, -48], [22, -36]], c: [[-2, 100], [10, 86], [20, 72], [24, 58], [14, 44]], d: [[-2, -100], [10, -86], [20, -72], [24, -58], [14, -44]] };

{
    const L = 4, AIM = -38, look = t => { const v = ramp(t, 2.3, 2.42) * (1 - ramp(t, 3.1, 3.6)); return v * v * (3 - 2 * v); };
    add('idle', L, true, {
        ...every(k => s.flow(names(k), -1, REST[k], L, t => REST[k].map(([e, a], i) => {
            const f = look(t), y = a + (4 + i * 3) * sin(t / L - i * 0.1 + PHASE[k]) + (i === 4 ? 16 * sin(2 * t / L + PHASE[k]) : 0);
            return [e + 5 * sin(2 * t / L - i * 0.12 + PHASE[k]) * (1 - f), y + ((i < 3 ? a : i === 3 ? (a + AIM) / 2 : AIM) - y) * f];
        }), { each: 32 })),
        ...jaw('a', [0, 0], [0.8, 0], [1.1, 20, 'easeInOutSine'], [1.5, 0, 'easeInOutSine'], [L, 0]), ...jaw('b', [0, 0], [2.4, 0], [2.52, 22, 'easeOutQuad'], [3, 18], [3.2, 0, 'easeInOutSine'], [L, 0]), ...jaw('c', [0, 6], [2, 14, 'easeInOutSine'], [L, 6, 'easeInOutSine']), ...jaw('d', [0, 0], [2.36, 0], [2.46, 26, 'easeOutQuad'], [3.1, 22], [3.3, 0, 'easeInOutSine'], [L, 0]),
        ...frill([0, 0], [2.3, 0], [2.42, 0.8, 'easeOutBack'], [3.1, 0.7], [3.6, 0, 'easeInOutSine'], [L, 0]), ...fins(L, 2, 2), ...lash(L, 12, 1),
    });
}
add('walk', 0.8, true, { ...every(k => s.flow(names(k), -1, REST[k], 0.8, t => REST[k].map(([e, a], i) => [e + 6 * sin(t / 0.8 - i * 0.1 + PHASE[k]), a + (3 + i) * sin(t / 0.8 - i * 0.12 + PHASE[k] + 0.25)]), { each: 12 })), ...every(k => jaw(k, [0, 0], [0.8, 0])), ...frill([0, -0.2], [0.8, -0.2]), ...fins(0.8, 5, 2, 6), ...lash(0.8, 15, 1) });
add('air', 0.8, true, { ...every(k => s.flow(names(k), -1, REST[k], 0.8, t => FAN[k].map(([e, a], i) => [e + 7 * sin(t / 0.8 - i * 0.12 + PHASE[k]), a + 4 * sin(t / 0.8 - i * 0.12 + PHASE[k] + 0.25)]), { each: 12 })), ...every(k => jaw(k, [0, 20], [0.8, 20])), ...frill([0, 0.7], [0.4, 0.9, 'easeInOutSine'], [0.8, 0.7, 'easeInOutSine']), ...fins(0.8, 5, 1, 24), ...lash(0.8, 14, 1, TAIL.map((_, i) => [i ? -4 : -16, 0])) });
{ // muerden de dos en dos, en cruz: a y d, b y c
    const L = 0.3, on = k => {
        const h = k === 'a' || k === 'd' ? 0 : 0.15, at = (t, v, e) => [(t + h) % L, v, e], list = [at(0, COIL[k], 'easeInOutSine'), at(0.06, OUT[k], 'easeInQuad'), at(0.1, OUT[k]), at(0.2, COIL[k], 'easeOutQuad')], mouth = [at(0, 40, 'easeInOutSine'), at(0.06, 36), at(0.08, 0, 'easeInQuad'), at(0.14, 0), at(0.24, 34, 'easeInOutSine')];
        const loop = (l, mid) => { const o = l.sort((p, q) => p[0] - q[0]); if (o[0][0] > 0) o.unshift([0, mid]); return [...o.filter(v => v[0] < L - 0.001), [L, o[0][1], 'easeInOutSine']]; };
        return { ...s.poses(names(k), -1, REST[k], loop(list, h ? mix(OUT[k], COIL[k], 0.7) : COIL[k])), ...jaw(k, ...loop(mouth, 0)) };
    };
    add('rush', L, true, { ...every(on), ...frill([0, 0.9], [0.15, 0.7, 'easeInOutSine'], [L, 0.9, 'easeInOutSine']), ...fins(L, 5, 1, 18), ...lash(L, 16, 1) });
}

// ── La transformación. Los seis huesos del jugador son su postura: el juego se la pone a él ─
// En el segundo 1 las cinco (animación fuse de hidra) te muerden: te abres en cruz, te doblas, y las cuatro te van saliendo de la espalda, de una en una.
{
    const L = 2, HIT = 1.0, UP = 1.56, pop = (at, over = 1.12) => keys([0, 0, 0, 0], [at, 0, 0, 0], [at + 0.12, over, over, over, 'easeOutCubic'], [at + 0.28, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
    const SPROUT = { c: 1.14, b: 1.23, d: 1.32, a: 1.41 }, jerk = [];
    Object.values(SPROUT).forEach((t, i) => jerk.push([t, -26 - i * 2, i % 2 ? 9 : -9, i % 2 ? 4 : -4, 'easeInOutSine'], [t + 0.045, -18, i % 2 ? -7 : 7, 0, 'easeOutQuad']));
    const grow = k => {
        const t = SPROUT[k], out = s.poses(names(k), -1, REST[k], [[0, COIL[k]], [t, COIL[k]], [t + 0.12, mix(COIL[k], FAN[k], 1.1), 'easeOutQuad'], [1.5, COIL[k], 'easeInOutSine'], [UP + 0.06, FAN[k], 'easeOutBack'], [1.78, FAN[k].map(([e, a], i) => [e + (i - 1) * 3, a])], [L, REST[k], 'easeInOutSine']]);
        out[`neck_${k}_1`].scale = pop(t, 1.15);
        return { ...out, ...jaw(k, [0, 0], [t, 0], [t + 0.1, 40, 'easeOutQuad'], [1.5, 6, 'easeInOutSine'], [UP + 0.04, 44, 'easeOutQuad'], [1.76, 38], [1.9, 0, 'easeInOutSine'], [L, 0]) };
    };
    add('fuse', L, 'hold', {
        root: { position: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.05, 0, 0, -1.4, 'easeOutQuad'], [1.14, 0, -1.6, 0, 'easeInOutSine'], [1.48, 0, -2, 0], [UP, 0, 1.2, 0, 'easeOutBack'], [1.78, 0, 0.4, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        body: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.05, 10, 0, 0, 'easeOutQuad'], ...jerk, [1.5, -32, 0, 0, 'easeInOutSine'], [UP, 14, 0, 0, 'easeOutBack'], [1.78, 10, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [HIT + 0.05, 24, 0, 0, 'easeOutQuad'], [1.14, -20, 0, 0, 'easeInOutSine'], [1.5, -26, 0, 0], [UP, 18, 0, 0, 'easeOutBack'], [1.78, 14, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 8], [HIT + 0.05, 0, 0, 84, 'easeOutQuad'], [1.16, 40, 0, 14, 'easeInOutSine'], [1.5, 52, 0, 4], [UP, -20, 0, 66, 'easeOutBack'], [1.78, -14, 0, 58], [L, 0, 0, 0, 'easeInOutSine']) },
            right_leg: { rotation: keys([0, 0, 0, 0], [0.9, 0, 0, 0], [HIT + 0.05, 0, 0, 14, 'easeOutQuad'], [1.16, 8, 0, 8, 'easeInOutSine'], [1.5, 10, 0, 8], [UP, 0, 0, 11, 'easeOutBack'], [1.78, 0, 0, 10], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
        ...every(grow),
        hood: { scale: pop(HIT, 1.12) }, mantle: { scale: pop(HIT + 0.04) }, belt: { scale: pop(HIT + 0.1) },
        ...frill([0, -1.4], [1.46, -1.4], [UP + 0.04, 1.2, 'easeOutBack'], [1.78, 1], [L, 0, 'easeInOutSine']),
        ...s.poses(TAILS, 1, TAIL, [[0, TAIL], [1.2, TAIL.map(([e, a], i) => [e, a - 20 - i * 8])], [1.5, TAIL.map(([e, a], i) => [e - 6, a + 20 + i * 8]), 'easeInOutSine'], [UP + 0.08, TAIL.map(([e], i) => [e * 0.3 + 10 + i * 6, 0]), 'easeOutBack'], [1.8, TAIL.map(([e], i) => [e * 0.4 + 8 + i * 5, 0])], [L, TAIL, 'easeInOutSine']]),
        ...both({
            right_gauntlet: { scale: pop(HIT + 0.02, 1.14) }, right_pauldron: { scale: pop(HIT + 0.12, 1.08) }, right_greave: { scale: pop(HIT + 0.04, 1.12) },
            right_fin: { rotation: keys([0, 30, 0, 0], [1.5, 30, 0, 0], [UP + 0.06, -26, 0, 0, 'easeOutBack'], [1.78, -20, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        }),
    });
}

const used = m.pack([/^(hood|.*_frill)$/, /^(mantle|belt|.*_fauld)$/, /^(neck|head|jaw)_a/, /^(neck|head|jaw)_b/, /^(neck|head|jaw)_c/, /^(neck|head|jaw)_d/, /^tail/, /right_(pauldron|gauntlet|fin|greave)/, /left_(pauldron|gauntlet|fin|greave)/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
