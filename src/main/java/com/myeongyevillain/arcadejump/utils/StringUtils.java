package com.myeongyevillain.arcadejump.utils;

import org.bukkit.ChatColor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class StringUtils {
    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("(§|§)(\\{HEX:([0-9A-Fa-f]*)\\})");

    public StringUtils() {
    }

    public static String translateColors(String string) {
        String output = ChatColor.translateAlternateColorCodes('§', string);
        while(true) {
            Matcher matcher = HEX_COLOR_PATTERN.matcher(output);
            if (!matcher.find()) {
                return output;
            }

            output = matcher.replaceFirst(parseHexColor(matcher.group(3)));
        }
    }

    public static List<String> translateColors(List<String> list) {
        return (List)list.stream().map(StringUtils::translateColors).collect(Collectors.toList());
    }

    private static String parseHexColor(String hexColor) {
        if (hexColor.length() != 6 && hexColor.length() != 3) {
            return hexColor;
        } else {
            StringBuilder magic = new StringBuilder("§x");
            int multiplier = hexColor.length() == 3 ? 2 : 1;
            char[] var3 = hexColor.toCharArray();
            int var4 = var3.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                char ch = var3[var5];

                for(int i = 0; i < multiplier; ++i) {
                    magic.append('§').append(ch);
                }
            }

            return magic.toString();
        }
    }
}