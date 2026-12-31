// Cómo se mueve el Fénix: sin prisa. Bate largo, se deja caer y vuelve a subir. Avisa envolviéndose en las alas, como un huevo, y se abre de golpe.
'use strict';
const { wave } = require('./taller');
const { both, keys, fan } = require('./gestos');
const { at } = require('./patas');
module.exports = (m, s, REST) => {
    const NECK = [...s.names('neck', 4), 'head'], TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), R = v => Math.round(v * 1000) / 1000, { mix } = s;
    const flip = l => l.map(([e, a]) => [e, -a]), TRAINS = { train: [REST.train, 0], right_train: [REST.side, 0.12], left_train: [flip(REST.side), 0.3] };
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
    const join = (...l) => { const out = {}; for (const o of l) for (const b in o) out[b] = { ...out[b], ...o[b] }; return out; };
    const tilt = body => t => at(body.rotation, t);
    // El ala: brazo, antebrazo, mano y lo abiertas que van las plumas. Cada parte llega un poco después que la anterior.
    const W = (arm, mid, tip, open) => ({ arm, mid, tip, open });
    const HOLD = W([-4, -12, 22], [0, 6, -10], [0, 0, -6], 0.9), HIGH = W([-10, -30, 66], [0, 8, 6], [0, 6, 14], 1), LOW = W([10, 6, -30], [0, 0, -14], [0, -4, -10], 0.8);
    // Con el brazo girado del todo sobre sí mismo las plumas cuelgan, y el ala se dobla como una cortina: por la z.
    const CLAP = W([62, 62, 8], [0, 8, -26], [0, 6, -22], 1), EGG = W([86, 40, 12], [0, 4, -92], [0, 6, -56], 0.2), WIDE = W([-14, -6, 40], [0, 2, 6], [0, 6, 10], 1.1);
    const blend = (a, b, k) => W(...['arm', 'mid', 'tip'].map(p => a[p].map((v, i) => v + (b[p][i] - v) * k)), a.open + (b.open - a.open) * k);
    const one = (side, list, lag = 0.03) => {
        const f = side === 'right' ? 1 : -1, end = list[list.length - 1][0], late = (t, d) => t === 0 || t === end ? t : R(Math.min(end - 0.001, t + d)), out = {};
        for (const [bone, part, d] of [['wing', 'arm', 0], ['wing_mid', 'mid', lag], ['wing_tip', 'tip', lag * 2]]) out[`${side}_${bone}`] = { rotation: keys(...list.map(([t, w, e]) => [late(t, d), w[part][0], w[part][1] * f, w[part][2] * f, e])) };
        const open = fan(list.map(([t, w, e]) => [late(t, lag * 2.4), w.open, e]));
        for (const b in open) out[b.replace('right', side)] = { rotation: open[b].rotation.map(([t, v, e]) => [t, [v[0], v[1] * f, v[2]], e]) };
        return out;
    };
    const wings = (list, lag) => ({ ...one('right', list, lag), ...one('left', list, lag) });
    const flap = (L, turns, amp, base = HOLD, phase = 0) => both({
        right_wing: { rotation: wave(L, [6 * amp, 10 * amp, 34 * amp], { turns, phase, base: base.arm }) },
        right_wing_mid: { rotation: wave(L, [0, 4 * amp, 18 * amp], { turns, phase: phase + 0.13, base: base.mid }) },
        right_wing_tip: { rotation: wave(L, [0, 5 * amp, 24 * amp], { turns, phase: phase + 0.25, base: base.tip }) },
        ...fan([[0, base.open], [L, base.open]]),
    });
    // Las puntas de las plumas y la cresta: arden, así que no paran.
    const burn = (L, turns, amp = 1) => {
        const out = {};
        for (let i = 1; i <= 5; i++) for (const [side, p] of [['right', 0], ['left', 0.37]]) out[`${side}_ember_${i}`] = { rotation: wave(L, [11 * amp, 0, 6 * amp], { turns, phase: i * 0.16 + p }) };
        [['crest_1', 0], ['right_crest', 0.2], ['left_crest', 0.45]].forEach(([b, p]) => { out[b] = { rotation: wave(L, [6 * amp, 3 * amp, 0], { turns, phase: p }) }; out[b + '_end'] = { rotation: wave(L, [13 * amp, 8 * amp, 0], { turns, phase: p + 0.2 }) }; });
        return out;
    };
    const lids = (...l) => both({ right_lid: { scale: keys(...l.map(([t, k, e]) => [t, 1, 0.1 + 1.25 * k, 1, e])) } });
    const jaw = (...l) => ({ jaw: { rotation: keys(...l.map(([t, a, e]) => [t, -a, 0, 0, e])) } });
    const legs = (...l) => both({ right_thigh: { rotation: keys(...l.map(([t, a, , , e]) => [t, a, 0, 0, e])) }, right_shank: { rotation: keys(...l.map(([t, , b, , e]) => [t, b, 0, 0, e])) }, right_foot: { rotation: keys(...l.map(([t, , , c, e]) => [t, c, 0, 0, e])) } });
    const dangle = (L, turns, amp, [a, b, c] = [0, 0, 0]) => Object.fromEntries([['right', 0], ['left', 0.4]].flatMap(([k, p]) => [[`${k}_thigh`, { rotation: wave(L, [amp, 0, 0], { turns, phase: p, base: [a, 0, 0] }) }], [`${k}_shank`, { rotation: wave(L, [amp * 1.4, 0, 0], { turns, phase: p + 0.16, base: [b, 0, 0] }) }], [`${k}_foot`, { rotation: wave(L, [amp * 1.6, 0, 0], { turns, phase: p + 0.3, base: [c, 0, 0] }) }]]));
    // Las cintas: una ola lenta que nace en la rabadilla. bend(i, k, t) las lleva a otra postura.
    const trains = (L, turns, rise, side, each, base, bend = (h, i, n, t, left) => h) => Object.assign({}, ...Object.entries(TRAINS).map(([name, [rest, p]]) => s.flow(s.names(name, rest.length), 1, rest, L, t => rest.map((h, i) => {
        const [e, a] = bend(h, i, rest.length, t, name.startsWith('left') ? -1 : name === 'train' ? 0 : 1), k = 0.35 + 0.65 * i / rest.length;
        return [e + rise * k * sin(turns * t / L - i * 0.11 - p), a + side * k * sin(turns * t / L - i * 0.11 - p + 0.25)];
    }), { turns, each, base })));
    const neck = (list, base) => s.poses(NECK, -1, REST.neck, list, base);
    const N = REST.neck, turnTo = (l, a, up = 0, roll = 0) => l.map(([e, y], i) => [e + up * i / 4, y + a * [0.1, 0.25, 0.45, 0.7, 1][i], i === 4 ? roll : 0]);
    const bump = (t, a, b, c, d) => { const q = v => { v = Math.max(0, Math.min(1, v)); return v * v * (3 - 2 * v); }; return q((t - a) / (b - a)) * (1 - q((t - c) / (d - c))); };
    const curve = (L, n, f) => Array.from({ length: n + 1 }, (_, i) => [R(L * i / n), f(i === n ? 0 : L * i / n).map(R), 'smooth']);

    // ── En reposo: tres aleteos largos; se deja caer con las alas en alto y de un golpe vuelve a su sitio. Abre los ojos solo entonces ─
    {
        const L = 4, amp = t => 0.62 * (1 - 0.8 * bump(t, 1.7, 2.1, 2.7, 2.9)) + 0.5 * bump(t, 2.8, 2.95, 3.3, 3.8), ph = t => 4 * t / L, drop = t => bump(t, 1.8, 2.75, 2.85, 3.25), up = t => bump(t, 1.8, 2.2, 2.6, 2.95);
        const W3 = (d, k) => curve(L, 40, t => { const q = sin(ph(t) - d), a = amp(t), u = up(t); return k(q * a, u); });
        const body = { position: curve(L, 40, t => [0, 1.1 * sin(ph(t) - 0.3) * amp(t) - 5.4 * drop(t) + 1.6 * bump(t, 3.0, 3.25, 3.4, 4), 0]), rotation: curve(L, 40, t => [2.5 * sin(ph(t) - 0.2) * amp(t) + 7 * drop(t), 0, 1.5 * sin(t / L)]) }, b = tilt(body);
        const look = t => 34 * bump(t, 0.3, 0.7, 1.4, 1.8), nod = t => -10 * bump(t, 1.8, 2.3, 2.7, 3.0) + 8 * bump(t, 2.9, 3.1, 3.4, 3.9);
        add('idle', L, true, join({ body }, both({
            right_wing: { rotation: W3(0, (q, u) => [-4 + 6 * q, -12 + 10 * q - 8 * u, 22 + 34 * q + 24 * u]) }, right_wing_mid: { rotation: W3(0.13, (q, u) => [0, 6 + 4 * q, -10 + 20 * q + 4 * u]) }, right_wing_tip: { rotation: W3(0.25, (q, u) => [0, 6 * q, -6 + 26 * q + 6 * u]) },
        }), fan([[0, 0.9], [1.8, 0.9], [2.3, 0.6, 'easeInOutSine'], [2.7, 0.6], [2.95, 1.05, 'easeOutQuad'], [3.6, 0.9, 'easeInOutSine'], [L, 0.9]]), Object.fromEntries(Object.entries(fan([[0, 0.9], [1.8, 0.9], [2.3, 0.6, 'easeInOutSine'], [2.7, 0.6], [2.95, 1.05, 'easeOutQuad'], [3.6, 0.9, 'easeInOutSine'], [L, 0.9]])).map(([k, v]) => [k.replace('right', 'left'), { rotation: v.rotation.map(([t, r, e]) => [t, [r[0], -r[1], r[2]], e]) }])),
            s.flow(NECK, -1, N, L, t => turnTo(N, look(t), nod(t), 0.4 * look(t)).map(([e, a, r], i) => [e + 4 * sin(ph(t) - i * 0.12 - 0.3) * amp(t), a, r]), { each: 32, base: b }),
            trains(L, 2, 9, 11, 16, b, (h, i, n, t) => [h[0] + 26 * drop(t) * (1 - i / n) - 14 * bump(t, 2.9, 3.2, 3.4, 3.95) * (1 - i / n), h[1]]),
            dangle(L, 2, 5), burn(L, 5), lids([0, 0.72], [1.9, 0.72], [2.6, 0.95, 'easeInOutSine'], [2.9, 0.1, 'easeOutQuad'], [3.4, 0.2], [L, 0.72, 'easeInOutSine']), jaw([0, 0], [L, 0])));
    }
    // ── Andar y correr: no hay pasos, hay aleteos. Corriendo se tumba y las cintas van detrás, rectas ─
    const glide = (name, L, turns, pitch, amp, bob, line, wing, streak, leg, look, each) => {
        const body = { position: wave(L, [0, bob, 0], { turns, phase: 0.3, base: [0, 0, 0] }), rotation: wave(L, [3, 0, 0], { turns, phase: 0.2, base: [pitch, 0, 0] }) }, b = tilt(body);
        add(name, L, true, join({ body }, flap(L, turns, amp, wing), s.flow(NECK, -1, N, L, t => line.map(([e, a], i) => [e + 4 * sin(turns * t / L - i * 0.12 - 0.3), a]), { turns, each: 12, base: b }),
            trains(L, turns, 9, 9, each, b, streak), dangle(L, turns, 4, leg), burn(L, turns * 2), look, jaw([0, 0], [L, 0])));
    };
    glide('walk', 1.6, 2, -12, 0.8, 1.2, [[44, 0], [70, 0], [84, 0], [54, 0], [4, 0]], W([4, -14, 20], [0, 6, -8], [0, 0, -4], 0.95), (h, i, n) => [h[0] * 0.6 + 6, h[1] * 0.8], [-10, 6, 0], lids([0, 0.6], [1.6, 0.6]), 12);
    glide('run', 0.6, 1, -34, 1.1, 1.8, [[16, 0], [26, 0], [28, 0], [10, 0], [-4, 0]], W([28, -20, 12], [0, 4, -4], [0, -6, 0], 0.8), (h, i, n) => [h[0] * 0.12 + 2, h[1] * 0.35], [-44, 26, -30], lids([0, 0.3], [0.6, 0.3]), 12);

    // ── Atacar: alza las alas y abre los ojos (aviso); las cierra por delante de un golpe, como quien aviva un fuego ─
    {
        const L = 1, body = { position: keys([0, 0, 0, 0], [0.22, 0, 4, 4, 'easeInOutSine'], [0.34, 0, 4.6, 5], [0.42, 0, 2.4, -6, 'easeInQuad'], [0.58, 0, 3, -5, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']),
            rotation: keys([0, 0, 0, 0], [0.22, 16, 0, 0, 'easeInOutSine'], [0.34, 20, 0, 0], [0.42, -26, 0, 0, 'easeInQuad'], [0.58, -20, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) }, b = tilt(body);
        const WIND = [[70, 0], [98, 0], [112, 0], [70, 0], [0, 0]], HIT = [[20, 0], [34, 0], [36, 0], [16, 0], [-10, 0]];
        add('attack', L, false, join({ body }, wings([[0, HOLD], [0.22, HIGH, 'easeInOutSine'], [0.34, blend(HIGH, WIDE, -0.3)], [0.42, CLAP, 'easeInQuad'], [0.56, blend(CLAP, EGG, 0.25), 'easeOutQuad'], [0.76, WIDE, 'easeInOutSine'], [L, HOLD, 'easeInOutSine']], 0.02),
            neck([[0, N], [0.1, mix(N, WIND, 0.5), 'easeInSine'], [0.22, WIND, 'easeOutSine'], [0.34, WIND], [0.42, HIT, 'easeInQuad'], [0.58, HIT], [0.78, mix(HIT, N, 0.6), 'easeInOutSine'], [L, N, 'easeInOutSine']], b),
            trains(L, 1, 8, 6, 24, b, (h, i, n, t) => { const u = bump(t, 0.05, 0.3, 0.36, 0.46), f = bump(t, 0.36, 0.5, 0.62, 0.95); return [h[0] - 20 * u * (1 - i / n) + (4 - h[0]) * 0.75 * f + 30 * f * i / n, h[1] * (1 + 0.4 * f)]; }),
            legs([0, 0, 0, 0], [0.26, -30, 40, -20, 'easeInOutSine'], [0.42, 46, -10, 30, 'easeInQuad'], [0.6, 40, -6, 24], [L, 0, 0, 0, 'easeInOutSine']), burn(L, 4, 1.3), lids([0, 0.72], [0.2, 0, 'easeOutQuad'], [0.7, 0], [L, 0.72, 'easeInOutSine']), jaw([0, 0], [0.3, 0], [0.42, 34, 'easeOutQuad'], [0.62, 26], [0.8, 0, 'easeInOutSine'], [L, 0])));
    }
    // ── Lanzar: se envuelve en las alas como un huevo y tiembla (aviso); se abre entero, con el cuello en alto ─
    {
        const L = 1.4, HIT = 0.62, body = { position: keys([0, 0, 0, 0], [0.3, 0, -3, 0, 'easeInOutSine'], [0.4, 0, -3.4, 0], [0.45, 0.3, -3.4, 0], [0.5, -0.3, -3.5, 0], [0.55, 0.3, -3.6, 0], [HIT, 0, 5, 0, 'easeOutQuad'], [1.0, 0, 6, 0, 'easeOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rotation: keys([0, 0, 0, 0], [0.3, -10, 0, 0, 'easeInOutSine'], [0.55, -14, 0, 0], [HIT, 18, 0, 0, 'easeOutBack'], [1.0, 14, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) }, b = tilt(body);
        const TUCK = [[40, 0], [72, 0], [60, 0], [-10, 0], [-70, 0]], CRY = [[66, 0], [84, 0], [90, 0], [82, 0], [44, 0]];
        add('cast', L, false, join({ body }, wings([[0, HOLD], [0.12, blend(HOLD, HIGH, 0.5), 'easeInOutSine'], [0.32, EGG, 'easeInOutSine'], [0.56, blend(EGG, HOLD, -0.08)], [HIT, WIDE, 'easeOutQuad'], [0.8, blend(WIDE, HOLD, 0.35), 'easeInOutSine'], [1.02, WIDE, 'easeInOutSine'], [L, HOLD, 'easeInOutSine']], 0.018),
            neck([[0, N], [0.16, mix(N, TUCK, 0.5), 'easeInSine'], [0.32, TUCK, 'easeOutSine'], [0.56, TUCK], [HIT, CRY, 'easeOutQuad'], [1.02, CRY], [1.2, mix(CRY, N, 0.6), 'easeInOutSine'], [L, N, 'easeInOutSine']], b),
            trains(L, 1, 7, 6, 30, b, (h, i, n, t, k) => { const u = bump(t, 0.05, 0.34, 0.56, 0.64), f = bump(t, 0.56, 0.7, 1.0, 1.35); return [h[0] + (-30 + 26 * i - h[0]) * 0.55 * u + (26 - i * 3 - h[0]) * 0.7 * f, h[1] * (1 - 0.6 * u) + 26 * k * f]; }),
            legs([0, 0, 0, 0], [0.32, 50, -70, 20, 'easeInOutSine'], [0.56, 54, -76, 20], [HIT, -14, 6, -10, 'easeOutBack'], [1.0, -10, 4, -8], [L, 0, 0, 0, 'easeInOutSine']), burn(L, 6, 1.3), lids([0, 0.72], [0.3, 1.02, 'easeInOutSine'], [0.56, 1.02], [HIT, 0, 'easeOutQuad'], [1.0, 0.05], [L, 0.72, 'easeInOutSine']), jaw([0, 0], [0.56, 0], [HIT, 40, 'easeOutBack'], [1.0, 32], [1.2, 0, 'easeInOutSine'], [L, 0])));
    }
    // ── La ráfaga: un ala, la otra y las garras, cada 0,15 s; al final se encoge en un ascua y revienta abierto ─
    const FIGHT = [[40, 0], [66, 0], [80, 0], [40, 0], [-4, 0]], CUT = W([52, 74, 0], [0, 10, -34], [0, 8, -26], 1), DRAW = W([-6, -40, 52], [0, 10, 8], [0, 8, 10], 1);
    {
        const L = 0.5, body = { position: keys([0, 0, -2, 0], [0.32, 0, 4, 0, 'easeOutCubic'], [L, 0, 4, 2, 'easeInOutSine']), rotation: keys([0, -20, 0, 0], [0.32, 12, 0, 0, 'easeOutCubic'], [L, 8, 0, 0]) }, b = tilt(body);
        add('rush_wind', L, 'hold', join({ root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 8, 20], [0.3, 0, 0, 2, 'easeOutCubic'], [L, 0, 0, 4, 'easeInOutSine']) }, body }, wings([[0, EGG], [0.14, EGG], [0.32, HIGH, 'easeOutBack'], [L, DRAW, 'easeInOutSine']], 0.015),
            neck([[0, FIGHT.map(([e], i) => [e - i * 18, 0])], [0.3, FIGHT, 'easeOutCubic'], [L, FIGHT]], b), trains(L, 1, 8, 8, 12, b, h => [h[0] * 0.5 + 10, h[1] * 1.3]), legs([0, 40, -60, 0], [0.34, 0, 0, 0, 'easeOutQuad'], [L, 10, -10, 0]), burn(L, 3, 1.3), lids([0, 1], [0.3, 0, 'easeOutQuad'], [L, 0]), jaw([0, 0], [0.4, 24, 'easeOutQuad'], [L, 18])));
    }
    {
        const L = 1.5, B = 0.15, ORDER = ['right', 'left', 'feet', 'right', 'left', 'feet', 'right', 'left'], r = [[0, DRAW]], l = [[0, DRAW]], p = [[0, 0, 4, 2]], q = [[0, 8, 0, 0]], f = [[0, 10, -10, 0]];
        ORDER.forEach((who, i) => {
            const t = R(i * B), hit = R(t + 0.06), end = R(t + 0.14);
            for (const [side, list] of [['right', r], ['left', l]]) if (who === side) { if (t > 0) list.push([R(t - 0.05), DRAW, 'easeInOutSine']); list.push([hit, CUT, 'easeInQuad'], [end, blend(CUT, EGG, 0.3)], [R(t + 0.26), HOLD, 'easeOutQuad']); }
            const k = who === 'right' ? 1 : who === 'left' ? -1 : 0;
            p.push([hit, 0, k ? 3 : 6, -3, 'easeInQuad'], [end, 0, 4, 1, 'easeOutQuad']);
            q.push([hit, k ? -10 : 30, 30 * k, -14 * k, 'easeInQuad'], [end, 6, 6 * k, 0, 'easeOutQuad']);
            if (!k) f.push([t, -20, 40, -20, 'easeInOutSine'], [hit, 60, -14, 34, 'easeInQuad'], [end, 52, -10, 28], [R(t + 0.28), 10, -10, 0, 'easeInOutSine']);
        });
        const last = v => v[0] < 1.2;
        const close = list => [...list.filter(last), [1.31, EGG, 'easeInOutSine'], [1.36, EGG], [1.42, WIDE, 'easeOutQuad'], [L, blend(WIDE, HIGH, 0.3)]];
        const body = { position: keys(...p.filter(last), [1.31, 0, 1, 6, 'easeInOutSine'], [1.36, 0, 1, 6], [1.42, 0, 5, -8, 'easeOutQuad'], [L, 0, 5, -8.4]), rotation: keys(...q.filter(last), [1.31, -16, 0, 0, 'easeInOutSine'], [1.36, -16, 0, 0], [1.42, 14, 0, 0, 'easeOutQuad'], [L, 12, 0, 0]) }, b = tilt(body);
        add('rush', L, 'hold', join({ body, root: { scale: keys([0, 1, 1, 1], [1.2, 1, 1, 1], [1.32, 0.72, 0.72, 0.72, 'easeInOutSine'], [1.36, 0.7, 0.7, 0.7], [1.42, 1.16, 1.16, 1.16, 'easeOutQuad'], [L, 1.1, 1.1, 1.1]), position: keys([0, 0, 0, 4], [1.2, 0, 0, 4], [1.32, 0, 6, 4, 'easeInOutSine'], [1.42, 0, 0, 4, 'easeOutQuad'], [L, 0, 0, 4]) } }, one('right', close(r), 0.012), one('left', close(l), 0.012),
            neck([[0, FIGHT], ...ORDER.flatMap((who, i) => [[R(i * B + 0.06), turnTo(FIGHT, who === 'right' ? -18 : who === 'left' ? 18 : 0, -10), 'easeInQuad'], [R(i * B + 0.14), FIGHT, 'easeOutQuad']]).filter(last), [1.31, FIGHT.map(([e], i) => [e - i * 18, 0]), 'easeInOutSine'], [1.36, FIGHT.map(([e], i) => [e - i * 18, 0])], [1.42, [[60, 0], [80, 0], [86, 0], [60, 0], [14, 0]], 'easeOutQuad'], [L, [[60, 0], [80, 0], [86, 0], [60, 0], [14, 0]]]], b),
            trains(L, 5, 10, 14, 8, b, (h, i, n, t, k) => { const up = bump(t, 0.02, 0.24, 9, 10), f = bump(t, 1.36, 1.44, 2, 3); return [(h[0] * 0.5 + 10) * (1 - up) + (30 + 9 * i) * up, h[1] * 1.3 * (1 - up) + 14 * k * up + 14 * k * f]; }), // en alto: hacia atrás te taparían a ti los ojos
            legs(...f.filter(last), [1.31, 50, -76, 20, 'easeInOutSine'], [1.36, 50, -76, 20], [1.42, 6, 0, 10, 'easeOutQuad'], [L, 6, 0, 10]), burn(L, 10, 1.4), lids([0, 0], [1.24, 0], [1.31, 1], [1.36, 1], [1.42, 0], [L, 0]), jaw([0, 18], [1.24, 18], [1.32, 0, 'easeInOutSine'], [1.36, 0], [1.42, 42, 'easeOutQuad'], [L, 38])));
    }
    // ── Fundirse: abre las alas despacio, inclina la cabeza ante ti, se envuelve en ellas y se apaga hasta quedar en un ascua, que te entra por la espalda ─
    {
        const L = 2, IN = 1, body = { position: keys([0, 0, 0, 0], [0.34, 0, 3, 0, 'easeInOutSine'], [0.7, 0, 0, 0, 'easeInOutSine'], [IN, 0, -10, 0, 'easeInOutSine'], [L, 0, -10, 0]), rotation: keys([0, 0, 0, 0], [0.34, 6, 0, 0, 'easeInOutSine'], [0.62, -14, 0, 0, 'easeInOutSine'], [IN, -10, 200, 0, 'easeInCubic'], [L, -10, 200, 0]) }, b = tilt({ rotation: body.rotation.map(([t, v, e]) => [t, [v[0], 0, 0], e]) });
        const BOW = [[34, 0], [30, 0], [4, 0], [-40, 0], [-74, 0]], TUCK = [[40, 0], [72, 0], [60, 0], [-10, 0], [-70, 0]];
        add('fuse', L, 'hold', join({ root: { position: keys([0, 0, 0, 0], [0.4, 0, 0, 0], [0.72, 0, 0, -14, 'easeInOutSine'], [IN, 0, 12, -34, 'easeInQuad'], [L, 0, 12, -34]), scale: keys([0, 1, 1, 1], [0.66, 1, 1, 1], [0.84, 0.6, 0.6, 0.6, 'easeInOutSine'], [IN, 0.12, 0.12, 0.12, 'easeInQuad'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) }, body },
            wings([[0, HOLD], [0.34, WIDE, 'easeInOutSine'], [0.48, WIDE], [0.76, EGG, 'easeInOutSine'], [L, EGG]], 0.03), neck([[0, N], [0.18, mix(N, [[60, 0], [84, 0], [96, 0], [70, 0], [20, 0]], 1), 'easeInOutSine'], [0.34, mix(N, BOW, 0.4), 'easeInSine'], [0.5, BOW, 'easeOutSine'], [0.6, BOW], [0.78, TUCK, 'easeInOutSine'], [L, TUCK]], b),
            trains(L, 2, 8, 8, 20, b, (h, i, n, t, k) => { const u = bump(t, 0.5, 0.8, 3, 4), f = bump(t, 0.05, 0.35, 0.5, 0.75); return [h[0] + (-30 + 26 * i - h[0]) * 0.55 * u + 8 * f, h[1] * (1 - 0.6 * u) + 18 * k * f]; }),
            legs([0, 0, 0, 0], [0.5, 4, 0, 0], [0.78, 50, -70, 20, 'easeInOutSine'], [L, 50, -70, 20]), burn(L, 8, 1.2), lids([0, 0.72], [0.2, 0.1, 'easeInOutSine'], [0.4, 0.2], [0.56, 1.02, 'easeInOutSine'], [L, 1.02]), jaw([0, 0], [L, 0])));
    }
};
