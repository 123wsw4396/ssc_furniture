package ly.ssc_furniture.compat;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_Spider1;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_Spider2;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_Spider3;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SSC 形态识别. 负责从玩家当前 form 解析 family / tier, 以及蜘蛛形态的 tier 递进判定.
 * 底层 form / formId 访问统一走 {@link SscFormAccess}.
 */
public final class SscFormRecognition {

    private SscFormRecognition() {}

    /** SSC 形态大类, 用于统一识别系列 (无关 tier). */
    public enum SscFormFamily {
        SNOW_FOX, ANUBIS_WOLF, FAMILIAR_FOX, OCELOT, BAT, SPIDER, OTHER
    }

    public static class SscFormInfo {
        public final SscFormFamily family;
        public final int tier;
        public SscFormInfo(SscFormFamily family, int tier) {
            this.family = family;
            this.tier = tier;
        }
    }

    public static class SpiderFormInfo {
        public final int tier;
        public SpiderFormInfo(int tier) { this.tier = tier; }
    }

    private static final Pattern FORM_ID_PATTERN =
            Pattern.compile("^(snow_fox|anubis_wolf|familiar_fox|ocelot|bat|spider)_(\\d+)(?:_.*)?$");

    public static @Nullable Identifier getPlayerFormId(PlayerEntity player) {
        return SscFormAccess.getCurrentFormId(player);
    }

    private static int inheritanceDepth(Class<?> cls, Class<?> baseClass) {
        int depth = 0;
        Class<?> c = cls;
        while (c != null && c != baseClass) {
            c = c.getSuperclass();
            depth++;
        }
        return c == null ? 0 : depth;
    }

    /**
     * 判定玩家是否处于蜘蛛形态并返回 tier.
     * 官方 tier 1/2/3 各自有专属类; 附属基于这些类继承的形态按继承深度累加 (tier 4+).
     * 其余情况按 formId 路径 "spider_N" 解析兜底.
     */
    public static @Nullable SpiderFormInfo getSpiderFormInfo(PlayerEntity player) {
        IForm form = SscFormAccess.getCurrentForm(player);
        if (form == null) return null;

        if (form instanceof Form_Spider3) {
            return new SpiderFormInfo(3 + inheritanceDepth(form.getClass(), Form_Spider3.class));
        }
        if (form instanceof Form_Spider2) {
            return new SpiderFormInfo(2 + inheritanceDepth(form.getClass(), Form_Spider2.class));
        }
        if (form instanceof Form_Spider1) {
            return new SpiderFormInfo(1 + inheritanceDepth(form.getClass(), Form_Spider1.class));
        }

        Identifier id = form.getFormID();
        if (id != null && id.getPath().startsWith("spider_")) {
            try {
                int tier = Integer.parseInt(id.getPath().substring("spider_".length()));
                return new SpiderFormInfo(Math.max(0, tier));
            } catch (NumberFormatException e) {
                return new SpiderFormInfo(0);
            }
        }

        return null;
    }

    /**
     * 统一形态识别: 根据 form ResourceLocation path 匹配 family + tier.
     * 亚种 (如 snow_fox_3_sub_white_weasel) 会被识别为 SNOW_FOX/tier=3.
     * 未匹配返回 null.
     */
    public static @Nullable SscFormInfo getSscFormInfo(PlayerEntity player) {
        Identifier id = SscFormAccess.getCurrentFormId(player);
        if (id == null) return null;
        Matcher m = FORM_ID_PATTERN.matcher(id.getPath());
        if (!m.matches()) return null;
        SscFormFamily family;
        switch (m.group(1)) {
            case "snow_fox":     family = SscFormFamily.SNOW_FOX; break;
            case "anubis_wolf":  family = SscFormFamily.ANUBIS_WOLF; break;
            case "familiar_fox": family = SscFormFamily.FAMILIAR_FOX; break;
            case "ocelot":       family = SscFormFamily.OCELOT; break;
            case "bat":          family = SscFormFamily.BAT; break;
            case "spider":       family = SscFormFamily.SPIDER; break;
            default:             family = SscFormFamily.OTHER; break;
        }
        int tier;
        try {
            tier = Integer.parseInt(m.group(2));
        } catch (NumberFormatException e) {
            tier = -1;
        }
        return new SscFormInfo(family, tier);
    }
}
