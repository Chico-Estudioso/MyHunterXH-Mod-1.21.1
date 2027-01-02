// El pájaro de la Tinta viva: una golondrina grande como para llevar a alguien. Son cinco brochazos: el cuerpo, las dos alas en hoz y la cola en horquilla. Encima se va sentado, así que por arriba es ancho y liso.
'use strict';
const { Model } = require('./taller'), T = require('./tinta'), { wave } = require('./taller'), { keys, ramp, both } = require('./gestos'), F = require('./flauta');
const m = new Model('ink_bird', [160, 128]);
m.paint = T.PAINT;
const { stroke, blob, eye, drip } = T.of(m);
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, 11, 0]);
// ── El cuerpo, de la garganta a la rabadilla ─
const under = { rough: 1, zones: [{ paint: 'pale', under: [[-14, 10.6], [-4, 9.8], [6, 10.4], [14, 12]] }] };
blob('body', 'breast', [0, 11.2, -3.8], [10, 9, 10], { ...under, paint: 'ink', shade: 0.08 });
blob('body', 'shoulders', [0, 13.6, -5.2], [12, 4, 8], { paint: 'ink', shade: 0.12 });
blob('body', 'belly', [0, 11.2, 3.4], [8, 7, 8], { ...under, paint: 'ink', shade: 0.06 });
blob('body', 'rump', [0, 11.8, 9.4], [6, 5, 6], { ...under, paint: 'ink', shade: 0.05, r: [6, 0, 0] });
stroke('body', 'spine', [0, 15.9, -8.6], [0, 15, 9], 7, 1, { paint: 'wash', shade: -0.42, dry: 1, from: 0.6 }); // donde se sienta quien va encima
stroke('body', 'right_side', [4.4, 13, -8], [3.4, 12.4, 13], 1, 4, { dry: 1, from: 0.5 });
m.bone('head', 'body', [0, 12.4, -9]);
blob('head', 'nape', [0, 12.8, -9.4], [8, 7, 4], { paint: 'ink', shade: 0.06, sheet: 'head' });
blob('head', 'skull', [0, 13.2, -12.8], [8, 8, 6], { paint: 'ink', shade: 0.1, sheet: 'head' });
blob('head', 'throat', [0, 10.4, -13], [6, 4, 6], { paint: 'pale', sheet: 'head' });
blob('head', 'bib', [0, 9.6, -10.6], [6, 2, 4], { paint: 'wash', shade: -0.1, sheet: 'head', r: [-16, 0, 0] });
stroke('head', 'beak', [0, 12.7, -15.2], [0, 12, -18.6], 4, 2, { paint: 'ink', shade: 0.16, sheet: 'head' });
stroke('head', 'beak_tip', [0, 12.2, -18], [0, 11.6, -20.4], 2, 1, { sheet: 'head', shade: 0.1 });
m.bone('jaw', 'head', [0, 11.4, -15.6]);
stroke('jaw', 'beak_low', [0, 11.3, -15.2], [0, 11, -18.6], 3, 1, { paint: 'wash', shade: -0.3, sheet: 'head' });
eye('head', 'right_eye', [4, 13.8, -14], [0.9, 1.8, 2.2]);
stroke('head', 'right_brow', [4.2, 15.6, -15.8], [4.4, 14.8, -8], 1, 2, { sheet: 'head', dry: 1, from: 0.55 });
stroke('head', 'crest', [0, 17.3, -14.6], [0, 18.6, -7], 3, 1, { sheet: 'head', dry: 1, from: 0.35 });

// ── Las alas: una hoz. El canto de delante es un trazo gordo; de él salen las plumas, que se secan hacia atrás ─
const Y = 13.4;
m.bone('right_wing', 'body', [4, Y, -5], [0, 12, 0]);
stroke('right_wing', 'right_wing_edge', [2.4, Y, -5.4], [15.4, Y, -5.4], 3, 2, { sheet: 'wing' });
m.bone('right_wing_mid', 'right_wing', [14, Y, -5.4], [0, -20, 0]);
stroke('right_wing_mid', 'right_wing_mid_edge', [13, Y, -5.4], [28, Y, -5.4], 3, 2, { sheet: 'wing', shade: 0.03, i: -0.06 });
m.bone('right_wing_tip', 'right_wing_mid', [27, Y, -5.4], [0, -28, 0]);
stroke('right_wing_tip', 'right_wing_tip_edge', [26, Y, -5.4], [43, Y, -3.4], 3, 1, { sheet: 'wing', dry: 1, from: 0.6 });
const feather = (bone, n, x, out, len, paint, dy) => stroke(bone, `${bone}_feather_${n}`, [x, Y - 0.35 - dy, -5], [x + out, Y - 0.8 - dy, -5 + len], 4, 1, { sheet: 'wing', paint, shade: paint === 'ink' ? 0.06 : -0.04, dry: 1, from: 0.45 });
[[5.4, 0.2, 13, 'wash'], [8.4, 0.9, 13, 'ink'], [11.4, 1.6, 13, 'wash'], [14, 2.4, 12, 'ink']].forEach(([x, out, len, p], i) => feather('right_wing', i + 1, x, out, len, p, (i % 2) * 0.2));
[[16, 1.4, 12, 'wash'], [19, 2.6, 12, 'ink'], [22, 4, 12, 'wash'], [25, 5.4, 12, 'ink']].forEach(([x, out, len, p], i) => feather('right_wing_mid', i + 1, x, out, len, p, (i % 2) * 0.2));
[[28, 5, 12, 'wash'], [31, 8, 11, 'ink'], [34.5, 10, 8, 'wash']].forEach(([x, out, len, p], i) => feather('right_wing_tip', i + 1, x, out, len, p, (i % 2) * 0.2));

// ── La cola: dos trazos largos que se abren ─
m.bone('tail', 'body', [0, 12, 11]);
blob('tail', 'tail_root', [0, 12, 12.6], [5, 2, 5], { paint: 'ink', shade: 0.05 });
stroke('tail', 'tail_mid', [0, 12, 13], [0, 11.8, 21], 4, 1, { paint: 'wash', dry: 1, from: 0.4 });
m.bone('right_fork', 'tail', [1.4, 12, 13.6], [0, 15, 0]);
stroke('right_fork', 'right_fork', [1.5, 12.2, 12.6], [1.5, 12.2, 24], 3, 1, { shade: 0.03 });
m.bone('right_fork_tip', 'right_fork', [1.5, 12.2, 23.4], [0, 9, 0]);
stroke('right_fork_tip', 'right_fork_tip', [1.5, 12.2, 22.6], [1.5, 12.2, 36], 2, 1, { shade: 0.02, dry: 1, from: 0.35 });
// Las patas, encogidas bajo la panza
stroke('body', 'right_foot', [2, 8, 3], [2, 7.2, 8.4], 2, 1, { paint: 'wash', shade: -0.2, sheet: 'head', dry: 1, from: 0.4 });
m.mirror();
drip('body', 1, [0.6, 7.6, -1]); drip('right_wing_mid', 2, [20, Y - 1, -4]); drip('left_wing_mid', 3, [-24, Y - 1, -4]);
m.pack([/body/, /wing/, /head/, /small/, /./]);

// ── Cómo se mueve ─
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; }, { sample, ease } = F.moves(m), TAU = 2 * Math.PI;
// Un aletazo: el hombro manda, el codo llega después y la punta, la última. Así la hoz se dobla hacia abajo al subir y hacia arriba al bajar
const beat = (L, { up = 34, down = 26, lag = 0.09, curl = 1 } = {}) => {
    const shape = u => { const v = ((u % 1) + 1) % 1; return v < 0.42 ? Math.cos(Math.PI * v / 0.42) : -Math.cos(Math.PI * (v - 0.42) / 0.58); }; // baja deprisa y sube despacio
    const mid = (up - down) / 2, half = (up + down) / 2;
    return both({
        right_wing: { rotation: sample(L, t => [6 * shape(t / L + 0.2), 5 * shape(t / L), mid + half * shape(t / L)], 0.3) },
        right_wing_mid: { rotation: sample(L, t => [4 * shape(t / L - lag + 0.2), 6 * shape(t / L - lag), curl * (-4 + 20 * shape(t / L - lag * 1.6))], 0.3) },
        right_wing_tip: { rotation: sample(L, t => [0, 8 * shape(t / L - lag * 2), curl * (-2 + 26 * shape(t / L - lag * 2.8))], 0.3) },
    });
};
const fork = (L, amp, turns) => Object.fromEntries(['right', 'left'].flatMap((s, i) => [[`${s}_fork`, { rotation: wave(L, [amp, (i ? -1 : 1) * amp * 0.5, 0], { turns, phase: 0.3 }) }], [`${s}_fork_tip`, { rotation: wave(L, [amp * 1.6, (i ? -1 : 1) * amp, 0], { turns, phase: 0.45 }) }]]));
const rain = (L, fall) => T.drips(L, 3, fall);
add('fly', 0.8, true, {
    body: { position: sample(0.8, t => [0, 1.1 * Math.cos(TAU * (t / 0.8 - 0.55)), 0], 0.04), rotation: wave(0.8, [2.4, 0, 0], { turns: 1, phase: 0.3 }) },
    head: { rotation: wave(0.8, [-3, 0, 0], { turns: 1, phase: 0.3, base: [2, 0, 0] }) }, ...beat(0.8), tail: { rotation: wave(0.8, [6, 0, 0], { turns: 1, phase: 0.5 }) }, ...fork(0.8, 5, 1), ...rain(0.8, 9),
});
add('glide', 3, true, {
    body: { position: wave(3, [0, 0.5, 0], { turns: 1 }), rotation: wave(3, [1, 0, 4], { turns: 1 }) }, head: { rotation: wave(3, [-1, 5, -4], { turns: 1 }) },
    ...both({ right_wing: { rotation: wave(3, [1, 0, 2.5], { turns: 2, base: [0, 0, 9] }) }, right_wing_mid: { rotation: wave(3, [0, 0, 3], { turns: 2, phase: 0.12, base: [0, 0, -6] }) }, right_wing_tip: { rotation: wave(3, [0, 3, 5], { turns: 4, phase: 0.2, base: [0, 0, 8] }) } }),
    tail: { rotation: wave(3, [2, 0, 5], { turns: 1, phase: 0.2 }) }, ...fork(3, 3, 3), ...rain(3, 9),
});
{ // Nace de un trazo: las alas juntas arriba, como una raya de pie, y se abren de un solo golpe, que es el que levanta a quien lleva
    const L = 1.0;
    add('born', L, false, {
        root: { scale: keys([0, 0.1, 0.12, 0.5], [0.12, 0.3, 0.4, 1.3, 'easeOutQuad'], [0.3, 1.06, 1.06, 1.06, 'easeInOutSine'], [0.44, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]), position: keys([0, 0, 4, 0], [0.3, 0, -2, 0, 'easeInOutSine'], [0.5, 0, 2.4, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        body: { rotation: keys([0, 0, 0, 0], [0.26, 16, 0, 0, 'easeOutQuad'], [0.5, -6, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, head: { rotation: keys([0, -20, 0, 0], [0.26, -12, 0, 0], [0.5, 10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, jaw: { rotation: keys([0, 0, 0, 0], [0.3, 0, 0, 0], [0.42, -24, 0, 0, 'easeOutQuad'], [0.7, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        ...both({
            right_wing: { rotation: keys([0, 0, 0, 82], [0.28, 0, -4, 74], [0.46, 6, 8, -34, 'easeInOutCubic'], [0.72, -4, 0, 24, 'easeInOutSine'], [L, 0, 0, 9, 'easeInOutSine']) },
            right_wing_mid: { rotation: keys([0, 0, 0, 6], [0.3, 0, 0, 10], [0.5, 0, 8, 22, 'easeInOutCubic'], [0.76, 0, 0, -18, 'easeInOutSine'], [L, 0, 0, -6, 'easeInOutSine']) },
            right_wing_tip: { rotation: keys([0, 0, 0, 4], [0.32, 0, 0, 14], [0.54, 0, 10, 30, 'easeInOutCubic'], [0.8, 0, 0, -22, 'easeInOutSine'], [L, 0, 0, 8, 'easeInOutSine']) },
            right_fork: { rotation: keys([0, 0, -14, 0], [0.34, 0, -14, 0], [0.5, 0, 12, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }), tail: { rotation: keys([0, 0, 0, 0], [0.46, -18, 0, 0, 'easeInOutSine'], [0.74, 10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, ...rain(L, 9),
    });
}
{ // Se corre: las alas se descuelgan, todo él se estira hacia abajo y se queda en hilos
    const L = 0.9;
    add('gone', L, false, {
        root: { scale: keys([0, 1, 1, 1], [0.2, 1.02, 0.96, 1.02, 'easeInOutSine'], [0.56, 0.72, 1.3, 0.78, 'easeInQuad'], [0.8, 0.14, 1.9, 0.16, 'easeInQuad'], [L, 0.004, 0.004, 0.004]), position: keys([0, 0, 0, 0], [0.3, 0, 0, 0], [L, 0, -9, 0, 'easeInQuad']) },
        ...both({
            right_wing: { rotation: keys([0, 0, 0, 9], [0.16, 0, 0, 26, 'easeOutQuad'], [0.6, 0, -10, -52, 'easeInQuad'], [L, 0, -10, -64]) }, right_wing_mid: { rotation: keys([0, 0, 0, -6], [0.2, 0, 0, 4, 'easeOutQuad'], [0.64, 0, 0, -30, 'easeInQuad'], [L, 0, 0, -32]) },
            right_wing_tip: { rotation: keys([0, 0, 0, 8], [0.24, 0, 0, 10], [0.68, 0, 0, -30, 'easeInQuad'], [L, 0, 0, -32]) }, right_fork: { rotation: keys([0, 0, 0, 0], [0.6, 20, -10, 0, 'easeInQuad'], [L, 30, -12, 0]) },
        }), head: { rotation: keys([0, 0, 0, 0], [0.18, 16, 0, 0, 'easeOutQuad'], [0.6, -46, 0, 0, 'easeInQuad'], [L, -60, 0, 0]) }, tail: { rotation: keys([0, 0, 0, 0], [0.6, 34, 0, 0, 'easeInQuad'], [L, 46, 0, 0]) }, ...rain(L, 9),
    });
}
m.save(process.argv[2]);
