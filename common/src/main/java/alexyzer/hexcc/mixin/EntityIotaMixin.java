package alexyzer.hexcc.mixin;

import alexyzer.hexcc.casting.TurtleCastEnv;
import alexyzer.hexcc.computer.StaffPeripheral;
import alexyzer.hexcc.mixincompanion.EntityIotaHexCCAccess;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(EntityIota.class)
public class EntityIotaMixin implements EntityIotaHexCCAccess {
    @Unique
    private boolean hexcc$artificial = false;

    @Override
    public boolean hexcc$isArtificial() {
        return hexcc$artificial;
    }

    @Override
    public void hexcc$setArtificial(boolean value) {
        hexcc$artificial = value;
    }

    @Shadow
    private @Final UUID entityId;

    //Also search in casting turtle
    @Inject(method = "getEntity", at = @At("RETURN"), cancellable = true)
    private void getEntity(ServerLevel level, CallbackInfoReturnable<Entity> cir) {
        if (cir.getReturnValue() == null) {
            var frame = StaffPeripheral.MethodFrame.getCurrent();
            if (frame != null && frame.vm.getEnv() instanceof TurtleCastEnv turtleEnv) {
                var turtleCaster = turtleEnv.castingEntity;
                if (entityId == turtleCaster.getUUID()) {
                    cir.setReturnValue(turtleCaster);
                    cir.cancel();
                }
            }
        }
    }
}
