// El ratón de la Tinta viva: una gota con patas. Gorda por detrás y en punta por delante, dos orejas de un toque de pincel y la cola, que es lo que se alarga cuando se levanta la brocha.
// Hecho al doble: 32 píxeles son un bloque. Se dibuja a la mitad.
'use strict';
const { Model } = require('./taller'), T = require('./tinta'), { wave } = require('./taller'), { keys, ramp, both } = require('./gestos'), F = require('./flauta');
const m = new Model('ink_mouse', [96, 64]);
m.detail = 1; m.paint = T.PAINT;
const { stroke, blob, eye, drip } = T.of(m), R = T.R;
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, 5, 1]);
// La gota
blob('body', 'belly', [0, 5.4, 3.4], [8, 8, 7], { paint: 'ink', shade: 0.06 });
blob('body', 'belly_wide', [0, 5, 3.2], [9, 6, 6], { paint: 'ink', shade: 0.03 });
blob('body', 'rump', [0, 5.4, 6.6], [6, 6, 3], { paint: 'ink', shade: 0.02 });
blob('body', 'chest', [0, 4.9, -1], [7, 6, 4], { paint: 'ink', shade: 0.08 });
blob('body', 'shine', [1.6, 8.8, 2.2], [3, 1, 4], { paint: 'wash', shade: 0.1 }); // donde la tinta está mojada
m.bone('head', 'body', [0, 5, -2.6]);
blob('head', 'skull', [0, 5.2, -4.2], [6, 5, 4], { paint: 'ink', shade: 0.1, sheet: 'head' });
blob('head', 'snout', [0, 4.5, -7], [4, 3, 3], { paint: 'wash', sheet: 'head' });
blob('head', 'nose', [0, 4.9, -8.8], [2, 2, 1], { paint: 'pale', shade: 0.1, sheet: 'head' });
m.bone('right_ear', 'head', [2.2, 7.2, -3.4], [-12, -18, -24]);
blob('right_ear', 'right_ear', [2.8, 9.4, -3.4], [5, 5, 1], { paint: 'ink', shade: 0.06, sheet: 'head' });
blob('right_ear', 'right_ear_in', [2.8, 9.3, -4], [3, 3, 1], { paint: 'pale', sheet: 'head' });
eye('head', 'right_eye', [2.7, 6, -5.9], [1.2, 1.4, 1]);
stroke('head', 'right_whisker', [1.6, 4.6, -7.6], [6, 5.4, -6.4], 1, 1, { sheet: 'head', dry: 1, from: 0.4 });
// Las patas: cuatro toques
for (const [n, x, z] of [['front', 2.2, -1.6], ['back', 2.8, 4.4]]) {
    m.bone(`${n}_right_leg`, 'body', [x, 3, z]);
    blob(`${n}_right_leg`, `${n}_right_leg`, [x, 1.9, z], [2, 3, 2], { paint: 'wash', sheet: 'small' });
    blob(`${n}_right_leg`, `${n}_right_foot`, [x, 0.5, z - 0.9], [2, 1, 3], { paint: 'pale', sheet: 'small', i: 0.05 });
}
// La cola
const TAIL = [22, -14, -22, -18, -10]; let z = 7.6;
TAIL.forEach((turn, i) => {
    m.bone(`tail_${i + 1}`, i ? `tail_${i}` : 'body', [0, 4.6, z], [turn, 0, 0]);
    const w = i < 2 ? 2 : 1, n = i === 4 ? 6 : 4;
    m.box(`tail_${i + 1}`, `tail_${i + 1}`, [-w / 2, 4.6 - w / 2, z - 0.4], [w, w, n], 'ink', { sheet: 'small', opt: { paint: 'ink', shade: 0.06, flow: 'z', ...(i === 4 ? { dry: 1, from: 0.3 } : {}) } });
    z += 3.4;
});
drip('body', 1, [-1.2, 2.9, 1.4], 0.5);
m.mirror(); m.pack([/body/, /head/, /small/, /./]);

// ── Cómo se mueve: a tirones. Un ratón nunca va despacio ─
const MOVES = F.moves(m), SIDES = ['right', 'left'], N = [1, 2, 3, 4, 5], add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const { sample, ease } = MOVES, tail = (L, amp, turns, up = 0) => Object.fromEntries(N.map(i => [`tail_${i}`, { rotation: wave(L, [amp * 0.25, amp * (0.5 + i * 0.2), 0], { turns, phase: i * 0.14, base: [-up / 5, 0, 0] }) }]));
const step = (L, turns, amp, off) => Object.fromEntries(SIDES.flatMap((s, i) => ['front', 'back'].map((p, k) => [`${p}_${s}_leg`, { rotation: wave(L, [amp, 0, 0], { turns, phase: off(i, k) }) }])));
add('idle', 3, true, { // olfatea de pie, se queda quieto de golpe y vuelve a olfatear
    body: { position: sample(3, t => [0, 0.2 + 0.2 * Math.sin(t * 4 * Math.PI) + 1 * ease(ramp(t, 0.5, 0.7)) * (1 - ease(ramp(t, 1.7, 1.9))), 0], 0.05), rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [0.7, 24, 0, 0, 'easeOutQuad'], [1.7, 24, 0, 0], [1.9, 0, 0, 0, 'easeInOutSine'], [3, 0, 0, 0]) },
    ...Object.fromEntries(SIDES.flatMap(s => [[`back_${s}_leg`, { rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [0.7, -24, 0, 0, 'easeOutQuad'], [1.7, -24, 0, 0], [1.9, 0, 0, 0, 'easeInOutSine'], [3, 0, 0, 0]) }], [`front_${s}_leg`, { rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [0.7, -10, 0, 0, 'easeOutQuad'], [1.2, -20, 0, 0], [1.7, -10, 0, 0], [1.9, 0, 0, 0, 'easeInOutSine'], [3, 0, 0, 0]) }]])),
    head: { rotation: sample(3, t => { const k = (t > 0.1 && t < 1.15) || t > 2.3 ? 1 : 0, a = Math.min(1, ramp(t, 0.1, 0.2), 1) * k; return [5 * a * Math.sin(t * 4 * Math.PI * 2) * (t > 2.9 ? (3 - t) * 10 : 1), 16 * ease(ramp(t, 1.2, 1.3)) * (1 - ease(ramp(t, 1.7, 1.9))), 0]; }, 0.4) },
    right_ear: { rotation: keys([0, 0, 0, 0], [1.2, 0, 0, 0], [1.26, -10, -24, 0, 'easeOutQuad'], [1.7, -10, -20, 0], [1.9, 0, 0, 0, 'easeInOutSine'], [3, 0, 0, 0]) }, left_ear: { rotation: keys([0, 0, 0, 0], [0.4, 0, 0, 0], [0.45, 20, 10, 0, 'easeOutQuad'], [0.55, 0, 0, 0, 'easeInOutSine'], [3, 0, 0, 0]) },
    ...tail(3, 8, 2), ...T.drips(3, 1, 0.3), // y la cola, que no toque el suelo cuando se pone de pie
    tail_1: { rotation: keys([0, 0, 0, 0], [0.5, 0, 4, 0], [0.7, -52, -4, 0, 'easeOutQuad'], [1.2, -50, 6, 0, 'easeInOutSine'], [1.7, -52, -4, 0, 'easeInOutSine'], [1.9, 0, 4, 0, 'easeInOutSine'], [2.4, 0, -6, 0, 'easeInOutSine'], [3, 0, 0, 0, 'easeInOutSine']) },
});
add('run', 0.3, true, {
    body: { position: wave(0.3, [0, 0.9, 0], { turns: 1, base: [0, 1.3, 0] }), rotation: wave(0.3, [10, 0, 0], { turns: 1, phase: 0.25 }) },
    ...step(0.3, 1, 46, (i, k) => k * 0.45 + i * 0.1), head: { rotation: wave(0.3, [-7, 0, 0], { turns: 1, phase: 0.25 }) },
    ...Object.fromEntries(SIDES.map((s, i) => [`${s}_ear`, { rotation: wave(0.3, [10, 0, 0], { turns: 1, phase: 0.4, base: [34, 0, 0] }) }])), ...tail(0.3, 10, 1, 60), ...T.drips(0.3, 1, 0.3),
});
{ // Una gota cae, rebota y le salen las patas
    const L = 0.7, off = sample(L, t => { const k = 1 - ease(ramp(t, 0.34, 0.48)); return [1 - 0.9 * k, 1 - 0.9 * k, 1 - 0.9 * k]; }, 0.02);
    add('born', L, false, {
        root: { position: keys([0, 0, 15, 0], [0.18, 0, 0, 0, 'easeInQuad'], [0.3, 0, 4, 0, 'easeOutQuad'], [0.42, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]), scale: keys([0, 0.5, 1, 0.5], [0.16, 0.62, 1.3, 0.62], [0.2, 1.3, 0.5, 1.3, 'easeOutQuad'], [0.3, 0.86, 1.16, 0.86, 'easeInOutSine'], [0.44, 1.14, 0.84, 1.14, 'easeInOutSine'], [0.56, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) },
        ...Object.fromEntries(['right_ear', 'left_ear', 'front_right_leg', 'front_left_leg', 'back_right_leg', 'back_left_leg', 'tail_1'].map(b => [b, { scale: off }])),
        head: { rotation: keys([0, 0, 0, 0], [0.46, 0, 0, 0], [0.52, 0, 24, 0, 'easeOutQuad'], [0.6, 0, -18, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, ...T.drips(L, 1, 0.3),
    });
}
add('gone', 0.6, false, { // vuelve a ser gota, y la gota se abre
    root: { scale: keys([0, 1, 1, 1], [0.12, 0.9, 1.14, 0.9, 'easeOutQuad'], [0.36, 1.3, 0.4, 1.3, 'easeInQuad'], [0.52, 1.7, 0.05, 1.7, 'easeOutQuad'], [0.6, 0.01, 0.01, 0.01]) },
    ...Object.fromEntries(['right_ear', 'left_ear', 'tail_1'].map(b => [b, { scale: keys([0, 1, 1, 1], [0.3, 0.3, 0.3, 0.3, 'easeInOutSine'], [0.6, 0.3, 0.3, 0.3]) }])), ...T.drips(0.6, 1, 0.3),
});
m.save(process.argv[2]);
