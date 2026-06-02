package com.example.urlShortener;

import java.nio.charset.StandardCharsets;

public final class Base62Encoder {

    private static final char[] ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final int BASE = ALPHABET.length;

    private Base62Encoder() {
    }

    public static String encode(long value) {
        if (value == 0) {
            return "0";
        }

        StringBuilder builder = new StringBuilder();
        while (value > 0) {
            int remainder = (int) (value % BASE);
            builder.append(ALPHABET[remainder]);
            value /= BASE;
        }
        return builder.reverse().toString();
    }

    public static long decode(String shortKey) {
        long result = 0;
        for (char character : shortKey.toCharArray()) {
            result = result * BASE + valueOf(character);
        }
        return result;
    }

    private static int valueOf(char character) {
        for (int i = 0; i < ALPHABET.length; i++) {
            if (ALPHABET[i] == character) {
                return i;
            }
        }
        throw new IllegalArgumentException("Invalid Base62 character: " + character);
    }
}
