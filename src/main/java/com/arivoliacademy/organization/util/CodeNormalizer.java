package com.arivoliacademy.organization.util;

public final class CodeNormalizer {

    private CodeNormalizer() {
    }

    public static String normalize(String code) {
        if (code == null) {
            return null;
        }
        return code.trim().toUpperCase();
    }
}
