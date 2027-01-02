package com.myhunterxh.mentor.post;

import com.myhunterxh.mentor.Teacher;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
/**
 * Los mensajes que le han escrito los instructores y por dónde va cada asunto. Al renacer se olvida todo menos los asuntos arreglados, que siguen arreglados aunque nadie sepa por qué.
 */
public final class PostState {

    /** Cuántos mensajes de cada uno se guardan para leerlos. */
    public static final int KEPT = 3;

    /** Lo que le ha escrito cada uno, por orden: el número de {@link Post#note}. */
    private final Map<Teacher, List<Integer>> got = new EnumMap<>(Teacher.class);
    private final Set<Teacher> unread = EnumSet.noneOf(Teacher.class);
    /** El último día que le llegó algo. */
    private long day = -1;
    /** Por dónde va cada asunto: cero, sin empezar; de uno a tres, ese recado; cuatro, la escena. */
    private final Map<Affair, Integer> steps = new EnumMap<>(Affair.class);
    /** Dónde está a quien hay que ver, cuando se ha buscado. */
    private final Map<Affair, BlockPos> spots = new EnumMap<>(Affair.class);
    /** Los que no pueden seguir hasta que pase otra cosa. */
    private final Set<Affair> waiting = EnumSet.noneOf(Affair.class);
    /** Los arreglados, y los que se arreglaron en otra vida. */
    private final Set<Affair> mended = EnumSet.noneOf(Affair.class), before = EnumSet.noneOf(Affair.class);

    // ── Mensajes ──────────────────────────────────────────────────────────────

    public boolean has(Teacher t, int note) { return got.getOrDefault(t, List.of()).contains(note); }

    public void add(Teacher t, int note) {
        got.computeIfAbsent(t, k -> new ArrayList<>()).add(note);
        unread.add(t);
    }

    /** Los últimos que le ha escrito, el más nuevo primero. */
    public List<Integer> last(Teacher t) {
        List<Integer> all = got.getOrDefault(t, List.of());
        return all.subList(Math.max(0, all.size() - KEPT), all.size()).reversed();
    }

    public boolean isUnread(Teacher t) { return unread.contains(t); }
    public boolean read(Teacher t) { return unread.remove(t); }

    public long day() { return day; }
    public void wrote(long today) { day = today; }

    // ── Asuntos ───────────────────────────────────────────────────────────────

    public int step(Affair a) { return steps.getOrDefault(a, 0); }

    public void go(Affair a, int step) {
        steps.put(a, step);
        spots.remove(a);
    }

    /** ¿Tiene algo que hacer en ese asunto? */
    public boolean isOpen(Affair a) { return step(a) > 0 && !isMended(a); }

    public @Nullable BlockPos spot(Affair a) { return spots.get(a); }
    public void settle(Affair a, @Nullable BlockPos at) {
        if (at == null) spots.remove(a);
        else spots.put(a, at.immutable());
    }

    public boolean isWaiting(Affair a) { return waiting.contains(a); }
    /** True si cambia. */
    public boolean hold(Affair a, boolean on) { return on ? waiting.add(a) : waiting.remove(a); }

    public boolean isMended(Affair a) { return mended.contains(a); }
    /** ¿Lo arregló antes de renacer? */
    public boolean isOld(Affair a) { return before.contains(a); }
    public int mended() { return mended.size(); }

    public void mend(Affair a) {
        mended.add(a);
        steps.remove(a);
        spots.remove(a);
        waiting.remove(a);
    }

    public void clear() {
        got.clear();
        unread.clear();
        steps.clear();
        spots.clear();
        waiting.clear();
        mended.clear();
        before.clear();
        day = -1;
    }

    // ── Guardar ───────────────────────────────────────────────────────────────

    /** Lo que queda después de renacer. */
    public CompoundTag nextLife() {
        PostState next = new PostState();
        next.mended.addAll(mended);
        next.before.addAll(mended);
        return next.save();
    }

    public CompoundTag save() {
        CompoundTag out = new CompoundTag(), notes = new CompoundTag(), where = new CompoundTag(), step = new CompoundTag();
        got.forEach((t, all) -> notes.putIntArray(t.id, all));
        steps.forEach((a, n) -> step.putInt(a.id(), n));
        spots.forEach((a, at) -> where.putLong(a.id(), at.asLong()));
        out.put("notes", notes);
        out.put("steps", step);
        out.put("spots", where);
        out.putString("unread", String.join(",", unread.stream().map(t -> t.id).toList()));
        out.putLong("day", day);
        out.putString("waiting", ids(waiting));
        out.putString("mended", ids(mended));
        out.putString("before", ids(before));
        return out;
    }

    public void load(CompoundTag tag) {
        clear();
        CompoundTag notes = tag.getCompound("notes"), step = tag.getCompound("steps"), where = tag.getCompound("spots");
        for (String id : notes.getAllKeys()) {
            Teacher t = Teacher.byId(id);
            if (t != null) got.put(t, new ArrayList<>(Arrays.stream(notes.getIntArray(id)).boxed().toList()));
        }
        for (String id : tag.getString("unread").split(",")) if (Teacher.byId(id) != null) unread.add(Teacher.byId(id));
        for (Affair a : Affair.values()) {
            if (step.contains(a.id())) steps.put(a, Math.clamp(step.getInt(a.id()), 0, Affair.SCENE));
            if (where.contains(a.id())) spots.put(a, BlockPos.of(where.getLong(a.id())));
        }
        read(tag.getString("waiting"), waiting);
        read(tag.getString("mended"), mended);
        read(tag.getString("before"), before);
        if (tag.contains("day")) day = tag.getLong("day");
    }

    private static String ids(Set<Affair> all) { return String.join(",", all.stream().map(Affair::id).toList()); }

    private static void read(String ids, Set<Affair> into) {
        List<String> all = List.of(ids.split(","));
        for (Affair a : Affair.values()) if (all.contains(a.id())) into.add(a);
    }
}
