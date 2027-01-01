// Patas de bicho: las que hagan falta, cada una con su cadera, su rodilla en alto y su punta. Se dice dónde pisa cada una y aquí se sacan los giros, se mueva como se mueva el cuerpo: no patinan.
//
//     const P = require('./muchas_patas')(m, 'body');                              el hueso del que cuelgan
//     P.leg('right_leg_1', { hip: [6, 7, -9], foot: [17, -19], parts: [3, 10, 13] }, ({ part, at }) => { … });      se dibuja recta, hacia fuera (+x): el reposo la dobla
//     (m.mirror() saca las izquierdas)
//     P.walk(L, { stride, lift, part })       dónde está cada punta al andar: las de un grupo pisan mientras las del otro se adelantan
//     P.solve(L, paso, cuerpo, (pata, t) => ({ x, y, z, free, at }))      los giros. x, y, z: lo que se aparta de su sitio; free: 0 pisa, 1 va con el cuerpo, a «at» de su sitio
'use strict';
const { at, thin } = require('./patas');
const RAD = Math.PI / 180, R = (v, n = 1000) => Math.round(v * n) / n;
const matrix = r => {
    const [a, b, c] = r.map(v => v * RAD), [sa, ca, sb, cb, sc, cc] = [Math.sin(a), Math.cos(a), Math.sin(b), Math.cos(b), Math.sin(c), Math.cos(c)];
    return [[cc * cb, cc * sb * sa - sc * ca, cc * sb * ca + sc * sa], [sc * cb, sc * sb * sa + cc * ca, sc * sb * ca - cc * sa], [-sb, cb * sa, cb * ca]];
};
const back = (M, v) => [0, 1, 2].map(k => M[0][k] * v[0] + M[1][k] * v[1] + M[2][k] * v[2]); // la vuelta: la traspuesta

// Los tres giros de una pata que mira a +x, para que su punta llegue a «d» desde la cadera.
const bend = ([dx, dy, dz], [coxa, L1, L2]) => {
    const yaw = Math.atan2(-dz, dx), r = Math.hypot(dx, dz) - coxa, far = Math.min((L1 + L2) * 0.999, Math.max(Math.abs(L1 - L2) + 0.4, Math.hypot(r, dy)));
    const line = Math.atan2(dy, r), open = Math.acos((L1 * L1 + far * far - L2 * L2) / (2 * L1 * far)), a1 = line + open;
    const a2 = Math.atan2(far * Math.sin(line) - L1 * Math.sin(a1), far * Math.cos(line) - L1 * Math.cos(a1));
    return [yaw, a1, a2 - a1].map(v => v / RAD);
};

module.exports = (m, parent) => {
    const legs = [];
    const chain = []; // del cuerpo a la raíz
    for (let b = m.bones.find(x => x.name === parent); b; b = m.bones.find(x => x.name === b.parent)) chain.push(b);
    // Un punto del mundo, visto desde el hueso del que cuelgan
    const inside = (p, tracks, t) => chain.reduceRight((v, b) => {
        const tr = tracks[b.name] || {}, pos = at(tr.position, t), M = matrix(at(tr.rotation, t));
        return back(M, v.map((c, k) => c - pos[k] - b.pivot[k])).map((c, k) => c + b.pivot[k]);
    }, p);
    const all = () => legs.flatMap(l => [l, { ...l, name: l.name.replace('right', 'left'), side: -1 }]);
    return {
        legs,
        leg(name, { hip, foot, parts, group = legs.length % 2 }, draw) {
            const [yaw, a1, a2] = bend([foot[0] - hip[0], -hip[1], foot[1] - hip[2]], parts), [c, f] = parts, [x, y, z] = hip, n = legs.length + 1;
            m.bone(name, parent, hip, [0, R(yaw), 0]);
            m.bone(name + '_femur', name, [x + c, y, z], [0, 0, R(a1)]);
            m.bone(name + '_tibia', name + '_femur', [x + c + f, y, z], [0, 0, R(a2)]);
            legs.push({ name, hip, foot, parts, group, n, side: 1, rest: [yaw, a1, a2] });
            draw({ coxa: [x, y, z], femur: [x + c, y, z], tibia: [x + c + f, y, z], tip: [x + c + f + parts[2], y, z], n });
        },
        // Cada pata: fracción de la vuelta en el suelo (part), lo que avanza y lo que se levanta. late: lo que tarda en pasar la ola de atrás a delante
        walk: (L, { stride, lift, part = 0.6, late = 0.05 }) => (l, t) => {
            const u = (((t / L + (l.group ^ (l.side < 0)) * 0.5 - l.n * late) % 1) + 1) % 1;
            if (u < part) return { y: 0, z: stride * (u / part - 0.5) };
            const k = (u - part) / (1 - part), s = k * k * (3 - 2 * k);
            return { y: lift * Math.sin(Math.PI * k), z: stride * (0.5 - s) };
        },
        solve(L, step, tracks, where = () => ({}), only = () => true) {
            const out = {}, count = Math.round(L / step);
            for (const l of all()) if (only(l)) {
                const [yaw, a1, a2] = [[], [], []];
                for (let i = 0; i <= count; i++) {
                    const t = R(L * i / count, 1e4), w = where(l, t) || {}, rest = [l.foot[0] * l.side, 0, l.foot[1]], free = w.free || 0;
                    let F = inside([rest[0] + (w.x || 0) * l.side, w.y || 0, rest[2] + (w.z || 0)], tracks, t);
                    if (free) { const own = rest.map((v, k) => v + (w.at || [0, 0, 0])[k] * (k ? 1 : l.side)); F = F.map((v, k) => v + (own[k] - v) * free); }
                    const g = bend([F[0] * l.side - l.hip[0], F[1] - l.hip[1], F[2] - l.hip[2]], l.parts);
                    yaw.push([t, [0, R((g[0] - l.rest[0]) * l.side, 100), 0], 'smooth']); a1.push([t, [0, 0, R((g[1] - l.rest[1]) * l.side, 100)], 'smooth']); a2.push([t, [0, 0, R((g[2] - l.rest[2]) * l.side, 100)], 'smooth']);
                }
                out[l.name] = { rotation: thin(yaw) }; out[l.name + '_femur'] = { rotation: thin(a1) }; out[l.name + '_tibia'] = { rotation: thin(a2) };
            }
            return out;
        },
    };
};
