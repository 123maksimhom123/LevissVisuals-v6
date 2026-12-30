package leviss;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public enum Cat {
        HUD("HUD"), COMBAT("Combat"), WORLD("World FX"), SCREEN("Screen"), SHADERS("Shaders"), MISC("Misc"), FUN("Fun"), LEGAL("Legal Soft");
        final String title;
        Cat(String t) { title = t; }
    }

    public enum Mod {
        WATERMARK(Cat.HUD, "Watermark", "Плашка з FPS, пінгом і часом", true),
        MODLIST(Cat.HUD, "Module List", "Список увімкнених модулів", true),
        COORDS(Cat.HUD, "Coordinates", "Координати і напрямок", true),
        BIOME(Cat.HUD, "Biome", "Поточний біом", false),
        SPEED(Cat.HUD, "Speed", "Швидкість у блоках за секунду", false),
        LIGHT(Cat.HUD, "Light Level", "Рівень світла під тобою", false),
        WORLDTIME(Cat.HUD, "World Time", "Ігровий час", false),
        SESSION(Cat.HUD, "Session", "Час сесії", false),
        COMPASS(Cat.HUD, "Compass", "Плавна стрічка компаса", false),
        NOTIFY(Cat.HUD, "Notifications", "Сповіщення про вмикання", true),

        TARGETHUD(Cat.COMBAT, "Target HUD", "Картка цілі з анімованим HP", true),
        TARGETRING(Cat.COMBAT, "Target Ring", "Кільце з частинок навколо цілі", true),
        HITFX(Cat.COMBAT, "Hit Particles", "Іскри в місці удару", true),
        HITMARK(Cat.COMBAT, "Hit Marker", "Маркер влучання на прицілі", false),
        ARMOR(Cat.COMBAT, "Armor HUD", "Броня та її міцність", true),
        ITEMS(Cat.COMBAT, "Item Counter", "Тотеми, яблука, перли, стріли", false),
        COOLDOWN(Cat.COMBAT, "Attack Cooldown", "Смужка перезарядки удару", false),
        LOWHP(Cat.COMBAT, "Low HP", "Пульсація країв при малому HP", true),

        SNOW(Cat.WORLD, "Snow", "Сніг навколо тебе у світі", false),
        SAKURA(Cat.WORLD, "Sakura", "Пелюстки вишні у світі", false),
        FIREFLIES(Cat.WORLD, "Fireflies", "Світлячки біля землі", false),
        STARS(Cat.WORLD, "Stars", "Сяючі іскри в повітрі", false),
        TRAIL(Cat.WORLD, "Trail", "Кольоровий слід за гравцем", false),
        JUMPCIRCLE(Cat.WORLD, "Jump Circle", "Хвиля при стрибку та приземленні", true),
        HAT(Cat.WORLD, "China Hat", "Капелюх (вид від 3-ї особи)", false),
        ORBIT(Cat.WORLD, "Orbit", "Два вогники кружляють навколо", false),

        CROSSHAIR(Cat.SCREEN, "Crosshair", "Власний плавний приціл", false),
        SPIN(Cat.SCREEN, "Spin Crosshair", "Приціл обертається", false),
        VIGNETTE(Cat.SCREEN, "Vignette", "М’яке затемнення країв", false),
        CINEMA(Cat.SCREEN, "Cinema Bars", "Кінематографічні смуги", false),
        HOTBAR(Cat.SCREEN, "Neon Hotbar", "Неонова лінія над хотбаром", false),
        RAINBOW(Cat.SCREEN, "Rainbow", "Веселковий акцент усього", false),

        KEYS(Cat.MISC, "Keystrokes", "WASD, миша, пробіл і CPS", false),
        SPRINT(Cat.MISC, "Toggle Sprint", "Постійний спринт", false),
        NEAR(Cat.MISC, "Better Near", "Список видимих гравців поруч", false),
        POTIONS(Cat.HUD, "Potions", "Активні ефекти з таймерами", true),
        ASPECT(Cat.SCREEN, "Aspect Ratio", "Розтяг картинки. ПКМ: формат", false, "4:3", "16:10", "5:4", "1:1", "21:9"),
        MOTIONBLUR(Cat.SHADERS, "Motion Blur", "Розмиття в русі. ПКМ: сила", false, "Low", "Mid", "High"),
        SATURATION(Cat.SHADERS, "Saturation", "Соковиті кольори", false),
        GRAYSCALE(Cat.SHADERS, "Black & White", "Чорно-білий світ", false),
        SEPIA(Cat.SHADERS, "Sepia", "Теплий ретро-фільтр", false),
        NIGHTTINT(Cat.SHADERS, "Night Tint", "Синя нічна атмосфера", false),
        WARM(Cat.SHADERS, "Warm", "Теплі кольори заходу", false),
        COLD(Cat.SHADERS, "Cold", "Холодні крижані кольори", false),
        NEON(Cat.SHADERS, "Vaporwave", "Рожеві тіні, блакитні відблиски", false),
        CHROMA(Cat.SHADERS, "Chromatic", "Кольорові краї як на лінзі", false),
        BLOOM(Cat.SHADERS, "Bloom", "М’яке сяйво яскравих місць", false),
        SHARPEN(Cat.SHADERS, "Sharpen", "Чіткіша картинка", false),
        SCANLINES(Cat.SHADERS, "Scanlines", "Смуги старого монітора", false),
        PIXELATE(Cat.SHADERS, "Pixelate", "Піксельний світ", false),
        RADIAL(Cat.SHADERS, "Radial Blur", "Розмиття країв від центру", false),
        CARTOON(Cat.SHADERS, "Cartoon", "Мультяшні кольори", false),
        EDGES(Cat.SHADERS, "Neon Edges", "Світні контури блоків", false),
        FISHEYE(Cat.SHADERS, "Fisheye", "Ефект риб’ячого ока", false),
        WINGS(Cat.WORLD, "Wings", "Крила з частинок (вид від 3-ї особи)", false),
        HALO(Cat.WORLD, "Halo", "Німб (вид від 3-ї особи)", false),
        SPIRAL(Cat.WORLD, "Spiral", "Спіраль навколо тебе", false),
        SOULAURA(Cat.WORLD, "Soul Aura", "Синє полум’я біля ніг", false),
        PORTALAURA(Cat.WORLD, "Portal Aura", "Фіолетові частинки порталу", false),
        RUNES(Cat.WORLD, "Runes", "Руни зачарування навколо", false),
        ASHFALL(Cat.WORLD, "Ash Fall", "Падаючий попіл", false),
        GLOWRAIN(Cat.WORLD, "Glow Dust", "Бірюзові сяючі частинки", false),
        KILLFX(Cat.COMBAT, "Kill Effect", "Вибух тотема, коли ціль гине", false),
        COMBO(Cat.COMBAT, "Combo Counter", "Серія ударів", false),
        REACH(Cat.COMBAT, "Reach Display", "Дистанція останнього удару", false),
        ZOOM(Cat.MISC, "Zoom", "Тримай C для наближення. ПКМ: сила", false, "x3", "x5", "x8"),
        MEMORY(Cat.HUD, "Memory", "Використання пам’яті", false),
        FPSGRAPH(Cat.HUD, "FPS Graph", "Графік FPS", false),
        FULLBRIGHT(Cat.SCREEN, "Full Bright", "Світло в темряві (нічний зір лише в тебе)", false),
        FREELOOK(Cat.MISC, "Free Look", "Тримай Left Alt і крути камеру", true),
        DISCO(Cat.FUN, "Disco", "Кольорова дискотека на екрані", false),
        HEARTS(Cat.FUN, "Love Aura", "Сердечка навколо", false),
        MUSIC(Cat.FUN, "Music Aura", "Нотки над головою", false),
        SLIME(Cat.FUN, "Slime Steps", "Слиз під ногами", false),
        RAINCLOUD(Cat.FUN, "Rain Cloud", "Особиста хмаринка з дощем", false),
        CONFETTI(Cat.FUN, "Confetti", "Конфеті після приземлення", false),
        DRUNK(Cat.FUN, "Drunk Cam", "Камера похитується", false),
        DVD(Cat.FUN, "DVD Logo", "Логотип відбивається від країв", false),
        MATRIX(Cat.FUN, "Matrix", "Зелений цифровий дощ", false),
        PARTY(Cat.FUN, "Party Frame", "Веселкова рамка екрана", false),
        DURA(Cat.LEGAL, "Durability Alert", "Попередить, коли річ майже зламана", true),
        TOTEM(Cat.LEGAL, "Totem Alert", "Тотем є, але не в лівій руці", true),
        FOOD(Cat.LEGAL, "Hunger Alert", "Нагадує поїсти", true),
        DEATH(Cat.LEGAL, "Death Point", "Де ти помер і скільки туди йти", true),
        WAYPOINT(Cat.LEGAL, "Waypoint", "Увімкни: запам’ятає це місце", false),
        NETHER(Cat.LEGAL, "Nether Coords", "Перерахунок координат Незер/світ", false),
        SLOTS(Cat.LEGAL, "Free Slots", "Вільні слоти інвентаря", false),
        BLOCK(Cat.LEGAL, "Block Info", "Назва блока в прицілі", false),
        NIGHT(Cat.LEGAL, "Night Alert", "Попередить, що скоро ніч", false),
        BOOST(Cat.MISC, "FPS Boost", "Полегшує графіку; вимкни, щоб повернути", false);

        final Cat cat;
        final String title, desc;
        final String[] levels;
        int level, key;
        boolean on, keyHeld;
        float anim, list;

        Mod(Cat cat, String title, String desc, boolean on, String... levels) {
            this.cat = cat; this.title = title; this.desc = desc; this.on = on; this.levels = levels;
        }
    }

    public static final String[] THEMES = {"Violet", "Ocean", "Crimson", "Mint", "Sunset", "Sakura"};
    private static final int[][] COLORS = {
        {0xA855F7, 0x6366F1}, {0x38BDF8, 0x2563EB}, {0xF43F5E, 0xB91C1C},
        {0x34D399, 0x06B6D4}, {0xFB923C, 0xEC4899}, {0xF9A8D4, 0xC084FC}};

    static int theme = 0;
    static String boostBackup = "";
    static float density = 1f, size = 1f, dim = 0.55f;
    static final Map<String, int[]> POS = new HashMap<>();

    static int accent(float offset) {
        if (Mod.RAINBOW.on) {
            float hue = (System.currentTimeMillis() % 5000) / 5000f + offset * 0.3f;
            return 0xFF000000 | java.awt.Color.HSBtoRGB(hue % 1f, 0.65f, 1f);
        }
        float t = (float) (Math.sin(System.currentTimeMillis() / 700.0 + offset * 3) + 1) / 2;
        return 0xFF000000 | Ui.mix(COLORS[theme][0], COLORS[theme][1], t);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("levissvisuals.properties");
    }

    static void save() {
        Properties p = new Properties();
        for (Mod m : Mod.values()) {
            p.setProperty(m.name(), String.valueOf(m.on));
            if (m.levels.length > 0) p.setProperty("level." + m.name(), String.valueOf(m.level));
        }
        for (Mod m : Mod.values()) p.setProperty("key." + m.name(), String.valueOf(m.key));
        p.setProperty("boostBackup", boostBackup);
        p.setProperty("theme", String.valueOf(theme));
        p.setProperty("density", String.valueOf(density));
        p.setProperty("size", String.valueOf(size));
        p.setProperty("dim", String.valueOf(dim));
        POS.forEach((k, v) -> p.setProperty("pos." + k, v[0] + "," + v[1]));
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "LevissVisuals"); }
        catch (IOException e) { LevissVisuals.LOG.warn("Config save failed", e); }
    }

    static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            for (Mod m : Mod.values()) {
                m.on = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.on)));
                if (m.levels.length > 0)
                    m.level = Math.floorMod(Integer.parseInt(p.getProperty("level." + m.name(), "0")), m.levels.length);
            }
            for (Mod m : Mod.values()) m.key = Integer.parseInt(p.getProperty("key." + m.name(), "0"));
            boostBackup = p.getProperty("boostBackup", "");
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), THEMES.length);
            density = Float.parseFloat(p.getProperty("density", "1"));
            size = Float.parseFloat(p.getProperty("size", "1"));
            dim = Float.parseFloat(p.getProperty("dim", "0.55"));
            for (String k : p.stringPropertyNames()) if (k.startsWith("pos.")) {
                String[] v = p.getProperty(k).split(",");
                POS.put(k.substring(4), new int[]{Integer.parseInt(v[0]), Integer.parseInt(v[1])});
            }
        } catch (Exception e) { LevissVisuals.LOG.warn("Config load failed", e); }
    }
}
