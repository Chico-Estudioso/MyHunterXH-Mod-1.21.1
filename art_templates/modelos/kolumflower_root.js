// La raíz de Kolumflower que sale del suelo debajo de ti: la punta de una de sus raíces, que asoma retorciéndose, con la misma corteza, la misma savia encendida y las
// mismas espinas. Un bloque de ancho y dos y medio de alto, a su tamaño de verdad: no se dibuja al doble, y por eso su textura va a la mitad de detalle que la de los demás.
'use strict';
const { Model, round } = require('./taller');
const s = require('./serpiente');
const m = new Model('kolumflower_root', [96, 96]);
m.detail = 1;
m.paint = require('./kolumflower_colores');
m.bone('root', null, [0, 0, 0]);

// ── El tronco: cinco tramos que suben torcidos, cada uno más fino ─
const REST = [[80, 200], [66, 178], [72, 95], [64, 20], [24, 0]], THICK = [8, 7, 6, 5, 3], LEN = [10, 9, 10, 9, 7];
s.build(m, { name: 'stalk', parent: 'root', from: [0, 0, 1], sign: -1, len: i => LEN[i], rest: REST, draw: (i, bone, f, L) => {
    const w = THICK[i], low = i ? 1 : 6; // el primero baja medio bloque más: al salir no se le ve el final
    m.box(bone, bone, [f[0] - w / 2, f[1] - w / 2, f[2] - L], [w, w, L + low], 'bark', { r: [0, 0, 20 * i], o: [f[0], f[1], f[2]], i: -0.05 * (i % 2), sheet: 'stalk', opt: { shade: 0.03 * i - 0.04 } });
    if (i < 4) m.box(bone, `${bone}_sap`, [f[0] - 0.5, f[1] - w / 2 - 0.5, f[2] - L + 1], [1, 1, L - 2], 'light', { r: [0, 12, 20 * i + 45 * (i % 2)], o: [f[0], f[1], f[2] - L / 2], sheet: 'sap', opt: { glow: true, shade: -0.05 } });
    [[1, 0.35, 200], [1, 0.8, 60], [2, 0.5, 310], [2, 0.9, 140], [3, 0.5, 20], [3, 0.85, 230]].filter(t => t[0] === i).forEach(([, k, a], j) => m.box(bone, `${bone}_thorn_${j + 1}`, [f[0] - 0.5, f[1] + w / 2 - 1, f[2] - L * k], [1, 4, 1], 'bone', { r: [-24, 0, a], o: [f[0], f[1], f[2] - L * k], sheet: 'thorn', opt: { shade: 0.06 } }));
    if (i === 4) m.box(bone, 'claw', [f[0] - 0.5, f[1] - 0.5, f[2] - L - 6], [1, 1, 7], 'bone', { r: [-26, 0, 0], o: [f[0], f[1], f[2] - L], sheet: 'thorn', opt: { shade: 0.1 } });
} });
// ── Las raicillas que se agarran al suelo, alrededor ─
[[18, 8, 40], [84, 7, 26], [152, 8, 38], [224, 7, 24], [292, 8, 36]].forEach(([yaw, len, rise], i) => {
    const a = yaw * Math.PI / 180, P = [-Math.sin(a) * 2.5, 1.5, 1 - Math.cos(a) * 2.5];
    m.bone(`hook_${i + 1}`, 'root', P, [0, yaw, 0]);
    m.box(`hook_${i + 1}`, `hook_${i + 1}`, [P[0] - 1.5, P[1] - 1.5, P[2] - 4], [3, 3, 5], 'bark', { r: [rise, 0, 0], o: P, i: -0.1, sheet: 'stalk', opt: { shade: -0.06 } });
    const y = P[1] + Math.sin(rise * Math.PI / 180) * 3.4, z = P[2] - Math.cos(rise * Math.PI / 180) * 3.4;
    m.box(`hook_${i + 1}`, `hook_${i + 1}_tip`, [P[0] - 1, y - 1, z - (len - 3)], [2, 2, len - 2], 'bark', { r: [-46, 0, 0], o: [P[0], y, z], sheet: 'stalk', opt: { shade: 0.02 } });
});

const used = m.pack([/stalk/, /sap/, /thorn/]);
{ // Sale: rompe el suelo en una décima, se pasa y se queda. Al irse, se encoge y el suelo se la traga
    const E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad', names = s.names('stalk', 5), DOWN = -50;
    const CURL = [[86, 200], [86, 178], [86, 95], [84, 20], [78, 0]], WHIP = [[84, 200], [74, 178], [62, 95], [30, 20], [-14, 0]], BACK = [[80, 200], [64, 178], [78, 95], [76, 20], [44, 0]], WILT = [[76, 200], [54, 178], [32, 95], [-6, 20], [-44, 0]];
    const hooks = l => Object.fromEntries([1, 2, 3, 4, 5].map(k => [`hook_${k}`, { rotation: l.map(([t, v, e]) => [t, [v, 0, 0], e]), scale: l.map(([t, , e, n]) => [t, [n, n, n], e]) }]));
    m.animations.rise = { length: 0.3, loop: 'hold', bones: { root: { position: [[0, [0, DOWN, 0]], [0.1, [0, 3, 0], OUT], [0.17, [0, -1, 0], E], [0.24, [0, 0, 0], E]], rotation: [[0, [0, -70, 0]], [0.1, [0, 8, 0], OUT], [0.2, [0, 0, 0], E]] }, ...s.poses(names, -1, REST, [[0, CURL], [0.09, CURL, 'linear'], [0.16, WHIP, OUT], [0.23, BACK, E], [0.3, REST, E]]), ...hooks([[0, 70, null, 0.2], [0.09, 60, 'linear', 0.5], [0.17, -8, OUT, 1.1], [0.27, 0, E, 1]]) } };
    m.animations.sink = { length: 0.5, loop: 'hold', bones: { root: { position: [[0, [0, 0, 0]], [0.12, [0, 1.5, 0], E], [0.5, [0, DOWN, 0], IN]], rotation: [[0, [0, 0, 0]], [0.5, [0, 60, 0], IN]] }, ...s.poses(names, -1, REST, [[0, REST], [0.2, WILT, E], [0.42, CURL, E], [0.5, CURL]]), ...hooks([[0, 0, null, 1], [0.14, -10, E, 1], [0.34, 60, E, 0.4], [0.5, 70, 'linear', 0.2]]) } };
}
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
