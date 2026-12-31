// Cómo se mueve Ai: son ocho y cada uno va a lo suyo, hasta que toca conceder; entonces respiran todos a la vez. Nada les pesa: se aplastan, se estiran y se hunden en el
// suelo como quien se mete en el agua. Al soltarse se quedan en nada y lo único que aguanta un momento son los ojos.
// Los tiempos son de BreathEncounter: 1,3 s lo que cae bajo tus pies (26 tics) y 3,7 s el gas (74), que es cuando tienes que estar en un hueco.
'use strict';
const { slim } = require('./curvas');
module.exports = (m, { BLOBS, TOP, IN }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', G = 'easeInQuad', O = 'easeOutQuad', TAU = Math.PI * 2, NONE = 0.001;
    const ease = { [E]: u => (1 - Math.cos(Math.PI * u)) / 2, [G]: u => u * u, [O]: u => u * (2 - u) };
    // Un momento: { t, e, x y z (dónde: −z, hacia el centro del corro), rx ry rz (hacia dónde), sx sy (ancho y alto), eye, glint (la luz del ojo), mouth, arm (+ sube los brazos), lick (lo que suben las
    // puntas), gone (1: se ha hecho gas), face (0: tampoco quedan los ojos), mist }. Lo que no se diga sigue como estaba.
    const REST = { x: 0, y: 0, z: 0, rx: 0, ry: 0, rz: 0, sx: 1, sy: 1, eye: 1, glint: 0, mouth: 0, arm: 0, lick: 1, gone: 0, face: 1, mist: 1 };
    const at = (l, t) => { let i = l.findIndex(k => k.t >= t - 1e-6); if (i < 0) return l[l.length - 1]; if (!i || Math.abs(l[i].t - t) < 1e-6) return l[i]; const a = l[i - 1], b = l[i], u = (ease[b.e] || (v => v))((t - a.t) / (b.t - a.t)); return Object.fromEntries(Object.keys(REST).map(k => [k, a[k] + (b[k] - a[k]) * u])); };
    const act = (name, L, loop, f, { step = 0.12, turns = 1, stir = 1 } = {}) => {
        const lists = BLOBS.map((b, i) => { let was = REST; return f(i, b[2]).map(k => (was = { ...(k.rest ? REST : was), e: undefined, ...k, t: R3(Math.min(L, k.t)) })); }), bones = {}, big = t => at(lists[0], t);
        BLOBS.forEach((B, i) => {
            const n = `ai_${i + 1}`, R = B[2], l = lists[i], own = [...new Set([0, L, ...l.map(k => k.t)])].sort((a, b) => a - b), times = [];
            own.forEach((t, j) => { if (j) { const a = own[j - 1], q = Math.max(1, Math.round((t - a) / step)); for (let k = 1; k < q; k++) times.push(R3(a + (t - a) * k / q)); } times.push(t); });
            const RY = B[4] * Math.PI / 180, turned = k => [R3(k.x * Math.cos(RY) + k.z * Math.sin(RY)), R3(k.z * Math.cos(RY) - k.x * Math.sin(RY))]; // adelante y a los lados, según hacia dónde mire cada uno
            const track = g => times.map(t => [t, g(at(l, t), t)]), sway = (t, p) => stir * (Math.sin(TAU * (turns * t / L + i * 0.29 + p)) - Math.sin(TAU * (i * 0.29 + p)));
            const up = t => i === 7 ? big(t).y + (big(t).sy * (1 - big(t).gone) - 1) * TOP * 0.98 : 0; // el de arriba va donde vaya la coronilla del grande
            const body = k => [Math.max(NONE, k.sx * (1 - k.gone)), Math.max(NONE, k.sy * (1 - k.gone))].map(R3);
            Object.assign(bones, {
                [n]: { position: track((k, t) => { const [x, z] = turned(k); return [x, R3(k.y + (i === 7 ? up(t) : 0)), z]; }) },
                [n + '_lean']: { rotation: track(k => [R3(k.rx), R3(k.ry), R3(k.rz)]) },
                [n + '_body']: { scale: track(k => { const [w, h] = body(k); return [w, h, w]; }) },
                [n + '_face']: { scale: track(k => [Math.max(NONE, k.sx * k.face), Math.max(NONE, k.sy * k.face), Math.max(NONE, k.sx * k.face)].map(R3)) },
                [n + '_top']: { scale: track((k, t) => [1, R3(k.lick * (1 + 0.05 * sway(t, 0))), 1]), rotation: track((k, t) => [R3(2.4 * sway(t, 0.2)), R3(5 * sway(t, 0.55)), R3(2.4 * sway(t, 0.45))]) },
                [n + '_mouth']: { position: track(() => [0, 0, R3(-R * 0.5 - 1.2)]), scale: track(k => [R3(Math.max(NONE, Math.min(1.25, k.mouth * 1.6))), R3(Math.max(NONE, k.mouth)), k.mouth > 0.01 ? 1 : NONE]) },
                [n + '_mist']: { position: track(k => { const [x, z] = turned(k); return [x, 0, z]; }), scale: track(k => [R3(Math.max(NONE, 0.4 + 0.6 * k.mist) * (k.mist > 0.01 ? 1 : NONE)), R3(Math.max(NONE, k.mist)), R3(Math.max(NONE, 0.4 + 0.6 * k.mist) * (k.mist > 0.01 ? 1 : NONE))]) },
            });
            if (i === 7) delete bones[n + '_mist'];
            for (const [s, d] of [['right', 1], ['left', -1]]) {
                bones[`${n}_${s}_eye`] = { scale: track(k => [R3(k.eye > 1 ? 1 + (k.eye - 1) * 0.6 : 1), R3(Math.max(NONE, k.eye)), 1]) };
                bones[`${n}_${s}_eye_glint`] = { position: track(() => [0, 0, -IN - 0.9]), scale: track(k => Array(3).fill(R3(Math.max(NONE, k.glint)))) };
                bones[`${n}_${s}_arm`] = { rotation: track((k, t) => [0, 0, R3(d * (k.arm + 4 * sway(t, d * 0.1)))]) };
                if (B[3] < 0.3) bones[`${n}_${s}_leg`] = { scale: track(k => { const v = R3(Math.max(NONE, 1 - k.gone)); return [v, v, v]; }), rotation: track(k => [R3(Math.max(0, Math.min(38, k.y * 2.4))), 0, 0]) };
            }
        });
        m.animations[name] = { length: L, loop, bones: slim(bones) };
    };
    const blink = (t, more = {}) => [{ t, eye: 1, ...more }, { t: t + 0.09, eye: NONE }, { t: t + 0.22, eye: 1 }];
    const hop = (t, h, more = {}) => [{ t, e: E }, { t: t + 0.18, e: E, sy: 0.84, sx: 1.08 }, { t: t + 0.42, e: O, y: h, sy: 1.08, sx: 0.95, arm: 34, ...more }, { t: t + 0.66, e: G, y: 0, sy: 0.86, sx: 1.08, arm: 0, mist: 1.25 }, { t: t + 0.9, e: E, sy: 1, sx: 1, mist: 1 }];

    // En reposo: el grande respira y no te quita ojo; de los otros, uno salta, otro mira al grande, otro se hunde y sale por otro lado, y al de arriba casi se le va el sitio
    act('idle', 7, true, (i, R) => [
        [{ t: 0 }, { t: 1.75, e: E, sy: 1.025, sx: 0.99, rz: 1 }, ...blink(2.4), { t: 3.5, e: E, sy: 0.985, sx: 1.015, rz: 0 }, { t: 5.25, e: E, sy: 1.025, sx: 0.99, rz: -1 }, ...blink(5.6), { t: 7, e: E, rest: true }],
        [{ t: 0 }, ...hop(0.9, 7, { ry: -14 }), ...blink(2.2), ...hop(3.4, 5, { ry: 0 }), { t: 7, e: E, rest: true }],
        [{ t: 0 }, { t: 1.4, e: E, ry: 26, rx: 7, sy: 1.04 }, ...blink(1.8), { t: 2.9, e: E, ry: 26, rx: 7 }, { t: 3.7, e: E, ry: 0, rx: 0, sy: 1 }, ...hop(4.6, 5), { t: 7, e: E, rest: true }],
        [{ t: 0 }, { t: 0.8, e: E, ry: -34 }, ...blink(1.1), { t: 2.1, e: E, ry: -34, rz: 6 }, { t: 2.8, e: E, ry: 12, rz: 0 }, ...hop(3.6, 6), { t: 5.6, e: E, ry: 12 }, { t: 7, e: E, rest: true }],
        [{ t: 0 }, { t: 0.7, e: E, sy: 1.1, sx: 0.94 }, { t: 1.5, e: G, y: -2.6 * R, sy: 0.9, sx: 1.05, mist: 1.3 }, { t: 1.9, e: E, mist: NONE }, { t: 2.1, x: -9, z: 6 }, { t: 2.4, e: E, mist: 1.3 }, { t: 3.1, e: O, y: 2, sy: 1.1, sx: 0.95 }, { t: 3.4, e: E, y: 0, sy: 1, sx: 1, mist: 1 }, ...blink(3.9),
            { t: 4.8, e: E, sy: 1.1, sx: 0.94 }, { t: 5.4, e: G, y: -2.6 * R, sy: 0.9, sx: 1.05, mist: 1.3 }, { t: 5.7, e: E, mist: NONE }, { t: 5.85, x: 0, z: 0 }, { t: 6.1, e: E, mist: 1.3 }, { t: 6.6, e: O, y: 2, sy: 1.08, sx: 0.96 }, { t: 7, e: E, rest: true }],
        [{ t: 0 }, { t: 1.2, e: E, y: 4, ry: -20 }, ...blink(1.7), { t: 2.6, e: E, y: 4, ry: 16 }, { t: 3.6, e: E, y: -5, ry: 0 }, { t: 5, e: E, y: -5 }, { t: 6, e: E, y: 2 }, { t: 7, e: E, rest: true }],
        [{ t: 0 }, { t: 1, e: E, y: -5 }, { t: 2.8, e: E, y: -5 }, { t: 3.6, e: E, y: 4, ry: 18 }, ...blink(4.3), { t: 5.2, e: E, y: 4, ry: -14 }, { t: 7, e: E, rest: true }],
        [{ t: 0 }, { t: 1.4, e: E, rz: 7, x: -1.5 }, ...blink(1.9), { t: 2.6, e: E, rz: -9, x: 2 }, { t: 2.9, e: O, rz: -20, x: 5, arm: 60, eye: 1.3 }, { t: 3.1, e: E, rz: -15, arm: 10 }, { t: 3.3, e: E, rz: -21, arm: 60 }, { t: 3.8, e: E, rz: 6, x: -1, arm: 0, eye: 1 }, { t: 4.6, e: E, rz: 0, x: 0 }, ...hop(5.2, 4), { t: 7, e: E, rest: true }],
    ][i], { step: 0.25, turns: 3 });

    // Lo que cae bajo tus pies (26 tics): los pequeños saltan y se zambullen, y el grande baja los brazos. Salen un poco después, tan contentos
    act('attack', 2.2, false, (i, R) => i === 0 ? [{ t: 0 }, { t: 0.5, e: E, sy: 0.93, sx: 1.04, arm: -14 }, { t: 0.95, e: E, sy: 1.1, sx: 0.95, arm: 74, eye: 1.2, lick: 1.2 }, { t: 1.08, e: E, sy: 1.11, arm: 78 }, { t: 1.3, e: G, sy: 0.82, sx: 1.12, arm: -24, eye: 0.7, lick: 0.8, mist: 1.7 }, { t: 1.55, e: O, sy: 0.88, sx: 1.08 }, { t: 1.85, e: E, sy: 1.03, sx: 0.99, arm: 4, eye: 1, lick: 1, mist: 1 }, { t: 2.2, e: E, rest: true }]
        : i === 7 ? [{ t: 0 }, { t: 1, e: E, sy: 0.9, sx: 1.05, arm: 20 }, { t: 1.3 }, { t: 1.42, e: O, y: 13, sy: 1.12, sx: 0.94, arm: 80, eye: 1.4 }, { t: 1.8, e: G, y: 0, sy: 0.84, sx: 1.1, arm: 10, eye: 1 }, { t: 2.2, e: E, rest: true }]
            : i > 4 ? [{ t: 0 }, { t: 0.5, e: E, y: 5, eye: 1.2 }, { t: 0.9, e: G, y: -1.6 * R, mist: 1.4 }, { t: 1.3, e: E, y: -1.6 * R, mist: 1 }, { t: 1.7, e: E }, { t: 2, e: O, y: 4 }, { t: 2.2, e: E, rest: true }]
                : [{ t: 0 }, { t: 0.3 + i * 0.03, e: E, sy: 0.78, sx: 1.12, arm: -10 }, { t: 0.72 + i * 0.03, e: O, y: R * 1.7, sy: 1.16, sx: 0.9, arm: 70, rx: 6 }, { t: 0.94 + i * 0.02, e: E, y: R * 1.85, sy: 1.02, sx: 0.98, rx: -14 }, { t: 1.3, e: G, y: -2.3 * R, sy: 1.2, sx: 0.86, rx: -8, arm: 80, mist: 1.8 }, { t: 1.62, e: E, y: -2.3 * R, rx: 0, arm: 0, mist: 1.1 }, { t: 1.95, e: O, y: 3, sy: 1.12, sx: 0.94 }, { t: 2.2, e: E, rest: true }], { step: 0.07 });

    // El gas (74 tics): cogen aire todos a la vez, se hinchan hasta que no pueden más y se sueltan. Lo que queda son los ojos, que te miran, parpadean y vuelven a tener cuerpo
    act('cast', 4.7, false, (i, R) => {
        const d = i * 0.03, w = i === 0 ? 1.14 : 1.3, h = i === 0 ? 1.13 : 1.26, shake = [2.4, 2.6, 2.8, 3, 3.15, 3.3, 3.42].map((t, q) => ({ t, e: E, rz: (q % 2 ? 1 : -1) * (0.6 + q * 0.45) * (i ? 1.6 : 0.7), sx: 1 + (w - 1) * (0.55 + q * 0.07), sy: 1 + (h - 1) * (0.55 + q * 0.07) }));
        return [{ t: 0 }, { t: 0.45 + d, e: E, sy: 1.06, sx: 1.03, arm: 24, lick: 1.15 }, { t: 1.1 + d, e: E, sy: 0.8, sx: 0.92, arm: -16, lick: 0.55, eye: 0.3, mist: 0.6 }, { t: 1.4, e: E, eye: 0.3 }, { t: 2.1, e: E, sx: 1 + (w - 1) * 0.5, sy: 1 + (h - 1) * 0.5, eye: 1.1, arm: 30, lick: 1.1, mouth: 0.4, mist: 1.2 }, ...shake, { t: 3.56, e: E, sx: w, sy: h, rz: 0, eye: 1.3, glint: 1, mouth: 1.2, arm: 66, lick: 1.3, mist: 1.5 },
            { t: 3.7, e: G, sx: w * 1.12, sy: h * 1.1, lick: 1.9, mouth: 1.6, mist: 2.2 }, { t: 3.75, gone: 1, sx: 1, sy: 1 }, { t: 3.98, e: E, y: 1, mist: 1.4, mouth: 0.6 }, { t: 4.06, eye: NONE, glint: NONE, mouth: 0 }, { t: 4.16, eye: 1, lick: 1.6, arm: 0, y: 0 }, { t: 4.2 + d * 0.5, gone: 0.85 }, { t: 4.5, e: O, gone: 0, sx: 1.06, sy: 1.08, lick: 1.2, mist: 1 }, { t: 4.7, e: E, rest: true }];
    }, { step: 0.09, turns: 3 });

    // Segunda fase (30 tics): se zambullen, cruzan por debajo de tus pies hasta el grande, que va creciendo con cada uno hasta no caber, y vuelven a salir, cada uno en su sitio
    act('phase2', 2.6, false, (i, R) => {
        if (i === 0) return [{ t: 0 }, { t: 0.5, e: E, sy: 0.95, sx: 1.03, mouth: 0.8, eye: 1.1 }, ...[0.62, 0.76, 0.9, 1.04].flatMap((t, q) => [{ t, e: E, sx: 1.03 + q * 0.03, sy: 0.97 + q * 0.03 }, { t: t + 0.07, e: O, sx: 1.09 + q * 0.03, sy: 0.93 + q * 0.03 }]), { t: 1.24, e: E, sx: 1.02, sy: 0.9, mouth: 0, eye: 0.2, arm: -18, lick: 0.6 }, { t: 1.5, e: G, sx: 1.24, sy: 1.34, eye: 1.4, glint: 1.2, mouth: 1.7, arm: 86, lick: 1.6, mist: 2.2 }, { t: 1.75, e: E, sx: 1.18, sy: 1.27, rz: 2 }, { t: 1.95, e: E, sx: 1.2, sy: 1.3, rz: -2 }, { t: 2.2, e: E, sx: 1.05, sy: 1.02, rz: 0, glint: 0.4, mouth: 0.5, arm: 20, lick: 1, mist: 1.2 }, { t: 2.6, e: E, rest: true }];
        if (i === 7) return [{ t: 0 }, { t: 1.24, e: E, sy: 0.86, sx: 1.06 }, { t: 1.5, e: O, y: 5, arm: 80, eye: 1.4, glint: 1 }, { t: 1.95, e: E, y: 0, arm: 70 }, { t: 2.6, e: E, rest: true }];
        const [X, Z, , , yaw] = BLOBS[i], a = yaw * Math.PI / 180, gx = -X * 0.8, gz = (BLOBS[0][1] - Z) * 0.8, x = gx * Math.cos(a) - gz * Math.sin(a), z = gx * Math.sin(a) + gz * Math.cos(a), t0 = 0.05 + i * 0.05, deep = -2.4 * R;
        return [{ t: 0 }, { t: t0 + 0.12, e: E, sy: 0.82, sx: 1.1 }, { t: t0 + 0.3, e: O, y: R * 0.8, sy: 1.12, sx: 0.92, arm: 60 }, { t: t0 + 0.46, e: G, y: deep, mist: 1.8 }, { t: t0 + 0.5, gone: 1, face: 0 }, { t: t0 + 0.92, e: E, x, z, mist: 1.4 }, { t: t0 + 1.02, mist: NONE },
            { t: 1.9, x: 0, z: 0, sx: 1, sy: 1, arm: 0 }, { t: 1.95 + i * 0.015, gone: 0, face: 1 }, { t: 2.05 + i * 0.015, mist: 1.4 }, { t: 2.3 + i * 0.015, e: O, y: R * 0.3, sy: 1.14, sx: 0.93, arm: 30 }, { t: 2.6, e: E, rest: true }];
    }, { step: 0.07, turns: 2 });

    // Se van: se deshacen uno a uno, los de fuera primero. Al de arriba se le acaba el sitio, baja de un salto, mira a los lados, dice adiós y se va también
    act('death', 3.8, 'hold', (i, R) => {
        if (i === 7) return [{ t: 0 }, { t: 0.8, e: E, ry: 20 }, { t: 1.4, e: E, ry: -20 }, { t: 1.9, e: E, ry: 0, eye: 1.2 }, { t: 2.35, y: 0 }, { t: 2.5, e: O, y: 0, z: -8, arm: 70, sy: 1.1, sx: 0.94 }, { t: 2.72, e: G, z: -17, arm: 0, sy: 0.72, sx: 1.16 }, { t: 2.9, e: O, sy: 1.06, sx: 0.97 }, { t: 3, e: E, ry: 26, eye: 1 }, { t: 3.14, ry: 26 }, { t: 3.24, e: E, ry: 0, arm: 84 }, { t: 3.33, e: E, arm: 50 }, { t: 3.42, e: E, arm: 84 }, { t: 3.52, e: E, eye: NONE, sy: 0.84, sx: 1.06, arm: 10 }, { t: 3.64, e: G, sy: 1.3, sx: 1.16, lick: 2.2 }, { t: 3.7, gone: 1, face: 0 }, { t: 3.8 }];
        const t0 = [1.5, 0.95, 1.15, 0.6, 0.75, 0.1, 0.3][i], q = i === 0 ? 0.85 : 0.6;
        return [{ t: 0 }, { t: t0, e: E, sy: 1.04, sx: 0.99 }, { t: t0 + q * 0.5, e: E, sy: 0.8, sx: 1.06, eye: 0.45, arm: -16, lick: 1.4 }, { t: t0 + q * 0.8, e: E, sy: 0.42, sx: 1.14, eye: NONE, lick: 2.4, mist: 1.5 }, { t: t0 + q, e: G, sy: 0.16, sx: 0.9, lick: 3.4, mist: 1.2 }, { t: t0 + q + 0.05, gone: 1, face: 0 }, { t: Math.min(3.7, t0 + q + 0.5), e: E, mist: NONE }, { t: 3.8 }];
    }, { step: 0.09, turns: 2 });
};
