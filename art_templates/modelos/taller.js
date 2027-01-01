// Taller de modelos: huesos y cubos descritos en JS, con sus UV repartidas sin solaparse. Lo lee Node para preparar el
// archivo que pinta pintar.py y que construye Blockbench con blockbench.js. Ver docs/blockbench/RECETA.md.
//
// Medidas en píxeles de modelo (16 = un bloque) y en el espacio de Blockbench: delante es -z, arriba es +y y la derecha
// del personaje es +x. Los giros, en grados.
'use strict';
const fs = require('fs');

class Model {
    constructor(id, tex) {
        this.id = id;
        this.tex = tex; // [ancho, alto] en unidades de UV
        this.bones = [];
        this.cubes = [];
        this.locators = [];
        this.animations = {};
        this.detail = 2; // píxeles de textura por píxel de modelo: 2, 32 por bloque. Con 1, 16: para lo que se ve al lado de algo que se dibuja al doble
        this.paint = null; // a color: { material: ['oscuro', …, 'claro'] } y «glow» para lo que brilla. Sin esto, en grises
    }

    bone(name, parent, pivot, rot) {
        if (this.bones.some(b => b.name === name)) throw Error('Hueso repetido: ' + name);
        this.bones.push({ name, parent: parent || null, pivot, rot: rot || [0, 0, 0] });
        return this;
    }

    // Un cubo normal, con el reparto de siempre de Minecraft.
    box(bone, name, from, size, mat, o = {}) {
        this.cubes.push({ kind: 'box', bone, name, from, size, mat, rot: o.r || [0, 0, 0], origin: o.o || null, inflate: o.i || 0, sheet: o.sheet || bone, opt: o.opt || {} });
        return this;
    }

    // Una lámina de un píxel de grosor (pluma, mechón). La cara ancha va junta por los dos lados y los cantos aparte: ocupa la cuarta parte.
    plate(bone, name, from, size, mat, o = {}) {
        this.box(bone, name, from, size, mat, o);
        this.cubes[this.cubes.length - 1].kind = 'plate';
        return this;
    }

    // Un cubo de un solo color: lo negro del fondo, un ojo pequeño. Todos los del mismo color comparten el mismo trocito de textura, así que no gastan.
    flat(bone, name, from, size, mat, o = {}) {
        this.box(bone, name, from, size, mat, o);
        this.cubes[this.cubes.length - 1].kind = 'flat';
        return this;
    }

    locator(bone, name, at) { this.locators.push({ bone, name, at }); return this; }

    // Copia al lado izquierdo todo lo que empiece por right_ o lleve _right_.
    mirror() {
        const other = n => n.replace(/(^|_)right(_|$)/, '$1left$2'), isRight = n => /(^|_)right(_|$)/.test(n);
        const neg = v => v === 0 ? 0 : -v;
        for (const b of this.bones.slice()) if (isRight(b.name)) {
            this.bones.push({ name: other(b.name), parent: b.parent && other(b.parent), pivot: [neg(b.pivot[0]), b.pivot[1], b.pivot[2]], rot: [b.rot[0], neg(b.rot[1]), neg(b.rot[2])] });
        }
        for (const c of this.cubes.slice()) if (isRight(c.bone) || isRight(c.name)) {
            this.cubes.push({ ...c, bone: other(c.bone), name: other(c.name), sheet: other(c.sheet), from: [-c.from[0] - c.size[0], c.from[1], c.from[2]],
                rot: [c.rot[0], neg(c.rot[1]), neg(c.rot[2])], origin: c.origin && [neg(c.origin[0]), c.origin[1], c.origin[2]], opt: { ...c.opt, mirrored: true } });
        }
        for (const l of this.locators.slice()) if (isRight(l.name) || isRight(l.bone)) this.locators.push({ bone: other(l.bone), name: other(l.name), at: [neg(l.at[0]), l.at[1], l.at[2]] });
        return this;
    }

    // Reparte la textura por hojas (cuerpo, cabeza, ala…): lo de una misma hoja queda junto. opt.share: n, para lo que se repite mucho (tiras de pelo, dedos): de las
    // piezas iguales de tamaño y de material solo se pintan n, y las demás van cogiendo una de esas por turno.
    pack(order) {
        const [W, H] = this.tex, groups = new Map(), tone = c => [c.mat, c.opt.paint, c.opt.glow, c.opt.shade].join(), patches = new Map(), alike = new Map();
        const free = []; // por filas: la lista de alturas ocupadas de cada columna
        for (let x = 0; x < W; x++) free.push(0);
        for (const c of this.cubes) {
            if (c.opt.at) { // su sitio está dicho, como en una skin de siempre: lo demás se reparte alrededor
                const [w, h, d] = c.size, [u, v] = c.uv = c.opt.at;
                for (let x = u; x < u + 2 * (w + d); x++) free[x] = Math.max(free[x], v + d + h);
                continue;
            }
            if (c.opt.share) {
                const key = [c.kind, c.mat, c.size, c.opt.paint, c.opt.torn, c.opt.flow].join(), same = alike.get(key) || alike.set(key, { done: [], next: 0 }).get(key);
                if (same.done.length >= c.opt.share) { c.like = same.done[same.next++ % same.done.length]; continue; }
                same.done.push(c);
            }
            if (c.kind === 'flat' && patches.has(tone(c))) continue;
            const key = order.findIndex(re => re.test(c.sheet));
            if (key < 0) throw Error('Sin hoja: ' + c.sheet);
            if (!groups.has(key)) groups.set(key, []);
            const [w, h, d] = c.size;
            if (c.kind === 'flat') {
                patches.set(tone(c), c);
                groups.get(key).push({ c, part: 'flat', w: 2, h: 2 });
            } else if (c.kind === 'box') {
                if (![w, h, d].every(Number.isInteger)) throw Error('Medida con decimales: ' + c.name);
                groups.get(key).push({ c, part: 'box', w: 2 * (w + d), h: h + d });
            } else {
                const thin = c.size.indexOf(1);
                const a = [d, w, w][thin], b = [h, d, h][thin]; // la cara ancha: a × b
                if (thin < 0) throw Error('Una lámina mide 1 por algún lado: ' + c.name);
                c.thin = thin;
                groups.get(key).push({ c, part: 'wide', w: 2 * a, h: b });
                groups.get(key).push({ c, part: 'edge', w: [1, Math.max(w, d), w][thin], h: 4 });
            }
        }
        const put = r => {
            let best = null;
            for (let x = 0; x + r.w <= W; x++) {
                let y = 0;
                for (let k = 0; k < r.w; k++) y = Math.max(y, free[x + k]);
                if (!best || y < best.y) best = { x, y };
            }
            if (!best || best.y + r.h > H) throw Error(`${this.id}: no cabe ${r.c.name} (${r.w}x${r.h}) en ${W}x${H}`);
            for (let k = 0; k < r.w; k++) free[best.x + k] = best.y + r.h;
            r.x = best.x; r.y = best.y;
        };
        for (const key of [...groups.keys()].sort((a, b) => a - b)) {
            const list = groups.get(key).sort((a, b) => b.h - a.h || b.w - a.w);
            for (const r of list) {
                put(r);
                if (r.part === 'box') r.c.uv = [r.x, r.y];
                else if (r.part === 'flat') r.c.patch = [r.x, r.y, r.x + 2, r.y + 2];
                else (r.c.rects = r.c.rects || {})[r.part] = [r.x, r.y, r.w, r.h];
            }
        }
        for (const c of this.cubes) c.faces = c.like ? null : c.kind === 'box' ? boxFaces(c) : c.kind === 'flat' ? Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, patches.get(tone(c)).patch])) : plateFaces(c);
        for (const c of this.cubes) if (c.like) { Object.assign(c, { faces: c.like.faces, uv: c.like.uv, like: c.like.name }); }
        return Math.max(...free);
    }

    save(file) {
        fs.writeFileSync(file, JSON.stringify({ id: this.id, tex: this.tex, bones: this.bones, cubes: this.cubes, locators: this.locators, animations: this.animations, paint: this.paint, detail: this.detail }));
    }
}

// Las seis caras como las reparte Blockbench. [x1, y1, x2, y2]; si x1 > x2, va del revés.
function boxFaces(c) {
    const [w, h, d] = c.size, [u, v] = c.uv;
    return {
        east: [u, v + d, u + d, v + d + h], north: [u + d, v + d, u + d + w, v + d + h],
        west: [u + d + w, v + d, u + 2 * d + w, v + d + h], south: [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h],
        up: [u + d + w, v + d, u + d, v], down: [u + d + 2 * w, v, u + d + w, v + d],
    };
}

function plateFaces(c) {
    const [w, h, d] = c.size, [x, y] = c.rects.wide, [ex, ey] = c.rects.edge;
    const wide = (a, b) => [[x, y, x + a, y + b], [x + a, y, x + 2 * a, y + b]];
    const line = (n, len) => [ex, ey + n, ex + len, ey + n + 1];
    if (c.thin === 1) { // tumbada
        const [a, b] = wide(w, d);
        return { up: a, down: b, north: line(0, w), south: line(1, w), east: line(2, d), west: line(3, d) };
    }
    // De pie, los cantos de arriba y los verticales no miden lo mismo: los verticales se pintan con una tira tumbada.
    if (c.thin === 0) {
        const [a, b] = wide(d, h);
        return { east: a, west: b, up: line(0, 1), down: line(1, 1), north: line(2, 1), south: line(3, 1) };
    }
    const [a, b] = wide(w, h);
    return { north: a, south: b, up: line(0, w), down: line(1, w), east: line(2, 1), west: line(3, 1) };
}

// ── Animaciones ──────────────────────────────────────────────────────────────
// Cada una: { length, loop, bones: { hueso: { rotation: [[t, [x,y,z], curva]], position: [...], scale: [...] } } }

// Un vaivén que casa consigo mismo al repetirse: ocho puntos por vuelta, unidos con curva. turns: vueltas dentro de la animación.
function wave(length, amp, { phase = 0, turns = 1, base = [0, 0, 0], second = null } = {}) {
    const n = 8 * turns, keys = [];
    for (let i = 0; i <= n; i++) {
        const a = 2 * Math.PI * (i / 8 - phase), v = [0, 0, 0];
        for (let k = 0; k < 3; k++) v[k] = round(base[k] + amp[k] * Math.sin(a) + (second ? second[k] * Math.sin(2 * a) : 0));
        keys.push([round(length * i / n, 4), v, 'smooth']);
    }
    return keys;
}
const round = (v, d = 3) => { const m = 10 ** d, r = Math.round(v * m) / m; return r === 0 ? 0 : r; };

// Lo del lado derecho, al izquierdo: gira al revés en y y z, y puede ir desfasado en un bucle.
function mirrorTrack(keys, kind) {
    const f = kind === 'rotation' ? [1, -1, -1] : kind === 'position' ? [-1, 1, 1] : [1, 1, 1];
    return keys.map(([t, v, e]) => [t, v.map((n, k) => n === 0 ? 0 : n * f[k]), e]);
}

module.exports = { Model, wave, mirrorTrack, round };
