package alexyzer.hexcc.mixin.turtle;

import alexyzer.hexcc.HexCCConfig;
import alexyzer.hexcc.computer.StaffUpgrade;
import alexyzer.hexcc.misc.Util;
import at.petrak.hexcasting.api.misc.MediaConstants;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.shared.turtle.core.TurtleBrain;
import net.minecraft.world.Container;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(TurtleBrain.class)
public abstract class TurtleBrainMixin {

    @Shadow
    public abstract @Nullable ITurtleUpgrade getUpgrade(TurtleSide side);

    @Shadow
    public abstract Container getInventory();

    @Shadow
    public abstract int getFuelLevel();

    @Shadow
    public abstract void setFuelLevel(int level);

    @SuppressWarnings("InjectLocalCaptureCanBeReplacedWithLocal")
    @Inject(method = "consumeFuel", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true)
    public void consumeFuel(int fuel, CallbackInfoReturnable<Boolean> cir, int consumption) {
        if (/*already successful*/cir.getReturnValue()) return;
        else if (!HexCCConfig.NEEDS_STAFF_TO_CONVERT_MEDIA_TO_FUEL ||
                 getUpgrade(TurtleSide.LEFT) instanceof StaffUpgrade ||
                 getUpgrade(TurtleSide.RIGHT) instanceof StaffUpgrade
        ) {
            var turtleInventory = getInventory();
            var containerSize = turtleInventory.getContainerSize();
            var items = Util.getItems(turtleInventory);

            var fuelQuota = consumption - getFuelLevel();
            var fuelQuotaInMedia = Math.max(0, (long) Math.ceil(
                    (double) fuelQuota * HexCCConfig.DUST_FOR_FUEL_RATIO * MediaConstants.DUST_UNIT
            ));

            var costLeftSimulated = Util.extractMediaFromInventory(
                    items,
                    fuelQuotaInMedia,
                    false,
                    true,
                    null,
                    containerSize
            );
            if (costLeftSimulated > 0)
                //Cannot help here with media, aborting
                return;

            //Actually extract
            var costLeft = Util.extractMediaFromInventory(
                    items,
                    fuelQuotaInMedia,
                    false,
                    false,
                    null,
                    containerSize
            );
            //Also consume the remaining fuel
            setFuelLevel(0);

            if (/*sanity check*/costLeft <= 0)
                cir.setReturnValue(true);
        }
    }
}
