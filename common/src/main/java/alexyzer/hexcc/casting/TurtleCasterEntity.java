package alexyzer.hexcc.casting;

import alexyzer.hexcc.HexCC;
import alexyzer.hexcc.HexCCConfig;
import alexyzer.hexcc.misc.Util;
import alexyzer.hexcc.mixincompanion.FreeTurtleMoveCommand;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.shared.turtle.core.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TurtleCasterEntity extends LivingEntity {

    public final ITurtleAccess turtle;

    public TurtleCasterEntity(ITurtleAccess turtle, Level level) {
        super(TYPE, level);
        this.turtle = turtle;
    }


    //Type definition

    public static final ResourceLocation RESOURCE_LOCATION =
            ResourceLocation.fromNamespaceAndPath(HexCC.MOD_ID, "turtle_caster");

    public static final float WIDTH = 0.75f;
    public static final float HEIGHT = 0.75f;
    public static final float EYE_HEIGHT = 0.5625f;
    public static final float GROUND_OFFSET = 0.125f;

    public static final float NOMINAL_HEALTH = 20f;

    public static final EntityType<TurtleCasterEntity> TYPE =
            EntityType.Builder.<TurtleCasterEntity>of(TurtleCasterEntity::new, MobCategory.MISC)
                    .sized(WIDTH, HEIGHT)
                    .eyeHeight(EYE_HEIGHT)
                    .noSummon()
                    .noSave()
                    .build(RESOURCE_LOCATION.toString());

    public static final AttributeSupplier DEFAULT_ATTRIBUTE_SUPPLIER =
            AttributeSupplier.builder()
                    .add(Attributes.MAX_HEALTH, NOMINAL_HEALTH)
                    .build();

    //EntityFactory constructor
    protected TurtleCasterEntity(EntityType<TurtleCasterEntity> entityType, Level level) {
        super(entityType, level);
        //Not a valid use
        turtle = null;
        this.discard();
    }

    @Override
    public void tick() {
        //Doesn't tick
    }


    //Redirect position access

    public static @NotNull Vec3 position(ITurtleAccess turtle) {
        double ox = 0.5;
        double oz = 0.5;
        if (turtle instanceof TurtleBrain turtleBrain) {
            var renderOffset = turtleBrain.getRenderOffset(0);
            ox += renderOffset.x;
            oz += renderOffset.z;
        }

        var turtlePos = turtle.getPosition();
        return new Vec3(
                (double) turtlePos.getX() + ox,
                (double) turtlePos.getY() + GROUND_OFFSET,
                (double) turtlePos.getZ() + oz
        );
    }

    @Override
    public @NotNull Vec3 position() {
        return turtle != null ? position(turtle) : Vec3.ZERO;
    }

    @Override
    public void setPosRaw(double x, double y, double z) {
        if (turtle != null) {
            var oldPos = turtle.getPosition();
            if (Math.floor(x) != oldPos.getX() |
                Math.floor(y) != oldPos.getY() |
                Math.floor(z) != oldPos.getZ()
            ) {
                var level = turtle.getLevel();
                var newPos = BlockPos.containing(x, y, z);
                if (level.getBlockState(newPos).canBeReplaced()) {
                    turtle.teleportTo(level, newPos);
                }
            }
        }
        super.setPosRaw(x, y, z);
    }

    @Override
    public double getX() {
        return position().x;
    }

    @Override
    public double getX(double d) {
        return position().x + d * WIDTH;
    }

    @Override
    public double getY() {
        return position().y;
    }

    @Override
    public double getEyeY() {
        return position().y + EYE_HEIGHT;
    }

    @Override
    public double getZ() {
        return position().z;
    }

    @Override
    protected @NotNull BlockPos getOnPos(float f) {
        return BlockPos.containing(position());
    }

    @Override
    protected void reapplyPosition() {
        this.setPos(position());
    }

    @Override
    protected @NotNull AABB makeBoundingBox() {
        var position = position();
        var x = position.x;
        var y = position.y;
        var z = position.z;
        return new AABB(
                x - WIDTH, y, z - WIDTH,
                x + WIDTH, y + HEIGHT, z + WIDTH
        );
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        //Nothing
    }

    @Override
    public void gameEvent(Holder<GameEvent> holder, @Nullable Entity entity) {
        if (turtle != null)
            turtle.getLevel().gameEvent(entity, holder, position());
    }


    //Override rotation access

    @Override
    public float getXRot() {
        //Always horizontal
        return 0;
    }

    @Override
    public float getYRot() {
        if (turtle instanceof TurtleBrain actualTurtle) {
            return actualTurtle.getVisualYaw(0);
        }
        return 0;
    }

    @Override
    public void setXRot(float f) {
        //Always horizontal
    }

    @Override
    public void setYRot(float f) {
        if (turtle == null) return;
        if (Float.isFinite(f)) {
            turtle.setDirection(Direction.fromYRot(f));
        } else {
            //Inherit error case
            super.setYRot(f);
        }
    }

    public static @NotNull Vec3 getLookAngle(ITurtleAccess turtle) {
        float YRot = turtle instanceof TurtleBrain turtleBrain
                ? turtleBrain.getVisualYaw(0)
                : turtle.getDirection().toYRot();

        var YRotRads = -YRot * (float) Math.PI / 180;
        var x = Mth.sin(YRotRads);
        var z = Mth.cos(YRotRads);
        return new Vec3(x, 0, z);
    }

    private static final Vec3 NORTH = new Vec3(0, 0, 1);

    @Override
    public @NotNull Vec3 getLookAngle() {
        return turtle != null ? getLookAngle(turtle) : NORTH;
    }

    //Override motion access

    @Override
    public @NotNull Vec3 getDeltaMovement() {
        if (turtle instanceof TurtleBrain actualTurtle) {
            //Computes inverted offset from start to end of the tick. Offset is negative, float argument is partial tick.
            return actualTurtle.getRenderOffset(0).subtract(actualTurtle.getRenderOffset(1));
        }
        return Vec3.ZERO;
    }

    @Override
    public void setDeltaMovement(Vec3 deltaMovement) {
        var MOVEMENT_THRESHOLD = HexCCConfig.MOVEMENT_THRESHOLD;
        if (!(deltaMovement.lengthSqr() >= MOVEMENT_THRESHOLD * MOVEMENT_THRESHOLD)) return;

        Direction movementDirection = Util.getDominantDirection(deltaMovement.x, deltaMovement.y, deltaMovement.z);

        Direction relativeMovement = movementDirection;
        if (!movementDirection.getAxis().isVertical())
            switch (turtle.getDirection()) {
                case SOUTH -> relativeMovement = movementDirection.getOpposite();
                case WEST -> relativeMovement = movementDirection.getClockWise();
                case EAST -> relativeMovement = movementDirection.getCounterClockWise();
            }

        var freeCommand = FreeTurtleMoveCommand.wrapAsFree(switch (relativeMovement) {
            case UP -> new TurtleMoveCommand(MoveDirection.UP);
            case DOWN -> new TurtleMoveCommand(MoveDirection.DOWN);
            case NORTH -> new TurtleMoveCommand(MoveDirection.FORWARD);
            case SOUTH -> new TurtleMoveCommand(MoveDirection.BACK);
            case WEST -> new TurtleTurnCommand(TurnDirection.LEFT);
            case EAST -> new TurtleTurnCommand(TurnDirection.RIGHT);
        });
        turtle.executeCommand(freeCommand);
    }


    //Redirect health access

    @Override
    public float getHealth() {
        return NOMINAL_HEALTH;
    }

    @Override
    public void setHealth(float newHeath) {
        if (HexCCConfig.TURTLE_HEALTH_EFFECTS && turtle instanceof TurtleBrain turtleBrain) {
            var healthRatio = Math.clamp(newHeath, 0, NOMINAL_HEALTH) / NOMINAL_HEALTH;
            if (!(Math.random() <= healthRatio)) {
                var computer = turtleBrain.getOwner().getServerComputer();
                if (computer != null) computer.shutdown();
            }
        }
    }


    //Redirect slot access

    @Override
    public @NotNull ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {
        return turtle != null && equipmentSlot == EquipmentSlot.MAINHAND ?
                turtle.getInventory().getItem(turtle.getSelectedSlot()) :
                ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        if (turtle != null && equipmentSlot == EquipmentSlot.MAINHAND)
            turtle.getInventory().setItem(turtle.getSelectedSlot(), itemStack);
    }

    @Override
    public @NotNull SlotAccess getSlot(int i) {
        return turtle != null ?
                SlotAccess.forContainer(turtle.getInventory(), i) :
                SlotAccess.NULL;
    }

    @Override
    public @NotNull HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public boolean canUseSlot(EquipmentSlot equipmentSlot) {
        return equipmentSlot == EquipmentSlot.MAINHAND;
    }

    @Override
    public void swapHandItems() {
        //Nothing to swap with
    }

    @Override
    public @NotNull ItemStack getMainHandItem() {
        return turtle != null ?
                turtle.getInventory().getItem(turtle.getSelectedSlot()) :
                ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack getOffhandItem() {
        //No offhand
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack getItemInHand(InteractionHand interactionHand) {
        if (interactionHand != InteractionHand.MAIN_HAND)
            throw new IllegalArgumentException("Invalid hand " + interactionHand);

        return getMainHandItem();
    }

    @Override
    public void setItemInHand(InteractionHand interactionHand, ItemStack itemStack) {
        if (interactionHand != InteractionHand.MAIN_HAND)
            throw new IllegalArgumentException("Invalid hand " + interactionHand);

        if (turtle != null) {
            turtle.getInventory().setItem(turtle.getSelectedSlot(), itemStack);
        }
    }

    @Override
    public @NotNull Iterable<ItemStack> getHandSlots() {
        return List.of(getMainHandItem());
    }

    @Override
    public @NotNull Iterable<ItemStack> getArmorSlots() {
        return List.of();
    }

    @Override
    public @NotNull Iterable<ItemStack> getAllSlots() {
        return turtle != null ?
                Util.getItems(turtle.getInventory()) :
                List.of();
    }
}