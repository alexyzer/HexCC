package alexyzer.hexcc.mixin.turtle;

import alexyzer.hexcc.HexCCConfig;
import alexyzer.hexcc.computer.StaffUpgrade;
import alexyzer.hexcc.misc.Util;
import alexyzer.hexcc.mixincompanion.FreeTurtleMoveCommand;
import at.petrak.hexcasting.api.misc.MediaConstants;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.shared.turtle.core.TurtleMoveCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TurtleMoveCommand.class)
public abstract class TurtleMoveCommandMixin implements FreeTurtleMoveCommand {
    @Redirect(method = "execute", at = @At(value = "INVOKE", target = "Ldan200/computercraft/api/turtle/ITurtleAccess;getFuelLevel()I"))
    private int continueIfCanConsumeMedia(ITurtleAccess turtle) {
        if (hexcc$free) return 1;

        var fuelLevel = turtle.getFuelLevel();
        if (fuelLevel < 1 &&
            (!HexCCConfig.NEEDS_STAFF_TO_CONVERT_MEDIA_TO_FUEL ||
             turtle.getUpgrade(TurtleSide.LEFT) instanceof StaffUpgrade ||
             turtle.getUpgrade(TurtleSide.RIGHT) instanceof StaffUpgrade)
        ) {
            var fuelQuotaInMedia = Math.max(0, (long) Math.ceil(
                    HexCCConfig.DUST_FOR_FUEL_RATIO * MediaConstants.DUST_UNIT
            ));

            var turtleInventory = turtle.getInventory();
            var costLeftSimulated = Util.extractMediaFromInventory(
                    Util.getItems(turtleInventory),
                    fuelQuotaInMedia,
                    false,
                    true,
                    null,
                    turtleInventory.getContainerSize()
            );

            if (costLeftSimulated <= 0) fuelLevel = 1;
        }
        return fuelLevel;
    }

    @Unique
    private boolean hexcc$free = false;

    @Override
    public void hexcc$setFree() {
        hexcc$free = true;
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", target = "Ldan200/computercraft/api/turtle/ITurtleAccess;consumeFuel(I)Z"))
    private boolean skipConsumeIfFree(ITurtleAccess turtle, int fuel) {
        return hexcc$free || turtle.consumeFuel(fuel);
    }
}
