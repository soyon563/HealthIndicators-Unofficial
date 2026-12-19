package io.github.adytech99.healthindicators.util;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.adytech99.healthindicators.config.ModConfig;
import io.github.adytech99.healthindicators.enums.ArmorTypeEnum;
import io.github.adytech99.healthindicators.enums.HeartTypeEnum;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import java.util.WeakHashMap;

public class RenderUtils {
    private static final WeakHashMap<LivingEntity, HealthTextCache> HEALTH_TEXT_CACHE = new WeakHashMap<>();

    private static final class HealthTextCache {
        private float health;
        private float maxHealth;
        private float absorption;
        private int decimalPlaces;
        private boolean percentageBased;
        private String text = "";
        private Component component = Component.empty();
        private FormattedCharSequence visualText = component.getVisualOrderText();
    }

    public static String getHealthText(LivingEntity livingEntity) {
        return getHealthTextCache(livingEntity).text;
    }

    public static Component getHealthTextComponent(LivingEntity livingEntity) {
        return getHealthTextCache(livingEntity).component;
    }

    public static FormattedCharSequence getHealthTextVisual(LivingEntity livingEntity) {
        return getHealthTextCache(livingEntity).visualText;
    }

    private static HealthTextCache getHealthTextCache(LivingEntity livingEntity) {
        HealthTextCache cache = HEALTH_TEXT_CACHE.get(livingEntity);
        if (cache == null) {
            cache = new HealthTextCache();
            HEALTH_TEXT_CACHE.put(livingEntity, cache);
        }

        int decimalPlaces = ModConfig.HANDLER.instance().decimal_places;
        boolean percentageBased = ModConfig.HANDLER.instance().percentage_based_health;
        float health = livingEntity.getHealth();
        float maxHealth = livingEntity.getMaxHealth();
        float absorption = livingEntity.getAbsorptionAmount();
        if (cache.health != health || cache.maxHealth != maxHealth || cache.absorption != absorption
                || cache.decimalPlaces != decimalPlaces || cache.percentageBased != percentageBased) {
            cache.health = health;
            cache.maxHealth = maxHealth;
            cache.absorption = absorption;
            cache.decimalPlaces = decimalPlaces;
            cache.percentageBased = percentageBased;
            cache.text = buildHealthText(livingEntity);
            cache.component = Component.literal(cache.text);
            cache.visualText = cache.component.getVisualOrderText();
        }
        return cache;
    }

    private static String buildHealthText(LivingEntity livingEntity) {
        int decimalPlaces = ModConfig.HANDLER.instance().decimal_places;
        float health = livingEntity.getHealth();
        float maxHealth = livingEntity.getMaxHealth();
        float absorption = livingEntity.getAbsorptionAmount();

        String healthStr = formatToDecimalPlaces(health + absorption, decimalPlaces);
        String maxHealthStr = formatToDecimalPlaces(maxHealth, decimalPlaces);

        if (ModConfig.HANDLER.instance().percentage_based_health) {
            float percentage = ((health + absorption) / maxHealth) * 100;
            String percentageStr = formatToDecimalPlaces(percentage, decimalPlaces);
            return percentageStr + " %";
        }
        return healthStr + " / " + maxHealthStr;
    }

    public static void drawHeart(Matrix4f model, VertexConsumer vertexConsumer, float x, HeartTypeEnum type, LivingEntity livingEntity) {
        drawHeart(model, vertexConsumer, x, type, livingEntity, 1.0F, 0.0);
    }

    public static void drawHeart(Matrix4f model, VertexConsumer vertexConsumer, float x, HeartTypeEnum type, LivingEntity livingEntity, float opacity) {
        drawHeart(model, vertexConsumer, x, type, livingEntity, opacity, 0.0);
    }

    public static void drawHeart(Matrix4f model, VertexConsumer vertexConsumer, float x, HeartTypeEnum type, LivingEntity livingEntity, float opacity, double squaredDistance) {
        drawHeart(model, vertexConsumer, x, type, livingEntity, opacity, squaredDistance, false);
    }
    
    public static void drawHeart(Matrix4f model, VertexConsumer vertexConsumer, float x, HeartTypeEnum type, LivingEntity livingEntity, float opacity, double squaredDistance, boolean isObstructed) {
        float minU = 0F;
        float maxU = 1F;
        float minV = 0F;
        float maxV = 1F;

        float heartSize = 9F;
        
        // Z offset only when non-see through, might change later.
        float z = 0F;
        if (!isObstructed) {
            float baseOffset = 0.01F;
            //float distanceScale = 1.0F + (float)(Math.sqrt(squaredDistance) * 0.001F);
            float distanceScale = 1.0F + (float)(Math.sqrt(squaredDistance) * 1F);
            float scaledOffset = baseOffset * distanceScale;
            z = (type == HeartTypeEnum.EMPTY) ? -scaledOffset : scaledOffset;
        }

        vertexConsumer.addVertex(model, x, 0F - heartSize, z).setUv(minU, maxV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
        vertexConsumer.addVertex(model, x - heartSize, 0F - heartSize, z).setUv(maxU, maxV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
        vertexConsumer.addVertex(model, x - heartSize, 0F, z).setUv(maxU, minV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
        vertexConsumer.addVertex(model, x, 0F, z).setUv(minU, minV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
    }

    public static void drawArmor(Matrix4f model, VertexConsumer vertexConsumer, float x, ArmorTypeEnum type) {
        drawArmor(model, vertexConsumer, x, type, 1.0F, 0.0);
    }

    public static void drawArmor(Matrix4f model, VertexConsumer vertexConsumer, float x, ArmorTypeEnum type, float opacity) {
        drawArmor(model, vertexConsumer, x, type, opacity, 0.0);
    }

    public static void drawArmor(Matrix4f model, VertexConsumer vertexConsumer, float x, ArmorTypeEnum type, float opacity, double squaredDistance) {
        drawArmor(model, vertexConsumer, x, type, opacity, squaredDistance, false);
    }
    
    public static void drawArmor(Matrix4f model, VertexConsumer vertexConsumer, float x, ArmorTypeEnum type, float opacity, double squaredDistance, boolean isObstructed) {
        float minU = 0F;
        float maxU = 1F;
        float minV = 0F;
        float maxV = 1F;

        float armorSize = 9F;
        
        float z = 0F;
        if (!isObstructed) {
            float baseOffset = 0.01F;
            float distanceScale = 1.0F + (float)(Math.sqrt(squaredDistance) * 0.001F);
            float scaledOffset = baseOffset * distanceScale;
            z = (type == ArmorTypeEnum.EMPTY) ? -scaledOffset : scaledOffset;
        }

        vertexConsumer.addVertex(model, x, 0F - armorSize, z).setUv(minU, maxV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
        vertexConsumer.addVertex(model, x - armorSize, 0F - armorSize, z).setUv(maxU, maxV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
        vertexConsumer.addVertex(model, x - armorSize, 0F, z).setUv(maxU, minV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
        vertexConsumer.addVertex(model, x, 0F, z).setUv(minU, minV).setLight(15728880).setColor(1.0F, 1.0F, 1.0F, opacity);
    }

    private static String formatToDecimalPlaces(float value, int decimalPlaces) {
        if (decimalPlaces == 0) {
            return String.format("%.0f", value);
        } else {
            String decimalPlaces2 = String.valueOf(decimalPlaces);
            return String.format("%." + decimalPlaces2 + "f", value);
        }
    }
}
