// Cómo se mueve un jefe: lo que es igual en todos. Piernas con rodilla y tobillo que se calculan solas para que el pie se quede donde se dice, posturas con nombre y, por cada
// ataque, un aviso que acaba aguantando y un golpe que sale justo de ahí. Las posturas y su manera de ser las pone cada uno en su _mueve.js.
//
//     const J = require('./jefe').of(m, { rest: { right_arm: [2, 0, 6], … }, dress, split, tail });       ← las medidas las saca de m.size (persona.js); si no, se dan: hip, knee, ankle
//     J.go(m, 'greet', 1.5, false, [0, {}], [0.4, { head: [6, 0, 0], root: [0, -2, 0] }, 'easeOutQuad'], [1.5, {}])    ← de postura a postura; lo que una no dice, en reposo
//     J.attack(m, 'gungi', 32, [[0.5, P], [1, Q]], 1.5, [[0.1, R, 'easeInQuad'], [1.5, {}]])                          ← wind_gungi (32 tics) y hit_gungi, que empieza en Q
//
// Una postura: { hueso: [x, y, z] }, más root (por dónde va la cadera), right y left (cada pie: [punta arriba o abajo, sube, se va hacia atrás]), spin (vuelta entera sobre sí mismo), open (lo que
// abre las piernas, solo en el aire), lo que cada uno añada en own (las alas de mariposa.js) y tail (los rumbos de la cola, como en serpiente.js). +x lleva hacia delante lo que cuelga y −x dobla hacia delante el tronco; +y adelanta el lado derecho; en el derecho, +z abre.
'use strict';
const s = require('./serpiente');
const { keys } = require('./gestos');
const { at, EASE } = require('./patas');
const { slim } = require('./curvas');
const DEG = 180 / Math.PI, STEP = 0.05, NONE = [0, 0, 0], SPOTS = ['root', 'right', 'left', 'spin', 'open'];
const len = (a, b) => Math.hypot(a[0] - b[0], a[1] - b[1]), turn = (a, b) => Math.atan2(-(b[1] - a[1]), a[0] - b[0]); // 0 si cuelga recto, + hacia delante
const rot = (...k) => ({ rotation: keys(...k) }), pos = (...k) => keys(...k);

// Un brazo llevado a un sitio puede salir escrito de dos maneras (355 y -5), y pasar de una a otra es dar la vuelta entera: aquí se quita. Lo mide giros.py
const straight = out => { for (const b in out) if (/_(arm|forearm|hand)$|^staff$/.test(b) && Array.isArray(out[b].rotation)) out[b] = { ...out[b], rotation: s.unspun(out[b].rotation) }; };

// toe, heel: lo que hay del tobillo a la punta y al talón. heel_low: lo bajo que queda el talón, si va a levantar mucho la punta (sentarse con las piernas estiradas). rise: a qué altura está el tobillo. sway: lo que se inclinan las piernas si la cadera se va de lado
// own: { wings: [0, 0, 0] }: algo que se dice en la postura y que dress traduce a huesos; aquí, cómo está si no se dice
// stance: { wide, toes }: de pie con las piernas abiertas. wide, lo que se aparta cada pie de debajo de su cadera; toes, lo que mira hacia fuera, en grados. Aunque la cadera baje o se vaya de lado, cada pie sigue en su sitio y plano
// split: { chest: 0.55 } reparte lo que se dobla el tronco entre body y chest. dress(out, times, { length, loop, name }): lo que cada uno lleva colgando y va a su aire (para eso está hang)
// tail: { names, rest, lag, on: ['body'] }: una cola que va por rumbos; cada tramo llega un poco después que el anterior, y al acabar están todos en su sitio
module.exports = ({ hip: HIP, knee: KNEE, ankle: ANKLE, toe: TOE = 13.5, heel: HEEL = 5, heel_low: LOW = 0, rise: RISE = 4, sway = 1.4, rest: REST = {}, stance: STANCE = null, split = null, dress = null, own: OWN = {}, tail: TAIL = null }) => {
    const A = len(HIP, KNEE), B = len(KNEE, ANKLE), T0 = turn(HIP, KNEE), S0 = turn(KNEE, ANKLE);
    const leg = (root, foot) => {
        const hip = [HIP[0] + root[1], HIP[1] + root[2]], ankle = [ANKLE[0] + foot[1], ANKLE[1] + foot[2]], D = Math.min(A + B - 0.02, len(hip, ankle)), aim = turn(hip, ankle);
        const t = aim + Math.acos((A * A + D * D - B * B) / (2 * A * D)), s = aim - Math.acos((B * B + D * D - A * A) / (2 * B * D));
        return [(t - T0) * DEG, (s - S0) * DEG - (t - T0) * DEG, -(s - S0) * DEG + (foot[0] || 0)];
    };
    // Lo que hay que subir el tobillo para que, con la punta levantada o bajada, ni el talón ni la punta entren en el suelo
    const clear = ([a, up, back]) => [a, Math.max(up, a < 0 ? TOE * Math.sin(-a / DEG) - RISE * (1 - Math.cos(a / DEG)) : HEEL * Math.sin(a / DEG) - LOW * (1 - Math.cos(a / DEG))), back];

    // Una pierna abierta: se dobla en un plano ladeado, y el pie deshace ese ladeo
    const astride = (root, foot, k) => {
        const H = HIP[0] + root[1] - ANKLE[0] - foot[1], X = STANCE.wide * k - root[0], tilt = Math.atan2(X, H) * DEG, [thigh, shin] = leg([0, root[1], root[2]], [0, foot[1] + H - Math.hypot(X, H), foot[2]]);
        const down = s.matrix([thigh + shin, 0, tilt]), flat = s.matrix([foot[0], -k * (STANCE.toes || 0), 0]);
        return [[thigh, 0, tilt], [shin, 0, 0], s.euler(s.under(down, flat))];
    };

    // La cola: en cada momento, cada tramo está donde el de delante estaba hace un poco. Cerca del final se ponen al día
    const tailAt = (track, t) => {
        if (typeof track === 'function') return track(t);
        const spot = (i, when) => {
            const n = track.findIndex(k => k[0] >= when);
            if (n < 0) return track[track.length - 1][1][i];
            if (n === 0) return track[0][1][i];
            const [t0, p] = track[n - 1], [t1, q, e] = track[n], k = EASE[e || 'easeInOutSine']((when - t0) / (t1 - t0 || 1));
            return p[i].map((v, j) => v + ((q[i][j] || 0) - v) * k);
        };
        const end = track[track.length - 1][0], late = TAIL.lag * Math.min(1, (end - t) / 0.4);
        return TAIL.rest.map((_, i) => spot(i, t - late * i));
    };
    const tail = (out, times) => {
        const track = out.tail || [[0, TAIL.rest]], base = t => (TAIL.on || ['body']).reduce((sum, b) => out[b] && out[b].rotation ? at(out[b].rotation, t).map((v, k) => v + sum[k]) : sum, NONE);
        delete out.tail;
        Object.assign(out, s.poses(TAIL.names, 1, TAIL.rest, times.map(t => [t, tailAt(track, t)]), base));
    };

    const act = (m, name, length, loop, { root = [[0, NONE]], right = [[0, NONE]], left = [[0, NONE]], spin = null, open = null, ...bones }) => {
        const out = { ...bones }, times = [];
        for (let t = 0; t < length - 1e-6; t += STEP) times.push(+t.toFixed(3));
        times.push(length);
        out.root = { position: times.map(t => [t, at(root, t)]) };
        if (spin && spin.some(k => k[1].some(v => v))) {
            out.root.rotation = times.map(t => [t, at(spin, t)]);
            const last = out.root.rotation[times.length - 1][1]; // una vuelta entera acaba como empezó: se dice de las dos maneras, para que lo siguiente no la deshaga
            if (last.some(v => Math.abs(v) >= 359)) out.root.rotation.push([length, last.map(v => v - 360 * Math.round(v / 360))]);
        }
        for (const [n, foot, k] of [['right', right, 1], ['left', left, -1]]) {
            if (STANCE) {
                const all = times.map(t => astride(at(root, t), clear(at(foot, t)), k));
                ['_leg', '_shin', '_foot'].forEach((b, j) => { out[n + b] = { rotation: times.map((t, i) => [t, all[i][j]]) }; });
                continue;
            }
            const wide = t => open ? at(open, t)[0] * k : 0;
            const all = times.map(t => leg(at(root, t), clear(at(foot, t))));
            out[n + '_leg'] = { rotation: times.map((t, i) => [t, [all[i][0], 0, wide(t) - at(root, t)[0] * sway]]) };
            out[n + '_shin'] = { rotation: times.map((t, i) => [t, [all[i][1], 0, 0]]) };
            out[n + '_foot'] = { rotation: times.map((t, i) => [t, [all[i][2], 0, at(root, t)[0] * sway - wide(t)]]) };
        }
        if (split && out.body && out.body.rotation && !out.chest) {
            const all = out.body.rotation;
            out.chest = { rotation: all.map(([t, v, e]) => [t, v.map(x => x * split.chest), e]) };
            out.body = { ...out.body, rotation: all.map(([t, v, e]) => [t, v.map(x => x * (1 - split.chest)), e]) };
        }
        if (dress) dress(out, times, { length, loop, name });
        if (TAIL) tail(out, times);
        straight(out);
        m.animations[name] = { length, loop, bones: slim(out) };
    };

    // De una postura a otra: [segundo, postura, curva]
    const still = b => b === 'tail' ? TAIL.rest : REST[b] || OWN[b] || NONE;
    const tracks = list => {
        const names = [...new Set(list.flatMap(k => Object.keys(k[1])))], out = {};
        for (const b of new Set([...names, 'root', 'right', 'left', ...Object.keys(REST)])) {
            if (b === 'tail') { out.tail = list.map(([t, p, e]) => [t, p.tail || TAIL.rest, e]); continue; }
            const track = keys(...list.map(([t, p, e]) => [t, ...(p[b] || still(b)), e]));
            out[b] = SPOTS.includes(b) || OWN[b] ? track : { rotation: track };
        }
        return out;
    };
    const go = (m, name, length, loop, ...list) => act(m, name, length, loop, tracks(list));

    // Un ataque con posturas. warn: [parte del aviso, de 0 a 1, postura, curva]; blow: [segundo, postura, curva]. El golpe sale de donde acabó el aviso
    const attack = (m, id, tics, warn, length, blow, loop = false, { hit = null } = {}) => {
        const w = tics / 20, last = warn[warn.length - 1][1];
        go(m, 'wind_' + id, w, 'hold', [0, {}], ...warn.map(([k, p, e]) => [w * k, p, e]));
        if (hit) return hit(last); // un golpe que no va de postura en postura: una carrera, un salto
        go(m, 'hit_' + id, length, loop, ...(loop ? blow : [[0, last], ...blow]));
    };
    // Lo mismo, pero con las pistas a mano: wind(segundos) y hit(postura en la que acabó el aviso)
    const pair = (m, id, tics, wind, hit) => {
        const W = tics / 20, from = {};
        act(m, 'wind_' + id, W, 'hold', wind(W));
        const a = wind(W), last = track => track[track.length - 1][1];
        for (const b in a) from[b] = Array.isArray(a[b]) ? last(a[b]) : last(a[b].rotation);
        const g = hit(from);
        // Lo que el aviso movió y el golpe no dice, vuelve solo a su sitio
        for (const b in from) if (!g.moves[b]) g.moves[b] = SPOTS.includes(b) ? pos([0, ...from[b]], [g.length * 0.6, 0, 0, 0, 'easeInOutSine'], [g.length, 0, 0, 0]) : rot([0, ...from[b]], [g.length * 0.6, 0, 0, 0, 'easeInOutSine'], [g.length, 0, 0, 0]);
        act(m, 'hit_' + id, g.length, false, g.moves);
    };

    // Los últimos segundos de un aviso se funden con el principio del golpe: para carreras y saltos, que se repiten y no pueden salir de una postura quieta
    const blend = (m, id, last = 0.15) => {
        const warn = m.animations['wind_' + id], run = m.animations['hit_' + id].bones, L = warn.length, from = L - last;
        for (const b of new Set([...Object.keys(warn.bones), ...Object.keys(run)])) for (const c of ['rotation', 'position']) {
            const w = warn.bones[b] && warn.bones[b][c], r = run[b] && run[b][c];
            if (!w && !r) continue;
            const keep = (w || [[0, NONE]]).filter(k => k[0] < from - 1e-3);
            (warn.bones[b] = warn.bones[b] || {})[c] = [...keep, [+from.toFixed(4), w ? at(w, from) : NONE], [L, r ? at(r, 0) : NONE]];
        }
    };
    // Los nombres comunes de nen_npc (wind_slam, hit_slam…), por si el código los pide sin mirar qué ataque es: los suyos, a la velocidad de siempre
    // Lo que cambia de golpe son dos momentos muy juntos. Blockbench guarda los tiempos en centésimas: si al encoger la animación caen en la misma, se perdería uno
    const steps = l => { const cent = t => Math.round(t * 100); for (let i = 1; i < l.length; i++) if (cent(l[i][0]) === cent(l[i - 1][0]) && (i < 2 || cent(l[i - 2][0]) < cent(l[i][0]) - 1) && l[i][0] > 0.01) l[i - 1] = [+(l[i][0] - 0.01).toFixed(4), ...l[i - 1].slice(1)]; return l; };
    const copy = (m, name, from) => {
        const a = m.animations[from], long = m.animations[name].length, k = a.loop === true ? 1 : long / a.length, bones = {};
        for (const [b, tracks] of Object.entries(a.bones)) { bones[b] = {}; for (const [c, l] of Object.entries(tracks)) { const near = l.map(([t, v, e]) => [+(t * k).toFixed(4), v, e]); bones[b][c] = c === 'scale' ? steps(near) : near; } }
        m.animations[name] = { length: a.length * k, loop: a.loop, bones };
    };
    // Un pie andando: de la pisada a la siguiente, W segundos. shift: medio paso para el otro. reach: hasta dónde llega; lift: lo que sube
    const step = (W, reach, shift, { lift = 5.4, on: ON = 0.6, roll = 14, push = 16, n = 24 } = {}) => {
        const out = [];
        for (let i = 0; i <= n; i++) {
            const u = (i / n + shift) % 1, on = u < ON, k = on ? u / ON : (u - ON) / (1 - ON);
            out.push([+(W * i / n).toFixed(4), on ? [k < 0.12 ? roll * (1 - k / 0.12) : k > 0.8 ? -push * (k - 0.8) / 0.2 : 0, k > 0.8 ? (k - 0.8) * 6 : 0, -reach + 2 * reach * k] : [-push + (push + roll) * k, 1.2 + Math.sin(Math.PI * k) * lift - 1.2 * k, reach - 2 * reach * EASE.easeInOutSine(k)]]);
        }
        return out;
    };
    return { act, go, attack, pair, blend, copy, step, tracks, rot, pos };
};
// Lo que cuelga (pelo, hebras, capa, mangas) cae siempre recto, un poco después que el cuerpo. bones: de arriba abajo; of: los huesos que lo inclinan; k: cuánto cede; min y max: hasta dónde, para que
// no se meta por dentro. Si el gesto ya mueve ese hueso, no lo toca
module.exports.hang = (out, times, { length, loop }, { bones, of = ['body', 'chest', 'head'], k = 0.8, lag = 0.07, min = -10, max = 60 }) => {
    const lean = t => of.reduce((sum, b) => out[b] && out[b].rotation ? sum.map((v, j) => v + at(out[b].rotation, t)[j]) : sum, NONE);
    bones.forEach((b, i) => {
        if (out[b]) return;
        const k2 = i ? 0.5 : 1, late = t => { const w = lag * (i + 1); return loop === true ? (t - w + length) % length : t - w * Math.min(1, (length - t) / 0.3); };
        out[b] = { rotation: times.map(t => {
            const now = lean(late(t)), was = i ? lean(late(t) - lag > 0 ? late(t) - lag : late(t)) : null, x = i ? was[0] - now[0] : now[0], z = i ? was[2] - now[2] : now[2]; // los de abajo solo llevan el retraso
            return [t, [Math.max(min, Math.min(max, -x * k * k2)), 0, Math.max(-25, Math.min(25, -z * k * k2))]];
        }) };
    });
};
// Lo que cuelga por delante o por detrás de las piernas (un nudo, el pico de un pañuelo, un faldón): cae recto, y si la pierna sube, lo empuja en vez de atravesarlo. Va con body
module.exports.drape = (out, times, { length, loop }, { front = [], back = [], k = 0.8, lag = 0.08, room = 4 }) => {
    const x = (b, t) => out[b] && out[b].rotation ? at(out[b].rotation, t)[0] : 0, late = t => loop === true ? (t - lag + length) % length : Math.max(0, t - lag * Math.min(1, (length - t) / 0.3));
    const legs = b => b.startsWith('right') ? ['right_leg'] : b.startsWith('left') ? ['left_leg'] : ['right_leg', 'left_leg'];
    for (const [list, side] of [[front, 1], [back, -1]]) for (const b of list) if (!out[b]) out[b] = { rotation: times.map(t => {
        const fall = -x('body', late(t)) * k, push = legs(b).map(l => x(l, t) - x('body', t));
        return [t, [side > 0 ? Math.max(fall, ...push.map(v => v - room)) : Math.min(fall, ...push.map(v => v + room)), 0, 0]];
    }) };
};
// Lo que no cuelga pero se queda atrás: el pelo de punta, un penacho. Solo lleva el retraso
module.exports.trail = (out, times, { length, loop }, { bones, of = ['body', 'chest', 'head'], k = 0.6, lag = 0.09, max = 22 }) => {
    const lean = t => of.reduce((sum, b) => out[b] && out[b].rotation ? sum.map((v, j) => v + at(out[b].rotation, t)[j]) : sum, NONE), cap = v => Math.max(-max, Math.min(max, v));
    for (const b of bones) if (!out[b]) out[b] = { rotation: times.map(t => { const now = lean(t), was = lean(loop === true ? (t - lag + length) % length : Math.max(0, t - lag * Math.min(1, (length - t) / 0.3))); return [t, now.map((v, j) => cap((was[j] - v) * k))]; }) };
};
// Una melena larga, en cortinas de varios tramos. columns: [[arriba, en medio, punta], …]. Cae recta; si el tronco se dobla hacia delante se queda echada en la espalda en vez de atravesarla, y al girar llega tarde.
// Con la cabeza vuelta sigue detrás del cuerpo. En la postura, hair: [lo que se levanta, lo que se abre], en grados: cuando la levanta el aura
module.exports.mane = (out, times, { length, loop }, { columns, lag = 0.09, turn = 0.45 }) => {
    const r = (b, t) => out[b] && out[b].rotation ? at(out[b].rotation, t) : NONE, torso = (t, j) => r('body', t)[j] + r('chest', t)[j], cap = (v, top) => Math.max(-top, Math.min(top, v));
    const late = (t, n) => loop === true ? (t - lag * n + 2 * length) % length : Math.max(0, t - lag * n * Math.min(1, (length - t) / 0.3)), hair = out.hair || [[0, NONE]]; delete out.hair;
    const yaw = t => torso(t, 1) + r('head', t)[1] + r('root', t)[1], fall = (t, i) => Math.min(Math.min(0, torso(late(t, i + 1), 0)) * (i < 2 ? 1 : 0.55), torso(t, 0) + 3 * i); // cuánto cae hacia atrás cada tramo, contado desde el suelo
    for (const list of columns) {
        const side = list[0].startsWith('right') ? 1 : list[0].startsWith('left') ? -1 : 0;
        list.forEach((b, i) => {
            if (out[b]) return;
            out[b] = { rotation: times.map(t => {
                const [up, wide] = at(hair, late(t, i * 0.6)), share = [0.6, 0.25, 0.25][i] || 0.2, gap = yaw(late(t, i + 1)) - yaw(t), sweep = cap(gap * turn, 32) * (i ? 0.3 : 1), fly = Math.min(75, Math.max(0, Math.abs(gap) - 40) * 0.8); // en una vuelta entera, se abre
                const x = i ? fall(t, i) - fall(t, i - 1) : fall(t, 0) - torso(t, 0) - r('head', t)[0], z = i ? 0 : -cap(torso(late(t, 1), 2) + r('head', late(t, 1))[2], 30);
                return [t, [Math.min(x, i ? 30 : 12) - (up + fly) * share, (i ? 0 : -r('head', t)[1] * 0.8) + sweep * 0.4, z + side * (wide + fly * 0.5) * share + sweep * 0.5]];
            }) };
        });
    }
};
// Brazos tan largos que rozan el suelo: si en algún momento una mano se fuera a meter en él, el codo se dobla lo justo. tips: los puntos de la mano derecha que no pueden bajar de ahí; los de la izquierda salen solos
module.exports.handsUp = (m, out, times, { tips, floor = 0.4 }) => {
    const { where } = require('./donde');
    for (const [n, k] of [['right', 1], ['left', -1]]) {
        const bone = n + '_forearm', track = out[bone] && out[bone].rotation, low = t => Math.min(...tips.map(p => where(m, out, t, n + '_hand', [p[0] * k, p[1], p[2]])[1]));
        const all = times.map(t => [t, at(track, t).slice()]);
        out[bone] = { ...out[bone], rotation: all };
        for (const key of all) for (let i = 0; i < 50 && low(key[0]) < floor; i++) key[1][0] += 2;
    }
};
// Una capa echada sobre los hombros: columnas de tres tramos, [[arriba, en medio, bajo], …], colgadas del pecho. Cae por detrás sin entrar en la espalda ni en las piernas (una que se va hacia atrás la
// empuja), se queda atrás en los giros, y al agacharse se dobla en el suelo en vez de atravesarlo. En la postura, cape: [lo que se levanta, lo que se abre], en grados. hem: a qué altura acaba.
module.exports.cloak = (m, out, times, { length, loop }, { columns, hem = 6, lag = 0.1, turn = 0.4, room = [14, 20] }) => {
    const r = (b, t) => out[b] && out[b].rotation ? at(out[b].rotation, t) : NONE, late = (t, n) => loop === true ? (t - lag * n + 2 * length) % length : Math.max(0, t - lag * n * Math.min(1, (length - t) / 0.3)), cap = (v, top) => Math.max(-top, Math.min(top, v));
    const spot = Object.fromEntries(m.bones.map(b => [b.name, b.pivot])), flat = (v, a) => [v[0] * Math.cos(a / DEG) - v[1] * Math.sin(a / DEG), v[0] * Math.sin(a / DEG) + v[1] * Math.cos(a / DEG)], add = (a, b) => [a[0] + b[0], a[1] + b[1]], from = (a, b) => [spot[b][1] - spot[a][1], spot[b][2] - spot[a][2]];
    const torso = (t, j) => r('body', t)[j] + r('chest', t)[j], yaw = t => torso(t, 1) + r('root', t)[1], wind = out.cape || [[0, NONE]]; delete out.cape;
    for (const [a, b, c] of columns) {
        const side = a.startsWith('right') ? 1 : a.startsWith('left') ? -1 : 0, legs = side > 0 ? ['right'] : side < 0 ? ['left'] : ['right', 'left'], rows = times.map(t => {
            const T = torso(t, 0), soft = T * 0.35 + torso(late(t, 1), 0) * 0.65, [up, wide] = at(wind, late(t, 0.6)), root = out.root && out.root.position ? at(out.root.position, t) : NONE;
            // Dónde está cada bisagra, vista de lado: [alto, fondo]
            const hips = [spot.body[1] + root[1], spot.body[2] + root[2]], waist = add(hips, flat(from('body', 'chest'), r('body', t)[0])), top = add(waist, flat(from('chest', a), T));
            const low = (p, v, w) => { let n = w; while (add(p, flat(v, n))[0] < 1.6 && n > -96) n -= 2; return n; }; // si toca el suelo, se abre hacia atrás
            const w0 = low(top, from(a, b), Math.min(T, 0) - up * 0.2), p1 = add(top, flat(from(a, b), w0));
            const w1 = low(p1, from(b, c), Math.min(Math.min(0, soft) * 0.3, ...legs.map(l => r(l + '_leg', t)[0] + room[0])) - up * 0.6), p2 = add(p1, flat(from(b, c), w1));
            const w2 = low(p2, [hem - spot[c][1], 0.5], Math.min(Math.min(0, soft) * 0.1, w1 * 0.5, ...legs.map(l => r(l + '_leg', t)[0] + r(l + '_shin', t)[0] + room[1])) - up);
            const gap = yaw(late(t, 1)) - yaw(t), sweep = cap(gap * turn, 30), fly = Math.min(60, Math.max(0, Math.abs(gap) - 40) * 0.7), hang = -cap(torso(late(t, 1), 2), 25);
            return [[w0 - T - fly * 0.4, sweep * 0.4, hang * 0.5 + side * (wide + fly * 0.4) * 0.35 + sweep * 0.3], [w1 - w0 - fly * 0.3, 0, hang * 0.5 + side * wide * 0.35 + sweep * 0.3], [w2 - w1, 0, side * wide * 0.3 + sweep * 0.3]];
        });
        [a, b, c].forEach((n, i) => { if (!out[n]) out[n] = { rotation: times.map((t, j) => [t, rows[j][i]]) }; });
    }
};
// Llevar una mano a un sitio, sin probar ángulos a ojo: devuelve el giro del brazo y lo que se dobla el codo para que la muñeca llegue a wrist. Se cuenta con el pecho recto: si se gira, va con él.
//     ...reach(m, 'right', [5, 43, -9], { pole: [1, -1, 0.5], point: [-1, -0.3, 0], palm: [0, -1, 0] })
// pole: hacia dónde sale el codo. point: hacia dónde van los dedos. palm: hacia dónde mira la palma. Sin esos dos, la mano sigue al antebrazo. Si no alcanza, se estira hacia allí
const V = { less: (a, b) => a.map((v, i) => v - b[i]), dot: (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], unit: a => { const L = Math.hypot(...a) || 1; return a.map(v => v / L); }, cross: (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], turn: (M, v) => M.map(r => V.dot(r, v)) };
const axes = (a, b) => { const x = V.unit(a), y = V.unit(V.less(b, x.map(v => v * V.dot(x, b)))); return [x, y, V.cross(x, y)]; }; // tres ejes: el primero va por a y el segundo, hacia b
const onto = (A, B) => [0, 1, 2].map(i => [0, 1, 2].map(j => A.reduce((sum, _, k) => sum + B[k][i] * A[k][j], 0))), times3 = (A, B) => A.map(r => [0, 1, 2].map(k => r[0] * B[0][k] + r[1] * B[1][k] + r[2] * B[2][k])), flipped = M => M[0].map((_, i) => M.map(r => r[i]));
module.exports.reach = (m, n, wrist, { pole = null, point = null, palm = null } = {}) => {
    const k = n === 'right' ? 1 : -1, P = v => [v[0] * k, v[1], v[2]], [S, E, W] = [m.size.shoulder, m.size.elbow, m.size.wrist].map(P), a = V.less(E, S), b = V.less(W, E), to = V.less(wrist, S);
    const bent = f => a.map((v, i) => v + V.turn(s.matrix([f, 0, 0]), b)[i]), goal = Math.hypot(...to);
    let lo = 0, hi = 150; // el codo solo se dobla hacia un lado: cuanto más, más cerca queda la muñeca
    for (let i = 0; i < 40; i++) { const mid = (lo + hi) / 2; if (Math.hypot(...bent(mid)) > goal) lo = mid; else hi = mid; }
    const v = bent(lo), M = onto(axes(v, a), axes(to, pole || [k, -1, 0.6])), out = { [n + '_arm']: s.euler(M), [n + '_forearm']: [lo, 0, 0], [n + '_hand']: NONE };
    if (point || palm) {
        const now = times3(M, s.matrix([lo, 0, 0])), fingers = point || V.turn(now, [0, -1, 0]), want = onto(axes([0, -1, 0], [-k, 0, 0]), axes(fingers, palm || V.turn(now, [-k, 0, 0])));
        out[n + '_hand'] = s.euler(times3(flipped(now), want));
    }
    return Object.fromEntries(Object.entries(out).map(([bone, r]) => [bone, r.map(x => +x.toFixed(1))]));
};
module.exports.more = (p, q) => ({ ...p, ...q });
module.exports.of = (m, o = {}) => module.exports({ hip: m.size.hip.slice(1), knee: m.size.knee.slice(1), ankle: m.size.ankle.slice(1), rise: m.size.ankle[1], ...o });

// Cómo pone una mano, para sumarlo a una postura: open, fist, claw (garra), point (señala), pinch (coge algo con dos dedos), limp (floja). palm: 'front', la palma hacia delante con el brazo levantado; 'up', hacia arriba con el antebrazo por delante (y hacia delante con los brazos abiertos); 'down', al contrario, que es hacia arriba si el brazo va hacia atrás
const GRIP = { open: [0, 0, 0], fist: [-96, -96, -46], claw: [-34, -34, -30], point: [0, -100, -50], pinch: [-46, -20, -52], limp: [-22, -30, -14] };
module.exports.grip = (n, how, palm) => {
    const k = n === 'right' ? 1 : -1, [i, f, t] = GRIP[how];
    return { [n + '_index']: [0, 0, i * k], [n + '_fingers']: [0, 0, f * k], [n + '_thumb']: [0, 0, t * k], ...(palm === 'front' ? { [n + '_hand']: [80, 0, 86 * k] } : palm === 'up' ? { [n + '_hand']: [0, -90 * k, 0] } : palm === 'down' ? { [n + '_hand']: [0, 90 * k, 0] } : {}) };
};
// Las dos cosas juntas, para no repetirlas en cada uno:   const { to, both, floor, still, once } = hands(m, { split: 0.5 });
//     to('right', [5, 43, -9], 'fist', { point, palm, pole })        ← reach y grip.   both(5, 43, -9, 'open', {…})   ← las dos manos, en espejo
//     floor({ root, body }, 'right', [6, 2, -14], 'open', {…})       ← lo mismo, pero el sitio y los rumbos se cuentan desde el suelo, con el tronco como lo ponga esa postura: para apoyar una mano, o llevársela a la rodilla
//     still(postura), once([x, y, z])                                ← una postura entera, o un valor, sin moverse: para act
module.exports.hands = (m, { split = 0.5 } = {}) => {
    const d = require('./donde'), mir = v => v && [-v[0], v[1], v[2]], once = v => [[0, v]], to = (n, spot, how, o) => ({ ...module.exports.reach(m, n, spot, o), ...module.exports.grip(n, how) });
    const both = (x, y, z, how, { point, palm, pole = [1, -0.7, 0.3] } = {}) => ({ ...to('right', [x, y, z], how, { point, palm, pole }), ...to('left', [-x, y, z], how, { point: mir(point), palm: mir(palm), pole: mir(pole) }) });
    const floor = ({ root = NONE, body = NONE }, n, spot, how, o = {}) => {
        const f = d.frame(m, { root: { position: once(root) }, body: { rotation: once(body.map(v => v * (1 - split))) }, chest: { rotation: once(body.map(v => v * split)) } }, 0, 'chest'), turn = v => v && [0, 1, 2].map(k => f.m[0][k] * v[0] + f.m[1][k] * v[1] + f.m[2][k] * v[2]);
        return to(n, d.inside(f, spot), how, { point: turn(o.point), palm: turn(o.palm), pole: turn(o.pole || [n === 'right' ? 1 : -1, 0.2, 0.6]) });
    };
    return { to, both, floor, once, still: p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: once(v) }])) };
};
// Algo largo que lleva en la mano y apoya en el suelo: un bastón, una lanza, un remo. En la postura se dice dónde está el palo, contado desde el suelo, y la mano va con él en todo momento: ni se hunde ni patina aunque el
// cuerpo respire, se agache o se gire.   const POLE = held(m, 'staff');   ← POLE.own va en own y POLE.dress(out, times) en dress, lo primero; POLE.all(['wind_slam', …]), para las animaciones que no pasan por dress
// El hueso del palo cuelga de la mano, con el pivote donde lo agarra, y se dibuja tumbado: la punta de arriba hacia -z y su delante hacia -y. En la postura:
//     pole: [x, y, z]       ← dónde lo agarra.   pole_up: hacia dónde va la punta de arriba.   pole_to: hacia dónde mira su delante, que es adonde van los nudillos
//     pole_on: [1, 0, 0]    ← 1, la mano va al palo; 0, a donde digan right_arm y los demás (ya lo ha soltado)
//     pole_two: [1, -14, 0] ← la otra mano también, 14 píxeles más abajo que la primera.   pole_two_to: lo mismo que pole_to, para esa mano
module.exports.held = (m, bone, { hand = 'right', rest = [13, 44, -10], up = [0, 1, 0], to = [0.3, 0, -1], elbow = [1, -0.7, 0.5] } = {}) => {
    const d = require('./donde'), { at: when } = require('./patas'), other = hand === 'right' ? 'left' : 'right', side = n => n === 'right' ? 1 : -1, grab = m.bones.find(b => b.name === bone).pivot;
    const own = { pole: rest, pole_up: up, pole_to: to, pole_on: [1, 0, 0], pole_two: NONE, pole_two_to: [to[0] + side(hand) * 0.6, to[1], to[2]] };
    const like = (r, was) => [r, [r[0] + 180, 180 - r[1], r[2] + 180]].map(v => v.map((x, i) => x - 360 * Math.round((x - was[i]) / 360))).sort((a, b) => Math.hypot(...V.less(a, was)) - Math.hypot(...V.less(b, was)))[0];
    // Una mano en el palo: la muñeca va donde haga falta para que el puño lo rodee
    const fist = (f, n, spot, U, face) => {
        const k = side(n), F = V.unit(V.less(face, U.map(u => u * V.dot(U, face)))), X = V.cross(F, U), g = grab.map((v, i) => (i ? 1 : side(hand) * k) * v - (i ? 1 : k) * m.size.wrist[i]), w = spot.map((v, i) => v - X[i] * g[0] + F[i] * g[1] + U[i] * g[2]), into = v => [0, 1, 2].map(j => f.m[0][j] * v[0] + f.m[1][j] * v[1] + f.m[2][j] * v[2]);
        return module.exports.reach(m, n, d.inside(f, w), { point: into(F), palm: into(X.map(v => -v * k)), pole: [elbow[0] * k, elbow[1], elbow[2]] });
    };
    const dress = (out, times) => {
        const get = k => { const v = out[k] || [[0, own[k]]]; delete out[k]; return v; }, [P, U, T, on, two, T2] = ['pole', 'pole_up', 'pole_to', 'pole_on', 'pole_two', 'pole_two_to'].map(get), chest = { root: out.root, body: out.body, chest: out.chest };
        for (const [n, much] of [[hand, t => when(on, t)[0]], [other, t => when(two, t)[0]]]) {
            if (!times.some(t => much(t) > 0.001)) continue;
            const names = ['_arm', '_forearm', '_hand'].map(b => n + b), was = names.map(b => out[b] && out[b].rotation || [[0, NONE]]), all = names.map(() => []); let last = null;
            for (const t of times) {
                const u = V.unit(when(U, t)), low = n === hand ? 0 : when(two, t)[1], r = fist(d.frame(m, chest, t, 'chest'), n, when(P, t).map((v, i) => v + u[i] * low), u, when(n === hand ? T : T2, t)), w = much(t);
                last = names.map((b, i) => like(r[b], last ? last[i] : when(was[i], t)));
                names.forEach((b, i) => { const a = when(was[i], t); all[i].push([t, a.map((v, j) => +(v + (last[i][j] - v) * w).toFixed(1))]); });
            }
            names.forEach((b, i) => { out[b] = { ...out[b], rotation: all[i] }; });
        }
    };
    const all = names => { for (const name of names) { const a = m.animations[name], times = d.every(0, a.length, STEP); dress(a.bones, times); straight(a.bones); Object.assign(a.bones, Object.fromEntries(Object.entries(module.exports.grip(hand, 'fist')).map(([b, r]) => [b, { rotation: [[0, r]] }]))); } };
    // Cómo queda girado el palo suelto, con la punta hacia U y su delante hacia F: para staff_turn, si se le cae (shed, en donde.js). was: el giro de antes, para que no dé la vuelta por el otro lado
    const turn = (U, F, was = NONE) => { const u = V.unit(U), f = V.unit(V.less(F, u.map(x => x * V.dot(u, F)))), x = V.cross(f, u); return like(s.euler([0, 1, 2].map(i => [x[i], -f[i], -u[i]])), was).map(v => +v.toFixed(1)); };
    return { own, dress, all, turn };
};
