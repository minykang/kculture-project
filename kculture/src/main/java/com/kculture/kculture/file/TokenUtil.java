package com.kculture.kculture.file;

import java.security.SecureRandom;

public class TokenUtil {
    private static final String ALPH = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RND = new SecureRandom();

    public static String random() {
        StringBuilder sb = new StringBuilder(32);
        for (int i = 0; i < 32; i++) sb.append(ALPH.charAt(RND.nextInt(ALPH.length())));
        return sb.toString();
    }
}
