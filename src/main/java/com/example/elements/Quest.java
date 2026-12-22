package com.example.elements;

import java.util.ArrayList;
import java.util.List;

public class Quest {
    public enum Type { KILL, BREAK, BRING, FISH, BREED }

    public final String id;
    public final String title;
    public final Type type;
    public final String target;
    public final int count;
    public final int reward;

    private Quest(Type type, String target, int count, int reward, String title) {
        this.id = type.name().toLowerCase() + "_" + target + "_" + count;
        this.type = type;
        this.target = target;
        this.count = count;
        this.reward = reward;
        this.title = title;
    }

    public static final List<Quest> ALL = new ArrayList<>();

    private static void add(Type t, String target, int count, int reward, String title) {
        ALL.add(new Quest(t, target, count, reward, title));
    }

    public static Quest byId(String id) {
        for (Quest q : ALL) if (q.id.equals(id)) return q;
        return null;
    }

    static {
        add(Type.BREAK, "oak_log", 10, 2, "Лесоруб: сруби 10 дубовых брёвен");
        add(Type.BREAK, "stone", 32, 2, "Каменотёс: добудь 32 камня");
        add(Type.BREAK, "dirt", 32, 1, "Землекоп: выкопай 32 земли");
        add(Type.BREAK, "sand", 32, 2, "Пескарь: выкопай 32 песка");
        add(Type.BREAK, "coal_ore", 16, 3, "Шахтёр: добудь 16 угольной руды");
        add(Type.BREAK, "iron_ore", 12, 3, "Железный век: добудь 12 железной руды");
        add(Type.BREAK, "gold_ore", 8, 4, "Золотая лихорадка: 8 золотой руды");
        add(Type.BREAK, "diamond_ore", 5, 6, "Алмазный охотник: 5 алмазной руды");
        add(Type.BREAK, "obsidian", 10, 5, "Крепкий орешек: 10 обсидиана");
        add(Type.KILL, "zombie", 10, 3, "Убей 10 зомби");
        add(Type.KILL, "skeleton", 10, 3, "Убей 10 скелетов");
        add(Type.KILL, "spider", 8, 3, "Убей 8 пауков");
        add(Type.KILL, "creeper", 5, 4, "Убей 5 криперов");
        add(Type.KILL, "enderman", 5, 5, "Убей 5 эндерменов");
        add(Type.KILL, "witch", 2, 4, "Убей 2 ведьм");
        add(Type.KILL, "drowned", 8, 3, "Убей 8 утопленников");
        add(Type.KILL, "blaze", 6, 6, "Убей 6 ифритов");
        add(Type.KILL, "wither_skeleton", 5, 6, "Убей 5 визер-скелетов");
        add(Type.KILL, "wither", 1, 20, "Победи Визера");
        add(Type.KILL, "ender_dragon", 1, 30, "Победи Дракона Края");
        add(Type.BRING, "wheat", 32, 3, "Фермер: сдай 32 пшеницы");
        add(Type.BRING, "carrot", 32, 3, "Огородник: сдай 32 моркови");
        add(Type.BRING, "bread", 16, 3, "Пекарь: сдай 16 хлеба");
        add(Type.BRING, "iron_ingot", 16, 4, "Кузнец: сдай 16 железных слитков");
        add(Type.BRING, "gold_ingot", 10, 4, "Казначей: сдай 10 золотых слитков");
        add(Type.BRING, "diamond", 3, 5, "Ювелир: сдай 3 алмаза");
        add(Type.BRING, "ender_pearl", 8, 5, "Коллекционер: сдай 8 жемчугов Края");
        add(Type.BRING, "rotten_flesh", 32, 2, "Санитар: сдай 32 гнилой плоти");
        add(Type.FISH, "any", 5, 2, "Рыбак: поймай удочкой 5 раз");
        add(Type.FISH, "any", 25, 5, "Мастер-рыбак: поймай удочкой 25 раз");
        add(Type.BREED, "any", 5, 3, "Животновод: разведи 5 животных");
        add(Type.BREED, "any", 20, 6, "Большая ферма: разведи 20 животных");
    }
}
