package com.example.bankcards.util;

import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@UtilityClass
public class TransliterationUtil {

    private static Map<String, String> mapSymbols = new HashMap<>();

    static {
        mapSymbols.put("а", "A");
        mapSymbols.put("б", "B");
        mapSymbols.put("в", "V");
        mapSymbols.put("г", "G");
        mapSymbols.put("д", "D");
        mapSymbols.put("е", "E");
        mapSymbols.put("ё", "E");
        mapSymbols.put("ж", "ZH");
        mapSymbols.put("з", "Z");
        mapSymbols.put("и", "I");
        mapSymbols.put("й", "I");
        mapSymbols.put("к", "K");
        mapSymbols.put("л", "L");
        mapSymbols.put("м", "M");
        mapSymbols.put("н", "N");
        mapSymbols.put("о", "O");
        mapSymbols.put("п", "P");
        mapSymbols.put("р", "R");
        mapSymbols.put("с", "S");
        mapSymbols.put("т", "T");
        mapSymbols.put("у", "U");
        mapSymbols.put("ф", "F");
        mapSymbols.put("х", "KH");
        mapSymbols.put("ц", "TS");
        mapSymbols.put("ч", "CH");
        mapSymbols.put("ш", "SH");
        mapSymbols.put("щ", "SH");
        mapSymbols.put("ъ", "IE");
        mapSymbols.put("ы", "Y");
        mapSymbols.put("ь", "");
        mapSymbols.put("э", "E");
        mapSymbols.put("ю", "JU");
        mapSymbols.put("я", "JA");
    }

    public static String translit(String fullname) {
        String[] names = fullname.split(" ");
        StringBuilder result = new StringBuilder();
        for (String name : names) {
            result.append(Arrays.stream(name.split(""))
                    .map(o -> mapSymbols.getOrDefault(o.toLowerCase(), o))
                    .collect(Collectors.joining()));
            result.append(" ");
        }
        return result.toString().strip();
    }

}
