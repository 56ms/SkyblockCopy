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

    public String formatCompact(double value, boolean roundUp) {
        if (value < 1000) {
            long whole = roundUp ? (long) Math.ceil(value) : (long) Math.floor(value);
            return String.valueOf(whole);
        }

        String[] suffixes = {"", "k", "M", "B", "T", "Q"};
        int index = 0;
        while (value >= 1000 && index < suffixes.length - 1) {
            value /= 1000;
            index++;
        }

        double cut = Math.floor(value * 10) / 10;
        String text = cut == Math.floor(cut) ? String.valueOf((long) cut) : String.valueOf(cut);
        return text + suffixes[index];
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
