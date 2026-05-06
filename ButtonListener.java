package com.serverbot;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class ButtonListener extends ListenerAdapter {

    private final HireFlow hireFlow = new HireFlow();
    private final Map<String, String> pendingActions = new HashMap<>();

    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {
        String buttonId = event.getComponentId();
        Member member   = event.getMember();
        if (member == null) return;

        switch (buttonId) {
            case "btn_hire"    -> handleHire(event, member);
            case "btn_fire"    -> handleSimple(event, member, "fire",    Config.FIRE_ROLE_ID,    "فصل");
            case "btn_warn"    -> handleSimple(event, member, "warn",    Config.WARN_ROLE_ID,    "إنذار");
            case "btn_punish"  -> handleSimple(event, member, "punish",  Config.PUNISH_ROLE_ID,  "عقوبة");
            case "btn_promote" -> handleSimple(event, member, "promote", Config.PROMOTE_ROLE_ID, "ترقية");
            case "btn_reward"  -> handleSimple(event, member, "reward",  Config.REWARD_ROLE_ID,  "مكافأة");
            case "btn_fine"    -> handleSimple(event, member, "fine",    Config.FINE_ROLE_ID,    "غرامة");
        }
    }

    private void handleHire(ButtonInteractionEvent event, Member member) {
        if (!hasRole(member, Config.HIRE_ROLE_ID)) {
            event.reply("❌ **ليس لديك صلاحية** استخدام زر **التوظيف**!")
                    .setEphemeral(true).queue();
            return;
        }
        hireFlow.start(event);
    }

    private void handleSimple(ButtonInteractionEvent event, Member member,
                               String actionType, String requiredRoleId, String actionName) {
        if (!hasRole(member, requiredRoleId)) {
            event.reply("❌ **ليس لديك صلاحية** استخدام زر **" + actionName + "**!")
                    .setEphemeral(true).queue();
            return;
        }
        pendingActions.put(member.getId(), actionType);
        event.reply(
            "📝 **قرار " + actionName + "**\n\n" +
            "أرسل رسالة بالصيغة:\n```\n@اسم_العضو | السبب\n```\n" +
            "مثال: `@أحمد | مخالفة قوانين السيرفر`\n\n" +
            "⏰ لديك دقيقتان."
        ).setEphemeral(true).queue();
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        String userId = event.getAuthor().getId();

        if (hireFlow.hasPendingSession(userId)) {
            hireFlow.handle(event);
            return;
        }

        if (!pendingActions.containsKey(userId)) return;

        String actionType = pendingActions.get(userId);
        String content    = event.getMessage().getContentRaw();

        if (!content.contains("|")) {
            event.getChannel()
                .sendMessage("❌ صيغة خاطئة! استخدم: `@اسم_العضو | السبب`")
                .queue(m -> m.delete().queueAfter(10, TimeUnit.SECONDS));
            return;
        }

        String[] parts    = content.split("\\|", 2);
        String targetName = parts[0].trim();
        String reason     = parts[1].trim();

        if (targetName.isEmpty() || reason.isEmpty()) {
            event.getChannel()
                .sendMessage("❌ تأكد من كتابة اسم العضو والسبب!")
                .queue(m -> m.delete().queueAfter(10, TimeUnit.SECONDS));
            return;
        }

        pendingActions.remove(userId);
        sendSimpleDecision(event, actionType, targetName, reason);
        event.getMessage().delete().queue();
    }

    private void sendSimpleDecision(MessageReceivedEvent event, String actionType,
                                     String targetName, String reason) {
        TextChannel channel = event.getGuild().getTextChannelById(Config.DECISIONS_CHANNEL_ID);
        if (channel == null) {
            event.getChannel()
                .sendMessage("❌ روم القرارات غير موجود!")
                .queue(m -> m.delete().queueAfter(10, TimeUnit.SECONDS));
            return;
        }

        ActionInfo info = getActionInfo(actionType);

        EmbedBuilder embed = new EmbedBuilder()
                .setTitle(info.emoji + " قرار " + info.name)
                .setColor(info.color)
                .addField("👤 العضو المعني",  targetName,                       true)
                .addField("👮 صادر بواسطة",   event.getAuthor().getAsMention(), true)
                .addField("📋 نوع القرار",     info.name,                        true)
                .addField("📝 السبب",          reason,                           false)
                .setTimestamp(Instant.now())
                .setFooter("نظام القرارات الإدارية • " + event.getGuild().getName(),
                           event.getGuild().getIconUrl());

        channel.sendMessageEmbeds(embed.build()).queue();
        event.getChannel()
            .sendMessage("✅ تم إصدار قرار **" + info.name + "** بنجاح!")
            .queue(m -> m.delete().queueAfter(8, TimeUnit.SECONDS));
    }

    private boolean hasRole(Member member, String roleId) {
        return member.getRoles().stream().anyMatch(r -> r.getId().equals(roleId));
    }

    private ActionInfo getActionInfo(String actionType) {
        return switch (actionType) {
            case "fire"    -> new ActionInfo("فصل",    "🔴", new Color(Config.COLOR_DANGER));
            case "warn"    -> new ActionInfo("إنذار",  "⚠️", new Color(Config.COLOR_WARNING));
            case "punish"  -> new ActionInfo("عقوبة",  "⛔", new Color(Config.COLOR_DANGER));
            case "promote" -> new ActionInfo("ترقية",  "🔺", new Color(Config.COLOR_SUCCESS));
            case "reward"  -> new ActionInfo("مكافأة", "🎁", new Color(Config.COLOR_SUCCESS));
            case "fine"    -> new ActionInfo("غرامة",  "💸", new Color(Config.COLOR_DANGER));
            default        -> new ActionInfo("قرار",   "📋", new Color(Config.COLOR_INFO));
        };
    }

    record ActionInfo(String name, String emoji, Color color) {}
}
