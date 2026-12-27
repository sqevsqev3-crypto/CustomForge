package com.example.customforge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * 플레이어별 영구 신화 각인 도감 & 신화 파편 저장소 (data.yml 연동)
 * - 신화 최초 획득 시 영구 등록 (이후 3번 슬롯 무료 교체 장착)
 * - 중복 획득 시 신화 파편 +1 (파편 3개로 미보유 신화 확정 해금)
 */
public final class MythicCodexManager {

    public static final int FRAGMENTS_PER_UNLOCK = 3;

    public static final class CodexEntry {
        public final Set<String> unlocked = new LinkedHashSet<>();
        public int fragments = 0;
    }

    private final Map<UUID, CodexEntry> codexMap = new HashMap<>();

    public CodexEntry get(UUID uuid) {
        return codexMap.computeIfAbsent(uuid, ignored -> new CodexEntry());
    }

    public boolean isUnlocked(UUID uuid, ForgeEnums.Imprint mythic) {
        if (mythic == null || !mythic.isMythic()) return false;
        return get(uuid).unlocked.contains(mythic.name());
    }

    /**
     * 신화 각인 획득을 기록합니다.
     * @return true면 신규 도감 등록, false면 중복 획득(파편 +1 지급)
     */
    public boolean recordObtain(UUID uuid, ForgeEnums.Imprint mythic) {
        CodexEntry entry = get(uuid);
        if (entry.unlocked.add(mythic.name())) {
            return true;
        }
        entry.fragments += 1;
        return false;
    }

    public boolean unlockWithFragments(UUID uuid, ForgeEnums.Imprint mythic) {
        if (mythic == null || !mythic.isMythic()) return false;
        CodexEntry entry = get(uuid);
        if (entry.unlocked.contains(mythic.name())) return false;
        if (entry.fragments < FRAGMENTS_PER_UNLOCK) return false;
        entry.fragments -= FRAGMENTS_PER_UNLOCK;
        entry.unlocked.add(mythic.name());
        return true;
    }

    public int countUnlocked(UUID uuid) {
        return get(uuid).unlocked.size();
    }

    public void loadFrom(FileConfiguration dataConfig) {
        codexMap.clear();
        ConfigurationSection sec = dataConfig.getConfigurationSection("mythic-codex");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                CodexEntry entry = new CodexEntry();
                entry.fragments = Math.max(0, sec.getInt(key + ".fragments", 0));
                List<String> list = sec.getStringList(key + ".unlocked");
                for (String raw : list) {
                    ForgeEnums.Imprint imp = ForgeEnums.Imprint.fromName(raw);
                    if (imp != null && imp.isMythic()) {
                        entry.unlocked.add(imp.name());
                    }
                }
                codexMap.put(uuid, entry);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void saveTo(FileConfiguration dataConfig) {
        dataConfig.set("mythic-codex", null);
        for (Map.Entry<UUID, CodexEntry> e : codexMap.entrySet()) {
            String path = "mythic-codex." + e.getKey();
            dataConfig.set(path + ".fragments", e.getValue().fragments);
            dataConfig.set(path + ".unlocked", new ArrayList<>(e.getValue().unlocked));
        }
    }
}
