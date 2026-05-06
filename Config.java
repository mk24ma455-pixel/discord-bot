package com.serverbot;

public class Config {

    // ============================================================
    //   🔑 توكن البوت
    // ============================================================
    public static final String BOT_TOKEN = System.getenv("BOT_TOKEN");

    // ============================================================
    //   📢 روم القرارات
    // ============================================================
    public static final String DECISIONS_CHANNEL_ID = "1492519900713975878";

    // ============================================================
    //   📋 روم لوحة التحكم
    // ============================================================
    public static final String PANEL_CHANNEL_ID = "1501588168116273346";

    // ============================================================
    //   🎭 رولات التحكم
    // ============================================================
    public static final String HIRE_ROLE_ID    = "1492526199799550172";
    public static final String FIRE_ROLE_ID    = "1501649308888469504";
    public static final String WARN_ROLE_ID    = "1501649413540544603";
    public static final String PUNISH_ROLE_ID  = "1495974845492760656";
    public static final String PROMOTE_ROLE_ID = "1495974760671088680";
    public static final String REWARD_ROLE_ID  = "1501649971831771279";
    public static final String FINE_ROLE_ID    = "1501649699185233960";

    // ============================================================
    //   👑 رولات المنشن في القرارات
    // ============================================================
    public static final String HIGH_MNG_ROLE_ID = "1495849426319704065";
    public static final String FAMILY_ROLE_ID   = "1492508446355099688";

    // ============================================================
    //   😀 إيموجيات السيرفر
    // ============================================================
    public static final String EMOJI_6  = ":emoji_6:";
    public static final String EMOJI_45 = ":emoji_45:";

    // ============================================================
    //   🎨 ألوان الـ Embed
    // ============================================================
    public static final int COLOR_SUCCESS = 0x2ECC71;
    public static final int COLOR_DANGER  = 0xE74C3C;
    public static final int COLOR_WARNING = 0xF39C12;
    public static final int COLOR_INFO    = 0x3498DB;
}
