package com.example.customforge;

import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * +7 ~ +10강 4단계 자동 진화 스킨(item_model) 훅 & 장비별 개별 ON/OFF 토글 관리자
 * - 순정 클라이언트 + 서버 리소스팩 호환 (ItemMeta#setItemModel)
 * - 리소스팩 미적용 테스트 시 config.yml skins.enabled: false 로 missing texture 방지
 */
public final class SkinHookHelper {

    private final NamespacedKey skinDisabledKey;

    private boolean skinsEnabled = false;
    private boolean applyToArmor = false;
    private String namespace = "customforge";

    public SkinHookHelper(NamespacedKey skinDisabledKey) {
        this.skinDisabledKey = skinDisabledKey;
    }

    public void configure(boolean enabled, boolean applyToArmor, String namespace) {
        this.skinsEnabled = enabled;
        this.applyToArmor = applyToArmor;
        this.namespace = (namespace != null && !namespace.isBlank())
                ? namespace.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "")
                : "customforge";
    }

    public boolean isSkinsEnabled() {
        return skinsEnabled;
    }

    public boolean isSkinDisabled(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte b = item.getItemMeta().getPersistentDataContainer().get(skinDisabledKey, PersistentDataType.BYTE);
        return b != null && b == (byte) 1;
    }

    /**
     * 장비의 개별 스킨 ON/OFF를 전환합니다.
     * @return 전환 후 스킨이 활성화(ON) 상태면 true, 꺼짐(OFF)이면 false
     */
    public boolean toggleSkin(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        boolean currentlyDisabled = isSkinDisabled(item);
        if (currentlyDisabled) {
            pdc.remove(skinDisabledKey);
            item.setItemMeta(meta);
            return true;
        } else {
            pdc.set(skinDisabledKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
            return false;
        }
    }

    public boolean supportsSkin(ForgeEnums.EquipSub sub) {
        if (sub == null) return false;
        if (sub.category == ForgeEnums.EquipCategory.ARMOR) return applyToArmor;
        return true;
    }

    public NamespacedKey resolveModelKey(ForgeEnums.EquipSub sub, Material mat, int level) {
        if (!supportsSkin(sub) || level < 7) return null;
        int stage = Math.min(10, level);
        String prefix = sub.skinPrefix;
        if (mat == Material.CROSSBOW) prefix = "crossbow";
        else if (mat == Material.TRIDENT) prefix = "trident";
        else if (mat == Material.MACE) prefix = "mace";
        return new NamespacedKey(namespace, prefix + "_lv" + stage);
    }

    public String describeSkinStage(int level) {
        return switch (level) {
            case 7 -> "1단계 · 각성 외형 (+7)";
            case 8 -> "2단계 · 성염 외형 (+8)";
            case 9 -> "3단계 · 뇌신 외형 (+9)";
            case 10 -> "4단계 · 신화 초월 외형 (+10)";
            default -> "기본 외형 (+7 해금)";
        };
    }

    public void applySkinToMeta(ItemMeta meta, ForgeEnums.EquipSub sub, Material mat, int level, boolean disabled) {
        if (meta == null) return;
        if (!skinsEnabled || disabled || level < 7 || !supportsSkin(sub)) {
            meta.setItemModel(null);
            return;
        }
        NamespacedKey modelKey = resolveModelKey(sub, mat, level);
        meta.setItemModel(modelKey);
    }
}
