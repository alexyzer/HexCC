package alexyzer.hexcc.casting;

import alexyzer.hexcc.HexCCConfig;
import alexyzer.hexcc.misc.Util;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.MishapEnvironment;
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.TurtleSide;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class TurtleCastEnv extends CastingEnvironment implements IComputerBasedCastEnv {

    public final ITurtleAccess turtle;
    public final @Nullable TurtleCasterEntity castingEntity;
    public FrozenPigment pigment = FrozenPigment.DEFAULT.get();

    public TurtleCastEnv(ITurtleAccess turtle) {
        super((ServerLevel) turtle.getLevel());
        this.turtle = turtle;
        this.castingEntity = HexCCConfig.USE_TURTLE_CASTER_ENTITY
                ? new TurtleCasterEntity(turtle, turtle.getLevel())
                : null;
    }


    //IComputerBasedCastEnv

    public final Util.DumpableList<String> revealBuffer = new Util.DumpableList<>();
    public @Nullable OperatorSideEffect.DoMishap lastMishap;

    @Override
    public Util.DumpableList<String> getRevealBuffer() {
        return revealBuffer;
    }

    @Override
    public Vec3 getPos() {
        return TurtleCasterEntity.position(turtle);
    }

    @Override
    public Vec3 getDir() {
        return TurtleCasterEntity.getLookAngle(turtle);
    }

    public @Nullable OperatorSideEffect.DoMishap getLastMishap() {
        return lastMishap;
    }

    public void clearMishap() {
        lastMishap = null;
    }

    @Override
    public void printMessage(Component component) {
        revealBuffer.add(component.getString());
    }

    @Override
    public void postExecution(CastResult result) {
        lastMishap = checkMishap(result);
        super.postExecution(result);
    }

    //CastingEnvironment

    @Override
    public @Nullable LivingEntity getCastingEntity() {
        return castingEntity;
    }

    @Override
    public MishapEnvironment getMishapEnvironment() {
        return new NoOpMishapEnv(world, getCastingEntity() instanceof ServerPlayer player ? player : null);
    }

    @Override
    public Vec3 mishapSprayPos() {
        return turtle.getPosition().getCenter();
    }

    public static long extractTurtleMedia(ITurtleAccess turtle, long cost, boolean simulate) {
        var turtleInventory = turtle.getInventory();
        var items = new ItemStack[18];

        var leftUpgrade = turtle.getUpgradeHandle(TurtleSide.LEFT);
        items[0] = leftUpgrade != null ? leftUpgrade.getItem() : ItemStack.EMPTY;

        var rightUpgrade = turtle.getUpgradeHandle(TurtleSide.RIGHT);
        items[1] = rightUpgrade != null ? rightUpgrade.getItem() : ItemStack.EMPTY;

        for (int i = 0; i < 16; i++) items[i + 2] = turtleInventory.getItem(i);

        try {
            return Util.extractMediaFromInventory(
                    Arrays.asList(items),
                    cost, false, simulate, null,
                    18
            );
        } finally {
            if (leftUpgrade != null) leftUpgrade.setItem(items[0]);
            if (rightUpgrade != null) rightUpgrade.setItem(items[1]);
        }
    }

    @Override
    protected long extractMediaEnvironment(long cost, boolean simulate) {
        return extractTurtleMedia(turtle, cost, simulate);
    }

    @Override
    protected boolean isVecInRangeEnvironment(Vec3 vec) {
        return vec.distanceToSqr(turtle.getPosition().getCenter()) <= HexCCConfig.COMPUTER_AMBIT_RADIUS * HexCCConfig.COMPUTER_AMBIT_RADIUS + 1.0E-11;
    }

    @Override
    protected boolean hasEditPermissionsAtEnvironment(BlockPos blockPos) {
        return true;
    }

    @Override
    public InteractionHand getCastingHand() {
        return InteractionHand.MAIN_HAND;
    }

    @Override
    public List<ItemStack> getUsableStacks(StackDiscoveryMode mode) {
        return Util.getItems(turtle.getInventory());
    }

    @Override
    public List<HeldItemInfo> getPrimaryStacks() {
        return List.of(new HeldItemInfo(turtle.getInventory().getItem(turtle.getSelectedSlot()), null));
    }

    /**
     * @see CastingEnvironment#replaceItemForPlayer
     **/
    @Override
    public boolean replaceItem(Predicate<ItemStack> stackOk, ItemStack replaceWith, @Nullable InteractionHand ignoredHand) {
        var items = turtle.getInventory();
        var selectedSlot = turtle.getSelectedSlot();

        for (var i = items.getContainerSize() - 1; i >= 0; i--)
            if (i != selectedSlot && stackOk.test(items.getItem(i))) {
                items.setItem(i, replaceWith);
                return true;
            }

        if (stackOk.test(items.getItem(selectedSlot))) {
            items.setItem(selectedSlot, replaceWith);
            return true;
        }

        return false;
    }

    @Override
    public FrozenPigment getPigment() {
        return pigment;
    }

    @Override
    public @Nullable FrozenPigment setPigment(@Nullable FrozenPigment pigment) {
        var old = this.pigment;
        this.pigment = pigment;
        return old;
    }

    @Override
    public void produceParticles(ParticleSpray particles, FrozenPigment colorizer) {
        particles.sprayParticles(world, colorizer);
    }

    @Override
    public boolean isEnlightened() {
        return true;
    }
}