// Tres bocetos del Primero, para que elija el autor. Cada uno va dos veces: de pie y sentado en los escalones, que es como se le conoce. Sin animar y sin nada que ver con el juego.
// a, el que se vació: donde llevaba el talismán hay un hueco con forma de ojo, y se ve el otro lado. b, el que volvió: el abrigo de la expedición, que se le ha quedado pequeño, y
// a la espalda las 149 chapas. c, el que ya no cabe: porcelana recompuesta con oro, y las seis puntas del hexágono fuera del cuerpo.
// 32 px son un bloque: mide 2,4 en el juego.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas'), s = require('./serpiente');
const RAD = Math.PI / 180;
const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const rnd = i => { const v = Math.sin(i * 127.1 + 5.3) * 43758.5453; return v - Math.floor(v); };
const PAINT = {
    skin: ['6d5a50', '937c6e', 'b8a090', 'd6c2b2', 'ecdccf', 'fbf2ea'],
    cloth: ['8d877c', 'aaa498', 'c6c1b6', 'dedad1', 'f0ede6', 'ffffff'],
    hair: ['747686', '9496a4', 'b3b5c1', 'd0d2db', 'eaebf0', 'ffffff'],
    gold: ['5c3f12', '8a6120', 'b98a35', 'dcb257', 'f3d88a', 'fff4c8'],
    dark: ['0c0b10', '16141b', '24212a', '35313d', '4a4553'],
    coat: ['3a3f45', '555b60', '747a7c', '969a98', 'b8bab4', 'd8d8d0'],
    leather: ['2a1c14', '432e20', '614532', '826048', 'a58264', 'c8a888'],
    bone: ['6b5a3e', '94805a', 'bba67c', 'dac9a2', 'f0e6c8'],
    bisque: ['6a6670', '8d8892', 'aca8b0', 'c9c5cb', 'e4e1e4', 'fbf9fa'],
    stone: ['3c3a42', '54515a', '6e6b74', '8a8790', 'a8a5ac'],
    glow: ['ffd76a', 'ffe9a8', 'fff6d8', 'ffffff'],
};

module.exports = kind => {
    const m = new Model('primero_' + kind, [512, 512]);
    m.paint = PAINT;
    m.bone('root', null, [0, 0, 0]);
    const lit = { sheet: 'light', opt: { paint: 'glow', glow: true } };
    let n = 0;
    for (const seat of [false, true]) {
        const X = seat ? -60 : 60, bone = seat ? 'seated' : 'standing', at = p => [p[0] + X, p[1], p[2]], id = name => `${seat ? 's' : 'p'}_${name}_${++n}`;
        m.bone(bone, 'root', at([0, 0, 0]));
        const cube = (name, mid, size, mat, r = [0, 0, 0], o = {}) => { if (['coat', 'leather'].includes(mat)) o = { mat: 'cloth', ...o }; const p = at(mid); m[o.flat ? 'flat' : 'box'](bone, id(name), p.map((v, i) => v - size[i] / 2), size, o.flat ? 'light' : o.mat || mat, { r, o: p, ...o, sheet: o.sheet || mat, opt: { paint: mat, ...o.opt } }); };
        const glow = (name, mid, size, r) => { const p = at(mid); m.flat(bone, id(name), p.map((v, i) => v - size[i] / 2), size, 'light', { r, o: p, ...lit }); };
        const frame = (a, b) => { const v = c.less(b, a), L = c.far(v), q = v.map(x => -x / L), k = 1 / (1 + Math.max(q[1], -0.9999)), [x, , z] = q; return { L, r: s.euler([[1 - x * x * k, x, -x * z * k], [-x, q[1], -z], [-x * z * k, z, 1 - z * z * k]]) }; };
        const limb = (name, a, b, w, d, mat, o = {}) => { if (['coat', 'leather'].includes(mat)) o = { mat: 'cloth', ...o }; const f = frame(a, b), p = at(a), L = Math.max(1, Math.round(f.L)); m[o.flat ? 'flat' : 'box'](bone, id(name), [p[0] - w / 2, p[1] - L, p[2] - d / 2], [w, L, d], o.flat ? 'light' : o.mat || mat, { r: f.r, o: p, ...o, sheet: o.sheet || mat, opt: { paint: mat, ...o.opt } }); };
        // Una tira de a a b que mira hacia q
        const strip = (name, a, b, q, w, mat, o = {}) => { if (mat === 'coat') o = { mat: 'cloth', ...o }; const Y = c.one(c.less(a, b)), Q = c.one(cross(Y, q.map(v => -v))), Z = cross(Q, Y), L = Math.max(3, Math.round(c.far(c.less(a, b)))), p = at(a); m.plate(bone, id(name), [p[0] - w / 2, p[1] - L, p[2] - 0.5], [w, L, 1], o.mat || mat, { r: s.euler([0, 1, 2].map(i => [Q[i], Y[i], Z[i]])), o: p, sheet: mat, opt: { paint: mat, ...o.opt } }); };
        // Tela que cae en corro: de un anillo a otro. from y to dan el punto de cada ángulo; 0 es delante
        const drape = (name, count, from, to, w, mat, o = {}) => { for (let i = 0; i < count; i++) { const a = (i + (o.shift || 0)) / count * 360; if (o.skip && o.skip(a)) continue; const p = from(a), q = to(a); strip(name, p, [q[0], q[1] + (o.rag || 0) * rnd(i + n), q[2]], [Math.sin(a * RAD), 0.15, -Math.cos(a * RAD)], w, mat, { opt: { torn: 'down', whole: true, shade: 0.05 * ((i % 3) - 1) + (o.shade || 0), ...o.opt } }); } };
        const ring = (rx, rz, y, z = 0) => a => [Math.sin(a * RAD) * rx, y, z - Math.cos(a * RAD) * rz];

        // ── El sitio del cuerpo: la cadera y lo que se inclina ───────────────
        const lean = seat && kind !== 'c' ? 16 : 0, float = kind === 'c' ? 6 : 0;
        const H = seat ? [0, 21 + (kind === 'c' ? 5 : 0), kind === 'c' ? 2 : 6] : [0, 38 + float, 0];
        const R = s.matrix([-lean, 0, 0]), T = p => R.map((row, i) => row[0] * p[0] + row[1] * p[1] + row[2] * p[2] + H[i]), tr = r => [r[0] - lean, r[1], r[2]];
        if (seat) { // los escalones
            cube('step', [0, 8, 14], [62, 16, 34], 'stone', [0, 0, 0], { mat: 'rock', opt: { shade: -0.05 } });
            cube('step', [0, 24, 27], [62, 16, 8], 'stone', [0, 0, 0], { mat: 'rock', opt: { shade: 0.05 } });
        }

        // ── La cabeza, que es la misma por debajo ────────────────────────────
        const tilt = seat ? 10 : 0, head = p => T([p[0], p[1] + 34, p[2] - 1]), hr = r => tr([r[0] + tilt, r[1], r[2]]);
        const flesh = kind === 'c' ? 'bisque' : 'skin', fm = kind === 'c' ? 'bisque' : 'stalk', F = { mat: fm };
        limb('neck', head([0, -4, 1]), T([0, 22, 0.5]), 6, 6, flesh, F);
        cube('skull', head([0, 1.5, 0.5]), [11, 10, 12], flesh, hr([0, 0, 0]), F);
        cube('jaw', head([0, -4.4, -0.8]), [9, 4, 9], flesh, hr([0, 0, 0]), F);
        cube('chin', head([0, -6.2, -3]), [5, 2, 4], flesh, hr([0, 0, 0]), F);
        limb('nose', head([0, 1.6, -5.8]), head([0, -2.4, -6.8]), 2, 2, flesh, F);
        for (const k of [1, -1]) { cube('ear', head([k * 5.8, -0.4, 0.6]), [1, 4, 3], flesh, hr([0, 0, 0]), F); cube('cheek', head([k * 3.6, -1.6, -5.1]), [3, 2, 2], flesh, hr([0, 0, 0]), F); }
        if (kind !== 'c') {
            for (const k of [1, -1]) {
                cube('brow', head([k * 2.9, 2.8, -5.8]), [4, 1, 2], 'hair', hr([0, 0, k * -7]), { opt: { shade: -0.15 } });
                cube('socket', head([k * 2.8, 1, -5.55]), [4, 2, 1], 'skin', hr([0, 0, 0]), { flat: true, opt: { shade: -0.46 } });
                glow('eye', head([k * 2.6, 0.9, -5.75]), [2, 1, 1], hr([0, 0, 0]));
            }
            cube('mouth', head([0, -4, -4.95]), [3, 1, 1], 'skin', hr([0, 0, 0]), { flat: true, opt: { shade: -0.36 } });
        }

        // ── Las piernas ──────────────────────────────────────────────────────
        const cloak = kind === 'a', LEGS = [1, -1].map(k => seat ? (kind === 'c' ? [[k * 4, 27, 1], [k * 15, 26, -9], [k * -5, 23, -11 - (k > 0 ? 3 : 0)]] : [[k * 5, 21, 4], [k * 9, 23, -13], [k * 8, 4, -15 - (k > 0 ? 3 : 0)]]) : [[k * 4.4, 38 + float, 0], [k * 5, 20 + float, -1.4], [k * 5.4, 3 + float, 1]]);

        const hand = (p, dir, mat, o) => { // la palma y los dedos, sueltos
            const q = c.one(dir), e = p.map((v, i) => v + q[i] * 5);
            limb('hand', p, e, 6, 3, mat, o);
            for (let i = 0; i < 4; i++) limb('finger', e.map((v, j) => v + (j === 0 ? (i - 1.5) * 1.5 : 0) - q[j] * 0.6), e.map((v, j) => v + (j === 0 ? (i - 1.5) * 1.9 : 0) + q[j] * (4.4 + (i % 3 ? 1 : 0)) - (j === 2 ? 0.8 : 0)), 1, 1, mat, o);
            limb('thumb', p.map((v, j) => v + q[j]), p.map((v, j) => v + q[j] * 5 + (j === 2 ? -3.4 : 0)), 2, 2, mat, o);
        };

        if (kind === 'a') {
            // El tronco va por trozos alrededor del hueco
            const cl = { mat: 'cloth' };
            limb('belly', T([0, 11, 0]), T([0, -3, 0]), 14, 10, 'cloth', cl);
            for (const k of [1, -1]) { limb('side', T([k * 7.4, 23, 0]), T([k * 6.8, 9, 0]), 6, 10, 'cloth', cl); cube('corner', T([k * 4.4, 19.4, 0]), [5, 3, 9], 'cloth', tr([0, 0, k * -34]), cl); cube('corner', T([k * 4.4, 12.6, 0]), [5, 3, 9], 'cloth', tr([0, 0, k * 34]), cl); }
            cube('chest', T([0, 22.6, 0]), [16, 5, 10], 'cloth', tr([0, 0, 0]), cl);
            for (const z of [-5, 5]) for (let i = 0; i < 12; i++) { const a = i * 30 * RAD, x = Math.cos(a), y = Math.sin(a), eye = [x * 6.2, 16 + y * 3.9 * (1 - 0.35 * x * x), z]; cube('rim', T(eye), [Math.abs(x) > 0.9 ? 3 : 4, 1, 1], 'gold', tr([0, 0, Math.atan2(y * 0.7 + 0.001, x) / RAD + 90 + (Math.abs(x) > 0.9 ? 0 : x * y > 0 ? 18 : -18)])); }
            // Los seis hilos que le unían a lo que soltó, cortados
            for (let i = 0; i < 6; i++) { const x = -5.5 + i * 2.2, l = [5, 13, 8, 17, 6, 10][i]; let p = T([x, 13.6 - Math.abs(x) * -0.2, -5]); for (let j = 0; j < 3; j++) { const q = [p[0] + (rnd(i * 3 + j) - 0.5) * 2.4, p[1] - l / 3, p[2] - 0.7 + j * 0.6]; limb('thread', p, q, 1, 1, 'gold', { flat: true }); p = q; } glow('thread_end', p, [1, 2, 1]); }
            // El manto de los hombros
            drape('mantle', 16, a => T([Math.sin(a * RAD) * 7, 26.4, -Math.cos(a * RAD) * 5]), a => T([Math.sin(a * RAD) * 16.5, 17.4 - Math.abs(Math.sin(a * RAD)) * 1.4 + (Math.abs(Math.cos(a * RAD)) > 0.8 ? 5 : 0), -Math.cos(a * RAD) * 8.4]), 7, 'cloth', { opt: { torn: null }, skip: a => a < 14 || a > 346 });
            drape('collar', 12, a => T([Math.sin(a * RAD) * 5, 30, -Math.cos(a * RAD) * 5 + 0.5]), a => T([Math.sin(a * RAD) * 7.4, 25.4, -Math.cos(a * RAD) * 6]), 4, 'gold', { opt: { torn: null }, skip: a => a < 25 || a > 335 });
            const arms = seat ? [[[12, 41, 1], [15, 28, -6], [6, 24, -16], [-0.6, -0.8, -0.2]], [[-12, 41, 1], [-15, 28, -6], [-5, 23, -17], [0.7, -0.7, -0.2]]] : [1, -1].map(k => [[k * 11.4, 61, 0], [k * 16, 48, 1], [k * 19, 36, -5], [k * 0.2, -0.95, -0.25]]);
            for (const [sh, el, wr, dir] of arms) {
                limb('upper', sh, el, 8, 8, 'cloth', cl); limb('sleeve', el, wr, 8, 8, 'cloth', cl);
                const mid = wr.map((v, i) => v * 0.8 + el[i] * 0.2);
                for (let i = 0; i < 9; i++) { const a = i * 40 * RAD, o1 = [mid[0] + Math.sin(a) * 4, mid[1], mid[2] - Math.cos(a) * 4], drop = (seat ? 12 : 19) + rnd(i + 3) * 3 + Math.cos(a) * -4; strip('bell', el.map((v, j) => v * 0.45 + o1[j] * 0.55), [mid[0] + Math.sin(a) * 6.6, mid[1] - drop, mid[2] + 1.4 - Math.cos(a) * 6], [Math.sin(a), 0.1, -Math.cos(a)], 5, 'cloth', { opt: { torn: 'down', whole: true, shade: (i % 2) * -0.05 } }); }
                hand(wr, dir, 'skin', { mat: 'stalk' });
            }
            if (!seat) {
                limb('lining', [0, 37, 0], [0, 3, 1], 12, 10, 'dark', { mat: 'cloth' });
                drape('skirt', 15, ring(6.6, 4.8, 38), ring(15, 13, 1, 1), 7, 'cloth', { rag: 3 });
                drape('skirt', 13, ring(7.4, 5.6, 39), ring(12.6, 11, 9), 7, 'cloth', { rag: 6, shade: 0.06, skip: a => a < 20 || a > 340 });
                for (let i = 0; i < 7; i++) strip('train', [(i - 3) * 3, 26, 9], [(i - 3) * 5.4, 0.8, 26 - Math.abs(i - 3) * 2.4], [0, 0.6, 0.8], 7, 'cloth', { opt: { torn: 'down', whole: true, shade: 0.04 * (i % 2) } });
                strip('stole', [0, 40, -6.4], [0, 10, -12], [0, 0.2, -1], 5, 'gold', { opt: { torn: 'down', whole: true } });
                for (const k of [1, -1]) cube('toes', [k * 4, 1, -12.4], [4, 2, 5], 'skin', [0, k * -8, 0], { mat: 'stalk' });
            } else {
                for (const [h, kn, an] of LEGS) { limb('thigh', h, kn, 10, 9, 'cloth', cl); cube('knee', kn, [9, 9, 9], 'cloth', [20, 0, 0], cl); for (let i = 0; i < 7; i++) { const a = (i * 40 - 120) * RAD; strip('fall', [kn[0] + Math.sin(a) * 4.4, kn[1] + 3, kn[2] - Math.cos(a) * 4.4], [an[0] + Math.sin(a) * 8, 2 + rnd(i) * 3, an[2] + 1 - Math.cos(a) * 8], [Math.sin(a), 0.2, -Math.cos(a)], 6, 'cloth', { opt: { torn: 'down', whole: true, shade: (i % 2) * -0.05 } }); } cube('toes', [an[0], 1, an[2] - 6], [5, 2, 7], 'skin', [0, 0, 0], { mat: 'stalk' }); }
                for (let i = 0; i < 4; i++) strip('lap', [(i - 1.5) * 4, 24, 0], [(i - 1.5) * 4.6, 5, -13 + Math.abs(i - 1.5)], [0, 0.5, -0.8], 5, 'cloth', { opt: { torn: 'down', whole: true, shade: -0.06 } });
                strip('stole', T([0, 3, -6]), [0, 9, -17], [0, 0.5, -0.8], 5, 'gold', { opt: { torn: 'down', whole: true } });
                for (let i = 0; i < 9; i++) { const x = (i - 4) * 7; strip('train', [x * 0.4, 20, 11], [x, 16.6, 25 - Math.abs(i - 4)], [0, 1, 0.2], 7, 'cloth', { opt: { whole: true, torn: 'down', shade: 0.04 * (i % 2) } }); }
            }
            // El pelo: largo, liso y más allá de la cintura
            cube('hair_top', head([0, 7.4, 1.4]), [8, 2, 11], 'hair', hr([0, 0, 0])); for (const k of [1, -1]) cube('hair_side', head([k * 4.4, 6.2, 1.2]), [6, 3, 13], 'hair', hr([0, 0, k * -24])); cube('hair_back', head([0, 1, 5.6]), [13, 13, 4], 'hair', hr([0, 0, 0]));
            // Por detrás se le parte en dos: si no, taparía el hueco
            for (let i = 0; i < 16; i++) { const k = i % 2 ? 1 : -1, a = k * (26 + (i >> 1) * 11.5) * RAD, sx = Math.sin(a), cz = Math.cos(a), low = seat ? 20 : 38 + float; strip('hair', head([sx * 6, 6.6, 1.2 + cz * 5.6]), [k * (8.4 + (i >> 1) * 0.8), low - 8 + rnd(i + 7) * 9, H[2] + 8 + cz * 5], [sx, 0.1, cz], 4, 'hair', { opt: { flow: 'down', torn: 'down', whole: true, shade: -0.10 + 0.06 * (i % 3) } }); }
            for (const k of [1, -1]) { strip('lock', head([k * 1.2, 7.4, -5.6]), head([k * 7, -2, -5]), [k * 0.3, 0.2, -1], 4, 'hair', { opt: { shade: -0.04 } }); strip('lock', head([k * 6.2, 5, -3.4]), T([k * 9.4, 6, -8.2]), [k * 0.6, 0, -1], 4, 'hair', { opt: { flow: 'down', torn: 'down', whole: true } }); strip('lock', head([k * 6.6, 5, -1]), T([k * 11, 10, -7.6]), [k, 0, -0.6], 4, 'hair', { opt: { flow: 'down', torn: 'down', whole: true, shade: -0.08 } }); }
        }

        if (kind === 'b') {
            const co = { mat: 'cloth' };
            limb('coat', T([0, 25, 0]), T([0, -2, 0]), 18, 12, 'coat', co); cube('chest', T([0, 19, -1]), [20, 11, 12], 'coat', tr([0, 0, 0]), co);
            cube('yoke', T([0, 24, 0]), [25, 5, 11], 'coat', tr([0, 0, 0]), co);
            // Las costuras, reventadas: por dentro es luz
            for (const k of [1, -1]) { for (let i = 0; i < 4; i++) { glow('seam', T([k * (7.4 + (i % 2) * 1.1), 22.4 - i * 3.6, -6.8]), [1, 4, 1], tr([0, 0, (i % 2 ? 20 : -20) * k])); glow('seam', T([k * (7 - (i % 2)), 23 - i * 5.4, -6.7]), [2, 1, 1], tr([0, 0, k * 30])); } glow('seam', T([k * 6, 25.9, 1.6]), [6, 1, 1], tr([0, k * 12, k * -4])); }
            for (let i = 0; i < 5; i++) glow('seam', T([Math.sin(i * 2) * 1.2, 22 - i * 4.4, 6]), [1, 5, 1], tr([0, 0, i % 2 ? 14 : -14]));
            for (let i = 0; i < 4; i++) for (const k of [1, -1]) cube('button', T([k * 3, 20 - i * 5, -7.4]), [2, 2, 1], 'gold', tr([0, 0, 45]));
            for (let i = 0; i < 14; i++) { const a = i / 14 * 360; if (a < 20 || a > 340) continue; cube('fur', T([Math.sin(a * RAD) * 8.6, 26 + rnd(i) * 1.5 - Math.max(0, Math.cos(a * RAD)) * 3, -Math.cos(a * RAD) * 6.4]), [5, 5, 4], 'hair', tr([rnd(i + 2) * 40 - 20, -a, rnd(i + 5) * 40 - 20]), { opt: { shade: -0.12 + 0.08 * (i % 2) } }); }
            limb('belt', T([0, 3, 0]), T([0, 0, 0]), 20, 14, 'leather', co); cube('buckle', T([0, 1.4, -7.3]), [4, 4, 1], 'gold', tr([0, 0, 0]));
            for (let j = 0; j < 3; j++) for (let i = 0; i < 9; i++) { const a = i * 40 * RAD, b = (i + 1) * 40 * RAD, q = (t, u) => T([11.6 + Math.cos(t) * 0.8 + j * 1.2, -4 + Math.cos(t) * 5.4, Math.sin(t) * 5.4 + u]); limb('rope', q(a, j * 0.5), q(b, j * 0.5), 2, 2, 'bone', { mat: 'bark' }); }
            cube('lantern', T([-12.4, -6, -4]), [6, 8, 6], 'leather', tr([0, 20, 0]), { mat: 'iron' }); glow('flame', T([-12.4, -6.6, -7.2]), [2, 3, 1], tr([0, 20, 0]));
            // El abrigo se abre por debajo
            const low = seat ? null : drape('tail', 14, ring(9, 7, 38), ring(14, 12, 13, 1), 7, 'coat', { rag: 5, skip: a => a < 18 || a > 342 });
            for (const [h, kn, an] of LEGS) {
                limb('thigh', h, kn, 9, 9, 'dark', co); limb('shin', kn, an, 7, 7, 'dark', co); cube('knee', [kn[0], kn[1], kn[2] - 3.4], [6, 7, 3], 'leather', [seat ? 60 : 0, 0, 0]);
                limb('boot', [kn[0] * 0.5 + an[0] * 0.5, an[1] + 10, kn[2] * 0.4 + an[2] * 0.6], [an[0], an[1] - 3, an[2]], 9, 9, 'leather', { mat: 'cloth' }); cube('foot', [an[0], 2.5, an[2] - 4], [8, 5, 14], 'leather', [0, 0, 0], { mat: 'cloth' });
                cube('cuff', [an[0], an[1] + 9, an[2] + (seat ? 1 : -1)], [10, 3, 10], 'hair', [seat ? -6 : 0, 0, 0]); for (const z of [-9, -4, 1]) for (const k of [2.6, -2.6]) cube('spike', [an[0] + k, 0.2, an[2] + z], [1, 2, 1], 'gold', [0, 0, 0], { flat: true });
            }
            if (seat) { for (let i = 0; i < 6; i++) strip('tail', [(i - 2.5) * 4, 21, 12], [(i - 2.5) * 7, 16.8, 22], [0, 1, 0.2], 8, 'coat', { opt: { torn: 'down', whole: true, shade: 0.04 * (i % 2) } }); for (const k of [1, -1]) for (let i = 0; i < 3; i++) strip('tail', [k * 10, 23, 8 - i * 5], [k * (14 + i), 6 + i * 3, 6 - i * 7], [k, 0.3, 0], 8, 'coat', { opt: { torn: 'down', whole: true, shade: 0.04 * (i % 2) } }); }
            const arms = seat ? [[[13, 42, 1], [17, 27, -7], [10, 22, -18], [-0.5, -0.8, -0.4]], [[-13, 42, 1], [-17, 27, -7], [-9, 22, -17], [0.5, -0.8, -0.4]]] : [[[13.6, 60, 0], [18, 47, 3], [19, 37, -6], [0.1, -0.8, -0.5]], [[-13.6, 60, 0], [-18, 47, 3], [-20, 34, -1], [-0.1, -1, -0.2]]];
            for (const [sh, el, wr, dir] of arms) { limb('upper', sh, el, 9, 9, 'coat', co); const h = el.map((v, i) => v * 0.55 + wr[i] * 0.45), h2 = el.map((v, i) => v * 0.45 + wr[i] * 0.55); limb('sleeve', el, h, 9, 9, 'coat', co); limb('torn_cuff', h, h2, 10, 10, 'coat', { mat: 'cloth', opt: { torn: 'down' } }); for (let i = 0; i < 4; i++) { const u = sh.map((v, j) => v + (el[j] - v) * (0.15 + i * 0.22)); glow('seam', [u[0] + (i % 2) * 0.8 - 0.4, u[1], u[2] - 4.3], [1, 4, 1], [seat ? -30 : 8, 0, (i % 2 ? 24 : -24) + Math.sign(sh[0]) * -16]); } limb('wrap', el, wr, 6, 6, 'cloth', { mat: 'wrinkle' }); hand(wr, dir, 'skin', { mat: 'stalk' }); }
            // Las varas de la mochila, con lo que queda de dos banderas
            for (const k of [1, -1]) { const a = T([k * 8, -2, 8.6]), b = T([k * 10.4, 48 - (k < 0 ? 9 : 0), 12]); limb('pole', b, a, 2, 2, 'leather', { mat: 'bark' }); cube('tip', b, [2, 4, 2], 'gold', tr([0, 45, 0])); strip('flag', b.map((v, i) => v - [0, 2, 0][i]), [b[0] + k * 1.5, b[1] - 17, b[2] + 3], [0, 0, 1], 8, k > 0 ? 'gold' : 'cloth', { opt: { torn: 'down' } }); }
            limb('bar', T([10, 21, 9.4]), T([-10, 21, 9.4]), 2, 2, 'leather', { mat: 'bark' }); cube('pack', T([0, 14, 9]), [14, 15, 6], 'leather', tr([0, 0, 0]), { mat: 'cloth' }); limb('bedroll', T([11, 24, 10]), T([-11, 24, 10]), 7, 7, 'cloth', { mat: 'cloth' });
            // Las 149 chapas, una por cada quien. Cuelgan de quince cuerdas
            for (let i = 0, left = 149; i < 15; i++) { const x = (i - 7) * 1.9, long = i === 7 ? 9 : 10, back = seat ? j => [x * (1 + j * 0.05), Math.max(17.6, 44 - j * 4), 17 + Math.min(9, j * 0.9) + rnd(i) * 1.2 + (44 - j * 4 < 17.6 ? (j - 7) * 3 : 0)] : j => [x * (1 + j * 0.075), 60 - j * 4.6 - rnd(i) * 2, 13.4 + j * 0.5 + (i % 2) * 0.8]; for (let j = 0; j < long && left; j++, left--) { const p = back(j); cube('tag', p, [2, 4, 1], j % 4 === i % 4 ? 'gold' : 'bone', [seat && j > 6 ? -70 : -6, 0, rnd(i * 11 + j) * 24 - 12], { flat: true }); } }
            // La cabeza: pelo corto echado atrás, barba y las gafas de nieve, con un cristal roto
            cube('hair_top', head([0, 7, 1]), [12, 3, 12], 'hair', hr([0, 0, 0])); cube('hair_back', head([0, 2, 6]), [12, 11, 3], 'hair', hr([0, 0, 0]));
            for (let i = 0; i < 9; i++) limb('tuft', head([(i % 3 - 1) * 4, 7.4, -3 + Math.floor(i / 3) * 4]), head([(i % 3 - 1) * 5, 10 - rnd(i), 3 + Math.floor(i / 3) * 4]), 4, 2, 'hair', { opt: { shade: -0.05 * (i % 2) } });
            for (let i = 0; i < 9; i++) { const a = (i - 4) * 23 * RAD; limb('beard', head([Math.sin(a) * 5, -2.6 - (Math.abs(i - 4) < 2) * 2, -Math.cos(a) * 4.8 - 0.6]), head([Math.sin(a) * 3.6, -9 - Math.cos(a) * 4 - rnd(i) * 1.6, -Math.cos(a) * 5.4 - 1.4]), 3, 2, 'hair', { opt: { flow: 'down', shade: -0.06 * (i % 2) } }); } limb('moustache', head([3.4, -3.4, -5.6]), head([-3.4, -3.4, -5.6]), 2, 2, 'hair');
            cube('strap', head([0, 7, 0.6]), [13, 2, 13], 'leather', hr([-14, 0, 0]), { mat: 'cloth' }); for (const k of [1, -1]) { cube('goggle', head([k * 3, 9.2, -4.6]), [5, 4, 2], 'gold', hr([-52, 0, 0])); cube('lens', head([k * 3, 9.9, -5.2]), [3, 2, 1], 'dark', hr([-52, 0, 0]), { flat: true }); }
        }

        if (kind === 'c') {
            const po = { mat: 'bisque' };
            limb('waist', T([0, 12, 0]), T([0, -2, 0]), 10, 8, 'bisque', po); cube('ribs', T([0, 17, 0]), [15, 11, 10], 'bisque', tr([0, 0, 0]), po); cube('yoke', T([0, 23, 0.4]), [22, 4, 8], 'bisque', tr([0, 0, 0]), po); cube('hips', T([0, -1, 0]), [13, 6, 9], 'bisque', tr([0, 0, 0]), po);
            // Donde se rompió, está pegado con oro
            const crack = (list, z = -5.2) => { for (let i = 0; i + 1 < list.length; i++) limb('crack', T([...list[i], z]), T([...list[i + 1], z]), 1, 1, 'gold', { flat: true }); };
            crack([[-7, 21], [-3, 18], [-1, 19.5], [2, 15], [1, 12]]); crack([[2, 15], [6, 16.4]]); crack([[-3, 18], [-5, 13]]); crack([[5, 22], [1, 18], [-3, 20], [-6, 14]], 5.2);
            const crackHead = list => { for (let i = 0; i + 1 < list.length; i++) limb('crack', head([...list[i], -5.7]), head([...list[i + 1], -5.7]), 1, 1, 'gold', { flat: true }); }; crackHead([[-4, 6], [-2.6, 3.4], [-3.6, 1], [-2, -2], [-3, -5]]);
            for (const k of [1, -1]) for (let i = 0; i < 3; i++) cube('lid', head([k * (1.6 + i * 1.3), 0.6 - (i === 1) * 0.5, -5.6]), [2, 1, 1], 'gold', hr([0, 0, k * (i - 1) * 22]), { flat: true });
            // Los brazos y las piernas, a piezas, con la junta de oro
            const jointed = (a, b, w, end) => { const d = c.one(c.less(b, a)), q = a.map((v, i) => v + d[i] * 2); limb('part', q, b.map((v, i) => v - d[i]), w, w, 'bisque', po); cube('joint', a, [w - 1, w - 1, w - 1], 'gold', [45, 0, 45]); };
            const arms = seat ? [1, -1].map(k => [[k * 12, 48, 2], [k * 18, 37, -1], [k * 14, 29.6, -10], [k * -0.1, 0.1, -1]]) : [1, -1].map(k => [[k * 12, 66, 0], [k * 18, 54, 2], [k * 23, 43, -5], [k * 0.45, -0.75, -0.5]]);
            for (const [sh, el, wr, dir] of arms) { jointed(sh, el, 6); jointed(el, wr, 5); hand(wr, dir, 'bisque', po); }
            for (const [h, kn, an] of LEGS) { jointed(h, kn, 8); jointed(kn, an, 6); if (seat) limb('foot', an, [an[0] - Math.sign(kn[0]) * 7, an[1], an[2] - 1], 5, 4, 'bisque', po); else { limb('foot', an, [an[0], an[1] - 8, an[2] - 5], 5, 4, 'bisque', po); } }
            // La tela, poca y flotando
            const wave = (name, p, w, mat, q) => { for (let i = 0; i + 1 < p.length; i++) strip(name, p[i], p[i + 1], q, w, mat, { opt: { torn: i + 2 === p.length ? 'down' : null, whole: true, shade: 0.05 * (i % 2) } }); };
            drape('sash', 10, a => T([Math.sin(a * RAD) * 7, 3.6, -Math.cos(a * RAD) * 5.2]), a => T([Math.sin(a * RAD) * 8.4, -4.4, -Math.cos(a * RAD) * 6.4]), 6, 'cloth', { opt: { torn: null } });
            const y = H[1]; if (seat) { for (let i = 0; i < 3; i++) wave('panel', [[(i - 1) * 6, y - 3, -5], [(i - 1) * 7, 19, -14], [(i - 1) * 8, 6 + i, -17]], 7, 'cloth', [0, 0.4, -1]); for (const k of [1, -1]) wave('ribbon', [[k * 6, y, 5], [k * 20, y - 6, 10], [k * 30, y - 2, 13], [k * 38, y - 12, 12]], 5, 'gold', [0, 0.4, -1]); }
            else { wave('panel', [[0, y - 3, -6.6], [0, y - 18, -9], [1, y - 34, -7]], 9, 'cloth', [0, 0.1, -1]); wave('panel', [[0, y - 3, 6.6], [0, y - 16, 11], [-1, y - 28, 18], [0, y - 36, 27]], 10, 'cloth', [0, 0.4, 1]); for (const k of [1, -1]) wave('ribbon', [[k * 6, y, 5], [k * 15, y - 12, 12], [k * 22, y - 18, 13], [k * 30, y - 32, 18]], 5, 'gold', [0, 0.4, -1]); }
            // Las seis puntas del hexágono, detrás. A una le falta un trozo
            const mid = seat ? [0, 46, 13] : [0, 64, 11], rad = 21; for (let i = 0; i < 6; i++) {
                const a = (i * 60 + 30) * RAD, u = [Math.sin(a), Math.cos(a), 0], v = [Math.cos(a), -Math.sin(a), 0], p = (k, w = 0, z = 0) => mid.map((x, j) => x + u[j] * k + v[j] * w + (j === 2 ? z : 0)), far = i === 4 ? 5 : 0;
                limb('blade', p(rad + 17 + far), p(rad + 1 + far), 7, 3, 'bisque', po); limb('blade', p(rad + 22 + far), p(rad + 14 + far), 4, 2, 'bisque', po); limb('blade', p(rad + 4 + far), p(rad - 4 + far), 4, 2, 'bisque', po); for (const k of [1, -1]) limb('edge', p(rad + 20 + far, k * 2), p(rad + far, k * 4), 1, 4, 'gold', { flat: true }); cube('gem', p(rad + 9 + far, 0, -1.6), [3, 3, 2], 'dark', [0, 0, -a / RAD + 45], { flat: true }); glow('gem_light', p(rad + 9 + far, 0, -2.4), [1, 1, 1], [0, 0, 45]);
                const b = (i * 60 + 90) * RAD, e = [Math.sin(b), Math.cos(b), 0], lap = k => mid.map((x, j) => x + (u[j] * (1 - k) + e[j] * k) * (rad - 4)); if (i !== 3) limb('line', lap(0.08), lap(i === 4 ? 0.5 : 0.92), 1, 1, 'gold', { flat: true });
            }
            // El pelo sube, como si estuviera debajo del agua
            cube('hair_top', head([0, 7, 1]), [12, 3, 13], 'hair', hr([0, 0, 0])); cube('hair_back', head([0, 2, 6]), [12, 12, 3], 'hair', hr([0, 0, 0]));
            for (let i = 0; i < 15; i++) { const a = i / 15 * 360 * RAD, sx = Math.sin(a), cz = -Math.cos(a), l = 13 + rnd(i) * 9, p = head([sx * 5.4, 7, 1 + cz * 5.4]), q = head([sx * 8 + 1, 7 + l * 0.55, 3 + cz * 7]), r2 = head([sx * 6 + 2 * Math.sin(i), 7 + l, 6 + cz * 5]); strip('hair', q, p, [sx, 0.1, cz], 4, 'hair', { opt: { shade: -0.05 * (i % 2) } }); strip('hair', r2, q, [sx, -0.1, cz], 4, 'hair', { opt: { torn: 'up', whole: true, shade: -0.03 } }); }
        }
    }
    m.pack([/^(skin|bisque|hair|dark|gold)$/, /./]);
    m.save(process.argv[2]);
};
