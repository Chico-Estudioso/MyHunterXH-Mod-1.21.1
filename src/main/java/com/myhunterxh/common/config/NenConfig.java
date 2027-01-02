package com.myhunterxh.common.config;

import com.myhunterxh.race.piece.Change;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Toda la configuracion numerica del sistema de Nen. Ningun valor del sistema
 * debe estar hardcodeado: todo se lee desde aqui. Implementado con NeoForge Config.
 */
public final class NenConfig {

    public static final ModConfigSpec SPEC;
    public static final NenConfig COMMON;

    static {
        Pair<NenConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(NenConfig::new);
        COMMON = pair.getLeft();
        SPEC = pair.getRight();
    }

    // --- El Continente Oscuro (paquete expedition) ---
    public final ModConfigSpec.DoubleValue seedAura;
    public final ModConfigSpec.IntValue seedSeconds;
    public final ModConfigSpec.DoubleValue fruitAura;
    public final ModConfigSpec.IntValue fruitSeconds;
    public final ModConfigSpec.DoubleValue fruitRipen;
    public final ModConfigSpec.DoubleValue rootDamage;
    public final ModConfigSpec.IntValue rootEvery;
    public final ModConfigSpec.DoubleValue islandMemory;
    public final ModConfigSpec.DoubleValue airDamage;
    public final ModConfigSpec.IntValue[] pressureSeconds;
    public final ModConfigSpec.IntValue pressureRelief;
    public final ModConfigSpec.DoubleValue pressureDamage;
    public final ModConfigSpec.DoubleValue pressureAura;
    public final ModConfigSpec.IntValue[] sealSeconds;
    public final ModConfigSpec.IntValue[] trialSeconds;
    public final ModConfigSpec.DoubleValue[] trialDamage;
    public final ModConfigSpec.IntValue[] giantLevel;
    public final ModConfigSpec.DoubleValue[] giantHealth;
    public final ModConfigSpec.DoubleValue[] giantHealthLevel;
    public final ModConfigSpec.DoubleValue[] giantDamage;
    public final ModConfigSpec.DoubleValue giantShut;
    public final ModConfigSpec.DoubleValue giantWide;
    public final ModConfigSpec.DoubleValue giantShutMost;
    public final ModConfigSpec.DoubleValue giantOpenMost;
    public final ModConfigSpec.DoubleValue giantWideMost;
    public final ModConfigSpec.DoubleValue giantThirstAura;
    public final ModConfigSpec.DoubleValue giantThirstHeal;
    public final ModConfigSpec.IntValue giantSewnTicks;
    public final ModConfigSpec.IntValue crustSeconds;
    public final ModConfigSpec.DoubleValue pulseShare;
    public final ModConfigSpec.IntValue callSeconds;
    public final ModConfigSpec.IntValue memoryReach;
    public final ModConfigSpec.IntValue memoryJenny;
    public final ModConfigSpec.IntValue districtXp;
    public final ModConfigSpec.IntValue districtJenny;

    // --- Prestigio (paquete prestige) ---
    public final ModConfigSpec.DoubleValue veinChance;
    public final ModConfigSpec.DoubleValue beltBelow;
    public final ModConfigSpec.DoubleValue beltAura;
    public final ModConfigSpec.IntValue beltSeconds;
    public final ModConfigSpec.IntValue forgeRepairSeconds;
    public final ModConfigSpec.IntValue beaconSeconds;
    public final ModConfigSpec.IntValue loadoutSeconds;
    public final ModConfigSpec.IntValue trackerRadius;
    public final ModConfigSpec.DoubleValue temperStep;
    public final ModConfigSpec.IntValue temperCost;

    // --- Caza (paquete hunt) ---
    public final ModConfigSpec.BooleanValue huntGames;
    public final ModConfigSpec.BooleanValue huntNeedsMark;
    public final ModConfigSpec.IntValue huntMarkLook, huntMarkSeconds, huntMarkMax, huntMarkHerd, huntKnifePreys;
    public final ModConfigSpec.IntValue huntBodySeconds;
    public final ModConfigSpec.IntValue huntMaxBodies;
    public final ModConfigSpec.IntValue huntStudiesPerReward;
    public final ModConfigSpec.DoubleValue huntSpoil;
    public final ModConfigSpec.DoubleValue huntWeaponClean;
    public final ModConfigSpec.DoubleValue huntSkinningSteady;
    /** XP, Jenny de una bolsa y reputación de una insignia, según la letra (de D a SS). */
    public final ModConfigSpec.IntValue[] huntXp;
    public final ModConfigSpec.IntValue[] huntJenny;
    public final ModConfigSpec.IntValue[] huntReputation;
    // Bestias alfa.
    public final ModConfigSpec.IntValue alphaMargin;
    public final ModConfigSpec.DoubleValue alphaHealth;
    public final ModConfigSpec.DoubleValue alphaHealthPerLevel;
    public final ModConfigSpec.DoubleValue alphaDamage;
    public final ModConfigSpec.DoubleValue alphaDamagePerLevel;
    public final ModConfigSpec.IntValue alphaRest;
    public final ModConfigSpec.IntValue alphaBackMinutes;
    public final ModConfigSpec.DoubleValue alphaXpPerLevel;
    public final ModConfigSpec.DoubleValue alphaHatsuMost;
    // Equipo de caza: lo que da cada armadura entera en SS, y la parte que da cada letra.
    public final ModConfigSpec.DoubleValue huntBeastDamage;
    public final ModConfigSpec.DoubleValue huntScaleKnockback;
    public final ModConfigSpec.DoubleValue huntSilkSpeed;
    public final ModConfigSpec.DoubleValue huntSpecterAura;
    public final ModConfigSpec.DoubleValue[] huntGradeShare;
    // Instintos.
    public final ModConfigSpec.IntValue instinctEmberSeconds;
    public final ModConfigSpec.IntValue instinctEmberRecharge;
    public final ModConfigSpec.IntValue instinctTrailRadius;
    public final ModConfigSpec.DoubleValue instinctClaw;
    public final ModConfigSpec.DoubleValue instinctShell;
    public final ModConfigSpec.IntValue instinctTremorRadius;

    // --- Enemigos corrientes que crecen con el jugador (FoeGrowth) ---
    public final ModConfigSpec.DoubleValue foePerPlayerLevel;
    public final ModConfigSpec.IntValue foeAwakenLevel;
    public final ModConfigSpec.DoubleValue foeHealthGrowth;
    public final ModConfigSpec.DoubleValue foeDamagePerLevel;
    public final ModConfigSpec.IntValue foeIslandMargin;
    public final ModConfigSpec.DoubleValue foeXpPerLevel;
    /** Los que salen sueltos por el mundo. */
    /** Los que suben a su ritmo, por el nombre de su entidad. */
    public final java.util.Map<String, ModConfigSpec.DoubleValue> foeOwnGrowth = new java.util.HashMap<>();
    public final ModConfigSpec.DoubleValue looseBornPerLevel, looseHealth, looseDamage, looseForgives, looseXpPerLevel;
    public final ModConfigSpec.DoubleValue foeFuryEnhancer;
    public final ModConfigSpec.DoubleValue foeFuryTransmuter;
    public final ModConfigSpec.DoubleValue foeFurySpecialist;
    public final ModConfigSpec.DoubleValue foeBlast;

    // --- Regeneracion ---
    public final ModConfigSpec.IntValue regenRefillSeconds;
    public final ModConfigSpec.DoubleValue regenOutOfCombat;
    public final ModConfigSpec.DoubleValue regenZetsu, zetsuNotice;
    public final ModConfigSpec.DoubleValue regenAuraOff;

    // --- Ren (estado sostenido) ---
    public final ModConfigSpec.DoubleValue renBoostMultiplier;
    public final ModConfigSpec.IntValue renDurationTicks;
    public final ModConfigSpec.IntValue renCooldownTicks;
    public final ModConfigSpec.IntValue renCooldownMinTicks;
    public final ModConfigSpec.DoubleValue renCooldownPerHeld;
    public final ModConfigSpec.DoubleValue renStrikeMultiplier;
    public final ModConfigSpec.DoubleValue renDrainPerSecond;

    // --- XP por combate y dominio del aura (Fase 8) ---
    public final ModConfigSpec.DoubleValue xpNenDamagePerPoint;
    public final ModConfigSpec.IntValue xpNenDamageCap;
    public final ModConfigSpec.IntValue xpNenDamageRefillPerSecond;
    public final ModConfigSpec.IntValue xpSustainPerInterval;
    public final ModConfigSpec.IntValue xpSustainIntervalTicks;

    // --- Meditacion (Piedra de Meditacion) ---
    // ── Ciencia Quimera ──
    public final ModConfigSpec.IntValue prepSeconds;
    public final ModConfigSpec.IntValue wrapSeconds;
    public final ModConfigSpec.DoubleValue prepTraining;
    public final ModConfigSpec.DoubleValue prepEn;
    public final ModConfigSpec.IntValue prepShu;
    public final ModConfigSpec.DoubleValue prepMeditation;
    public final ModConfigSpec.DoubleValue awakeTime;
    public final ModConfigSpec.DoubleValue awakeDamage;

    public final ModConfigSpec.IntValue meditationIntervalTicks;
    public final ModConfigSpec.IntValue meditationXpPerInterval;
    public final ModConfigSpec.DoubleValue meditationAuraPerInterval;
    public final ModConfigSpec.IntValue meditationDailyXpCap;

    // --- Prueba de Ren (batir tu marca de Ren sostenido) ---
    public final ModConfigSpec.IntValue renTestMilestoneTicks;
    public final ModConfigSpec.IntValue renTestXpPerMilestone;
    public final ModConfigSpec.DoubleValue renTestAuraPerMilestone;

    // --- Ko (golpe concentrado) ---
    public final ModConfigSpec.IntValue koWindowTicks;
    public final ModConfigSpec.DoubleValue koRefund;
    /** Coste de Ko (fracción del aura MÁXIMA) escalado por tier — decisión táctica, no DPS sostenido. */
    public final ModConfigSpec.DoubleValue koCostPrincipiante;
    public final ModConfigSpec.DoubleValue koCostAvanzado;
    public final ModConfigSpec.DoubleValue koCostExperto;
    public final ModConfigSpec.DoubleValue koCostElite;
    public final ModConfigSpec.IntValue koCooldownTicks;
    // Multiplicadores de Ko por tier (dañoKo = 1×mult; el puño supera armas vanilla a tier alto)
    public final ModConfigSpec.DoubleValue koTierPrincipiante;
    public final ModConfigSpec.DoubleValue koTierAvanzado;
    public final ModConfigSpec.DoubleValue koTierExperto;
    public final ModConfigSpec.DoubleValue koTierElite;

    // --- Ken (defensa total) ---
    public final ModConfigSpec.DoubleValue kenCostPerSecond;

    // --- Ryu (redistribucion de aura: ataque + defensa equilibrados) ---
    public final ModConfigSpec.DoubleValue ryuStrikeMultiplier;
    public final ModConfigSpec.DoubleValue ryuDrainPerSecond;

    // --- Ten (el aura defensiva tambien refuerza levemente los golpes) ---
    public final ModConfigSpec.DoubleValue tenOffenseMultiplier;

    // --- Banco de Jenny (cajero: monedero <-> monedas fisicas) ---
    public final ModConfigSpec.IntValue bankCoinValue;

    // --- En (percepcion de aura) ---
    public final ModConfigSpec.DoubleValue enCostPerSecond;
    public final ModConfigSpec.IntValue enRadiusBase;
    public final ModConfigSpec.IntValue enRadiusMax;

    // --- Gyo (revelar auras ocultas) ---
    public final ModConfigSpec.IntValue gyoDurationTicks;
    public final ModConfigSpec.IntValue gyoCooldownTicks;
    public final ModConfigSpec.IntValue clashBeats, clashEvery, clashFast, clashWindow, clashBoss, clashStagger, clashRivalEvery, clashRivalWindup;
    public final ModConfigSpec.DoubleValue clashCharge, clashRest, clashLoss, clashRivalMult;
    public final ModConfigSpec.BooleanValue clashPlayers;
    // Un mundo que se mueve
    public final ModConfigSpec.BooleanValue squadOn, groundOn;
    // --- La Caldera ---
    public final ModConfigSpec.DoubleValue[] tourneyHealth;
    public final ModConfigSpec.DoubleValue tourneyDamage, tourneyFirm, tourneyOpen, tourneyHidden, tourneyHeal, tourneyGuard, tourneyFeathers, tourneyStone, tourneyPincer, tourneyBlow, tourneyDive;
    public final ModConfigSpec.BooleanValue taleOn;
    public final ModConfigSpec.IntValue taleRest, taleNights, taleGift, taleGiftGrade;
    public final ModConfigSpec.DoubleValue taleRival, sayingNear;
    public final ModConfigSpec.IntValue calderaSee, villageSee, sayingEvery, tourneyWindow, tourneyOpenTicks, tourneyWrong, pressEach, pressDaily, pressCoal, pressExtra, pressSave;
    public final ModConfigSpec.DoubleValue calderaDrain, calderaBurst;
    public final ModConfigSpec.IntValue calderaCoal;
    // Furnadoom
    public final ModConfigSpec.DoubleValue furnadoomHealth, furnadoomHealthLevel, furnadoomShut, furnadoomWide, furnadoomMost, furnadoomShovel, furnadoomBlaze;
    public final ModConfigSpec.IntValue furnadoomOpen, furnadoomLevel, furnadoomXp;
    public final ModConfigSpec.IntValue groundSee, groundLeash, groundFriend, groundFoe, groundGrace, groundAnger, groundFame;
    public final ModConfigSpec.DoubleValue groundToll, groundGift, groundBeastLevel, groundBeastPart;
    public final ModConfigSpec.IntValue squadCell, squadDays, squadSee, squadSlope, squadSight, squadSightZetsu, squadLeash, squadShout, squadClose, squadRanged, squadStay, auraGroupSee, auraGroupLeast;
    // Los cazadores furtivos
    public final ModConfigSpec.IntValue poachLose, poachWhistleTicks, poachWhistleRest, poachMarkTicks, poachSnareMost, poachSnareArm, poachSnareTicks, poachSnareHold, poachTrackTicks;
    public final ModConfigSpec.IntValue poachShotAim, poachShotLock, poachShotRest, poachMendTicks, poachMendRest, poachGuardTicks, poachAnswerTicks, poachGuardOpen, poachNetTicks, poachNetHold;
    public final ModConfigSpec.IntValue poachSecondLevel, poachBossLevel, poachFame, poachPreyFame, poachGoal;
    public final ModConfigSpec.DoubleValue poachZetsu, poachCallRange, poachSnareHit, poachTrackRange, poachShotRange, poachShotHit, poachMendBelow, poachMendHeals, poachMendRange, poachAnswerHit, poachNetRadius, poachShare, poachBossHealth;
    public final ModConfigSpec.DoubleValue squadChance, squadChiefHealth, squadChiefDamage, squadLedDamage, squadYield, squadWorthLow, squadWorthHigh, squadStolen;
    public final ModConfigSpec.BooleanValue happenOn;
    public final ModConfigSpec.IntValue happenEvery, happenLast, happenFrom, happenTo, happenSee, happenCaravanFoes, happenCaravanBlows, happenCaravanStay, happenRockOre, happenWandererLevel, happenWandererOpenTicks;
    public final ModConfigSpec.DoubleValue happenPreyHealth, happenPreyDamage, happenWantedHealth, happenWantedDamage, happenWantedPay, happenCaravanPrice, happenWandererHealth, happenWandererLunge, happenWandererSweep, happenWandererGuard, happenWandererOpen, happenWandererPay, happenWandererLost, talkDays, talkGood, talkBad, fleeRadius;
    public final ModConfigSpec.IntValue partySize, partyInviteSeconds, duelMaxSeconds;
    public final ModConfigSpec.DoubleValue partyReach, partyXpShare, partyJobMore, partyStoryReach, partyStoryTough, duelRadius;
    // Elementos
    public final ModConfigSpec.IntValue reactTicks, reactRest, reactShockTicks, reactFreezeTicks, reactSteamTicks, reactPlagueTicks;
    public final ModConfigSpec.DoubleValue reactRadius, reactBottle, reactShock, reactShockSelf, reactFreeze, reactSteam, reactFlare, reactShatter, reactBlast;
    public final ModConfigSpec.IntValue inWindowTicks, inRestTicks, inLostTicks, inPierceLevels, inPrickTicks, inPrickEarly, inTimelyTicks, inOpenTicks, inDoubleTicks;
    public final ModConfigSpec.DoubleValue inCost, inFoeChance, inFoeHit, inDoubleHealth;
    public final ModConfigSpec.IntValue mindSlow, mindFast, mindRest, mindTurn, mindTired, mindFleeTicks, mindTwin, mindLearn, mindDodge, reflexFrom, reflexFull, reflexWild;
    public final ModConfigSpec.IntValue knackWakeTicks, knackGuardReel, knackGuardOpen, knackChaseLose;
    public final ModConfigSpec.DoubleValue knackWakeRange, knackGuardShare, knackGuardArc, knackGuardTurn, knackChaseFar, knackChaseNear, knackChaseSpeed;
    public final ModConfigSpec.BooleanValue tacticsOn;
    public final ModConfigSpec.IntValue tacticLater, tacticSteps, tacticLunge, tacticTiming, tacticTurnsClose, tacticTurnsRanged, tacticAlone, tacticAdvice, tacticStrikes, tacticSpent, tacticSpentOpen, tacticOpen, tacticHop, tacticAhead, tacticRhythm,
            tacticLungeRest, tacticLungeRestBest, tacticSecond, tacticKenAfter, tacticKenTicks, tacticKenRest, tacticKenOpen, tacticKoOpen, tacticRenTicks, tacticRenRest, tacticGyoTicks, tacticWait;
    public final ModConfigSpec.DoubleValue tacticBack, tacticCalm, tacticTechnique, tacticSpentBack, tacticLeaves, tacticLungeHit, tacticLungeHitBest, tacticLungeCost, tacticKenChance, tacticKenCost, tacticKenBlow, tacticKenHit,
            tacticKoChance, tacticKoCost, tacticKoMiss, tacticKoHit, tacticKoFury, tacticKoMost, tacticKoSpill, tacticKoDodge, tacticRenCost, tacticRenBelow, tacticZetsuBelow, tacticZetsuBack, tacticGyoCost;
    public final ModConfigSpec.DoubleValue mindChance, mindCutHit, mindAnswerHit, mindArcher, mindSpill, mindFleeAt, mindFleeTo, reflexMost, headFrom, headHit;

    // --- Mau (触): lo que cuestan por su papel y lo que mide cada una ---
    public final ModConfigSpec.DoubleValue mauAuraOffense, mauAuraGap, mauAuraExplore;
    public final ModConfigSpec.IntValue mauRestOffense, mauRestGap, mauRestExplore;
    public final ModConfigSpec.IntValue mauFistTicks, mauBraceTicks, mauBraceOpen, mauLeapHush;
    public final ModConfigSpec.DoubleValue mauFistCrit, mauFistPush, mauLeapReach, mauLeapUp, mauLeapPush, mauBraceShare, mauGreatRange, mauGreatUp;
    public final ModConfigSpec.IntValue mauElementMark, mauMantleTicks, mauGroundTicks, mauStrideTicks;
    public final ModConfigSpec.DoubleValue mauElementRange, mauElementReach, mauElementHit, mauMantleHit, mauGroundRange, mauGroundReach, mauGroundHit;
    public final ModConfigSpec.IntValue mauRayTicks, mauBeaconMost, mauBeaconTicks;
    public final ModConfigSpec.DoubleValue mauRayRange, mauRayHit, mauGrenadeReach, mauGrenadePush, mauGrenadeHit, mauCutRange, mauCutHit, mauBeaconReach;
    public final ModConfigSpec.IntValue mauPistolTicks, mauBellTicks, mauSnareTicks, mauSnareHold, mauStepsMost, mauStepsTicks;
    public final ModConfigSpec.DoubleValue mauPistolHit, mauPistolRange, mauBellRange, mauSnareRange;
    public final ModConfigSpec.IntValue mauPuppetTicks, mauNeedleTicks, mauThreadTicks;
    public final ModConfigSpec.DoubleValue mauPuppetRange, mauPuppetHit, mauPuppetThrow, mauNeedleRange, mauNeedleReach, mauThreadReach, mauHandRange;
    public final ModConfigSpec.IntValue mauDominionTicks, mauDominionMost, mauEyeTicks, mauMarkTicks;
    public final ModConfigSpec.DoubleValue mauDominionReach, mauDominionHeal, mauEyeRange, mauEyeReach, mauMarkRange;

    // --- Impacto destructivo de Hatsus (efectos ambientales, NO tocan el dano) ---
    public final ModConfigSpec.BooleanValue impactBlockDamage;       // interruptor maestro (anti-griefing)
    public final ModConfigSpec.DoubleValue impactMaxBlockHardness;   // techo de dureza (respeta obsidiana/bedrock)
    public final ModConfigSpec.IntValue impactCraterRadius;          // crateres pequenos (Jajanken Rock, etc.)
    public final ModConfigSpec.IntValue impactExplosionRadius;       // explosiones grandes (Big Bang, Rose Bomb)
    public final ModConfigSpec.BooleanValue impactElementalTerrain;  // efectos elementales en terreno (Transmutador)

    // --- Efectos 3D (GeckoLib) — opcionales; con false solo se ven las particulas vanilla ---
    public final ModConfigSpec.BooleanValue enable3dModels;    // interruptor maestro
    public final ModConfigSpec.BooleanValue enable3dAura;      // el aura alrededor del cuerpo
    public final ModConfigSpec.EnumValue<AuraDetail> auraDetail; // completa o ligera
    public final ModConfigSpec.BooleanValue auraOutline;       // contorno brillante, a través de las paredes
    public final ModConfigSpec.BooleanValue enable3dChargeOrb; // energía que se junta en la mano
    // Cartas del Libro
    private final java.util.Map<String, ModConfigSpec.IntValue> cardSeconds = new java.util.HashMap<>();
    public final ModConfigSpec.IntValue cardMagnetRadius;
    public final ModConfigSpec.IntValue cardInsightRadius;
    public final ModConfigSpec.DoubleValue cardRepair;
    public final ModConfigSpec.DoubleValue cardMirror;
    public final ModConfigSpec.DoubleValue cardPhoenix;
    public final ModConfigSpec.DoubleValue cardLesson;
    public final ModConfigSpec.IntValue cardBossLimit;
    public final ModConfigSpec.IntValue cardBossReward;
    private final java.util.Map<com.myhunterxh.card.CardRarity, ModConfigSpec.IntValue> cardRecharge =
            new java.util.EnumMap<>(com.myhunterxh.card.CardRarity.class);

    /** Segundos hasta poder repetir una carta de esta rareza. */
    public int cardRechargeSeconds(com.myhunterxh.card.CardRarity rarity) {
        return cardRecharge.get(rarity).get();
    }

    /** Segundos que dura lo que hace una carta. */
    public int cardSeconds(String cardId) {
        return cardSeconds.get(cardId).get();
    }

    // Jefes de Greed Island y Pórpora
    public final ModConfigSpec.BooleanValue bossCues;
    public final ModConfigSpec.BooleanValue doomOn;
    public final ModConfigSpec.DoubleValue doomShare;
    public final ModConfigSpec.IntValue doomSeconds;
    public final ModConfigSpec.DoubleValue bossWindup;
    public final ModConfigSpec.IntValue bossThinkTicks;
    public final ModConfigSpec.IntValue bossMinLevel;
    public final ModConfigSpec.DoubleValue bossGuard;
    public final ModConfigSpec.DoubleValue bossOpenGuard;
    public final ModConfigSpec.DoubleValue bossStaggerGuard;

    public final ModConfigSpec.BooleanValue singleRowHearts;
    public final ModConfigSpec.BooleanValue storyCalls;
    public final ModConfigSpec.BooleanValue missionPanelOn;
    public final ModConfigSpec.EnumValue<MissionSide> missionPanel;
    public final ModConfigSpec.BooleanValue castAnimations;    // postura del cuerpo al cargar y lanzar

    // Atributos del Cazador (Ficha)
    public final ModConfigSpec.IntValue attrTrainedMax;
    public final ModConfigSpec.IntValue attrPointsMax;
    public final ModConfigSpec.IntValue attrEffortCost;
    // Isla de Pórpora (arco 3). Los vectores van en el orden de IslandZone.
    public final ModConfigSpec.IntValue[] islandFoeLevel;
    public final ModConfigSpec.DoubleValue[] islandFoeHealth;
    public final ModConfigSpec.DoubleValue[] islandFoeDamage;
    public final ModConfigSpec.IntValue[] islandFoeJenny;
    public final ModConfigSpec.DoubleValue islandCardChance;
    public final ModConfigSpec.IntValue islandMaxFoes;
    public final ModConfigSpec.IntValue islandMaxFoesArea;
    public final ModConfigSpec.IntValue islandContractKills;
    public final ModConfigSpec.IntValue islandContractCrystals;
    public final ModConfigSpec.DoubleValue islandContractMult;
    public final ModConfigSpec.IntValue islandTravelCost;
    public final ModConfigSpec.IntValue[] trainEffort;
    public final ModConfigSpec.IntValue[] trainJenny;
    public final ModConfigSpec.DoubleValue trainJennyPerZone;
    public final ModConfigSpec.IntValue[] raceSeconds;
    public final ModConfigSpec.IntValue[] huntEchoes;
    public final ModConfigSpec.IntValue huntSeconds;
    public final ModConfigSpec.IntValue[] quarryRocks;
    public final ModConfigSpec.IntValue quarrySeconds;
    public final ModConfigSpec.DoubleValue quarryRockHealth;
    public final ModConfigSpec.DoubleValue quarryNoAura;
    public final ModConfigSpec.IntValue[] beachPosture;
    public final ModConfigSpec.IntValue beachSeconds;
    public final ModConfigSpec.DoubleValue beachHit;
    public final ModConfigSpec.IntValue[] swampAura;
    public final ModConfigSpec.IntValue swampSeconds;
    public final ModConfigSpec.DoubleValue swampDrain;
    public final ModConfigSpec.DoubleValue swampLampCost;
    public final ModConfigSpec.IntValue[] windSeconds;
    public final ModConfigSpec.IntValue windTotalSeconds;
    public final ModConfigSpec.DoubleValue windPush;

    public final ModConfigSpec.IntValue attrEffortDailyCap;
    public final ModConfigSpec.IntValue attrLevelsPerPoint;
    public final ModConfigSpec.IntValue attrTrainedPerPoint;
    public final ModConfigSpec.IntValue attrEffortHit;
    public final ModConfigSpec.IntValue attrEffortKo;
    public final ModConfigSpec.IntValue attrEffortSpar;
    public final ModConfigSpec.IntValue attrEffortGuard;
    public final ModConfigSpec.IntValue attrEffortArena;
    public final ModConfigSpec.IntValue attrEffortRun;
    public final ModConfigSpec.IntValue attrEffortDodge;
    public final ModConfigSpec.IntValue attrEffortRen;
    public final ModConfigSpec.DoubleValue attrEffortAuraSpent;
    public final ModConfigSpec.IntValue attrEffortHatsu;
    public final ModConfigSpec.IntValue attrEffortMeditation;
    public final ModConfigSpec.IntValue attrEffortPerceive;
    public final ModConfigSpec.IntValue attrEffortBestiary;
    public final ModConfigSpec.DoubleValue attrStrengthDamage;
    public final ModConfigSpec.DoubleValue attrEnduranceHealth;
    public final ModConfigSpec.DoubleValue attrEnduranceFloor;
    public final ModConfigSpec.DoubleValue attrAgilitySpeed;
    public final ModConfigSpec.DoubleValue attrAgilityAttackSpeed;
    public final ModConfigSpec.DoubleValue attrAuraMax;
    public final ModConfigSpec.DoubleValue attrControlCost;
    public final ModConfigSpec.DoubleValue attrControlRegen;
    public final ModConfigSpec.DoubleValue attrPerceptionRange;
    public final ModConfigSpec.IntValue attrTier1;
    public final ModConfigSpec.IntValue attrTier2;
    public final ModConfigSpec.IntValue attrTier3;
    public final ModConfigSpec.DoubleValue attrPunchPush;
    public final ModConfigSpec.DoubleValue attrKoCrackDamage;
    public final ModConfigSpec.DoubleValue attrKoCrackRadius;
    public final ModConfigSpec.DoubleValue attrFirstStrike;
    public final ModConfigSpec.DoubleValue attrSteady;
    public final ModConfigSpec.IntValue attrLastBreathTicks;
    public final ModConfigSpec.DoubleValue attrSafeFall;
    public final ModConfigSpec.BooleanValue attrDodgeEnabled;
    public final ModConfigSpec.DoubleValue attrDodgeSpeed;
    public final ModConfigSpec.IntValue attrDodgeWindow;
    public final ModConfigSpec.IntValue attrDodgeCooldown;
    public final ModConfigSpec.DoubleValue attrDodgeAura;
    public final ModConfigSpec.DoubleValue attrDodgeCrit;
    public final ModConfigSpec.IntValue attrDodgeCritTicks;
    public final ModConfigSpec.DoubleValue attrIdleRegen;
    public final ModConfigSpec.DoubleValue attrEnduranceFloorKen;
    public final ModConfigSpec.DoubleValue attrCollapseFactor;
    public final ModConfigSpec.IntValue attrCheapEvery;
    public final ModConfigSpec.DoubleValue attrCheapFactor;
    public final ModConfigSpec.DoubleValue attrBackAlertRadius;
    public final ModConfigSpec.DoubleValue cmpRefDamage;
    public final ModConfigSpec.DoubleValue cmpRefHealth;
    public final ModConfigSpec.DoubleValue cmpRefSpeedMin;
    public final ModConfigSpec.DoubleValue cmpRefSpeedMax;
    public final ModConfigSpec.DoubleValue cmpRefAura;
    public final ModConfigSpec.DoubleValue cmpAuraPerHatsu;
    public final ModConfigSpec.DoubleValue cmpRefCast;
    public final ModConfigSpec.DoubleValue cmpRefFollow;
    public final ModConfigSpec.DoubleValue cmpFoeHits;
    public final ModConfigSpec.DoubleValue cmpMyHits;
    public final ModConfigSpec.DoubleValue cmpEasy;
    public final ModConfigSpec.DoubleValue cmpGood;
    public final ModConfigSpec.DoubleValue cmpEven;
    public final ModConfigSpec.DoubleValue cmpHard;
    public final ModConfigSpec.IntValue cmpHiddenBelow;

    // --- Hatsu (tecnicas aprendidas de mentores) ---
    public final ModConfigSpec.DoubleValue hatsuDamageMultiplier; // sube el dano de TODAS las Hatsu
    public final ModConfigSpec.IntValue hatsuTwoStepWindowTicks; // tiempo para el segundo toque
    public final ModConfigSpec.DoubleValue hatsuTwoStepLeash;    // distancia a la que se suelta el objetivo
    public final ModConfigSpec.DoubleValue hatsuBossControl;
    public final ModConfigSpec.DoubleValue hatsuSilencedGuard;
    public final ModConfigSpec.DoubleValue hatsuAnalyzedBonus;

    // --- Hatsus de materia: hilos, puas, oro, madera, hierro, niebla y agua ---
    public final ModConfigSpec.IntValue webTie, webTraps, webTrapSeconds, thornSeconds, thornBladeSeconds, goldSeconds, goldSecondsMore, goldBlockSeconds, modelSeconds,
            branchHold, branchHeight, branchSeconds, mistSeconds, seaRadius, seaDepth, seaMost, seaSeconds, seaPace, seaWaveRest, ironShieldSeconds, ironShieldShots, ironJail;
    public final ModConfigSpec.DoubleValue webReach, webTieDamage, webCutDamage, webCutReach, webPull, thornDamage, thornReach, thornReachMore, thornBody, thornPrick,
            branchReach, branchDamage, mistRadius, mistSight, seaWaveAura, seaRaiseAura, seaWaveDamage, seaWavePush, seaShark, ironReach, ironPress, ironSpike, ironRadius;

    // --- Letras de Nen: el pincel, los talismanes, los pergaminos y las trampas ---
    public final ModConfigSpec.IntValue letterLearn, letterPerfect, letterCopyTicks, letterCopyScrollTicks, letterPaper, letterScrollPaper, letterCharges, letterTalismanRest,
            letterSlowTicks, letterBindTicks, letterMarkTicks, letterCutTicks, letterCutRest, letterTraps, letterTrapSeconds, letterScrollRest;
    public final ModConfigSpec.DoubleValue letterCopyPart, letterLeast, letterAura, letterStoreAura, letterBurst, letterBurstRadius, letterBurstSplash, letterMarkFist, letterCutAura,
            letterTrapPower;

    // --- Mentores (combate y recompensa) ---
    public final ModConfigSpec.DoubleValue mentorBaseMaxHealth;
    public final ModConfigSpec.DoubleValue mentorMaxHealthPerRank;
    public final ModConfigSpec.DoubleValue mentorBaseAttackDamage;
    public final ModConfigSpec.DoubleValue mentorAttackPerRank;
    public final ModConfigSpec.DoubleValue mentorBaseMovementSpeed;
    public final ModConfigSpec.DoubleValue mentorSpeedPerRank;
    public final ModConfigSpec.DoubleValue mentorHealthPerPlayerLevel;
    public final ModConfigSpec.DoubleValue mentorAttackPerPlayerLevel;
    public final ModConfigSpec.DoubleValue mentorSpeedPerPlayerLevel;
    public final ModConfigSpec.IntValue mentorHatsuIntervalTicks;
    public final ModConfigSpec.DoubleValue mentorHatsuDamageFactor;
    public final ModConfigSpec.IntValue mentorHatsuRadius;

    // --- Sparring (duelo no letal con mentores) ---
    public final ModConfigSpec.DoubleValue sparKoHealthFraction;
    public final ModConfigSpec.IntValue sparWinXp;
    public final ModConfigSpec.IntValue sparXpPerSecond;
    public final ModConfigSpec.IntValue sparMaxEnduranceXp;
    public final ModConfigSpec.DoubleValue sparMaxRangeBlocks;
    public final ModConfigSpec.IntValue sparMaxDurationTicks;
    public final ModConfigSpec.IntValue sparCooldownTicks;
    public final ModConfigSpec.DoubleValue xpMentorMultiplier;

    // --- Coliseo del Cielo (Heavens Arena) ---
    public final ModConfigSpec.IntValue arenaMaxFloor;
    public final ModConfigSpec.IntValue arenaTier2Floor;
    public final ModConfigSpec.IntValue arenaNenFloor;
    public final ModConfigSpec.IntValue[] masteryUses;
    public final ModConfigSpec.DoubleValue masteryDamage, masteryCost, masteryCooldown, masteryReach;
    public final ModConfigSpec.IntValue guardWindow, guardPing, guardRest, guardAgain, guardOpenTicks, guardOpenRest, guardKoFrom, guardKoTo, guardFeint, guardOpenGrade;
    public final ModConfigSpec.DoubleValue guardShare, guardTenShare, guardAura, guardKoBack, guardPvpResistance, guardPvpCharge;
    public final ModConfigSpec.IntValue[] craftUses, craftUsesRare;
    public final ModConfigSpec.IntValue craftEach, craftWindow, craftKoTo, craftRest, craftTimely, craftGyo, craftInOpen;
    public final ModConfigSpec.DoubleValue craftLess, craftSooner, craftRegen, craftReach, craftInCost, craftEnRegen;
    public final ModConfigSpec.DoubleValue rivalKen, rivalMost, rivalPace, rivalStep, rivalAngry, rivalOwn;
    public final ModConfigSpec.IntValue rivalFrom;
    public final ModConfigSpec.IntValue rivalWindup, rivalKoRest;
    public final ModConfigSpec.IntValue masteryFree;
    public final ModConfigSpec.DoubleValue trialYield;
    public final ModConfigSpec.DoubleValue arenaHpBase, arenaDmgBase, arenaKnockback;
    public final ModConfigSpec.IntValue arenaPatience;
    public final ModConfigSpec.DoubleValue arenaHpPerFloor;
    public final ModConfigSpec.DoubleValue arenaDmgPerFloor;
    public final ModConfigSpec.IntValue arenaLateFrom, arenaKenFloor, arenaKoFloor;
    public final ModConfigSpec.DoubleValue arenaLate;
    public final ModConfigSpec.IntValue arenaJennyBase;
    public final ModConfigSpec.IntValue arenaJennyPerFloor;
    public final ModConfigSpec.IntValue arenaXpBase;
    public final ModConfigSpec.IntValue arenaXpPerFloor;
    public final ModConfigSpec.IntValue arenaCooldownTicks;
    public final ModConfigSpec.IntValue arenaDistance, arenaTripSeconds, arenaTripPerWin;
    public final ModConfigSpec.DoubleValue arenaLoserHealth;

    // --- Combate ---
    public final ModConfigSpec.IntValue npcNenPowerMax;
    public final ModConfigSpec.DoubleValue combatDamageNoNen;
    public final ModConfigSpec.DoubleValue combatDamageTen;
    public final ModConfigSpec.DoubleValue combatDamageKen;
    public final ModConfigSpec.DoubleValue combatDamageAuraOnly;
    // Resistencia de TEN por tier (reducción de daño entrante, 0–1)
    public final ModConfigSpec.DoubleValue tenResistPrincipiante;
    public final ModConfigSpec.DoubleValue tenResistAvanzado;
    public final ModConfigSpec.DoubleValue tenResistExperto;
    public final ModConfigSpec.DoubleValue tenResistElite;
    // Resistencia de KEN/REN por tier (reducción de daño entrante, 0–1)
    public final ModConfigSpec.DoubleValue kenResistPrincipiante;
    public final ModConfigSpec.DoubleValue kenResistAvanzado;
    public final ModConfigSpec.DoubleValue kenResistExperto;
    public final ModConfigSpec.DoubleValue kenResistElite;

    // --- Colapso de aura ---
    public final ModConfigSpec.IntValue collapseWeaknessDuration;
    public final ModConfigSpec.IntValue collapseSlownessDuration;
    public final ModConfigSpec.IntValue collapseLockoutDuration;

    // --- Items impregnados ---
    public final ModConfigSpec.DoubleValue imbueAuraCost;
    public final ModConfigSpec.IntValue imbueDurationTicks;
    public final ModConfigSpec.IntValue imbueRenewTicks;
    public final ModConfigSpec.IntValue imbuePosthumousMinutes;
    // Factor de canalización de Ko según lo que llevas en la mano (0–1)
    public final ModConfigSpec.DoubleValue channelingFactorImbued;  // arma vanilla imbuida
    public final ModConfigSpec.DoubleValue channelingFactorVanilla; // arma vanilla sin imbue

    // --- Presencia abrumadora ---
    public final ModConfigSpec.IntValue presenceRangeBlocks;
    public final ModConfigSpec.IntValue presenceLevelDifferenceThreshold;

    // --- Transmision de aura ---
    public final ModConfigSpec.DoubleValue auraTransferPerSecond;
    public final ModConfigSpec.DoubleValue auraTransferFloor;

    // --- Examen ---
    public final ModConfigSpec.IntValue examQuizQuestions;
    public final ModConfigSpec.IntValue examQuizMinCorrect;
    public final ModConfigSpec.IntValue examQuizSecondsPerQuestion;
    public final ModConfigSpec.IntValue examRetryMinutes;
    public final ModConfigSpec.IntValue examKitArmor, examKitFood, examKitIron, examKitGolden, examKitStrongArmor;
    public final ModConfigSpec.IntValue examArenaSurviveSeconds;
    public final ModConfigSpec.IntValue examCraftingSeconds;
    public final ModConfigSpec.IntValue examFinalDuelSeconds;
    // Balance de la Arena de Resistencia (oleadas + stats de los aspirantes por oleada).
    public final ModConfigSpec.IntValue examArenaWaves;
    public final ModConfigSpec.IntValue examArenaBaseMobsPerWave;
    public final ModConfigSpec.IntValue examWaveRestSeconds;
    public final ModConfigSpec.DoubleValue examMobBaseHealth;
    public final ModConfigSpec.DoubleValue examMobHealthPerWave;
    public final ModConfigSpec.DoubleValue examMobBaseAttack;
    public final ModConfigSpec.DoubleValue examMobAttackPerWave;

    // --- Teléfono de Cazador (Fase 10.4) ---
    public final ModConfigSpec.IntValue phoneNeteroLevel;
    public final ModConfigSpec.IntValue phoneNeteroStoryStage;
    // Arco 2: las mafias y el talisman
    public final ModConfigSpec.IntValue storyJobs;
    public final ModConfigSpec.IntValue storyXpPerChapter;
    public final ModConfigSpec.IntValue storyJennyPerChapter;
    public final ModConfigSpec.IntValue storyFinalJenny;
    public final ModConfigSpec.DoubleValue storyRadius;
    public final ModConfigSpec.IntValue storyFleeSeconds;
    public final ModConfigSpec.IntValue storyMaxSeconds;
    public final ModConfigSpec.IntValue storyRetrySeconds;
    public final ModConfigSpec.DoubleValue caravanHealth;
    public final ModConfigSpec.DoubleValue caravanTaken;
    public final ModConfigSpec.IntValue caravanRestSeconds;
    public final ModConfigSpec.DoubleValue caravanRestHeal;
    public final ModConfigSpec.IntValue workshopSeconds;
    public final ModConfigSpec.IntValue workshopMachines;
    public final ModConfigSpec.DoubleValue workshopHeal;
    public final ModConfigSpec.DoubleValue workshopTaken;
    public final ModConfigSpec.IntValue auctionDeposit;
    public final ModConfigSpec.DoubleValue nodesTaken;
    public final ModConfigSpec.DoubleValue nodesOpenDealt;
    public final ModConfigSpec.DoubleValue heartPhaseAt;
    public final ModConfigSpec.DoubleValue heartPhaseHeal;
    public final ModConfigSpec.IntValue heartOpenSeconds;
    public final ModConfigSpec.IntValue heartClosedSeconds;
    public final ModConfigSpec.DoubleValue heartOpenTaken;
    public final ModConfigSpec.DoubleValue heartOpenDealt;
    public final ModConfigSpec.DoubleValue heartClosedTaken;
    public final ModConfigSpec.IntValue endingRep;
    public final ModConfigSpec.DoubleValue endingAssocXp;
    public final ModConfigSpec.DoubleValue endingFamilyJenny;
    // Arco 4: el Primero y el renacer
    public final ModConfigSpec.IntValue firstPatienceSeconds;
    public final ModConfigSpec.IntValue firstPatienceHits;
    public final ModConfigSpec.IntValue firstRestSeconds;
    public final ModConfigSpec.DoubleValue rebirthXp;
    public final ModConfigSpec.DoubleValue rebirthJenny;
    public final ModConfigSpec.BooleanValue rebirthGearLimit;
    // Ojo de Aura
    public final ModConfigSpec.IntValue eyeOpenSeconds;
    public final ModConfigSpec.DoubleValue eyeAura;
    public final ModConfigSpec.DoubleValue eyeCost;
    public final ModConfigSpec.IntValue eyeClosedSeconds;
    public final ModConfigSpec.IntValue eyeRestSeconds;
    public final ModConfigSpec.DoubleValue eyeUnsealedAura;
    public final ModConfigSpec.IntValue eyeUnsealedClosedSeconds;
    public final ModConfigSpec.IntValue visitSeconds;
    public final ModConfigSpec.IntValue gpsWaitSeconds;
    public final ModConfigSpec.IntValue gpsSearchRadiusChunks;

    // --- Lo Olvidado ---
    // Fusión con una bestia de Nen
    public final ModConfigSpec.IntValue fusionSeconds;
    public final ModConfigSpec.IntValue fusionLongSeconds;
    public final ModConfigSpec.IntValue fusionWait;
    public final ModConfigSpec.IntValue fusionHarmony;
    public final ModConfigSpec.IntValue fusionPowerHarmony;
    public final ModConfigSpec.IntValue fusionThirdHarmony;
    public final ModConfigSpec.IntValue fusionFinishHarmony;
    public final ModConfigSpec.DoubleValue fusionDamage;
    public final ModConfigSpec.DoubleValue fusionRest;
    public final ModConfigSpec.DoubleValue fusionBossShare;
    public final ModConfigSpec.DoubleValue fusionSeparateHealth;
    public final ModConfigSpec.DoubleValue fusionCut;
    public final ModConfigSpec.IntValue fusionRushWind;
    public final ModConfigSpec.IntValue fusionRushTicks;
    public final ModConfigSpec.DoubleValue fusionRushRest;
    public final ModConfigSpec.IntValue fusionClashTicks;
    public final ModConfigSpec.IntValue fusionClashBeat;
    public final ModConfigSpec.IntValue fusionClashBoss;
    public final ModConfigSpec.IntValue fusionStopTicks;
    public final ModConfigSpec.DoubleValue fusionStopCap;
    public final ModConfigSpec.IntValue fusionRewindTicks;
    public final ModConfigSpec.IntValue fusionAilmentTicks;
    public final ModConfigSpec.DoubleValue fusionExposed;
    public final ModConfigSpec.BooleanValue fusionScreen;
    public final ModConfigSpec.IntValue namelessRebirths;
    public final ModConfigSpec.IntValue namelessLevel;
    public final ModConfigSpec.DoubleValue echoHealth;
    public final ModConfigSpec.DoubleValue echoAttack;
    public final ModConfigSpec.DoubleValue echoHealthGrowth;
    public final ModConfigSpec.DoubleValue echoAttackGrowth;
    public final ModConfigSpec.IntValue echoAttackCap;
    public final ModConfigSpec.DoubleValue echoFury;
    public final ModConfigSpec.DoubleValue riftAlphaHealth;
    public final ModConfigSpec.DoubleValue riftAlphaAttack;
    public final ModConfigSpec.DoubleValue riftBossHealth;
    public final ModConfigSpec.DoubleValue riftBossAttack;
    public final ModConfigSpec.IntValue echoSeconds;
    public final ModConfigSpec.IntValue echoMost;
    public final ModConfigSpec.DoubleValue ashMult;
    public final ModConfigSpec.IntValue rowAsh;
    public final ModConfigSpec.IntValue rowMedal;
    public final ModConfigSpec.DoubleValue rowRest;
    public final ModConfigSpec.DoubleValue rowHealth;
    public final ModConfigSpec.DoubleValue rowAttack;
    public final ModConfigSpec.DoubleValue rowClimb;
    public final ModConfigSpec.IntValue rowGoldSeconds;
    public final ModConfigSpec.IntValue rowSilverSeconds;

    // Lo que pesa cada cosa en un combate
    public final ModConfigSpec.IntValue weightFrom;
    public final ModConfigSpec.IntValue weightFull;
    public final ModConfigSpec.DoubleValue weightArm;
    public final ModConfigSpec.DoubleValue weightShu;
    public final ModConfigSpec.DoubleValue weightFist;
    public final ModConfigSpec.DoubleValue weightFistBase;
    public final ModConfigSpec.DoubleValue weightFistLevel;
    public final ModConfigSpec.DoubleValue weightAura;
    public final ModConfigSpec.DoubleValue weightAuraRen;
    public final ModConfigSpec.DoubleValue weightAuraArm;
    public final ModConfigSpec.IntValue weightAuraTicks;
    public final ModConfigSpec.DoubleValue weightCardFists;
    public final ModConfigSpec.DoubleValue weightCardHatsu;

    // --- Tu clan ---
    public final ModConfigSpec.IntValue clanRebirths;
    public final ModConfigSpec.IntValue huntmasterDay;
    public final ModConfigSpec.IntValue[] huntmasterPays;
    public final ModConfigSpec.DoubleValue huntmasterLodge;
    public final ModConfigSpec.EnumValue<Pace> pace;
    public final ModConfigSpec.BooleanValue starTrials;
    public final ModConfigSpec.IntValue trialTricks, trialSpecies2, trialSpecies3, trialHardLevel, trialUses2, trialUses3, trialFloor2, trialFloor3, trialFloorAgain;
    public final ModConfigSpec.IntValue clanCost;
    public final ModConfigSpec.DoubleValue clanGoods;
    public final ModConfigSpec.DoubleValue escortShareLeast, escortShareMost, escortAura;
    public final ModConfigSpec.IntValue escortBlowsLeast, escortBlowsMost, escortKnack, escortRest, escortHurtDays, escortLearnFoes, escortLearnDaily;
    public final ModConfigSpec.DoubleValue clanPay;
    public final ModConfigSpec.DoubleValue clanBuildRate;

    // --- Instructores: vínculo, lecciones y ramas ---
    public final ModConfigSpec.IntValue[] bondLevels;
    public final ModConfigSpec.DoubleValue bondAura;
    public final ModConfigSpec.DoubleValue bondCooldown;
    public final ModConfigSpec.IntValue[] bondLesson;
    public final ModConfigSpec.IntValue bondDuelWin;
    public final ModConfigSpec.IntValue bondDuelLose;
    public final ModConfigSpec.IntValue[] bondGift;
    public final ModConfigSpec.IntValue bondFavourite;
    public final ModConfigSpec.IntValue bondSilk;
    public final ModConfigSpec.IntValue bondTrial;
    public final ModConfigSpec.IntValue bondBranch;
    public final ModConfigSpec.IntValue branchBond;
    public final ModConfigSpec.IntValue branchUses;
    public final ModConfigSpec.IntValue trialPrice;
    public final ModConfigSpec.IntValue lessonSeconds;
    public final ModConfigSpec.DoubleValue[] lessonXp;
    public final ModConfigSpec.IntValue lessonsWithXp;
    public final ModConfigSpec.IntValue[] lessonEffort;
    /** Marcas de cada lección, en el orden de {@code LessonKind}. */
    public final ModConfigSpec.IntValue[][] lessonMarks;

    // --- Conocer a los instructores ---
    public final ModConfigSpec.IntValue meetFar, meetRing, meetHold, meetBite, meetRows, meetCopies, meetHour, meetHours, meetNotes;
    public final ModConfigSpec.IntValue meetStitches, meetDoll, meetSong, meetCatches, meetTired, meetDrawing, meetDebt, meetScraps, meetSears, postWait;
    public final ModConfigSpec.BooleanValue postOn;

    // --- XP de cazador ---
    public final ModConfigSpec.IntValue xpKillNoNen;
    public final ModConfigSpec.IntValue xpKillNen;
    public final ModConfigSpec.IntValue xpKillRen;
    public final ModConfigSpec.IntValue xpDungeon;
    public final ModConfigSpec.IntValue xpPvpWin;
    public final ModConfigSpec.IntValue xpAbsorbOrb;
    public final ModConfigSpec.IntValue xpHatsuUse;

    // --- Progresion por nivel (escalado encima de los valores base existentes) ---
    public final ModConfigSpec.DoubleValue progressionNenDamagePerLevel;
    public final ModConfigSpec.DoubleValue progressionNenDamageMax;
    public final ModConfigSpec.DoubleValue progressionMaxAuraBase;
    public final ModConfigSpec.DoubleValue progressionMaxAuraPerLevel;

    // --- Profesiones ---
    public final ModConfigSpec.IntValue[] professionGrades;
    public final ModConfigSpec.IntValue professionJob;
    public final ModConfigSpec.IntValue professionAlpha;
    public final ModConfigSpec.IntValue professionFind;
    public final ModConfigSpec.IntValue professionBeaten;
    public final ModConfigSpec.DoubleValue professionHealed;
    public final ModConfigSpec.DoubleValue professionPay;
    public final ModConfigSpec.DoubleValue professionLoot;
    public final ModConfigSpec.DoubleValue professionGlint;
    public final ModConfigSpec.DoubleValue professionCarving;
    public final ModConfigSpec.DoubleValue professionSpeed;
    public final ModConfigSpec.DoubleValue professionGps;
    public final ModConfigSpec.IntValue professionPulse;
    public final ModConfigSpec.IntValue professionPulseLess;
    public final ModConfigSpec.DoubleValue professionReach;

    // Carteles de «Se busca» (bounty/): lo que pagan, lo duros que son y cuánto aguantan antes de rendirse
    public final ModConfigSpec.DoubleValue[] bountyPay, bountyHealth, bountyDamage;
    public final ModConfigSpec.IntValue dossierRest, dossierForget, dossierPrepare, dossierSnuff, dossierDoors, dossierHop, dossierOpenTicks, dossierDebtMost, dossierEcho;
    public final ModConfigSpec.DoubleValue dossierPay, dossierPayDanger, dossierHealth, dossierDamage, dossierStill, dossierNudge, dossierLost, dossierDark, dossierOpen, dossierLeaving, dossierBrothers, dossierShared, dossierApart, dossierPush, dossierStomp, dossierDebtFirst, dossierDebtEach, dossierGuard, dossierEchoShare, dossierEchoHeals;
    public final ModConfigSpec.IntValue plotRest, plotMistake, plotLegs, plotBurns;
    public final ModConfigSpec.DoubleValue plotNear, plotFar, plotInkLeaves, plotPay, plotPayList;
    public final ModConfigSpec.IntValue lostDaily, lostEvery, lostBattery, lostWolves, vozCount;
    public final ModConfigSpec.DoubleValue lostPay, lostPayGrade, lostAided, lostSee, lostWolfHealth, lostWolfBite, vozEye, vozTouch, vozPay;
    public final ModConfigSpec.IntValue heistDaily, heistChase, heistSong, heistWait, nombreWindow, nombreLatch;
    public final ModConfigSpec.DoubleValue heistRise, heistFall, heistClose, heistSongDrop, heistMeet, heistMeetMule, heistPay, heistPayGrade, heistQuiet, heistNobody, heistHard, heistChaseTip, heistChaseWin, nombreSight, nombreZetsu, nombrePay;
    public final ModConfigSpec.IntValue tombDaily, tombSpare, tombBigFrom;
    public final ModConfigSpec.DoubleValue tombPay, tombPayGrade, tombBig, tombClean, tombBigChance, tombZone, tombWorth, tombWorthGrade, cajaPay;
    public final ModConfigSpec.IntValue clinicDaily, clinicThirdFrom;
    public final ModConfigSpec.DoubleValue clinicPay, clinicPayGrade, clinicUrgent, clinicWrong, clinicOwn, clinicClean, cuentaPay, winterBurn, winterHunger;
    public final ModConfigSpec.IntValue faseWatch, faseMargin, faseNight, fasePulse, faseHead, faseRags, faseOpen, faseTugs, faseWait;
    public final ModConfigSpec.DoubleValue faseSmell, faseWarns, faseHurts, faseRests, faseSpeed, faseHeld, faseShare, faseSpares, fasePay;
    public final ModConfigSpec.DoubleValue bountyBeaten, bountySurprise, bountyRunsAt, bountyRun, bountyYields, bountyRises, bountyLost;
    public final ModConfigSpec.IntValue bountyDark, bountyRunTicks, bountyCornered;

    // --- Forajido: recompensa por su cabeza (bounty) ---
    public final ModConfigSpec.IntValue outlawBountyPerHostile;
    public final ModConfigSpec.IntValue outlawBountyPerVillager;
    public final ModConfigSpec.IntValue outlawBountyPerPlayer;
    public final ModConfigSpec.IntValue outlawBountyMax;
    public final ModConfigSpec.IntValue outlawBountyDecayPer10s;
    public final ModConfigSpec.DoubleValue outlawBountySpeedPerPoint;
    public final ModConfigSpec.DoubleValue outlawBountySpeedMax;

    // --- Clanes: pasivas tematicas ---
    public final ModConfigSpec.DoubleValue clanFreecsFallReduction;
    public final ModConfigSpec.DoubleValue clanZoldyckPoisonReduction;
    public final ModConfigSpec.DoubleValue clanKruegerRageThreshold;
    public final ModConfigSpec.DoubleValue clanKruegerRageBonus;
    public final ModConfigSpec.DoubleValue clanLucilferAuraStealFraction;
    public final ModConfigSpec.IntValue clanHuiGuoRouJennyPerKill;
    public final ModConfigSpec.DoubleValue clanNeteroAuraRegenBonus;
    public final ModConfigSpec.DoubleValue clanParistonXpBonus;
    public final ModConfigSpec.IntValue clanBiscuitHealTicks;
    public final ModConfigSpec.IntValue clanNostradeForesightRadius;

    // --- Bestia/familiar de Nen ---
    public final ModConfigSpec.DoubleValue beastBaseHealth;
    public final ModConfigSpec.DoubleValue beastHealthPerLevel;
    public final ModConfigSpec.DoubleValue beastBaseDamage;
    public final ModConfigSpec.DoubleValue beastDamagePerLevel;
    public final ModConfigSpec.DoubleValue beastAuraCost;
    public final ModConfigSpec.DoubleValue beastUpkeepPerSecond;

    // --- Clanes (bonus de atributo de inicio) ---
    // --- Razas ---
    public final ModConfigSpec.DoubleValue raceSip, raceSunAura, raceRepairIron, raceRepairCopper, racePotions, raceSwim, raceWetAura, raceDryAura, raceStride,
            raceSmell, raceWolfMeal, raceCannibalMeal, raceFleshChance, raceFleshMonster, raceFleshPerson, raceFleshNen;
    public final ModConfigSpec.IntValue raceSipTicks, raceRepairTicks, raceWetSeconds, raceSickSeconds, raceBetter, raceWorse;
    // --- La ventaja de cada raza ---
    public final ModConfigSpec.IntValue raceDebtTicks, raceDebtMost, racePuddleHold, racePuddleRest, raceMealWorst, raceMealBest;
    public final ModConfigSpec.DoubleValue raceDebtThrough, racePuddleFar, racePuddleCost, raceMoonHurt, raceMoonStride, raceMoonSmell, raceMoonHush, raceMealAura, raceMealHunger, raceMealBlast, raceMealStride;
    /** Lo que vale con una D y con una SS cada cosa que cambia una pieza del cuerpo. */
    public final ModConfigSpec.DoubleValue[] racePieceWorst, racePieceBest;
    public final ModConfigSpec.IntValue racePieceCost, racePieceIron, racePieceCalm, racePieceMoonRest, raceWaterFar;
    public final ModConfigSpec.DoubleValue racePieceLow, racePieceHurt;
    // --- La forma de cada raza ---
    public final ModConfigSpec.DoubleValue formHold, formTurn, formStill, formCrowSpeed, formCrowRise, formCrowSink, formCrowRain, formBatSpeed, formBatRise, formBatSink, formBatShake, formBatSun,
            formOrcaSpeed, formWolfSpeed, formWolfJump, formWolfFall, formWolfSmell, formCallRange, formEchoRange, formDamage, formFrameReach, formFistRange, formFrameLeap, formFrameSlam, formFrameShut,
            formFrameBeam, formRampageReach, formGrabRange, formHookRange, formFanRadius, formBiteRange, formBiteLow, formBiteHeal;
    public final ModConfigSpec.DoubleValue[] formFrameDamage, formFrameRest, formRampageDamage, formRampageRest;
    public final ModConfigSpec.IntValue formTravelSeconds, formTravelWait, formFightSeconds, formFightWait, formDry, formCallSeconds, formCallRest, formEchoEvery, formKill, formMost,
            formFrameShutTicks, formFrameCost, formHookAgain, formBiteSeconds, formRampageHunger;
    // --- Hatsus de nacimiento ---
    public final ModConfigSpec.IntValue birthLevel, birthVials, birthRayRest, birthRayTop, birthRayDry, birthBloodRest, birthCableRest, birthTideRest, birthHowlRest, birthHowlBind,
            birthHowlSpeed, birthLimbsRest, birthLimbsSeconds, birthLimbsFood, birthLimbsEvery, birthLimbsParry;
    public final ModConfigSpec.DoubleValue birthLastLife, birthRayLife, birthRayDamage, birthRayMore, birthRayRange, birthRayRestMore, birthBloodAura, birthBloodLife, birthBloodPull, birthBloodRange,
            birthBloodSip, birthLanceDamage, birthWhipDamage, birthWhipRange, birthCableAura, birthCableDamage, birthCableRange, birthCableSpeed, birthTideAura, birthTideWet,
            birthTideDamage, birthTideRange, birthTidePush, birthHowlAura, birthHowlRange, birthLimbsDamage, birthLimbsRange;
    // --- Hatsus de la aldea ---
    public final ModConfigSpec.IntValue villageFlockSeconds, villageFlockPeople, villageFlockRest, villageMistTicks, villageMistRest, villageCannonHot, villageCannonRest,
            villageBubbleSeconds, villageBubbleRest, villageRendRest, villageBiteRest;
    public final ModConfigSpec.DoubleValue villageFlockAura, villageFlockRange, villageMistAura, villageCannonAura, villageCannonDamage, villageCannonRange, villageCannonFar,
            villageBubbleAura, villageBubbleRange, villageRendAura, villageRendDamage, villageRendRange, villageBiteAura, villageBiteDamage, villageBiteRange, villageBiteLeast, villageBiteMost;
    public final ModConfigSpec.DoubleValue clanHealthBonus;
    public final ModConfigSpec.DoubleValue clanSpeedBonus;
    public final ModConfigSpec.DoubleValue clanAttackBonus;
    public final ModConfigSpec.DoubleValue clanArmorBonus;
    public final ModConfigSpec.DoubleValue clanAttackSpeedBonus;
    public final ModConfigSpec.DoubleValue clanKnockbackBonus;
    public final ModConfigSpec.DoubleValue clanReachBonus;
    public final ModConfigSpec.DoubleValue clanLuckBonus;

    // --- Misiones (recompensas y umbrales) ---
    public final ModConfigSpec.IntValue missionXpBase;
    public final ModConfigSpec.IntValue missionXpPerTier;
    public final ModConfigSpec.IntValue missionRepBase;
    public final ModConfigSpec.IntValue missionRepPerTier;
    public final ModConfigSpec.IntValue missionJennyBase;
    public final ModConfigSpec.IntValue missionJennyPerTier;
    public final ModConfigSpec.IntValue missionGoldBase;
    public final ModConfigSpec.IntValue missionGoldPerTier;
    public final ModConfigSpec.IntValue missionBonusItemsBase;
    public final ModConfigSpec.IntValue missionBonusItemsPerTier;
    public final ModConfigSpec.IntValue missionJennyItemBase;
    public final ModConfigSpec.IntValue missionJennyItemPerTier;
    public final ModConfigSpec.IntValue missionEliteXpBase;
    public final ModConfigSpec.IntValue missionEliteXpPerTier;
    public final ModConfigSpec.IntValue missionEliteRepBase;
    public final ModConfigSpec.IntValue missionEliteRepPerTier;
    public final ModConfigSpec.IntValue missionEliteJennyBase;
    public final ModConfigSpec.IntValue missionEliteJennyPerTier;
    public final ModConfigSpec.IntValue missionFragmentsPerStar;
    public final ModConfigSpec.DoubleValue missionStarBonus;
    public final ModConfigSpec.DoubleValue missionStarBonusTrials;
    public final ModConfigSpec.IntValue missionStarBonusXp;
    public final ModConfigSpec.IntValue missionRestSeconds;
    public final ModConfigSpec.IntValue missionEliteRepRequirement;
    public final ModConfigSpec.IntValue missionEliteRepRequirementHigh;
    public final ModConfigSpec.IntValue missionEliteChanceOneIn;
    public final ModConfigSpec.IntValue mafiaRepThresholdMid;
    public final ModConfigSpec.IntValue mafiaRepThresholdHigh;
    public final ModConfigSpec.IntValue mafiaGoldBase;
    public final ModConfigSpec.IntValue mafiaGoldPerBonus;
    public final ModConfigSpec.IntValue mafiaRepReward;
    public final ModConfigSpec.IntValue mafiaRepRewardPerBonus;
    public final ModConfigSpec.IntValue mafiaJennyBase;
    public final ModConfigSpec.IntValue mafiaJennyPerBonus;
    public final ModConfigSpec.IntValue mafiaJennyItemBase;
    public final ModConfigSpec.IntValue mafiaJennyItemPerBonus;

    // --- Reputacion (umbrales de comportamiento y rango social) ---
    public final ModConfigSpec.IntValue repAssocNoAggroExp;
    public final ModConfigSpec.IntValue repAssocNoAggroElite;
    public final ModConfigSpec.IntValue repMafiaIgnoreBasic;
    public final ModConfigSpec.IntValue repMafiaIgnoreGuards;
    public final ModConfigSpec.IntValue repMafiaMissionsUnlock;
    public final ModConfigSpec.IntValue repStandingRecognized;
    public final ModConfigSpec.IntValue repStandingRespected;
    public final ModConfigSpec.IntValue repStandingLegend;

    // --- Spawn de NPCs (ligado a rango y reputacion) ---
    public final ModConfigSpec.IntValue spawnHomeRadius, spawnClanRadius;
    public final ModConfigSpec.DoubleValue[] spawnStreetFade;
    public final ModConfigSpec.IntValue spawnCheckRadius;
    public final ModConfigSpec.IntValue spawnNotoriousThreshold;
    public final ModConfigSpec.IntValue spawnRespectedThreshold;
    public final ModConfigSpec.IntValue spawnMafiaAllyThreshold;

    // --- Items de Nen (mena/gema y derivados, Fase 8) ---
    public final ModConfigSpec.IntValue auraCoreCooldownTicks;
    public final ModConfigSpec.DoubleValue essenceAuraBonus;
    public final ModConfigSpec.DoubleValue essenceAuraBonusCap;

    // --- Revelado de la mena de Nen con En/Gyo (a traves de bloques) ---
    public final ModConfigSpec.IntValue oreRevealRadius;

    // --- Casteo cargado de Hatsu (mantener para mas aura/dano) ---
    public final ModConfigSpec.IntValue hatsuChargeMaxTicks;
    public final ModConfigSpec.DoubleValue hatsuChargeCostMult;
    public final ModConfigSpec.DoubleValue hatsuChargeDamageMult;
    public final ModConfigSpec.DoubleValue hatsuChannelCostMult;
    public final ModConfigSpec.DoubleValue customChannelCostMult;
    public final ModConfigSpec.IntValue hatsuChannelMaxTicks;
    public final ModConfigSpec.IntValue hatsuCastTimeTicks;
    public final ModConfigSpec.IntValue customChannelPulse;
    public final ModConfigSpec.DoubleValue customCastTimeDamage;
    public final ModConfigSpec.DoubleValue customChannelDamage;
    public final ModConfigSpec.BooleanValue vow;
    public final ModConfigSpec.DoubleValue vowStrength;

    // --- Los Hatsus que enganan, invocan o piden un precio, y el Arma con voluntad ---
    public final ModConfigSpec.IntValue trickInkTicks, trickInkFlight, trickPaperSenses, trickMirageTicks, trickFluteTicks, trickHostTicks,
            trickCloneTicks, trickCloneSwap, trickCloneKnows, trickCloneBlind,
            trickRiteSample, trickRiteTicks, trickHeartLevel, trickHeartHook, trickHeartWait, trickBladeFood, trickBladeHunger;
    public final ModConfigSpec.DoubleValue pulseBonus, threadReach, threadHeal, threadLife, lordReach, lordBurst;
    public final ModConfigSpec.IntValue pulseTicks, pulseEvery, pulseMargin, threadTicks, threadSpent, lordTicks, lordMark;
    public final ModConfigSpec.DoubleValue trickInkTiger, trickInkSense, trickInkSketch, trickPaperBurst, trickPaperVenom, trickPaperEar,
            trickMirageRadius, trickCloneHealth, trickCloneHealthLevel, trickCloneAura, trickClonePower, trickFluteSpecial, trickFluteBite, trickFluteHealth, trickFluteHealthLevel, trickHostShare, trickHostPrice,
            trickRiteCut, trickRitePower, trickRiteMost, trickRiteBoss, trickHeartLife, trickBladeBite, trickBladeDrain, trickBladeShare;

    // --- Las cuatro armas de Nen y los venenos ---
    public final ModConfigSpec.IntValue armBleedSeconds, armBleedStacks, armGuardWindow, armGuardWait, armCutLasts, armHookWait, armDisarmWait, armDisarmTicks, armFanTurns, armFanWait,
            venomHits, venomWait, venomSlow, venomBlind, venomHush;
    public final ModConfigSpec.DoubleValue armBleedShare, armGuardBoss, armCutRange, armCutPower, armHookRange, armHookDamage, armHookPull, armDisarmWeak, armFanRange, armFanDamage, armFanPush, armFanFall, armDrillShu,
            venomLeech, venomLate, venomUsedTo;

    // --- Talismanes de Nen (bonus por tipo, escalado por afinidad) ---
    public final ModConfigSpec.DoubleValue talHealth;
    public final ModConfigSpec.DoubleValue talDamage;
    public final ModConfigSpec.DoubleValue talSpeed;
    public final ModConfigSpec.DoubleValue talAttackSpeed;
    public final ModConfigSpec.DoubleValue talArmor;
    public final ModConfigSpec.DoubleValue talKnockback;
    public final ModConfigSpec.DoubleValue talToughness;
    public final ModConfigSpec.DoubleValue talLuck;
    public final ModConfigSpec.DoubleValue talReach;
    public final ModConfigSpec.DoubleValue talismanMaxAura;

    // --- Hatsus que se pelean con el cuerpo (hatsu/techniques/StrikeHatsu) ---
    public final ModConfigSpec.DoubleValue strikeKick;
    public final ModConfigSpec.DoubleValue strikeKickAgain;
    public final ModConfigSpec.DoubleValue strikeKickReach;
    public final ModConfigSpec.IntValue strikeKickDown;
    public final ModConfigSpec.IntValue strikeWhirlTicks;
    public final ModConfigSpec.DoubleValue strikeWhirl;
    public final ModConfigSpec.DoubleValue strikeWhirlReach;
    public final ModConfigSpec.IntValue strikeWhirlDizzy;
    public final ModConfigSpec.DoubleValue strikeCut;
    public final ModConfigSpec.DoubleValue strikeCutReach;
    public final ModConfigSpec.IntValue strikeCutEvery;
    public final ModConfigSpec.DoubleValue strikeTorn;
    public final ModConfigSpec.IntValue strikeTornTicks;
    public final ModConfigSpec.DoubleValue strikeMole;
    public final ModConfigSpec.IntValue strikeMoleTicks;
    public final ModConfigSpec.DoubleValue strikeMoleWall;
    public final ModConfigSpec.DoubleValue strikeEmber;
    public final ModConfigSpec.IntValue strikeEmberMost;
    public final ModConfigSpec.IntValue strikeEmberTicks;
    public final ModConfigSpec.IntValue strikeEmberCool;
    public final ModConfigSpec.DoubleValue strikeEmberOre;
    public final ModConfigSpec.DoubleValue strikeNodeSize;
    public final ModConfigSpec.DoubleValue strikeNode;
    public final ModConfigSpec.DoubleValue strikeNodeBonus;
    public final ModConfigSpec.DoubleValue strikeNodeDrain;
    public final ModConfigSpec.DoubleValue strikeNodeReach;
    public final ModConfigSpec.DoubleValue strikeSeries;
    public final ModConfigSpec.DoubleValue strikeSeriesReach;
    public final ModConfigSpec.IntValue strikeSeriesEvery;
    public final ModConfigSpec.DoubleValue strikeSeriesDrain;
    public final ModConfigSpec.IntValue strikeSeriesSilence;
    public final ModConfigSpec.IntValue strikeEightTicks;
    public final ModConfigSpec.IntValue strikeEightLast;
    public final ModConfigSpec.IntValue strikeEightEvery;
    public final ModConfigSpec.DoubleValue strikeEightSpeed;
    public final ModConfigSpec.DoubleValue strikeEightDamage;
    public final ModConfigSpec.DoubleValue strikeEightDamageLast;
    public final ModConfigSpec.DoubleValue strikeEightLife;
    public final ModConfigSpec.DoubleValue strikeEightFloor;
    public final ModConfigSpec.IntValue strikeEightRest;
    public final ModConfigSpec.IntValue strikeEightDays;

    private NenConfig(ModConfigSpec.Builder b) {
        b.comment("Nen Reborn - configuracion del sistema de Nen").push("regen");
        regenRefillSeconds = b.comment("Segundos que tarda el aura en llenarse desde cero, en Ten y peleando")
                .defineInRange("refill_seconds", 240, 1, 100000);
        regenOutOfCombat = b.comment("Cuanto mas rapido vuelve el aura fuera de combate (10 s sin dar ni recibir)")
                .defineInRange("out_of_combat", 3.0, 0.0, 100.0);
        regenZetsu = b.comment("Cuanto mas rapido vuelve el aura en Zetsu")
                .defineInRange("zetsu", 2.0, 0.0, 100.0);
        zetsuNotice = b.comment("En Zetsu, a cuantos bloques te sigue notando un enemigo corriente de los que van sueltos, si te tiene a la vista")
                .defineInRange("zetsu_notice", 4.0, 0.0, 64.0);
        regenAuraOff = b.comment("Parte de la regeneracion que conservas con el aura apagada")
                .defineInRange("aura_off", 0.5, 0.0, 10.0);
        b.pop();

        b.push("ren");
        renBoostMultiplier = b.comment("Multiplicador del pool de aura maximo mientras Ren esta activo")
                .defineInRange("boost_multiplier", 1.5, 1.0, 10.0);
        renDurationTicks = b.comment(
                "Tope de seguridad de sostenimiento del Ren en ticks (normalmente se agota antes el aura)")
                .defineInRange("duration_ticks", 1200, 1, 72000);
        renCooldownTicks = b.comment("Recarga maxima del Ren en ticks tras soltarlo (60s = 1200)")
                .defineInRange("cooldown_ticks", 1200, 0, 72000);
        renCooldownMinTicks = b.comment("Recarga minima del Ren, aunque lo sueltes enseguida (10s = 200)")
                .defineInRange("cooldown_min_ticks", 200, 0, 72000);
        renCooldownPerHeld = b.comment("Recarga por cada tick aguantado, hasta cooldown_ticks")
                .defineInRange("cooldown_per_held", 1.5, 0.0, 100.0);
        renStrikeMultiplier = b.comment("Multiplicador de dano de los golpes en Ren")
                .defineInRange("strike_multiplier", 1.6, 1.0, 10.0);
        renDrainPerSecond = b.comment("Aura drenada por segundo mientras el Ren esta sostenido")
                .defineInRange("drain_per_second", 4.0, 0.0, 1000.0);
        b.pop();

        b.comment("Prueba de Ren: bate tu marca de Ren sostenido para ganar premios por hito superado")
                .push("ren_test");
        renTestMilestoneTicks = b.comment("Ticks de Ren sostenido por hito de la Prueba de Ren (100 = 5s)")
                .defineInRange("milestone_ticks", 100, 20, 72000);
        renTestXpPerMilestone = b.comment("XP de Cazador por cada nuevo hito de Ren superado")
                .defineInRange("xp_per_milestone", 15, 0, 1000000);
        renTestAuraPerMilestone = b.comment(
                "Aura maxima permanente por cada nuevo hito de Ren (comparte tope con las Esencias)")
                .defineInRange("aura_per_milestone", 2.0, 0.0, 100000.0);
        b.pop();

        b.comment("XP de Cazador por combate con Nen y por mantener tecnicas de aura")
                .push("xp_combat");
        xpNenDamagePerPoint = b.comment("XP de Cazador por punto de dano infligido canalizando Nen")
                .defineInRange("nen_damage_per_point", 0.5, 0.0, 100.0);
        xpNenDamageCap = b.comment(
                "Tope del presupuesto de XP por dano de Nen (reserva que se gasta y se rellena)")
                .defineInRange("nen_damage_cap", 40, 0, 100000);
        xpNenDamageRefillPerSecond = b.comment("XP de presupuesto por dano que se rellena cada segundo")
                .defineInRange("nen_damage_refill_per_second", 2, 0, 100000);
        xpSustainPerInterval = b.comment("XP de Cazador por intervalo manteniendo Ren/Ken/En")
                .defineInRange("sustain_per_interval", 1, 0, 100000);
        xpSustainIntervalTicks = b.comment("Intervalo (ticks) entre premios de XP por mantener tecnicas (100 = 5s)")
                .defineInRange("sustain_interval_ticks", 100, 20, 12000);
        b.pop();

        b.comment("Ciencia Quimera: lo que hacen los preparados y las vendas, y las Calamidades despiertas").push("quimera");
        prepSeconds = b.comment("Lo que dura un preparado").defineInRange("prep_seconds", 300, 1, 36000);
        wrapSeconds = b.comment("Lo que dura una venda de ligamento").defineInRange("wrap_seconds", 180, 1, 36000);
        prepTraining = b.comment("Pan de Aura: esfuerzo de mas al entrenar atributos. El tope diario no cambia").defineInRange("bread_training", 0.25, 0.0, 10.0);
        prepEn = b.comment("Lente de plata: lo que llega de mas el En").defineInRange("lens_en", 0.5, 0.0, 10.0);
        prepShu = b.comment("Gominola de Quetelin: usos de Shu que cuenta cada uno").defineInRange("gum_shu", 2, 1, 100);
        prepMeditation = b.comment("Te de jazmin: por cuanto se multiplica lo que da meditar").defineInRange("tea_meditation", 2.0, 1.0, 100.0);
        awakeTime = b.comment("Calamidad despierta: por cuanto se multiplica lo que hay que aguantar").defineInRange("awake_time", 1.4, 1.0, 10.0);
        awakeDamage = b.comment("Calamidad despierta: por cuanto se multiplica lo que quita").defineInRange("awake_damage", 1.35, 1.0, 10.0);
        b.pop();

        b.comment("Meditacion sobre la Piedra de Meditacion (agachado y quieto): regen de aura y XP")
                .push("meditation");
        meditationIntervalTicks = b.comment("Intervalo (ticks) entre tics de meditacion (40 = 2s)")
                .defineInRange("interval_ticks", 40, 20, 12000);
        meditationXpPerInterval = b.comment("XP de Cazador por tic de meditacion")
                .defineInRange("xp_per_interval", 2, 0, 100000);
        meditationAuraPerInterval = b.comment("Aura regenerada por tic de meditacion")
                .defineInRange("aura_per_interval", 6.0, 0.0, 100000.0);
        meditationDailyXpCap = b.comment("Tope de XP de meditacion por dia de juego (anti-AFK)")
                .defineInRange("daily_xp_cap", 300, 0, 1000000);
        b.pop();

        b.push("ko");
        koWindowTicks = b.comment("Ticks que aguanta armado el golpe de Ko antes de deshacerse (200 = 10s)")
                .defineInRange("window_ticks", 200, 1, 72000);
        koRefund = b.comment("Parte del coste que vuelve si el Ko se deshace sin pegar")
                .defineInRange("refund", 0.5, 0.0, 1.0);
        koCostPrincipiante = b.comment("Coste de Ko: fraccion del aura MAXIMA en tier Principiante (0-1)")
                .defineInRange("cost_principiante", 0.40, 0.0, 1.0);
        koCostAvanzado = b.comment("Coste de Ko: fraccion del aura MAXIMA en tier Avanzado (0-1)")
                .defineInRange("cost_avanzado", 0.45, 0.0, 1.0);
        koCostExperto = b.comment("Coste de Ko: fraccion del aura MAXIMA en tier Experto (0-1)")
                .defineInRange("cost_experto", 0.50, 0.0, 1.0);
        koCostElite = b.comment("Coste de Ko: fraccion del aura MAXIMA en tier Elite (0-1)")
                .defineInRange("cost_elite", 0.60, 0.0, 1.0);
        koCooldownTicks = b.comment("Cooldown del Ko en ticks (20s = 400)")
                .defineInRange("cooldown_ticks", 400, 0, 72000);
        koTierPrincipiante = b.comment("Multiplicador Ko tier Principiante (lvl 0-4, ~hierro)")
                .defineInRange("tier_principiante", 6.0, 1.0, 1000.0);
        koTierAvanzado = b.comment("Multiplicador Ko tier Avanzado (lvl 5-14, ~netherita)")
                .defineInRange("tier_avanzado", 12.0, 1.0, 1000.0);
        koTierExperto = b.comment("Multiplicador Ko tier Experto (lvl 15-29, sobrehumano)")
                .defineInRange("tier_experto", 20.0, 1.0, 1000.0);
        koTierElite = b.comment("Multiplicador Ko tier Elite (lvl 30+, nivel Meruem)")
                .defineInRange("tier_elite", 40.0, 1.0, 1000.0);
        b.pop();

        b.push("ken");
        kenCostPerSecond = b.comment("Aura drenada por segundo mientras Ken esta activo")
                .defineInRange("drain_per_second", 1.0, 0.0, 100.0);
        b.pop();

        b.comment("Ryu: redistribucion del aura en tiempo real (entre Ren y Ken)")
                .push("ryu");
        ryuStrikeMultiplier = b.comment("Multiplicador de dano de los golpes en Ryu (entre Ten y Ren)")
                .defineInRange("strike_multiplier", 1.4, 1.0, 10.0);
        ryuDrainPerSecond = b.comment("Aura drenada por segundo mientras Ryu esta activo")
                .defineInRange("drain_per_second", 1.5, 0.0, 1000.0);
        b.pop();

        b.comment("Ten: el aura defensiva tambien refuerza levemente los golpes en aura-vs-aura")
                .push("ten");
        tenOffenseMultiplier = b.comment(
                "Multiplicador de dano de los golpes con Ten activo (menor que Ryu/Ren)")
                .defineInRange("offense_multiplier", 1.2, 1.0, 10.0);
        b.pop();

        b.comment("Banco de Jenny: cajero que convierte el monedero en monedas fisicas y al reves")
                .push("bank");
        bankCoinValue = b.comment("Valor en Jenny de cada moneda fisica (item jenny)")
                .defineInRange("coin_value", 100, 1, 1000000);
        b.pop();

        b.push("en");
        enCostPerSecond = b.comment("Coste de mantener En (aura/segundo, mayor que Ten)")
                .defineInRange("cost_per_second", 0.25, 0.0, 100.0);
        enRadiusBase = b.comment("Radio base de percepcion de En en bloques")
                .defineInRange("radius_base", 16, 1, 256);
        enRadiusMax = b.comment("Radio maximo de En al nivel 100 en bloques")
                .defineInRange("radius_max", 32, 1, 256);
        b.pop();

        b.push("gyo");
        gyoDurationTicks = b.comment("Duracion de Gyo en ticks (8s = 160)")
                .defineInRange("duration_ticks", 160, 1, 72000);
        gyoCooldownTicks = b.comment("Cooldown de Gyo en ticks (10s = 200)")
                .defineInRange("cooldown_ticks", 200, 0, 72000);
        b.pop();

        b.comment("In: esconder el aura, y lo que se nota cuando la esconden otros").push("in");
        inWindowTicks = b.comment("Ticks para lanzar un Hatsu escondido despues de prepararlo").defineInRange("window_ticks", 200, 20, 72000);
        inRestTicks = b.comment("Recarga despues de lanzarlo, en ticks").defineInRange("rest_ticks", 400, 0, 72000);
        inCost = b.comment("Aura de mas que cuesta el Hatsu escondido (0.3 = un 30 % mas)").defineInRange("extra_cost", 0.30, 0.0, 10.0);
        inLostTicks = b.comment("Ticks que un enemigo se queda buscando de donde le ha venido").defineInRange("lost_ticks", 60, 0, 72000);
        inPierceLevels = b.comment("Niveles de ventaja con los que un enemigo con el aura encendida ve lo escondido").defineInRange("pierce_levels", 10, 1, 1000);
        inPrickTicks = b.comment("Ticks desde la punzada hasta el golpe escondido de un enemigo").defineInRange("prick_ticks", 40, 10, 200);
        inPrickEarly = b.comment("Ticks de mas para reaccionar con la Percepcion al maximo").defineInRange("prick_perception", 10, 0, 200);
        inTimelyTicks = b.comment("Ticks desde la punzada en los que encender el Gyo deja abierto a quien engana").defineInRange("timely_ticks", 20, 0, 200);
        inOpenTicks = b.comment("Ticks que se queda abierto").defineInRange("open_ticks", 30, 0, 200);
        inFoeChance = b.comment("Probabilidad de que los enemigos que saben esconder su aura lo hagan, en cada tecnica").defineInRange("foe_chance", 0.34, 0.0, 1.0);
        inFoeHit = b.comment("Dano de su golpe escondido, en partes de su ataque").defineInRange("foe_hit", 1.0, 0.0, 10.0);
        inDoubleHealth = b.comment("Vida del doble que dejan Manipulador y Especialista al lanzar escondido").defineInRange("double_health", 20.0, 1.0, 100000.0);
        inDoubleTicks = b.comment("Ticks que dura el doble").defineInRange("double_ticks", 80, 1, 72000);
        b.pop();

        b.comment("Como piensan los rivales: que ven, cuanto tardan y que hacen. Saber mas no es pegar mas").push("minds");
        mindSlow = b.comment("Ticks que tarda en darse cuenta de que cargas un Hatsu quien tiene poco nivel").defineInRange("notice_slow", 12, 0, 200);
        mindFast = b.comment("Lo mismo, quien tiene mucho").defineInRange("notice_fast", 7, 0, 200);
        mindChance = b.comment("Probabilidad de que conteste a una carga que ha visto").defineInRange("answer_chance", 0.65, 0.0, 1.0);
        mindRest = b.comment("Ticks hasta que el mismo vuelve a contestar").defineInRange("rest_ticks", 120, 0, 72000);
        mindTurn = b.comment("Ticks en los que nadie mas le contesta al mismo jugador").defineInRange("turn_ticks", 30, 0, 1200);
        mindTired = b.comment("Ticks que espera su tecnica de siempre despues de contestar").defineInRange("tired_ticks", 60, 0, 1200);
        mindCutHit = b.comment("Corta: dano, en partes de su ataque").defineInRange("cut_hit", 0.6, 0.0, 10.0);
        mindAnswerHit = b.comment("Choca: dano si la suelta sin chocar, en partes de su ataque").defineInRange("clash_hit", 1.5, 0.0, 10.0);
        mindArcher = b.comment("Quien tira de lejos: parte de eso que quita lo que contesta. Sus flechas fallan, y esto a quien esta quieto no").defineInRange("archer_hit", 0.5, 0.0, 10.0);
        mindSpill = b.comment("Parte de su vida que hay que quitarle de un golpe para que suelte lo que esta juntando").defineInRange("spill", 0.06, 0.0, 1.0);
        mindFleeAt = b.comment("Se aparta: con que parte de su vida se va").defineInRange("retreat_below", 0.35, 0.0, 1.0);
        mindFleeTo = b.comment("Y con cual vuelve, como mucho").defineInRange("retreat_heals_to", 0.6, 0.0, 1.0);
        mindFleeTicks = b.comment("Ticks que aguanta escondido").defineInRange("retreat_ticks", 160, 1, 72000);
        mindTwin = b.comment("Engana: ticks que dura su doble").defineInRange("double_ticks", 160, 1, 72000);
        mindLearn = b.comment("Se cansa: a la cuantas veces seguidas se sabe una tecnica. La siguiente la esquiva").defineInRange("learns_after", 3, 1, 100);
        mindDodge = b.comment("Ticks que dura el quiebro: lo que llegue de esa tecnica mientras tanto no le da").defineInRange("dodge_ticks", 28, 1, 1200);

        b.comment("Lo que sabe de pelear cualquier enemigo corriente segun su nivel: cubrirse, apretar, castigar un fallo, entrar y salir",
                "Su aura va de 0 a 1 (todo lo que le cabe). Para cambiar lo que sabe un tipo concreto: data/myhunterxh/data_maps/entity_type/foe_tactics.json").push("tactics");
        tacticsOn = b.comment("En false pelean como antes: de frente y con su tecnica cada rato").define("on", true);
        tacticLater = b.comment("Niveles que se retrasa todo lo que saben. En negativo, se adelanta").defineInRange("levels_later", 0, -100, 100);
        tacticSteps = b.comment("Nivel desde el que entran y salen, y no se quedan quietos delante de un golpe cargado").defineInRange("steps_level", 1, 0, 100);
        tacticLunge = b.comment("Nivel desde el que castigan a quien da al aire o se pone a comer").defineInRange("lunge_level", 5, 0, 100);
        tacticTiming = b.comment("Nivel desde el que esperan a que su tecnica sirva de algo").defineInRange("timing_level", 10, 0, 100);
        b.comment("Cuantos a la vez").push("turns");
        tacticTurnsClose = b.comment("Sueltos que van a la vez a por la misma persona de cerca. Los demas la rodean").defineInRange("close", 2, 1, 100);
        tacticTurnsRanged = b.comment("Lo mismo, los que tiran de lejos").defineInRange("ranged", 2, 1, 100);
        tacticAlone = b.comment("Ticks en los que solo uno le hace algo que haya que esquivar").defineInRange("alone_ticks", 50, 0, 1200);
        tacticStrikes = b.comment("Ticks entre un golpe suyo y el siguiente, haga lo que haga en medio. Son los de siempre").defineInRange("strike_ticks", 20, 0, 1200);
        tacticAdvice = b.comment("Ticks entre un consejo y otro: cada uno sale una sola vez, y no todos en la misma pelea").defineInRange("advice_ticks", 300, 0, 72000);
        b.pop();
        b.comment("Su aura").push("aura");
        tacticBack = b.comment("Parte que recupera cada segundo peleando").defineInRange("back", 0.02, 0.0, 1.0);
        tacticCalm = b.comment("Y sin pelear").defineInRange("calm", 0.1, 0.0, 1.0);
        tacticTechnique = b.comment("Lo que le cuesta su tecnica de siempre").defineInRange("technique", 0.25, 0.0, 1.0);
        tacticSpent = b.comment("Ticks que se queda tambaleandose cuando se le acaba").defineInRange("spent_ticks", 50, 1, 1200);
        tacticSpentOpen = b.comment("Niveles de Al descubierto mientras tanto (cada uno, un 15 % mas de dano)").defineInRange("spent_open", 3, 0, 3);
        tacticSpentBack = b.comment("Parte con la que vuelve").defineInRange("spent_back", 0.5, 0.05, 1.0);
        tacticOpen = b.comment("Niveles de Al descubierto al fallar su golpe fuerte, al prepararlo y al romperle la guardia").defineInRange("open", 2, 1, 3);
        b.pop();
        b.comment("Entrar y salir").push("steps");
        tacticLeaves = b.comment("Probabilidad de apartarse despues de dar").defineInRange("leaves", 0.45, 0.0, 1.0);
        tacticHop = b.comment("Ticks entre un salto y otro").defineInRange("rest_ticks", 50, 0, 72000);
        tacticAhead = b.comment("Con cuantos ticks se adelanta a quien pega siempre al mismo ritmo").defineInRange("ahead", 6, 0, 100);
        tacticKoDodge = b.comment("Probabilidad de apartarse de quien lleva un Ko en la mano").defineInRange("ko_dodge", 0.5, 0.0, 1.0);
        b.pop();
        b.comment("Castigar un fallo").push("lunge");
        tacticLungeHit = b.comment("Dano, en partes de su ataque, de los que empiezan").defineInRange("hit", 0.4, 0.0, 10.0);
        tacticLungeHitBest = b.comment("Y de los de nivel 30 en adelante").defineInRange("hit_best", 0.6, 0.0, 10.0);
        tacticLungeRest = b.comment("Ticks hasta que lo repiten, los que empiezan").defineInRange("rest_ticks", 150, 0, 72000);
        tacticLungeRestBest = b.comment("Y los de nivel 30 en adelante").defineInRange("rest_ticks_best", 100, 0, 72000);
        tacticLungeCost = b.comment("Aura que le cuesta").defineInRange("aura", 0.06, 0.0, 1.0);
        tacticRhythm = b.comment("Espadazos seguidos que tiene que ver para cogerle el ritmo a quien los da sin parar").defineInRange("rhythm", 3, 1, 100);
        b.pop();
        b.comment("Cubrirse con Ken").push("ken");
        tacticKenAfter = b.comment("Golpes seguidos que le tienen que caer").defineInRange("after_blows", 2, 1, 100);
        tacticKenTicks = b.comment("Ticks que aguanta como mucho").defineInRange("ticks", 40, 1, 1200);
        tacticKenRest = b.comment("Ticks hasta que lo repite").defineInRange("rest_ticks", 140, 0, 72000);
        tacticKenCost = b.comment("Aura que se le va cada segundo").defineInRange("aura", 0.2, 0.0, 10.0);
        tacticKenBlow = b.comment("Y con cada golpe que aguanta").defineInRange("aura_blow", 0.06, 0.0, 1.0);
        tacticKenHit = b.comment("El golpe que devuelve, en partes de su ataque").defineInRange("answer_hit", 0.8, 0.0, 10.0);
        tacticKenOpen = b.comment("Ticks que se queda abierto si se la rompen con un Ko").defineInRange("broken_ticks", 40, 1, 1200);
        tacticKenChance = b.comment("Probabilidad de cubrirse al ver cargar un Hatsu").defineInRange("charge_chance", 0.5, 0.0, 1.0);
        tacticSecond = b.comment("Ticks que tarda de mas en decidirlo, para dar paso a quien sabe contestar").defineInRange("charge_slow", 4, 0, 200);
        b.pop();
        b.comment("Su golpe fuerte, el Ko").push("ko");
        tacticKoChance = b.comment("Probabilidad de darlo en lugar de su tecnica de siempre").defineInRange("chance", 0.7, 0.0, 1.0);
        tacticKoHit = b.comment("Dano, en partes de su ataque").defineInRange("hit", 1.6, 0.0, 10.0);
        tacticKoFury = b.comment("Y de quien de otro modo subiria su golpe un rato (Potenciador, Transmutador y Especialista)").defineInRange("hit_strong", 2.0, 0.0, 10.0);
        tacticKoMost = b.comment("Parte de la vida que quita como mucho").defineInRange("most", 0.4, 0.01, 1.0);
        tacticKoCost = b.comment("Aura que le cuesta").defineInRange("aura", 0.45, 0.0, 1.0);
        tacticKoMiss = b.comment("Y la que pierde ademas si falla").defineInRange("aura_missed", 0.15, 0.0, 1.0);
        tacticKoOpen = b.comment("Ticks que se queda abierto si falla").defineInRange("missed_ticks", 30, 1, 1200);
        tacticKoSpill = b.comment("Parte de su vida que hay que quitarle de un golpe para que lo suelte").defineInRange("spill", 0.3, 0.0, 1.0);
        b.pop();
        b.comment("Apretar con Ren a quien se ha quedado sin guardia").push("ren");
        tacticRenTicks = b.comment("Ticks que dura").defineInRange("ticks", 60, 1, 1200);
        tacticRenRest = b.comment("Ticks hasta que lo repite").defineInRange("rest_ticks", 160, 0, 72000);
        tacticRenCost = b.comment("Aura que se le va cada segundo").defineInRange("aura", 0.1, 0.0, 10.0);
        tacticRenBelow = b.comment("Con que parte de tu aura te ve vendido, aunque lleves una postura").defineInRange("your_aura", 0.25, 0.0, 1.0);
        b.pop();
        b.comment("Recuperarse con Zetsu, mirar con Gyo y esperar el momento").push("rest");
        tacticZetsuBelow = b.comment("Con menos aura que esto, y sin nadie a la vista, la apaga").defineInRange("zetsu_below", 0.35, 0.0, 1.0);
        tacticZetsuBack = b.comment("Parte que recupera asi cada segundo").defineInRange("zetsu_back", 0.25, 0.0, 10.0);
        tacticGyoTicks = b.comment("Ticks que mira con Gyo despues de que le den con algo escondido").defineInRange("gyo_ticks", 160, 1, 72000);
        tacticGyoCost = b.comment("Aura que le cuesta").defineInRange("gyo_aura", 0.1, 0.0, 1.0);
        tacticWait = b.comment("Ticks que guarda su tecnica como mucho, esperando a que sirva").defineInRange("technique_wait", 60, 0, 1200);
        b.pop();
        b.pop();
        b.pop();

        b.comment("Lo que solo sabe hacer uno").push("knacks");
        b.comment("Yango Sergon, el que despierta contigo").push("wakes");
        knackWakeTicks = b.comment("Ticks que tarda en encender el aura, parado y sin defensa").defineInRange("ticks", 24, 1, 1200);
        knackWakeRange = b.comment("A cuantos bloques empieza").defineInRange("range", 14.0, 1.0, 64.0);
        b.pop();
        b.comment("Krust Goldon, el del escudo").push("shield");
        knackGuardShare = b.comment("Lo que aguanta, en partes de la vida maxima de quien lo lleva").defineInRange("holds", 0.4, 0.01, 10.0);
        knackGuardArc = b.comment("Grados que cubre por delante").defineInRange("arc", 140.0, 1.0, 360.0);
        knackGuardTurn = b.comment("Grados que gira en cada tick: cuantos menos, mas facil rodearlo").defineInRange("turn", 3.0, 0.0, 180.0);
        knackGuardReel = b.comment("Ticks que se queda parado cuando se lo rompen").defineInRange("reel_ticks", 16, 0, 1200);
        knackGuardOpen = b.comment("Ticks que se queda al descubierto").defineInRange("open_ticks", 60, 0, 1200);
        b.pop();
        b.comment("Denkonito, el que te persigue").push("chase");
        knackChaseFar = b.comment("Bloques a los que sigue un rastro, y a los que se le oye llegar").defineInRange("reach", 48.0, 8.0, 128.0);
        knackChaseNear = b.comment("Desde cuantos bloques echa a correr").defineInRange("run_from", 9.0, 1.0, 64.0);
        knackChaseSpeed = b.comment("Cuanto corre de mas mientras esta lejos").defineInRange("run_bonus", 0.35, 0.0, 5.0);
        knackChaseLose = b.comment("Ticks en Zetsu, lejos o a cubierto, para que pierda el rastro").defineInRange("lose_ticks", 60, 1, 1200);
        b.pop();
        b.pop();

        b.comment("Reflejos: a quien saca mucho nivel a un enemigo corriente, ese casi no le toca").push("reflex");
        reflexFrom = b.comment("Niveles de ventaja desde los que se empieza a esquivar solo").defineInRange("from_levels", 25, 0, 1000);
        reflexFull = b.comment("Niveles de ventaja con los que se esquiva todo lo que se puede").defineInRange("full_levels", 60, 1, 1000);
        reflexMost = b.comment("Parte de los golpes que se esquivan como mucho (0 = ninguno)").defineInRange("most", 0.85, 0.0, 1.0);
        reflexWild = b.comment("Que nivel cuentan los monstruos de Minecraft de 40 de vida o menos").defineInRange("wild_level", 5, 0, 100);
        b.pop();

        b.comment("Lo que se lanza a la cabeza: flechas, tridentes y Hatsus, tuyos y de ellos").push("head");
        headFrom = b.comment("Desde que altura es la cabeza (0.84 = el 16 % de arriba)").defineInRange("from_height", 0.84, 0.0, 1.0);
        headHit = b.comment("Por cuanto se multiplica el dano (1.0 = igual que en el cuerpo)").defineInRange("damage", 1.25, 1.0, 10.0);
        b.pop();

        b.comment("Grupo: jugar con amigos, y el duelo entre dos personas").push("party");
        partySize = b.comment("Personas en un grupo, como mucho").defineInRange("size", 4, 2, 16);
        partyInviteSeconds = b.comment("Segundos que dura una invitacion a un grupo o a un duelo").defineInRange("invite_seconds", 120, 5, 3600);
        partyReach = b.comment("Bloques hasta los que se reparten la experiencia y los encargos").defineInRange("reach", 48.0, 0.0, 1000.0);
        partyXpShare = b.comment("Parte de la experiencia de quien vence que les toca a los demas que esten cerca (0 = nada)").defineInRange("xp_share", 0.35, 0.0, 1.0);
        partyJobMore = b.comment("Al compartir un encargo, lo que pide de mas por cada persona que lo recibe").defineInRange("job_more", 0.5, 0.0, 10.0);
        partyStoryReach = b.comment("Bloques a los que hay que estar para entrar en el combate de historia de alguien del grupo").defineInRange("story_reach", 32.0, 0.0, 200.0);
        partyStoryTough = b.comment("Lo que aguantan de mas los enemigos de la historia por cada persona que acompana").defineInRange("story_toughness", 0.6, 0.0, 10.0);
        duelRadius = b.comment("Radio del circulo de un duelo, en bloques").defineInRange("duel_radius", 24.0, 4.0, 200.0);
        duelMaxSeconds = b.comment("Segundos que dura un duelo antes de quedar en tablas").defineInRange("duel_max_seconds", 300, 10, 3600);
        b.pop();

        b.comment("Campamentos: grupos de enemigos acampados por el mundo, y el aura de un grupo que se ve con el Gyo").push("squads");
        squadOn = b.comment("Si hay campamentos. Apagado, todavia se pueden poner con /hxh escuadron").define("enabled", true);
        squadCell = b.comment("El mundo va en cuadros de estos bloques: en cada uno puede haber un campamento").defineInRange("cell_blocks", 320, 128, 4096);
        squadChance = b.comment("De cuantos cuadros hay uno (0.55 = algo mas de la mitad)").defineInRange("chance", 0.55, 0.0, 1.0);
        squadDays = b.comment("Dias de Minecraft que tardan en moverse a otro sitio").defineInRange("move_days", 3, 1, 1000);
        squadSee = b.comment("Bloques a los que hay que acercarse para que se monte").defineInRange("appear_blocks", 96, 32, 192);
        squadSlope = b.comment("Desnivel que aguanta el sitio, en bloques").defineInRange("slope", 3, 0, 16);
        squadSight = b.comment("Bloques a los que te ven si te tienen delante. Con la alarma dada, el doble").defineInRange("sight", 20, 1, 64);
        squadSightZetsu = b.comment("Lo mismo si vas en Zetsu").defineInRange("sight_zetsu", 6, 0, 64);
        squadLeash = b.comment("Bloques a los que dejan de perseguirte, contando desde su hoguera").defineInRange("leash", 56, 8, 128);
        squadShout = b.comment("Ticks que tarda en avisar a los demas quien te ve").defineInRange("shout_ticks", 40, 0, 1200);
        squadClose = b.comment("Cuantos te atacan de cerca a la vez. Los demas rodean y esperan").defineInRange("close_at_once", 3, 1, 32);
        squadRanged = b.comment("Cuantos te atacan de lejos a la vez").defineInRange("ranged_at_once", 2, 0, 32);
        squadChiefHealth = b.comment("Quien manda una compania: vida, en veces la de uno corriente").defineInRange("chief_health", 2.0, 0.01, 100.0);
        squadChiefDamage = b.comment("Quien manda: golpe, en veces el de uno corriente").defineInRange("chief_damage", 1.2, 0.0, 100.0);
        squadLedDamage = b.comment("Lo que pegan los suyos mientras siga en pie").defineInRange("led_damage", 1.15, 0.0, 100.0);
        squadYield = b.comment("Sin quien los mande, se rinde quien tenga menos vida que esto (0.5 = la mitad)").defineInRange("yield_below", 0.5, 0.0, 1.0);
        squadStay = b.comment("Segundos que se queda el campamento despues de ganarlo").defineInRange("stay_seconds", 600, 10, 7200);
        squadWorthLow = b.comment("Botin si el grupo era Pan comido, en veces el de uno Renido").defineInRange("spoils_easy", 0.4, 0.0, 100.0);
        squadWorthHigh = b.comment("Botin si era Huye").defineInRange("spoils_deadly", 1.6, 0.0, 100.0);
        squadStolen = b.comment("Parte del botin si vacias el cofre sin haberlos vencido").defineInRange("spoils_stolen", 0.5, 0.0, 1.0);
        auraGroupSee = b.comment("Gyo: bloques a los que se ve el aura de un grupo").defineInRange("group_aura_blocks", 96, 0, 192);
        auraGroupLeast = b.comment("Gyo: cuantos tienen que estar juntos para que cuenten como un grupo").defineInRange("group_aura_least", 3, 2, 64);
        b.pop();

        b.comment("Sitios grandes: el puente, la fortaleza, el cuartel y el bosque de bestias. Cada cuanto cambian de manos lo dice squads.move_days").push("grounds");
        groundOn = b.comment("Si hay alguien dentro. Apagado, los edificios salen vacios").define("enabled", true);
        groundSee = b.comment("Bloques, desde su borde, a los que hay que acercarse para que esten").defineInRange("appear_blocks", 56, 16, 128);
        groundLeash = b.comment("Bloques, desde su borde, a los que dejan de perseguirte").defineInRange("leash", 40, 0, 128);
        groundFriend = b.comment("Reputacion con la que eres de los suyos").defineInRange("friend_reputation", 50, -1000, 1000);
        groundFoe = b.comment("Reputacion con la que van a por ti nada mas verte").defineInRange("foe_reputation", -20, -1000, 1000);
        groundToll = b.comment("Lo que piden por pasar, en partes de lo que paga un encargo de caza").defineInRange("toll", 0.3, 0.0, 100.0);
        groundGrace = b.comment("Segundos que te dan para salir si te ven dentro sin haber pagado").defineInRange("grace_seconds", 6, 1, 600);
        groundAnger = b.comment("Reputacion que pierdes con ellos al ponerte en su contra").defineInRange("betray_reputation", 10, 0, 1000);
        groundFame = b.comment("Reputacion que ganas con los de enfrente al echarlos").defineInRange("win_reputation", 10, 0, 1000);
        groundGift = b.comment("Lo que te dan si eres de los suyos, en partes del botin de un destacamento").defineInRange("gift", 0.5, 0.0, 100.0);
        groundBeastLevel = b.comment("Bosque de bestias: nivel de las corrientes, en partes del tuyo").defineInRange("beast_level", 0.6, 0.0, 10.0);
        groundBeastPart = b.comment("Bosque de bestias: vida y golpe de las corrientes, en partes de los de una presa enorme").defineInRange("beast_part", 0.35, 0.01, 10.0);
        b.pop();

        b.comment("Los cazadores furtivos: lo que solo sabe hacer cada papel, cuando acampan ellos y la presa enjaulada").push("poachers");
        poachZetsu = b.comment("Con el aura apagada, a cuantos bloques dejan de verte los que andan sueltos").defineInRange("zetsu_blocks", 6.0, 0.0, 64.0);
        poachLose = b.comment("Ticks asi para que se olviden de ti").defineInRange("lose_ticks", 60, 1, 1200);
        b.comment("El ojeador: silba y te senala").push("whistle");
        poachWhistleTicks = b.comment("Ticks que tarda, parado. Pegandole se corta").defineInRange("ticks", 32, 1, 1200);
        poachWhistleRest = b.comment("Ticks hasta que lo intenta otra vez").defineInRange("rest_ticks", 300, 1, 72000);
        poachMarkTicks = b.comment("Ticks que pasas senalado: el Zetsu no te esconde de ellos").defineInRange("mark_ticks", 200, 1, 72000);
        poachCallRange = b.comment("Bloques a los que lo oyen los suyos, y a los que te ve").defineInRange("range", 24.0, 1.0, 64.0);
        b.pop();
        b.comment("El trampero: cepos").push("snares");
        poachSnareMost = b.comment("Cuantos tiene puestos a la vez, como mucho").defineInRange("most", 2, 0, 16);
        poachSnareArm = b.comment("Ticks que tarda en abrirse: hasta entonces no muerde").defineInRange("arm_ticks", 24, 0, 1200);
        poachSnareTicks = b.comment("Ticks que dura abierto").defineInRange("ticks", 240, 1, 72000);
        poachSnareHold = b.comment("Ticks que te deja clavado").defineInRange("hold_ticks", 30, 0, 1200);
        poachSnareHit = b.comment("Lo que quita, en partes de su golpe").defineInRange("damage", 0.5, 0.0, 10.0);
        b.pop();
        b.comment("El rastreador: pisadas").push("tracks");
        poachTrackRange = b.comment("Bloques a los que te sigue las pisadas").defineInRange("range", 14.0, 1.0, 64.0);
        poachTrackTicks = b.comment("Ticks andando sin cuidado para que tenga claro por donde vas").defineInRange("ticks", 15, 0, 1200);
        b.pop();
        b.comment("La tiradora: el tiro apuntado").push("shot");
        poachShotAim = b.comment("Ticks que apunta, parada").defineInRange("aim_ticks", 36, 1, 1200);
        poachShotLock = b.comment("De esos, los ultimos en los que la linea ya no te sigue: los que hay para apartarse").defineInRange("lock_ticks", 14, 0, 1200);
        poachShotRest = b.comment("Ticks hasta el siguiente").defineInRange("rest_ticks", 140, 1, 72000);
        poachShotRange = b.comment("Bloques a los que llega").defineInRange("range", 24.0, 4.0, 64.0);
        poachShotHit = b.comment("Lo que quita, en veces su golpe").defineInRange("damage", 1.5, 0.0, 10.0);
        b.pop();
        b.comment("El medico: una cura por pelea").push("mend");
        poachMendTicks = b.comment("Ticks que tarda, parado. Pegandole se corta").defineInRange("ticks", 60, 1, 1200);
        poachMendRest = b.comment("Si se la cortan, ticks hasta que lo intenta otra vez").defineInRange("rest_ticks", 160, 1, 72000);
        poachMendBelow = b.comment("Cura a quien tenga menos vida que esto (0.5 = la mitad)").defineInRange("below", 0.5, 0.0, 1.0);
        poachMendHeals = b.comment("La vida que le devuelve, en partes de la suya").defineInRange("heals", 0.35, 0.0, 1.0);
        poachMendRange = b.comment("Bloques a los que llega").defineInRange("range", 12.0, 1.0, 64.0);
        b.pop();
        b.comment("El duelista: la guardia").push("riposte");
        poachGuardTicks = b.comment("Ticks que aguanta en guardia").defineInRange("guard_ticks", 30, 1, 1200);
        poachAnswerTicks = b.comment("Si le pegas, ticks que tarda en devolvertela").defineInRange("answer_ticks", 14, 1, 1200);
        poachAnswerHit = b.comment("Lo que quita al devolverla, en veces su golpe").defineInRange("damage", 1.2, 0.0, 10.0);
        poachGuardOpen = b.comment("Ticks que se queda al descubierto si no caes, o si se la rompes con un Ko").defineInRange("open_ticks", 50, 0, 1200);
        b.pop();
        b.comment("Quien manda: la red").push("net");
        poachNetTicks = b.comment("Ticks que tarda en caer").defineInRange("ticks", 26, 1, 1200);
        poachNetRadius = b.comment("Radio del circulo, en bloques").defineInRange("radius", 3.0, 0.5, 16.0);
        poachNetHold = b.comment("Ticks que te deja casi sin andar").defineInRange("hold_ticks", 50, 0, 1200);
        b.pop();
        b.comment("Donde estan y quien los manda").push("camps");
        poachShare = b.comment("En bosques, taigas, sabanas y selvas, cuantos campamentos son suyos").defineInRange("share", 0.5, 0.0, 1.0);
        poachSecondLevel = b.comment("Nivel de Cazador desde el que manda un lugarteniente en vez de un capitan").defineInRange("lieutenant_level", 50, 0, 1000);
        poachBossLevel = b.comment("Nivel de Cazador desde el que en una compania puede estar la jefa").defineInRange("boss_level", 70, 0, 1000);
        poachBossHealth = b.comment("Vida de la jefa, en veces la de otro que mande").defineInRange("boss_health", 1.25, 0.01, 100.0);
        poachFame = b.comment("Reputacion con la Asociacion al echarlos de un campamento").defineInRange("win_reputation", 5, 0, 1000);
        poachPreyFame = b.comment("Reputacion con la Asociacion al soltarles una presa").defineInRange("free_reputation", 2, 0, 1000);
        poachGoal = b.comment("Campamentos y presas que pide la mision").defineInRange("mission_goal", 5, 1, 1000);
        b.pop();
        b.pop();

        b.comment("Las aldeas escondidas de cada raza").push("village");
        taleOn = b.comment("De donde vengo: si la mision empieza sola despues de renacer. Apagada, se puede poner con /hxh origen").define("tale", true);
        taleRest = b.comment("De donde vengo: segundos entre una parte y la llamada de la siguiente").defineInRange("tale_rest_seconds", 60, 0, 3600);
        taleNights = b.comment("De donde vengo: noches con senales antes de que se pueda ver a quien te sigue").defineInRange("tale_nights", 2, 0, 20);
        taleRival = b.comment("De donde vengo: vida de quien te sigue, en partes de la que tiene en el torneo").defineInRange("tale_rival", 0.6, 0.05, 10.0);
        taleGift = b.comment("Mandar en la aldea: dias de Minecraft que tardan en volver a guardarte algo").defineInRange("gift_days", 3, 1, 1000);
        taleGiftGrade = b.comment("Mandar en la aldea: nota de lo que te guardan, de 0 (D) a 5 (SS)").defineInRange("gift_grade", 3, 0, 5);
        villageSee = b.comment("Bloques desde la plaza a los que hay que acercarse para que aparezca su gente").defineInRange("appear_blocks", 80, 50, 200);
        sayingNear = b.comment("Lo que dice su gente al verte pasar: a cuantos bloques tienes que ponerte").defineInRange("saying_blocks", 5.0, 1.0, 24.0);
        sayingEvery = b.comment("Lo que dice su gente al verte pasar: segundos hasta que alguien te vuelva a decir algo. Al hablarles contestan siempre").defineInRange("saying_rest_seconds", 90, 0, 3600);
        tourneyHealth = doubles(b, "rival_health", "Torneo: vida de cada rival, en orden, por la de alguien de un cartel igual de peligroso: quien se esconde, cada gemelo, quien no se mueve y el de las plumas", 6.0, 3.0, 6.0, 5.5);
        tourneyDamage = b.comment("Torneo: golpe de cada rival, por el de alguien de un cartel igual de peligroso").defineInRange("rival_damage", 1.0, 0.1, 100.0);
        tourneyOpen = b.comment("Torneo: lo que se multiplica el golpe a quien se ha quedado sin defensa").defineInRange("open", 1.6, 1.0, 10.0);
        tourneyOpenTicks = b.comment("Torneo: ticks que tarda en recomponerse").defineInRange("open_ticks", 70, 10, 1200);
        tourneyStone = b.comment("Torneo: parte de la vida que quita un golpe avisado de los pequenos (0-1)").defineInRange("small_blow", 0.1, 0.0, 1.0);
        tourneyHidden = b.comment("Quien se esconde: lo que le llega de un golpe a ciegas (0-1)").defineInRange("hidden", 0.2, 0.0, 1.0);
        tourneyFirm = b.comment("Torneo: lo que aguantan en su sitio cuando se les empuja (0-1)").defineInRange("firm", 0.75, 0.0, 1.0);
        tourneyWrong = b.comment("El de las plumas: a cuantos fallos se deja caer").defineInRange("wrong", 1, 1, 5);
        tourneyHeal = b.comment("Los gemelos: lo que le cura al otro lo que le quitas a uno (0-1)").defineInRange("twin_heals", 0.85, 0.0, 1.0);
        tourneyWindow = b.comment("Los gemelos: ticks que hay para darle tambien al otro").defineInRange("twin_ticks", 40, 5, 400);
        tourneyPincer = b.comment("Los gemelos: parte de la vida que quita cada linea de su golpe a dos (0-1)").defineInRange("twin_blow", 0.12, 0.0, 1.0);
        tourneyGuard = b.comment("Quien no se mueve: lo que le llega de un golpe mientras se cubre (0-1)").defineInRange("guard", 0.45, 0.0, 1.0);
        tourneyBlow = b.comment("Quien no se mueve: parte de la vida que quita su golpe (0-1)").defineInRange("big_blow", 0.25, 0.0, 1.0);
        tourneyFeathers = b.comment("El de las plumas: lo que le llega de un golpe cuando pelea de frente (0-1)").defineInRange("feathers", 0.45, 0.0, 1.0);
        tourneyDive = b.comment("El de las plumas: parte de la vida que quita al caer, si no le encuentras (0-1)").defineInRange("dive", 0.22, 0.0, 1.0);
        b.pop();

        b.comment("La Caldera: el pueblo de la montana y su Prensa").push("caldera");
        calderaSee = b.comment("Bloques desde el centro a los que hay que acercarse para que aparezca su gente").defineInRange("appear_blocks", 110, 60, 200);
        pressEach = b.comment("La Prensa: cuantas piezas iguales pide para dar una mejor").defineInRange("press_pieces", 3, 2, 64);
        pressDaily = b.comment("La Prensa: veces al dia por persona").defineInRange("press_daily", 5, 0, 1000);
        pressCoal = b.comment("La Prensa: carbon que cuesta cada vez de mas").defineInRange("press_coal", 16, 1, 64);
        pressExtra = b.comment("La Prensa: cuantas veces de mas se le pueden sacar al dia echandole carbon").defineInRange("press_extra", 2, 0, 1000);
        pressSave = b.comment("La Prensa de un clan: carbon que se ahorra por cada nivel del edificio a partir del segundo").defineInRange("press_clan_save", 4, 0, 64);
        calderaDrain = b.comment("La tomada: parte del aura maxima que quita por segundo cada maquina del sotano que siga en marcha").defineInRange("machine_drain", 0.0125, 0.0, 1.0);
        calderaCoal = b.comment("La apagada: carbon que pide cada uno de los cuatro hornos").defineInRange("furnace_coal", 16, 1, 512);
        calderaBurst = b.comment("La apagada: parte de la vida maxima que quita el vapor si se abre la llave de la Prensa antes de tiempo").defineInRange("steam_burst", 0.25, 0.0, 0.9);
        furnadoomHealth = b.comment("Furnadoom, la maquina de la apagada: vida, antes de contar tu nivel").defineInRange("watch_health", 600.0, 1.0, 1000000.0);
        furnadoomHealthLevel = b.comment("Furnadoom: vida de mas por cada nivel tuyo").defineInRange("watch_health_per_level", 18.0, 0.0, 100000.0);
        furnadoomShut = b.comment("Furnadoom: parte que le entra de cada golpe con el horno cerrado, o por detras").defineInRange("watch_shut", 0.45, 0.01, 10.0);
        furnadoomWide = b.comment("Furnadoom: lo mismo, por delante y con el horno abierto").defineInRange("watch_open", 1.5, 0.01, 10.0);
        furnadoomMost = b.comment("Furnadoom: parte de su vida que como mucho pierde cada vez que lo abre. Al llegar, lo cierra de golpe").defineInRange("watch_open_most", 0.22, 0.01, 1.0);
        furnadoomOpen = b.comment("Furnadoom: ticks que se queda con el horno abierto tras cada llamarada").defineInRange("watch_open_ticks", 60, 10, 400);
        furnadoomShovel = b.comment("Furnadoom: parte de la vida maxima que quita su pala, antes de tu defensa").defineInRange("watch_shovel", 0.22, 0.0, 1.0);
        furnadoomBlaze = b.comment("Furnadoom: lo mismo, su llamarada").defineInRange("watch_blaze", 0.34, 0.0, 1.0);
        furnadoomLevel = b.comment("Furnadoom: para que nivel dice la Tarjeta que es").defineInRange("watch_level", 40, 1, 200);
        furnadoomXp = b.comment("Furnadoom: XP de Cazador al ganarle, a cada uno de los que pelean. Solo se le gana una vez por mundo").defineInRange("watch_xp", 300, 0, 1_000_000);
        b.pop();

        b.comment("Un mundo que se mueve: sucesos cerca de ti, lo que se dice de ti y la gente que huye de las peleas").push("happenings");
        happenOn = b.comment("Si pasa algo de vez en cuando. Apagado, todavia se puede con /hxh suceso").define("enabled", true);
        happenEvery = b.comment("Minutos en la superficie entre dos sucesos").defineInRange("every_minutes", 40, 1, 10000);
        happenLast = b.comment("Minutos que dura cada uno").defineInRange("last_minutes", 15, 1, 1000);
        happenFrom = b.comment("Bloques a los que sale, como poco").defineInRange("from_blocks", 120, 16, 2000);
        happenTo = b.comment("Bloques a los que sale, como mucho").defineInRange("to_blocks", 240, 16, 4000);
        happenSee = b.comment("Bloques a los que hay que acercarse para que aparezca lo que haya").defineInRange("appear_blocks", 48, 8, 128);
        happenPreyHealth = b.comment("Presa enorme: vida, en partes de la de una alfa de tu nivel").defineInRange("prey_health", 0.7, 0.01, 100.0);
        happenPreyDamage = b.comment("Presa enorme: golpe, en partes del de una alfa de tu nivel").defineInRange("prey_damage", 0.6, 0.0, 100.0);
        happenWantedHealth = b.comment("Se busca: vida, en veces la de uno corriente").defineInRange("wanted_health", 2.0, 0.01, 100.0);
        happenWantedDamage = b.comment("Se busca: golpe, en veces el de uno corriente").defineInRange("wanted_damage", 1.15, 0.0, 100.0);
        happenWantedPay = b.comment("Se busca: lo que paga, en encargos de caza").defineInRange("wanted_pay", 1.5, 0.0, 100.0);
        happenCaravanFoes = b.comment("Caravana: cuantos la asaltan").defineInRange("caravan_foes", 3, 1, 16);
        happenCaravanBlows = b.comment("Caravana: golpes que aguanta quien la lleva").defineInRange("caravan_blows", 40, 1, 10000);
        happenCaravanStay = b.comment("Caravana: segundos que se queda despues de salvarla").defineInRange("caravan_stay_seconds", 180, 1, 7200);
        happenCaravanPrice = b.comment("Caravana: a cuanto te vende si la salvas (0.5 = a mitad de precio)").defineInRange("caravan_price", 0.5, 0.0, 1.0);
        happenRockOre = b.comment("Roca del cielo: bloques de mena").defineInRange("rock_ore", 10, 1, 60);
        happenWandererLevel = b.comment("Alguien errante: nivel desde el que sale").defineInRange("wanderer_level", 40, 1, 100);
        happenWandererHealth = b.comment("Alguien errante: vida, por la de alguien de un cartel de peligro 3").defineInRange("wanderer_health", 2.6, 0.1, 100.0);
        happenWandererLunge = b.comment("Alguien errante: parte de la vida maxima que quita la espada cuando se lanza").defineInRange("wanderer_lunge", 0.22, 0.0, 1.0);
        happenWandererSweep = b.comment("Alguien errante: lo mismo, cuando barre de cerca").defineInRange("wanderer_sweep", 0.15, 0.0, 1.0);
        happenWandererGuard = b.comment("Alguien errante: lo que le llega de un golpe mientras la espada lo para (0-1)").defineInRange("wanderer_guard", 0.4, 0.0, 1.0);
        happenWandererOpen = b.comment("Alguien errante: por cuanto cuenta un golpe con la espada clavada").defineInRange("wanderer_open", 1.6, 1.0, 10.0);
        happenWandererOpenTicks = b.comment("Alguien errante: ticks que tarda en sacar la espada del suelo").defineInRange("wanderer_open_ticks", 70, 10, 1200);
        happenWandererPay = b.comment("Alguien errante: lo que paga, en encargos de caza, ademas de la espada").defineInRange("wanderer_pay", 1.0, 0.0, 100.0);
        happenWandererLost = b.comment("Dias de Minecraft sin llevar encima el Arma con voluntad para que pueda volver a salir en otra mano").defineInRange("wanderer_lost_days", 10.0, 0.0, 10000.0);
        talkDays = b.comment("Dias de Minecraft que se habla de lo que has hecho").defineInRange("talk_days", 3.0, 0.0, 1000.0);
        talkGood = b.comment("Rebaja en las tiendas si se habla bien de ti (0.1 = 10%)").defineInRange("good_discount", 0.10, 0.0, 1.0);
        talkBad = b.comment("Lo que suben los precios si se habla mal").defineInRange("bad_surcharge", 0.25, 0.0, 10.0);
        fleeRadius = b.comment("Bloques a los que la gente que no pelea huye de los golpes (0 = nunca)").defineInRange("flee_radius", 12.0, 0.0, 64.0);
        b.pop();

        b.comment("Razas: lo que se le da mejor y peor a cada una. Ninguna pega mas fuerte que otra").push("race");
        raceSip = b.comment("Vampiros: parte de la vida que devuelve un golpe lejos del sol (0.02 = 2%)").defineInRange("vampire_sip", 0.02, 0.0, 1.0);
        raceSipTicks = b.comment("Vampiros: ticks entre un golpe que cura y otro").defineInRange("vampire_sip_ticks", 20, 0, 1200);
        raceSunAura = b.comment("Vampiros: aura que recuperan al sol (0.6 = un 40% menos)").defineInRange("vampire_sun_aura", 0.6, 0.0, 10.0);
        raceRepairIron = b.comment("Automatas: parte de la vida que repara un lingote de hierro").defineInRange("automaton_iron", 0.15, 0.0, 1.0);
        raceRepairCopper = b.comment("Automatas: parte de la vida que repara un lingote de cobre").defineInRange("automaton_copper", 0.08, 0.0, 1.0);
        raceRepairTicks = b.comment("Automatas: ticks entre una reparacion y otra").defineInRange("automaton_repair_ticks", 100, 0, 12000);
        racePotions = b.comment("Automatas: parte de lo que les curan las pociones").defineInRange("automaton_potions", 0.5, 0.0, 10.0);
        raceSwim = b.comment("Gente del agua: lo que nadan de mas (0.8 = un 80% mas)").defineInRange("water_swim", 0.8, 0.0, 10.0);
        raceWetSeconds = b.comment("Gente del agua: segundos que dura el cuerpo mojado. En un sitio seco, la tercera parte").defineInRange("water_wet_seconds", 60, 1, 3600);
        raceWetAura = b.comment("Gente del agua: aura que recuperan con el cuerpo mojado (1.35 = un 35% mas)").defineInRange("water_wet_aura", 1.35, 0.0, 10.0);
        raceDryAura = b.comment("Gente del agua: aura que recuperan en un sitio seco con el cuerpo seco").defineInRange("water_dry_aura", 0.65, 0.0, 10.0);
        raceStride = b.comment("Hombres lobo: lo que corren de mas (0.08 = un 8% mas)").defineInRange("wolf_stride", 0.08, 0.0, 10.0);
        raceSmell = b.comment("Hombres lobo: bloques a los que huelen una presa").defineInRange("wolf_smell", 32.0, 0.0, 128.0);
        raceWolfMeal = b.comment("Hombres lobo: parte de lo que les alimenta lo que no es carne").defineInRange("wolf_other_food", 0.5, 0.0, 10.0);
        raceCannibalMeal = b.comment("Canibales: parte de lo que les alimenta la comida normal").defineInRange("cannibal_other_food", 0.25, 0.0, 10.0);
        raceSickSeconds = b.comment("Canibales: segundos que les sienta mal la comida normal").defineInRange("cannibal_sick_seconds", 5, 0, 600);
        raceFleshChance = b.comment("Canibales: probabilidad de que caiga carne al vencer a una persona o a un monstruo").defineInRange("cannibal_flesh_chance", 0.6, 0.0, 1.0);
        raceFleshMonster = b.comment("Canibales: parte de la vida que devuelve la carne de monstruo").defineInRange("cannibal_heal_monster", 0.04, 0.0, 1.0);
        raceFleshPerson = b.comment("Canibales: parte de la vida que devuelve la carne de persona").defineInRange("cannibal_heal_person", 0.07, 0.0, 1.0);
        raceFleshNen = b.comment("Canibales: parte de la vida que devuelve la carne de quien lleva Nen").defineInRange("cannibal_heal_nen", 0.10, 0.0, 1.0);
        raceBetter = b.comment("Puntos de 100 que suben los dos atributos que se le dan mejor a cada raza. Lo que sube no cuenta para pegar").defineInRange("attribute_better", 10, 0, 100);
        raceWorse = b.comment("Puntos de 100 que baja el que se le da peor").defineInRange("attribute_worse", 10, 0, 100);
        raceDebtTicks = b.comment("Deuda de sangre, de los vampiros: ticks que se le sabe el sitio a quien hieren (24000 = un dia)").defineInRange("debt_ticks", 24000, 20, 1_000_000);
        raceDebtMost = b.comment("Deuda de sangre: cuantos deudores caben a la vez. Con uno mas, se olvida el mas viejo").defineInRange("debt_most", 5, 1, 20);
        raceDebtThrough = b.comment("Deuda de sangre: bloques a los que se les ve la marca a traves de las paredes, agachado").defineInRange("debt_through", 48.0, 0.0, 256.0);
        racePuddleFar = b.comment("De charco en charco, de la gente del agua: bloques que puede haber como mucho entre los dos").defineInRange("puddle_far", 160.0, 8.0, 1000.0);
        racePuddleHold = b.comment("De charco en charco: ticks agachado dentro de uno para salir por el otro").defineInRange("puddle_hold_ticks", 20, 1, 200);
        racePuddleRest = b.comment("De charco en charco: ticks entre un viaje y otro").defineInRange("puddle_rest_ticks", 400, 0, 72000);
        racePuddleCost = b.comment("De charco en charco: parte del aura maxima que cuesta un viaje, con el Nen abierto").defineInRange("puddle_cost", 0.10, 0.0, 1.0);
        raceMoonHurt = b.comment("La luna manda, de los hombres lobo. Luna llena: parte que quitan de menos los golpes").defineInRange("moon_hurt", 0.15, 0.0, 0.9);
        raceMoonStride = b.comment("Luna casi llena: lo que corren de mas, ademas de su zancada").defineInRange("moon_stride", 0.08, 0.0, 10.0);
        raceMoonSmell = b.comment("Media luna: por cuanto se multiplica lo lejos que huelen").defineInRange("moon_smell", 2.0, 1.0, 10.0);
        raceMoonHush = b.comment("Luna fina y luna nueva: parte de mas cerca desde la que los notan").defineInRange("moon_hush", 0.30, 0.0, 0.9);
        raceMealWorst = b.comment("Eres lo que comes, de los canibales: segundos que dura lo prestado con una carne D").defineInRange("meal_worst_seconds", 120, 1, 7200);
        raceMealBest = b.comment("Eres lo que comes: segundos que dura con una SS").defineInRange("meal_best_seconds", 300, 1, 7200);
        raceMealAura = b.comment("Carne de quien lleva Nen: por cuanto se multiplica el aura que vuelve").defineInRange("meal_aura", 1.25, 1.0, 10.0);
        raceMealHunger = b.comment("Carne de muerto: parte del hambre que se pasa").defineInRange("meal_hunger", 0.5, 0.0, 1.0);
        raceMealBlast = b.comment("Carne de creeper: parte que quita una explosion").defineInRange("meal_blast", 0.5, 0.0, 1.0);
        raceMealStride = b.comment("Carne de gente corriente: lo que corren de mas").defineInRange("meal_stride", 0.10, 0.0, 10.0);
        b.comment("Las piezas del cuerpo. Cada cosa que cambian tiene dos numeros: lo que vale con una D y lo que vale con una SS").push("pieces");
        racePieceCost = b.comment("Cuantas partes, viales, aguas o trozos hacen falta para una pieza").defineInRange("cost", 2, 1, 64);
        racePieceIron = b.comment("Lingotes de hierro que pide ademas un componente de automata").defineInRange("iron", 4, 0, 64);
        racePieceCalm = b.comment("Segundos sin pelear para poder tocarse una pieza, y para que la vida vuelva con Sangre espesa").defineInRange("calm_seconds", 10, 0, 600);
        racePieceLow = b.comment("Por debajo de esta parte de la vida cuenta como poca (Corazon de alfa)").defineInRange("low_life", 0.3, 0.0, 1.0);
        racePieceHurt = b.comment("Por debajo de esta parte de la vida, a alguien se le oye el corazon a traves de una pared (Latido, Orejas y Olfato)").defineInRange("hurt_life", 0.5, 0.0, 1.0);
        racePieceMoonRest = b.comment("Segundos que espera un hombre lobo para volver a esconderse de la luna llena").defineInRange("moon_rest_seconds", 60, 0, 3600);
        raceWaterFar = b.comment("Cada cuantos bloques desde el principio del mundo mejora una nota el agua. Como mucho, dos").defineInRange("water_far", 2500, 1, 1000000);
        racePieceWorst = new ModConfigSpec.DoubleValue[Change.values().length];
        racePieceBest = new ModConfigSpec.DoubleValue[Change.values().length];
        for (Change c : Change.values()) {
            racePieceWorst[c.ordinal()] = b.defineInRange(c.id() + "_d", c.worst, 0.0, 1000.0);
            racePieceBest[c.ordinal()] = b.defineInRange(c.id() + "_ss", c.best, 0.0, 1000.0);
        }
        b.pop();
        b.comment("El Hatsu con el que nace cada raza. Se despierta solo, y renacer no lo quita").push("birth");
        birthLevel = b.comment("Nivel de Cazador al que se despierta").defineInRange("level", 20, 1, 1000);
        birthLastLife = b.comment("Vida que nunca se puede pagar: los que se pagan con vida se cortan aqui (2 = un corazon)").defineInRange("last_life", 2.0, 0.0, 1000.0);
        birthRayLife = b.comment("Rayo vital: parte de la vida que cuesta cada golpe").defineInRange("ray_life", 0.025, 0.0, 1.0);
        birthRayDamage = b.comment("Rayo vital: dano de cada golpe al empezar").defineInRange("ray_damage", 2.2, 0.0, 1000.0);
        birthRayMore = b.comment("Rayo vital: lo que pega de mas cada golpe por cada segundo que lleva tocando a alguien (0.2 = un 20% mas)").defineInRange("ray_more", 0.2, 0.0, 10.0);
        birthRayTop = b.comment("Rayo vital: golpes por segundo como mucho. Empieza en uno y suma otro cada segundo").defineInRange("ray_top", 6, 1, 20);
        birthRayRange = b.comment("Rayo vital: bloques a los que llega").defineInRange("ray_range", 16.0, 0.0, 64.0);
        birthRayRest = b.comment("Rayo vital: segundos de recarga").defineInRange("ray_rest_seconds", 5, 0, 3600);
        birthRayRestMore = b.comment("Rayo vital: segundos de recarga de mas por cada segundo que haya tocado a alguien").defineInRange("ray_rest_more", 2.5, 0.0, 60.0);
        birthRayDry = b.comment("Rayo vital: segundos que siguen sin poder curarse al soltarlo").defineInRange("ray_dry_seconds", 3, 0, 600);
        birthVials = b.comment("Control de sangre: viales que caben en la reserva").defineInRange("blood_vials", 3, 0, 64);
        birthBloodAura = b.comment("Control de sangre: aura que gasta, aparte de la sangre").defineInRange("blood_aura", 16.0, 0.0, 10000.0);
        birthBloodLife = b.comment("Control de sangre: parte de la vida que cuesta con la reserva vacia, aparte del aura").defineInRange("blood_life", 0.04, 0.0, 1.0);
        birthBloodRange = b.comment("Control de sangre: bloques a los que saca la sangre de los heridos").defineInRange("blood_range", 8.0, 0.0, 64.0);
        birthBloodPull = b.comment("Control de sangre: dano a cada herido al sacarsela").defineInRange("blood_pull", 5.0, 0.0, 1000.0);
        birthBloodSip = b.comment("Control de sangre: parte de la vida que cura cada herido. Cuentan tres como mucho").defineInRange("blood_sip", 0.02, 0.0, 1.0);
        birthLanceDamage = b.comment("Control de sangre: dano de la lanza").defineInRange("lance_damage", 14.0, 0.0, 1000.0);
        birthWhipDamage = b.comment("Control de sangre: dano del latigo a cada uno").defineInRange("whip_damage", 8.0, 0.0, 1000.0);
        birthWhipRange = b.comment("Control de sangre: bloques a los que llega el latigo").defineInRange("whip_range", 6.0, 0.0, 64.0);
        birthBloodRest = b.comment("Control de sangre: segundos de recarga").defineInRange("blood_rest_seconds", 12, 0, 3600);
        birthCableAura = b.comment("Brazo de cable: aura que cuesta").defineInRange("cable_aura", 18.0, 0.0, 10000.0);
        birthCableDamage = b.comment("Brazo de cable: dano a quien engancha").defineInRange("cable_damage", 3.0, 0.0, 1000.0);
        birthCableRange = b.comment("Brazo de cable: bloques a los que llega").defineInRange("cable_range", 16.0, 0.0, 64.0);
        birthCableSpeed = b.comment("Brazo de cable: bloques por tick a los que tira").defineInRange("cable_speed", 1.2, 0.0, 4.0);
        birthCableRest = b.comment("Brazo de cable: segundos de recarga").defineInRange("cable_rest_seconds", 5, 0, 3600);
        birthTideAura = b.comment("Marea: aura que cuesta").defineInRange("tide_aura", 26.0, 0.0, 10000.0);
        birthTideWet = b.comment("Marea: parte del aura que cuesta recien salido del agua o bajo la lluvia").defineInRange("tide_wet", 0.5, 0.0, 1.0);
        birthTideDamage = b.comment("Marea: dano a cada uno").defineInRange("tide_damage", 7.0, 0.0, 1000.0);
        birthTideRange = b.comment("Marea: bloques que avanza la ola").defineInRange("tide_range", 9.0, 0.0, 64.0);
        birthTidePush = b.comment("Marea: fuerza con la que empuja").defineInRange("tide_push", 1.4, 0.0, 10.0);
        birthTideRest = b.comment("Marea: segundos de recarga").defineInRange("tide_rest_seconds", 10, 0, 3600);
        birthHowlAura = b.comment("Aullido: aura que cuesta").defineInRange("howl_aura", 28.0, 0.0, 10000.0);
        birthHowlRange = b.comment("Aullido: bloques a los que clava a los enemigos. A los suyos les llega vez y media mas lejos").defineInRange("howl_range", 10.0, 0.0, 64.0);
        birthHowlBind = b.comment("Aullido: ticks que se quedan clavados. A un jefe, la parte que diga hatsu.boss_control").defineInRange("howl_bind_ticks", 50, 0, 1200);
        birthHowlSpeed = b.comment("Aullido: segundos que corren mas el y los suyos").defineInRange("howl_speed_seconds", 8, 0, 600);
        birthHowlRest = b.comment("Aullido: segundos de recarga").defineInRange("howl_rest_seconds", 18, 0, 3600);
        birthLimbsSeconds = b.comment("Mollogones: segundos que estan fuera").defineInRange("limbs_seconds", 12, 1, 600);
        birthLimbsFood = b.comment("Mollogones: puntos de comida que cuestan (2 = un muslo)").defineInRange("limbs_food", 5, 0, 20);
        birthLimbsDamage = b.comment("Mollogones: dano de cada golpe").defineInRange("limbs_damage", 2.0, 0.0, 1000.0);
        birthLimbsRange = b.comment("Mollogones: bloques a los que llegan").defineInRange("limbs_range", 4.5, 0.0, 64.0);
        birthLimbsEvery = b.comment("Mollogones: ticks entre un golpe y otro").defineInRange("limbs_every", 16, 1, 1200);
        birthLimbsParry = b.comment("Mollogones: ticks entre un golpe que paran y otro").defineInRange("limbs_parry_ticks", 80, 1, 12000);
        birthLimbsRest = b.comment("Mollogones: segundos de recarga, desde que salen").defineInRange("limbs_rest_seconds", 30, 0, 3600);
        b.pop();
        b.comment("El Hatsu que le ensenan a cada raza en su aldea. Renacer no lo quita").push("village");
        villageFlockAura = b.comment("Bandada: aura que cuesta").defineInRange("flock_aura", 24.0, 0.0, 10000.0);
        villageFlockRange = b.comment("Bandada: bloques que ocupa la nube a cada lado").defineInRange("flock_range", 9.0, 0.0, 64.0);
        villageFlockSeconds = b.comment("Bandada: segundos que dura. Los enemigos se quedan sin ver y marcados hasta que se acaba").defineInRange("flock_seconds", 6, 0, 600);
        villageFlockPeople = b.comment("Bandada: ticks que se queda sin ver otra persona, como mucho").defineInRange("flock_people_ticks", 60, 0, 1200);
        villageFlockRest = b.comment("Bandada: segundos de recarga").defineInRange("flock_rest_seconds", 20, 0, 3600);
        villageMistAura = b.comment("Niebla roja: aura que cuesta").defineInRange("mist_aura", 26.0, 0.0, 10000.0);
        villageMistTicks = b.comment("Niebla roja: ticks que dura").defineInRange("mist_ticks", 40, 0, 1200);
        villageMistRest = b.comment("Niebla roja: segundos de recarga").defineInRange("mist_rest_seconds", 22, 0, 3600);
        villageCannonAura = b.comment("Canon del nucleo: aura que cuesta sin cargar").defineInRange("cannon_aura", 34.0, 0.0, 10000.0);
        villageCannonDamage = b.comment("Canon del nucleo: dano a cada uno de la fila sin cargar").defineInRange("cannon_damage", 15.0, 0.0, 1000.0);
        villageCannonRange = b.comment("Canon del nucleo: bloques a los que llega sin cargar").defineInRange("cannon_range", 12.0, 0.0, 64.0);
        villageCannonFar = b.comment("Canon del nucleo: bloques de mas a plena carga").defineInRange("cannon_range_more", 8.0, 0.0, 64.0);
        villageCannonHot = b.comment("Canon del nucleo: segundos que se queda sin lo bueno y sin lo malo de sus piezas").defineInRange("cannon_hot_seconds", 6, 0, 600);
        villageCannonRest = b.comment("Canon del nucleo: segundos de recarga").defineInRange("cannon_rest_seconds", 14, 0, 3600);
        villageBubbleAura = b.comment("Burbuja: aura que cuesta").defineInRange("bubble_aura", 28.0, 0.0, 10000.0);
        villageBubbleRange = b.comment("Burbuja: bloques del centro al borde").defineInRange("bubble_range", 3.5, 0.0, 32.0);
        villageBubbleSeconds = b.comment("Burbuja: segundos que dura").defineInRange("bubble_seconds", 8, 0, 600);
        villageBubbleRest = b.comment("Burbuja: segundos de recarga").defineInRange("bubble_rest_seconds", 24, 0, 3600);
        villageRendAura = b.comment("Desgarro: aura que cuesta").defineInRange("rend_aura", 28.0, 0.0, 10000.0);
        villageRendDamage = b.comment("Desgarro: dano de cada uno de los tres zarpazos").defineInRange("rend_damage", 5.0, 0.0, 1000.0);
        villageRendRange = b.comment("Desgarro: bloques a los que llega").defineInRange("rend_range", 4.5, 0.0, 64.0);
        villageRendRest = b.comment("Desgarro: segundos de recarga").defineInRange("rend_rest_seconds", 9, 0, 3600);
        villageBiteAura = b.comment("Dentellada: aura que cuesta").defineInRange("bite_aura", 26.0, 0.0, 10000.0);
        villageBiteDamage = b.comment("Dentellada: dano").defineInRange("bite_damage", 12.0, 0.0, 1000.0);
        villageBiteRange = b.comment("Dentellada: bloques a los que llega").defineInRange("bite_range", 4.0, 0.0, 64.0);
        villageBiteLeast = b.comment("Dentellada: parte de su vida que se cura si el otro estaba entero").defineInRange("bite_heal_least", 0.02, 0.0, 1.0);
        villageBiteMost = b.comment("Dentellada: parte de su vida que se cura si el otro estaba en las ultimas").defineInRange("bite_heal_most", 0.1, 0.0, 1.0);
        villageBiteRest = b.comment("Dentellada: segundos de recarga").defineInRange("bite_rest_seconds", 10, 0, 3600);
        b.pop();
        b.pop();

        b.comment("Choque: dos Hatsus cargados que se cruzan se traban y se decide a ritmo").push("clash");
        clashCharge = b.comment("Carga minima para chocar (0.5 = la mitad)").defineInRange("charge", 0.5, 0.0, 1.0);
        clashWindow = b.comment("Ticks antes de que caiga un ataque de jefe en los que se le puede chocar").defineInRange("window_ticks", 16, 1, 200);
        clashBeats = b.comment("Compases de un choque").defineInRange("beats", 5, 1, 12);
        clashEvery = b.comment("Ticks entre dos compases").defineInRange("beat_ticks", 12, 7, 60);
        clashFast = b.comment("Ticks entre dos compases contra quien va deprisa: un jefe herido o a maximo poder, o un maestro").defineInRange("fast_beat_ticks", 10, 7, 60);
        clashBoss = b.comment("Compases que acierta un jefe. En su ultima fase o a maximo poder, uno mas").defineInRange("boss_beats", 3, 0, 12);
        clashStagger = b.comment("Ticks que se queda abierto quien pierde contra un jugador").defineInRange("stagger_ticks", 45, 0, 1200);
        clashLoss = b.comment("Parte del dano del ataque que se lleva el jugador si pierde").defineInRange("loss", 0.5, 0.0, 10.0);
        clashRest = b.comment("Segundos entre dos choques del mismo jugador").defineInRange("rest_seconds", 20.0, 0.0, 3600.0);
        clashRivalEvery = b.comment("Uno de cada cuantos Hatsus lo carga un instructor enfadado o un rival del Coliseo").defineInRange("rival_every", 3, 1, 1000);
        clashRivalWindup = b.comment("Ticks que lo carga").defineInRange("rival_windup_ticks", 36, 7, 1200);
        clashRivalMult = b.comment("Lo que pega el que carga, en partes del normal").defineInRange("rival_mult", 1.5, 0.0, 100.0);
        clashPlayers = b.comment("Si dos jugadores que se miran pueden chocar, donde se pueda pelear entre jugadores").define("players", true);
        b.pop();

        b.comment("Elementos: dos que casan sobre el mismo enemigo saltan juntos. Los danos son como el dano base de un Hatsu").push("elements");
        reactTicks = b.comment("Ticks que alguien se queda mojado, ardiendo, helado o envenenado").defineInRange("state_ticks", 120, 1, 72000);
        reactRest = b.comment("Ticks entre dos combinaciones sobre el mismo enemigo").defineInRange("rest_ticks", 80, 0, 72000);
        reactRadius = b.comment("Hasta donde llegan las que alcanzan a los de alrededor").defineInRange("radius", 5.0, 0.0, 32.0);
        reactBottle = b.comment("Hasta donde moja una botella de agua arrojadiza").defineInRange("bottle_radius", 3.0, 0.0, 16.0);
        reactShock = b.comment("Descarga: dano a los de alrededor").defineInRange("shock", 5.0, 0.0, 1000.0);
        reactShockSelf = b.comment("Descarga: parte que se lleva quien estaba mojado").defineInRange("shock_self", 0.5, 0.0, 10.0);
        reactShockTicks = b.comment("Descarga: ticks clavado").defineInRange("shock_ticks", 20, 0, 1200);
        reactFreeze = b.comment("Tempano: dano").defineInRange("freeze", 2.0, 0.0, 1000.0);
        reactFreezeTicks = b.comment("Tempano: ticks clavado").defineInRange("freeze_ticks", 50, 0, 1200);
        reactSteam = b.comment("Vapor: dano").defineInRange("steam", 2.0, 0.0, 1000.0);
        reactSteamTicks = b.comment("Vapor: ticks ciegos").defineInRange("steam_ticks", 60, 0, 1200);
        reactFlare = b.comment("Llamarada: dano a cada uno").defineInRange("flare", 3.0, 0.0, 1000.0);
        reactShatter = b.comment("Quiebra: dano").defineInRange("shatter", 7.0, 0.0, 1000.0);
        reactBlast = b.comment("Estallido: dano a cada uno").defineInRange("blast", 5.0, 0.0, 1000.0);
        reactPlagueTicks = b.comment("Contagio: ticks de veneno II").defineInRange("plague_ticks", 100, 0, 72000);
        b.pop();

        b.comment("Los Hatsus que se pelean con el cuerpo. Los danos son como el dano base de cualquier Hatsu").push("hatsu_strikes");
        strikeKick = b.comment("Patada de remolino: dano base de la primera").defineInRange("kick", 4.0, 0.0, 1000.0);
        strikeKickAgain = b.comment("Patada de remolino: dano base de la segunda, que solo sale si la primera da").defineInRange("kick_again", 3.0, 0.0, 1000.0);
        strikeKickReach = b.comment("Patada de remolino: bloques a los que llega").defineInRange("kick_reach", 3.5, 0.5, 32.0);
        strikeKickDown = b.comment("Patada de remolino: ticks que tarda en levantarse quien cae").defineInRange("kick_down_ticks", 20, 0, 1200);
        strikeWhirlTicks = b.comment("Remolino: ticks girando").defineInRange("whirl_ticks", 40, 1, 1200);
        strikeWhirl = b.comment("Remolino: dano base de cada vuelta, dos por segundo").defineInRange("whirl", 2.0, 0.0, 1000.0);
        strikeWhirlReach = b.comment("Remolino: bloques que aparta").defineInRange("whirl_reach", 3.5, 0.5, 32.0);
        strikeWhirlDizzy = b.comment("Remolino: ticks de mareo al acabar").defineInRange("whirl_dizzy_ticks", 80, 0, 1200);
        strikeCut = b.comment("Bisturi de aura: dano base de cada toque").defineInRange("cut", 1.5, 0.0, 1000.0);
        strikeCutReach = b.comment("Bisturi de aura: bloques a los que llega").defineInRange("cut_reach", 4.5, 0.5, 32.0);
        strikeCutEvery = b.comment("Bisturi de aura: ticks entre dos toques").defineInRange("cut_every_ticks", 10, 0, 200);
        strikeTorn = b.comment("Bisturi de aura: dano base por segundo a quien esta roto por dentro").defineInRange("torn", 0.8, 0.0, 1000.0);
        strikeTornTicks = b.comment("Bisturi de aura: ticks que dura si nadie lo cura").defineInRange("torn_ticks", 240, 0, 72000);
        strikeMole = b.comment("Topo: dano base al salir debajo de alguien").defineInRange("mole", 6.0, 0.0, 1000.0);
        strikeMoleTicks = b.comment("Topo: ticks que se aguanta bajo tierra").defineInRange("mole_ticks", 60, 10, 160);
        strikeMoleWall = b.comment("Topo: grosor de la pared mas gruesa que pasa por debajo, en bloques. 0, ninguna").defineInRange("mole_wall", 3.0, 0.0, 16.0);
        strikeEmber = b.comment("Punos de brasa: dano base que suma cada escalon de calor").defineInRange("ember", 0.2, 0.0, 100.0);
        strikeEmberMost = b.comment("Punos de brasa: escalones de calor como mucho").defineInRange("ember_most", 5, 1, 100);
        strikeEmberTicks = b.comment("Punos de brasa: ticks que duran encendidos").defineInRange("ember_ticks", 200, 1, 72000);
        strikeEmberCool = b.comment("Punos de brasa: ticks sin pegar para que se enfrien").defineInRange("ember_cool_ticks", 60, 1, 72000);
        strikeEmberOre = b.comment("Punos de brasa: aura que cuesta fundir una mena de un punetazo").defineInRange("ember_ore_aura", 6.0, 0.0, 1000.0);
        strikeNodeSize = b.comment("Nodos: lo que se perdona al apuntar, en bloques. Con los cuerpos grandes crece").defineInRange("node_size", 0.2, 0.01, 4.0);
        strikeNode = b.comment("Puno de nodos: dano base").defineInRange("node_fist", 6.0, 0.0, 1000.0);
        strikeNodeBonus = b.comment("Puno de nodos: lo que pega de mas en un nodo, en partes").defineInRange("node_fist_bonus", 0.5, 0.0, 10.0);
        strikeNodeDrain = b.comment("Puno de nodos: parte del aura maxima que quita en un nodo. A un jefe, un tercio").defineInRange("node_fist_drain", 0.15, 0.0, 1.0);
        strikeNodeReach = b.comment("Puno de nodos: bloques a los que llega").defineInRange("node_fist_reach", 4.0, 0.5, 32.0);
        strikeSeries = b.comment("Sesenta y cuatro golpes: dano base de la serie entera").defineInRange("sixty_four", 18.0, 0.0, 1000.0);
        strikeSeriesReach = b.comment("Sesenta y cuatro golpes: bloques a los que llega").defineInRange("sixty_four_reach", 5.0, 0.5, 32.0);
        strikeSeriesEvery = b.comment("Sesenta y cuatro golpes: ticks entre dos compases").defineInRange("sixty_four_every", 10, 7, 40);
        strikeSeriesDrain = b.comment("Sesenta y cuatro golpes: parte del aura maxima que quita cada golpe en un nodo. A un jefe, un tercio").defineInRange("sixty_four_drain", 0.04, 0.0, 1.0);
        strikeSeriesSilence = b.comment("Sesenta y cuatro golpes: ticks sin Nen si no se falla ninguno").defineInRange("sixty_four_silence_ticks", 120, 0, 72000);
        strikeEightTicks = b.comment("Ocho nodos: ticks que se quedan abiertos, desde el primero").defineInRange("eight_ticks", 400, 20, 72000);
        strikeEightLast = b.comment("Ocho nodos: ticks que da el octavo desde que se abre").defineInRange("eight_last_ticks", 300, 20, 72000);
        strikeEightEvery = b.comment("Ocho nodos: ticks entre abrir uno y el siguiente").defineInRange("eight_every_ticks", 20, 0, 1200);
        strikeEightSpeed = b.comment("Ocho nodos: velocidad de mas con cada uno, en partes").defineInRange("eight_speed", 0.03, 0.0, 1.0);
        strikeEightDamage = b.comment("Ocho nodos: dano de los golpes de mas con cada uno, en partes").defineInRange("eight_damage", 0.05, 0.0, 1.0);
        strikeEightDamageLast = b.comment("Ocho nodos: dano de mas del octavo, encima de lo suyo").defineInRange("eight_damage_last", 0.15, 0.0, 1.0);
        strikeEightLife = b.comment("Ocho nodos: parte de la vida maxima que quita cada uno por segundo").defineInRange("eight_life", 0.005, 0.0, 1.0);
        strikeEightFloor = b.comment("Ocho nodos: con menos de esta parte de la vida se cierran solos").defineInRange("eight_floor", 0.15, 0.01, 1.0);
        strikeEightRest = b.comment("Ocho nodos: ticks de recarga que suma cada uno que se abrio").defineInRange("eight_rest_ticks", 100, 0, 72000);
        strikeEightDays = b.comment("Ocho nodos: dias de Minecraft sin Nen tras abrir el octavo. Cada noche dormida quita medio").defineInRange("eight_days", 3, 0, 1000);
        b.pop();

        b.comment("Los Hatsus que enganan, invocan o piden un precio, y el Arma con voluntad").push("hatsu_tricks");
        trickInkTicks = b.comment("Tinta viva: ticks que dura lo que sale del papel").defineInRange("ink_ticks", 200, 1, 72000);
        trickInkTiger = b.comment("Tinta viva: dano de cada zarpazo del tigre. Como el dano base de un Hatsu, igual que los demas de aqui").defineInRange("ink_tiger", 2.0, 0.0, 1000.0);
        trickInkFlight = b.comment("Tinta viva: ticks que te lleva el pajaro").defineInRange("ink_flight_ticks", 160, 1, 72000);
        trickInkSense = b.comment("Tinta viva: hasta donde huelen los ratones").defineInRange("ink_sense", 28.0, 1.0, 128.0);
        trickInkSketch = b.comment("Tinta viva: dano de cada golpe de tu dibujo con el cuadro casi vacio. Lleno, el doble").defineInRange("ink_sketch", 1.2, 0.0, 1000.0);
        trickPaperBurst = b.comment("Papel: dano al estallar").defineInRange("paper_burst", 8.0, 0.0, 1000.0);
        trickPaperVenom = b.comment("Papel: dano de cada pulso de la nube de veneno").defineInRange("paper_venom", 2.0, 0.0, 1000.0);
        trickPaperSenses = b.comment("Papel: ticks que rastrea o escucha").defineInRange("paper_senses_ticks", 1200, 20, 72000);
        trickPaperEar = b.comment("Papel: a cuantos bloques oye el que escucha").defineInRange("paper_ear", 12.0, 1.0, 64.0);
        trickMirageTicks = b.comment("Espejismos: ticks que dura un engano si nadie lo rompe").defineInRange("mirage_ticks", 100, 1, 72000);
        trickMirageRadius = b.comment("Espejismos: radio del suelo que no es").defineInRange("mirage_radius", 4.0, 1.0, 16.0);
        trickCloneTicks = b.comment("Clones: ticks que duran el Doble Falso y los del Clon de Humo").defineInRange("clone_ticks", 240, 20, 72000);
        trickCloneSwap = b.comment("Clones: ticks entre un cambio de sitio y el siguiente").defineInRange("clone_swap_ticks", 30, 0, 72000);
        trickCloneKnows = b.comment("Clones: ticks que sabe cual eres quien te da a ti").defineInRange("clone_knows_ticks", 120, 0, 72000);
        trickCloneBlind = b.comment("Clones: ticks que ciega el humo a quien rompe uno de cerca").defineInRange("clone_blind_ticks", 40, 0, 72000);
        trickCloneHealth = b.comment("Clones: vida del Doble Falso a nivel 0. Los de humo caen de un golpe").defineInRange("clone_health", 12.0, 1.0, 10000.0);
        trickCloneHealthLevel = b.comment("Clones: vida del Doble Falso por nivel").defineInRange("clone_health_per_level", 0.4, 0.0, 100.0);
        trickCloneAura = b.comment("Clones: aura de mas por cada clon que lanza contigo, en partes de lo que cuesta ese Hatsu").defineInRange("clone_aura", 0.5, 0.0, 10.0);
        trickClonePower = b.comment("Clones: lo que pega el Hatsu entre todos los que lo lanzan, en partes de lo que pega uno solo").defineInRange("clone_power", 1.3, 0.1, 10.0);
        trickFluteTicks = b.comment("Flauta: ticks que aguantan las tres bestias").defineInRange("flute_ticks", 600, 20, 72000);
        trickFluteSpecial = b.comment("Flauta: dano de cada golpe de una bestia que llevas tocando quieto").defineInRange("flute_special", 3.0, 0.0, 1000.0);
        trickFluteBite = b.comment("Flauta: dano de cada mordisco cuando van a su aire").defineInRange("flute_bite", 0.3, 0.0, 1000.0);
        trickFluteHealth = b.comment("Flauta: vida de cada bestia a nivel 0").defineInRange("flute_health", 30.0, 1.0, 10000.0);
        trickFluteHealthLevel = b.comment("Flauta: vida que gana por nivel").defineInRange("flute_health_per_level", 0.5, 0.0, 100.0);
        trickHostTicks = b.comment("Dos en uno: ticks que se aguanta dentro").defineInRange("host_ticks", 600, 20, 72000);
        trickHostShare = b.comment("Dos en uno: parte de cada golpe que se lleva la criatura y no quien va dentro").defineInRange("host_share", 0.5, 0.0, 1.0);
        trickHostPrice = b.comment("Dos en uno: parte de la vida que cuesta que la criatura muera contigo dentro").defineInRange("host_price", 0.15, 0.0, 0.9);
        trickRiteSample = b.comment("Ritual de sangre: ticks que sirve la sangre de quien has herido").defineInRange("rite_sample_ticks", 1200, 20, 72000);
        trickRiteTicks = b.comment("Ritual de sangre: ticks que aguanta el circulo").defineInRange("rite_ticks", 240, 20, 72000);
        trickRiteCut = b.comment("Ritual de sangre: parte de tu vida maxima que te cuesta cada corte").defineInRange("rite_cut", 0.12, 0.01, 0.9);
        trickRitePower = b.comment("Ritual de sangre: dano al otro por perder tu vida entera").defineInRange("rite_power", 60.0, 0.0, 1000.0);
        trickRiteMost = b.comment("Ritual de sangre: lo mas que puede hacer un ritual entero").defineInRange("rite_most", 30.0, 0.0, 1000.0);
        trickRiteBoss = b.comment("Ritual de sangre: parte que le llega a un jefe").defineInRange("rite_boss", 1.0 / 3.0, 0.0, 1.0);
        trickHeartLevel = b.comment("Cinco corazones: nivel minimo de quien tiene un corazon que valga").defineInRange("heart_level", 20, 0, 1000);
        trickHeartHook = b.comment("Cinco corazones: ticks para vencer a quien ya tienes cogido").defineInRange("heart_hook_ticks", 400, 20, 72000);
        trickHeartLife = b.comment("Cinco corazones: parte de la vida con la que te levantas").defineInRange("heart_life", 0.35, 0.01, 1.0);
        trickHeartWait = b.comment("Cinco corazones: ticks hasta que otro corazon puede levantarte").defineInRange("heart_wait_ticks", 6000, 0, 720000);
        trickBladeFood = b.comment("Arma con voluntad: aura que tiene que comer para aceptarte").defineInRange("blade_food", 600, 1, 1000000);
        trickBladeBite = b.comment("Arma con voluntad: vida que te quita en cada golpe mientras no te acepta").defineInRange("blade_bite", 2.0, 0.0, 1000.0);
        trickBladeDrain = b.comment("Arma con voluntad: aura que le come al rival en cada golpe").defineInRange("blade_drain", 8.0, 0.0, 1000.0);
        trickBladeShare = b.comment("Arma con voluntad: parte de lo que come que te da a ti").defineInRange("blade_share", 0.5, 0.0, 1.0);
        trickBladeHunger = b.comment("Arma con voluntad: ticks sin comer hasta que vuelve a morderte").defineInRange("blade_hunger_ticks", 12000, 20, 7200000);
        b.pop();

        b.comment("Las cuatro armas de Nen, con el Shu puesto. Lo que pega cada una y lo deprisa que va es de su ficha (weapon/Arm)").push("arms");
        armBleedShare = b.comment("Guadana: parte de cada corte que se pierde ademas sangrando").defineInRange("bleed_share", 0.3, 0.0, 10.0);
        armBleedSeconds = b.comment("Guadana: segundos en los que se reparte").defineInRange("bleed_seconds", 4, 1, 600);
        armBleedStacks = b.comment("Guadana: cortes que se suman, como mucho").defineInRange("bleed_stacks", 3, 1, 100);
        armGuardWindow = b.comment("Katana: ticks desde que se levanta la guardia en los que para un golpe").defineInRange("guard_ticks", 8, 1, 72000);
        armGuardWait = b.comment("Katana: ticks de espera si se baja sin haber parado nada").defineInRange("guard_wait_ticks", 20, 0, 72000);
        armGuardBoss = b.comment("Katana: parte que entra de un golpe parado, si es de un jefe").defineInRange("guard_boss", 0.4, 0.0, 1.0);
        armCutLasts = b.comment("Katana: ticks que se guarda el corte a distancia despues de parar").defineInRange("cut_lasts_ticks", 60, 1, 72000);
        armCutRange = b.comment("Katana: bloques que avanza ese corte").defineInRange("cut_range", 12.0, 1.0, 128.0);
        armCutPower = b.comment("Katana: lo que pega, en partes de un golpe suyo").defineInRange("cut_power", 1.5, 0.0, 100.0);
        armHookRange = b.comment("Cadena: bloques a los que llega el peso").defineInRange("hook_range", 11.0, 1.0, 128.0);
        armHookDamage = b.comment("Cadena: dano del enganche").defineInRange("hook_damage", 3.0, 0.0, 1000.0);
        armHookPull = b.comment("Cadena: lo fuerte que trae, como mucho").defineInRange("hook_pull", 1.7, 0.0, 10.0);
        armHookWait = b.comment("Cadena: ticks entre dos enganches").defineInRange("hook_wait_ticks", 80, 0, 72000);
        armDisarmWait = b.comment("Cadena: ticks de espera despues de intentar desarmar").defineInRange("disarm_wait_ticks", 240, 0, 72000);
        armDisarmTicks = b.comment("Cadena: ticks que pasa un enemigo sin lo que llevaba en la mano").defineInRange("disarm_ticks", 120, 1, 72000);
        armDisarmWeak = b.comment("Cadena: parte del dano que pierde mientras tanto").defineInRange("disarm_weak", 0.35, 0.0, 1.0);
        armFanFall = b.comment("Abanico: lo mas deprisa que se cae con el abierto, en bloques por tick").defineInRange("fan_fall", 0.14, 0.01, 10.0);
        armFanTurns = b.comment("Abanico: ticks recien abierto en los que devuelve lo que le tiran").defineInRange("fan_turns_ticks", 30, 0, 72000);
        armFanWait = b.comment("Abanico: ticks entre dos rafagas").defineInRange("fan_wait_ticks", 50, 0, 72000);
        armFanRange = b.comment("Abanico: bloques a los que llega la rafaga").defineInRange("fan_range", 6.0, 1.0, 64.0);
        armFanDamage = b.comment("Abanico: dano de una rafaga entera").defineInRange("fan_damage", 3.0, 0.0, 1000.0);
        armFanPush = b.comment("Abanico: lo que empuja una rafaga entera").defineInRange("fan_push", 1.5, 0.0, 10.0);
        armDrillShu = b.comment("Con lo que ensena Nobunaga: cuanto dura el Shu en una de las cuatro, en veces lo normal").defineInRange("drill_shu", 2.0, 1.0, 100.0);
        b.pop();

        b.comment("Los venenos con los que se impregna un arma. Ninguno quita vida").push("venoms");
        venomHits = b.comment("Golpes que dura un frasco").defineInRange("hits", 8, 1, 10000);
        venomSlow = b.comment("Espeso: ticks que frena").defineInRange("slow_ticks", 80, 1, 72000);
        venomBlind = b.comment("Tinta: ticks que ciega").defineInRange("blind_ticks", 60, 1, 72000);
        venomHush = b.comment("Silencio: ticks sin Nen").defineInRange("hush_ticks", 60, 1, 72000);
        venomLeech = b.comment("Sanguijuela: parte del aura maxima que se va en cada golpe").defineInRange("leech", 0.06, 0.0, 1.0);
        venomWait = b.comment("Lento: ticks que tarda en notarse").defineInRange("wait_ticks", 200, 1, 72000);
        venomLate = b.comment("Lento: lo que hace cuando llega, en partes de lo que hacen los otros cuatro").defineInRange("late", 2.0, 0.0, 100.0);
        venomUsedTo = b.comment("Parte que le entra a quien esta hecho a los venenos").defineInRange("used_to", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("Los tres Hatsus que antes eran habilidades natas").push("hatsu_inner");
        pulseTicks = b.comment("Pulso perfecto: ticks que se ven los latidos").defineInRange("pulse_ticks", 240, 20, 72000);
        pulseEvery = b.comment("Pulso perfecto: ticks entre dos latidos").defineInRange("pulse_every_ticks", 40, 10, 400);
        pulseMargin = b.comment("Pulso perfecto: ticks que se perdonan antes y despues de cada uno").defineInRange("pulse_margin_ticks", 3, 0, 20);
        pulseBonus = b.comment("Pulso perfecto: lo que pega de mas el Hatsu que sale en un latido, en partes").defineInRange("pulse_bonus", 0.15, 0.0, 10.0);
        threadReach = b.comment("Hilo de vida: bloques a los que llega").defineInRange("thread_reach", 8.0, 1.0, 64.0);
        threadHeal = b.comment("Hilo de vida: parte de la vida maxima que cura al coser").defineInRange("thread_heal", 0.2, 0.0, 1.0);
        threadTicks = b.comment("Hilo de vida: ticks que siguen atados").defineInRange("thread_ticks", 200, 1, 72000);
        threadLife = b.comment("Hilo de vida: parte de la vida maxima con la que se queda quien iba a morir").defineInRange("thread_life", 0.25, 0.01, 1.0);
        threadSpent = b.comment("Hilo de vida: ticks de recarga si ha sujetado a alguien").defineInRange("thread_spent_ticks", 3600, 0, 720000);
        lordReach = b.comment("Senor del elemento: radio del estallido").defineInRange("lord_reach", 5.0, 0.5, 32.0);
        lordBurst = b.comment("Senor del elemento: dano base del estallido").defineInRange("lord_burst", 6.0, 0.0, 1000.0);
        lordTicks = b.comment("Senor del elemento: ticks que tus Hatsus llevan el elemento").defineInRange("lord_ticks", 240, 1, 72000);
        lordMark = b.comment("Senor del elemento: ticks que pesa la tierra. El rayo para la cuarta parte").defineInRange("lord_mark_ticks", 60, 0, 72000);
        b.pop();

        b.push("mau");
        mauAuraOffense = b.comment("Aura que gasta la ofensiva de cada tipo").defineInRange("aura_offense", 6.0, 0.0, 1000.0);
        mauAuraGap = b.comment("Aura que gasta una de las que abren hueco").defineInRange("aura_gap", 5.0, 0.0, 1000.0);
        mauAuraExplore = b.comment("Aura que gasta la de explorar").defineInRange("aura_explore", 4.0, 0.0, 1000.0);
        mauRestOffense = b.comment("Recarga que deja la ofensiva, en ticks. Es una sola para todas las Maus").defineInRange("rest_offense_ticks", 240, 0, 72000);
        mauRestGap = b.comment("Recarga que deja una de las que abren hueco").defineInRange("rest_gap_ticks", 160, 0, 72000);
        mauRestExplore = b.comment("Recarga que deja la de explorar").defineInRange("rest_explore_ticks", 120, 0, 72000);
        mauFistTicks = b.comment("Puno certero: ticks que dura").defineInRange("fist_ticks", 60, 0, 72000);
        mauFistCrit = b.comment("Puno certero: por cuanto se multiplica cada punetazo").defineInRange("fist_crit", 1.3, 1.0, 5.0);
        mauFistPush = b.comment("Puno certero: lo que empuja de mas").defineInRange("fist_push", 0.6, 0.0, 5.0);
        mauLeapReach = b.comment("Salto sismico: radio al caer").defineInRange("leap_reach", 5.0, 0.0, 32.0);
        mauLeapUp = b.comment("Salto sismico: impulso hacia arriba").defineInRange("leap_up", 0.85, 0.0, 3.0);
        mauLeapPush = b.comment("Salto sismico: lo que aparta").defineInRange("leap_push", 1.1, 0.0, 5.0);
        mauLeapHush = b.comment("Ticks que un jefe se queda con la guardia baja cuando una Mau le corta. Le dura la parte de hatsu.boss_control").defineInRange("leap_hush_ticks", 30, 0, 72000);
        mauBraceTicks = b.comment("Encajar: ticks que espera el golpe").defineInRange("brace_ticks", 30, 0, 72000);
        mauBraceShare = b.comment("Encajar: parte del golpe que entra").defineInRange("brace_share", 0.5, 0.0, 1.0);
        mauBraceOpen = b.comment("Encajar: ticks que quien ha pegado no puede cubrirse ni apartarse").defineInRange("brace_open_ticks", 30, 0, 72000);
        mauGreatRange = b.comment("Gran salto: bloques que se llega, en llano").defineInRange("great_range", 14.0, 1.0, 40.0);
        mauGreatUp = b.comment("Gran salto: impulso hacia arriba, mirando al frente").defineInRange("great_up", 0.62, 0.0, 3.0);
        mauElementRange = b.comment("Tu elemento: alcance").defineInRange("element_range", 24.0, 1.0, 64.0);
        mauElementReach = b.comment("Tu elemento: radio del estallido").defineInRange("element_reach", 4.0, 0.0, 32.0);
        mauElementHit = b.comment("Tu elemento: dano base").defineInRange("element_hit", 3.5, 0.0, 1000.0);
        mauElementMark = b.comment("Lo que pesan la tierra y el agua de una Mau, en ticks. El rayo ata la mitad").defineInRange("element_mark_ticks", 60, 0, 72000);
        mauMantleTicks = b.comment("Manto elemental: ticks que dura").defineInRange("mantle_ticks", 140, 0, 72000);
        mauMantleHit = b.comment("Manto elemental: dano base a quien te pega de cerca").defineInRange("mantle_hit", 0.5, 0.0, 1000.0);
        mauGroundRange = b.comment("Terreno elemental: alcance").defineInRange("ground_range", 18.0, 1.0, 64.0);
        mauGroundReach = b.comment("Terreno elemental: radio").defineInRange("ground_reach", 3.5, 0.0, 32.0);
        mauGroundTicks = b.comment("Terreno elemental: ticks que dura").defineInRange("ground_ticks", 120, 0, 72000);
        mauGroundHit = b.comment("Terreno elemental: dano base cada segundo").defineInRange("ground_hit", 0.25, 0.0, 1000.0);
        mauStrideTicks = b.comment("Paso elemental: ticks que dura").defineInRange("stride_ticks", 200, 0, 72000);
        mauRayRange = b.comment("Rayo: alcance").defineInRange("ray_range", 24.0, 1.0, 64.0);
        mauRayTicks = b.comment("Rayo: ticks que dura").defineInRange("ray_ticks", 40, 0, 72000);
        mauRayHit = b.comment("Rayo: dano base de cada toque, cuatro por segundo").defineInRange("ray_hit", 0.45, 0.0, 1000.0);
        mauGrenadeReach = b.comment("Granada: radio").defineInRange("grenade_reach", 5.0, 0.0, 32.0);
        mauGrenadePush = b.comment("Granada: lo que aparta").defineInRange("grenade_push", 1.3, 0.0, 5.0);
        mauGrenadeHit = b.comment("Granada: dano base").defineInRange("grenade_hit", 0.5, 0.0, 1000.0);
        mauCutRange = b.comment("Disparo de corte: alcance").defineInRange("cut_range", 32.0, 1.0, 64.0);
        mauCutHit = b.comment("Disparo de corte: dano base").defineInRange("cut_hit", 0.5, 0.0, 1000.0);
        mauBeaconMost = b.comment("Baliza: cuantas a la vez").defineInRange("beacon_most", 3, 1, 16);
        mauBeaconTicks = b.comment("Baliza: ticks que dura cada una").defineInRange("beacon_ticks", 1200, 0, 72000);
        mauBeaconReach = b.comment("Baliza: a cuantos bloques ve").defineInRange("beacon_reach", 10.0, 1.0, 64.0);
        mauPistolHit = b.comment("Pistola de Nen: dano base de cada bala").defineInRange("pistol_hit", 0.75, 0.0, 1000.0);
        mauPistolRange = b.comment("Pistola de Nen: alcance").defineInRange("pistol_range", 32.0, 1.0, 64.0);
        mauPistolTicks = b.comment("Pistola de Nen: ticks que se sostiene").defineInRange("pistol_ticks", 240, 1, 72000);
        mauBellRange = b.comment("Campana: alcance").defineInRange("bell_range", 16.0, 1.0, 64.0);
        mauBellTicks = b.comment("Campana: ticks que encierra").defineInRange("bell_ticks", 30, 0, 72000);
        mauSnareRange = b.comment("Cepo: hasta donde se deja").defineInRange("snare_range", 4.0, 1.0, 64.0);
        mauSnareTicks = b.comment("Cepo: ticks que se queda puesto").defineInRange("snare_ticks", 1200, 0, 72000);
        mauSnareHold = b.comment("Cepo: ticks que clava").defineInRange("snare_hold_ticks", 40, 0, 72000);
        mauStepsMost = b.comment("Peldanos: cuantos").defineInRange("steps_most", 5, 1, 64);
        mauStepsTicks = b.comment("Peldanos: ticks para gastarlos").defineInRange("steps_ticks", 200, 0, 72000);
        mauPuppetRange = b.comment("Marioneta: alcance").defineInRange("puppet_range", 12.0, 1.0, 64.0);
        mauPuppetTicks = b.comment("Marioneta: ticks que lo tiene en alto").defineInRange("puppet_ticks", 40, 0, 72000);
        mauPuppetHit = b.comment("Marioneta: dano base del latigazo").defineInRange("puppet_hit", 3.5, 0.0, 1000.0);
        mauPuppetThrow = b.comment("Marioneta: con que fuerza lo lanza").defineInRange("puppet_throw", 1.6, 0.0, 5.0);
        mauNeedleRange = b.comment("Aguja: alcance").defineInRange("needle_range", 12.0, 1.0, 64.0);
        mauNeedleTicks = b.comment("Aguja: ticks que espera su golpe").defineInRange("needle_ticks", 80, 0, 72000);
        mauNeedleReach = b.comment("Aguja: a que distancia busca a otro").defineInRange("needle_reach", 4.0, 0.0, 16.0);
        mauThreadTicks = b.comment("Hilos: ticks que paran lo que te lancen").defineInRange("threads_ticks", 30, 0, 72000);
        mauThreadReach = b.comment("Hilos: a que distancia lo cogen").defineInRange("threads_reach", 3.0, 0.5, 16.0);
        mauHandRange = b.comment("Mano larga: alcance").defineInRange("hand_range", 16.0, 1.0, 64.0);
        mauDominionReach = b.comment("Dominio: radio").defineInRange("dominion_reach", 6.0, 0.0, 32.0);
        mauDominionTicks = b.comment("Dominio: ticks que dura").defineInRange("dominion_ticks", 120, 0, 72000);
        mauDominionHeal = b.comment("Dominio: vida que te da cada uno, cada segundo").defineInRange("dominion_heal", 0.5, 0.0, 100.0);
        mauDominionMost = b.comment("Dominio: por cuantos te cura, como mucho").defineInRange("dominion_most", 5, 0, 64);
        mauEyeRange = b.comment("Ojo suelto: hasta donde llega").defineInRange("eye_range", 24.0, 1.0, 64.0);
        mauEyeTicks = b.comment("Ojo suelto: ticks que miras desde el").defineInRange("eye_ticks", 120, 0, 72000);
        mauEyeReach = b.comment("Ojo suelto: a que distancia del ojo se ve a la gente a traves de la pared").defineInRange("eye_reach", 16.0, 1.0, 64.0);
        mauMarkTicks = b.comment("Marca de vuelta: ticks para volver").defineInRange("mark_ticks", 1200, 0, 72000);
        mauMarkRange = b.comment("Marca de vuelta: desde donde se puede volver").defineInRange("mark_range", 64.0, 1.0, 512.0);
        b.pop();

        b.push("impact");
        impactBlockDamage = b.comment("Permite que los Hatsus de impacto rompan/alteren bloques (anti-griefing si false)")
                .define("block_damage", true);
        impactMaxBlockHardness = b.comment("Dureza maxima de bloque destruible por impacto (respeta obsidiana/bedrock)")
                .defineInRange("max_block_hardness", 5.0, 0.0, 1000.0);
        impactCraterRadius = b.comment("Radio (bloques) de los crateres pequenos de impacto fisico")
                .defineInRange("crater_radius", 2, 0, 16);
        impactExplosionRadius = b.comment("Radio (bloques) de los crateres de las grandes explosiones")
                .defineInRange("explosion_radius", 3, 0, 32);
        impactElementalTerrain = b.comment("Permite efectos elementales en el terreno de los Hatsus del Transmutador")
                .define("elemental_terrain", true);
        b.pop();

        b.push("hatsu");
        hatsuDamageMultiplier = b.comment("Multiplicador global del dano de TODAS las tecnicas Hatsu (mas destructivas)")
                .defineInRange("damage_multiplier", 1.75, 0.1, 100.0);
        hatsuTwoStepWindowTicks = b.comment("Tecnicas de dos toques: ticks para dar el segundo toque (200 = 10s)")
                .defineInRange("two_step_window_ticks", 200, 20, 1200);
        hatsuTwoStepLeash = b.comment("Tecnicas de dos toques: distancia en bloques a la que se suelta el objetivo")
                .defineInRange("two_step_leash", 40.0, 4.0, 128.0);
        hatsuBossControl = b.comment("Parte de lo que dura contra un jefe un Hatsu que lo deja clavado (0 = nada)")
                .defineInRange("boss_control", 0.33, 0.0, 1.0);
        hatsuSilencedGuard = b.comment("Parte de su defensa de aura que conserva quien tiene el Nen cortado por un Hatsu")
                .defineInRange("silenced_guard", 0.5, 0.0, 1.0);
        hatsuAnalyzedBonus = b.comment("Dano extra de los jugadores a quien han leido con Lectura de Aura (0.25 = 25%)")
                .defineInRange("analyzed_bonus", 0.25, 0.0, 10.0);
        b.pop();

        b.comment("Hatsus que hacen cosas: hilos, puas, oro, madera, hierro, niebla y agua").push("hatsu_matter");
        webReach = b.comment("Telarana: bloques a los que llega el hilo").defineInRange("web_reach", 14.0, 0.0, 64.0);
        webTieDamage = b.comment("Telarana: dano al atar a alguien").defineInRange("web_tie_damage", 3.0, 0.0, 1000.0);
        webTie = b.comment("Telarana: ticks que se queda atado, con el hilo o con la trampa. A un jefe, la parte que diga hatsu.boss_control").defineInRange("web_tie_ticks", 50, 0, 1200);
        webCutDamage = b.comment("Telarana: dano del corte sin carga. Hace falta un tercio de la carga para que corte").defineInRange("web_cut_damage", 6.0, 0.0, 1000.0);
        webCutReach = b.comment("Telarana: bloques a los que llega el corte").defineInRange("web_cut_reach", 8.0, 0.0, 64.0);
        webPull = b.comment("Telarana: bloques por tick a los que tira de ti el gancho").defineInRange("web_pull", 1.1, 0.0, 4.0);
        webTraps = b.comment("Telarana: hilos tendidos a la vez. Al tender otro se suelta el mas viejo").defineInRange("web_traps", 3, 0, 32);
        webTrapSeconds = b.comment("Telarana: segundos que aguanta un hilo tendido").defineInRange("web_trap_seconds", 60, 0, 3600);
        thornDamage = b.comment("Espinas: dano de las puas que se ramifican, sin carga").defineInRange("thorn_damage", 7.0, 0.0, 1000.0);
        thornReach = b.comment("Espinas: bloques a los que llegan sin carga").defineInRange("thorn_reach", 7.0, 0.0, 64.0);
        thornReachMore = b.comment("Espinas: bloques de mas a plena carga").defineInRange("thorn_reach_more", 5.0, 0.0, 64.0);
        thornBody = b.comment("Espinas: dano a quien este pegado a ti cuando te salen del cuerpo").defineInRange("thorn_body_damage", 5.0, 0.0, 1000.0);
        thornPrick = b.comment("Espinas: dano a quien te golpee de cerca mientras las llevas").defineInRange("thorn_prick_damage", 2.5, 0.0, 1000.0);
        thornSeconds = b.comment("Espinas: segundos que las llevas puestas").defineInRange("thorn_seconds", 6, 0, 600);
        thornBladeSeconds = b.comment("Espinas: segundos que dura la pua en la mano").defineInRange("thorn_blade_seconds", 45, 0, 3600);
        goldSeconds = b.comment("Oro de arana: segundos que dura lo que haces, sin carga").defineInRange("gold_seconds", 90, 1, 3600);
        goldSecondsMore = b.comment("Oro de arana: segundos de mas a plena carga").defineInRange("gold_seconds_more", 90, 0, 3600);
        goldBlockSeconds = b.comment("Oro de arana: segundos que aguantan los bloques").defineInRange("gold_block_seconds", 40, 1, 3600);
        modelSeconds = b.comment("Maqueta: segundos que aguanta lo construido").defineInRange("model_seconds", 25, 1, 600);
        branchReach = b.comment("Ramas: bloques a los que llegan a por alguien").defineInRange("branch_reach", 12.0, 0.0, 64.0);
        branchDamage = b.comment("Ramas: dano al agarrar, y otra vez al estampar").defineInRange("branch_damage", 5.0, 0.0, 1000.0);
        branchHold = b.comment("Ramas: ticks que lo tienen agarrado antes de estamparlo. Si te pegan mientras, lo sueltan").defineInRange("branch_hold_ticks", 24, 1, 200);
        branchHeight = b.comment("Ramas: bloques que te suben").defineInRange("branch_height", 7, 1, 32);
        branchSeconds = b.comment("Ramas: segundos que te siguen por debajo o te aguantan arriba").defineInRange("branch_seconds", 10, 1, 600);
        mistRadius = b.comment("Campo de niebla: bloques del centro al borde").defineInRange("mist_radius", 10.0, 1.0, 48.0);
        mistSeconds = b.comment("Campo de niebla: segundos que dura").defineInRange("mist_seconds", 10, 1, 600);
        mistSight = b.comment("Campo de niebla: bloques a los que se ve dentro").defineInRange("mist_sight", 3.0, 1.0, 32.0);
        seaRadius = b.comment("Mar abierto: bloques del centro a la orilla").defineInRange("sea_radius", 12, 2, 24);
        seaDepth = b.comment("Mar abierto: bloques de hondo al abrirlo").defineInRange("sea_depth", 2, 1, 8);
        seaMost = b.comment("Mar abierto: bloques de hondo como mucho").defineInRange("sea_most_depth", 5, 1, 8);
        seaSeconds = b.comment("Mar abierto: segundos que dura. Con mas de treinta se ahogan los zombis y se vuelven otra cosa").defineInRange("sea_seconds", 25, 1, 600);
        seaPace = b.comment("Mar abierto: bloques que se cambian por tick al subir y al bajar").defineInRange("sea_pace", 150, 10, 4096);
        seaWaveAura = b.comment("Mar abierto: aura de cada ola o de cada columna").defineInRange("sea_wave_aura", 14.0, 0.0, 10000.0);
        seaRaiseAura = b.comment("Mar abierto: aura de subirlo otro bloque").defineInRange("sea_raise_aura", 24.0, 0.0, 10000.0);
        seaWaveRest = b.comment("Mar abierto: ticks entre una ola y otra mientras dura").defineInRange("sea_wave_rest_ticks", 50, 1, 1200);
        seaWaveDamage = b.comment("Mar abierto: dano de una ola a cada uno").defineInRange("sea_wave_damage", 8.0, 0.0, 1000.0);
        seaWavePush = b.comment("Mar abierto: fuerza con la que arrastra una ola").defineInRange("sea_wave_push", 1.3, 0.0, 10.0);
        seaShark = b.comment("Mar abierto: por cuanto se multiplica dentro el dano de la Marea de la raza del agua").defineInRange("sea_shark", 1.25, 1.0, 10.0);
        ironReach = b.comment("Polvo de hierro: bloques a los que llega").defineInRange("iron_reach", 12.0, 0.0, 64.0);
        ironPress = b.comment("Polvo de hierro: dano de cada uno de los tres apretones").defineInRange("iron_press_damage", 3.5, 0.0, 1000.0);
        ironSpike = b.comment("Polvo de hierro: dano de las puas del suelo, sin carga").defineInRange("iron_spike_damage", 6.0, 0.0, 1000.0);
        ironRadius = b.comment("Polvo de hierro: bloques que ocupan las puas y la arena, del centro al borde").defineInRange("iron_radius", 3.0, 0.0, 32.0);
        ironShieldSeconds = b.comment("Polvo de hierro: segundos que dura el escudo").defineInRange("iron_shield_seconds", 6, 0, 600);
        ironShieldShots = b.comment("Polvo de hierro: cosas lanzadas que para el escudo antes de caerse").defineInRange("iron_shield_shots", 6, 0, 1000);
        ironJail = b.comment("Polvo de hierro: ticks que la arena sujeta. A un jefe, la parte que diga hatsu.boss_control").defineInRange("iron_jail_ticks", 60, 0, 1200);
        b.pop();

        b.comment("Letras de Nen: se trazan con el pincel y se ponen en un arma, en el suelo o en un pergamino").push("letters");
        letterLearn = b.comment("Nota con la que una letra se aprende. Con menos no sale, y se pierde el papel").defineInRange("learn", 60, 1, 100);
        letterPerfect = b.comment("Nota desde la que un pergamino no se gasta").defineInRange("perfect", 95, 1, 100);
        letterCopyPart = b.comment("Parte de tu mejor nota con la que sale una copia").defineInRange("copy_part", 0.9, 0.0, 1.0);
        letterCopyTicks = b.comment("Ticks que se tarda en copiar una de arma o de suelo").defineInRange("copy_ticks", 40, 1, 1200);
        letterCopyScrollTicks = b.comment("Ticks que se tarda en copiar un pergamino").defineInRange("copy_scroll_ticks", 80, 1, 1200);
        letterLeast = b.comment("Parte de su efecto con la nota mas baja que vale. Con un cien, entero").defineInRange("least", 0.4, 0.0, 1.0);
        letterPaper = b.comment("Papeles que gasta una de arma o de suelo").defineInRange("paper", 1, 0, 64);
        letterScrollPaper = b.comment("Papeles que gasta un pergamino").defineInRange("scroll_paper", 3, 0, 64);
        letterAura = b.comment("Aura que cuesta una de arma o de suelo").defineInRange("aura", 25.0, 0.0, 10000.0);
        letterStoreAura = b.comment("Aura que cuesta un pergamino de guardar. El de tecnica cuesta lo que cueste ese Hatsu").defineInRange("store_aura", 40.0, 0.0, 10000.0);
        letterCharges = b.comment("Golpes que aguanta un talisman en el arma").defineInRange("charges", 3, 1, 100);
        letterTalismanRest = b.comment("Ticks entre poner un talisman y poder poner otro").defineInRange("talisman_rest_ticks", 300, 0, 12000);
        letterTrapPower = b.comment("Por cuanto se multiplica en el suelo lo que hace una letra en un golpe").defineInRange("trap_power", 2.0, 0.0, 100.0);
        letterTraps = b.comment("Trampas puestas a la vez por persona. Al poner otra se borra la mas vieja").defineInRange("traps", 3, 1, 32);
        letterTrapSeconds = b.comment("Segundos que aguanta una trampa con un cien").defineInRange("trap_seconds", 600, 1, 86400);
        letterBurst = b.comment("Estallar: dano base de un golpe. Las tres cargas juntas, como una Bola de Nen").defineInRange("burst_damage", 4.5, 0.0, 1000.0);
        letterBurstRadius = b.comment("Estallar: bloques a los que llega a los de alrededor").defineInRange("burst_radius", 2.5, 0.0, 16.0);
        letterBurstSplash = b.comment("Estallar: parte del dano que se llevan los de alrededor").defineInRange("burst_splash", 0.5, 0.0, 1.0);
        letterSlowTicks = b.comment("Frenar: ticks de lentitud de un golpe. A un jefe, la parte que diga hatsu.boss_control").defineInRange("slow_ticks", 60, 0, 1200);
        letterBindTicks = b.comment("Frenar: ticks que la trampa deja clavado. A un jefe, la parte que diga hatsu.boss_control").defineInRange("bind_ticks", 40, 0, 1200);
        letterMarkTicks = b.comment("Marcar: ticks que se le ve a traves de las paredes").defineInRange("mark_ticks", 200, 0, 12000);
        letterMarkFist = b.comment("Marcar: lo que pega de mas tu siguiente punetazo cargado (0.35 = 35%). Con Ko no cuenta").defineInRange("mark_fist", 0.35, 0.0, 10.0);
        letterCutTicks = b.comment("Cortar: ticks sin Nen de un golpe. A un jefe no se le corta").defineInRange("cut_ticks", 50, 0, 1200);
        letterCutAura = b.comment("Cortar: aura que le quita. A un jefe, la parte que diga hatsu.boss_control").defineInRange("cut_aura", 15.0, 0.0, 10000.0);
        letterCutRest = b.comment("Cortar: ticks que pasan hasta que se le puede volver a cortar a la misma persona").defineInRange("cut_rest_ticks", 200, 0, 12000);
        letterScrollRest = b.comment("Pergamino de tecnica: ticks de recarga entre uno y otro, sean los que sean. Si su Hatsu recarga mas, lo que tarde el").defineInRange("scroll_rest_ticks", 600, 0, 72000);
        b.pop();

        b.push("mentor");
        mentorBaseMaxHealth = b.comment("Vida base de un mentor (antes de sumar por rango)")
                .defineInRange("base_max_health", 100.0, 1.0, 10000.0);
        mentorMaxHealthPerRank = b.comment("Vida extra por rango del mentor (PRINCIPIANTE 0, AVANZADO 1, MAESTRO 2)")
                .defineInRange("max_health_per_rank", 80.0, 0.0, 10000.0);
        mentorBaseAttackDamage = b.comment("Dano de ataque base de un mentor (antes de sumar por rango)")
                .defineInRange("base_attack_damage", 12.0, 0.0, 10000.0);
        mentorAttackPerRank = b.comment("Dano de ataque extra por rango del mentor")
                .defineInRange("attack_per_rank", 6.0, 0.0, 10000.0);
        mentorBaseMovementSpeed = b.comment("Velocidad de movimiento base de un mentor (vanilla ~0.25)")
                .defineInRange("base_movement_speed", 0.3, 0.0, 2.0);
        mentorSpeedPerRank = b.comment("Velocidad de movimiento extra por rango del mentor")
                .defineInRange("speed_per_rank", 0.02, 0.0, 1.0);
        mentorHealthPerPlayerLevel = b.comment("Vida extra del mentor por nivel de Cazador del jugador que lo enfrenta")
                .defineInRange("health_per_player_level", 5.0, 0.0, 1000.0);
        mentorAttackPerPlayerLevel = b.comment("Dano extra del mentor por nivel de Cazador del jugador")
                .defineInRange("attack_per_player_level", 0.5, 0.0, 1000.0);
        mentorSpeedPerPlayerLevel = b.comment("Velocidad extra del mentor por nivel de Cazador del jugador")
                .defineInRange("speed_per_player_level", 0.001, 0.0, 1.0);
        mentorHatsuIntervalTicks = b.comment("Cada cuantos ticks un mentor en combate desata una Hatsu (60 = 3s)")
                .defineInRange("hatsu_interval_ticks", 60, 10, 72000);
        mentorHatsuDamageFactor = b.comment("Dano de la Hatsu del mentor como factor de su dano de ataque")
                .defineInRange("hatsu_damage_factor", 1.5, 0.0, 100.0);
        mentorHatsuRadius = b.comment("Radio (bloques) del area afectada por la Hatsu del mentor")
                .defineInRange("hatsu_radius", 6, 1, 64);
        xpMentorMultiplier = b.comment("Multiplicador de XP de cazador al vencer a un jefe (escala ademas con su rango)")
                .defineInRange("xp_multiplier", 40.0, 1.0, 100000.0);
        b.pop();

        b.comment("Sparring: duelo no letal con un mentor (se pide al hablar con el). Nadie muere; gana quien deje KO al otro")
                .push("spar");
        sparKoHealthFraction = b.comment("Fraccion de vida maxima a la que un combatiente queda KO (0-1)")
                .defineInRange("ko_health_fraction", 0.15, 0.01, 0.9);
        sparWinXp = b.comment("XP de Cazador base por ganar el sparring (escala con el rango del mentor)")
                .defineInRange("win_xp", 40, 0, 1000000);
        sparXpPerSecond = b.comment("XP de Cazador por segundo aguantado en el sparring (resistencia)")
                .defineInRange("xp_per_second", 1, 0, 100000);
        sparMaxEnduranceXp = b.comment("Tope de XP de resistencia por sparring")
                .defineInRange("max_endurance_xp", 60, 0, 1000000);
        sparMaxRangeBlocks = b.comment("Distancia (bloques) a la que el sparring se cancela si te alejas")
                .defineInRange("max_range_blocks", 24.0, 4.0, 256.0);
        sparMaxDurationTicks = b.comment("Duracion maxima del sparring en ticks antes de terminar por tiempo (6000 = 5min)")
                .defineInRange("max_duration_ticks", 6000, 100, 72000);
        sparCooldownTicks = b.comment("Cooldown entre sparrings en ticks tras terminar uno (1200 = 1 min)")
                .defineInRange("cooldown_ticks", 1200, 0, 72000);
        b.pop();

        b.comment("La maestria de cada Hatsu, de 0 a 5 segun las veces que se usa").push("hatsu_mastery");
        masteryUses = ints(b, "uses", "Usos para llegar a cada nivel", 1, 1000000, 40, 120, 300, 700, 1500);
        masteryDamage = b.comment("Dano de mas por cada nivel").defineInRange("damage_per_level", 0.03, 0.0, 1.0);
        masteryCost = b.comment("Aura de menos por cada nivel").defineInRange("cost_per_level", 0.04, 0.0, 0.2);
        masteryCooldown = b.comment("Recarga de menos por cada nivel").defineInRange("cooldown_per_level", 0.06, 0.0, 0.2);
        masteryReach = b.comment("A nivel 3: cuanto mas lejos llega y cuanto mas duran las mejoras que te pone").defineInRange("reach", 0.25, 0.0, 2.0);
        masteryFree = b.comment("A nivel 5: segundos entre una vez que sale sin gastar aura y la siguiente. 0 = nunca").defineInRange("free_seconds", 60, 0, 3600);
        b.pop();

        b.comment("Abrir y parar guardias (nen/guard/Guard): cambiar de postura justo antes del golpe").push("guard");
        guardWindow = b.comment("Parada: ticks de antes del golpe en los que vale haber cambiado a una postura que cubra mas").defineInRange("window_ticks", 6, 0, 100);
        guardPing = b.comment("Ticks de margen de mas, como mucho, segun lo que tarde la conexion (1 por cada 50 ms)").defineInRange("ping_ticks", 3, 0, 20);
        guardShare = b.comment("Parte del golpe que entra al pararlo con Ken o Ryu").defineInRange("share", 0.5, 0.0, 1.0);
        guardTenShare = b.comment("Y al pararlo con Ten, que no abre a nadie").defineInRange("ten_share", 0.75, 0.0, 1.0);
        guardAura = b.comment("Aura que vuelve al parar, en partes de la maxima").defineInRange("aura", 0.05, 0.0, 1.0);
        guardRest = b.comment("Ticks que pasan hasta poder volver a parar si has cambiado a destiempo").defineInRange("rest_ticks", 20, 0, 1200);
        guardAgain = b.comment("Lo mismo si la has parado").defineInRange("again_ticks", 10, 0, 1200);
        guardOpenTicks = b.comment("Quien se queda abierto: ticks que dura").defineInRange("open_ticks", 30, 0, 1200);
        guardOpenRest = b.comment("Ticks de despues en los que no se le puede volver a abrir").defineInRange("open_rest_ticks", 60, 0, 1200);
        guardOpenGrade = b.comment("Niveles de Al descubierto mientras lo esta: cada uno es un 15% de dano de mas").defineInRange("open", 2, 1, 3);
        guardKoFrom = b.comment("Ko que parte un Ken: desde que tick, contando desde que lo cargas").defineInRange("ko_from", 8, 0, 1200);
        guardKoTo = b.comment("Y hasta cual").defineInRange("ko_to", 40, 0, 1200);
        guardKoBack = b.comment("Parte de lo que costo el Ko que vuelve al partir un Ken").defineInRange("ko_back", 0.5, 0.0, 1.0);
        guardPvpResistance = b.comment("Entre personas: lo que cuenta la Resistencia que pase de 50, o que no llegue (0.33 = un tercio)").defineInRange("pvp_resistance", 0.33, 0.0, 1.0);
        guardPvpCharge = b.comment("Entre personas: parte de lo que suma cargar un Hatsu").defineInRange("pvp_charge", 0.5, 0.0, 1.0);
        guardFeint = b.comment("Un rival que para y no para nada se queda vendido estos ticks").defineInRange("feint_ticks", 30, 0, 1200);
        b.pop();

        b.comment("La maestria de cada postura y tecnica de aura (nen/technique/Mastery): suelta, firme y dominada. Se pierde al renacer").push("stance_mastery");
        craftUses = ints(b, "uses", "Usos buenos para cada grado de Ten, Ren, Ken y Ryu", 1, 1000000, 20, 60, 150);
        craftUsesRare = ints(b, "uses_rare", "Lo mismo de Ko, Zetsu, Gyo, En e In, que salen menos", 1, 1000000, 8, 25, 60);
        craftEach = b.comment("Veces que cuenta cada rival, por tecnica y por pelea").defineInRange("per_rival", 3, 1, 1000);
        craftLess = b.comment("Suelta: aura de menos que gasta (Ren, Ken, Ryu, En, Ko)").defineInRange("less", 0.10, 0.0, 1.0);
        craftRegen = b.comment("Suelta en Ten y en Zetsu: aura de mas que recuperas").defineInRange("regen", 0.10, 0.0, 10.0);
        craftSooner = b.comment("Firme: recarga de menos (Ren, Ko, In)").defineInRange("sooner", 0.15, 0.0, 1.0);
        craftRest = b.comment("Firme en Ten, Ken y Ryu: ticks hasta poder volver a parar si fue a destiempo").defineInRange("rest_ticks", 15, 0, 1200);
        craftWindow = b.comment("Dominada en Ten, Ken, Ryu y Zetsu: ticks de margen para parar").defineInRange("window_ticks", 8, 0, 100);
        craftKoTo = b.comment("Dominado el Ko: hasta que tick parte un Ken").defineInRange("ko_to", 50, 0, 1200);
        craftGyo = b.comment("Gyo suelto y firme: ticks de recarga que se quitan con cada grado").defineInRange("gyo_ticks", 20, 0, 1200);
        craftTimely = b.comment("Gyo dominado: ticks de margen tras la punzada").defineInRange("timely_ticks", 24, 0, 1200);
        craftEnRegen = b.comment("En firme: parte del aura que recuperas mientras percibes").defineInRange("en_regen", 0.5, 0.0, 1.0);
        craftReach = b.comment("En dominado: radio de mas").defineInRange("en_reach", 0.10, 0.0, 10.0);
        craftInCost = b.comment("In suelto: aura de mas que cuesta esconder un Hatsu").defineInRange("in_cost", 0.25, 0.0, 10.0);
        craftInOpen = b.comment("In dominado: ticks que quedas abierto si te descubren").defineInRange("in_open_ticks", 20, 0, 1200);
        b.pop();

        b.comment("Como pelean los instructores y los rivales del Coliseo que saben pelear (foe/Schools)").push("rivals");
        rivalKen = b.comment("Parte del dano que paran mientras se cubren en Ken").defineInRange("ken", 0.6, 0.0, 1.0);
        rivalMost = b.comment("Lo que quita como mucho uno de sus golpes o Hatsus, en partes de tu vida maxima").defineInRange("most", 0.2, 0.01, 1.0);
        rivalPace = b.comment("Cada cuanto lanzan un Hatsu, respecto a mentor.hatsu_interval: avisan de todos, y mientras tanto no pegan").defineInRange("hatsu_pace", 2.0, 0.1, 100.0);
        rivalFrom = b.comment("Un duelo con un instructor pide lo que el Coliseo a tu nivel: su vida y su golpe son los de un piso, y a este nivel es el primero").defineInRange("from_level", 12, 0, 1000);
        rivalStep = b.comment("Y a partir de ahi, cuantos de los primeros pisos cuenta cada nivel").defineInRange("per_level", 0.7, 0.0, 100.0);
        rivalAngry = b.comment("Vida de un instructor enfadado, respecto a la que tendria en un duelo").defineInRange("angry_health", 0.7, 0.01, 100.0);
        rivalOwn = b.comment("Enfadado, cuanto cuenta lo que tiene cada uno de especial en vida y en golpe: 0 nada, 1 todo").defineInRange("own", 0.4, 0.0, 1.0);
        rivalWindup = b.comment("Ticks que avisan antes de soltar un Hatsu de los corrientes").defineInRange("windup_ticks", 24, 1, 1200);
        rivalKoRest = b.comment("Ticks entre un Ko y otro de un luchador que no usa Hatsus").defineInRange("ko_rest_ticks", 240, 1, 72000);
        b.pop();

        b.comment("Coliseo del Cielo: combates por pisos contra retadores. Ganar sube de piso y paga Jenny")
                .push("arena");
        arenaMaxFloor = b.comment("Piso maximo del Coliseo (canon: 251)")
                .defineInRange("max_floor", 251, 1, 1000);
        arenaTier2Floor = b.comment("Piso a partir del cual aparecen retadores de rango Avanzado")
                .defineInRange("tier2_floor", 10, 1, 1000);
        arenaNenFloor = b.comment("Piso de Nen: a partir de aqui los retadores son Maestros que usan "
                + "Hatsu y se exige ser Cazador para competir (canon: 200)")
                .defineInRange("nen_floor", 200, 1, 1000);
        arenaHpBase = b.comment("Vida de un rival del Coliseo respecto a la de un duelo de entrenamiento")
                .defineInRange("hp_base", 3.4, 0.1, 100.0);
        arenaDmgBase = b.comment("Golpe de un rival del Coliseo respecto al de un duelo de entrenamiento")
                .defineInRange("dmg_base", 0.3, 0.0, 100.0);
        arenaKnockback = b.comment("Cuanto aguanta los empujones un rival del Coliseo (0-1). Sin esto, con la espada no llega ni a acercarse")
                .defineInRange("knockback_resist", 0.7, 0.0, 1.0);
        arenaPatience = b.comment("Ticks sin acertar un golpe tras los que un rival del Coliseo aguanta los empujones y entra").defineInRange("patience_ticks", 50, 1, 72000);
        arenaHpPerFloor = b.comment("Multiplicador extra de vida del retador por piso (0.04 = +4%/piso)")
                .defineInRange("hp_per_floor", 0.04, 0.0, 1.0);
        arenaDmgPerFloor = b.comment("Multiplicador extra de dano del retador por piso (0.02 = +2%/piso)")
                .defineInRange("dmg_per_floor", 0.02, 0.0, 1.0);
        arenaLateFrom = b.comment("Piso desde el que cada piso suma menos: hasta ahi sube deprisa y despues, despacio").defineInRange("late_from", 20, 1, 1000);
        arenaLate = b.comment("Lo que suma cada piso a partir de ese, en partes de lo que suma uno de los primeros").defineInRange("late", 0.15, 0.0, 1.0);
        arenaKenFloor = b.comment("Piso desde el que los rivales se cubren").defineInRange("ken_floor", 30, 1, 1000);
        arenaKoFloor = b.comment("Piso desde el que dan un Ko").defineInRange("ko_floor", 100, 1, 1000);
        arenaJennyBase = b.comment("Jenny base por ganar un combate de arena")
                .defineInRange("jenny_base", 50, 0, 1000000);
        arenaJennyPerFloor = b.comment("Jenny adicional por piso alcanzado")
                .defineInRange("jenny_per_floor", 25, 0, 1000000);
        arenaXpBase = b.comment("XP de Cazador base por ganar un combate de arena")
                .defineInRange("xp_base", 20, 0, 1000000);
        arenaXpPerFloor = b.comment("XP de Cazador adicional por piso alcanzado")
                .defineInRange("xp_per_floor", 1, 0, 1000000);
        arenaCooldownTicks = b.comment("Cooldown entre combates de arena en ticks (200 = 10s)")
                .defineInRange("cooldown_ticks", 200, 0, 72000);
        arenaDistance = b.comment("A cuantos bloques del punto de aparicion se levanta el Coliseo. Solo cuenta antes de que exista")
                .defineInRange("distance", 1200, 200, 20000);
        arenaTripSeconds = b.comment("Segundos entre un viaje rapido al Coliseo y otro")
                .defineInRange("trip_seconds", 1200, 0, 86400);
        arenaTripPerWin = b.comment("Segundos de esa espera que quita cada victoria seguida")
                .defineInRange("trip_seconds_per_win", 300, 0, 86400);
        arenaLoserHealth = b.comment("Parte de la vida con la que se sale tras perder un combate")
                .defineInRange("loser_health", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("A que ritmo se juega (tambien: Mods > Hunter x Hunter – Nen Reborn > Configuracion, o /hxh ritmo)").push("pace");
        pace = b.comment("LENTO: 0,7 de experiencia y pruebas mas largas. NORMAL. RAPIDO: 1,6 de experiencia y pruebas a la mitad")
                .defineEnum("speed", Pace.NORMAL);
        b.pop();

        b.comment("Las pruebas de estrella: lo que piden la segunda y la tercera ademas de experiencia").push("star_trials");
        starTrials = b.comment("Con false, las estrellas solo piden experiencia").define("enabled", true);
        trialYield = b.comment("Por cada esta parte de experiencia que sobre, se perdona una de las cosas que falten (el clan, nunca). 0 = no se perdona nada")
                .defineInRange("yield", 0.25, 0.0, 100.0);
        trialSpecies2 = b.comment("Segunda estrella: especies distintas que hay que cazar").defineInRange("species_two", 5, 1, 1000);
        trialUses2 = b.comment("Segunda estrella: usos en combate de cada tecnica del instructor").defineInRange("uses_two", 40, 1, 100000);
        trialFloor2 = b.comment("Segunda estrella: piso del Coliseo").defineInRange("floor_two", 5, 1, 1000);
        trialTricks = b.comment("Tercera estrella: trucos que hay que aprender de Mauro").defineInRange("tricks_three", 4, 1, 8);
        trialSpecies3 = b.comment("Tercera estrella: especies distintas que hay que cazar").defineInRange("species_three", 10, 1, 1000);
        trialUses3 = b.comment("Tercera estrella: usos en combate de cada tecnica del instructor").defineInRange("uses_three", 80, 1, 100000);
        trialFloor3 = b.comment("Tercera estrella: piso del Coliseo").defineInRange("floor_three", 15, 1, 1000);
        trialHardLevel = b.comment("Segunda vida: nivel minimo de la presa que hay que cazar").defineInRange("again_prey_level", 25, 1, 1000);
        trialFloorAgain = b.comment("Segunda vida: piso del Coliseo").defineInRange("again_floor", 20, 1, 1000);
        b.pop();

        b.push("combat");
        npcNenPowerMax = b.comment("Potencia maxima de las tecnicas de los NPC con Nen: cuanto duran y cuanto frenan o protegen")
                .defineInRange("npc_nen_power_max", 1, 0, 4);
        combatDamageNoNen = b.comment("Multiplicador de dano a objetivo sin Nen")
                .defineInRange("damage_no_nen", 2.5, 0.0, 100.0);
        combatDamageTen = b.comment("Multiplicador de dano a objetivo con Ten o Ren activo")
                .defineInRange("damage_ten", 1.5, 0.0, 100.0);
        combatDamageKen = b.comment("Multiplicador de dano a objetivo con Ken activo (Ryu queda entre este y el de Ten)")
                .defineInRange("damage_ken", 1.0, 0.0, 100.0);
        combatDamageAuraOnly = b.comment("Multiplicador de dano a objetivo con aura activa sin tecnica")
                .defineInRange("damage_aura_only", 1.8, 0.0, 100.0);
        tenResistPrincipiante = b.comment("Resistencia TEN tier Principiante (0-1)")
                .defineInRange("ten_resist_principiante", 0.30, 0.0, 1.0);
        tenResistAvanzado = b.comment("Resistencia TEN tier Avanzado (0-1)")
                .defineInRange("ten_resist_avanzado", 0.55, 0.0, 1.0);
        tenResistExperto = b.comment("Resistencia TEN tier Experto (0-1)")
                .defineInRange("ten_resist_experto", 0.75, 0.0, 1.0);
        tenResistElite = b.comment("Resistencia TEN tier Elite (0-1)")
                .defineInRange("ten_resist_elite", 0.90, 0.0, 1.0);
        kenResistPrincipiante = b.comment("Resistencia KEN tier Principiante (0-1)")
                .defineInRange("ken_resist_principiante", 0.50, 0.0, 1.0);
        kenResistAvanzado = b.comment("Resistencia KEN tier Avanzado (0-1)")
                .defineInRange("ken_resist_avanzado", 0.75, 0.0, 1.0);
        kenResistExperto = b.comment("Resistencia KEN tier Experto (0-1)")
                .defineInRange("ken_resist_experto", 0.90, 0.0, 1.0);
        kenResistElite = b.comment("Resistencia KEN tier Elite (0-1)")
                .defineInRange("ken_resist_elite", 0.97, 0.0, 1.0);
        b.pop();

        b.push("collapse");
        collapseWeaknessDuration = b.comment("Duracion de Weakness III en ticks (30s = 600)")
                .defineInRange("weakness_duration", 600, 0, 72000);
        collapseSlownessDuration = b.comment("Duracion de Slowness II en ticks")
                .defineInRange("slowness_duration", 600, 0, 72000);
        collapseLockoutDuration = b.comment("Bloqueo de activacion de Nen en ticks (45s = 900)")
                .defineInRange("lockout_duration", 900, 0, 72000);
        b.pop();

        b.push("imbue");
        imbueAuraCost = b.comment("Coste de aura al impregnar un item")
                .defineInRange("aura_cost", 15.0, 0.0, 1000.0);
        imbueDurationTicks = b.comment("Duracion del aura en el item en ticks (10s = 200)")
                .defineInRange("duration_ticks", 200, 0, 72000);
        imbueRenewTicks = b.comment("Ticks que tienen que quedarle como mucho para poder renovarla: con mas, el clic hace lo de siempre")
                .defineInRange("renew_ticks", 60, 0, 72000);
        imbuePosthumousMinutes = b.comment("Minutos reales que el item mantiene el aura tras la muerte")
                .defineInRange("posthumous_minutes", 10, 0, 1440);
        channelingFactorImbued = b.comment("Factor de canalización Ko con arma vanilla imbuida (mano vacía = 1.0)")
                .defineInRange("channeling_factor_imbued", 0.7, 0.0, 1.0);
        channelingFactorVanilla = b.comment("Factor de canalización Ko con arma vanilla sin imbue (casi nulo)")
                .defineInRange("channeling_factor_vanilla", 0.25, 0.0, 1.0);
        b.pop();

        b.push("presence");
        presenceRangeBlocks = b.comment("Radio (bloques) de la presencia abrumadora del Ren")
                .defineInRange("range_blocks", 20, 0, 256);
        presenceLevelDifferenceThreshold = b.comment("Diferencia de nivel para sentir la presencia")
                .defineInRange("level_difference_threshold", 30, 0, 1000);
        b.pop();

        b.push("transfer");
        auraTransferPerSecond = b.comment("Aura transferida por segundo entre jugadores")
                .defineInRange("per_second", 10.0, 0.0, 1000.0);
        auraTransferFloor = b.comment("El emisor no puede bajar de este valor al transferir")
                .defineInRange("floor", 20.0, 0.0, 1000.0);
        b.pop();

        b.push("exam");
        examQuizQuestions = b.defineInRange("quiz_questions", 10, 1, 50);
        examQuizMinCorrect = b.defineInRange("quiz_min_correct", 7, 1, 50);
        examQuizSecondsPerQuestion = b.defineInRange("quiz_seconds_per_question", 60, 5, 600);
        examRetryMinutes = b.defineInRange("retry_minutes", 10, 0, 1440);
        examKitArmor = b.comment("Lo que se aconseja llevar al Examen. Quince de armadura es el hierro entero.").defineInRange("kit_armor", 15, 0, 30);
        examKitFood = b.defineInRange("kit_food", 8, 0, 64);
        examKitIron = b.comment("Lingotes para un automata, que no come: se repara con ellos.").defineInRange("kit_iron", 16, 0, 64);
        examKitGolden = b.comment("Manzanas doradas que se aconsejan a quien no llega a kit_strong_armor.").defineInRange("kit_golden_apples", 3, 0, 64);
        examKitStrongArmor = b.comment("Con esta armadura no hacen falta ni manzanas ni escudo, y es la que se le aconseja a un automata. Veinte es el diamante entero.").defineInRange("kit_strong_armor", 20, 0, 30);
        examArenaSurviveSeconds = b.defineInRange("arena_survive_seconds", 180, 10, 3600);
        examCraftingSeconds = b.defineInRange("crafting_seconds", 300, 10, 3600);
        examFinalDuelSeconds = b.comment("Duracion maxima del duelo final contra Netero (resistir = aprobar)")
                .defineInRange("final_duel_seconds", 90, 10, 3600);
        b.comment("Arena de Resistencia: nº de oleadas y stats de los aspirantes (escala por oleada).",
                        "Se aprueba con hierro entero, escudo y manzanas doradas, o con diamante. Lo mide ExamCheck: mirar sus lineas EXAMEN al tocar algo.")
                .push("arena");
        examArenaWaves = b.defineInRange("waves", 4, 1, 10);
        examArenaBaseMobsPerWave = b.comment("Enemigos por oleada = base + nº de oleada (oleada 1 = base+1).")
                .defineInRange("base_mobs_per_wave", 1, 0, 20);
        examWaveRestSeconds = b.comment("Segundos de descanso entre una oleada y la siguiente.").defineInRange("wave_rest_seconds", 10, 1, 60);
        examMobBaseHealth = b.defineInRange("mob_base_health", 14.0, 1.0, 200.0);
        examMobHealthPerWave = b.defineInRange("mob_health_per_wave", 4.0, 0.0, 100.0);
        examMobBaseAttack = b.defineInRange("mob_base_attack", 2.5, 0.0, 100.0);
        examMobAttackPerWave = b.defineInRange("mob_attack_per_wave", 0.6, 0.0, 50.0);
        b.pop();
        b.pop();

        b.push("xp");
        xpKillNoNen = b.defineInRange("kill_no_nen", 1, 0, 100000);
        xpKillNen = b.defineInRange("kill_nen", 3, 0, 100000);
        xpKillRen = b.defineInRange("kill_ren", 5, 0, 100000);
        xpDungeon = b.defineInRange("dungeon", 50, 0, 100000);
        xpPvpWin = b.defineInRange("pvp_win", 20, 0, 100000);
        xpAbsorbOrb = b.defineInRange("absorb_orb", 8, 0, 100000);
        xpHatsuUse = b.defineInRange("hatsu_use", 2, 0, 100000);
        b.pop();

        b.comment("Recompensas y umbrales del sistema de misiones (t = tier de rango sobre Cazador)")
                .push("missions");
        missionXpBase = b.comment("XP de cazador base por mision normal completada").defineInRange("xp_base", 50, 0, 100000);
        missionXpPerTier = b.comment("XP extra por tier de rango").defineInRange("xp_per_tier", 75, 0, 100000);
        missionRepBase = b.comment("Reputacion Asociacion base por mision normal").defineInRange("rep_base", 10, 0, 100000);
        missionRepPerTier = b.defineInRange("rep_per_tier", 5, 0, 100000);
        missionJennyBase = b.comment("Jenny base por mision normal").defineInRange("jenny_base", 500, 0, 1000000);
        missionJennyPerTier = b.defineInRange("jenny_per_tier", 750, 0, 1000000);
        missionGoldBase = b.comment("Lingotes de oro de recompensa (base)").defineInRange("gold_base", 3, 0, 64);
        missionGoldPerTier = b.defineInRange("gold_per_tier", 2, 0, 64);
        missionBonusItemsBase = b.comment("Items extra hierro/diamante (base)").defineInRange("bonus_items_base", 1, 0, 64);
        missionBonusItemsPerTier = b.defineInRange("bonus_items_per_tier", 1, 0, 64);
        missionJennyItemBase = b.comment("Monedas Jenny (item) de recompensa (base)").defineInRange("jenny_item_base", 5, 0, 64);
        missionJennyItemPerTier = b.defineInRange("jenny_item_per_tier", 5, 0, 64);
        missionEliteXpBase = b.comment("XP base por mision de elite").defineInRange("elite_xp_base", 300, 0, 100000);
        missionEliteXpPerTier = b.defineInRange("elite_xp_per_tier", 150, 0, 100000);
        missionEliteRepBase = b.defineInRange("elite_rep_base", 25, 0, 100000);
        missionEliteRepPerTier = b.defineInRange("elite_rep_per_tier", 10, 0, 100000);
        missionEliteJennyBase = b.defineInRange("elite_jenny_base", 2000, 0, 1000000);
        missionEliteJennyPerTier = b.defineInRange("elite_jenny_per_tier", 1500, 0, 1000000);
        missionFragmentsPerStar = b.comment("Fragmentos de estrella para ganar una estrella de Cazador").defineInRange("fragments_per_star", 5, 1, 100);
        missionStarBonus = b.comment("XP extra al reunir una estrella: parte de lo que separa tu rango del siguiente")
                .defineInRange("star_bonus", 0.25, 0.0, 10.0);
        missionStarBonusTrials = b.comment("Lo mismo, cuando la siguiente estrella tiene prueba")
                .defineInRange("star_bonus_trials", 0.10, 0.0, 10.0);
        missionStarBonusXp = b.comment("Tope de la XP extra al reunir una estrella").defineInRange("star_bonus_xp", 2000, 0, 100000);
        missionRestSeconds = b.comment("Lo que tarda en volver a salir un encargo de los que se hacen sin pelear (entrega y exploracion)")
                .defineInRange("rest_seconds", 600, 0, 72000);
        missionEliteRepRequirement = b.comment("Rep. Asociacion minima para misiones de elite").defineInRange("elite_rep_requirement", 100, 0, 100000);
        missionEliteRepRequirementHigh = b.comment("Rep. Asociacion para el objetivo de elite mas duro (guardia_real)").defineInRange("elite_rep_requirement_high", 200, 0, 100000);
        missionEliteChanceOneIn = b.comment("Probabilidad (1 entre N) de mision de elite al pedir una aleatoria").defineInRange("elite_chance_one_in", 10, 1, 1000);
        mafiaRepThresholdMid = b.comment("Rep. Mafia para objetivos de mafia intermedios").defineInRange("mafia_rep_threshold_mid", 100, 0, 100000);
        mafiaRepThresholdHigh = b.comment("Rep. Mafia para los objetivos de mafia mas duros").defineInRange("mafia_rep_threshold_high", 150, 0, 100000);
        mafiaGoldBase = b.defineInRange("mafia_gold_base", 8, 0, 64);
        mafiaGoldPerBonus = b.defineInRange("mafia_gold_per_bonus", 4, 0, 64);
        mafiaRepReward = b.defineInRange("mafia_rep_reward", 15, 0, 100000);
        mafiaRepRewardPerBonus = b.defineInRange("mafia_rep_reward_per_bonus", 5, 0, 100000);
        mafiaJennyBase = b.defineInRange("mafia_jenny_base", 800, 0, 1000000);
        mafiaJennyPerBonus = b.defineInRange("mafia_jenny_per_bonus", 600, 0, 1000000);
        mafiaJennyItemBase = b.defineInRange("mafia_jenny_item_base", 8, 0, 64);
        mafiaJennyItemPerBonus = b.defineInRange("mafia_jenny_item_per_bonus", 4, 0, 64);
        b.pop();

        b.comment("Umbrales de reputacion: comportamiento de NPCs y rango social del jugador")
                .push("reputation");
        repAssocNoAggroExp = b.comment("Rep. Asociacion para que cazadores experimentados no ataquen").defineInRange("assoc_no_aggro_exp", 50, 0, 100000);
        repAssocNoAggroElite = b.comment("Rep. Asociacion para que cazadores elite no ataquen").defineInRange("assoc_no_aggro_elite", 100, 0, 100000);
        repMafiaIgnoreBasic = b.comment("Rep. Mafia para que matones/armados ignoren al jugador").defineInRange("mafia_ignore_basic", 0, -100000, 100000);
        repMafiaIgnoreGuards = b.comment("Rep. Mafia para que los guardias de la mafia ignoren al jugador").defineInRange("mafia_ignore_guards", 100, -100000, 100000);
        repMafiaMissionsUnlock = b.comment("Rep. Mafia para que el Jefe Mafioso ofrezca trabajos en vez de atacar").defineInRange("mafia_missions_unlock", 50, -100000, 100000);
        repStandingRecognized = b.comment("Rep. Asociacion para el rango social 'Reconocido'").defineInRange("standing_recognized", 25, 0, 100000);
        repStandingRespected = b.comment("Rep. Asociacion para el rango social 'Respetado'").defineInRange("standing_respected", 75, 0, 100000);
        repStandingLegend = b.comment("Rep. Asociacion para el rango social 'Leyenda'").defineInRange("standing_legend", 150, 0, 100000);
        b.pop();

        b.comment("Aparicion de NPCs: gate por rango del jugador cercano, modulado por reputacion")
                .push("spawn");
        spawnCheckRadius = b.comment("Radio (bloques) para buscar un jugador valido al decidir un spawn de NPC").defineInRange("check_radius", 96, 16, 256);
        spawnHomeRadius = b.comment("Ningun enemigo aparece a menos de estos bloques de la cama de alguien conectado. 0 = da igual").defineInRange("home_radius", 24, 0, 128);
        spawnClanRadius = b.comment("Ni a menos de estos bloques del Estandarte de un clan. 0 = da igual").defineInRange("clan_radius", 64, 0, 256);
        spawnNotoriousThreshold = b.comment("Rep. Asociacion <= este valor: los criminales con Nen te buscan (spawnean a un tier por debajo de tu rango)").defineInRange("notorious_threshold", -50, -100000, 100000);
        spawnRespectedThreshold = b.comment("Rep. Asociacion >= este valor: los criminales con Nen te evitan (exigen un tier mas de tu rango)").defineInRange("respected_threshold", 75, 0, 100000);
        spawnStreetFade = doubles(b, "street_fade", "Parte de los Matones, Mafiosos armados y Guardias que dejan de salir sueltos cuando el jugador tiene 1, 2 y 3 estrellas o mas (1 = todos)", 0.25, 0.5, 0.75);
        spawnMafiaAllyThreshold = b.comment("Rep. Mafia >= este valor: los mafiosos no aparecen cerca de ti (territorio aliado)").defineInRange("mafia_ally_threshold", 100, 0, 100000);
        b.pop();

        b.comment("Escalado de combate por nivel de Cazador. Se aplica ENCIMA de los valores base "
                + "existentes (dano vanilla, tier de Ko/Ten/Ken); no los reemplaza.")
                .push("progression");
        progressionNenDamagePerLevel = b.comment(
                "Bonus de dano de Nen por nivel de Cazador (fraccion: 0.02 = +2% por nivel). "
                + "Solo afecta a golpes que canalizan Nen (Ko, Ren, arma imbuida).")
                .defineInRange("nen_damage_per_level", 0.02, 0.0, 10.0);
        progressionNenDamageMax = b.comment(
                "Tope del bonus acumulado de dano de Nen por nivel (2.0 = hasta +200% a nivel alto)")
                .defineInRange("nen_damage_max", 2.0, 0.0, 100.0);
        progressionMaxAuraBase = b.comment(
                "Aura maxima base a nivel 1 (curva continua: base + (nivel-1) * por_nivel)")
                .defineInRange("max_aura_base", 100.0, 1.0, 100000.0);
        progressionMaxAuraPerLevel = b.comment(
                "Aura maxima extra por nivel de Cazador (pendiente de la curva continua; "
                + "4.3 lleva ~100 en nivel 1 a ~525 en nivel 100)")
                .defineInRange("max_aura_per_level", 4.3, 0.0, 1000.0);
        b.pop();

        b.comment("Las seis profesiones. Ninguna pega mas fuerte.").push("profession");
        professionGrades = ints(b, "grade", "Puntos para llegar a los grados II, III, IV y V.", 1, 1000000, 5, 15, 35, 70);
        professionJob = b.comment("Puntos por un encargo de los suyos, o por estudiar una especie.").defineInRange("job", 1, 0, 1000);
        professionAlpha = b.comment("Cazador: puntos por estudiar una alfa.").defineInRange("alpha", 3, 0, 1000);
        professionFind = b.comment("Puntos por un cofre con guardia, o por llegar por primera vez a un sitio.").defineInRange("find", 2, 0, 1000);
        professionBeaten = b.comment("Forajido: vencidos con Nen que hacen falta para un punto.").defineInRange("beaten", 10, 1, 10000);
        professionHealed = b.comment("Medico: vida devuelta a su grupo que hace falta para un punto.").defineInRange("healed", 40.0, 1.0, 100000.0);
        professionPay = b.comment("Cazarrecompensas, y Forajido con las mafias: lo que cobra de mas en cada grado.").defineInRange("pay", 0.05, 0.0, 10.0);
        professionLoot = b.comment("Cazador de Tesoros: lo que hay de mas en un cofre con guardia, en cada grado.").defineInRange("loot", 0.06, 0.0, 10.0);
        professionGlint = b.comment("Cazador de Tesoros: desde cuantos bloques los ve brillar. Cada grado suma cuatro.").defineInRange("glint", 20.0, 0.0, 128.0);
        professionCarving = b.comment("Cazador: lo que se suma a la nota de cada pieza en cada grado, de 0 a 1.").defineInRange("carving", 0.02, 0.0, 1.0);
        professionSpeed = b.comment("Forajido: lo que corre de mas en cada grado.").defineInRange("speed", 0.03, 0.0, 1.0);
        professionGps = b.comment("Buscador: lo que espera de menos el GPS del Telefono en cada grado.").defineInRange("gps", 0.15, 0.0, 0.2);
        professionPulse = b.comment("Medico: ticks entre un punto de vida y otro en el primer grado.").defineInRange("pulse", 180, 20, 12000);
        professionPulseLess = b.comment("Medico: ticks que se quitan en cada grado.").defineInRange("pulse_less", 25, 0, 1000);
        professionReach = b.comment("Medico: a cuantos bloques cura tambien a su grupo.").defineInRange("reach", 10.0, 0.0, 64.0);
        b.pop();

        b.comment("Carteles de Se busca. Las listas van por peligro, de 1 a 5.").push("bounty");
        bountyPay = doubles(b, "pay", "Lo que paga entregarlo, en encargos de caza.", 1.5, 2.0, 2.6, 3.2, 4.0);
        bountyHealth = doubles(b, "health", "Su vida, en veces la de uno corriente.", 1.2, 1.5, 1.9, 2.5, 3.2);
        bountyDamage = doubles(b, "damage", "Su golpe, en veces el de uno corriente.", 0.9, 1.0, 1.15, 1.35, 1.6);
        bountyBeaten = b.comment("Lo que pagan si no se le coge vivo, en parte de lo que pone el cartel.").defineInRange("beaten", 0.4, 0.0, 1.0);
        bountySurprise = b.comment("Vida con la que empieza si se le coge por sorpresa (0-1).").defineInRange("surprise", 0.75, 0.05, 1.0);
        bountyDark = b.comment("Por sorpresa: ticks que tarda en encender el aura.").defineInRange("dark_ticks", 100, 0, 1200);
        bountyRunsAt = b.comment("Por debajo de esta parte de su vida sale corriendo, una vez.").defineInRange("runs_at", 0.35, 0.0, 1.0);
        bountyRun = b.comment("Lo que corre de mas al escapar.").defineInRange("run", 0.17, 0.0, 2.0);
        bountyRunTicks = b.comment("Ticks que corre antes de darse la vuelta.").defineInRange("run_ticks", 160, 20, 6000);
        bountyYields = b.comment("Por debajo de esta parte de su vida se queda acorralado.").defineInRange("yields", 0.12, 0.0, 1.0);
        bountyCornered = b.comment("Ticks que esta acorralado: es cuando se le ponen las esposas.").defineInRange("cornered_ticks", 140, 20, 6000);
        bountyRises = b.comment("Vida con la que se rehace si nadie se las pone (0-1).").defineInRange("rises", 0.3, 0.05, 1.0);
        bountyLost = b.comment("Bloques a los que se le pierde de vista.").defineInRange("lost_blocks", 48.0, 16.0, 256.0);
        b.pop();

        b.comment("Las tramas de las profesiones.").push("plot");
        plotRest = b.comment("Minutos entre un capitulo y el siguiente, como poco.").defineInRange("rest_minutes", 10, 0, 1440);
        plotMistake = b.comment("El cartel en blanco: Jenny que cuesta no acertar cual es la mentira.").defineInRange("mistake", 150, 0, 100000);
        plotLegs = b.comment("El cartel en blanco: tramos que anda quien lleva el sobre.").defineInRange("legs", 5, 1, 20);
        plotNear = b.comment("El cartel en blanco: a cuantos bloques te ve quien lleva el sobre. Con Zetsu, la mitad.").defineInRange("near", 9.0, 2.0, 32.0);
        plotFar = b.comment("El cartel en blanco: a cuantos bloques se te pierde.").defineInRange("far", 38.0, 16.0, 64.0);
        plotInkLeaves = b.comment("El cartel en blanco: vida con la que se va Tinta en el cruce (0-1).").defineInRange("ink_leaves", 0.35, 0.05, 1.0);
        plotBurns = b.comment("El cartel en blanco: ticks que aguanta una estanteria con una antorcha.").defineInRange("burn_ticks", 160, 20, 6000);
        plotPay = b.comment("El cartel en blanco: lo que paga acabarla escribiendo el cartel, en encargos de caza.").defineInRange("pay", 10.0, 0.0, 1000.0);
        plotPayList = b.comment("El cartel en blanco: lo que paga acabarla quedandose con la lista, en encargos de caza.").defineInRange("pay_list", 4.0, 0.0, 1000.0);
        b.pop();

        b.comment("La fase que quitaron, la trama de Cazador.").push("fase");
        faseWatch = b.comment("Ticks mirando cada costumbre de la bestia del corral hasta aprenderla.").defineInRange("watch_ticks", 70, 1, 1200);
        faseSmell = b.comment("A cuantos bloques te huele. Agachado, la mitad; con Zetsu, un tercio.").defineInRange("smell", 14.0, 1.0, 40.0);
        faseMargin = b.comment("Niveles por debajo del tuyo que tiene.").defineInRange("margin", 4, 0, 100);
        faseWarns = b.comment("Lo que avisa quien ya has visto atacar (1 = como siempre).").defineInRange("warns", 1.35, 1.0, 5.0);
        faseHurts = b.comment("Lo que le duele si sabes de que pata cojea.").defineInRange("hurts", 1.25, 1.0, 5.0);
        faseRests = b.comment("Lo que descansa entre golpes si sabes cada cuanto lo hace.").defineInRange("rests", 1.5, 1.0, 5.0);
        faseNight = b.comment("Segundos que dura la vela la noche en que te cazan.").defineInRange("night_seconds", 240, 10, 3600);
        fasePulse = b.comment("Cada cuantos segundos late la Tarjeta y sabe donde estas.").defineInRange("pulse_seconds", 40, 5, 3600);
        faseHead = b.comment("Segundos de ventaja que da al encontrarte.").defineInRange("head_start_seconds", 20, 1, 600);
        faseRags = b.comment("Trapos con tu olor.").defineInRange("rags", 3, 0, 16);
        faseSpeed = b.comment("A que paso anda quien te busca (1 = el de cualquiera).").defineInRange("speed", 0.95, 0.1, 3.0);
        faseHeld = b.comment("Lo que se gana si no te encuentra tres veces, en encargos de caza.").defineInRange("held_pay", 3.0, 0.0, 1000.0);
        faseShare = b.comment("La ultima chapa: parte de la vida que quita cada golpe suyo (0-1).").defineInRange("share", 0.18, 0.0, 1.0);
        faseOpen = b.comment("La ultima chapa: ticks que queda al alcance cuando falla.").defineInRange("open_ticks", 32, 5, 400);
        faseTugs = b.comment("La ultima chapa: tirones que hacen falta.").defineInRange("tugs", 3, 1, 20);
        faseSpares = b.comment("La ultima chapa: por debajo de esta parte de la vida, para y espera (0-1).").defineInRange("spares", 0.3, 0.05, 1.0);
        faseWait = b.comment("La ultima chapa: segundos que espera como mucho a que te repongas.").defineInRange("wait_seconds", 15, 1, 600);
        fasePay = b.comment("Lo que paga acabarla, en encargos de caza.").defineInRange("pay", 10.0, 0.0, 1000.0);
        b.pop();

        b.comment("Los expedientes del Cazador.").push("dossier");
        dossierRest = b.comment("Dias que tienen que pasar para volver a cazar al mismo.").defineInRange("rest_days", 3, 0, 100);
        dossierPrepare = b.comment("Segundos que hay, como poco, para preparar el sitio desde que se pone el cebo.").defineInRange("prepare_seconds", 60, 0, 3600);
        dossierPay = b.comment("Lo que paga, en encargos de caza.").defineInRange("pay", 1.5, 0.0, 100.0);
        dossierPayDanger = b.comment("Lo que se suma por cada punto de peligro.").defineInRange("pay_per_danger", 0.75, 0.0, 100.0);
        dossierHealth = b.comment("Vida, por la de alguien de un cartel igual de peligroso.").defineInRange("health", 2.6, 0.1, 100.0);
        dossierDamage = b.comment("Golpe, por el de alguien de un cartel igual de peligroso.").defineInRange("damage", 1.0, 0.1, 100.0);
        dossierForget = b.comment("Dos Veces: ticks que tarda en olvidar un golpe, si no recibe otro distinto antes.").defineInRange("forget_ticks", 40, 1, 1200);
        dossierLost = b.comment("A cuantos bloques del cebo se da por perdida la pelea.").defineInRange("lost_blocks", 56.0, 24.0, 256.0);
        dossierOpen = b.comment("Lo que se multiplica el golpe a quien se ha quedado sin defensa.").defineInRange("open", 1.6, 1.0, 10.0);
        dossierOpenTicks = b.comment("Ticks que tarda en recomponerse.").defineInRange("open_ticks", 70, 10, 1200);
        dossierDark = b.comment("Apagon: lo que llega de un golpe a oscuras (0-1).").defineInRange("dark", 0.4, 0.0, 1.0);
        dossierSnuff = b.comment("Apagon: cada cuantos ticks apaga una antorcha que tenga cerca.").defineInRange("snuff_ticks", 160, 20, 12000);
        dossierDoors = b.comment("Siete Puertas: marcas que deja.").defineInRange("doors", 6, 1, 12);
        dossierLeaving = b.comment("Siete Puertas: lo que le llega de un golpe mientras le quede una marca (0-1).").defineInRange("leaving", 0.7, 0.0, 1.0);
        dossierHop = b.comment("Siete Puertas: cada cuantos ticks sale por otra marca.").defineInRange("hop_ticks", 100, 20, 1200);
        dossierBrothers = b.comment("Los Blue: la vida de cada uno, por la de quien viene solo.").defineInRange("brothers", 0.4, 0.05, 10.0);
        dossierShared = b.comment("Los Blue: lo que le llega al que esta lejos de un golpe a otro (0-1).").defineInRange("shared", 0.5, 0.0, 1.0);
        dossierApart = b.comment("Los Blue: a cuantos bloques deja de estar cerca. De esquina a esquina de un cuarto de cinco por cinco hay 6.").defineInRange("apart", 6.5, 1.0, 32.0);
        dossierStill = b.comment("La Estatua: lo que llega de un golpe dentro de su circulo (0-1).").defineInRange("still", 0.4, 0.0, 1.0);
        dossierNudge = b.comment("La Estatua: lo que la mueve un golpe a pie, de lo que la mueve uno a la carrera (0-1).").defineInRange("nudge", 0.2, 0.0, 1.0);
        dossierPush = b.comment("La Estatua: lo que la mueve un golpe a la carrera.").defineInRange("push", 0.55, 0.0, 4.0);
        dossierStomp = b.comment("La Estatua: parte de la vida que quita su golpe (0-1).").defineInRange("stomp", 0.22, 0.0, 1.0);
        dossierDebtFirst = b.comment("El Usurero: parte de la vida que quita su primer golpe (0-1).").defineInRange("debt_first", 0.12, 0.0, 1.0);
        dossierDebtEach = b.comment("El Usurero: lo que suma cada golpe que falla (0-1).").defineInRange("debt_each", 0.12, 0.0, 1.0);
        dossierDebtMost = b.comment("El Usurero: cuantos golpes fallados se guarda como mucho.").defineInRange("debt_most", 5, 1, 20);
        dossierGuard = b.comment("El Usurero: lo que llega de un golpe mientras no ha cobrado (0-1).").defineInRange("guard", 0.6, 0.0, 1.0);
        dossierEcho = b.comment("La Segunda: ticks que tarda en volver un golpe.").defineInRange("echo_ticks", 18, 5, 200);
        dossierEchoShare = b.comment("La Segunda: parte de la vida que quita al volver (0-1).").defineInRange("echo_share", 0.14, 0.0, 1.0);
        dossierEchoHeals = b.comment("La Segunda: lo que recupera ella de ese golpe si te da (0-1).").defineInRange("echo_heals", 0.75, 0.0, 1.0);
        b.pop();

        b.comment("La gente que se pierde y llama a la centralita del Buscador, y su trama.").push("lost");
        lostDaily = b.comment("Llamadas al dia.").defineInRange("daily", 3, 0, 100);
        lostEvery = b.comment("Minutos entre una llamada y la siguiente, si no se pide.").defineInRange("every_minutes", 12, 0, 1440);
        lostPay = b.comment("Lo que paga encontrar a alguien, en encargos de caza.").defineInRange("pay", 0.8, 0.0, 1000.0);
        lostPayGrade = b.comment("Lo que se le suma por cada grado.").defineInRange("pay_per_grade", 0.15, 0.0, 1000.0);
        lostAided = b.comment("Parte que se cobra si Estrada dice donde esta (0-1).").defineInRange("aided", 0.5, 0.0, 1.0);
        lostBattery = b.comment("Segundos que le dura la bateria a quien se queda sin ella.").defineInRange("battery_seconds", 75, 5, 3600);
        lostSee = b.comment("A cuantos bloques se pone en el mundo a quien se ha perdido.").defineInRange("see", 48.0, 8.0, 128.0);
        lostWolves = b.comment("Lobos que le rondan, y uno mas cada dos grados.").defineInRange("wolves", 2, 1, 12);
        lostWolfHealth = b.comment("Vida de cada uno a nivel 0.").defineInRange("wolf_health", 12.0, 1.0, 1000.0);
        lostWolfBite = b.comment("Lo que muerde cada uno a nivel 0.").defineInRange("wolf_bite", 3.0, 0.0, 1000.0);
        vozEye = b.comment("La voz: a cuantos bloques esta desde donde te mira.").defineInRange("eye", 14.0, 4.0, 40.0);
        vozTouch = b.comment("La voz: lo cerca que hay que ponerse para ver lo que ve ella.").defineInRange("eye_touch", 1.6, 0.5, 6.0);
        vozCount = b.comment("La voz: segundos que se tarda en contar hasta cien.").defineInRange("count_seconds", 30, 5, 600);
        vozPay = b.comment("La voz: lo que paga acabarla, en encargos de caza.").defineInRange("plot_pay", 10.0, 0.0, 1000.0);
        b.pop();

        b.comment("Los golpes del Forajido a los sitios con guardia, y su trama.").push("heist");
        heistDaily = b.comment("Golpes al dia.").defineInRange("daily", 1, 0, 100);
        heistRise = b.comment("Lo que sube la alarma por segundo mientras te ven (de 100).").defineInRange("rise", 20.0, 0.0, 1000.0);
        heistClose = b.comment("A menos de estos bloques sube el doble.").defineInRange("close", 6.0, 0.0, 64.0);
        heistFall = b.comment("Lo que baja por segundo cuando te pierden.").defineInRange("fall", 12.0, 0.0, 1000.0);
        heistSong = b.comment("Magna: segundos que todos miran hacia ella.").defineInRange("song_seconds", 8, 0, 600);
        heistSongDrop = b.comment("Magna: lo que baja la alarma por debajo de la mitad al ponerse a cantar.").defineInRange("song_drop", 35.0, 0.0, 50.0);
        heistWait = b.comment("Segundos que espera la banda en el punto. Con Bravinio, el doble.").defineInRange("wait_seconds", 40, 5, 3600);
        heistMeet = b.comment("A cuantos bloques de la puerta esta el punto.").defineInRange("meet", 90.0, 8.0, 400.0);
        heistMeetMule = b.comment("Lo mismo, con Bravinio.").defineInRange("meet_mule", 50.0, 8.0, 400.0);
        heistPay = b.comment("Lo que paga un golpe ademas de lo que haya en el cofre, en encargos de caza.").defineInRange("pay", 1.2, 0.0, 1000.0);
        heistPayGrade = b.comment("Lo que se le suma por cada grado.").defineInRange("pay_per_grade", 0.25, 0.0, 1000.0);
        heistQuiet = b.comment("Lo que se multiplica si no ha llegado a sonar la alarma.").defineInRange("quiet", 1.25, 1.0, 100.0);
        heistNobody = b.comment("Lo que se multiplica si no ha caido nadie.").defineInRange("nobody", 1.25, 1.0, 100.0);
        heistHard = b.comment("Lo que se multiplica en uno de los imposibles.").defineInRange("hard", 1.5, 1.0, 100.0);
        nombreSight = b.comment("El nombre: a cuantos bloques ve la guardia de la trama.").defineInRange("plot_sight", 9.0, 1.0, 64.0);
        nombreZetsu = b.comment("El nombre: lo mismo si vas en Zetsu.").defineInRange("plot_sight_zetsu", 2.5, 0.0, 64.0);
        nombreWindow = b.comment("El nombre: ticks desde que se apaga una vela hasta que suena el pestillo.").defineInRange("plot_window", 50, 5, 1200);
        nombreLatch = b.comment("El nombre: ticks desde que suena el pestillo hasta que se abre la ventana.").defineInRange("plot_latch", 50, 5, 1200);
        heistChase = b.comment("Cada cuantos dias viene alguien a por quien se quedo el nombre. Con 0, nunca.").defineInRange("chase_days", 3, 0, 365);
        heistChaseTip = b.comment("Lo que paga por decirle por donde se ha ido, en encargos de caza.").defineInRange("chase_tip", 0.25, 0.0, 1000.0);
        heistChaseWin = b.comment("Y lo que da ganarle.").defineInRange("chase_win", 1.0, 0.0, 1000.0);
        nombrePay = b.comment("El nombre: lo que paga acabarla, en encargos de caza.").defineInRange("plot_pay", 10.0, 0.0, 1000.0);
        b.pop();

        b.comment("Las tumbas del Cazador de Tesoros, y su trama.").push("tomb");
        tombDaily = b.comment("Mapas al dia.").defineInRange("daily", 1, 0, 100);
        tombSpare = b.comment("Trozos de mapa que se pueden guardar.").defineInRange("spare", 3, 0, 100);
        tombZone = b.comment("A cuantos bloques de la puerta puede caer el centro de la zona, con dos trozos.").defineInRange("zone", 40.0, 0.0, 200.0);
        tombPay = b.comment("Lo que paga una tumba ademas de lo que haya en las vasijas, en encargos de caza.").defineInRange("pay", 0.6, 0.0, 1000.0);
        tombPayGrade = b.comment("Lo que se le suma por cada grado.").defineInRange("pay_per_grade", 0.1, 0.0, 1000.0);
        tombWorth = b.comment("Lo que hay entre las cinco vasijas, en encargos de caza.").defineInRange("worth", 0.6, 0.0, 1000.0);
        tombWorthGrade = b.comment("Lo que se le suma por cada grado.").defineInRange("worth_per_grade", 0.12, 0.0, 1000.0);
        tombClean = b.comment("Lo que se multiplica la paga si no ha saltado ninguna trampa.").defineInRange("clean", 1.25, 1.0, 100.0);
        tombBigFrom = b.comment("Desde que grado hay tumbas de cinco galerias.").defineInRange("big_from", 3, 0, 5);
        tombBigChance = b.comment("Cuantas de cada una lo son.").defineInRange("big_chance", 0.4, 0.0, 1.0);
        tombBig = b.comment("Lo que se multiplica en ellas.").defineInRange("big", 1.5, 1.0, 100.0);
        cajaPay = b.comment("Siempre llega antes: lo que paga acabarla, en encargos de caza.").defineInRange("plot_pay", 10.0, 0.0, 1000.0);
        b.pop();

        b.comment("Las consultas del Medico, y su trama.").push("clinic");
        clinicDaily = b.comment("Consultas al dia.").defineInRange("daily", 1, 0, 100);
        clinicThirdFrom = b.comment("Desde que grado hay tres pacientes en vez de dos.").defineInRange("third_from", 3, 0, 6);
        clinicPay = b.comment("Lo que paga cada paciente curado, en encargos de caza.").defineInRange("pay", 0.2, 0.0, 1000.0);
        clinicPayGrade = b.comment("Lo que se le suma por cada grado.").defineInRange("pay_per_grade", 0.05, 0.0, 1000.0);
        clinicUrgent = b.comment("Lo que se multiplica si tenia prisa.").defineInRange("urgent", 2.0, 1.0, 100.0);
        clinicWrong = b.comment("Lo que se multiplica si se le ha dado antes otra cosa.").defineInRange("wrong", 0.5, 0.0, 1.0);
        clinicOwn = b.comment("Lo que se multiplica si el remedio lo ha puesto quien cura.").defineInRange("own", 1.5, 1.0, 100.0);
        clinicClean = b.comment("Lo que se multiplica todo si se cura a todos a la primera.").defineInRange("clean", 1.25, 1.0, 100.0);
        cuentaPay = b.comment("La misma cuenta: lo que paga acabarla, en encargos de caza.").defineInRange("plot_pay", 10.0, 0.0, 1000.0);
        winterBurn = b.comment("El Invierno: lo que queda del dano de arder.").defineInRange("winter_burn", 0.5, 0.0, 1.0);
        winterHunger = b.comment("El Invierno: el cansancio de mas por segundo mojandose. Cuatro son un punto de hambre.").defineInRange("winter_hunger", 0.05, 0.0, 4.0);
        b.pop();

        b.comment("Forajido (Outlaw): recompensa por su cabeza (bounty volatil que sube al matar y decae)")
                .push("outlaw_bounty");
        outlawBountyPerHostile = b.comment("Recompensa ganada al matar un NPC hostil")
                .defineInRange("per_hostile", 5, 0, 100000);
        outlawBountyPerVillager = b.comment("Recompensa ganada al matar un aldeano/NPC pacifico")
                .defineInRange("per_villager", 25, 0, 100000);
        outlawBountyPerPlayer = b.comment("Recompensa ganada al matar a otro jugador")
                .defineInRange("per_player", 100, 0, 100000);
        outlawBountyMax = b.comment("Tope de recompensa acumulada")
                .defineInRange("max", 1000, 0, 1000000);
        outlawBountyDecayPer10s = b.comment("Recompensa que decae (se enfria) cada 10 segundos sin matar")
                .defineInRange("decay_per_10s", 2, 0, 100000);
        outlawBountySpeedPerPoint = b.comment(
                "Velocidad de movimiento extra (fraccion ADD_MULTIPLIED_BASE) por punto de recompensa")
                .defineInRange("speed_per_point", 0.0003, 0.0, 10.0);
        outlawBountySpeedMax = b.comment("Tope de la velocidad extra por recompensa")
                .defineInRange("speed_max", 0.3, 0.0, 10.0);
        b.pop();

        b.comment("Clanes: parametros de las pasivas tematicas")
                .push("clan_passive");
        clanFreecsFallReduction = b.comment("Freecs: fraccion de dano por caida reducida (0-1)")
                .defineInRange("freecs_fall_reduction", 0.8, 0.0, 1.0);
        clanZoldyckPoisonReduction = b.comment("Zoldyck: fraccion de dano por veneno/marchitamiento/magia reducida (0-1)")
                .defineInRange("zoldyck_poison_reduction", 1.0, 0.0, 1.0);
        clanKruegerRageThreshold = b.comment("Krueger: fraccion de vida por debajo de la cual se activa la furia (0-1)")
                .defineInRange("krueger_rage_threshold", 0.5, 0.0, 1.0);
        clanKruegerRageBonus = b.comment("Krueger: multiplicador de dano cuerpo a cuerpo durante la furia (0.3 = +30%)")
                .defineInRange("krueger_rage_bonus", 0.35, 0.0, 10.0);
        clanLucilferAuraStealFraction = b.comment("Lucilfer: fraccion del dano de Nen robada como aura del objetivo")
                .defineInRange("lucilfer_aura_steal", 0.5, 0.0, 10.0);
        clanHuiGuoRouJennyPerKill = b.comment("Hui Guo Rou: Jenny extra ganado al matar")
                .defineInRange("hui_guo_rou_jenny_per_kill", 6, 0, 100000);
        clanNeteroAuraRegenBonus = b.comment("Netero: regeneracion de aura extra (fraccion sumada al ritmo base, 0.5 = +50%)")
                .defineInRange("netero_aura_regen_bonus", 0.5, 0.0, 10.0);
        clanParistonXpBonus = b.comment("Pariston: XP de Cazador extra al matar (0.5 = +50%)")
                .defineInRange("pariston_xp_bonus", 0.5, 0.0, 10.0);
        clanBiscuitHealTicks = b.comment("Biscuit: intervalo (ticks) entre puntos de curacion pasiva fuera de combate")
                .defineInRange("biscuit_heal_ticks", 120, 20, 12000);
        clanNostradeForesightRadius = b.comment("Nostrade: radio (bloques) en el que se resaltan los hostiles cercanos")
                .defineInRange("nostrade_foresight_radius", 16, 0, 128);
        b.pop();

        b.comment("Clanes/apellidos: bonus de atributo base de inicio (creacion de personaje)")
                .push("clan");
        clanHealthBonus = b.comment("Zoldyck: vida maxima extra (ADD_VALUE, 2 = +1 corazon)")
                .defineInRange("health_bonus", 6.0, 0.0, 100.0);
        clanSpeedBonus = b.comment("Freecs: velocidad de movimiento (fraccion ADD_MULTIPLIED_BASE)")
                .defineInRange("speed_bonus", 0.08, 0.0, 10.0);
        clanAttackBonus = b.comment("Krueger: dano de ataque extra (ADD_VALUE)")
                .defineInRange("attack_bonus", 1.5, 0.0, 100.0);
        clanArmorBonus = b.comment("Hui Guo Rou: armadura extra (ADD_VALUE)")
                .defineInRange("armor_bonus", 3.0, 0.0, 100.0);
        clanAttackSpeedBonus = b.comment("Netero: velocidad de ataque (fraccion ADD_MULTIPLIED_BASE)")
                .defineInRange("attack_speed_bonus", 0.25, 0.0, 10.0);
        clanKnockbackBonus = b.comment("Biscuit: resistencia al empuje (0-1, ADD_VALUE)")
                .defineInRange("knockback_bonus", 0.3, 0.0, 1.0);
        clanReachBonus = b.comment("Lucilfer: alcance de interaccion de bloque (ADD_VALUE)")
                .defineInRange("reach_bonus", 1.0, 0.0, 10.0);
        clanLuckBonus = b.comment("Nostrade/Pariston: suerte/botin (ADD_VALUE)")
                .defineInRange("luck_bonus", 2.0, 0.0, 100.0);
        b.pop();

        b.comment("Bestia/familiar de Nen (conjurado por el jugador)")
                .push("beast");
        beastBaseHealth = b.comment("Vida base de la bestia a nivel 1 de Cazador")
                .defineInRange("base_health", 16.0, 1.0, 1000.0);
        beastHealthPerLevel = b.comment("Vida extra de la bestia por nivel de Cazador del dueno")
                .defineInRange("health_per_level", 1.2, 0.0, 100.0);
        beastBaseDamage = b.comment("Dano base de ataque de la bestia a nivel 1")
                .defineInRange("base_damage", 4.0, 0.0, 1000.0);
        beastDamagePerLevel = b.comment("Dano extra de la bestia por nivel de Cazador del dueno")
                .defineInRange("damage_per_level", 0.15, 0.0, 100.0);
        beastAuraCost = b.comment("Aura que cuesta conjurar la bestia")
                .defineInRange("aura_cost", 30.0, 0.0, 100000.0);
        beastUpkeepPerSecond = b.comment(
                "Aura drenada por segundo mientras la bestia esta activa (0 = sin mantenimiento). "
                + "Si el dueno se queda sin aura, la bestia se disipa.")
                .defineInRange("upkeep_per_second", 2.0, 0.0, 100000.0);
        b.pop();

        b.comment("Items derivados de la mena de Nen (Gema -> Nucleo de Aura, Esencia)")
                .push("nen_items");
        auraCoreCooldownTicks = b.comment(
                "Cooldown del Nucleo de Aura tras consumirlo (ticks; 2400 = 2 min). "
                + "Recarga por completo el aura del usuario.")
                .defineInRange("aura_core_cooldown_ticks", 2400, 0, 720000);
        essenceAuraBonus = b.comment("Aura maxima permanente que otorga cada Esencia de Nen")
                .defineInRange("essence_aura_bonus", 10.0, 0.0, 10000.0);
        essenceAuraBonusCap = b.comment("Tope de aura maxima permanente acumulable con Esencias de Nen")
                .defineInRange("essence_aura_bonus_cap", 100.0, 0.0, 100000.0);
        b.pop();

        b.comment("Revelado de la mena de Nen a traves de los bloques con En o Gyo activos")
                .push("ore_reveal");
        oreRevealRadius = b.comment("Radio (bloques) en el que se resalta la mena de Nen con En/Gyo")
                .defineInRange("radius", 20, 1, 64);
        b.pop();

        b.comment("Casteo cargado de Hatsu: mantener la tecla carga la tecnica (mas aura y dano)")
                .push("hatsu_charge");
        hatsuChargeMaxTicks = b.comment("Ticks para carga maxima de una tecnica cargable (40 = 2s)")
                .defineInRange("max_ticks", 40, 1, 600);
        hatsuChargeCostMult = b.comment("A carga maxima el coste de aura se multiplica por (1 + este valor)")
                .defineInRange("cost_mult", 2.0, 0.0, 100.0);
        hatsuChargeDamageMult = b.comment("A carga maxima el dano se multiplica por (1 + este valor)")
                .defineInRange("damage_mult", 2.0, 0.0, 100.0);
        b.pop();

        b.comment("Casteo de Hatsu canalizado/con tiempo de conjuro (modos CHANNELED y CAST_TIME)")
                .push("hatsu_cast");
        hatsuChannelCostMult = b.comment("Aura por tick al canalizar = coste de la tecnica x este valor (0.05 = su coste cada segundo)")
                .defineInRange("channel_cost_mult", 0.05, 0.0, 100.0);
        customChannelCostMult = b.comment("Lo mismo para los Hatsus propios")
                .defineInRange("custom_channel_cost_mult", 0.05, 0.0, 100.0);
        hatsuChannelMaxTicks = b.comment("Tope de seguridad de ticks de canalizacion (200 = 10s)")
                .defineInRange("channel_max_ticks", 200, 1, 6000);
        customChannelPulse = b.comment("Hatsu propio canalizado: ticks entre un golpe y el siguiente (10 = medio segundo)")
                .defineInRange("custom_channel_pulse_ticks", 10, 1, 200);
        customCastTimeDamage = b.comment("Daño de un Hatsu propio de conjuro respecto a uno al instante: tarda, pero aprovecha mejor el aura.")
                .defineInRange("custom_cast_time_damage", 2.0, 1.0, 10.0);
        customChannelDamage = b.comment("Lo que pega cada pulso de un Hatsu propio canalizado, respecto a uno al instante")
                .defineInRange("custom_channel_damage", 0.25, 0.0, 10.0);
        hatsuCastTimeTicks = b.comment("Ticks por defecto del tiempo de conjuro de una tecnica CAST_TIME (30 = 1.5s)")
                .defineInRange("cast_time_ticks", 30, 1, 600);
        b.pop();

        b.comment("Talismanes de Nen: bonus base de cada tipo (se escala por afinidad: mismo "
                + "tipo 100%, adyacente ~67%, dos pasos ~33%, opuesto 0%)")
                .push("talisman");
        talHealth = b.comment("Potenciador: vida maxima extra (ADD_VALUE; 2 = 1 corazon)")
                .defineInRange("enhancer_health", 6.0, 0.0, 1000.0);
        talDamage = b.comment("Potenciador: dano de ataque extra (ADD_VALUE)")
                .defineInRange("enhancer_damage", 2.0, 0.0, 1000.0);
        talSpeed = b.comment("Transmutador: velocidad de movimiento (fraccion ADD_MULTIPLIED_BASE)")
                .defineInRange("transmuter_speed", 0.12, 0.0, 10.0);
        talAttackSpeed = b.comment("Transmutador: velocidad de ataque (fraccion ADD_MULTIPLIED_BASE)")
                .defineInRange("transmuter_attack_speed", 0.20, 0.0, 10.0);
        talReach = b.comment("Emisor: alcance de interaccion (bloques, ADD_VALUE)")
                .defineInRange("emitter_reach", 1.5, 0.0, 64.0);
        talArmor = b.comment("Conjurador: armadura extra (ADD_VALUE)")
                .defineInRange("conjurer_armor", 6.0, 0.0, 1000.0);
        talKnockback = b.comment("Conjurador: resistencia al empuje (0-1, ADD_VALUE)")
                .defineInRange("conjurer_knockback", 0.4, 0.0, 1.0);
        talToughness = b.comment("Manipulador: dureza de armadura extra (ADD_VALUE)")
                .defineInRange("manipulator_toughness", 6.0, 0.0, 1000.0);
        talLuck = b.comment("Manipulador: suerte/botin extra (ADD_VALUE)")
                .defineInRange("manipulator_luck", 3.0, 0.0, 100.0);
        talismanMaxAura = b.comment("Aura maxima extra que aporta cualquier talisman (escalada por afinidad)")
                .defineInRange("max_aura_bonus", 30.0, 0.0, 100000.0);
        b.pop();

        b.comment("Teléfono de Cazador: desbloqueo de contactos, duelos y cooldowns del GPS.")
                .push("phone");
        phoneNeteroLevel = b.comment("Nivel de Cazador con el que Gon te pasa el numero de Netero.")
                .defineInRange("netero_level", 10, 1, 100);
        phoneNeteroStoryStage = b.defineInRange("netero_story_stage", 4, 0, 100);
        visitSeconds = b.comment("Segundos que se queda un instructor al que has llamado. No se va en mitad de una leccion o de un duelo.")
                .defineInRange("visit_seconds", 300, 30, 36000);
        gpsWaitSeconds = b.comment("Segundos entre dos busquedas del GPS. La cama no espera.")
                .defineInRange("gps_wait_seconds", 60, 0, 100000);
        gpsSearchRadiusChunks = b.defineInRange("gps_search_radius_chunks", 100, 1, 1000);
        b.pop();

        b.comment("Instructores: el vinculo va de 0 a 100. Lo que se puede hacer con cada uno, una vez al dia.")
                .push("bond");
        bondLevels = ints(b, "level", "Vinculo para ser Conocido, Alumno, Discipulo y Companero.", 1, 100, 10, 25, 50, 80);
        bondAura = b.comment("Discipulo: cuanto menos cuestan sus tecnicas (0.1 = 10%).").defineInRange("aura_discount", 0.10, 0.0, 0.9);
        bondCooldown = b.comment("Companero: cuanto antes se recargan sus tecnicas.").defineInRange("cooldown_discount", 0.10, 0.0, 0.9);
        bondLesson = ints(b, "lesson", "Vinculo por una leccion de bronce, plata y oro.", 0, 100, 4, 6, 8);
        bondDuelWin = b.comment("Vinculo por ganarle un duelo.").defineInRange("duel_win", 5, 0, 100);
        bondDuelLose = b.comment("Vinculo por perderlo.").defineInRange("duel_lose", 2, 0, 100);
        bondGift = ints(b, "gift", "Vinculo por regalar oro, esmeralda, diamante y netherita.", 0, 100, 1, 2, 3, 6);
        bondFavourite = b.comment("Vinculo por regalarle lo que mas le gusta.").defineInRange("gift_favourite", 5, 0, 100);
        bondSilk = b.comment("Vinculo por regalarle una seda de su tipo.").defineInRange("gift_silk", 4, 0, 100);
        bondTrial = b.comment("Vinculo por pasar su prueba.").defineInRange("trial", 11, 0, 100);
        bondBranch = b.comment("Vinculo por aprender una rama suya.").defineInRange("branch", 5, 0, 100);
        branchBond = b.comment("Vinculo que pide cada rama, por su profundidad.").defineInRange("branch_need", 15, 0, 100);
        branchUses = b.comment("Usos de la tecnica anterior que pide cada rama, por su profundidad.").defineInRange("branch_uses", 20, 0, 100000);
        trialPrice = b.comment("Jenny que cobra Illumi por su prueba.").defineInRange("trial_price", 2000, 0, 100000000);
        b.push("lesson");
        lessonSeconds = b.comment("Lo que dura una leccion.").defineInRange("seconds", 30, 5, 600);
        lessonXp = doubles(b, "xp", "Parte de la experiencia que pide tu nivel, por marca.", 0.03, 0.05, 0.08);
        lessonsWithXp = b.comment("Lecciones al dia que dan experiencia, contandolas todas.").defineInRange("with_xp_per_day", 2, 0, 100);
        lessonEffort = ints(b, "effort", "Esfuerzo del atributo, por marca. Cuenta para el tope diario.", 0, 100000, 30, 50, 80);
        lessonMarks = new ModConfigSpec.IntValue[][] {
                ints(b, "marks_golpes", "Golpes: golpes acertados.", 1, 1000, 16, 25, 34),
                ints(b, "marks_aguante", "Aguante: segundos dentro del circulo.", 1, 1000, 20, 25, 29),
                ints(b, "marks_pilla", "Pilla: veces que se le toca.", 1, 1000, 6, 10, 15),
                ints(b, "marks_posturas", "Posturas: aciertos de diez.", 1, 1000, 6, 8, 10),
                ints(b, "marks_descarga", "Descarga: marcas reventadas.", 1, 1000, 9, 14, 20),
                ints(b, "marks_sombras", "Sombras: aciertos de ocho.", 1, 1000, 4, 6, 8),
                ints(b, "marks_oculto", "Lo que no ves: bolas que no te dan.", 1, 1000, 8, 12, 16)};
        b.pop();
        b.pop();

        b.comment("Conocer a los instructores: donde estan y lo que piden.").push("meet");
        meetFar = b.comment("Bloques a los que puede estar el Puesto de Cazadores junto al que espera el primero. Si no hay ninguno tan cerca, espera en otro sitio.").defineInRange("post_blocks", 600, 64, 10000);
        meetRing = b.comment("Cada cuantos segundos llama Gon mientras no se le coja la primera llamada.").defineInRange("ring_seconds", 90, 10, 3600);
        meetHold = b.comment("Gon: segundos que hay que sujetarle.").defineInRange("hold_seconds", 20, 1, 600);
        meetBite = b.comment("Killua: ticks que mira para otro lado. Cada vez que falla, unos pocos mas.").defineInRange("bite_ticks", 24, 5, 200);
        meetRows = b.comment("Pairo: filas de campanillas.").defineInRange("bell_rows", 4, 1, 8);
        meetCopies = b.comment("Kortopi: vasijas que hay, con la de verdad.").defineInRange("vases", 30, 2, 30);
        meetHour = b.comment("Morel: segundos que dura cada hora de la noche.").defineInRange("hour_seconds", 30, 5, 600);
        meetHours = b.comment("Morel: horas que tiene que aguantar la luz.").defineInRange("light_hours", 10, 1, 24);
        meetNotes = b.comment("Ging: bloques que hay de una nota a la siguiente.").defineInRange("note_blocks", 80, 20, 400);
        meetStitches = b.comment("Machi: puntadas que da mientras se sujeta a quien esta en la cama.").defineInRange("stitches", 12, 1, 60);
        meetDoll = b.comment("Kalluto: segundos que hay que llevar encima el muneco de papel. Un dia de Minecraft son 1200, y dormir tambien cuenta.").defineInRange("doll_seconds", 1200, 30, 24000);
        meetSong = b.comment("Melody: segundos que dura la cancion.").defineInRange("song_seconds", 56, 10, 600);
        meetCatches = b.comment("Kuin Lila: veces que hay que alcanzarle.").defineInRange("catches", 3, 1, 20);
        meetTired = b.comment("Komonrra: personas cansadas que hay que llevarle.").defineInRange("tired_people", 3, 1, 3);
        meetDrawing = b.comment("Porporoncho Sharp: veces que se escapa el dibujo antes de dejarse acompanar.").defineInRange("drawing_escapes", 3, 1, 10);
        meetDebt = b.comment("Quilate: Jenny que debe a quien le busca.").defineInRange("gold_debt", 600, 0, 100000);
        meetScraps = b.comment("Ronoban: virutas que se han ido detras de otra persona.").defineInRange("iron_scraps", 8, 1, 24);
        meetSears = b.comment("Infernal: segundos que aguanta encendida cada boca del horno, cuando no es el de la Caldera.").defineInRange("furnace_seconds", 20, 5, 600);
        postOn = b.comment("Los instructores escriben al Telefono, uno al dia como mucho, y piden recados para otros.").define("messages", true);
        postWait = b.comment("Segundos tranquilos que tarda en llegar el mensaje del dia, mas o menos.").defineInRange("message_seconds", 150, 1, 6000);
        b.pop();

        b.comment("Atributos del Cazador: Fuerza, Resistencia, Agilidad, Aura, Control y Percepcion.")
                .push("attributes");
        b.comment("Entrenar: esfuerzo que da cada cosa. Subir el punto n cuesta n * effort_cost.").push("train");
        attrTrainedMax = b.comment("Tope de lo que se sube entrenando en cada atributo.")
                .defineInRange("trained_max", 60, 0, 100);
        attrPointsMax = b.comment("Tope de puntos repartidos en cada atributo.")
                .defineInRange("points_max", 40, 0, 100);
        attrEffortCost = b.comment("Coste base: pasar de n-1 a n entrenado cuesta n veces esto.")
                .defineInRange("effort_cost", 4, 1, 10000);
        attrEffortDailyCap = b.comment("Esfuerzo maximo por atributo y dia de juego (anti-farmeo).")
                .defineInRange("daily_cap", 240, 1, 1000000);
        attrLevelsPerPoint = b.comment("Niveles de Cazador por cada punto para repartir.")
                .defineInRange("levels_per_point", 2, 1, 100);
        attrTrainedPerPoint = b.comment("Entrenado necesario en un atributo por cada punto para repartir.")
                .defineInRange("trained_per_point", 10, 1, 100);
        attrEffortHit = b.comment("Fuerza: golpe cargado a puno con el aura encendida.")
                .defineInRange("fist_hit", 1, 0, 1000);
        attrEffortKo = b.comment("Fuerza: golpe de Ko.")
                .defineInRange("ko_hit", 6, 0, 1000);
        attrEffortSpar = b.comment("Fuerza: ganar un sparring.")
                .defineInRange("spar_win", 40, 0, 1000);
        attrEffortGuard = b.comment("Resistencia: recibir un golpe con Ten, Ken, Ren o Ryu.")
                .defineInRange("guarded_hit", 3, 0, 1000);
        attrEffortArena = b.comment("Resistencia: ganar en el Coliseo.")
                .defineInRange("arena_win", 40, 0, 1000);
        attrEffortRun = b.comment("Agilidad: segundo corriendo con el aura encendida.")
                .defineInRange("run_second", 1, 0, 1000);
        attrEffortDodge = b.comment("Agilidad: esquivar un golpe.")
                .defineInRange("dodge", 4, 0, 1000);
        attrEffortRen = b.comment("Aura: segundo aguantando Ren.")
                .defineInRange("ren_second", 1, 0, 1000);
        attrEffortAuraSpent = b.comment("Aura: esfuerzo por punto de aura gastado en un Hatsu.")
                .defineInRange("aura_spent", 0.1, 0.0, 100.0);
        attrEffortHatsu = b.comment("Control: lanzar un Hatsu.")
                .defineInRange("hatsu", 4, 0, 1000);
        attrEffortMeditation = b.comment("Control: cada intervalo de meditacion.")
                .defineInRange("meditation", 2, 0, 1000);
        attrEffortPerceive = b.comment("Percepcion: segundo con En o Gyo.")
                .defineInRange("perceive_second", 1, 0, 1000);
        attrEffortBestiary = b.comment("Percepcion: descubrir una ficha del Bestiario.")
                .defineInRange("bestiary", 25, 0, 1000);
        b.pop();
        b.comment("Lo que da cada atributo al llegar a 100. Por debajo es proporcional.").push("effect");
        attrStrengthDamage = b.comment("Fuerza: dano cuerpo a cuerpo y Ko.")
                .defineInRange("strength_damage", 0.3, 0.0, 10.0);
        attrEnduranceHealth = b.comment("Resistencia: vida maxima.")
                .defineInRange("endurance_health", 10.0, 0.0, 1000.0);
        attrEnduranceFloor = b.comment("Resistencia: parte de la defensa de Ten/Ken que aprovechas con 0 (con 100, toda). Solo jugadores.")
                .defineInRange("endurance_aura_floor", 0.55, 0.0, 1.0);
        attrEnduranceFloorKen = b.comment("Resistencia: lo mismo en Ken (Ryu queda en medio).")
                .defineInRange("endurance_floor_ken", 0.75, 0.0, 1.0);
        attrAgilitySpeed = b.comment("Agilidad: velocidad al moverte.")
                .defineInRange("agility_speed", 0.2, 0.0, 10.0);
        attrAgilityAttackSpeed = b.comment("Agilidad: velocidad al golpear.")
                .defineInRange("agility_attack_speed", 0.15, 0.0, 10.0);
        attrAuraMax = b.comment("Aura: aura maxima.")
                .defineInRange("aura_max", 0.3, 0.0, 10.0);
        attrControlCost = b.comment("Control: rebaja del coste de las tecnicas.")
                .defineInRange("control_cost", 0.2, 0.0, 0.95);
        attrControlRegen = b.comment("Control: regeneracion de aura.")
                .defineInRange("control_regen", 0.3, 0.0, 10.0);
        attrPerceptionRange = b.comment("Percepcion: radio de En y duracion de Gyo.")
                .defineInRange("perception_range", 0.5, 0.0, 10.0);
        b.pop();
        b.comment("Mini bonificaciones a 30, 60 y 90.").push("bonus");
        attrTier1 = b.comment("Valor del primer tramo.")
                .defineInRange("tier_1", 30, 1, 100);
        attrTier2 = b.comment("Valor del segundo tramo.")
                .defineInRange("tier_2", 60, 1, 100);
        attrTier3 = b.comment("Valor del tercer tramo.")
                .defineInRange("tier_3", 90, 1, 100);
        attrPunchPush = b.comment("Fuerza 30: empuje extra de los punos.")
                .defineInRange("punch_push", 0.35, 0.0, 10.0);
        attrKoCrackDamage = b.comment("Fuerza 60: dano alrededor cuando el Ko agrieta el suelo.")
                .defineInRange("ko_crack_damage", 4.0, 0.0, 1000.0);
        attrKoCrackRadius = b.comment("Fuerza 60: radio de ese dano.")
                .defineInRange("ko_crack_radius", 3.0, 0.0, 32.0);
        attrFirstStrike = b.comment("Fuerza 90: parte de un Ko que pega el primer golpe del combate.")
                .defineInRange("first_strike", 0.5, 0.0, 1.0);
        attrSteady = b.comment("Resistencia 30: resistencia al retroceso.")
                .defineInRange("knockback_resistance", 0.2, 0.0, 1.0);
        attrLastBreathTicks = b.comment("Resistencia 60: recarga de sobrevivir a un golpe mortal.")
                .defineInRange("last_breath_cooldown_ticks", 12000, 20, 1728000);
        attrSafeFall = b.comment("Agilidad 30: bloques extra de caida sin dano.")
                .defineInRange("safe_fall_blocks", 3.0, 0.0, 1000.0);
        attrDodgeEnabled = b.comment("Agilidad 60: esquiva con doble toque lateral o atras. Con false no se activa.")
                .define("dodge_double_tap", true);
        attrDodgeSpeed = b.comment("Impulso de la esquiva.")
                .defineInRange("dodge_speed", 0.9, 0.0, 5.0);
        attrDodgeWindow = b.comment("Ticks en los que un golpe falla.")
                .defineInRange("dodge_window_ticks", 8, 1, 100);
        attrDodgeCooldown = b.comment("Recarga de la esquiva.")
                .defineInRange("dodge_cooldown_ticks", 40, 1, 72000);
        attrDodgeAura = b.comment("Aura que cuesta esquivar.")
                .defineInRange("dodge_aura_cost", 6.0, 0.0, 1000.0);
        attrDodgeCrit = b.comment("Agilidad 90: multiplicador del golpe tras esquivar.")
                .defineInRange("dodge_crit", 1.5, 1.0, 100.0);
        attrDodgeCritTicks = b.comment("Agilidad 90: ticks para dar ese golpe.")
                .defineInRange("dodge_crit_ticks", 40, 1, 72000);
        attrIdleRegen = b.comment("Aura 30: parte de la regeneracion que conservas con el aura apagada.")
                .defineInRange("idle_regen_factor", 1.0, 0.0, 10.0);
        attrCollapseFactor = b.comment("Aura 60: duracion del colapso.")
                .defineInRange("collapse_factor", 0.5, 0.0, 1.0);
        attrCheapEvery = b.comment("Control 60: una de cada tantas tecnicas sale rebajada.")
                .defineInRange("cheap_technique_every", 5, 2, 1000);
        attrCheapFactor = b.comment("Control 60: coste de esa tecnica.")
                .defineInRange("cheap_technique_factor", 0.5, 0.0, 1.0);
        attrBackAlertRadius = b.comment("Percepcion 90: distancia a la que avisa de quien te ataca por la espalda.")
                .defineInRange("back_alert_radius", 10.0, 1.0, 64.0);
        b.pop();
        b.comment("Comparacion con el enemigo. Los ref_ son el valor que cuenta como 100 en el hexagono del rival.").push("compare");
        cmpRefDamage = b.comment("Dano por golpe (con su escala de Nen).")
                .defineInRange("ref_damage", 32.0, 1.0, 100000.0);
        cmpRefHealth = b.comment("Vida contando lo que frena su aura.")
                .defineInRange("ref_effective_health", 1500.0, 1.0, 1000000.0);
        cmpRefSpeedMin = b.comment("Velocidad que cuenta como 0.")
                .defineInRange("ref_speed_min", 0.2, 0.0, 10.0);
        cmpRefSpeedMax = b.comment("Velocidad que cuenta como 100.")
                .defineInRange("ref_speed_max", 0.8, 0.01, 10.0);
        cmpRefAura = b.comment("Aura maxima.")
                .defineInRange("ref_aura", 680.0, 1.0, 100000.0);
        cmpAuraPerHatsu = b.comment("Los mentores no gastan aura: su Aura sale del dano de su Hatsu por esto.")
                .defineInRange("aura_per_hatsu_damage", 4.0, 0.0, 1000.0);
        cmpRefCast = b.comment("Ticks entre tecnicas que cuentan como 100 de Control.")
                .defineInRange("ref_cast_ticks", 30.0, 1.0, 72000.0);
        cmpRefFollow = b.comment("Distancia a la que te detecta.")
                .defineInRange("ref_follow", 64.0, 1.0, 2048.0);
        cmpFoeHits = b.comment("Golpes por segundo que se le suponen al rival.")
                .defineInRange("foe_hits_per_second", 1.0, 0.0, 20.0);
        cmpMyHits = b.comment("Golpes por segundo que se te suponen a ti.")
                .defineInRange("player_hits_per_second", 1.5, 0.0, 20.0);
        cmpEasy = b.comment("(tiempo en matarlo / tiempo en que te mata) por debajo de esto: Pan comido.")
                .defineInRange("easy_below", 0.25, 0.0, 1000.0);
        cmpGood = b.comment("Por debajo de esto: Favorable.")
                .defineInRange("good_below", 0.75, 0.0, 1000.0);
        cmpEven = b.comment("Por debajo de esto: Renido.")
                .defineInRange("even_below", 2.0, 0.0, 1000.0);
        cmpHard = b.comment("Por debajo de esto: Peligroso. Por encima: Huye.")
                .defineInRange("hard_below", 6.0, 0.0, 1000.0);
        cmpHiddenBelow = b.comment("Con menos Percepcion que esto no lees todos sus vertices.")
                .defineInRange("hidden_below", 60, 0, 100);
        b.pop();
        b.pop();

        b.comment("Arco 2 de la historia: las mafias y el talisman.").push("underworld");
        storyJobs = b.comment("Capitulo 2: encargos (de la mafia o de la Asociacion) para hacerte un nombre.")
                .defineInRange("jobs_needed", 3, 0, 1000);
        storyXpPerChapter = b.comment("XP de Cazador al cerrar el capitulo n: n por esto.")
                .defineInRange("xp_per_chapter", 40, 0, 100000);
        storyJennyPerChapter = b.comment("Jenny al cerrar el capitulo n: n por esto.")
                .defineInRange("jenny_per_chapter", 250, 0, 1000000);
        storyFinalJenny = b.comment("Jenny extra al acabar el arco.")
                .defineInRange("final_jenny", 5000, 0, 10000000);
        storyRadius = b.comment("Distancia a la que se considera que has huido de un combate de historia.")
                .defineInRange("encounter_radius", 48.0, 16.0, 256.0);
        storyFleeSeconds = b.comment("Segundos para volver antes de perder el combate.")
                .defineInRange("flee_seconds", 6, 1, 600);
        storyMaxSeconds = b.comment("Duracion maxima de un combate de historia.")
                .defineInRange("max_seconds", 600, 30, 7200);
        storyRetrySeconds = b.comment("Espera antes de repetir un combate de historia perdido al volver a entrar en su lugar.")
                .defineInRange("retry_seconds", 20, 0, 3600);
        caravanHealth = b.comment("Capitulo 5: vida del carretero.")
                .defineInRange("caravan_health", 100.0, 1.0, 100000.0);
        caravanTaken = b.comment("Capitulo 5: parte del dano que recibe el carretero.")
                .defineInRange("caravan_damage_taken", 0.35, 0.0, 10.0);
        caravanRestSeconds = b.comment("Capitulo 5: descanso entre oleadas.")
                .defineInRange("caravan_rest_seconds", 8, 1, 600);
        caravanRestHeal = b.comment("Capitulo 5: vida que recupera el carretero en cada descanso (0-1).")
                .defineInRange("caravan_rest_heal", 0.3, 0.0, 1.0);
        workshopSeconds = b.comment("Capitulo 7: tiempo para romper las maquinas.")
                .defineInRange("workshop_seconds", 120, 10, 3600);
        workshopMachines = b.comment("Capitulo 7: maquinas de extraccion.")
                .defineInRange("workshop_machines", 4, 1, 8);
        workshopHeal = b.comment("Capitulo 7: vida que recupera Polo el Carmesi por segundo con maquinas en pie (0-1).")
                .defineInRange("workshop_heal", 0.04, 0.0, 1.0);
        workshopTaken = b.comment("Capitulo 7: parte del dano que recibe Polo el Carmesi con maquinas en pie.")
                .defineInRange("workshop_damage_taken", 0.35, 0.0, 10.0);
        auctionDeposit = b.comment("Capitulo 8: fianza para pujar. A cambio, la casa pelea contigo.")
                .defineInRange("auction_deposit", 1000, 0, 1000000);
        nodesTaken = b.comment("Capitulo 9: parte del dano que reciben los enemigos hasta que abres los nodos.")
                .defineInRange("nodes_damage_taken", 0.08, 0.0, 10.0);
        nodesOpenDealt = b.comment("Capitulo 9: multiplicador de tu dano con los nodos abiertos.")
                .defineInRange("nodes_open_damage", 2.0, 0.0, 100.0);
        heartPhaseAt = b.comment("Capitulo 10: vida a la que el Corazon usa el talisman (0-1).")
                .defineInRange("heart_phase_two_at", 0.45, 0.05, 0.95);
        heartPhaseHeal = b.comment("Capitulo 10: vida con la que empieza su segunda fase (0-1).")
                .defineInRange("heart_phase_two_health", 0.75, 0.05, 1.0);
        heartOpenSeconds = b.comment("Capitulo 10: segundos con los nodos abiertos.")
                .defineInRange("heart_open_seconds", 10, 1, 600);
        heartClosedSeconds = b.comment("Capitulo 10: segundos con los nodos cerrados. Es el momento de pegarle.")
                .defineInRange("heart_closed_seconds", 8, 1, 600);
        heartOpenTaken = b.comment("Capitulo 10: parte del dano que recibe con los nodos abiertos.")
                .defineInRange("heart_open_damage_taken", 0.35, 0.0, 10.0);
        heartOpenDealt = b.comment("Capitulo 10: multiplicador de su dano con los nodos abiertos.")
                .defineInRange("heart_open_damage", 1.3, 0.0, 100.0);
        heartClosedTaken = b.comment("Capitulo 10: multiplicador del dano que recibe con los nodos cerrados.")
                .defineInRange("heart_closed_damage_taken", 1.6, 0.0, 100.0);
        endingRep = b.comment("Final: reputacion que ganas con el bando al que entregas el talisman.")
                .defineInRange("ending_reputation", 100, 0, 100000);
        endingAssocXp = b.comment("Final Asociacion: multiplicador de la XP de los contratos.")
                .defineInRange("ending_association_contract_xp", 1.25, 1.0, 100.0);
        endingFamilyJenny = b.comment("Final familias: multiplicador del Jenny de encargos y contratos.")
                .defineInRange("ending_families_contract_jenny", 1.5, 1.0, 100.0);
        b.comment("Ojo de Aura: el talisman que abre los nodos del cuerpo.").push("aura_eye");
        eyeOpenSeconds = b.comment("Segundos con los nodos abiertos.")
                .defineInRange("open_seconds", 20, 1, 3600);
        eyeAura = b.comment("Multiplicador del aura maxima con los nodos abiertos.")
                .defineInRange("open_aura", 1.5, 1.0, 100.0);
        eyeCost = b.comment("Multiplicador del coste de las tecnicas con los nodos abiertos.")
                .defineInRange("open_cost", 0.5, 0.0, 10.0);
        eyeClosedSeconds = b.comment("Segundos sin regenerar aura al cerrarse los nodos.")
                .defineInRange("closed_seconds", 40, 0, 3600);
        eyeRestSeconds = b.comment("Segundos de reposo, contados desde que recuperas la regeneracion.")
                .defineInRange("rest_seconds", 300, 0, 86400);
        eyeUnsealedAura = b.comment("Sin sellar (final propio): multiplicador del aura maxima.")
                .defineInRange("unsealed_aura", 2.0, 1.0, 100.0);
        eyeUnsealedClosedSeconds = b.comment("Sin sellar (final propio): segundos sin regenerar.")
                .defineInRange("unsealed_closed_seconds", 60, 0, 3600);
        b.pop();
        b.pop();

        b.comment("Arco 4: el Palacio y el renacer.").push("rebirth");
        firstPatienceSeconds = b.comment("Segundos que la flor del Palacio se queda cerrada dejandose pegar.")
                .defineInRange("first_patience_seconds", 30, 1, 600);
        firstPatienceHits = b.comment("Golpes con los que empieza antes a pelear.")
                .defineInRange("first_patience_hits", 12, 1, 1000);
        firstRestSeconds = b.comment("Segundos que te deja para curarte despues de beber.")
                .defineInRange("first_rest_seconds", 7, 0, 600);
        rebirthXp = b.comment("Multiplicador de la XP de Cazador hasta volver al nivel que tenias.")
                .defineInRange("xp_until_former_level", 2.0, 1.0, 100.0);
        rebirthJenny = b.comment("Parte del Jenny que conservas.")
                .defineInRange("jenny_kept", 0.5, 0.0, 1.0);
        rebirthGearLimit = b.comment("Quien ha renacido necesita rango para usar reliquias, viales y objetos potentes del mod.")
                .define("gear_needs_rank", true);
        b.pop();

        b.comment("Isla de Porpora (arco 3). Las listas _1 a _6 van por zona: pradera, bosque, sierra, costa, pantano y altiplano.")
                .push("island");
        b.push("foes");
        islandFoeLevel = ints(b, "level", "Nivel de Cazador de los enemigos.", 1, 100, 30, 34, 38, 42, 46, 50);
        islandFoeHealth = doubles(b, "health", "Multiplicador de su vida.", 0.6, 0.7, 0.8, 0.9, 1.0, 1.1);
        islandFoeDamage = doubles(b, "damage", "Multiplicador de su dano.", 0.45, 0.5, 0.55, 0.62, 0.7, 0.8);
        islandFoeJenny = ints(b, "jenny", "Jenny al vencer a uno.", 0, 1000000, 40, 60, 85, 115, 150, 200);
        islandCardChance = b.comment("Probabilidad de que suelte la carta de su zona.")
                .defineInRange("card_chance", 0.04, 0.0, 1.0);
        islandMaxFoes = b.comment("No aparecen mas si ya hay estos cerca (48 bloques).")
                .defineInRange("max_nearby", 4, 0, 200);
        islandMaxFoesArea = b.comment("Ni si ya hay estos en la zona (128 bloques).")
                .defineInRange("max_area", 16, 0, 1000);
        b.pop();
        b.push("economy");
        islandContractKills = b.comment("Enemigos que pide un contrato de caza aceptado en la isla.")
                .defineInRange("contract_kills", 6, 1, 100);
        islandContractCrystals = b.comment("Cristales de Nen en bruto que pide una entrega aceptada en la isla.")
                .defineInRange("contract_crystals", 12, 1, 64);
        islandContractMult = b.comment("Multiplicador de XP y Jenny de esos contratos.")
                .defineInRange("contract_reward", 1.25, 0.0, 100.0);
        islandTravelCost = b.comment("Jenny por viajar desde una poblacion a otro lugar de la isla.")
                .defineInRange("travel_cost", 200, 0, 1000000);
        b.pop();
        b.comment("Entrenamientos. Los valores _1, _2 y _3 son bronce, plata y oro.").push("training");
        trainEffort = ints(b, "effort", "Esfuerzo del atributo. No cuenta para el tope diario.", 0, 100000, 50, 100, 150);
        trainJenny = ints(b, "jenny", "Jenny del premio.", 0, 1000000, 200, 400, 700);
        trainJennyPerZone = b.comment("Jenny extra por cada zona mas alla de la primera.")
                .defineInRange("jenny_per_zone", 0.25, 0.0, 10.0);
        raceSeconds = ints(b, "race_seconds", "Carrera: segundos para cada premio.", 1, 3600, 90, 72, 58);
        huntEchoes = ints(b, "hunt_echoes", "Caceria: ecos encontrados.", 1, 100, 4, 6, 8);
        huntSeconds = b.defineInRange("hunt_time", 100, 5, 3600);
        quarryRocks = ints(b, "quarry_rocks", "Cantera: rocas rotas.", 1, 1000, 6, 9, 12);
        quarrySeconds = b.defineInRange("quarry_time", 60, 5, 3600);
        quarryRockHealth = b.comment("Cantera: golpes con todo el brazo y con aura que aguanta una roca.")
                .defineInRange("quarry_rock_health", 14.0, 1.0, 1000.0);
        quarryNoAura = b.comment("Cantera: lo que vale un golpe sin Ren ni Ryu.")
                .defineInRange("quarry_no_aura", 0.35, 0.0, 1.0);
        beachPosture = ints(b, "beach_posture", "Playa: aguante que te queda al final (%).", 1, 100, 1, 35, 65);
        beachSeconds = b.defineInRange("beach_time", 60, 5, 3600);
        beachHit = b.comment("Playa: aguante que quita un balonazo sin Ten ni Resistencia (%).")
                .defineInRange("beach_hit", 20.0, 0.0, 100.0);
        swampAura = ints(b, "swamp_aura", "Cienaga: aura que te queda al encender el ultimo farol (%).", 1, 100, 1, 25, 45);
        swampSeconds = b.defineInRange("swamp_time", 120, 5, 3600);
        swampDrain = b.comment("Cienaga: aura que se escapa por segundo (%).")
                .defineInRange("swamp_drain", 1.0, 0.0, 100.0);
        swampLampCost = b.comment("Cienaga: aura que cuesta encender un farol (%).")
                .defineInRange("swamp_lamp", 6.0, 0.0, 100.0);
        windSeconds = ints(b, "wind_seconds", "Corriente: segundos dentro del circulo con Ren.", 1, 3600, 12, 20, 27);
        windTotalSeconds = b.defineInRange("wind_time", 40, 5, 3600);
        windPush = b.comment("Corriente: fuerza del viento.")
                .defineInRange("wind_push", 0.075, 0.0, 5.0);
        b.pop();
        b.pop();

        b.comment("Los enemigos corrientes suben de nivel con quien se enfrenta a ellos, mucho mas despacio que el").push("foe_growth");
        foePerPlayerLevel = b.comment("Niveles que suben por cada nivel del jugador, desde que empiezan a salir (0 = no crecen)")
                .defineInRange("per_player_level", 0.2, 0.0, 1.0);
        foeAwakenLevel = b.comment("Nivel al que despiertan el Nen los que empezaron sin el")
                .defineInRange("awaken_level", 12, 1, 101);
        foeHealthGrowth = b.comment("Cuanto aguantan segun su nivel: nivel elevado a este numero. Sube deprisa al principio y luego casi nada",
                        "(0.4 = a nivel 21 aguantan 3,4 veces lo que a nivel 1). Subirlo hace que ni a nivel 100 caigan de un golpe")
                .defineInRange("health_growth", 0.4, 0.0, 3.0);
        foeDamagePerLevel = b.comment("Cuanto mas pegan por nivel, aparte de lo que ya anade el Nen")
                .defineInRange("damage_per_level", 0.15, 0.0, 10.0);
        foeIslandMargin = b.comment("Porpora: niveles que hay que sacarle a una zona para que sus enemigos empiecen a crecer")
                .defineInRange("island_margin", 20, 0, 100);
        foeXpPerLevel = b.comment("XP de Cazador extra al vencer a un enemigo del mod, por cada nivel suyo")
                .defineInRange("xp_per_level", 0.5, 0.0, 100.0);
        b.comment("Los que salen sueltos por el mundo. Los de un campamento, un sitio con guardia, un suceso, la historia o Porpora no cuentan aqui").push("loose");
        looseBornPerLevel = b.comment("Niveles que suben por cada nivel del jugador los que nacen con Nen. Los de la calle siguen con per_player_level")
                .defineInRange("born_per_player_level", 0.4, 0.0, 1.0);
        looseHealth = b.comment("Vida de los que nacen con Nen").defineInRange("health", 1.1, 0.1, 10.0);
        looseDamage = b.comment("Golpe de los que nacen con Nen").defineInRange("damage", 1.2, 0.1, 10.0);
        looseForgives = b.comment("Cuanto se les baja la vida para compensar que su Ten mejora (1 = todo, 0 = nada: cada vez cuesta mas vencerlos)")
                .defineInRange("ten_forgiven", 0.5, 0.0, 1.0);
        looseXpPerLevel = b.comment("XP de Cazador extra al vencer a cualquiera que salga suelto, por cada nivel suyo").defineInRange("xp_per_level", 1.0, 0.0, 100.0);
        b.pop();
        b.comment("Niveles que suben por cada nivel del jugador los que tienen su propio ritmo").push("own");
        Object[][] own = {{"despierta_contigo", 0.4}, {"veterano_mafia", 0.5}, {"escudo_nen", 0.5}, {"perseguidor_nen", 0.5}, {"tirador_nen", 0.5}};
        for (Object[] o : own) foeOwnGrowth.put((String) o[0], b.defineInRange((String) o[0], (double) o[1], 0.0, 1.0));
        b.pop();
        b.comment("Cuanto sube su golpe cuando usan su tecnica (1.0 = el doble)").push("fury");
        foeFuryEnhancer = b.defineInRange("enhancer", 1.0, 0.0, 10.0);
        foeFuryTransmuter = b.defineInRange("transmuter", 0.8, 0.0, 10.0);
        foeFurySpecialist = b.defineInRange("specialist", 1.0, 0.0, 10.0);
        b.pop();
        foeBlast = b.comment("Dano de la explosion de un Emisor, en partes de su golpe").defineInRange("emitter_blast", 1.0, 0.0, 10.0);
        b.pop();

        b.comment("Cartas del Libro: cuanto duran y cuanto hacen").push("cards");
        b.comment("Segundos que dura cada carta").push("seconds");
        Object[][] seconds = {{"ward", 60}, {"mirror", 10}, {"lesson", 300}, {"insight", 20}, {"beast_guardian", 60},
                {"beast_phoenix", 300}, {"cosmetic_petals", 60}, {"cosmetic_crown", 180}};
        for (Object[] s : seconds) cardSeconds.put((String) s[0], b.defineInRange((String) s[0], (int) s[1], 1, 3600));
        b.pop();
        cardMagnetRadius = b.comment("Bloques a los que llega el Iman").defineInRange("magnet_radius", 24, 1, 64);
        cardInsightRadius = b.comment("Bloques a los que llega la Mirada de Cazador").defineInRange("insight_radius", 40, 1, 128);
        cardRepair = b.comment("Parte de la durabilidad que devuelven las Manos de Herrero").defineInRange("repair", 0.5, 0.0, 1.0);
        cardMirror = b.comment("Parte del dano que devuelve el Espejo").defineInRange("mirror", 0.4, 0.0, 5.0);
        cardPhoenix = b.comment("Parte de la vida con la que te levanta el Fenix").defineInRange("phoenix_health", 0.5, 0.05, 1.0);
        cardLesson = b.comment("Por cuanto se multiplica la experiencia de Cazador con la Leccion").defineInRange("lesson_xp", 1.5, 1.0, 10.0);
        cardBossLimit = b.comment("Cartas que se pueden usar en un combate con un jefe").defineInRange("per_boss_fight", 2, 0, 20);
        cardBossReward = b.comment("Cartas que da vencer a un jefe").defineInRange("boss_reward", 2, 0, 10);
        b.comment("Segundos desde que se usa una carta hasta poder repetir la misma, segun su rareza").push("recharge");
        int[] recharge = {15, 60, 120, 180, 300, 480, 720, 900, 1200};
        for (com.myhunterxh.card.CardRarity r : com.myhunterxh.card.CardRarity.values()) {
            cardRecharge.put(r, b.defineInRange(r.name().toLowerCase(java.util.Locale.ROOT), recharge[r.ordinal()], 0, 72000));
        }
        b.pop();
        b.pop();

        b.comment("El Continente Oscuro: la semilla, el aire, la presion de cada distrito, los sellos y las guaridas").push("expedition");
        vow = b.comment("El tercer acto empieza con un voto: hasta comer el fruto, solo lo que se recuerda de otras vidas y tres Hatsus del Creador").define("vow", true);
        vowStrength = b.comment("Lo que se multiplica el dano de un Hatsu propio mientras dura el voto").defineInRange("vow_strength", 1.3, 1.0, 10.0);
        seedAura = b.comment("Parte del aura maxima que cuesta regar el brote").defineInRange("seed_aura", 0.15, 0.0, 1.0);
        seedSeconds = b.comment("Segundos entre un riego y otro").defineInRange("seed_seconds", 20, 0, 3600);
        fruitAura = b.comment("Parte del aura maxima que devuelve un fruto cuando ya respiras").defineInRange("fruit_aura", 0.35, 0.0, 1.0);
        fruitSeconds = b.comment("Segundos entre un fruto y otro").defineInRange("fruit_seconds", 60, 0, 3600);
        fruitRipen = b.comment("Probabilidad de que un fruto cogido vuelva a madurar en cada tick aleatorio").defineInRange("fruit_ripen", 0.12, 0.0, 1.0);
        rootDamage = b.comment("Arco de la semilla: vida maxima que quita una raiz del Corazon Escarlata").defineInRange("root_damage", 0.12, 0.0, 1.0);
        rootEvery = b.comment("Arco de la semilla: ticks entre una raiz y otra").defineInRange("root_every", 90, 40, 1200);
        islandMemory = b.comment("Porpora te recuerda: vida y dano de mas de sus enemigos y jefes por cada vez que has renacido")
                .defineInRange("island_memory", 0.10, 0.0, 5.0);
        airDamage = b.comment("Vida maxima que quita cada segundo el aire del Continente sin haber comido el fruto").defineInRange("air_damage", 0.10, 0.0, 1.0);
        pressureSeconds = ints(b, "pressure_seconds", "Segundos que tarda la presion en llenarse sin lo que la aguanta, del primer distrito al noveno",
                5, 3600, 120, 105, 95, 85, 75, 65, 60, 55, 50);
        pressureRelief = b.comment("Segundos que tarda la presion en vaciarse con la tecnica puesta").defineInRange("pressure_relief", 12, 1, 600);
        pressureDamage = b.comment("Vida maxima que quita la presion cada segundo cuando esta llena").defineInRange("pressure_damage", 0.04, 0.0, 1.0);
        pressureAura = b.comment("Aura maxima que quita la presion cada segundo cuando esta llena").defineInRange("pressure_aura", 0.05, 0.0, 1.0);
        sealSeconds = ints(b, "seal_seconds", "Segundos que hay que aguantar junto a un sello, del primer distrito al sexto", 1, 600, 10, 12, 14, 16, 18, 20);
        trialSeconds = ints(b, "trial_seconds", "Segundos que dura cada guarida: Brion, Hellbell, Ai, Pap, Zobae, Tizne, Caribdis y Nana", 10, 900, 70, 75, 80, 85, 95, 85, 90, 100);
        trialDamage = doubles(b, "trial_damage", "Vida maxima que quita un golpe entero de cada guarida, antes de tu defensa", 0.42, 0.48, 0.50, 0.56, 0.60, 0.54, 0.56, 0.62);
        crustSeconds = b.comment("Las Fraguas: segundos con la misma postura hasta que la ceniza se hace costra").defineInRange("crust_seconds", 14, 1, 600);
        pulseShare = b.comment("La Tierra Viva: parte de la presion que sube al moverse en un latido, y que baja al quedarse quieto").defineInRange("pulse_share", 0.34, 0.0, 1.0);
        callSeconds = b.comment("Puertas de la Segunda Muralla: segundos para contestar cada tecnica").defineInRange("call_seconds", 8, 1, 120);
        memoryReach = b.comment("A cuantos bloques se nota un recuerdo").defineInRange("memory_reach", 130, 16, 512);
        memoryJenny = b.comment("Jenny por encontrar los siete recuerdos de un distrito").defineInRange("memory_jenny", 5000, 0, 1_000_000);
        districtXp = b.comment("XP de Cazador por liberar el primer distrito; cada uno da esto por su numero").defineInRange("district_xp", 2500, 0, 1_000_000);
        districtJenny = b.comment("Jenny por liberar el primer distrito; cada uno da esto por su numero").defineInRange("district_jenny", 400, 0, 1_000_000);
        b.pop();

        b.comment("Los minerales de cada prestigio, el Equipo del Cazador y el temple").push("prestige");
        veinChance = b.comment("Probabilidad de que un trozo de mundo (16x16) tenga una veta del mineral que le toca")
                .defineInRange("vein_chance", 0.5, 0.0, 1.0);
        beltBelow = b.comment("Faja de viales: bebe cuando el aura baja de esta parte").defineInRange("belt_below", 0.20, 0.0, 1.0);
        beltAura = b.comment("Faja de viales: parte del aura maxima que devuelve un vial cargado").defineInRange("belt_aura", 0.25, 0.0, 1.0);
        beltSeconds = b.comment("Faja de viales: segundos entre un vial y otro").defineInRange("belt_seconds", 45, 1, 3600);
        forgeRepairSeconds = b.comment("Fragua de bolsillo: segundos por cada punto de durabilidad que repara").defineInRange("repair_seconds", 6, 1, 3600);
        beaconSeconds = b.comment("Baliza de eco: segundos entre un viaje y otro").defineInRange("beacon_seconds", 300, 0, 86400);
        loadoutSeconds = b.comment("Memoria de combate: segundos entre un cambio de barra y otro").defineInRange("loadout_seconds", 5, 0, 3600);
        trackerRadius = b.comment("Ojo rastreador: a cuantos bloques encuentra una presa sin estudiar").defineInRange("tracker_radius", 48, 8, 128);
        temperStep = b.comment("Temple: lo que mejora una pieza con cada grado").defineInRange("temper_step", 0.05, 0.0, 1.0);
        temperCost = b.comment("Temple: minerales que cuesta cada grado").defineInRange("temper_cost", 2, 1, 64);
        b.pop();

        b.comment("La caza: el cuerpo de la presa, los minijuegos y lo que se gana").push("hunt");
        huntGames = b.comment("Minijuegos para sacar cada parte. Con false, cada parte sale a media nota sin jugar")
                .define("minigames", true);
        huntNeedsMark = b.comment("Los animales y monstruos corrientes solo dejan su cuerpo si alguien los ha marcado antes")
                .define("common_prey_needs_mark", true);
        huntMarkLook = b.comment("Marca de caza: ticks que hay que mirar a la presa con Gyo hasta que se cierra el circulo").defineInRange("mark_look_ticks", 40, 1, 200);
        huntMarkSeconds = b.comment("Marca de caza: segundos que dura").defineInRange("mark_seconds", 600, 10, 86400);
        huntMarkMax = b.comment("Marca de caza: cuantas presas puede tener marcadas alguien a la vez").defineInRange("mark_max", 6, 1, 64);
        huntMarkHerd = b.comment("Marca de manada: a cuantos bloques de la primera se marcan las de su especie").defineInRange("mark_herd_radius", 16, 1, 64);
        huntKnifePreys = b.comment("Presas que aguanta un cuchillo de caza mientras no se tiene el Gyo. Con el, se gasta un uso por parte")
                .defineInRange("knife_preys_without_gyo", 4, 1, 100);
        huntBodySeconds = b.comment("Segundos que dura el cuerpo de una presa").defineInRange("body_seconds", 240, 10, 3600);
        huntMaxBodies = b.comment("Cuerpos que puede haber juntos (a 24 bloques). Con el sitio lleno se va el que menos vale").defineInRange("max_bodies", 12, 1, 200);
        huntSpoil = b.comment("Cuanta nota se pierde si toda la vida se le ha quitado de la forma que estropea esa parte")
                .defineInRange("spoil", 0.6, 0.0, 1.0);
        huntWeaponClean = b.comment("Parte del dano de un arma de caza que no estropea nada").defineInRange("weapon_clean", 0.6, 0.0, 1.0);
        huntSkinningSteady = b.comment("Lo que ensancha las zonas buenas el hacha con la aplicacion Despellejar")
                .defineInRange("skinning_steady", 0.2, 0.0, 1.0);
        huntStudiesPerReward = b.comment("Especies corrientes que hay que estudiar por cada punto. Las alfas y los colosos valen uno cada una")
                .defineInRange("studies_per_reward", 3, 1, 100);
        huntXp = ints(b, "part_xp", "XP de Cazador por una pieza de esa letra (de D a SS).", 0, 100000, 2, 4, 8, 16, 30, 50);
        huntJenny = ints(b, "pouch_jenny", "Jenny de una bolsa, segun la letra (de D a SS).", 0, 1000000, 20, 50, 120, 250, 500, 900);
        huntReputation = ints(b, "badge_reputation", "Reputacion por entregar una insignia, segun la letra (de D a SS).", 0, 1000, 1, 2, 4, 7, 10, 15);
        b.comment("Las seis bestias alfa de Porpora").push("alphas");
        alphaMargin = b.comment("Niveles por debajo del tuyo que tiene una alfa, sin bajar nunca del de su zona")
                .defineInRange("level_margin", 10, 0, 100);
        alphaHealth = b.comment("Vida de partida").defineInRange("health", 45.0, 1.0, 100000.0);
        alphaHealthPerLevel = b.comment("Vida por nivel").defineInRange("health_per_level", 1.05, 0.0, 1000.0);
        alphaDamage = b.comment("Golpe de partida").defineInRange("damage", 10.0, 0.0, 1000.0);
        alphaDamagePerLevel = b.comment("Golpe por nivel").defineInRange("damage_per_level", 0.14, 0.0, 100.0);
        alphaRest = b.comment("Ticks entre dos golpes (dos tercios por debajo de media vida)").defineInRange("rest_ticks", 26, 4, 400);
        alphaBackMinutes = b.comment("Minutos de juego hasta que vuelve una alfa vencida").defineInRange("back_minutes", 20, 0, 10000);
        alphaXpPerLevel = b.comment("XP de Cazador al vencer a una, por nivel suyo").defineInRange("xp_per_level", 1.5, 0.0, 1000.0);
        alphaHatsuMost = b.comment("Parte de su vida que le quitan como mucho entre todos los Hatsus en un segundo (1: sin tope)").defineInRange("hatsu_per_second", 0.1, 0.01, 1.0);
        b.pop();
        b.comment("Lo que da cada armadura de caza entera, con las cuatro piezas en SS").push("gear");
        huntBeastDamage = b.comment("Fiera: dano de los golpes").defineInRange("beast_damage", 0.16, 0.0, 5.0);
        huntScaleKnockback = b.comment("Escama: resistencia al empuje").defineInRange("scale_knockback", 0.6, 0.0, 1.0);
        huntSilkSpeed = b.comment("Seda: velocidad").defineInRange("silk_speed", 0.16, 0.0, 5.0);
        huntSpecterAura = b.comment("Espectro: aura maxima").defineInRange("specter_aura", 0.20, 0.0, 5.0);
        huntGradeShare = doubles(b, "grade_share", "Parte de eso que da una letra (de D a SS).", 0.15, 0.30, 0.45, 0.65, 0.82, 1.0);
        b.pop();
        b.comment("Instintos de las bestias alfa").push("instincts");
        instinctEmberSeconds = b.comment("Ascua: segundos sin que el fuego te haga dano").defineInRange("ember_seconds", 8, 1, 600);
        instinctEmberRecharge = b.comment("Ascua: segundos hasta que vuelve a protegerte").defineInRange("ember_recharge", 45, 0, 3600);
        instinctTrailRadius = b.comment("Rastro: bloques a los que ves a quien tu has herido").defineInRange("trail_radius", 32, 1, 128);
        instinctClaw = b.comment("Zarpa: dano extra del primer golpe a quien no te ha visto").defineInRange("claw_bonus", 0.35, 0.0, 10.0);
        instinctShell = b.comment("Caparazon: parte del dano de un proyectil que paras agachado").defineInRange("shell_guard", 0.4, 0.0, 1.0);
        instinctTremorRadius = b.comment("Temblor: bloques a los que notas lo que se mueve, agachado").defineInRange("tremor_radius", 20, 1, 64);
        b.pop();
        b.pop();

        b.comment("Jefes de Greed Island y Porpora: aura, ritmo y avisos").push("boss_fight");
        bossCues = b.comment("Pinta en el suelo donde va a caer cada golpe de un jefe")
                .define("ground_cues", true);
        bossWindup = b.comment("Cuanto duran los avisos: 1.0 = normal, mas alto = mas tiempo para esquivar")
                .defineInRange("windup_multiplier", 1.0, 0.5, 3.0);
        bossThinkTicks = b.comment("Ticks que un jefe se lo piensa entre dos ataques (menos en fases altas y en Porpora)")
                .defineInRange("think_ticks", 24, 4, 200);
        bossMinLevel = b.comment("Nivel minimo de cualquier jefe; si el tuyo es mayor, usa el tuyo. Los de Greed Island tienen ademas el suyo, de 39 a 50")
                .defineInRange("min_level", 20, 20, 100);
        bossGuard = b.comment("Parte del dano que para su aura mientras pelea")
                .defineInRange("aura_guard", 0.80, 0.0, 0.99);
        bossOpenGuard = b.comment("Parte del dano que para justo despues de fallar o acabar un ataque")
                .defineInRange("open_guard", 0.70, 0.0, 0.99);
        bossStaggerGuard = b.comment("Parte del dano que para aturdido")
                .defineInRange("stagger_guard", 0.50, 0.0, 0.99);
        b.pop();

        b.comment("Los golpes letales: los de las Calamidades, los dos gigantes y los siete jefes en su version fuerte").push("doom");
        doomOn = b.comment("Que los haya. Sin ellos, esos combates son como antes").define("enabled", true);
        doomShare = b.comment("Parte de la vida maxima que quitan, sin que valga ninguna defensa: con 1 o mas tumban aunque se tenga la vida entera")
                .defineInRange("share", 2.0, 0.05, 100.0);
        doomSeconds = b.comment("Segundos entre uno y otro de los siete jefes").defineInRange("boss_seconds", 35, 5, 3600);
        b.pop();

        b.comment("El clan que funda quien juega (el linaje va en «clan»).").push("own_clan");
        clanRebirths = b.comment("Veces que hay que haber renacido para fundarlo.").defineInRange("rebirths", 0, 0, 100);
        clanCost = b.comment("Jenny que cuesta fundarlo.").defineInRange("cost", 4_000, 0, 100_000_000);
        huntmasterPays = ints(b, "huntmaster_pays", "Lo que paga Mauro por una pieza de caza, segun la letra (de D a SS).", 0, 1000000, 8, 25, 70, 200, 500, 1200);
        huntmasterLodge = b.comment("Lo que sube ese precio con cada nivel del Pabellon de Caza.").defineInRange("huntmaster_per_lodge", 0.15, 0.0, 10.0);
        huntmasterDay = b.comment("Piezas que compra Mauro en un dia del clan.").defineInRange("huntmaster_per_day", 20, 0, 10000);
        escortShareLeast = b.comment("Quien va contigo: parte de lo que pegas tu que pega, sin entrenar.").defineInRange("escort_share_least", 0.10, 0.0, 1.0);
        escortShareMost = b.comment("La misma parte con los seis atributos a 100.").defineInRange("escort_share_most", 0.25, 0.0, 1.0);
        escortBlowsLeast = b.comment("Golpes que aguanta sin entrenar.").defineInRange("escort_blows_least", 8, 1, 1000);
        escortBlowsMost = b.comment("Golpes que aguanta con los seis atributos a 100.").defineInRange("escort_blows_most", 20, 1, 1000);
        escortKnack = b.comment("Ticks entre una vez y otra que hace lo suyo, segun su tipo.").defineInRange("escort_knack", 240, 20, 72000);
        escortAura = b.comment("Parte del aura maxima que devuelve alguien Especialista.").defineInRange("escort_aura", 0.05, 0.0, 1.0);
        escortRest = b.comment("Segundos sin pelear que tarda en recuperarse de un golpe.").defineInRange("escort_rest", 2, 1, 3600);
        escortHurtDays = b.comment("Dias del clan que descansa si no puede mas.").defineInRange("escort_hurt_days", 1, 0, 100);
        escortLearnFoes = b.comment("Enemigos que tienen que caer a su lado para que suba un punto.").defineInRange("escort_learn_foes", 12, 1, 100000);
        escortLearnDaily = b.comment("Puntos que puede subir asi en un dia del clan.").defineInRange("escort_learn_daily", 3, 0, 100);
        clanGoods = b.comment("Multiplica lo que producen los oficios.").defineInRange("goods_mult", 1.0, 0.0, 100.0);
        clanPay = b.comment("Multiplica los Jenny de encargos y expediciones.").defineInRange("pay_mult", 1.0, 0.0, 100.0);
        clanBuildRate = b.comment("Bloques por segundo que pone un constructor normal.").defineInRange("build_rate", 2.0, 0.1, 1000.0);
        b.pop();

        b.comment("Fundirse con una bestia de Nen").push("fusion");
        fusionSeconds = b.comment("Segundos que dura con poca armonia.").defineInRange("seconds", 30, 1, 3600);
        fusionLongSeconds = b.comment("Segundos que dura desde «third_harmony».").defineInRange("long_seconds", 60, 1, 3600);
        fusionWait = b.comment("Segundos de espera al separarse.").defineInRange("wait_seconds", 300, 0, 86400);
        fusionHarmony = b.comment("Armonia que hace falta para fundirse.").defineInRange("harmony", 40, 0, 100);
        fusionPowerHarmony = b.comment("Armonia que abre el poder de la pareja.").defineInRange("power_harmony", 60, 0, 100);
        fusionThirdHarmony = b.comment("Armonia que abre el tercer ataque y la fusion larga.").defineInRange("third_harmony", 80, 0, 100);
        fusionFinishHarmony = b.comment("Armonia que abre el remate.").defineInRange("finish_harmony", 100, 0, 100);
        fusionDamage = b.comment("Multiplica todo el dano de la fusion.").defineInRange("damage", 1.35, 0.0, 100.0);
        fusionRest = b.comment("Multiplica todas las recargas de la fusion.").defineInRange("recharge", 1.0, 0.0, 100.0);
        fusionBossShare = b.comment("Parte de lo que dura contra un jefe lo que para, mueve de sitio, desarma o deja un estado.").defineInRange("boss_share", 0.33, 0.0, 1.0);
        fusionSeparateHealth = b.comment("Parte de la vida con la que se sigue si te tumban fundido.").defineInRange("separate_health", 0.25, 0.0, 1.0);
        fusionCut = b.comment("Rafaga: parte de tu vida que tiene que quitar un golpe para cortarla.").defineInRange("rush_cut", 0.10, 0.0, 1.0);
        fusionRushWind = b.comment("Rafaga: ticks de arranque.").defineInRange("rush_windup_ticks", 10, 0, 200);
        fusionRushTicks = b.comment("Rafaga: ticks de golpes.").defineInRange("rush_ticks", 30, 2, 400);
        fusionRushRest = b.comment("Rafaga: segundos de recarga.").defineInRange("rush_seconds", 5.0, 0.0, 600.0);
        fusionClashTicks = b.comment("Choque de rafagas: ticks que dura.").defineInRange("clash_ticks", 60, 10, 600);
        fusionClashBeat = b.comment("Choque de rafagas: ticks entre dos compases.").defineInRange("clash_beat_ticks", 12, 6, 100);
        fusionClashBoss = b.comment("Choque de rafagas: compases que acierta un jefe.").defineInRange("clash_boss_beats", 3, 0, 100);
        fusionStopTicks = b.comment("Remate del Pegaso: ticks que se para el tiempo.").defineInRange("stop_ticks", 60, 1, 600);
        fusionStopCap = b.comment("Remate del Pegaso: parte de la vida que puede quitar como mucho lo pegado con el tiempo parado.").defineInRange("stop_cap", 0.30, 0.0, 1.0);
        fusionRewindTicks = b.comment("Un paso atras: ticks que se vuelve.").defineInRange("rewind_ticks", 60, 1, 600);
        fusionAilmentTicks = b.comment("Ticks que duran los estados que dejan sus ataques.").defineInRange("ailment_ticks", 160, 1, 6000);
        fusionExposed = b.comment("Al descubierto: cuanto mas duele todo por cada nivel.").defineInRange("exposed", 0.15, 0.0, 10.0);
        b.pop();

        b.comment("La forma de cada raza: el cuervo, el murcielago, la orca y el lobo para viajar; el Armazon y Rampage para pelear").push("form");
        formHold = b.comment("Segundos que hay que mantener la tecla de la bestia antes de empezar a transformarse.").defineInRange("hold_seconds", 5.0, 0.0, 60.0);
        formTurn = b.comment("Segundos que se tarda en transformarse, quieto.").defineInRange("turn_seconds", 5.0, 0.0, 60.0);
        formStill = b.comment("Bloques que se puede mover alguien mientras tanto sin que se corte.").defineInRange("still_blocks", 0.5, 0.0, 16.0);
        formTravelSeconds = b.comment("Viaje: segundos que dura.").defineInRange("travel_seconds", 180, 1, 86400);
        formTravelWait = b.comment("Viaje: segundos de espera, desde que se vuelve.").defineInRange("travel_wait_seconds", 60, 0, 86400);
        formFightSeconds = b.comment("Pelea: segundos que dura.").defineInRange("fight_seconds", 45, 1, 3600);
        formFightWait = b.comment("Pelea: segundos de espera, desde que se vuelve.").defineInRange("fight_wait_seconds", 180, 0, 86400);
        formCrowSpeed = b.comment("Cuervo: bloques por segundo.").defineInRange("crow_speed", 12.0, 0.1, 100.0);
        formCrowRise = b.comment("Cuervo: bloques por segundo que sube al batir las alas.").defineInRange("crow_rise", 5.0, 0.0, 100.0);
        formCrowSink = b.comment("Cuervo: bloques por segundo que baja al planear.").defineInRange("crow_sink", 1.4, 0.0, 100.0);
        formCrowRain = b.comment("Cuervo: parte de lo que sube que le queda cuando llueve.").defineInRange("crow_rain", 0.5, 0.0, 1.0);
        formCallRange = b.comment("Cuervo: a cuantos bloques llega el graznido.").defineInRange("crow_call_range", 128.0, 1.0, 512.0);
        formCallSeconds = b.comment("Cuervo: segundos que se ve el sitio senalado.").defineInRange("crow_call_seconds", 12, 1, 600);
        formCallRest = b.comment("Cuervo: segundos entre dos graznidos.").defineInRange("crow_call_rest", 4, 0, 600);
        formBatSpeed = b.comment("Murcielago: bloques por segundo.").defineInRange("bat_speed", 9.0, 0.1, 100.0);
        formBatRise = b.comment("Murcielago: bloques por segundo que sube.").defineInRange("bat_rise", 4.5, 0.0, 100.0);
        formBatSink = b.comment("Murcielago: bloques por segundo que baja al planear.").defineInRange("bat_sink", 1.0, 0.0, 100.0);
        formBatShake = b.comment("Murcielago: bloques por segundo de los bandazos que da.").defineInRange("bat_shake", 1.2, 0.0, 20.0);
        formBatSun = b.comment("Murcielago: por cuanto se gasta mas deprisa al sol (2 = dura la mitad).").defineInRange("bat_sun", 2.0, 1.0, 100.0);
        formEchoRange = b.comment("Murcielago: bloques que alcanza el eco.").defineInRange("bat_echo_range", 24.0, 1.0, 128.0);
        formEchoEvery = b.comment("Murcielago: ticks entre dos ecos.").defineInRange("bat_echo_ticks", 60, 10, 1200);
        formOrcaSpeed = b.comment("Orca: bloques por segundo nadando.").defineInRange("orca_speed", 16.0, 0.1, 100.0);
        formDry = b.comment("Orca: segundos que aguanta fuera del agua.").defineInRange("orca_dry_seconds", 5, 0, 600);
        formWolfSpeed = b.comment("Lobo: bloques por segundo corriendo.").defineInRange("wolf_speed", 13.0, 0.1, 100.0);
        formWolfJump = b.comment("Lobo: bloques que salta.").defineInRange("wolf_jump", 3.0, 0.0, 32.0);
        formWolfFall = b.comment("Lobo: bloques desde los que cae sin hacerse dano.").defineInRange("wolf_fall", 12.0, 0.0, 256.0);
        formWolfSmell = b.comment("Lobo: por cuanto se multiplica la distancia a la que huele.").defineInRange("wolf_smell", 2.0, 1.0, 16.0);
        formDamage = b.comment("Pelea: por cuanto se multiplica todo lo que pegan, antes de contar el aura y el nivel como en un Hatsu.").defineInRange("damage", 1.55, 0.0, 100.0);
        formFrameDamage = doubles(b, "frame_damage", "Armazon, lo que pega: el punetazo, el puno suelto a la ida y a la vuelta, la caida de los propulsores y cada toque del rayo (son diez)", 2.1, 4.0, 2.0, 5.0, 1.5);
        formFrameRest = doubles(b, "frame_rest", "Armazon, segundos de espera: puno suelto, propulsores, cerrarse y abrir el pecho", 7.0, 9.0, 12.0, 15.0);
        formFrameReach = b.comment("Armazon: bloques a los que llegan sus punetazos.").defineInRange("frame_reach", 5.0, 1.0, 32.0);
        formFistRange = b.comment("Armazon: bloques a los que llega el puno suelto.").defineInRange("frame_fist_range", 14.0, 1.0, 64.0);
        formFrameLeap = b.comment("Armazon: bloques que salta con los propulsores.").defineInRange("frame_leap", 8.0, 0.0, 32.0);
        formFrameSlam = b.comment("Armazon: bloques alrededor a los que alcanza al caer.").defineInRange("frame_slam", 4.0, 0.0, 32.0);
        formFrameShut = b.comment("Armazon: parte que le entra de cada golpe mientras esta cerrado.").defineInRange("frame_shut", 0.3333, 0.0, 1.0);
        formFrameShutTicks = b.comment("Armazon: ticks que aguanta cerrado como mucho.").defineInRange("frame_shut_ticks", 50, 1, 1200);
        formFrameBeam = b.comment("Armazon: bloques a los que llega el rayo del pecho.").defineInRange("frame_beam_range", 16.0, 1.0, 64.0);
        formFrameCost = b.comment("Armazon: segundos de la forma que gasta abrir el pecho.").defineInRange("frame_beam_cost", 10, 0, 3600);
        formRampageDamage = doubles(b, "rampage_damage", "Rampage, lo que pega: cada mollogon del clic (son dos), lanzar a alguien, el abanico y el mordisco", 1.35, 4.0, 5.0, 6.0);
        formRampageRest = doubles(b, "rampage_rest", "Rampage, segundos de espera: agarrar, engancharse, el abanico y el atracon", 7.0, 6.0, 9.0, 14.0);
        formRampageReach = b.comment("Rampage: bloques a los que llegan los mollogones del clic.").defineInRange("rampage_reach", 4.5, 1.0, 32.0);
        formGrabRange = b.comment("Rampage: a cuantos bloques agarra.").defineInRange("rampage_grab_range", 6.0, 1.0, 32.0);
        formHookRange = b.comment("Rampage: a cuantos bloques se engancha.").defineInRange("rampage_hook_range", 18.0, 1.0, 64.0);
        formHookAgain = b.comment("Rampage: segundos que tiene para engancharse la segunda vez.").defineInRange("rampage_hook_again", 3, 0, 60);
        formFanRadius = b.comment("Rampage: bloques alrededor que barre el abanico.").defineInRange("rampage_fan_radius", 4.0, 1.0, 32.0);
        formBiteRange = b.comment("Rampage: a cuantos bloques llega el mordisco.").defineInRange("rampage_bite_range", 3.5, 1.0, 32.0);
        formBiteLow = b.comment("Rampage: parte de vida por debajo de la que el mordisco alimenta.").defineInRange("rampage_bite_low", 0.25, 0.0, 1.0);
        formBiteHeal = b.comment("Rampage: parte de su vida que le cura entonces.").defineInRange("rampage_bite_heal", 0.15, 0.0, 1.0);
        formBiteSeconds = b.comment("Rampage: segundos de mas que le da entonces.").defineInRange("rampage_bite_seconds", 8, 0, 600);
        formRampageHunger = b.comment("Rampage: con cuanta comida se queda como mucho al acabar (20 = lleno).").defineInRange("rampage_hunger", 6, 0, 20);
        formKill = b.comment("Rampage: segundos de mas por cada enemigo que tumba.").defineInRange("rampage_kill_seconds", 4, 0, 600);
        formMost = b.comment("Rampage: segundos que puede llegar a durar en total.").defineInRange("rampage_most_seconds", 90, 1, 3600);
        b.pop();

        b.comment("Los enemigos enormes: Kolumflower y PilarDeath, por ese orden").push("giants");
        giantLevel = ints(b, "level", "Nivel para el que estan hechos. Es lo que dice la comparacion de la Tarjeta", 1, 100, 60, 75);
        giantHealth = doubles(b, "health", "Vida, antes de contar tu nivel", 1200, 1400);
        giantHealthLevel = doubles(b, "health_per_level", "Vida de mas por cada nivel tuyo", 25, 20);
        giantDamage = doubles(b, "damage", "Vida maxima que quita un golpe entero, antes de tu defensa", 0.85, 1.0);
        giantShut = b.comment("Parte que le entra de cada golpe mientras esta cerrado").defineInRange("shut", 0.20, 0.0, 1.0);
        giantWide = b.comment("Lo mismo, abierto de par en par").defineInRange("wide", 1.5, 0.0, 10.0);
        giantShutMost = b.comment("Parte de su vida que como mucho pierde cerrado, hasta que se vuelva a abrir").defineInRange("shut_most", 0.04, 0.0, 1.0);
        giantOpenMost = b.comment("Lo mismo, cada vez que se abre").defineInRange("open_most", 0.10, 0.01, 1.0);
        giantWideMost = b.comment("Lo mismo, cada vez que se abre de par en par").defineInRange("wide_most", 0.16, 0.01, 1.0);
        giantThirstAura = b.comment("Kolumflower: parte de tu aura que se bebe si no llevas Ren").defineInRange("thirst_aura", 0.35, 0.0, 1.0);
        giantThirstHeal = b.comment("Kolumflower: parte de su vida que se cura con ella").defineInRange("thirst_heal", 0.05, 0.0, 1.0);
        giantSewnTicks = b.comment("PilarDeath: ticks que te deja cosido al suelo si no haces su postura").defineInRange("sewn_ticks", 30, 0, 200);
        b.pop();

        b.comment("Lo Olvidado: los ecos, la ceniza y la Fila de jefes").push("nameless");
        namelessRebirths = b.comment("Veces que hay que haber renacido para que el Primero de la Brujula sin Norte.").defineInRange("rebirths", 3, 0, 100);
        namelessLevel = b.comment("Nivel que hace falta para entrar.").defineInRange("min_level", 100, 1, 100);
        echoHealth = b.comment("Vida de un eco corriente en la llegada.").defineInRange("echo_health", 40.0, 1.0, 1000.0);
        echoAttack = b.comment("Golpe de un eco corriente en la llegada.").defineInRange("echo_attack", 8.0, 0.0, 1000.0);
        echoHealthGrowth = b.comment("Vida de mas por cada hondura (0.11 = +11 %).").defineInRange("echo_health_per_depth", 0.11, 0.0, 10.0);
        echoAttackGrowth = b.comment("Golpe de mas por cada hondura.").defineInRange("echo_attack_per_depth", 0.05, 0.0, 10.0);
        echoAttackCap = b.comment("Hondura desde la que su golpe deja de crecer.").defineInRange("echo_attack_cap", 30, 0, 10000);
        echoFury = b.comment("Parte que le queda a un eco de la furia con la que pegan mas los de su tipo (0.5 = la mitad).").defineInRange("echo_fury", 0.5, 0.0, 10.0);
        riftAlphaHealth = b.comment("Grieta de caceria: vida de mas de la alfa por cada hondura.").defineInRange("rift_alpha_health_per_depth", 0.10, 0.0, 10.0);
        riftAlphaAttack = b.comment("Grieta de caceria: golpe de mas de la alfa por cada hondura.").defineInRange("rift_alpha_attack_per_depth", 0.02, 0.0, 10.0);
        riftBossHealth = b.comment("Grieta del recuerdo: vida de mas del jefe por cada hondura.").defineInRange("rift_boss_health_per_depth", 0.10, 0.0, 10.0);
        riftBossAttack = b.comment("Grieta del recuerdo: golpe de mas del jefe por cada hondura.").defineInRange("rift_boss_attack_per_depth", 0.03, 0.0, 10.0);
        echoSeconds = b.comment("Segundos, de media, entre un grupo de ecos y otro.").defineInRange("echo_seconds", 24, 1, 3600);
        echoMost = b.comment("Ecos que puede haber a la vez cerca de un jugador.").defineInRange("echo_most", 8, 0, 100);
        ashMult = b.comment("Multiplica toda la ceniza que se gana.").defineInRange("ash_mult", 1.0, 0.0, 100.0);
        b.comment("La Fila: los siete jefes seguidos").push("row");
        rowAsh = b.comment("Ceniza por cada jefe.").defineInRange("ash", 18, 0, 100000);
        rowMedal = b.comment("Ceniza por mejorar de medalla, por cada escalon.").defineInRange("medal_ash", 40, 0, 100000);
        rowRest = b.comment("Parte de la vida que se recupera entre dos jefes.").defineInRange("rest", 0.34, 0.0, 1.0);
        rowHealth = b.comment("Vida de los jefes, comparada con la de su carta a maximo poder.").defineInRange("health", 0.80, 0.01, 100.0);
        rowAttack = b.comment("Golpe de los jefes, comparado con el de su carta a maximo poder.").defineInRange("attack", 1.0, 0.0, 100.0);
        rowClimb = b.comment("Sin fin: lo que crece cada jefe sobre el anterior.").defineInRange("climb", 0.12, 0.0, 10.0);
        rowGoldSeconds = b.comment("Segundos para el oro.").defineInRange("gold_seconds", 480, 1, 100000);
        rowSilverSeconds = b.comment("Segundos para la plata.").defineInRange("silver_seconds", 720, 1, 100000);
        b.pop();
        b.pop();

        b.comment("Lo que pesa cada cosa contra quien domina el Nen: primero los Hatsus, despues el puno con aura y al final las armas. Contra quien no lo usa no cambia nada")
                .push("weight");
        weightFrom = b.comment("Nivel de Nen hasta el que las armas y los punos hacen lo de siempre.").defineInRange("from_level", 12, 0, 100);
        weightFull = b.comment("Nivel desde el que se nota entero.").defineInRange("full_level", 22, 1, 100);
        weightArm = b.comment("Parte del dano que le hace un arma sin Shu.").defineInRange("arm", 0.28, 0.0, 10.0);
        weightShu = b.comment("Parte del dano que le hace un arma con Shu.").defineInRange("arm_shu", 0.33, 0.0, 10.0);
        weightFist = b.comment("Parte del dano que le hace un puno con aura.").defineInRange("fist", 0.42, 0.0, 10.0);
        weightFistBase = b.comment("Dano que suma el aura a un punetazo en Ten, Ryu o Ren, con la mano vacia.").defineInRange("fist_base", 3.75, 0.0, 1000.0);
        weightFistLevel = b.comment("Y lo que suma ademas por cada nivel.").defineInRange("fist_per_level", 0.025, 0.0, 100.0);
        weightAura = b.comment("Aura que devuelve un punetazo entero que llega, en Ten o en Ryu.").defineInRange("aura_back", 4.0, 0.0, 1000.0);
        weightAuraRen = b.comment("Parte de eso que devuelve en Ren: con 0.5 compensa lo que gasta, y no mas.").defineInRange("aura_back_ren", 0.5, 0.0, 10.0);
        weightAuraArm = b.comment("Parte de eso que devuelve con un arma en la mano, o en Ken.").defineInRange("aura_back_arm", 0.33, 0.0, 10.0);
        weightAuraTicks = b.comment("Ticks entre dos golpes que devuelven aura.").defineInRange("aura_back_ticks", 10, 1, 1200);
        weightCardFists = b.comment("Punetazos por segundo que supone la comparacion de la Tarjeta.").defineInRange("card_fists_per_second", 1.9, 0.0, 20.0);
        weightCardHatsu = b.comment("Dano que supone la comparacion por cada punto de aura gastado en Hatsus.").defineInRange("card_damage_per_aura", 0.5, 0.0, 100.0);
        b.pop();

        b.comment("Efectos 3D (GeckoLib) — opcionales. Con false solo se ven las particulas vanilla (modo purista).")
                .push("visuals_3d");
        enable3dModels = b.comment("Interruptor MAESTRO de los efectos 3D (auras, orbe de carga...).")
                .define("enable_3d_models", true);
        enable3dAura = b.comment("El aura alrededor del cuerpo, la tuya y la de los demas.")
                .define("enable_3d_aura", true);
        auraDetail = b.comment("COMPLETA: entera. LIGERA: cambia la mitad de veces, con una sola capa y sin piedras. Para quien vaya justo de ordenador.")
                .defineEnum("aura_detail", AuraDetail.COMPLETA);
        auraOutline = b.comment("Contorno brillante alrededor de quien lleva el aura encendida. Se ve a traves de las paredes; en un servidor manda lo que diga el servidor.")
                .define("aura_outline", false);
        enable3dChargeOrb = b.comment("Orbe de aura 3D que crece en la mano al cargar/canalizar.")
                .define("enable_3d_charge_orb", true);
        castAnimations = b.comment("El cuerpo adopta una postura al cargar y lanzar tecnicas (tercera y primera persona).")
                .define("cast_animations", true);
        singleRowHearts = b.comment("Con mas de diez corazones, una sola fila que cambia de color cada diez.")
                .define("single_row_hearts", true);
        storyCalls = b.comment("Quien te habla en la historia sale en 3D a la derecha y, si no esta contigo, te llama. Si no, por el chat.")
                .define("story_calls", true);
        missionPanelOn = b.comment("El panel de misiones en pantalla. Sin el sigue saliendo la brujula cuando hay un rumbo puesto. Se cambia tambien en la pestana de Misiones del Telefono.")
                .define("mission_panel_on", true);
        missionPanel = b.comment("DERECHA o IZQUIERDA: en que lado va el panel de misiones.")
                .defineEnum("mission_panel", MissionSide.DERECHA);
        fusionScreen = b.comment("Efectos de pantalla de la fusion: el mundo en gris con el tiempo parado, la imagen que ondula y el aire que se dobla.")
                .define("fusion_screen_effects", true);
        b.pop();
    }

    /** Un número por posición: {@code name_1}, {@code name_2}... */
    private static ModConfigSpec.IntValue[] ints(ModConfigSpec.Builder b, String name, String comment, int min, int max, int... values) {
        ModConfigSpec.IntValue[] out = new ModConfigSpec.IntValue[values.length];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) b.comment(comment);
            out[i] = b.defineInRange(name + "_" + (i + 1), values[i], min, max);
        }
        return out;
    }

    private static ModConfigSpec.DoubleValue[] doubles(ModConfigSpec.Builder b, String name, String comment, double... values) {
        ModConfigSpec.DoubleValue[] out = new ModConfigSpec.DoubleValue[values.length];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) b.comment(comment);
            out[i] = b.defineInRange(name + "_" + (i + 1), values[i], 0.0, 100.0);
        }
        return out;
    }
}
