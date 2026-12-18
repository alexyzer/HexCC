package alexyzer.hexcc.computer;

import alexyzer.hexcc.HexCC;
import alexyzer.hexcc.misc.IotaSerialization;
import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.casting.iota.Iota;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.GenericPeripheral;
import dan200.computercraft.api.peripheral.PeripheralType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public class IotaHolderPeripheral implements GenericPeripheral {
    public static final String TYPE = "iota_holder";
    public static final ResourceLocation RESOURCE_LOCATION = ResourceLocation.fromNamespaceAndPath(HexCC.MOD_ID, TYPE);

    @Override
    public @NotNull String id() {
        return RESOURCE_LOCATION.toString();
    }

    @Override
    public @NotNull PeripheralType getType() {
        return PeripheralType.ofType(TYPE);
    }

    @LuaFunction(value = "readIota", mainThread = true)
    public static Object lua$readIota(ADIotaHolder iotaHolder) throws LuaException {
        var iota = iotaHolder.readIota();
        if (iota == null) throw new LuaException("No iota is available to read");
        return IotaSerialization.serialize(iota);
    }

    @LuaFunction(value = "writeIota", mainThread = true)
    public static void lua$writeIota(ADIotaHolder iotaHolder, Object luaIota) {
        var level = (ServerLevel) ((BlockEntity) iotaHolder).getLevel();
        var iota = IotaSerialization.deserialize(luaIota, level, true, 0);
        iotaHolder.writeIota(iota, false);
    }

    @LuaFunction(value = "readIota", mainThread = true)
    public static Object lua$readIota(HexCCIotaHolder iotaHolder) throws LuaException {
        if (iotaHolder instanceof ADIotaHolder adIotaHolder) {
            return lua$readIota(adIotaHolder);
        } else {
            return IotaSerialization.serialize(iotaHolder.hexcc$readIota());
        }
    }

    @LuaFunction(value = "writeIota", mainThread = true)
    public static void lua$writeIota(HexCCIotaHolder iotaHolder, Object luaIota) throws LuaException {
        if (iotaHolder instanceof ADIotaHolder adIotaHolder) {
            lua$writeIota(adIotaHolder, luaIota);
        } else {
            var level = (ServerLevel) ((BlockEntity) iotaHolder).getLevel();
            var iota = IotaSerialization.deserialize(luaIota, level, true, 0);
            iotaHolder.hexcc$writeIota(iota);
        }
    }

    public interface HexCCIotaHolder {
        Iota hexcc$readIota() throws LuaException;
        void hexcc$writeIota(Iota iota) throws LuaException;
    }
}
