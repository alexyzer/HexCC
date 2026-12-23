package alexyzer.hexcc;

import alexyzer.hexcc.computer.HexLib;
import alexyzer.hexcc.computer.IotaHolderPeripheral;
import alexyzer.hexcc.misc.IotaPermit;
import alexyzer.hexcc.optional.IoticBlocksIntegration;
import alexyzer.hexcc.optional.MoreIotasIntegration;
import com.mojang.logging.LogUtils;
import dan200.computercraft.api.ComputerCraftAPI;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.util.function.Function;

public final class HexCC {
    public static final String MOD_ID = "hexcc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void onCommonSetup(Function<String, Boolean> isModLoaded) {
        AutoConfig.register(HexCCConfig.Data.class, Toml4jConfigSerializer::new);
        IotaPermit.BuiltInValidators.register();
        ComputerCraftAPI.registerAPIFactory(computer -> HexLib.INSTANCE);
        ComputerCraftAPI.registerGenericSource(new IotaHolderPeripheral());

        if (isModLoaded.apply("moreiotas"))
            MoreIotasIntegration.init();

        if (isModLoaded.apply("ioticblocks"))
            IoticBlocksIntegration.init();
    }

    public static void onReloadAsync(ResourceManager resourceManager) {
        IotaPermit.reload(resourceManager);
        HexLib.generatePatternLookup();
    }

    public static void onServerStopping(MinecraftServer server) {
        IotaPermit.close();
    }
}
