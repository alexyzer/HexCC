package alexyzer.hexcc.fabric;

import alexyzer.hexcc.computer.BatteryTurtleUpgrade;
import alexyzer.hexcc.computer.StaffTurtleUpgrade;
import dan200.computercraft.api.client.FabricComputerCraftAPIClient;
import dan200.computercraft.api.client.turtle.TurtleUpgradeModeller;
import net.fabricmc.api.ClientModInitializer;

public final class HexCCFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricComputerCraftAPIClient.registerTurtleUpgradeModeller(StaffTurtleUpgrade.TYPE, TurtleUpgradeModeller.flatItem());
        FabricComputerCraftAPIClient.registerTurtleUpgradeModeller(BatteryTurtleUpgrade.TYPE, BatteryTurtleUpgrade.UPGRADE_MODELLER);
    }
}
