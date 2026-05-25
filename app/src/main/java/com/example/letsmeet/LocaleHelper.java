package com.example.letsmeet;

import android.content.Context;
import android.content.res.Configuration;
import android.os.LocaleList;

import java.util.Locale;

public class LocaleHelper {

    private static void persistLanguage(Context context, String language) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("app_lang", Context.MODE_PRIVATE);
        prefs.edit().putString("language", language).apply();
    }

    public static Context onAttach(Context context) {
        String lang = getLanguage(context);
        return setLocale(context, lang);
    }


    // Соответственно, вызов в setLocale:
    public static Context setLocale(Context context, String language) {
        persistLanguage(context, language);

        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResourcesV24(context, language);
        //}
        //return updateResourcesLegacy(context, language);
    }

    private static Context updateResourcesV24(Context context, String language) {
        Locale locale = new Locale(language);
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(locale);
        configuration.setLocales(new LocaleList(locale));
        return context.createConfigurationContext(configuration);
    }

    public static String getLanguage(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("app_lang", Context.MODE_PRIVATE);
        return prefs.getString("language", "en"); // по умолчанию английский
    }
}

