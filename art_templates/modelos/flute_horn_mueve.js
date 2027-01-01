// Cómo se mueve la larga que escupe: respira con el fuelle, toca con los pistones y el cuello lleva el aire hasta la boca. Antes de escupir se le ve llenarse entera.
'use strict';
const { wave } = require('./taller'), { at: read } = require('./patas'), { keys, ramp } = require('./gestos'), F = require('./flauta'), serpiente = require('./serpiente');
module.exports = (m, { NECK, TAIL }) => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], NN = serpiente.names('neck', 5), TN = serpiente.names('tail', 6), STILL = () => ({ y: 0, z: 0 });
    const base = require('./cuatro_patas')(m, {
        mane: [], tailUp: -1, toe: 2, flick: 8, nail: 8.4,
        idle: { length: 5, breath: 1, look: 0, tail: 0 },
        walk: { length: 0.96, part: 0.66, stride: 8, lift: [2.6, 2], low: 0.5, bob: 0.35, roll: 1.4, sway: 3.4, nod: 0, tail: 0 },
        run: { length: 0.56, part: 0.36, stride: 12, lift: [3.8, 3], low: 0.5, bob: 1.1, pitch: 3.4, bend: 0, tail: 0, reach: -1 },
    });
    F.rest(m);
    const { add, legs } = base, { R, sample, ease, out, shake, clean } = F.moves(m), set = (name, bones) => Object.assign(base.animations[name].bones, clean(bones));
    const HOLES = [1, 2, 3].flatMap(i => SIDES.map(s => `${s}_hole_${i}`)); // de abajo arriba: un par por tramo
    const lights = (L, steps, dur) => F.tune(L, HOLES, steps.flatMap(([t, n]) => n === 'all' ? [[t, 'all']] : [[t, n * 2], [t, n * 2 + 1]]), dur);
    // El aire del fuelle, f(t) de 0 a 1: los pliegues se hinchan uno detrás de otro
    const bellows = (L, f, late = 0.03) => Object.fromEntries([1, 2, 3, 4, 5, 6].map(i => [`fold_${i}`, { scale: sample(L, t => { const k = 1 + 0.3 * f(t - (i - 1) * late); return [k, k, 1]; }, 0.01, 0.04) }]));
    // Un bulto de aire que sube por el cuello: [segundo en que sale, lo gordo que es, lo que tarda en llegar]
    const gulp = (L, list) => Object.fromEntries([1, 2, 3, 4, 5].map(i => [`pipe_${i}`, { scale: sample(L, t => { const k = 1 + list.reduce((n, [at, fat, dur]) => n + fat * Math.exp(-(((t - at - dur * (i - 1) / 4) / (dur * 0.32)) ** 2)), 0); return [k, k, 1]; }, 0.01) }]));
    // Los pistones: [[segundo, cuál (0, 1, 2 o 'all'), cuánto se queda abajo], …]
    const press = (L, notes) => Object.fromEntries([0, 1, 2].map(i => [`valve_${i + 1}`, { position: sample(L, t => [0, -1.9 * Math.min(1, notes.filter(n => n[1] === i || n[1] === 'all').reduce((k, [at, , hold = 0.08]) => k + ramp(t, at - 0.05, at) * (1 - ramp(t, at + hold, at + hold + 0.1)), 0)), 0], 0.04) }]));
    // La campana: k = -1, hecha un capullo; 0, como de pie; 1, abierta del todo
    const PETALS = ['petal_top', 'petal_bottom', ...SIDES.flatMap(s => [1, 2, 3].map(i => `${s}_petal_${i}`))];
    const bell = list => Object.fromEntries(PETALS.map(b => [b, { rotation: list.map(([t, k, e]) => [R(t), [k < 0 ? 26 * k : 20 * k, 0, 0], e]) }]));
    const belly = (...list) => ({ sac: { scale: list.map(([t, k, e]) => [t, [k, 0.4 + 0.6 * k, k], e]) } });
    const buzz = (L, times) => ({ reed: { rotation: sample(L, t => [times.reduce((n, [at, k, len = 0.25]) => n + (t >= at && t <= at + len ? k * 9 * Math.sin((t - at) * 95) * (1 - (t - at) / len) : 0), 0), 0, 0], 0.3) } });
    const ring = (L, blows) => ({ blast: { scale: sample(L, t => { const b = blows.find(([at]) => t >= at && t < at + 0.28); if (!b) return [0.004, 0.004, 0.004]; const d = (t - b[0]) / 0.28, s = 0.35 + b[1] * out(d); return [s, s, 1]; }, 0.02), position: sample(L, t => { const b = blows.find(([at]) => t >= at && t < at + 0.28); return [0, 0, b ? -9 * b[1] * out((t - b[0]) / 0.28) : 0]; }, 0.05) } });
    const neckTo = (...list) => serpiente.poses(NN, -1, NECK, list.map(([t, v, e]) => [t, v || NECK, e])), tailTo = (...list) => serpiente.poses(TN, 1, TAIL, list.map(([t, v, e]) => [t, v || TAIL, e]));
    const neckFlow = (L, up, side, turns = 1, lean = 0) => serpiente.flow(NN, -1, NECK, L, t => NECK.map(([r], i) => { const a = 2 * Math.PI * (turns * t / L - i * 0.09); return [r + lean + up * Math.sin(a) * (0.4 + i * 0.2), side * Math.sin(2 * Math.PI * t / L - i * 0.3) * (0.3 + i * 0.25)]; }), { turns });
    const tailFlow = (L, up, side, turns = 1, lift = 0) => serpiente.flow(TN, 1, TAIL, L, t => TAIL.map(([r], i) => [r + lift * i + up * Math.sin(2 * Math.PI * (turns * t / L - i * 0.1)) * (0.3 + i * 0.2), side * Math.sin(2 * Math.PI * (t / L - i * 0.12)) * (0.3 + i * 0.2)]), { turns });
    const settle = (name, body) => { const a = base.animations[name]; Object.assign(a.bones, body); for (const p of ALL) Object.assign(a.bones, legs.solve(p, a.length, a.length / 60, a.bones, STILL)); };

    // ── En reposo: el fuelle respira hondo, y a mitad toca tres notas, una por pistón, que se le ven subir por el cuello ─
    {
        const L = 5, notes = [[2.5, 0], [2.85, 2], [3.2, 1, 0.4]];
        set('idle', {
            ...bellows(L, t => 0.5 - 0.5 * Math.cos(2 * Math.PI * t / L * 2), 0.08), ...gulp(L, [[2.45, 0.14, 0.24], [2.8, 0.14, 0.24], [3.15, 0.22, 0.3]]), ...press(L, notes),
            ...neckFlow(L, 2.4, 9), ...tailFlow(L, 4, 12), ...buzz(L, [[2.7, 0.5, 0.2], [3.05, 0.5, 0.2], [3.42, 0.8, 0.5]]), ...ring(L, [[2.72, 0.3], [3.07, 0.3], [3.45, 0.6]]),
            ...lights(L, [[2.5, 0], [2.6, 1], [2.7, 2], [2.85, 0], [2.95, 1], [3.05, 2], [3.2, 0], [3.3, 1], [3.4, 2]], 0.2),
            ...bell([[0, 0], [2.3, -0.1, 'easeInOutSine'], [2.62, -0.25, 'easeInOutSine'], [2.72, 0.3, 'easeOutQuad'], [2.96, -0.2, 'easeInOutSine'], [3.06, 0.3, 'easeOutQuad'], [3.32, -0.3, 'easeInOutSine'], [3.45, 0.6, 'easeOutQuad'], [3.9, 0.1, 'easeInOutSine'], [4.3, 0, 'easeInOutSine'], [L, 0]]),
            ...belly([0, 1], [2.2, 1.06, 'easeInOutSine'], [2.5, 1.16, 'easeInOutSine'], [3.15, 1.24, 'easeInOutSine'], [3.6, 0.9, 'easeInOutSine'], [L, 1, 'easeInOutSine']),
        });
    }
    // ── Al paso: un pistón por pisada, y la campana por delante, buscando ─
    {
        const L = 0.96;
        set('walk', { ...bellows(L, t => 0.35 + 0.35 * Math.sin(2 * Math.PI * t / L * 2), 0.02), ...press(L, [[0.12, 0], [0.36, 1], [0.6, 2], [0.8, 1]].map(([t, i]) => [t, i, 0.03])), ...neckFlow(L, 3, 10, 2), ...tailFlow(L, 3, 20), ...lights(L, [[0.12, 0], [0.36, 1], [0.6, 2], [0.84, 1]], 0.16), ...bell([[0, 0], [L / 2, -0.12, 'easeInOutSine'], [L, 0, 'easeInOutSine']]), sac: { scale: wave(L, [0.05, 0.04, 0.05], { turns: 2, base: [1, 1, 1] }) }, ...buzz(L, []), ...ring(L, []) });
    }
    // ── A la carrera: el cuello estirado, la campana como una lanza y la cola recta detrás ─
    {
        const L = 0.56, low = [[28, 0], [44, 0], [40, 0], [18, 0], [0, 0]], far = [[2, 0], [4, 0], [8, 0], [14, 0], [24, 0], [36, 0]];
        set('run', {
            ...serpiente.flow(NN, -1, NECK, L, t => low.map(([r], i) => [r + 5 * Math.sin(2 * Math.PI * (t / L - i * 0.1)), 0])), ...serpiente.flow(TN, 1, TAIL, L, t => far.map(([r], i) => [r + 8 * Math.sin(2 * Math.PI * (t / L - i * 0.12)), 6 * Math.sin(2 * Math.PI * (t / L - i * 0.15))])),
            ...bellows(L, t => 0.5 + 0.5 * Math.sin(2 * Math.PI * t / L), 0.02), ...press(L, [[0.1, 0, 0.04], [0.24, 1, 0.04], [0.38, 2, 0.04]]), ...lights(L, [[0.1, 0], [0.22, 1], [0.34, 2]], 0.14), ...bell([[0, -0.3], [L / 2, -0.05, 'easeInOutSine'], [L, -0.3, 'easeInOutSine']]),
            sac: { scale: wave(L, [0.08, 0.06, 0.08], { base: [0.94, 0.94, 0.94] }), rotation: wave(L, [10, 0, 0], { base: [-18, 0, 0] }) }, ...buzz(L, []), ...ring(L, []),
        });
    }
    // ── Escupir: se planta y coge aire, pistón a pistón; el fuelle y el saco se le hinchan y la campana se cierra (aviso, 0,6 s). Suelta todo de golpe: el bulto sube y la boca se abre ─
    {
        const T = 0.6, L = 1.35, air = t => t < 0 ? 0 : t < T - 0.1 ? ease(ramp(t, 0, T - 0.12)) * 1.25 : 1.25 * (1 - ease(ramp(t, T - 0.1, T + 0.02))) - 0.25 * ramp(t, T - 0.02, T + 0.04) * (1 - ramp(t, 0.9, L - 0.1));
        const rock = keys([0, 0, 0, 0], [T - 0.12, 0, -0.9, 2.6, 'easeInOutSine'], [T, 0, -0.5, -2.8, 'easeInCubic'], [T + 0.08, 0, -0.9, 1.8, 'easeOutQuad'], [0.95, 0, -0.3, 0.6, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']);
        const step = shake(L, [[T, 1]]), body = { body: { position: sample(L, t => { const p = read(rock, t); return [0.16 * Math.sin(t * 90) * ramp(t, 0.3, T - 0.1) * (1 - ramp(t, T - 0.08, T)), p[1] - 0.3 * step(t, 30, 8) * ramp(t, T, T + 0.02), p[2]]; }, 0.04), rotation: keys([0, 0, 0, 0], [T - 0.12, 4, 0, 0, 'easeInOutSine'], [T, -4, 0, 0, 'easeInCubic'], [T + 0.1, 3, 0, 0, 'easeOutQuad'], [1, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } };
        add('attack', L, false, {
            ...body, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, STILL))), ...bellows(L, air, 0.012), ...gulp(L, [[T - 0.17, 0.55, 0.15]]), ...press(L, [[0.14, 0, 0.36], [0.28, 1, 0.22], [0.42, 2, 0.08], [T, 'all', 0.22]]),
            ...neckTo([0], [T - 0.14, [[74, 0], [118, 0], [108, 0], [48, 0], [6, 0]], 'easeInOutSine'], [T - 0.08, [[76, 0], [121, 0], [112, 0], [50, 0], [6, 0]]], [T, [[40, 0], [48, 0], [34, 0], [10, 0], [-4, 0]], 'easeInCubic'], [T + 0.08, [[46, 0], [60, 0], [46, 0], [22, 0], [8, 0]], 'easeOutQuad'], [T + 0.16, [[44, 0], [55, 0], [40, 0], [16, 0], [2, 0]], 'easeInOutSine'], [0.98, [[54, 0], [86, 0], [72, 0], [28, 0], [-2, 0]], 'easeInOutSine'], [L, null, 'easeInOutSine']),
            ...tailTo([0], [T - 0.12, [[-4, 0], [8, 0], [34, 0], [70, 0], [104, 0], [136, 0]], 'easeInOutSine'], [T + 0.04, [[-14, 0], [-10, 0], [-2, 0], [10, 0], [26, 0], [44, 0]], 'easeInQuad'], [0.95, [[-10, 0], [-4, 0], [12, 0], [40, 0], [72, 0], [100, 0]], 'easeInOutSine'], [L, null, 'easeInOutSine']),
            ...bell([[0, 0], [0.2, 0.12, 'easeOutQuad'], [T - 0.12, -1, 'easeInOutSine'], [T - 0.05, -1.05], [T, 1.1, 'easeInCubic'], [T + 0.08, 0.7, 'easeOutQuad'], [T + 0.14, 1, 'easeInOutSine'], [T + 0.22, 0.6, 'easeInOutSine'], [0.95, -0.15, 'easeInOutSine'], [1.15, 0, 'easeInOutSine'], [L, 0]]),
            ...belly([0, 1], [T - 0.1, 1.75, 'easeInOutSine'], [T - 0.04, 1.8], [T + 0.03, 0.6, 'easeInCubic'], [T + 0.14, 0.8, 'easeOutQuad'], [0.95, 0.9, 'easeInOutSine'], [L, 1, 'easeInOutSine']),
            ...lights(L, [[0.14, 0], [0.28, 1], [0.42, 2], [T, 'all']], 0.13), ...buzz(L, [[T, 2.4, 0.4]]), ...ring(L, [[T, 1]]),
        });
    }
    // ── El mordisco corto: estira el cuello y cierra la flor encima ──────────────
    {
        const L = 0.5;
        add('nip', L, false, {
            ...neckTo([0], [0.08, [[70, 0], [108, 0], [96, 0], [44, 0], [4, 0]], 'easeOutQuad'], [0.16, [[44, 0], [60, 0], [40, 0], [6, 0], [-10, 0]], 'easeInQuad'], [0.24, [[46, 0], [62, 0], [44, 0], [10, 0], [-6, 0]]], [L, null, 'easeInOutSine']),
            ...bell([[0, 0], [0.09, 0.9, 'easeOutQuad'], [0.17, -1, 'easeInQuad'], [0.25, -0.8], [0.4, 0.1, 'easeInOutSine'], [L, 0]]), ...press(L, [[0.16, 'all', 0.06]]), ...lights(L, [[0.16, 'all']], 0.16), ...belly([0, 1], [0.1, 1.15, 'easeOutQuad'], [0.18, 0.8, 'easeInQuad'], [L, 1, 'easeInOutSine']), ...ring(L, []),
        });
    }
    // ── Aparecer: sale la campana de un punto y de ella va saliendo lo demás, hecho un ovillo. Cae, se estira y da un toque ─
    {
        const L = 1.25, LAND = 0.44, curl = [[120, 0], [150, 0], [120, 0], [60, 0], [10, 0]], coil = [[20, 0], [70, 0], [110, 0], [150, 0], [190, 0], [230, 0]], sink = { body: { position: sample(L, t => [0, -2.2 * ramp(t, LAND, LAND + 0.02) * Math.exp(-Math.max(0, t - LAND) * 9) * Math.cos(Math.max(0, t - LAND) * 15), 0], 0.04) } };
        add('born', L, false, {
            ...sink, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, sink, STILL))),
            root: { scale: keys([0, 0.06, 0.06, 0.06], [0.2, 0.62, 0.62, 1.1, 'easeOutQuad'], [0.34, 0.95, 0.95, 1.04, 'easeInOutSine'], [LAND, 1, 1, 1, 'easeInQuad'], [L, 1, 1, 1]), position: keys([0, 0, 2, 0], [0.24, 0, 9, 0, 'easeOutQuad'], [LAND, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
            ...neckTo([0, curl], [LAND, curl], [0.72, [[66, 0], [110, 0], [96, 0], [44, 0], [6, 0]], 'easeInOutSine'], [0.9, [[46, 0], [66, 0], [56, 0], [26, 0], [10, 0]], 'easeInQuad'], [1.02, [[48, 0], [70, 0], [60, 0], [28, 0], [8, 0]]], [L, null, 'easeInOutSine']), ...tailTo([0, coil], [LAND - 0.02, coil], [0.8, TAIL.map(([r], i) => [r - 6 * i, 0]), 'easeOutQuad'], [L, null, 'easeInOutSine']),
            ...bell([[0, -1], [0.2, 0.4, 'easeOutQuad'], [LAND, -0.8, 'easeInOutSine'], [0.82, -0.9], [0.9, 1, 'easeInQuad'], [1.04, 0.6], [L, 0, 'easeInOutSine']]), ...bellows(L, t => ease(ramp(t, LAND, 0.8)) * (1 - ease(ramp(t, 0.82, 0.96))), 0.01), ...gulp(L, [[0.76, 0.4, 0.14]]), ...press(L, [[0.56, 0], [0.66, 1], [0.76, 2], [0.9, 'all', 0.14]]),
            ...belly([0, 0.7], [LAND, 0.7], [0.8, 1.5, 'easeInOutSine'], [0.92, 0.7, 'easeInQuad'], [L, 1, 'easeInOutSine']), ...lights(L, [[0.56, 0], [0.66, 1], [0.76, 2], [0.9, 'all']], 0.16), ...buzz(L, [[0.9, 1.6, 0.25]]), ...ring(L, [[0.9, 0.8]]),
        });
    }
    // ── Irse: la última nota se le escapa; se enrosca y se va toda por la boquilla de la cola ─
    {
        const L = 0.9, sink = { body: { position: sample(L, t => [0, -2.6 * ease(ramp(t, 0.24, 0.5)), 0], 0.04) } };
        add('gone', L, false, {
            ...sink, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, sink, STILL))),
            root: { scale: keys([0, 1, 1, 1], [0.46, 1, 1, 1], [0.58, 1.08, 0.94, 0.92, 'easeInOutSine'], [0.78, 0.18, 0.18, 1.35, 'easeInQuad'], [L, 0.004, 0.004, 0.004, 'easeInQuad']), position: keys([0, 0, 0, 0], [0.56, 0, 0, 0], [0.78, 0, 9, 0, 'easeInQuad'], [L, 0, 15, 0, 'easeOutQuad']) },
            ...neckTo([0], [0.16, [[52, 0], [80, 0], [66, 0], [34, 0], [14, 0]], 'easeInOutSine'], [0.56, [[40, 0], [50, 0], [20, 0], [-20, 0], [-50, 0]], 'easeInOutSine'], [L, [[20, 0], [20, 0], [10, 0], [0, 0], [-8, 0]], 'easeInOutSine']), ...tailTo([0], [0.5, TAIL.map(([r], i) => [r - 4 * i, 0]), 'easeInOutSine'], [L, [[0, 0], [0, 0], [4, 0], [10, 0], [16, 0], [20, 0]], 'easeInOutSine']),
            ...bell([[0, 0], [0.16, 0.9, 'easeOutQuad'], [0.3, 0.5], [0.56, -1, 'easeInOutSine'], [L, -1]]), ...bellows(L, t => 0.6 * ramp(t, 0, 0.1) * (1 - ease(ramp(t, 0.12, 0.4))) - 0.5 * ease(ramp(t, 0.4, 0.56)), 0.01), ...press(L, [[0.16, 'all', 0.1], [0.36, 2], [0.44, 1], [0.52, 0]]),
            ...lights(L, [[0.16, 'all'], [0.36, 2], [0.46, 1], [0.56, 0]], 0.14), ...belly([0, 1], [0.1, 1.2, 'easeOutQuad'], [0.3, 0.7, 'easeInOutSine'], [L, 0.6]), ...buzz(L, [[0.16, 1, 0.3]]), ...ring(L, [[0.16, 0.7]]),
        });
    }
};
