package com.myhunterxh.giant;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.boss.fight.Doom;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.network.WindPacket;
import com.myhunterxh.story.StoryEncounter;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * El combate contra un enemigo enorme. Lo común a todos: sale del suelo, hace un gesto detrás de otro, y casi nada le hace daño hasta que se abre. Cada uno se
 * abre a su manera, y eso es lo que hay que aprenderse.
 *
 * <p>Todo golpe sale de un gesto que su modelo ya tiene animado y cae en el tick en que lo da ({@link GiantEntity#act}). Los avisos del suelo son exactamente lo que hace
 * daño, y todos se pueden esquivar: lo mira {@code GiantTests}. Nadie muere aquí: si caes, te deja.</p>
 */
public abstract class GiantFight extends StoryEncounter {

    /** Cuánto le entra de cada golpe. */
    public enum Guard {
        SHUT(null), OPEN(BossBarColor.YELLOW), WIDE(BossBarColor.GREEN);

        /** El de la barra; cerrado, el de cada uno. */
        @Nullable private final BossBarColor color;

        Guard(@Nullable BossBarColor color) { this.color = color; }

        private double share() {
            return switch (this) {
                case SHUT -> cfg().giantShut.get();
                case OPEN -> 1;
                case WIDE -> cfg().giantWide.get();
            };
        }

        /** La parte de su vida que como mucho pierde hasta que cambie: por mucho que pegues, hay que volver a abrirlo. */
        private double most() {
            return switch (this) {
                case SHUT -> cfg().giantShutMost.get();
                case OPEN -> cfg().giantOpenMost.get();
                case WIDE -> cfg().giantWideMost.get();
            };
        }
    }

    private record Later(int at, Runnable what) {}

    /** El círculo en el que se pelea. */
    public static final double REACH = 14;
    /** Lo que hay entre que sale del suelo y su primer gesto, y entre un gesto y el siguiente. */
    private static final int FIRST = GiantEntity.RISE + 30, PAUSE = 12;
    /** Recarga que como mucho le queda al Ren aquí: hay que poder ponérselo cuando lo pide. */
    private static final int EASE = 20;
    /** La vida de Minecraft que se le deja: por debajo está vencido. */
    private static final float BEATEN = 1;
    /** Lo que se ve el nombre de una postura cuando ya no lo dice al empezar. */
    private static final int NAMED = 20;
    /** El rugido de media vida llega hasta aquí. */
    private static final double ROAR = 4.6;

    public final GiantKind kind;
    protected final Vec3 middle;
    protected final RandomSource random;
    private final CueField field = new CueField();
    /** Su golpe letal, y cada cuántos movimientos lo repite desde la media vida. */
    protected final Doom doom;
    private int since;
    private final List<Later> later = new ArrayList<>();
    private final double tough;
    @Nullable private GiantEntity giant;
    private int next = FIRST, turn, curtain = -1;
    private boolean late, beaten, fallen;
    // Abierto o cerrado.
    private Guard guard = Guard.SHUT;
    private int shutAt;
    private float from = GiantEntity.HEALTH;
    private boolean struck, told;
    // Lo que está pidiendo.
    @Nullable private Answer asked;
    private int askedAt, askedFrom;
    private boolean named;
    private Vec3 pull = Vec3.ZERO;

    protected GiantFight(ServerPlayer p, GiantKind kind, BlockPos center) {
        super(p, center, "", kind.color);
        this.kind = kind;
        this.middle = Vec3.atBottomCenterOf(center);
        this.random = level.getRandom();
        this.doom = new Doom(level);
        this.tough = cfg().giantHealth[kind.ordinal()].get() + cfg().giantHealthLevel[kind.ordinal()].get() * NenCapabilityProvider.get(p).getHunterLevel();
    }

    /** Contra uno que ya estaba en su sitio, dormido: no sale del suelo, y al acabar se vuelve a dormir. Lo despierta {@link #wake}. */
    protected GiantFight(ServerPlayer p, GiantEntity asleep) {
        this(p, asleep.kind, BlockPos.containing(asleep.position()));
        giant = asleep;
        next = Integer.MAX_VALUE;
    }

    protected static NenConfig cfg() { return NenConfig.COMMON; }

    // ── Empezarlo ─────────────────────────────────────────────────────────────

    /** Lo levanta en {@code center}. Devuelve por qué no se puede, o null si ha empezado. */
    @Nullable
    public static Component start(ServerPlayer p, GiantKind kind, BlockPos center) {
        if (!SkillTree.REN.isUnlocked(NenCapabilityProvider.get(p))) return Component.translatable("giant.myhunterxh.no_ren");
        if (!fits(p.serverLevel(), center)) return Component.translatable("giant.myhunterxh.no_room");
        GiantFight fight = switch (kind) {
            case KOLUMFLOWER -> new KolumflowerFight(p, center);
            case PILARDEATH -> new PilarDeathFight(p, center);
        };
        return StoryEncounters.start(p, fight) ? null : Component.translatable("giant.myhunterxh.busy");
    }

    /** Hace falta un claro llano: en una ladera, los avisos se pintarían dentro del suelo. */
    private static boolean fits(ServerLevel level, BlockPos center) {
        int good = 0, all = 0;
        for (int x = -12; x <= 12; x += 3) for (int z = -12; z <= 12; z += 3) {
            if (x * x + z * z > 144) continue;
            BlockPos at = center.offset(x, 0, z);
            all++;
            if (!level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty() && level.getBlockState(at).getCollisionShape(level, at).isEmpty()
                    && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) good++;
        }
        return good >= all * 0.85;
    }

    // ── Lo que cuenta cada uno ────────────────────────────────────────────────

    /** Hace lo siguiente. Dice cuánto tarda con {@link #rest}. */
    protected abstract void move(ServerPlayer p, int turn, boolean late);

    /** Se ha acabado el tiempo de lo que pedía. */
    protected abstract void answered(ServerPlayer p, Answer what, boolean right);

    /** De qué está hecho lo que sale del suelo. */
    protected abstract ParticleOptions dust();

    /** Lo que se dice al empezar. */
    protected void greet(ServerPlayer p) {
        barName(kind.title());
        Expedition.title(p, kind.title().copy().withColor(0xFFB35C), Component.translatable(kind.key() + ".tag"));
        p.sendSystemMessage(Component.translatable(kind.key() + ".goal"));
        sound("block.rooted_dirt.break", 3, 0.5F);
        sound("entity.warden.dig", 2, 0.6F);
        level.sendParticles(dust(), middle.x, middle.y + 0.3, middle.z, 200, 2.6, 0.4, 2.6, 0.2);
    }

    /** ¿Ruge a media vida? */
    protected boolean roars() { return true; }

    /** La parte de su vida que no hay manera de quitarle. */
    protected double least() { return 0; }

    /** Ya está vencido: los ticks que pasan hasta darlo por ganado. */
    protected int curtain(ServerPlayer p) { return 0; }

    // ── Empezar y acabar ──────────────────────────────────────────────────────

    @Override protected boolean takesCompany() { return false; } // lo que pide se lo pide a una sola persona
    @Override protected double radius() { return REACH + 5; }
    @Override protected int fleeSeconds() { return 5; }

    @Override
    protected void begin(ServerPlayer p) {
        if (giant == null) giant = GiantEntity.rise(level, kind, middle, p);
        if (giant != null) adopt(giant);
        greet(p);
    }

    /** Vencido, se vuelve a dormir; si no, se hunde sin más. El que ya estaba ahí, ahí se queda. */
    @Override
    protected void collect(Mob ally) {
        if (ally != giant) super.collect(ally);
        else if (giant.isRooted()) giant.rest();
        else if (beaten) giant.sleep();
        else giant.flee();
    }

    @Override
    protected void onWin(ServerPlayer p) {
        field.clear(p);
        sound("block.beacon.deactivate", 3, 0.5F);
        level.sendParticles(ParticleTypes.END_ROD, middle.x, middle.y + 2, middle.z, 160, 3, 2, 3, 0.08);
        Expedition.title(p, kind.title().copy().withColor(0x9BE8A8), Component.translatable(kind.key() + ".won"));
    }

    @Override
    protected void onLose(ServerPlayer p) {
        field.clear(p);
        if (p.isAlive()) p.setHealth(Math.max(p.getHealth(), p.getMaxHealth() * 0.4F));
    }

    @Override
    protected boolean savesPlayer(ServerPlayer p) {
        fallen = true;
        return true;
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p) {
        if (fallen || giant == null || giant.isRemoved()) {
            lose(p, "");
            p.sendSystemMessage(Component.translatable("giant.myhunterxh.lost", kind.title()));
            return;
        }
        giant.keep();
        if (curtain < 0) wounds(p);
        if (beaten || !giant.isAlive()) {
            beaten = true;
            if (curtain < 0) {
                clear(p);
                curtain = ticks() + curtain(p);
            }
            if (ticks() >= curtain) win(p);
            return;
        }
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cap.getRenCooldownTicks() > EASE) cap.setRenCooldownTicks(EASE);
        pull = Vec3.ZERO;
        for (CueField.Strike s : field.tick()) land(p, s);
        doom.tick(p);
        for (Later l : List.copyOf(later)) {
            if (l.at > ticks() || !later.remove(l)) continue;
            l.what.run();
        }
        judge(p, cap);
        if (guard != Guard.SHUT && ticks() >= shutAt) shut();
        if (ticks() < next) return;
        if (!late && roars() && giant.getHealth() <= GiantEntity.HEALTH / 2) roar(p);
        else move(p, turn++, late);
    }

    /** ¿Le toca el letal? El primero, nada más pasar de media vida; después, uno cada {@code every} movimientos. */
    protected final boolean isDoomDue(boolean late, int every) { return late && Doom.isOn() && since++ % every == 0; }

    /** A media vida: se abre de golpe, y desde aquí aprieta más. */
    private void roar(ServerPlayer p) {
        late = true;
        int hit = act(Gesture.BURST);
        mark(p, CueArea.circle(middle, ROAR), hit, 0.5F);
        after(hit, () -> {
            sound("entity.ravager.roar", 3, 0.6F);
            open(Guard.OPEN, length(Gesture.BURST) - hit - 8);
        });
        p.displayClientMessage(Component.translatable(kind.key() + ".late"), true);
        rest(length(Gesture.BURST));
    }

    // ── Lo que aguanta ────────────────────────────────────────────────────────

    @Override
    protected float damageToAlly(Mob who, DamageSource source, float amount) {
        if (who != giant || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        struck = true;
        return (float) Math.clamp(amount * guard.share() * GiantEntity.HEALTH / tough, 0, Math.max(0, giant.getHealth() - floor()));
    }

    private float floor() { return Math.max(Math.max(BEATEN, (float) least() * GiantEntity.HEALTH), from - (float) guard.most() * GiantEntity.HEALTH); }

    private void wounds(ServerPlayer p) {
        if (giant.getHealth() <= BEATEN + 0.01F) {
            beaten = true;
            return;
        }
        if (struck) {
            struck = false;
            sound(guard == Guard.SHUT ? kind == GiantKind.KOLUMFLOWER ? "block.wood.hit" : "block.stone.hit" : "entity.player.attack.crit", 1.4F, guard == Guard.SHUT ? 0.5F : 0.8F);
            if (guard == Guard.SHUT) giant.shrug();
            if (guard == Guard.SHUT && !told) {
                told = true;
                p.displayClientMessage(Component.translatable(kind.key() + ".shut"), true);
            }
        }
        if (guard != Guard.SHUT && giant.getHealth() <= floor() + 0.01F) shut(); // por esta vez ya no le entra más
    }

    /** Se queda abierto un rato. Si ya lo estaba, cuenta como la misma vez. */
    protected final void open(Guard how, int ticks) {
        if (guard == Guard.SHUT) from = giant.getHealth();
        guard = how;
        shutAt = ticks() + ticks;
        color(how.color);
    }

    protected final void shut() {
        if (guard == Guard.SHUT) return;
        guard = Guard.SHUT;
        from = giant.getHealth();
        color(kind.color);
    }

    protected final void heal(double share) {
        giant.setHealth(Math.min(GiantEntity.HEALTH, giant.getHealth() + (float) share * GiantEntity.HEALTH));
        from = Math.max(from, giant.getHealth());
    }

    @Override protected float progress() { return giant == null ? 1 : beaten ? 0 : giant.getHealth() / GiantEntity.HEALTH; }

    protected final float life() { return progress(); }

    // ── Herramientas ──────────────────────────────────────────────────────────

    /** Despierta al que estaba dormido y empieza a contar para su primer gesto. */
    protected final void wake(ServerPlayer p) { rest(giant.wake(p)); }

    /** Que no caiga nada de lo que estaba por caer, ni siga pidiendo nada. */
    protected final void clear(ServerPlayer p) {
        later.clear();
        field.clear(p);
        doom.clear();
        asked = null;
    }

    /** Hace el gesto. Devuelve los ticks que faltan para su golpe. */
    protected final int act(Gesture gesture) { return giant.act(gesture); }

    protected final int length(Gesture gesture) { return kind.act(gesture).length() + GiantEntity.BLEND; }

    protected final void after(int ticks, Runnable what) { later.add(new Later(ticks() + ticks, what)); }

    /** Lo siguiente, dentro de {@code ticks} y un respiro. */
    protected final void rest(int ticks) { next = ticks() + ticks + PAUSE; }

    protected final void mark(ServerPlayer p, CueArea area, int delay, float share) { field.mark(p, area, delay, share, dust()); }

    protected final CueArea under(ServerPlayer p, double radius) { return CueArea.circle(new Vec3(p.getX(), middle.y, p.getZ()), radius); }

    protected final float yawTo(ServerPlayer p) { return GiantEntity.yawTo(middle, p.position()); }

    /** A {@code far} bloques de él, hacia ese lado. */
    protected final Vec3 toward(float yaw, double far) { return middle.add(Vec3.directionFromRotation(0, yaw).scale(far)); }

    private void land(ServerPlayer p, CueField.Strike s) {
        CueArea a = s.area();
        for (int i = 0; i < 40; i++) {
            Vec3 at = new Vec3(a.x() + (random.nextDouble() * 2 - 1) * REACH, a.y() + 0.1, a.z() + (random.nextDouble() * 2 - 1) * REACH);
            if (a.contains(at)) level.sendParticles(s.dust(), at.x, at.y + 0.3, at.z, 8, 0.4, 0.5, 0.4, 0.12);
        }
        if (a.shape() == CueArea.Shape.CIRCLE) level.sendParticles(s.dust(), a.x(), a.y() + 0.4, a.z(), 50, a.a() / 2, 0.7, a.a() / 2, 0.15);
        level.playSound(null, a.x(), a.y(), a.z(), ModSounds.vanilla("block.rooted_dirt.break"), SoundSource.HOSTILE, 1.6F, 0.6F);
        if (a.contains(p.position())) hurt(p, s.share());
    }

    /** Como en las guaridas: una parte de su vida entera, antes de lo que le quite su defensa. */
    protected final void hurt(ServerPlayer p, float share) {
        p.hurt(level.damageSources().magic(), p.getMaxHealth() * share * cfg().giantDamage[kind.ordinal()].get().floatValue());
    }

    /** Tira de quien pelea hacia él. */
    protected final void pull(ServerPlayer p, double strength) {
        Vec3 in = middle.subtract(p.position()).multiply(1, 0, 1);
        if (in.length() < kind.width / 2 + 0.6) return;
        pull = in.normalize().scale(strength);
        PacketDistributor.sendToPlayer(p, new WindPacket((float) pull.x, (float) pull.z));
    }

    protected final void thread(Vec3 from, Vec3 to, ParticleOptions dust) {
        int n = (int) (from.distanceTo(to) * 3);
        for (int i = 0; i <= n; i++) {
            Vec3 at = from.lerp(to, (double) i / Math.max(1, n));
            level.sendParticles(dust, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
        }
    }

    protected final void sound(String id, float volume, float pitch) {
        level.playSound(null, middle.x, middle.y + 2, middle.z, ModSounds.vanilla(id), SoundSource.HOSTILE, volume, pitch);
    }

    // ── Pedir una postura ─────────────────────────────────────────────────────

    /** Hay que llevarla puesta dentro de {@code in} ticks. Si no se dice, el nombre sale solo al final: antes hay que reconocerla en su cuerpo. */
    protected final void ask(ServerPlayer p, Answer what, int in, boolean say) {
        asked = what;
        askedFrom = ticks();
        askedAt = ticks() + in;
        named = say;
        if (say) name(p);
        else Expedition.title(p, Component.translatable("giant.myhunterxh.guess").withColor(0xFFE27A), Component.empty());
        sound("block.note_block.bell", 2, 0.7F);
    }

    private void name(ServerPlayer p) {
        named = true;
        Expedition.title(p, asked.label().copy().withColor(0xFFE27A), Component.translatable(kind.key() + ".ask"));
    }

    private void judge(ServerPlayer p, INenCapability cap) {
        if (asked == null) return;
        if (!named && askedAt - ticks() <= NAMED) name(p);
        if (ticks() < askedAt) return;
        Answer what = asked;
        asked = null;
        answered(p, what, what.isHeld(cap));
    }

    protected static boolean knows(INenCapability cap, Answer what) { return SkillTree.valueOf(what.name()).isUnlocked(cap); }

    // ── Para quien la mire desde fuera (la CI la juega entera) ────────────────

    /** Los ticks que lleva. */
    public int age() { return ticks(); }
    public CueField field() { return field; }
    public Doom doom() { return doom; }
    /** ¿Dolería, o tumbaría, estar ahí? ¿Y se puede ir andando sin que caiga nada encima? */
    public boolean isDanger(Vec3 at, int react) { return field.isDanger(at, react) || doom.isDanger(at, react); }
    public boolean isSafeWalk(Vec3 from, Vec3 step, double far, double run, int react) { return field.isSafeWalk(from, step, far, run, react) && doom.isSafeWalk(from, step, far, run, react); }
    public Guard guard() { return guard; }
    public boolean isLate() { return late; }
    /** Vencido: se está volviendo a dormir. */
    public boolean isWon() { return beaten; }
    /** Ya no se mueve, o aún no ha empezado. */
    public boolean isWaiting() { return ticks() < FIRST; }
    @Nullable public GiantEntity giant() { return giant; }
    /** Lo que tira de quien pelea en este tick. */
    public Vec3 pulling() { return pull; }
    /** La postura que pide, si quien pelea ya ha tenido {@code react} ticks para saber cuál es. */
    @Nullable public Answer asking(int react) { return asked != null && ticks() - askedFrom >= react ? asked : null; }
}
