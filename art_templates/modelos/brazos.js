// Brazos con codo. En vez de girar el hombro y el codo a ojo, se dice dónde tiene que estar la mano y hacia dónde apunta lo que lleva, contado desde el
// suelo y no desde el cuerpo: el cuerpo se puede doblar todo lo que quiera, que la mano sigue en su sitio.
//
//     const arms = require('./brazos');
//     const right = arms.arm({ name: 'right_arm', at: [19, 75, 0], pivot: [0, 46, 2], len: [16, 18, 32], hint: [1, -0.6, 0.5] })
//     right.aim(mano, [subida, lado, ladeo], cuerpo)     → los tres rumbos de serpiente.js: brazo, antebrazo y lo que lleva en la mano
//     right.poses(descanso, [[t, mano, rumbo, curva, cuerpo], …])   → las pistas de los tres huesos
//
// hint: hacia dónde sale el codo (en un momento suelto se puede cambiar con cuerpo.hint). cuerpo: { r: giro, p: lo que se ha movido } del hueso del que cuelga el hombro. Si la mano no llega, se estira hacia ella.
'use strict';
const s = require('./serpiente');
const RAD = Math.PI / 180, STILL = { r: [0, 0, 0], p: [0, 0, 0] };
const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], size = v => Math.hypot(...v), sub = (a, b) => a.map((v, i) => v - b[i]), plus = (a, b, k = 1) => a.map((v, i) => v + b[i] * k);
const heading = v => [Math.asin(Math.max(-1, Math.min(1, v[1] / size(v)))) / RAD, Math.atan2(v[0], -v[2]) / RAD];
const way = ([rise, side]) => [Math.cos(rise * RAD) * Math.sin(side * RAD), Math.sin(rise * RAD), -Math.cos(rise * RAD) * Math.cos(side * RAD)];

const arm = ({ name, at, pivot, len, hint }) => {
    const [a, b] = len, names = s.names(name, 3);
    const shoulder = body => { const B = s.matrix(body.r), v = sub(at, pivot); return plus(plus(B.map(r => dot(r, v)), pivot), body.p); };
    const aim = (hand, end, body = STILL) => {
        const from = shoulder(body), d = sub(hand, from), far = Math.min(size(d), (a + b) * 0.995), u = d.map(v => v / size(d));
        const bend = body.hint || hint, out = plus(bend, u, -dot(bend, u)), k = Math.max(-1, Math.min(1, (a * a + far * far - b * b) / (2 * a * far))), elbow = plus(u.map(v => v * a * k), out.map(v => v / size(out)), a * Math.sqrt(1 - k * k));
        return [heading(elbow), heading(sub(u.map(v => v * far), elbow)), end];
    };
    const poses = (rest, list) => {
        const bodies = new Map(list.map(([t, , , , body]) => [t, body || STILL]));
        return s.poses(names, -1, rest, list.map(([t, hand, end, e, body]) => [t, aim(hand, end, body), e]), t => bodies.get(t).r);
    };
    return { name, names, len, at, aim, poses, shoulder };
};
module.exports = { arm, way, heading };
