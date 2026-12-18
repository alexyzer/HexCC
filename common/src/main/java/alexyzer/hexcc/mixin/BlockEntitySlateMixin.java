package alexyzer.hexcc.mixin;

import alexyzer.hexcc.computer.IotaHolderPeripheral.HexCCIotaHolder;
import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.blocks.circles.BlockEntitySlate;
import dan200.computercraft.api.lua.LuaException;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockEntitySlate.class)
public abstract class BlockEntitySlateMixin implements HexCCIotaHolder {
    @Shadow
    public @Nullable HexPattern pattern;

    @Override
    public Iota hexcc$readIota() {
        return pattern != null ? new PatternIota(pattern) : new NullIota();
    }

    @Override
    public void hexcc$writeIota(Iota iota) throws LuaException {
        if (iota instanceof PatternIota patternIota) {
            pattern = patternIota.getPattern();
        } else if (iota instanceof NullIota) {
            pattern = null;
        } else {
            throw new LuaException("Expected pattern or nil");
        }
        ((HexBlockEntity) (Object) this).sync();
    }
}
