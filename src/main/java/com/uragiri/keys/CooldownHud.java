package com.uragiri.keys;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;

/** 裏切り者の画面の右側に、各スキルのクールダウン状況を表示する。 */
public final class CooldownHud {
    private static final String[][] ROWS = {
        {"lockon", "ロックオン"}, {"zombie", "ゾンビ"}, {"randomtp", "場所入替"},
        {"invisibility", "透明化"}, {"scatter", "バラバラ"}, {"gag", "口封じ"},
        {"deathsentence", "死の宣告"}, {"baggage", "手荷物"}, {"buff", "攻撃力UP切替"}
    };

    private CooldownHud() {}

    private static int read(Scoreboard sb, ScoreboardObjective obj, String name) {
        ReadableScoreboardScore s = sb.getScore(ScoreHolder.fromName(name), obj);
        return s == null ? 0 : s.getScore();
    }

    private static String fmt(int sec) {
        return (sec / 60) + ":" + String.format("%02d", sec % 60);
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) {
            return;
        }
        if (!Impersonation.inTraitorTeam(mc.player)) {
            return;
        }
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getNullableObjective("cdhud");
        if (obj == null) {
            return;
        }
        TextRenderer tr = mc.textRenderer;
        int xr = ctx.getScaledWindowWidth() - 6;
        int y = ctx.getScaledWindowHeight() / 2 - ROWS.length * 5;

        // 一番右にキー割り当て、その左にスキル名と待ち時間
        String[] keyLabels = new String[ROWS.length];
        int keyW = 0;
        for (int i = 0; i < ROWS.length; i++) {
            String k = "-";
            if (i < UragiriKeysClient.KEYS.length && UragiriKeysClient.KEYS[i] != null
                    && !UragiriKeysClient.KEYS[i].isUnbound()) {
                k = UragiriKeysClient.KEYS[i].getBoundKeyLocalizedText().getString();
            }
            keyLabels[i] = "[" + k + "]";
            keyW = Math.max(keyW, tr.getWidth(keyLabels[i]));
        }
        int labelRight = xr - keyW - 8;

        for (int i = 0; i < ROWS.length; i++) {
            String[] r = ROWS[i];
            int sec = read(sb, obj, r[0]);
            String label;
            int color;
            if (r[0].equals("buff")) {
                label = r[1];
                color = 0xFFFFFF;
            } else if (r[0].equals("baggage")) {
                int left = read(sb, obj, "baggage_left");
                if (left <= 0) {
                    label = r[1] + " 使用不可";
                    color = 0xAAAAAA;
                } else if (sec > 0) {
                    label = r[1] + " " + fmt(sec) + " (残" + left + ")";
                    color = 0xFF5555;
                } else {
                    label = r[1] + " OK (残" + left + ")";
                    color = 0x55FF55;
                }
            } else if (sec > 0) {
                label = r[1] + " " + fmt(sec);
                color = 0xFF5555;
            } else {
                label = r[1] + " OK";
                color = 0x55FF55;
            }
            ctx.drawTextWithShadow(tr, label, labelRight - tr.getWidth(label), y, color);
            ctx.drawTextWithShadow(tr, keyLabels[i], xr - tr.getWidth(keyLabels[i]), y, 0xFFFF55);
            y += 10;
        }
    }
}
