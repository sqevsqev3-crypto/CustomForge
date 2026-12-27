package com.example.customforge;

import com.example.customforge.ForgeEnums.EquipCategory;
import com.example.customforge.ForgeEnums.EquipSub;
import com.example.customforge.ForgeEnums.Imprint;
import com.example.customforge.ForgeEnums.Rarity;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Trident;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.entity.VillagerCareerChangeEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

/**
- CustomForgePlugin v1.1.0 - Paper 26.3 (Java 25)
 *
- 최종 밸런스 잠금본 구현체:
- 1. 대장장이 NPC + 바닐라 인챈트 4중 차단 + 인챈트 책 -> 뽑기권 전환
- 2. 라이트 비용(+1 500원 ~ +10 50,000원, 방지권 6,000원) + 장인의 기운 실패 천장(10/12/16/20)
- 3. 무과금 3슬롯 각인(+0/+4/+7) + 138종 고유 각인(14종x7 + 방어구 4부위 10종x4) + 중복/상충 차단 + 20/60/120 천장
- 4. 곡괭이 10/15/20초 3x3 피버(평상시 2x2 고정, 60초 UUID 쿨) + 검/활 3타 스킬(화염/낙뢰/뇌화)
- 5. 괭이 +6(1x1)/+8(3x3)/+10(5x5) 자동 수확·재파종 + 전 작물 균형 행운(10/20/30%) + 광물 전용 자동 제련
- 6. Lure III 상한 + 가축 약탈 I 상한 + 빨간색 캡 4종 + Chunk PDC 설치-파괴 복사 방지
- 7. 방식 2 사망 보존(대여·선물 자유) + 네더라이트/장식 전승 보호 + 애착 성장 카운터(칭호+1회성 선물)
- 8. 목장 물자 교환소 (현실 자정 Asia/Seoul 기준 일일 한도 2/2/1, 빈 양동이 반환)
- 9. 날카로움/힘 5 상한 (+6~+10 치명타 확률/피해 · 흡혈 · 공속 향상) + 효율 7 상한 (+7~+10 성급함 · 신속 · 야간 투시)
 */
public final class CustomForgePlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    private static final long AUTOSAVE_INTERVAL_TICKS = 1_200L;
    private static final long TICK_SYNC_INTERVAL_TICKS = 20L;
    private static final long SECOND_CHANCE_COOLDOWN_MS = 180_000L; // 생존기 3분 공유 쿨타임
    private static final long LAVA_BUFF_COOLDOWN_MS = 20_000L;
    private static final long COMBO_RESET_MS = 5_000L;
    private static final int MAX_PLACED_TRACK_PER_CHUNK = 4_096;

    private static final int[] SELECTOR_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25
    };
    private static final int[] CODEX_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    // NPC 키
    private NamespacedKey npcTagKey;
    private NamespacedKey npcLabelOwnerKey;

    // 아이템 · 티켓 · 전승 · 스킨 PDC 키
    private NamespacedKey forgeTicketKey;
    private NamespacedKey protectTicketKey;
    private NamespacedKey legendaryTicketKey;
    private NamespacedKey mythicTicketKey;
    private NamespacedKey skinDisabledKey;
    private NamespacedKey dungeonBossKey;
    private NamespacedKey forgeManagedKey;
    private NamespacedKey forgeUidKey;
    private NamespacedKey enhanceLevelKey;
    private NamespacedKey imprint1Key;
    private NamespacedKey imprint2Key;
    private NamespacedKey imprint3Key;
    private NamespacedKey artisanPityKey;
    private NamespacedKey statCountKey;
    private NamespacedKey statClaimedKey;

    // Chunk PDC (설치 블럭 추적 - 무한 복사 차단)
    private NamespacedKey placedBlocksKey;

    // MegaFish 공유 낚싯대 PDC 키 (MegaFish 수정 불필요!)
    private NamespacedKey rodBigBonusKey;
    private NamespacedKey rodRareBonusKey;
    private NamespacedKey rodLegendaryMultKey;
    private NamespacedKey rodTwinChanceKey;

    // 발사체(화살/삼지창) 추적용 키
    private NamespacedKey arrowLevelKey;
    private NamespacedKey arrowImp1Key;
    private NamespacedKey arrowImp2Key;
    private NamespacedKey arrowImp3Key;
    private NamespacedKey arrowOriginXKey;
    private NamespacedKey arrowOriginYKey;
    private NamespacedKey arrowOriginZKey;
    private NamespacedKey arrowLootingTierKey;
    private NamespacedKey arrowDoubleLootKey;
    private NamespacedKey arrowMarksmanKey;

    // 플레이어 transient AttributeModifier 키
    private NamespacedKey modHealthKey;
    private NamespacedKey modSpeedKey;
    private NamespacedKey modKbResKey;
    private NamespacedKey modAtkSpeedKey;

    // 전역 설정
    private boolean requireVault = true;
    private boolean useVaultFormat = false;
    private String currencyUnit = "원";
    private long internalStartingBalance = 5_000L;

    private boolean allowUserCommand = false;
    private String npcDisplayName = "대장장이";
    private String npcSubtitle = "우클릭으로 강화 · 각인 · 신화 도감";
    private String npcSkinName = "";
    private String npcSkinTexture = "";
    private String npcSkinSignature = "";

    private boolean blockEnchantTable = true;
    private boolean blockAnvilEnchant = true;
    private boolean blockLibrarianBooks = true;
    private boolean convertLootBooks = true;
    private boolean stripVanillaGear = true;

    private long protectTicketPrice = 6_000L;
    private long gachaCostMoney = 2_500L;
    private int gachaCostLevels = 1;
    private int pityEpicLimit = 20;
    private int pityLegendaryLimit = 60;
    private int pitySelectorLimit = 120;
    private double chanceCommon = 0.55;
    private double chanceRare = 0.30;
    private double chanceEpic = 0.12;
    private double chanceLegendary = 0.03;
    private double chanceMythicSlot3 = 0.0015;

    private ZoneId ranchZone = ZoneId.of("Asia/Seoul");
    private int ranchFreshLimit = 2;
    private int ranchRabbitLimit = 2;
    private int ranchPremiumLimit = 1;

    private int feverCooldownSec = 60;
    private int feverDur8 = 10;
    private int feverDur9 = 15;
    private int feverDur10 = 20;
    private int supernovaDurSec = 10;
    private int supernovaCooldownSec = 50;
    private double supernovaOreBonus = 0.45;

    // 경량 분리 모듈
    private final MythicCodexManager mythicCodex = new MythicCodexManager();
    private ForgeNpcHelper npcHelper;
    private SkinHookHelper skinHelper;

    // 런타임 상태
    private boolean usingVault = false;
    private boolean initialized = false;
    private boolean dataDirty = false;

    private final Map<Integer, LevelRule> levelRules = new HashMap<>();
    private final Map<Material, Material> mineralSmeltMap = new EnumMap<>(Material.class);
    private final Map<UUID, Long> internalBalances = new HashMap<>();
    private final Map<UUID, PityData> pityMap = new HashMap<>();
    private final Map<UUID, RanchData> ranchMap = new HashMap<>();

    private final Map<UUID, Integer> selectedSlots = new HashMap<>();
    private final Map<UUID, Boolean> protectToggleMap = new HashMap<>();
    private final Map<UUID, PendingGacha> pendingGachaMap = new HashMap<>();
    private final Map<UUID, BlockFace> playerLastFace = new HashMap<>();
    private final Map<UUID, Long> secondChanceCooldowns = new HashMap<>();
    private final Map<UUID, Long> lavaBuffCooldowns = new HashMap<>();
    private final Map<UUID, Long> lastCombatMap = new HashMap<>();

    // 신화 각인 내부 쿨타임 & 상태 맵
    private final Map<UUID, Long> voidRendCooldowns = new HashMap<>();
    private final Map<UUID, Long> bloodMoonCooldowns = new HashMap<>();
    private final Map<UUID, Long> cataclysmCooldowns = new HashMap<>();
    private final Map<UUID, Long> sandstormCooldowns = new HashMap<>();
    private final Map<UUID, Long> omniscienceCooldowns = new HashMap<>();
    private final Map<UUID, Long> skystriderCooldowns = new HashMap<>();
    private final Map<UUID, Long> immortalInvulnUntil = new HashMap<>();
    private final Map<UUID, Long> crimsonMarkExpiry = new HashMap<>();
    private final Map<UUID, Integer> sprintSeconds = new HashMap<>();

    // 곡괭이 피버 (UUID 계정 공유 쿨타임)
    private final Map<UUID, Long> feverActiveUntil = new HashMap<>();
    private final Map<UUID, Integer> feverActiveLevel = new HashMap<>();
    private final Map<UUID, Boolean> feverSupernovaMap = new HashMap<>();
    private final Map<UUID, Long> feverCooldownUntil = new HashMap<>();

    // 전투 3타 콤보 & 출혈/갑옷 파쇄 상태
    private final Map<UUID, ComboState> comboMap = new HashMap<>();
    private final Map<UUID, Long> sunderExpiry = new HashMap<>();
    private final Map<UUID, BleedState> bleedMap = new HashMap<>();
    private final Map<UUID, RangedHitInfo> lastRangedHit = new HashMap<>();

    private final Set<UUID> activeAreaMiners = new HashSet<>();

    private File dataFile;
    private FileConfiguration dataConfig;
    private BukkitTask saveTask;
    private BukkitTask tickTask;

    // =========================================================================
    // 플러그인 생명주기
    // =========================================================================

    @Override
    public void onEnable() {
        npcTagKey = new NamespacedKey(this, "forge_npc");
        npcLabelOwnerKey = new NamespacedKey(this, "forge_npc_label_owner");

        forgeTicketKey = new NamespacedKey(this, "gacha_ticket");
        protectTicketKey = new NamespacedKey(this, "protect_ticket");
        legendaryTicketKey = new NamespacedKey(this, "legendary_random_ticket");
        mythicTicketKey = new NamespacedKey(this, "mythic_random_ticket");
        skinDisabledKey = new NamespacedKey(this, "skin_disabled");
        dungeonBossKey = new NamespacedKey("dungeonrpg", "boss_tier");
        forgeManagedKey = new NamespacedKey(this, "forge_managed");
        forgeUidKey = new NamespacedKey(this, "forge_uid");
        enhanceLevelKey = new NamespacedKey(this, "enhance_level");
        imprint1Key = new NamespacedKey(this, "imprint_1");
        imprint2Key = new NamespacedKey(this, "imprint_2");
        imprint3Key = new NamespacedKey(this, "imprint_3");
        artisanPityKey = new NamespacedKey(this, "artisan_pity");
        statCountKey = new NamespacedKey(this, "stat_count");
        statClaimedKey = new NamespacedKey(this, "stat_claimed");

        npcHelper = new ForgeNpcHelper(npcTagKey, npcLabelOwnerKey);
        skinHelper = new SkinHookHelper(skinDisabledKey);

        placedBlocksKey = new NamespacedKey(this, "placed_blocks");

        rodBigBonusKey = new NamespacedKey(this, "rod_big_bonus");
        rodRareBonusKey = new NamespacedKey(this, "rod_rare_bonus");
        rodLegendaryMultKey = new NamespacedKey(this, "rod_legendary_mult");
        rodTwinChanceKey = new NamespacedKey(this, "rod_twin_chance");

        arrowLevelKey = new NamespacedKey(this, "arrow_level");
        arrowImp1Key = new NamespacedKey(this, "arrow_imp1");
        arrowImp2Key = new NamespacedKey(this, "arrow_imp2");
        arrowImp3Key = new NamespacedKey(this, "arrow_imp3");
        arrowOriginXKey = new NamespacedKey(this, "arrow_ox");
        arrowOriginYKey = new NamespacedKey(this, "arrow_oy");
        arrowOriginZKey = new NamespacedKey(this, "arrow_oz");
        arrowLootingTierKey = new NamespacedKey(this, "arrow_loot_tier");
        arrowDoubleLootKey = new NamespacedKey(this, "arrow_dbl_loot");
        arrowMarksmanKey = new NamespacedKey(this, "arrow_marksman");

        modHealthKey = new NamespacedKey(this, "armor_bonus_health");
        modSpeedKey = new NamespacedKey(this, "armor_bonus_speed");
        modKbResKey = new NamespacedKey(this, "armor_bonus_kbres");
        modAtkSpeedKey = new NamespacedKey(this, "weapon_bonus_atkspeed");

        saveDefaultConfig();
        loadSettings();
        loadLevelRules();
        buildMineralSmeltMap();

        usingVault = setupEconomy();
        if (!usingVault && requireVault) {
            getLogger().severe("============================================================");
            getLogger().severe("Vault(또는 VaultUnlocked)와 경제 플러그인(EssentialsX)을 찾지 못했습니다!");
            getLogger().severe("자체 화폐로 임시 테스트하려면 config.yml의 economy.require-vault: false로 변경하세요.");
            getLogger().severe("============================================================");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!usingVault) {
            getLogger().warning("Vault 미연동 상태입니다. 자체 화폐(data.yml) 모드로 동작합니다.");
        }

        loadDataFile();

        getServer().getPluginManager().registerEvents(this, this);
        bindCommand("forge");
        bindCommand("forgenpc");
        bindCommand("forgeadmin");

        saveTask = Bukkit.getScheduler().runTaskTimer(
                this, this::saveIfDirty, AUTOSAVE_INTERVAL_TICKS, AUTOSAVE_INTERVAL_TICKS
        );
        tickTask = Bukkit.getScheduler().runTaskTimer(
                this, this::runSecondTick, TICK_SYNC_INTERVAL_TICKS, TICK_SYNC_INTERVAL_TICKS
        );

        initialized = true;
        String ecoLabel = usingVault ? ("Vault → " + VaultEconomyBridge.getProviderName()) : "자체 화폐(data.yml)";
        getLogger().info("CustomForge v1.2.0 활성화 완료! 경제: " + ecoLabel
                + " | 각인 174종(신화 36종) · 영구 신화 도감 · 마네킹 NPC · 스킨 훅: " + (skinHelper.isSkinsEnabled() ? "ON" : "대기(OFF)"));
    }

    @Override
    public void onDisable() {
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            clearArmorModifiers(p);
        }
        pendingGachaMap.clear();
        activeAreaMiners.clear();
        bleedMap.clear();
        sunderExpiry.clear();
        lastRangedHit.clear();
        if (initialized) {
            saveDataNow();
            initialized = false;
        }
        if (usingVault) {
            VaultEconomyBridge.reset();
            usingVault = false;
        }
        getLogger().info("CustomForge v1.1.0이 안전하게 종료되었습니다.");
    }

    private void bindCommand(String name) {
        var cmd = getCommand(name);
        if (cmd == null) {
            getLogger().warning("plugin.yml에서 명령어 '" + name + "'을(를) 찾을 수 없습니다.");
            return;
        }
        cmd.setExecutor(this);
        cmd.setTabCompleter(this);
    }

    // =========================================================================
    // Vault / VaultUnlocked 경제 브리지
    // =========================================================================

    private boolean setupEconomy() {
        try {
            Class.forName("net.milkbowl.vault.economy.Economy", false, getClass().getClassLoader());
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return false;
        }
        return VaultEconomyBridge.hook();
    }

    private String getEconomyName() {
        return usingVault ? VaultEconomyBridge.getProviderName() : "자체 화폐 (Vault 미연동)";
    }

    private double getBalance(OfflinePlayer player) {
        if (usingVault) return VaultEconomyBridge.getBalance(player);
        return internalBalances.computeIfAbsent(player.getUniqueId(), ignored -> {
            dataDirty = true;
            return internalStartingBalance;
        });
    }

    private EconomyResult withdraw(OfflinePlayer player, double amount) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            return new EconomyResult(false, "잘못된 금액입니다.");
        }
        if (usingVault) return VaultEconomyBridge.withdraw(player, amount);
        long cost = Math.round(amount);
        long cur = Math.round(getBalance(player));
        if (cur < cost) return new EconomyResult(false, "잔고가 부족합니다.");
        internalBalances.put(player.getUniqueId(), cur - cost);
        dataDirty = true;
        return new EconomyResult(true, "");
    }

    private EconomyResult deposit(OfflinePlayer player, double amount) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            return new EconomyResult(false, "잘못된 입금 금액입니다.");
        }
        if (usingVault) return VaultEconomyBridge.deposit(player, amount);
        long gain = Math.round(amount);
        long cur = Math.round(getBalance(player));
        long upd = (gain > 0L && cur > Long.MAX_VALUE - gain) ? Long.MAX_VALUE : (cur + gain);
        internalBalances.put(player.getUniqueId(), upd);
        dataDirty = true;
        return new EconomyResult(true, "");
    }

    private record EconomyResult(boolean success, String errorMessage) {
    }

    private static final class VaultEconomyBridge {
        private static net.milkbowl.vault.economy.Economy economy;

        private VaultEconomyBridge() {
        }

        static boolean hook() {
            RegisteredServiceProvider<net.milkbowl.vault.economy.Economy> rsp =
                    Bukkit.getServicesManager().getRegistration(net.milkbowl.vault.economy.Economy.class);
            if (rsp == null) {
                economy = null;
                return false;
            }
            economy = rsp.getProvider();
            return economy != null;
        }

        static void reset() {
            economy = null;
        }

        static String getProviderName() {
            return (economy != null && economy.getName() != null) ? economy.getName() : "Vault Economy";
        }

        static double getBalance(OfflinePlayer player) {
            return Math.max(0.0, economy.getBalance(player));
        }

        static String format(double amount) {
            return economy.format(amount);
        }

        static EconomyResult withdraw(OfflinePlayer player, double amount) {
            net.milkbowl.vault.economy.EconomyResponse res = economy.withdrawPlayer(player, amount);
            String msg = (res.errorMessage != null && !res.errorMessage.isBlank()) ? res.errorMessage : "출금 실패";
            return new EconomyResult(res.transactionSuccess(), msg);
        }

        static EconomyResult deposit(OfflinePlayer player, double amount) {
            net.milkbowl.vault.economy.EconomyResponse res = economy.depositPlayer(player, amount);
            String msg = (res.errorMessage != null && !res.errorMessage.isBlank()) ? res.errorMessage : "입금 실패";
            return new EconomyResult(res.transactionSuccess(), msg);
        }
    }

    // =========================================================================
    // 설정 · 데이터 로드 / 저장
    // =========================================================================

    private void loadSettings() {
        FileConfiguration cfg = getConfig();
        requireVault = cfg.getBoolean("economy.require-vault", true);
        useVaultFormat = cfg.getBoolean("currency.use-vault-format", false);
        currencyUnit = cfg.getString("currency.unit", "원");
        internalStartingBalance = Math.max(0L, cfg.getLong("currency.internal-starting-balance", 5_000L));

        allowUserCommand = cfg.getBoolean("npc.allow-user-command", false);
        npcDisplayName = cfg.getString("npc.display-name", "대장장이");
        npcSubtitle = cfg.getString("npc.subtitle", "우클릭으로 강화 · 각인 · 신화 도감");
        npcSkinName = cfg.getString("npc.skin-name", "");
        npcSkinTexture = cfg.getString("npc.skin-texture", "");
        npcSkinSignature = cfg.getString("npc.skin-signature", "");

        if (skinHelper != null) {
            skinHelper.configure(
                    cfg.getBoolean("skins.enabled", true),
                    cfg.getBoolean("skins.apply-to-armor", false),
                    cfg.getString("skins.namespace", "customforge")
            );
        }

        blockEnchantTable = cfg.getBoolean("vanilla-block.block-enchanting-table", true);
        blockAnvilEnchant = cfg.getBoolean("vanilla-block.block-anvil-enchant", true);
        blockLibrarianBooks = cfg.getBoolean("vanilla-block.block-librarian-books", true);
        convertLootBooks = cfg.getBoolean("vanilla-block.convert-loot-books-to-tickets", true);
        stripVanillaGear = cfg.getBoolean("vanilla-block.strip-vanilla-enchant-gear", true);

        protectTicketPrice = Math.max(0L, cfg.getLong("forge.protect-ticket-price", 6_000L));
        gachaCostMoney = Math.max(0L, cfg.getLong("forge.gacha-cost-money", 2_500L));
        gachaCostLevels = Math.max(0, cfg.getInt("forge.gacha-cost-levels", 1));
        pityEpicLimit = Math.max(1, cfg.getInt("forge.pity-epic-limit", 20));
        pityLegendaryLimit = Math.max(pityEpicLimit, cfg.getInt("forge.pity-legendary-limit", 60));
        pitySelectorLimit = Math.max(pityLegendaryLimit, cfg.getInt("forge.pity-selector-limit", 120));
        chanceCommon = clamp(cfg.getDouble("forge.chance-common", 0.55), 0.0, 1.0);
        chanceRare = clamp(cfg.getDouble("forge.chance-rare", 0.30), 0.0, 1.0);
        chanceEpic = clamp(cfg.getDouble("forge.chance-epic", 0.12), 0.0, 1.0);
        chanceLegendary = clamp(cfg.getDouble("forge.chance-legendary", 0.03), 0.0, 1.0);
        chanceMythicSlot3 = clamp(cfg.getDouble("forge.chance-mythic-slot3", 0.0015), 0.0, 0.25);

        String tz = cfg.getString("ranch.timezone", "Asia/Seoul");
        try {
            ranchZone = ZoneId.of(tz);
        } catch (Exception e) {
            ranchZone = ZoneId.of("Asia/Seoul");
        }
        ranchFreshLimit = Math.max(0, cfg.getInt("ranch.fresh-daily-limit", 2));
        ranchRabbitLimit = Math.max(0, cfg.getInt("ranch.rabbit-daily-limit", 2));
        ranchPremiumLimit = Math.max(0, cfg.getInt("ranch.premium-daily-limit", 1));

        feverCooldownSec = Math.max(5, cfg.getInt("fever.cooldown-seconds", 60));
        feverDur8 = Math.max(1, cfg.getInt("fever.duration-lv8", 10));
        feverDur9 = Math.max(1, cfg.getInt("fever.duration-lv9", 15));
        feverDur10 = Math.max(1, cfg.getInt("fever.duration-lv10", 20));
        supernovaDurSec = Math.max(1, cfg.getInt("fever.supernova-duration-seconds", 10));
        supernovaCooldownSec = Math.max(5, cfg.getInt("fever.supernova-cooldown-seconds", 50));
        supernovaOreBonus = clamp(cfg.getDouble("fever.supernova-ore-bonus", 0.45), 0.0, 1.0);
    }

    private void loadLevelRules() {
        levelRules.clear();
        levelRules.put(1, new LevelRule(1, 500L, 0.90, 0.10, 0.00, 0));
        levelRules.put(2, new LevelRule(2, 1_000L, 0.90, 0.10, 0.00, 0));
        levelRules.put(3, new LevelRule(3, 2_000L, 0.90, 0.10, 0.00, 0));
        levelRules.put(4, new LevelRule(4, 3_500L, 0.70, 0.30, 0.00, 0));
        levelRules.put(5, new LevelRule(5, 6_000L, 0.60, 0.30, 0.10, 0));
        levelRules.put(6, new LevelRule(6, 10_000L, 0.45, 0.35, 0.20, 0));
        levelRules.put(7, new LevelRule(7, 16_000L, 0.40, 0.30, 0.30, 10));
        levelRules.put(8, new LevelRule(8, 25_000L, 0.35, 0.35, 0.30, 12));
        levelRules.put(9, new LevelRule(9, 38_000L, 0.25, 0.40, 0.35, 16));
        levelRules.put(10, new LevelRule(10, 50_000L, 0.20, 0.40, 0.40, 20));

        ConfigurationSection sec = getConfig().getConfigurationSection("enhance-levels");
        if (sec != null) {
            for (int lvl = 1; lvl <= 10; lvl++) {
                ConfigurationSection s = sec.getConfigurationSection(String.valueOf(lvl));
                if (s == null) continue;
                LevelRule def = levelRules.get(lvl);
                long cost = Math.max(0L, s.getLong("cost", def.cost));
                double suc = clamp(s.getDouble("success", def.success), 0.0, 1.0);
                double keep = clamp(s.getDouble("keep", def.keep), 0.0, 1.0);
                double down = clamp(s.getDouble("down", def.down), 0.0, 1.0);
                int pity = Math.max(0, s.getInt("pity", def.pityLimit));
                levelRules.put(lvl, new LevelRule(lvl, cost, suc, keep, down, pity));
            }
        }
    }

    private void buildMineralSmeltMap() {
        mineralSmeltMap.clear();
        // 광물 전용 자동 제련 (돌·모래·점토·네더랙·원목 완벽 제외!)
        mineralSmeltMap.put(Material.RAW_IRON, Material.IRON_INGOT);
        mineralSmeltMap.put(Material.RAW_GOLD, Material.GOLD_INGOT);
        mineralSmeltMap.put(Material.RAW_COPPER, Material.COPPER_INGOT);
        mineralSmeltMap.put(Material.IRON_ORE, Material.IRON_INGOT);
        mineralSmeltMap.put(Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT);
        mineralSmeltMap.put(Material.GOLD_ORE, Material.GOLD_INGOT);
        mineralSmeltMap.put(Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT);
        mineralSmeltMap.put(Material.COPPER_ORE, Material.COPPER_INGOT);
        mineralSmeltMap.put(Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT);
        mineralSmeltMap.put(Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP);
    }

    private void loadDataFile() {
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                File parent = dataFile.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    getLogger().warning("데이터 폴더 생성 실패: " + parent.getPath());
                }
                if (!dataFile.createNewFile()) {
                    getLogger().warning("data.yml 생성을 건너뛰었습니다.");
                }
            } catch (IOException e) {
                getLogger().log(Level.SEVERE, "data.yml 생성 중 오류 발생", e);
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        internalBalances.clear();
        if (!usingVault) {
            ConfigurationSection bSec = dataConfig.getConfigurationSection("balances");
            if (bSec != null) {
                for (String key : bSec.getKeys(false)) {
                    try {
                        internalBalances.put(UUID.fromString(key), Math.max(0L, bSec.getLong(key, 0L)));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }

        pityMap.clear();
        ConfigurationSection pSec = dataConfig.getConfigurationSection("pity");
        if (pSec != null) {
            for (String key : pSec.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int epic = Math.max(0, pSec.getInt(key + ".epic", 0));
                    int leg = Math.max(0, pSec.getInt(key + ".legendary", 0));
                    int sel = Math.max(0, pSec.getInt(key + ".selector", 0));
                    int total = Math.max(0, pSec.getInt(key + ".total", 0));
                    pityMap.put(uuid, new PityData(epic, leg, sel, total));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        ranchMap.clear();
        ConfigurationSection rSec = dataConfig.getConfigurationSection("ranch");
        if (rSec != null) {
            for (String key : rSec.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    String date = rSec.getString(key + ".date", "");
                    int fresh = Math.max(0, rSec.getInt(key + ".fresh", 0));
                    int rabbit = Math.max(0, rSec.getInt(key + ".rabbit", 0));
                    int premium = Math.max(0, rSec.getInt(key + ".premium", 0));
                    ranchMap.put(uuid, new RanchData(date, fresh, rabbit, premium));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        mythicCodex.loadFrom(dataConfig);
    }

    private void saveIfDirty() {
        if (dataDirty) saveDataNow();
    }

    private void saveDataNow() {
        if (dataConfig == null || dataFile == null) return;
        if (!usingVault) {
            dataConfig.set("balances", null);
            for (Map.Entry<UUID, Long> e : internalBalances.entrySet()) {
                dataConfig.set("balances." + e.getKey(), e.getValue());
            }
        }
        dataConfig.set("pity", null);
        for (Map.Entry<UUID, PityData> e : pityMap.entrySet()) {
            String path = "pity." + e.getKey();
            dataConfig.set(path + ".epic", e.getValue().epicCount);
            dataConfig.set(path + ".legendary", e.getValue().legendaryCount);
            dataConfig.set(path + ".selector", e.getValue().selectorPoints);
            dataConfig.set(path + ".total", e.getValue().totalRolls);
        }
        dataConfig.set("ranch", null);
        for (Map.Entry<UUID, RanchData> e : ranchMap.entrySet()) {
            String path = "ranch." + e.getKey();
            dataConfig.set(path + ".date", e.getValue().date);
            dataConfig.set(path + ".fresh", e.getValue().freshUsed);
            dataConfig.set(path + ".rabbit", e.getValue().rabbitUsed);
            dataConfig.set(path + ".premium", e.getValue().premiumUsed);
        }
        mythicCodex.saveTo(dataConfig);
        try {
            dataConfig.save(dataFile);
            dataDirty = false;
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "data.yml 저장 중 오류 발생", e);
        }
    }

    private PityData getPity(UUID uuid) {
        return pityMap.computeIfAbsent(uuid, ignored -> new PityData(0, 0, 0, 0));
    }

    private RanchData getTodayRanch(UUID uuid) {
        String today = LocalDate.now(ranchZone).toString();
        RanchData data = ranchMap.computeIfAbsent(uuid, ignored -> new RanchData(today, 0, 0, 0));
        if (!today.equals(data.date)) {
            data.date = today;
            data.freshUsed = 0;
            data.rabbitUsed = 0;
            data.premiumUsed = 0;
            dataDirty = true;
        }
        return data;
    }

    // =========================================================================
    // 1초 주기 동기화 (방어구 버프/오라, +7 곡괭이 버프, 피버 종료 알림, 출혈 피해, 메모리 정리)
    // =========================================================================

    private void runSecondTick() {
        long now = System.currentTimeMillis();

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            syncPlayerArmorEffects(player, now);

            // +7 이상 곡괭이 소지 시 성급함 · 신속 · 야간 투시 버프
            ItemStack mainItem = player.getInventory().getItemInMainHand();
            if (getEquipSub(mainItem) == EquipSub.PICKAXE && isForgedItem(mainItem)) {
                int pLvl = getEnhanceLevel(mainItem);
                if (pLvl >= 7) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 60, pLvl >= 9 ? 1 : 0, true, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 320, 0, true, false, false));
                }
            }

            // 곡괭이 피버 타이머 표시 및 종료 알림 (초신성 피버 / 일반 피버 통합)
            Long fEnd = feverActiveUntil.get(uuid);
            if (fEnd != null) {
                boolean isSuper = Boolean.TRUE.equals(feverSupernovaMap.get(uuid));
                if (now >= fEnd) {
                    feverActiveUntil.remove(uuid);
                    feverActiveLevel.remove(uuid);
                    feverSupernovaMap.remove(uuid);
                    int cdShow = isSuper ? supernovaCooldownSec : feverCooldownSec;
                    player.playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 0.7f, 1.0f);
                    player.sendActionBar(plain("[" + (isSuper ? "초신성 피버" : "피버") + " 종료] 휴식 시간 " + cdShow + "초 시작!", NamedTextColor.GRAY));
                } else {
                    long secLeft = Math.max(1L, (fEnd - now + 999L) / 1000L);
                    int flvl = feverActiveLevel.getOrDefault(uuid, 8);
                    String fname = isSuper ? "초신성 피버" : feverSkillName(flvl);
                    player.sendActionBar(plainBold("[3×3 · " + fname + "] 남은 시간 " + secLeft + "초!",
                            isSuper ? NamedTextColor.RED : NamedTextColor.GOLD));
                    Particle p = isSuper ? Particle.FLAME : (flvl >= 10 ? Particle.END_ROD : (flvl == 9 ? Particle.WITCH : Particle.GLOW));
                    player.getWorld().spawnParticle(p, player.getLocation().add(0, 1.0, 0), isSuper ? 9 : 5, 0.45, 0.5, 0.45, 0.03);
                }
            }

            // 부츠 신화 [뇌전의 질주자]: 질주 2초 유지 시 질풍 버프 + 번개 자취
            if (hasImprint(player.getInventory().getBoots(), Imprint.BOOT_MYTH_TEMPEST_RUNNER) && player.isSprinting()) {
                int sec = sprintSeconds.getOrDefault(uuid, 0) + 1;
                sprintSeconds.put(uuid, Math.min(10, sec));
                if (sec >= 2) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false, false));
                    player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation().add(0, 0.2, 0), 6, 0.3, 0.1, 0.3, 0.04);
                }
            } else {
                sprintSeconds.remove(uuid);
            }
        }

        // 출혈 지속 피해 처리
        var it = bleedMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, BleedState> e = it.next();
            BleedState st = e.getValue();
            Entity ent = Bukkit.getEntity(e.getKey());
            if (!(ent instanceof LivingEntity living) || living.isDead() || !living.isValid() || st.ticksLeft <= 0) {
                it.remove();
                continue;
            }
            living.damage(1.5);
            living.getWorld().spawnParticle(Particle.FLAME, living.getLocation().add(0, 1.0, 0), 4, 0.25, 0.3, 0.25, 0.01);
            st.ticksLeft -= 1;
            if (st.ticksLeft <= 0) it.remove();
        }

        // 만료된 전투 맵 정리
        sunderExpiry.entrySet().removeIf(e -> now >= e.getValue());
        crimsonMarkExpiry.entrySet().removeIf(e -> now >= e.getValue());
        immortalInvulnUntil.entrySet().removeIf(e -> now >= e.getValue());
        lastRangedHit.entrySet().removeIf(e -> now >= e.getValue().expiresAt);
    }

    // =========================================================================
    // 바닐라 인챈트 4중 차단 + 네더라이트 전승 보호 + 방식 2 사망 보존
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEnchantTableClick(PlayerInteractEvent event) {
        if (event.getAction() == Action.LEFT_CLICK_BLOCK && event.getClickedBlock() != null) {
            playerLastFace.put(event.getPlayer().getUniqueId(), event.getBlockFace());
            return;
        }
        if (event.getHand() != EquipmentSlot.HAND) return;

        // 곡괭이 피버 발동 & 삽 신화 [비전의 모래폭풍] (Shift + 우클릭)
        if ((event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)
                && event.getPlayer().isSneaking()) {
            ItemStack hand = event.getPlayer().getInventory().getItemInMainHand();
            Block clicked = event.getClickedBlock();
            if (clicked == null || !(clicked.getState() instanceof Container)) {
                EquipSub hSub = getEquipSub(hand);
                if (hSub == EquipSub.PICKAXE && (getEnhanceLevel(hand) >= 8 || hasImprint(hand, Imprint.PICK_MYTH_SUPERNOVA))) {
                    tryActivatePickaxeFever(event.getPlayer(), hand);
                } else if (hSub == EquipSub.SHOVEL && hasImprint(hand, Imprint.SHOV_MYTH_ARCANE_SAND)) {
                    tryActivateArcaneSandstorm(event.getPlayer());
                }
            }
        }

        // 괭이 광역 경작 (3x3, 우클릭)
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
            Block b = event.getClickedBlock();
            if (blockEnchantTable && b.getType() == Material.ENCHANTING_TABLE && !event.getPlayer().isSneaking()) {
                event.setCancelled(true);
                notifyVanillaBlocked(event.getPlayer());
                return;
            }
            ItemStack hand = event.getPlayer().getInventory().getItemInMainHand();
            if (!event.getPlayer().isSneaking()
                    && getEquipSub(hand) == EquipSub.HOE
                    && hasImprint(hand, Imprint.HOE_TILL_3X3)
                    && isTillable(b)) {
                handleAreaTill(event.getPlayer(), b, hand);
            }
        }
    }

    private void tryActivatePickaxeFever(Player player, ItemStack pickaxe) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long activeEnd = feverActiveUntil.get(uuid);
        if (activeEnd != null && now < activeEnd) {
            long rem = Math.max(1L, (activeEnd - now + 999L) / 1000L);
            player.sendActionBar(plain("[피버 진행 중] 남은 시간 " + rem + "초", NamedTextColor.YELLOW));
            return;
        }
        Long cdEnd = feverCooldownUntil.get(uuid);
        if (cdEnd != null && now < cdEnd) {
            long rem = Math.max(1L, (cdEnd - now + 999L) / 1000L);
            player.sendActionBar(plain("[피버 휴식 중] 재사용 대기 " + rem + "초 남음", NamedTextColor.RED));
            return;
        }

        int lvl = getEnhanceLevel(pickaxe);
        boolean isSupernova = hasImprint(pickaxe, Imprint.PICK_MYTH_SUPERNOVA);
        int durSec = isSupernova ? supernovaDurSec : ((lvl >= 10) ? feverDur10 : (lvl == 9 ? feverDur9 : feverDur8));
        int cdSec = isSupernova ? supernovaCooldownSec : feverCooldownSec;

        feverActiveUntil.put(uuid, now + durSec * 1000L);
        feverActiveLevel.put(uuid, lvl);
        feverSupernovaMap.put(uuid, isSupernova);
        feverCooldownUntil.put(uuid, now + (durSec + cdSec) * 1000L);

        int hasteTicks = durSec * 20;
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, hasteTicks, 1, true, false, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, hasteTicks, (isSupernova || lvl >= 10) ? 1 : 0, true, false, true));

        Particle p = isSupernova ? Particle.FLAME : (lvl >= 10 ? Particle.END_ROD : (lvl == 9 ? Particle.WITCH : Particle.GLOW));
        player.getWorld().spawnParticle(p, player.getLocation().add(0, 1.0, 0), isSupernova ? 45 : 30, 0.8, 0.7, 0.8, 0.08);
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.9f, isSupernova ? 1.55f : (lvl >= 10 ? 1.4f : 1.15f));
        if (isSupernova) {
            player.sendMessage(Component.text("[초신성 피버!] ", NamedTextColor.RED, TextDecoration.BOLD)
                    .append(plain(durSec + "초간 고압축 3×3 피버 발동! (성급함II · 이속II · 자연 광석 +"
                            + Math.round(supernovaOreBonus * 100) + "% · 쿨 " + cdSec + "초)", NamedTextColor.GOLD)));
        } else {
            player.sendMessage(Component.text("[" + feverSkillName(lvl) + "!] ", lvl >= 10 ? NamedTextColor.GOLD : NamedTextColor.AQUA, TextDecoration.BOLD)
                    .append(plain(durSec + "초간 3×3 피버 채광 발동!" + (lvl >= 10 ? " (내구도 소모 0%!)" : ""), NamedTextColor.WHITE)));
        }
    }

    private void tryActivateArcaneSandstorm(Player player) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long cdEnd = sandstormCooldowns.getOrDefault(uuid, 0L);
        if (now < cdEnd) {
            long rem = Math.max(1L, (cdEnd - now + 999L) / 1000L);
            player.sendActionBar(plain("[비전의 모래폭풍] 대기 " + rem + "초", NamedTextColor.GRAY));
            return;
        }
        sandstormCooldowns.put(uuid, now + 12_000L);
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        World w = player.getWorld();
        for (int i = 1; i <= 5; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i));
            w.spawnParticle(Particle.CLOUD, pt, 8, 0.4, 0.4, 0.4, 0.05);
        }
        w.playSound(origin, Sound.ENTITY_BREEZE_SHOOT, 0.8f, 0.9f);
        for (Entity e : player.getNearbyEntities(5.5, 3.0, 5.5)) {
            if (!(e instanceof LivingEntity le) || le instanceof Player || isForgeNpc(le)) continue;
            if (le instanceof Tameable t && t.isTamed()) continue;
            Vector to = le.getLocation().toVector().subtract(player.getLocation().toVector());
            if (to.lengthSquared() < 0.01) continue;
            if (to.clone().normalize().dot(dir) > 0.35) {
                le.damage(3.0, player);
                le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 0));
                Vector push = dir.clone().multiply(0.85).setY(0.35);
                if (Double.isFinite(push.getX())) le.setVelocity(push);
            }
        }
        player.sendActionBar(plainBold("[비전의 모래폭풍!] 전방 적을 밀쳐냈습니다!", NamedTextColor.RED));
    }

    private String feverSkillName(int lvl) {
        if (lvl >= 10) return "지각 붕괴";
        if (lvl == 9) return "대지의 공명";
        return "광맥의 각성";
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPrepareEnchant(PrepareItemEnchantEvent event) {
        if (blockEnchantTable) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEnchantItem(EnchantItemEvent event) {
        if (!blockEnchantTable) return;
        event.setCancelled(true);
        notifyVanillaBlocked(event.getEnchanter());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        if (!blockAnvilEnchant) return;
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getItem(0);
        ItemStack second = inv.getItem(1);

        if (second != null && second.getType() == Material.ENCHANTED_BOOK) {
            event.setResult(null);
            return;
        }
        if (second != null && !second.getType().isAir()
                && (!second.getEnchantments().isEmpty() || isForgedItem(second))) {
            event.setResult(null);
            return;
        }
        if (first != null && !first.getType().isAir() && !isForgedItem(first) && !first.getEnchantments().isEmpty()) {
            ItemStack res = event.getResult();
            if (res != null && !res.getType().isAir() && !res.getEnchantments().isEmpty()) {
                event.setResult(stripEnchants(res));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
        GrindstoneInventory inv = event.getInventory();
        if (isForgedItem(inv.getItem(0)) || isForgedItem(inv.getItem(1))) {
            event.setResult(null);
        }
    }

    // 네더라이트 업그레이드 & 갑옷 장식 100% 강화·각인·성장·천장 전승 보호!
    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        SmithingInventory inv = event.getInventory();
        ItemStack base = inv.getItem(1);
        ItemStack result = event.getResult();
        if (base == null || !isForgedItem(base) || result == null || result.getType().isAir()) return;
        if (getEquipSub(result) == null) return;

        ItemStack upgraded = result.clone();
        int lvl = getEnhanceLevel(base);
        Imprint i1 = getImprint(base, 1);
        Imprint i2 = getImprint(base, 2);
        Imprint i3 = getImprint(base, 3);
        int artisan = getIntPdc(base, artisanPityKey, 0);
        int statCount = getIntPdc(base, statCountKey, 0);
        int statClaimed = getIntPdc(base, statClaimedKey, 0);
        String uid = getStringPdc(base, forgeUidKey);
        boolean skinOff = skinHelper.isSkinDisabled(base);

        ItemMeta meta = upgraded.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (uid != null && !uid.isBlank()) pdc.set(forgeUidKey, PersistentDataType.STRING, uid);
            pdc.set(artisanPityKey, PersistentDataType.INTEGER, artisan);
            pdc.set(statCountKey, PersistentDataType.INTEGER, statCount);
            pdc.set(statClaimedKey, PersistentDataType.INTEGER, statClaimed);
            if (skinOff) pdc.set(skinDisabledKey, PersistentDataType.BYTE, (byte) 1);
            upgraded.setItemMeta(meta);
        }
        applyEnhancementsToItem(upgraded, lvl, i1, i2, i3);
        event.setResult(upgraded);
    }

    // 방식 2 사망 보존: 강화 +1 이상 또는 각인 1칸 이상 장비만 사망 시 100% 복구 (대여·선물 자유!)
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getKeepInventory()) return;
        List<ItemStack> drops = event.getDrops();
        List<ItemStack> toKeep = event.getItemsToKeep();
        Iterator<ItemStack> it = drops.iterator();
        int saved = 0;
        while (it.hasNext()) {
            ItemStack stack = it.next();
            if (isDeathProtected(stack)) {
                toKeep.add(stack.clone());
                it.remove();
                saved++;
            }
        }
        if (saved > 0) {
            Player p = event.getEntity();
            final int finalSaved = saved;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (p.isOnline()) {
                    p.sendMessage(Component.text("[귀속 보호] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                            .append(plain("강화·각인 장비 " + finalSaved + "개를 안전하게 보존했습니다!", NamedTextColor.GREEN)));
                }
            }, 2L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onVillagerAcquireTrade(VillagerAcquireTradeEvent event) {
        if (!blockLibrarianBooks) return;
        MerchantRecipe recipe = event.getRecipe();
        ItemStack result = recipe.getResult();
        if (result.getType() == Material.ENCHANTED_BOOK) {
            event.setCancelled(true);
            return;
        }
        if (stripVanillaGear && !isForgedItem(result) && !result.getEnchantments().isEmpty()) {
            event.setRecipe(copyRecipeWithResult(recipe, stripEnchants(result)));
        }
    }

    private void sanitizeVillagerTrades(Villager villager) {
        if (!blockLibrarianBooks) return;
        List<MerchantRecipe> recipes = villager.getRecipes();
        List<MerchantRecipe> cleaned = new ArrayList<>();
        boolean changed = false;
        for (MerchantRecipe r : recipes) {
            ItemStack res = r.getResult();
            if (res.getType() == Material.ENCHANTED_BOOK) {
                changed = true;
                continue;
            }
            if (stripVanillaGear && !isForgedItem(res) && !res.getEnchantments().isEmpty()) {
                cleaned.add(copyRecipeWithResult(r, stripEnchants(res)));
                changed = true;
            } else {
                cleaned.add(r);
            }
        }
        if (changed) villager.setRecipes(cleaned);
    }

    private MerchantRecipe copyRecipeWithResult(MerchantRecipe old, ItemStack newResult) {
        MerchantRecipe copy = new MerchantRecipe(
                newResult, old.getUses(), old.getMaxUses(),
                old.hasExperienceReward(), old.getVillagerExperience(), old.getPriceMultiplier()
        );
        copy.setIngredients(old.getIngredients());
        return copy;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLootGenerate(LootGenerateEvent event) {
        List<ItemStack> loot = event.getLoot();
        for (int i = 0; i < loot.size(); i++) {
            ItemStack stack = loot.get(i);
            if (stack == null || stack.getType().isAir()) continue;
            if (convertLootBooks && stack.getType() == Material.ENCHANTED_BOOK) {
                loot.set(i, createForgeTicket(stack.getAmount()));
            } else if (stripVanillaGear && !isForgedItem(stack) && !stack.getEnchantments().isEmpty()) {
                loot.set(i, stripEnchants(stack));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        Item itemEnt = event.getItem();
        ItemStack stack = itemEnt.getItemStack();
        if (stack.getType().isAir()) return;

        if (convertLootBooks && stack.getType() == Material.ENCHANTED_BOOK) {
            itemEnt.setItemStack(createForgeTicket(stack.getAmount()));
            player.sendMessage(Component.text("[대장간] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .append(plain("인챈트 책이 ", NamedTextColor.WHITE))
                    .append(plainBold("대장간 각인 뽑기권 " + stack.getAmount() + "장", NamedTextColor.YELLOW))
                    .append(plain("으로 자동 전환되었습니다!", NamedTextColor.GREEN)));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.55f, 1.35f);
        } else if (stripVanillaGear && !isForgedItem(stack) && !stack.getEnchantments().isEmpty()) {
            itemEnt.setItemStack(stripEnchants(stack));
            player.sendMessage(Component.text("[안내] ", NamedTextColor.YELLOW)
                    .append(plain("바닐라 인챈트가 정화되었습니다. 마을 대장장이 NPC에서 강화하세요!", NamedTextColor.GRAY)));
        }
    }

    private void notifyVanillaBlocked(Player player) {
        player.sendMessage(Component.text("[금지] ", NamedTextColor.RED, TextDecoration.BOLD)
                .append(plain("바닐라 인챈트는 금지입니다! 마을의 ", NamedTextColor.WHITE))
                .append(plainBold("대장장이 NPC", NamedTextColor.GOLD))
                .append(plain("에게 가세요!", NamedTextColor.WHITE)));
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
    }

    private ItemStack stripEnchants(ItemStack original) {
        ItemStack cleaned = original.clone();
        for (Enchantment e : new ArrayList<>(cleaned.getEnchantments().keySet())) {
            cleaned.removeEnchantment(e);
        }
        return cleaned;
    }

    // =========================================================================
    // Chunk PDC 설치 블럭 추적 (설치-파괴 무한 복사 차단)
    // =========================================================================

    private boolean isTrackedAntiDupeBlock(Material m) {
        return isOreBlock(m) || isLogBlock(m)
                || m == Material.PUMPKIN || m == Material.MELON || m == Material.SUGAR_CANE
                || m == Material.STONE || m == Material.DEEPSLATE
                || m == Material.DIRT || m == Material.GRASS_BLOCK
                || m == Material.SAND || m == Material.RED_SAND || m == Material.GRAVEL || m == Material.CLAY;
    }

    private int packChunkCoord(Block b) {
        return (b.getX() & 15) | ((b.getZ() & 15) << 4) | ((b.getY() + 128) << 8);
    }

    private void markPlayerPlaced(Block b) {
        if (!isTrackedAntiDupeBlock(b.getType())) return;
        PersistentDataContainer pdc = b.getChunk().getPersistentDataContainer();
        int packed = packChunkCoord(b);
        int[] arr = pdc.get(placedBlocksKey, PersistentDataType.INTEGER_ARRAY);
        if (arr == null) {
            pdc.set(placedBlocksKey, PersistentDataType.INTEGER_ARRAY, new int[]{packed});
            return;
        }
        for (int v : arr) {
            if (v == packed) return;
        }
        if (arr.length >= MAX_PLACED_TRACK_PER_CHUNK) {
            int[] shifted = new int[arr.length];
            System.arraycopy(arr, 1, shifted, 0, arr.length - 1);
            shifted[arr.length - 1] = packed;
            pdc.set(placedBlocksKey, PersistentDataType.INTEGER_ARRAY, shifted);
        } else {
            int[] next = new int[arr.length + 1];
            System.arraycopy(arr, 0, next, 0, arr.length);
            next[arr.length] = packed;
            pdc.set(placedBlocksKey, PersistentDataType.INTEGER_ARRAY, next);
        }
    }

    private boolean isPlayerPlaced(Block b) {
        PersistentDataContainer pdc = b.getChunk().getPersistentDataContainer();
        int[] arr = pdc.get(placedBlocksKey, PersistentDataType.INTEGER_ARRAY);
        if (arr == null || arr.length == 0) return false;
        int packed = packChunkCoord(b);
        for (int v : arr) {
            if (v == packed) return true;
        }
        return false;
    }

    private void unmarkPlayerPlaced(Block b) {
        PersistentDataContainer pdc = b.getChunk().getPersistentDataContainer();
        int[] arr = pdc.get(placedBlocksKey, PersistentDataType.INTEGER_ARRAY);
        if (arr == null || arr.length == 0) return;
        int packed = packChunkCoord(b);
        int idx = -1;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == packed) {
                idx = i;
                break;
            }
        }
        if (idx < 0) return;
        if (arr.length == 1) {
            pdc.remove(placedBlocksKey);
        } else {
            int[] next = new int[arr.length - 1];
            System.arraycopy(arr, 0, next, 0, idx);
            System.arraycopy(arr, idx + 1, next, idx, arr.length - idx - 1);
            pdc.set(placedBlocksKey, PersistentDataType.INTEGER_ARRAY, next);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        markPlayerPlaced(event.getBlockPlaced());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockGrow(BlockGrowEvent event) {
        unmarkPlayerPlaced(event.getBlock());
    }

    // =========================================================================
    // 아이템 · 티켓 · 강화 & 3슬롯 각인 동기화
    // =========================================================================

    private ItemStack createForgeTicket(int amount) {
        ItemStack stack = new ItemStack(Material.PAPER, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plainBold("대장간 각인 뽑기권", NamedTextColor.GOLD));
            meta.lore(List.of(
                    plain("대장장이 NPC의 각인 뽑기를", NamedTextColor.GRAY),
                    plain("1회 무료로 사용할 수 있는 티켓입니다!", NamedTextColor.YELLOW),
                    Component.empty(),
                    plain("획득처: 낚시 보물 / 던전 / 목장 교환소", NamedTextColor.DARK_GRAY)
            ));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(forgeTicketKey, PersistentDataType.BYTE, (byte) 1);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack createProtectTicket(int amount) {
        ItemStack stack = new ItemStack(Material.AMETHYST_SHARD, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plainBold("강화 하락 방지권", NamedTextColor.LIGHT_PURPLE));
            meta.lore(List.of(
                    plain("+5 ~ +10 강화 시도 시 1장을 소모하여", NamedTextColor.GRAY),
                    plain("실패로 인한 강화 단계 하락을 100% 막습니다!", NamedTextColor.AQUA),
                    Component.empty(),
                    plain("구매가: " + formatMoney(protectTicketPrice) + " (+7부터 무조건 이득!)", NamedTextColor.YELLOW)
            ));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(protectTicketKey, PersistentDataType.BYTE, (byte) 1);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack createLegendaryRandomTicket(int amount) {
        ItemStack stack = new ItemStack(Material.GOLD_INGOT, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plainBold("★ 전설 각인 랜덤권 ★", NamedTextColor.GOLD));
            meta.lore(List.of(
                    plain("대장장이 NPC의 [특수 랜덤권] 메뉴에서 사용하여", NamedTextColor.GRAY),
                    plain("선택한 장비의 전설 등급 각인 1종을 즉시 추첨합니다!", NamedTextColor.YELLOW),
                    Component.empty(),
                    plain("※ 1~3번 해금 슬롯 적용 (기존 각인 유지 선택 가능)", NamedTextColor.DARK_GRAY)
            ));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(legendaryTicketKey, PersistentDataType.BYTE, (byte) 1);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack createMythicRandomTicket(int amount) {
        ItemStack stack = new ItemStack(Material.NETHER_STAR, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plainBold("✦ 신화 각인 랜덤권 ✦", NamedTextColor.RED));
            meta.lore(List.of(
                    plain("대장장이 NPC의 [특수 랜덤권] 메뉴에서 사용하여", NamedTextColor.GRAY),
                    plain("신화 등급 각인 1종을 영구 신화 도감에 해금합니다!", NamedTextColor.RED),
                    plain("이미 보유한 신화 중복 시 [신화 파편 +1] 자동 지급!", NamedTextColor.GOLD),
                    Component.empty(),
                    plain("※ 장비 선택 시 해당 장비 신화 풀 우선 추첨 (3번 슬롯 전용)", NamedTextColor.DARK_GRAY)
            ));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(mythicTicketKey, PersistentDataType.BYTE, (byte) 1);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private boolean isTicket(ItemStack stack, NamespacedKey key) {
        if (stack == null || stack.getType().isAir() || !stack.hasItemMeta()) return false;
        Byte marker = stack.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    private int countTickets(Player player, NamespacedKey key) {
        int total = 0;
        for (ItemStack slot : player.getInventory().getStorageContents()) {
            if (isTicket(slot, key)) total += slot.getAmount();
        }
        return total;
    }

    private boolean consumeTicket(Player player, NamespacedKey key, int amount) {
        if (countTickets(player, key) < amount) return false;
        ItemStack[] storage = player.getInventory().getStorageContents();
        int remain = amount;
        for (int i = 0; i < storage.length && remain > 0; i++) {
            ItemStack slot = storage[i];
            if (isTicket(slot, key)) {
                int take = Math.min(remain, slot.getAmount());
                if (take >= slot.getAmount()) storage[i] = null;
                else slot.setAmount(slot.getAmount() - take);
                remain -= take;
            }
        }
        player.getInventory().setStorageContents(storage);
        return remain == 0;
    }

    private EquipSub getEquipSub(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        Material m = item.getType();
        String name = m.name();
        if (m == Material.FISHING_ROD) return EquipSub.ROD;
        if (name.endsWith("_PICKAXE")) return EquipSub.PICKAXE;
        if (name.endsWith("_AXE")) return EquipSub.AXE;
        if (name.endsWith("_SHOVEL")) return EquipSub.SHOVEL;
        if (name.endsWith("_HOE")) return EquipSub.HOE;
        if (name.endsWith("_SWORD") || m == Material.TRIDENT || m == Material.MACE) return EquipSub.MELEE;
        if (m == Material.BOW || m == Material.CROSSBOW) return EquipSub.RANGED;
        if (name.endsWith("_HELMET")) return EquipSub.HELMET;
        if (name.endsWith("_CHESTPLATE")) return EquipSub.CHESTPLATE;
        if (name.endsWith("_LEGGINGS")) return EquipSub.LEGGINGS;
        if (name.endsWith("_BOOTS")) return EquipSub.BOOTS;
        return null;
    }

    private boolean isForgedItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        Byte m = item.getItemMeta().getPersistentDataContainer().get(forgeManagedKey, PersistentDataType.BYTE);
        if (m != null && m == (byte) 1) return true;
        return getEnhanceLevel(item) > 0 || getImprint(item, 1) != null || getImprint(item, 2) != null || getImprint(item, 3) != null;
    }

    private boolean isDeathProtected(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        return getEnhanceLevel(item) >= 1
                || getImprint(item, 1) != null
                || getImprint(item, 2) != null
                || getImprint(item, 3) != null;
    }

    private int getEnhanceLevel(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        Integer lvl = item.getItemMeta().getPersistentDataContainer().get(enhanceLevelKey, PersistentDataType.INTEGER);
        return lvl != null ? Math.max(0, Math.min(10, lvl)) : 0;
    }

    private Imprint getImprint(ItemStack item, int slot) {
        if (item == null || !item.hasItemMeta()) return null;
        NamespacedKey key = switch (slot) {
            case 2 -> imprint2Key;
            case 3 -> imprint3Key;
            default -> imprint1Key;
        };
        return Imprint.fromName(item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING));
    }

    private boolean isSlotUnlocked(ItemStack item, int slot) {
        if (slot <= 1) return true;
        int lvl = getEnhanceLevel(item);
        if (slot == 2) return lvl >= 4;
        return lvl >= 7;
    }

    private boolean hasImprint(ItemStack item, Imprint target) {
        if (item == null || target == null || !item.hasItemMeta()) return false;
        int lvl = getEnhanceLevel(item);
        if (getImprint(item, 1) == target && !target.isMythic()) return true;
        if (lvl >= 4 && getImprint(item, 2) == target && !target.isMythic()) return true;
        return lvl >= 7 && getImprint(item, 3) == target;
    }

    private Imprint getActiveImprint(ItemStack item, int slot) {
        if (item == null || !isSlotUnlocked(item, slot)) return null;
        Imprint imp = getImprint(item, slot);
        if (imp != null && imp.isMythic() && slot != 3) return null;
        return imp;
    }

    private int getIntPdc(ItemStack item, NamespacedKey key, int fallback) {
        if (item == null || !item.hasItemMeta()) return fallback;
        Integer v = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        return v != null ? v : fallback;
    }

    private String getStringPdc(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    private void setIntPdc(ItemStack item, NamespacedKey key, int value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, value);
        item.setItemMeta(meta);
    }

    private String ensureForgeUid(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return "";
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        String uid = pdc.get(forgeUidKey, PersistentDataType.STRING);
        if (uid == null || uid.isBlank()) {
            uid = UUID.randomUUID().toString();
            pdc.set(forgeUidKey, PersistentDataType.STRING, uid);
            item.setItemMeta(meta);
        }
        return uid;
    }

    private boolean isImprintBlockedOnSlot(ItemStack item, int targetSlot, Imprint candidate) {
        if (candidate == null) return false;
        // 신화 등급은 오직 3번 슬롯 전용! (장비당 최대 1개)
        if (candidate.isMythic() && targetSlot != 3) return true;
        for (int s = 1; s <= 3; s++) {
            if (s == targetSlot) continue;
            Imprint other = getImprint(item, s);
            if (other == null) continue;
            if (other == candidate) return true;
            if (candidate.isMythic() && other.isMythic()) return true;
            if (candidate.family != null && candidate.family.equals(other.family)) return true;
            if (isConflictingFamilies(candidate.family, other.family)) return true;
        }
        return false;
    }

    private boolean isConflictingFamilies(String f1, String f2) {
        if (f1 == null || f2 == null) return false;
        return (f1.equals("SILK") && f2.equals("FORTUNE")) || (f1.equals("FORTUNE") && f2.equals("SILK"));
    }

    private void applyEnhancementsToItem(ItemStack item, int level, Imprint imp1, Imprint imp2, Imprint imp3) {
        EquipSub sub = getEquipSub(item);
        if (sub == null) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        int safeLvl = Math.max(0, Math.min(10, level));

        for (Enchantment e : new ArrayList<>(meta.getEnchants().keySet())) {
            meta.removeEnchant(e);
        }

        Material mat = item.getType();
        if (safeLvl > 0) {
            int unbreak = (safeLvl >= 6) ? 3 : (safeLvl >= 3 ? 2 : 1);
            meta.addEnchant(Enchantment.UNBREAKING, unbreak, true);
            // +4 수선 확정 보상!
            if (safeLvl >= 4) {
                meta.addEnchant(Enchantment.MENDING, 1, true);
            }

            switch (sub.category) {
                case TOOL -> {
                    // 효율: +1~+5 -> 1~5, +6 -> 6, +7~+10 -> 7 고정
                    int eff = switch (safeLvl) {
                        case 1 -> 1;
                        case 2 -> 2;
                        case 3 -> 3;
                        case 4 -> 4;
                        case 5 -> 5;
                        case 6 -> 6;
                        default -> 7;
                    };
                    meta.addEnchant(Enchantment.EFFICIENCY, eff, true);
                }
                case WEAPON -> {
                    if (mat == Material.BOW) {
                        int pwr = Math.min(5, safeLvl); // 힘 V 상한
                        meta.addEnchant(Enchantment.POWER, pwr, true);
                        if (safeLvl >= 4) meta.addEnchant(Enchantment.INFINITY, 1, true);
                    } else if (mat == Material.CROSSBOW) {
                        meta.addEnchant(Enchantment.PIERCING, Math.min(4, safeLvl), true);
                        if (safeLvl >= 4) meta.addEnchant(Enchantment.QUICK_CHARGE, safeLvl >= 8 ? 3 : 2, true);
                    } else if (mat == Material.TRIDENT) {
                        // 삼지창(창): 찌르기 V + 충성 III (관통 연격 + 투척 전천후)
                        meta.addEnchant(Enchantment.IMPALING, Math.min(5, safeLvl), true);
                        if (safeLvl >= 4) meta.addEnchant(Enchantment.LOYALTY, 3, true);
                    } else if (mat == Material.MACE) {
                        // 철퇴: 육중 IV 상한 + 돌파 I~III (날카로움·공속 대신 방어 관통 중무기)
                        int density = switch (safeLvl) {
                            case 1 -> 1;
                            case 2 -> 2;
                            case 3, 4 -> 3;
                            default -> 4;
                        };
                        meta.addEnchant(Enchantment.DENSITY, density, true);
                        if (safeLvl >= 6) {
                            int breach = (safeLvl >= 10) ? 3 : (safeLvl >= 8 ? 2 : 1);
                            meta.addEnchant(Enchantment.BREACH, breach, true);
                        }
                    } else {
                        // 검: 날카로움 V 상한 + 휩쓸기 II
                        int sharp = Math.min(5, safeLvl);
                        meta.addEnchant(Enchantment.SHARPNESS, sharp, true);
                        if (safeLvl >= 4 && mat.name().endsWith("_SWORD")) {
                            meta.addEnchant(Enchantment.SWEEPING_EDGE, 2, true);
                        }
                    }
                }
                case ARMOR -> {
                    int prot = switch (safeLvl) {
                        case 1 -> 1;
                        case 2 -> 2;
                        case 3 -> 3;
                        case 4, 5, 6 -> 4;
                        case 7 -> 5;
                        case 8 -> 6;
                        case 9 -> 7;
                        default -> 8;
                    };
                    meta.addEnchant(Enchantment.PROTECTION, prot, true);
                }
                case ROD -> {
                    // Lure III 상한 (MegaFish 폭주 방지!)
                    meta.addEnchant(Enchantment.LURE, Math.min(3, safeLvl), true);
                }
            }
        }

        // 각인 인챈트 반영 (해금된 활성 슬롯만 반영; 하락 시 데이터는 보존되나 효과는 일시 잠금!)
        Imprint active1 = (imp1 != null && !imp1.isMythic()) ? imp1 : null;
        Imprint active2 = (safeLvl >= 4 && imp2 != null && !imp2.isMythic()) ? imp2 : null;
        Imprint active3 = (safeLvl >= 7) ? imp3 : null;
        Imprint[] activeImprints = {active1, active2, active3};
        for (Imprint imp : activeImprints) {
            applyImprintVanillaEnchant(meta, sub, imp);
        }

        // PDC 저장 (데이터는 하락해도 100% 보존!)
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(forgeManagedKey, PersistentDataType.BYTE, (byte) 1);
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, safeLvl);
        setOrRemoveImprint(pdc, imprint1Key, imp1);
        setOrRemoveImprint(pdc, imprint2Key, imp2);
        setOrRemoveImprint(pdc, imprint3Key, imp3);

        // +7 ~ +10 4단계 자동 진화 item_model 스킨 훅 적용 (개별 ON/OFF 반영)
        boolean skinDisabled = pdc.getOrDefault(skinDisabledKey, PersistentDataType.BYTE, (byte) 0) == (byte) 1;
        skinHelper.applySkinToMeta(meta, sub, mat, safeLvl, skinDisabled);

        // MegaFish 연동 낚싯대 수치 (전설↔신화 상충 계열 반영!)
        if (sub == EquipSub.ROD) {
            double bigBonus = switch (safeLvl) {
                case 5 -> 0.005;
                case 6 -> 0.010;
                case 7 -> 0.012;
                case 8 -> 0.015;
                case 9 -> 0.020;
                case 10 -> 0.025;
                default -> 0.0;
            };
            double rareBonus = 0.0;
            double legMult = 1.0;
            double twinChance = (safeLvl >= 10) ? 0.15 : 0.0;

            for (Imprint imp : activeImprints) {
                if (imp == null) continue;
                switch (imp) {
                    case ROD_ANTI_JUNK -> rareBonus += 0.005;
                    case ROD_LUCK_1 -> rareBonus += 0.005;
                    case ROD_LUCK_2 -> bigBonus += 0.010;
                    case ROD_BIG_SENSE -> {
                        bigBonus += 0.015;
                        rareBonus += 0.008;
                    }
                    case ROD_LUCK_3 -> rareBonus += 0.010;
                    case ROD_LEGEND_2X -> legMult = Math.max(legMult, 2.0);
                    case ROD_TWIN_HOOK -> twinChance += 0.04;
                    case ROD_MYTH_POSEIDON -> {
                        legMult = Math.max(legMult, 2.5);
                        rareBonus += 0.015;
                    }
                    case ROD_MYTH_LEVIATHAN_NET -> {
                        twinChance += 0.10;
                        bigBonus += 0.015;
                    }
                    default -> {
                    }
                }
            }
            pdc.set(rodBigBonusKey, PersistentDataType.DOUBLE, bigBonus);
            pdc.set(rodRareBonusKey, PersistentDataType.DOUBLE, rareBonus);
            pdc.set(rodLegendaryMultKey, PersistentDataType.DOUBLE, legMult);
            pdc.set(rodTwinChanceKey, PersistentDataType.DOUBLE, Math.min(0.45, twinChance));
        }

        meta.setEnchantmentGlintOverride(safeLvl > 0 || imp1 != null || imp2 != null || imp3 != null);

        int artisan = pdc.getOrDefault(artisanPityKey, PersistentDataType.INTEGER, 0);
        int statCount = pdc.getOrDefault(statCountKey, PersistentDataType.INTEGER, 0);
        String growthTitle = resolveGrowthTitle(statCount);

        List<Component> lore = new ArrayList<>();
        lore.add(plain("━━━ 대장간 장비 정보 ━━━", NamedTextColor.DARK_GRAY));
        if (!growthTitle.isEmpty()) {
            lore.add(plain("칭호: ", NamedTextColor.GRAY).append(plainBold("[" + growthTitle + "]", NamedTextColor.GOLD))
                    .append(plain(" (누적 " + formatNumber(statCount) + "회)", NamedTextColor.DARK_GRAY)));
        } else if (statCount > 0) {
            lore.add(plain("성장 기록: " + formatNumber(statCount) + "회", NamedTextColor.DARK_GRAY));
        }

        NamedTextColor lvlColor = safeLvl >= 10 ? NamedTextColor.GOLD
                : (safeLvl >= 7 ? NamedTextColor.LIGHT_PURPLE : (safeLvl >= 4 ? NamedTextColor.AQUA : NamedTextColor.GREEN));
        lore.add(plain("강화 단계: ", NamedTextColor.GRAY).append(plainBold("+" + safeLvl, lvlColor)));

        LevelRule nextRule = (safeLvl < 10) ? levelRules.get(safeLvl + 1) : null;
        if (nextRule != null && nextRule.pityLimit > 0 && artisan > 0) {
            lore.add(plain("장인의 기운: " + artisan + " / " + nextRule.pityLimit, NamedTextColor.GOLD));
        }

        String traits = describeLevelTraits(sub, mat, safeLvl);
        if (!traits.isEmpty()) {
            lore.add(plain("강화 효과: ", NamedTextColor.GRAY).append(plain(traits, NamedTextColor.YELLOW)));
        }

        lore.add(Component.empty());
        lore.add(formatImprintLine(1, imp1, true));
        lore.add(formatImprintLine(2, imp2, safeLvl >= 4));
        lore.add(formatImprintLine(3, imp3, safeLvl >= 7));

        if (safeLvl >= 7 && skinHelper.supportsSkin(sub)) {
            lore.add(plain("◆ 외형 스킨: ", NamedTextColor.GRAY)
                    .append(plain(skinHelper.describeSkinStage(safeLvl) + (skinDisabled ? " [OFF]" : " [ON]"),
                            skinDisabled ? NamedTextColor.DARK_GRAY : NamedTextColor.AQUA)));
        }
        if (safeLvl >= 1 || imp1 != null || imp2 != null || imp3 != null) {
            lore.add(Component.empty());
            lore.add(plain("◆ 사망 보존 (강화·각인 보호)", NamedTextColor.GREEN));
        }
        meta.lore(lore);
        item.setItemMeta(meta);
    }

    private void setOrRemoveImprint(PersistentDataContainer pdc, NamespacedKey key, Imprint imp) {
        if (imp != null) pdc.set(key, PersistentDataType.STRING, imp.name());
        else pdc.remove(key);
    }

    private void applyImprintVanillaEnchant(ItemMeta meta, EquipSub sub, Imprint imp) {
        if (imp == null) return;
        switch (imp) {
            case PICK_FORTUNE_1, AXE_FORTUNE_1, SHOV_FORTUNE_1 -> meta.addEnchant(Enchantment.FORTUNE, 1, true);
            case PICK_FORTUNE_2, SHOV_FORTUNE_2 -> meta.addEnchant(Enchantment.FORTUNE, 2, true);
            case PICK_FORTUNE_3, SHOV_FORTUNE_3 -> meta.addEnchant(Enchantment.FORTUNE, 3, true);
            case PICK_SILK, AXE_SILK, SHOV_SILK, HOE_SILK -> meta.addEnchant(Enchantment.SILK_TOUCH, 1, true);
            // 괭이 행운(HOE_FORTUNE_1/2/3)은 당근/감자 폭주 방지를 위해 직접 계산 (바닐라 FORTUNE 미부착!)
            case MELEE_KNOCKBACK -> meta.addEnchant(Enchantment.KNOCKBACK, 1, true);
            case RNG_PUNCH -> {
                if (sub == EquipSub.RANGED && !meta.hasEnchant(Enchantment.PIERCING)) {
                    meta.addEnchant(Enchantment.PUNCH, 1, true);
                }
            }
            case MELEE_FIRE -> meta.addEnchant(Enchantment.FIRE_ASPECT, 1, true);
            case RNG_FLAME -> {
                if (sub == EquipSub.RANGED) meta.addEnchant(Enchantment.FLAME, 1, true);
            }
            // 약탈은 가축 I 상한을 정확히 보장하기 위해 바닐라 I만 부여하고 몬스터만 II/III 추가 드롭!
            case MELEE_LOOTING_1, MELEE_LOOTING_2, MELEE_LOOTING_3 -> meta.addEnchant(Enchantment.LOOTING, 1, true);
            case HELM_THORNS, CHEST_THORNS, LEG_THORNS, BOOT_THORNS -> meta.addEnchant(Enchantment.THORNS, 1, true);
            case HELM_BLAST, CHEST_BLAST, LEG_BLAST, BOOT_BLAST -> meta.addEnchant(Enchantment.BLAST_PROTECTION, 1, true);
            case HELM_FIRE_PROT -> meta.addEnchant(Enchantment.FIRE_PROTECTION, 1, true);
            case CHEST_FIRE_PROT, LEG_FIRE_PROT -> meta.addEnchant(Enchantment.FIRE_PROTECTION, 2, true);
            case CHEST_PROJ, LEG_PROJ -> meta.addEnchant(Enchantment.PROJECTILE_PROTECTION, 1, true);
            case HELM_RESP_1 -> meta.addEnchant(Enchantment.RESPIRATION, 1, true);
            case HELM_RESP_2 -> meta.addEnchant(Enchantment.RESPIRATION, 2, true);
            case HELM_RESP_3 -> meta.addEnchant(Enchantment.RESPIRATION, 3, true);
            case HELM_AQUA -> meta.addEnchant(Enchantment.AQUA_AFFINITY, 1, true);
            case LEG_SWIFT_SNEAK -> meta.addEnchant(Enchantment.SWIFT_SNEAK, 2, true);
            case LEG_SWIFT_SNEAK_3, LEG_MYTH_ZEPHYR -> meta.addEnchant(Enchantment.SWIFT_SNEAK, 3, true);
            case BOOT_SOUL_SPEED -> meta.addEnchant(Enchantment.SOUL_SPEED, 1, true);
            case BOOT_FEATHER_1 -> meta.addEnchant(Enchantment.FEATHER_FALLING, 1, true);
            case BOOT_FEATHER_2 -> meta.addEnchant(Enchantment.FEATHER_FALLING, 2, true);
            case BOOT_FEATHER_3 -> meta.addEnchant(Enchantment.FEATHER_FALLING, 3, true);
            case BOOT_FEATHER_4 -> meta.addEnchant(Enchantment.FEATHER_FALLING, 4, true);
            case BOOT_DEPTH_1 -> meta.addEnchant(Enchantment.DEPTH_STRIDER, 2, true);
            case BOOT_MYTH_GLACIER_LORD -> meta.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
            case HELM_MYTH_SOVEREIGN -> {
                meta.addEnchant(Enchantment.RESPIRATION, 3, true);
                meta.addEnchant(Enchantment.AQUA_AFFINITY, 1, true);
            }
            case ROD_LUCK_1 -> meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
            case ROD_LUCK_2 -> meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 2, true);
            case ROD_LUCK_3 -> meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 3, true);
            default -> {
            }
        }
    }

    private Component formatImprintLine(int slot, Imprint imp, boolean unlocked) {
        if (!unlocked) {
            int req = (slot == 2) ? 4 : 7;
            if (imp != null) {
                return plain("각인 " + slot + ": ", NamedTextColor.GRAY)
                        .append(plain("[비활성 · +" + req + " 복구 시 재활성] ", NamedTextColor.DARK_RED))
                        .append(plain("[" + imp.rarity.label + "] " + imp.label, NamedTextColor.DARK_GRAY));
            }
            return plain("각인 " + slot + ": ", NamedTextColor.GRAY)
                    .append(plain("잠김 (+" + req + " 강화 시 자동 해금" + (slot == 3 ? " · 신화 전용" : "") + ")", NamedTextColor.DARK_GRAY));
        }
        if (imp == null) {
            return plain("각인 " + slot + ": ", NamedTextColor.GRAY)
                    .append(plain("비어 있음" + (slot == 3 ? " (신화 장착 가능)" : ""), NamedTextColor.DARK_GRAY));
        }
        return plain("각인 " + slot + ": ", NamedTextColor.GRAY)
                .append(plainBold("[" + imp.rarity.label + "] " + imp.label, imp.rarity.color))
                .append(plain(" (" + imp.desc + ")", NamedTextColor.WHITE));
    }

    private String describeLevelTraits(EquipSub sub, Material mat, int lvl) {
        if (lvl <= 0) return "";
        return switch (sub) {
            case PICKAXE -> {
                if (lvl >= 10) yield "지각 붕괴(20초 3×3) · 성급함II·신속·야간투시 · 기본 2×2 · 광물제련";
                if (lvl == 9) yield "대지의 공명(15초 3×3) · 성급함II·신속·야간투시 · 수리50%할인";
                if (lvl == 8) yield "광맥의 각성(10초 3×3) · 성급함I·신속·야간투시 · 기본 2×2";
                if (lvl == 7) yield "성급함I·신속·야간투시 · 기본 2×2 · 광물제련 · 3슬롯";
                if (lvl >= 6) yield "평상시 2×2 채광 · 광물제련 · 자석 · 수선";
                if (lvl >= 5) yield "광물 전용 자동제련 · 자석 · 수선";
                if (lvl >= 4) yield "자석 손길 · 수선 · 2슬롯";
                yield "기본 효율·내구성 증가";
            }
            case AXE -> {
                if (lvl >= 10) yield "32칸 벌목 · 강타+28% · 치명25%(1.5x) · 흡혈6% · 3타 폭발";
                if (lvl == 9) yield "16칸 벌목 · 강타+22% · 치명20%(1.45x) · 흡혈5% · 3타 낙뢰";
                if (lvl == 8) yield "16칸 벌목 · 강타+18% · 치명16%(1.35x) · 흡혈4% · 3타 화염";
                if (lvl == 7) yield "16칸 벌목 · 강타+14% · 치명13%(1.3x) · 흡혈3% · 3슬롯";
                if (lvl >= 6) yield "16칸 벌목 · 강타+10% · 치명10%(1.25x) · 흡혈3% · 수선";
                if (lvl >= 4) yield "자석 손길 · 수선 · 2슬롯";
                yield "기본 효율·내구성 증가";
            }
            case SHOVEL -> {
                if (lvl >= 10) yield "3×3 굴착 · 수리50%할인 · 자석 · 수선";
                if (lvl == 9) yield "2×2 굴착 · 수리50%할인 · 자석 · 수선";
                if (lvl >= 6) yield "2×2 굴착 · 자석 · 수선";
                if (lvl >= 4) yield "자석 손길 · 수선 · 2슬롯";
                yield "기본 효율·내구성 증가";
            }
            case HOE -> {
                if (lvl >= 10) yield "5×5 자동수확·재파종 · 수리50%할인 · 자석 · 수선";
                if (lvl == 9) yield "3×3 자동수확·재파종 · 수리50%할인 · 자석 · 수선";
                if (lvl >= 8) yield "3×3 자동수확·재파종 · 자석 · 수선";
                if (lvl >= 6) yield "1×1 자동수확·재파종 · 자석 · 수선";
                if (lvl >= 4) yield "자석 손길 · 수선 · 2슬롯";
                yield "기본 효율·내구성 증가";
            }
            case MELEE -> {
                if (mat == Material.MACE) {
                    if (lvl >= 10) yield "육중IV·돌파III · 충격파 감속 · 치명20%(1.4x) · 3타 뇌화";
                    if (lvl == 9) yield "육중IV·돌파II · 충격파 감속 · 치명16%(1.35x) · 3타 낙뢰";
                    if (lvl == 8) yield "육중IV·돌파II · 충격파 감속 · 치명12%(1.3x) · 3타 화염";
                    if (lvl == 7) yield "육중IV·돌파I · 충격파 감속 · 치명10%(1.25x) · 3슬롯";
                    if (lvl == 6) yield "육중IV·돌파I · 충격파 감속 · 치명8%(1.2x) · 수선";
                    if (lvl >= 4) yield "육중III~IV · 수선 · 2슬롯";
                    yield "기본 육중·내구성 증가";
                }
                if (mat == Material.TRIDENT) {
                    if (lvl >= 10) yield "찌르기V·충성III · 관통+35% · 치명32%(1.4x) · 공속+15% · 3타 뇌화";
                    if (lvl == 9) yield "찌르기V·충성III · 관통+28% · 치명26%(1.35x) · 공속+12% · 3타 낙뢰";
                    if (lvl == 8) yield "찌르기V·충성III · 관통+22% · 치명22%(1.3x) · 공속+10% · 3타 화염";
                    if (lvl == 7) yield "찌르기V·충성III · 관통+16% · 치명18%(1.25x) · 공속+8% · 3슬롯";
                    if (lvl == 6) yield "찌르기V·충성III · 관통+12% · 치명15%(1.2x) · 공속+5% · 수선";
                    if (lvl >= 4) yield "찌르기IV~V · 충성III · 수선 · 2슬롯";
                    yield "기본 찌르기·내구성 증가";
                }
                // 검: 빠른 연타 + 흡혈 유지력 + 3타 폭발
                if (lvl >= 10) yield "3타 뇌화 폭발 · 치명35%(1.35x) · 흡혈8% · 공속+25%";
                if (lvl == 9) yield "3타 낙뢰 참격 · 치명30%(1.3x) · 흡혈6% · 공속+20%";
                if (lvl == 8) yield "3타 화염 참격 · 치명24%(1.25x) · 흡혈6% · 공속+15%";
                if (lvl == 7) yield "치명18%(1.2x) · 흡혈4% · 공속+10% · 3슬롯";
                if (lvl == 6) yield "치명12%(1.15x) · 흡혈4% · 공속+5% · 수선";
                if (lvl >= 4) yield "범위 베기(휩쓸기II) · 수선 · 2슬롯";
                yield "기본 공격력·내구성 증가";
            }
            case RANGED -> {
                if (lvl >= 10) yield "3타 뇌화 폭발 · 치명40%(1.45x) · 탄속+30% · 명중 신속II";
                if (lvl == 9) yield "3타 낙뢰 강타 · 치명34%(1.4x) · 탄속+24% · 명중 신속I";
                if (lvl == 8) yield "3타 화염 폭발 · 치명28%(1.35x) · 탄속+18% · 명중 신속I";
                if (lvl == 7) yield "치명22%(1.3x) · 탄속+12% · 명중 신속I · 3슬롯";
                if (lvl == 6) yield "치명15%(1.2x) · 탄속+8% · 명중 신속I · 수선";
                if (lvl >= 4) yield (mat == Material.BOW ? "무한 화살" : "빠른 장전II") + " · 수선 · 2슬롯";
                yield (mat == Material.BOW ? "기본 힘" : "기본 관통") + "·내구성 증가";
            }
            case HELMET, CHESTPLATE, LEGGINGS, BOOTS -> {
                if (lvl >= 10) yield "이속+10% · 체력+1칸 · 수리50%할인 · 내구경감 · 수선";
                if (lvl == 9) yield "수리50%할인 · 내구경감 · 이속+5% · 체력+1칸";
                if (lvl >= 6) yield "이속+5% · 체력+1칸(풀셋) · 낙하감쇠 · 수선";
                if (lvl >= 5) yield "이속+5%(풀셋) · 낙하감쇠 · 수선";
                if (lvl >= 4) yield "낙하 감쇠 기초 · 수선 · 2슬롯";
                yield "기본 보호·내구성 증가";
            }
            case ROD -> {
                if (lvl >= 10) yield "쌍낚시 15% · 대물+2.5% · 수리50%할인 · 미끼III · 수선";
                if (lvl == 9) yield "대물+2.0% · 수리50%할인 · 미끼III · 수선";
                if (lvl >= 8) yield "대물+1.5% · 미끼III · 수선";
                if (lvl >= 7) yield "대물+1.2% · 3슬롯 · 수선";
                if (lvl >= 6) yield "대물+1.0% · 미끼III · 수선";
                if (lvl >= 5) yield "대물+0.5% · 미끼III · 수선";
                if (lvl >= 4) yield "입질가속(미끼III) · 수선 · 2슬롯";
                yield "기본 미끼(최대III)·내구성 증가";
            }
        };
    }

    // =========================================================================
    // 애착 장비 성장 카운터 (성능 변화 0% · 칭호 + 1회성 선물만!)
    // =========================================================================

    private String resolveGrowthTitle(int count) {
        if (count >= 10_000) return "전설의";
        if (count >= 2_000) return "장인의";
        if (count >= 500) return "숙련의";
        return "";
    }

    private void incrementGrowthStat(Player player, ItemStack item) {
        if (!isForgedItem(item)) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        int count = pdc.getOrDefault(statCountKey, PersistentDataType.INTEGER, 0) + 1;
        int claimed = pdc.getOrDefault(statClaimedKey, PersistentDataType.INTEGER, 0);
        pdc.set(statCountKey, PersistentDataType.INTEGER, count);

        boolean milestone = false;
        if (count >= 500 && (claimed & 1) == 0) {
            claimed |= 1;
            milestone = true;
            giveRewardItem(player, createForgeTicket(1));
            player.sendMessage(Component.text("[성장 달성!] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .append(plain("500회 달성! [숙련의] 칭호 + 각인 뽑기권 1장을 획득했습니다!", NamedTextColor.GREEN)));
        }
        if (count >= 2_000 && (claimed & 2) == 0) {
            claimed |= 2;
            milestone = true;
            giveRewardItem(player, createProtectTicket(1));
            player.sendMessage(Component.text("[성장 달성!] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .append(plain("2,000회 달성! [장인의] 칭호 + 하락 방지권 1장을 획득했습니다!", NamedTextColor.GREEN)));
        }
        if (count >= 10_000 && (claimed & 4) == 0) {
            claimed |= 4;
            milestone = true;
            giveRewardItem(player, createForgeTicket(2));
            giveRewardItem(player, createProtectTicket(1));
            Bukkit.broadcast(Component.text("[애착 명품] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .append(plain(player.getName() + "님의 장비가 누적 10,000회 달성으로 [전설의] 칭호를 얻었습니다!", NamedTextColor.YELLOW)));
        }
        pdc.set(statClaimedKey, PersistentDataType.INTEGER, claimed);
        item.setItemMeta(meta);

        if (milestone) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.7f, 1.2f);
            applyEnhancementsToItem(item, getEnhanceLevel(item), getImprint(item, 1), getImprint(item, 2), getImprint(item, 3));
        }
    }

    // =========================================================================
    // 실전 효과: 채광 · 벌목 · 굴착 · 괭이 자동수확/재파종 · 복사 차단
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (activeAreaMiners.contains(uuid)) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        EquipSub sub = getEquipSub(tool);
        if (sub == null || sub.category != EquipCategory.TOOL || !isForgedItem(tool)) {
            unmarkPlayerPlaced(event.getBlock());
            return;
        }

        Block origin = event.getBlock();
        Material originType = origin.getType();
        int level = getEnhanceLevel(tool);
        boolean wasPlaced = isPlayerPlaced(origin);
        boolean isFever = sub == EquipSub.PICKAXE && isFeverActive(uuid);

        // 단일 블럭 처리 (드롭·제련·각인·성장·재파종)
        handleToolSingleBlockBreak(event, player, origin, tool, sub, level, wasPlaced, isFever);

        // 범위 채광 / 드릴 / 일괄 벌목 / 괭이 광역 수확 (Shift시 1x1 정밀!)
        if (!player.isSneaking()) {
            List<Block> targets = new ArrayList<>();
            BlockFace face = playerLastFace.getOrDefault(uuid, BlockFace.NORTH);

            if (sub == EquipSub.PICKAXE && originType.isSolid()) {
                if (isFever) {
                    targets.addAll(collectAreaBlocks(origin, face, 3, tool));
                } else if (level >= 6) {
                    targets.addAll(collectAreaBlocks(origin, face, 2, tool));
                }
                if (hasImprint(tool, Imprint.PICK_DRILL)) {
                    Block back = origin.getRelative(face.getOppositeFace());
                    if (canAreaBreak(back, originType.getHardness(), tool) && !targets.contains(back)) {
                        targets.add(back);
                    }
                }
            } else if (sub == EquipSub.AXE && isLogBlock(originType)) {
                if (level >= 6) {
                    int limit = (level >= 10 ? 32 : 16)
                            + (hasImprint(tool, Imprint.AXE_GIANT) ? 12 : 0)
                            + (hasImprint(tool, Imprint.AXE_MYTH_WORLD_TREE) ? 24 : 0);
                    targets.addAll(collectConnectedLogs(origin, limit));
                }
                if (hasImprint(tool, Imprint.AXE_LEAVES)) {
                    targets.addAll(collectNearbyLeaves(origin, 2));
                }
            } else if (sub == EquipSub.SHOVEL && level >= 6 && originType.isSolid()) {
                targets.addAll(collectAreaBlocks(origin, face, level >= 10 ? 3 : 2, tool));
            } else if (sub == EquipSub.HOE && level >= 8 && (isMatureCrop(origin) || originType == Material.PUMPKIN || originType == Material.MELON)) {
                int radius = (level >= 10) ? 2 : 1; // 5x5 / 3x3
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (dx == 0 && dz == 0) continue;
                        Block nb = origin.getRelative(dx, 0, dz);
                        if (isMatureCrop(nb) || nb.getType() == Material.PUMPKIN || nb.getType() == Material.MELON) {
                            targets.add(nb);
                        }
                    }
                }
            }

            if (!targets.isEmpty()) {
                activeAreaMiners.add(uuid);
                try {
                    for (Block b : targets) {
                        if (tool.getType().isAir()) break;
                        boolean subPlaced = isPlayerPlaced(b);
                        BlockBreakEvent subEv = new BlockBreakEvent(b, player);
                        Bukkit.getPluginManager().callEvent(subEv);
                        if (subEv.isCancelled()) continue;

                        if (subEv.isDropItems()) {
                            handleToolSingleBlockBreak(subEv, player, b, tool, sub, level, subPlaced, isFever);
                        }
                        if (subEv.isDropItems()) {
                            b.setType(Material.AIR);
                        } else {
                            // auto-harvest handles clearing/replanting
                            b.setType(Material.AIR);
                        }
                        if (!(sub == EquipSub.PICKAXE && isFever && level >= 10)) {
                            applyExtraToolDamage(player, tool);
                        }
                    }
                } finally {
                    activeAreaMiners.remove(uuid);
                }
            }
        }
    }

    private void handleToolSingleBlockBreak(BlockBreakEvent event, Player player, Block block, ItemStack tool,
                                            EquipSub sub, int level, boolean wasPlaced, boolean isFever) {
        Material m = block.getType();
        unmarkPlayerPlaced(block);
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        boolean hasMagnet = level >= 4;
        boolean hasSilk = hasImprint(tool, Imprint.PICK_SILK) || hasImprint(tool, Imprint.AXE_SILK)
                || hasImprint(tool, Imprint.SHOV_SILK) || hasImprint(tool, Imprint.HOE_SILK);
        boolean autoSmeltMineral = (sub == EquipSub.PICKAXE && level >= 5 && !hasSilk);
        boolean matureCrop = isMatureCrop(block);
        boolean isCropBlock = matureCrop || m == Material.PUMPKIN || m == Material.MELON || m == Material.SUGAR_CANE;
        boolean shouldReplantCrop = (sub == EquipSub.HOE && level >= 6 && matureCrop);

        // --- 경험치 · 유틸 각인 ---
        if (sub == EquipSub.PICKAXE) {
            if (hasImprint(tool, Imprint.PICK_EXP) && isOreBlock(m) && rng.nextDouble() < 0.40) {
                event.setExpToDrop(event.getExpToDrop() + 2);
            }
            if (hasImprint(tool, Imprint.PICK_OXYGEN) && player.isInWater()) {
                player.setRemainingAir(Math.min(player.getMaximumAir(), player.getRemainingAir() + 30));
            }
            if (hasImprint(tool, Imprint.PICK_SATING) && isOreBlock(m) && rng.nextDouble() < 0.12) {
                feedPlayer(player, 1, 1.0f);
            }
            if (hasImprint(tool, Imprint.PICK_DEEPSLATE) && m.name().contains("DEEPSLATE")) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 40, 0, true, false, true));
            }
            if (hasImprint(tool, Imprint.PICK_ORE_SENSE) && isOreBlock(m)) {
                int nearby = countNearbyOres(block, 4);
                if (nearby > 0) {
                    player.sendActionBar(plain("[광맥 탐지] 주변 숨은 광석 " + nearby + "개!", NamedTextColor.AQUA));
                }
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 80, 0, true, false, true));
            }
            if (!wasPlaced && isOreBlock(m)) incrementGrowthStat(player, tool);
            if (!wasPlaced && hasImprint(tool, Imprint.PICK_FOSSIL) && (m == Material.STONE || m == Material.DEEPSLATE)
                    && rng.nextDouble() < 0.0015) {
                dropBonusTreasure(player, block, rng, 0.03);
            }
            // 곡괭이 신화 [파쇄의 여진] & [태초의 성핵]
            if (isOreBlock(m) && hasImprint(tool, Imprint.PICK_MYTH_AFTERSHOCK) && rng.nextDouble() < 0.20) {
                triggerAftershockWave(player, block.getLocation().add(0.5, 0.5, 0.5));
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 60, 1, true, false, true));
            }
            if (!wasPlaced && isOreBlock(m) && hasImprint(tool, Imprint.PICK_MYTH_GAIA_CORE)) {
                int nearby = countNearbyOres(block, 6);
                if (nearby > 0) {
                    player.sendActionBar(plainBold("[태초의 성핵] 6칸 광맥 공명 · 희귀 광석 " + nearby + "개!", NamedTextColor.RED));
                }
                if (rng.nextDouble() < 0.004) {
                    dropBonusTreasure(player, block, rng, 0.08);
                }
            }
        } else if (sub == EquipSub.AXE) {
            if (hasImprint(tool, Imprint.AXE_EXP) && isLogBlock(m) && rng.nextDouble() < 0.40) {
                event.setExpToDrop(event.getExpToDrop() + 2);
            }
            if (hasImprint(tool, Imprint.AXE_SATING) && isLogBlock(m) && rng.nextDouble() < 0.10) {
                feedPlayer(player, 1, 1.0f);
            }
            if (hasImprint(tool, Imprint.AXE_MOMENTUM) && isLogBlock(m)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 80, 0, true, false, true));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 0, true, false, true));
            }
            if (hasImprint(tool, Imprint.AXE_MYTH_WORLD_TREE) && isLogBlock(m)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 80, 1, true, false, true));
            }
            if (isLogBlock(m) && hasImprint(tool, Imprint.AXE_REPLANT)) {
                scheduleSaplingReplant(player, block, m);
            }
            if (!wasPlaced && (m == Material.OAK_LOG || m == Material.DARK_OAK_LOG || m.name().endsWith("_LEAVES"))
                    && hasImprint(tool, Imprint.AXE_ORCHARD)) {
                double r = rng.nextDouble();
                if (r < 0.003) giveOrDrop(player, block, new ItemStack(Material.GOLDEN_APPLE), hasMagnet);
                else if (r < 0.053) giveOrDrop(player, block, new ItemStack(Material.APPLE), hasMagnet);
            }
            if (!wasPlaced && isLogBlock(m)) incrementGrowthStat(player, tool);
            if (!wasPlaced && isLogBlock(m) && hasImprint(tool, Imprint.AXE_AMBER) && rng.nextDouble() < 0.003) {
                if (rng.nextDouble() < 0.05) giveOrDrop(player, block, createForgeTicket(1), hasMagnet);
                else giveOrDrop(player, block, new ItemStack(Material.HONEYCOMB), hasMagnet);
                player.sendActionBar(plainBold("[호박석 발굴!] 희귀 보상 획득!", NamedTextColor.GOLD));
            }
        } else if (sub == EquipSub.SHOVEL) {
            if (hasImprint(tool, Imprint.SHOV_EXP) && rng.nextDouble() < 0.40 && isShovelTarget(m)) {
                event.setExpToDrop(event.getExpToDrop() + 2);
            }
            if (hasImprint(tool, Imprint.SHOV_SATING) && rng.nextDouble() < 0.08 && isShovelTarget(m)) {
                feedPlayer(player, 1, 1.0f);
            }
            if (hasImprint(tool, Imprint.SHOV_HASTE) && isShovelTarget(m)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 80, 0, true, false, true));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 0, true, false, true));
            }
            if (hasImprint(tool, Imprint.SHOV_MYTH_TERRAFORMER) && isShovelTarget(m)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 80, 1, true, false, true));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 0, true, false, true));
            }
            if (!wasPlaced && isShovelTarget(m)) incrementGrowthStat(player, tool);
            if (!wasPlaced && hasImprint(tool, Imprint.SHOV_RELIC) && isShovelTarget(m) && rng.nextDouble() < 0.0025) {
                dropBonusTreasure(player, block, rng, 0.04);
            }
            if (!wasPlaced && hasImprint(tool, Imprint.SHOV_MYTH_ANCIENT_STRATA) && isShovelTarget(m) && rng.nextDouble() < 0.005) {
                double r = rng.nextDouble();
                if (r < 0.08) giveOrDrop(player, block, createForgeTicket(1), hasMagnet);
                else if (r < 0.25) giveOrDrop(player, block, new ItemStack(Material.DIAMOND, 1), hasMagnet);
                else giveOrDrop(player, block, new ItemStack(Material.GOLD_INGOT, rng.nextInt(1, 3)), hasMagnet);
                player.sendActionBar(plainBold("[고대 문명의 유산!] 희귀 유물 발굴!", NamedTextColor.RED));
            }
        } else if (sub == EquipSub.HOE) {
            if (matureCrop) {
                if (hasImprint(tool, Imprint.HOE_EXP) && rng.nextDouble() < 0.40) {
                    event.setExpToDrop(event.getExpToDrop() + 2);
                }
                if (hasImprint(tool, Imprint.HOE_SATING) && rng.nextDouble() < 0.10) {
                    feedPlayer(player, 1, 1.0f);
                }
                if (hasImprint(tool, Imprint.HOE_MYTH_REAPER)) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, true));
                } else if (hasImprint(tool, Imprint.HOE_SPEED)) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false, true));
                }
                if (hasImprint(tool, Imprint.HOE_SPRING)) {
                    boostNearbyCrop(block, rng, 3, 1);
                }
                if (hasImprint(tool, Imprint.HOE_MYTH_EDEN_BLESSING)) {
                    boostNearbyCrop(block, rng, 5, 3);
                }
                if (hasImprint(tool, Imprint.HOE_GOLDEN_EAR) && rng.nextDouble() < 0.005) {
                    double r = rng.nextDouble();
                    if (r < 0.08) giveOrDrop(player, block, createForgeTicket(1), hasMagnet);
                    else if (r < 0.55) giveOrDrop(player, block, new ItemStack(Material.GOLDEN_CARROT), hasMagnet);
                    else giveOrDrop(player, block, new ItemStack(Material.BAKED_POTATO), hasMagnet);
                    player.sendActionBar(plainBold("[황금 이삭!] 깜짝 득템!", NamedTextColor.GOLD));
                }
                if (hasImprint(tool, Imprint.HOE_MYTH_GOLDEN_HARVEST) && rng.nextDouble() < 0.01) {
                    double r = rng.nextDouble();
                    if (r < 0.10) giveOrDrop(player, block, createForgeTicket(1), hasMagnet);
                    else if (r < 0.35) giveOrDrop(player, block, new ItemStack(Material.GOLDEN_APPLE), hasMagnet);
                    else giveOrDrop(player, block, new ItemStack(Material.GOLDEN_CARROT, 2), hasMagnet);
                    player.sendActionBar(plainBold("[황금 신전의 풍요!] 신화 수확 보상!", NamedTextColor.RED));
                }
                incrementGrowthStat(player, tool);
            }
        }

        // --- 드롭 계산 (광물 제련 / 유리 장인 / 석공 / 부싯돌 / 콘크리트 / 캡 4종 / 균형 행운 / 재파종) ---
        List<ItemStack> drops = new ArrayList<>(block.getDrops(tool, player));
        if (drops.isEmpty()) return;

        // 특수 치환
        List<ItemStack> processed = new ArrayList<>();
        for (ItemStack raw : drops) {
            ItemStack out = raw.clone();
            Material om = out.getType();
            if (sub == EquipSub.PICKAXE) {
                if (autoSmeltMineral) {
                    Material sm = mineralSmeltMap.get(om);
                    if (sm != null) out.setType(sm);
                }
                if (m == Material.STONE && !player.isSneaking() && hasImprint(tool, Imprint.PICK_STONE_SWITCH)
                        && !hasSilk && rng.nextDouble() < 0.20) {
                    Material[] sw = {Material.ANDESITE, Material.DIORITE, Material.GRANITE};
                    out.setType(sw[rng.nextInt(sw.length)]);
                }
            } else if (sub == EquipSub.SHOVEL) {
                if (m == Material.GRAVEL && !player.isSneaking() && hasImprint(tool, Imprint.SHOV_FLINT)) {
                    out.setType(Material.FLINT);
                } else if ((m == Material.SAND || m == Material.RED_SAND) && hasImprint(tool, Imprint.SHOV_GLASS) && !hasSilk) {
                    out.setType(Material.GLASS);
                } else if (m == Material.CLAY && hasImprint(tool, Imprint.SHOV_CLAY) && !hasSilk) {
                    out.setType(Material.BRICK);
                } else if (m.name().endsWith("_CONCRETE_POWDER") && hasImprint(tool, Imprint.SHOV_CONCRETE)) {
                    Material solid = Material.matchMaterial(m.name().replace("_CONCRETE_POWDER", "_CONCRETE"));
                    if (solid != null) out.setType(solid);
                }
            } else if (sub == EquipSub.HOE && matureCrop && hasImprint(tool, Imprint.HOE_SEED_BONEMEAL)
                    && (om == Material.WHEAT_SEEDS || om == Material.BEETROOT_SEEDS) && rng.nextDouble() < 0.25) {
                out.setType(Material.BONE_MEAL);
            }
            processed.add(out);
        }

        // 재파종 시 씨앗 1개 소모 (수확 전에 빼기)
        BlockData savedData = block.getBlockData().clone();
        Material cropSeed = seedForCrop(m);
        boolean replanted = false;
        if (shouldReplantCrop && cropSeed != null) {
            for (int i = 0; i < processed.size(); i++) {
                ItemStack s = processed.get(i);
                if (s.getType() == cropSeed && s.getAmount() > 0) {
                    if (s.getAmount() == 1) processed.remove(i);
                    else s.setAmount(s.getAmount() - 1);
                    replanted = true;
                    break;
                }
            }
            if (!replanted && removePlainItem(player, cropSeed, 1)) {
                replanted = true;
            }
        }

        // 균형 보너스 (초신성 피버 +45% 자연 광석 + 괭이 행운 10/20/30% + 빨간색 캡 4종!)
        if (!wasPlaced) {
            if (sub == EquipSub.PICKAXE && isOreBlock(m)) {
                if (isFever && Boolean.TRUE.equals(feverSupernovaMap.get(player.getUniqueId()))
                        && rng.nextDouble() < supernovaOreBonus) {
                    for (ItemStack s : processed) {
                        s.setAmount(Math.min(s.getMaxStackSize(), s.getAmount() + 1));
                    }
                }
                if (hasImprint(tool, Imprint.PICK_DOUBLE_ORE)) {
                    double cap = (m == Material.ANCIENT_DEBRIS) ? 0.02 : 0.05;
                    if (rng.nextDouble() < cap) {
                        doubleStackList(processed);
                        player.sendActionBar(plainBold("[황금 곡괭이!] 광석 2배!", NamedTextColor.GOLD));
                    }
                }
            } else if (sub == EquipSub.AXE && isLogBlock(m)) {
                double logDoubleChance = hasImprint(tool, Imprint.AXE_MYTH_WORLD_TREE) ? 0.15
                        : (hasImprint(tool, Imprint.AXE_DOUBLE_LOG) ? 0.10 : 0.0);
                if (logDoubleChance > 0.0 && rng.nextDouble() < logDoubleChance) {
                    doubleStackList(processed);
                    player.sendActionBar(plainBold(hasImprint(tool, Imprint.AXE_MYTH_WORLD_TREE)
                            ? "[세계수의 심판!] 원목 2배!" : "[황금 도끼!] 원목 2배!", NamedTextColor.GOLD));
                }
            } else if (sub == EquipSub.SHOVEL && isShovelTarget(m) && hasImprint(tool, Imprint.SHOV_DOUBLE) && rng.nextDouble() < 0.10) {
                doubleStackList(processed);
                player.sendActionBar(plainBold("[황금 삽!] 굴착 2배!", NamedTextColor.GOLD));
            } else if (sub == EquipSub.HOE && isCropBlock) {
                // 전 작물 균형 행운 (10/20/30%)
                double fChance = hasImprint(tool, Imprint.HOE_FORTUNE_3) ? 0.30
                        : (hasImprint(tool, Imprint.HOE_FORTUNE_2) ? 0.20
                        : (hasImprint(tool, Imprint.HOE_FORTUNE_1) ? 0.10 : 0.0));
                if (fChance > 0.0 && rng.nextDouble() < fChance) {
                    boostPrimaryCropDrop(processed, m);
                }
                // 황금 낫 캡: 일반 5% / 수박·사탕수수 3%
                if (hasImprint(tool, Imprint.HOE_DOUBLE_CROP)) {
                    double cap = (m == Material.MELON || m == Material.SUGAR_CANE) ? 0.03 : 0.05;
                    if (rng.nextDouble() < cap) {
                        doubleStackList(processed);
                        player.sendActionBar(plainBold("[황금 낫!] 수확량 2배!", NamedTextColor.GOLD));
                    }
                }
            }
        }

        // 최종 드롭 지급
        event.setDropItems(false);
        for (ItemStack out : processed) {
            if (out.getAmount() > 0) giveOrDrop(player, block, out, hasMagnet);
        }

        // 자동 재파종 스케줄 (BlockBreakEvent 완료 1틱 뒤 실행해야 덮어쓰기 안 됨!)
        if (replanted) {
            boolean eden = hasImprint(tool, Imprint.HOE_MYTH_EDEN_BLESSING) && rng.nextDouble() < 0.35;
            boolean fertile = !eden && hasImprint(tool, Imprint.HOE_FERTILE) && rng.nextDouble() < 0.15;
            Bukkit.getScheduler().runTask(this, () -> {
                if (!block.getType().isAir()) return;
                block.setType(m, false);
                BlockData nd = block.getBlockData();
                if (nd instanceof Ageable age) {
                    int startAge = eden ? Math.min(age.getMaximumAge() - 1, 2)
                            : (fertile ? Math.min(age.getMaximumAge() - 1, rng.nextInt(1, 3)) : 0);
                    age.setAge(Math.max(0, startAge));
                }
                if (nd instanceof Directional dir && savedData instanceof Directional oldDir) {
                    dir.setFacing(oldDir.getFacing());
                }
                block.setBlockData(nd, false);
            });
        }

        // 강화 파티클
        if (level >= 8 || isFever) {
            Particle part = (isFever || level >= 10) ? Particle.END_ROD : (level == 9 ? Particle.WITCH : Particle.FLAME);
            block.getWorld().spawnParticle(part, block.getLocation().add(0.5, 0.5, 0.5), level >= 10 ? 7 : 4, 0.25, 0.25, 0.25, 0.02);
        }
    }

    private void dropBonusTreasure(Player player, Block block, ThreadLocalRandom rng, double ticketChance) {
        double r = rng.nextDouble();
        if (r < ticketChance) {
            giveOrDrop(player, block, createForgeTicket(1), true);
            player.sendActionBar(plainBold("[대박 발굴!] 각인 뽑기권 1장 발견!", NamedTextColor.GOLD));
        } else if (r < 0.45) {
            giveOrDrop(player, block, new ItemStack(Material.GOLD_NUGGET, rng.nextInt(1, 4)), true);
        } else if (r < 0.85) {
            giveOrDrop(player, block, new ItemStack(Material.IRON_NUGGET, rng.nextInt(2, 5)), true);
        } else {
            giveOrDrop(player, block, new ItemStack(Material.BONE, rng.nextInt(1, 3)), true);
        }
    }

    private void boostPrimaryCropDrop(List<ItemStack> processed, Material crop) {
        for (ItemStack s : processed) {
            Material t = s.getType();
            if (t == Material.WHEAT_SEEDS || t == Material.BEETROOT_SEEDS) continue;
            if (crop == Material.MELON && t == Material.MELON_SLICE) {
                s.setAmount(Math.min(s.getMaxStackSize(), s.getAmount() + 5));
                return;
            }
            if (crop == Material.CARROTS || crop == Material.POTATOES || crop == Material.NETHER_WART) {
                s.setAmount(Math.min(s.getMaxStackSize(), s.getAmount() + 3));
                return;
            }
            if (crop == Material.COCOA && t == Material.COCOA_BEANS) {
                s.setAmount(Math.min(s.getMaxStackSize(), s.getAmount() + 3));
                return;
            }
            s.setAmount(Math.min(s.getMaxStackSize(), s.getAmount() + 1));
            return;
        }
    }

    private void doubleStackList(List<ItemStack> list) {
        for (ItemStack s : list) {
            s.setAmount(Math.min(s.getMaxStackSize(), s.getAmount() * 2));
        }
    }

    private void boostNearbyCrop(Block origin, ThreadLocalRandom rng, int radius, int maxBoosts) {
        int boosted = 0;
        for (int dx = -radius; dx <= radius && boosted < maxBoosts; dx++) {
            for (int dz = -radius; dz <= radius && boosted < maxBoosts; dz++) {
                if (dx == 0 && dz == 0) continue;
                Block nb = origin.getRelative(dx, 0, dz);
                if (nb.getBlockData() instanceof Ageable age && age.getAge() < age.getMaximumAge() && rng.nextDouble() < 0.16) {
                    age.setAge(Math.min(age.getMaximumAge(), age.getAge() + 1));
                    nb.setBlockData(age, false);
                    nb.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, nb.getLocation().add(0.5, 0.3, 0.5), 3, 0.2, 0.2, 0.2, 0.01);
                    boosted++;
                }
            }
        }
    }

    private void triggerAftershockWave(Player player, Location center) {
        World w = center.getWorld();
        if (w == null) return;
        w.spawnParticle(Particle.CRIT, center, 16, 1.2, 0.4, 1.2, 0.08);
        w.playSound(center, Sound.ENTITY_IRON_GOLEM_ATTACK, 0.55f, 0.8f);
        for (Entity e : w.getNearbyEntities(center, 3.0, 2.0, 3.0)) {
            if (e instanceof Monster mob && !isForgeNpc(mob)) {
                mob.damage(3.0, player);
            }
        }
    }

    private void scheduleSaplingReplant(Player player, Block block, Material logType) {
        Material below = block.getRelative(BlockFace.DOWN).getType();
        if (below != Material.DIRT && below != Material.GRASS_BLOCK && below != Material.PODZOL && below != Material.ROOTED_DIRT) return;
        Material sapling = saplingForLog(logType);
        if (sapling == null) return;
        Bukkit.getScheduler().runTask(this, () -> {
            if (block.getType().isAir() && removePlainItem(player, sapling, 1)) {
                block.setType(sapling, false);
            }
        });
    }

    private Material saplingForLog(Material log) {
        String n = log.name();
        if (n.endsWith("_LOG") || n.endsWith("_WOOD")) {
            String base = n.replace("_LOG", "").replace("_WOOD", "");
            if (base.equals("STRIPPED_OAK") || base.equals("OAK")) return Material.OAK_SAPLING;
            Material m = Material.matchMaterial(base.replace("STRIPPED_", "") + "_SAPLING");
            if (m != null) return m;
        }
        return null;
    }

    private Material seedForCrop(Material crop) {
        return switch (crop) {
            case WHEAT -> Material.WHEAT_SEEDS;
            case BEETROOTS -> Material.BEETROOT_SEEDS;
            case CARROTS -> Material.CARROT;
            case POTATOES -> Material.POTATO;
            case NETHER_WART -> Material.NETHER_WART;
            case COCOA -> Material.COCOA_BEANS;
            default -> null;
        };
    }

    private boolean isMatureCrop(Block b) {
        Material m = b.getType();
        if (m != Material.WHEAT && m != Material.CARROTS && m != Material.POTATOES
                && m != Material.BEETROOTS && m != Material.NETHER_WART && m != Material.COCOA) {
            return false;
        }
        return b.getBlockData() instanceof Ageable age && age.getAge() >= age.getMaximumAge();
    }

    private boolean isTillable(Block b) {
        Material m = b.getType();
        if (m != Material.DIRT && m != Material.GRASS_BLOCK && m != Material.DIRT_PATH && m != Material.COARSE_DIRT) return false;
        return b.getRelative(BlockFace.UP).getType().isAir();
    }

    private void handleAreaTill(Player player, Block center, ItemStack hoe) {
        boolean tilled = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block t = center.getRelative(dx, 0, dz);
                if (!isTillable(t)) continue;
                t.setType(t.getType() == Material.COARSE_DIRT ? Material.DIRT : Material.FARMLAND);
                tilled = true;
            }
        }
        if (tilled) {
            player.playSound(center.getLocation(), Sound.ITEM_HOE_TILL, 0.7f, 1.0f);
            applyExtraToolDamage(player, hoe);
        }
    }

    private boolean isFeverActive(UUID uuid) {
        Long until = feverActiveUntil.get(uuid);
        return until != null && System.currentTimeMillis() < until;
    }

    private void giveOrDrop(Player player, Block origin, ItemStack item, boolean magnet) {
        if (magnet) {
            Map<Integer, ItemStack> left = player.getInventory().addItem(item);
            for (ItemStack d : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), d);
            }
        } else {
            origin.getWorld().dropItemNaturally(origin.getLocation().add(0.5, 0.5, 0.5), item);
        }
    }

    private void feedPlayer(Player player, int food, float sat) {
        player.setFoodLevel(Math.min(20, player.getFoodLevel() + food));
        player.setSaturation(Math.min(20f, player.getSaturation() + sat));
    }

    private List<Block> collectAreaBlocks(Block origin, BlockFace face, int size, ItemStack tool) {
        List<Block> result = new ArrayList<>();
        float baseHardness = origin.getType().getHardness();
        if (baseHardness < 0) return result;
        int min = (size == 3) ? -1 : 0;
        int max = 1;
        for (int a = min; a <= max; a++) {
            for (int b = min; b <= max; b++) {
                if (a == 0 && b == 0) continue;
                Block target = switch (face) {
                    case UP, DOWN -> origin.getRelative(a, 0, b);
                    case EAST, WEST -> origin.getRelative(0, b, a);
                    default -> origin.getRelative(a, b, 0);
                };
                if (canAreaBreak(target, baseHardness, tool)) result.add(target);
            }
        }
        return result;
    }

    private boolean canAreaBreak(Block target, float baseHardness, ItemStack tool) {
        Material m = target.getType();
        if (m.isAir() || target.isLiquid() || !m.isSolid()) return false;
        if (m == Material.BEDROCK || m == Material.BARRIER || m == Material.END_PORTAL_FRAME
                || m == Material.SPAWNER || m == Material.REINFORCED_DEEPSLATE) return false;
        if (target.getState() instanceof Container) return false;
        float h = m.getHardness();
        if (h < 0 || h > baseHardness + 3.0f) return false;
        return target.isPreferredTool(tool);
    }

    private List<Block> collectConnectedLogs(Block origin, int limit) {
        Material logType = origin.getType();
        List<Block> found = new ArrayList<>();
        Set<Block> visited = new HashSet<>();
        Deque<Block> queue = new ArrayDeque<>();
        queue.add(origin);
        visited.add(origin);
        while (!queue.isEmpty() && found.size() < limit) {
            Block cur = queue.poll();
            if (!cur.equals(origin)) found.add(cur);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        Block next = cur.getRelative(dx, dy, dz);
                        if (visited.add(next) && next.getType() == logType) queue.add(next);
                    }
                }
            }
        }
        return found;
    }

    private List<Block> collectNearbyLeaves(Block origin, int radius) {
        List<Block> leaves = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = 0; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    Block nb = origin.getRelative(dx, dy, dz);
                    if (nb.getType().name().endsWith("_LEAVES")) leaves.add(nb);
                }
            }
        }
        return leaves;
    }

    private void applyExtraToolDamage(Player player, ItemStack tool) {
        ItemMeta meta = tool.getItemMeta();
        if (!(meta instanceof Damageable dmg)) return;
        if (hasToughImprint(tool) && ThreadLocalRandom.current().nextDouble() < 0.25) return;
        int unb = tool.getEnchantmentLevel(Enchantment.UNBREAKING);
        if (unb > 0 && ThreadLocalRandom.current().nextDouble() >= (1.0 / (unb + 1.0))) return;
        int maxDur = tool.getType().getMaxDurability();
        if (maxDur <= 0) return;
        int next = Math.min(maxDur - 1, dmg.getDamage() + 1);
        dmg.setDamage(next);
        tool.setItemMeta(meta);
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent event) {
        ItemStack it = event.getItem();
        if (hasImprint(it, Imprint.SHOV_MYTH_TERRAFORMER) && ThreadLocalRandom.current().nextDouble() < 0.50) {
            event.setCancelled(true);
            return;
        }
        if (hasToughImprint(it) && ThreadLocalRandom.current().nextDouble() < 0.25) {
            event.setCancelled(true);
            return;
        }
        if (getEquipSub(it) == EquipSub.PICKAXE && getEnhanceLevel(it) >= 10
                && isFeverActive(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            return;
        }
        // +9 이상 방어구/도구 추가 내구 경감 20%
        if (getEnhanceLevel(it) >= 9 && ThreadLocalRandom.current().nextDouble() < 0.20) {
            event.setCancelled(true);
        }
    }

    private boolean hasToughImprint(ItemStack item) {
        return hasImprint(item, Imprint.PICK_TOUGH) || hasImprint(item, Imprint.AXE_TOUGH)
                || hasImprint(item, Imprint.SHOV_TOUGH) || hasImprint(item, Imprint.HOE_TOUGH)
                || hasImprint(item, Imprint.ROD_CALM);
    }

    private boolean isOreBlock(Material m) {
        return m.name().endsWith("_ORE") || m == Material.ANCIENT_DEBRIS || m == Material.GILDED_BLACKSTONE;
    }

    private boolean isLogBlock(Material m) {
        String n = m.name();
        return n.endsWith("_LOG") || n.endsWith("_WOOD") || n.endsWith("_STEM");
    }

    private boolean isShovelTarget(Material m) {
        return m == Material.DIRT || m == Material.GRASS_BLOCK || m == Material.SAND || m == Material.RED_SAND
                || m == Material.GRAVEL || m == Material.CLAY || m == Material.SOUL_SAND || m == Material.SOUL_SOIL
                || m.name().endsWith("_CONCRETE_POWDER");
    }

    private int countNearbyOres(Block origin, int radius) {
        int count = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    Material m = origin.getRelative(dx, dy, dz).getType();
                    if (m == Material.DIAMOND_ORE || m == Material.DEEPSLATE_DIAMOND_ORE
                            || m == Material.GOLD_ORE || m == Material.DEEPSLATE_GOLD_ORE
                            || m == Material.IRON_ORE || m == Material.DEEPSLATE_IRON_ORE
                            || m == Material.EMERALD_ORE || m == Material.DEEPSLATE_EMERALD_ORE
                            || m == Material.ANCIENT_DEBRIS) count++;
                }
            }
        }
        return count;
    }

    // =========================================================================
    // 실전 효과: 무기 (3타 화염/낙뢰/뇌화 + 14종) & 방어구 (4부위 10종)
    // =========================================================================

    @EventHandler(ignoreCancelled = true)
    public void onShootBow(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack bow = event.getBow();
        if (!isForgedItem(bow)) return;
        Entity proj = event.getProjectile();
        PersistentDataContainer pdc = proj.getPersistentDataContainer();
        int bowLvl = getEnhanceLevel(bow);
        pdc.set(arrowLevelKey, PersistentDataType.INTEGER, bowLvl);
        // 활/쇠뇌 전용 강화 특성: +6~+10 탄속 증가(+8%~+30%) + 고강화 정밀 일직선 궤적 보정!
        if (bowLvl >= 4) {
            // 플레이어 정면 시선 방향으로 화살 탄퍼짐(랜덤 오차)을 줄여 명중률 대폭 향상!
            double speed = proj.getVelocity().length();
            double velMult = switch (bowLvl) {
                case 4, 5 -> 1.05;
                case 6 -> 1.12;
                case 7 -> 1.18;
                case 8 -> 1.24;
                case 9 -> 1.30;
                default -> 1.38;
            };
            double alignWeight = Math.min(0.95, 0.35 + (bowLvl - 3) * 0.09);
            Vector aimDir = player.getEyeLocation().getDirection().normalize();
            Vector curDir = (speed > 0.01) ? proj.getVelocity().clone().normalize() : aimDir;
            Vector blended = curDir.multiply(1.0 - alignWeight).add(aimDir.multiply(alignWeight)).normalize();
            proj.setVelocity(blended.multiply(Math.min(4.6, speed * velMult)));

            // +8강 이상: 저중력 정밀 탄도(화살이 뚝 떨어지지 않고 깔끔한 직선 궤적 유지!)
            if (bowLvl >= 8 && proj instanceof org.bukkit.entity.AbstractArrow arrow) {
                arrow.setGravity(false);
                Bukkit.getScheduler().runTaskLater(this, () -> {
                    if (arrow.isValid() && !arrow.isInBlock()) {
                        arrow.setGravity(true);
                    }
                }, bowLvl >= 10 ? 22L : (bowLvl == 9 ? 16L : 11L));
            }
        }
        Imprint i1 = getActiveImprint(bow, 1);
        Imprint i2 = getActiveImprint(bow, 2);
        Imprint i3 = getActiveImprint(bow, 3);
        if (i1 != null) pdc.set(arrowImp1Key, PersistentDataType.STRING, i1.name());
        if (i2 != null) pdc.set(arrowImp2Key, PersistentDataType.STRING, i2.name());
        if (i3 != null) pdc.set(arrowImp3Key, PersistentDataType.STRING, i3.name());
        Location loc = player.getLocation();
        pdc.set(arrowOriginXKey, PersistentDataType.DOUBLE, loc.getX());
        pdc.set(arrowOriginYKey, PersistentDataType.DOUBLE, loc.getY());
        pdc.set(arrowOriginZKey, PersistentDataType.DOUBLE, loc.getZ());

        int lTier = hasImprint(bow, Imprint.RNG_LOOTING_3) ? 3
                : (hasImprint(bow, Imprint.RNG_LOOTING_2) ? 2 : (hasImprint(bow, Imprint.RNG_LOOTING_1) ? 1 : 0));
        pdc.set(arrowLootingTierKey, PersistentDataType.INTEGER, lTier);
        pdc.set(arrowDoubleLootKey, PersistentDataType.BYTE, (byte) (hasImprint(bow, Imprint.RNG_DOUBLE_LOOT) ? 1 : 0));

        if (hasImprint(bow, Imprint.RNG_MARKSMAN) || hasImprint(bow, Imprint.RNG_MYTH_STAR_PIERCER)) {
            pdc.set(arrowMarksmanKey, PersistentDataType.BYTE, (byte) 1);
            proj.setGravity(false);
            if (hasImprint(bow, Imprint.RNG_MYTH_STAR_PIERCER)) {
                proj.setVelocity(proj.getVelocity().multiply(1.2));
            }
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (proj.isValid()) proj.remove();
            }, 80L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity victim)) return;
        long now = System.currentTimeMillis();

        // 피격자 방어구 효과 (불멸의 성채 무적, 회피, 철벽, 치천사의 성갑, 아틀라스의 결계)
        if (victim instanceof Player defender) {
            Long invuln = immortalInvulnUntil.get(defender.getUniqueId());
            if (invuln != null && now < invuln) {
                event.setCancelled(true);
                return;
            }
            lastCombatMap.put(defender.getUniqueId(), now);
            double evade = 0.0;
            double meleeRed = 0.0;
            boolean hasPhantomStep = false;
            boolean hasSeraphAegis = false;
            boolean hasAtlasWard = false;
            for (ItemStack armor : defender.getInventory().getArmorContents()) {
                if (hasImprint(armor, Imprint.CHEST_EVASION)) evade += 0.08;
                if (hasImprint(armor, Imprint.LEG_DASH)) evade += 0.06;
                if (hasImprint(armor, Imprint.LEG_MYTH_PHANTOM_STEP)) {
                    evade += 0.10;
                    hasPhantomStep = true;
                }
                if (hasImprint(armor, Imprint.CHEST_STURDY)) meleeRed += 0.05;
                if (hasImprint(armor, Imprint.CHEST_MYTH_SERAPH_AEGIS)) hasSeraphAegis = true;
                if (hasImprint(armor, Imprint.LEG_MYTH_ATLAS_WARD)) hasAtlasWard = true;
            }
            double evadeCap = hasPhantomStep ? 0.20 : 0.12;
            if (evade > 0.0 && ThreadLocalRandom.current().nextDouble() < Math.min(evadeCap, evade)) {
                event.setCancelled(true);
                defender.playSound(defender.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.45f, 1.8f);
                if (hasPhantomStep) {
                    defender.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, true, false, true));
                }
                defender.sendActionBar(plain("[회피!] 공격을 가볍게 피했습니다!", NamedTextColor.AQUA));
                return;
            }
            if (meleeRed > 0.0 && event.getDamager() instanceof LivingEntity) {
                event.setDamage(event.getDamage() * (1.0 - meleeRed));
            }
            if (hasSeraphAegis) {
                event.setDamage(event.getDamage() * 0.92);
                if (ThreadLocalRandom.current().nextDouble() < 0.12) {
                    defender.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 1, true, false, true));
                }
            }
            if (hasAtlasWard && event.getDamager() instanceof Projectile) {
                event.setDamage(event.getDamage() * 0.80);
            }
        }

        // 갑옷 파쇄 / 천벌의 낙인 취약 적용
        Long sund = sunderExpiry.get(victim.getUniqueId());
        if (sund != null && now < sund) {
            event.setDamage(event.getDamage() * 1.08);
        }
        Long mark = crimsonMarkExpiry.get(victim.getUniqueId());
        if (mark != null && now < mark) {
            event.setDamage(event.getDamage() * 1.15);
        }

        Player attacker = null;
        ItemStack heldWeapon = null;
        Material weaponMat = null;
        int level = 0;
        boolean ranged = false;
        Imprint[] imps = new Imprint[3];
        double shootDist = 0.0;

        if (event.getDamager() instanceof Player p) {
            attacker = p;
            heldWeapon = p.getInventory().getItemInMainHand();
            EquipSub sub = getEquipSub(heldWeapon);
            if (isForgedItem(heldWeapon) && (sub == EquipSub.MELEE || sub == EquipSub.AXE
                    || sub == EquipSub.PICKAXE || sub == EquipSub.HOE || sub == EquipSub.ROD)) {
                weaponMat = heldWeapon.getType();
                // 검·삼지창·철퇴·전투도끼는 각자 고유 강화 스탯 프로파일 적용!
                level = (sub == EquipSub.MELEE || sub == EquipSub.AXE) ? getEnhanceLevel(heldWeapon) : 0;
                imps[0] = getActiveImprint(heldWeapon, 1);
                imps[1] = getActiveImprint(heldWeapon, 2);
                imps[2] = getActiveImprint(heldWeapon, 3);
            }
        } else if (event.getDamager() instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            attacker = p;
            if (proj instanceof Trident thrownTrident) {
                ItemStack tItem = thrownTrident.getItemStack();
                if (isForgedItem(tItem)) {
                    weaponMat = Material.TRIDENT;
                    level = getEnhanceLevel(tItem);
                    imps[0] = getActiveImprint(tItem, 1);
                    imps[1] = getActiveImprint(tItem, 2);
                    imps[2] = getActiveImprint(tItem, 3);
                }
            } else {
                ranged = true;
                PersistentDataContainer pdc = proj.getPersistentDataContainer();
                level = pdc.getOrDefault(arrowLevelKey, PersistentDataType.INTEGER, 0);
                imps[0] = Imprint.fromName(pdc.get(arrowImp1Key, PersistentDataType.STRING));
                imps[1] = Imprint.fromName(pdc.get(arrowImp2Key, PersistentDataType.STRING));
                imps[2] = Imprint.fromName(pdc.get(arrowImp3Key, PersistentDataType.STRING));
                Double ox = pdc.get(arrowOriginXKey, PersistentDataType.DOUBLE);
                Double oy = pdc.get(arrowOriginYKey, PersistentDataType.DOUBLE);
                Double oz = pdc.get(arrowOriginZKey, PersistentDataType.DOUBLE);
                if (ox != null && oy != null && oz != null) {
                    shootDist = victim.getLocation().distance(new Location(victim.getWorld(), ox, oy, oz));
                }
                int lt = pdc.getOrDefault(arrowLootingTierKey, PersistentDataType.INTEGER, 0);
                boolean dbl = pdc.getOrDefault(arrowDoubleLootKey, PersistentDataType.BYTE, (byte) 0) == 1;
                lastRangedHit.put(victim.getUniqueId(), new RangedHitInfo(p.getUniqueId(), lt, dbl, now + 5_000L));
            }
        }

        if (attacker == null) return;
        lastCombatMap.put(attacker.getUniqueId(), now);

        // 수호자 (반려동물 오폭 100% 차단)
        if (victim instanceof Tameable tame && tame.isTamed() && attacker.getUniqueId().equals(tame.getOwnerUniqueId())) {
            if (containsImprint(imps, Imprint.MELEE_GUARDIAN) || containsImprint(imps, Imprint.RNG_GUARDIAN)) {
                event.setCancelled(true);
                return;
            }
        }

        double damage = event.getDamage();
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        // 각인 효과
        if ((containsImprint(imps, Imprint.MELEE_SMITE) || containsImprint(imps, Imprint.RNG_SMITE)) && isUndead(victim.getType())) {
            damage *= 1.20;
        }
        if (containsImprint(imps, Imprint.MELEE_BUTCHER) && isLivestock(victim.getType())) {
            damage *= 1.25;
        }
        if ((containsImprint(imps, Imprint.MELEE_REALM_SLAYER) || containsImprint(imps, Imprint.RNG_REALM)) && isRealmMob(victim.getType())) {
            damage *= 1.18;
        }
        if (containsImprint(imps, Imprint.AXE_CLEAVE)) damage += 2.0;
        if (containsImprint(imps, Imprint.ROD_SHARP_HOOK)) damage += 3.0;
        if (containsImprint(imps, Imprint.AXE_SUNDER)) {
            sunderExpiry.put(victim.getUniqueId(), now + 5_000L);
        }
        if (containsImprint(imps, Imprint.MELEE_FIRST_STRIKE)) {
            AttributeInstance maxHpA = victim.getAttribute(Attribute.MAX_HEALTH);
            if (maxHpA != null && victim.getHealth() >= maxHpA.getValue() - 0.5) {
                damage *= 1.30;
            }
        }
        if (containsImprint(imps, Imprint.MELEE_BLEED) && rng.nextDouble() < 0.25) {
            bleedMap.put(victim.getUniqueId(), new BleedState(3));
        }
        if ((containsImprint(imps, Imprint.MELEE_FROST) && rng.nextDouble() < 0.20)
                || (containsImprint(imps, Imprint.RNG_FROST_ARROW) && rng.nextDouble() < 0.25)) {
            victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 1));
            victim.getWorld().spawnParticle(Particle.SNOWFLAKE, victim.getLocation().add(0, 1, 0), 10, 0.3, 0.4, 0.3, 0.02);
        }
        if (ranged) {
            if (containsImprint(imps, Imprint.RNG_QUIVER) && rng.nextDouble() < 0.20) {
                attacker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 50, 0, true, false, true));
            }
            if (containsImprint(imps, Imprint.RNG_FLAME) && heldWeapon == null) {
                victim.setFireTicks(80);
            }
            if (containsImprint(imps, Imprint.RNG_PINPOINT) && shootDist >= 20.0) {
                damage *= 1.15;
            }
            if (containsImprint(imps, Imprint.RNG_OPTICS) && shootDist >= 15.0) {
                damage *= 1.0 + Math.min(0.30, (shootDist - 15.0) * 0.015);
            }
            // 활 신화 4종
            if (containsImprint(imps, Imprint.RNG_MYTH_STAR_PIERCER) && shootDist >= 18.0) {
                damage *= 1.25;
            }
            if (containsImprint(imps, Imprint.RNG_MYTH_CRIMSON_MARK)) {
                crimsonMarkExpiry.put(victim.getUniqueId(), now + 6_000L);
                victim.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 120, 0));
            }
            if (containsImprint(imps, Imprint.RNG_MYTH_STORM_SEAL) && rng.nextDouble() < 0.25) {
                attacker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, true, false, true));
                victim.getWorld().strikeLightningEffect(victim.getLocation());
                int chain = 0;
                for (Entity near : victim.getNearbyEntities(4.5, 2.5, 4.5)) {
                    if (chain >= 2) break;
                    if (near instanceof Monster mob && !mob.equals(victim) && !isForgeNpc(mob)) {
                        mob.damage(3.0, attacker);
                        mob.getWorld().strikeLightningEffect(mob.getLocation());
                        chain++;
                    }
                }
                attacker.sendActionBar(plainBold("[폭풍 사수의 인장!] 연쇄 낙뢰 발동!", NamedTextColor.RED));
            }
            if (containsImprint(imps, Imprint.RNG_MYTH_ABSOLUTE_ZERO) && rng.nextDouble() < 0.20) {
                Location vloc = victim.getLocation();
                vloc.getWorld().spawnParticle(Particle.SNOWFLAKE, vloc.clone().add(0, 0.8, 0), 28, 1.5, 0.5, 1.5, 0.03);
                for (Entity near : victim.getNearbyEntities(3.0, 2.0, 3.0)) {
                    if (near instanceof Monster mob && !isForgeNpc(mob)) {
                        mob.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 2));
                        mob.damage(2.0, attacker);
                    }
                }
                victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 2));
                attacker.sendActionBar(plainBold("[절대영도의 시위!] 서리 장판 발동!", NamedTextColor.AQUA));
            }
        }

        // 근접/도구 신화 전투 효과
        if (containsImprint(imps, Imprint.MELEE_MYTH_SERAPHIM)
                && (isUndead(victim.getType()) || isRealmMob(victim.getType()))) {
            damage *= 1.15;
        }
        if (containsImprint(imps, Imprint.MELEE_MYTH_VOID_REND)
                && now >= voidRendCooldowns.getOrDefault(attacker.getUniqueId(), 0L)
                && rng.nextDouble() < 0.15) {
            voidRendCooldowns.put(attacker.getUniqueId(), now + 3_000L);
            damage += 4.0;
            victim.getWorld().spawnParticle(Particle.PORTAL, victim.getLocation().add(0, 1.0, 0), 16, 0.4, 0.4, 0.4, 0.1);
            attacker.sendActionBar(plainBold("[심연의 단절!] 방어 무시 고정 피해!", NamedTextColor.LIGHT_PURPLE));
        }
        if (containsImprint(imps, Imprint.AXE_MYTH_BERSERKER)) {
            AttributeInstance maxHpA = attacker.getAttribute(Attribute.MAX_HEALTH);
            double maxHp = (maxHpA != null) ? maxHpA.getValue() : 20.0;
            double missingRatio = clamp((maxHp - attacker.getHealth()) / Math.max(1.0, maxHp), 0.0, 1.0);
            damage *= (1.0 + missingRatio * 0.30);
            if (attacker.getHealth() <= maxHp * 0.35) {
                attacker.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false, true));
            }
        }
        if (containsImprint(imps, Imprint.AXE_MYTH_CATACLYSM)
                && !attacker.isOnGround() && attacker.getFallDistance() > 0.2f
                && now >= cataclysmCooldowns.getOrDefault(attacker.getUniqueId(), 0L)) {
            cataclysmCooldowns.put(attacker.getUniqueId(), now + 6_000L);
            Location vloc = victim.getLocation();
            vloc.getWorld().spawnParticle(Particle.EXPLOSION, vloc.clone().add(0, 0.5, 0), 2, 0.4, 0.2, 0.4, 0.01);
            vloc.getWorld().playSound(vloc, Sound.ENTITY_IRON_GOLEM_ATTACK, 0.8f, 0.65f);
            for (Entity near : victim.getNearbyEntities(3.5, 2.0, 3.5)) {
                if (near instanceof Monster mob && !mob.equals(victim) && !isForgeNpc(mob)) {
                    mob.damage(4.5, attacker);
                    mob.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 1));
                }
            }
            damage += 4.5;
            attacker.sendActionBar(plainBold("[대격변의 도끼!] 지면 파쇄!", NamedTextColor.RED));
        }
        if (containsImprint(imps, Imprint.PICK_MYTH_AFTERSHOCK) && rng.nextDouble() < 0.20) {
            triggerAftershockWave(attacker, victim.getLocation().add(0, 0.5, 0));
        }
        if (containsImprint(imps, Imprint.HOE_MYTH_REAPER)) {
            victim.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 60, 0));
            bleedMap.put(victim.getUniqueId(), new BleedState(3));
        }

        // 무기별 특화 강화 효과 (+6~+10): 검 / 도끼 / 삼지창(창) / 철퇴 / 활·쇠뇌 완전 분리!
        boolean isMace = (weaponMat == Material.MACE);
        boolean isTrident = (weaponMat == Material.TRIDENT);
        boolean isAxe = (weaponMat != null && weaponMat.name().endsWith("_AXE"));
        boolean triggeredCrit = false;

        if (level >= 6) {
            // 1) 무기별 고유 기본 배율 / 유틸 효과
            if (isTrident) {
                // 삼지창(창): 관통 피해 +12% ~ +35%
                double pierceBonus = switch (level) {
                    case 6 -> 1.12;
                    case 7 -> 1.16;
                    case 8 -> 1.22;
                    case 9 -> 1.28;
                    default -> 1.35;
                };
                damage *= pierceBonus;
            } else if (isAxe) {
                // 전투 도끼: 중량 강타 +10% ~ +28%
                double heavyBonus = switch (level) {
                    case 6 -> 1.10;
                    case 7 -> 1.14;
                    case 8 -> 1.18;
                    case 9 -> 1.22;
                    default -> 1.28;
                };
                damage *= heavyBonus;
            } else if (isMace) {
                // 철퇴: 충격파 감속 II 부여 (묵직한 둔기 정체성)
                victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 1));
            } else if (ranged) {
                // 활/쇠뇌: 명중 시 카이팅 신속 I (+10강 신속 II)
                attacker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,
                        level >= 10 ? 50 : 40, level >= 10 ? 1 : 0, true, false, true));
            }

            // 2) 무기별 고유 치명타 확률 & 배율
            double critChance;
            double critMult;
            if (ranged) {
                critChance = switch (level) {
                    case 6 -> 0.15;
                    case 7 -> 0.22;
                    case 8 -> 0.28;
                    case 9 -> 0.34;
                    default -> 0.40;
                };
                critMult = switch (level) {
                    case 6 -> 1.20;
                    case 7 -> 1.30;
                    case 8 -> 1.35;
                    case 9 -> 1.40;
                    default -> 1.45;
                };
            } else if (isMace) {
                critChance = switch (level) {
                    case 6 -> 0.08;
                    case 7 -> 0.10;
                    case 8 -> 0.12;
                    case 9 -> 0.16;
                    default -> 0.20;
                };
                critMult = switch (level) {
                    case 6 -> 1.20;
                    case 7 -> 1.25;
                    case 8 -> 1.30;
                    case 9 -> 1.35;
                    default -> 1.40;
                };
            } else if (isTrident) {
                critChance = switch (level) {
                    case 6 -> 0.15;
                    case 7 -> 0.18;
                    case 8 -> 0.22;
                    case 9 -> 0.26;
                    default -> 0.32;
                };
                critMult = switch (level) {
                    case 6 -> 1.20;
                    case 7 -> 1.25;
                    case 8 -> 1.30;
                    case 9 -> 1.35;
                    default -> 1.40;
                };
            } else if (isAxe) {
                critChance = switch (level) {
                    case 6 -> 0.10;
                    case 7 -> 0.13;
                    case 8 -> 0.16;
                    case 9 -> 0.20;
                    default -> 0.25;
                };
                critMult = switch (level) {
                    case 6 -> 1.25;
                    case 7 -> 1.30;
                    case 8 -> 1.35;
                    case 9 -> 1.45;
                    default -> 1.50;
                };
            } else {
                // 검: 빠른 연타형 표준 치명타
                critChance = switch (level) {
                    case 6 -> 0.12;
                    case 7 -> 0.18;
                    case 8 -> 0.24;
                    case 9 -> 0.30;
                    default -> 0.35;
                };
                critMult = switch (level) {
                    case 6 -> 1.15;
                    case 7 -> 1.20;
                    case 8 -> 1.25;
                    case 9 -> 1.30;
                    default -> 1.35;
                };
            }
            if (hasImprint(attacker.getInventory().getHelmet(), Imprint.HELM_MYTH_OMNISCIENCE)) {
                critMult += 0.10;
            }
            if (rng.nextDouble() < critChance) {
                triggeredCrit = true;
                damage *= critMult;
                victim.getWorld().spawnParticle(Particle.CRIT, victim.getLocation().add(0, 1.0, 0), 8, 0.3, 0.3, 0.3, 0.1);
            }
        }
        if (triggeredCrit && containsImprint(imps, Imprint.MELEE_MYTH_SERAPHIM)) {
            victim.getWorld().spawnParticle(Particle.END_ROD, victim.getLocation().add(0, 1.0, 0), 16, 1.0, 0.5, 1.0, 0.04);
            for (Entity near : victim.getNearbyEntities(3.0, 2.0, 3.0)) {
                if (near instanceof Monster mob && !mob.equals(victim) && !isForgeNpc(mob)) {
                    mob.damage(3.5, attacker);
                }
            }
        }
        if (level >= 8) {
            ComboState cs = comboMap.computeIfAbsent(attacker.getUniqueId(), ignored -> new ComboState(0, 0L));
            if (now - cs.lastHitMs > COMBO_RESET_MS) cs.count = 0;
            cs.lastHitMs = now;
            cs.count += 1;
            if (cs.count >= 3) {
                cs.count = 0;
                double skillBonus = triggerThreeHitSkill(attacker, victim, level);
                if (containsImprint(imps, Imprint.MELEE_MYTH_GALE)) {
                    skillBonus *= 1.25;
                    attacker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, true));
                    attacker.sendActionBar(plainBold("[질풍검의 극의!] 강화 3타 스킬 발동!", NamedTextColor.RED));
                }
                damage += skillBonus;
            }
        }

        // 철퇴 낙하 강타 폭주 방지 상한 (던전 보스 1방 붕괴 방지 · 최대 38 HP = 하트 19칸)
        if (isMace && damage > 38.0) {
            damage = 38.0;
        }

        // [처형인의 심판]: HP 18% 이하 일반 몹 즉결 처형 (보스·중간보스·플레이어 완전 면역!)
        if (containsImprint(imps, Imprint.MELEE_MYTH_EXECUTION)
                && !(victim instanceof Player)
                && !isBossOrMiniBoss(victim)) {
            AttributeInstance vMax = victim.getAttribute(Attribute.MAX_HEALTH);
            double vMaxHp = (vMax != null) ? vMax.getValue() : 20.0;
            if ((victim.getHealth() - damage) <= vMaxHp * 0.18 && victim.getHealth() > 0) {
                damage = Math.max(damage, victim.getHealth() + 100.0);
                victim.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, victim.getLocation().add(0, 1.0, 0), 20, 0.4, 0.6, 0.4, 0.05);
                attacker.sendActionBar(plainBold("[처형인의 심판!] 즉결 처형!", NamedTextColor.RED));
            }
        }

        event.setDamage(damage);

        // 흡혈은 검(4~8%)과 전투 도끼(3~6%) 전용! 활·쇠뇌·삼지창·철퇴는 각자의 정체성 유지
        if (containsImprint(imps, Imprint.AXE_MYTH_BLOOD_MOON)) {
            if (now >= bloodMoonCooldowns.getOrDefault(attacker.getUniqueId(), 0L)) {
                bloodMoonCooldowns.put(attacker.getUniqueId(), now + 8_000L);
                attacker.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 120, 0, true, false, true));
                attacker.getWorld().spawnParticle(Particle.CRIMSON_SPORE, attacker.getLocation().add(0, 1.0, 0), 14, 0.4, 0.5, 0.4, 0.02);
                attacker.sendActionBar(plainBold("[혈월의 포식자!] 피의 보호막 전개!", NamedTextColor.RED));
            }
        } else if (level >= 6 && !ranged && !isMace && !isTrident) {
            double lifestealRate;
            if (isAxe) {
                lifestealRate = switch (level) {
                    case 6, 7 -> 0.03;
                    case 8 -> 0.04;
                    case 9 -> 0.05;
                    default -> 0.06;
                };
            } else {
                lifestealRate = (level >= 10) ? 0.08 : (level >= 8 ? 0.06 : 0.04);
            }
            double heal = Math.min(2.5, damage * lifestealRate);
            AttributeInstance maxHpAttr = attacker.getAttribute(Attribute.MAX_HEALTH);
            double maxHp = (maxHpAttr != null) ? maxHpAttr.getValue() : 20.0;
            attacker.setHealth(Math.min(maxHp, attacker.getHealth() + heal));
        }
    }

    private double triggerThreeHitSkill(Player attacker, LivingEntity victim, int level) {
        Location loc = victim.getLocation();
        World w = loc.getWorld();
        if (level == 8) {
            // 화염 참격
            victim.setFireTicks(Math.max(victim.getFireTicks(), 80));
            w.spawnParticle(Particle.FLAME, loc.clone().add(0, 1.0, 0), 24, 0.8, 0.4, 0.8, 0.06);
            w.playSound(loc, Sound.ENTITY_BLAZE_SHOOT, 0.6f, 1.2f);
            attacker.sendActionBar(plainBold("[화염 참격! 3타]", NamedTextColor.GOLD));
            return 2.0;
        } else if (level == 9) {
            // 낙뢰 참격 (비파괴 연출 번개)
            w.strikeLightningEffect(loc);
            w.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.45f, 1.35f);
            attacker.sendActionBar(plainBold("[낙뢰 참격! 3타]", NamedTextColor.AQUA));
            return 3.5;
        } else {
            // +10 뇌화 폭발
            w.strikeLightningEffect(loc);
            w.spawnParticle(Particle.FLAME, loc.clone().add(0, 1.0, 0), 30, 1.0, 0.5, 1.0, 0.1);
            w.spawnParticle(Particle.END_ROD, loc.clone().add(0, 1.2, 0), 18, 0.7, 0.7, 0.7, 0.08);
            w.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.4f, 1.5f);
            for (Entity nearby : victim.getNearbyEntities(3.0, 2.0, 3.0)) {
                if (nearby instanceof LivingEntity le && !le.equals(attacker) && !(le instanceof Player) && !isForgeNpc(le)) {
                    if (!(le instanceof Tameable t && t.isTamed())) {
                        Vector push = le.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(0.45).setY(0.25);
                        if (Double.isFinite(push.getX())) le.setVelocity(push);
                    }
                }
            }
            attacker.sendActionBar(plainBold("[뇌화 폭발! 3타]", NamedTextColor.LIGHT_PURPLE));
            return 5.0;
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        long now = System.currentTimeMillis();
        Long invuln = immortalInvulnUntil.get(player.getUniqueId());
        if (invuln != null && now < invuln) {
            event.setCancelled(true);
            return;
        }
        EntityDamageEvent.DamageCause cause = event.getCause();

        // 마그마 블럭 면역 & 용암 화염 저항 (BOOT_MAGMA_WALK / BOOT_MYTH_GLACIER_LORD)
        boolean hasMagmaWalk = hasImprint(player.getInventory().getBoots(), Imprint.BOOT_MAGMA_WALK)
                || hasImprint(player.getInventory().getBoots(), Imprint.BOOT_MYTH_GLACIER_LORD);
        if (hasMagmaWalk) {
            if (cause == EntityDamageEvent.DamageCause.HOT_FLOOR) {
                event.setCancelled(true);
                return;
            }
            if (cause == EntityDamageEvent.DamageCause.LAVA
                    && hasImprint(player.getInventory().getBoots(), Imprint.BOOT_MAGMA_WALK)) {
                if (now >= lavaBuffCooldowns.getOrDefault(player.getUniqueId(), 0L)) {
                    lavaBuffCooldowns.put(player.getUniqueId(), now + LAVA_BUFF_COOLDOWN_MS);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0));
                    player.sendActionBar(plain("[용암 보행] 3초간 화염 저항!", NamedTextColor.GOLD));
                }
            }
        }

        // 고룡의 혈갑 화염·용암 피해 -40%
        if ((cause == EntityDamageEvent.DamageCause.FIRE || cause == EntityDamageEvent.DamageCause.FIRE_TICK
                || cause == EntityDamageEvent.DamageCause.LAVA || cause == EntityDamageEvent.DamageCause.HOT_FLOOR)
                && hasImprint(player.getInventory().getChestplate(), Imprint.CHEST_MYTH_DRAGONBLOOD)) {
            event.setDamage(event.getDamage() * 0.60);
        }

        // 부동명왕 / 아틀라스의 결계 폭발 저항
        if (cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION || cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            if (hasImprint(player.getInventory().getLeggings(), Imprint.LEG_MYTH_ATLAS_WARD)) {
                event.setDamage(event.getDamage() * 0.80);
            } else if (hasImprint(player.getInventory().getLeggings(), Imprint.LEG_TITAN_STEP)) {
                event.setDamage(event.getDamage() * 0.85);
            }
        }

        // 낙하 감쇠 + 대지 충격파 / 천공의 비상화
        if (cause == EntityDamageEvent.DamageCause.FALL) {
            double reduction = 0.0;
            for (ItemStack piece : player.getInventory().getArmorContents()) {
                if (!isForgedItem(piece)) continue;
                if (getEnhanceLevel(piece) >= 4) reduction += 0.08;
            }
            if (hasImprint(player.getInventory().getBoots(), Imprint.BOOT_MYTH_SKYSTRIDER)) {
                reduction += 0.70;
            }
            if (hasImprint(player.getInventory().getBoots(), Imprint.BOOT_TECTONIC) && player.getFallDistance() >= 6.0f) {
                reduction += 0.45;
                Location loc = player.getLocation();
                loc.getWorld().spawnParticle(Particle.CLOUD, loc, 20, 1.5, 0.2, 1.5, 0.1);
                loc.getWorld().playSound(loc, Sound.ENTITY_IRON_GOLEM_ATTACK, 0.7f, 0.6f);
                for (Entity nearby : player.getNearbyEntities(4.0, 2.0, 4.0)) {
                    if (nearby instanceof LivingEntity le && !(le instanceof Player) && !isForgeNpc(le)
                            && !(le instanceof Tameable t && t.isTamed())) {
                        le.damage(4.0, player);
                    }
                }
                player.sendActionBar(plainBold("[대지 충격파!]", NamedTextColor.GOLD));
            }
            if (reduction > 0.0) {
                event.setDamage(event.getDamage() * Math.max(0.10, 1.0 - Math.min(0.90, reduction)));
            }
        }

        // 흉갑 신화 [불멸의 성채]: HP 2칸(4.0 HP) 이하 진입 시 2초 무적 + HP 50% 회복 + 넉백 (타 생존기 3분 공유 쿨!)
        double afterHp = player.getHealth() - event.getFinalDamage();
        boolean hasImmortal = hasImprint(player.getInventory().getChestplate(), Imprint.CHEST_MYTH_IMMORTAL);
        if (hasImmortal && afterHp <= 4.0 && now >= secondChanceCooldowns.getOrDefault(player.getUniqueId(), 0L)) {
            secondChanceCooldowns.put(player.getUniqueId(), now + SECOND_CHANCE_COOLDOWN_MS);
            immortalInvulnUntil.put(player.getUniqueId(), now + 2_000L);
            event.setCancelled(true);
            AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
            double maxHp = (maxHpAttr != null) ? maxHpAttr.getValue() : 20.0;
            player.setHealth(Math.min(maxHp, Math.max(player.getHealth(), 4.0) + maxHp * 0.50));
            Location loc = player.getLocation();
            for (Entity near : player.getNearbyEntities(5.0, 3.0, 5.0)) {
                if (near instanceof LivingEntity le && !(le instanceof Player) && !isForgeNpc(le)
                        && !(le instanceof Tameable t && t.isTamed())) {
                    Vector push = le.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.1).setY(0.4);
                    if (Double.isFinite(push.getX())) le.setVelocity(push);
                }
            }
            player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc.clone().add(0, 1, 0), 35, 0.7, 0.8, 0.7, 0.25);
            player.playSound(loc, Sound.ITEM_TOTEM_USE, 0.9f, 1.0f);
            player.sendMessage(Component.text("[불멸의 성채!] ", NamedTextColor.RED, TextDecoration.BOLD)
                    .append(plain("2초 무적 + HP 50% 회복 + 적 넉백 발동! (생존기 공유 쿨 3분)", NamedTextColor.GOLD)));
            return;
        }

        // 치명상 생존 (HELM_AEGIS / CHEST_PHOENIX, 타 생존기와 3분 공유 쿨타임)
        if (event.getFinalDamage() >= player.getHealth()) {
            boolean hasAegis = hasImprint(player.getInventory().getHelmet(), Imprint.HELM_AEGIS);
            boolean hasPhoenix = hasImprint(player.getInventory().getChestplate(), Imprint.CHEST_PHOENIX);
            if (hasAegis || hasPhoenix) {
                if (now >= secondChanceCooldowns.getOrDefault(player.getUniqueId(), 0L)) {
                    secondChanceCooldowns.put(player.getUniqueId(), now + SECOND_CHANCE_COOLDOWN_MS);
                    event.setCancelled(true);
                    AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
                    double maxHp = (maxHpAttr != null) ? maxHpAttr.getValue() : 20.0;
                    player.setHealth(Math.min(maxHp, 4.0));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 80, 1));
                    if (hasPhoenix) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 160, 0));
                    }
                    player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 25, 0.5, 0.7, 0.5, 0.2);
                    player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.8f, 1.2f);
                    player.sendMessage(Component.text("[" + (hasPhoenix ? "불사조의 숨결!" : "불굴의 의지!") + "] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                            .append(plain("치명상을 막아냈습니다! (생존기 공유 쿨 3분)", NamedTextColor.YELLOW)));
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getFoodLevel() < player.getFoodLevel()) {
            double chance = hasImprint(player.getInventory().getHelmet(), Imprint.HELM_MYTH_PURIFICATION) ? 0.50
                    : (hasImprint(player.getInventory().getHelmet(), Imprint.HELM_SATIETY) ? 0.30 : 0.0);
            if (chance > 0.0 && ThreadLocalRandom.current().nextDouble() < chance) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerExpChange(PlayerExpChangeEvent event) {
        if (event.getAmount() <= 0) return;
        if (hasImprint(event.getPlayer().getInventory().getHelmet(), Imprint.HELM_MYTH_SOVEREIGN)) {
            event.setAmount((int) Math.ceil(event.getAmount() * 1.35));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionEffect(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        PotionEffect next = event.getNewEffect();
        if (next == null || next.getDuration() <= 10) return;
        if (!hasImprint(player.getInventory().getHelmet(), Imprint.HELM_MYTH_PURIFICATION)) return;
        PotionEffectType t = next.getType();
        if (t == PotionEffectType.POISON || t == PotionEffectType.WITHER
                || t == PotionEffectType.BLINDNESS || t == PotionEffectType.DARKNESS) {
            if (event.getCause() == EntityPotionEffectEvent.Cause.PLUGIN) return;
            int shortened = Math.max(10, (int) Math.round(next.getDuration() * 0.40));
            event.setCancelled(true);
            player.addPotionEffect(new PotionEffect(t, shortened, next.getAmplifier(), next.isAmbient(), next.hasParticles(), next.hasIcon()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return;
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();

        // 투구 신화 [천리안의 성관]: 웅크리기 시 10칸 적대 몹 발광 탐지 (쿨 15초)
        if (hasImprint(player.getInventory().getHelmet(), Imprint.HELM_MYTH_OMNISCIENCE)
                && now >= omniscienceCooldowns.getOrDefault(player.getUniqueId(), 0L)) {
            int found = 0;
            for (Entity e : player.getNearbyEntities(10.0, 8.0, 10.0)) {
                if (e instanceof Monster mob && !isForgeNpc(mob)) {
                    mob.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 80, 0));
                    found++;
                }
            }
            if (found > 0) {
                omniscienceCooldowns.put(player.getUniqueId(), now + 15_000L);
                player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.7f, 1.4f);
                player.sendActionBar(plainBold("[천리안의 성관] 주변 10칸 적대 몹 " + found + "마리 포착!", NamedTextColor.RED));
            }
        }

        // 부츠 신화 [천공의 비상화]: 웅크린 상태 + 공중 도약 부스트 (쿨 8초)
        if (hasImprint(player.getInventory().getBoots(), Imprint.BOOT_MYTH_SKYSTRIDER)
                && !player.isOnGround()
                && now >= skystriderCooldowns.getOrDefault(player.getUniqueId(), 0L)) {
            skystriderCooldowns.put(player.getUniqueId(), now + 8_000L);
            Vector boost = player.getLocation().getDirection().multiply(0.55).setY(0.82);
            if (Double.isFinite(boost.getX())) player.setVelocity(boost);
            player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 16, 0.4, 0.1, 0.4, 0.08);
            player.playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.7f, 1.2f);
            player.sendActionBar(plainBold("[천공의 비상화!] 도약 부스트!", NamedTextColor.AQUA));
        }
    }

    // =========================================================================
    // 몹 처치: 인챈트 책 전환 · 가축 약탈 I 상한 · 풍요의 사냥 캡 (6%/3%/가축 0%)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof Player) return;

        List<ItemStack> drops = event.getDrops();
        for (int i = 0; i < drops.size(); i++) {
            ItemStack d = drops.get(i);
            if (d == null || d.getType().isAir()) continue;
            if (convertLootBooks && d.getType() == Material.ENCHANTED_BOOK) {
                drops.set(i, createForgeTicket(d.getAmount()));
            } else if (stripVanillaGear && !isForgedItem(d) && !d.getEnchantments().isEmpty()) {
                drops.set(i, stripEnchants(d));
            }
        }

        Player killer = victim.getKiller();
        int lootingTier = 0;
        boolean hasDoubleLoot = false;
        ItemStack wep = null;

        RangedHitInfo rInfo = lastRangedHit.remove(victim.getUniqueId());
        if (killer != null) {
            wep = killer.getInventory().getItemInMainHand();
            if (isForgedItem(wep)) {
                EquipSub sub = getEquipSub(wep);
                if (sub == EquipSub.MELEE || sub == EquipSub.AXE) {
                    incrementGrowthStat(killer, wep);
                    if (hasImprint(wep, Imprint.MELEE_SWIFT)) {
                        killer.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false, true));
                    }
                    lootingTier = hasImprint(wep, Imprint.MELEE_LOOTING_3) ? 3
                            : (hasImprint(wep, Imprint.MELEE_LOOTING_2) ? 2 : (hasImprint(wep, Imprint.MELEE_LOOTING_1) ? 1 : 0));
                    hasDoubleLoot = hasImprint(wep, Imprint.MELEE_DOUBLE_LOOT);
                }
            }
        }
        if (rInfo != null && System.currentTimeMillis() < rInfo.expiresAt) {
            if (rInfo.lootingTier > lootingTier) lootingTier = rInfo.lootingTier;
            if (rInfo.doubleLoot) hasDoubleLoot = true;
            if (killer == null) killer = Bukkit.getPlayer(rInfo.shooterUuid);
        }

        if (killer == null || isLivestock(victim.getType())) return; // 가축은 약탈 I 상한 & 풍요 0%!

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        // 몬스터 전용 약탈 II/III 추가 드롭 보정 (희귀 전리품은 바닐라 수준으로 정교하게 캡!)
        if (lootingTier >= 2 && !drops.isEmpty()) {
            double normalChance = (lootingTier == 3) ? 0.35 : 0.18;
            double rareChance = (lootingTier == 3) ? 0.125 : 0.0625;
            for (ItemStack d : drops) {
                if (d == null || d.getType().isAir() || isTicket(d, forgeTicketKey) || d.getMaxStackSize() == 1) continue;
                Material dt = d.getType();
                double ch = (dt == Material.SHULKER_SHELL || dt == Material.GHAST_TEAR || dt == Material.BLAZE_ROD
                        || dt == Material.BREEZE_ROD || dt == Material.ENDER_PEARL) ? rareChance : normalChance;
                if (rng.nextDouble() < ch) {
                    d.setAmount(Math.min(d.getMaxStackSize(), d.getAmount() + 1));
                }
            }
        }

        // 풍요의 사냥 빨간색 캡 (일반 6% / 보스·셜커 3%)
        if (hasDoubleLoot) {
            double cap = isBossOrShulker(victim.getType()) ? 0.03 : 0.06;
            if (rng.nextDouble() < cap) {
                List<ItemStack> extras = new ArrayList<>();
                for (ItemStack d : drops) {
                    if (d == null || d.getType().isAir() || isTicket(d, forgeTicketKey)) continue;
                    extras.add(d.clone());
                }
                drops.addAll(extras);
                killer.sendActionBar(plainBold("[풍요의 사냥!] 전리품 2배!", NamedTextColor.GOLD));
            }
        }
    }

    // =========================================================================
    // 낚싯대 각인 효과 (MegaFish 연동!)
    // =========================================================================

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        ItemStack rod = player.getInventory().getItemInMainHand();
        if (rod.getType() != Material.FISHING_ROD) rod = player.getInventory().getItemInOffHand();
        if (rod.getType() != Material.FISHING_ROD || !isForgedItem(rod)) return;

        if (event.getState() == PlayerFishEvent.State.BITE && hasImprint(rod, Imprint.ROD_ALERT)) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.7f);
            player.sendActionBar(plainBold("[입질 감지!] 지금 당기세요!", NamedTextColor.AQUA));
            return;
        }
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        incrementGrowthStat(player, rod);
        if (hasImprint(rod, Imprint.ROD_EXP)) event.setExpToDrop(event.getExpToDrop() + 4);
        if (hasImprint(rod, Imprint.ROD_SATING) && rng.nextDouble() < 0.10) feedPlayer(player, 1, 1.0f);
        if (hasImprint(rod, Imprint.ROD_MASTER_LINE)) {
            event.setExpToDrop(event.getExpToDrop() + 6);
            if (rng.nextDouble() < 0.15) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 0, true, false, true));
            }
        }
        if (hasImprint(rod, Imprint.ROD_TREASURE) && rng.nextDouble() < 0.003) {
            if (rng.nextDouble() < 0.17) giveRewardItem(player, createForgeTicket(1));
            else giveRewardItem(player, new ItemStack(Material.GOLD_NUGGET, rng.nextInt(2, 5)));
            player.sendActionBar(plainBold("[보물 감각!] 행운의 추가 전리품!", NamedTextColor.GOLD));
        }
        // 낚싯대 신화 [심해 해류술사의 지팡이]: 25% 주변 6칸 아군 치유(+2 HP) & 0.6% 보물/뽑기권
        if (hasImprint(rod, Imprint.ROD_MYTH_TIDAL_ORACLE)) {
            if (rng.nextDouble() < 0.25) {
                for (Entity near : player.getNearbyEntities(6.0, 4.0, 6.0)) {
                    if (near instanceof Player ally) {
                        AttributeInstance maxA = ally.getAttribute(Attribute.MAX_HEALTH);
                        double maxHp = (maxA != null) ? maxA.getValue() : 20.0;
                        ally.setHealth(Math.min(maxHp, ally.getHealth() + 2.0));
                        ally.getWorld().spawnParticle(Particle.HEART, ally.getLocation().add(0, 1.5, 0), 3, 0.3, 0.3, 0.3, 0.02);
                    }
                }
                AttributeInstance selfMax = player.getAttribute(Attribute.MAX_HEALTH);
                double sMax = (selfMax != null) ? selfMax.getValue() : 20.0;
                player.setHealth(Math.min(sMax, player.getHealth() + 2.0));
            }
            if (rng.nextDouble() < 0.006) {
                if (rng.nextDouble() < 0.25) giveRewardItem(player, createForgeTicket(1));
                else giveRewardItem(player, new ItemStack(Material.GOLD_INGOT, rng.nextInt(1, 3)));
                player.sendActionBar(plainBold("[해류술사의 축복!] 심해 보물 인양!", NamedTextColor.RED));
            }
        }
        if (hasImprint(rod, Imprint.ROD_ANTI_JUNK) && event.getCaught() instanceof Item caughtItem) {
            if (isJunkLoot(caughtItem.getItemStack().getType()) && rng.nextDouble() < 0.35) {
                caughtItem.setItemStack(new ItemStack(rng.nextBoolean() ? Material.COD : Material.SALMON));
            }
        }
    }

    private boolean isJunkLoot(Material m) {
        return m == Material.BOWL || m == Material.LEATHER_BOOTS || m == Material.STICK
                || m == Material.STRING || m == Material.BONE || m == Material.ROTTEN_FLESH
                || m == Material.TRIPWIRE_HOOK || m == Material.INK_SAC || m == Material.LILY_PAD;
    }

    private boolean isUndead(EntityType t) {
        return switch (t) {
            case ZOMBIE, HUSK, DROWNED, ZOMBIE_VILLAGER, ZOMBIFIED_PIGLIN, ZOGLIN,
                 SKELETON, STRAY, WITHER_SKELETON, BOGGED, PHANTOM, WITHER -> true;
            default -> false;
        };
    }

    private boolean isLivestock(EntityType t) {
        return switch (t) {
            case COW, MOOSHROOM, SHEEP, PIG, CHICKEN, RABBIT, GOAT -> true;
            default -> false;
        };
    }

    private boolean isRealmMob(EntityType t) {
        return switch (t) {
            case BLAZE, GHAST, PIGLIN, PIGLIN_BRUTE, HOGLIN, MAGMA_CUBE, WITHER_SKELETON,
                 ENDERMAN, SHULKER, ENDERMITE, ENDER_DRAGON -> true;
            default -> false;
        };
    }

    private boolean isBossOrShulker(EntityType t) {
        return t == EntityType.SHULKER || t == EntityType.WITHER || t == EntityType.ENDER_DRAGON || t == EntityType.WARDEN;
    }

    /**
     * 보스/중간보스 여부 판별 (처형인의 심판 등 즉결 처형 효과 완전 면역!)
     * - 바닐라 보스 + DungeonRPG 연동 PDC(dungeonrpg:boss_tier) + 스코어보드 태그 호환
     */
    private boolean isBossOrMiniBoss(LivingEntity entity) {
        if (entity == null) return false;
        EntityType t = entity.getType();
        if (t == EntityType.ENDER_DRAGON || t == EntityType.WITHER
                || t == EntityType.WARDEN || t == EntityType.ELDER_GUARDIAN) {
            return true;
        }
        String tier = entity.getPersistentDataContainer().get(dungeonBossKey, PersistentDataType.STRING);
        if (tier != null && !tier.isBlank()) return true;
        Set<String> tags = entity.getScoreboardTags();
        return tags.contains("dungeon_boss") || tags.contains("dungeon_miniboss");
    }

    // 방어구 & 무기 공속 실시간 동기화 (기본 방어력은 절대 건드리지 않음!)
    private void syncPlayerArmorEffects(Player player, long now) {
        double speedBonus = 0.0;
        double hpBonus = 0.0;
        double kbRes = 0.0;

        ItemStack helm = player.getInventory().getHelmet();
        ItemStack chest = player.getInventory().getChestplate();
        ItemStack legs = player.getInventory().getLeggings();
        ItemStack boots = player.getInventory().getBoots();

        for (ItemStack piece : new ItemStack[]{helm, chest, legs, boots}) {
            if (!isForgedItem(piece)) continue;
            int lvl = getEnhanceLevel(piece);
            if (lvl >= 10) speedBonus += 0.025;
            else if (lvl >= 5) speedBonus += 0.0125;
            if (lvl >= 6) hpBonus += 0.5;
        }
        if (hasImprint(helm, Imprint.HELM_NIGHT_VISION) || hasImprint(helm, Imprint.HELM_MYTH_SOVEREIGN)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 320, 0, true, false, false));
        }
        if (hasImprint(helm, Imprint.HELM_MYTH_SOVEREIGN) && player.isInWater()) {
            player.setRemainingAir(player.getMaximumAir());
        }
        if (hasImprint(chest, Imprint.CHEST_VITALITY)) hpBonus += 2.0;
        if (hasImprint(chest, Imprint.CHEST_IRON_WILL)) {
            hpBonus += 4.0;
            kbRes += 0.35;
        }
        if (hasImprint(chest, Imprint.CHEST_MYTH_DRAGONBLOOD)) hpBonus += 6.0;
        if (hasImprint(chest, Imprint.CHEST_REGEN_REST) && (now - lastCombatMap.getOrDefault(player.getUniqueId(), 0L) > 8_000L)) {
            AttributeInstance maxA = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxA != null && player.getHealth() < maxA.getValue() && player.getHealth() > 0) {
                player.setHealth(Math.min(maxA.getValue(), player.getHealth() + 0.5));
            }
        }
        if (hasImprint(legs, Imprint.LEG_STRIDE)) speedBonus += 0.04;
        if (hasImprint(legs, Imprint.LEG_AGILITY)) {
            speedBonus += 0.03;
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 60, 0, true, false, false));
        }
        if (hasImprint(legs, Imprint.LEG_DASH)) speedBonus += 0.07;
        if (hasImprint(legs, Imprint.LEG_TITAN_STEP)) kbRes += 0.40;
        if (hasImprint(legs, Imprint.LEG_MYTH_ZEPHYR)) {
            speedBonus += 0.12;
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 60, 0, true, false, false));
        }
        if (hasImprint(legs, Imprint.LEG_MYTH_ATLAS_WARD)) kbRes += 0.60;
        if (hasImprint(boots, Imprint.BOOT_MYTH_GLACIER_LORD)) {
            Material below = player.getLocation().getBlock().getRelative(BlockFace.DOWN).getType();
            if (below == Material.ICE || below == Material.PACKED_ICE || below == Material.BLUE_ICE || player.isInWater()) {
                speedBonus += 0.10;
            }
        }

        updateTransientModifier(player.getAttribute(Attribute.MOVEMENT_SPEED), modSpeedKey,
                speedBonus, AttributeModifier.Operation.MULTIPLY_SCALAR_1);
        updateTransientModifier(player.getAttribute(Attribute.MAX_HEALTH), modHealthKey,
                hpBonus, AttributeModifier.Operation.ADD_NUMBER);
        updateTransientModifier(player.getAttribute(Attribute.KNOCKBACK_RESISTANCE), modKbResKey,
                Math.min(0.85, kbRes), AttributeModifier.Operation.ADD_NUMBER);

        // 구버전 툴팁/인챈트 자동 최신화 (이미 강화된 활·철퇴·삼지창을 손에 들기만 해도 자동 갱신!)
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        int mainLvl = isForgedItem(mainHand) ? getEnhanceLevel(mainHand) : 0;
        if (mainLvl > 0 && mainHand != null && mainHand.hasItemMeta()) {
            EquipSub heldSub = getEquipSub(mainHand);
            if (heldSub == EquipSub.RANGED || mainHand.getType() == Material.MACE || mainHand.getType() == Material.TRIDENT) {
                String expected = describeLevelTraits(heldSub, mainHand.getType(), mainLvl);
                List<Component> curLore = mainHand.getItemMeta().lore();
                boolean needsRefresh = true;
                if (curLore != null && !expected.isEmpty()) {
                    for (Component c : curLore) {
                        if (net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(c).contains(expected)) {
                            needsRefresh = false;
                            break;
                        }
                    }
                }
                if (needsRefresh) {
                    applyEnhancementsToItem(mainHand, mainLvl, getImprint(mainHand, 1), getImprint(mainHand, 2), getImprint(mainHand, 3));
                }
            }
        }
        double atkSpeedBonus = 0.0;
        if (mainLvl >= 6 && mainHand != null) {
            Material mType = mainHand.getType();
            if (mType.name().endsWith("_SWORD")) {
                atkSpeedBonus = (mainLvl - 5) * 0.05;
            } else if (mType == Material.TRIDENT) {
                atkSpeedBonus = switch (mainLvl) {
                    case 6 -> 0.05;
                    case 7 -> 0.08;
                    case 8 -> 0.10;
                    case 9 -> 0.12;
                    default -> 0.15;
                };
            }
        }
        updateTransientModifier(player.getAttribute(Attribute.ATTACK_SPEED), modAtkSpeedKey,
                atkSpeedBonus, AttributeModifier.Operation.MULTIPLY_SCALAR_1);
    }

    private void updateTransientModifier(AttributeInstance attr, NamespacedKey key,
                                         double amount, AttributeModifier.Operation op) {
        if (attr == null) return;
        AttributeModifier existing = attr.getModifier(key);
        if (existing != null && Math.abs(existing.getAmount() - amount) < 0.0001) return;
        if (existing != null) attr.removeModifier(key);
        if (amount > 0.0) {
            attr.addTransientModifier(new AttributeModifier(key, amount, op));
        }
    }

    private void clearArmorModifiers(Player player) {
        AttributeInstance sp = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (sp != null) sp.removeModifier(modSpeedKey);
        AttributeInstance asp = player.getAttribute(Attribute.ATTACK_SPEED);
        if (asp != null) asp.removeModifier(modAtkSpeedKey);
        AttributeInstance kb = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (kb != null) kb.removeModifier(modKbResKey);
        AttributeInstance hp = player.getAttribute(Attribute.MAX_HEALTH);
        if (hp != null) {
            hp.removeModifier(modHealthKey);
            if (player.getHealth() > hp.getValue()) player.setHealth(Math.max(1.0, hp.getValue()));
        }
    }

    // =========================================================================
    // 대장장이 NPC 소환 · 제거 · 보호 (Paper 26.3 Mannequin + 구버전 Villager 호환)
    // =========================================================================

    private void spawnForgeNpc(Player player) {
        npcHelper.spawnMannequinBlacksmith(player, npcDisplayName, npcSubtitle, npcSkinName, npcSkinTexture, npcSkinSignature);
    }

    private void removeLookedForgeNpc(Player player) {
        npcHelper.removeLookedForgeNpc(player);
    }

    private void removeNpcLabels(Entity entity) {
        npcHelper.removeNpcLabels(entity);
    }

    private boolean isForgeNpc(Entity e) {
        return npcHelper != null && npcHelper.isForgeNpc(e);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Entity target = event.getRightClicked();
        if (isForgeNpc(target)) {
            event.setCancelled(true);
            if (event.getHand() != EquipmentSlot.HAND) return;
            Player player = event.getPlayer();
            selectDefaultHeldSlot(player);
            openForgeEntry(player);
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.45f, 1.25f);
            return;
        }
        if (target instanceof Villager villager && villager.hasAI()) {
            sanitizeVillagerTrades(villager);
        }
    }

    @EventHandler
    public void onNpcDamage(EntityDamageEvent e) {
        if (isForgeNpc(e.getEntity())) e.setCancelled(true);
    }

    @EventHandler
    public void onNpcCombust(EntityCombustEvent e) {
        if (isForgeNpc(e.getEntity())) e.setCancelled(true);
    }

    @EventHandler
    public void onNpcTransform(EntityTransformEvent e) {
        if (isForgeNpc(e.getEntity())) e.setCancelled(true);
    }

    @EventHandler
    public void onNpcCareer(VillagerCareerChangeEvent e) {
        if (isForgeNpc(e.getEntity())) e.setCancelled(true);
    }

    @EventHandler
    public void onNpcVehicleEnter(VehicleEnterEvent e) {
        if (isForgeNpc(e.getEntered())) e.setCancelled(true);
    }

    @EventHandler
    public void onNpcDeath(EntityDeathEvent e) {
        if (isForgeNpc(e.getEntity())) removeNpcLabels(e.getEntity());
    }

    // =========================================================================
    // GUI 시스템 (메인 / 강화 / 각인 3슬롯 / 결과 선택 / 지정 선택 / 목장 교환 / 도감)
    // =========================================================================

    private void selectDefaultHeldSlot(Player player) {
        int held = player.getInventory().getHeldItemSlot();
        if (getEquipSub(player.getInventory().getItem(held)) != null) {
            selectedSlots.put(player.getUniqueId(), held);
        }
    }

    private ItemStack getTargetItem(Player player) {
        Integer slot = selectedSlots.get(player.getUniqueId());
        if (slot == null || slot < 0 || slot > 35) return null;
        ItemStack item = player.getInventory().getItem(slot);
        return getEquipSub(item) != null ? item : null;
    }

    private void openForgeEntry(Player player) {
        if (pendingGachaMap.containsKey(player.getUniqueId())) openGachaConfirmGui(player);
        else openMainGui(player);
    }

    private void openMainGui(Player player) {
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.MAIN, 1);
        Inventory inv = Bukkit.createInventory(h, 45, plainBold("✦ CustomForge 대장간 v1.2 ✦", NamedTextColor.GOLD));
        h.setInventory(inv);
        renderMainGui(h, player);
        player.openInventory(inv);
    }

    private void openEnhanceGui(Player player) {
        if (getTargetItem(player) == null) {
            player.sendMessage(errorMsg("강화할 장비를 손에 들거나 인벤토리에서 클릭해 주세요!"));
            return;
        }
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.ENHANCE, 1);
        Inventory inv = Bukkit.createInventory(h, 36, plainBold("장비 강화 (0 ~ +10)", NamedTextColor.AQUA));
        h.setInventory(inv);
        renderEnhanceGui(h, player);
        player.openInventory(inv);
    }

    private void openGachaGui(Player player) {
        if (pendingGachaMap.containsKey(player.getUniqueId())) {
            openGachaConfirmGui(player);
            return;
        }
        if (getTargetItem(player) == null) {
            player.sendMessage(errorMsg("각인할 장비를 손에 들거나 인벤토리에서 클릭해 주세요!"));
            return;
        }
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.GACHA, 1);
        Inventory inv = Bukkit.createInventory(h, 45, plainBold("대장간 각인 뽑기 (3슬롯)", NamedTextColor.LIGHT_PURPLE));
        h.setInventory(inv);
        renderGachaGui(h, player);
        player.openInventory(inv);
    }

    private void openGachaConfirmGui(Player player) {
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.GACHA_CONFIRM, 1);
        Inventory inv = Bukkit.createInventory(h, 27, plainBold("각인 결과 선택!", NamedTextColor.GOLD));
        h.setInventory(inv);
        renderGachaConfirmGui(h, player);
        player.openInventory(inv);
    }

    private void openSelectorGui(Player player, int targetSlot) {
        ItemStack target = getTargetItem(player);
        if (target == null) {
            openMainGui(player);
            return;
        }
        int safeSlot = isSlotUnlocked(target, targetSlot) ? targetSlot : 1;
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.SELECTOR, safeSlot);
        Inventory inv = Bukkit.createInventory(h, 45, plainBold("지정 각인 선택 (120회 천장)", NamedTextColor.GOLD));
        h.setInventory(inv);
        renderSelectorGui(h, player);
        player.openInventory(inv);
    }

    private void openRanchGui(Player player) {
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.RANCH, 1);
        Inventory inv = Bukkit.createInventory(h, 27, plainBold("목장 물자 교환소 (일일 한도)", NamedTextColor.GREEN));
        h.setInventory(inv);
        renderRanchGui(h, player);
        player.openInventory(inv);
    }

    private void openGuideGui(Player player) {
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.GUIDE, 1);
        Inventory inv = Bukkit.createInventory(h, 27, plainBold("강화 · 각인 · 신화 도감", NamedTextColor.DARK_AQUA));
        h.setInventory(inv);
        renderGuideGui(h, player);
        player.openInventory(inv);
    }

    private void openMythicCodexGui(Player player, boolean showAll, int page) {
        ForgeGuiHolder h = new ForgeGuiHolder(GuiType.MYTHIC_CODEX, 3);
        h.codexShowAll = showAll;
        h.codexPage = Math.max(0, page);
        Inventory inv = Bukkit.createInventory(h, 54, plainBold("✦ 영구 신화 각인 도감 (36종) ✦", NamedTextColor.RED));
        h.setInventory(inv);
        renderMythicCodexGui(h, player);
        player.openInventory(inv);
    }

    private void renderMainGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);
        inv.setItem(0, simpleIcon(Material.ORANGE_STAINED_GLASS_PANE, Component.text(" "), List.of()));
        inv.setItem(8, simpleIcon(Material.ORANGE_STAINED_GLASS_PANE, Component.text(" "), List.of()));

        ItemStack target = getTargetItem(player);
        inv.setItem(4, buildTargetPreview(target, true));

        List<Component> enhLore = new ArrayList<>();
        if (target != null) {
            int cur = getEnhanceLevel(target);
            if (cur >= 10) {
                enhLore.add(plain("이미 최고 단계 (+10)입니다!", NamedTextColor.GOLD));
            } else {
                LevelRule r = levelRules.get(cur + 1);
                enhLore.add(plain("현재: +" + cur + " → 다음: +" + (cur + 1), NamedTextColor.WHITE));
                enhLore.add(plain("비용: " + formatMoney(r.cost), NamedTextColor.YELLOW));
                enhLore.add(plain("성공 " + pct(r.success) + " / 유지 " + pct(r.keep) + " / 하락 " + pct(r.down), NamedTextColor.AQUA));
                if (r.pityLimit > 0) {
                    int artisan = getIntPdc(target, artisanPityKey, 0);
                    enhLore.add(plain("장인의 기운: " + artisan + " / " + r.pityLimit, NamedTextColor.GOLD));
                }
            }
        } else {
            enhLore.add(plain("아래 인벤토리에서 장비를 클릭하세요!", NamedTextColor.GRAY));
        }
        enhLore.add(Component.empty());
        enhLore.add(plain("▶ 클릭하여 강화 창 열기", NamedTextColor.GREEN));
        inv.setItem(10, simpleIcon(Material.ANVIL, plainBold("장비 강화 (0 → +10)", NamedTextColor.AQUA), enhLore));

        int tickets = countTickets(player, forgeTicketKey);
        int legTickets = countTickets(player, legendaryTicketKey);
        int mythTickets = countTickets(player, mythicTicketKey);
        PityData pity = getPity(player.getUniqueId());
        inv.setItem(12, simpleIcon(
                Material.NETHER_STAR,
                plainBold("각인 뽑기 (3슬롯 · 174종)", NamedTextColor.LIGHT_PURPLE),
                List.of(
                        plain("보유 뽑기권: " + tickets + "장", NamedTextColor.GOLD),
                        plain("비용: 뽑기권 1장 (없으면 " + formatMoney(gachaCostMoney) + " + " + gachaCostLevels + "Lv)", NamedTextColor.WHITE),
                        plain("천장: 영웅 " + pity.epicCount + "/" + pityEpicLimit
                                + " · 전설 " + pity.legendaryCount + "/" + pityLegendaryLimit, NamedTextColor.AQUA),
                        plain("지정 선택: " + pity.selectorPoints + "/" + pitySelectorLimit
                                + " | 3번 슬롯 신화 " + String.format(Locale.ROOT, "%.2f%%", chanceMythicSlot3 * 100.0), NamedTextColor.RED),
                        Component.empty(),
                        plain("▶ 클릭하여 각인 뽑기 열기", NamedTextColor.GREEN)
                )
        ));

        long repairCost = calculateRepairCost(target);
        List<Component> repLore = new ArrayList<>();
        if (target == null) {
            repLore.add(plain("먼저 수리할 장비를 선택하세요!", NamedTextColor.GRAY));
        } else if (repairCost <= 0L) {
            repLore.add(plain("내구도가 이미 가득 차 있습니다!", NamedTextColor.GREEN));
        } else {
            int lvl = getEnhanceLevel(target);
            repLore.add(plain("수리 비용: " + formatMoney(repairCost) + (lvl >= 9 ? " (+9 반값 할인!)" : ""), NamedTextColor.YELLOW));
            repLore.add(plain("강화·각인·칭호를 안전하게 유지하며 수리합니다.", NamedTextColor.GRAY));
            repLore.add(Component.empty());
            repLore.add(plain("▶ 클릭하여 즉시 수리", NamedTextColor.GREEN));
        }
        inv.setItem(14, simpleIcon(Material.IRON_INGOT, plainBold("장비 수리", NamedTextColor.WHITE), repLore));

        RanchData rData = getTodayRanch(player.getUniqueId());
        inv.setItem(16, simpleIcon(
                Material.HAY_BLOCK,
                plainBold("목장 물자 교환소 (일일 부업)", NamedTextColor.GREEN),
                List.of(
                        plain("우유·달걀·양털·가죽·벌집·토끼 발로", NamedTextColor.GRAY),
                        plain("각인 뽑기권 & 하락 방지권을 교환합니다!", NamedTextColor.YELLOW),
                        plain("오늘 남은 한도: 신선 " + Math.max(0, ranchFreshLimit - rData.freshUsed)
                                + " · 토끼 " + Math.max(0, ranchRabbitLimit - rData.rabbitUsed)
                                + " · 프리미엄 " + Math.max(0, ranchPremiumLimit - rData.premiumUsed), NamedTextColor.AQUA),
                        Component.empty(),
                        plain("▶ 클릭하여 교환소 열기", NamedTextColor.GREEN)
                )
        ));

        // 3행: 영구 신화 도감(20) · +7~+10 스킨 ON/OFF 토글(22) · 전설/신화 랜덤권 사용(24)
        MythicCodexManager.CodexEntry codex = mythicCodex.get(player.getUniqueId());
        ItemStack codexIcon = simpleIcon(
                Material.DRAGON_HEAD,
                plainBold("✦ 영구 신화 각인 도감 ✦", NamedTextColor.RED),
                List.of(
                        plain("해금 현황: " + codex.unlocked.size() + " / " + Imprint.allMythics().size() + "종", NamedTextColor.GOLD),
                        plain("보유 신화 파편: " + codex.fragments + "개 (3개 = 미보유 확정!)", NamedTextColor.AQUA),
                        plain("해금한 신화는 +7 이상 3번 슬롯에 무료 교체 장착!", NamedTextColor.GRAY),
                        Component.empty(),
                        plain("▶ 클릭하여 신화 도감 열기", NamedTextColor.GREEN)
                )
        );
        inv.setItem(20, codexIcon);

        List<Component> skinLore = new ArrayList<>();
        if (target == null) {
            skinLore.add(plain("먼저 장비를 선택하세요!", NamedTextColor.GRAY));
        } else {
            int tLvl = getEnhanceLevel(target);
            boolean off = skinHelper.isSkinDisabled(target);
            skinLore.add(plain("현재 단계: " + skinHelper.describeSkinStage(tLvl), NamedTextColor.AQUA));
            skinLore.add(plain("장비 스킨 상태: " + (off ? "OFF (바닐라 외형)" : "ON (진화 외형)"),
                    off ? NamedTextColor.RED : NamedTextColor.GREEN));
            if (!skinHelper.isSkinsEnabled()) {
                skinLore.add(plain("※ 서버 리소스팩 활성화 전 대기 상태입니다.", NamedTextColor.DARK_GRAY));
            }
            skinLore.add(Component.empty());
            skinLore.add(plain("▶ 클릭하여 이 장비 스킨 ON / OFF 전환", NamedTextColor.YELLOW));
        }
        inv.setItem(22, simpleIcon(
                (target != null && !skinHelper.isSkinDisabled(target)) ? Material.SPYGLASS : Material.TINTED_GLASS,
                plainBold("장비 외형 스킨 (+7 ~ +10)", NamedTextColor.AQUA),
                skinLore
        ));

        inv.setItem(24, simpleIcon(
                Material.ENCHANTED_GOLDEN_APPLE,
                plainBold("★ 전설 / 신화 랜덤권 사용 ★", NamedTextColor.GOLD),
                List.of(
                        plain("보유 전설 각인 랜덤권: " + legTickets + "장", NamedTextColor.GOLD),
                        plain("보유 신화 각인 랜덤권: " + mythTickets + "장", NamedTextColor.RED),
                        Component.empty(),
                        plain("▶ 좌클릭: 전설 각인 랜덤권 1장 사용", NamedTextColor.YELLOW),
                        plain("▶ 우클릭: 신화 각인 랜덤권 1장 사용", NamedTextColor.LIGHT_PURPLE)
                )
        ));

        int pCount = countTickets(player, protectTicketKey);
        inv.setItem(29, simpleIcon(
                Material.AMETHYST_SHARD,
                plainBold("강화 하락 방지권 구매", NamedTextColor.LIGHT_PURPLE),
                List.of(
                        plain("가격: 1장 " + formatMoney(protectTicketPrice), NamedTextColor.GOLD),
                        plain("보유 수량: " + pCount + "장", NamedTextColor.AQUA),
                        plain("+7 시도부터 수학적으로 무조건 이득!", NamedTextColor.YELLOW),
                        Component.empty(),
                        plain("▶ 좌클릭: 1장 / Shift+좌클릭: 5장", NamedTextColor.GREEN)
                )
        ));

        inv.setItem(31, simpleIcon(
                Material.SUNFLOWER,
                plainBold("내 지갑 & 티켓", NamedTextColor.YELLOW),
                List.of(
                        plain("연동 경제: " + getEconomyName(), NamedTextColor.GRAY),
                        plain("보유 잔고: " + formatMoney(getBalance(player)), NamedTextColor.GREEN),
                        plain("경험치 레벨: Lv." + player.getLevel(), NamedTextColor.AQUA),
                        plain("뽑기권: " + tickets + "장 | 방지권: " + pCount + "장", NamedTextColor.GOLD)
                )
        ));

        inv.setItem(33, simpleIcon(
                Material.BOOK,
                plainBold("강화 · 스킬 · 캡 도감", NamedTextColor.AQUA),
                List.of(plain("비용·천장·곡괭이 피버·3타 스킬 요약", NamedTextColor.GRAY))
        ));

        inv.setItem(40, simpleIcon(Material.BARRIER, plain("닫기", NamedTextColor.RED), List.of()));
    }

    private void renderEnhanceGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        ItemStack target = getTargetItem(player);
        inv.setItem(4, buildTargetPreview(target, true));
        if (target == null) {
            inv.setItem(30, simpleIcon(Material.OAK_DOOR, plain("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
            return;
        }

        int cur = getEnhanceLevel(target);
        EquipSub sub = getEquipSub(target);

        if (cur >= 10) {
            inv.setItem(13, simpleIcon(Material.GOLD_BLOCK, plainBold("★ 최고 강화 달성 (+10) ★", NamedTextColor.GOLD),
                    List.of(plain(describeLevelTraits(sub, target.getType(), 10), NamedTextColor.YELLOW))));
            inv.setItem(22, simpleIcon(Material.BARRIER, plain("더 이상 강화할 수 없습니다", NamedTextColor.GRAY), List.of()));
        } else {
            LevelRule rule = levelRules.get(cur + 1);
            boolean useProtect = protectToggleMap.getOrDefault(player.getUniqueId(), false);
            int pTickets = countTickets(player, protectTicketKey);
            int artisan = getIntPdc(target, artisanPityKey, 0);
            boolean guaranteed = rule.pityLimit > 0 && artisan >= rule.pityLimit;

            List<Component> infoLore = new ArrayList<>();
            infoLore.add(plain("비용: " + formatMoney(rule.cost), NamedTextColor.GOLD));
            if (guaranteed) {
                infoLore.add(plainBold("★ 장인의 기운 만충! 100% 확정 성공! ★", NamedTextColor.GOLD));
            } else {
                infoLore.add(plain("성공 확률: " + pct(rule.success), NamedTextColor.GREEN));
                infoLore.add(plain("유지 확률: " + pct(rule.keep), NamedTextColor.YELLOW));
                infoLore.add(plain("하락 확률: " + (rule.down > 0 ? pct(rule.down) : "없음 (안전!)"), rule.down > 0 ? NamedTextColor.RED : NamedTextColor.GRAY));
                if (rule.pityLimit > 0) {
                    infoLore.add(plain("장인의 기운(실패 천장): " + artisan + " / " + rule.pityLimit, NamedTextColor.GOLD));
                }
            }
            infoLore.add(Component.empty());
            infoLore.add(plain("다음 단계 효과:", NamedTextColor.GRAY));
            infoLore.add(plain(describeLevelTraits(sub, target.getType(), cur + 1), NamedTextColor.YELLOW));
            inv.setItem(12, simpleIcon(Material.EXPERIENCE_BOTTLE, plainBold("+" + cur + " → +" + (cur + 1) + " 강화 정보", NamedTextColor.AQUA), infoLore));

            List<Component> pLore = new ArrayList<>();
            pLore.add(plain("보유 하락 방지권: " + pTickets + "장 (" + formatMoney(protectTicketPrice) + ")", NamedTextColor.AQUA));
            if (rule.down <= 0.0 || guaranteed) {
                pLore.add(plain("이번 시도는 방지권이 소모되지 않습니다!", NamedTextColor.GREEN));
            } else {
                pLore.add(plain("ON 시 시도할 때 1장을 소모해 하락을 막습니다.", NamedTextColor.GRAY));
                pLore.add(plain(cur + 1 >= 7 ? "★ 추천: +7부터 ON 무조건 이득!" : "참고: +7부터 사용 권장",
                        cur + 1 >= 7 ? NamedTextColor.GOLD : NamedTextColor.DARK_GRAY));
            }
            pLore.add(Component.empty());
            pLore.add(plain("▶ 클릭하여 ON / OFF 전환", NamedTextColor.YELLOW));
            inv.setItem(14, simpleIcon(
                    useProtect ? Material.LIME_DYE : Material.GRAY_DYE,
                    plainBold("하락 방지권: " + (useProtect ? "ON" : "OFF"), useProtect ? NamedTextColor.GREEN : NamedTextColor.GRAY),
                    pLore
            ));

            inv.setItem(22, simpleIcon(
                    Material.GOLD_BLOCK,
                    plainBold(guaranteed ? "[ 장인의 기운으로 확정 강화! ]" : "[ 지금 +" + (cur + 1) + " 강화 도전! ]", NamedTextColor.GOLD),
                    List.of(
                            plain("결제: " + formatMoney(rule.cost), NamedTextColor.YELLOW),
                            plain("방지권: " + (!guaranteed && rule.down > 0 && useProtect ? "1장 소모 예정" : "미사용"),
                                    !guaranteed && rule.down > 0 && useProtect ? NamedTextColor.LIGHT_PURPLE : NamedTextColor.GRAY)
                    )
            ));
        }

        inv.setItem(30, simpleIcon(Material.OAK_DOOR, plain("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
        inv.setItem(31, simpleIcon(Material.SUNFLOWER, plainBold("내 잔고: " + formatMoney(getBalance(player)), NamedTextColor.GREEN), List.of()));
    }

    private void renderGachaGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        ItemStack target = getTargetItem(player);
        inv.setItem(4, buildTargetPreview(target, true));
        if (target == null) {
            inv.setItem(36, simpleIcon(Material.OAK_DOOR, plain("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
            return;
        }

        int tickets = countTickets(player, forgeTicketKey);
        PityData pity = getPity(player.getUniqueId());
        String costDesc = tickets > 0 ? "뽑기권 1장 소모 (보유 " + tickets + "장)"
                : (formatMoney(gachaCostMoney) + " + Lv." + gachaCostLevels);

        int[] slotPos = {11, 13, 15};
        for (int s = 1; s <= 3; s++) {
            boolean unlocked = isSlotUnlocked(target, s);
            if (!unlocked) {
                int req = (s == 2) ? 4 : 7;
                inv.setItem(slotPos[s - 1], simpleIcon(
                        Material.RED_STAINED_GLASS_PANE,
                        plainBold("각인 슬롯 " + s + " 잠김", NamedTextColor.RED),
                        List.of(
                                plain("장비를 +" + req + " 강화하면 무료로 자동 해금됩니다!", NamedTextColor.YELLOW),
                                plain("(유료 해금 없음 · 순수 성장 보상!)", NamedTextColor.DARK_GRAY)
                        )
                ));
            } else {
                Imprint cur = getImprint(target, s);
                Material mat = (s == 1) ? Material.PURPLE_STAINED_GLASS_PANE
                        : (s == 2 ? Material.CYAN_STAINED_GLASS_PANE : Material.YELLOW_STAINED_GLASS_PANE);
                inv.setItem(slotPos[s - 1], simpleIcon(
                        mat,
                        plainBold("각인 슬롯 " + s + " 뽑기", s == 3 ? NamedTextColor.GOLD : NamedTextColor.LIGHT_PURPLE),
                        List.of(
                                formatImprintLine(s, cur, true),
                                Component.empty(),
                                plain("비용: " + costDesc, NamedTextColor.YELLOW),
                                plain("※ 중복 · 같은 계열 · 섬손↔행운 상충 자동 차단!", NamedTextColor.DARK_GRAY),
                                plain("▶ 클릭하여 " + s + "번 칸 각인 뽑기", NamedTextColor.GREEN)
                        )
                ));
            }
        }

        inv.setItem(22, simpleIcon(
                Material.BOOK,
                plainBold("각인 확률 & 천장 안내", NamedTextColor.AQUA),
                List.of(
                        plain("1·2번 슬롯: 일반 55% · 희귀 30% · 영웅 12% · 전설 3%", NamedTextColor.WHITE),
                        plain("3번 슬롯(+7): 신화 " + String.format(Locale.ROOT, "%.2f%%", chanceMythicSlot3 * 100.0) + " 추가! (3번 전용)", NamedTextColor.RED),
                        plain("영웅 천장: " + pity.epicCount + " / " + pityEpicLimit, NamedTextColor.LIGHT_PURPLE),
                        plain("전설 천장: " + pity.legendaryCount + " / " + pityLegendaryLimit, NamedTextColor.GOLD),
                        plain("지정 선택 천장: " + pity.selectorPoints + " / " + pitySelectorLimit, NamedTextColor.GREEN)
                )
        ));

        MythicCodexManager.CodexEntry codex = mythicCodex.get(player.getUniqueId());
        inv.setItem(20, simpleIcon(
                Material.DRAGON_HEAD,
                plainBold("✦ 영구 신화 도감 (" + codex.unlocked.size() + "/36) ✦", NamedTextColor.RED),
                List.of(
                        plain("보유 신화 파편: " + codex.fragments + "개 (3개 = 미보유 확정)", NamedTextColor.GOLD),
                        plain("▶ 클릭하여 3번 슬롯 신화 교체/해금", NamedTextColor.GREEN)
                )
        ));

        boolean canSelect = pity.selectorPoints >= pitySelectorLimit;
        inv.setItem(24, simpleIcon(
                canSelect ? Material.NETHER_STAR : Material.GRAY_DYE,
                plainBold(canSelect ? "★ 지정 각인 선택하기! ★" : "지정 각인 선택권 잠김",
                        canSelect ? NamedTextColor.GOLD : NamedTextColor.GRAY),
                List.of(
                        plain("누적 뽑기: " + pity.selectorPoints + " / " + pitySelectorLimit, NamedTextColor.YELLOW),
                        plain(canSelect ? "원하는 각인 1종을 확정 장착합니다! (120pt 소모)" : "120회마다 원하는 각인 1종 확정 선택!",
                                canSelect ? NamedTextColor.GREEN : NamedTextColor.DARK_GRAY)
                )
        ));

        inv.setItem(31, simpleIcon(Material.SUNFLOWER, plainBold("내 지갑", NamedTextColor.YELLOW),
                List.of(
                        plain("잔고: " + formatMoney(getBalance(player)), NamedTextColor.GREEN),
                        plain("경험치: Lv." + player.getLevel() + " | 뽑기권: " + tickets + "장", NamedTextColor.AQUA)
                )));
        inv.setItem(36, simpleIcon(Material.OAK_DOOR, plain("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
    }

    private void renderGachaConfirmGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.BLACK_STAINED_GLASS_PANE);

        PendingGacha pending = pendingGachaMap.get(player.getUniqueId());
        if (pending == null) {
            openMainGui(player);
            return;
        }
        String oldText = (pending.previousImprint == null) ? "비어 있음"
                : ("[" + pending.previousImprint.rarity.label + "] " + pending.previousImprint.label);

        inv.setItem(11, simpleIcon(
                Material.SHIELD,
                plainBold("[ 현재 각인 유지 ]", NamedTextColor.GRAY),
                List.of(
                        plain("기존 각인: " + oldText, NamedTextColor.WHITE),
                        pending.previousImprint != null ? plain(pending.previousImprint.desc, NamedTextColor.GRAY) : Component.empty(),
                        Component.empty(),
                        plain("▶ 클릭하여 기존 각인 유지", NamedTextColor.YELLOW)
                )
        ));

        Imprint rolled = pending.rolledImprint;
        Material mat = switch (rolled.rarity) {
            case MYTHIC -> Material.DRAGON_HEAD;
            case LEGENDARY -> Material.NETHER_STAR;
            case EPIC -> Material.AMETHYST_CLUSTER;
            case RARE -> Material.DIAMOND;
            default -> Material.IRON_NUGGET;
        };
        ItemStack icon = simpleIcon(
                mat,
                plainBold("[" + rolled.rarity.label + "] " + rolled.label, rolled.rarity.color),
                List.of(
                        plain("효과: " + rolled.desc, NamedTextColor.WHITE),
                        plain("장착 슬롯: " + pending.imprintSlot + "번 칸", NamedTextColor.GRAY),
                        pending.triggeredPity ? plain("★ 천장 확정 보상!", NamedTextColor.GOLD) : Component.empty()
                )
        );
        ItemMeta m = icon.getItemMeta();
        if (m != null) {
            m.setEnchantmentGlintOverride(true);
            icon.setItemMeta(m);
        }
        inv.setItem(13, icon);

        inv.setItem(15, simpleIcon(
                Material.LIME_STAINED_GLASS_PANE,
                plainBold("[ 새 각인 장착! ]", NamedTextColor.GREEN),
                List.of(
                        plain("적용: [" + rolled.rarity.label + "] " + rolled.label, rolled.rarity.color),
                        plain("효과: " + rolled.desc, NamedTextColor.WHITE),
                        Component.empty(),
                        plain("▶ 클릭하여 즉시 장착!", NamedTextColor.GREEN)
                )
        ));
    }

    private void renderSelectorGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        ItemStack target = getTargetItem(player);
        if (target == null) {
            openMainGui(player);
            return;
        }
        EquipSub sub = getEquipSub(target);
        int chosen = holder.selectorSlot;

        // 상단 슬롯 선택 버튼 (1, 2, 3)
        int[] btnPos = {2, 4, 6};
        for (int s = 1; s <= 3; s++) {
            boolean unlocked = isSlotUnlocked(target, s);
            boolean active = (s == chosen);
            inv.setItem(btnPos[s - 1], simpleIcon(
                    !unlocked ? Material.RED_STAINED_GLASS_PANE : (active ? Material.LIME_DYE : Material.GRAY_DYE),
                    plainBold("슬롯 " + s + (active ? " (선택됨)" : ""), !unlocked ? NamedTextColor.RED : (active ? NamedTextColor.GREEN : NamedTextColor.WHITE)),
                    List.of(unlocked ? plain("클릭하여 장착 대상 슬롯 변경", NamedTextColor.GRAY) : plain("잠긴 슬롯", NamedTextColor.DARK_GRAY))
            ));
        }

        // 모든 해당 장비 일반~전설 각인 표시 (10~14개, 신화는 도감/파편 전용)
        List<Imprint> list = Imprint.nonMythicForSub(sub);
        for (int i = 0; i < list.size() && i < SELECTOR_SLOTS.length; i++) {
            Imprint imp = list.get(i);
            boolean blocked = isImprintBlockedOnSlot(target, chosen, imp);
            Material mat = blocked ? Material.BARRIER : switch (imp.rarity) {
                case MYTHIC -> Material.DRAGON_HEAD;
                case LEGENDARY -> Material.NETHER_STAR;
                case EPIC -> Material.AMETHYST_CLUSTER;
                case RARE -> Material.DIAMOND;
                default -> Material.IRON_NUGGET;
            };
            List<Component> lore = new ArrayList<>();
            lore.add(plain("등급: " + imp.rarity.label, imp.rarity.color));
            lore.add(plain("효과: " + imp.desc, NamedTextColor.WHITE));
            lore.add(Component.empty());
            lore.add(blocked ? plain("다른 슬롯과 중복/상충하여 선택 불가!", NamedTextColor.RED)
                    : plain("▶ 클릭하여 슬롯 " + chosen + "에 확정 장착! (120pt 소모)", NamedTextColor.GREEN));
            inv.setItem(SELECTOR_SLOTS[i], simpleIcon(mat, plainBold("[" + imp.rarity.label + "] " + imp.label,
                    blocked ? NamedTextColor.DARK_GRAY : imp.rarity.color), lore));
        }

        inv.setItem(40, simpleIcon(Material.OAK_DOOR, plain("◀ 각인 뽑기로", NamedTextColor.YELLOW), List.of()));
    }

    private void renderRanchGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        RanchData rData = getTodayRanch(player.getUniqueId());
        inv.setItem(4, simpleIcon(
                Material.CLOCK,
                plainBold("목장 물자 교환소 (" + rData.date + ")", NamedTextColor.GOLD),
                List.of(
                        plain("현실 자정(" + ranchZone + ")마다 초기화됩니다.", NamedTextColor.AQUA),
                        plain("침대 수면 스킵으로 초기화되지 않아요!", NamedTextColor.DARK_GRAY),
                        plain("※ 우유 양동이 교환 시 빈 양동이를 돌려드립니다.", NamedTextColor.GREEN)
                )
        ));

        int fLeft = Math.max(0, ranchFreshLimit - rData.freshUsed);
        inv.setItem(11, simpleIcon(
                Material.MILK_BUCKET,
                plainBold("목장 신선 세트 → 뽑기권 1장", fLeft > 0 ? NamedTextColor.GREEN : NamedTextColor.RED),
                List.of(
                        plain("필요: 가죽 12 · 흰 양털 16 · 달걀 32 · 우유 양동이 2", NamedTextColor.WHITE),
                        plain("(빈 양동이 2개 즉시 반환!)", NamedTextColor.DARK_GRAY),
                        plain("오늘 남은 횟수: " + fLeft + " / " + ranchFreshLimit, NamedTextColor.YELLOW),
                        Component.empty(),
                        plain(fLeft > 0 ? "▶ 클릭하여 교환!" : "오늘 한도를 모두 사용했습니다.", fLeft > 0 ? NamedTextColor.GREEN : NamedTextColor.RED)
                )
        ));

        int rLeft = Math.max(0, ranchRabbitLimit - rData.rabbitUsed);
        inv.setItem(13, simpleIcon(
                Material.RABBIT_FOOT,
                plainBold("토끼 행운 부적 → 뽑기권 1장", rLeft > 0 ? NamedTextColor.GREEN : NamedTextColor.RED),
                List.of(
                        plain("필요: 토끼 발 1 · 생 토끼고기 4 · 깃털 12", NamedTextColor.WHITE),
                        plain("오늘 남은 횟수: " + rLeft + " / " + ranchRabbitLimit, NamedTextColor.YELLOW),
                        Component.empty(),
                        plain(rLeft > 0 ? "▶ 클릭하여 교환!" : "오늘 한도를 모두 사용했습니다.", rLeft > 0 ? NamedTextColor.GREEN : NamedTextColor.RED)
                )
        ));

        int pLeft = Math.max(0, ranchPremiumLimit - rData.premiumUsed);
        inv.setItem(15, simpleIcon(
                Material.HONEYCOMB,
                plainBold("프리미엄 꾸러미 → 하락 방지권 1장", pLeft > 0 ? NamedTextColor.LIGHT_PURPLE : NamedTextColor.RED),
                List.of(
                        plain("필요: 가죽 24 · 흰 양털 32 · 벌집 조각 4 · 소고기 16 · 우유 3", NamedTextColor.WHITE),
                        plain("(빈 양동이 3개 즉시 반환!)", NamedTextColor.DARK_GRAY),
                        plain("오늘 남은 횟수: " + pLeft + " / " + ranchPremiumLimit, NamedTextColor.YELLOW),
                        Component.empty(),
                        plain(pLeft > 0 ? "▶ 클릭하여 교환!" : "오늘 한도를 모두 사용했습니다.", pLeft > 0 ? NamedTextColor.GREEN : NamedTextColor.RED)
                )
        ));

        inv.setItem(22, simpleIcon(Material.OAK_DOOR, plain("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
    }

    private void renderGuideGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        List<Component> enhLore = new ArrayList<>();
        for (int lvl = 1; lvl <= 10; lvl++) {
            LevelRule r = levelRules.get(lvl);
            String pStr = r.pityLimit > 0 ? (" · 기운" + r.pityLimit) : "";
            enhLore.add(plain("+" + lvl + "  " + formatMoney(r.cost)
                    + " (" + pct(r.success) + "/" + pct(r.keep) + "/" + pct(r.down) + ")" + pStr, NamedTextColor.WHITE));
        }
        inv.setItem(11, simpleIcon(Material.ANVIL, plainBold("라이트 강화 표 (+1~+10)", NamedTextColor.AQUA), enhLore));

        inv.setItem(13, simpleIcon(Material.DIAMOND_PICKAXE, plainBold("강화 스킬 · 귀속 · 전승", NamedTextColor.GOLD), List.of(
                plain("곡괭이: 효율 7 상한 / +7 성급함·신속·야간투시", NamedTextColor.AQUA),
                plain("  기본 2×2 / Shift+우클릭 3×3 피버 (10/15/20초)", NamedTextColor.WHITE),
                plain("무기: 날카로움 5 상한 / +6~+10 치명·흡혈·공속", NamedTextColor.LIGHT_PURPLE),
                plain("  3타 스킬: +8 화염 / +9 낙뢰 / +10 뇌화 폭발", NamedTextColor.WHITE),
                plain("괭이: +6 1×1 / +8 3×3 / +10 5×5 자동 수확·재파종", NamedTextColor.GREEN),
                plain("방식 2: 사망 보존 & 네더라이트 100% 전승!", NamedTextColor.YELLOW)
        )));

        inv.setItem(15, simpleIcon(Material.NETHER_STAR, plainBold("각인 174종 · 신화 36종 · 캡", NamedTextColor.LIGHT_PURPLE), List.of(
                plain("기존 138종 + 신화 36종 (3번 슬롯 전용!)", NamedTextColor.RED),
                plain("영구 신화 도감 · 중복 시 파편 1개 (3개 확정 해금)", NamedTextColor.GOLD),
                plain("천장: 20회 영웅 / 60회 전설 / 120회 지정 선택!", NamedTextColor.AQUA),
                plain("생존기(불굴·불사조·불멸의 성채) 3분 공유 쿨타임", NamedTextColor.YELLOW),
                plain("처형인의 심판: 보스·중간보스 완전 면역", NamedTextColor.GREEN)
        )));

        inv.setItem(22, simpleIcon(Material.OAK_DOOR, plain("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
    }

    private void renderMythicCodexGui(ForgeGuiHolder holder, Player player) {
        Inventory inv = holder.getInventory();
        inv.clear();
        fillBackground(inv, Material.BLACK_STAINED_GLASS_PANE);

        ItemStack target = getTargetItem(player);
        EquipSub targetSub = getEquipSub(target);
        MythicCodexManager.CodexEntry codex = mythicCodex.get(player.getUniqueId());
        boolean showAll = holder.codexShowAll || targetSub == null;

        List<Imprint> list = showAll ? Imprint.allMythics() : Imprint.mythicForSub(targetSub);
        int perPage = CODEX_SLOTS.length;
        int maxPage = Math.max(0, (list.size() - 1) / perPage);
        holder.codexPage = Math.max(0, Math.min(maxPage, holder.codexPage));

        // 상단 1행: 필터 전환(2) · 대상 장비 미리보기(4) · 신화 파편 현황(6)
        inv.setItem(2, simpleIcon(
                showAll ? Material.COMPASS : Material.ANVIL,
                plainBold(showAll ? "보기: 전체 신화 36종" : ("보기: " + targetSub.koreanLabel + " 전용 신화"), NamedTextColor.GOLD),
                List.of(
                        plain("클릭하여 [현재 장비 전용] ↔ [전체 36종] 전환", NamedTextColor.YELLOW),
                        plain("총 해금: " + codex.unlocked.size() + " / " + Imprint.allMythics().size() + "종", NamedTextColor.AQUA)
                )
        ));
        inv.setItem(4, buildTargetPreview(target, true));
        inv.setItem(6, simpleIcon(
                Material.AMETHYST_CLUSTER,
                plainBold("신화 파편: " + codex.fragments + "개", NamedTextColor.LIGHT_PURPLE),
                List.of(
                        plain("중복 신화 획득 시 신화 파편 +1 자동 지급!", NamedTextColor.GRAY),
                        plain("파편 " + MythicCodexManager.FRAGMENTS_PER_UNLOCK + "개로 미보유 신화 1종 확정 해금!", NamedTextColor.GOLD),
                        plain("▶ 미보유 신화를 Shift+좌클릭하여 해금", NamedTextColor.GREEN)
                )
        ));

        int start = holder.codexPage * perPage;
        int end = Math.min(list.size(), start + perPage);
        for (int i = start; i < end; i++) {
            Imprint imp = list.get(i);
            boolean unlocked = codex.unlocked.contains(imp.name());
            boolean equippedOnTarget = target != null && getImprint(target, 3) == imp;
            boolean matchesTarget = targetSub != null && targetSub == imp.sub;

            List<Component> lore = new ArrayList<>();
            lore.add(plain("전용 부위: " + imp.sub.koreanLabel + " (3번 슬롯 전용)", NamedTextColor.DARK_GRAY));
            lore.add(plain("효과: " + imp.desc, NamedTextColor.WHITE));
            lore.add(Component.empty());
            if (equippedOnTarget) {
                lore.add(plainBold("✔ 현재 장비 3번 슬롯에 장착 중!", NamedTextColor.GREEN));
            } else if (unlocked) {
                if (!matchesTarget) {
                    lore.add(plain("해금 완료! (" + imp.sub.koreanLabel + " 선택 시 장착 가능)", NamedTextColor.YELLOW));
                } else if (target == null || getEnhanceLevel(target) < 7) {
                    lore.add(plain("해금 완료! (+7 강화 이상 장비에 무료 장착)", NamedTextColor.RED));
                } else if (isImprintBlockedOnSlot(target, 3, imp)) {
                    lore.add(plain("1·2번 슬롯 각인과 상충하여 장착 불가!", NamedTextColor.RED));
                } else {
                    lore.add(plainBold("▶ 좌클릭: 3번 슬롯에 무료 교체 장착!", NamedTextColor.GREEN));
                }
            } else {
                lore.add(plain("✖ 미보유 신화 각인", NamedTextColor.RED));
                if (codex.fragments >= MythicCodexManager.FRAGMENTS_PER_UNLOCK) {
                    lore.add(plainBold("▶ Shift+좌클릭: 파편 3개로 확정 해금!", NamedTextColor.GOLD));
                } else {
                    lore.add(plain("파편 " + codex.fragments + " / " + MythicCodexManager.FRAGMENTS_PER_UNLOCK + " 필요", NamedTextColor.DARK_GRAY));
                }
            }

            Material mat = unlocked
                    ? (equippedOnTarget ? Material.NETHER_STAR : Material.REDSTONE_BLOCK)
                    : Material.GRAY_DYE;
            ItemStack icon = simpleIcon(
                    mat,
                    plainBold("[신화] " + imp.label, unlocked ? NamedTextColor.RED : NamedTextColor.DARK_GRAY),
                    lore
            );
            if (unlocked) {
                ItemMeta m = icon.getItemMeta();
                if (m != null) {
                    m.setEnchantmentGlintOverride(true);
                    icon.setItemMeta(m);
                }
            }
            inv.setItem(CODEX_SLOTS[i - start], icon);
        }

        if (holder.codexPage > 0) {
            inv.setItem(45, simpleIcon(Material.ARROW, plainBold("◀ 이전 페이지", NamedTextColor.YELLOW), List.of()));
        }
        inv.setItem(48, simpleIcon(Material.OAK_DOOR, plainBold("◀ 대장간으로", NamedTextColor.YELLOW), List.of()));
        inv.setItem(50, simpleIcon(Material.NETHER_STAR, plainBold("신화 랜덤권 사용 (" + countTickets(player, mythicTicketKey) + "장)", NamedTextColor.RED),
                List.of(plain("▶ 클릭하여 신화 각인 랜덤권 1장 사용", NamedTextColor.YELLOW))));
        if (holder.codexPage < maxPage) {
            inv.setItem(53, simpleIcon(Material.ARROW, plainBold("다음 페이지 ▶", NamedTextColor.YELLOW), List.of()));
        }
    }

    private ItemStack buildTargetPreview(ItemStack target, boolean showHint) {
        if (target == null) {
            return simpleIcon(
                    Material.GRAY_STAINED_GLASS_PANE,
                    plainBold("선택된 장비 없음", NamedTextColor.GRAY),
                    List.of(plain("아래 인벤토리에서 장비를 클릭해 선택하세요!", NamedTextColor.YELLOW))
            );
        }
        ItemStack copy = target.clone();
        ItemMeta meta = copy.getItemMeta();
        if (meta != null && showHint) {
            List<Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            lore.add(Component.empty());
            lore.add(plain("※ 다른 장비를 인벤토리에서 클릭하면 대상이 바뀝니다.", NamedTextColor.DARK_GRAY));
            meta.lore(lore);
            copy.setItemMeta(meta);
        }
        return copy;
    }

    // =========================================================================
    // GUI 클릭 이벤트 처리
    // =========================================================================

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ForgeGuiHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof ForgeGuiHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClick() == ClickType.DOUBLE_CLICK) return;

        if (event.getClickedInventory() != null
                && event.getClickedInventory().equals(event.getView().getBottomInventory())) {
            if (holder.type == GuiType.GACHA_CONFIRM || holder.type == GuiType.RANCH) return;
            int invSlot = event.getSlot();
            if (getEquipSub(player.getInventory().getItem(invSlot)) != null) {
                selectedSlots.put(player.getUniqueId(), invSlot);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.3f);
                refreshHolder(holder, player);
            }
            return;
        }

        if (event.getClickedInventory() == null
                || !event.getClickedInventory().equals(event.getView().getTopInventory())) return;

        int slot = event.getSlot();
        switch (holder.type) {
            case MAIN -> {
                switch (slot) {
                    case 10 -> openEnhanceGui(player);
                    case 12 -> openGachaGui(player);
                    case 14 -> {
                        handleRepair(player);
                        renderMainGui(holder, player);
                    }
                    case 16 -> openRanchGui(player);
                    case 20 -> openMythicCodexGui(player, false, 0);
                    case 22 -> {
                        handleToggleSkin(player);
                        renderMainGui(holder, player);
                    }
                    case 24 -> {
                        if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {
                            handleUseMythicRandomTicket(player);
                            renderMainGui(holder, player);
                        } else {
                            handleUseLegendaryRandomTicket(player);
                        }
                    }
                    case 29 -> {
                        handleBuyProtect(player, event.getClick() == ClickType.SHIFT_LEFT ? 5 : 1);
                        renderMainGui(holder, player);
                    }
                    case 33 -> openGuideGui(player);
                    case 40 -> player.closeInventory();
                    default -> {
                    }
                }
            }
            case ENHANCE -> {
                switch (slot) {
                    case 14 -> {
                        boolean cur = protectToggleMap.getOrDefault(player.getUniqueId(), false);
                        protectToggleMap.put(player.getUniqueId(), !cur);
                        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, cur ? 0.9f : 1.3f);
                        renderEnhanceGui(holder, player);
                    }
                    case 22 -> {
                        handleEnhanceAttempt(player);
                        renderEnhanceGui(holder, player);
                    }
                    case 30 -> openMainGui(player);
                    default -> {
                    }
                }
            }
            case GACHA -> {
                switch (slot) {
                    case 11 -> handleGachaRoll(player, 1);
                    case 13 -> handleGachaRoll(player, 2);
                    case 15 -> handleGachaRoll(player, 3);
                    case 20 -> openMythicCodexGui(player, false, 0);
                    case 24 -> {
                        PityData pity = getPity(player.getUniqueId());
                        if (pity.selectorPoints >= pitySelectorLimit) {
                            openSelectorGui(player, firstUnlockedEmptySlot(getTargetItem(player)));
                        } else {
                            player.sendMessage(errorMsg("누적 뽑기가 아직 " + pitySelectorLimit + "회에 도달하지 않았습니다! (" + pity.selectorPoints + "/" + pitySelectorLimit + ")"));
                        }
                    }
                    case 36 -> openMainGui(player);
                    default -> {
                    }
                }
            }
            case MYTHIC_CODEX -> {
                if (slot == 48) {
                    openMainGui(player);
                    return;
                }
                if (slot == 2) {
                    openMythicCodexGui(player, !holder.codexShowAll, 0);
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
                    return;
                }
                if (slot == 45 && holder.codexPage > 0) {
                    openMythicCodexGui(player, holder.codexShowAll, holder.codexPage - 1);
                    return;
                }
                if (slot == 53) {
                    openMythicCodexGui(player, holder.codexShowAll, holder.codexPage + 1);
                    return;
                }
                if (slot == 50) {
                    handleUseMythicRandomTicket(player);
                    renderMythicCodexGui(holder, player);
                    return;
                }
                int pos = -1;
                for (int i = 0; i < CODEX_SLOTS.length; i++) {
                    if (CODEX_SLOTS[i] == slot) {
                        pos = i;
                        break;
                    }
                }
                if (pos >= 0) {
                    handleMythicCodexClick(player, holder, pos, event.getClick());
                }
            }
            case GACHA_CONFIRM -> {
                if (slot == 11) {
                    pendingGachaMap.remove(player.getUniqueId());
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 0.9f);
                    player.sendMessage(Component.text("[각인] 기존 각인을 유지했습니다.", NamedTextColor.GRAY));
                    openGachaGui(player);
                } else if (slot == 15) {
                    handleEquipPendingGacha(player);
                }
            }
            case SELECTOR -> {
                if (slot == 40) {
                    openGachaGui(player);
                    return;
                }
                ItemStack target = getTargetItem(player);
                if (target == null) {
                    openMainGui(player);
                    return;
                }
                if (slot == 2 && isSlotUnlocked(target, 1)) {
                    holder.selectorSlot = 1;
                    renderSelectorGui(holder, player);
                    return;
                }
                if (slot == 4 && isSlotUnlocked(target, 2)) {
                    holder.selectorSlot = 2;
                    renderSelectorGui(holder, player);
                    return;
                }
                if (slot == 6 && isSlotUnlocked(target, 3)) {
                    holder.selectorSlot = 3;
                    renderSelectorGui(holder, player);
                    return;
                }
                int idx = -1;
                for (int i = 0; i < SELECTOR_SLOTS.length; i++) {
                    if (SELECTOR_SLOTS[i] == slot) {
                        idx = i;
                        break;
                    }
                }
                if (idx >= 0) handleSelectorPick(player, holder.selectorSlot, idx);
            }
            case RANCH -> {
                switch (slot) {
                    case 11 -> {
                        handleRanchTrade(player, RanchRecipe.FRESH);
                        renderRanchGui(holder, player);
                    }
                    case 13 -> {
                        handleRanchTrade(player, RanchRecipe.RABBIT);
                        renderRanchGui(holder, player);
                    }
                    case 15 -> {
                        handleRanchTrade(player, RanchRecipe.PREMIUM);
                        renderRanchGui(holder, player);
                    }
                    case 22 -> openMainGui(player);
                    default -> {
                    }
                }
            }
            case GUIDE -> {
                if (slot == 22) openMainGui(player);
            }
        }
    }

    private void refreshHolder(ForgeGuiHolder holder, Player player) {
        switch (holder.type) {
            case MAIN -> renderMainGui(holder, player);
            case ENHANCE -> renderEnhanceGui(holder, player);
            case GACHA -> renderGachaGui(holder, player);
            case GACHA_CONFIRM -> renderGachaConfirmGui(holder, player);
            case SELECTOR -> renderSelectorGui(holder, player);
            case RANCH -> renderRanchGui(holder, player);
            case GUIDE -> renderGuideGui(holder, player);
            case MYTHIC_CODEX -> renderMythicCodexGui(holder, player);
        }
    }

    private void handleToggleSkin(Player player) {
        ItemStack target = getTargetItem(player);
        if (target == null) {
            player.sendMessage(errorMsg("스킨을 전환할 장비를 먼저 선택하세요!"));
            return;
        }
        boolean nowOn = skinHelper.toggleSkin(target);
        applyEnhancementsToItem(target, getEnhanceLevel(target), getImprint(target, 1), getImprint(target, 2), getImprint(target, 3));
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, nowOn ? 1.35f : 0.85f);
        player.sendMessage(Component.text("[장비 스킨] ", NamedTextColor.AQUA, TextDecoration.BOLD)
                .append(plain("선택 장비의 +7~+10 외형 스킨을 " + (nowOn ? "ON" : "OFF") + "로 전환했습니다.", NamedTextColor.WHITE)));
    }

    private void handleMythicCodexClick(Player player, ForgeGuiHolder holder, int pos, ClickType click) {
        ItemStack target = getTargetItem(player);
        EquipSub targetSub = getEquipSub(target);
        boolean showAll = holder.codexShowAll || targetSub == null;
        List<Imprint> list = showAll ? Imprint.allMythics() : Imprint.mythicForSub(targetSub);
        int idx = holder.codexPage * CODEX_SLOTS.length + pos;
        if (idx < 0 || idx >= list.size()) return;

        Imprint chosen = list.get(idx);
        UUID uuid = player.getUniqueId();

        if (mythicCodex.isUnlocked(uuid, chosen)) {
            if (target == null || targetSub != chosen.sub) {
                player.sendMessage(errorMsg(chosen.sub.koreanLabel + " 장비를 선택한 뒤 클릭해 주세요!"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            if (getEnhanceLevel(target) < 7) {
                player.sendMessage(errorMsg("신화 각인은 +7 이상 강화된 장비의 3번 슬롯에만 장착할 수 있습니다!"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            if (isImprintBlockedOnSlot(target, 3, chosen)) {
                player.sendMessage(errorMsg("1·2번 슬롯 각인과 같은 계열/상충 관계여서 장착할 수 없습니다!"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            applyEnhancementsToItem(target, getEnhanceLevel(target), getImprint(target, 1), getImprint(target, 2), chosen);
            syncPlayerArmorEffects(player, System.currentTimeMillis());
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.35f);
            player.sendMessage(Component.text("[신화 도감 장착] ", NamedTextColor.RED, TextDecoration.BOLD)
                    .append(plain("3번 슬롯 → ", NamedTextColor.GRAY))
                    .append(plainBold("[신화] " + chosen.label, NamedTextColor.RED)));
            renderMythicCodexGui(holder, player);
        } else {
            if (click != ClickType.SHIFT_LEFT) {
                player.sendMessage(errorMsg("미보유 신화입니다! 파편 3개를 모은 뒤 Shift+좌클릭으로 확정 해금하세요."));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            if (!mythicCodex.unlockWithFragments(uuid, chosen)) {
                player.sendMessage(errorMsg("신화 파편이 부족합니다! (필요: " + MythicCodexManager.FRAGMENTS_PER_UNLOCK + "개)"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            dataDirty = true;
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.85f, 1.1f);
            player.sendMessage(Component.text("[파편 확정 해금!] ", NamedTextColor.RED, TextDecoration.BOLD)
                    .append(plainBold("[신화] " + chosen.label, NamedTextColor.GOLD))
                    .append(plain("을(를) 영구 신화 도감에 등록했습니다!", NamedTextColor.GREEN)));
            renderMythicCodexGui(holder, player);
        }
    }

    private void handleUseLegendaryRandomTicket(Player player) {
        ItemStack target = getTargetItem(player);
        Integer invSlot = selectedSlots.get(player.getUniqueId());
        if (target == null || invSlot == null) {
            player.sendMessage(errorMsg("전설 각인을 부여할 장비를 먼저 선택해 주세요!"));
            return;
        }
        if (countTickets(player, legendaryTicketKey) < 1) {
            player.sendMessage(errorMsg("전설 각인 랜덤권이 없습니다!"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        int targetSlot = firstUnlockedEmptySlot(target);
        EquipSub sub = getEquipSub(target);
        List<Imprint> pool = filterAllowedPool(target, targetSlot, Imprint.poolFor(sub, Rarity.LEGENDARY));
        if (pool.isEmpty()) pool = Imprint.poolFor(sub, Rarity.LEGENDARY);
        if (pool.isEmpty()) {
            player.sendMessage(errorMsg("이 장비에 적용 가능한 전설 각인이 없습니다."));
            return;
        }
        consumeTicket(player, legendaryTicketKey, 1);
        Imprint rolled = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        String uid = ensureForgeUid(target);
        pendingGachaMap.put(player.getUniqueId(), new PendingGacha(
                invSlot, uid, targetSlot, getImprint(target, targetSlot), rolled, true
        ));
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.15f);
        player.sendMessage(Component.text("[전설 랜덤권] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                .append(plain("결과: ", NamedTextColor.WHITE))
                .append(plainBold("[전설] " + rolled.label, NamedTextColor.GOLD)));
        openGachaConfirmGui(player);
    }

    private void handleUseMythicRandomTicket(Player player) {
        if (countTickets(player, mythicTicketKey) < 1) {
            player.sendMessage(errorMsg("신화 각인 랜덤권이 없습니다!"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        ItemStack target = getTargetItem(player);
        EquipSub sub = getEquipSub(target);
        List<Imprint> pool = (sub != null) ? Imprint.mythicForSub(sub) : Imprint.allMythics();
        if (pool.isEmpty()) pool = Imprint.allMythics();

        consumeTicket(player, mythicTicketKey, 1);
        Imprint rolled = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        handleMythicObtained(player, rolled, target, "신화 각인 랜덤권");
    }

    private void handleMythicObtained(Player player, Imprint mythic, ItemStack target, String sourceLabel) {
        boolean newlyUnlocked = mythicCodex.recordObtain(player.getUniqueId(), mythic);
        dataDirty = true;

        if (newlyUnlocked) {
            Bukkit.broadcast(Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", NamedTextColor.RED));
            Bukkit.broadcast(Component.text("[신화 각인 강림!] ", NamedTextColor.RED, TextDecoration.BOLD)
                    .append(plain(player.getName() + "님이 " + sourceLabel + "으로 ", NamedTextColor.WHITE))
                    .append(plainBold("[신화] " + mythic.label, NamedTextColor.GOLD))
                    .append(plain("을(를) 도감에 해금했습니다!", NamedTextColor.YELLOW)));
            Bukkit.broadcast(Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", NamedTextColor.RED));
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.playSound(online.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.75f, 0.95f);
            }
            if (target != null && getEquipSub(target) == mythic.sub && getEnhanceLevel(target) >= 7
                    && getImprint(target, 3) == null && !isImprintBlockedOnSlot(target, 3, mythic)) {
                applyEnhancementsToItem(target, getEnhanceLevel(target), getImprint(target, 1), getImprint(target, 2), mythic);
                syncPlayerArmorEffects(player, System.currentTimeMillis());
                player.sendMessage(Component.text("[자동 장착] ", NamedTextColor.GREEN, TextDecoration.BOLD)
                        .append(plain("비어 있던 3번 슬롯에 [신화] " + mythic.label + "을(를) 즉시 장착했습니다!", NamedTextColor.WHITE)));
            } else {
                player.sendMessage(Component.text("[영구 도감 등록] ", NamedTextColor.GOLD)
                        .append(plain("대장간 [영구 신화 도감]에서 +7 이상 장비 3번 슬롯에 언제든 무료 장착할 수 있습니다!", NamedTextColor.AQUA)));
            }
        } else {
            int frags = mythicCodex.get(player.getUniqueId()).fragments;
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.75f, 1.35f);
            player.sendMessage(Component.text("[신화 중복 → 파편 전환] ", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                    .append(plain("[신화] " + mythic.label + " 중복! ", NamedTextColor.WHITE))
                    .append(plainBold("신화 파편 +1 (보유: " + frags + "개)", NamedTextColor.GOLD)));
        }
    }

    private int firstUnlockedEmptySlot(ItemStack target) {
        if (target == null) return 1;
        for (int s = 1; s <= 3; s++) {
            if (isSlotUnlocked(target, s) && getImprint(target, s) == null) return s;
        }
        return 1;
    }

    // =========================================================================
    // 강화 · 수리 · 각인 뽑기 · 지정 선택 · 목장 물자 교환 실행 로직
    // =========================================================================

    private void handleBuyProtect(Player player, int count) {
        double cost = (double) protectTicketPrice * count;
        EconomyResult res = withdraw(player, cost);
        if (!res.success()) {
            player.sendMessage(errorMsg("잔고가 부족합니다! 필요: " + formatMoney(cost)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        giveRewardItem(player, createProtectTicket(count));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.25f);
        player.sendMessage(Component.text("[대장간] ", NamedTextColor.LIGHT_PURPLE)
                .append(plain("강화 하락 방지권 " + count + "장 구매 완료! (" + formatMoney(cost) + ")", NamedTextColor.GREEN)));
    }

    private long calculateRepairCost(ItemStack item) {
        if (item == null || !(item.getItemMeta() instanceof Damageable dmg)) return 0L;
        int damage = dmg.getDamage();
        int max = item.getType().getMaxDurability();
        if (damage <= 0 || max <= 0) return 0L;
        String n = item.getType().name();
        long full = n.startsWith("NETHERITE_") ? 6_000L
                : (n.startsWith("DIAMOND_") ? 3_000L : (n.startsWith("IRON_") ? 1_500L : 800L));
        long cost = Math.max(300L, Math.round((damage / (double) max) * full));
        if (getEnhanceLevel(item) >= 9) cost = Math.max(150L, cost / 2L);
        return cost;
    }

    private void handleRepair(Player player) {
        ItemStack target = getTargetItem(player);
        long cost = calculateRepairCost(target);
        if (target == null || cost <= 0L) {
            player.sendMessage(errorMsg("수리할 내구도가 있는 장비를 선택하세요."));
            return;
        }
        EconomyResult res = withdraw(player, cost);
        if (!res.success()) {
            player.sendMessage(errorMsg("잔고가 부족합니다! 필요: " + formatMoney(cost)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        ItemMeta meta = target.getItemMeta();
        if (meta instanceof Damageable dmg) {
            dmg.setDamage(0);
            target.setItemMeta(meta);
        }
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.75f, 1.15f);
        player.sendMessage(Component.text("[수리 완료] ", NamedTextColor.GREEN)
                .append(plain("내구도를 100% 복구했습니다! (-" + formatMoney(cost) + ")", NamedTextColor.WHITE)));
    }

    private void handleEnhanceAttempt(Player player) {
        ItemStack target = getTargetItem(player);
        if (target == null) {
            player.sendMessage(errorMsg("선택된 장비가 사라졌습니다."));
            return;
        }
        int cur = getEnhanceLevel(target);
        if (cur >= 10) return;

        LevelRule rule = levelRules.get(cur + 1);
        int artisan = getIntPdc(target, artisanPityKey, 0);
        boolean guaranteed = rule.pityLimit > 0 && artisan >= rule.pityLimit;
        boolean useProtect = !guaranteed && rule.down > 0.0 && protectToggleMap.getOrDefault(player.getUniqueId(), false);

        if (useProtect && countTickets(player, protectTicketKey) < 1) {
            player.sendMessage(errorMsg("하락 방지권이 부족합니다! 구매하거나 OFF로 바꾸세요."));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        EconomyResult pay = withdraw(player, rule.cost);
        if (!pay.success()) {
            player.sendMessage(errorMsg("잔고가 부족합니다! 필요: " + formatMoney(rule.cost)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }
        if (useProtect) consumeTicket(player, protectTicketKey, 1);

        Imprint i1 = getImprint(target, 1);
        Imprint i2 = getImprint(target, 2);
        Imprint i3 = getImprint(target, 3);
        double roll = ThreadLocalRandom.current().nextDouble();

        if (guaranteed || roll < rule.success) {
            int next = cur + 1;
            setIntPdc(target, artisanPityKey, 0);
            applyEnhancementsToItem(target, next, i1, i2, i3);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.85f, 1.15f + next * 0.04f);
            player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1.2, 0), 18, 0.5, 0.5, 0.5, 0.05);
            String bonusMsg = (next == 4) ? " (각인 2슬롯 + 수선 + 자석 해금!)"
                    : (next == 7 ? " (각인 3슬롯 자동 해금!)" : (guaranteed ? " (장인의 기운 확정!)" : ""));
            player.sendMessage(Component.text("[강화 성공!] ", NamedTextColor.GREEN, TextDecoration.BOLD)
                    .append(plain("장비가 ", NamedTextColor.WHITE))
                    .append(plainBold("+" + next, NamedTextColor.GOLD))
                    .append(plain(" 단계로 상승했습니다!" + bonusMsg, NamedTextColor.AQUA)));

            if (next >= 10) {
                Title title = Title.title(
                        plainBold("+10 전설 강화 탄생!", NamedTextColor.GOLD),
                        plain(player.getName() + "님의 대장간 걸작!", NamedTextColor.YELLOW),
                        Title.Times.times(Duration.ofMillis(400), Duration.ofSeconds(3), Duration.ofMillis(700))
                );
                Bukkit.broadcast(Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", NamedTextColor.GOLD));
                Bukkit.broadcast(Component.text("[대장간 전설] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                        .append(plain(player.getName() + "님이 ", NamedTextColor.WHITE))
                        .append(plainBold("+10 최고 강화 장비", NamedTextColor.YELLOW))
                        .append(plain("를 완성했습니다!", NamedTextColor.GREEN)));
                Bukkit.broadcast(Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", NamedTextColor.GOLD));
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.playSound(online.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.65f, 1.0f);
                }
                player.showTitle(title);
            }
        } else {
            if (rule.pityLimit > 0) setIntPdc(target, artisanPityKey, artisan + 1);
            if (roll < rule.success + rule.keep) {
                applyEnhancementsToItem(target, cur, i1, i2, i3);
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.6f, 0.9f);
                player.sendMessage(Component.text("[강화 유지] ", NamedTextColor.YELLOW)
                        .append(plain("+" + cur + " 유지" + (rule.pityLimit > 0 ? " (장인의 기운 +1)" : ""), NamedTextColor.GRAY)));
            } else if (useProtect) {
                applyEnhancementsToItem(target, cur, i1, i2, i3);
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.7f, 1.35f);
                player.sendMessage(Component.text("[하락 방어!] ", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                        .append(plain("방지권이 하락을 막았습니다!" + (rule.pityLimit > 0 ? " (장인의 기운 +1)" : ""), NamedTextColor.AQUA)));
            } else {
                int next = Math.max(0, cur - 1);
                applyEnhancementsToItem(target, next, i1, i2, i3);
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 0.8f, 0.8f);
                player.sendMessage(Component.text("[강화 하락...] ", NamedTextColor.RED, TextDecoration.BOLD)
                        .append(plain("장비가 +" + next + " 단계로 하락했습니다.", NamedTextColor.GRAY)));
            }
        }
        syncPlayerArmorEffects(player, System.currentTimeMillis());
    }

    private void handleGachaRoll(Player player, int imprintSlot) {
        ItemStack target = getTargetItem(player);
        Integer invSlot = selectedSlots.get(player.getUniqueId());
        if (target == null || invSlot == null) {
            player.sendMessage(errorMsg("각인할 장비를 먼저 선택해 주세요."));
            return;
        }
        if (!isSlotUnlocked(target, imprintSlot)) {
            int req = (imprintSlot == 2) ? 4 : 7;
            player.sendMessage(errorMsg("이 슬롯은 +" + req + " 강화 시 자동으로 열립니다!"));
            return;
        }

        boolean usedTicket = false;
        if (countTickets(player, forgeTicketKey) >= 1) {
            consumeTicket(player, forgeTicketKey, 1);
            usedTicket = true;
        } else {
            if (player.getLevel() < gachaCostLevels) {
                player.sendMessage(errorMsg("경험치가 부족합니다! 필요: Lv." + gachaCostLevels));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            EconomyResult res = withdraw(player, gachaCostMoney);
            if (!res.success()) {
                player.sendMessage(errorMsg("잔고가 부족합니다! 필요: " + formatMoney(gachaCostMoney)));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
            player.setLevel(Math.max(0, player.getLevel() - gachaCostLevels));
        }

        // 3번 슬롯(+7) 전용 신화 0.15% 초희귀 판정!
        EquipSub sub = getEquipSub(target);
        if (imprintSlot == 3 && chanceMythicSlot3 > 0.0
                && ThreadLocalRandom.current().nextDouble() < chanceMythicSlot3) {
            List<Imprint> mPool = Imprint.mythicForSub(sub);
            if (!mPool.isEmpty()) {
                PityData p = getPity(player.getUniqueId());
                p.totalRolls += 1;
                p.selectorPoints += 1;
                dataDirty = true;
                Imprint mRolled = mPool.get(ThreadLocalRandom.current().nextInt(mPool.size()));
                handleMythicObtained(player, mRolled, target, "3번 슬롯 각인 뽑기");
                openGachaGui(player);
                return;
            }
        }

        PityData pity = getPity(player.getUniqueId());
        boolean hitPity = false;
        Rarity rarity;
        if (pity.legendaryCount + 1 >= pityLegendaryLimit) {
            rarity = Rarity.LEGENDARY;
            hitPity = true;
        } else if (pity.epicCount + 1 >= pityEpicLimit) {
            rarity = Rarity.EPIC;
            hitPity = true;
        } else {
            double r = ThreadLocalRandom.current().nextDouble();
            double sum = chanceCommon + chanceRare + chanceEpic + chanceLegendary;
            double nr = (sum > 0.0) ? (r * sum) : r;
            if (nr < chanceLegendary) rarity = Rarity.LEGENDARY;
            else if (nr < chanceLegendary + chanceEpic) rarity = Rarity.EPIC;
            else if (nr < chanceLegendary + chanceEpic + chanceRare) rarity = Rarity.RARE;
            else rarity = Rarity.COMMON;
        }

        pity.totalRolls += 1;
        pity.selectorPoints += 1;
        if (rarity == Rarity.LEGENDARY) {
            pity.legendaryCount = 0;
            pity.epicCount = 0;
        } else if (rarity == Rarity.EPIC) {
            pity.legendaryCount += 1;
            pity.epicCount = 0;
        } else {
            pity.legendaryCount += 1;
            pity.epicCount += 1;
        }
        dataDirty = true;

        List<Imprint> pool = filterAllowedPool(target, imprintSlot, Imprint.poolFor(sub, rarity));
        if (pool.isEmpty()) pool = filterAllowedPool(target, imprintSlot, Imprint.nonMythicForSub(sub));
        if (pool.isEmpty()) pool = Imprint.nonMythicForSub(sub);
        Imprint rolled = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        String uid = ensureForgeUid(target);

        pendingGachaMap.put(player.getUniqueId(), new PendingGacha(
                invSlot, uid, imprintSlot, getImprint(target, imprintSlot), rolled, hitPity
        ));

        player.playSound(player.getLocation(),
                rarity == Rarity.LEGENDARY ? Sound.UI_TOAST_CHALLENGE_COMPLETE
                        : (rarity == Rarity.EPIC ? Sound.ENTITY_PLAYER_LEVELUP : Sound.ENTITY_EXPERIENCE_ORB_PICKUP),
                0.75f, rarity == Rarity.LEGENDARY ? 1.0f : 1.3f);
        player.sendMessage(Component.text("[각인 뽑기] ", NamedTextColor.LIGHT_PURPLE)
                .append(plain((usedTicket ? "(뽑기권) " : "") + "결과: ", NamedTextColor.GRAY))
                .append(plainBold("[" + rolled.rarity.label + "] " + rolled.label, rolled.rarity.color))
                .append(plain(hitPity ? " ★ 천장 확정!" : "", NamedTextColor.GOLD)));

        openGachaConfirmGui(player);
    }

    private List<Imprint> filterAllowedPool(ItemStack item, int targetSlot, List<Imprint> raw) {
        List<Imprint> allowed = new ArrayList<>();
        for (Imprint imp : raw) {
            if (!isImprintBlockedOnSlot(item, targetSlot, imp)) allowed.add(imp);
        }
        return allowed;
    }

    private void handleEquipPendingGacha(Player player) {
        PendingGacha pending = pendingGachaMap.remove(player.getUniqueId());
        if (pending == null) {
            openMainGui(player);
            return;
        }
        ItemStack found = findItemByUid(player, pending.itemUid);
        if (found == null) {
            player.sendMessage(errorMsg("장비를 인벤토리에서 찾을 수 없어 취소했습니다."));
            openMainGui(player);
            return;
        }
        Imprint i1 = (pending.imprintSlot == 1) ? pending.rolledImprint : getImprint(found, 1);
        Imprint i2 = (pending.imprintSlot == 2) ? pending.rolledImprint : getImprint(found, 2);
        Imprint i3 = (pending.imprintSlot == 3) ? pending.rolledImprint : getImprint(found, 3);
        applyEnhancementsToItem(found, getEnhanceLevel(found), i1, i2, i3);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.7f, 1.3f);
        player.sendMessage(Component.text("[장착 완료!] ", NamedTextColor.GREEN)
                .append(plain("슬롯 " + pending.imprintSlot + " → ", NamedTextColor.GRAY))
                .append(plainBold("[" + pending.rolledImprint.rarity.label + "] " + pending.rolledImprint.label,
                        pending.rolledImprint.rarity.color)));
        openGachaGui(player);
    }

    private void handleSelectorPick(Player player, int targetSlot, int index) {
        PityData pity = getPity(player.getUniqueId());
        if (pity.selectorPoints < pitySelectorLimit) {
            player.sendMessage(errorMsg("선택 천장 포인트가 부족합니다!"));
            return;
        }
        ItemStack target = getTargetItem(player);
        if (target == null || !isSlotUnlocked(target, targetSlot)) return;

        List<Imprint> list = Imprint.nonMythicForSub(getEquipSub(target));
        if (index < 0 || index >= list.size()) return;
        Imprint chosen = list.get(index);
        if (isImprintBlockedOnSlot(target, targetSlot, chosen)) {
            player.sendMessage(errorMsg("다른 슬롯과 중복되거나 상충(섬손↔행운)되어 선택할 수 없습니다!"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }

        pity.selectorPoints -= pitySelectorLimit;
        dataDirty = true;

        Imprint i1 = (targetSlot == 1) ? chosen : getImprint(target, 1);
        Imprint i2 = (targetSlot == 2) ? chosen : getImprint(target, 2);
        Imprint i3 = (targetSlot == 3) ? chosen : getImprint(target, 3);
        applyEnhancementsToItem(target, getEnhanceLevel(target), i1, i2, i3);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.15f);
        player.sendMessage(Component.text("[지정 각인 장착!] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                .append(plain("슬롯 " + targetSlot + " → ", NamedTextColor.WHITE))
                .append(plainBold("[" + chosen.rarity.label + "] " + chosen.label, chosen.rarity.color)));
        openGachaGui(player);
    }

    private void handleRanchTrade(Player player, RanchRecipe recipe) {
        RanchData rData = getTodayRanch(player.getUniqueId());
        int used = switch (recipe) {
            case FRESH -> rData.freshUsed;
            case RABBIT -> rData.rabbitUsed;
            case PREMIUM -> rData.premiumUsed;
        };
        int limit = switch (recipe) {
            case FRESH -> ranchFreshLimit;
            case RABBIT -> ranchRabbitLimit;
            case PREMIUM -> ranchPremiumLimit;
        };
        if (used >= limit) {
            player.sendMessage(errorMsg("오늘 교환 한도를 모두 사용했습니다! (현실 자정 " + ranchZone + " 초기화)"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }

        Map<Material, Integer> cost = switch (recipe) {
            case FRESH -> Map.of(Material.LEATHER, 12, Material.WHITE_WOOL, 16, Material.EGG, 32, Material.MILK_BUCKET, 2);
            case RABBIT -> Map.of(Material.RABBIT_FOOT, 1, Material.RABBIT, 4, Material.FEATHER, 12);
            case PREMIUM -> Map.of(Material.LEATHER, 24, Material.WHITE_WOOL, 32, Material.HONEYCOMB, 4, Material.BEEF, 16, Material.MILK_BUCKET, 3);
        };

        for (Map.Entry<Material, Integer> e : cost.entrySet()) {
            if (countRanchItem(player, e.getKey()) < e.getValue()) {
                player.sendMessage(errorMsg("재료가 부족합니다! (" + koreanMatName(e.getKey()) + " " + e.getValue() + "개 필요)"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                return;
            }
        }

        for (Map.Entry<Material, Integer> e : cost.entrySet()) {
            removeRanchItem(player, e.getKey(), e.getValue());
        }
        int bucketsBack = cost.getOrDefault(Material.MILK_BUCKET, 0);
        if (bucketsBack > 0) giveRewardItem(player, new ItemStack(Material.BUCKET, bucketsBack));

        if (recipe == RanchRecipe.PREMIUM) {
            rData.premiumUsed += 1;
            giveRewardItem(player, createProtectTicket(1));
            player.sendMessage(Component.text("[목장 교환!] ", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                    .append(plain("프리미엄 꾸러미 → 강화 하락 방지권 1장 획득!", NamedTextColor.GREEN)));
        } else {
            if (recipe == RanchRecipe.FRESH) rData.freshUsed += 1;
            else rData.rabbitUsed += 1;
            giveRewardItem(player, createForgeTicket(1));
            player.sendMessage(Component.text("[목장 교환!] ", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .append(plain("대장간 각인 뽑기권 1장 획득!", NamedTextColor.GREEN)));
        }
        dataDirty = true;
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.35f);
    }

    private int countRanchItem(Player player, Material mat) {
        int total = 0;
        ItemStack sample = new ItemStack(mat);
        for (ItemStack s : player.getInventory().getStorageContents()) {
            if (s == null || s.getType() != mat) continue;
            if (mat == Material.MILK_BUCKET || s.isSimilar(sample)) total += s.getAmount();
        }
        return total;
    }

    private void removeRanchItem(Player player, Material mat, int amount) {
        ItemStack sample = new ItemStack(mat);
        ItemStack[] storage = player.getInventory().getStorageContents();
        int rem = amount;
        for (int i = 0; i < storage.length && rem > 0; i++) {
            ItemStack s = storage[i];
            if (s == null || s.getType() != mat) continue;
            if (mat != Material.MILK_BUCKET && !s.isSimilar(sample)) continue;
            int take = Math.min(rem, s.getAmount());
            if (take >= s.getAmount()) storage[i] = null;
            else s.setAmount(s.getAmount() - take);
            rem -= take;
        }
        player.getInventory().setStorageContents(storage);
    }

    private boolean removePlainItem(Player player, Material mat, int amount) {
        if (countRanchItem(player, mat) < amount) return false;
        removeRanchItem(player, mat, amount);
        return true;
    }

    private String koreanMatName(Material m) {
        return switch (m) {
            case LEATHER -> "가죽";
            case WHITE_WOOL -> "흰 양털";
            case EGG -> "달걀";
            case MILK_BUCKET -> "우유 양동이";
            case RABBIT_FOOT -> "토끼 발";
            case RABBIT -> "생 토끼고기";
            case FEATHER -> "깃털";
            case HONEYCOMB -> "벌집 조각";
            case BEEF -> "생 소고기";
            default -> m.name();
        };
    }

    private void giveRewardItem(Player player, ItemStack item) {
        Map<Integer, ItemStack> left = player.getInventory().addItem(item);
        for (ItemStack drop : left.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }

    private ItemStack findItemByUid(Player player, String uid) {
        if (uid == null || uid.isBlank()) return null;
        for (ItemStack slot : player.getInventory().getStorageContents()) {
            if (slot == null || !slot.hasItemMeta()) continue;
            if (uid.equals(slot.getItemMeta().getPersistentDataContainer().get(forgeUidKey, PersistentDataType.STRING))) {
                return slot;
            }
        }
        return null;
    }

    // =========================================================================
    // 접속 / 종료
    // =========================================================================

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        if (!usingVault && !internalBalances.containsKey(p.getUniqueId())) {
            internalBalances.put(p.getUniqueId(), internalStartingBalance);
            dataDirty = true;
        }
        syncPlayerArmorEffects(p, System.currentTimeMillis());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        clearArmorModifiers(event.getPlayer());
        selectedSlots.remove(uuid);
        protectToggleMap.remove(uuid);
        playerLastFace.remove(uuid);
        activeAreaMiners.remove(uuid);
        comboMap.remove(uuid);
        sprintSeconds.remove(uuid);
    }

    // =========================================================================
    // 명령어 처리 (/대장간, /대장간npc, /대장간관리)
    // =========================================================================

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return switch (command.getName().toLowerCase(Locale.ROOT)) {
            case "forge" -> handleForgeCmd(sender);
            case "forgenpc" -> handleNpcCmd(sender, args);
            case "forgeadmin" -> handleAdminCmd(sender, args);
            default -> false;
        };
    }

    private boolean handleForgeCmd(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(errorMsg("게임 내 플레이어만 대장간을 열 수 있습니다."));
            return true;
        }
        if (!allowUserCommand) {
            player.sendMessage(Component.text("[대장간] ", NamedTextColor.GOLD)
                    .append(plain("마을의 대장장이 NPC를 우클릭하여 이용해 주세요!", NamedTextColor.YELLOW)));
            if (player.hasPermission("customforge.admin")) {
                player.sendMessage(Component.text("  (OP 안내: /대장간npc 소환 또는 config.yml allow-user-command: true)", NamedTextColor.GRAY));
            }
            return true;
        }
        selectDefaultHeldSlot(player);
        openForgeEntry(player);
        return true;
    }

    private boolean handleNpcCmd(CommandSender sender, String[] args) {
        if (!sender.hasPermission("customforge.admin")) {
            sender.sendMessage(errorMsg("OP 전용 명령어입니다."));
            return true;
        }
        if (!(sender instanceof Player player)) return true;
        if (args.length == 0) {
            player.sendMessage(errorMsg("사용법: /대장간npc <소환|제거>"));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "spawn", "소환" -> spawnForgeNpc(player);
            case "remove", "제거" -> removeLookedForgeNpc(player);
            default -> player.sendMessage(errorMsg("사용법: /대장간npc <소환|제거>"));
        }
        return true;
    }

    private boolean handleAdminCmd(CommandSender sender, String[] args) {
        if (!sender.hasPermission("customforge.admin")) {
            sender.sendMessage(errorMsg("OP 전용 명령어입니다."));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(errorMsg("사용법: /대장간관리 <리로드|뽑기권지급|방지권지급|선택권지급|전설권지급|신화권지급|파편지급|신화해금|강화설정>"));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload", "리로드" -> {
                reloadConfig();
                loadSettings();
                loadLevelRules();
                sender.sendMessage(Component.text("[관리자] CustomForge v1.2.0 config.yml 리로드 완료!", NamedTextColor.GREEN));
            }
            case "ticket", "뽑기권지급" -> {
                if (!(sender instanceof Player player)) return true;
                int n = parseCount(args, 1, 1);
                giveRewardItem(player, createForgeTicket(n));
                player.sendMessage(Component.text("[관리자] 각인 뽑기권 " + n + "장 지급!", NamedTextColor.GREEN));
            }
            case "protect", "방지권지급" -> {
                if (!(sender instanceof Player player)) return true;
                int n = parseCount(args, 1, 1);
                giveRewardItem(player, createProtectTicket(n));
                player.sendMessage(Component.text("[관리자] 하락 방지권 " + n + "장 지급!", NamedTextColor.GREEN));
            }
            case "selector", "선택권지급" -> {
                if (!(sender instanceof Player player)) return true;
                PityData pity = getPity(player.getUniqueId());
                pity.selectorPoints += pitySelectorLimit;
                dataDirty = true;
                player.sendMessage(Component.text("[관리자] 지정 각인 선택 포인트 +" + pitySelectorLimit + "pt 지급!", NamedTextColor.GOLD));
            }
            case "legendticket", "전설권지급" -> {
                if (!(sender instanceof Player player)) return true;
                int n = parseCount(args, 1, 1);
                giveRewardItem(player, createLegendaryRandomTicket(n));
                player.sendMessage(Component.text("[관리자] 전설 각인 랜덤권 " + n + "장 지급!", NamedTextColor.GOLD));
            }
            case "mythicticket", "신화권지급" -> {
                if (!(sender instanceof Player player)) return true;
                int n = parseCount(args, 1, 1);
                giveRewardItem(player, createMythicRandomTicket(n));
                player.sendMessage(Component.text("[관리자] 신화 각인 랜덤권 " + n + "장 지급!", NamedTextColor.RED));
            }
            case "fragment", "파편지급" -> {
                if (!(sender instanceof Player player)) return true;
                int n = parseCount(args, 1, 3);
                mythicCodex.get(player.getUniqueId()).fragments += n;
                dataDirty = true;
                player.sendMessage(Component.text("[관리자] 신화 파편 +" + n + "개 지급!", NamedTextColor.LIGHT_PURPLE));
            }
            case "unlockmythic", "신화해금" -> {
                if (!(sender instanceof Player player)) return true;
                if (args.length < 2) {
                    player.sendMessage(errorMsg("사용법: /대장간관리 신화해금 <전체|각인ID>"));
                    return true;
                }
                if (args[1].equalsIgnoreCase("all") || args[1].equals("전체")) {
                    for (Imprint imp : Imprint.allMythics()) {
                        mythicCodex.get(player.getUniqueId()).unlocked.add(imp.name());
                    }
                    dataDirty = true;
                    player.sendMessage(Component.text("[관리자] 신화 36종 전체 영구 도감 해금 완료!", NamedTextColor.RED));
                } else {
                    Imprint imp = Imprint.fromName(args[1]);
                    if (imp == null || !imp.isMythic()) {
                        player.sendMessage(errorMsg("올바른 신화 각인 ID가 아닙니다: " + args[1]));
                        return true;
                    }
                    mythicCodex.get(player.getUniqueId()).unlocked.add(imp.name());
                    dataDirty = true;
                    player.sendMessage(Component.text("[관리자] [신화] " + imp.label + " 도감 해금 완료!", NamedTextColor.RED));
                }
            }
            case "toggleskins", "스킨활성화" -> {
                boolean next = !skinHelper.isSkinsEnabled();
                if (args.length >= 2) {
                    next = args[1].equalsIgnoreCase("on") || args[1].equalsIgnoreCase("true") || args[1].equals("켜기");
                }
                getConfig().set("skins.enabled", next);
                saveConfig();
                skinHelper.configure(next, getConfig().getBoolean("skins.apply-to-armor", false),
                        getConfig().getString("skins.namespace", "customforge"));
                if (sender instanceof Player player) {
                    ItemStack held = player.getInventory().getItemInMainHand();
                    if (getEquipSub(held) != null && isForgedItem(held)) {
                        applyEnhancementsToItem(held, getEnhanceLevel(held), getImprint(held, 1), getImprint(held, 2), getImprint(held, 3));
                    }
                }
                sender.sendMessage(Component.text("[관리자] +7~+10 무기 진화 스킨을 " + (next ? "ON (활성화)" : "OFF (비활성화)") + "로 저장했습니다!",
                        next ? NamedTextColor.GREEN : NamedTextColor.YELLOW));
            }
            case "setlevel", "강화설정" -> {
                if (!(sender instanceof Player player)) return true;
                if (args.length < 2) {
                    player.sendMessage(errorMsg("사용법: /대장간관리 강화설정 <0~10>"));
                    return true;
                }
                ItemStack held = player.getInventory().getItemInMainHand();
                if (getEquipSub(held) == null) {
                    player.sendMessage(errorMsg("손에 강화 가능한 장비를 들어 주세요!"));
                    return true;
                }
                int lvl = Math.max(0, Math.min(10, parseCount(args, 1, 0)));
                applyEnhancementsToItem(held, lvl, getImprint(held, 1), getImprint(held, 2), getImprint(held, 3));
                syncPlayerArmorEffects(player, System.currentTimeMillis());
                player.sendMessage(Component.text("[관리자] 손에 든 장비를 +" + lvl + "로 설정했습니다!", NamedTextColor.GREEN));
            }
            default -> sender.sendMessage(errorMsg("사용법: /대장간관리 <리로드|뽑기권지급|방지권지급|선택권지급|전설권지급|신화권지급|파편지급|신화해금|강화설정>"));
        }
        return true;
    }

    private int parseCount(String[] args, int idx, int def) {
        if (args.length <= idx) return def;
        try {
            return Math.max(0, Math.min(64, Integer.parseInt(args[idx])));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("customforge.admin")) return List.of();
        String name = command.getName().toLowerCase(Locale.ROOT);
        if (name.equals("forgenpc") && args.length == 1) {
            String p = args[0].toLowerCase(Locale.ROOT);
            return List.of("소환", "제거").stream().filter(s -> s.startsWith(p)).toList();
        }
        if (name.equals("forgeadmin")) {
            if (args.length == 1) {
                String p = args[0].toLowerCase(Locale.ROOT);
                return List.of("리로드", "뽑기권지급", "방지권지급", "선택권지급", "전설권지급", "신화권지급", "파편지급", "신화해금", "스킨활성화", "강화설정")
                        .stream().filter(s -> s.startsWith(p)).toList();
            }
            if (args.length == 2 && (args[0].equals("강화설정") || args[0].equalsIgnoreCase("setlevel"))) {
                return List.of("0", "4", "5", "6", "7", "8", "9", "10");
            }
            if (args.length == 2 && (args[0].equals("신화해금") || args[0].equalsIgnoreCase("unlockmythic"))) {
                String p = args[1].toUpperCase(Locale.ROOT);
                List<String> out = new ArrayList<>();
                if ("전체".startsWith(args[1])) out.add("전체");
                for (Imprint imp : Imprint.allMythics()) {
                    if (imp.name().startsWith(p)) out.add(imp.name());
                }
                return out;
            }
        }
        return List.of();
    }

    // =========================================================================
    // 공통 도우미
    // =========================================================================

    private void fillBackground(Inventory inv, Material mat) {
        ItemStack pane = simpleIcon(mat, Component.text(" "), List.of());
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, pane);
    }

    private ItemStack simpleIcon(Material mat, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            if (!lore.isEmpty()) meta.lore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private Component plain(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }

    private Component plainBold(String text, NamedTextColor color) {
        return Component.text(text, color, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false);
    }

    private Component errorMsg(String msg) {
        return Component.text("[오류] " + msg, NamedTextColor.RED);
    }

    private String formatNumber(long v) {
        return String.format(Locale.KOREA, "%,d", v);
    }

    private String formatMoney(double v) {
        if (usingVault && useVaultFormat) return VaultEconomyBridge.format(v);
        return formatNumber(Math.round(v)) + currencyUnit;
    }

    private String pct(double rate) {
        return Math.round(rate * 100.0) + "%";
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private boolean containsImprint(Imprint[] arr, Imprint target) {
        for (Imprint imp : arr) {
            if (imp == target) return true;
        }
        return false;
    }

    // =========================================================================
    // 내부 데이터 모델 (장비 분류 · 174종 각인 풀은 ForgeEnums.java로 분리)
    // =========================================================================

    private enum GuiType {
        MAIN, ENHANCE, GACHA, GACHA_CONFIRM, SELECTOR, RANCH, GUIDE, MYTHIC_CODEX
    }

    private enum RanchRecipe {
        FRESH, RABBIT, PREMIUM
    }

    private record LevelRule(int level, long cost, double success, double keep, double down, int pityLimit) {
    }

    private record PendingGacha(int invSlot, String itemUid, int imprintSlot, Imprint previousImprint,
                                Imprint rolledImprint, boolean triggeredPity) {
    }

    private record RangedHitInfo(UUID shooterUuid, int lootingTier, boolean doubleLoot, long expiresAt) {
    }

    private static final class ComboState {
        int count;
        long lastHitMs;

        ComboState(int count, long lastHitMs) {
            this.count = count;
            this.lastHitMs = lastHitMs;
        }
    }

    private static final class BleedState {
        int ticksLeft;

        BleedState(int ticksLeft) {
            this.ticksLeft = ticksLeft;
        }
    }

    private static final class PityData {
        int epicCount;
        int legendaryCount;
        int selectorPoints;
        int totalRolls;

        PityData(int epicCount, int legendaryCount, int selectorPoints, int totalRolls) {
            this.epicCount = epicCount;
            this.legendaryCount = legendaryCount;
            this.selectorPoints = selectorPoints;
            this.totalRolls = totalRolls;
        }
    }

    private static final class RanchData {
        String date;
        int freshUsed;
        int rabbitUsed;
        int premiumUsed;

        RanchData(String date, int freshUsed, int rabbitUsed, int premiumUsed) {
            this.date = date;
            this.freshUsed = freshUsed;
            this.rabbitUsed = rabbitUsed;
            this.premiumUsed = premiumUsed;
        }
    }

    private static final class ForgeGuiHolder implements InventoryHolder {
        final GuiType type;
        int selectorSlot;
        boolean codexShowAll;
        int codexPage;
        private Inventory inventory;

        ForgeGuiHolder(GuiType type, int selectorSlot) {
            this.type = type;
            this.selectorSlot = selectorSlot;
        }

        void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
