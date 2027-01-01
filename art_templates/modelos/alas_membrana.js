// Ala de membrana: brazo, antebrazo con su espolón y cinco dedos largos con la piel tendida entre uno y otro. Se modela abierta del todo: el brazo
// hacia +x y los dedos hacia +z. Los huesos se llaman como en el ala de plumas (right_quill_1…5 son los dedos), así que se abre con el mismo `fan`.
// tips: cómo se pinta la punta de cada dedo, si lleva su propio color. k: tamaño; bite: lo que se queda corta la piel entre dedo y dedo. La piel se queda más corta que los dedos: ese borde comido es lo que se reconoce en negro.
'use strict';
module.exports = (m, parent, [X, Y, Z], k = 1, { skin = -0.08, bone = -0.2, bite = 3.4, tips } = {}) => {
    const n = 'right_wing', R = v => Math.max(1, Math.round(v * k)), A = R(10), F = R(11), H = R(3), wide = R(4.6);
    const web = (on, name, x, z, w, len, turn, i) => m.plate(on, name, [x, Y - 0.6 + (i % 2) * 0.22, z], [w, 1, len], 'skin', { r: [0, turn, 0], o: [x + w / 2, Y, z], opt: { flow: 'z', shade: skin - (i % 2) * 0.03 } });
    m.bone(n, parent, [X, Y, Z]);
    m.box(n, n + '_arm', [X - 1, Y - 1.5, Z - 1.6], [A, 3, 3], 'scale', { i: 0.2, sheet: 'wing', opt: { shade: -0.12, big: 1.5 } });
    for (let i = 0; i < 3; i++) web(n, `${n}_web_${i + 1}`, X - 0.6 + i * 3.2 * k, Z + 0.6, wide, R(12 - (i === 1 ? 1.5 : 0)), 1 + i * 2, i);

    const M = X + A - 1.2, mid = n + '_mid';
    m.bone(mid, n, [M, Y, Z]);
    m.box(mid, n + '_forearm', [M - 0.8, Y - 1, Z - 1.2], [F, 2, 2], 'scale', { i: 0.35, sheet: 'wing', opt: { shade: -0.12, big: 1.5 } });
    for (let i = 0; i < 3; i++) web(mid, `${n}_web_${i + 4}`, M - 0.4 + i * 3.4 * k, Z + 0.4, wide, R(13 + (i === 1 ? 0 : 1.5)), 4 + i * 2, i + 1);

    const T = M + F - 1, tip = n + '_tip';
    m.bone(tip, mid, [T, Y, Z]);
    m.box(tip, n + '_hand', [T - 0.8, Y - 1, Z - 1], [H, 2, 2], 'scale', { i: 0.3, sheet: 'wing', opt: { shade: -0.12, big: 1.5 } });
    m.box(tip, n + '_thumb', [T - 0.4, Y - 0.2, Z - 4.4], [1, 1, 4], 'beak', { r: [34, -14, 0], o: [T, Y, Z - 0.6], i: 0.25, sheet: 'wing', opt: { shade: -0.14, tip: 1 } });
    [[0, 17, 9], [0.7, 20, 23], [1.4, 21, 38], [1.9, 19, 54], [2.2, 16, 71]].forEach(([dx, len, turn], i) => {
        const b = `right_quill_${i + 1}`, x = T + dx * k;
        m.bone(b, tip, [x, Y, Z], [0, turn, 0]);
        m.plate(b, b, [x - 0.5, Y - 0.6, Z], [1, 1, R(len)], 'beak', { i: 0.14, sheet: 'wing', opt: { shade: bone, tip: 1 } });
        if (tips) m.flat(b, b + '_tip', [x - 0.5, Y - 0.6, Z + R(len) - 1], [1, 1, 1], 'light', { i: 0.2, sheet: 'wing', opt: tips });
        m.plate(b, b + '_web', [x - wide - 0.6, Y - 0.6 + (i % 2) * 0.2, Z + 1], [wide + 1, 1, R(len) - R(bite)], 'skin', { opt: { flow: 'z', shade: skin - (i % 2) * 0.03 } });
    });
};
