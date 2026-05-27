package com.bancaffee.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

public final class VietnameseHelper {
    private VietnameseHelper() {}
    public static String removeSign(String value) {
        if (value == null) return "";
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        String noMarks = Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(normalized).replaceAll("");
        return noMarks.replace('đ', 'd').replace('Đ', 'D');
    }
}
