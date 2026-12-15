package alexyzer.hexcc.computer;

import alexyzer.hexcc.HexCC;
import at.petrak.hexcasting.common.lib.HexItems;
import com.mojang.math.Transformation;
import dan200.computercraft.api.client.TransformedModel;
import dan200.computercraft.api.client.turtle.TurtleUpgradeModeller;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.turtle.TurtleUpgradeType;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.api.upgrades.UpgradeType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public class BatteryTurtleUpgrade implements ITurtleUpgrade {

    public static final BatteryTurtleUpgrade INSTANCE = new BatteryTurtleUpgrade();
    public static final UpgradeType<@NotNull BatteryTurtleUpgrade> TYPE = UpgradeType.simple(INSTANCE);
    public static final ResourceLocation RESOURCE_LOCATION = ResourceLocation.fromNamespaceAndPath(HexCC.MOD_ID, "battery");

    private static Transformation transformWithOffset(float offset) {
        return new Transformation(new Matrix4f(
                /*  (z+offset, y, 1-x)  */
                0,      0,     -1,      0,
                0,      1,      0,      0,
                1,      0,      0,      0,
                offset, 0,      1,      1
        ));
    }

    private static final Transformation leftTransform = transformWithOffset(-0.4065f);
    private static final Transformation rightTransform = transformWithOffset(0.4065f);

    public static final TurtleUpgradeModeller<@NotNull BatteryTurtleUpgrade> UPGRADE_MODELLER =
            new TurtleUpgradeModeller<>() {
                @Override
                public @NotNull TransformedModel getModel(BatteryTurtleUpgrade upgrade, @NotNull UpgradeData<@NotNull ITurtleUpgrade> data, @NotNull TurtleSide side) {
                    return getModelForItem(data.getUpgradeItem(), side);
                }

                @Override
                public @NotNull TransformedModel getModel(BatteryTurtleUpgrade upgrade, @Nullable ITurtleAccess turtle, @NotNull TurtleSide side, @NotNull DataComponentPatch data) {
                    var upgradeData = turtle != null ? turtle.getUpgradeWithData(side) : null;
                    return upgradeData != null
                            ? getModelForItem(upgradeData.getUpgradeItem(), side)
                            : getModelForItem(HexItems.BATTERY_CRYSTAL_STACK.get(), side);
                }

                private static TransformedModel getModelForItem(ItemStack item, TurtleSide side) {
                    return new TransformedModel(
                            Minecraft.getInstance().getItemRenderer().getModel(item, null, null, 0),
                            side == TurtleSide.LEFT ? leftTransform : rightTransform
                    );
                }
            };

    @Override
    public @NotNull UpgradeType<? extends @NotNull ITurtleUpgrade> getType() {
        return TYPE;
    }

    @Override
    public @NotNull Component getAdjective() {
        return Component.translatable("upgrade.hexcc.battery.adjective");
    }

    @Override
    public @NotNull ItemStack getCraftingItem() {
        return HexItems.BATTERY.get().getDefaultInstance();
    }

    @Override
    public @NotNull TurtleUpgradeType getUpgradeType() {
        return TurtleUpgradeType.PERIPHERAL;
    }

    @Override
    public boolean isItemSuitable(@NotNull ItemStack stack) {
        return ItemStack.isSameItem(getCraftingItem(), stack);
    }
}