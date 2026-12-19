package alexyzer.hexcc.optional;

import dan200.computercraft.impl.Peripherals;
import dan200.computercraft.shared.peripheral.generic.ComponentLookup;
import gay.object.ioticblocks.api.IoticBlocksAPI;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("UnstableApiUsage")
public class IoticBlocksIntegration {

    //Scan blocks for ADIotaHolder using IoticBlocksApi

    private static class IoticBlocksIotaHolderLookup implements ComponentLookup {
        private static final IoticBlocksIotaHolderLookup INSTANCE = new IoticBlocksIotaHolderLookup();

        @Override
        public @Nullable Object find(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull BlockEntity blockEntity, @NotNull Direction side) {
            return IoticBlocksAPI.INSTANCE.findIotaHolder(level, pos);
        }
    }

    public static void init() {
        Peripherals.addGenericLookup(IoticBlocksIotaHolderLookup.INSTANCE);
    }
}
