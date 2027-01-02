// Cómo se mueve una bestia de cuatro patas, con alas o sin ellas. Lo que no se diga sale como en el Pegaso, que es de donde viene.
// Giros en el espacio de Blockbench: +x levanta el morro y lleva una pata hacia delante; en el ala derecha, +z la sube y -y la echa hacia atrás.
//
//     require('./cuatro_patas')(m, { walk: { length: 1.3, stride: 13 }, wings: { shut: 0.2 } });
//     m.animations.attack = …      ← y lo que le dé carácter se escribe aparte, encima: dos bestias no pegan igual.
//
// Los huesos que el modelo no tenga (alas, crin, orejas) se saltan solos.
'use strict';
const { wave } = require('./taller');
const { Legs, at, thin } = require('./patas');
const { both, keys, fan, chain, ripple, ramp } = require('./gestos');

// La pezuña a lo largo de la vuelta. part: qué parte está en el suelo; stride: píxeles que recorre apoyada. Avanza stride / part por vuelta.
const gait = (length, part, stride, lift, offset, { mid = 0, flick = 30, cannon = 0, roll = 14, nail = 0 } = {}) => t => {
    // nail: lo que sobresalen las uñas por delante del tobillo. Al inclinar el pie, sube lo justo para apoyarse en ellas y no clavarlas.
    const tip = toe => { const a = Math.max(0, -toe) * Math.PI / 180; return nail ? Math.max(0, nail * Math.sin(a) - 2.6 * (1 - Math.cos(a))) : 0; };
    const u = ((t / length + offset) % 1 + 1) % 1;
    if (u < part) { const f = u / part, toe = f > 0.86 ? -(f - 0.86) / 0.14 * roll : 0; return { z: mid + stride * (f - 0.5), y: tip(toe), toe, cannon: -cannon * f }; }
    const f = (u - part) / (1 - part), e = f * f * (3 - 2 * f), toe = -roll * (1 - f) - flick * Math.sin(Math.PI * Math.min(1, f * 1.25));
    return { z: mid + stride * (0.5 - e), y: Math.max(tip(toe), lift * Math.sin(Math.PI * f) ** 0.9), toe, cannon: -cannon * (1 - e) - cannon * 1.4 * Math.sin(Math.PI * f) };
};

// De una postura a otra, según lo que mande el suelo en cada momento.
const mix = (a, b, f) => a.map((v, i) => v + (b[i] - v) * f);

const USUAL = {
    size: 1, // cuánto se desplaza el cuerpo al levantarse y al caer: más patas, más
    mane: ['mane_1', 'mane_2', 'mane_3', 'forelock'], // lo que ondea: crin, melena, púas blandas
    wings: { arm: [4, -30, 66], mid: [0, 14, 2], tip: [0, -40, 4], shut: 0.42 }, // recogidas, tal como están de pie
    idle: { length: 4, breath: 1, look: 1, tail: 9 },
    // off: en qué momento de la vuelta pisa cada pata; lift: cuánto la levanta, delante y detrás
    walk: { length: 1, part: 0.62, stride: 11, lift: [3.6, 2.6], off: { back_right: 0, front_right: 0.75, back_left: 0.5, front_left: 0.25 }, low: 0.8, bob: 0.45, roll: 1.4, sway: 1, nod: 1, tail: 10 },
    run: { length: 0.56, part: 0.3, stride: 17, lift: [7, 5.5], off: { back_right: 0.0, back_left: 0.9, front_right: 0.62, front_left: 0.5 }, low: 0.7, bob: 1.7, pitch: 6, bend: 1, tail: 12, reach: -3 },
    tailUp: 1, // con -1, al levantarse sube la cola en vez de bajarla: para las largas y bajas, que si no se clavan en el suelo
    nail: 0, // lo que sobresalen las uñas por delante del tobillo; una pezuña no lo necesita
    toe: 14, flick: 30, // lo que inclina la pezuña al despegar y en el aire; una zarpa, que es más larga, menos
    rear: 58, // lo erguida que va en la ráfaga
};

module.exports = (m, character = {}) => {
    const c = Object.fromEntries(Object.entries(USUAL).map(([k, v]) => [k, v && v.constructor === Object ? { ...v, ...character[k] } : character[k] === undefined ? v : character[k]]));
    const legs = new Legs(m), SIDES = ['right', 'left'], has = new Set(m.bones.map(b => b.name)), S = c.size;
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones: Object.fromEntries(Object.entries(bones).filter(([b]) => has.has(b))) }; };
    const move = (...list) => keys(...list.map(([t, x, y, z, e]) => [t, x * S, y * S, z * S, e])); // desplazamientos, a su tamaño
    const lash = (...list) => keys(...list.map(([t, x, y, z, e]) => [t, x > 0 ? x * c.tailUp : x, y, z, e]));
    const tail = (length, amp, turns, lift) => chain('tail', m.bones.filter(b => /^tail_\d+$/.test(b.name)).length, length, amp, turns, lift);
    const mane = (length, amp, turns, lean) => ripple(c.mane, length, amp, turns, lean);

    // Alas recogidas a medias, en alto: la silueta de siempre. Todo parte de aquí y vuelve aquí.
    const { arm: WING, mid: MID, tip: TIP, shut: SHUT } = c.wings;

    // ── En reposo: respira, mira alrededor y mueve las orejas ────────────────
    {
        const L = c.idle.length, B = c.idle.breath, W = c.idle.look, at4 = (...list) => keys(...list.map(([t, ...v]) => [t * L / 4, ...v])), body = {
            body: { position: wave(L, [0, 0.3 * B, 0], { turns: 2 }) },
            chest: { rotation: wave(L, [0.7 * B, 0, 0], { turns: 2, phase: 0.1 }) },
        };
        const feet = {};
        for (const s of SIDES) for (const p of ['front', 'back']) Object.assign(feet, legs.solve(`${p}_${s}`, L, L / 16, body, () => ({ y: 0, z: 0 })));
        add('idle', L, true, {
            ...body, ...feet,
            neck: { rotation: wave(L, [1.8, 2.5 * W, 0], { second: [0.8, 0, 0] }) },
            neck_top: { rotation: wave(L, [1.4, 3 * W, 0], { phase: 0.1 }) },
            head: { rotation: wave(L, [2.2, 3 * W, 1.2], { phase: 0.2 }) },
            jaw: { rotation: wave(L, [0.8, 0, 0], { phase: 0.3 }) },
            right_ear: { rotation: at4([0, 0, 0, 0], [1.1, 0, 0, 0], [1.2, -18, 14, -8, 'easeOutQuad'], [1.34, 4, -4, 2, 'easeInOutSine'], [1.46, -14, 10, -6, 'easeInOutSine'], [1.7, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
            left_ear: { rotation: at4([0, 0, 0, 0], [2.7, 0, 0, 0], [2.82, -20, -16, 8, 'easeOutQuad'], [3.1, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
            ...both({
                right_wing: { rotation: wave(L, [0, 1.5, 3.2], { turns: 2, phase: 0.08, base: WING }) },
                right_wing_mid: { rotation: wave(L, [0, 2.4, 1], { turns: 2, phase: 0.16, base: MID }) },
                right_wing_tip: { rotation: wave(L, [0, 3.2, 1.5], { turns: 2, phase: 0.24, base: TIP }) },
                ...fan([[0, SHUT], [L / 4, SHUT + 0.07, 'easeInOutSine'], [L / 2, SHUT, 'easeInOutSine'], [L * 3 / 4, SHUT + 0.07, 'easeInOutSine'], [L, SHUT, 'easeInOutSine']]),
            }),
            ...tail(L, c.idle.tail, 1), ...mane(L, 4, 1),
        });
    }

    // ── Al paso: cuatro tiempos. Cada vuelta avanza lo que mide su paso ──────
    {
        const { length: L, part, stride, lift, off, low, bob, roll, sway, nod } = c.walk, body = {
            body: { position: wave(L, [0, bob, 0], { turns: 2, base: [0, -low, 0] }), rotation: wave(L, [0.8, 0, roll], { turns: 1 }) },
            chest: { rotation: wave(L, [0, 1.6 * sway, 0]) }, hips: { rotation: wave(L, [0, -2.2 * sway, 0], { phase: 0.1 }) },
        };
        const feet = {};
        for (const p in off) Object.assign(feet, legs.solve(p, L, L / 32, body, gait(L, part, stride, lift[p.startsWith('back') ? 1 : 0], off[p], { cannon: p.startsWith('back') ? 10 : 0, roll: c.toe, flick: c.flick, nail: c.nail })));
        add('walk', L, true, {
            ...body, ...feet,
            neck: { rotation: wave(L, [3.2 * nod, 0, 0], { turns: 2, phase: 0.2, base: [-4, 0, 0] }) },
            neck_top: { rotation: wave(L, [2 * nod, 0, 0], { turns: 2, phase: 0.35 }) },
            head: { rotation: wave(L, [-3 * nod, 0, 0], { turns: 2, phase: 0.25, base: [3, 0, 0] }) },
            ...both({
                right_wing: { rotation: wave(L, [0, 2, 4], { turns: 2, phase: 0.12, base: WING }) },
                right_wing_mid: { rotation: wave(L, [0, 3, 2], { turns: 2, phase: 0.22, base: MID }) },
                right_wing_tip: { rotation: wave(L, [0, 4, 3], { turns: 2, phase: 0.34, base: TIP }) },
                ...fan([[0, SHUT], [L, SHUT]]),
            }),
            ...tail(L, c.walk.tail, 1, -6), ...mane(L, 6, 2, -4),
        });
    }

    // ── Al galope: se encoge, se estira y hay un momento en el aire ──────────
    {
        const { length: L, part, stride, lift, off, low, bob, pitch, bend, reach } = c.run, body = {
            body: { position: wave(L, [0, bob, 0], { phase: 0.02, base: [0, -low, 0] }), rotation: wave(L, [pitch, 0, 0], { phase: 0.27, base: [-1, 0, 0] }) },
            chest: { rotation: wave(L, [4 * bend, 0, 0], { phase: 0.4 }) }, hips: { rotation: wave(L, [-9 * bend, 0, 0], { phase: 0.36, base: [2, 0, 0] }) },
        };
        const feet = {};
        for (const p in off) {
            const b = p.startsWith('back');
            Object.assign(feet, legs.solve(p, L, L / 32, body, gait(L, part, stride, lift[b ? 1 : 0], off[p], { mid: b ? reach : 0, flick: c.flick + 16, cannon: b ? 30 : 0, roll: c.toe, nail: c.nail })));
        }
        add('run', L, true, {
            ...body, ...feet,
            neck: { rotation: wave(L, [8, 0, 0], { phase: 0.45, base: [-16, 0, 0] }) },
            neck_top: { rotation: wave(L, [4, 0, 0], { phase: 0.55, base: [-4, 0, 0] }) },
            head: { rotation: wave(L, [-6, 0, 0], { phase: 0.5, base: [12, 0, 0] }) },
            right_ear: { rotation: keys([0, -28, 0, 0], [L, -28, 0, 0]) }, left_ear: { rotation: keys([0, -28, 0, 0], [L, -28, 0, 0]) },
            ...both({ // las alas, echadas hacia atrás y batiendo con el salto
                right_wing: { rotation: wave(L, [0, 6, 13], { phase: 0.1, base: [4, -52, 40] }) },
                right_wing_mid: { rotation: wave(L, [0, 7, 7], { phase: 0.24, base: [0, 20, 4] }) },
                right_wing_tip: { rotation: wave(L, [0, 8, 9], { phase: 0.38, base: [0, -44, -6] }) },
                ...fan([[0, 0.3], [L, 0.3]]),
            }),
            ...tail(L, c.run.tail, 1, -34), ...mane(L, 9, 1, 14),
        });
    }

    // ── Atacar: se levanta de manos, cae con las dos y se recoge ─────────────
    // Una pata de delante en el aire va por giros a mano; en cuanto pisa, la lleva el suelo.
    const airborne = (prefix, length, step, body, ground, air) => {
        const planted = legs.solve(prefix, length, step, body, ground, false);
        const out = {};
        for (const b in planted) {
            out[b] = { rotation: thin(planted[b].rotation.map(([t, v]) => {
                const k = air.weight(t), pose = air.bones[b.slice(prefix.length + 1)];
                return [t, mix(v, at(pose, t), k).map(n => Math.round(n * 100) / 100), 'smooth'];
            })) };
        }
        return out;
    };
    {
        const L = 1.0, HIT = 0.42, body = {
            body: {
                position: move([0, 0, 0, 0], [0.1, 0, -1.6, 1.5, 'easeOutQuad'], [0.3, 0, 7.2, 4.5, 'easeInOutCubic'], [0.34, 0, 7.4, 4.4], [HIT, 0, -1.6, -5, 'easeInQuad'], [0.52, 0, -2.6, -5, 'easeOutQuad'], [0.8, 0, 0.3, -0.6, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.1, -5, 0, 0, 'easeOutQuad'], [0.3, 44, 0, 0, 'easeInOutCubic'], [0.34, 46, 0, 0], [HIT, -7, 0, 0, 'easeInQuad'], [0.52, -9, 0, 0, 'easeOutQuad'], [0.8, 1.5, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            },
            hips: { rotation: keys([0, 0, 0, 0], [0.3, -12, 0, 0, 'easeInOutSine'], [HIT, 5, 0, 0, 'easeInQuad'], [0.8, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            chest: { rotation: keys([0, 0, 0, 0], [0.3, 8, 0, 0, 'easeInOutSine'], [HIT, -6, 0, 0, 'easeInQuad'], [0.8, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        };
        const up = t => ramp(t, 0.08, 0.2) * (1 - ramp(t, 0.34, HIT)), feet = {};
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, legs.solve('back_' + s, L, 0.02, body, () => ({ y: 0, z: 0 })));
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, t => ({ y: 0, z: -7 * ramp(t, 0.2, HIT) * (1 - ramp(t, 0.6, 0.86)) - (i ? 1.2 : 0), toe: 0 }), {
                weight: up,
                bones: {
                    leg: keys([0, 0, 0, 0], [0.22, 58 - i * 14, 0, 0, 'easeOutQuad'], [0.34, 74 - i * 10, 0, 0], [HIT, 40, 0, 0]),
                    shin: keys([0, 0, 0, 0], [0.22, -96 + i * 14, 0, 0, 'easeOutQuad'], [0.34, -78, 0, 0], [HIT, -8, 0, 0]),
                    hoof: keys([0, 0, 0, 0], [0.22, -40, 0, 0, 'easeOutQuad'], [0.34, -24, 0, 0], [HIT, 0, 0, 0]),
                },
            }));
        }
        add('attack', L, false, {
            ...body, ...feet,
            neck: { rotation: keys([0, 0, 0, 0], [0.1, -8, 0, 0, 'easeOutQuad'], [0.3, 16, 0, 0, 'easeInOutSine'], [HIT + 0.02, -24, 0, 0, 'easeInQuad'], [0.56, -18, 0, 0, 'easeOutQuad'], [0.82, 3, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.3, -30, 0, 0, 'easeInOutSine'], [HIT + 0.02, 6, 0, 0, 'easeInQuad'], [0.6, 10, 0, 0], [0.86, -2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            jaw: { rotation: keys([0, 0, 0, 0], [0.26, -20, 0, 0, 'easeOutQuad'], [0.46, -14, 0, 0], [0.7, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            right_ear: { rotation: keys([0, 0, 0, 0], [0.2, -30, 0, 0, 'easeOutQuad'], [0.6, -30, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            left_ear: { rotation: keys([0, 0, 0, 0], [0.2, -30, 0, 0, 'easeOutQuad'], [0.6, -30, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            ...both({ // se abren del todo al levantarse: es lo que avisa del golpe
                right_wing: { rotation: keys([0, ...WING], [0.28, 8, -8, 52, 'easeOutCubic'], [0.34, 8, -4, 56], [HIT + 0.02, -18, 10, -16, 'easeInQuad'], [0.56, -14, 0, -10, 'easeOutQuad'], [L, ...WING, 'easeInOutSine']) },
                right_wing_mid: { rotation: keys([0, ...MID], [0.3, 0, 6, 10, 'easeOutCubic'], [HIT + 0.05, 0, 4, -14, 'easeInQuad'], [0.6, 0, 4, -8, 'easeOutQuad'], [L, ...MID, 'easeInOutSine']) },
                right_wing_tip: { rotation: keys([0, ...TIP], [0.32, 0, 4, 12, 'easeOutCubic'], [HIT + 0.08, 0, 0, -20, 'easeInQuad'], [0.64, 0, -8, -8, 'easeOutQuad'], [L, ...TIP, 'easeInOutSine']) },
                ...fan([[0, SHUT], [0.3, 1, 'easeOutCubic'], [0.6, 0.9], [L, SHUT, 'easeInOutSine']]),
            }),
            tail_1: { rotation: lash([0, 0, 0, 0], [0.3, 28, 0, 0, 'easeInOutSine'], [0.5, -38, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_2: { rotation: lash([0, 0, 0, 0], [0.34, 14, 0, 0, 'easeInOutSine'], [0.56, -24, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_3: { rotation: lash([0, 0, 0, 0], [0.38, 12, 0, 0, 'easeInOutSine'], [0.62, -26, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            mane_1: { rotation: keys([0, 0, 0, 0], [0.3, 10, 0, 0, 'easeInOutSine'], [0.5, -20, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            mane_2: { rotation: keys([0, 0, 0, 0], [0.32, 12, 0, 0, 'easeInOutSine'], [0.52, -24, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── Lanzar: se cierra sobre sí mismo y se abre de golpe ──────────────────
    {
        const L = 1.4, OPEN = 0.62, body = {
            body: { position: move([0, 0, 0, 0], [0.4, 0, -2.4, 1.4, 'easeInOutSine'], [0.48, 0, -2.6, 1.5], [OPEN, 0, 1.4, -0.6, 'easeOutBack'], [0.95, 0, 1, -0.4], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.4, -7, 0, 0, 'easeInOutSine'], [0.48, -7.5, 0, 0], [OPEN, 13, 0, 0, 'easeOutBack'], [0.95, 11, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const feet = {}, up = t => ramp(t, 0.48, 0.56) * (1 - ramp(t, 0.98, 1.16));
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, legs.solve('back_' + s, L, 0.02, body, () => ({ y: 0, z: 0 })));
            if (i) Object.assign(feet, legs.solve('front_' + s, L, 0.02, body, () => ({ y: 0, z: 0 })));
            else Object.assign(feet, airborne('front_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: up, bones: { leg: keys([0, 52, 0, 0]), shin: keys([0, -88, 0, 0]), hoof: keys([0, -c.flick, 0, 0]) } }));
        }
        add('cast', L, false, {
            ...body, ...feet,
            neck: { rotation: keys([0, 0, 0, 0], [0.4, -26, 0, 0, 'easeInOutSine'], [0.48, -28, 0, 0], [OPEN + 0.04, 18, 0, 0, 'easeOutBack'], [0.98, 15, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            neck_top: { rotation: keys([0, 0, 0, 0], [0.4, -20, 0, 0, 'easeInOutSine'], [OPEN + 0.06, 10, 0, 0, 'easeOutBack'], [0.98, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.4, -24, 0, 0, 'easeInOutSine'], [OPEN + 0.08, 8, 0, 0, 'easeOutBack'], [0.98, 6, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            jaw: { rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [OPEN + 0.04, -22, 0, 0, 'easeOutQuad'], [0.95, -14, 0, 0], [1.2, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...both({
                right_wing: { rotation: keys([0, ...WING], [0.36, 78, 34, 14, 'easeInOutSine'], [0.48, 82, 40, 13], [OPEN, 0, -10, 50, 'easeOutBack'], [0.95, 0, -8, 44], [L, ...WING, 'easeInOutSine']) },
                right_wing_mid: { rotation: keys([0, ...MID], [0.38, 0, 0, -58, 'easeInOutSine'], [0.48, 0, 0, -64], [OPEN + 0.04, 0, 0, 8, 'easeOutBack'], [0.98, 0, 0, 6], [L, ...MID, 'easeInOutSine']) },
                right_wing_tip: { rotation: keys([0, ...TIP], [0.4, 0, 0, -44, 'easeInOutSine'], [0.5, 0, 0, -50], [OPEN + 0.08, 0, 4, 8, 'easeOutBack'], [1, 0, 2, 4], [L, ...TIP, 'easeInOutSine']) },
                ...fan([[0, SHUT], [0.4, 0.3, 'easeInOutSine'], [OPEN + 0.04, 1, 'easeOutBack'], [1, 0.95], [L, SHUT, 'easeInOutSine']]),
            }),
            tail_1: { rotation: lash([0, 0, 0, 0], [0.45, 24, 0, 0, 'easeInOutSine'], [OPEN + 0.08, -40, 0, 0, 'easeOutBack'], [1, -30, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_3: { rotation: lash([0, 0, 0, 0], [0.48, 16, 0, 0, 'easeInOutSine'], [OPEN + 0.14, -34, 0, 0, 'easeOutBack'], [1, -20, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            mane_1: { rotation: keys([0, 0, 0, 0], [OPEN, -14, 0, 0, 'easeInOutSine'], [0.9, 12, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            mane_2: { rotation: keys([0, 0, 0, 0], [OPEN + 0.04, -18, 0, 0, 'easeInOutSine'], [0.94, 14, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── La ráfaga: sale, coge impulso (rush_wind, medio segundo) y pega con las dos manos segundo y medio ──
    // Va en el aire, erguido: detrás está quien se ha fundido con él.
    const REAR = c.rear, hind = both({
        back_right_leg: { rotation: keys([0, -46, 0, -5]) }, back_right_shin: { rotation: keys([0, 34, 0, 0]) },
        back_right_foot: { rotation: keys([0, -38, 0, 0]) }, back_right_hoof: { rotation: keys([0, -34, 0, 0]) },
    });
    const GUARD = { leg: [26, 0, 4], shin: [-118, 0, 0], hoof: [-30, 0, 0] }, JAB = { leg: [46, 4, 2], shin: [-4, 0, 0], hoof: [28, 0, 0] };
    {
        const L = 0.5, arm = s => ({
            [`front_${s}_leg`]: { rotation: keys([0, 0, 0, 0], [0.4, GUARD.leg[0] - 26, 0, 0, 'easeOutCubic'], [L, GUARD.leg[0] - 30, 0, 0]) },
            [`front_${s}_shin`]: { rotation: keys([0, -20, 0, 0], [0.4, GUARD.shin[0], 0, 0, 'easeOutCubic'], [L, GUARD.shin[0] - 4, 0, 0]) },
            [`front_${s}_hoof`]: { rotation: keys([0, 0, 0, 0], [0.4, ...GUARD.hoof, 'easeOutCubic']) },
        });
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: move([0, 0, 2, 22], [0.3, 0, 5, 0, 'easeOutCubic'], [L, 0, 5, 3, 'easeInOutSine']) },
            body: { rotation: keys([0, 20, 0, 0], [0.34, REAR + 10, 0, 0, 'easeOutCubic'], [L, REAR + 12, 0, 0]) },
            neck: { rotation: keys([0, -30, 0, 0], [0.4, -18, 0, 0, 'easeOutCubic']) }, neck_top: { rotation: keys([0, -16, 0, 0], [0.4, -12, 0, 0]) }, head: { rotation: keys([0, -10, 0, 0], [0.4, -26, 0, 0, 'easeOutCubic']) },
            ...hind, ...arm('right'), ...arm('left'),
            ...both({
                right_wing: { rotation: keys([0, 0, -60, 20], [0.34, -10, -20, 46, 'easeOutBack'], [L, -10, -22, 50]) },
                right_wing_mid: { rotation: keys([0, 0, 40, 0], [0.4, 0, 6, 12, 'easeOutBack']) }, right_wing_tip: { rotation: keys([0, 0, -70, 0], [0.44, 0, 0, 14, 'easeOutBack']) },
                ...fan([[0, 0], [0.4, 1, 'easeOutBack']]),
            }),
            tail_1: { rotation: lash([0, 0, 0, 0], [L, 26, 0, 0, 'easeInOutSine']) }, tail_2: { rotation: lash([0, 0, 0, 0], [L, 10, 0, 0, 'easeInOutSine']) },
        });
    }
    {
        // Un golpe cada 0,15 s, uno con cada mano; el último, con las dos.
        const L = 1.5, BEAT = 0.15, tracks = {};
        for (const [i, s] of SIDES.entries()) {
            const t = { leg: [], shin: [], hoof: [] }, y = i ? -1 : 1;
            const put = (time, pose, e) => { for (const k in t) t[k].push([Math.round(time * 1000) / 1000, [pose[k][0] - (k === 'leg' ? 26 : 0), pose[k][1] * y, pose[k][2] * y], e]); };
            put(0, GUARD);
            for (let b = i; b < 8; b += 2) { // cada uno, un poco a un lado o más alto que el anterior
                const h = b * BEAT, jab = { ...JAB, leg: [JAB.leg[0] + [0, 12, -8, 6][b >> 1], [-3, 8, 0, 5][b >> 1], 0] };
                if (h > 0) put(h, GUARD, 'easeOutQuad');
                put(h + 0.06, jab, 'easeInQuad');
                put(h + 0.09, jab);
                put(h + 0.2, GUARD, 'easeOutQuad');
            }
            put(1.34, { leg: [2, 0, 6], shin: [-124, 0, 0], hoof: [-34, 0, 0] }, 'easeInOutSine');
            put(1.42, { leg: [52, -4, 0], shin: [0, 0, 0], hoof: [30, 0, 0] }, 'easeInCubic');
            put(L, { leg: [50, -4, 0], shin: [-3, 0, 0], hoof: [28, 0, 0] });
            for (const k in t) tracks[`front_${s}_${k}`] = { rotation: t[k].filter((v, n, a) => !n || v[0] > a[n - 1][0]) };
        }
        const twist = []; // el pecho acompaña a cada mano
        for (let b = 0; b < 8; b++) twist.push([b * BEAT, [0, b % 2 ? 7 : -7, 0], 'easeInOutSine'], [Math.round((b * BEAT + 0.07) * 1000) / 1000, [-5, b % 2 ? -12 : 12, 0], 'easeInQuad']);
        twist.push([1.34, [12, 0, 0], 'easeInOutSine'], [1.42, [-14, 0, 0], 'easeInCubic'], [L, [-12, 0, 0]]);
        add('rush', L, 'hold', {
            root: { position: move([0, 0, 5, 3], [0.06, 0, 5, -3, 'easeInQuad'], [1.2, 0, 5.5, -4], [1.34, 0, 6, 4, 'easeInOutSine'], [1.42, 0, 4.5, -11, 'easeInCubic'], [L, 0, 4.5, -10]) },
            body: { rotation: keys([0, REAR + 12, 0, 0], [0.06, REAR, 0, 0, 'easeInQuad'], [1.2, REAR, 0, 0], [1.34, REAR + 16, 0, 0, 'easeInOutSine'], [1.42, REAR - 16, 0, 0, 'easeInCubic'], [L, REAR - 14, 0, 0]) },
            chest: { rotation: twist },
            neck: { rotation: keys([0, -18, 0, 0], [1.2, -20, 0, 0], [1.34, -8, 0, 0, 'easeInOutSine'], [1.42, -34, 0, 0, 'easeInCubic'], [L, -32, 0, 0]) }, neck_top: { rotation: keys([0, -12, 0, 0]) },
            head: { rotation: wave(1.5, [4, 0, 0], { turns: 5, base: [-24, 0, 0] }) }, jaw: { rotation: keys([0, -14, 0, 0]) },
            ...hind, ...tracks,
            ...both({
                right_wing: { rotation: wave(1.5, [0, 8, 26], { turns: 5, base: [-10, -18, 30] }) },
                right_wing_mid: { rotation: wave(1.5, [0, 4, 14], { turns: 5, phase: 0.12, base: [0, 6, 6] }) },
                right_wing_tip: { rotation: wave(1.5, [0, 4, 18], { turns: 5, phase: 0.24, base: [0, 0, 4] }) },
                ...fan([[0, 1], [1.5, 1]]),
            }),
            ...tail(1.5, 8, 5, 26), ...mane(1.5, 7, 5, 6),
        });
    }

    // ── Fundirse: se levanta entero, coge impulso y se mete en tu espalda ────
    // Empieza dos bloques por detrás: los 34 píxeles que salta son los de FusedLooks, midan lo que midan sus patas. En el segundo 1 ya no queda bestia: siguen las piezas de <id>_fusion.
    {
        const L = 2, IN = 1.0, body = {
            body: { position: move([0, 0, 0, 0], [0.42, 0, 7.4, 4.6, 'easeOutCubic'], [0.52, 0, 7.4, 4.6], [0.7, 0, -3.4, 2, 'easeInOutCubic'], [0.78, 0, -3, 1], [IN, 0, 6, 0, 'easeInQuad'], [L, 0, 6, 0]),
                rotation: keys([0, 0, 0, 0], [0.42, 46, 0, 0, 'easeOutCubic'], [0.52, 47, 0, 0], [0.7, -8, 0, 0, 'easeInOutCubic'], [0.78, -6, 0, 0], [IN, 30, 0, 0, 'easeOutQuad'], [L, 30, 0, 0]) },
        };
        const feet = {}, up = t => t < 0.6 ? ramp(t, 0.06, 0.24) * (1 - ramp(t, 0.54, 0.68)) : ramp(t, 0.78, 0.86);
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: t => ramp(t, 0.8, 0.88), bones: { leg: keys([0, -40, 0, 0]), shin: keys([0, 20, 0, 0]), foot: keys([0, -24, 0, 0]), hoof: keys([0, -30, 0, 0]) } }));
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: up, bones: { leg: keys([0, 60 - i * 16, 0, 0], [0.6, 74 - i * 8, 0, 0], [0.9, 70, 0, 0]), shin: keys([0, -92 + i * 18, 0, 0], [0.7, -90, 0, 0], [0.9, -30, 0, 0]), hoof: keys([0, -34, 0, 0]) } }));
        }
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.76, 0, 0, 0], [IN, 0, 10, -34, 'easeInQuad'], [L, 0, 10, -34]), scale: keys([0, 1, 1, 1], [0.8, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            ...body, ...feet,
            neck: { rotation: keys([0, 0, 0, 0], [0.42, 14, 0, 0, 'easeOutCubic'], [0.72, -22, 0, 0, 'easeInOutSine'], [IN, -34, 0, 0, 'easeInQuad'], [L, -34, 0, 0]) },
            head: { rotation: keys([0, 0, 0, 0], [0.42, -22, 0, 0, 'easeOutCubic'], [0.72, 4, 0, 0, 'easeInOutSine'], [L, 4, 0, 0]) },
            jaw: { rotation: keys([0, 0, 0, 0], [0.36, -20, 0, 0, 'easeOutQuad'], [0.7, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...both({
                right_wing: { rotation: keys([0, ...WING], [0.42, 0, -6, 54, 'easeOutBack'], [0.54, 0, -4, 56], [0.72, 0, -20, 74, 'easeInOutSine'], [0.88, 0, -50, 0, 'easeInCubic'], [IN, 0, -76, 6, 'easeOutQuad'], [L, 0, -76, 6]) },
                right_wing_mid: { rotation: keys([0, ...MID], [0.46, 0, 2, 10, 'easeOutBack'], [0.74, 0, 10, 18, 'easeInOutSine'], [0.9, 0, 0, -16, 'easeInCubic'], [L, 0, 0, 0]) },
                right_wing_tip: { rotation: keys([0, ...TIP], [0.5, 0, 6, 12, 'easeOutBack'], [0.76, 0, 0, 18, 'easeInOutSine'], [0.92, 0, -10, -20, 'easeInCubic'], [L, 0, -20, 0]) },
                ...fan([[0, SHUT], [0.48, 1, 'easeOutBack'], [0.8, 1], [IN, 0, 'easeInCubic'], [L, 0]]),
            }),
            tail_1: { rotation: lash([0, 0, 0, 0], [0.42, 28, 0, 0, 'easeInOutSine'], [0.74, -10, 0, 0, 'easeInOutSine'], [IN, 10, 0, 0, 'easeInOutSine'], [L, 10, 0, 0]) },
            tail_3: { rotation: lash([0, 0, 0, 0], [0.48, 14, 0, 0, 'easeInOutSine'], [0.8, -26, 0, 0, 'easeInOutSine'], [L, -26, 0, 0]) },
        });
    }
    // Con lo que cada una escribe lo suyo.
    return { legs, add, move, tail, mane, airborne, animations: m.animations };
};
module.exports.gait = gait; // la pisada, suelta: también anda con ella lo que va a dos patas
