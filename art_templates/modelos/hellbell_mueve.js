// Cómo se mueve Hellbell: el cuerpo pesa y va tarde; el cuello es un fuelle, se encoge antes de pegar y se estira al soltarlo; la cabeza no te quita ojo; y las dos colas van
// por libre, como dos alacranes. La campana la toca ella misma, con las agujas. Los golpes caen cuando los marca BreathEncounter: el de debajo de ti a los 1,2 s (24 tics);
// los anillos a los 0,7, 1,2 y 1,7 s (14, 24 y 34 tics), y lo que pide se acaba a los 2,7 (54 tics). Cuando escucha se queda quieta del todo: es la única vez.
'use strict';
const c = require('./curvas');
module.exports = (m, { names, REST, pose, BELL, left, right, TAIL, TL, LOOP, NECK }) => {
    const R = v => Math.round(v * 1000) / 1000, s = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad';
    const ease = { [s]: u => (1 - Math.cos(Math.PI * u)) / 2, [IN]: u => u * u, [OUT]: u => u * (2 - u) };
    const add = (name, length, loop, ...parts) => { const bones = {}; for (const p of parts) for (const b in p) bones[b] = { ...bones[b], ...p[b] }; m.animations[name] = { length, loop, bones }; };
    const keys = (...list) => list.map(([t, x, y, z, e]) => [R(t), [x, y, z], e]);
    const mix = (a, b, u) => Array.isArray(a) ? a.map((v, i) => mix(v, b[i], u)) : a + (b - a) * u;
    // Una lista [t, valor, curva], mirada en un momento cualquiera
    const at = (l, t) => { let i = l.findIndex(k => k[0] >= t - 1e-6); if (i < 0) return l[l.length - 1][1]; if (!i) return l[0][1]; const [a, b] = [l[i - 1], l[i]], u = (t - a[0]) / (b[0] - a[0]); return mix(a[1], b[1], (ease[b[2]] || (v => v))(u)); };
    const times = (L, step, ...lists) => { // los momentos que importan, y los de en medio que hagan falta para que la curva no se note
        const own = [...new Set([0, L, ...lists.flat().map(k => k[0])])].filter(t => t <= L).sort((a, b) => a - b), out = [];
        own.forEach((t, i) => { if (i) { const a = own[i - 1], n = Math.max(1, Math.round((t - a) / step)); for (let k = 1; k < n; k++) out.push(R(a + (t - a) * k / n)); } out.push(t); });
        return out.filter((t, i) => !i || t - out[i - 1] > 0.015 || own.includes(t));
    };

    // ── El cuerpo entero: dónde está la campana, por dónde va el cuello, adónde mira la cabeza y cuánto está estirado el fuelle ─
    const N = { neck: [[-5, -9, -6], [-8, -20, -9], [-8, -30, -13], [-5, -42, -20]], look: [-16, 6, 0] };
    const snake = (L, { bell = [[0, [0, 0, 0]]], neck = [[0, N.neck]], look = [[0, N.look]], pull = [[0, 0]] }, step = 0.12, curve) => {
        const when = times(L, step, bell, neck, look, pull);
        const out = c.poses(names, REST, when.map(t => [t, pose({ bell: BELL.map((v, i) => v + at(bell, t)[i]), neck: at(neck, t), look: at(look, t) }), curve]));
        for (let k = 1; k <= NECK; k++) out[names[LOOP + k]].position = pull.map(([t, v, e]) => [t, [0, 0, -v], e]);
        return out;
    };
    // ── Las colas: por dónde pasan y adónde apunta la aguja ──────────────────
    const T = { left: { ...left, k: -1 }, right: { ...right, k: 1 } }, home = { left: [[[-41, 88, -10], [-41, 74, -9], [-39, 62, -10]], [-34, 30, -16]], right: [[[42, 88, -9], [42, 74, -11], [38, 62, -15]], [16, 74, -40]] };
    const tail = (side, L, list, step = 0.12, curve) => {
        const { from, rest, names: bones } = T[side], when = times(L, step, list);
        return c.poses(bones, rest, when.map(t => {
            const [pts, aim] = at(list, t), dirs = c.limber(c.follow([from, ...pts], TAIL - 1, TL), 60), p = c.places(from, dirs, TL);
            return [t, { dirs: c.limber([...dirs, c.one(c.less(aim, p[TAIL - 1]))], 75) }, curve];
        }));
    };
    // El nudo en P y la aguja hacia A. Lo que le sobre de largo, lo gasta en una curva hacia fuera.
    const point = (side, P, A, hint = [T[side].k * 1, -0.3, -0.3]) => {
        const { from } = T[side], mid = b => from.map((v, i) => (v + P[i]) / 2 + hint[i] * b), len = b => c.length(c.spline([from, mid(b), P]));
        let a = 0, b = 40; for (let i = 0; i < 24; i++) { const h = (a + b) / 2; if (len(h) < (TAIL - 1) * TL) a = h; else b = h; }
        const M = mid(a), near = c.spline([from, M, P]); return [[near[12], near[24], near[36], P].slice(0, 4).filter((_, i) => i !== 1), A];
    };
    const B = (x = 0, y = 0, z = 0) => [BELL[0] + x, BELL[1] + y, BELL[2] + z], bend = (h, x = 0, y = 0) => [h[0].map(([a, b, d], i) => [a + x * (i + 1) / 3, b + y * (i + 1) / 3, d]), [h[1][0] + x * 1.8, h[1][1] + y * 1.4, h[1][2]]];
    const back = side => point(side, side === 'left' ? [-60, 86, -34] : [54, 86, -36], B()), stab = (side, d = [0, 0, 0]) => point(side, B(T[side].k * 32 + d[0], -8 + d[1], -13 + d[2]), B(...d));
    const H = home;

    // ── Lo pequeño ───────────────────────────────────────────────────────────
    const jaw = l => ({ jaw: { rotation: keys(...l.map(([t, a, e]) => [t, -a, 0, 0, e])) } }); // + abre
    const eyes = l => { const o = { scale: keys(...l.map(([t, k, e]) => [t, 1 + (k - 1) * 0.6, k, 1 + (k - 1) * 0.6, e])) }; return { right_eye: o, left_eye: o }; };
    const fangs = l => { const o = { rotation: keys(...l.map(([t, a, e]) => [t, a, 0, 0, e])) }; return { right_fang: o, left_fang: o }; }; // + los echa hacia delante
    const lick = (L, ...when) => { const a = [[0, 0.1]], b = [[0, 0, 0, 0]], d = [[0, 0, 0, 0]]; for (const t of when) { a.push([t, 0.1], [t + 0.08, 1, OUT], [t + 0.42, 1], [t + 0.52, 0.1, IN]); b.push([t, 0, 0, 0], [t + 0.12, 16, 0, 0, s], [t + 0.24, -14, 0, 0, s], [t + 0.36, 14, 0, 0, s], [t + 0.52, 0, 0, 0, s]); d.push([t, 0, 0, 0], [t + 0.17, 24, 0, 0, s], [t + 0.29, -26, 0, 0, s], [t + 0.41, 22, 0, 0, s], [t + 0.52, 0, 0, 0, s]); } a.push([L, 0.1]); b.push([L, 0, 0, 0]); d.push([L, 0, 0, 0]); return { tongue_1: { rotation: keys(...b), scale: keys(...a.map(([t, k, e]) => [t, 1, 1, k, e])) }, tongue_2: { rotation: keys(...d) } }; };
    const swing = l => ({ body: { rotation: keys(...l) } });
    const coils = (L, k = 1, turns = 1) => { const o = {}; for (const b of m.bones.filter(b => /_coil_/.test(b.name))) { const f = Number(b.name.slice(-1)) * 0.17 + (b.name[0] === 'l' ? 0 : 0.4), n = 8 * turns; o[b.name] = { scale: Array.from({ length: n + 1 }, (_, i) => { const v = R(1 + 0.022 * k * (1 + Math.sin(2 * Math.PI * (i / 8 - f)))); return [R(L * i / n), [1, v, v], 'smooth']; }) }; } return o; }; // aprietan y aflojan
    // La campana suena en cada momento: se hincha, tiembla y suelta un anillo que crece y se pierde
    const toll = (L, ...when) => {
        const size = [[0, 1]], r = [[[0, 0.02]], [[0, 0.02]]];
        when.forEach((t, i) => {
            size.push([t, 1], [t + 0.05, 1.16, OUT], [t + 0.13, 0.95, s], [t + 0.22, 1.05, s], [t + 0.32, 1, s]);
            r[i % 2].push([t, 0.02], [t + 0.04, 0.8, OUT], [t + 0.5, 2.5, OUT], [t + 0.54, 0.02]);
        });
        const cut = l => { const o = l.filter((k, i) => k[0] < L && !l.slice(i + 1).some(n => n[0] <= k[0])); return [...o, [L, o[o.length - 1][1]]]; };
        return { bell: { scale: keys(...cut(size).map(([t, k, e]) => [t, k, k, k, e])) }, ring_1: { scale: keys(...cut(r[0]).map(([t, k, e]) => [t, k, 1, k, e])) }, ring_2: { scale: keys(...cut(r[1]).map(([t, k, e]) => [t, k, 1, k, e])) } };
    };
    const still = L => toll(L);

    // ── En reposo: la cabeza te busca de un lado a otro, el bucle respira, y cada cola se riza cuando quiere ─
    {
        const L = 6, w = (t, k = 1, f = 0) => Math.sin(2 * Math.PI * (t / L * k - f)), n = 12, T8 = Array.from({ length: n + 1 }, (_, i) => R(L * i / n));
        const l = fn => T8.map(t => [t, fn(t)]);
        add('idle', L, true, swing([[0, 0, 0, 1], [1.5, 1, 1.4, -1, s], [3, 0, 0, 1, s], [4.5, -1, -1.4, -1, s], [L, 0, 0, 1, s]]),
            snake(L, { bell: l(t => [1.6 * w(t, 1, 0.1), 1.6 * w(t, 2), 1.2 * w(t, 1, 0.3)]), neck: l(t => N.neck.map(([x, y, z], i) => [x + (2 + i * 3.4) * w(t, 1, 0.06 + i * 0.05), y + 1.4 * i * w(t, 2, 0.1 + i * 0.05), z + (1 + i * 1.6) * w(t, 2, 0.3)])), look: l(t => [-16 + 7 * w(t, 2, 0.35), 6 - 34 * w(t, 1, 0.2), 6 * w(t, 1, 0.05)]) }, 0.5, 'smooth'),
            tail('left', L, l(t => bend(H.left, 7 * w(t, 1, 0.1), 3 * w(t, 2, 0.2))), 0.5, 'smooth'), tail('right', L, l(t => bend(H.right, 6 * w(t, 1, 0.45), 4 * w(t, 2, 0.5))), 0.5, 'smooth'),
            jaw([[0, 0], [1.5, 7, s], [2.9, -3, s], [4.4, 6, s], [L, 0, s]]), lick(L, 0.9, 3.7), eyes([[0, 1], [2.8, 1], [2.9, 1.12, OUT], [3.5, 1, s], [L, 1]]), fangs([[0, 0], [1.5, 6, s], [3, -4, s], [L, 0, s]]), coils(L, 1, 2), still(L));
    }

    // ── El golpe (24 tics): recoge el fuelle hasta que la cabeza queda debajo de la campana, se para un instante… y lo suelta entero ─
    {
        const L = 2.2, up = [[-4, -5, -9], [-3, -9, -19], [2, -16, -25], [6, -26, -22]], down = [[-3, -10, -5], [-5, -22, -10], [-6, -34, -15], [-6, -46, -20]];
        add('attack', L, false, swing([[0, 0, 0, 0], [0.8, 5, 0, 0, s], [1.06, 6, 0, 0], [1.2, -9, 0, 0, IN], [1.44, -5, 0, 0, OUT], [1.8, 2, 0, 0, s], [L, 0, 0, 0, s]]),
            snake(L, { bell: [[0, [0, 0, 0]], [0.8, [0, 6, 3], s], [1.06, [0, 7, 4]], [1.2, [-2, -6, -5], IN], [1.44, [-1, -2, -2], OUT], [L, [0, 0, 0], s]], neck: [[0, N.neck], [0.8, up, s], [1.04, up], [1.2, down, IN], [1.4, down], [L, N.neck, s]],
                look: [[0, N.look], [0.8, [-26, 0, 0], s], [1.06, [-20, 0, 0]], [1.2, [-62, 0, 0], IN], [1.4, [-56, 0, 0], OUT], [L, N.look, s]], pull: [[0, 0], [0.8, -1.5, s], [1.06, -1.7], [1.2, 4.6, IN], [1.4, 3.8, OUT], [1.86, 0.4, s], [L, 0, s]] }, 0.09),
            tail('left', L, [[0, H.left], [0.8, bend(H.left, -16, 14), s], [1.06, bend(H.left, -18, 16)], [1.24, bend(H.left, 6, -4), IN], [L, H.left, s]]), tail('right', L, [[0, H.right], [0.8, bend(H.right, 14, 12), s], [1.08, bend(H.right, 16, 14)], [1.28, bend(H.right, -4, -6), IN], [L, H.right, s]]),
            jaw([[0, 0], [0.7, -14, s], [1.02, -18], [1.14, 38, OUT], [1.2, -20, IN], [1.4, -14], [1.8, 6, s], [L, 0, s]]), lick(L), eyes([[0, 1], [0.8, 0.8, s], [1.06, 0.76], [1.16, 1.22, OUT], [L, 1, s]]), fangs([[0, 0], [0.8, -20, s], [1.04, -24], [1.14, 22, OUT], [1.2, 0, IN], [L, 0]]), coils(L, 2), still(L));
    }

    // ── El tañido (14, 24 y 34 tics): una cola pega en la campana, luego la otra, y a la tercera las dos a la vez. A cada golpe, un anillo ─
    {
        const L = 2.6, low = [[-4, -8, -9], [-6, -18, -14], [-4, -28, -18], [1, -39, -22]];
        add('cast', L, false, swing([[0, 0, 0, 0], [0.7, 1, 0, -3, s], [1.2, 1, 0, 3, s], [1.7, 3, 0, 0, s], [L, 0, 0, 0, s]]),
            snake(L, { bell: [[0, [0, 0, 0]], [0.66, [-1, 1, -1], s], [0.7, [0, 0, 0]], [0.8, [5, -1, 2], OUT], [1.16, [1, 0, 0], s], [1.2, [0, 0, 0]], [1.3, [-5, -1, 2], OUT], [1.66, [0, 1, -2], s], [1.7, [0, 0, 0]], [1.8, [0, -4, 4], OUT], [2.1, [0, 1, -1], s], [L, [0, 0, 0], s]], neck: [[0, N.neck], [0.5, low, s], [1.9, low], [L, N.neck, s]],
                look: [[0, N.look], [0.5, [-8, 0, 0], s], [0.7, [-8, 0, 0]], [0.8, [4, -10, -8], OUT], [1.2, [-8, 0, 0], s], [1.3, [4, 10, 8], OUT], [1.7, [-12, 0, 0], s], [1.82, [12, 0, 0], OUT], [L, N.look, s]], pull: [[0, 0], [0.5, -1, s], [1.7, -1], [1.82, 1.4, OUT], [L, 0, s]] }, 0.12),
            tail('left', L, [[0, H.left], [0.42, back('left'), s], [0.56, back('left')], [0.7, stab('left'), IN], [0.86, back('left'), OUT], [1.56, back('left')], [1.7, stab('left'), IN], [1.88, back('left'), OUT], [L, H.left, s]], 0.1),
            tail('right', L, [[0, H.right], [0.8, back('right'), s], [1.06, back('right')], [1.2, stab('right'), IN], [1.36, back('right'), OUT], [1.56, back('right')], [1.7, stab('right'), IN], [1.88, back('right'), OUT], [L, H.right, s]], 0.1),
            jaw([[0, 0], [0.5, -16, s], [0.7, -16], [0.78, 10, OUT], [1.1, -14, s], [1.2, -14], [1.28, 12, OUT], [1.6, -16, s], [1.7, -16], [1.8, 34, OUT], [2.1, 26], [L, 0, s]]), lick(L, 1.84), eyes([[0, 1], [0.7, 0.9, s], [0.78, 1.16, OUT], [1.2, 0.9, s], [1.28, 1.16, OUT], [1.7, 0.9, s], [1.8, 1.24, OUT], [L, 1, s]]), fangs([[0, 0], [1.6, -10, s], [1.8, 18, OUT], [L, 0, s]]), coils(L, 2, 2), toll(L, 0.7, 1.2, 1.7));
    }

    // ── Escucha (54 tics): la campana suena sola tres veces; levanta la cabeza, y nada se mueve. Ni las colas. Al acabar, vuelve a respirar ─
    {
        const L = 3.4, up = [[-6, -6, -9], [-11, -12, -18], [-14, -15, -29], [-12, -14, -41]];
        const hold = side => point(side, side === 'left' ? [-62, 84, -30] : [58, 82, -32], [side === 'left' ? -84 : 80, 66, -52]);
        add('listen', L, false, swing([[0, 0, 0, 0], [1.2, 1.5, 0, 0, s], [2.7, 1.5, 0, 0], [L, 0, 0, 0, s]]),
            snake(L, { bell: [[0, [0, 0, 0]], [0.5, [0, 3, 1], s], [1.2, [0, 5, 2], s], [2.7, [0, 5, 2]], [2.84, [0, -2, -1], OUT], [L, [0, 0, 0], s]], neck: [[0, N.neck], [1.2, up, s], [2.7, up], [L, N.neck, s]], look: [[0, N.look], [0.3, [-10, 14, 6], s], [0.7, [-4, -14, -6], s], [1.2, [-6, 0, 0], s], [2.7, [-6, 0, 0]], [2.84, [-20, 0, 0], OUT], [L, N.look, s]], pull: [[0, 0], [1.2, 1.2, s], [2.7, 1.2], [L, 0, s]] }, 0.14),
            tail('left', L, [[0, H.left], [1.2, hold('left'), s], [2.7, hold('left')], [L, H.left, s]], 0.14), tail('right', L, [[0, H.right], [1.2, hold('right'), s], [2.7, hold('right')], [L, H.right, s]], 0.14),
            jaw([[0, 0], [1.2, -22, s], [2.7, -22], [2.84, 16, OUT], [L, 0, s]]), lick(L), eyes([[0, 1], [1.2, 1.26, s], [2.7, 1.26], [2.86, 0.9, OUT], [L, 1, s]]), fangs([[0, 0], [1.2, -24, s], [2.7, -24], [2.84, 0, OUT], [L, 0]]), toll(L, 0.2, 0.6, 1));
    }

    // ── A mitad de camino: se hace un nudo debajo de la campana y revienta: boca, cuello y colas, todo abierto a la vez ─
    {
        const L = 2.4, knot = [[-6, -4, -8], [-4, -12, -16], [4, -16, -14], [6, -24, -20]], wide = [[-4, -6, -10], [-7, -11, -22], [-7, -13, -34], [-4, -16, -46]];
        const open = side => point(side, side === 'left' ? [-70, 90, -26] : [70, 98, -22], [side === 'left' ? -90 : 88, side === 'left' ? 80 : 112, side === 'left' ? -50 : -46]);
        const shut = side => side === 'left' ? bend(H.left, 6, -4) : point(side, B(28, -12, -14), B(4, -26, -30));
        add('phase2', L, false, swing([[0, 0, 0, 0], [0.6, 4, 0, 0, s], [0.8, -7, 0, 0, OUT], [1.1, -4, 0, 3, s], [1.4, -4, 0, -3, s], [1.8, -3, 0, 0, s], [L, 0, 0, 0, s]]),
            snake(L, { bell: [[0, [0, 0, 0]], [0.6, [0, 6, 4], s], [0.66, [0, 6, 4]], [0.8, [0, -3, -4], OUT], [1.8, [0, -2, -3]], [L, [0, 0, 0], s]], neck: [[0, N.neck], [0.6, knot, s], [0.66, knot], [0.8, wide, OUT], [1.8, wide], [L, N.neck, s]],
                look: [[0, N.look], [0.6, [-50, 0, 0], s], [0.66, [-50, 0, 0]], [0.8, [10, 0, 0], OUT], [1.05, [6, -12, -10], s], [1.3, [6, 12, 10], s], [1.55, [6, -10, -8], s], [1.8, [4, 0, 0], s], [L, N.look, s]], pull: [[0, 0], [0.6, -1.7, s], [0.8, 2.6, OUT], [1.8, 2.2], [L, 0, s]] }, 0.1),
            tail('left', L, [[0, H.left], [0.6, shut('left'), s], [0.66, shut('left')], [0.88, open('left'), OUT], [1.8, open('left')], [L, H.left, s]], 0.08), tail('right', L, [[0, H.right], [0.6, shut('right'), s], [0.66, shut('right')], [0.86, open('right'), OUT], [1.8, open('right')], [L, H.right, s]], 0.08),
            jaw([[0, 0], [0.6, -28, s], [0.8, 46, OUT], [1.1, 38, s], [1.4, 46, s], [1.8, 40, s], [L, 0, s]]), lick(L, 0.86, 1.4), eyes([[0, 1], [0.6, 0.3, s], [0.8, 1.34, OUT], [1.8, 1.26], [L, 1, s]]), fangs([[0, 0], [0.6, -40, s], [0.8, 34, OUT], [1.8, 28], [L, 0, s]]), coils(L, 3, 2), toll(L, 0.8, 1.1, 1.4));
    }

    // ── Se vuelve a dormir: baja la cabeza, la arrima a su propio cuerpo y cierra los ojos. Las colas se quedan colgando ─
    {
        const L = 3, sag = [[-6, -9, -7], [-11, -21, -9], [-10, -32, -9], [-6, -43, -9]], bed = [[-5, -9, -8], [-8, -20, -13], [-2, -28, -18], [8, -34, -17]];
        const limp = side => side === 'left' ? [[[-40, 88, -9], [-40, 74, -8], [-40, 62, -8]], [-40, 20, -8]] : [[[41, 88, -8], [41, 74, -8], [41, 62, -8]], [41, 20, -8]];
        add('death', L, 'hold', swing([[0, 0, 0, 0], [0.7, 0, 0, 3, s], [1.4, 0, 0, -2, s], [2.1, 0, 0, 1, s], [L, 0, 0, 0, s]]),
            snake(L, { bell: [[0, [0, 0, 0]], [0.9, [0, -5, 0], s], [2.4, [1, -3, 1], s], [L, [1, -3, 1]]], neck: [[0, N.neck], [0.9, sag, s], [2.4, bed, s], [L, bed]], look: [[0, N.look], [0.9, [-48, 0, 10], s], [2.4, [-24, 58, 14], s], [L, [-26, 58, 14], s]], pull: [[0, 0], [0.9, 0.8, s], [2.4, -0.6, s], [L, -0.6]] }, 0.15),
            tail('left', L, [[0, H.left], [1.2, limp('left'), s], [1.8, bend(limp('left'), 4), s], [2.4, limp('left'), s], [L, limp('left')]], 0.2), tail('right', L, [[0, H.right], [1.4, limp('right'), s], [2, bend(limp('right'), -4), s], [2.6, limp('right'), s], [L, limp('right')]], 0.2),
            jaw([[0, 0], [0.9, 12, s], [2.4, -25, s], [L, -25]]), lick(L, 0.7), eyes([[0, 1], [0.6, 0.5, s], [1, 0.8, s], [2.2, 0.06, s], [L, 0.06]]), fangs([[0, 0], [2.4, -30, s], [L, -30]]), toll(L, 0.9));
    }
};
