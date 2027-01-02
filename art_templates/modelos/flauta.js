// Lo que tienen en común las tres bestias de la flauta: cada una es un instrumento, y ninguna tiene ojos. Lo que tienen son agujeros, como los que tapa con los dedos quien
// toca, y se encienden cuando la flauta las llama.
//
//     const F = require('./flauta');
//     m.paint = F.paint({ wood: [...], hide: [...] });                       ← sus colores, encima de los de la familia
//     F.hole(m, bone, 'right_hole_1', [x, y, z], 1.6);                       ← un agujero: el cerco, lo negro y la luz, que va en su propio hueso
//     F.tune(L, ['right_hole_1', …], [[0.3, 0], [0.5, 2], …], dur)           ← una melodía: en qué momento se enciende cada uno
//     const { P, at, limb, paw, tooth, tube } = F.kit(m);                     ← las piezas: una caja por su centro, una pata, una zarpa, un diente y un tubo de ocho caras
//     const { sample, ease, out, shake, clean, fling } = F.moves(m, base);    ← lo que tiembla, lo que se sacude y una pista sacada de una cuenta
//     F.rest(m)                                                              ← quita las animaciones de la plantilla que no usa ninguna de las tres
'use strict';
const DIM = 0.55, r3 = v => Math.round(v * 1000) / 1000;

const paint = own => ({
    horn: ['3a3026', '6a5a48', '9a8870', 'c4b498', 'e4d8c0', 'fcf8ec'],
    rope: ['3a2810', '644618', '946c24', 'c0953a', 'e0bf68', 'f8e8ac'],
    brass: ['2a1c10', '553a1c', '876030', 'b88c4c', 'deb97c', 'faeac0'],
    maw: ['12060c', '2a0e1a', '4e1a2a', '7c2c3c', 'ac4e58', 'd88a88'],
    dark: ['060408', '0c080e', '140e18', '1e1624', '2c2034', '40304a'],
    light: ['5a3c9c', '8a62dc', 'b894fa', 'e2d2ff', 'ffffff'],
    glow: ['5a3c9c', '8a62dc', 'b894fa', 'e2d2ff', 'ffffff'],
    ...own,
});

// at: el centro, en la superficie; la luz asoma hacia -z. Si la pieza va girada, que lo vaya el hueso o que se diga en r y o.
const hole = (m, bone, name, [x, y, z], size = 1.6, { r, o, sheet = 'light' } = {}) => {
    // Redondo, pero de cubos: dos tiras cruzadas
    const at = (b, n, s, deep, mat, opt) => [[s, s * 0.58, ''], [s * 0.58, s, '_tall']].forEach(([w, h, more]) => m.flat(b, n + more, [x - w / 2, y - h / 2, z - deep], [w, h, deep + 0.6], mat, { r, o, sheet, opt }));
    at(bone, name + '_rim', size + 1.2, 0.1, 'husk', { paint: 'brass', shade: -0.1 });
    at(bone, name + '_dark', size + 0.3, 0.22, 'husk', { paint: 'dark', shade: -0.35 });
    m.bone(name, bone, [x, y, z]);
    at(name, name, size, 0.38, 'light', { paint: 'light', glow: true, shade: -0.06 });
};

// notes: [[segundo, cuál], …], en orden. Los que no suenan se quedan a media luz, encogidos.
// long: el eje a lo largo del que no encoge, por si lo que se enciende es una cuerda de pie.
const tune = (L, holes, notes, dur = 0.26, long = 2) => Object.fromEntries(holes.map((h, i) => {
    const mine = notes.filter(n => n[1] === i || n[1] === 'all').map(n => n[0]), big = k => [0, 1, 2].map(a => a === long ? 1 : k), low = big(DIM), keys = [[0, low]];
    for (const t of mine) {
        const a = Math.max(keys[keys.length - 1][0] + 0.01, t - 0.04);
        keys.push([r3(a), low], [r3(t + 0.02), big(1.25), 'easeOutQuad'], [r3(Math.min(L - 0.02, t + dur)), low, 'easeInOutSine']);
    }
    keys.push([L, low]);
    return [h, { scale: keys }];
}));

const rest = m => { for (const n of ['attack', 'cast', 'rush_wind', 'rush', 'fuse']) delete m.animations[n]; };

// ── Las piezas ───────────────────────────────────────────────────────────────
const P = (paint, shade = 0, more = {}) => ({ paint, shade, ...more });
const kit = m => {
    const at = (bone, name, mid, size, mat, paint, o = {}) => { const { shade, more = {}, sheet = 'small', ...rest } = o; return m.box(bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { o: mid, sheet, ...rest, opt: P(paint, shade, more) }); };
    const limb = (bone, name, mid, size, o = {}) => at(bone, name, mid, size, 'wrinkle', 'hide', { sheet: 'limb', ...o });
    // Una zarpa de tres uñas, con el pie en x, z
    const paw = (bone, n, x, z, w) => {
        limb(bone, n + '_paw', [x, 1.5, z - 0.6], [w, 3, 7], { shade: 0.02 });
        for (let i = 0; i < 3; i++) {
            const cx = x - w / 2 + 1.2 + i * (w - 2.4) / 2, r = [0, (i - 1) * -10, 0], o = [cx, 1, z - 3];
            at(bone, `${n}_toe_${i + 1}`, [cx, 1.5, z - 4.4], [2, 3, 3], 'wrinkle', 'hide', { sheet: 'limb', r, o, i: 0.1, shade: 0.06, more: { share: 2 } });
            at(bone, `${n}_claw_${i + 1}`, [cx, 1, z - 6.6], [1, 2, 3], 'beak', 'horn', { r, o, i: 0.15, shade: -0.1, more: { share: 2 } });
        }
    };
    const tooth = (bone, name, [x, y, z], w, h, up, lean = 0) => {
        const o = [x, y, z], k = up ? 1 : -1;
        at(bone, name, [x, y + k * h / 2, z], [w, h, w], 'bone', 'horn', { r: [0, 0, lean], o, shade: -0.06, more: { share: 3 } });
        at(bone, name + '_tip', [x, y + k * (h + 0.6), z], [1, 2, 1], 'bone', 'horn', { r: [0, 0, lean], o, i: w > 1 ? 0.1 : -0.1, shade: 0.12, more: { share: 2 } });
    };
    // Un tubo a lo largo de z, de ocho caras: el centro de la punta de delante, lo ancho y lo largo
    const tube = (bone, name, [x, y, z], wide, len, mat, paint, { shade = 0, share, more = {}, ...o } = {}) => {
        const s = Math.max(1, Math.round(wide * 0.42)), mid = [x, y, z + len / 2];
        [[wide, s, 0], [s, wide, 0], [wide, s, 45], [s, wide, 45]].forEach(([w, h, turn], i) => at(bone, `${name}_${i + 1}`, mid, [w, h, len], mat, paint, { ...o, i: (o.i || 0) - 0.01 * i, r: [0, 0, turn], shade: shade + (turn ? -0.03 : 0.02), more: { ...more, ...(share ? { share } : {}) } }));
    };
    return { P, at, limb, paw, tooth, tube };
};

// Una barra de un punto a otro, para los arcos: se dice en qué plano va ('xz', 'yz' o 'xy') y los dos puntos en ese plano; still, lo que vale el eje que falta.
const beam = kit => (bone, name, plane, still, a, b, [wide, thick], mat, paint, { more = 1, ...o } = {}) => {
    const [d0, d1] = [b[0] - a[0], b[1] - a[1]], len = Math.max(1, Math.round(Math.hypot(d0, d1) + more)), c = [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2], deg = (p, q) => r3(Math.atan2(p, q) * 180 / Math.PI);
    if (plane === 'xz') return kit.at(bone, name, [c[0], still, c[1]], [wide, thick, len], mat, paint, { r: [0, deg(d0, d1), 0], ...o });
    if (plane === 'yz') return kit.at(bone, name, [still, c[0], c[1]], [thick, wide, len], mat, paint, { r: [deg(-d0, d1), 0, 0], ...o });
    return kit.at(bone, name, [c[0], c[1], still], [wide, len, thick], mat, paint, { r: [0, 0, deg(-d0, d1)], ...o });
};

// ── Los movimientos ──────────────────────────────────────────────────────────
const moves = m => {
    const { thin } = require('./patas'), R = r3, names = new Set(m.bones.map(b => b.name));
    // Una pista a partir de una cuenta: f(t) da los tres números. slack: lo que se puede apartar de la curva al quitar momentos
    const sample = (L, f, slack = 0.05, step = 0.02) => { const n = Math.round(L / step); return thin(Array.from({ length: n + 1 }, (_, i) => [R(L * i / n), f(L * i / n).map(R)]), slack); };
    const ease = k => k * k * (3 - 2 * k), out = k => 1 - (1 - k) ** 3;
    // Lo que queda temblando de unos golpes, [[segundo, fuerza], …]. En bucle, también lo de la vuelta anterior
    const since = (t, L, hits, loop) => hits.flatMap(([at, k]) => loop ? [[t - at, k], [t - at + L, k]] : [[t - at, k]]).filter(([d]) => d >= -1e-6).sort((a, b) => a[0] - b[0]);
    const shake = (L, hits, loop) => (t, fast, slow) => since(t, L, hits, loop).reduce((n, [d, k]) => n + k * Math.exp(-d * slow) * Math.cos(d * fast), 0);
    // Lo que cuelga, sacudido: list, [[hueso, cuánto, retraso], …]
    const fling = (L, hits, list) => { const f = (t, lag) => hits.reduce((n, [at, k]) => { const d = t - at - lag; return n + (d > 0 ? k * Math.exp(-d * 6) * Math.sin(d * 22) : 0); }, 0), { ramp } = require('./gestos');
        return Object.fromEntries(list.map(([b, amp, lag]) => [b, { rotation: sample(L, t => [amp * f(t, lag) * (1 - ramp(t, L - 0.15, L)), 0, 0], 0.4, 0.04) }])); };
    const clean = bones => Object.fromEntries(Object.entries(bones).filter(([b]) => names.has(b)));
    return { R, sample, ease, out, since, shake, fling, clean };
};

module.exports = { r3, paint, hole, tune, rest, kit, beam, moves, DIM };
