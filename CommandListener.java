package com.serverbot;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

import java.awt.*;
import java.util.List;

public class CommandListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String content = event.getMessage().getContentRaw();

        // أمر إرسال لوحة التحكم: !panel
        if (content.equalsIgnoreCase("!panel")) {
            // لازم يبعت الأمر من روم لوحة التحكم
            if (!event.getChannel().getId().equals(Config.PANEL_CHANNEL_ID)) {
                event.getChannel().sendMessage("❌ هذا الأمر يُستخدم فقط في روم لوحة التحكم!").queue();
                return;
            }

            sendControlPanel(event);
        }
    }

    private void sendControlPanel(MessageReceivedEvent event) {
        EmbedBuilder embed = new EmbedBuilder()
                .setTitle("🏛️ لوحة تحكم السيرفر")
                .setDescription("""
                        مرحباً بك في لوحة التحكم الرسمية للسيرفر
                        
                        استخدم الأزرار أدناه لإصدار القرارات الإدارية
                        كل زر يتطلب صلاحية معينة للاستخدام
                        """)
                .setColor(new Color(0x5865F2))
                .addField("📋 تعليمات", "اضغط على الزر المناسب ثم أدخل اسم العضو وسبب القرار", false)
                .setFooter("لوحة التحكم الرسمية • " + event.getGuild().getName())
                .setThumbnail(event.getGuild().getIconUrl());

        MessageEmbed builtEmbed = embed.build();

        // صف الأزرار الأول: توظيف، فصل، إنذار
        var row1 = net.dv8tion.jda.api.interactions.components.ActionRow.of(
                Button.success("btn_hire",    "✅ توظيف"),
                Button.danger( "btn_fire",    "🔴 فصل"),
                Button.secondary("btn_warn",  "⚠️ إنذار")
        );

        // صف الأزرار الثاني: عقوبة، ترقية، مكافأة، غرامة
        var row2 = net.dv8tion.jda.api.interactions.components.ActionRow.of(
                Button.danger(  "btn_punish", "⛔ عقوبة"),
                Button.primary( "btn_promote","🔺 ترقية"),
                Button.success( "btn_reward", "🎁 مكافأة"),
                Button.danger(  "btn_fine",   "💸 غرامة")
        );

        event.getChannel()
                .sendMessageEmbeds(builtEmbed)
                .setComponents(row1, row2)
                .queue();
    }
}
