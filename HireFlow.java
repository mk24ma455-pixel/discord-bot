package com.serverbot;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

/**
 * يتحكم في عملية التوظيف كاملة:
 * 1. يسأل عن منشن العضو
 * 2. يسأل عن التوقيع
 * 3. ينزل القرار في روم القرارات
 */
public class HireFlow {

    // مراحل الاستبيان
    public enum Stage { WAITING_MEMBER, WAITING_SIGNATURE }

    // بيانات الجلسة لكل مستخدم
    public static class Session {
        public Stage stage;
        public String targetMention;   // منشن العضو المُوظَّف
        public String issuerMention;   // منشن اللي بيعمل القرار
        public ScheduledFuture<?> timeout;
    }

    private final Map<String, Session> sessions = new HashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    // ============================================================
    //   بداية تدفق التوظيف — لما حد يضغط زر التوظيف
    // ============================================================
    public void start(ButtonInteractionEvent event) {
        String userId = event.getUser().getId();

        // إلغاء أي جلسة قديمة
        cancelSession(userId);

        Session session = new Session();
        session.stage         = Stage.WAITING_MEMBER;
        session.issuerMention = event.getUser().getAsMention();
        sessions.put(userId, session);

        // تايم اوت 3 دقايق
        session.timeout = scheduler.schedule(() -> {
            sessions.remove(userId);
        }, 3, TimeUnit.MINUTES);

        event.reply(
            "📋 **استبيان التوظيف — الخطوة 1/2**\n\n" +
            "من فضلك **منشن العضو** اللي هيتوظف:\n" +
            "مثال: `@أحمد`\n\n" +
            "⏰ لديك 3 دقائق للإكمال."
        ).setEphemeral(true).queue();
    }

    // ============================================================
    //   معالجة ردود المستخدم
    // ============================================================
    public boolean handle(MessageReceivedEvent event) {
        String userId = event.getAuthor().getId();
        if (!sessions.containsKey(userId)) return false;

        Session session = sessions.get(userId);
        String content  = event.getMessage().getContentRaw().trim();

        switch (session.stage) {

            case WAITING_MEMBER -> {
                // التحقق إن فيه منشن
                if (event.getMessage().getMentions().getMembers().isEmpty()) {
                    event.getChannel()
                        .sendMessage("❌ لازم تعمل **منشن** للعضو! مثال: `@أحمد`")
                        .queue(m -> m.delete().queueAfter(8, TimeUnit.SECONDS));
                    return true;
                }

                session.targetMention = event.getMessage().getMentions().getMembers()
                        .get(0).getAsMention();
                session.stage = Stage.WAITING_SIGNATURE;
                event.getMessage().delete().queue();

                event.getChannel()
                    .sendMessage(
                        "✅ تم تسجيل العضو!\n\n" +
                        "📋 **الخطوة 2/2** — أدخل **توقيعك** (اسمك الرسمي أو لقبك في السيرفر):"
                    )
                    .queue(m -> m.delete().queueAfter(30, TimeUnit.SECONDS));
            }

            case WAITING_SIGNATURE -> {
                if (content.isEmpty()) {
                    event.getChannel()
                        .sendMessage("❌ التوقيع فاضي! اكتب اسمك أو لقبك.")
                        .queue(m -> m.delete().queueAfter(8, TimeUnit.SECONDS));
                    return true;
                }

                String signature = content;
                event.getMessage().delete().queue();

                // إنهاء الجلسة
                cancelSession(userId);

                // إرسال القرار
                sendHireDecision(event, session, signature);
            }
        }

        return true;
    }

    // ============================================================
    //   إرسال قرار التوظيف النهائي
    // ============================================================
    private void sendHireDecision(MessageReceivedEvent event, Session session, String signature) {
        TextChannel channel = event.getGuild().getTextChannelById(Config.DECISIONS_CHANNEL_ID);
        if (channel == null) {
            event.getChannel()
                .sendMessage("❌ روم القرارات غير موجود!")
                .queue(m -> m.delete().queueAfter(10, TimeUnit.SECONDS));
            return;
        }

        String highMng = "<@&" + Config.HIGH_MNG_ROLE_ID + ">";
        String family  = "<@&" + Config.FAMILY_ROLE_ID   + ">";

        String decision =
            "**قرار يعتمد من قبل : " + highMng + "**\n" +
            "بتجنيد الأخ " + Config.EMOJI_6 + " :military_medal:\n" +
            session.targetMention + "\n" +
            "بعد تأكد من  إمتلاكهم  كل المؤهلات ليكونو ضمن صفوف  عائلتنا " + Config.EMOJI_45 + "\n" +
            "مرحبا بك أخي العزيز و نتمنى لك التوفيق في ما هو قادم " + Config.EMOJI_45 + "\n" +
            "توقيع مسؤول القرار :  " + signature + "\n" +
            family;

        channel.sendMessage(decision).queue(
            msg -> event.getChannel()
                .sendMessage("✅ **تم إصدار قرار التوظيف بنجاح!**")
                .queue(m -> m.delete().queueAfter(8, TimeUnit.SECONDS)),
            err -> event.getChannel()
                .sendMessage("❌ حدث خطأ أثناء إرسال القرار!")
                .queue(m -> m.delete().queueAfter(10, TimeUnit.SECONDS))
        );
    }

    // ============================================================
    //   مساعد: إلغاء الجلسة
    // ============================================================
    private void cancelSession(String userId) {
        Session old = sessions.remove(userId);
        if (old != null && old.timeout != null) {
            old.timeout.cancel(false);
        }
    }

    public boolean hasPendingSession(String userId) {
        return sessions.containsKey(userId);
    }
}
