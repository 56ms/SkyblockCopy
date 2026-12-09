package com.power16.skyblockCopy.players;

import org.bukkit.ChatColor;

public enum Stat {
    DAMAGE("Damage", "", ChatColor.RED, 0, false),
    STRENGTH("Strength", "❁", ChatColor.RED, 0, false),
    CRIT_CHANCE("Crit Chance", "☣", ChatColor.BLUE, 30, true),
    CRIT_DAMAGE("Crit Damage", "☠", ChatColor.BLUE, 50, true),
    HEALTH("Health", "❤", ChatColor.RED, 100, false),
    DEFENSE("Defense", "❈", ChatColor.GREEN, 0, false),
    SPEED("Speed", "✦", ChatColor.WHITE, 100, false),
    INTELLIGENCE("Intelligence", "✎", ChatColor.AQUA, 100, false);

    private final String displayName;
    private final String symbol;
    private final ChatColor color;
    private final int base;
    private final boolean percent;

    Stat(String displayName, String symbol, ChatColor color, int base, boolean percent) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.color = color;
        this.base = base;
        this.percent = percent;
    }

    public String getDisplayName() { return displayName; }
    public String getSymbol() { return symbol; }
    public ChatColor getColor() { return color; }
    public int getBase() { return base; }

    public String loreLine(int value) {
        String sign = value >= 0 ? "+" : "";
        String text = sign + value + (percent ? "%" : "") + (symbol.isEmpty() ? "" : " " + symbol);
        return ChatColor.GRAY + displayName + ": " + color + text;
    }
}