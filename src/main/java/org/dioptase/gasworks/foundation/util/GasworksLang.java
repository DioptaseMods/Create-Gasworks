package org.dioptase.gasworks.foundation.util;

import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.lang.LangBuilder;
import net.createmod.catnip.lang.LangNumberFormat;
import org.dioptase.gasworks.Gasworks;

public class GasworksLang extends Lang {
    public static LangBuilder builder() {
        return new LangBuilder(Gasworks.MOD_ID);
    }

    public static LangBuilder number(double d) {
        return builder().text(LangNumberFormat.format(d));
    }

    public static LangBuilder translate(String langKey, Object... args) {
        return builder().translate(langKey, args);
    }

    public static LangBuilder text(String text) {
        return builder().text(text);
    }
}
