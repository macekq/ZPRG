package cz.spseiostrava.kac.sudoku_skola;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * Jazyk aplikace přes per-app language API z AppCompat.
 * Volba se ukládá automaticky (viz AppLocalesMetadataHolderService v manifestu)
 * a funguje i na Androidu starším než 13.
 */
public final class LanguageHelper {

    public static final String SYSTEM = "";
    public static final String CZECH = "cs";
    public static final String ENGLISH = "en";

    private LanguageHelper() {}

    /** Aktuálně zvolený jazyk: "cs", "en", nebo "" (podle systému). */
    public static String getCurrent() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty() || locales.get(0) == null) return SYSTEM;
        return locales.get(0).getLanguage();
    }

    /** Nastaví jazyk; aktivity se samy znovu vytvoří v novém jazyce. */
    public static void set(String languageTag) {
        if (languageTag.equals(getCurrent())) return;
        AppCompatDelegate.setApplicationLocales(
                languageTag.isEmpty()
                        ? LocaleListCompat.getEmptyLocaleList()
                        : LocaleListCompat.forLanguageTags(languageTag));
    }
}
