package alexyzer.hexcc;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = HexCC.MOD_ID)
public class HexCCConfig implements ConfigData {
    public static boolean ALLOW_UNKNOWN_IOTAS = false;
    public static boolean ALLOW_PLAYER_DESERIALIZATION = false;
    public static boolean ALLOW_INVALID_PATTERNS = false;
    public static boolean PERSIST_STATE = true;
    public static int REPLENISH_TICKS = 200;
    public static int MAX_CASTS_PER_TICK = 10;
    public static boolean STUMBLE_ON_MISHAP = false;
    public static double MEDIA_TO_FUEL_RATIO = 4;
    public static double MOVEMENT_THRESHOLD = 0.5;
}
