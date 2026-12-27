package com.example.customforge;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * CustomForge v1.2.0 장비 분류 · 등급(신화 포함 5단계) · 174종 각인 카탈로그
 * (기존 138종 + 신화 36종: 검·도끼·활 각 4종, 나머지 8장비 각 3종)
 */
public final class ForgeEnums {

    private ForgeEnums() {
    }

    public enum EquipCategory {
        TOOL, WEAPON, ARMOR, ROD
    }

    public enum EquipSub {
        PICKAXE(EquipCategory.TOOL, "곡괭이", "pickaxe"),
        AXE(EquipCategory.TOOL, "도끼", "axe"),
        SHOVEL(EquipCategory.TOOL, "삽", "shovel"),
        HOE(EquipCategory.TOOL, "괭이", "hoe"),
        MELEE(EquipCategory.WEAPON, "근접 무기", "sword"),
        RANGED(EquipCategory.WEAPON, "원거리 무기", "bow"),
        HELMET(EquipCategory.ARMOR, "투구", "helmet"),
        CHESTPLATE(EquipCategory.ARMOR, "흉갑", "chestplate"),
        LEGGINGS(EquipCategory.ARMOR, "각반", "leggings"),
        BOOTS(EquipCategory.ARMOR, "부츠", "boots"),
        ROD(EquipCategory.ROD, "낚싯대", "rod");

        public final EquipCategory category;
        public final String koreanLabel;
        public final String skinPrefix;

        EquipSub(EquipCategory category, String koreanLabel, String skinPrefix) {
            this.category = category;
            this.koreanLabel = koreanLabel;
            this.skinPrefix = skinPrefix;
        }
    }

    public enum Rarity {
        COMMON("일반", NamedTextColor.GRAY),
        RARE("희귀", NamedTextColor.AQUA),
        EPIC("영웅", NamedTextColor.LIGHT_PURPLE),
        LEGENDARY("전설", NamedTextColor.GOLD),
        MYTHIC("신화", NamedTextColor.RED);

        public final String label;
        public final NamedTextColor color;

        Rarity(String label, NamedTextColor color) {
            this.label = label;
            this.color = color;
        }
    }

    public enum Imprint {
        // =====================================================================
        // A. 곡괭이 (기존 14종 + 신화 3종 = 17종)
        // =====================================================================
        PICK_EXP(EquipSub.PICKAXE, Rarity.COMMON, null, "채광 숙련", "광석 40% 추가 경험치 +2"),
        PICK_TOUGH(EquipSub.PICKAXE, Rarity.COMMON, null, "내구 보강", "25% 확률 내구 소모 무효"),
        PICK_OXYGEN(EquipSub.PICKAXE, Rarity.COMMON, null, "산소 공급", "수중 채광 시 산소 기포 회복"),
        PICK_SATING(EquipSub.PICKAXE, Rarity.COMMON, null, "광부의 허기", "광석 채굴 12% 허기 +1"),
        PICK_FORTUNE_1(EquipSub.PICKAXE, Rarity.RARE, "FORTUNE", "행운 I", "광석 드롭 증가 I"),
        PICK_SILK(EquipSub.PICKAXE, Rarity.RARE, "SILK", "섬세한 손길 I", "원본 블럭 채굴 (행운 상충)"),
        PICK_DEEPSLATE(EquipSub.PICKAXE, Rarity.RARE, null, "심층암 분쇄", "심층암 채굴 시 성급함 I 2초"),
        PICK_STONE_SWITCH(EquipSub.PICKAXE, Rarity.RARE, null, "석공의 변덕", "돌 20% 안산·섬록·화강암 (Shift해제)"),
        PICK_FORTUNE_2(EquipSub.PICKAXE, Rarity.EPIC, "FORTUNE", "행운 II", "광석 드롭 증가 II"),
        PICK_ORE_SENSE(EquipSub.PICKAXE, Rarity.EPIC, null, "광맥 탐지", "주변 4칸 광석 알림 + 성급함 I"),
        PICK_DRILL(EquipSub.PICKAXE, Rarity.EPIC, null, "드릴 굴착", "바라보는 방향 1칸 관통 (Shift해제)"),
        PICK_FORTUNE_3(EquipSub.PICKAXE, Rarity.LEGENDARY, "FORTUNE", "행운 III", "광석 드롭 극대화 III"),
        PICK_FOSSIL(EquipSub.PICKAXE, Rarity.LEGENDARY, null, "화석 발굴자", "자연 돌·심층암 발굴 (뽑기권 기회!)"),
        PICK_DOUBLE_ORE(EquipSub.PICKAXE, Rarity.LEGENDARY, null, "황금 곡괭이", "광석 5% (고대 잔해 2%) 드롭 2배"),
        PICK_MYTH_SUPERNOVA(EquipSub.PICKAXE, Rarity.MYTHIC, null, "초신성 피버", "10초 고압축 3×3 피버 (성급함II·이속II·광석+45%·쿨50초)"),
        PICK_MYTH_AFTERSHOCK(EquipSub.PICKAXE, Rarity.MYTHIC, null, "파쇄의 여진", "채굴·타격 20% 지각 여진 충격파 & 성급함II 3초"),
        PICK_MYTH_GAIA_CORE(EquipSub.PICKAXE, Rarity.MYTHIC, null, "태초의 성핵", "자연 광석 0.4% 보물/뽑기권 발굴 & 6칸 광맥 공명"),

        // =====================================================================
        // B. 도끼 (기존 14종 + 신화 4종 = 18종)
        // =====================================================================
        AXE_EXP(EquipSub.AXE, Rarity.COMMON, null, "벌목 숙련", "원목 40% 추가 경험치 +2"),
        AXE_TOUGH(EquipSub.AXE, Rarity.COMMON, null, "내구 보강", "25% 확률 내구 소모 무효"),
        AXE_LEAVES(EquipSub.AXE, Rarity.COMMON, null, "나뭇잎 정리", "주변 2칸 나뭇잎 자동 정리"),
        AXE_SATING(EquipSub.AXE, Rarity.COMMON, null, "나무꾼의 허기", "원목 벌목 10% 허기 +1"),
        AXE_SILK(EquipSub.AXE, Rarity.RARE, "SILK", "섬세한 손길 I", "원본 블럭 채굴 (행운 상충)"),
        AXE_FORTUNE_1(EquipSub.AXE, Rarity.RARE, "FORTUNE", "행운 I", "드롭 증가 I"),
        AXE_REPLANT(EquipSub.AXE, Rarity.RARE, null, "묘목 자동 식재", "밑동에 묘목 자동 식재"),
        AXE_ORCHARD(EquipSub.AXE, Rarity.RARE, null, "과수원지기", "참나무 5% 사과 / 0.3% 황금사과"),
        AXE_MOMENTUM(EquipSub.AXE, Rarity.EPIC, null, "벌목의 기세", "벌목 시 성급함 I + 신속 I"),
        AXE_CLEAVE(EquipSub.AXE, Rarity.EPIC, null, "도끼 일격", "도끼 근접 추가 피해 +2.0"),
        AXE_SUNDER(EquipSub.AXE, Rarity.EPIC, null, "갑옷 파쇄", "적에게 5초 받는 피해 +8% 취약"),
        AXE_DOUBLE_LOG(EquipSub.AXE, Rarity.LEGENDARY, null, "황금 도끼", "자연 원목 10% 드롭 2배"),
        AXE_GIANT(EquipSub.AXE, Rarity.LEGENDARY, null, "거인의 파쇄", "벌목 한도 +12칸"),
        AXE_AMBER(EquipSub.AXE, Rarity.LEGENDARY, null, "호박석 발굴", "자연 원목 0.3% 벌집/뽑기권 발굴"),
        AXE_MYTH_BERSERKER(EquipSub.AXE, Rarity.MYTHIC, null, "파멸의 광전사", "잃은 체력 비례 피해 최대 +30% & HP 35%↓ 저항 I"),
        AXE_MYTH_BLOOD_MOON(EquipSub.AXE, Rarity.MYTHIC, null, "혈월의 포식자", "타격 시 피의 보호막(흡수 +4 HP, 6초, 쿨 8초 · 흡혈 대체)"),
        AXE_MYTH_CATACLYSM(EquipSub.AXE, Rarity.MYTHIC, null, "대격변의 도끼", "점프 강타 시 3.5칸 지면 파쇄(+4.5 피해·둔화II, 쿨 6초)"),
        AXE_MYTH_WORLD_TREE(EquipSub.AXE, Rarity.MYTHIC, null, "세계수의 심판", "벌목 한도 +24칸 · 자연 원목 15% 2배 · 성급함 II"),

        // =====================================================================
        // C. 삽 (기존 14종 + 신화 3종 = 17종)
        // =====================================================================
        SHOV_EXP(EquipSub.SHOVEL, Rarity.COMMON, null, "굴착 숙련", "굴착 40% 추가 경험치 +2"),
        SHOV_TOUGH(EquipSub.SHOVEL, Rarity.COMMON, null, "내구 보강", "25% 확률 내구 소모 무효"),
        SHOV_FLINT(EquipSub.SHOVEL, Rarity.COMMON, null, "부싯돌 감정사", "자갈 100% 부싯돌 (Shift해제)"),
        SHOV_SATING(EquipSub.SHOVEL, Rarity.COMMON, null, "개척자의 허기", "굴착 8% 허기 +1"),
        SHOV_FORTUNE_1(EquipSub.SHOVEL, Rarity.RARE, "FORTUNE", "행운 I", "드롭 증가 I"),
        SHOV_SILK(EquipSub.SHOVEL, Rarity.RARE, "SILK", "섬세한 손길 I", "잔디 등 원본 채굴 (행운 상충)"),
        SHOV_GLASS(EquipSub.SHOVEL, Rarity.RARE, null, "유리 장인", "모래·붉은모래만 즉시 유리 제련"),
        SHOV_CLAY(EquipSub.SHOVEL, Rarity.RARE, null, "도예가의 손길", "점토를 벽돌로 즉시 변환"),
        SHOV_FORTUNE_2(EquipSub.SHOVEL, Rarity.EPIC, "FORTUNE", "행운 II", "드롭 증가 II"),
        SHOV_CONCRETE(EquipSub.SHOVEL, Rarity.EPIC, null, "콘크리트 마술", "콘크리트 가루 즉시 굳힘"),
        SHOV_HASTE(EquipSub.SHOVEL, Rarity.EPIC, null, "대지 질주", "굴착 시 성급함 I + 신속 I"),
        SHOV_FORTUNE_3(EquipSub.SHOVEL, Rarity.LEGENDARY, "FORTUNE", "행운 III", "드롭 극대화 III"),
        SHOV_RELIC(EquipSub.SHOVEL, Rarity.LEGENDARY, null, "고대 유물 발굴", "자연 토양 발굴 (뽑기권 기회!)"),
        SHOV_DOUBLE(EquipSub.SHOVEL, Rarity.LEGENDARY, null, "황금 삽", "자연 토양 10% 드롭 2배"),
        SHOV_MYTH_ARCANE_SAND(EquipSub.SHOVEL, Rarity.MYTHIC, null, "비전의 모래폭풍", "Shift+우클릭 5칸 마력 폭풍(밀치기+실명2초, 쿨12초)"),
        SHOV_MYTH_TERRAFORMER(EquipSub.SHOVEL, Rarity.MYTHIC, null, "창세의 지형술사", "굴착 내구 소모 50% 경감 & 성급함II + 신속I"),
        SHOV_MYTH_ANCIENT_STRATA(EquipSub.SHOVEL, Rarity.MYTHIC, null, "고대 문명의 유산", "자연 토양 0.5% 희귀 유물(금/다이아/뽑기권) 발굴"),

        // =====================================================================
        // D. 괭이 (기존 14종 + 신화 3종 = 17종)
        // =====================================================================
        HOE_EXP(EquipSub.HOE, Rarity.COMMON, null, "농사 숙련", "성숙 작물 40% 추가 경험치 +2"),
        HOE_TOUGH(EquipSub.HOE, Rarity.COMMON, null, "내구 보강", "25% 확률 내구 소모 무효"),
        HOE_SEED_BONEMEAL(EquipSub.HOE, Rarity.COMMON, null, "씨앗 정제기", "잉여 씨앗 25% 뼛가루 변환"),
        HOE_SATING(EquipSub.HOE, Rarity.COMMON, null, "농부의 식탁", "성숙 작물 10% 허기 +1"),
        HOE_FORTUNE_1(EquipSub.HOE, Rarity.RARE, "FORTUNE", "행운 I", "전 작물 균등 보너스 +10%"),
        HOE_SILK(EquipSub.HOE, Rarity.RARE, "SILK", "섬세한 손길 I", "원본 채굴 (행운 상충)"),
        HOE_TILL_3X3(EquipSub.HOE, Rarity.RARE, null, "광역 경작", "우클릭 3×3 경작 (Shift해제)"),
        HOE_SPEED(EquipSub.HOE, Rarity.RARE, null, "들녘 발걸음", "성숙 작물 수확 시 신속 I 3초"),
        HOE_FORTUNE_2(EquipSub.HOE, Rarity.EPIC, "FORTUNE", "행운 II", "전 작물 균등 보너스 +20%"),
        HOE_FERTILE(EquipSub.HOE, Rarity.EPIC, null, "비옥한 손길", "재파종 시 15% 1~2단계 즉시 성장"),
        HOE_SPRING(EquipSub.HOE, Rarity.EPIC, null, "봄바람", "수확 시 주변 미성숙 작물 성장"),
        HOE_FORTUNE_3(EquipSub.HOE, Rarity.LEGENDARY, "FORTUNE", "행운 III", "전 작물 균등 보너스 +30%"),
        HOE_GOLDEN_EAR(EquipSub.HOE, Rarity.LEGENDARY, null, "황금 이삭", "0.5% 황금 당근/감자/뽑기권"),
        HOE_DOUBLE_CROP(EquipSub.HOE, Rarity.LEGENDARY, null, "황금 낫", "성숙 작물 5% (수박·사탕수수 3%) 2배"),
        HOE_MYTH_REAPER(EquipSub.HOE, Rarity.MYTHIC, null, "명계의 사신낫", "근접 타격 시 위축+출혈(3초) & 수확 시 신속II 3초"),
        HOE_MYTH_EDEN_BLESSING(EquipSub.HOE, Rarity.MYTHIC, null, "에덴의 축복", "재파종 35% 2단계 성장 & 주변 5칸 작물 동시 개화"),
        HOE_MYTH_GOLDEN_HARVEST(EquipSub.HOE, Rarity.MYTHIC, null, "황금 신전의 풍요", "성숙 작물 1.0% 황금 당근/사과/뽑기권 발굴"),

        // =====================================================================
        // E. 근접 무기 (기존 14종 + 신화 4종 = 18종)
        // =====================================================================
        MELEE_KNOCKBACK(EquipSub.MELEE, Rarity.COMMON, null, "밀치기 I", "적 넉백 강화"),
        MELEE_SMITE(EquipSub.MELEE, Rarity.COMMON, null, "언데드 강타", "언데드 피해 +20%"),
        MELEE_BUTCHER(EquipSub.MELEE, Rarity.COMMON, null, "도살자", "가축 피해 +25%"),
        MELEE_GUARDIAN(EquipSub.MELEE, Rarity.COMMON, null, "수호자", "내 반려동물 오폭 100% 차단"),
        MELEE_FIRE(EquipSub.MELEE, Rarity.RARE, null, "발화 I", "적에게 화상 부여"),
        MELEE_LOOTING_1(EquipSub.MELEE, Rarity.RARE, "LOOTING", "약탈 I", "전리품 증가 I"),
        MELEE_REALM_SLAYER(EquipSub.MELEE, Rarity.RARE, null, "이계 사냥꾼", "네더·엔드 몹 피해 +18%"),
        MELEE_SWIFT(EquipSub.MELEE, Rarity.RARE, null, "전장의 발걸음", "몹 처치 시 신속 I 3초"),
        MELEE_LOOTING_2(EquipSub.MELEE, Rarity.EPIC, "LOOTING", "약탈 II", "몬스터 II (가축 I 상한)"),
        MELEE_FIRST_STRIKE(EquipSub.MELEE, Rarity.EPIC, null, "선제 일격", "만피 적 첫 타격 +30%"),
        MELEE_BLEED(EquipSub.MELEE, Rarity.EPIC, null, "출혈", "25% 확률 3초 지속 출혈 피해"),
        MELEE_LOOTING_3(EquipSub.MELEE, Rarity.LEGENDARY, "LOOTING", "약탈 III", "몬스터 III (가축 I 상한)"),
        MELEE_FROST(EquipSub.MELEE, Rarity.LEGENDARY, null, "혹한의 검", "20% 확률 2.5초 둔화 II+빙결"),
        MELEE_DOUBLE_LOOT(EquipSub.MELEE, Rarity.LEGENDARY, null, "풍요의 사냥", "몬스터 6% (보스·셜커 3%/가축제외) 2배"),
        MELEE_MYTH_GALE(EquipSub.MELEE, Rarity.MYTHIC, null, "질풍검의 극의", "3타 스킬 피해 +25% & 질풍 신속II 3초"),
        MELEE_MYTH_EXECUTION(EquipSub.MELEE, Rarity.MYTHIC, null, "처형인의 심판", "HP 18%↓ 일반 몹 즉결 처형 (보스·중간보스 면역)"),
        MELEE_MYTH_SERAPHIM(EquipSub.MELEE, Rarity.MYTHIC, null, "천상의 단죄검", "치명타 시 3칸 신성 파동(+3.5) & 언데드·이계 +15%"),
        MELEE_MYTH_VOID_REND(EquipSub.MELEE, Rarity.MYTHIC, null, "심연의 단절", "15% 확률 방어 무시 고정 피해 +4.0 (내부 쿨 3초)"),

        // =====================================================================
        // F. 원거리 무기 (기존 14종 + 신화 4종 = 18종)
        // =====================================================================
        RNG_PUNCH(EquipSub.RANGED, Rarity.COMMON, null, "밀어내기 I", "원거리 넉백 강화"),
        RNG_SMITE(EquipSub.RANGED, Rarity.COMMON, null, "성스러운 화살", "언데드 피해 +20%"),
        RNG_GUARDIAN(EquipSub.RANGED, Rarity.COMMON, null, "수호의 시위", "내 반려동물 오폭 100% 차단"),
        RNG_QUIVER(EquipSub.RANGED, Rarity.COMMON, null, "가벼운 화살통", "명중 시 20% 신속 I"),
        RNG_FLAME(EquipSub.RANGED, Rarity.RARE, null, "화염 I", "화살 화상 부여"),
        RNG_LOOTING_1(EquipSub.RANGED, Rarity.RARE, "LOOTING", "약탈 I", "원거리 전리품 증가 I"),
        RNG_REALM(EquipSub.RANGED, Rarity.RARE, null, "차원 사수", "네더·엔드 몹 피해 +18%"),
        RNG_PINPOINT(EquipSub.RANGED, Rarity.RARE, null, "정밀 사격", "20칸 이상 명중 피해 +15%"),
        RNG_LOOTING_2(EquipSub.RANGED, Rarity.EPIC, "LOOTING", "약탈 II", "몬스터 II (가축 I 상한)"),
        RNG_OPTICS(EquipSub.RANGED, Rarity.EPIC, null, "저격의 눈", "15칸 이상 거리 비례 최대 +30%"),
        RNG_FROST_ARROW(EquipSub.RANGED, Rarity.EPIC, null, "빙결 화살", "25% 확률 둔화 II+눈꽃"),
        RNG_LOOTING_3(EquipSub.RANGED, Rarity.LEGENDARY, "LOOTING", "약탈 III", "몬스터 III (가축 I 상한)"),
        RNG_MARKSMAN(EquipSub.RANGED, Rarity.LEGENDARY, null, "무중력 명사수", "화살 무중력 직선 발사!"),
        RNG_DOUBLE_LOOT(EquipSub.RANGED, Rarity.LEGENDARY, null, "풍요의 사냥", "몬스터 6% (보스·셜커 3%/가축제외) 2배"),
        RNG_MYTH_STORM_SEAL(EquipSub.RANGED, Rarity.MYTHIC, null, "폭풍 사수의 인장", "명중 25% 연쇄 낙뢰(주변 2명 +3.0) & 신속II 2초"),
        RNG_MYTH_STAR_PIERCER(EquipSub.RANGED, Rarity.MYTHIC, null, "성좌의 천공시", "18칸+ 원거리 피해 +25% & 무중력 고속 직선 사격"),
        RNG_MYTH_ABSOLUTE_ZERO(EquipSub.RANGED, Rarity.MYTHIC, null, "절대영도의 시위", "명중 20% 3칸 서리 장판(둔화III 3초 + 빙결 피해)"),
        RNG_MYTH_CRIMSON_MARK(EquipSub.RANGED, Rarity.MYTHIC, null, "천벌의 낙인", "피격 대상 6초 낙인(받는 피해 +15% & 발광 추적)"),

        // =====================================================================
        // G-1. 투구 (기존 10종 + 신화 3종 = 13종)
        // =====================================================================
        HELM_THORNS(EquipSub.HELMET, Rarity.COMMON, null, "가시 I", "피격 시 반사 피해"),
        HELM_BLAST(EquipSub.HELMET, Rarity.COMMON, null, "폭발 보호 I", "폭발 피해 감소"),
        HELM_FIRE_PROT(EquipSub.HELMET, Rarity.COMMON, null, "화염 보호 I", "화염 피해 감소"),
        HELM_RESP_1(EquipSub.HELMET, Rarity.RARE, "RESP", "호흡 I", "수중 호흡 증가 I"),
        HELM_AQUA(EquipSub.HELMET, Rarity.RARE, null, "친수성", "수중 채광 속도 정상화"),
        HELM_NIGHT_VISION(EquipSub.HELMET, Rarity.RARE, null, "야간 투시", "착용 중 영구 야간 투시"),
        HELM_RESP_2(EquipSub.HELMET, Rarity.EPIC, "RESP", "호흡 II", "수중 호흡 증가 II"),
        HELM_SATIETY(EquipSub.HELMET, Rarity.EPIC, null, "포만 투구", "배고픔 소모 30% 방지"),
        HELM_RESP_3(EquipSub.HELMET, Rarity.LEGENDARY, "RESP", "호흡 III", "수중 호흡 극대화 III"),
        HELM_AEGIS(EquipSub.HELMET, Rarity.LEGENDARY, null, "불굴의 의지", "치명상 생존 (타 생존기 3분 공유 쿨)"),
        HELM_MYTH_SOVEREIGN(EquipSub.HELMET, Rarity.MYTHIC, null, "성현의 왕관", "경험치 +35% · 무한 수중 호흡 · 영구 야간 투시"),
        HELM_MYTH_OMNISCIENCE(EquipSub.HELMET, Rarity.MYTHIC, null, "천리안의 성관", "치명 피해 +10% & 웅크리기 10칸 적 탐지(쿨15초)"),
        HELM_MYTH_PURIFICATION(EquipSub.HELMET, Rarity.MYTHIC, null, "성역의 면류관", "독·위축·실명·어둠 60% 단축 & 허기 소모 50% 방지"),

        // =====================================================================
        // G-2. 흉갑 (기존 10종 + 신화 3종 = 13종)
        // =====================================================================
        CHEST_THORNS(EquipSub.CHESTPLATE, Rarity.COMMON, null, "가시 I", "피격 시 반사 피해"),
        CHEST_BLAST(EquipSub.CHESTPLATE, Rarity.COMMON, null, "폭발 보호 I", "폭발 피해 감소"),
        CHEST_PROJ(EquipSub.CHESTPLATE, Rarity.COMMON, null, "발사체 보호 I", "화살 피해 감소"),
        CHEST_FIRE_PROT(EquipSub.CHESTPLATE, Rarity.RARE, null, "화염 보호 II", "화염 피해 감소 II"),
        CHEST_REGEN_REST(EquipSub.CHESTPLATE, Rarity.RARE, null, "휴식의 갑옷", "비전투 8초 후 체력 서서히 회복"),
        CHEST_STURDY(EquipSub.CHESTPLATE, Rarity.RARE, null, "철벽", "근접 받는 피해 -5%"),
        CHEST_VITALITY(EquipSub.CHESTPLATE, Rarity.EPIC, null, "활력", "최대 체력 +1칸(+2 HP)"),
        CHEST_EVASION(EquipSub.CHESTPLATE, Rarity.EPIC, null, "회피", "8% 확률 피격 회피"),
        CHEST_PHOENIX(EquipSub.CHESTPLATE, Rarity.LEGENDARY, "SURVIVE", "불사조의 숨결", "치명상 생존 + 화염저항 (타 생존기 3분 공유 쿨)"),
        CHEST_IRON_WILL(EquipSub.CHESTPLATE, Rarity.LEGENDARY, null, "거인의 갑주", "최대 체력 +2칸 & 넉백 저항"),
        CHEST_MYTH_IMMORTAL(EquipSub.CHESTPLATE, Rarity.MYTHIC, "SURVIVE", "불멸의 성채", "HP 2칸↓ 시 2초 무적+HP 50% 회복+넉백 (3분 공유 쿨)"),
        CHEST_MYTH_DRAGONBLOOD(EquipSub.CHESTPLATE, Rarity.MYTHIC, null, "고룡의 혈갑", "최대 체력 +3칸(+6 HP) & 화염·용암 피해 -40%"),
        CHEST_MYTH_SERAPH_AEGIS(EquipSub.CHESTPLATE, Rarity.MYTHIC, null, "치천사의 성갑", "모든 받는 피해 -8% & 피격 12% 재생 II 3초"),

        // =====================================================================
        // G-3. 각반 (기존 10종 + 신화 3종 = 13종)
        // =====================================================================
        LEG_THORNS(EquipSub.LEGGINGS, Rarity.COMMON, null, "가시 I", "피격 시 반사 피해"),
        LEG_BLAST(EquipSub.LEGGINGS, Rarity.COMMON, null, "폭발 보호 I", "폭발 피해 감소"),
        LEG_PROJ(EquipSub.LEGGINGS, Rarity.COMMON, null, "발사체 보호 I", "화살 피해 감소"),
        LEG_FIRE_PROT(EquipSub.LEGGINGS, Rarity.RARE, null, "화염 보호 II", "화염 피해 감소 II"),
        LEG_SWIFT_SNEAK(EquipSub.LEGGINGS, Rarity.RARE, "SWIFT_SNEAK", "신속 잠행 II", "웅크리기 이동 속도 증가 II"),
        LEG_STRIDE(EquipSub.LEGGINGS, Rarity.RARE, null, "경보", "이동 속도 +4%"),
        LEG_SWIFT_SNEAK_3(EquipSub.LEGGINGS, Rarity.EPIC, "SWIFT_SNEAK", "신속 잠행 III", "웅크리기 이동 속도 극대화 III"),
        LEG_AGILITY(EquipSub.LEGGINGS, Rarity.EPIC, null, "민첩", "점프 강화 I + 이속 +3%"),
        LEG_DASH(EquipSub.LEGGINGS, Rarity.LEGENDARY, null, "질풍의 각반", "이속 +7% & 회피 +6%"),
        LEG_TITAN_STEP(EquipSub.LEGGINGS, Rarity.LEGENDARY, null, "부동명왕", "넉백 저항 & 폭발 피해 -15%"),
        LEG_MYTH_ZEPHYR(EquipSub.LEGGINGS, Rarity.MYTHIC, "SWIFT_SNEAK", "신풍의 화신", "이속 +12% · 점프 강화 I · 신속 잠행 III"),
        LEG_MYTH_PHANTOM_STEP(EquipSub.LEGGINGS, Rarity.MYTHIC, null, "환영의 그림자보", "회피 +10% (총합 캡 20%) & 회피 시 신속II 2초"),
        LEG_MYTH_ATLAS_WARD(EquipSub.LEGGINGS, Rarity.MYTHIC, null, "아틀라스의 결계", "넉백 저항 +60% & 폭발·발사체 피해 -20%"),

        // =====================================================================
        // G-4. 부츠 (기존 10종 + 신화 3종 = 13종)
        // =====================================================================
        BOOT_THORNS(EquipSub.BOOTS, Rarity.COMMON, null, "가시 I", "피격 시 반사 피해"),
        BOOT_BLAST(EquipSub.BOOTS, Rarity.COMMON, null, "폭발 보호 I", "폭발 피해 감소"),
        BOOT_SOUL_SPEED(EquipSub.BOOTS, Rarity.COMMON, null, "영혼 가속 I", "영혼 모래 위 가속"),
        BOOT_FEATHER_1(EquipSub.BOOTS, Rarity.RARE, "FEATHER", "가벼운 착지 I", "낙하 피해 감소 I"),
        BOOT_FEATHER_2(EquipSub.BOOTS, Rarity.RARE, "FEATHER", "가벼운 착지 II", "낙하 피해 감소 II"),
        BOOT_DEPTH_1(EquipSub.BOOTS, Rarity.RARE, "DEPTH", "물갈퀴 II", "수중 이동 속도 증가"),
        BOOT_FEATHER_3(EquipSub.BOOTS, Rarity.EPIC, "FEATHER", "가벼운 착지 III", "낙하 피해 감소 III"),
        BOOT_MAGMA_WALK(EquipSub.BOOTS, Rarity.EPIC, null, "용암 보행", "마그마 면역 & 용암 진입 화염저항"),
        BOOT_FEATHER_4(EquipSub.BOOTS, Rarity.LEGENDARY, "FEATHER", "가벼운 착지 IV", "낙하 피해 극감 IV"),
        BOOT_TECTONIC(EquipSub.BOOTS, Rarity.LEGENDARY, null, "대지 충격파", "6칸+ 낙하 시 주변 충격파 & 감쇠"),
        BOOT_MYTH_SKYSTRIDER(EquipSub.BOOTS, Rarity.MYTHIC, null, "천공의 비상화", "웅크린 뒤 도약 부스트(쿨8초) & 낙하 피해 -70%"),
        BOOT_MYTH_GLACIER_LORD(EquipSub.BOOTS, Rarity.MYTHIC, "DEPTH", "빙하 군주의 발걸음", "마그마 면역 · 물갈퀴 III · 수중/빙판 가속"),
        BOOT_MYTH_TEMPEST_RUNNER(EquipSub.BOOTS, Rarity.MYTHIC, null, "뇌전의 질주자", "질주 유지 시 질풍 버프(이속 +15% & 번개 자취)"),

        // =====================================================================
        // H. 낚싯대 (기존 14종 + 신화 3종 = 17종, 전설/신화 상충 계열 완비!)
        // =====================================================================
        ROD_ANTI_JUNK(EquipSub.ROD, Rarity.COMMON, null, "어부의 눈썰미", "잡템 35% 물고기 전환 + 희귀 +0.5%"),
        ROD_EXP(EquipSub.ROD, Rarity.COMMON, null, "낚시 숙련", "낚시 추가 경험치 +4"),
        ROD_SATING(EquipSub.ROD, Rarity.COMMON, null, "강태공의 여유", "낚시 성공 10% 허기 +1"),
        ROD_CALM(EquipSub.ROD, Rarity.COMMON, null, "내구 보강", "25% 확률 내구 소모 무효"),
        ROD_LUCK_1(EquipSub.ROD, Rarity.RARE, "LUCK_SEA", "바다의 행운 I", "희귀 보정 +0.5%"),
        ROD_ALERT(EquipSub.ROD, Rarity.RARE, null, "입질 감지", "입질 시 종소리 + 액션바"),
        ROD_TREASURE(EquipSub.ROD, Rarity.RARE, null, "보물 감각", "0.3% 금조각/뽑기권 추가"),
        ROD_SHARP_HOOK(EquipSub.ROD, Rarity.RARE, null, "날카로운 바늘", "낚싯대 타격 피해 +3.0"),
        ROD_LUCK_2(EquipSub.ROD, Rarity.EPIC, "LUCK_SEA", "바다의 행운 II", "대어 확률 +1.0%"),
        ROD_BIG_SENSE(EquipSub.ROD, Rarity.EPIC, null, "대어 탐색", "대어 +1.5% · 희귀 +0.8%"),
        ROD_MASTER_LINE(EquipSub.ROD, Rarity.EPIC, null, "명인의 낚싯줄", "경험치 +6 & 15% 신속 I"),
        ROD_LUCK_3(EquipSub.ROD, Rarity.LEGENDARY, "LUCK_SEA", "바다의 행운 III", "희귀 보정 +1.0%"),
        ROD_LEGEND_2X(EquipSub.ROD, Rarity.LEGENDARY, "ROD_LEGEND", "전설 어부의 축복", "MegaFish 전설 확률 2배! (신화 전설과 상충)"),
        ROD_TWIN_HOOK(EquipSub.ROD, Rarity.LEGENDARY, "ROD_TWIN", "쌍둥이 바늘", "쌍낚시 확률 +4% (+10시 19% · 신화 쌍낚시 상충)"),
        ROD_MYTH_POSEIDON(EquipSub.ROD, Rarity.MYTHIC, "ROD_LEGEND", "해신 포세이돈의 축복", "MegaFish 전설 2.5배 + 희귀 +1.5% (전설어부 상충)"),
        ROD_MYTH_LEVIATHAN_NET(EquipSub.ROD, Rarity.MYTHIC, "ROD_TWIN", "리바이어던의 만선망", "MegaFish 쌍낚시 +10%(+10시 25%) + 대어 +1.5%"),
        ROD_MYTH_TIDAL_ORACLE(EquipSub.ROD, Rarity.MYTHIC, null, "심해 해류술사의 지팡이", "낚시 25% 주변 6칸 아군 치유(+2 HP) & 0.6% 보물");

        public final EquipSub sub;
        public final Rarity rarity;
        public final String family;
        public final String label;
        public final String desc;

        Imprint(EquipSub sub, Rarity rarity, String family, String label, String desc) {
            this.sub = sub;
            this.rarity = rarity;
            this.family = family;
            this.label = label;
            this.desc = desc;
        }

        public boolean isMythic() {
            return rarity == Rarity.MYTHIC;
        }

        public static Imprint fromName(String raw) {
            if (raw == null || raw.isBlank()) return null;
            String key = raw.toUpperCase(Locale.ROOT);
            key = switch (key) {
                case "TOOL_EXP" -> "PICK_EXP";
                case "TOOL_TOUGH" -> "PICK_TOUGH";
                case "TOOL_FORTUNE_1" -> "PICK_FORTUNE_1";
                case "TOOL_FORTUNE_2" -> "PICK_FORTUNE_2";
                case "TOOL_FORTUNE_3" -> "PICK_FORTUNE_3";
                case "TOOL_SILK" -> "PICK_SILK";
                case "TOOL_ORE_SENSE" -> "PICK_ORE_SENSE";
                case "TOOL_DOUBLE_ORE" -> "PICK_DOUBLE_ORE";
                case "WEP_KNOCKBACK" -> "MELEE_KNOCKBACK";
                case "WEP_SMITE" -> "MELEE_SMITE";
                case "WEP_FIRE" -> "MELEE_FIRE";
                case "WEP_LOOTING_1" -> "MELEE_LOOTING_1";
                case "WEP_LOOTING_2" -> "MELEE_LOOTING_2";
                case "WEP_LOOTING_3" -> "MELEE_LOOTING_3";
                case "WEP_DOUBLE_LOOT" -> "MELEE_DOUBLE_LOOT";
                case "ARM_THORNS" -> "CHEST_THORNS";
                case "ARM_BLAST" -> "CHEST_BLAST";
                case "ARM_FEATHER_1" -> "BOOT_FEATHER_1";
                case "ARM_FEATHER_2" -> "BOOT_FEATHER_2";
                case "ARM_FEATHER_3" -> "BOOT_FEATHER_3";
                case "ARM_FEATHER_4" -> "BOOT_FEATHER_4";
                case "ARM_RESP_1" -> "HELM_RESP_1";
                case "ARM_RESP_2" -> "HELM_RESP_2";
                case "ARM_RESP_3" -> "HELM_RESP_3";
                case "ARM_AQUA" -> "HELM_AQUA";
                case "ARM_DEPTH" -> "BOOT_DEPTH_1";
                case "ARM_SECOND_CHANCE" -> "CHEST_PHOENIX";
                default -> key;
            };
            try {
                return valueOf(key);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }

        public static List<Imprint> poolFor(EquipSub sub, Rarity rarity) {
            List<Imprint> out = new ArrayList<>();
            for (Imprint imp : values()) {
                if (imp.sub == sub && imp.rarity == rarity) out.add(imp);
            }
            return out;
        }

        public static List<Imprint> nonMythicForSub(EquipSub sub) {
            List<Imprint> out = new ArrayList<>();
            for (Imprint imp : values()) {
                if (imp.sub == sub && !imp.isMythic()) out.add(imp);
            }
            return out;
        }

        public static List<Imprint> mythicForSub(EquipSub sub) {
            List<Imprint> out = new ArrayList<>();
            for (Imprint imp : values()) {
                if (imp.sub == sub && imp.isMythic()) out.add(imp);
            }
            return out;
        }

        public static List<Imprint> allMythics() {
            List<Imprint> out = new ArrayList<>();
            for (Imprint imp : values()) {
                if (imp.isMythic()) out.add(imp);
            }
            return out;
        }
    }
}
