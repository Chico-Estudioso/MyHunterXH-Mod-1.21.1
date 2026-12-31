package com.myhunterxh.nen;

/** Una profesión de Cazador: su nombre, su emblema y su color. Con qué sube y lo que da lo dice {@link com.myhunterxh.profession.Professions}. */
public enum HunterRole {
    /** Todavía no ha elegido. */
    NONE("none", "Sin profesión", "", 0x999999),
    HUNTER("hunter", "Cazador", "★", 0xFFD700),
    OUTLAW("outlaw", "Forajido", "☠", 0x9B30FF),
    TREASURE("treasure", "Cazador de Tesoros", "♛", 0xFFC125),
    BOUNTY("bounty", "Cazarrecompensas", "◎", 0xFF4500),
    MEDIC("medic", "Médico", "✚", 0x44FF88),
    SEEKER("seeker", "Buscador", "⚲", 0x55CCFF);

    private final String serialName;
    private final String displayName;
    private final String prestigeIcon;
    private final int color;

    HunterRole(String serialName, String displayName, String prestigeIcon, int color) {
        this.serialName = serialName;
        this.displayName = displayName;
        this.prestigeIcon = prestigeIcon;
        this.color = color;
    }

    public String getSerialName() { return serialName; }
    public String getDisplayName() { return displayName; }
    /** Su emblema. */
    public String getPrestigeIcon() { return prestigeIcon; }
    public int getColor() { return color; }

    public String getTranslationKey() { return "role.myhunterxh." + serialName; }

    public static HunterRole byName(String name) {
        if (name == null) return NONE;
        for (HunterRole r : values()) {
            if (r.serialName.equalsIgnoreCase(name) || r.name().equalsIgnoreCase(name)) return r;
        }
        return NONE;
    }

    /** Las que se pueden elegir. */
    public static HunterRole[] selectable() {
        return new HunterRole[] { HUNTER, OUTLAW, TREASURE, BOUNTY, MEDIC, SEEKER };
    }
}
