package com.financeiro.desktop;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser simples para este demo (sem dependências externas).
 * Para produção, use Jackson/Gson.
 */
public class SimpleJson {

    private static final Pattern OBJ_PATTERN = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);

    public static List<Map<String, String>> parseArrayOfObjects(String json) {
        List<Map<String, String>> out = new ArrayList<>();
        Matcher m = OBJ_PATTERN.matcher(json);
        while (m.find()) {
            String obj = m.group(1);
            out.add(parseFlatObject(obj));
        }
        return out;
    }

    private static Map<String, String> parseFlatObject(String body) {
        Map<String, String> map = new HashMap<>();
        // split by commas not inside quotes (simple)
        String[] parts = body.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String p : parts) {
            String[] kv = p.split(":", 2);
            if (kv.length != 2) continue;
            String key = strip(kv[0]);
            String val = strip(kv[1]);
            map.put(key, val);
        }
        return map;
    }

    private static String strip(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    public static BigDecimal parseBigDecimalValue(String json) {
        // backend returns a number as plain JSON number, e.g. 123.45
        String t = json.trim();
        if (t.startsWith("\"") && t.endsWith("\"")) t = t.substring(1, t.length()-1);
        return new BigDecimal(t);
    }
}
