package com.pro.cinemania.util;

import android.content.Context;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class AssetsReader {
    public static String loadJSONFromAsset(Context context, String fileName) {
        try {
            InputStream is = context.getAssets().open(fileName);
            byte[] buffer = new byte[is.available()];
            int read = is.read(buffer);
            is.close();
            if (read <= 0) return null;
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}