import com.google.gson.*;
import com.myhunterxh.client.aura.AuraPainter;
import com.myhunterxh.client.hatsu.*;
import com.myhunterxh.client.pose.*;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.IntStream;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Ensaya un Hatsu fuera del juego: pone a quien lo lanza con su gesto, a quien lo recibe con su sacudida, el suelo que se abre y la cámara, y llama al mismo dibujo que usará el juego.
 * Lo que necesita saber de cada uno está en hatsus.json, en «ensayos», y lo de las Maus, en maus.json. Lo llama dibujar.py.
 */
public final class Ensayo {

    /** Lo que se apunta de cada Hatsu en hatsus.json. */
    static final class Papel {
        /** La clase que lo dibuja: una de client/hatsu o una plantilla. */
        String dibujo;
        /** Los modelos del taller que usa, y cuál se enseña solo: su centro, en píxeles, y desde cuántos bloques. */
        String[] modelos = {};
        double[] centro = {0, 16, 0};
        double lejos = 3.6;
        /** El gesto, y si al soltar se queda en «channel» lo que dure. */
        String gesto;
        boolean mantiene;
        /** El gesto del segundo toque. */
        String gesto2;
        /** Lo que tarda en llenarse, lo que se espera llena, y lo que dura una vez soltado, en segundos. */
        double carga, espera, dura;
        /** A cuántos bloques está quien lo recibe, y hasta dónde llega. */
        double distancia = 4.6, alcance = 5;
        /** Cuándo le da. Sin él, no le da. */
        double golpe = -1;
        /** Lo que lo echa hacia atrás y lo que lo levanta: sin carga, y lo que suma la carga entera. */
        double[] empuje = {0, 0}, alza = {0, 0};
        /** Cuándo se abre el suelo y el radio del cráter: sin carga, y lo que suma la carga entera. */
        double rompe = -1;
        double[] crater;
        /** Los bloques que baja el centro del cráter, y si se abre bajo quien lo lanza en vez de bajo quien lo recibe. */
        int hondo = 1;
        boolean propio;
        /** Desde cuándo se enseña, si lo de antes ya se ve en otra de sus maneras. Solo lo mira dibujar.py. */
        double empieza;
        /** Cuándo da el segundo toque, en los que van en dos. */
        double segundo = -1;
        /** Quien lo lanza sale volando hacia delante, o quien lo recibe hacia él: cuándo, lo que tarda, cuántos bloques y lo alto que sube. */
        double[] vuela, viene;
        /** Un segundo salto, como {@code vuela}. */
        double[] vuela2;
        /** Lo que avisa el servidor después: cuándo, y con qué {@code mode}. Con {@code otra}, el primero ya va aquí y cada uno empieza el dibujo de cero. Con {@code punto}, si cada uno es en un sitio, también x, y, z. */
        double[][] avisos = {};
        boolean otra;
        /** Lo que le tiran y aparta: cuándo, dónde (x, y, z) y, si lo para, cuánto lo aguanta. Se ve venir una piedra, y adónde se va. */
        double[][] rebotes = {};
        /** Lo mismo, pero sin piedra: a quién ha pinchado, y dónde. */
        double[][] pinchazos = {};
        /** Con {@code segundo}: lo que lo echa hacia atrás y lo que lo levanta el segundo golpe, y cuándo da. */
        double[] remate;
        /** Otros que están cerca, en [x, z]. */
        double[][] otros = {};
        /** En los que pueden perder a alguno: cuándo, y cuál de {@code otros}. */
        double[][] pierde = {};
        /** En los que se mantienen, cada cuánto vuelve a hacer algo. */
        double pulso;
        /** Los que no se cargan pero suben mientras se mantienen: lo que tardan en llegar a lo más alto. */
        double sube;
        /** Cuál de sus maneras se enseña, si tiene varias. */
        int modo;
        /** Quien lo recibe es de los suyos: ni se duele ni se enciende. */
        boolean cura;
        /** Las criaturas que saca: en el juego son entidades y las dibuja su modelo. Están también entre los {@code otros}, por su pecho. */
        Criatura[] criaturas = {};
        /** Cuándo deja de verse quien lo lanza, y hacia dónde se va andando: cuándo, y hasta qué x y qué z. */
        double desaparece = 1e9;
        double[] anda;
        /** Quien lo lanza lleva algo en la mano, y hasta cuándo se le ve en ella. */
        double lleva = -1e9;
        /** En vez de alguien, delante hay un bloque. */
        boolean bloque;
        /** El dibujo de otro tipo que sale a la vez, ribeteado de velo (la Mano ajena), con su color. */
        String ajena, ajenaColor = "FFFFFF";
        /** Lo que lleva guardado, por su color, y cuál tiene delante. */
        String[] guarda = {};
        int elige;
        /** Cuándo cae quien lo recibe, como caen en Minecraft. */
        double muere = 1e9;
        /** Por dónde va quien lo lanza: cuándo, y en qué x, y, z. Si anda, mueve las piernas. */
        double[][] camina = {};
        /** Hacia dónde mira en cada golpe de los suyos: cuándo, giro e inclinación, en radianes. Para los que siguen la mirada. Con un cuarto número, lo que se vuelve la cámara por tus ojos: lo que se deja atrás solo se ve así. */
        double[][] mira = {};
        /** Lo que mira hacia abajo al lanzarlo, en grados. */
        double apunta;
        /** Dónde se clava lo que lanza, si no es en quien lo recibe. */
        double[] clava;
        /** El agua que pone el juego: cuándo, hasta qué radio llega y a qué altura. Y a qué altura nadan en ella los demás. */
        double[][] agua = {};
        double flota;
        /** Cuándo le pegan a quien lo lanza. */
        double[] pega = {};
        /** El punto al que ha dado, si no es alguien ni un bloque de delante; y las paredes que hay, de ladrillo (x, y, z del centro, ancho, alto y fondo, y si no están siempre, desde cuándo y hasta cuándo). */
        double[] punto;
        /** Con {@code segundo}: dónde llega lo que ha soltado, si no es a los pies de quien lo recibe. */
        double[] llega;
        double[][] paredes = {};
        /** De qué son los bloques que pone el juego: bambú, oro o tronco. */
        String material = "bambu";
        /** Otros dibujos suyos que saltan solos mientras el primero sigue: cuándo, con qué {@code mode}, dónde (x, y, z) y lo que dura cada uno. En el juego cada uno es un aviso aparte ({@link HatsuFx#springs}). */
        double[][] sueltos = {};
        /** Quien lo recibe llega andando: cuándo echa a andar, lo que tarda y cuántos bloques. */
        double[] pasea;
        /** Quien lo recibe se queda colgado: cuándo empieza a subir, lo que tarda, los bloques y cuándo cae. */
        double[] cuelga;
        /** Cuándo intenta pegar quien lo recibe, y adónde se le va el brazo, en radianes. */
        double[] ataca;
        /** Lo que tiembla la cámara con el golpe. */
        double temblor = 0.4;
        /** Cuándo empieza a apartarse la cámara «lado»: más tarde, si lo primero que pasa hay que verlo de cerca. */
        double aparta = -0.45;
        /** La cámara: ojo, a dónde mira y ángulo. «lado» empieza en el primero y se aparta hasta el segundo. */
        double[][] cerca = {{-5.3, 2.0, 1.4}, {-0.2, 1.15, -0.75}, {42}}, lado = {{-6.0, 1.9, 0.6}, {0, 1.15, -0.45}, {-9.8, 3.0, 0.3}, {0, 1.15, 2.2}, {40}};
    }

    /** Una criatura: su modelo, por dónde va (cuándo, x, y, z), hacia dónde mira parada, en grados (0, hacia delante), qué hace («cuándo animación») y dónde tiene el pecho. */
    static final class Criatura {
        String modelo;
        double[][] va = {{0, 0, 0, 0}};
        double mira, pecho = 0.8, tam = 1, brillo = 0.8;
        /** Cuándo deja de estar entre los suyos: se ha roto, ha llegado o se le ha acabado el tiempo. Su último gesto se sigue viendo hasta {@code hasta}. */
        double cae = 1e9;
        /** El hueso de la cabeza y dónde tiene los ojos, en píxeles del modelo: si es el cuerpo en el que va metido quien lo lanza. */
        String cabeza;
        double[][] ojos = {};
        String[] hace = {"0 idle"};
        /** Su color, si va teñida, y hasta cuándo está. */
        String tinte = "FFFFFF";
        double hasta = 1e9;

        /** Hacia dónde mira: adonde anda, y si no anda, adonde se le diga. Se gira en un cuarto de segundo. */
        double yaw(double t) {
            double x = 0, z = 0;
            for (int k = 0; k < 6; k++) {
                double[] d = sub(along(va, t - 0.05 * k + 0.05), along(va, t - 0.05 * k));
                double l = Math.hypot(d[0], d[2]);
                x += l > 0.02 ? d[0] / l : Math.sin(Math.toRadians(mira)) * 0.9;
                z += l > 0.02 ? d[2] / l : Math.cos(Math.toRadians(mira)) * 0.9;
            }
            return Math.atan2(x, z);
        }

        void draw(Escena s, Bicho b, double t, int shine) {
            String clip = null;
            double since = 0;
            for (String h : hace) {
                String[] w = h.split(" ");
                if (t >= Double.parseDouble(w[0])) { clip = w[1]; since = t - Double.parseDouble(w[0]); }
            }
            if (clip == null || t > hasta) return;
            double[] at = along(va, t);
            if (at[1] < 1.5) s.shadow(s.ground, at[0], at[2], 0.5 * tam);
            b.draw(s, mul(mul(move(at), turn(0, yaw(t) + Math.PI, 0)), scale(tam / 16)), clip, since, Integer.parseInt(tinte, 16), shine, brillo);
        }
    }

    final Papel papel;
    final Map<String, Bicho> bichos = new HashMap<>();
    final HatsuFx fx;
    final Escena.Tex skin, foe;
    final Map<String, Escena.Modelo> models = new HashMap<>();
    final Map<String, PoseClip> clips = new HashMap<>();
    final Escena.Place place;
    final int rgb;
    final double full;

    Ensayo(File repo, String id, Escena.Place place, int rgb, double full, String who) throws Exception {
        JsonObject all = new JsonObject();
        for (String from : new String[] {"hatsus", "maus"}) JsonParser.parseString(Files.readString(new File(repo, "art_templates/hatsus/" + from + ".json").toPath())).getAsJsonObject().getAsJsonObject("ensayos").entrySet().forEach(x -> all.add(x.getKey(), x.getValue()));
        String[] name = id.split("/"); // «aura_web/gancho»: otra de sus maneras, que solo dice lo que cambia
        if (!all.has(name[0])) throw new IllegalArgumentException(id + " no tiene ensayo en hatsus.json ni en maus.json");
        JsonObject how = all.getAsJsonObject(name[0]);
        if (name.length > 1) how.getAsJsonObject("otras").getAsJsonObject(name[1]).entrySet().forEach(x -> how.add(x.getKey(), x.getValue()));
        papel = new Gson().fromJson(how, Papel.class);
        Class<?> type;
        try { type = Class.forName("com.myhunterxh.client.hatsu." + papel.dibujo); }
        catch (ClassNotFoundException e) { type = Class.forName(papel.dibujo); }
        fx = (HatsuFx) type.getDeclaredConstructor().newInstance();
        File assets = new File(repo, "src/main/resources/assets/myhunterxh"), skins = new File(assets, "textures/entity");
        skin = Escena.Tex.read(new File(skins, who + ".png"));
        foe = Escena.Tex.read(new File(skins, "cazador_renegado.png"));
        for (String m : papel.modelos) models.put(m, new Escena.Modelo(new File(repo, "build/modelos"), m));
        for (Criatura b : papel.criaturas) if (!bichos.containsKey(b.modelo)) bichos.put(b.modelo, new Bicho(new File(repo, "build/modelos"), b.modelo));
        // Los gestos del juego y, encima, los que aún están a prueba.
        for (File f : new File[] {new File(assets, "player_animations/nen_cast.animation.json"), new File(repo, "art_templates/hatsus/gestos.json")}) clips.putAll(PoseClip.parseAll(JsonParser.parseString(Files.readString(f.toPath())).getAsJsonObject()));
        this.place = place;
        this.rgb = rgb;
        this.full = papel.carga > 0 ? full : 1;
    }

    double start() { return -(full * papel.carga + (full >= 1 ? papel.espera : 0)); }

    Escena draw(int w, int h, double t, String camera) {
        Escena s = new Escena(w, h, place);
        s.skin = skin;
        s.models = models;
        boolean mine = camera.equals("ojos"), empty = camera.equals("nadie"); // sin nadie delante, ni suelo que se rompa
        aim(s, t, camera);
        Cast c = new Cast();
        c.t = t;
        c.since = t - start();
        c.charge = (float) (papel.carga > 0 ? Math.max(0, Math.min(full, c.since / papel.carga)) : 1);
        if (papel.sube > 0) c.charge = (float) clamp(Math.min(t, papel.dura) / papel.sube);
        c.mode = papel.pulso > 0 ? (int) (Math.max(0, t) / papel.pulso) % 4 : papel.modo;
        c.over = papel.carga > 0 && full >= 1 ? (float) (c.since - papel.carga) : -1;
        int last = -1;
        for (int k = 0; k < papel.avisos.length; k++) if (t >= papel.avisos[k][0]) last = k;
        if (papel.otra && last >= 0) c.since = c.t = t - papel.avisos[last][0];
        if (last >= 0) c.mode = (int) papel.avisos[last][1];
        c.clock = t;
        c.bites = java.util.stream.Stream.concat(Arrays.stream(papel.rebotes), Arrays.stream(papel.pinchazos)).filter(b -> t >= b[0]).map(b -> new double[] {b[1], b[2], b[3], b[0] - (t - c.t)}).toArray(double[][]::new);
        if (papel.apunta != 0) c.aim = new double[] {0, -Math.sin(Math.toRadians(papel.apunta)), Math.cos(Math.toRadians(papel.apunta))};
        s.walls = Arrays.stream(papel.paredes).filter(b -> b.length < 8 || t >= b[6] && t < b[7]).map(b -> new double[] {b[0], b[1], b[2], b[3] / 2, b[4] / 2, b[5] / 2}).toList();
        c.lasts = papel.dura;
        c.kept = Arrays.stream(papel.guarda).mapToInt(x -> Integer.parseInt(x, 16)).toArray();
        c.front = papel.elige;
        c.reach = papel.alcance;
        c.rgb = rgb;
        c.seed = 8;
        c.beat = (int) Math.floor(t * AuraPainter.BEATS) + 400;
        c.mine = mine;
        c.stance = c.since < 0 ? AuraPainter.Shape.REN : t < 0 ? AuraPainter.Shape.REN : AuraPainter.Shape.TEN;
        c.struck = empty ? null : papel.punto != null ? papel.punto : new double[] {0, 0, papel.distancia};
        s.golden = fx.makes() != null;
        if (papel.clava != null) c.struck = papel.clava;
        if (papel.camina.length > 0) c.grid = move(0, papel.camina[0][2], 0);
        c.again = papel.pulso > 0 ? t < 0 || t > papel.dura ? -1 : t % papel.pulso : papel.segundo < 0 || t < papel.segundo ? -1 : t - papel.segundo;
        if (last >= 0 && !papel.otra) c.again = t - papel.avisos[last][0];
        c.others = Arrays.stream(empty ? new double[0][] : papel.otros).map(o -> new double[] {o[0], c.tall, o[1]}).toArray(double[][]::new);
        if (!empty) for (double[] p : papel.pierde) if (t >= p[0]) { // ya no está entre los suyos, y se sabe dónde se quedó
            double[] o = papel.otros[(int) p[1]], at = {o[0], c.tall, o[1]};
            c.others = Arrays.stream(c.others).filter(x -> !Arrays.equals(x, at)).toArray(double[][]::new);
            c.bites = java.util.stream.Stream.concat(Arrays.stream(c.bites), java.util.stream.Stream.of(new double[] {o[0], 0, o[1], p[0]})).toArray(double[][]::new);
        }
        if (!empty && papel.criaturas.length > 0) c.others = java.util.stream.Stream.concat(Arrays.stream(c.others), Arrays.stream(papel.criaturas).filter(b -> t <= Math.min(b.hasta, b.cae)).map(b -> add(along(b.va, t), new double[] {0, b.pecho, 0}, 1))).toArray(double[][]::new);
        if (!empty && fx.loses()) for (Criatura b : papel.criaturas) if (t >= b.cae) { double[] at = along(b.va, b.cae); c.bites = java.util.stream.Stream.concat(Arrays.stream(c.bites), java.util.stream.Stream.of(new double[] {at[0], at[1], at[2], b.cae})).toArray(double[][]::new); }
        if (!empty && fx.tracks() > 0) c.tracks = IntStream.range(0, papel.criaturas.length).boxed().flatMap(i -> IntStream.range(0, (int) Math.ceil(20 * Math.max(0, Math.min(t, fx.tracks())))).filter(k -> t - k / 20.0 <= papel.criaturas[i].cae)
                .mapToObj(k -> { double[] at = along(papel.criaturas[i].va, t - k / 20.0); return new double[] {at[0], at[1], at[2], k / 20.0, i}; })).toArray(double[][]::new);
        if (!empty && papel.llega != null && c.again >= 0) c.struck = papel.llega;
        double middle = papel.propio ? 0 : (int) papel.distancia;
        c.spot = empty ? null : new double[] {0.5, 0, Math.floor(middle) + 0.5};
        for (double hit : papel.pega) if (t >= hit && t < hit + 0.5) c.hurt = t - hit;
        c.crater = empty || papel.crater == null ? 0 : (int) (papel.crater[0] + full * papel.crater[1]);
        boolean open = c.crater > 0 && t >= papel.rompe;
        s.ground = (x, z) -> {
            double far = Math.hypot(x, z - middle) / (c.crater + 0.5);
            return !open || far > 1 ? 0 : -papel.hondo;
        };
        s.ground(s.ground, 0, c.crater > 8 ? (int) middle : 2, c.crater > 8 ? 30 : 22);

        if (papel.agua.length > 0) pool(s, along(papel.agua, t), c.beat);

        // Quien lo lanza
        c.feet = new double[] {0, fallen(s.ground.high(0, 0), t - papel.rompe) + flown(t)[1], flown(t)[0]};
        c.run = scaled(sub(new double[] {0, 0, flown(t)[0]}, new double[] {0, 0, flown(t - 0.05)[0]}), 20);
        if (papel.camina.length > 0) {
            c.feet = along(papel.camina, t);
            c.run = scaled(sub(c.feet, along(papel.camina, t - 0.05)), 20);
        }
        if (fx.treads() > 0) c.trod = IntStream.range(0, (int) Math.ceil(20 * Math.min(t, fx.treads()))).mapToObj(k -> { double[] at = stood(t - k / 20.0); return new double[] {at[0], at[1], at[2], k / 20.0}; }).toArray(double[][]::new);
        c.swings = Arrays.stream(fx.swings()).mapToObj(when -> {
            double[] at = papel.camina.length > 0 ? along(papel.camina, Math.min(t, when)) : c.feet, eyes = papel.mira.length > 0 ? along(papel.mira, Math.min(t, when)) : new double[2];
            return new double[] {at[0], at[1], at[2], eyes[0], eyes[1]};
        }).toArray(double[][]::new);
        float[][] parts = Escena.stand();
        String each = c.again < 0 ? papel.otra && last > 0 ? fx.gesture(c.mode) : null : fx.gesture(c.mode) != null ? fx.gesture(c.mode) : papel.gesto2;
        boolean second = each != null;
        PoseClip clip = second ? clips.get(each + ".release") : clips.get(papel.gesto + (t < 0 ? ".charge" : papel.mantiene && t < papel.dura ? ".channel" : ".release"));
        double stays = fx.holds(), paused = stays > 0 && !papel.mantiene && t > stays ? fx.busy(c) ? stays : Math.max(stays, t - c.lasts + stays) : t; // el gesto se queda quieto mientras dura, como en el juego
        if (clip != null && c.since >= 0) PoseRig.solve(parts, clip.sample((float) (!second && paused != t ? paused : second ? papel.otra ? c.t : c.again : t < 0 ? c.since : papel.mantiene && t >= papel.dura ? t - papel.dura : papel.otra ? c.t : t)), papel.mantiene && t < papel.dura ? (float) smooth(t / 0.12) : 1, 1, 0);
        double pace = Math.hypot(c.run[0], c.run[2]);
        String kept = fx.poses(c); // el que mantiene mientras lo tenga puesto, cuando acaba el de lanzarlo
        if (kept != null && !second && clip != null && t > clip.length() - 0.12) {
            parts = Escena.stand();
            PoseRig.solve(parts, clip.sample((float) t).blend(clips.get(kept + ".channel").sample((float) t), (float) smooth((t - clip.length() + 0.12) / 0.24)), 1, 1, 0);
        }
        if (papel.camina.length > 0 && pace > 0.5) for (int k = 0; k < 4; k++) parts[2 + k][3] += (float) (Math.sin(t * 9) * 0.7 * (k == 0 || k == 3 ? 1 : -1) * (k < 2 ? 0.6 : 1));
        c.body = Escena.placed(parts, c.feet[0], c.feet[1], c.feet[2], 0);
        if (papel.anda != null && t > papel.anda[0]) { // se va andando de donde estaba
            double gone = smooth((t - papel.anda[0]) / 1.1), step = Math.sin((t - papel.anda[0]) * 9) * 0.7 * (gone < 1 ? 1 : 0);
            float[][] walk = Escena.stand();
            for (int k = 0; k < 4; k++) walk[2 + k][3] = (float) (step * (k == 0 || k == 3 ? 1 : -1) * (k < 2 ? 0.7 : 1));
            c.feet = new double[] {papel.anda[1] * gone, 0, papel.anda[2] * gone};
            c.body = Escena.placed(walk, c.feet[0], 0, c.feet[2], gone < 1 ? Math.atan2(papel.anda[1], papel.anda[2]) * (1 - gone) : 0);
        }
        if (!empty) for (Criatura b : papel.criaturas) b.draw(s, bichos.get(b.modelo), t, AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.25F));
        for (Criatura b : papel.criaturas) if (b.cabeza != null && t <= b.hasta) c.eyes = Arrays.stream(b.ojos).map(p -> at(bichos.get(b.modelo).placed.get().get(b.cabeza), p)).toArray(double[][]::new);
        for (double[] b : papel.paredes) if (b.length < 8 || t >= b[6] && t < b[7]) s.block(mul(move(b[0], b[1], b[2]), scale(b[3] / 2, b[4] / 2, b[5] / 2)), Escena.BRICKS, 0xFFFFFF);
        for (double[] b : fx.built(c)) if (t >= b[4] && t < b[5]) s.block(mul(mul(c.grid, move(b[0], b[1] + (b[3] > 0 ? 0.25 : 0.5), b[2])), scale(0.5, b[3] > 0 ? 0.25 : 0.5, 0.5)), switch (papel.material) { case "oro" -> Escena.GOLD; case "tronco" -> Escena.LOG; default -> Escena.BAMBOO; }, 0xFFFFFF);
        if (t < papel.lleva && !fx.lends(c) && (fx.makes() == null || t >= 0)) s.item(held(s, c), 0xFFFFFF);
        if (!mine && t < papel.desaparece && !fx.hides(c)) { s.shadow(s.ground, c.feet[0], c.feet[2], 0.5); s.person(c.body, skin, 0xFFFFFF); }

        // Quien lo recibe
        if (empty) return finish(s, c, t, mine);
        if (papel.punto != null) {
            c.wall = true;
            c.target = last >= 0 && papel.avisos[last].length > 2 ? Arrays.copyOfRange(papel.avisos[last], 2, 5) : papel.punto;
            if (papel.llega == null || c.again < 0) c.struck = c.target;
            return finish(s, c, t, mine);
        }
        double after = papel.golpe < 0 ? -1 : t - papel.golpe, push = after < 0 ? 0 : (papel.empuje[0] + papel.empuje[1] * full) * (1 - Math.exp(-after * 4.5)), up = papel.alza[0] + papel.alza[1] * full;
        if (papel.avisos.length > 0 && papel.golpe >= 0 && (last >= 0 || papel.modo == 0)) after = last < 0 ? -1 : t - papel.avisos[last][0] - papel.golpe; // cada aviso, otra sacudida
        double[] pull = arc(papel.viene, t);
        if (papel.remate != null && t > papel.segundo + papel.remate[0]) { // el segundo golpe lo manda por los aires
            after = t - papel.segundo - papel.remate[0];
            push = papel.remate[1] * (1 - Math.exp(-after * 2.2));
            up = papel.remate[2];
        }
        double fz = papel.distancia + push - pull[0], fy = papel.flota + pull[1] + (after < 0 ? 0 : Math.max(s.floor(0, fz), Pieces.fall(0, (float) up, (float) s.floor(0, fz), (float) after)[0]));
        float[][] his = Escena.stand();
        if (papel.cuelga != null) {
            double[] sube = papel.cuelga;
            fy += t < sube[3] ? sube[2] * smooth((t - sube[0]) / sube[1]) : Math.max(0, sube[2] - 15 * (t - sube[3]) * (t - sube[3]));
            double hung = span(t, sube[0], sube[0] + 0.15) * (1 - span(t, sube[3], sube[3] + 0.2)), sway = Math.sin((t - sube[0]) * 7.5);
            for (int k = 0; k < 2; k++) { his[2 + k][5] += (float) ((k == 0 ? 1 : -1) * (0.75 + (k == 0 ? 0.35 : -0.35) * sway) * hung); his[4 + k][3] += (float) ((k == 0 ? 0.45 : -0.45) * sway * hung); }
        }
        if (papel.ataca != null && t > papel.ataca[0] - 0.35) {
            double wind = smooth((t - papel.ataca[0] + 0.35) / 0.25), swing = smooth((t - papel.ataca[0]) / 0.12), rest = 1 - smooth((t - papel.ataca[0] - 0.5) / 0.3);
            his[2][3] += (float) ((-2.3 * wind + 0.8 * swing) * rest);
            his[2][4] += (float) (papel.ataca[1] * swing * rest);
        }
        if (papel.pasea != null) {
            double left = 1 - span(t, papel.pasea[0], papel.pasea[0] + papel.pasea[1]);
            fz += papel.pasea[2] * left;
            if (left > 0 && left < 1) for (int k = 0; k < 4; k++) his[2 + k][3] += (float) (Math.sin(t * 9) * 0.7 * (k == 0 || k == 3 ? 1 : -1) * (k < 2 ? 0.6 : 1));
        }
        if (after >= 0 && !papel.cura) PoseRig.solve(his, hurt(), (float) (Math.min(1, after / 0.05) * (1 - smooth((after - 0.9) / 0.5)) * (up > 0 ? 1 : 0.35)), 1, 0);
        if (papel.bloque) s.cube(new double[] {0.5, 0.5, Math.floor(papel.distancia) + 0.5}, new double[3], 1, Escena.BRICKS, 0xFFFFFF);
        else s.shadow(s.ground, 0, fz, 0.5);
        if (papel.bloque) { c.wall = true; c.struck = new double[] {0.5, 0, Math.floor(papel.distancia) + 0.5}; }
        else if (t < papel.muere + 1) s.person(tipped(Escena.placed(his, 0, fy, fz, Math.PI), new double[] {0, fy, fz}, t - papel.muere), foe, t > papel.muere || after >= 0 && after < 0.4 && !papel.cura ? 0xFF9090 : 0xFFFFFF);
        c.target = papel.bloque ? c.struck : new double[] {0, fy, fz};
        for (double[] o : papel.otros) {
            double run = after < 0 ? 0 : push, far = Math.hypot(o[0], o[1]), x = o[0] + o[0] / far * run, z = o[1] + o[1] / far * run, y = papel.flota + (after < 0 ? 0 : Math.max(0, Pieces.fall(0, (float) up, 0, (float) after)[0]));
            s.shadow(s.ground, x, z, 0.5);
            s.person(Escena.placed(his, x, y, z, Math.atan2(o[0], o[1]) + Math.PI), foe, after >= 0 && after < 0.4 && !papel.cura ? 0xFF9090 : 0xFFFFFF);
        }

        return finish(s, c, t, mine);
    }

    /** Cae de lado, sobre los pies. */
    private static double[][] tipped(double[][] body, double[] feet, double ago) {
        double[] m = mul(mul(move(feet), turn(0, 0, Math.PI / 2 * smooth(ago / 0.5))), move(-feet[0], -feet[1], -feet[2]));
        return ago <= 0 ? body : Arrays.stream(body).map(b -> mul(m, b)).toArray(double[][]::new);
    }

    private HatsuFx other() {
        try { return (HatsuFx) Class.forName("com.myhunterxh.client.hatsu." + papel.ajena).getDeclaredConstructor().newInstance(); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private Escena finish(Escena s, Cast c, double t, boolean mine) {
        HatsuFx.Look look = mine || t >= papel.desaparece ? null : fx.aura(c);
        if (look != null) s.aura(look.feet()[0], look.feet()[1], look.feet()[2], 0, look.shape(), rgb, c.seed, c.beat, look.bulk(), look.focus());
        fx.carries(s, c);
        fx.draw(s, c);
        if (papel.ajena != null) {
            Cast own = c.dyed(Integer.parseInt(papel.ajenaColor, 16));
            own.mode = 0;
            other().draw(new VeilEdge(s), own);
        }
        for (double[] b : papel.sueltos) {
            Cast own = c.dyed(c.rgb);
            own.t = own.since = t - b[0];
            own.mode = (int) b[1];
            own.struck = own.target = new double[] {b[2], b[3], b[4]};
            own.lasts = b[5];
            own.again = -1;
            own.bites = own.others = new double[0][];
            if (own.t >= 0 && own.t <= fx.ends(own)) fx.draw(s, own);
        }
        for (double[] b : papel.rebotes) { // llega de fuera, y se va por donde la manda
            double ago = t - b[0];
            if (b.length > 4 && ago > 0) ago = Math.max(0.0001, ago - b[4]); // se queda parada un momento
            if (ago < -0.45 || ago > 0.6) continue;
            double[] at = {b[1], b[2], b[3]}, out = norm(sub(at, add(c.feet, new double[] {0, 0.9, 0}, 1))), away = norm(add(out, cross(out, new double[] {0, 1, 0}), 0.6));
            s.bit(add(at, ago < 0 ? out : away, 14 * Math.abs(ago)), new double[] {t * 11, t * 7, 0}, 0.3, Stage.Bit.STONE);
        }
        if (mine && fx.sleeves(c)) { // el brazo de Minecraft, que pega cuando le toca
            double hit = c.again < 0 || c.again > 0.3 ? 0 : Math.sin(Math.PI * Math.pow(c.again / 0.3, 0.6));
            s.held(true);
            fx.sleeve(s, c, 2, Pieces.forearm(s, c, add(add(add(s.eye(), s.right(), 0.62 - 0.42 * hit), s.up(), -0.52 + 0.16 * hit), s.ahead(), 1.0 + 0.35 * hit), norm(add(add(s.ahead(), s.up(), 0.42 - 0.2 * hit), s.right(), -0.28))));
            s.held(false);
        }
        return s;
    }

    /** Dónde está algo que va de punto en punto: {cuándo, lo demás…}. */
    private static double[] along(double[][] keys, double t) {
        int k = 0;
        while (k + 1 < keys.length && keys[k + 1][0] <= t) k++;
        double[] a = keys[k], b = keys[Math.min(k + 1, keys.length - 1)];
        double u = b[0] == a[0] ? 0 : clamp((t - a[0]) / (b[0] - a[0]));
        double[] out = new double[a.length - 1];
        for (int i = 0; i < out.length; i++) out[i] = a[i + 1] + (b[i + 1] - a[i + 1]) * u;
        return out;
    }

    /** Lo que ha volado en todos sus saltos. */
    private double[] flown(double t) { double[] a = arc(papel.vuela, t), b = arc(papel.vuela2, t); return new double[] {a[0] + b[0], a[1] + b[1]}; }

    /** Lo que lleva en la mano derecha, como lo lleva cualquiera: de pie y hacia delante. */
    private static double[] held(Escena s, Cast c) {
        double[] hand = c.hand(s, 1), up = c.mine ? s.up() : norm(sub(at(c.body[2], new double[] {-1, 0, 0}), at(c.body[2], new double[] {-1, 10, 0}))), front = c.mine ? s.ahead() : norm(way(c.body[2], new double[] {0, 0, -1}));
        double[] tip = norm(add(front, up, 0.55));
        return Pieces.wield(add(hand, tip, c.mine ? 0.25 : 0.42), tip, 0, 0, c.mine ? 0.7 : 0.95);
    }

    private static Pose hurt() {
        Pose p = new Pose();
        float[][] v = {{0, 0, 0, 0, 0, 0}, {-34, 0, 0, 0, 0, 0}, {20, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}, {-50, 10, 18, 0, 0, 0}, {-58, -10, -18, 0, 0, 0}, {-34, 0, 5, 0, 0, 0}, {-18, 0, -5, 0, 0, 0}};
        for (PoseBone b : PoseBone.values()) if (b.ordinal() < v.length) { System.arraycopy(v[b.ordinal()], 0, p.of(b), 0, 6); p.weight[b.ordinal()] = 1; }
        return p;
    }

    /** Lo que ha avanzado y lo que ha subido alguien que va por los aires. */
    private static double[] arc(double[] way, double t) {
        if (way == null || t < way[0]) return new double[] {0, 0};
        double u = clamp((t - way[0]) / way[1]);
        return new double[] {way[2] * (1 - Math.pow(1 - u, 1.6)), way[3] * 4 * u * (1 - u)};
    }

    /** Dónde tiene los pies, con su derecha y todo. */
    private double[] stood(double t) { return papel.camina.length > 0 ? along(papel.camina, t) : new double[] {0, flown(t)[1], flown(t)[0]}; }

    /** El agua del juego: la tapa y el canto. */
    private static void pool(Escena s, double[] how, int beat) {
        double r = how[0], high = how[1];
        s.wet = at -> Math.hypot(at[0], at[2]) < r && at[1] < high;
        if (r < 0.5 || high < 0.05) return;
        Print print = new Print(List.of("pool", beat % FxPainter.WATER_TURN), FxPainter.WATER, FxPainter.WATER, p -> FxPainter.water(p, 0x2F66D8, beat % FxPainter.WATER_TURN, 0.5F));
        for (int x = -(int) r - 1; x <= r; x++) for (int z = -(int) r - 1; z <= r; z++) {
            if (Math.hypot(x + 0.5, z + 0.5) > r) continue;
            s.glow(new double[][] {{x, high - 0.02, z}, {x + 1, high - 0.02, z}, {x + 1, high - 0.02, z + 1}, {x, high - 0.02, z + 1}}, com.myhunterxh.client.hatsu.Pieces.plain(0x2A5FC8), 0xFFFFFF, 0.45);
            s.glow(new double[][] {{x, high, z}, {x + 1, high, z}, {x + 1, high, z + 1}, {x, high, z + 1}}, print, 0xFFFFFF, 0.6);
            for (int k = 0; k < 4; k++) { // el canto, donde no sigue
                int dx = k == 0 ? 1 : k == 1 ? -1 : 0, dz = k == 2 ? 1 : k == 3 ? -1 : 0;
                if (Math.hypot(x + dx + 0.5, z + dz + 0.5) <= r) continue;
                double a = x + 0.5 + dx * 0.5, b = z + 0.5 + dz * 0.5;
                s.glow(new double[][] {{a - dz * 0.5, high, b - dx * 0.5}, {a + dz * 0.5, high, b + dx * 0.5}, {a + dz * 0.5, 0, b + dx * 0.5}, {a - dz * 0.5, 0, b - dx * 0.5}}, print, 0xC8D8F0, 0.75);
            }
        }
    }

    private double[] stands(double t) { return papel.camina.length > 0 ? along(papel.camina, t) : new double[] {0, flown(t)[1], flown(t)[0]}; }

    private double fallen(double floor, double t) { return papel.rompe < 0 || t < 0 ? 0 : Math.max(floor, -Pieces.GRAVITY * t * t / 2); }

    private void aim(Escena s, double t, String camera) {
        double when = Math.max(papel.golpe, papel.rompe);
        switch (camera) {
            case "cerca" -> s.camera(papel.cerca[0], papel.cerca[1], papel.cerca[2][0]);
            case "ojos" -> { // por sus ojos: si se abre el suelo, cae con él. Si «mira» sube o baja la vista, la cámara también
                double[] gaze = papel.mira.length > 0 ? along(papel.mira, t) : new double[2];
                double tilt = gaze[1], back = gaze.length > 2 ? gaze[2] : 0;
                double hit = papel.golpe >= 0 && t > papel.golpe ? papel.temblor * Math.max(0, 1 - (t - papel.golpe) / 0.5) : 0, y = 1.62 + (papel.propio ? fallen(-papel.hondo, t - papel.rompe) : 0) + stands(t)[1], z = stands(t)[2], dip = papel.carga > 0 ? 0.05 * smooth((t + 2) / 2) * (t < 0 ? 1 : 0) : 0;
                s.camera(new double[] {0.06 * hit * Math.sin(t * 95), y - dip + 0.07 * hit * Math.cos(t * 83), z}, new double[] {4.6 * Math.sin(back), y - 0.55 + 0.05 * hit * Math.sin(t * 71) + 4.6 * Math.tan(tilt), z + 4.6 * Math.cos(back)}, 70);
            }
            default -> {
                double k = smooth((t - papel.aparta) / 0.5), hit = papel.golpe >= 0 && t > papel.golpe ? papel.temblor * Math.max(0, 1 - Math.abs(t - when - 0.18) / 0.35) : 0;
                double[] jolt = {0, 0.14 * hit * Math.sin(t * 90), 0.10 * hit * Math.cos(t * 77)};
                s.camera(add(lerp(papel.lado[0], papel.lado[2], k), jolt, 1), add(lerp(papel.lado[1], papel.lado[3], k), jolt, 1), papel.lado[4][0]);
            }
        }
    }

    /** El primer modelo solo, girándolo. */
    Escena alone(int w, int h, double turn, double tilt) {
        Escena s = new Escena(w, h, place);
        double far = papel.lejos;
        s.camera(new double[] {-far * Math.sin(turn) * Math.cos(tilt), 1 + far * Math.sin(tilt), far * Math.cos(turn) * Math.cos(tilt)}, new double[] {0, 1, 0}, 40);
        s.models = models;
        double[] m = mul(move(0, 1, 0), mul(turn(0, Math.PI, 0), mul(scale(PX), move(-papel.centro[0], -papel.centro[1], -papel.centro[2]))));
        boolean rims = s.bones(papel.modelos[0]).keySet().stream().anyMatch(b -> b.startsWith("rim_")); // los que llevan la luz en huesos aparte: lo demás, frío
        s.bones(papel.modelos[0]).forEach((bone, p) -> s.bone(papel.modelos[0], bone, mul(m, move(p[0], p[1], p[2])), rims ? AuraPainter.mix(0xB9BECB, rgb, 0.10F) : AuraPainter.mix(0xD6D0C8, rgb, 0.14F), AuraPainter.mix(AuraPainter.tone(rgb, true), 0xFFFFFF, 0.25F), rims && !bone.startsWith("rim_") ? 0 : 0.8));
        return s;
    }

    /** Uso: repositorio salida, y después, de diez en diez, tandas: id nombre ancho alto DAY|NIGHT color carga piel cámara tiempo,tiempo… Con la cámara «sola», los tiempos son grados; de mil en adelante, desde arriba. «nadie» es la de lado, sin quien lo reciba. */
    public static void main(String[] a) throws Exception {
        File repo = new File(a[0]), out = new File(a[1]);
        for (int n = 2; n < a.length; n += 10) {
            String name = a[n + 1], camera = a[n + 8];
            Ensayo e = new Ensayo(repo, a[n], Escena.Place.valueOf(a[n + 4]), Integer.parseInt(a[n + 5], 16), Double.parseDouble(a[n + 6]), a[n + 7]);
            int w = Integer.parseInt(a[n + 2]) * 2, h = Integer.parseInt(a[n + 3]) * 2;
            double[] times = Arrays.stream(a[n + 9].split(",")).mapToDouble(Double::parseDouble).toArray();
            IntStream.range(0, times.length).parallel().forEach(i -> {
                double t = times[i];
                try { ImageIO.write((camera.equals("sola") ? e.alone(w, h, Math.toRadians(t % 1000), Math.toRadians(t >= 1000 ? 60 : 14)) : e.draw(w, h, t, camera)).done(), "png", new File(out, "%s_%03d.png".formatted(name, i))); }
                catch (Exception x) { throw new RuntimeException(x); }
            });
        }
    }
}
