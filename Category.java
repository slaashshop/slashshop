package dev.slashshop.config;

public enum Category {
    GAMBLING("Gambling", "$", "Session profit, streaks and limits"),
    ECONOMY("Economy", "E", "Auction timers, balance and shortcuts"),
    PVP("PvP", "P", "CPvP and PvP essentials"),
    HUD("HUD", "H", "Information overlays"),
    CLIENT("Client", "C", "Theme and layout"),
    ABOUT("About", "i", "SlashShop");

    public final String label, icon, blurb;
    Category(String label, String icon, String blurb) { this.label = label; this.icon = icon; this.blurb = blurb; }
}
