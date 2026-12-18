package alexyzer.hexcc.optional;

import alexyzer.hexcc.misc.IStringIotaProvider;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.mojang.serialization.DataResult;
import org.jetbrains.annotations.Nullable;
import ram.talia.moreiotas.api.casting.iota.StringIota;

public class MoreIotasIntegration {

    public static final IStringIotaProvider<StringIota> MOREIOTAS_STRING = new IStringIotaProvider<>() {
        @Override
        public DataResult<StringIota> createStringIota(String string) {
            try {
                return DataResult.success(StringIota.make(string));
            } catch (Exception e) {
                return DataResult.error(e::getMessage);
            }
        }

        @Override
        public @Nullable String tryRead(Iota iota) {
            return iota instanceof StringIota stringIota ? stringIota.string : null;
        }

        @Override
        public int getPriority() {
            return 1000;
        }
    };

    public static void init() {
        IStringIotaProvider.suggest(MOREIOTAS_STRING);
    }
}
