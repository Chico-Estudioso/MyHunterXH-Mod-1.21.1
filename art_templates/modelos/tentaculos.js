// Brazos en corro que pisan de verdad: se dice dónde apoya cada uno y aquí salen los rumbos de sus tramos, vaya como vaya el cuerpo. Cada brazo cuelga de
// una raíz ya girada hacia su lado, así que todos comparten las mismas posturas: [subida, lado], contado desde el suelo y desde hacia donde mira esa raíz.
//
//     const ring = require('./tentaculos');
//     const arm = ring.arm({ name: 'right_arm_a', yaw: 52, at: [3, 11.5, -2.4], len: [6, 6, 5, 5, 4, 4], shape, curl, foot: [14, 1.6, -10] })
//     arm.planted(foot, body, tip)   → los rumbos con el tramo `hold` apoyado en ese punto
//     arm.poses([[t, rumbos, curva]…], body)   → las pistas; body(t) = { r: giro del cuerpo, p: lo que se ha movido }
//     arm.fixed([[t, rumbos, curva]…])         → lo mismo, pero con los rumbos contados desde el cuerpo: cuando va de pie, enseñando el pico
//
// Los del lado izquierdo se escriben igual que los del derecho: el lado se cambia aquí.
'use strict';
const s = require('./serpiente');
const RAD = Math.PI / 180;
const go = (A, v) => A.map(r => r[0] * v[0] + r[1] * v[1] + r[2] * v[2]), back = (A, v) => [0, 1, 2].map(i => A[0][i] * v[0] + A[1][i] * v[1] + A[2][i] * v[2]);
const mul = (A, B) => A.map(r => [0, 1, 2].map(k => r[0] * B[0][k] + r[1] * B[1][k] + r[2] * B[2][k]));

const arm = ({ name, yaw, at, len, shape, curl, foot, pivot, hold = 4 }) => {
    const left = name.includes('left'), k = left ? -1 : 1, S = s.matrix([0, -yaw * k, 0]), names = s.names(name, len.length), reach = len.slice(0, hold).reduce((a, b) => a + b, 0);
    const side = list => list.map(([r, a, ...o]) => [r, a * k, ...o]);
    const arch = Array.from({ length: hold }, (_, i) => 1 - 2 * i / (hold - 1)); // el primero sube y el último baja
    const end = (p, q, r) => shape.slice(0, hold).reduce((v, [rise, a], i) => {
        const h = (rise + p + q * arch[i]) * RAD, w = (a + r) * RAD;
        return [v[0] + len[i] * Math.cos(h) * Math.sin(w), v[1] + len[i] * Math.sin(h), v[2] + len[i] * Math.cos(h) * Math.cos(w)];
    }, [0, 0, 0]);
    // Los tres números —subir todo, arquear más y torcer— que dejan la punta donde se pide.
    const solve = want => {
        const far = Math.hypot(...want), w = far > reach * 0.985 ? want.map(v => v * reach * 0.985 / far) : want;
        let u = [0, 0, 0];
        for (let n = 0; n < 40; n++) {
            const e = end(...u), miss = w.map((v, i) => v - e[i]);
            if (Math.hypot(...miss) < 0.005) break;
            const J = [0, 1, 2].map(j => { const v = u.slice(); v[j] += 0.05; return end(...v).map((x, i) => (x - e[i]) / 0.05); }); // por columnas
            const det = (a, b, c) => a[0] * (b[1] * c[2] - b[2] * c[1]) - a[1] * (b[0] * c[2] - b[2] * c[0]) + a[2] * (b[0] * c[1] - b[1] * c[0]), D = det(...J);
            if (Math.abs(D) < 1e-7) { u = u.map((v, j) => v + (j === 1 ? 4 : 0)); continue; }
            const step = [det(miss, J[1], J[2]) / D, det(J[0], miss, J[2]) / D, det(J[0], J[1], miss) / D], big = Math.max(...step.map(Math.abs)), f = big > 12 ? 12 / big : 1;
            u = u.map((v, j) => v + step[j] * f);
        }
        return u;
    };
    const planted = (spot, body = { r: [0, 0, 0], p: [0, 0, 0] }, tip = curl) => {
        const B = s.matrix(body.r), root = go(B, at.map((v, i) => v - pivot[i])).map((v, i) => v + pivot[i] + body.p[i]), d = back(S, spot.map((v, i) => v - root[i]));
        const [p, q, r] = solve([d[0] * k, d[1], -d[2]]); // hacia fuera es -z
        return [...shape.slice(0, hold).map(([rise, a], i) => [rise + p + q * arch[i], a + r]), ...tip.map(([rise, a]) => [rise, a + r])];
    };
    const rest = planted ? (foot ? planted(foot) : shape) : shape;
    const frame = body => s.euler(mul(s.under(S, s.matrix(body.r)), S)); // el giro del cuerpo, visto desde esta raíz
    return {
        name, names, yaw, left, foot, rest, planted, S, side,
        poses: (list, body = () => ({ r: [0, 0, 0] })) => s.poses(names, -1, side(rest), list.map(([t, h, e]) => [t, side(h), e]), t => frame(body(t))),
        fixed: list => s.poses(names, -1, side(rest), list.map(([t, h, e]) => [t, side(h), e])),
    };
};
module.exports = { arm };
