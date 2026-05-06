package com.serverbot;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Main {
    public static void main(String[] args) throws Exception {
        JDA jda = JDABuilder.createDefault(Config.BOT_TOKEN)
                .enableIntents(GatewayIntent.GUILD_MEMBERS, GatewayIntent.GUILD_MESSAGES)
                .addEventListeners(new ButtonListener())
                .addEventListeners(new CommandListener())
                .build();

        jda.awaitReady();
        System.out.println("✅ البوت شغال: " + jda.getSelfUser().getAsTag());
    }
}
