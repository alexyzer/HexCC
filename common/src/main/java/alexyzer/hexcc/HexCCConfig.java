package alexyzer.hexcc;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@SuppressWarnings("CanBeFinal")
@Config(name = HexCC.MOD_ID)
public class HexCCConfig implements ConfigData {
    public static boolean ALLOW_UNKNOWN_IOTAS = false;
    public static boolean ALLOW_PLAYER_DESERIALIZATION = false;
    public static boolean ALLOW_INVALID_PATTERNS = false;
    public static boolean PERSIST_STATE = true;
    public static int REPLENISH_TICKS = 200;
    public static int MAX_CASTS_PER_TICK = 10;
    public static boolean STUMBLE_ON_MISHAP = false;
    public static double COMPUTER_AMBIT_RADIUS = 16;
    public static boolean NEEDS_STAFF_TO_CONVERT_MEDIA_TO_FUEL = true;
    public static double DUST_FOR_FUEL_RATIO = 1.0;
    public static boolean USE_TURTLE_CASTER_ENTITY = true;
    public static boolean TURTLE_HEALTH_EFFECTS = true;
    public static double MOVEMENT_THRESHOLD = 0.5;
}
