package com.power16.skyblockCopy.utils;

import com.power16.skyblockCopy.SkyblockCopy;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

public class SharedMethods {

    public List<String> wrap(String text) {
        int maxLength = SkyblockCopy.getInstance().getSharedConfig().getMaxLoreLineSize();
        String defaultColor = ChatColor.GRAY.toString();
        text = text.replace(ChatColor.RESET.toString(), defaultColor);

        List<String> lines = new ArrayList<>();
        String color = defaultColor;
        StringBuilder line = new StringBuilder(color);
        int length = 0;

        for (String word : text.split(" ")) {
            int wordLength = ChatColor.stripColor(word).length();

            if (length > 0 && length + 1 + wordLength > maxLength) {
                lines.add(line.toString());
                line = new StringBuilder(color);
                length = 0;
            }
            if (length > 0) {
                line.append(' ');
                length++;
            }
            line.append(word);
            length += wordLength;
            color = ChatColor.getLastColors(color + word);
        }

        if (length > 0) lines.add(line.toString());
        return lines;
    }

    public String toRoman(int number) {
        int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] numerals = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < values.length; i++) {
            while (number >= values[i]) {
                number -= values[i];
                result.append(numerals[i]);
            }
        }

        return result.toString();
    }
}
