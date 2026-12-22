package com.example.elements;

public enum Element {
    EARTH("Земля", 10, 0xFF8B5A2B, "Пассивно: сопротивление урону",
        new String[]{"Каменный удар", "Земляная стена", "Каменная кожа", "Прыжок голема", "Зыбучие пески", "УЛЬТА: Землетрясение"},
        new int[]{6, 15, 30, 10, 20, 120}),
    WATER("Вода", 15, 0xFF2F7DE1, "Пассивно: дыхание под водой",
        new String[]{"Водяной хлыст", "Исцеление", "Приливная волна", "Дельфин", "Ледяная тюрьма", "УЛЬТА: Цунами"},
        new int[]{5, 25, 10, 20, 20, 120}),
    AIR("Воздух", 20, 0xFFB8E8F0, "Пассивно: нет урона от падения",
        new String[]{"Рывок", "Воздушный толчок", "Взлёт", "Лёгкость", "Вихрь", "УЛЬТА: Торнадо"},
        new int[]{4, 8, 10, 30, 18, 120}),
    FIRE("Огонь", 30, 0xFFE8501E, "Пассивно: огнестойкость",
        new String[]{"Огненный шар", "Кольцо огня", "Огненный рывок", "Ярость пламени", "Взрыв", "УЛЬТА: Метеоритный дождь"},
        new int[]{3, 12, 8, 30, 15, 150});

    public final String title;
    public final int level;
    public final int color;
    public final String passive;
    public final String[] abilities;
    public final int[] cooldowns; // в секундах

    Element(String title, int level, int color, String passive, String[] abilities, int[] cooldowns) {
        this.title = title;
        this.level = level;
        this.color = color;
        this.passive = passive;
        this.abilities = abilities;
        this.cooldowns = cooldowns;
    }

    public static Element byName(String name) {
        for (Element e : values()) if (e.name().equals(name)) return e;
        return null;
    }
}
