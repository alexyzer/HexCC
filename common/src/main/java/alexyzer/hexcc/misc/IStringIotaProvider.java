package alexyzer.hexcc.misc;

import alexyzer.hexcc.mixincompanion.EntityIotaHexCCAccess;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public abstract class IStringIotaProvider<I extends Iota> {

    public abstract DataResult<I> createStringIota(String string);

    public abstract @Nullable String tryRead(Iota iota);

    public abstract int getPriority();

    public static final IStringIotaProvider<EntityIota> ENTITY_NAME = new IStringIotaProvider<>() {
        public static final UUID NULL = new UUID(0, 0);
        public static final int MAX_SIZE = 128;

        @Override
        public DataResult<EntityIota> createStringIota(String string) {
            if (string.length() <= MAX_SIZE) {
                var iota = new EntityIota(NULL, Component.literal(string));
                ((EntityIotaHexCCAccess) iota).hexcc$setArtificial(true);
                return DataResult.success(iota);
            } else {
                return DataResult.error(() -> "String too large");
            }
        }

        @Override
        public @Nullable String tryRead(Iota iota) {
            if (iota instanceof EntityIota entityIota && entityIota.getEntityId().equals(NULL)) {
                var entityName = entityIota.getEntityName();
                if (entityName != null) return entityName.getString();
            }
            return null;
        }

        @Override
        public int getPriority() {
            return 0;
        }
    };

    public static IStringIotaProvider<?> INSTANCE = ENTITY_NAME;
    public static final ObjectArraySet<IStringIotaProvider<?>> ALL_PROVIDERS = new ObjectArraySet<>();

    static {
        ALL_PROVIDERS.add(ENTITY_NAME);
    }

    public static void suggest(IStringIotaProvider<?> provider) {
        ALL_PROVIDERS.add(provider);
        if (provider.getPriority() > INSTANCE.getPriority()) INSTANCE = provider;
    }

    public static @Nullable String allTryRead(Iota iota) {
        for (IStringIotaProvider<?> provider : ALL_PROVIDERS) {
            var possibleString = provider.tryRead(iota);
            if (possibleString != null) return possibleString;
        }
        return null;
    }
}
