package alexyzer.hexcc.mixin.turtle;

import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import dan200.computercraft.shared.turtle.core.TurtleBrain;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings({"DiscouragedInjectionPoint", "MissingOrInvalidOpcode"})
@Mixin(TurtleBrain.class)
public abstract class TurtleBrainFix {

    @Shadow
    private TurtleBlockEntity owner;

    @Shadow
    @SuppressWarnings("DataFlowIssue")
    private static @NotNull ComputerSide toDirection(TurtleSide side) {
        return null;
    }

    @Inject(method = "setUpgradeDirect", at = /*before new upgrade is set*/ @At(value = "JUMP", opcode = Opcodes.IFNULL, ordinal = 0))
    public void detachOldPeripheral(
            TurtleSide side, @Nullable UpgradeData<@NotNull ITurtleUpgrade> upgrade, CallbackInfoReturnable<Boolean> cir
    ) {
        var computer = owner.getLevel() != null ? owner.getServerComputer() : null;
        if (computer != null) computer.setPeripheral(toDirection(side), null);
    }
}
