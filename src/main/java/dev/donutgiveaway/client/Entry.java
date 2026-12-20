package dev.donutgiveaway.client;

/** One person who typed !join. Colours are derived from the name so they stay stable. */
public final class Entry {
    private static final int[] PALETTE = {
            0xE5484D, 0xF5A524, 0xF5D90A, 0x46C15E, 0x2FD6C4, 0x3E9BFF,
            0x7B61FF, 0xD35CFF, 0xFF5CA8, 0xA3E635, 0xFF8A4C, 0x5CE1E6
    };
    private static final int[] SKIN = {0xF1C27D, 0xE0AC69, 0xC68642, 0x8D5524, 0xFFDBAC};

    public final String name;
    public final long joinedAt;
    public final int body;
    public final int legs;
    public final int skin;
    /** Random 0..1 used by the simulations so results aren't uniform. */
    public final double skill;

    public Entry(String name) {
        this.name = name;
        this.joinedAt = System.currentTimeMillis();
        int h = Math.abs(name.toLowerCase().hashCode() % 100000);
        this.body = 0xFF000000 | PALETTE[h % PALETTE.length];
        this.legs = 0xFF000000 | PALETTE[(h / 12 + 5) % PALETTE.length];
        this.skin = 0xFF000000 | SKIN[(h / 7) % SKIN.length];
        this.skill = Math.random();
    }

    public static int paletteColor(int i) {
        return 0xFF000000 | PALETTE[Math.floorMod(i, PALETTE.length)];
    }
}
