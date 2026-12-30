// Revisa un modelo ya exportado, tal como lo va a leer el juego:   node comprobar.js pegaso [pegaso_fusion …]
//  · que ninguna pieza se quede suelta, ni de pie ni en mitad de ninguna animación (las de fusión pueden apoyarse en el cuerpo del jugador);
//  · que los huesos del cuerpo se llamen y estén como en nen_npc, que cada right_ tenga su left_ y que las animaciones no muevan huesos que no existen;
//  · que estén todas las animaciones que tocan (tipos.json), que los bucles casen al repetirse y que al andar nada se hunda en el suelo;
//  · que los locators de las piezas de caza se llamen como en PartKind.
'use strict';
const fs = require('fs'), path = require('path');
const { at } = require('./patas');
const ASSETS = process.env.MODELOS || path.join(__dirname, '../../src/main/resources/assets/myhunterxh/'), JAVA = path.join(__dirname, '../../src/main/java/com/myhunterxh/');
const read = f => JSON.parse(fs.readFileSync(f, 'utf8')), RAD = Math.PI / 180;
const KINDS = read(path.join(__dirname, 'tipos.json'));
const HUMAN = ['root', 'body', 'head', 'right_arm', 'left_arm', 'right_leg', 'left_leg'];

// ── Leer: el archivo lleva la x al revés; aquí, como en Blockbench ───────────
const load = id => {
    const bones = new Map(), geo = read(ASSETS + `geo/entity/${id}.geo.json`)['minecraft:geometry'][0];
    const turn = r => r ? [-r[0], -r[1], r[2]] : [0, 0, 0], flip = p => [-p[0], p[1], p[2]];
    for (const b of geo.bones) {
        bones.set(b.name, {
            name: b.name, parent: b.parent || null, pivot: flip(b.pivot), rot: turn(b.rotation), locators: Object.keys(b.locators || {}),
            cubes: (b.cubes || []).map((c, i) => {
                const g = c.inflate || 0, from = [-c.origin[0] - c.size[0], c.origin[1], c.origin[2]];
                return { name: `${b.name}#${i + 1}`, mid: from.map((v, k) => v + c.size[k] / 2), half: c.size.map(v => v / 2 + g), rot: turn(c.rotation), pivot: flip(c.pivot || [0, 0, 0]) };
            }),
        });
    }
    const file = ASSETS + `animations/entity/${id}.animation.json`, animations = {};
    if (fs.existsSync(file)) for (const [name, a] of Object.entries(read(file).animations)) {
        const tracks = {};
        for (const [bone, channels] of Object.entries(a.bones || {})) for (const [channel, keys] of Object.entries(channels)) {
            const value = v => { const o = v && v.post ? v.post : v, w = o && o.vector ? o.vector : o; return Array.isArray(w) ? w.map(Number) : [+w, +w, +w]; };
            const list = Array.isArray(keys) || typeof keys !== 'object' || keys.vector ? [['0', keys]] : Object.entries(keys);
            const sign = channel === 'rotation' ? [-1, -1, 1] : channel === 'position' ? [-1, 1, 1] : [1, 1, 1];
            (tracks[bone] = tracks[bone] || {})[channel] = list.map(([t, v]) => [+t, value(v).map((n, k) => n * sign[k]), v.lerp_mode === 'catmullrom' ? 'smooth' : v.easing || 'linear']).sort((x, y) => x[0] - y[0]);
        }
        animations[name] = { length: a.animation_length, loop: a.loop === true, tracks };
    }
    return { bones, animations };
};

// ── Colocar cada cubo en el espacio ──────────────────────────────────────────
const matrix = r => {
    const [a, b, c] = r.map(v => v * RAD), [sa, ca, sb, cb, sc, cc] = [Math.sin(a), Math.cos(a), Math.sin(b), Math.cos(b), Math.sin(c), Math.cos(c)];
    return [[cc * cb, cc * sb * sa - sc * ca, cc * sb * ca + sc * sa], [sc * cb, sc * sb * sa + cc * ca, sc * sb * ca - cc * sa], [-sb, cb * sa, cb * ca]];
};
const mul = (A, B) => A.map(r => [0, 1, 2].map(k => r[0] * B[0][k] + r[1] * B[1][k] + r[2] * B[2][k]));
const go = (A, v) => A.map(r => r[0] * v[0] + r[1] * v[1] + r[2] * v[2]);
const UNIT = [[1, 0, 0], [0, 1, 0], [0, 0, 1]];
const place = (model, tracks, t) => {
    const done = new Map(), out = [];
    const frame = name => {
        if (!name) return { m: UNIT, o: [0, 0, 0] };
        if (done.has(name)) return done.get(name);
        const b = model.bones.get(name), up = frame(b.parent), tr = tracks[name] || {}, r = at(tr.rotation, t), p = at(tr.position, t), s = tr.scale ? at(tr.scale, t) : [1, 1, 1];
        const local = matrix(b.rot.map((v, k) => v + r[k])).map(row => row.map((v, k) => v * s[k])), m = mul(up.m, local);
        const pivot = go(up.m, b.pivot.map((v, k) => v + p[k])).map((v, k) => v + up.o[k]), back = go(m, b.pivot), f = { m, o: pivot.map((v, k) => v - back[k]) };
        done.set(name, f);
        return f;
    };
    for (const b of model.bones.values()) for (const c of b.cubes) {
        const f = frame(b.name), r = matrix(c.rot), turned = go(r, c.mid.map((v, k) => v - c.pivot[k])).map((v, k) => v + c.pivot[k]), full = mul(f.m, r);
        const axes = [0, 1, 2].map(k => [full[0][k], full[1][k], full[2][k]]), size = axes.map(v => Math.hypot(...v));
        out.push({ name: c.name, bone: b.name, mid: go(f.m, turned).map((v, k) => v + f.o[k]), half: c.half.map((v, k) => v * size[k]), axes: axes.map((v, k) => v.map(n => n / (size[k] || 1))) });
    }
    return out;
};
const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const touch = (A, B, slack) => {
    const d = B.mid.map((v, k) => v - A.mid[k]), test = [...A.axes, ...B.axes];
    if (Math.hypot(...d) > Math.hypot(...A.half) + Math.hypot(...B.half) + slack) return false;
    for (const a of A.axes) for (const b of B.axes) { const c = cross(a, b), n = Math.hypot(...c); if (n > 1e-4) test.push(c.map(v => v / n)); }
    return test.every(x => Math.abs(dot(d, x)) <= slack + [0, 1, 2].reduce((s, k) => s + A.half[k] * Math.abs(dot(A.axes[k], x)) + B.half[k] * Math.abs(dot(B.axes[k], x)), 0));
};
// Las que no llegan, de una en otra, hasta el cuerpo.
const loose = (cubes, slack = 0.05) => {
    const live = cubes.filter(c => Math.max(...c.half) > 0.02), seen = new Set(), todo = [0];
    if (!live.length) return [];
    seen.add(0);
    while (todo.length) { const i = todo.pop(); live.forEach((c, j) => { if (!seen.has(j) && touch(live[i], c, slack)) { seen.add(j); todo.push(j); } }); }
    return seen.size * 2 >= live.length ? live.filter((_, j) => !seen.has(j)).map(c => c.name) : live.filter((_, j) => seen.has(j)).map(c => c.name);
};

// Los huesos que no tocan a aquel del que cuelgan: así se ve una cabeza separada del cuello aunque la crin haga de puente.
const apart = (model, cubes, slack = 0.05) => {
    const of = new Map();
    for (const c of cubes) if (Math.max(...c.half) > 0.02) of.set(c.bone, [...(of.get(c.bone) || []), c]);
    const out = [];
    for (const [name, mine] of of) {
        let up = model.bones.get(name).parent;
        while (up && !of.has(up)) up = model.bones.get(up).parent;
        if (up && !mine.some(a => of.get(up).some(b => touch(a, b, slack)))) out.push(`${name} de ${up}`);
    }
    return out;
};

// ── El cuerpo del jugador, con sitio para la armadura, para las piezas de fusión ─
const PLAYER = { head: [[-4, 24, -4], [8, 8, 8]], body: [[-4, 12, -2], [8, 12, 4]], right_arm: [[4, 12, -2], [4, 12, 4]], left_arm: [[-8, 12, -2], [4, 12, 4]], right_leg: [[0, 0, -2], [4, 12, 4]], left_leg: [[-4, 0, -2], [4, 12, 4]] };
const dress = model => { for (const b in PLAYER) { const [f, s] = PLAYER[b]; model.bones.get(b).cubes.unshift({ name: b + ' (jugador)', mid: f.map((v, k) => v + s[k] / 2), half: s.map(v => v / 2 + 1), rot: [0, 0, 0], pivot: [0, 0, 0] }); } };

let bad = 0;
for (const id of process.argv.slice(2)) {
    const wrong = [], model = load(id), kind = KINDS.modelos[id] || (id.endsWith('_fusion') ? 'fusion' : null), need = KINDS.tipos[kind];
    const say = m => wrong.push(m);
    if (!need) say('no está en tipos.json: no sé qué animaciones le tocan');
    // Nombres
    if (need && need.humano) {
        const npc = load('nen_npc').bones;
        for (const b of HUMAN) {
            const mine = model.bones.get(b), theirs = npc.get(b);
            if (!mine) say('falta el hueso ' + b);
            else if (mine.parent !== theirs.parent || mine.pivot.some((v, k) => v !== theirs.pivot[k])) say(`${b} no está como en nen_npc`);
        }
    }
    const side = n => n.replace(/(^|_)(right|left)(_|$)/, (_, a, s, z) => a + (s === 'right' ? 'left' : 'right') + z);
    for (const b of model.bones.keys()) {
        if (side(b) !== b && !model.bones.has(side(b))) say(`${b} no tiene su pareja ${side(b)}`);
        if (/^(arm|leg|wing|ear)_(left|right)$/.test(b) || /[^a-z0-9_]/.test(b)) say(`nombre raro: ${b}`);
    }
    const kinds = [...fs.readFileSync(JAVA + 'hunt/PartKind.java', 'utf8').matchAll(/^ {4}([A-Z_]+)\(/gm)].map(x => 'parte_' + x[1].toLowerCase());
    for (const b of model.bones.values()) for (const l of b.locators) if (l.startsWith('parte_') && !kinds.includes(l)) say(`el locator ${l} no es de PartKind`);
    // Animaciones
    for (const a of need ? need.animaciones : []) if (!model.animations[a]) say('falta la animación ' + a);
    for (const [name, a] of Object.entries(model.animations)) {
        for (const b in a.tracks) if (!model.bones.has(b)) say(`${name} mueve ${b}, que no existe`);
        if (a.loop) for (const b in a.tracks) for (const c in a.tracks[b]) {
            const k = a.tracks[b][c], first = k[0][1], last = k[k.length - 1];
            if (k.length > 1 && (first.some((v, i) => Math.abs(v - last[1][i]) > 0.02) || Math.abs(last[0] - a.length) > 0.01)) say(`${name}: ${b} (${c}) no casa al repetirse`);
        }
    }
    // Piezas sueltas y suelo
    if (kind === 'fusion') dress(model);
    const still = loose(place(model, {}, 0));
    if (still.length) say('sueltas de pie: ' + still.join(', '));
    const off = apart(model, place(model, {}, 0));
    if (off.length) say('separados de pie: ' + off.join(', '));
    for (const [name, a] of Object.entries(model.animations)) {
        const found = new Map(), split = new Map(), steps = Math.max(8, Math.ceil(a.length * 12));
        let low = 99, lowest = '';
        for (let i = 0; i <= steps; i++) {
            const t = a.length * i / steps, cubes = place(model, a.tracks, t);
            for (const n of loose(cubes)) if (!found.has(n)) found.set(n, t);
            for (const n of apart(model, cubes)) if (!split.has(n)) split.set(n, t);
            for (const c of cubes) {
                const y = c.mid[1] - [0, 1, 2].reduce((s, k) => s + c.half[k] * Math.abs(c.axes[k][1]), 0);
                if (y < low) { low = y; lowest = `${c.name} a los ${t.toFixed(2)} s`; }
            }
        }
        if (found.size) say(`${name}: sueltas ${[...found].map(([n, t]) => `${n} (${t.toFixed(2)} s)`).join(', ')}`);
        if (split.size) say(`${name}: separados ${[...split].map(([n, t]) => `${n} (${t.toFixed(2)} s)`).join(', ')}`);
        if (['idle', 'walk', 'run', 'attack', 'cast'].includes(name) && kind !== 'fusion' && low < -0.9) say(`${name}: se hunde ${(-low).toFixed(1)} px en el suelo ${lowest}`);
    }
    const cubes = [...model.bones.values()].reduce((s, b) => s + b.cubes.length, 0) - (kind === 'fusion' ? 6 : 0);
    console.log(`${wrong.length ? 'MAL ' : 'BIEN'} ${id}: ${model.bones.size} huesos, ${cubes} cubos, ${Object.keys(model.animations).length} animaciones`);
    for (const w of wrong) console.log('     - ' + w);
    bad += wrong.length;
}
process.exitCode = bad ? 1 : 0;
