package com.keycombiner.model;

public class KeyCombinerModel {

    public String xorHexStrings(String hex1, String hex2) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < 32; i += 2) {
            int b1 = Integer.parseInt(hex1.substring(i, i + 2), 16);
            int b2 = Integer.parseInt(hex2.substring(i, i + 2), 16);
            int xor = b1 ^ b2;
            result.append(String.format("%02X", xor));
        }

        return result.toString();
    }
}
