package alexyzer.hexcc.misc;

import alexyzer.hexcc.mixincompanion.EntityIotaHexCCAccess;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public abstract class IStringIotaProvider<I extends Iota> {

    public abstract I createStringIota(String string);

    public abstract @Nullable String tryRead(Iota iota);

    public int getPriority() {
        return 1000;
    }

    public static final IStringIotaProvider<EntityIota> ENTITY_NAME = new IStringIotaProvider<>() {
        private static final UUID NULL = new UUID(0, 0);

        @Override
        public EntityIota createStringIota(String string) {
            var iota = new EntityIota(NULL, Component.literal(string));
            ((EntityIotaHexCCAccess) iota).hexcc$setArtificial(true);
            return iota;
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

    public static void suggest(IStringIotaProvider<?> provider) {
        if (provider.getPriority() > INSTANCE.getPriority()) INSTANCE = provider;
    }
}
