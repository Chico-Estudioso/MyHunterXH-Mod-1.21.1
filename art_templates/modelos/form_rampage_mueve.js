// Cómo se mueve Rampage. Va encorvado, con la cabeza por delante, y los mollogones no paran ni cuando él está quieto. Andando se apoya en dos de ellos, como en muletas; corriendo le llevan cuatro, en
// diagonal, y él va colgado en medio, con las piernas de ayuda: ahí es la araña que parecía de lejos. Los tiempos de los golpes son los de race/form/kit/Rampage.
//
// Se dibuja a la mitad: 32 píxeles son un bloque. GAIT, los bloques que avanza en cada vuelta: a otro paso se acelera o se frena la animación, y ni los pies ni las garras patinan.
'use strict';
const jefe = require('./jefe'), { more } = jefe, IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack';
const GAIT = { walk: 1.75, run: 3.75, climb: 3.2 };
const STAND = {
    root: [0, -5, 0], right: [0, 0, 4], left: [0, 0, -6], body: [-10, 0, 0], chest: [-20, 4, 0], head: [30, -4, 0], jaw: [-5, 0, 0],
    right_arm: [40, 0, 20], left_arm: [34, 0, -24], right_forearm: [22, 0, -12], left_forearm: [30, 0, 14], right_hand: [-8, 0, 0], left_hand: [-10, 0, 0],
};
const PLACES = ['root', 'right', 'left'];

module.exports = (m, { rest, len, tips }) => {
    // Cada mollogón, su compás: ninguno acaba a la vez que otro
    const WAVE = [[1, 0, 8, 10], [1, 0.37, 7, 11], [2, 0.62, 6, 8], [1, 0.81, 9, 9], [2, 0.2, 7, 10], [2, 0.55, 8, 8]];
    const A = require('./garfios_mueve')(m, Object.fromEntries(rest.map((r, i) => ['limb_' + (i + 1), { rest: r, len: len[i], tip: tips[i], wave: { turns: WAVE[i][0], phase: WAVE[i][1], up: WAVE[i][2], side: WAVE[i][3] } }])),
        { stand: Object.fromEntries(Object.entries(STAND).filter(([b]) => !PLACES.includes(b))) });
    let limbs = {};
    const J = jefe.of(m, { rest: STAND, stance: { wide: 7, toes: 14 }, dress: (out, times, o) => { A.dress(out, times, o, limbs); if (!limbs.air) jefe.handsUp(m, out, times, { tips: [[12, 4.6, -7], [12, 4.6, 2]] }); } });
    const go = (name, length, loop, moves, ...list) => { limbs = moves; J.go(m, name, length, loop, ...list); limbs = {}; };
    const P = p => more(STAND, p), both = (n, f) => { const k = n === 'right' ? 1 : -1; return f(k); };
    const arms = (r, l, rf = [22, 0, -12], lf = [30, 0, 14]) => ({ right_arm: r, left_arm: l, right_forearm: rf, left_forearm: lf });

    // Quieto: respira con todo el cuerpo, y cada tanto la cabeza se le va de golpe hacia un lado, como si algo le hubiera hecho ruido
    const IN_ = P({ root: [0, -4.2, 0.4], body: [-8, 0, 0], chest: [-15, 5, 0], head: [25, -5, 0], jaw: [-8, 0, 0], ...arms([36, 0, 23], [30, 0, -27], [26, 0, -12], [34, 0, 14]) });
    const SNAP = { head: [26, 20, 17], chest: [-20, 7, 0], jaw: [-16, 0, 0] };
    go('idle', 4, true, {}, [0, {}], [1, IN_, IO], [2, P({ root: [0.8, -5.2, 0] }), IO], [2.3, P({ root: [0.8, -5, 0] }), IO], [2.38, P({ root: [0.8, -5, 0], ...SNAP }), OUT], [2.5, P({ root: [0.8, -5, 0], ...SNAP, head: [27, 17, 13], jaw: [-4, 0, 0] })], [2.62, P({ root: [0.8, -4.8, 0], ...SNAP, head: [25, 19, 16], jaw: [-13, 0, 0] })],
        [3, P({ ...IN_, head: [22, 16, 14] }), IO], [3.1, P({ ...IN_, head: [27, -6, -3] }), OUT], [4, {}, IO]);

    // Andar: dos pasos, con los mollogones de en medio de muletas, cada uno con el pie contrario
    const plant = (x, near, far, W, on, shift, lift, out = 10, ground = 0.5) => t => { // la garra clavada se va hacia atrás lo que avanza el cuerpo; por el aire, vuelve hacia delante en arco
        const u = (t / W + shift) % 1, k = x > 0 ? 1 : -1;
        if (u < on) return { to: [x, ground, near + (far - near) * u / on] };
        const v = (u - on) / (1 - on), e = (1 - Math.cos(Math.PI * v)) / 2;
        return { to: [x + k * out * Math.sin(Math.PI * v), ground + lift * Math.sin(Math.PI * v), far + (near - far) * e] };
    };
    {
        const W = 0.7, on = 0.5, reach = GAIT.walk * 32 * on / 2, Q = (r, x, y) => P({ root: [x, r, 0], chest: [-20, y, x * 1.6], head: [30, -y, -x] }), swing = (a, b) => arms([40 + a, 0, 20], [34 + b, 0, -24]);
        limbs = { limb_3: plant(50, -reach + 4, reach + 4, W, on, 0.5, 12), limb_4: plant(-50, -reach + 4, reach + 4, W, on, 0, 12) };
        const body = J.tracks([[0, { ...Q(-6.4, -0.8, 9), ...swing(-14, 14) }], [W / 4, { ...Q(-4.6, -1.2, 0) }, IO], [W / 2, { ...Q(-6.4, 0.8, -9), ...swing(14, -14) }, IO], [W * 3 / 4, { ...Q(-4.6, 1.2, 0) }, IO], [W, { ...Q(-6.4, -0.8, 9), ...swing(-14, 14) }, IO]]);
        J.act(m, 'walk', W, true, { ...body, right: J.step(W, reach, 0, { lift: 5, on }), left: J.step(W, reach, 0.5, { lift: 5, on }) });
    }

    // Correr: cuatro garras en diagonal, y él, tumbado hacia delante
    {
        const W = 0.6, on = 0.42, far = GAIT.run * 32 * on, legs = 0.2, reach = GAIT.run * 32 * legs / 2;
        const LOW = (y, x, t) => P({ root: [x, y, -2], body: [-22, 0, 0], chest: [-26, t, x * 2], head: [50, -t, -x], jaw: [-14, 0, 0], ...arms([-26 + t * 1.6, 0, 26], [-30 - t * 1.6, 0, -30], [30, 0, -8], [34, 0, 8]) });
        limbs = {
            limb_1: plant(44, -66, -66 + far, W, on, 0, 22, 12), limb_4: plant(-52, -22, -22 + far, W, on, 0, 18, 8), limb_2: plant(-44, -66, -66 + far, W, on, 0.5, 22, 12), limb_3: plant(52, -22, -22 + far, W, on, 0.5, 18, 8),
            limb_5: [[0, [[30, 40], [50, 50], [40, 70], [0, 100], [-40, 130]]]], limb_6: [[0, [[34, -36], [54, -50], [36, -76], [-6, -104], [-46, -136]]]],
        };
        J.act(m, 'run', W, true, { ...J.tracks([[0, LOW(-8, 0.8, 5)], [W * 0.21, LOW(-5, 1, 0), IO], [W / 2, LOW(-8, -0.8, -5), IO], [W * 0.71, LOW(-5, -1, 0), IO], [W, LOW(-8, 0.8, 5), IO]]), right: J.step(W, reach, 0.5, { lift: 9, on: legs }), left: J.step(W, reach, 0, { lift: 9, on: legs }) });
        limbs = {};
    }

    // Trepar: pegado a la pared, que le queda a 14 píxeles. Se agarra con dos garras mientras suben las otras dos, y las manos y los pies empujan
    {
        const W = 0.8, on = 0.5, slide = GAIT.climb * 32 * on, WALL = -14.5;
        const hold = (x, top, shift) => t => {
            const u = (t / W + shift) % 1, k = x > 0 ? 1 : -1, v = (u - on) / (1 - on), e = (1 - Math.cos(Math.PI * v)) / 2;
            return { to: u < on ? [x, top - slide * u / on, WALL] : [x + k * 6 * Math.sin(Math.PI * v), top - slide + slide * e, WALL + 16 * Math.sin(Math.PI * v)], bulge: [k, 0.35, 0.9] };
        };
        const UP = (y, x, t, up) => P({ root: [x, y, 9], body: [2, 0, x * 2], chest: [-4, t, 0], head: [26, -t, -x * 2], jaw: [-9, 0, 0], ...arms([104 + up * 22, 0, 44], [104 - up * 22, 0, -44], [30 - up * 20, 0, -10], [30 + up * 20, 0, 10]), right_hand: [40, 0, 0], left_hand: [40, 0, 0] });
        limbs = { limb_1: hold(30, 98, 0), limb_2: hold(-30, 98, 0.5), limb_3: hold(44, 62, 0.5), limb_4: hold(-44, 62, 0), limb_5: [[0, [[-40, 40], [-50, 60], [-50, 100], [-30, 140], [-10, 160]]]], limb_6: [[0, [[-36, -36], [-50, -60], [-54, -100], [-34, -140], [-6, -160]]]], air: true };
        const foot = s => J.pos(...[0, 0.25, 0.5, 0.75, 1].map(u => { const v = 0.5 + 0.5 * Math.cos(2 * Math.PI * (u + s)); return [u * W, 34, 5 + 9 * v, -7, IO]; }));
        J.act(m, 'climb', W, true, { ...J.tracks([[0, UP(-3, -1, 6, 1)], [W / 4, UP(-1, 0, 0, 0), IO], [W / 2, UP(-3, 1, -6, -1), IO], [W * 3 / 4, UP(-1, 0, 0, 0), IO], [W, UP(-3, -1, 6, 1), IO]]), right: foot(0), left: foot(0.5) });
        limbs = {};
    }

    // ── Los golpes ───────────────────────────────────────────────────────────
    const SCORPION = [[46, 60], [74, 76], [52, 140], [8, 168], [-34, 178]], L = A.mirror;
    // El clic: un mollogón cae a 0,25 y el del otro lado, a 0,4. Vuelve a pegar a los 0,55
    {
        const AHEAD = [-5, 34, -140], OTHER = [5, 32, -140], SKY = { bulge: [0.3, 1, 0] }, SKYL = { bulge: [-0.3, 1, 0] };
        go('claws', 0.62, false, {
            limb_1: [[0, null], [0.13, SCORPION, OUT], [0.25, { to: AHEAD, ...SKY }, IN], [0.3, { to: [-9, 26, -134], ...SKY }, OUT], [0.62, null, IO]], limb_2: [[0, null], [0.27, L(SCORPION), IO], [0.4, { to: OTHER, ...SKYL }, IN], [0.45, { to: [9, 24, -134], ...SKYL }, OUT], [0.62, null, IO]], calm: [[0, 1], [0.1, 0.3], [0.45, 0.3], [0.62, 1]],
        }, [0, {}], [0.13, P({ root: [0.5, -7, 3], body: [-4, 0, 0], chest: [-12, -16, 0], head: [22, 14, 0], ...arms([20, 0, 34], [40, 0, -24]) }), OUT], [0.25, P({ root: [-0.5, -9, -9], left: [0, 0, -12], body: [-20, 6, 0], chest: [-26, 18, 0], head: [42, -18, 0], jaw: [-22, 0, 0], ...arms([-22, 0, 34], [62, 0, -38], [40, 0, -10], [58, 0, 14]) }), IN],
            [0.4, P({ root: [0.5, -9, -9], left: [0, 0, -12], body: [-20, -6, 0], chest: [-26, -20, 0], head: [42, 20, 0], jaw: [-26, 0, 0], ...arms([62, 0, 38], [-22, 0, -34], [56, 0, -12], [40, 0, 10]) }), IN], [0.46, P({ root: [0.5, -9, -8], left: [0, 0, -12], body: [-20, -6, 0], chest: [-27, -18, 0], head: [42, 18, 0], jaw: [-16, 0, 0], ...arms([62, 0, 38], [-16, 0, -34], [56, 0, -12], [40, 0, 10]) }), OUT], [0.62, {}, IO]);
    }

    // Agarrar: el primer mollogón coge a 0,3, se lo trae delante de la cara y ahí lo tiene. HELD es donde el juego sujeta a quien coge
    const HELD = [0, 54, -60], KEEP = { to: HELD, bulge: [0.9, 0.8, 0.3] }, GLOAT = P({ root: [0, -4, 1], body: [-6, 0, 0], chest: [-14, 8, 0], head: [22, -6, 8], jaw: [-20, 0, 0], ...arms([66, 0, 34], [60, 0, -38], [54, 0, -20], [60, 0, 20]) });
    go('grab', 1.8, false, {
        limb_1: [[0, null], [0.16, SCORPION, OUT], [0.3, { to: [-3, 40, -142], bulge: [0.3, 1, 0] }, IN], [0.36, { to: [-3, 40, -140], bulge: [0.3, 1, 0] }], [0.56, KEEP, IO], [1.5, KEEP], [1.8, null, IO]],
        limb_2: [[0, null], [0.56, L([[50, 62], [66, 90], [30, 140], [-10, 168], [-44, 176]]), IO], [1.5, L([[50, 62], [66, 90], [30, 140], [-10, 168], [-44, 176]])], [1.8, null, IO]], calm: [[0, 1], [0.16, 0.4], [0.56, 0.7], [1.8, 1]],
    }, [0, {}], [0.16, P({ root: [0, -7, 3], body: [-2, 0, 0], chest: [-12, -18, 0], head: [22, 16, 0] }), OUT], [0.3, P({ root: [0, -9, -9], left: [0, 0, -12], body: [-20, 6, 0], chest: [-24, 20, 0], head: [42, -20, 0], jaw: [-18, 0, 0], ...arms([-24, 0, 36], [64, 0, -38], [40, 0, -10], [60, 0, 14]) }), IN],
        [0.36, P({ root: [0, -9, -8], left: [0, 0, -12], body: [-20, 6, 0], chest: [-24, 20, 0], head: [42, -20, 0], jaw: [-12, 0, 0], ...arms([-20, 0, 36], [64, 0, -38], [42, 0, -10], [60, 0, 14]) })], [0.56, GLOAT, IO], [0.8, more(GLOAT, { head: [26, -2, 15], jaw: [-8, 0, 0] }), IO], [1.1, more(GLOAT, { head: [20, -8, 4], jaw: [-24, 0, 0] }), IO], [1.5, GLOAT, IO], [1.8, {}, IO]);
    // Lanzar: sale de tenerlo cogido y lo suelta nada más empezar, con todo el cuerpo detrás
    go('throw', 0.7, false, {
        limb_1: [[0, KEEP], [0.1, { to: [-4, 62, -136], bulge: [0.2, 1, 0] }, OUT], [0.2, { to: [-16, 20, -128], bulge: [0.2, 1, 0] }, OUT], [0.34, [[10, 110], [14, 150], [-10, 176], [-30, 184], [-50, 186]], OUT], [0.7, null, IO]],
        limb_2: [[0, L([[50, 62], [66, 90], [30, 140], [-10, 168], [-44, 176]])], [0.16, L([[40, 40], [50, 50], [40, 66], [10, 90], [-20, 110]]), OUT], [0.7, null, IO]], calm: [[0, 0.5], [0.1, 0.2], [0.34, 0.4], [0.7, 1]],
    }, [0, GLOAT], [0.1, P({ root: [0, -9, -9], left: [0, 0, -13], body: [-22, 8, 0], chest: [-28, 22, 0], head: [46, -22, 0], jaw: [-34, 0, 0], ...arms([-20, 0, 36], [-16, 0, -40]) }), OUT], [0.24, P({ root: [0, -9, -9], left: [0, 0, -13], body: [-24, 8, 0], chest: [-30, 24, 0], head: [50, -24, 0], jaw: [-30, 0, 0], ...arms([-26, 0, 32], [-22, 0, -36]) }), OUT], [0.7, {}, IO]);

    // Engancharse: los dos de arriba salen disparados hacia donde mira, a 0,2 agarran, y el cuerpo se va detrás
    go('hook', 0.4, false, {
        limb_1: [[0, null], [0.08, SCORPION, OUT], [0.2, { to: [10, 78, -138], bulge: [0.6, 0.6, 0] }, IN], [0.3, { to: [10, 78, -128], bulge: [0.6, 0.6, 0] }], [0.4, null, IO]], limb_2: [[0, null], [0.08, L(SCORPION), OUT], [0.2, { to: [-10, 74, -138], bulge: [-0.6, 0.6, 0] }, IN], [0.3, { to: [-10, 74, -128], bulge: [-0.6, 0.6, 0] }], [0.4, null, IO]],
        limb_5: [[0, null], [0.2, [[-20, 20], [-24, 24], [-20, 24], [-10, 20], [0, 16]], OUT], [0.4, null, IO]], limb_6: [[0, null], [0.2, L([[-20, 20], [-24, 24], [-20, 24], [-10, 20], [0, 16]]), OUT], [0.4, null, IO]], calm: [[0, 1], [0.08, 0.3], [0.3, 0.3], [0.4, 1]],
    }, [0, {}], [0.08, P({ root: [0, -11, 3], body: [-16, 0, 0], head: [36, 0, 0], ...arms([66, 0, 30], [62, 0, -34], [60, 0, -12], [64, 0, 14]) }), OUT], [0.2, P({ root: [0, -4, -6], right: [-16, 0, 9], body: [-10, 0, 0], chest: [-14, 0, 0], head: [34, 0, 0], jaw: [-18, 0, 0], ...arms([-10, 0, 30], [-10, 0, -32]) }), IN], [0.3, P({ root: [0, -3, -8], right: [-20, 0, 10], body: [-18, 0, 0], chest: [-16, 0, 0], head: [40, 0, 0], jaw: [-22, 0, 0], ...arms([-30, 0, 24], [-30, 0, -26]) }), OUT], [0.4, {}, IO]);

    // El abanico: se recoge con los seis arriba, salta y da una vuelta entera con ellos abiertos. A 0,45 va por la mitad
    {
        const FOLD = [[[58, 50], [76, 60], [70, 130], [20, 166], [-34, 178]], [[36, 50], [72, 50], [74, 90], [30, 140], [-20, 165]], [[14, 40], [60, 44], [74, 60], [50, 110], [0, 150]]], FAN = [150, 90, 30].map((a, i) => [0, 1, 2, 3, 4].map(j => [[10, 4, -2, -8, -14][j] - i * 3, a - 20 + j * 8]));
        const moves = { calm: [[0, 1], [0.2, 0.4], [0.3, 0], [0.62, 0], [1, 1]], lead: 0.012 };
        for (let i = 0; i < 6; i++) { const f = i % 2 ? L : p => p, a = FOLD[i >> 1], b = FAN[i >> 1]; moves['limb_' + (i + 1)] = [[0, null], [0.2, f(a), IO], [0.25, f(a)], [0.4, f(b), OUT], [0.6, f(b)], [1, null, IO]]; }
        const CROUCH = P({ root: [0, -13, 2], body: [-24, 0, 0], chest: [-26, 0, 0], head: [34, 0, 0], jaw: [-4, 0, 0], ...arms([60, 20, 6], [56, -20, -8], [70, 0, 0], [74, 0, 0]), spin: [0, 24, 0] }), WIDE = P({ root: [0, 3, 0], right: [-24, 9, 3], left: [-24, 8, -5], body: [-4, 0, 0], chest: [-6, 0, 0], head: [12, 0, 0], jaw: [-34, 0, 0], ...arms([10, 0, 66], [6, 0, -70], [20, 0, 0], [24, 0, 0]) });
        go('fan', 1, false, moves, [0, { spin: [0, 0, 0] }], [0.22, CROUCH, IO], [0.27, CROUCH], [0.45, more(WIDE, { spin: [0, -190, 0] }), IN], [0.58, more(WIDE, { root: [0, -3, 0], right: [-6, 2, 3], left: [-6, 1, -5], spin: [0, -345, 0] }), 'linear'], [0.66, P({ root: [0, -11, 0], body: [-18, 0, 0], head: [34, 0, 0], jaw: [-18, 0, 0], ...arms([30, 0, 44], [26, 0, -48]), spin: [0, -364, 0] }), OUT], [1, { spin: [0, -360, 0] }, IO]);
    }

    // El atracón: se echa atrás con la boca abierta, los de arriba cierran por los lados, y a 0,4 muerde y sacude
    {
        const GAPE = P({ root: [0, -5, 7], right: [0, 0, 8], body: [6, 0, 0], chest: [6, 0, 0], head: [22, 0, 0], jaw: [-46, 0, 0], ...arms([50, 0, 60], [46, 0, -64], [40, 0, 0], [44, 0, 0]) }), CHOMP = P({ root: [0, -11, -14], left: [0, 0, -17], right: [-14, 0, 8], body: [-26, 0, 0], chest: [-28, 0, 0], head: [44, 0, 0], jaw: [2, 0, 0], ...arms([76, 14, 10], [72, -14, -12], [40, 0, -14], [46, 0, 16]) });
        const WIDE = [[30, 74], [30, 100], [14, 130], [-6, 158], [-20, 178]], HUG = k => ({ to: [13 * k, 40, -86], bulge: [k, 0.5, 0] }), STAB = k => ({ to: [46 * k, 0.5, 34], bulge: [k, 1, 0.4] });
        go('bite', 0.9, false, {
            limb_1: [[0, null], [0.24, WIDE, OUT], [0.4, HUG(1), IN], [0.66, HUG(1)], [0.9, null, IO]], limb_2: [[0, null], [0.24, L(WIDE), OUT], [0.4, HUG(-1), IN], [0.66, HUG(-1)], [0.9, null, IO]],
            limb_3: [[0, null], [0.22, STAB(1), IO], [0.68, STAB(1)], [0.9, null, IO]], limb_4: [[0, null], [0.22, STAB(-1), IO], [0.68, STAB(-1)], [0.9, null, IO]], // clavados detrás: de ahí empuja
            calm: [[0, 1], [0.24, 0.5], [0.4, 0.2], [0.66, 0.3], [0.9, 1]],
        }, [0, {}], [0.24, GAPE, OUT], [0.3, more(GAPE, { root: [0, -5, 7.6], head: [26, 0, 0], jaw: [-48, 0, 0] })], [0.4, CHOMP, IN], [0.47, more(CHOMP, { head: [40, 20, 12], chest: [-28, 8, 0] })], [0.55, more(CHOMP, { head: [42, -22, -12], chest: [-28, -8, 0] })], [0.63, more(CHOMP, { head: [38, 14, 8], chest: [-26, 4, 0], jaw: [-4, 0, 0] })], [0.9, {}, IO]);
    }
};
module.exports.GAIT = GAIT;
