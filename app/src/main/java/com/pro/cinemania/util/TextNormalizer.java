package com.pro.cinemania.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TextNormalizer {
    // Xoá toàn bộ dấu tổ hợp (diacritics)
    private static final Pattern DIACRITICS =
            Pattern.compile("\\p{InCombiningDiacriticalMarks}+|\\p{M}+");

    private TextNormalizer() {}

    public static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = DIACRITICS.matcher(n).replaceAll("");     // bỏ dấu
        n = n.replace('đ','d').replace('Đ','D');      // chuẩn hoá đ/Đ
        return n.toLowerCase(Locale.ROOT).trim();     // không phân biệt hoa/thường
    }
}
