// Las Espinas: un tramo de espinazo, con su apófisis hacia atrás; las dos costillas, con el pivote donde se agarran para que se abran; la punta; la púa del abrigo, y una esquirla. Todo crece hacia -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('bone_thorns', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'bone'), B = s => ({ mat: 'beak', shade: s + 0.14 });
m.bone('root', null, [0, 0, 0]);
slab('tramo', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [4, 4, 12], null, { shade: 0.34 }], [[0, 0, 4.2], [6, 6, 3], null, { shade: 0.42 }], [[0, 0, -4.6], [5, 5, 2], [0, 0, 45], { shade: 0.38 }],
    [[0, 4.4, 2.6], [2, 6, 3], [34, 0, 0], { shade: 0.50 }], [[0, 7.2, 5.0], [1, 4, 2], [50, 0, 0], B(0.36)], [[0, -3.6, 3.6], [2, 3, 2], [-30, 0, 0], { shade: 0.28 }]);
// La costilla sale de lado, baja y vuelve hacia delante, cada vez más fina.
const way = (a, b, wide, opt) => { const d = b.map((v, i) => v - a[i]), l = Math.hypot(...d); return [a.map((v, i) => (v + b[i]) / 2), [wide, wide, l + 1], [-Math.asin(d[1] / l) * 180 / Math.PI, Math.atan2(d[0], d[2]) * 180 / Math.PI, 0], opt]; };
[[-1, 1], [1, 2]].forEach(([x, n]) => {
    const P = [[0, 0.4, 0], [5, 2.6, -0.4], [10, 1.6, -3.2], [12.6, -2.6, -7.0], [11.6, -7.6, -11.0], [8.4, -11.0, -14.6]].map(([a, b, c]) => [a * x, b, c]);
    slab('costilla_' + n, [x * 14, 0, 0], [0, 0, 0], ...[3, 3, 2, 2, 1].map((w, k) => way(P[k], P[k + 1], w, k < 2 ? { shade: 0.40 + 0.05 * k } : B(0.16 + 0.07 * k))));
});
slab('punta', [0, 0, -22], [0, 0, 0], [[0, 0, 5.2], [5, 5, 4], null, { shade: 0.38 }], [[0, 0, 1.4], [4, 4, 5], [0, 0, 45], B(0.20)], [[0, 0, -3.4], [3, 3, 6], null, B(0.28)], [[0, 0, -8.4], [2, 2, 6], [0, 0, 45], B(0.34)], [[0, 0, -13.0], [1, 1, 5], null, B(0.44)]);
// La púa: el pivote, en la raíz.
slab('pua', [0, 14, 0], [0, 0, 0], [[0, 0, -0.6], [4, 4, 2], [0, 0, 45], { shade: 0.28 }], [[0, 0, -3.6], [3, 3, 5], null, { shade: 0.40 }], [[0, 0.3, -8.2], [2, 2, 6], [5, 0, 0], B(0.28)], [[0, 1.0, -13.0], [1, 1, 6], [9, 0, 0], B(0.42)]);
slab('esquirla', [0, -12, 0], [0, 0, 0], [[0, 0, 0], [2, 2, 5], [0, 0, 20], { shade: 0.42 }], [[0.3, 0.4, -3], [1, 1, 3], [12, 0, 0], B(0.4)]);
m.pack([/./]);
m.save(process.argv[2]);
