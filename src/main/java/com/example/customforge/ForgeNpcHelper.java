package com.example.customforge;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

/**
 * Paper 26.3 네이티브 Mannequin(마네킹) 기반 대장장이 NPC 관리자
 * - 네더라이트 앞치마(흉갑) + 대장장이 망치(철퇴/MACE) + 용암 양동이(보조손) 장착
 * - 구버전 Villager 대장장이 NPC도 우클릭·보호·제거 하위 호환 지원
 */
public final class ForgeNpcHelper {

    private final NamespacedKey npcTagKey;
    private final NamespacedKey npcLabelOwnerKey;

    public ForgeNpcHelper(NamespacedKey npcTagKey, NamespacedKey npcLabelOwnerKey) {
        this.npcTagKey = npcTagKey;
        this.npcLabelOwnerKey = npcLabelOwnerKey;
    }

    public boolean isForgeNpc(Entity entity) {
        if (entity == null) return false;
        Byte marker = entity.getPersistentDataContainer().get(npcTagKey, PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    public void spawnMannequinBlacksmith(Player player, String displayName, String subtitle,
                                         String skinName, String skinTexture, String skinSignature) {
        Location loc = player.getLocation();
        World world = loc.getWorld();
        if (world == null) {
            player.sendMessage(Component.text("[오류] 현재 월드 정보를 찾을 수 없습니다.", NamedTextColor.RED));
            return;
        }

        world.spawn(loc, Mannequin.class, m -> {
            m.setImmovable(true);
            m.setInvulnerable(true);
            m.setSilent(true);
            m.setPersistent(true);
            m.setRemoveWhenFarAway(false);
            m.setMainHand(MainHand.RIGHT);
            m.customName(Component.text(displayName, NamedTextColor.GOLD, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false));
            m.setCustomNameVisible(true);
            m.setDescription(Component.text(subtitle, NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false));

            ResolvableProfile profile = buildProfile(skinName, skinTexture, skinSignature);
            if (profile != null) {
                m.setProfile(profile);
            }

            EntityEquipment eq = m.getEquipment();
            if (eq != null) {
                eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
                eq.setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
                eq.setBoots(new ItemStack(Material.NETHERITE_BOOTS));
                eq.setItemInMainHand(new ItemStack(Material.MACE));
                eq.setItemInOffHand(new ItemStack(Material.LAVA_BUCKET));
            }
            m.getPersistentDataContainer().set(npcTagKey, PersistentDataType.BYTE, (byte) 1);
        });

        player.playSound(loc, Sound.BLOCK_ANVIL_USE, 0.75f, 1.05f);
        player.sendMessage(Component.text("[대장간 NPC] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                .append(Component.text("마네킹 대장장이 NPC를 소환했습니다! (제거: 바라보고 /대장간npc 제거)", NamedTextColor.GREEN)
                        .decoration(TextDecoration.BOLD, false)));
    }

    private ResolvableProfile buildProfile(String skinName, String skinTexture, String skinSignature) {
        if (skinTexture != null && !skinTexture.isBlank()) {
            ResolvableProfile.Builder builder = ResolvableProfile.resolvableProfile();
            if (skinName != null && !skinName.isBlank()) {
                builder.name(skinName);
            }
            builder.addProperty(new ProfileProperty("textures", skinTexture,
                    (skinSignature != null && !skinSignature.isBlank()) ? skinSignature : null));
            return builder.build();
        }
        if (skinName != null && !skinName.isBlank()) {
            return ResolvableProfile.resolvableProfile().name(skinName).build();
        }
        return null;
    }

    public void removeLookedForgeNpc(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();
        Entity best = null;
        double bestScore = -1.0;

        for (Entity e : player.getNearbyEntities(6.0, 6.0, 6.0)) {
            if (!(e instanceof Mannequin || e instanceof Villager) || !isForgeNpc(e)) continue;
            Vector to = e.getLocation().add(0, 1, 0).toVector().subtract(eye.toVector());
            double dist = to.length();
            if (dist > 6.5) continue;
            double dot = to.normalize().dot(direction);
            if (dot > 0.78 && (dot - dist * 0.03) > bestScore) {
                bestScore = dot - dist * 0.03;
                best = e;
            }
        }
        if (best == null) {
            player.sendMessage(Component.text("[오류] 6칸 이내에서 바라보는 대장장이 NPC를 찾지 못했습니다.", NamedTextColor.RED));
            return;
        }
        removeNpcLabels(best);
        best.remove();
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 0.6f, 1.0f);
        player.sendMessage(Component.text("[대장간 NPC] ", NamedTextColor.GOLD)
                .append(Component.text("대장장이 NPC를 제거했습니다.", NamedTextColor.YELLOW)));
    }

    public void removeNpcLabels(Entity npc) {
        String ownerId = npc.getUniqueId().toString();
        for (Entity nearby : npc.getNearbyEntities(3.0, 5.0, 3.0)) {
            if (nearby instanceof TextDisplay display) {
                String tag = display.getPersistentDataContainer().get(npcLabelOwnerKey, PersistentDataType.STRING);
                if (ownerId.equals(tag)) display.remove();
            }
        }
    }
}
