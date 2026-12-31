// Pap, la que cuida a quien se deja. Es una de las cinco Calamidades de la serie. Allí solo se le ven unos ojillos por parejas en una rendija oscura y unos hilos que le
// salen hacia gente encogida, del tamaño de un muñeco, tumbada en la hierba. Eso está tal cual, y es lo que tienes delante.
// Lo inventado es lo de detrás: un montón de pelo, agachado como una clueca, con un trozo de prado encima; bigotes largos con los que tantea, y dos brazos con los que
// rodea a los suyos. El altar queda delante de la rendija. En el juego va al doble.
'use strict';
const { Model } = require('./taller');
const c = require('./curvas'), s = require('./serpiente');
const { arm } = require('./brazos');
const m = new Model('pap', [256, 320]);
const RAD = Math.PI / 180;
m.paint = {
    hair: ['0b0708', '191012', '2b1c1d', '43302c', '61493e', '86695a'],
    wrinkle: ['3a2022', '6a403c', '98685a', 'c0927a', 'dfbb9e', 'f4dcc2'],
    leaf: ['18220f', '2a3a18', '435a25', '637f38', '8aa752', 'b6cc7c'],
    thread: ['5e3040', '9a5a6c', 'd08e9c', 'f0c6cc', 'fff4f4'],
    void: ['020103', '050307', '09050c'],
    glow: ['c8942c', 'f2c850', 'ffe88e', 'fff8d2'],
    cloth: ['16283a', '27435c', '3f6480', '638aa3', '92b2c4', 'c4d8e0'], red: ['3a1414', '642424', '8f3a34', 'b65c4c', 'd68a72', 'ecb8a0'],
    moss: ['222a18', '3a4628', '586840', '7a8a5c', 'a0ae84', 'c8d2b0'], sand: ['3e3020', '665238', '8f7654', 'b49a76', 'd2bd9c', 'ebdcc2'], plum: ['2a1830', '46294e', '66406e', '88608e', 'ac88b0', 'd0b4d2'],
};
const rnd = i => { const v = Math.sin(i * 127.1 + 11.3) * 43758.5453; return v - Math.floor(v); };
const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const hair = shade => ({ sheet: 'fur', opt: { shade: shade - 0.30, tip: 3.4, share: 5, flow: 'down', torn: 'down', whole: true } }), black = { sheet: 'void', opt: { paint: 'void' } }, lit = { sheet: 'light', opt: { paint: 'glow', glow: true } };
const cube = (bone, name, mid, size, mat, r = [0, 0, 0], o = {}) => m[mat === 'light' ? 'flat' : 'box'](bone, name, mid.map((v, i) => v - size[i] / 2), size, mat, { r, o: mid, ...o });
// Una tira de a a b que mira hacia n: w de ancho y uno de grueso. Va de tres en tres de largo, para que las iguales compartan dibujo
const strip = (bone, name, a, b, n, w, mat, o) => {
    const Y = c.one(c.less(a, b)), X = c.one(cross(Y, n.map(v => -v))), Z = cross(X, Y), L = Math.max(3, Math.round(c.far(c.less(a, b)) / 3) * 3);
    m.plate(bone, name, [a[0] - w / 2, a[1] - L, a[2] - 0.5], [w, L, 1], mat, { r: s.euler([0, 1, 2].map(i => [X[i], Y[i], Z[i]])), o: a, ...o });
};

m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 0, 0]);
m.bone('base', 'body', [0, 0, 34]);
m.bone('lid', 'body', [0, 27, 58]); // lo de arriba es una tapa: al abrirse, la rendija es una boca

// ── El montón. Un punto de su piel: a esta altura, hacia este lado (−90, delante) y f veces más ancho. Se echa un poco hacia delante, sobre los suyos ─
const WIDE = 39, DEEP = 27, at = (y, a, f) => [Math.cos(a * RAD) * WIDE * f, y, 34 - 5 * Math.sin(Math.PI * Math.min(1, y / 73)) + Math.sin(a * RAD) * DEEP * f], out = a => [Math.cos(a * RAD) * DEEP, 0, Math.sin(a * RAD) * WIDE];
const round = y => Math.sqrt(Math.max(0.02, 1 - (y / 73) ** 3)), front = a => Math.abs(((a + 90 + 540) % 360) - 180);
let strips = 0;
const row = (bone, n, [y1, f1], [y2, f2], w, shade, only = () => true, low = () => 0) => {
    for (let i = 0; i < n; i++) {
        const k = ++strips, a = -90 + 360 * (i + (n % 2 ? 0 : 0.5)) / n + 6 * (rnd(k) - 0.5);
        if (!only(a)) continue;
        const u = c.one(out(a));
        strip(bone, `strip_${k}`, at(y1 + 4 * (rnd(k + 50) - 0.5), a, f1), at(y2 + (y2 > 4 ? 6 * (rnd(k + 90) - 0.5) : 0) + low(a), a + (y2 > 12 ? 9 : 3) * (rnd(k + 130) - 0.5), f2 + (k % 4 ? 0 : 0.09 * rnd(k + 210))), c.one([u[0], 0.35, u[2]]), w + (k % 3) - 1, 'hair', hair(shade + 0.11 * (rnd(k + 170) - 0.5)));
    }
};
row('base', 28, [32, 0.95], [8, 1.06], 9, -0.10, a => front(a) > 58);
row('base', 34, [18, 1.0], [2.2, 1.06], 8, -0.04);
row('lid', 34, [48, 0.85], [25, 1.05], 9, -0.08, undefined, a => Math.max(0, 8 - front(a) * 0.12));
row('lid', 28, [59, 0.68], [38, 1.0], 9, -0.02);
row('lid', 20, [67, 0.45], [49, 0.90], 9, 0.04);
row('lid', 12, [72, 0.16], [59, 0.72], 9, 0.10);
row('lid', 6, [74, 0.0], [67, 0.46], 11, 0.14);
// Lo de debajo del pelo, para que no se vea hueco: por capas, y sin esquinas que asomen
const inside = (bone, name, y1, y2, f, only = () => true) => [[0.88, 0.42], [0.66, 0.70], [0.38, 0.88]].forEach(([x, z], i) => { const w = Math.round(WIDE * f * x) * 2, d = Math.round(DEEP * f * z) * 2, mid = 34 - 5 * Math.sin(Math.PI * (y1 + y2) / 146), near = only() ? mid - d / 2 : 27; cube(bone, `${name}_${i + 1}`, [0, (y1 + y2) / 2, (near + mid + d / 2) / 2], [w, y2 - y1, Math.max(2, Math.round(mid + d / 2 - near))], 'light', [0, 0, 0], black); });
inside('base', 'core_a', 1, 15, 0.97); inside('base', 'core_b', 15, 36, 0.94, () => false);
inside('lid', 'core_c', 36, 47, 0.86); inside('lid', 'core_d', 47, 57, 0.72); inside('lid', 'core_e', 57, 65, 0.50);

// ── Dos orejas largas, caídas. Las levanta cuando te presta atención ─────────
for (const k of [1, -1]) {
    const b = k > 0 ? 'right_ear' : 'left_ear', p = (x, y, z) => [k * x, y, z], n = c.one([k * 0.3, 0.25, -1]);
    m.bone(b, 'lid', p(22, 56, 13)); m.bone(b + '_tip', b, p(38, 59.5, 11));
    strip(b, b + '_a', p(20, 53, 14), p(39, 60, 10.6), n, 8, 'hair', { sheet: 'fur', opt: { shade: -0.10, flow: 'down', tip: 1 } }); strip(b, b + '_b', p(20, 55, 15.4), p(40, 60.6, 12), n, 6, 'hair', { sheet: 'fur', opt: { shade: -0.20, flow: 'down', tip: 1 } });
    // La punta, de tiras de distinto largo: más ancha por el medio y acabada en pico
    [[37, 62.2, 10.6, 44.6, 43, 8.6, 9, 0.08], [38, 63, 11.4, 47.4, 34, 8.6, 6, 0.02], [39.6, 61.6, 12, 50, 42, 10, 6, -0.04], [36.4, 60, 11.8, 41, 46, 10, 6, -0.06]].forEach(([x1, y1, z1, x2, y2, z2, w, shade], i) => strip(b + '_tip', `${b}_tip_${i + 1}`, p(x1, y1, z1), p(x2, y2, z2), n, w, 'hair', hair(shade)));
}

// ── La rendija: detrás no se ve nada, solo ojos ───────────────────────────────
cube('base', 'dark', [0, 26, 26], [66, 22, 2], 'light', [0, 0, 0], black); cube('base', 'dark_top', [0, 45, 27], [46, 18, 2], 'light', [0, 0, 0], black); cube('base', 'dark_floor', [0, 16.5, 18], [60, 3, 18], 'light', [0, 0, 0], black);
[-30, -19, -7, 6, 18, 29].forEach((x, i) => { const z = 8.4 + (x / 33) ** 2 * 9; cube('base', `lip_${i + 1}`, [x, 16.6 + (i % 2) * 0.8, z], [14, 5, 6], 'wrinkle', [12, -x * 1.1, (i % 2 ? 3 : -3)], { sheet: 'skin', opt: { shade: -0.30 } }); });
// [x, y, hondura, tamaño, separación]: los nueve primeros se ven siempre; los otros, solo si se abre
const EYES = [[1, 27.6, 13, 3, 5.4], [-14, 25.4, 15, 2, 3.8], [15.5, 24.8, 14, 2, 3.6], [-25.5, 28.4, 19, 2, 3.8], [26, 28.6, 19, 2, 3.4], [-6.4, 23.2, 13, 1, 2.4], [8.6, 30.6, 17, 1, 2.4], [33, 25, 22, 1, 2.2], [-33.5, 24.4, 22, 1, 2.2],
    [-10, 34, 21, 2, 3.8], [13, 35.4, 21, 2, 3.6], [1, 34.6, 23, 1, 2.4], [-22, 35, 23, 1, 2.4], [24, 35, 23, 1, 2.4]];
EYES.forEach(([x, y, z, size, gap], i) => {
    const b = `eyes_${i + 1}`;
    m.bone(b, 'base', [x, y, z]);
    for (const k of [-1, 1]) cube(b, `${b}_${k > 0 ? 'r' : 'l'}`, [x + k * gap / 2, y + (i % 3 - 1) * k * 0.3, z], [size, size, 1], 'light', [0, 0, 0], lit);
});

// ── El prado que lleva encima, y el de los suyos ──────────────────────────────
let blades = 0;
const blade = (bone, p, lean, h, shade = 0, name = 'blade') => { const k = ++blades, t = rnd(k + 5) * 360; strip(bone, `${name}_${k}`, [p[0] + Math.cos(t) * lean, p[1] + h, p[2] + Math.sin(t) * lean], p, [Math.cos(t + 1), 0, Math.sin(t + 1)], 3, 'burr', { sheet: 'grass', opt: { paint: 'leaf', shade: shade + 0.12 * (rnd(k + 7) - 0.5), share: 6, torn: 'up', whole: true } }); };
for (let i = 0; i < 30; i++) { const y = 71 - i * 0.72, a = i * 137.5; blade('lid', at(y - 2.4, a, round(y) * 0.92), 2.2, 6 + 3 * rnd(i + 300), 0.04); }
[[62, -40], [68, 150], [56, -128], [60, 40]].forEach(([y, a], i) => { const [x, , z] = at(y, a, round(y) * 0.94), b = `flower_${i + 1}`; m.bone(b, 'lid', [x, y - 3, z]); cube(b, `stem_${i + 1}`, [x, y + 2.5, z], [1, 11, 1], 'light', [0, 0, 0], { sheet: 'grass', opt: { paint: 'leaf' } }); cube(b, `petals_${i + 1}`, [x, y + 8.5, z], [3, 1, 3], 'light', [10, 45 * i, 0], { sheet: 'grass', opt: { paint: 'thread', shade: 0.1 } }); cube(b, `heart_${i + 1}`, [x, y + 9, z], [1, 1, 1], 'light', [10, 45 * i, 0], { sheet: 'grass', opt: { paint: 'glow' }, i: 0.1 }); });

// ── Los suyos: cinco personas encogidas y arrugadas, tan a gusto ──────────────
// Tumbadas boca arriba, con la cabeza hacia ella. [x, z, hacia dónde, ropa]
const DOLLS = [[-29, -11, 38, 'cloth'], [-19, -23, 22, 'red'], [-8, -30, 6, 'sand'], [11, -29, -10, 'moss'], [24, -17, -32, 'plum']];
const HEADS = DOLLS.map(([x, z, yaw, wear], i) => {
    const n = `doll_${i + 1}`, r = [0, yaw, 0], M = s.matrix(r), put = (b, name, [dx, dy, dz], size, mat, o) => m[mat === 'light' ? 'flat' : 'box'](b, `${n}_${name}`, [x + dx - size[0] / 2, dy, z + dz - size[2] / 2], size, mat, o);
    const skin = (shade = 0) => ({ sheet: 'doll', opt: { shade } }), dress = (shade = 0) => ({ sheet: 'doll', opt: { paint: wear, shade } });
    m.bone(n, 'body', [x, 0, z], r); m.bone(n + '_up', n, [x, 1, z]); m.bone(n + '_head', n + '_up', [x, 1.8, z + 4]);
    put(n, 'leg_r', [1.1, 0.3, -2.4], [2, 2, 5], 'cloth', { ...dress(-0.06), i: -0.2, r: [0, 9, 0] }); put(n, 'leg_l', [-1.1, 0.3, -2.4], [2, 2, 5], 'cloth', { ...dress(0), i: -0.2, r: [0, -12, 0] });
    put(n + '_up', 'chest', [0, 0.2, 2], [4, 3, 4], 'cloth', { ...dress(0.06), i: -0.1 });
    put(n + '_up', 'arm_r', [1.9, 2, 1.8], [1, 1, 4], 'wrinkle', { ...skin(), r: [0, 30, 0], i: 0.15 }); put(n + '_up', 'arm_l', [-1.9, 2, 1.2], [1, 1, 4], 'wrinkle', { ...skin(), r: [0, -36, 0], i: 0.15 });
    put(n + '_head', 'head', [0, 0.4, 6], [4, 4, 4], 'wrinkle', { ...skin(0.10), i: 0.3 });
    put(n + '_head', 'hair', [0, 0, 7.8], [5, 3, 2], 'hair', { sheet: 'doll', opt: { paint: ['sand', 'moss', 'plum', 'sand', 'cloth'][i], shade: 0 } });
    for (const k of [-1, 1]) put(n + '_head', `lid_${k > 0 ? 'r' : 'l'}`, [k * 1.1, 4, 6.3], [1, 1, 1], 'light', { ...black, i: -0.1 });
    put(n + '_head', 'smile', [0, 4, 4.8], [2, 1, 1], 'light', { ...black, i: -0.2 });
    for (let j = 0; j < 5; j++) { const t = j * 1.25 + i, X = Math.cos(t) * 5.2, Z = 2 + Math.sin(t) * 6.4; blade(n, [x + X, 0, z + Z], 1.2, 3, 0, `${n}_blade`); }
    const p = [0, 3.4, 8]; // el hilo le entra por la coronilla
    return [x + M[0][1] * p[1] + M[0][2] * p[2], p[1], z + M[2][1] * p[1] + M[2][2] * p[2]];
});

// ── Los hilos: de la rendija a cada cabeza. Miden siempre lo mismo; si las puntas se acercan, hacen más arco ─
const TIE = { n: 7, len: [], names: [], from: DOLLS.map(([x], i) => [x * 0.72, 17.6, 13 + Math.abs(x) * 0.12]) };
const arch = (a, b, side, up) => [a, a.map((v, j) => v + (b[j] - v) * 0.3 + [side * 0.6, up, 0][j]), a.map((v, j) => v + (b[j] - v) * 0.72 + [side, up * 0.8, 0][j]), b];
const measure = pts => c.length(c.spline(pts));
const string = (i, b = HEADS[i], side = 0) => { // cuánto arco hace falta para que llegue justo
    const total = TIE.n * TIE.len[i], a = TIE.from[i]; let lo = 0, hi = 60;
    for (let k = 0; k < 22; k++) { const mid = (lo + hi) / 2; if (measure(arch(a, b, side, mid)) < total) lo = mid; else hi = mid; }
    return c.follow(arch(a, b, side, lo), TIE.n, TIE.len[i]);
};
DOLLS.forEach((d, i) => {
    TIE.len[i] = Math.ceil(measure(arch(TIE.from[i], HEADS[i], 0, 11)) / TIE.n);
    TIE.names[i] = c.build(m, { name: `tie_${i + 1}`, parent: 'body', from: TIE.from[i], len: TIE.len[i], rest: { dirs: string(i) }, draw: (k, b, f, L) => {
        m.flat(b, b, [f[0] - 0.5, f[1] - 0.5, f[2] - L - 0.2], [1, 1, L], 'light', { sheet: 'thread', opt: { paint: 'thread' }, i: 0.05 });
        m.bone(b + '_sip', b, [f[0], f[1], f[2] - L / 2]); // lo que baja por el hilo: un bulto que va de su cabeza a la rendija
        m.flat(b + '_sip', b + '_sip', [f[0] - 1, f[1] - 1, f[2] - L / 2 - 1.5], [2, 2, 3], 'light', { sheet: 'light', opt: { paint: 'thread', shade: 0.25, glow: true }, i: 0.1 });
    } });
});

// ── Los bigotes: cuatro, gordos en la raíz, con los que tantea ────────────────
const FEEL = { n: 9, len: 9, names: [], from: [[9.6, 20.6, 26], [-9.6, 20.6, 26], [25, 21.6, 26], [-25, 21.6, 26]] }, K = i => i % 2 ? -1 : 1;
const reach = (i, pts) => c.limber(c.follow([FEEL.from[i], [FEEL.from[i][0] * 1.06, 22.4, 10], ...pts], FEEL.n, FEEL.len), 62);
const WAVE = i => i < 2 ? [[K(i) * 15, 45, -3], [K(i) * 20, 57, -20], [K(i) * 21, 44, -38], [K(i) * 20, 34, -42]] : [[K(i) * 38, 40, 4], [K(i) * 54, 46, -8], [K(i) * 60, 32, -22], [K(i) * 60, 22, -24]];
FEEL.from.forEach((f0, i) => { FEEL.names[i] = c.build(m, { name: `feeler_${i + 1}`, parent: 'body', from: f0, len: FEEL.len, rest: { dirs: reach(i, WAVE(i)) }, draw: (k, b, f, L) => {
    const w = [4, 4, 3, 3, 3, 2, 2, 2, 1][k];
    m.box(b, b, [f[0] - w / 2, f[1] - w / 2, f[2] - L - 0.5], [w, w, L + 1], 'wrinkle', { sheet: 'skin', opt: { shade: -0.26 + 0.05 * k, share: 2 }, i: -0.05 });
    if (k === FEEL.n - 1) m.flat(b, b + '_tip', [f[0] - 1, f[1] - 1, f[2] - L - 1], [2, 2, 2], 'light', { sheet: 'thread', opt: { paint: 'thread' } });
} }); });

// ── Los brazos, que rodean a los suyos ────────────────────────────────────────
const ARM = k => arm({ name: k > 0 ? 'right_arm' : 'left_arm', at: [k * 31, 21, 18], pivot: [0, 0, 0], len: [37, 36, 13], hint: [k, 0.35, 0] }), right = ARM(1), left = ARM(-1);
const HOLD = { R: [20, 6.4, -43], H: [-6, -62], L: [-23, 6.4, -42], K: [-6, 58] };
for (const [a, hand, dir, k] of [[right, 'R', 'H', 1], [left, 'L', 'K', -1]]) {
    const n = k > 0 ? 'right_' : 'left_';
    s.build(m, { name: a.name, parent: 'body', from: a.at, sign: -1, len: i => a.len[i], rest: a.aim(HOLD[hand], HOLD[dir]), draw: (i, b, f, L) => {
        const put = (name, x, y, z, w, h, d, mat, o) => m.box(b, n + name, [f[0] + x - w / 2, f[1] + y - h / 2, f[2] - z - d], [w, h, d], mat, o), skin = shade => ({ sheet: 'skin', opt: { shade, share: 2 } });
        if (i < 2) {
            const w = i ? 6 : 7, h = w * 0.72, z0 = i ? 3 : 5, l = L + (i ? -4 : 6); // el brazo, de canto, y el pelo que le cae a los dos lados
            m.box(b, `${n}sleeve_${i + 1}`, [f[0] - w / 2, f[1] - w / 2, f[2] + z0 - l], [w, w, l], 'hair', { r: [0, 0, 45], o: f, sheet: 'fur', opt: { shade: -0.12, share: 1, flow: 'z' } });
            for (let j = 0; j < 5; j++) for (const q of [-1, 1]) { const e = rnd(strips += 1), z = f[2] + z0 - 4 - (j + (q > 0 ? 0 : 0.5)) * (l - 8) / 5; strip(b, `${n}shag_${i + 1}_${j + 1}_${q > 0 ? 'a' : 'b'}`, [f[0] - q * 0.4, f[1] + h + 0.9, z], [f[0] + q * (h + 2.2 + e), f[1] - h - 0.6 - 2 * e, z - 2 - 3 * e], [q, 0.7, 0], 9, 'hair', hair(0.02 + 0.12 * (e - 0.5))); }
        }
        if (i === 1) put('wrist', 0, 0, L - 9, 5, 5, 10, 'wrinkle', skin(-0.16));
        if (i === 2) {
            put('hand', 0, 0, -1, 9, 4, 10, 'wrinkle', skin(-0.08));
            for (let j = 0; j < 4; j++) {
                const x = (j - 1.5) * 2.3, q = f[2] - 8.4 + Math.abs(j - 1.4) * 0.6, l = [7, 8, 8, 6][k > 0 ? j : 3 - j], g = `${n}finger_${j + 1}`;
                m.bone(g, b, [f[0] + x, f[1], q]); m.box(g, g, [f[0] + x - 1, f[1] - 1, q - l], [2, 2, l], 'wrinkle', skin(-0.02));
                m.bone(g + '_tip', g, [f[0] + x, f[1], q - l + 0.4]); m.box(g + '_tip', `${n}finger_tip_${j + 1}`, [f[0] + x - 1, f[1] - 1, q - l * 2 + 0.6], [2, 2, l], 'wrinkle', { i: -0.2, ...skin(0.04) });
            }
            m.bone(n + 'thumb', b, [f[0] - k * 4, f[1], f[2] - 2], [0, k * 36, 0]); m.box(n + 'thumb', n + 'thumb', [f[0] - k * 4 - 1, f[1] - 1, f[2] - 10], [2, 2, 8], 'wrinkle', skin(-0.02));
        }
    } });
}
const used = m.pack([/^fur$/, /^skin$/, /^doll$/, /^grass$/, /^void$/, /^thread$/, /^light$/]);
require('./pap_mueve')(m, { right, left, HOLD, FEEL, WAVE, K, reach, TIE, string, HEADS, EYES, DOLLS });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
