// Brazos con codo. En vez de girar el hombro y el codo a ojo, se dice dónde tiene que estar la mano y hacia dónde apunta lo que lleva, contado desde el
// suelo y no desde el cuerpo: el cuerpo se puede doblar todo lo que quiera, que la mano sigue en su sitio.
//
//     const arms = require('./brazos');
//     const right = arms.arm({ name: 'right_arm', at: [19, 75, 0], pivot: [0, 46, 2], len: [16, 18, 32], hint: [1, -0.6, 0.5] })
//     right.aim(mano, [subida, lado, ladeo], cuerpo)     → los tres rumbos de serpiente.js: brazo, antebrazo y lo que lleva en la mano
//     right.poses(descanso, [[t, mano, rumbo, curva, cuerpo], …])   → las pistas de los tres huesos
//
// hint: hacia dónde sale el codo. cuerpo: { r: giro, p: lo que se ha movido } del hueso del que cuelga el hombro. Si la mano no llega, se estira hacia ella.
'use strict';
const s = require('./serpiente');
const RAD = Math.PI / 180, STILL = { r: [0, 0, 0], p: [0, 0, 0] };
const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], size = v => Math.hypot(...v), sub = (a, b) => a.map((v, i) => v - b[i]), plus = (a, b, k = 1) => a.map((v, i) => v + b[i] * k);
const heading = v => [Math.asin(Math.max(-1, Math.min(1, v[1] / size(v)))) / RAD, Math.atan2(v[0], -v[2]) / RAD];
const way = ([rise, side]) => [Math.cos(rise * RAD) * Math.sin(side * RAD), Math.sin(rise * RAD), -Math.cos(rise * RAD) * Math.cos(side * RAD)];

// Un mismo giro se puede escribir de dos maneras, y dando vueltas enteras de más. De un momento al siguiente se coge siempre la más cercana: si no, la muñeca
// da una vuelta que nadie ha pedido.
const smooth = (tracks, still) => {
    Object.values(tracks).forEach(({ rotation }, i) => {
        let was = null;
        for (const k of rotation) {
            const raw = k[1].map((v, j) => v + still[i][j]), near = v => v.map((x, j) => was ? x - 360 * Math.round((x - was[j]) / 360) : x);
            const a = near(raw), b = near([raw[0] + 180, 180 - raw[1], raw[2] + 180]), far = v => v.reduce((n, x, j) => n + Math.abs(x - was[j]), 0);
            was = was && far(b) < far(a) - 1e-6 ? b : a;
            k[1] = was.map((v, j) => Math.round((v - still[i][j]) * 100) / 100);
        }
    });
    return tracks;
};

const arm = ({ name, at, pivot, len, hint }) => {
    const [a, b] = len, names = s.names(name, 3);
    const shoulder = body => { const B = s.matrix(body.r), v = sub(at, pivot); return plus(plus(B.map(r => dot(r, v)), pivot), body.p); };
    const aim = (hand, end, body = STILL) => {
        const from = shoulder(body), d = sub(hand, from), far = Math.min(size(d), (a + b) * 0.995), u = d.map(v => v / size(d));
        const out = plus(hint, u, -dot(hint, u)), k = Math.max(-1, Math.min(1, (a * a + far * far - b * b) / (2 * a * far))), elbow = plus(u.map(v => v * a * k), out.map(v => v / size(out)), a * Math.sqrt(1 - k * k));
        return [heading(elbow), heading(sub(u.map(v => v * far), elbow)), end];
    };
    const poses = (rest, list) => {
        const bodies = new Map(list.map(([t, , , , body]) => [t, body || STILL]));
        return smooth(s.poses(names, -1, rest, list.map(([t, hand, end, e, body]) => [t, aim(hand, end, body), e]), t => bodies.get(t).r), s.angles(-1, rest));
    };
    return { name, names, len, at, aim, poses, shoulder };
};
module.exports = { arm, way, heading, smooth };
