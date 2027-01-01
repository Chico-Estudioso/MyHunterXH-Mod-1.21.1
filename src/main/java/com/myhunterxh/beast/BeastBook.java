package com.myhunterxh.beast;

import com.myhunterxh.fusion.Pair;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Compañeros de un jugador. La armonía sigue teniendo una sola fuente, FusionState. */
public final class BeastBook {
    public static final int INTRO = 60, TRIAL = 90, GOAL = 3;
    public static final int SAME = 200, SWITCH = 6000;
    public enum Request { NONE, OFFERED, ACTIVE, DONE, REFUSED }

    private final EnumSet<Pair> owned = EnumSet.noneOf(Pair.class);
    private final EnumMap<Pair, Integer> refusals = new EnumMap<>(Pair.class);
    private Pair selected, last, pledged, testing;
    private long dismissed;
    private UUID active;
    private final Set<String> rivals = new HashSet<>();

    // Una petición por día de juego para toda la colección.
    long day = -1;
    Pair asking;
    Request request = Request.NONE;
    boolean alternate;
    int startJobs, hits, quiet;
    int together;
    private final EnumSet<Pair> invited = EnumSet.noneOf(Pair.class);

    boolean invite(Pair pair) {
        return pledged == null && testing == null && invited.add(pair);
    }

    String biome = "", nemesis = "";
    private final Set<String> victories = new HashSet<>();
    private boolean protectedToday;

    public boolean owns(Pair pair) { return pair != null && owned.contains(pair); }
    public int count() { return owned.size(); }
    public Pair selected() { return selected; }
    public Pair pledged() { return pledged; }
    public Pair testing() { return testing; }
    public int victories() { return rivals.size(); }
    public UUID active() { return active; }
    public void summoned(UUID id) { active = id; }

    /** Sorteo uniforme entre las que faltan. La primera queda seleccionada. */
    public Pair draw(RandomSource random) {
        EnumSet<Pair> pool = EnumSet.complementOf(owned);
        if (pool.isEmpty()) return null;
        Pair won = pool.toArray(Pair[]::new)[random.nextInt(pool.size())];
        owned.add(won);
        if (selected == null && active == null) selected = won;
        return won;
    }

    public boolean choose(Pair pair) {
        if (active != null || !owns(pair)) return false;
        selected = pair;
        return true;
    }

    public void dismissed(long now) {
        if (active == null) return;
        active = null;
        last = selected;
        dismissed = now;
        if (selected == null && !owned.isEmpty()) selected = owned.iterator().next();
    }

    public int waitTicks(Pair pair, long now) {
        if (last == null || pair == null) return 0;
        long elapsed = Math.max(0, now - dismissed);
        return (int) Math.max(0, (pair == last ? SAME : SWITCH) - elapsed);
    }

    public boolean startTrial(Pair pair, int affection, int rebirths) {
        if (pledged != null || testing != null || !owns(pair) || pair != selected || affection < TRIAL || rebirths < 1) return false;
        testing = pair;
        rivals.clear();
        return true;
    }

    public boolean confirm(Pair pair) {
        if (pledged != null || !owns(pair) || testing != pair || selected != pair || rivals.size() < GOAL) return false;
        pledged = pair;
        cancelTrial();
        return true;
    }

    public void cancelTrial() {
        testing = null;
        rivals.clear();
    }

    void today(long date) {
        if (day >= date) return;
        day = date;
        victories.clear();
        protectedToday = false;
        if (request == Request.ACTIVE && asking == Pair.PEGASO && selected == asking && !alternate) return;
        asking = null;
        request = Request.NONE;
        alternate = false;
        quiet = hits = together = 0;
        biome = "";
    }

    boolean offer() {
        if (selected == null || request != Request.NONE) return false;
        asking = selected;
        alternate = refusals.getOrDefault(asking, 0) >= 3 || asking == Pair.HIDRA && nemesis.isEmpty();
        request = Request.OFFERED;
        return true;
    }

    boolean answer(Pair pair, boolean accept) {
        if (pair == null || pair != selected || asking != pair || request != Request.OFFERED) return false;
        request = accept ? Request.ACTIVE : Request.REFUSED;
        int n = refusals.getOrDefault(pair, 0);
        refusals.put(pair, accept || alternate ? 0 : n + 1);
        return true;
    }

    boolean doing(Pair pair) {
        return request == Request.ACTIVE && asking == pair && selected == pair;
    }

    /** Con puntos enteros, la mitad de un punto se redondea hacia abajo. */
    int victory(String kind, boolean boss) {
        if (selected == null) return 0;
        if (testing == selected && rivals.size() < GOAL) rivals.add(kind);
        String key = selected.id + "/" + kind;
        int points = boss ? 5 : 1;
        while (points > 0 && !victories.add(key + "/" + points)) points /= 2;
        return points;
    }

    boolean protect() {
        if (protectedToday) return false;
        protectedToday = true;
        return true;
    }

    private static String id(Pair p) { return p == null ? "" : p.id; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        CompoundTag list = new CompoundTag();
        for (Pair p : owned) list.putInt(p.id, refusals.getOrDefault(p, 0));
        tag.put("owned", list);
        tag.putString("selected", id(selected));
        tag.putString("last", id(last));
        tag.putLong("dismissed", dismissed);
        if (active != null) tag.putUUID("active", active);
        tag.putString("pledged", id(pledged));
        tag.putString("testing", id(testing));
        tag.put("rivals", keys(rivals));
        tag.putLong("day", day);
        tag.putString("asking", id(asking));
        tag.putString("request", request.name());
        tag.putBoolean("alternate", alternate);
        tag.putInt("jobs", startJobs);
        tag.putInt("hits", hits);
        tag.putInt("quiet", quiet);
        tag.putInt("together", together);
        CompoundTag offers = new CompoundTag();
        for (Pair p : invited) offers.putBoolean(p.id, true);
        tag.put("invited", offers);
        tag.putString("biome", biome);
        tag.putString("nemesis", nemesis);
        tag.put("wins", keys(victories));
        tag.putBoolean("protected", protectedToday);
        return tag;
    }

    private static CompoundTag keys(Set<String> values) {
        CompoundTag tag = new CompoundTag();
        for (String value : values) tag.putBoolean(value, true);
        return tag;
    }

    private Pair read(CompoundTag tag, String key) {
        Pair p = Pair.byId(tag.getString(key));
        return owns(p) ? p : null;
    }

    public void load(CompoundTag tag) {
        owned.clear();
        refusals.clear();
        CompoundTag list = tag.getCompound("owned");
        for (Pair p : Pair.values()) if (list.contains(p.id)) {
            owned.add(p);
            refusals.put(p, list.getInt(p.id));
        }
        selected = read(tag, "selected");
        last = read(tag, "last");
        dismissed = tag.getLong("dismissed");
        active = tag.hasUUID("active") ? tag.getUUID("active") : null;
        pledged = read(tag, "pledged");
        testing = pledged == null ? read(tag, "testing") : null;
        rivals.clear();
        if (testing != null) rivals.addAll(tag.getCompound("rivals").getAllKeys());
        day = tag.contains("day") ? tag.getLong("day") : -1;
        asking = read(tag, "asking");
        request = Request.NONE;
        for (Request r : Request.values()) if (r.name().equals(tag.getString("request")) && asking != null) request = r;
        alternate = tag.getBoolean("alternate");
        startJobs = tag.getInt("jobs");
        hits = tag.getInt("hits");
        quiet = tag.getInt("quiet");
        together = tag.getInt("together");
        invited.clear();
        for (Pair p : owned) if (tag.getCompound("invited").getBoolean(p.id)) invited.add(p);
        biome = tag.getString("biome");
        nemesis = tag.getString("nemesis");
        victories.clear();
        victories.addAll(tag.getCompound("wins").getAllKeys());
        protectedToday = tag.getBoolean("protected");
    }
}
