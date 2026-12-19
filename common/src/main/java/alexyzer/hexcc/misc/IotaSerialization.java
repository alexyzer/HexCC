package alexyzer.hexcc.misc;

import alexyzer.hexcc.mixincompanion.LanguageWorkaround;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

public class IotaSerialization {
    private static final ThreadLocal<Deque<Context>> contextFrames = ThreadLocal.withInitial(ArrayDeque::new);

    public static @Nullable Context getCurrentContext() {
        return contextFrames.get().peek();
    }

    public static Iota deserialize(Object iotaRepresentable, boolean moderate, int startSize) throws DeserializationLimitException {
        contextFrames.get().push(new Context(moderate, startSize));
        var decodeResult = IotaType.TYPED_CODEC.decode(LuaOps.INSTANCE, iotaRepresentable);
        return decodeResult.getPartialOrThrow().getFirst();
    }

    public static Object serialize(Object iotaRepresentable) {
        try {
            LanguageWorkaround.useClientEnglish.set(true);
            return IotaType.TYPED_CODEC.encode((Iota) iotaRepresentable, LuaOps.INSTANCE, null).getPartialOrThrow();
        } finally {
            LanguageWorkaround.useClientEnglish.set(false);
        }
    }

    public static final class Context {
        public final boolean moderate;
        public int totalSize;
        public int depth = 0;

        private Context(boolean moderate, int startSize) {
            this.moderate = moderate;
            this.totalSize = startSize;
        }
    }

    public static class DeserializationLimitException extends RuntimeException {
        @Override
        public String getMessage() {
            return "Exceeded Iota deserialization limit";
        }
    }
}
