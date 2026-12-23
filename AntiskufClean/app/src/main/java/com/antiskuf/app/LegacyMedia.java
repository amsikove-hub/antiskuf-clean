package com.antiskuf.app;

import android.content.Context;
import android.content.res.Resources;
import java.io.*;

final class LegacyMedia {
    private static volatile Resources source;
    static String connect(Context context) {
        for (String id : new String[]{"com.antiskuf.app.personal.migration", "com.antiskuf.app.personal"}) {
            try {
                Resources resources = context.getPackageManager().getResourcesForApplication(id);
                try (InputStream hero = resources.getAssets().open("personal/approved_hero.jpg")) {
                    source = resources;
                    return "Фото и упражнения подключены из " + id;
                }
            } catch (Exception ignored) {}
        }
        return "Медиатека прежней версии не найдена";
    }

    static InputStream open(Context context, String path) throws IOException {
        Resources old = source;
        if (old != null) {
            try { return old.getAssets().open(path); }
            catch (IOException ignored) {}
        }
        return context.getAssets().open(path);
    }
}
