package com.lukeonuke.kit.common.service;

import java.util.HexFormat;

public class TextService {
    public static String hex(byte[] bytes){
        return HexFormat.of().formatHex(bytes);
    }
}
