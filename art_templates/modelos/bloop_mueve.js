// Cómo se mueve el Bloop: lo justo. Se arrastra con los remos, escucha con una oreja y con la otra, y si algo suena se las tapa. Deprisa solo tiene una
// cosa: la boca. Avisa siempre tapándose las orejas o abriéndola, y al fundirse se hunde como una ballena y sale por debajo de ti.
'use strict';
const { at } = require('./patas');
module.exports = (m, { both, keys, ramp, wave }, s, arms, { TAIL, PIVOT, CURL }) => {
    const TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), R = v => Math.round(v * 1000) / 1000, sm = v => v * v * (3 - 2 * v), SIDES = ['right', 'left'];
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
    const join = (...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; return out; };
    const frame = tracks => t => ({ r: at((tracks || {}).rotation, t), p: (tracks || {}).position ? at(tracks.position, t) : [0, 0, 0] });

    // La boca: cuánto sube lo de arriba y cuánto baja lo de abajo. tilt: hacia qué lado muerde.
    const mouth = (...l) => ({ head: { rotation: keys(...l.map(([t, up, , e, tilt = 0]) => [t, up, 0, tilt, e])) }, jaw: { rotation: keys(...l.map(([t, , down, e]) => [t, -down, 0, 0, e])) } });
    const lids = (...l) => both({ right_lid: { scale: keys(...l.map(([t, k, e]) => [t, 1, 0.7 + 2.1 * k, 1, e])) } }); // 0 abierto, 1 cerrado
    const swell = (...l) => ({ throat: { scale: keys(...l.map(([t, x, y, e]) => [t, x, y, 1, e])) } });
    const gulp = (...l) => ({ belly: { scale: keys(...l.map(([t, k, e]) => [t, k, k, 1, e])) } });
    // Las orejas: [oreja, punta]. Tapadas, escuchando, echadas atrás o tiesas.
    const EARS = { rest: [[0, 0, 0], [0, 0, 0]], shut: [[0, 58, -120], [0, 0, -8]], listen: [[0, 66, 16], [0, 18, 10]], back: [[0, -34, -14], [0, -14, -6]], up: [[0, 10, 34], [0, 0, 12]], low: [[0, -10, -34], [0, 0, -16]] };
    const ear = (side, l) => {
        const f = side === 'right' ? 1 : -1, end = l[l.length - 1][0], late = t => t === 0 || t === end ? t : R(Math.min(end - 0.001, t + 0.03));
        const put = (k, when) => l.map(([t, n, e]) => { const v = (typeof n === 'string' ? EARS[n] : n)[k]; return [when(t), [v[0], v[1] * f, v[2] * f], e]; });
        return { [`${side}_ear`]: { rotation: put(0, t => t) }, [`${side}_ear_tip`]: { rotation: put(1, late) } };
    };
    const ears = (...l) => join(...SIDES.map(k => ear(k, l)));
    const flick = (n, y, z) => EARS[n].map((v, i) => [v[0], v[1] + y * (i + 1) * 0.6, v[2] + z * (i + 1) * 0.6]);
    const tail = (...l) => s.poses(s.names('tail', 4), 1, TAIL, l);
    const wag = (e, a) => TAIL.map(([x, y], i) => [x + e * (i + 1) / 4, y + a * (i + 1) / 4]);
    const swim = (L, turns, e, a, lift = 0) => s.flow(s.names('tail', 4), 1, TAIL, L, t => TAIL.map(([x], i) => [x + lift * (i + 1) / 4 + e * (0.3 + i * 0.23) * sin(turns * t / L - i * 0.1), a * (0.3 + i * 0.23) * sin(turns * t / L - i * 0.1 + 0.2)]), { turns });
    const fluke = (...l) => both({ right_fluke: { rotation: keys(...l.map(([t, x, z, e]) => [t, x, 0, z, e])) } });
    const beat = (L, turns, x, z, p = 0) => both({ right_fluke: { rotation: wave(L, [x, 0, z], { turns, phase: p }) } });
    const bell = (L, turns, amp) => ({ bell: { rotation: wave(L, [amp, 0, amp * 0.7], { turns, phase: 0.2 }) } });
    // Los aros, dentro: laten sin salir. Y sueltos: salen por la boca uno detrás de otro, cada vez más grandes.
    const hum = (L, turns, amp) => Object.fromEntries([1, 2, 3].map(i => [`ring_${i}`, { scale: wave(L, [amp, amp, 0], { turns, phase: i * 0.22, base: [1, 1, 1] }) }]));
    const loose = (t0, far, big, end, gap = 0.09) => Object.fromEntries([1, 2, 3].map(i => {
        const t = R(t0 + (i - 1) * gap), base = [1, 1.5, 3][i - 1];
        return [`ring_${i}`, { position: keys([0, 0, 0, 0], [t, 0, 0, 0], [R(t + 0.36), 0, 0, -far, 'easeOutQuad'], [R(t + 0.37), 0, 0, 0], [end, 0, 0, 0]), scale: keys([0, 1, 1, 1], [t, 1, 1, 1], [R(t + 0.3), big * base, big * base, 1, 'easeOutQuad'], [R(t + 0.36), 0, 0, 0, 'easeInQuad'], [R(Math.max(t + 0.38, end - 0.12)), 0, 0, 0], [end, 1, 1, 1]) }];
    }));

    // Los remos, apoyados mientras el cuerpo hace lo que quiera
    const move = (foot, x, y, z) => [foot[0] + x, foot[1] + y, foot[2] + z];
    const stand = (L, body, n, extra = () => ({})) => join(...SIDES.map(k => {
        const a = arms[k], list = [];
        for (let i = 0; i <= n; i++) { const t = L * i / n, { x = 0, y = 0, z = 0, tip = 0 } = extra(t, k); list.push([R(t), a.planted(move(a.foot, x * (a.left ? -1 : 1), y, z), body(t), [[CURL[0][0] + tip, CURL[0][1]]])]); }
        return a.poses(list, body);
    }));
    const gait = (L, part, stride, lift, off, body, n = 20) => stand(L, body, n, (t, k) => {
        const v = ((t >= L ? 0 : t / L) + off[k]) % 1, up = v > part ? (v - part) / (1 - part) : 0;
        return { y: lift * Math.sin(Math.PI * up), z: v <= part ? stride * (v / part - 0.5) : stride * (0.5 - sm(up)), tip: -34 * Math.sin(Math.PI * up) };
    });

    // ── En reposo: respira por la garganta, escucha con una oreja, luego con la otra… y algo suena ─
    {
        const L = 4, body = { position: keys([0, 0, 0, 0], [1, 0, 0.5, 0, 'easeInOutSine'], [2, 0, 0, 0, 'easeInOutSine'], [2.34, 0, 0.1, 0], [2.46, 0, -0.5, 1.4, 'easeOutQuad'], [3, 0, -0.4, 1.2, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.7, 1, -4, 1.4, 'easeInOutSine'], [1.3, 1, -4, 1.4], [1.8, 1, 4, -1.4, 'easeInOutSine'], [2.32, 1, 4, -1.4], [2.46, 0, 0, 0, 'easeOutQuad'], [L, 0, 0, 0]) }, f = frame(body);
        add('idle', L, true, join({ body }, stand(L, f, 24), mouth([0, 0, 0], [2.32, 0, 0], [2.44, -1, 0, 'easeOutQuad'], [3, -1, 0], [L, 0, 0, 'easeInOutSine']),
            ear('right', [[0, 'rest'], [0.5, 'listen', 'easeInOutSine'], [0.62, flick('listen', 14, 6), 'easeOutQuad'], [0.74, 'listen'], [1.3, 'listen'], [1.6, 'rest', 'easeInOutSine'], [2.3, 'rest'], [2.42, 'shut', 'easeInQuad'], [3.1, 'shut'], [3.5, flick('low', 0, 0), 'easeInOutSine'], [L, 'rest', 'easeInOutSine']]),
            ear('left', [[0, 'rest'], [1, flick('rest', -6, -6), 'easeInOutSine'], [1.5, 'listen', 'easeInOutSine'], [1.94, flick('listen', 14, 6), 'easeOutQuad'], [2.06, 'listen'], [2.32, 'listen'], [2.44, 'shut', 'easeInQuad'], [3.3, 'shut'], [3.7, flick('low', 0, 0), 'easeInOutSine'], [L, 'rest', 'easeInOutSine']]),
            { right_lid: { scale: keys([0, 1, 1.4, 1], [0.8, 1, 1.4, 1], [0.92, 1, 2.8, 1, 'easeInQuad'], [1.1, 1, 1.4, 1, 'easeOutQuad'], [2.3, 1, 1.1, 1], [2.42, 1, 2.9, 1, 'easeInQuad'], [3.1, 1, 2.9, 1], [3.4, 1, 1.2, 1, 'easeInOutSine'], [L, 1, 1.4, 1, 'easeInOutSine']) }, left_lid: { scale: keys([0, 1, 1.4, 1], [0.8, 1, 1.4, 1], [0.92, 1, 2.8, 1, 'easeInQuad'], [1.1, 1, 1.4, 1, 'easeOutQuad'], [2.3, 1, 1.1, 1], [2.42, 1, 2.9, 1, 'easeInQuad'], [3.4, 1, 2.9, 1], [3.7, 1, 1.4, 1, 'easeInOutSine'], [L, 1, 1.4, 1]) } },
            swell([0, 1, 1], [1, 1.06, 1.12, 'easeInOutSine'], [2, 1, 1, 'easeInOutSine'], [2.44, 0.97, 0.92, 'easeOutQuad'], [3, 1.06, 1.1, 'easeInOutSine'], [L, 1, 1, 'easeInOutSine']),
            tail([0, TAIL], [1.1, wag(-10, 14), 'easeInOutSine'], [2.2, wag(6, -10), 'easeInOutSine'], [2.46, wag(30, -4), 'easeOutQuad'], [3.1, wag(20, 0), 'easeInOutSine'], [L, TAIL, 'easeInOutSine']),
            fluke([0, 0, 0], [1.2, 8, 8, 'easeInOutSine'], [2.3, -6, -6, 'easeInOutSine'], [2.46, 20, 16, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']), hum(L, 4, 0.06),
            { bell: { rotation: keys([0, 0, 0, 0], [1.2, 6, 0, 5, 'easeInOutSine'], [2.4, -5, 0, -4, 'easeInOutSine'], [2.56, 22, 0, 12, 'easeOutQuad'], [2.8, -14, 0, -8, 'easeInOutSine'], [3.05, 9, 0, 5, 'easeInOutSine'], [3.3, -5, 0, -3, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) } }));
    }

    // ── Andar: tira de un remo y luego del otro, y el cuerpo entero se balancea ─
    {
        const L = 1.2, body = { position: wave(L, [0, 0.5, 0], { turns: 2, phase: 0.1, base: [0, 0.8, 0] }), rotation: wave(L, [0, 6, 3.4], { phase: 0.06 }) }, f = frame(body);
        add('walk', L, true, join({ body }, gait(L, 0.62, 10, 3.4, { right: 0, left: 0.5 }, f), mouth([0, 0, 0], [0.3, 1.4, 0, 'easeInOutSine'], [0.6, 0, 0, 'easeInOutSine'], [0.9, 1.4, 0, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
            both({ right_ear: { rotation: wave(L, [0, 7, 8], { turns: 2, base: [0, -6, -8] }) }, right_ear_tip: { rotation: wave(L, [0, 8, 12], { turns: 2, phase: 0.2 }) } }), lids([0, 0.36], [L, 0.36]), swell([0, 1, 1], [0.6, 1.05, 1.06, 'easeInOutSine'], [L, 1, 1, 'easeInOutSine']), swim(L, 1, 7, 24), beat(L, 1, 8, 7, 0.3), bell(L, 2, 9), hum(L, 1, 0.05)));
    }
    // ── Correr: a barrigazos, como una foca ─
    {
        const L = 0.64, body = { position: keys([0, 0, 0.4, 0], [0.1, 0, 0, 0, 'easeOutQuad'], [0.22, 0, 1.4, 0, 'easeInQuad'], [0.4, 0, 6, 0, 'easeOutQuad'], [0.56, 0, 2.6, 0, 'easeInQuad'], [L, 0, 0.4, 0]), rotation: keys([0, -1.6, 0, 0], [0.1, 1, 0, 0, 'easeOutQuad'], [0.26, 11, 0, 0, 'easeInOutSine'], [0.42, 5, 0, 0, 'easeInOutSine'], [L, -1.6, 0, 0, 'easeInOutSine']) }, f = frame(body);
        add('run', L, true, join({ body }, gait(L, 0.4, 15, 6, { right: 0.02, left: 0 }, f, 24), mouth([0, 0, 0], [0.12, 0, 0], [0.4, 9, 4, 'easeInOutSine'], [0.58, 10, 3], [L, 0, 0, 'easeInQuad']),
            both({ right_ear: { rotation: keys([0, 0, -36, -26], [0.12, 0, -30, -40, 'easeOutQuad'], [0.4, 0, -38, 14, 'easeInOutSine'], [L, 0, -36, -26, 'easeInOutSine']) }, right_ear_tip: { rotation: keys([0, 0, -10, 4], [0.16, 0, -8, -24, 'easeOutQuad'], [0.46, 0, -14, 20, 'easeInOutSine'], [L, 0, -10, 4, 'easeInOutSine']) } }), lids([0, 0.3], [L, 0.3]),
            swell([0, 1.04, 1], [0.1, 1.14, 0.9, 'easeOutQuad'], [0.4, 0.98, 1.1, 'easeInOutSine'], [L, 1.04, 1, 'easeInQuad']), gulp([0, 1], [0.12, 1.06, 'easeOutQuad'], [0.4, 0.98, 'easeInOutSine'], [L, 1]),
            tail([0, wag(-14, 0)], [0.14, wag(-24, 0), 'easeOutQuad'], [0.42, wag(16, 0), 'easeInOutSine'], [L, wag(-14, 0), 'easeInOutSine']), fluke([0, -8, 0], [0.16, -24, -10, 'easeOutQuad'], [0.44, 22, 10, 'easeInOutSine'], [L, -8, 0, 'easeInOutSine']), bell(L, 1, 20), hum(L, 1, 0.05)));
    }

    // ── Atacar: abre la boca entera y se queda así (aviso); la cierra de golpe con todo el cuerpo detrás, y traga ─
    {
        const L = 1, body = { position: keys([0, 0, 0, 0], [0.24, 0, 1.6, 4, 'easeInOutSine'], [0.35, 0, 2, 5], [0.42, 0, 1.4, -8, 'easeInQuad'], [0.5, 0, 0.4, -8, 'easeOutQuad'], [0.68, 0, 0.8, -4, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rotation: keys([0, 0, 0, 0], [0.24, 13, 0, 0, 'easeInOutSine'], [0.35, 15, 0, 0], [0.42, 1, 0, 0, 'easeInQuad'], [0.5, -0.6, 0, 0], [0.62, 9, 0, 0, 'easeInOutSine'], [0.76, 6, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, f = frame(body);
        add('attack', L, false, join({ body }, stand(L, f, 28, t => ({ z: -6 * sm(ramp(t, 0.34, 0.42)) * (1 - sm(ramp(t, 0.72, 0.95))), y: 2.4 * Math.sin(Math.PI * ramp(t, 0.34, 0.44)) + 2 * Math.sin(Math.PI * ramp(t, 0.74, 0.95)) })),
            mouth([0, 0, 0], [0.24, 44, 13, 'easeInOutSine'], [0.35, 52, 15], [0.42, -2, 0, 'easeInQuad'], [0.47, 5, 0, 'easeOutQuad'], [0.53, -1, 0, 'easeInQuad'], [0.64, 4, 0, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
            ears([0, 'rest'], [0.22, 'up', 'easeInOutSine'], [0.35, flick('up', 8, 4)], [0.42, 'back', 'easeInQuad'], [0.56, 'low', 'easeOutQuad'], [L, 'rest', 'easeInOutSine']), lids([0, 0.33], [0.2, 0, 'easeOutQuad'], [0.38, 0], [0.43, 1, 'easeInQuad'], [0.74, 0.9], [L, 0.33, 'easeInOutSine']),
            swell([0, 1, 1], [0.35, 0.94, 0.9, 'easeInOutSine'], [0.42, 1.04, 1], [0.52, 1.24, 1.16, 'easeOutQuad'], [0.66, 1.3, 1.2, 'easeInOutSine'], [0.8, 1, 1, 'easeInQuad'], [L, 1, 1]), gulp([0, 1], [0.66, 1], [0.8, 1.16, 'easeInOutSine'], [L, 1, 'easeInOutSine']),
            tail([0, TAIL], [0.3, wag(-26, 0), 'easeInOutSine'], [0.35, wag(-28, 0)], [0.45, wag(44, 0), 'easeInQuad'], [0.62, wag(-8, 0), 'easeOutQuad'], [L, TAIL, 'easeInOutSine']), fluke([0, 0, 0], [0.34, -16, 0, 'easeInOutSine'], [0.47, 34, 12, 'easeInQuad'], [0.66, -10, 0, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']),
            hum(L, 3, 0.1), bell(L, 2, 14)));
    }

    // ── Lanzar: se tapa las orejas, cierra los ojos y se le hincha la garganta (aviso); y suelta todo el ruido que lleva dentro ─
    {
        const L = 1.4, HIT = 0.62, shake = [0.46, 0.49, 0.52, 0.55].map((t, i) => [t, i % 2 ? -1 : 1]), body = { position: keys([0, 0, 0, 0], [0.42, 0, 2.2, 5, 'easeInOutSine'], [0.56, 0, 2.6, 6], [HIT, 0, 2.6, -3, 'easeOutQuad'], [0.98, 0, 2, 3, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rotation: keys([0, 0, 0, 0], [0.42, 1, 0, 0, 'easeInOutSine'], ...shake.map(([t, k]) => [t, 1, 0, 1.6 * k]), [HIT, 14, 0, 0, 'easeOutQuad'], [0.98, 11, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) }, f = frame(body);
        add('cast', L, false, join({ body }, stand(L, f, 28), mouth([0, 0, 0], [0.42, -2, 0, 'easeInOutSine'], [0.57, -2, 0], [HIT, 54, 14, 'easeOutQuad'], [0.7, 48, 12], [0.78, 53, 14], [0.86, 48, 12], [1, 46, 11], [1.16, 0, 0, 'easeInQuad'], [1.2, 3, 0], [L, 0, 0, 'easeInOutSine']),
            ears([0, 'rest'], [0.26, 'shut', 'easeInOutSine'], [0.56, 'shut'], [HIT + 0.04, 'back', 'easeOutQuad'], [0.72, flick('back', -10, 12)], [0.82, flick('back', 6, -6)], [0.92, flick('back', -10, 10)], [1.04, 'back'], [L, 'rest', 'easeInOutSine']),
            lids([0, 0.33], [0.28, 1, 'easeInOutSine'], [0.57, 1], [HIT, 0, 'easeOutQuad'], [1, 0.1], [1.18, 1, 'easeInQuad'], [L, 0.33, 'easeInOutSine']),
            swell([0, 1, 1], [0.42, 1.3, 1.5, 'easeInOutSine'], [0.56, 1.36, 1.62], [HIT, 0.92, 0.8, 'easeInQuad'], [1, 0.95, 0.9], [L, 1, 1, 'easeInOutSine']), gulp([0, 1], [0.3, 1.12, 'easeInOutSine'], [0.56, 1.04], [L, 1]),
            tail([0, TAIL], [0.42, wag(36, 0), 'easeInOutSine'], [0.56, wag(42, 0)], [HIT + 0.04, wag(-46, 0), 'easeOutQuad'], [0.98, wag(-34, 0), 'easeInOutSine'], [L, TAIL, 'easeInOutSine']), fluke([0, 0, 0], [0.5, 26, 14, 'easeInOutSine'], [0.68, -26, -8, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']), loose(HIT, 40, 2.3, L), bell(L, 4, 18)));
    }

    // ── La ráfaga: delante de ti, a bocados, uno cada 0,15 s, ladeándose a un lado y a otro. Al final no muerde: suelta el grito ─
    const HANG = { right: [[-10, 20], [-34, 26], [-50, 10], [-40, 0]] };
    const loosePaddles = (L, turns, amp) => join(...SIDES.map((k, j) => { const a = arms[k], n = 8 * turns; return a.fixed(Array.from({ length: n + 1 }, (_, i) => [R(L * i / n), HANG.right.map(([r, w], q) => [r + amp * (0.4 + q * 0.3) * sin(turns * (i % n) / n - q * 0.1 + j * 0.5), w])])); }));
    {
        const L = 0.5;
        add('rush_wind', L, 'hold', join({ root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 6, 24], [0.3, 0, 8, 6, 'easeOutCubic'], [L, 0, 8, 10, 'easeInOutSine']) },
            body: { rotation: keys([0, -14, 0, 0], [0.34, 12, 0, 0, 'easeOutCubic'], [L, 14, 0, 0]) } }, mouth([0, 0, 0], [0.14, 0, 0], [0.38, 50, 16, 'easeOutBack'], [L, 48, 16]), loosePaddles(L, 1, 8),
            ears([0, 'shut'], [0.3, 'up', 'easeOutBack'], [L, 'up']), lids([0, 1], [0.3, 0, 'easeOutQuad'], [L, 0]), swell([0, 1, 1], [0.4, 0.95, 0.9], [L, 0.95, 0.9]), tail([0, wag(20, 0)], [0.36, wag(-30, 0), 'easeOutCubic'], [L, wag(-34, 0)]), hum(L, 1, 0.1), bell(L, 1, 16)));
    }
    {
        const L = 1.5, BEAT = 0.15, bite = [[0, 48, 16]], twist = [[0, 14, 0, 0]], root = [[0, 0, 8, 10]], gullet = [[0, 0.95, 0.9]];
        for (let i = 0; i < 8; i++) {
            const t = i * BEAT, k = i % 2 ? -1 : 1;
            if (i) bite.push([R(t), 42, 14, 'easeOutQuad', 6 * k]);
            bite.push([R(t + 0.06), -2, 0, 'easeInQuad', 8 * k], [R(t + 0.085), 4, 0]);
            twist.push([R(t + 0.06), 2, -11 * k, 13 * k, 'easeInQuad'], [R(t + 0.14), 10, 3 * k, -4 * k, 'easeOutQuad']);
            root.push([R(t + 0.06), 1.4 * k, 6.6, -8, 'easeInQuad'], [R(t + 0.14), 0, 8, 1, 'easeOutQuad']);
            gullet.push([R(t + 0.09), 1.06 + i * 0.045, 1.04 + i * 0.05, 'easeOutQuad'], [R(t + 0.14), 1 + i * 0.045, 1 + i * 0.05]);
        }
        bite.push([1.2, 0, 0, 'easeOutQuad'], [1.33, -2, 0], [1.4, 62, 22, 'easeOutQuad'], [1.44, 56, 19], [L, 60, 21]);
        twist.push([1.32, -8, 0, 0, 'easeInOutSine'], [1.41, 18, 0, 0, 'easeOutQuad'], [L, 16, 0, 0]);
        root.push([1.32, 0, 10, 8, 'easeInOutSine'], [1.42, 0, 7, -9, 'easeOutQuad'], [L, 0, 7.4, -7]);
        gullet.push([1.32, 1.42, 1.6, 'easeInOutSine'], [1.42, 0.92, 0.85, 'easeInQuad'], [L, 0.92, 0.85]);
        const shot = Object.fromEntries([1, 2, 3].map(i => { const t = R(1.36 + (i - 1) * 0.02), b = [1, 1.5, 3][i - 1]; return [`ring_${i}`, { position: keys([0, 0, 0, 0], [t, 0, 0, 0], [L, 0, 0, -(34 - i * 8), 'easeOutQuad']), scale: keys([0, 1, 1, 1], [t, 1, 1, 1], [L, (3 - i * 0.6) * b, (3 - i * 0.6) * b, 1, 'easeOutQuad']) }]; }));
        add('rush', L, 'hold', join({ root: { position: keys(...root) }, body: { rotation: keys(...twist) } }, mouth(...bite), loosePaddles(L, 5, 14), swell(...gullet), shot,
            ears([0, 'up'], [0.1, 'back', 'easeOutQuad'], [1.18, 'back'], [1.3, 'shut', 'easeInOutSine'], [1.35, 'shut'], [1.42, 'up', 'easeOutQuad'], [L, flick('up', -8, 6)]), lids([0, 0], [1.2, 0], [1.3, 1, 'easeInOutSine'], [1.36, 1], [1.42, 0, 'easeOutQuad'], [L, 0]),
            s.flow(s.names('tail', 4), 1, TAIL, L, t => TAIL.map(([x], i) => [x - 34 * (i + 1) / 4 + 9 * sin(5 * t / L - i * 0.12), 12 * sin(5 * t / L - i * 0.12 + 0.25)]), { turns: 5, each: 8 }), beat(L, 5, 14, 8), bell(L, 5, 20)));
    }

    // ── Fundirse: levanta las orejas, te oye, y se hunde como una ballena, con la cola en alto. Sale por debajo de ti, con la boca abierta, y la cierra ─
    {
        const L = 2, IN = 1, body = { rotation: keys([0, 0, 0, 0], [0.16, 3, 0, 0, 'easeInOutSine'], [L, 3, 0, 0]) }, f = frame(body);
        add('fuse', L, 'hold', join({ body,
            root: { rotation: keys([0, 0, 0, 0], [0.16, 6, 0, 0, 'easeInOutSine'], [0.46, -62, 0, 0, 'easeInOutSine'], [0.52, -64, 0, 0], [0.53, 90, 0, 0], [L, 90, 0, 0]),
                position: keys([0, 0, 0, 0], [0.16, 0, 1.6, 2, 'easeInOutSine'], [0.32, 0, -4, -6, 'easeInQuad'], [0.52, 0, -46, -14, 'easeInQuad'], [0.53, 0, -46, -42], [0.6, 0, -46, -42], [0.76, 0, 14, -42, 'easeOutQuad'], [0.86, 0, 16, -42, 'easeOutQuad'], [0.95, 0, 11, -42, 'easeInQuad'], [IN, 0, 12, -34, 'easeInQuad'], [L, 0, 12, -34]),
                scale: keys([0, 1, 1, 1], [0.93, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) } },
            join(...SIDES.map(k => arms[k].poses([[0, arms[k].rest], [0.16, arms[k].rest.map(([r, a]) => [r - 4, a]), 'easeInOutSine'], [0.36, [[30, 30], [20, 40], [6, 40], [0, 30]].map(([r, a]) => [r, a * (k === 'left' ? 1 : 1)]), 'easeInOutSine'], [0.7, [[10, 50], [-6, 60], [-20, 60], [-30, 50]], 'easeInOutSine'], [0.95, [[0, -30], [-20, -44], [-30, -50], [-30, -60]], 'easeInQuad'], [L, [[0, -30], [-20, -44], [-30, -50], [-30, -60]]]], f))),
            mouth([0, 0, 0], [0.5, 0, 0], [0.56, 20, 8], [0.78, 58, 40, 'easeOutQuad'], [0.87, 62, 44], [0.95, 0, 0, 'easeInQuad'], [L, 0, 0]),
            ears([0, 'rest'], [0.12, 'up', 'easeOutBack'], [0.22, 'up'], [0.36, 'back', 'easeInOutSine'], [0.6, 'back'], [0.8, 'up', 'easeOutQuad'], [0.95, 'shut', 'easeInQuad'], [L, 'shut']), lids([0, 0.33], [0.14, 0, 'easeOutQuad'], [0.24, 0], [0.4, 0.6], [0.8, 0], [0.95, 1, 'easeInQuad'], [L, 1]),
            swell([0, 1, 1], [0.2, 1.14, 1.16, 'easeInOutSine'], [0.5, 1, 1], [0.86, 0.95, 0.9], [IN, 1.3, 1.3, 'easeInQuad'], [L, 1.3, 1.3]),
            tail([0, TAIL], [0.16, wag(-14, 0), 'easeInOutSine'], [0.34, wag(-66, 0), 'easeInOutSine'], [0.5, wag(-40, 0), 'easeInOutSine'], [0.6, wag(-60, 0)], [0.8, wag(-20, 0), 'easeOutQuad'], [L, wag(-20, 0)]), fluke([0, 0, 0], [0.34, -30, -12, 'easeInOutSine'], [0.48, 24, 14, 'easeInOutSine'], [L, 0, 0]), hum(L, 5, 0.12), bell(L, 5, 18)));
    }
};
