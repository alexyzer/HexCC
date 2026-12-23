package alexyzer.hexcc;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

public class HexCCConfig {
    public static Data INSTANCE;

    @Config(name = HexCC.MOD_ID)
    public static class Data implements ConfigData {
        public Data() {
            INSTANCE = this;
        }

        public boolean ALLOW_UNKNOWN_IOTAS = false;
        public boolean ALLOW_PLAYER_DESERIALIZATION = false;
        public boolean ALLOW_INVALID_PATTERNS = false;
        public boolean PERSIST_STATE = true;
        public int REPLENISH_TICKS = 200;
        public int MAX_CASTS_PER_TICK = 10;
        public boolean STUMBLE_ON_MISHAP = false;
        public double COMPUTER_AMBIT_RADIUS = 16;
        public boolean NEEDS_STAFF_TO_CONVERT_MEDIA_TO_FUEL = true;
        public double DUST_FOR_FUEL_RATIO = 1.0;
        public boolean USE_TURTLE_CASTER_ENTITY = true;
        public boolean TURTLE_HEALTH_EFFECTS = true;
        public double MOVEMENT_THRESHOLD = 0.5;
    }
}
