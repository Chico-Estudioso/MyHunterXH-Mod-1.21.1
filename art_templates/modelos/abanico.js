// Lo que se lleva entre los dedos y se abre en abanico: cartas, agujas. Va con la mano, así que no hay que calcular nada: se dice cuántas y cuánto se abren.
//
//     const F = require('./abanico').of(m, { side: 'right', name: 'cards', many: 5, draw: (bone, at, k, i) => … });     ← después de persona.js. at: por dónde se coge; de ahí cuelga hacia −y
//     J = of(m, { own: { ...F.own }, dress: (out, times) => F.move(out, times) });
//     Y en una postura:   right_cards: [grados entre una y otra, tamaño, cuántas]      ← con tamaño 0 no hay ninguna
//                         right_cards_turn: [x, y, z]                                   ← lo que gira todo el abanico en los dedos: para voltear una carta
// gap: lo que se separan entre ellas a lo largo de los dedos. Con 0.4 son un taco; con 1.6, una entre cada dos dedos
'use strict';
const { at } = require('./patas');
const NONE = [0, 0, 0];
// Aparecen y desaparecen de golpe, como en un truco: a medio encoger se quedarían en el aire, sin tocar los dedos
const LEAST = 0.85, snap = (times, size) => times.flatMap((t, i) => {
    const s = u => { const v = size(u) < LEAST ? 0.01 : size(u); return [v, v, v]; }, now = s(t), next = i < times.length - 1 ? s(times[i + 1]) : now, mid = i < times.length - 1 ? Math.max(t + 0.02, Math.round((t + times[i + 1]) * 50) / 100) : t; // Blockbench guarda los tiempos en centésimas
    return (now[0] < 0.02) === (next[0] < 0.02) ? [[t, now]] : [[t, now], [+(mid - 0.01).toFixed(2), now], [+mid.toFixed(2), next]];
});
const of = (m, { side = 'right', name = 'cards', many = 5, gap = 0.4, spot = null, shown = NONE, draw }) => {
    const k = side === 'right' ? 1 : -1, { index: i } = m.size, base = spot || [i[0] - 0.7, i[1] - 4.4, i[2] + 0.8], hold = [base[0] * k, base[1], base[2]], all = `${side}_${name}`, turn = `${all}_turn`;
    const one = j => `${all}_${j + 1}`, place = j => [hold[0], hold[1], hold[2] + (j - (many - 1) / 2) * gap];
    m.bone(all, side + '_hand', hold);
    for (let j = 0; j < many; j++) { m.bone(one(j), all, place(j)); draw(one(j), place(j), k, j); }
    const own = { [all]: shown, [turn]: NONE };
    const move = (out, times) => {
        const fan = out[all], flip = out[turn], f = t => fan ? at(fan, t) : shown; delete out[turn];
        out[all] = { rotation: times.map(t => { const v = flip ? at(flip, t) : NONE; return [t, [v[0], v[1] * k, v[2] * k]]; }), scale: snap(times, t => f(t)[1]) };
        const last = out[all].rotation[times.length - 1][1]; // vueltas enteras: acaba como empezó
        if (last.some(v => Math.abs(v) >= 359)) out[all].rotation.push([times[times.length - 1], last.map(v => v - 360 * Math.round(v / 360))]);
        for (let j = 0; j < many; j++) out[one(j)] = { rotation: times.map(t => { const [open, , n] = f(t), mid = (n - 1) / 2; return [t, [0, 0, (Math.min(j, n - 1) - mid) * open * k]]; }), scale: snap(times, t => Math.min(1, f(t)[2] - j)) };
    };
    return { own, move, hold };
};
module.exports = { of };
