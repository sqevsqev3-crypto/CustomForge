package com.example.customforge;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

/**
 * Paper 26.3 네이티브 Mannequin(마네킹) 기반 대장장이 NPC 관리자
 * - 리소스팩 전용 대장장이 스킨(흑발·수염·갈색 가죽 앞치마) + 망치(MACE) + 옆 모루(BlockDisplay) 소품
 * - 구버전 Villager 대장장이 NPC도 우클릭·보호·제거 하위 호환 지원
 */
public final class ForgeNpcHelper {

    private static final Key DEFAULT_BLACKSMITH_SKIN = Key.key("customforge", "entity/blacksmith_npc");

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

        Mannequin spawned = world.spawn(loc, Mannequin.class, m -> {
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

            m.setProfile(buildProfile(skinName, skinTexture, skinSignature));

            EntityEquipment eq = m.getEquipment();
            if (eq != null) {
                // 갈색 가죽 앞치마 스킨이 그대로 보이도록 갑옷은 비우고 오른손에 대장장이 망치(MACE) 장착!
                eq.setItemInMainHand(new ItemStack(Material.MACE));
            }
            m.getPersistentDataContainer().set(npcTagKey, PersistentDataType.BYTE, (byte) 1);
        });

        // 대장장이 발 옆에 장식용 모루(BlockDisplay) 배치 (NPC 제거 시 함께 자동 정리!)
        double yawRad = Math.toRadians(loc.getYaw());
        double rightX = -Math.cos(yawRad);
        double rightZ = -Math.sin(yawRad);
        Location anvilLoc = loc.clone().add(rightX * 0.95 - 0.42, 0.0, rightZ * 0.95 - 0.42);
        anvilLoc.setYaw(loc.getYaw());
        anvilLoc.setPitch(0.0f);
        world.spawn(anvilLoc, BlockDisplay.class, bd -> {
            bd.setBlock(Material.ANVIL.createBlockData());
            bd.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.85f, 0.85f, 0.85f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            bd.setInvulnerable(true);
            bd.setPersistent(true);
            bd.getPersistentDataContainer().set(npcLabelOwnerKey, PersistentDataType.STRING, spawned.getUniqueId().toString());
        });

        player.playSound(loc, Sound.BLOCK_ANVIL_USE, 0.75f, 1.05f);
        player.sendMessage(Component.text("[대장간 NPC] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                .append(Component.text("가죽 앞치마 대장장이 마네킹 + 모루 소품을 소환했습니다! (제거: 바라보고 /대장간npc 제거)", NamedTextColor.GREEN)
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
        // 기본값: 리소스팩 내장 대장장이 전용 스킨 (흑발 · 수염 · 갈색 가죽 앞치마!)
        return ResolvableProfile.resolvableProfile()
                .skinPatch(patch -> patch
                        .body(DEFAULT_BLACKSMITH_SKIN)
                        .model(PlayerTextures.SkinModel.CLASSIC))
                .build();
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
                .append(Component.text("대장장이 NPC와 모루/이름표를 제거했습니다.", NamedTextColor.YELLOW)));
    }

    public void removeNpcLabels(Entity npc) {
        String ownerId = npc.getUniqueId().toString();
        for (Entity nearby : npc.getNearbyEntities(4.0, 5.0, 4.0)) {
            if (nearby instanceof TextDisplay || nearby instanceof BlockDisplay) {
                String tag = nearby.getPersistentDataContainer().get(npcLabelOwnerKey, PersistentDataType.STRING);
                if (ownerId.equals(tag)) nearby.remove();
            }
        }
    }
}
