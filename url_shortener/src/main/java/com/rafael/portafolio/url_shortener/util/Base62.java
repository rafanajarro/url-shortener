package com.rafael.portafolio.url_shortener.util;

public class Base62 {

    private final static String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final static int BASE = 62;

    public static String encode(long id) {
        if (id == 0) return "0";
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(ALPHABET.charAt((int) (id % ALPHABET.length())));
            id = id / ALPHABET.length();
        }
        return sb.reverse().toString();
    }

    public static long decode(String code) {
        long resultado = 0;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            int posicion = ALPHABET.indexOf(c);
            resultado = resultado * BASE + posicion;
        }
        return resultado;
    }
}
