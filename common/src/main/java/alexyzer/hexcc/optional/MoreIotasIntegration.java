package alexyzer.hexcc.optional;

import alexyzer.hexcc.misc.IStringIotaProvider;
import at.petrak.hexcasting.api.casting.iota.Iota;
import org.jetbrains.annotations.Nullable;
import ram.talia.moreiotas.MoreIotasConfig;
import ram.talia.moreiotas.api.casting.iota.StringIota;

public class MoreIotasIntegration {

    public static final IStringIotaProvider<StringIota> MOREIOTAS_STRING = new IStringIotaProvider<>() {
        @Override
        public StringIota createStringIota(String string) {
            return StringIota.makeUnchecked(
                    string.length() <= MAX_STRING_SIZE || MAX_STRING_SIZE == -1
                            ? string
                            : string.substring(0, MAX_STRING_SIZE)
            );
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

    private static int MAX_STRING_SIZE = -1;

    public static void init() {
        try {
            var maxStringSizeField = MoreIotasConfig.class.getField("maxStringSize");
            var maxStringSizeSpec = maxStringSizeField.get(null);
            var getMethod = maxStringSizeField.getType().getMethod("get");
            MAX_STRING_SIZE = (int) getMethod.invoke(maxStringSizeSpec);
        } catch (Exception ignored) {
        }

        IStringIotaProvider.suggest(MOREIOTAS_STRING);
    }
}
