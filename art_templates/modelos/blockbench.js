// Se ejecuta dentro de Blockbench (con risky_eval), dándole su require y la carpeta del repositorio:
//     new Function('require', 'REPO', require('fs').readFileSync(REPO + 'art_templates/modelos/blockbench.js', 'utf8'))(require, REPO)
// Después, para cada modelo ya preparado con hacer.py:   Taller.load('pegaso'); Taller.save('pegaso')   y, en otra llamada,   Taller.sheet('pegaso')
// En otra llamada porque la textura tarda un momento en cargarse y, si no, sale todo vacío. Ver docs/blockbench/RECETA.md.
(() => {
    const fs = require('fs'), T = {}, OUT = REPO + 'build/modelos/';

    // Al cerrar una pestaña, Blockbench salta a otra: cada orden dice con cuál trabaja.
    T.open = id => {
        const p = ModelProject.all.find(x => x.name === id);
        if (!p) throw Error('No está abierto: ' + id);
        if (Project !== p) p.select();
        return p;
    };
    T.load = id => T.build(OUT + id + '.json', OUT + id + '.png');

    // ── Construir ────────────────────────────────────────────────────────────
    T.build = (file, png, glow) => {
        const spec = JSON.parse(fs.readFileSync(file, 'utf8'));
        const old = ModelProject.all.find(p => p.name === spec.id);
        if (old) { old.saved = true; old.close(true); }
        newProject(Formats.geckolib_model);
        Project.name = spec.id;
        Project.model_identifier = spec.id;
        Project.geckolib_model_type = 'Entity';
        Project.box_uv = false;
        Project.texture_width = spec.tex[0];
        Project.texture_height = spec.tex[1];
        const groups = {};
        for (const b of spec.bones) {
            const g = new Group({ name: b.name, origin: b.pivot, rotation: b.rot }).init();
            if (b.parent) g.addTo(groups[b.parent]);
            groups[b.name] = g;
        }
        const textures = [T.texture(png, spec.id + '.png')];
        for (const c of spec.cubes) {
            const box = c.kind === 'box', bone = spec.bones.find(b => b.name === c.bone);
            const cube = new Cube({
                name: c.name, from: c.from, to: c.from.map((v, i) => v + c.size[i]), rotation: c.rot, origin: c.origin || bone.pivot,
                inflate: c.inflate, box_uv: box, uv_offset: box ? c.uv : [0, 0], autouv: 0,
            }).init();
            cube.addTo(groups[c.bone]);
            if (!box) for (const f in c.faces) cube.faces[f].extend({ uv: c.faces[f] });
            for (const f in cube.faces) cube.faces[f].texture = textures[0].uuid;
            cube.box_uv = box;
        }
        for (const l of spec.locators) new Locator({ name: l.name, position: l.at }).init().addTo(groups[l.bone]);
        for (const name in spec.animations) T.animate(name, spec.animations[name], groups);
        Canvas.updateAll();
        return { bones: Group.all.length, cubes: Cube.all.length, animations: Animation.all.length };
    };

    T.texture = (path, name) => {
        const t = new Texture({ name }).fromDataURL('data:image/png;base64,' + fs.readFileSync(path).toString('base64')).add(false);
        t.name = name;
        return t;
    };

    T.animate = (name, a, groups) => {
        const anim = new Animation({ name, loop: a.loop === true ? 'loop' : a.loop || 'once', length: a.length, snapping: 100 }).add(false);
        for (const bone in a.bones) {
            if (!groups[bone]) throw Error('No hay hueso ' + bone + ' en ' + name);
            const animator = anim.getBoneAnimator(groups[bone]);
            for (const channel in a.bones[bone]) for (const [i, [t, v, curve]] of a.bones[bone][channel].entries()) {
                const track = a.bones[bone][channel], point = p => ({ x: String(p[0]), y: String(p[1]), z: String(p[2]) });
                if (i && track[i - 1][0] === t) continue; // dos momentos a la misma hora son uno con dos valores: el de llegada y el de salida
                const smooth = curve === 'smooth', twin = track[i + 1] && track[i + 1][0] === t;
                const kf = animator.addKeyframe({ channel, time: t, interpolation: smooth ? 'catmullrom' : 'linear', data_points: twin ? [point(v), point(track[i + 1][1])] : [point(v)] });
                if (channel === 'scale') kf.uniform = false;
                if (curve && !smooth && curve !== 'linear') kf.easing = curve;
            }
        }
        return anim;
    };

    // ── Guardar y exportar ───────────────────────────────────────────────────
    // Deja el modelo abierto en sus cuatro sitios del repositorio: .bbmodel, geo, animaciones y texturas. Los de los Hatsus los mueve su dibujo: van a
    // hatsu/, sin animaciones, y al juego solo cuando en hatsus.json pone que están aprobados.
    T.save = id => {
        T.open(id);
        // Una plantilla no va al juego: su .bbmodel, a plantillas/, y lo demás a build/, para que comprobar.js lo mire. Tampoco un modelo guardado para más adelante.
        const base = fs.existsSync(REPO + 'art_templates/modelos/plantillas/' + id + '.js');
        const kinds = JSON.parse(fs.readFileSync(REPO + 'art_templates/modelos/tipos.json', 'utf8')), dir = (kinds.tipos[kinds.modelos[id]] || {}).carpeta || 'entity', hatsu = dir === 'hatsu';
        // Un modelo puede ser de varios Hatsus: lo dice "modelo" en hatsus.json.
        // Los de las Maus van a su sitio en cuanto están dibujados: los engancha otra sesión, y los lista esperan.json. Vale también el que comparten varias: sale de «modelos», en su ensayo.
        const list = (n, what = n) => hatsu ? JSON.parse(fs.readFileSync(REPO + `art_templates/hatsus/${n}.json`, 'utf8'))[what] : {}, maus = list('maus'), uses = list('maus', 'ensayos'), all = Object.entries({ ...list('hatsus'), ...maus }), wait = base || kinds.guardados.includes(id) || hatsu && !all.some(([k, v]) => ((v.modelo || k) === id || k in maus && uses[k]?.modelos?.includes(id)) && (k in maus ? v.estado : ['aprobado', 'juego'].includes(v.estado)));
        const assets = wait ? OUT + 'plantillas/' : REPO + 'src/main/resources/assets/myhunterxh/', bb = REPO + 'art/blockbench/' + (base ? 'plantillas/' : '') + id + '.bbmodel';
        T.undummy();
        T.pose();
        for (const d of [bb.replace(/[^/]*$/, ''), ...(hatsu ? ['geo', 'textures'] : ['geo', 'animations', 'textures']).map(k => assets + k + '/' + dir)]) fs.mkdirSync(d, { recursive: true });
        const geo = T.geo(), animations = hatsu ? '' : T.animations();
        fs.writeFileSync(bb, Codecs.project.compile({ compressed: false }));
        fs.writeFileSync(assets + 'geo/' + dir + '/' + id + '.geo.json', geo);
        if (!hatsu) fs.writeFileSync(assets + 'animations/entity/' + id + '.animation.json', animations);
        for (const end of ['.png', '_glowmask.png']) if (fs.existsSync(OUT + id + end)) fs.copyFileSync(OUT + id + end, assets + 'textures/' + dir + '/' + id + end);
        Project.save_path = bb;
        Project.saved = true;
        return { en: assets.replace(REPO, ''), geo: geo.length, animations: animations.length };
    };
    T.geo = () => { const g = Codecs.bedrock.compile({ raw: false }); return typeof g === 'string' ? g : autoStringify(g); };
    // Las animaciones, un hueso por línea: con el formato de siempre ocupan el triple. El plugin pide los nombres.
    T.animations = () => {
        const file = JSON.parse(autoStringify(Animator.buildFile(null, Animation.all.map(a => a.name))));
        const list = Object.entries(file.animations).map(([name, a]) => {
            const { bones, ...rest } = a, head = JSON.stringify(rest).slice(1, -1);
            return `\t\t${JSON.stringify(name)}: {${head ? head + ', ' : ''}"bones": {\n${Object.entries(bones || {}).map(([b, v]) => `\t\t\t${JSON.stringify(b)}: ${JSON.stringify(v)}`).join(',\n')}\n\t\t}}`;
        });
        return `{\n\t"format_version": ${JSON.stringify(file.format_version)},\n\t"animations": {\n${list.join(',\n')}\n\t},\n\t"geckolib_format_version": ${JSON.stringify(file.geckolib_format_version || 2)}\n}\n`;
    };

    // ── Vistas ───────────────────────────────────────────────────────────────
    T.view = window.Taller ? window.Taller.view : null;
    T.camera = (w, h) => {
        if (!T.view) T.view = new Preview({ id: 'taller', offscreen: true });
        T.view.resize(w, h);
        return T.view;
    };
    // Mira a «at» desde un ángulo: turn 0 es de frente, 90 su lado derecho, 180 por detrás. size: bloques que caben de alto.
    T.look = (turn, tilt, at, size, w, h) => {
        const v = T.camera(w, h), a = turn * Math.PI / 180, b = tilt * Math.PI / 180, far = 200;
        v.setProjectionMode(true);
        const cam = v.camOrtho;
        cam.position.set(at[0] + Math.sin(a) * Math.cos(b) * far, at[1] + Math.sin(b) * far, at[2] - Math.cos(a) * Math.cos(b) * far);
        cam.up.set(0, 1, 0);
        const half = size * 8;
        cam.left = -half * w / h; cam.right = half * w / h; cam.top = half; cam.bottom = -half; cam.zoom = 1;
        cam.near = 1; cam.far = 1000;
        cam.lookAt(at[0], at[1], at[2]);
        cam.updateProjectionMatrix();
        cam.updateMatrixWorld();
        return v;
    };
    T.shot = (path, turn, tilt, at, size, w, h) => {
        const v = T.look(turn, tilt, at, size, w, h), hidden = [];
        for (const o of [Canvas.gizmos, [scene.getObjectByName ? scene.getObjectByName('grid_group') : null, three_grid]].flat()) {
            if (o && o.visible) { o.visible = false; hidden.push(o); }
        }
        const outline = Canvas.outlines ? Canvas.outlines.visible : null;
        if (Canvas.outlines) Canvas.outlines.visible = false;
        v.renderer.setClearColor(0x000000, 0);
        v.renderer.render(scene, v.camOrtho);
        fs.writeFileSync(path, v.canvas.toDataURL('image/png').split(',')[1], 'base64');
        hidden.forEach(o => { o.visible = true; });
        if (outline !== null) Canvas.outlines.visible = outline;
    };
    // over: otra que se ve a la vez, debajo. Para un gesto que solo mueve una parte del cuerpo, como graznar. En el juego, lo que mueve el gesto deja de moverlo la otra; aquí se sumarían,
    // así que a la otra se le callan esos huesos.
    T.pose = (name, t, over) => {
        Animation.all.forEach(a => Object.values(a.animators).forEach(b => { for (const k in b.muted || {}) b.muted[k] = false; }));
        if (!name) { Modes.options.edit.select(); return; }
        if (!Modes.animate) Modes.options.animate.select();
        if (!Animation.all.some(a => a.name === name)) name = Animation.all[0].name; // el que no tiene reposo (un pájaro siempre vuela), con la primera que tenga
        Animation.all.find(a => a.name === name).select();
        Animation.all.forEach(a => { a.playing = a.name === name || a.name === over; });
        if (over) for (const [id, b] of Object.entries(Animation.all.find(a => a.name === name).animators)) {
            const under = Animation.all.find(a => a.name === over).animators[id];
            if (under && under.muted) for (const k of ['rotation', 'position', 'scale']) if ((b[k] || []).length) under.muted[k] = true;
        }
        Timeline.setTime(t);
        Animator.preview();
    };

    // Una tira de fotogramas repartidos por la animación. Deja un PNG por fotograma: <base>_00.png, _01…
    // hold: [hueso, escala] para que se vea a una persona donde esté ese hueso, como cuando alguien la lleva cogida.
    T.strip = (base, name, times, turn, tilt, at, size, w, h, hold, over) => {
        times.forEach((t, i) => { T.pose(name, t, over); if (hold) T.carry(...hold); T.shot(base + '_' + String(i).padStart(2, '0') + '.png', turn, tilt, at, size, w, h); });
        return times.length;
    };

    const empty = dir => { fs.mkdirSync(dir, { recursive: true }); fs.readdirSync(dir).forEach(f => fs.unlinkSync(dir + f)); return dir; };
    // Mientras se hace: cuatro vistas del cuerpo y, si se dice dónde está, cuatro de la cara. Las junta «mirar.py vistas». pose: [animación, segundo]
    T.around = (id, at, size, face, pose) => {
        T.open(id);
        const dir = empty(OUT + id + '_vistas/'), turns = [0, 40, 90, 180];
        T.pose(...(pose || []));
        turns.forEach((turn, i) => T.shot(`${dir}a${i}.png`, turn, 6, at, size, 480, 600));
        if (face) [0, 40, 90, 160].forEach((turn, i) => T.shot(`${dir}b${i}.png`, turn, 4, face[0], face[1], 480, 480));
        return dir;
    };

    // Ocho momentos de un bicho pequeño, para mirar varios juntos con «mirar.py vistas <id> <id>»: Taller.eight('paper_frog', [0, 6, 2], 2.2, [['idle', 0, 40, 20], …])
    // Cada uno: animación, segundo, giro e inclinación. Si sobran huecos, se repite el último
    T.eight = (id, at, size, list, w = 400, h = 360) => {
        T.open(id);
        const dir = empty(OUT + id + '_vistas/');
        ['a0', 'a1', 'a2', 'a3', 'b0', 'b1', 'b2', 'b3'].forEach((f, i) => { const [name, t, turn, tilt] = list[Math.min(i, list.length - 1)]; T.pose(name, t); T.shot(`${dir}${f}.png`, turn, tilt, at, size, w, h); });
        return dir;
    };

    // Gente sencilla, varios a la vez mientras se hacen: Taller.fichas(['gon_body', 'quilate_body']) y «mirar.py vistas gon_body quilate_body», uno por fila. tall: con cuánto sitio, en bloques; más, para quien lleve algo grande encima
    T.fichas = (ids, pose = ['idle', 0], tall = 2.9) => ids.map(id => {
        T.open(id);
        const neck = Group.all.find(g => g.name === 'head').origin[1];
        return T.around(id, [0, neck - 6, 0], tall, [[0, neck + 5, 0], 1.3], pose);
    }).length;

    // Un vídeo: cada animación entera a 14 fotogramas por segundo, una detrás de otra. list: ['idle', ['wind_x', 'hit_x'], 'caw+fly', …]. Lo juntan «mirar.py video» y «mirar.py momentos»
    T.clip = (list, turn, tilt, at, size, w = 620, h = 560, from = 0) => {
        const dir = OUT + 'video/', saved = from ? JSON.parse(fs.readFileSync(dir + 'clip.json', 'utf8')).slice(0, from) : (empty(dir), []);
        for (const entry of list.flat()) { // 'echo+fly': un gesto de una sola parte, visto encima de otro
            const [name, over] = entry.split('+');
            const a = Animation.all.find(x => x.name === name), n = Math.max(1, Math.round(a.length * 14));
            for (let i = 0; i < n; i++) { T.pose(name, i / 14, over); T.shot(`${dir}${String(saved.length).padStart(4, '0')}.png`, turn, tilt, at, size, w, h); saved.push([name, i / 14]); }
        }
        fs.writeFileSync(dir + 'clip.json', JSON.stringify(saved));
        return saved.length; // lo que hay que pasar en from para seguir
    };

    // Momentos sueltos, para mirar posturas mientras se hacen: [['idle', 0], ['claws', 0.25], ['caw', 0.2, 'fly'], …]. Los junta «mirar.py momentos 1»
    T.few = (list, turn, tilt, at, size, w = 640, h = 480) => {
        const dir = empty(OUT + 'video/');
        list.forEach(([name, t, over], i) => { T.pose(name, t, over); T.shot(`${dir}${String(i).padStart(4, '0')}.png`, turn, tilt, at, size, w, h); });
        fs.writeFileSync(dir + 'clip.json', JSON.stringify(list.map(x => x.slice(0, 2))));
        return list.length;
    };

    // Un grupo en negro, antes de vestirlo: cada modelo entero a la misma escala y, de cerca, desde dos lados. Qué modelos y en qué postura, en siluetas.json; las junta siluetas.py.
    T.blacks = (group, side = 900) => {
        const g = JSON.parse(fs.readFileSync(REPO + 'art_templates/modelos/siluetas.json', 'utf8'))[group], dir = empty(OUT + group + '_siluetas/');
        for (const c of g.modelos) {
            T.open(c.id);
            T.pose(...c.pose);
            const k = c.doble ? 2 : 1; // hecho al doble: 32 unidades por bloque
            T.shot(`${dir}${c.id}_escala.png`, ...(c.escala || c.vistas[0]), c.centro, g.ventana * k, side, side);
            c.vistas.forEach(([turn, tilt, ...pose], i) => { if (pose.length) T.pose(...pose); T.shot(`${dir}${c.id}_${i}.png`, turn, tilt, c.centro, c.cerca * k, side, side); }); // una vista puede traer su postura
        }
        return g.modelos.length;
    };

    // Todas las fotos de la lámina, según laminas.json. Las junta lamina.py.
    T.sheet = id => {
        T.open(id);
        const all = JSON.parse(fs.readFileSync(REPO + 'art_templates/modelos/laminas.json', 'utf8')), c = { ...all[''], ...all[id] }, dir = OUT + id + '_lamina/';
        fs.mkdirSync(dir, { recursive: true });
        fs.readdirSync(dir).forEach(f => fs.unlinkSync(dir + f)); // rmSync borra más tarde, aquí dentro: se llevaría las nuevas
        const fused = id.endsWith('_fusion'), views = c.vistas || [[0, 6], [90, 6], [180, 8], [35, 16]];
        if (fused) T.wear(); else if (!c.al_lado) T.dummy(...c.jugador);
        if (c.suelo) T.floor(c.suelo);
        T.pose(c.pose, 0);
        views.forEach(([turn, tilt], i) => {
            const a = turn * Math.PI / 180, right = [-Math.cos(a), 0, -Math.sin(a)], far = c.al_lado || 0; // al_lado: el jugador, siempre a la derecha de la foto y a la misma distancia que él
            if (far) T.dummy(right[0] * far, right[2] * far, (c.jugador || [])[2]);
            T.shot(dir + 'vista_' + i + '.png', turn, tilt, c.centro.map((v, j) => v + right[j] * far * 0.36), c.alto, 480, 440);
        });
        if (!fused) T.undummy();
        if (c.suelo) T.floor(c.suelo);
        const poses = c.posturas ? c.posturas.momentos : []; // momentos sueltos en grande, que lamina.py repite en silueta
        poses.forEach(([name, t, over], i) => { T.pose(name, t, over); T.shot(dir + 'postura_' + i + '.png', c.posturas.giro || 0, c.posturas.picado || 6, c.posturas.centro || c.centro, c.posturas.alto || c.alto, Math.floor(1920 / poses.length), 440); });
        for (const [k, a] of c.animaciones.entries()) {
            const length = Animation.all.find(x => x.name === a.id).length, n = 8, loop = Animation.all.find(x => x.name === a.id).loop === 'loop';
            const times = a.tiempos || Array.from({ length: n }, (_, i) => length * i / (loop ? n : n - 1));
            T.strip(dir + 'anim_' + String(k).padStart(2, '0'), a.id, times, a.giro === undefined ? c.giro : a.giro, a.picado === undefined ? 8 : a.picado, a.centro || c.centro, a.alto || c.alto_animacion, c.ancho || 240, 220, a.cogido, a.encima_de);
            if (a.cogido) T.undummy(); // ancho: para lo que ocupa mucho a los lados, con menos fotogramas
        }
        T.undummy();
        T.pose();
        return fs.readdirSync(dir).length;
    };

    // La gente sencilla, junta en una lámina: de cada uno, cuatro vistas con un jugador al lado y ocho momentos. Lo que sale de cada grupo, en grupos.json. Las junta «lamina.py grupo:<nombre>».
    // from: por cuál seguir, si son muchos para una sola llamada; most: cuántos en esta. Devuelve por cuál va.
    T.group = (name, from = 0, most = 4) => {
        const all = JSON.parse(fs.readFileSync(REPO + 'art_templates/modelos/grupos.json', 'utf8')), c = { ...all[''], ...all[name] }, ids = Object.keys(c.gente);
        for (const id of ids.slice(from, from + most)) {
            T.open(id);
            const dir = empty(OUT + id + '_lamina/'), own = { ...c, ...(c.cambios || {})[id] };
            T.pose('idle', 0);
            [[0, 6], [35, 14], [90, 6], [180, 8]].forEach(([turn, tilt], i) => {
                const a = turn * Math.PI / 180, right = [-Math.cos(a), 0, -Math.sin(a)];
                T.dummy(right[0] * own.al_lado, right[2] * own.al_lado, 0.9375 / own.escala);
                T.shot(`${dir}vista_${i}.png`, turn, tilt, own.centro.map((v, j) => v + right[j] * own.al_lado * 0.42), own.alto, 480, 440);
            });
            T.undummy();
            own.momentos.forEach(([a, t, turn], i) => { T.pose(a, t); T.shot(`${dir}momento_${i}.png`, turn, 8, own.centro, own.alto * 1.06, 240, 220); });
            T.pose();
        }
        return `${Math.min(ids.length, from + most)} de ${ids.length}`;
    };

    // Un grupo entero en movimiento, todos a la vez y cada uno a su tamaño de verdad: dan una vuelta quietos y andando, y luego pegan, lanzan y saludan.
    // Las junta «mirar.py desfile <nombre> salida.webp». from y most: por cuál seguir y cuántos en esta llamada.
    T.parade = (name, from = 0, most = 3, high = 3) => {
        const all = JSON.parse(fs.readFileSync(REPO + 'art_templates/modelos/grupos.json', 'utf8')), c = { ...all[''], ...all[name] }, ids = Object.keys(c.gente), FPS = 12;
        const acts = [['idle', 2, -25, 155], ['walk', 2, 155, 335], ['idle', 0.25, 335, 395], ['attack', 0.6, 395, 395], ['idle', 0.3, 395, 395], ['cast', 1, 395, 395], ['idle', 0.25, 395, 340], ['greet', 1.5, 340, 340]];
        for (const id of ids.slice(from, from + most)) {
            T.open(id);
            const dir = empty(OUT + id + '_desfile/'), k = ({ ...c, ...(c.cambios || {})[id] }).escala, size = high / k;
            let n = 0;
            for (const [move, long, a, b] of acts) {
                const L = Animation.all.find(x => x.name === move).length, N = Math.round(long * FPS);
                for (let i = 0; i < N; i++) { T.pose(move, (i / FPS) % L); T.shot(`${dir}${String(n++).padStart(3, '0')}.png`, a + (b - a) * i / N, 8, [0, size * 8 - 3.2 / k, 0], size, 300, 330); }
            }
            T.pose();
        }
        return `${Math.min(ids.length, from + most)} de ${ids.length}`;
    };

    // Las caras de un grupo, de cerca y de frente, medio lado y espalda. Las junta «mirar.py caras <nombre>». high: a qué altura, contando desde el cuello
    T.faces = (name, high = 4.5, size = 1.15) => {
        const ids = Object.keys(JSON.parse(fs.readFileSync(REPO + 'art_templates/modelos/grupos.json', 'utf8'))[name].gente), dir = empty(OUT + name + '_caras/');
        ids.forEach((id, n) => {
            T.open(id);
            T.pose('idle', 0);
            const y = Group.all.find(g => g.name === 'head').origin[1] + high;
            [0, 40, 150].forEach((turn, i) => T.shot(`${dir}${String(n).padStart(2, '0')}_${i}.png`, turn, 8, [0, y, 0], size, 300, 300));
            T.pose();
        });
        return ids.length;
    };

    // ── Un jugador de pega. No es parte del modelo: se quita antes de guardar ─
    // [color, tamaño, centro, hueso, pivote]
    const BODY = [
        [0xC99A78, [8, 8, 8], [0, 28, 0], 'head', [0, 24, 0]], [0x4A3222, [8.6, 3, 8.6], [0, 31, 0.2], 'head', [0, 24, 0]],
        [0x3E8FA8, [8, 12, 4], [0, 18, 0], 'body', [0, 12, 0]],
        [0xC99A78, [4, 12, 4], [6, 18, 0], 'right_arm', [5, 22, 0]], [0xC99A78, [4, 12, 4], [-6, 18, 0], 'left_arm', [-5, 22, 0]],
        [0x3B4274, [4, 12, 4], [2, 6, 0], 'right_leg', [2, 12, 0]], [0x3B4274, [4, 12, 4], [-2, 6, 0], 'left_leg', [-2, 12, 0]],
    ];
    const solid = (color, size) => { const o = new THREE.Mesh(new THREE.BoxGeometry(...size), new THREE.MeshLambertMaterial({ color })); o.name = 'taller_dummy'; return o; };
    const light = () => {
        const g = new THREE.Object3D(), sun = new THREE.DirectionalLight(0xffffff, 0.2);
        sun.position.set(-60, 120, -90);
        g.add(new THREE.AmbientLight(0xffffff, 0.2), sun);
        g.name = 'taller_dummy';
        scene.add(g);
    };
    // Al lado, para ver el tamaño.
    T.dummy = (x, z, scale = 0.9375, y = 0) => {
        T.undummy();
        light();
        const g = new THREE.Object3D();
        g.name = 'taller_dummy';
        for (const [color, size, at] of BODY) { const o = solid(color, size); o.position.set(...at); g.add(o); }
        g.scale.setScalar(scale);
        g.position.set(x, y, z);
        scene.add(g);
    };
    // Un trozo de suelo, para lo que sale de debajo. half: lo que mide hacia cada lado.
    T.floor = half => { let lit = false; scene.traverse(o => { lit = lit || o.name === 'taller_dummy'; }); if (!lit) light(); const o = solid(0x5E7A4A, [half * 2, 48, half * 2]); o.position.set(0, -24, 0); scene.add(o); };
    // De pie donde esté un hueso en este momento: la persona que alguien lleva cogida.
    T.carry = (bone, scale) => {
        scene.updateMatrixWorld(true);
        const p = new THREE.Vector3().setFromMatrixPosition(Group.all.find(g => g.name === bone).mesh.matrixWorld);
        T.dummy(p.x, p.z, scale, p.y);
    };
    // Dentro de las piezas de fusión, moviéndose con ellas.
    T.wear = () => {
        T.undummy();
        light();
        for (const [color, size, at, bone, pivot] of BODY) {
            const o = solid(color, size);
            o.position.set(at[0] - pivot[0], at[1] - pivot[1], at[2] - pivot[2]);
            Group.all.find(g => g.name === bone).mesh.add(o);
        }
    };
    T.undummy = () => {
        const old = [];
        scene.traverse(o => { if (o.name === 'taller_dummy') old.push(o); });
        old.forEach(o => o.parent && o.parent.remove(o));
    };

    window.Taller = T;
    return Object.keys(T);
})();
