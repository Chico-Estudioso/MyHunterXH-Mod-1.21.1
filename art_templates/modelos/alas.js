// Ala de plumas: brazo, antebrazo, mano y cinco plumas largas que se abren en abanico. Se modela abierta del todo: el brazo va
// hacia +x y las plumas hacia +z. Huesos: <n>, <n>_mid, <n>_tip y right_quill_1…5, con n = right_wing. k: tamaño (1, la del Pegaso).
// tone: cuánto más oscuras (en negativo) son las de volar: long, las del brazo; quill, las de la punta.
'use strict';
module.exports = (m, parent, [X, Y, Z], k = 1, tone = {}) => {
    const n = 'right_wing', R = v => Math.max(1, Math.round(v * k)), A = R(10), F = R(10), H = R(5), thick = k < 0.9 ? 2 : 3;
    const feather = (bone, name, x, y, z, w, len, r, o, opt) => m.plate(bone, name, [x, y, z], [w, 1, len], 'feather', { r, o, opt: { flow: 'z', ...opt } });
    const dark = k => tone[k] ? { shade: tone[k] } : undefined;
    m.bone(n, parent, [X, Y, Z]);
    m.box(n, n + '_arm', [X - 1, Y - thick / 2, Z - 1.6], [A, thick, 3], 'fur', { i: 0.1, sheet: 'wing' });
    for (let i = 0; i < 3; i++) feather(n, `${n}_long_${i + 1}`, X - 0.2 + i * 3.1 * k, Y - 0.9 + (i % 2) * 0.25, Z + 0.6, 4, R(11 + i), [0, 2 + i * 2, 0], [X + 1.4 + i * 3.1 * k, Y, Z + 0.6], dark('long'));
    for (let i = 0; i < 2; i++) feather(n, `${n}_cover_${i + 1}`, X - 0.2 + i * 4.6 * k, Y + 0.3 + i * 0.2, Z + 0.4, 5, R(6), [-3, 3 + i * 2, 0], [X + 2.4 + i * 4.6 * k, Y, Z + 0.4], { shade: 0.06 });

    const M = X + A - 1.2, mid = n + '_mid';
    m.bone(mid, n, [M, Y, Z]);
    m.box(mid, n + '_forearm', [M - 0.8, Y - 1, Z - 1.2], [F, 2, 2], 'fur', { i: 0.25, sheet: 'wing' });
    for (let i = 0; i < 3; i++) feather(mid, `${n}_long_${i + 4}`, M + i * 3 * k, Y - 0.85 + ((i + 1) % 2) * 0.25, Z + 0.4, 4, R(14 + (i > 0 ? 1 : 0)), [0, 6 + i * 3, 0], [M + 1.6 + i * 3 * k, Y, Z + 0.4], dark('long'));
    for (let i = 0; i < 2; i++) feather(mid, `${n}_cover_${i + 3}`, M + i * 4.4 * k, Y + 0.25 + i * 0.2, Z + 0.2, 5, R(7), [-3, 7 + i * 3, 0], [M + 2.6 + i * 4.4 * k, Y, Z + 0.2], { shade: 0.06 });

    const T = M + F - 1, tip = n + '_tip';
    m.bone(tip, mid, [T, Y, Z]);
    m.box(tip, n + '_hand', [T - 0.6, Y - 1, Z - 1], [H, 2, 2], 'fur', { i: 0.05, sheet: 'wing' });
    feather(tip, `${n}_cover_5`, T - 0.6, Y + 0.3, Z + 0.2, H, R(7), [-3, 24, 0], [T + 0.6, Y, Z + 0.2], { shade: 0.06 });
    [[0, 16, 14], [1.2, 17, 27], [2.4, 16, 41], [3.4, 14, 56], [4, 11, 71]].forEach(([dx, len, turn], i) => {
        const bone = `right_quill_${i + 1}`, x = T + dx * k;
        m.bone(bone, tip, [x, Y, Z], [0, turn, 0]);
        feather(bone, bone, x - 1.5, Y - 0.8 + (i % 2) * 0.22, Z, 3, R(len), undefined, null, { tip: 1, ...dark('quill') });
    });
};
