// Patas que no patinan: se dice dónde va la pezuña y aquí se sacan los giros de cada hueso, vaya como vaya el cuerpo.
// Solo de perfil (giros en x y desplazamientos en y, z), que es como se dobla una pata.
'use strict';
const { round } = require('./taller');
const RAD = Math.PI / 180;

const EASE = {
    linear: t => t, smooth: t => t * t * (3 - 2 * t),
    easeInQuad: t => t * t, easeOutQuad: t => 1 - (1 - t) ** 2, easeInOutQuad: t => t < .5 ? 2 * t * t : 1 - 2 * (1 - t) ** 2,
    easeInCubic: t => t ** 3, easeOutCubic: t => 1 - (1 - t) ** 3, easeInOutCubic: t => t < .5 ? 4 * t ** 3 : 1 - 4 * (1 - t) ** 3,
    easeInSine: t => 1 - Math.cos(t * Math.PI / 2), easeOutSine: t => Math.sin(t * Math.PI / 2), easeInOutSine: t => .5 - .5 * Math.cos(Math.PI * t),
    easeOutBack: t => 1 + 2.70158 * (t - 1) ** 3 + 1.70158 * (t - 1) ** 2, easeInBack: t => 2.70158 * t ** 3 - 1.70158 * t * t,
};

// El valor de una pista en un momento.
function at(keys, t) {
    if (!keys || !keys.length) return [0, 0, 0];
    if (t <= keys[0][0]) return keys[0][1];
    for (let i = 1; i < keys.length; i++) {
        const [t1, v1, e] = keys[i], [t0, v0] = keys[i - 1];
        if (t > t1) continue;
        const f = (t - t0) / (t1 - t0);
        if (e === 'smooth') { // la misma curva que usa Blockbench: pasa por los cuatro puntos de alrededor
            const p = keys[i - 2] ? keys[i - 2][1] : v0, n = keys[i + 1] ? keys[i + 1][1] : v1;
            return v0.map((b, k) => .5 * (2 * b + (v1[k] - p[k]) * f + (2 * p[k] - 5 * b + 4 * v1[k] - n[k]) * f * f + (3 * b - p[k] - 3 * v1[k] + n[k]) * f ** 3));
        }
        const g = (EASE[e || 'linear'] || EASE.linear)(f);
        return v0.map((b, k) => b + (v1[k] - b) * g);
    }
    return keys[keys.length - 1][1];
}

// Quita los fotogramas que sobran: los que, sin ellos, dejan la curva igual (menos de un cuarto de grado).
function thin(keys, slack = 0.25) {
    let out = keys.slice();
    for (let i = 1; i < out.length - 1;) {
        const less = out.filter((_, j) => j !== i), a = out[Math.max(0, i - 2)][0], b = out[Math.min(out.length - 1, i + 2)][0];
        const same = keys.every(([t, v]) => t < a || t > b || at(less, t).every((n, k) => Math.abs(n - v[k]) <= slack));
        if (same) out = less; else i++;
    }
    return out;
}

class Legs {
    constructor(model) { this.bones = new Map(model.bones.map(b => [b.name, b])); }

    // Dónde queda un punto del cuerpo, y cuánto lleva girado, con todos los huesos de los que cuelga.
    carry(bone, [y, z], tracks, t) {
        let angle = 0;
        for (let b = this.bones.get(bone); b; b = this.bones.get(b.parent)) {
            const tr = tracks[b.name] || {}, r = (b.rot[0] + at(tr.rotation, t)[0]) * RAD, p = at(tr.position, t);
            const dy = y - b.pivot[1], dz = z - b.pivot[2];
            y = b.pivot[1] + dy * Math.cos(r) - dz * Math.sin(r) + p[1];
            z = b.pivot[2] + dy * Math.sin(r) + dz * Math.cos(r) + p[2];
            angle += r;
        }
        return { y, z, angle };
    }

    // where(t): { z, y, toe } de la pezuña respecto a su sitio de pie; toe, lo que se inclina en grados. lean: quitar los fotogramas que sobren.
    solve(prefix, length, step, tracks, where, lean = true) {
        const back = prefix.startsWith('back'), get = s => this.bones.get(prefix + '_' + s);
        const hip = get('leg'), knee = get('shin'), foot = back ? get('foot') : null, hoof = get('hoof');
        const out = { leg: [], shin: [], foot: [], hoof: [] }, count = Math.round(length / step);
        const v = (a, b) => [b.pivot[1] - a.pivot[1], b.pivot[2] - a.pivot[2]];
        const ankle = back ? foot : hoof, first = v(hip, knee), second = v(knee, ankle), L1 = Math.hypot(...first), L2 = Math.hypot(...second);
        const dir = ([y, z]) => Math.atan2(z, y); // girar +x suma a este ángulo
        for (let i = 0; i <= count; i++) {
            const t = round(length * i / count, 4), w = where(t), H = this.carry(hip.parent, [hip.pivot[1], hip.pivot[2]], tracks, t);
            const toe = (w.toe || 0) * RAD, cannon = (w.cannon || 0) * RAD;
            let T = [hoof.pivot[1] + w.y, hoof.pivot[2] + w.z];
            if (back) { // la caña va aparte: se pone como diga y se busca el corvejón
                const c = v(foot, hoof);
                T = [T[0] - (c[0] * Math.cos(cannon) - c[1] * Math.sin(cannon)), T[1] - (c[0] * Math.sin(cannon) + c[1] * Math.cos(cannon))];
            }
            let d = [T[0] - H.y, T[1] - H.z], far = Math.hypot(...d);
            const most = (L1 + L2) * 0.999, least = Math.abs(L1 - L2) + 0.5;
            far = Math.min(most, Math.max(least, far));
            const line = dir(d), open = Math.acos((L1 * L1 + far * far - L2 * L2) / (2 * L1 * far));
            // La rodilla de delante y la babilla de atrás apuntan las dos hacia delante (-z).
            const a1 = line + open, k = [L1 * Math.cos(a1), L1 * Math.sin(a1)], e = [far * Math.cos(line), far * Math.sin(line)];
            const a2 = dir([e[0] - k[0], e[1] - k[1]]);
            const g1 = a1 - dir(first), g2 = a2 - dir(second), wrap = a => Math.atan2(Math.sin(a), Math.cos(a));
            const put = (name, a) => out[name].push([t, [round(wrap(a) / RAD, 2), 0, 0], 'smooth']);
            put('leg', g1 - H.angle);
            put('shin', g2 - g1);
            if (back) { put('foot', cannon - g2); put('hoof', toe - cannon); } else put('hoof', toe - g2);
        }
        const res = {};
        for (const s of Object.keys(out)) if (out[s].length) res[prefix + '_' + s] = { rotation: lean ? thin(out[s]) : out[s] };
        return res;
    }
}

module.exports = { Legs, at, thin, EASE };
