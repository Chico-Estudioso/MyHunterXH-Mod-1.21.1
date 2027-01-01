// Cómo se mueve el murciélago: a tirones. Ningún aletazo dura ni sube lo mismo que el anterior, y el cuerpo va detrás de cada uno. Quieto, se envuelve en las alas como en una capa.
//
//     idle, fly           en bucle: colgado boca abajo del techo de su hueco, a 0,7 bloques; y volando
//     stand, hop          en bucle, para cuando no tiene techo encima: de pie y a saltitos
//     land 0,4            de una vez: de volar al suelo. Acaba como empieza stand
//     hang 0,4            de una vez: de volar al techo, con media vuelta. Acaba como empieza idle
//     echo 0,5            de una vez y solo de la cabeza: vale encima de cualquiera de los otros
//
// hop avanza GAIT.hop bloques por vuelta, dibujado a la mitad. Volando tampoco pasa de 0,7 de alto: se mira con medidas.js.
'use strict';
const { wave } = require('./taller'), { both, keys, ramp, wing } = require('./gestos'), { at } = require('./patas'), { wings } = require('./cuervo');
const GAIT = { hop: 1.1 }, R = v => Math.round(v * 100) / 100, NONE = 0.002, DEG = 180 / Math.PI;

module.exports = m => {
    const join = (...l) => { const out = {}; for (const o of l) for (const b in o) out[b] = { ...out[b], ...o[b] }; return out; };
    const rot = (bone, ...l) => ({ [bone]: { rotation: keys(...l) } }), pos = (bone, ...l) => ({ [bone]: { position: keys(...l) } });
    const still = (L, bone, r, p) => ({ [bone]: { ...(r && { rotation: [[0, r], [L, r]] }), ...(p && { position: [[0, p], [L, p]] }) } });
    const quiet = L => Object.assign({}, ...[1, 2].map(i => ({ [`ring_${i}`]: { scale: [[0, [NONE, NONE, NONE]], [L, [NONE, NONE, NONE]]] } })));
    const add = (name, length, loop, ...bones) => { m.animations[name] = { length, loop, bones: join(quiet(length), ...bones) }; };
    const lids = (L, ...when) => both({ right_lid: { position: [[0, [0, 0, 0]], ...when.flatMap(t => [[t, [0, 0, 0]], [R(t + 0.04), [0, -1.3, -0.5]], [R(t + 0.09), [0, -1.3, -0.5]], [R(t + 0.15), [0, 0, 0]]]), [L, [0, 0, 0]]] } });
    const jaw = (...l) => rot('jaw', ...l.map(([t, k, e]) => [t, -k, 0, 0, e]));
    // Las orejas: cada una por su lado. x, hacia atrás; y, hacia dónde escucha; z, lo que se abre. La punta va detrás
    const ear = (side, L, ...l) => {
        const f = side === 'right' ? 1 : -1, late = t => t === 0 || t === L ? t : R(Math.min(L - 0.01, t + 0.03));
        return { [side + '_ear']: { rotation: l.map(([t, x, y, z, e]) => [t, [x, y * f, z * f], e]) }, [side + '_ear_tip']: { rotation: l.map(([t, x, y, z, e]) => [late(t), [x * 0.7, 0, z * 0.6 * f], e]) } };
    };
    const ears = (L, ...l) => ({ ...ear('right', L, ...l), ...ear('left', L, ...l) });
    const twitch = (t, x = 0, y = 0, z = 0) => [[t, x, y, z], [R(t + 0.05), x + 10, y + 8, z - 16, 'easeOutQuad'], [R(t + 0.1), x - 4, y, z + 5], [R(t + 0.16), x + 7, y + 5, z - 10], [R(t + 0.24), x, y, z, 'easeInOutSine']];
    // La capa: [t, cuánto se abre por delante, cuánto se ahueca, curva]. En grados
    const cape = (side, ...l) => {
        const f = side === 'right' ? 1 : -1;
        return { [side + '_shut_front']: { rotation: l.map(([t, open, , e]) => [t, [0, -open * f, 0], e]) }, [side + '_shut']: { rotation: l.map(([t, , puff, e]) => [t, [0, -puff * 0.7 * f, puff * f], e]) } };
    };
    const capes = (...l) => ({ ...cape('right', ...l), ...cape('left', ...l) });

    // ── Colgado: se mece del techo, mira a un lado y a otro, bosteza abriendo la capa y se vuelve a envolver ─
    const HUNG = { body: [0, 0, 180], up: [0, 6.5, 0], leg: [0, 0.3, 0], foot: [-80, 0, 0], neck: [-6, 0, 0] };
    const feet = (L, f = HUNG) => both({ right_leg: { position: [[0, f.leg], [L, f.leg]] }, right_foot: { rotation: [[0, f.foot], [L, f.foot]] } });
    {
        const L = 6;
        add('idle', L, true, wings([[0, 0]]), feet(L), { body: { rotation: [[0, HUNG.body], [L, HUNG.body]], position: wave(L, [0, 0.15, 0], { turns: 3, base: HUNG.up }) } },
            { hook: { rotation: wave(L, [1.8, 0, 3], { turns: 2, second: [0, 2, 0.8] }) } },
            rot('neck', [0, -6, 0, 0], [0.9, -6, 0, 0], [1.06, -10, 34, 6, 'easeOutQuad'], [1.9, -10, 36, 8], [2.06, -4, -30, -4, 'easeOutQuad'], [2.8, -6, -32, -6], [3.1, -6, 0, 0, 'easeInOutSine'], [3.5, -26, 0, 0, 'easeInOutSine'], [4.05, -28, 0, 0], [4.35, 6, 0, 0, 'easeInOutSine'], [5, -6, 0, 0, 'easeInOutSine'], [L, -6, 0, 0]),
            rot('head', [0, 0, 0, 0], [1.3, 0, 0, 0], [1.38, 0, 0, 14, 'easeOutQuad'], [1.85, 0, 0, 14], [1.95, 0, 0, 0, 'easeInOutSine'], [4.4, 0, 0, 0], ...[10, -9, 7, -5, 3, 0].map((a, i) => [R(4.46 + i * 0.06), 0, a * 0.6, a]), [L, 0, 0, 0]),
            jaw([0, 0], [3.25, 0], [3.6, 30, 'easeInOutSine'], [3.95, 34], [4.2, 0, 'easeInQuad'], [L, 0]), lids(L, 0.8, 2.72, 4.3, 5.4),
            ear('right', L, [0, 0, 0, 0], ...twitch(0.45), [1.02, 0, 0, 0], [1.1, -8, 20, 6, 'easeOutQuad'], [1.9, -8, 20, 6], [2.06, 6, -6, -6, 'easeOutQuad'], ...twitch(2.4, 6, -6, -6), [3.1, 0, 0, 0, 'easeInOutSine'], [3.6, 26, 0, -18, 'easeInOutSine'], [4.05, 28, 0, -20], [4.4, -6, 0, 6, 'easeOutQuad'], [4.9, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]),
            ear('left', L, [0, 0, 0, 0], [1.02, 0, 0, 0], [1.1, 6, -6, -6, 'easeOutQuad'], ...twitch(1.55, 6, -6, -6), [2.0, 6, -6, -6], [2.1, -8, 20, 6, 'easeOutQuad'], [2.8, -8, 20, 6], [3.1, 0, 0, 0, 'easeInOutSine'], [3.6, 26, 0, -18, 'easeInOutSine'], [4.05, 28, 0, -20], [4.4, -6, 0, 6, 'easeOutQuad'], ...twitch(5.1), [L, 0, 0, 0]),
            cape('right', [0, 0, 0], [0.9, 2, 1, 'easeInOutSine'], [1.06, 16, 2, 'easeOutQuad'], [1.9, 14, 2], [2.1, 0, 0, 'easeInOutSine'], [3.1, 4, 1, 'easeInOutSine'], [3.6, 62, 20, 'easeInOutSine'], [4, 66, 22], [4.28, -4, -2, 'easeInQuad'], [4.46, 6, 3, 'easeOutQuad'], [4.58, 0, 0], [4.7, 4, 2], [4.86, 0, 0, 'easeInOutSine'], [L, 0, 0]),
            cape('left', [0, 0, 0], [1.9, 2, 1, 'easeInOutSine'], [2.06, 16, 2, 'easeOutQuad'], [2.8, 14, 2], [3, 0, 0, 'easeInOutSine'], [3.15, 4, 1, 'easeInOutSine'], [3.66, 62, 20, 'easeInOutSine'], [4.04, 66, 22], [4.34, -4, -2, 'easeInQuad'], [4.5, 6, 3, 'easeOutQuad'], [4.62, 0, 0], [4.74, 4, 2], [4.9, 0, 0, 'easeInOutSine'], [L, 0, 0]));
    }

    // ── De pie: un señor con capa. Mira de reojo, se alza el cuello de la capa hasta los ojos y la deja caer ─
    const STAND = { body: [-4, 0, 0], neck: [4, 0, 0] };
    {
        const L = 5;
        add('stand', L, true, wings([[0, 0]]), still(L, 'hook', [0, 0, 0]),
            { body: { rotation: keys([0, -4, 0, 0], [1, -2, 0, 0, 'easeInOutSine'], [2, -4, 0, 0, 'easeInOutSine'], [2.6, -2, 0, 0, 'easeInOutSine'], [2.85, -12, 14, 0, 'easeOutQuad'], [3.8, -12, 15, 0], [4.05, 0, 0, 0, 'easeOutQuad'], [4.5, -4, 0, 0, 'easeInOutSine'], [L, -4, 0, 0]) } },
            both({ right_leg: { rotation: keys([0, 4, 0, 0], [1, 2, 0, 0, 'easeInOutSine'], [2, 4, 0, 0, 'easeInOutSine'], [2.6, 2, 0, 0, 'easeInOutSine'], [2.85, 12, 0, 0, 'easeOutQuad'], [3.8, 12, 0, 0], [4.05, 0, 0, 0, 'easeOutQuad'], [4.5, 4, 0, 0, 'easeInOutSine'], [L, 4, 0, 0]) } }),
            rot('neck', [0, 4, 0, 0], [0.5, 4, 0, 0], [0.62, 2, 32, 0, 'easeOutQuad'], [1.3, 2, 34, 0], [1.44, 0, -34, 0, 'easeOutQuad'], [2.2, 0, -34, 0], [2.4, 4, 0, 0, 'easeInOutSine'], [2.85, 6, -26, 0, 'easeOutQuad'], [3.4, 6, -26, 0], [3.52, 6, 12, 0, 'easeOutQuad'], [3.85, 6, 12, 0], [4.1, 8, 0, 0, 'easeInOutSine'], [4.5, 4, 0, 0, 'easeInOutSine'], [L, 4, 0, 0]),
            rot('head', [0, 0, 0, 0], [0.8, 0, 0, 0], [0.9, 0, 0, 12, 'easeOutQuad'], [1.3, 0, 0, 12], [1.42, 0, 0, 0], [1.7, 0, 0, 0], [1.8, 0, 0, -12, 'easeOutQuad'], [2.2, 0, 0, -12], [2.36, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]),
            jaw([0, 0], [4, 0], [4.08, 20, 'easeOutQuad'], [4.3, 16], [4.42, 0, 'easeInQuad'], [L, 0]), lids(L, 0.48, 1.36, 2.3, 3.45, 4.6),
            ear('right', L, [0, 0, 0, 0], [0.5, 0, 0, 0], [0.64, -6, 16, 4, 'easeOutQuad'], ...twitch(1, -6, 16, 4), [1.44, 8, -4, -4, 'easeOutQuad'], [2.2, 8, -4, -4], [2.4, 0, 0, 0, 'easeInOutSine'], [2.85, 24, 0, -14, 'easeOutQuad'], [3.8, 24, 0, -14], [4.02, -8, 0, 4, 'easeOutQuad'], [4.5, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]),
            ear('left', L, [0, 0, 0, 0], [0.5, 0, 0, 0], [0.64, 8, -4, -4, 'easeOutQuad'], [1.3, 8, -4, -4], [1.46, -6, 16, 4, 'easeOutQuad'], ...twitch(1.85, -6, 16, 4), [2.4, 0, 0, 0, 'easeInOutSine'], [2.85, 24, 0, -14, 'easeOutQuad'], [3.8, 24, 0, -14], [4.02, -8, 0, 4, 'easeOutQuad'], [4.5, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]),
            cape('right', [0, 0, 0], [1, 4, 2, 'easeInOutSine'], [2, 0, 0, 'easeInOutSine'], [2.6, 14, 6, 'easeInOutSine'], [2.85, -4, 0, 'easeOutQuad'], [3.8, -4, 0], [4, 78, 30, 'easeOutQuad'], [4.3, 70, 26], [4.56, 0, 0, 'easeInQuad'], [4.7, 6, 3, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']),
            cape('left', [0, 0, 0], [1, 4, 2, 'easeInOutSine'], [2, 0, 0, 'easeInOutSine'], [2.6, 8, 4, 'easeInOutSine'], [2.85, 0, 0, 'easeOutQuad'], [3.8, 0, 0], [4, 78, 30, 'easeOutQuad'], [4.3, 70, 26], [4.56, 0, 0, 'easeInQuad'], [4.7, 6, 3, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']),
            pos('right_shut_front', [0, 0, 0, 0], [2.6, 0, 0, 0], [2.85, -0.6, 2.6, -1.2, 'easeOutQuad'], [3.8, -0.6, 2.6, -1.2], [4, 0, 0, 0, 'easeOutQuad'], [L, 0, 0, 0]));
    }

    // ── A saltitos: toca el suelo un momento, con los dos pies, y la capa se ahueca y le sostiene ─
    {
        const L = 0.4, part = 0.1, slide = GAIT.hop * 32 * part, down = L * part, LONG = 3.4;
        const body = [[0, [0, -0.5, 0]], [0.02, [0, -0.3, 0]], [down, [0, -0.5, 0]], [0.18, [0, 3.2, 0], 'easeOutQuad'], [0.24, [0, 3.1, 0]], [L, [0, -0.5, 0], 'easeInQuad']];
        const lean = [[0, [-14, 0, 0]], [0.06, [-20, 0, 0], 'easeOutQuad'], [0.2, [-26, 0, 0], 'easeInOutSine'], [0.34, [-10, 0, 0], 'easeInOutSine'], [L, [-14, 0, 0], 'easeInOutSine']];
        const legs = [];
        for (let t = 0; t <= L + 1e-6; t += 0.02) {
            const k = ramp(t, down, L), z = t <= down ? -slide / 2 + slide * t / down : slide / 2 - slide * (0.5 - 0.5 * Math.cos(Math.PI * k)); // el pie: en el suelo va hacia atrás lo que avanza el cuerpo
            legs.push([R(t), [-Math.asin(z / LONG) * DEG - at(lean, t)[0], 0, 0]]);
        }
        add('hop', L, true, wings([[0, 0]]), still(L, 'hook', [0, 0, 0]), { body: { position: body, rotation: lean } }, both({ right_leg: { rotation: legs }, right_foot: { rotation: keys([0, 0, 0, 0], [down, -20, 0, 0], [0.16, 34, 0, 0, 'easeOutQuad'], [0.32, 10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } }),
            rot('neck', [0, 12, 0, 0], [0.06, 18, 0, 0], [0.2, 20, 0, 0, 'easeInOutSine'], [0.34, 8, 0, 0, 'easeInOutSine'], [L, 12, 0, 0, 'easeInOutSine']), still(L, 'head', [0, 0, 0]), jaw([0, 0], [L, 0]), lids(L),
            ears(L, [0, 20, 0, -6], [0.08, 8, 0, 4, 'easeOutQuad'], [0.2, 26, 0, -12, 'easeInOutSine'], [L, 20, 0, -6, 'easeInOutSine']),
            capes([0, 6, 4], [0.06, 0, 0, 'easeOutQuad'], [0.2, 26, 26, 'easeOutQuad'], [0.3, 22, 20], [L, 6, 4, 'easeInQuad']));
    }

    // ── En el aire ───────────────────────────────────────────────────────────
    const W = (arm, mid, tip, open) => ({ arm, mid, tip, open }), mix = (a, b, k) => Object.fromEntries(Object.keys(a).map(n => [n, Array.isArray(a[n]) ? a[n].map((v, i) => R(v + (b[n][i] - v) * k)) : R(a[n] + (b[n] - a[n]) * k)]));
    const GLIDE = W([0, 4, 4], [0, 0, 2], [0, 0, 2], 1), HIGH = W([-8, -8, 19], [0, 6, 4], [0, 6, 4], 0.86), LOW = W([8, -12, -13], [0, 2, -5], [0, -4, -6], 1.04), FOLD = W([4, 20, 8], [0, -34, -18], [0, -26, -10], 0.4);
    const FLY = { pitch: -50, neck: 42, up: 1.9, leg: -26 };
    const flat = (L, list) => ({ body: { rotation: list }, shoulders: { rotation: list.map(([t, r, e]) => [t, [-r[0], 0, 0], e]) } }); // los hombros deshacen lo que se tumba el cuerpo
    {   // Cada aletazo: [empieza, dura, cuánto abre, se ladea, se vuelve, sube]. Dos cortos, uno hondo, uno flojo y uno largo, que se queda un momento en el aire
        const L = 1.1, BEATS = [[0, 0.2, 1, 7, -8, 1], [0.2, 0.18, 0.8, -4, 4, 0.4], [0.38, 0.2, 1, -8, 9, 1.1], [0.58, 0.16, 0.65, 3, -3, 0], [0.74, 0.36, 1, 6, -6, 0.9]];
        const beat = [], body = [], root = [], first = BEATS[0];
        for (const [t, d, k, roll, yaw, up] of BEATS) {
            beat.push([t, mix(GLIDE, HIGH, k), 'easeOutQuad'], [R(t + d * 0.42), mix(GLIDE, LOW, k), 'easeInOutSine'], [R(t + d * 0.72), mix(GLIDE, FOLD, k), 'easeInOutSine']);
            body.push([R(t + d * 0.42), [FLY.pitch - 5 * k, yaw, roll], 'easeOutQuad'], [R(t + d * 0.9), [FLY.pitch + 5 * k, yaw * 0.4, roll * 0.4], 'easeInOutSine']);
            root.push([R(t + d * 0.5), [roll * 0.08, FLY.up + up, 0], 'easeOutQuad'], [R(t + d), [roll * 0.03, FLY.up - 0.5, 0], 'easeInQuad']);
        }
        beat.push([L, mix(GLIDE, HIGH, first[2]), 'easeOutQuad']);
        const turn = body[body.length - 1][1];
        add('fly', L, true, wings([[0, 1]]), still(L, 'hook', [0, 0, 0]), wing(L, beat, 0.02), flat(L, [[0, turn], ...body.slice(0, -1), [R(L * 0.97), turn, 'easeInOutSine'], [L, turn]]), { body: { position: [[0, root[root.length - 1][1]], ...root] } },
            rot('neck', [0, 42, 2, -3], [0.1, 45, 8, -8, 'easeOutQuad'], [0.3, 40, -4, 4, 'easeInOutSine'], [0.48, 45, -8, 9, 'easeOutQuad'], [0.68, 40, 2, -2, 'easeInOutSine'], [0.9, 46, 6, -6, 'easeInOutSine'], [L, 42, 2, -3, 'easeInOutSine']), still(L, 'head', [0, 0, 0]), jaw([0, 3], [0.5, 9, 'easeInOutSine'], [L, 3, 'easeInOutSine']), lids(L, 0.62),
            ear('right', L, [0, 16, 0, -4], [0.1, 24, 0, -12, 'easeOutQuad'], [0.3, 14, 8, 0, 'easeInOutSine'], [0.48, 26, 0, -14, 'easeOutQuad'], [0.7, 14, 0, 0, 'easeInOutSine'], [0.9, 24, 4, -10, 'easeInOutSine'], [L, 16, 0, -4, 'easeInOutSine']),
            ear('left', L, [0, 16, 0, -4], [0.12, 26, 0, -12, 'easeOutQuad'], [0.3, 12, 0, 0, 'easeInOutSine'], [0.5, 24, 10, -10, 'easeOutQuad'], [0.72, 12, 4, 2, 'easeInOutSine'], [0.92, 26, 0, -12, 'easeInOutSine'], [L, 16, 0, -4, 'easeInOutSine']),
            both({ right_leg: { rotation: wave(L, [7, 0, 0], { turns: 3, base: [FLY.leg, 0, 0] }) }, right_foot: { rotation: wave(L, [9, 0, 0], { turns: 3, phase: 0.2, base: [60, 0, 0] }) } }));
    }
    const SHUT = W([30, -40, -24], [0, -60, -30], [0, -60, -10], 0);
    {   // Se posa: frena con las alas de frente y los pies por delante, toca a las 0,16 y se cierra la capa de golpe
        const L = 0.4, body = [[0, [FLY.pitch, 0, 0]], [0.1, [10, 0, 0], 'easeOutQuad'], [0.18, [4, 0, 0]], [0.26, [-16, 0, 0], 'easeInOutSine'], [0.34, [-1, 0, 0], 'easeInOutSine'], [L, STAND.body]];
        add('land', L, false, wings([[0, 1], [0.24, 0]]), still(L, 'hook', [0, 0, 0]), flat(L, body), { body: { position: keys([0, 0, 2.6, 0], [0.1, 0, 2, 0, 'easeInOutSine'], [0.16, 0, 0.2, 0, 'easeInQuad'], [0.24, 0, -0.6, 0, 'easeOutQuad'], [0.33, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } },
            wing(L, [[0, GLIDE], [0.07, mix(GLIDE, HIGH, 0.9), 'easeOutQuad'], [0.15, LOW, 'easeInQuad'], [0.24, SHUT, 'easeInOutSine'], [L, SHUT]], 0),
            both({ right_leg: { rotation: keys([0, FLY.leg, 0, 0], [0.1, 24, 0, 0, 'easeOutQuad'], [0.16, 0, 0, 0], [0.26, 16, 0, 0, 'easeInOutSine'], [0.34, 1, 0, 0, 'easeInOutSine'], [L, 4, 0, 0]) }, right_foot: { rotation: keys([0, 60, 0, 0], [0.1, 20, 0, 0, 'easeOutQuad'], [0.16, 0, 0, 0], [L, 0, 0, 0]) } }),
            rot('neck', [0, FLY.neck, 0, 0], [0.1, -8, 0, 0, 'easeOutQuad'], [0.18, -4, 0, 0], [0.26, 16, 0, 0, 'easeInOutSine'], [L, 4, 0, 0, 'easeInOutSine']), still(L, 'head', [0, 0, 0]), jaw([0, 3], [0.2, 10, 'easeOutQuad'], [0.3, 0, 'easeInQuad'], [L, 0]), lids(L, 0.16),
            ears(L, [0, 18, 0, -6], [0.1, -6, 0, 2, 'easeOutQuad'], [0.18, 4, 0, 0], [0.26, 24, 0, -10, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), capes([0, 80, 34], [0.24, 80, 34], [0.34, -6, -2, 'easeInQuad'], [L, 0, 0, 'easeOutQuad']));
    }
    {   // Se engancha: un aletazo hacia arriba, media vuelta sobre sí mismo, clava las uñas a las 0,2 y se envuelve
        const L = 0.4, body = [[0, [FLY.pitch, 0, 0]], [0.07, [-34, 0, 8], 'easeInQuad'], [0.14, [-10, 0, 100]], [0.2, [0, 0, 178], 'easeOutQuad'], [0.28, [0, 0, 186], 'easeOutQuad'], [L, HUNG.body, 'easeInOutSine']];
        add('hang', L, false, wings([[0, 1], [0.24, 0]]), flat(L, body), { body: { position: keys([0, 0, FLY.up, 0], [0.08, 0, 3.4, 0, 'easeOutQuad'], [0.2, 0, 6.8, 0, 'easeInOutSine'], [0.26, 0, 5.6, 0, 'easeOutQuad'], [0.34, 0, 6.8, 0, 'easeInOutSine'], [L, ...HUNG.up]) } },
            { hook: { rotation: keys([0, 0, 0, 0], [0.2, 0, 0, 0], [0.28, -6, 0, 0, 'easeOutQuad'], [0.36, 3, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) } },
            wing(L, [[0, GLIDE], [0.03, mix(GLIDE, HIGH, 0.6), 'easeOutQuad'], [0.07, mix(GLIDE, LOW, 0.9), 'easeInQuad'], [0.12, mix(LOW, SHUT, 0.8), 'easeInOutSine'], [0.2, SHUT, 'easeInOutSine'], [L, SHUT]], 0),
            both({ right_leg: { rotation: keys([0, FLY.leg, 0, 0], [0.1, -40, 0, 0, 'easeOutQuad'], [0.2, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]), position: keys([0, 0, 0, 0], [0.16, 0, 0, 0], [0.26, 0, -0.5, 0, 'easeOutQuad'], [L, ...HUNG.leg]) }, right_foot: { rotation: keys([0, 60, 0, 0], [0.12, 30, 0, 0], [0.2, ...HUNG.foot, 'easeInQuad'], [L, ...HUNG.foot]) } }),
            rot('neck', [0, FLY.neck, 0, 0], [0.14, 6, 0, 0, 'easeInOutSine'], [0.28, -20, 0, 0, 'easeOutQuad'], [L, -6, 0, 0, 'easeInOutSine']), still(L, 'head', [0, 0, 0]), jaw([0, 3], [L, 0]), lids(L, 0.2),
            ears(L, [0, 18, 0, -6], [0.14, 30, 0, -14, 'easeOutQuad'], [0.28, -10, 0, 6, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), capes([0, 60, 24], [0.24, 60, 24], [0.34, -6, -2, 'easeInQuad'], [L, 0, 0, 'easeOutQuad']));
    }
    {   // El eco: echa la cabeza atrás y cierra las orejas (aviso); abre la boca, salen los dos aros y las orejas se vuelven hacia delante, temblando, a escuchar lo que vuelve
        const L = 0.5, out = (i, t0) => ({ [`ring_${i}`]: {
            position: keys([0, 0, 0, 0], [t0, 0, 0, 0], [R(t0 + 0.24), 0, 0, -15, 'easeOutQuad'], [L, 0, 0, -15]),
            scale: keys([0, NONE, NONE, NONE], [R(t0 - 0.01), NONE, NONE, NONE], [t0, 0.3, 0.3, 1], [R(t0 + 0.18), 1.5, 1.5, 1, 'easeOutQuad'], [R(t0 + 0.24), 1.7, 1.7, 0.2], [R(t0 + 0.25), NONE, NONE, NONE], [L, NONE, NONE, NONE]) } });
        m.animations.echo = { length: L, loop: false, bones: join(rot('head', [0, 0, 0, 0], [0.1, 14, 0, 0, 'easeOutQuad'], [0.16, -10, 0, 0, 'easeInQuad'], [0.34, -7, 0, 0], [L, 0, 0, 0, 'easeInOutSine']), pos('head', [0, 0, 0, 0], [0.1, 0, 0, 0.5, 'easeOutQuad'], [0.16, 0, 0, -0.7, 'easeInQuad'], [0.34, 0, 0, -0.5], [L, 0, 0, 0, 'easeInOutSine']),
            jaw([0, 0], [0.11, 0], [0.16, 36, 'easeOutQuad'], [0.2, 26], [0.25, 36], [0.3, 28], [0.38, 0, 'easeInQuad'], [L, 0]), out(1, 0.15), out(2, 0.23),
            ears(L, [0, 0, 0, 0], [0.1, 22, 0, -18, 'easeOutQuad'], [0.18, -16, 22, 8, 'easeOutQuad'], ...[1, -1, 1, -1, 1].map((f, i) => [R(0.23 + i * 0.04), -16 + f * 4, 22 + f * 5, 8 + f * 4]), [L, 0, 0, 0, 'easeInOutSine'])) };
    }
};
module.exports.GAIT = GAIT;
