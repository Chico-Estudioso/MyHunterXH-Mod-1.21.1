// Se ejecuta dentro de Blockbench (con risky_eval), después de «python hacer.py todos»:
//     new Function('require', 'REPO', require('fs').readFileSync(REPO + 'art_templates/objetos/blockbench.js', 'utf8'))(require, REPO)
// y en dos llamadas más, porque las texturas tardan un momento en cargarse:   Objetos.load()   y   Objetos.save()     (o con los que se quieran: Objetos.load(['hunter_phone']))
// Al acabar: python hacer.py poner. La receta: docs/blockbench/RECETA-OBJETOS.md.
(() => {
    const fs = require('fs'), O = {}, OUT = REPO + 'build/objetos/held/', ASSETS = REPO + 'src/main/resources/assets/myhunterxh/', MODELS = ASSETS + 'models/item/held/', ART = ASSETS + 'textures/item/held/';
    const all = () => fs.readdirSync(OUT).filter(f => f.endsWith('.json')).map(f => f.replace('.json', ''));

    O.load = (ids = all()) => {
        for (const d of [MODELS, ART]) fs.mkdirSync(d, { recursive: true });
        return ids.map(id => {
            const old = ModelProject.all.find(p => p.name === id);
            if (old) { old.saved = true; old.close(true); }
            for (const end of ['.png', '_vivo.png', '_vivo.png.mcmeta']) if (fs.existsSync(OUT + id + end)) fs.copyFileSync(OUT + id + end, ART + id + end);
            const spec = JSON.parse(fs.readFileSync(OUT + id + '.json', 'utf8'));
            newProject(Formats.java_block);
            Project.name = id;
            Codecs.java_block.parse(JSON.parse(JSON.stringify(spec)), (MODELS + id + '.json').split('/').join(require('path').sep));
            // Blockbench llama «light_emission» a lo que brilla. En 1.21.1 se escribe de otra manera, y de eso se encarga «hacer.py poner».
            spec.elements.forEach((e, i) => { if (e.neoforge_data) Cube.all[i].light_emission = e.neoforge_data.block_light; });
            const film = OUT + id + '_vivo.png.mcmeta';
            if (fs.existsSync(film)) {
                const a = JSON.parse(fs.readFileSync(film, 'utf8')).animation, t = Texture.all.find(x => x.id === '1');
                t.frame_time = a.frametime;
                t.frame_interpolate = !!a.interpolate;
            }
            return [id, Cube.all.length, Texture.all.map(t => t.id + ':' + t.name).join(' ')];
        });
    };

    O.save = (ids = all()) => ids.map(id => {
        const p = ModelProject.all.find(x => x.name === id);
        if (Project !== p) p.select();
        const lost = Texture.all.filter(t => t.error);
        if (lost.length) throw Error(id + ': no se ha cargado ' + lost.map(t => t.name));
        fs.writeFileSync(MODELS + id + '.json', Codecs.java_block.compile({ prevent_dialog: true, cube_name: true }));
        // Dentro del .bbmodel van las texturas, no la ruta de tu ordenador.
        const file = JSON.parse(Codecs.project.compile({ compressed: false }));
        for (const t of file.textures) { delete t.path; delete t.relative_path; delete t.folder_path; }
        fs.mkdirSync(REPO + 'art/blockbench/objetos', { recursive: true });
        fs.writeFileSync(REPO + 'art/blockbench/objetos/' + id + '.bbmodel', JSON.stringify(file));
        Project.saved = true;
        return [id, Cube.all.length, fs.statSync(MODELS + id + '.json').size];
    });

    O.close = (ids = all()) => ids.map(id => { const p = ModelProject.all.find(x => x.name === id); if (p) { p.saved = true; p.close(true); } return id; }).length;
    window.Objetos = O;
})();
