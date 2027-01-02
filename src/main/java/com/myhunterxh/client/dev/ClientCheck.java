package com.myhunterxh.client.dev;

import com.myhunterxh.client.MauInput;
import com.myhunterxh.client.mau.EyeCamera;
import com.myhunterxh.client.mau.MauWheel;
import com.myhunterxh.client.nodes.ClientSeries;
import com.myhunterxh.client.render.hatsu.Lookalikes;
import com.myhunterxh.client.screen.PeopleScreen;
import com.myhunterxh.client.hud.MissionOverlay;
import com.myhunterxh.client.screen.ExamBriefScreen;
import com.myhunterxh.client.screen.MissionsScreen;
import com.myhunterxh.common.config.MissionSide;
import com.myhunterxh.foe.Bulwark;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.client.hatsu.Looks;
import com.myhunterxh.client.matter.MistVeil;
import net.neoforged.neoforge.common.ModConfigSpec;
import com.myhunterxh.hatsu.matter.Shape;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossArena;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.BossMode;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.caldera.Folk;
import com.myhunterxh.caldera.Press;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.client.GroundWait;
import com.myhunterxh.client.NenCombatBar;
import com.myhunterxh.client.clash.ClientClash;
import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.client.hud.TitleFit;
import com.myhunterxh.client.happening.ClientHappening;
import com.myhunterxh.client.party.ClientParty;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.client.aura.AuraRenderer;
import com.myhunterxh.client.render.GroupAuraRenderer;
import com.myhunterxh.client.render.HeraldText;
import com.myhunterxh.client.render.Trails;
import com.myhunterxh.client.render.Pixels;
import com.myhunterxh.client.render.PlotPlacer;
import com.myhunterxh.client.screen.BirthScreen;
import com.myhunterxh.client.screen.ClanNameScreen;
import com.myhunterxh.client.screen.ClanScreen;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.hatsu.trick.Clones;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.network.ActivateMauPacket;
import com.myhunterxh.village.Passers;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.Saying;
import com.myhunterxh.village.Sayings;
import com.myhunterxh.village.VillageState;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import com.myhunterxh.client.screen.ColiseumScreen;
import com.myhunterxh.client.screen.HuntmasterScreen;
import com.myhunterxh.client.screen.StarTrialScreen;
import com.myhunterxh.coliseum.Coliseum;
import com.myhunterxh.coliseum.ColiseumTravel;
import com.myhunterxh.client.speech.ClientSpeech;
import com.myhunterxh.common.config.AuraDetail;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.config.Pace;
import com.myhunterxh.company.Building;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.entity.AuraCrystalEntity;
import com.myhunterxh.entity.BeastForm;
import com.myhunterxh.entity.NenBeastEntity;
import com.myhunterxh.gametest.ClosingWatch;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.happening.Talk;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.network.ActivateHatsuPacket;
import com.myhunterxh.network.OpenPressPacket;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hunt.Trick;
import com.myhunterxh.nameless.Row;
import com.myhunterxh.nameless.NamelessTrip;
import com.myhunterxh.nameless.NamelessDebug;
import com.myhunterxh.nameless.Favor;
import com.myhunterxh.nameless.Echoes;
import com.myhunterxh.client.screen.NamelessScreen;
import com.myhunterxh.client.screen.FavorScreen;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.Tactic;
import com.myhunterxh.company.BuildingKind;
import com.myhunterxh.company.Clan;
import com.myhunterxh.company.ClanDebug;
import com.myhunterxh.company.Clans;
import com.myhunterxh.company.Dispatch;
import com.myhunterxh.company.Escort;
import com.myhunterxh.company.Member;
import com.myhunterxh.company.Mission;
import com.myhunterxh.company.Recruiting;
import com.myhunterxh.client.fusion.ClientFusion;
import com.myhunterxh.client.fusion.FusionScreenFx;
import com.myhunterxh.client.screen.ForgeScreen;
import com.myhunterxh.client.screen.FusionScreen;
import com.myhunterxh.fusion.Fusions;
import com.myhunterxh.fusion.Pair;
import com.myhunterxh.nen.HunterAttribute;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.StarState;
import com.myhunterxh.nen.system.HeavensArena;
import com.myhunterxh.network.FusionActionPacket;
import com.myhunterxh.client.screen.GearScreen;
import com.myhunterxh.client.screen.ShapeScreen;
import com.myhunterxh.client.screen.MirrorScreen;
import com.myhunterxh.client.screen.GroundScreen;
import com.myhunterxh.client.screen.HarvestScreen;
import com.myhunterxh.client.screen.HuntBookScreen;
import com.myhunterxh.client.screen.ContinentMapScreen;
import com.myhunterxh.common.registry.ContinentBlocks;
import com.myhunterxh.dimension.continent.ContinentSite;
import com.myhunterxh.dimension.continent.Realm;
import com.myhunterxh.dimension.island.IslandShape;
import com.myhunterxh.expedition.BreathEncounter;
import com.myhunterxh.expedition.BreathSaplingBlock;
import com.myhunterxh.expedition.BreathTree;
import com.myhunterxh.expedition.Districts;
import com.myhunterxh.expedition.ExpeditionEvents;
import com.myhunterxh.expedition.ExpeditionState;
import com.myhunterxh.expedition.WallCall;
import com.myhunterxh.network.ExpeditionSyncPacket;
import com.myhunterxh.network.OpenContinentMapPacket;
import com.myhunterxh.network.PartyPacket;
import com.myhunterxh.network.PressActionPacket;
import com.myhunterxh.network.StartCastPacket;
import com.myhunterxh.network.StopCastPacket;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.phone.PhoneLogic;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.letter.Glyph;
import com.myhunterxh.letter.LetterStrike;
import com.myhunterxh.letter.Letters;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.birth.RedMist;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.kit.Armazon;
import com.myhunterxh.race.form.kit.Rampage;
import com.myhunterxh.race.gift.BloodDebt;
import com.myhunterxh.race.gift.Debt;
import com.myhunterxh.race.gift.Taste;
import com.myhunterxh.client.race.form.ClientForm;
import com.myhunterxh.client.race.form.FormInput;
import com.myhunterxh.network.FormActionPacket;
import com.myhunterxh.squad.Camp;
import com.myhunterxh.squad.Camps;
import com.myhunterxh.squad.Faction;
import com.myhunterxh.squad.Place;
import com.myhunterxh.squad.SquadKind;
import com.myhunterxh.squad.Stance;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.IntroSequence;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.CarcassEntity;
import com.myhunterxh.expedition.ExpeditionAccess;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.HuntForge;
import com.myhunterxh.hunt.HuntSet;
import com.myhunterxh.hunt.HuntState;
import com.myhunterxh.hunt.Marks;
import com.myhunterxh.hunt.PartKind;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.HuntPartItem;
import com.myhunterxh.network.HarvestResultPacket;
import com.myhunterxh.network.HuntSyncPacket;
import com.myhunterxh.network.OpenGroundPacket;
import com.myhunterxh.network.OpenHarvestPacket;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import com.myhunterxh.client.screen.AchievementsScreen;
import com.myhunterxh.client.screen.AlchemyTableScreen;
import com.myhunterxh.client.screen.BankScreen;
import com.myhunterxh.card.CardDef;
import com.myhunterxh.card.CardUse;
import com.myhunterxh.card.Cards;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.client.screen.CardBookScreen;
import com.myhunterxh.client.screen.CharacterCreationScreen;
import com.myhunterxh.client.screen.ExamQuizScreen;
import com.myhunterxh.client.screen.GachaScreen;
import com.myhunterxh.client.screen.HatsuCreatorScreen;
import com.myhunterxh.client.screen.HatsuLoadoutScreen;
import com.myhunterxh.client.screen.HunterCardScreen;
import com.myhunterxh.client.screen.HunterComputerScreen;
import com.myhunterxh.client.screen.HunterPhoneScreen;
import com.myhunterxh.client.screen.IslandMapScreen;
import com.myhunterxh.client.screen.LetterScreen;
import com.myhunterxh.client.screen.MafiaMissionScreen;
import com.myhunterxh.client.screen.MauSelectScreen;
import com.myhunterxh.client.screen.MissionBoardScreen;
import com.myhunterxh.client.screen.NenGuideScreen;
import com.myhunterxh.client.screen.NenRevealScreen;
import com.myhunterxh.client.screen.OfferingScreen;
import com.myhunterxh.client.screen.PieceScreen;
import com.myhunterxh.client.screen.PressScreen;
import com.myhunterxh.client.screen.RaceScreen;
import com.myhunterxh.client.screen.RoleSelectScreen;
import com.myhunterxh.client.screen.ShopScreen;
import com.myhunterxh.client.screen.ShuSelectScreen;
import com.myhunterxh.client.screen.StoryChoiceScreen;
import com.myhunterxh.client.screen.TrainingScreen;
import com.myhunterxh.client.screen.TrickScreen;
import com.myhunterxh.client.screen.UmbrellaTreeScreen;
import com.myhunterxh.client.screen.ZeroScreen;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.gacha.GachaPrize;
import com.myhunterxh.mission.HunterContracts;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.exam.QuestionBank;
import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.clash.Clashes;
import com.myhunterxh.hatsu.custom.Counterpart;
import com.myhunterxh.hatsu.custom.CustomEffect;
import com.myhunterxh.hatsu.custom.HatsuDial;
import com.myhunterxh.hatsu.custom.HatsuDraft;
import com.myhunterxh.hatsu.custom.Craft;
import com.myhunterxh.hatsu.custom.Teaching;
import com.myhunterxh.mentor.BondState;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.lesson.Lesson;
import com.myhunterxh.mentor.lesson.Lessons;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.client.screen.RecallScreen;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.RenHandler;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.CastPosePacket.Phase;
import com.myhunterxh.robe.RobeCut;
import com.myhunterxh.robe.RobeDesign;
import com.myhunterxh.robe.RobeDraft;
import com.myhunterxh.robe.RobeExtra;
import com.myhunterxh.robe.RobeMotif;
import com.myhunterxh.robe.RobePalette;
import com.myhunterxh.robe.RobeState;
import com.myhunterxh.robe.RobeZone;
import com.myhunterxh.robe.Sticker;
import com.myhunterxh.client.screen.RobeScreen;
import com.myhunterxh.hatsu.element.Elements;
import com.myhunterxh.hatsu.element.Reaction;
import com.myhunterxh.hatsu.strike.EightNodes;
import com.myhunterxh.hatsu.trick.BloodRite;
import com.myhunterxh.hatsu.trick.Heart;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.hatsu.trick.Ink;
import com.myhunterxh.hatsu.trick.Mirages;
import com.myhunterxh.hatsu.trick.Paper;
import com.myhunterxh.hatsu.trick.Pick;
import com.myhunterxh.hatsu.trick.Sketch;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.hatsu.trick.Vessel;
import com.myhunterxh.network.CastPosePacket;
import com.myhunterxh.network.ClanActionPacket;
import com.myhunterxh.network.ChargedHatsuPacket;
import com.myhunterxh.network.ClashPacket;
import com.myhunterxh.network.HeraldPacket;
import com.myhunterxh.network.MistPacket;
import com.myhunterxh.network.InnateUsePacket;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.network.EyeRowPacket;
import com.myhunterxh.network.AppearancePacket;
import com.myhunterxh.robe.Appearance;
import com.myhunterxh.robe.Robes;
import com.myhunterxh.client.robe.RobeLooks;
import com.myhunterxh.client.screen.TaleMarkScreen;
import com.myhunterxh.client.screen.TalePageScreen;
import com.myhunterxh.client.screen.TaleVisionScreen;
import com.myhunterxh.hatsu.inner.LifeThread;
import com.myhunterxh.hatsu.inner.Lord;
import com.myhunterxh.hatsu.inner.Pulse;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.network.LetterResultPacket;
import com.myhunterxh.network.OpenIslandMapPacket;
import com.myhunterxh.network.OpenLetterPacket;
import com.myhunterxh.network.OpenStoryChoicePacket;
import com.myhunterxh.network.OpenTrickPacket;
import com.myhunterxh.network.PrestigeActionPacket;
import com.myhunterxh.network.PreyMarkPacket;
import com.myhunterxh.network.PrestigeSyncPacket;
import com.myhunterxh.network.RebornPacket;
import com.myhunterxh.network.StartChargePacket;
import com.myhunterxh.network.Wire;
import com.myhunterxh.prestige.Keepsake;
import com.myhunterxh.prestige.Keepsakes;
import com.myhunterxh.prestige.Mineral;
import com.myhunterxh.prestige.PrestigeGear;
import com.myhunterxh.prestige.PrestigeState;
import com.myhunterxh.prestige.PrestigeTool;
import com.myhunterxh.quimera.Prep;
import com.myhunterxh.quimera.Preps;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Pieces;
import com.myhunterxh.race.piece.Slot;
import com.myhunterxh.race.piece.Worn;
import com.myhunterxh.shu.ShuApp;
import com.myhunterxh.shu.ShuCategory;
import com.myhunterxh.story.underworld.UnderworldChapter;
import com.myhunterxh.story.underworld.UnderworldStory;
import com.myhunterxh.village.tale.Beat;
import com.myhunterxh.village.tale.Wanderer;
import com.myhunterxh.weapon.Arm;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Base64;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.world.entity.monster.Vindicator;

/**
 * Arranca el cliente de verdad en la CI y le hace fotos ({@code -Dmyhunterxh.clientCheck=<parte>}): las posturas de cada
 * técnica en tercera y primera persona, las pantallas del mod y los sitios del Continente. Escribe las fotos en el registro
 * ({@code CLIENTE_JPG}) y «CLIENTE OK» si nada ha fallado. En una partida normal no hace nada.
 *
 * <p>El recorrido va en doce partes, y la CI las hace a la vez: {@code pantallas}, {@code mundo}, {@code edificios}, {@code guaridas}, {@code tramas} ({@link PlotCheck}), {@code hatsus}, {@code lanzados},
 * {@code cuerpo} (con los de nacimiento), {@code mente} (con los de las aldeas), {@code bestias}, {@code calamidades} ({@link LairCheck}) y {@code cierre}. Con {@code todo} van seguidas. Cada una tiene que valer por sí sola, sin contar con lo que haya hecho otra. Las que se conectan a un servidor
 * están en {@link ConnectedCheck}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class ClientCheck {

    static final String PART = System.getProperty("myhunterxh.clientCheck", "");
    private static final boolean ON = !PART.isEmpty(), ALL = PART.equals("todo");
    private static final int MAX_TICKS = 20 * 60 * (ALL ? 60 : 20);

    /** Espera {@code delay} ticks y, si hay algo que comprobar, hasta que se cumpla o pasen {@code most}. */
    private record Step(int delay, BooleanSupplier ready, int most, Runnable action) {}

    private static final List<Step> STEPS = new ArrayList<>();
    private static final List<String> ERRORS = new ArrayList<>();
    private static boolean creating;
    private static boolean planned;
    private static boolean leaving;
    private static int worlds;
    private static int step;
    private static int waited;
    private static int total;
    private static ArmorStand camera;
    /** Lo que hay que repetir en cada tick mientras dure. */
    private static Runnable eachTick;

    private ClientCheck() {}

    static void error(String text) {
        ERRORS.add(text);
        MyHunterXH.LOGGER.error("CLIENTE ERROR: {}", text);
    }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        if (!ON || leaving) return;
        Minecraft mc = Minecraft.getInstance();
        if (++total > MAX_TICKS) {
            error("No ha terminado a tiempo (paso " + step + " de " + STEPS.size() + ")");
            finish(mc);
            return;
        }
        if (eachTick != null && mc.player != null) eachTick.run();
        if (mc.screen != null) mc.getToasts().clear(); // un aviso de receta taparía la esquina
        if (mc.level == null || mc.player == null) {
            if (ConnectedCheck.isOn()) ConnectedCheck.outside(mc);
            else if (!creating && mc.getOverlay() == null && mc.screen != null && total > 40) {
                creating = true;
                createWorld(mc);
            }
            return;
        }
        if (!planned) {
            planned = true;
            mc.options.pauseOnLostFocus = false; // en un ordenador de verdad, quien lo usa se va a otra ventana
            plan(mc);
        }
        if (step >= STEPS.size()) return;
        Step now = STEPS.get(step);
        if (waited++ < now.delay || waited < now.most && !now.ready.getAsBoolean()) return;
        waited = 0;
        step++;
        try {
            now.action.run();
        } catch (RuntimeException e) {
            MyHunterXH.LOGGER.error("CLIENTE", e);
            error("Paso " + step + ": " + e);
        }
    }

    private static void createWorld(Minecraft mc) {
        WorldDataConfiguration data = WorldDataConfiguration.DEFAULT;
        String name = worlds++ == 0 ? "prueba" : "prueba" + worlds;
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                new GameRules(), data);
        mc.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(287L, true, false),
                ClientCheck::dimensions, mc.screen);
    }

    // ── Guion ─────────────────────────────────────────────────────────────────

    /** El mundo plano sin aldeas, que se colarían en las fotos (para los edificios, uno normal); las demás dimensiones, con todo lo construido. */
    private static WorldDimensions dimensions(RegistryAccess registries) {
        if (PART.equals("edificios")) return registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions();
        WorldDimensions all = registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions();
        FlatLevelGeneratorSettings flat = ((FlatLevelSource) all.overworld()).settings();
        return all.replaceOverworldGenerator(registries, new FlatLevelSource(flat.withBiomeAndLayers(flat.getLayersInfo(),
                Optional.of(HolderSet.empty()), flat.getBiome())));
    }

    static void then(int delay, Runnable action) { STEPS.add(new Step(delay, () -> true, 0, action)); }

    static void when(BooleanSupplier ready, int most, Runnable action) { when(ready, most, action, 20); }

    static void when(BooleanSupplier ready, int most, Runnable action, int delay) { STEPS.add(new Step(delay, ready, most, action)); }

    static void server(Consumer<ServerPlayer> action) {
        Minecraft mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return;
        server.execute(() -> {
            ServerPlayer p = server.getPlayerList().getPlayer(mc.player.getUUID());
            if (p != null) action.accept(p);
        });
    }

    private static void plan(Minecraft mc) {
        if (ConnectedCheck.isOn()) {
            ConnectedCheck.plan(mc);
            return;
        }
        settle(mc);
        then(60, () -> {
            mc.setScreen(null);
            Vec3 at = mc.player.position();
            mc.player.setYRot(0.0F);
            mc.player.setXRot(0.0F);
            mc.player.yBodyRot = mc.player.yHeadRot = 0.0F;
            camera = new ArmorStand(mc.level, at.x, at.y, at.z);
        });

        NenConfig.COMMON.squadOn.set(false); // que ninguno salga en la foto de otra cosa
        NenConfig.COMMON.taleOn.set(false); // ni la visión, encima de otra pantalla
        NenConfig.COMMON.postOn.set(false); // ni el mensaje de un instructor, encima de nada
        int before = STEPS.size();
        if (does("pantallas")) screens(mc);
        if (PART.equals("razas")) {
            for (Race r : Race.values()) screen(mc, "personaje-raza-" + r.id, () -> new CharacterCreationScreen().step(1, r, 0));
            races(mc);
            pieces(mc);
            forms(mc);
        }
        if (does("mundo")) {
            coliseum(mc);
            continent(mc);
            nameless(mc);
        }
        if (does("hatsus")) {
            rock(mc);
            looks(mc, "hatsus");
        }
        for (String part : new String[] {"lanzados", "cuerpo", "mente"}) if (does(part)) looks(mc, part);
        if (does("cuerpo")) looks(mc, "nacimiento");
        if (does("mente")) looks(mc, "aldea");
        if (does("bestias")) BodyCheck.plan(mc);
        if (does("bestias")) CarmesiCheck.plan(mc);
        if (does("bestias")) for (Pair pair : Pair.values()) if (BeastForm.of(pair) != null) beast(mc, pair);
        if (does("bestias")) BossBodyCheck.plan(mc);
        if (does("bestias")) ArmCheck.plan(mc);
        if (does("calamidades")) LairCheck.plan(mc);
        if (does("guaridas")) {
            auras(mc);
            rivals(mc);
            HeldCheck.plan(mc);
            fusion(mc);
            elements(mc);
            group(mc);
            living(mc);
            camps(mc);
            WantedCheck.plan(mc);
            GiantCheck.plan(mc);
            expedition(mc);
            trials(mc);
            wall(mc);
        }
        if (does("tramas")) {
            PlotCheck.plan(mc);
            MeetCheck.plan(mc);
            DossierCheck.plan(mc);
            PalaceCheck.plan(mc);
        }
        if (does("edificios")) SiteCheck.plan(mc);
        if (does("cierre")) closing(mc);
        if (STEPS.size() == before) error("No hay ninguna parte que se llame «" + PART + "»");
        then(10, () -> finish(mc));
    }

    /** Recién llegado a un mundo: con el personaje hecho, nivel 60 y todos los Hatsus. */
    private static void settle(Minecraft mc) {
        then(40, () -> {
            mc.setScreen(null);
            server(p -> {
                p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withSuppressedOutput(),
                        "time set 4000");
                p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withSuppressedOutput(),
                        "gamerule doDaylightCycle false");
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.stars().setEnrolled(false); // las pruebas de estrella tienen sus fotos: el resto, con el rango de su nivel
                cap.setCharacterCreated(true);
                cap.setNenUnlocked(true);
                cap.setExamCompleted(true);
                cap.setNenType(NenType.ENHANCER);
                cap.setHunterXP(NenProgression.xpForLevel(60));
                cap.setJenny(25_000);
                NenProgression.recalculate(cap);
                cap.setCurrentAura(cap.getMaxAura());
                List<String> known = new ArrayList<>();
                HatsuRegistry.all().forEach(t -> { if (!(t instanceof BirthHatsu)) known.add(t.id()); }); // el de la raza se despierta solo
                known.forEach(cap::learnHatsu);
                cap.setEquippedHatsus(known.subList(0, 8));
                cap.markBossDefeated("illumi"); // abre el Creador
                int n = 0;
                for (CardDef c : Cards.all()) if (n++ % 3 != 2) cap.addCard(c.id(), 1 + n % 3); // un álbum con huecos
                NenCapabilityProvider.sync(p);
            });
        });
    }

    private static void beastScreens(Minecraft mc) {
        screen(mc, "bestias", () -> {
            var data = new net.minecraft.nbt.CompoundTag();
            data.putBoolean("unlocked", true);
            data.putInt("count", 3);
            data.putInt("fenix", 18);
            data.putInt("bloop", 62);
            data.putInt("hidra", 10);
            data.putString("selected", "bloop");
            data.putString("asking", "bloop");
            data.putString("request", "OFFERED");
            data.putString("task", "task.bloop");
            return com.myhunterxh.client.screen.BeastScreen.sample(data, false);
        });
        for (boolean warning : new boolean[]{false, true}) screen(mc, warning ? "bestias-aviso" : "bestias-prueba", () -> {
            var data = new net.minecraft.nbt.CompoundTag();
            data.putBoolean("unlocked", true);
            data.putBoolean("reborn", true);
            data.putInt("count", 1);
            data.putInt("pegaso", 98);
            data.putString("selected", "pegaso");
            data.putString("testing", "pegaso");
            data.putInt("wins", 3);
            return com.myhunterxh.client.screen.BeastScreen.sample(data, warning);
        });
    }

    /** Las partes en que se reparten las fotos. La CI lee esta línea para saber cuáles hay (.github/que-probar.sh). */
    private static final List<String> PARTS = List.of("pantallas", "mundo", "edificios", "guaridas", "tramas", "hatsus", "lanzados", "cuerpo", "mente", "bestias", "calamidades", "cierre");

    private static boolean does(String part) {
        if (!PARTS.contains(part)) error("«" + part + "» no está en PARTS, y la CI no la haría");
        return ALL || PART.equals(part);
    }

    /** Segundos entre llegar a un sitio nuevo y cerrar la partida, una vuelta con cada uno: cambia lo que queda a medio generar. */
    private static final int[] LEAVE_AFTER = {1, 3, 6, 10, 14, 18};

    /** Llegar a un sitio nuevo del Continente y cerrar la partida con el terreno a medias. Tiene que cerrarse igual: lo mira {@link ClosingWatch}. */
    private static void closing(Minecraft mc) {
        for (int seconds : LEAVE_AFTER) {
            if (seconds != LEAVE_AFTER[0]) settle(mc);
            then(40, () -> see(mc, 12));
            for (String id : List.of("maravilla_mar_colgante", "maravilla_tierra_viva")) {
                then(60, () -> server(p -> {
                    p.setGameMode(GameType.CREATIVE);
                    if (!ExpeditionAccess.visit(p, ContinentSite.byId(id))) error("No se puede ir a " + id);
                }));
            }
            then(seconds * 20, () -> leave(mc, seconds));
        }
    }

    /** Lo mismo que «Guardar y salir al título», y otra partida nueva a continuación. */
    private static void leave(Minecraft mc, int seconds) {
        long from = Util.getMillis();
        ClosingWatch.start(mc.getSingleplayerServer(), "CLIENTE");
        leaving = true;
        mc.level.disconnect();
        mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel"))); // no vuelve hasta que el servidor ha acabado
        mc.setScreen(new TitleScreen());
        leaving = false;
        creating = false;
        MyHunterXH.LOGGER.info("CIERRE a los {} s de llegar: {} ms", seconds, Util.getMillis() - from);
    }

    // ── El aura ───────────────────────────────────────────────────────────────

    /** En esa postura, con esa parte de su aura y sin nada preparado. */
    private static void stance(NenTechnique t, float left) {
        server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            if (cap.isKoArmed()) KoHandler.strike(p, cap);
            cap.setRenCooldownTicks(0);
            if (t == NenTechnique.REN) RenHandler.activate(p, cap);
            else if (t == NenTechnique.ZETSU) ZetsuHandler.activate(p, cap);
            else Stances.enter(p, cap, t);
            cap.setCurrentAura(cap.getMaxAura() * left);
            NenCapabilityProvider.sync(p);
        });
    }

    /** El aura de cada técnica desde fuera y desde los ojos, la de los enemigos, y lo que cuesta con veinte a la vez. */
    private static void auras(Minecraft mc) {
        Runnable front = () -> outside(mc, 0.7, 1.9, 4.8);
        NenConfig cfg = NenConfig.COMMON;
        for (NenTechnique t : List.of(NenTechnique.TEN, NenTechnique.KEN, NenTechnique.RYU, NenTechnique.REN)) {
            then(4, () -> { front.run(); stance(t, 1); });
            if (t == NenTechnique.REN) {
                then(4, () -> photo(mc, "aura-estallido-1"));
                then(5, () -> photo(mc, "aura-estallido-2"));
                then(8, () -> photo(mc, "aura-estallido-3"));
            }
            then(34, () -> photo(mc, "aura-" + t.getSerialName()));
        }
        then(1, () -> { // con un muro delante no se tiene que ver nada: si se ve, delataría a quien se esconde
            wall(Blocks.STONE_BRICKS.defaultBlockState());
        });
        then(20, () -> photo(mc, "aura-muro"));
        then(1, () -> wall(Blocks.AIR.defaultBlockState()));
        then(6, () -> cfg.auraDetail.set(AuraDetail.LIGERA));
        then(12, () -> { photo(mc, "aura-ligera"); cfg.auraDetail.set(AuraDetail.COMPLETA); cfg.auraOutline.set(true); });
        then(16, () -> { photo(mc, "aura-contorno"); cfg.auraOutline.set(false); });
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        then(30, () -> photo(mc, "aura-ren-noche"));
        then(1, () -> server(p -> p.serverLevel().setDayTime(4_000)));
        // Corriendo: se le empuja a mano, que con otra cámara puesta el juego no hace caso a las teclas.
        for (int k = 0; k < 14; k++) then(0, () -> { mc.player.setDeltaMovement(-0.3, mc.player.getDeltaMovement().y, 0); outside(mc, 0.3, 1.7, 4.8); });
        then(0, () -> photo(mc, "aura-corriendo"));
        then(8, () -> { front.run(); stance(NenTechnique.RYU, 1); });
        then(20, () -> mc.player.swing(InteractionHand.MAIN_HAND));
        then(4, () -> photo(mc, "aura-ryu-golpe"));
        then(8, () -> { stance(NenTechnique.TEN, 1); outside(mc, 1.4, 1.7, 3.2); pose(mc, Phase.CHARGE, CastFocus.PALMS, NenType.ENHANCER, 24); });
        then(12, () -> photo(mc, "aura-carga-media"));
        then(16, () -> photo(mc, "aura-carga-llena"));
        then(26, () -> { photo(mc, "aura-carga-aguantada"); pose(mc, Phase.RELEASE, CastFocus.PALMS, NenType.ENHANCER, 0); });
        then(30, () -> server(p -> { KoHandler.arm(p, NenCapabilityProvider.get(p), 0); NenCapabilityProvider.sync(p); }));
        then(16, () -> photo(mc, "aura-ko"));
        then(1, () -> { front.run(); stance(NenTechnique.KEN, 0.04F); });
        then(24, () -> photo(mc, "aura-poca"));
        then(1, () -> stance(NenTechnique.REN, 1));
        then(40, () -> stance(NenTechnique.ZETSU, 1));
        then(6, () -> photo(mc, "aura-zetsu-recoge"));
        // Desde los ojos.
        for (NenTechnique t : List.of(NenTechnique.TEN, NenTechnique.KEN, NenTechnique.REN)) {
            then(8, () -> { inside(mc); stance(t, 1); });
            if (t == NenTechnique.REN) then(8, () -> photo(mc, "aura-ojos-estallido"));
            then(36, () -> photo(mc, "aura-ojos-" + t.getSerialName()));
        }
        then(1, () -> { mc.player.getInventory().selected = 7; server(p -> p.getInventory().setItem(7, new ItemStack(Items.DIAMOND_SWORD))); });
        then(20, () -> photo(mc, "aura-ojos-espada"));
        then(1, () -> { mc.player.getInventory().selected = 0; server(p -> { p.getInventory().setItem(7, ItemStack.EMPTY); KoHandler.arm(p, NenCapabilityProvider.get(p), 0); NenCapabilityProvider.sync(p); }); });
        then(20, () -> photo(mc, "aura-ojos-ko"));
        // Los demás: dos cazadores, y en medio un jefe que ya pelea en serio.
        then(1, () -> { stance(NenTechnique.TEN, 1); server(p -> {
            lit(p, ModWorldNpcs.CAZADOR_ELITE.get(), -3, 6, NenTechnique.TEN);
            lit(p, ModWorldNpcs.ASESINO_SUELDO.get(), 3, 6, NenTechnique.KEN);
            NenMentor boss = (NenMentor) lit(p, ModEntities.UVOGIN.get(), 0, 6, NenTechnique.TEN);
            boss.setAuraGuard(NenConfig.COMMON.bossGuard.get().floatValue());
            boss.setRoused(true);
        }); });
        then(50, () -> {
            photo(mc, "aura-enemigos");
            for (NenMentor boss : mc.level.getEntitiesOfClass(NenMentor.class, mc.player.getBoundingBox().inflate(16))) {
                if (NenCapabilityProvider.get(boss).getActiveTechnique() != NenTechnique.REN) error("El aura del jefe no llega a quien lo mira");
                if (NenCapabilityProvider.get(boss).getNenType() != NenType.UNKNOWN) error("El aura de un enemigo enseña su tipo sin mirarlo con Gyo");
            }
            server(p -> { NenCapabilityProvider.get(p).setGyoActiveTicks(40); NenCapabilityProvider.sync(p); });
        });
        then(70, () -> { // con el Gyo ya apagado: lo que se ha visto no se olvida
            photo(mc, "aura-enemigos-gyo");
            for (AbstractNenNpc foe : mc.level.getEntitiesOfClass(AbstractNenNpc.class, mc.player.getBoundingBox().inflate(16))) {
                if (!foe.isNoAi()) continue; // solo los que ha puesto la foto: uno que pase por ahí a su espalda no está mirado
                if (NenCapabilityProvider.get(foe).getNenType() == NenType.UNKNOWN) error("Mirado con Gyo, sigue blanco: " + foe.getName().getString());
            }
        });
        then(1, () -> server(ClientCheck::clear));
        // Veinte a la vez, y lo mismo sin auras, para comparar.
        then(10, () -> server(p -> { for (int k = 0; k < 20; k++) lit(p, ModWorldNpcs.CAZADOR_ELITE.get(), (k % 5 - 2) * 2.2, 5 + k / 5 * 2.2, NenTechnique.REN); }));
        then(60, AuraRenderer::cost);
        then(100, () -> {
            photo(mc, "aura-veinte");
            if (AuraRenderer.count() < 20) error("Se ven " + AuraRenderer.count() + " auras y hay veinte");
            MyHunterXH.LOGGER.info("AURA {}; {} imágenes por segundo", AuraRenderer.cost(), mc.getFps());
            cfg.auraDetail.set(AuraDetail.LIGERA);
        });
        then(100, () -> {
            MyHunterXH.LOGGER.info("AURA ligera: {}; {} imágenes por segundo", AuraRenderer.cost(), mc.getFps());
            cfg.auraDetail.set(AuraDetail.COMPLETA);
            cfg.enable3dAura.set(false);
        });
        then(100, () -> {
            MyHunterXH.LOGGER.info("AURA apagada: {} imágenes por segundo", mc.getFps());
            cfg.enable3dAura.set(true);
            server(ClientCheck::clear);
        });
        then(10, () -> { });
    }

    // ── Hatsus con aspecto propio ─────────────────────────────────────────────

    /** Empieza a cargar {@code id}, por donde lo haría el juego: se le pide al servidor. */
    private static void load(String id) {
        server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setHatsuCooldown(id, 0);
            cap.setCurrentAura(cap.getMaxAura());
            cap.setCollapseLockout(0);
            NenCapabilityProvider.sync(p);
        });
        PacketDistributor.sendToServer(new StartChargePacket(id));
    }

    /** Lo suelta, y lo deja quieto a los {@code at} segundos para la foto. */
    private static void loose(String id, double at) { loose(id, at, 40); }

    private static void loose(String id, double at, int ticks) {
        HatsuRenderer.still(at);
        PacketDistributor.sendToServer(new ChargedHatsuPacket(id, ticks));
    }

    /** Mira de {@code eye} a {@code look}, contados desde {@code home}. */
    static void watch(Minecraft mc, Vec3 home, double[] eye, double[] look) {
        outside(mc, 0, 1, 1);
        Vec3 at = home.add(eye[0], eye[1] - camera.getEyeHeight(), eye[2]), to = home.add(look[0], look[1], look[2]).subtract(home.add(eye[0], eye[1], eye[2]));
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        camera.absMoveTo(at.x, at.y, at.z, yaw, (float) -Math.toDegrees(Math.atan2(to.y, Math.hypot(to.x, to.z))));
        camera.yHeadRot = camera.yHeadRotO = camera.yBodyRot = camera.yBodyRotO = yaw;
    }

    private static final int ROCK_ROOM = 13;

    /** Una foto de un Hatsu: a los {@code at} segundos de soltarlo, o del segundo toque si es de los que van en dos. */
    private record Shot(String name, double at, boolean again) {
        static Shot of(String name, double at) { return new Shot(name, at, false); }
        static Shot again(String name, double at) { return new Shot(name, at, true); }
    }

    /** Los demás Hatsus con aspecto propio, usados de verdad: de lado, por sus ojos y, los más caros, de noche. {@code part}: cuáles, que cada lote va en su parte de la CI. */
    private static void looks(Minecraft mc, String part) {
        NenConfig cfg = NenConfig.COMMON;
        Map<BlockPos, BlockState> kept = new HashMap<>();
        Vec3[] home = new Vec3[1];
        NenType[] type = new NenType[1];
        boolean[] breaks = {cfg.impactBlockDamage.get()};
        Runnable mend = () -> server(p -> {
            if (Clones.of(p) != null) Tricks.stop(p); // los de la foto de antes
            clear(p);
            p.removeAllEffects();
            p.serverLevel().getEntitiesOfClass(Entity.class, p.getBoundingBox().inflate(40), e -> e instanceof SmokeSoldierEntity || e instanceof AuraCrystalEntity || e instanceof Wolf || e instanceof Projectile).forEach(Entity::discard);
            kept.forEach((pos, state) -> { if (p.serverLevel().getBlockState(pos) != state) p.serverLevel().setBlock(pos, state, 2); });
            p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(40)).forEach(Entity::discard);
            p.connection.teleport(home[0].x, home[0].y, home[0].z, 0, 0);
        });
        then(10, () -> {
            home[0] = mc.player.position();
            cfg.impactBlockDamage.set(true);
            HatsuRenderer.cost();
            server(p -> {
                BlockPos.betweenClosedStream(p.blockPosition().offset(-16, -8, -16), p.blockPosition().offset(16, 3, part.equals("lanzados") ? 34 : 20)).forEach(b -> kept.put(b.immutable(), p.serverLevel().getBlockState(b)));
                type[0] = NenCapabilityProvider.get(p).getNenType();
            });
            stance(NenTechnique.TEN, 1);
        });
        switch (part) {
            case "lanzados" -> thrown(mc, mend, home);
            case "cuerpo" -> bodily(mc, mend, home);
            case "mente" -> minded(mc, mend, home);
            case "nacimiento" -> inborn(mc, mend, home);
            case "aldea" -> village(mc, mend, home);
            default -> conjured(mc, mend, home);
        }
        then(20, () -> {
            cfg.enable3dModels.set(true);
            cfg.impactBlockDamage.set(breaks[0]);
            mend.run();
            server(p -> {
                NenCapabilityProvider.get(p).setNenType(type[0]);
                NenCapabilityProvider.sync(p);
            });
            outside(mc, 0.7, 1.9, 4.8);
        });
        then(10, () -> { });
    }

    /** Los dos primeros lotes: los golpes y lo que se conjura. */
    private static void conjured(Minecraft mc, Runnable mend, Vec3[] home) {
        NenConfig cfg = NenConfig.COMMON;
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, mend, home, how, "jajanken_scissors", 3.6, new double[] {-4.8, 3.4, -1.4}, new double[] {0, 0.9, 2.4}, Shot.of("sale", 0.06), Shot.of("cruza", 0.18), Shot.of("corta", 0.24));
            look(mc, mend, home, how, "aura_burst", 3.4, new double[] {-6.4, 3.8, 5.4}, new double[] {0, 0.9, 0}, Shot.of("abre", 0.2), Shot.of("cupula", 0.4), Shot.of("cae", 0.85));
            look(mc, mend, home, how, "lightning_palm", 5.4, new double[] {-4.6, 2.2, -0.4}, new double[] {0, 1.1, 2.5}, Shot.of("sale", 0.15), Shot.of("pega", 0.6), Shot.of("sigue", 1.5));
            look(mc, mend, home, how, "judgment_chain", 5.4, new double[] {-4.8, 2.5, -0.4}, new double[] {0, 1.1, 2.6}, Shot.of("vuela", 0.2), Shot.of("clava", 0.4), Shot.of("queda", 1.8));
            look(mc, mend, home, how, "nen_chain", 4.6, new double[] {-4.6, 2.5, -0.2}, new double[] {0, 1.1, 2.6}, Shot.of("raja", 0.09), Shot.of("suben", 0.28), Shot.of("clavado", 1.4));
            look(mc, mend, home, how, "dowsing_chain", 4.4, new double[] {-5.4, 3.0, -0.8}, new double[] {0, 1.2, 2.6}, Shot.of("gira", 0.1), Shot.of("cae", 0.3), Shot.of("espera", 1.2), Shot.again("sube", 0.12), Shot.again("lanza", 0.24));
            look(mc, mend, home, how, "bungee_gum", 9, new double[] {-6.6, 2.8, 2.0}, new double[] {0, 1.2, 4.4}, Shot.of("pega", 0.15), Shot.of("tira", 0.4));
            look(mc, mend, home, how, "bungee_pull", 7, new double[] {-5.6, 2.5, 0.8}, new double[] {0, 1.1, 3.4}, Shot.of("pegote", 0.05), Shot.of("floja", 0.8), Shot.again("tensa", 0.12), Shot.again("trae", 0.35));
            look(mc, mend, home, how, "rhythm_echo", 11, new double[] {-11, 4.6, -0.6}, new double[] {0, 3.4, 6.6}, Shot.of("sale", 0.2), Shot.of("vuela", 0.42), Shot.of("muerde", 0.68), Shot.of("revienta", 0.82), Shot.of("sube", 1.45));
            look(mc, mend, home, how, "big_bang_impact", 6, new double[] {-17, 7, 15}, new double[] {0, 5.6, 0}, Shot.of("silencio", 0.28), Shot.of("revienta", 0.56), Shot.of("columna", 0.95), Shot.of("nube", 1.75));
            look(mc, mend, home, how, "deme_chan", 3.4, new double[] {-6.0, 2.2, 3.8}, new double[] {0.2, 0.9, 0.9}, Shot.of("abre", 0.35), Shot.of("muerde", 1.2), Shot.of("traga", 1.6));
            look(mc, mend, home, how, "nen_shield", 2.6, new double[] {-4.0, 2.0, 4.6}, new double[] {0, 1.25, 0.9}, Shot.of("abre", 0.3), Shot.of("tapa", 0.8), Shot.of("empuja", 1.3));
            look(mc, mend, home, how, "deep_purple", 6.4, new double[] {-7.2, 3.0, 5.4}, new double[] {0, 1.6, 0.4}, Shot.of("nube", 0.44), Shot.of("columnas", 0.68), Shot.of("siete", 1.3), Shot.of("pelean", 2.3));
            look(mc, mend, home, how, "smoke_clone", 5.2, new double[] {-6.0, 2.2, 9.4}, new double[] {0, 2.4, 0}, Shot.of("humo", 0.12), Shot.of("gigante", 0.72), Shot.of("encoge", 1.14), Shot.of("queda", 1.7));
            look(mc, mend, home, how, "fake_double", 5.2, new double[] {-5.0, 1.9, 4.4}, new double[] {0, 1.0, -0.4}, Shot.of("lineas", 0.2), Shot.of("piel", 0.42), Shot.of("queda", 0.98));
            look(mc, mend, home, how, "nen_barrier", 5.4, new double[] {-6.0, 2.8, 5.2}, new double[] {0, 1.3, -1.0}, Shot.of("sube", 0.26), Shot.of("encaja", 0.5), Shot.of("queda", 1.4), Shot.of("cae", 8.3));
            look(mc, mend, home, how, "aura_sense", 5.6, new double[] {-6.4, 2.4, 1.0}, new double[] {0, 1.0, 3.4}, Shot.of("salta", 0.24), Shot.of("cierra", 0.6), Shot.again("agujas", 0.16));
            look(mc, mend, home, how, "gravity_well", 7.5, new double[] {-12.5, 5.6, 2.0}, new double[] {0, 2.3, 6.0}, Shot.of("gota", 0.24), Shot.of("abre", 0.46), Shot.of("traga", 1.6), Shot.of("revienta", 6.56));
            look(mc, mend, home, how, "doctor_blythe", 6, new double[] {-7.4, 3.4, 6.4}, new double[] {0, 2.9, -0.8}, Shot.of("clava", 0.22), Shot.of("cose", 0.48), Shot.of("corta", 1.4));
            look(mc, mend, home, how, "terpsichora", 6, new double[] {-8.8, 3.2, 7.0}, new double[] {0, 3.1, 0}, Shot.of("baja", 0.42), Shot.of("ata", 1.1), Shot.of("baila", 3.0));
            look(mc, mend, home, how, "smoky_jail", 7, new double[] {-9.0, 2.8, -0.2}, new double[] {0, 2.0, 5.2}, Shot.of("revienta", 0.36), Shot.of("dobla", 0.56), Shot.of("asoma", 1.5), Shot.of("aprieta", 2.06));
        }
        clones(mc, mend, home);
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        look(mc, mend, home, "noche-", "rhythm_echo", 11, new double[] {-11, 4.6, -0.6}, new double[] {0, 3.4, 6.6}, Shot.of("vuela", 0.42), Shot.of("sube", 1.3));
        look(mc, mend, home, "noche-", "big_bang_impact", 6, new double[] {-17, 7, 15}, new double[] {0, 5.6, 0}, Shot.of("columna", 0.7));
        look(mc, mend, home, "noche-", "gravity_well", 7.5, new double[] {-12.5, 5.6, 2.0}, new double[] {0, 2.3, 6.0}, Shot.of("traga", 1.6));
        // Con lo 3D apagado, lo de antes: al servidor hay que darle un momento para enterarse.
        then(4, () -> { server(p -> p.serverLevel().setDayTime(4_000)); cfg.enable3dModels.set(false); mend.run(); watch(mc, home[0], new double[] {-6.6, 3.0, 0.6}, new double[] {0, 0.8, 3.0}); });
        then(10, () -> { refill("nen_chain"); server(p -> lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 4.4, NenTechnique.ZETSU)); });
        then(20, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("nen_chain")));
        then(5, () -> photo(mc, "hatsu-nen-chain-sin-3d"));
        then(1, () -> { refill("nen_barrier"); watch(mc, home[0], new double[] {-6.0, 2.8, 5.2}, new double[] {0, 1.3, -1.0}); });
        then(20, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("nen_barrier")));
        then(8, () -> photo(mc, "hatsu-nen-barrier-sin-3d"));
    }

    /** Los clones al lado de quien los hace: quietos, cargando y lanzando todos. En ninguna se tiene que poder decir cuál es. */
    private static void clones(Minecraft mc, Runnable mend, Vec3[] home) {
        double[] eye = {-3.6, 2.6, 7.2}, to = {0, 0.9, 0};
        for (String id : List.of(Clones.DOUBLE, Clones.SMOKE)) {
            String name = "clones-" + (id.equals(Clones.DOUBLE) ? "doble" : "humo");
            int many = id.equals(Clones.DOUBLE) ? 1 : 3;
            then(4, () -> {
                HatsuRenderer.still(Double.NaN);
                HatsuRenderer.forget();
                mend.run();
                refill(id);
                server(p -> {
                    Mob e = lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 9, NenTechnique.ZETSU);
                    e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
                    e.setHealth(1000);
                });
                watch(mc, home[0], eye, to);
            });
            then(20, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket(id)));
            then(50, () -> {
                photo(mc, name);
                if (Lookalikes.seen().size() != many) error("Se ven " + Lookalikes.seen().size() + " clones de " + id);
                load("nen_ball");
            });
            then(36, () -> photo(mc, name + "-cargan"));
            then(2, () -> watch(mc, home[0], new double[] {-7.6, 3.2, 1.6}, new double[] {0, 1.0, 2.4}));
            if (id.equals(Clones.DOUBLE)) {
                // Él solo hace el gesto: la bola sale de quien la lanza.
                then(2, () -> loose("nen_ball", Double.NaN));
                then(4, () -> photo(mc, name + "-uno-lanza"));
            } else {
                then(1, () -> server(p -> p.setShiftKeyDown(true)));
                then(1, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket(id)));
                then(2, () -> { server(p -> p.setShiftKeyDown(false)); loose("nen_ball", Double.NaN); });
                then(4, () -> photo(mc, name + "-todos-lanzan"));
                then(3, () -> photo(mc, name + "-se-deshacen"));
            }
            then(60, () -> { });
        }
    }

    /** El tercero: lo que se lanza. */
    private static void thrown(Minecraft mc, Runnable mend, Vec3[] home) {
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, mend, home, how, "nen_ball", 8, new double[] {-6.6, 2.8, 1.0}, new double[] {0, 1.2, 4.8}, Shot.of("vuela", 0.16), Shot.of("revienta", 0.48), Shot.of("cascos", 0.8));
            look(mc, mend, home, how, "nen_punch_ranged", 7, new double[] {-5.6, 2.4, 0.8}, new double[] {0, 1.1, 3.8}, Shot.of("vuela", 0.14), Shot.of("pega", 0.38), Shot.of("se-va", 0.6));
            look(mc, mend, home, how, "nen_volley", 14, new double[] {-9.0, 3.6, 3.0}, new double[] {0, 1.2, 7.0}, Shot.of("abanico", 0.15), Shot.of("tuercen", 0.35), Shot.of("llegan", 0.6));
            look(mc, mend, home, how, "star_rain", 8, new double[] {-15, 5.4, -1.0}, new double[] {0, 4.6, 5.4}, Shot.of("figura", 0.16), Shot.of("caen", 0.38), Shot.of("columna", 0.62), Shot.of("queda", 1.4));
            look(mc, mend, home, how, "rose_bomb", 13, new double[] {-24, 10.0, -5.0}, new double[] {0, 5.8, 10.5}, Shot.of("vuela", 0.3), Shot.of("abre", 0.78), Shot.of("revienta", 1.04), Shot.of("sube", 1.5), Shot.of("rosa", 2.4));
            look(mc, mend, home, how, "blood_lance", 8, new double[] {-6.6, 2.6, 1.4}, new double[] {0, 1.1, 4.4}, Shot.of("vuela", 0.15), Shot.of("clava", 0.38), Shot.of("bebe", 0.9));
            look(mc, mend, home, how, "ripper_cyclotron", 7, new double[] {-8.6, 4.6, 0.4}, new double[] {0, 1.0, 6.4}, Shot.of("vuela", 0.2), Shot.of("muerde", 0.4), Shot.of("cruza", 0.58), Shot.of("dientes", 0.95));
            look(mc, mend, home, how, "double_orb", 8, new double[] {-9.0, 3.6, 0.6}, new double[] {0, 1.8, 5.6}, Shot.of("vuelan", 0.2), Shot.of("tocan", 0.4), Shot.of("cruz", 0.56), Shot.of("anillos", 0.9));
            look(mc, mend, home, how, "nen_wave", 4, new double[] {-7.0, 3.0, 1.4}, new double[] {0, 1.4, 4.0}, Shot.of("abre", 0.4), Shot.of("empuja", 1.05), Shot.of("sigue", 1.8));
            look(mc, mend, home, how, "nen_absorption", 6, new double[] {-7.0, 2.6, 0.4}, new double[] {0, 1.2, 3.0}, Shot.of("garfios", 0.1), Shot.of("tira", 0.6), Shot.of("remolino", 1.35), Shot.of("revienta", 1.64));
            look(mc, mend, home, how, "medical_nen", 3.6, new double[] {-4.6, 1.9, 1.0}, new double[] {0, 0.9, 1.9}, Shot.of("cinta", 0.4), Shot.of("late", 1.1), Shot.of("cura", 1.9));
            look(mc, mend, home, how, "aura_radiation", 4.6, new double[] {-15, 6.8, 11}, new double[] {0, 1.8, 0}, Shot.of("cae", 0.06), Shot.of("llena", 0.28), Shot.of("se-pone", 1.1), Shot.of("queda", 2.3));
            look(mc, mend, home, how, "flame_field", 8, new double[] {-9.6, 4.6, 1.0}, new double[] {0, 1.0, 5.4}, Shot.of("mecha", 0.18), Shot.of("prende", 0.5), Shot.of("arde", 2.3), Shot.of("brasas", 5.3));
            look(mc, mend, home, how, "devils_gallery", 6, new double[] {-3.6, 2.2, 3.4}, new double[] {0, 1.1, 0.5}, Shot.of("salen", 0.2), Shot.of("rodean", 0.8), Shot.of("devuelve", 1.4));
        }
        // Sin parar el tiempo y con tres en fila: el dibujo tiene que ir con el proyectil de verdad.
        look(mc, mend, home, "tres-", "ripper_cyclotron", 8, new double[] {-11, 6.0, 5.0}, new double[] {0, 1.0, 11.0}, Shot.of("uno", 0.3), Shot.of("dos", 0.5), Shot.of("tres", 0.7), Shot.of("sigue", 0.95));
        look(mc, mend, home, "tres-", "nen_punch_ranged", 8, new double[] {-9.0, 3.6, 4.0}, new double[] {0, 1.0, 9.0}, Shot.of("uno", 0.25), Shot.of("dos", 0.4), Shot.of("sigue", 0.6));
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        look(mc, mend, home, "noche-", "star_rain", 8, new double[] {-15, 5.4, -1.0}, new double[] {0, 4.6, 5.4}, Shot.of("columna", 0.62));
        look(mc, mend, home, "noche-", "rose_bomb", 13, new double[] {-24, 10.0, -5.0}, new double[] {0, 5.8, 10.5}, Shot.of("abre", 0.78), Shot.of("revienta", 1.04));
        look(mc, mend, home, "noche-", "aura_radiation", 4.6, new double[] {-15, 6.8, 11}, new double[] {0, 1.8, 0}, Shot.of("llena", 0.28));
        // Con lo 3D apagado, la bola y las chispas de antes.
        then(4, () -> {
            server(p -> { p.serverLevel().setDayTime(4_000); lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 14, NenTechnique.ZETSU); });
            NenConfig.COMMON.enable3dModels.set(false);
            mend.run();
            refill("nen_ball");
            watch(mc, home[0], new double[] {-6.6, 2.8, 1.0}, new double[] {0, 1.2, 4.8});
        });
        then(30, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("nen_ball")));
        then(5, () -> photo(mc, "hatsu-nen-ball-sin-3d"));
        matter(mc, mend, home);
    }

    /** El noveno lote: materia, con todas sus maneras. Y la Niebla y el Mar, del décimo. Lo que dura mucho, aquí dura menos. */
    private static void matter(Minecraft mc, Runnable mend, Vec3[] home) {
        NenConfig cfg = NenConfig.COMMON;
        List<ModConfigSpec.IntValue> brief = List.of(cfg.modelSeconds, cfg.goldBlockSeconds, cfg.branchSeconds, cfg.thornSeconds, cfg.ironShieldSeconds);
        then(1, () -> {
            cfg.enable3dModels.set(true);
            brief.forEach(v -> v.set(4));
            cfg.mistSeconds.set(6);
            cfg.seaSeconds.set(6);
        });
        double[] web = {-6.6, 3.0, 2.0}, webTo = {0, 1.0, 3.6}, bones = {-8.4, 4.6, 1.4}, bonesTo = {0, 0.9, 5.0}, iron = {-6.6, 2.8, 2.6}, ironTo = {0, 1.0, 4.0}, sea = {-17, 8.0, -5.0}, seaTo = {0, 1.0, 2.0};
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, mend, home, how, "aura_web", 5, new double[] {-7.4, 5.2, -0.6}, new double[] {0, 0.6, 3.8}, Shot.of("abanico", 0.06), Shot.of("corta", 0.14), Shot.of("marca", 0.3));
            look(mc, mend, home, how, "bone_thorns", 7, bones, bonesTo, Shot.of("crecen", 0.15), Shot.of("se-abren", 0.4), Shot.of("se-caen", 1.2));
            look(mc, mend, home, how, "spider_gold", 7, new double[] {-5.2, 2.1, 2.6}, new double[] {0, 1.55, 0}, Shot.of("toma-forma", 0.35), Shot.of("golpean", 0.66), Shot.of("corona", 0.95), Shot.of("lluvia", 1.5));
            look(mc, mend, home, how, "scale_model", 6, new double[] {-8.4, 4.4, -3.0}, new double[] {0, 1.6, 2.6}, Shot.of("plano", 0.07), Shot.of("papel", 0.17), Shot.of("muro", 0.45), Shot.of("avisa", 3.02), Shot.of("se-pliega", 4.15));
            look(mc, mend, home, how, "branches", 6, new double[] {-6.0, 2.6, 2.0}, new double[] {0, 1.1, 5.0}, Shot.of("raiz", 0.08), Shot.of("abierta", 0.25), Shot.of("agarra", 0.6), Shot.of("lanza", 1.3));
            look(mc, mend, home, how, "iron_dust", 6, iron, new double[] {0, 1.0, 5.4}, Shot.of("tiembla", 0.45), Shot.of("puas", 0.58), Shot.of("quedan", 0.9));
            look(mc, mend, home, how, "mist_field", 6, new double[] {-15, 6.4, -3.0}, new double[] {0, 1.0, 2.0}, Shot.of("rueda", 0.3), Shot.of("se-amontona", 0.85), Shot.of("puesta", 2.6), Shot.of("jirones", 6.9));
            look(mc, mend, home, how, "open_sea", 6, sea, seaTo, Shot.of("sube", 0.25), Shot.of("cuelga", 0.75), Shot.of("rompe", 1.25), Shot.of("puesto", 3.0), Shot.of("tapon", 6.9));
        }
        // Sus otras maneras: con un toque, agachado, o eligiendo otra forma.
        look(mc, mend, home, "toque-", "aura_web", 5, web, webTo, Shot.of("arana", 0.08), Shot.of("lia", 0.35), Shot.of("aprieta", 1.2), Shot.of("se-rompe", 2.7));
        look(mc, mend, home, "agachado-", "aura_web", 5, web, webTo, Shot.of("salta", 0.2), Shot.of("sube", 0.5), Shot.of("atado", 1.2));
        look(mc, mend, home, "agachado-", "bone_thorns", 2.2, new double[] {-3.6, 2.0, -2.4}, new double[] {0, 1.0, 0.5}, Shot.of("salen", 0.15), Shot.of("respiran", 0.8), Shot.of("pincha", 1.5), Shot.of("vuelven", 2.2));
        look(mc, mend, home, "toque-", "iron_dust", 6, iron, ironTo, Shot.of("agarra", 0.07), Shot.of("aprieta", 0.68), Shot.of("aprieta-mas", 1.28), Shot.of("polvo", 1.6));
        look(mc, mend, home, "agachado-", "iron_dust", 6, new double[] {-4.4, 2.1, 2.2}, new double[] {0, 1.05, 0}, Shot.of("placas", 0.2), Shot.of("encajan", 0.6), Shot.of("devuelve", 1.6), Shot.of("se-desmonta", 4.2));
        look(mc, mend, home, "arena-", "iron_dust", 6, new double[] {-8.6, 4.0, 1.0}, new double[] {0, 1.2, 4.8}, Shot.of("remolino", 0.3), Shot.of("dedos", 0.6), Shot.of("jaula", 1.0));
        look(mc, mend, home, "bloque-", "spider_gold", 9, new double[] {-5.2, 2.9, -3.4}, new double[] {0, 1.0, 2.6}, Shot.of("chorro", 0.05), Shot.of("cuaja", 0.15), Shot.of("bloques", 0.5), Shot.of("se-escurre", 4.25));
        for (Shape shape : Shape.of("scale_model")) if (shape != Shape.WALL) {
            double[] eye = shape == Shape.TOWER ? new double[] {-9.8, 5.4, 5.4} : shape == Shape.REFUGE ? new double[] {-8.2, 5.2, -3.6} : new double[] {-13.2, 6.4, 1.0}, to = shape == Shape.TOWER ? new double[] {0, 4.0, 0} : shape == Shape.REFUGE ? new double[] {0, 1.5, 0} : new double[] {0, 2.4, 8.0};
            look(mc, mend, home, shape.id() + "-", "scale_model", 30, eye, to, Shot.of("papel", 0.2), Shot.of("hecho", 0.9), Shot.of("se-recoge", 4.2));
        }
        look(mc, mend, home, "agachado-", "branches", 6, new double[] {-9.2, 4.2, 5.6}, new double[] {0, 3.9, 0}, Shot.of("raices", 0.12), Shot.of("sube", 0.35), Shot.of("tarima", 1.2));
        look(mc, mend, home, "nadie-", "branches", 6, new double[] {-9.4, 5.6, 2.0}, new double[] {0, 0.6, 3.0}, Shot.of("suelo", 0.5), Shot.of("sigue", 1.5));
        // Con el mar puesto: otra ola, lo que sube agachado y la columna, que se pide mirando arriba.
        look(mc, mend, home, "ola-", "open_sea", 6, sea, seaTo, Shot.of("puesto", 1.8), Shot.again("nace", 0.1), Shot.again("corre", 0.4), Shot.again("rompe", 0.9));
        look(mc, mend, home, "agachado-", "open_sea", 6, sea, seaTo, Shot.of("puesto", 1.8), Shot.again("sube", 0.25), Shot.again("llega", 0.6));
        look(mc, mend, home, "columna-", "open_sea", 6, new double[] {-17, 7.0, -5.0}, new double[] {0, 4.0, 1.0}, Shot.of("puesto", 1.8), Shot.again("revienta", 0.15), Shot.again("arriba", 0.6), Shot.again("cae", 1.35));
        // La niebla de otro, sin dibujo: a tres bloques ya no se ve a nadie.
        then(1, () -> {
            brief.forEach(v -> v.set(v.getDefault()));
            cfg.mistSeconds.set(cfg.mistSeconds.getDefault());
            cfg.seaSeconds.set(cfg.seaSeconds.getDefault());
            mend.run();
            inside(mc);
            server(p -> {
                lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), -0.8, 2.4, NenTechnique.ZETSU);
                lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 1.4, 6, NenTechnique.ZETSU);
            });
        });
        then(10, () -> MistVeil.receive(new MistPacket(-1, mc.player.position(), 10, 3, 80, -1)));
        then(30, () -> photo(mc, "hatsu-mist-field-dentro"));
        then(1, () -> MistVeil.receive(new MistPacket(-1, mc.player.position(), 10, 3, 0, -1)));
        then(20, mend::run);
    }

    /** El cuarto: el cuerpo, el hielo y el rayo. */
    private static void bodily(Minecraft mc, Runnable mend, Vec3[] home) {
        double[] range = {-11.5, 5.4, 0.5}, rangeTo = {0, 1.9, 6.6}, head = {-6.4, 3.4, 8.6}, headTo = {0, 2.3, 0.4}, bolt = {-9.6, 4.8, -1.0}, boltTo = {0, 1.0, 5.2};
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, mend, home, how, "skin_fortification", 9, range, rangeTo, Shot.of("hilo", 0.08), Shot.of("revienta", 0.34), Shot.of("cordillera", 0.62), Shot.of("se-hunden", 2.4));
            look(mc, mend, home, how, "nen_roar", 4.6, head, headTo, Shot.of("ojos", 0.06), Shot.of("abre", 0.16), Shot.of("murallas", 0.36), Shot.of("aro", 1.2));
            look(mc, mend, home, how, "aura_ward", 4, new double[] {-7.6, 2.4, 6.6}, new double[] {0, 2.6, 2.0}, Shot.of("levanta", 0.12), Shot.of("ultimo", 0.66), Shot.of("suelo", 0.88));
            look(mc, mend, home, how, "chain_lightning", 5.5, bolt, boltTo, Shot.of("primero", 0.08), Shot.of("salta", 0.3), Shot.of("red", 0.7), Shot.of("descarga", 0.8));
            look(mc, mend, home, how, "frost_nova", 4, new double[] {-6.8, 4.6, 7.4}, new double[] {0, 0.6, 0.2}, Shot.of("copo", 0.05), Shot.of("corona", 0.45), Shot.of("cepos", 1.6), Shot.of("se-rompe", 2.8));
            look(mc, mend, home, how, "muscle_reinforce", 14, new double[] {-2.3, 1.9, 3.3}, new double[] {0, 1.15, 0}, Shot.of("hincha", 0.06), Shot.of("vapor", 0.7), Shot.of("puesto", 2.4));
            look(mc, mend, home, how, "cookie_heal", 14, new double[] {-3.2, 2.0, 2.9}, new double[] {0, 1.2, 0.3}, Shot.of("bocados", 0.34), Shot.of("se-parte", 0.75), Shot.of("dentro", 1.25), Shot.of("migas", 2.6));
            look(mc, mend, home, how, "nen_regen_boost", 14, new double[] {-2.8, 1.9, 2.8}, new double[] {0, 1.1, 0.2}, Shot.of("uno", 0.08), Shot.of("cuatro", 0.6), Shot.of("revientan", 0.8), Shot.of("ko", 1.3));
            look(mc, mend, home, how, "electric_dash", 4.5, new double[] {-8.0, 3.8, -4.0}, new double[] {0, 0.8, 8.0}, Shot.of("flechas", 0.16), Shot.of("railes", 0.4), Shot.of("se-apagan", 0.75));
            look(mc, mend, home, how, "speed_burst", 14, new double[] {-3.0, 1.6, 2.6}, new double[] {0, 0.75, 0}, Shot.of("aprieta", 0.05), Shot.of("puesto", 0.9));
            look(mc, mend, home, how, "blink_step", 14, new double[] {-6.4, 2.0, 3.0}, new double[] {0, 1.0, 3.5}, Shot.of("trazo", 0.05), Shot.of("rodajas", 0.28));
        }
        look(mc, mend, home, "solo-", "chain_lightning", 5.5, bolt, boltTo, Shot.of("otra-vez", 0.22));
        struck(mc, mend, home);
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        look(mc, mend, home, "noche-", "skin_fortification", 9, range, rangeTo, Shot.of("cordillera", 0.62));
        look(mc, mend, home, "noche-", "nen_roar", 4.6, head, headTo, Shot.of("murallas", 0.36));
        // Con lo 3D apagado, los copos y las chispas de antes.
        then(4, () -> {
            server(p -> { p.serverLevel().setDayTime(4_000); lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 14, NenTechnique.ZETSU); });
            NenConfig.COMMON.enable3dModels.set(false);
            mend.run();
            refill("frost_nova");
            watch(mc, home[0], new double[] {-6.8, 4.6, 7.4}, new double[] {0, 0.6, 0.2});
        });
        then(30, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("frost_nova")));
        then(5, () -> photo(mc, "hatsu-frost-nova-sin-3d"));
    }

    /** El octavo lote: golpes y cuerpo. Y el Topo, del décimo. */
    private static void struck(Minecraft mc, Runnable mend, Vec3[] home) {
        double[] near = {-4.6, 2.3, 0.6}, nearTo = {0, 1.0, 1.4};
        Runnable gyo = () -> server(p -> {
            NenCapabilityProvider.get(p).setGyoActiveTicks(200);
            NenCapabilityProvider.sync(p);
        });
        // Bajo tierra va hacia el otro: con la cámara fuera lo lleva el servidor.
        then(1, () -> eachTick = () -> { if (mc.player.isInvisible() && mc.player.getZ() < home[0].z + 4.2) server(p -> p.connection.teleport(p.getX(), p.getY(), p.getZ() + 0.09, 0, 0)); });
        for (String how : new String[] {"", "ojos-"}) look(mc, mend, home, how, "mole", 4.6, new double[] {-6.2, 2.7, 1.2}, new double[] {0, 0.8, 2.6}, Shot.of("se-hunde", 0.15), Shot.of("surco", 1.3), Shot.of("llega", 2.6), Shot.of("revienta", 3.2), Shot.of("cae", 3.7));
        look(mc, mend, home, "golpe-", "mole", 4.6, new double[] {-6.2, 2.7, 1.2}, new double[] {0, 0.8, 2.6}, Shot.of("surco", 1.0), Shot.of("pincha", 1.4), Shot.of("escupe", 1.6), Shot.of("sin-nadie", 1.9));
        then(1, () -> eachTick = null);
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, mend, home, how, "whirl_kick", 2.4, new double[] {-5.6, 3.4, -2.4}, new double[] {0, 0.8, 1.0}, Shot.of("barre", 0.15), Shot.of("vuelta", 0.3), Shot.of("surco", 0.55), Shot.again("segunda", 0.15), Shot.again("revienta", 0.4));
            then(1, () -> eachTick = () -> { if (mc.player.tickCount % 12 == 0) server(ClientCheck::punch); });
            look(mc, mend, home, how, "ember_fists", 2.4, new double[] {-4.2, 2.4, 0.2}, new double[] {0, 1.1, 1.0}, Shot.of("carbon", 0.5), Shot.of("brasa", 1.6), Shot.of("blanco", 2.6), Shot.of("arden", 4.0));
            then(1, () -> eachTick = null);
            look(mc, mend, home, how, "aura_whirl", 3.0, new double[] {-8.6, 3.0, 1.0}, new double[] {0, 2.1, 0.3}, Shot.of("sube", 0.25), Shot.of("gira", 0.6), Shot.of("devuelve", 1.1), Shot.of("se-para", 2.05), Shot.of("salen", 2.3), Shot.of("mareo", 3.3));
            look(mc, mend, home, how, "aura_scalpel", 2.5, new double[] {-3.5, 1.9, 0.2}, new double[] {0, 1.1, 1.45}, Shot.of("uno", 0.08), Shot.again("dos", 0.08), Shot.again("cosido", 0.4), Shot.again("tres", 0.1), Shot.again("hojas", 0.44), Shot.again("venas", 1.6));
            then(1, gyo);
            look(mc, mend, home, how, "node_fist", 2.6, near, nearTo, Shot.of("posa", 0.12), Shot.of("nada", 0.3), Shot.of("espalda", 0.5), Shot.of("nodo", 0.8));
            then(1, () -> {
                gyo.run();
                eachTick = () -> { if (ClientSeries.isDue()) KeyMapping.click(mc.options.keyAttack.getKey()); };
            });
            look(mc, mend, home, how, "sixty_four", 2.6, new double[] {-4.9, 3.1, -0.6}, new double[] {0, 0.75, 2.0}, Shot.of("gajos", 0.5), Shot.of("dos", 1.0), Shot.of("treinta", 3.0), Shot.of("sesenta", 3.5), Shot.of("se-cierra", 4.85), Shot.of("flor", 5.5));
            then(1, () -> eachTick = null);
            opened(mc, mend, home, how);
        }
    }

    /** Un puñetazo de verdad a quien tenga delante. */
    private static void punch(ServerPlayer p) {
        p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(4)).stream().min(Comparator.comparingDouble(p::distanceToSqr)).ifPresent(p::attack);
    }

    /** Los Ocho nodos, uno detrás de otro, hasta la columna. El octavo se pide dos veces, y lo que cuesta se perdona. */
    private static void opened(Minecraft mc, Runnable mend, Vec3[] home, String how) {
        String id = "eight_nodes", name = "hatsu-eight-nodes-" + how;
        Map<Integer, String> shots = Map.of(1, "uno", 4, "cuatro", 7, "siete");
        then(4, () -> {
            HatsuRenderer.still(Double.NaN);
            HatsuRenderer.forget();
            mend.run();
            refill(id);
            if (how.isEmpty()) {
                watch(mc, home[0], new double[] {-3.4, 2.6, 7.6}, new double[] {0, 1.6, 0});
                return;
            }
            inside(mc);
            mc.player.setYRot(0);
            mc.player.setXRot(0);
        });
        then(20, () -> { });
        for (int k = 1; k <= 9; k++) { // el noveno es el octavo otra vez: el juego pregunta si va en serio
            int node = k;
            then(8, () -> refill(id));
            then(4, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket(id)));
            then(9, () -> {
                if (shots.containsKey(node)) photo(mc, name + shots.get(node));
                if (node == 1 && HatsuRenderer.loosed() == 0) error("No se dibuja " + id);
            });
        }
        then(11, () -> photo(mc, name + "columna"));
        then(40, () -> photo(mc, name + "abiertos"));
        then(1, () -> server(p -> {
            if (EightNodes.count(p) != 8) error("No se han abierto los ocho nodos: " + EightNodes.count(p));
            EightNodes.shut(p);
            EightNodes.forgive(p);
        }));
        then(50, () -> { if (HatsuRenderer.count() > 0) error("No se quita al acabar " + id); });
        then(1, () -> server(p -> {
            p.removeAllEffects();
            refill(id);
        }));
    }

    /** El quinto: las agujas, la mirada y las copias. */
    private static void minded(Minecraft mc, Runnable mend, Vec3[] home) {
        double[] strings = {-5.0, 3.4, 13.4}, stringsTo = {0, 3.5, 0.8}, gold = {-8.6, 3.2, -1.6}, goldTo = {0, 2.0, 4.6}, read = {-10.0, 3.2, -0.6}, readTo = {0, 3.2, 5.4}, sent = {-8.6, 3.0, 0.4}, sentTo = {0, 1.2, 4.4};
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, mend, home, how, "puppeteer_dance", 4.6, strings, stringsTo, Shot.of("hilos", 0.14), Shot.of("manos", 0.55), Shot.of("tiron", 1.0), Shot.of("bailan", 2.4));
            look(mc, mend, home, how, "nen_insight", 5, gold, goldTo, Shot.of("vena", 0.2), Shot.of("sube", 0.6), Shot.of("sol", 1.36), Shot.of("pepitas", 5.2));
            look(mc, mend, home, how, "nen_copy", 10, new double[] {-6.4, 2.6, 8.2}, new double[] {0, 2.2, 0}, Shot.of("abre", 0.05), Shot.of("hoja", 0.15), Shot.of("vueltas", 1.0), Shot.of("portazo", 2.1));
            look(mc, mend, home, how, "aura_reading", 7, read, readTo, Shot.of("ojo", 0.36), Shot.of("aros", 0.7), Shot.of("encajan", 1.26), Shot.of("se-queda", 3.2));
            look(mc, mend, home, how, "hypnotic_needle", 5, new double[] {-7.2, 3.0, 0.6}, new double[] {0, 1.9, 3.6}, Shot.of("vuela", 0.24), Shot.of("clava", 0.38), Shot.of("espirales", 0.9), Shot.of("pequena", 3.0));
            look(mc, mend, home, how, "spiritual_message", 7, sent, sentTo, Shot.of("sale", 0.07), Shot.of("de-punta", 0.2), Shot.of("atraviesa", 0.32), Shot.of("vuelve", 0.66), Shot.of("a-la-mano", 0.95));
            look(mc, mend, home, how, "spore_cloud", 9, new double[] {-13, 6.0, 1.0}, new double[] {0, 2.4, 6.0}, Shot.of("salta", 0.09), Shot.of("paracaidas", 0.75), Shot.again("tira", 0.18), Shot.again("setas", 0.65), Shot.again("veneno", 2.4));
            look(mc, mend, home, how, "scale_powder", 4.4, new double[] {-7.6, 4.4, 8.4}, new double[] {0, 1.4, 0}, Shot.of("alas", 0.14), Shot.of("atras", 0.34), Shot.of("aletazo", 0.5), Shot.of("en-corro", 1.0), Shot.of("caen", 2.0));
            look(mc, mend, home, how, "texture_surprise", 14, new double[] {-4.4, 2.6, 4.6}, new double[] {0, 1.0, 0}, Shot.of("panuelo", 0.12), Shot.of("figura", 0.4), Shot.of("nadie", 0.72), Shot.of("vacio", 0.95));
            look(mc, mend, home, how, "gallery_fake", 14, new double[] {-6.0, 2.8, 0.4}, new double[] {0, 1.5, 2.4}, Shot.of("encierra", 0.13), Shot.of("otro-igual", 0.44), Shot.of("ocho", 0.6), Shot.of("en-fila", 1.2));
            look(mc, mend, home, how, "copy_object", 14, new double[] {0.8, 2.0, 5.4}, new double[] {0.6, 1.5, 0}, Shot.of("puntos", 0.05), Shot.of("color", 0.3), Shot.of("encoge", 0.54), Shot.of("dos", 0.72));
            look(mc, mend, home, how, "nen_whisper", 9, new double[] {-10.5, 4.2, 1.0}, new double[] {0, 1.0, 6.4}, Shot.of("para", 0.08), Shot.of("sigue", 0.2), Shot.of("se-hunde", 0.42), Shot.of("estalla", 0.56));
            look(mc, mend, home, how, "needle_curse", 5, new double[] {-5.4, 2.4, 1.4}, new double[] {0, 1.7, 3.0}, Shot.of("hilo", 0.06), Shot.of("coronilla", 0.36), Shot.of("tiron", 0.56), Shot.of("solo", 1.6));
            look(mc, mend, home, how, "pin_needle", 5, new double[] {-5.2, 2.2, 1.6}, new double[] {0, 1.1, 3.3}, Shot.of("cuatro", 0.06), Shot.of("vuelan", 0.2), Shot.of("marco", 0.62), Shot.of("saltan", 3.2));
            look(mc, mend, home, how, "nen_vision", 14, new double[] {-8.0, 4.8, 8.0}, new double[] {0, 0.8, 0}, Shot.of("aro", 0.05), Shot.of("ojos", 0.16), Shot.of("barre", 0.4), Shot.of("cuadricula", 0.75));
        }
        look(mc, mend, home, "bloque-", "nen_insight", 14, gold, goldTo, Shot.of("sube", 0.6), Shot.of("sol", 1.36));
        look(mc, mend, home, "bloque-", "spiritual_message", 14, sent, sentTo, Shot.of("taladra", 0.3), Shot.of("vuelve", 0.66));
        tricked(mc, mend, home);
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        look(mc, mend, home, "noche-", "puppeteer_dance", 4.6, strings, stringsTo, Shot.of("tiron", 1.0));
        look(mc, mend, home, "noche-", "nen_insight", 5, gold, goldTo, Shot.of("sol", 1.36));
        look(mc, mend, home, "noche-", "aura_reading", 7, read, readTo, Shot.of("encajan", 1.26));
        // Con lo 3D apagado, el polvo de antes.
        then(4, () -> {
            HatsuRenderer.forget();
            server(p -> p.serverLevel().setDayTime(4_000));
            NenConfig.COMMON.enable3dModels.set(false);
            mend.run();
            refill("scale_powder");
            server(p -> lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 4.4, NenTechnique.ZETSU));
            watch(mc, home[0], new double[] {-7.6, 4.4, 8.4}, new double[] {0, 1.4, 0});
        });
        then(30, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("scale_powder")));
        then(5, () -> photo(mc, "hatsu-scale-powder-sin-3d"));
    }

    /** Un gato, para Tinta viva: cada número es una tinta. */
    private static final String CAT = "................" + "..1.........1..." + ".151.......151.." + ".1551.....1551.." + ".1555111115551.." + ".1555555555551.." + "155555555555551." + "155335555533551." + "155315555513551."
            + "155555545555551." + ".1555541455551.." + ".1555554555551.." + "..15555555551..1" + "..15585558551.18" + "..1558555855111." + "...111...111....";

    private static byte[] cat() {
        byte[] out = new byte[Sketch.SIZE];
        for (int i = 0; i < CAT.length(); i++) out[i] = (byte) (CAT.charAt(i) == '.' ? 0 : CAT.charAt(i) - '0');
        return out;
    }

    private static void choose(Consumer<TrickState> what) { server(p -> what.accept(NenCapabilityProvider.get(p).tricks())); }

    /** Los que engañan, invocan o piden un precio. Los que sacan criaturas van en marcha: a ellas no se las puede parar. */
    private static void tricked(Minecraft mc, Runnable mend, Vec3[] home) {
        Runnable tidy = () -> {
            server(Tricks::stop);
            mend.run();
        };
        double[] run = {-7.0, 3.0, 1.4}, runTo = {0, 0.9, 4.0}, band = {-7.2, 3.6, 6.0}, bandTo = {0, 1.0, 1.6}, sewn = {-7.4, 2.8, -2.2}, sewnTo = {0, 1.2, 1.4};
        NenConfig cfg = NenConfig.COMMON;
        List<ModConfigSpec.IntValue> brief = List.of(cfg.threadTicks, cfg.lordTicks, cfg.trickMirageTicks, cfg.trickInkTicks, cfg.trickRiteTicks);
        then(1, () -> {
            brief.forEach(v -> v.set(60));
            cfg.trickFluteTicks.set(160);
        });
        for (String how : new String[] {"", "ojos-"}) {
            then(1, () -> choose(s -> s.draw(Pick.Drawn.TIGER)));
            look(mc, tidy, home, how, "living_ink", 7, run, runTo, Shot.of("trazo", 0.2), Shot.of("sale", 0.45), Shot.of("corre", 1.1), Shot.of("zarpazo", 1.75), Shot.of("se-corre", 3.4));
            look(mc, tidy, home, how, "paper_folding", 8, run, runTo, Shot.of("dobla", 0.15), Shot.of("la-hoja", 0.3), Shot.of("vuela", 0.9), Shot.of("estalla", 1.7), Shot.of("confeti", 1.95));
            look(mc, tidy, home, how, "mirages", 6, new double[] {-8.0, 5.0, 2.0}, new double[] {0, 0.5, 5.4}, Shot.of("se-raja", 0.16), Shot.of("se-vencen", 0.5), Shot.of("hueco", 2.0), Shot.of("encaja", 3.35));
            look(mc, tidy, home, how, "three_beast_flute", 7.5, band, bandTo, Shot.of("silencio", 0.3), Shot.of("la-primera", 0.8), Shot.of("las-tres", 1.5), Shot.of("la-clave", 2.3), Shot.again("la-nota", 0.3), Shot.again("la-marca", 1.0), Shot.again("muerde", 2.2));
        }
        then(1, () -> choose(s -> {
            s.draw(Pick.Drawn.SKETCH);
            s.setSketch(cat());
            s.fold(Pick.Figure.FROG, Pick.Use.VENOM);
            s.setMirage(Pick.Mirage.TWINS);
        }));
        for (String how : new String[] {"", "ojos-"}) {
            look(mc, tidy, home, how, "life_thread", 4.4, sewn, sewnTo, Shot.of("aguja", 0.22), Shot.of("cose", 0.5), Shot.of("atados", 2.2), Shot.of("deshace", 3.4));
            look(mc, tidy, home, how, "element_lord", 3.2, new double[] {-8.6, 4.2, 2.6}, new double[] {0, 1.0, 0.2}, Shot.of("aprieta", 0.08), Shot.of("estalla", 0.28), Shot.of("corre", 0.55), Shot.of("queda", 1.9));
        }
        for (String how : new String[] {"", "ojos-"}) look(mc, tidy, home, how, "perfect_pulse", 6, new double[] {-4.4, 2.5, 3.0}, new double[] {0, 0.9, 0}, Shot.of("monta", 0.3), Shot.of("suben", 1.5), Shot.of("late", 2.06));
        then(1, () -> server(LivingEntity::removeAllEffects));
        look(mc, tidy, home, "dibujo-", "living_ink", 5, run, runTo, Shot.of("la-hoja", 0.34), Shot.of("cae", 0.6), Shot.of("pelea", 1.6));
        then(1, () -> choose(s -> s.draw(Pick.Drawn.MICE)));
        look(mc, tidy, home, "tres-", "living_ink", 6, run, runTo, Shot.of("gotas", 0.32), Shot.of("ratones", 0.65), Shot.of("corren", 1.3));
        look(mc, tidy, home, "rana-", "paper_folding", 7, run, runTo, Shot.of("al-suelo", 0.6), Shot.of("salta", 1.3), Shot.of("veneno", 2.4));
        then(1, () -> choose(s -> s.fold(Pick.Figure.PLANE, Pick.Use.TRACK)));
        look(mc, tidy, home, "avion-", "paper_folding", 7, run, runTo, Shot.of("recto", 0.65), Shot.of("el-ojo", 1.2));
        then(1, () -> choose(s -> s.fold(Pick.Figure.DOLL, Pick.Use.LISTEN)));
        look(mc, tidy, home, "muneco-", "paper_folding", 14, run, runTo, Shot.of("se-planta", 0.6), Shot.of("espera", 1.8));
        for (Shape shape : Shape.of(Lord.ID)) if (shape != Shape.FIRE) look(mc, tidy, home, shape.id() + "-", Lord.ID, 3.2, new double[] {-8.6, 4.2, 2.6}, new double[] {0, 1.0, 0.2}, Shot.of("estalla", 0.28), Shot.of("corre", 0.55), Shot.of("queda", 1.9));
        look(mc, tidy, home, "sujeta-", "life_thread", 4.4, sewn, sewnTo, Shot.of("atados", 1.2), Shot.again("tira", 0.1), Shot.again("lo-sujeta", 0.45), Shot.again("se-deshace", 1.1));
        look(mc, tidy, home, "iguales-", "mirages", 8, band, bandTo, Shot.of("estalla", 0.1), Shot.of("montones", 0.32), Shot.of("los-cuatro", 1.5));
        then(6, () -> photo(mc, "hatsu-mirages-iguales-siguen")); // ya sin parar: los de verdad
        then(1, () -> choose(s -> s.setMirage(Pick.Mirage.LIFE)));
        look(mc, tidy, home, "muere-", "mirages", 5, run, runTo, Shot.of("empieza", 0.25), Shot.of("se-ve", 0.8), Shot.of("caido", 1.8), Shot.of("despierta", 3.1));
        then(1, () -> {
            brief.forEach(v -> v.set(v.getDefault()));
            cfg.trickFluteTicks.set(cfg.trickFluteTicks.getDefault());
        });
        // El pájaro, de lado y desde su espalda: poco rato, que se va lejos.
        for (boolean own : new boolean[] {false, true}) {
            then(4, () -> {
                tidy.run();
                refill(Ink.ID);
                choose(s -> s.draw(Pick.Drawn.BIRD));
                if (own) inside(mc); else watch(mc, home[0], new double[] {-5.6, 2.4, 5.0}, new double[] {0, 1.4, 1.4});
            });
            then(10, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket(Ink.ID)));
            then(own ? 14 : 9, () -> photo(mc, "hatsu-living-ink-pajaro" + (own ? "" : "-sube")));
            if (!own) then(8, () -> photo(mc, "hatsu-living-ink-pajaro-de-lado"));
        }
        // Un lobo delante, y mirándolo: en la gente del mod no se entra.
        Runnable wolf = () -> {
            tidy.run();
            server(p -> {
                Wolf w = EntityType.WOLF.create(p.serverLevel());
                w.moveTo(p.getX(), p.getY(), p.getZ() + 3.4, 180, 0);
                w.setNoAi(true);
                p.serverLevel().addFreshEntity(w);
                p.connection.teleport(home[0].x, home[0].y, home[0].z, 0, 17);
            });
        };
        double[] host = {-4.6, 2.0, 5.6}, hostTo = {0, 0.8, 2.0};
        for (String how : new String[] {"", "ojos-"}) look(mc, wolf, home, how, "two_in_one", 14, host, hostTo, Shot.of("se-cae", 0.08), Shot.of("se-levanta", 0.45), Shot.of("entra", 0.55), Shot.of("dentro", 1.1), Shot.again("se-despega", 0.15), Shot.again("se-escurre", 0.55));
        look(mc, wolf, home, "muere-", "two_in_one", 14, host, hostTo, Shot.of("dentro", 1.1), Shot.again("revienta", 0.06), Shot.again("se-va", 0.22), Shot.again("vuelve", 0.8));
        Runnable bled = () -> {
            tidy.run();
            server(p -> {
                Mob e = lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 2.2, 4.6, NenTechnique.ZETSU);
                e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
                e.setHealth(1000);
                p.setGameMode(GameType.SURVIVAL); // en creativo no duele, y no hay ritual
                BloodRite.sample(p, e);
            });
        };
        then(1, () -> cfg.trickRiteTicks.set(70));
        double[] rite = {-5.4, 4.2, -1.6}, riteTo = {0.6, 0.6, 1.8};
        for (String how : new String[] {"", "ojos-"}) look(mc, bled, home, how, "blood_rite", 14, rite, riteTo, Shot.of("una-gota", 0.15), Shot.of("se-dibuja", 0.7), Shot.of("los-hilos", 1.45), Shot.of("le-ata", 2.0), Shot.again("corte", 0.12), Shot.again("en-el", 0.25));
        look(mc, bled, home, "golpe-", "blood_rite", 14, rite, riteTo, Shot.of("le-ata", 2.0), Shot.again("te-pegan", 0.12), Shot.again("le-llega", 0.25));
        then(1, () -> {
            cfg.trickRiteTicks.set(cfg.trickRiteTicks.getDefault());
            server(p -> p.setGameMode(GameType.CREATIVE));
        });
        hearts(mc, tidy, home);
        then(4, tidy);
    }

    /** Cinco corazones: a la espalda, gastando uno, robándolo, quedándoselo y salvándole la vida. */
    private static void hearts(Minecraft mc, Runnable tidy, Vec3[] home) {
        String[] kept = {"nen_ball", "aura_burst", "lightning_palm", "texture_surprise", "needle_curse"};
        Consumer<Integer> give = many -> choose(s -> {
            s.hearts().clear();
            s.wear(0);
            for (int i = 0; i < many; i++) s.addHeart(new Heart("entity.myhunterxh.cazador_renegado", kept[i]));
        });
        List<String>[] bar = new List[1];
        double[] back = {-3.0, 2.2, -4.6}, backTo = {0, 1.7, 0}, front = {-3.0, 1.7, 5.6}, frontTo = {0, 2.1, -0.4};
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            bar[0] = List.copyOf(cap.getEquippedHatsus());
            List<String> on = new ArrayList<>(bar[0]);
            on.set(0, Hearts.ID); // solo se ven con él en la barra
            cap.setEquippedHatsus(on);
        }));
        then(1, () -> give.accept(5));
        then(4, () -> { tidy.run(); watch(mc, home[0], back, backTo); });
        then(30, () -> photo(mc, "hatsu-five-hearts-a-la-espalda"));
        then(1, () -> watch(mc, home[0], front, frontTo));
        then(3, () -> photo(mc, "hatsu-five-hearts-de-frente"));
        for (String how : new String[] {"", "ojos-"}) {
            then(1, () -> give.accept(5));
            look(mc, tidy, home, how, Hearts.ID, 7, front, frontTo, Shot.of("crece", 0.2), Shot.of("grita", 0.34), Shot.of("se-deshace", 1.15), Shot.of("a-la-mano", 1.5));
        }
        look(mc, tidy, home, "toque-", Hearts.ID, 4.4, new double[] {-5.4, 2.5, -1.6}, new double[] {0, 1.25, 1.9}, Shot.of("la-mano", 0.16), Shot.of("por-dentro", 0.32), Shot.of("aprieta", 0.55));
        then(1, () -> give.accept(4));
        then(4, () -> {
            tidy.run();
            server(p -> lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 4.4, NenTechnique.ZETSU));
            watch(mc, home[0], new double[] {-5.4, 2.5, -1.6}, new double[] {0, 1.25, 1.9});
        });
        then(20, () -> { });
        happens(mc, "hatsu-five-hearts-queda-", p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(8)).stream().findFirst().ifPresent(e -> {
            Hearts.keep(p, e);
            e.kill();
        }), Shot.of("se-le-va", 0.65), Shot.of("raices", 0.9), Shot.of("la-mascara", 1.25), Shot.of("al-hombro", 1.55), Shot.of("los-cinco", 2.05));
        then(1, () -> give.accept(5));
        then(4, () -> {
            tidy.run();
            server(p -> p.setGameMode(GameType.SURVIVAL));
            watch(mc, home[0], new double[] {-2.6, 2.0, 5.8}, new double[] {0, 2.15, -0.2});
        });
        then(20, () -> { });
        happens(mc, "hatsu-five-hearts-salva-", p -> p.hurt(p.damageSources().magic(), 1000), Shot.of("la-raya", 0.3), Shot.of("da-la-vuelta", 0.6), Shot.of("entra", 0.76), Shot.of("un-latido", 0.92), Shot.of("dos", 1.4), Shot.of("tres", 1.95), Shot.of("las-hojas", 2.9));
        then(1, () -> {
            give.accept(0);
            server(p -> {
                p.setGameMode(GameType.CREATIVE);
                NenCapabilityProvider.get(p).setEquippedHatsus(bar[0]);
            });
        });
    }

    /** Lo que enseña la pantalla de elegir: el gato dibujado y tres corazones, uno de ellos sin Hatsu. */
    private static CompoundTag chosen() {
        TrickState s = new TrickState();
        s.draw(Pick.Drawn.SKETCH);
        s.setSketch(cat());
        s.fold(Pick.Figure.CRANE, Pick.Use.LISTEN);
        s.addHeart(new Heart("entity.myhunterxh.hisoka", "texture_surprise"));
        s.addHeart(new Heart("entity.myhunterxh.cazador_renegado", "aura_sense"));
        s.addHeart(new Heart("entity.myhunterxh.carmesi_purpura", ""));
        CompoundTag tag = s.save();
        tag.merge(s.saveHearts());
        return tag;
    }

    /** El sexto lote: los de nacimiento. Cada uno con el cuerpo de su raza, que sin él no salen, y con el aura del color con que se enseñaron. */
    private static void inborn(Minecraft mc, Runnable mend, Vec3[] home) {
        Runnable back = grown();
        double[] wave = {-9.4, 4.4, -0.8}, waveTo = {0, 1.0, 5.0}, moon = {-8.0, 3.0, 6.4}, moonTo = {0.4, 2.6, 0.2}, blood = {-6.4, 3.2, -0.4}, bloodTo = {0, 1.2, 2.4};
        for (String how : new String[] {"", "ojos-"}) {
            born(mc, mend, Race.HUMANA);
            look(mc, mend, home, how, "rayo_vital", 6.5, new double[] {-6.3, 2.5, 3.7}, new double[] {0, 1.05, 3.3}, Shot.of("corazon", 0.25), Shot.of("hebras", 1.55), Shot.of("ancho", 3.05), Shot.of("blanco", 5.7));
            born(mc, mend, Race.VAMPIRO);
            look(mc, mend, home, how, "control_sangre", 5, blood, bloodTo, Shot.of("sale", 0.26), Shot.of("aro", 1.2), Shot.again("barrena", 0.12), Shot.again("florece", 0.36));
            born(mc, mend, Race.AUTOMATA);
            look(mc, mend, home, how, "brazo_cable", 7.4, new double[] {-6.0, 2.0, 2.6}, new double[] {0, 1.2, 3.0}, Shot.of("sale", 0.1), Shot.of("agarra", 0.2), Shot.of("a-rastras", 0.3), Shot.of("carrete", 0.4), Shot.of("encaja", 0.65), Shot.of("vapor", 0.9));
            born(mc, mend, Race.AGUA);
            look(mc, mend, home, how, "marea", 5, wave, waveTo, Shot.of("nace", 0.1), Shot.of("cresta", 0.26), Shot.of("peces", 0.44), Shot.of("rompe", 0.72), Shot.of("se-escurre", 1.35));
            born(mc, mend, Race.LOBO);
            look(mc, mend, home, how, "aullido", 4.6, moon, moonTo, Shot.of("luna", 0.2), Shot.of("cabeza-atras", 0.36), Shot.of("capas", 0.75), Shot.of("manada", 1.25), Shot.of("clavados", 2.5));
            born(mc, mend, Race.CANIBAL);
            look(mc, mend, home, how, "mollogones", 3.6, new double[] {-5.0, 2.6, 3.9}, new double[] {0, 1.6, 1.0}, Shot.of("revientan", 0.3), Shot.of("suelo", 0.55), Shot.of("se-estira", 0.9), Shot.of("bocas", 1.3), Shot.of("otra", 1.75), Shot.of("muerde", 1.8));
        }
        // El segundo toque agachado: en vez de la barrena, el látigo.
        born(mc, mend, Race.VAMPIRO);
        look(mc, mend, home, "latigo-", "control_sangre", 5, blood, bloodTo, Shot.of("aro", 1.2), Shot.again("sale", 0.12), Shot.again("barre", 0.36));
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        born(mc, mend, Race.AGUA);
        look(mc, mend, home, "noche-", "marea", 5, wave, waveTo, Shot.of("peces", 0.44));
        born(mc, mend, Race.LOBO);
        look(mc, mend, home, "noche-", "aullido", 4.6, moon, moonTo, Shot.of("manada", 1.25));
        // Con lo 3D apagado, los brazos de antes.
        then(4, () -> {
            HatsuRenderer.forget();
            server(p -> p.serverLevel().setDayTime(4_000));
            NenConfig.COMMON.enable3dModels.set(false);
        });
        born(mc, mend, Race.CANIBAL);
        then(1, () -> {
            refill("mollogones");
            server(p -> lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 3.6, NenTechnique.ZETSU));
            watch(mc, home[0], new double[] {-5.0, 2.6, 3.9}, new double[] {0, 1.6, 1.0});
        });
        then(20, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("mollogones")));
        then(28, () -> photo(mc, "hatsu-mollogones-sin-3d"));
        back.run();
    }

    /** El séptimo lote: los que se aprenden en la aldea de cada raza. */
    private static void village(Minecraft mc, Runnable mend, Vec3[] home) {
        Runnable back = grown();
        double[] ring = {-9.6, 4.6, -7.6}, ringTo = {0.4, 2.2, 1.0}, dome = {-6.9, 3.5, 7.6}, domeTo = {0, 1.3, 0};
        for (String how : new String[] {"", "ojos-"}) {
            schooled(mc, mend, Race.HUMANA);
            look(mc, mend, home, how, "bandada", 5, ring, ringTo, Shot.of("capa", 0.1), Shot.of("ojos", 0.3), Shot.of("revientan", 0.55), Shot.of("encima", 1.0), Shot.of("dan-vueltas", 3.0), Shot.of("se-van", 6.05));
            schooled(mc, mend, Race.VAMPIRO);
            look(mc, mend, home, how, "niebla_roja", 3.4, new double[] {-5.2, 2.2, 2.4}, new double[] {0, 1.0, 0.6}, Shot.of("roja", 0.06), Shot.of("revienta", 0.22), Shot.of("jirones", 0.6), Shot.of("vuelve", 1.9));
            schooled(mc, mend, Race.AUTOMATA);
            look(mc, mend, home, how, "canon_nucleo", 6, new double[] {-9.8, 3.6, 0.2}, new double[] {0, 1.1, 5.6}, Shot.of("apagado", 0.06), Shot.of("chorro", 0.3), Shot.of("vapor", 1.3), Shot.of("se-cierra", 5.9));
            schooled(mc, mend, Race.AGUA);
            look(mc, mend, home, how, "burbuja", 7.5, dome, domeTo, Shot.of("sube", 0.34), Shot.of("se-cierra", 0.58), Shot.of("peces", 1.9), Shot.of("se-cae", 8.34), Shot.again("golpe", 0.14));
            schooled(mc, mend, Race.LOBO);
            look(mc, mend, home, how, "desgarro", 2.8, new double[] {-5.4, 2.9, -1.3}, new double[] {0, 1.55, 2.0}, Shot.of("derecha", 0.23), Shot.of("izquierda", 0.47), Shot.of("arriba", 0.6), Shot.of("cae", 0.76), Shot.of("zanjas", 1.0));
            schooled(mc, mend, Race.CANIBAL);
            look(mc, mend, home, how, "dentellada", 3.6, new double[] {-5.2, 2.3, 1.1}, new double[] {0, 1.25, 1.9}, Shot.of("abierta", 0.17), Shot.of("se-cierra", 0.25), Shot.of("tira", 0.5), Shot.of("vuelve", 1.1));
        }
        // La Niebla roja se corta si golpea: tiene que volver a vérsele en el momento.
        schooled(mc, mend, Race.VAMPIRO);
        then(4, () -> {
            refill("niebla_roja");
            watch(mc, home[0], new double[] {-5.2, 2.2, 2.4}, new double[] {0, 1.0, 0.6});
        });
        then(10, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket("niebla_roja")));
        then(12, () -> {
            if (!HatsuRenderer.hides(mc.player)) error("Hecho niebla se le sigue viendo el cuerpo");
            server(RedMist::solid);
        });
        then(8, () -> {
            if (HatsuRenderer.hides(mc.player)) error("Deja de ser niebla y no se le vuelve a ver");
            photo(mc, "hatsu-niebla-roja-cortada");
        });
        then(4, () -> server(p -> p.serverLevel().setDayTime(18_000)));
        schooled(mc, mend, Race.HUMANA);
        look(mc, mend, home, "noche-", "bandada", 5, ring, ringTo, Shot.of("encima", 1.0));
        schooled(mc, mend, Race.AGUA);
        look(mc, mend, home, "noche-", "burbuja", 7.5, dome, domeTo, Shot.of("peces", 1.9));
        then(4, () -> server(p -> p.serverLevel().setDayTime(4_000)));
        // Y sin nadie delante: no hay a quién taparle los ojos.
        schooled(mc, mend, Race.HUMANA);
        look(mc, mend, home, "nadie-", "bandada", 5, ring, ringTo, Shot.of("encima", 1.0));
        back.run();
    }

    /** A nivel 60, que es cuando se saben todos. Devuelve lo que lo deja como estaba. */
    private static Runnable grown() {
        int[] xp = new int[1];
        List<String> had = new ArrayList<>();
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            xp[0] = cap.getHunterXP();
            had.addAll(cap.getEquippedHatsus());
            cap.setHunterXP(NenProgression.xpForLevel(60));
            NenProgression.recalculate(cap);
        }));
        return () -> then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.race().growLimbs(0);
            Races.become(p, Race.HUMANA, HunterClan.NONE);
            cap.setHunterXP(xp[0]);
            NenProgression.recalculate(cap);
            cap.setEquippedHatsus(had);
            NenCapabilityProvider.sync(p);
        }));
    }

    /** Lo pone de esa raza y le enseña el de su aldea, sin ir hasta allí. */
    private static void schooled(Minecraft mc, Runnable mend, Race race) {
        born(mc, mend, race);
        then(1, () -> server(Births::teach));
        then(8, () -> {
            if (!NenCapabilityProvider.get(mc.player).hasLearnedHatsu(Births.villageOf(race).id())) error("No se aprende el Hatsu de la aldea de " + race);
            ClientSpeech.clear();
        });
    }

    /** Lo pone de esa raza y espera a que se le despierte el suyo, que se mira una vez por segundo. */
    private static void born(Minecraft mc, Runnable mend, Race race) {
        then(1, () -> {
            mend.run(); // que a los mollogones de antes no les quede a quién pegar
            server(p -> {
                NenCapabilityProvider.get(p).race().growLimbs(0);
                Races.become(p, race, HunterClan.NONE);
                NenCapabilityProvider.sync(p);
            });
        });
        then(30, () -> {
            if (!NenCapabilityProvider.get(mc.player).hasLearnedHatsu(Births.of(race).id())) error("No se despierta el Hatsu de " + race);
            ClientSpeech.clear(); // el aviso de que se ha despertado taparía la foto
        });
    }

    /** Con qué tipo de Nen se enseñó cada uno de los de nacimiento, que no tienen. */
    private static final Map<String, NenType> SHOWN = Map.ofEntries(Map.entry("rayo_vital", NenType.ENHANCER), Map.entry("control_sangre", NenType.EMITTER), Map.entry("brazo_cable", NenType.CONJURER), Map.entry("marea", NenType.TRANSMUTER), Map.entry("aullido", NenType.MANIPULATOR), Map.entry("mollogones", NenType.SPECIALIST),
            Map.entry("bandada", NenType.MANIPULATOR), Map.entry("niebla_roja", NenType.SPECIALIST), Map.entry("canon_nucleo", NenType.EMITTER), Map.entry("burbuja", NenType.CONJURER), Map.entry("desgarro", NenType.ENHANCER), Map.entry("dentellada", NenType.TRANSMUTER));

    /** En los que dan a varios, dónde están los demás: a un lado y hacia delante, en bloques. */
    private static final Map<String, double[][]> AROUND = Map.ofEntries(Map.entry("skin_fortification", new double[][] {{0.3, 5.0}}), Map.entry("nen_roar", new double[][] {{-4.6, -2.0}, {4.4, 2.4}}), Map.entry("frost_nova", new double[][] {{-3.6, -1.6}, {3.4, 2.0}}),
            Map.entry("chain_lightning", new double[][] {{3.6, 7.4}, {0.6, 10.6}, {-3.4, 9.2}, {-4.4, 5.2}}), Map.entry("puppeteer_dance", new double[][] {{-4.2, 2.4}, {4.4, 1.0}, {3.0, -3.6}, {-3.4, -3.0}}),
            Map.entry("scale_powder", new double[][] {{-4.0, -2.2}, {4.4, 1.6}}), Map.entry("spore_cloud", new double[][] {{-2.6, 10.4}, {2.4, 7.6}}), Map.entry("nen_whisper", new double[][] {{1.8, 10.2}}),
            Map.entry("control_sangre", new double[][] {{-3.0, 2.6}, {2.8, 3.6}}), Map.entry("marea", new double[][] {{-2.6, 6.2}, {3.0, 4.4}}), Map.entry("aullido", new double[][] {{-3.6, 1.6}, {4.0, 3.4}}), Map.entry("bandada", new double[][] {{-4.6, 3.0}, {3.8, -4.2}}), Map.entry("canon_nucleo", new double[][] {{0.2, 9.5}}), Map.entry("desgarro", new double[][] {{-2.2, 2.9}}));
    /** Los que se quedan puestos más de diez segundos. Solo se espera a que se quite el más corto; los demás se quitan a mano. */
    private static final Set<String> WORN = Set.of("muscle_reinforce", "cookie_heal", "speed_burst", "needle_curse", "aura_reading", "mollogones");
    /** De esos, los que de lado se esperan enteros para ver que se quitan. */
    private static final Set<String> WAITED = Set.of("speed_burst", "mollogones");
    /** Lo que hay que llevar en la mano para lanzarlos, y lo que hay que tener delante. Se pide al usarlo: esta clase se carga antes de que existan los objetos del mod. */
    private static final Map<String, Supplier<Item>> HELD = Map.of("copy_object", () -> Items.DIAMOND_SWORD, "spiritual_message", () -> Items.DIAMOND_SWORD, "ember_fists", () -> Items.AIR, // con algo en la mano no arden
            "blood_rite", () -> ModItems.ARMS.get(Arm.GUADANA).get());
    private static final Set<Item> LENT = Set.of(Items.DIAMOND_SWORD, Items.DIAMOND_PICKAXE, Items.BRICKS, Items.GOLDEN_SWORD);

    /** Sin recarga, con toda el aura y siendo de su tipo. */
    private static void refill(String id) {
        server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setNenType(SHOWN.getOrDefault(id, HatsuRegistry.get(id).type()));
            cap.setHatsuCooldown(id, 0);
            cap.setCurrentAura(cap.getMaxAura());
            cap.setCollapseLockout(0);
            p.setHealth(p.getMaxHealth()); // los de nacimiento se pagan con vida y con comida
            p.getFoodData().setFoodLevel(20);
            NenCapabilityProvider.sync(p);
        });
    }

    /** Hacia dónde hay que mirar para que caigan donde toca. */
    private static final Map<String, Integer> PITCH = Map.of("aura_sense", 25, "skin_fortification", 9, "spore_cloud", 30, "two_in_one", 17);

    /** Las maneras que se lanzan agachado, y las que no se cargan: un toque y ya. */
    private static final Set<String> CROUCHED = Set.of("agachado-", "arena-"), TAPPED = Set.of("toque-", "agachado-");

    /** Los que duran, en ticks: hay que verlos acabar antes de pasar al siguiente. */
    private static final Map<String, Integer> LONG = Map.ofEntries(Map.entry("nen_barrier", 200), Map.entry("gravity_well", 170), Map.entry("terpsichora", 280), Map.entry("smoky_jail", 155), Map.entry("flame_field", 150), Map.entry("frost_nova", 150),
            Map.entry("electric_dash", 140), Map.entry("puppeteer_dance", 150), Map.entry("scale_powder", 140), Map.entry("spore_cloud", 170), Map.entry("nen_insight", 140), Map.entry("ember_fists", 200), Map.entry("aura_whirl", 130), Map.entry("bandada", 170), Map.entry("canon_nucleo", 150), Map.entry("burbuja", 200), Map.entry("perfect_pulse", 270), Map.entry("scale_model", 150), Map.entry("branches", 190), Map.entry("iron_dust", 130), Map.entry("bone_thorns", 130), Map.entry("spider_gold", 130), Map.entry("aura_web", 110), Map.entry("mist_field", 160), Map.entry("mirages", 150), Map.entry("open_sea", 140), Map.entry("element_lord", 70), Map.entry("mole", 60));

    /** Lanza {@code id} a alguien que está a {@code far} bloques y le hace sus fotos, parándolo en cada una. {@code how}: de lado, «ojos-» o «noche-». */
    private static void look(Minecraft mc, Runnable mend, Vec3[] home, String how, String id, double far, double[] eye, double[] to, Shot... shots) {
        HatsuTechnique tech = HatsuRegistry.get(id);
        HatsuCastMode mode = tech.castMode();
        // Los que se mueven con quien los lanza, y los que van detrás de cada proyectil, no se pueden parar.
        boolean held = mode == HatsuCastMode.CHANNELED, live = held || Set.of("bungee_gum", "nen_volley", "brazo_cable", "mollogones", "ember_fists", "aura_whirl", "sixty_four", "bone_thorns", "open_sea", "mole", "living_ink", "paper_folding", "three_beast_flute").contains(id) || how.equals("tres-") || id.equals("iron_dust") && how.equals("agachado-");
        // Los que esperan su dibujo solo llevan partículas: no hay nada que parar, y las fotos van en tiempo real.
        boolean drawn = HatsuLook.has(id);
        String name = "hatsu-" + id.replace('_', '-') + "-" + how;
        // Los demás están en Zetsu para que su aura no estorbe. Pero a uno en Zetsu no lo huelen los ratones, y del espejismo se despierta.
        NenTechnique stance = id.equals("mirages") || id.equals("living_ink") && how.equals("tres-") ? NenTechnique.TEN : NenTechnique.ZETSU;
        boolean block = how.equals("bloque-") || id.equals("gallery_fake"); // no van a por nadie, sino a por un bloque
        boolean low = CROUCHED.contains(how), brief = mode == HatsuCastMode.CHARGE && TAPPED.contains(how);
        then(4, () -> {
            HatsuRenderer.still(Double.NaN);
            HatsuRenderer.forget();
            mend.run();
            refill(id);
            mc.player.setDeltaMovement(Vec3.ZERO);
            server(p -> {
                p.getInventory().clearOrCountMatchingItems(s -> LENT.contains(s.getItem()) || s.is(HELD.get("blood_rite").get()), -1, p.inventoryMenu.getCraftSlots());
                if (HELD.containsKey(id)) p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block && id.equals("spiritual_message") ? Items.DIAMOND_PICKAXE : HELD.get(id).get()));
                if (id.equals("nen_copy")) NenCapabilityProvider.get(p).setLastHatsu("nen_ball");
                if (!Shape.of(id).isEmpty()) NenCapabilityProvider.get(p).setShape(id, block ? Shape.GOLD.id() : how.replace("-", ""));
                if (block) p.serverLevel().setBlockAndUpdate(p.blockPosition().offset(0, 0, 4), Blocks.BRICKS.defaultBlockState());
                if (!how.equals("solo-") && !how.equals("nadie-")) for (double[] at : AROUND.getOrDefault(id, new double[0][])) {
                    Mob e = lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), at[0], at[1], NenTechnique.ZETSU);
                    e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
                    e.setHealth(id.equals("control_sangre") ? 500 : 1000); // solo se la saca a los heridos
                }
                if (id.equals("medical_nen") || id.equals(LifeThread.ID)) { // no hay a quien pegar, sino a quien curar
                    for (double[] at : id.equals(LifeThread.ID) ? new double[][] {{0, far}, {-3.0, 2.0}, {2.6, 1.6}} : new double[][] {{0, far}}) {
                        Wolf w = EntityType.WOLF.create(p.serverLevel());
                        w.moveTo(p.getX() + at[0], p.getY(), p.getZ() + at[1], 90, 0);
                        w.setNoAi(true);
                        p.serverLevel().addFreshEntity(w);
                        w.tame(p);
                        w.setHealth(1);
                    }
                    return;
                }
                for (int k = 0; k < (how.equals("tres-") ? 3 : how.equals("nadie-") ? 0 : 1); k++) {
                    Mob e = lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, far + 4 * k, stance);
                    int health = id.equals("needle_curse") ? 50 : 1000; // con uno grande no puede
                    e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
                    e.setHealth(id.equals("control_sangre") ? health / 2F : health);
                    if (id.equals("brazo_cable")) { // sin cabeza propia, pero suelto: a uno parado del todo no se lo trae
                        e.setNoAi(false);
                        e.goalSelector.removeAllGoals(g -> true);
                        e.targetSelector.removeAllGoals(g -> true);
                    }
                }
            });
            if (!how.equals("ojos-")) {
                watch(mc, home[0], eye, to);
                return;
            }
            inside(mc);
            mc.player.setYRot(0);
            mc.player.setXRot(0);
        });
        // El Cristal se pone en el suelo, delante de quien va a acercarse.
        // Y Quiebra Montañas acaba en el suelo, para que se vea abrirse.
        // La Nube de Esporas se tira desde el aire, y los bloques están en el suelo.
        then(20, () -> {
            if (block || PITCH.containsKey(id)) mc.player.setXRot(block ? 18 : PITCH.get(id));
            // Con la cámara fuera, el juego no manda hacia dónde se mira, y sin eso no se acierta al bloque.
            if (block) server(p -> p.setXRot(18));
            if (low) server(p -> p.setShiftKeyDown(true));
            if (how.equals("columna-")) server(p -> p.setXRot(-75));
        });
        then(4, () -> {
            if (drawn && !live && mode != HatsuCastMode.CHARGE) HatsuRenderer.still(shots[0].at);
            PacketDistributor.sendToServer(mode == HatsuCastMode.CHARGE ? new StartChargePacket(id) : mode == HatsuCastMode.INSTANT ? new ActivateHatsuPacket(id) : new StartCastPacket(id));
        });
        if (brief) then(3, () -> loose(id, live ? Double.NaN : shots[0].at, 1));
        else if (mode == HatsuCastMode.CHARGE) {
            if (how.isEmpty() && !id.equals("copy_object")) then(1, () -> watch(mc, home[0], new double[] {-4.4, 2.2, 4.8}, new double[] {0, 2.5, 0.2}));
            then(18, () -> photo(mc, name + "carga"));
            then(32, () -> { photo(mc, name + "llena"); if (how.isEmpty()) watch(mc, home[0], eye, to); });
            then(2, () -> loose(id, live || !drawn ? Double.NaN : shots[0].at));
        } else if (mode == HatsuCastMode.CAST_TIME) {
            then(tech.castTimeTicks() - 3, () -> photo(mc, name + "carga"));
            then(3, () -> { });
        }
        // Quien se lleva la Tormenta sube por los aires, y aquí nadie se mueve solo.
        if (id.equals("aura_ward")) then(1, () -> server(p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(12)).forEach(e -> e.setPos(e.getX(), home[0].y + 3.4, e.getZ()))));
        for (int i = 0; i < shots.length; i++) {
            Shot now = shots[i], next = i + 1 < shots.length ? shots[i + 1] : null, last = i == 0 ? null : shots[i - 1];
            // Lo que vuela tiene que haber llegado; lo que abre el suelo, que no lo haya abierto aún.
            int wait = !drawn ? Math.max(1, (int) Math.round((now.at - (last == null || now.again && !last.again ? 0 : last.at)) * 20)) : live ? (int) Math.round((now.at - (last == null || now.again && !last.again ? 0 : last.at)) * 20) : last == null ? Looks.of(id).flies() > 0 ? 18 : 7 : now.again && (!last.again || now.at <= last.at) ? id.equals("aura_sense") || id.equals("control_sangre") || id.equals("burbuja") ? 16 : 8 : 5;
            int shot = now.name.equals("devuelve") ? 3 : id.equals("burbuja") && now.again ? 10 : 0;
            if (shot > 0) then(wait - shot, () -> server(p -> { // una flecha, para que haya algo que devolver o que le dé a la cúpula
                for (WorldNpcEntity e : p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(12))) {
                    Arrow arrow = new Arrow(p.serverLevel(), e, new ItemStack(Items.ARROW), null);
                    Vec3 way = p.getEyePosition().subtract(arrow.position());
                    arrow.shoot(way.x, way.y, way.z, 1.6F, 0);
                    p.serverLevel().addFreshEntity(arrow);
                }
            }));
            boolean struck = now.name.equals("pincha");
            // En creativo y sin dificultad no llega ningún golpe: se avisa como si hubiera llegado. Al Topo, de los que lo sacan.
            if (struck) then(wait - 2, () -> server(p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(4)).stream().findFirst().ifPresent(e -> {
                NeoForge.EVENT_BUS.post(new LivingIncomingDamageEvent(p, new DamageContainer(id.equals("mole") ? p.damageSources().explosion(e, e) : p.damageSources().mobAttack(e), 1)));
                p.setLastHurtByMob(e);
            })));
            then(shot > 0 ? shot : struck ? 2 : wait, () -> {
                photo(mc, name + now.name);
                if (drawn && HatsuRenderer.loosed() == 0 && (held || !live || last == null)) error("No se dibuja " + id + " (" + name + now.name + ")");
                boolean second = next != null && next.again && (!now.again || next.at <= now.at) && !id.equals("burbuja");
                if (live) {
                    if (second) again(id, how);
                    return;
                }
                if (drawn) HatsuRenderer.still(next == null ? Double.NaN : next.at);
                if (next != null && next.again && !now.again && how.equals("latigo-")) server(p -> p.setShiftKeyDown(true));
                if (second && id.equals(LifeThread.ID)) server(p -> p.serverLevel().getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(6)).stream().max(Comparator.comparingDouble(p::distanceToSqr)).ifPresent(w -> w.hurt(p.damageSources().magic(), 1000))); // no hay segundo toque: salta cuando uno va a morir
                else if (second) again(id, how);
            });
        }
        if (held) {
            then(1, () -> PacketDistributor.sendToServer(new StopCastPacket()));
            then(4, () -> photo(mc, name + "suelta"));
        }
        if (low || how.equals("latigo-")) then(1, () -> server(p -> p.setShiftKeyDown(false)));
        boolean left = WORN.contains(id) && !(WAITED.contains(id) && how.isEmpty()) || how.equals("muneco-"); // el muñeco espera medio minuto a que pase alguien
        then(left ? 5 : WORN.contains(id) ? 260 : LONG.getOrDefault(id, 110), () -> {
            if (left && HatsuRenderer.count() == 0) error("Se quita antes de tiempo " + id);
            if (!left && HatsuRenderer.count() > 0) error("No se quita al acabar " + id);
            MyHunterXH.LOGGER.info("DIBUJO {} {}", id, HatsuRenderer.cost());
        });
    }

    /** El segundo toque o, en las maneras en las que no es cosa suya, lo que pasa: se le muere el cuerpo en el que va, o le pegan dentro del círculo. */
    private static void again(String id, String how) {
        if (how.equals("muere-") && id.equals(Vessel.ID)) server(p -> NeoForge.EVENT_BUS.post(new LivingDamageEvent.Pre(p, new DamageContainer(p.damageSources().magic(), 1000))));
        else if (how.equals("golpe-")) server(p -> p.hurt(p.damageSources().magic(), 4));
        else PacketDistributor.sendToServer(new ActivateHatsuPacket(id));
    }

    /** Lo que le pasa solo a quien tiene un Hatsu, sin lanzarlo: se provoca con {@code what} y se para en cada foto. */
    private static void happens(Minecraft mc, String name, Consumer<ServerPlayer> what, Shot... shots) {
        then(6, () -> {
            HatsuRenderer.forget();
            HatsuRenderer.still(shots[0].at);
            server(what);
        });
        for (int i = 0; i < shots.length; i++) {
            Shot now = shots[i];
            double next = i + 1 < shots.length ? shots[i + 1].at : Double.NaN;
            then(6, () -> {
                photo(mc, name + now.name);
                if (HatsuRenderer.loosed() == 0) error("No se dibuja " + name + now.name);
                HatsuRenderer.still(next);
            });
        }
        then(100, () -> { if (HatsuRenderer.count() > 0) error("No se quita al acabar " + name); });
    }

    /** La Roca del Jajanken: cargada y lanzada de verdad, con y sin romper el suelo, por sus ojos, de noche, al aire y con lo 3D apagado. */
    private static void rock(Minecraft mc) {
        String id = "jajanken_rock";
        NenConfig cfg = NenConfig.COMMON;
        Map<BlockPos, BlockState> kept = new HashMap<>();
        Vec3[] home = new Vec3[1];
        NenType[] type = new NenType[1];
        boolean[] breaks = {cfg.impactBlockDamage.get()};
        Runnable near = () -> watch(mc, home[0], new double[] {-3.4, 1.9, 1.5}, new double[] {0, 1.15, -0.1}), side = () -> watch(mc, home[0], new double[] {-6.6, 3.0, 0.6}, new double[] {0, 0.8, 3.0});
        Runnable foe = () -> server(p -> {
            clear(p);
            Mob e = lit(p, ModWorldNpcs.CAZADOR_RENEGADO.get(), 0, 4.4, NenTechnique.ZETSU);
            e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
            e.setHealth(1000);
        });
        // El suelo como estaba, y cada uno en su sitio.
        Runnable mend = () -> server(p -> {
            kept.forEach((pos, state) -> { if (p.serverLevel().getBlockState(pos) != state) p.serverLevel().setBlock(pos, state, 2); });
            p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(40)).forEach(Entity::discard);
            p.connection.teleport(home[0].x, home[0].y, home[0].z, 0, 0);
        });
        then(10, () -> {
            home[0] = mc.player.position();
            cfg.impactBlockDamage.set(false);
            HatsuRenderer.cost();
            server(p -> {
                BlockPos.betweenClosedStream(p.blockPosition().offset(-ROCK_ROOM, -3, -ROCK_ROOM), p.blockPosition().offset(ROCK_ROOM, 3, ROCK_ROOM + 5)).forEach(b -> kept.put(b.immutable(), p.serverLevel().getBlockState(b)));
                INenCapability cap = NenCapabilityProvider.get(p);
                type[0] = cap.getNenType();
                cap.setNenType(NenType.ENHANCER);
                NenCapabilityProvider.sync(p);
            });
            stance(NenTechnique.REN, 1);
            near.run();
            foe.run();
        });
        then(30, () -> load(id));
        then(10, () -> { photo(mc, "hatsu-roca-carga-1"); if (!HatsuRenderer.isShowing(mc.player)) error("La Roca no se dibuja al cargarla"); });
        then(16, () -> photo(mc, "hatsu-roca-carga-2"));
        then(28, () -> { photo(mc, "hatsu-roca-llena"); side.run(); });
        then(3, () -> { photo(mc, "hatsu-roca-llena-lado"); loose(id, 0.11); });
        then(12, () -> {
            photo(mc, "hatsu-roca-vuela");
            if (!HatsuRenderer.isShowing(mc.player)) error("La Roca no se dibuja al soltarla");
            HatsuRenderer.still(0.2);
        });
        then(4, () -> { photo(mc, "hatsu-roca-golpe"); HatsuRenderer.still(Double.NaN); });
        then(50, () -> {
            if (HatsuRenderer.count() > 0) error("La Roca no se quita al acabar");
            MyHunterXH.LOGGER.info("ROCA {}", HatsuRenderer.cost());
            cfg.impactBlockDamage.set(true);
            load(id);
        });
        then(50, () -> loose(id, 0.33));
        // El suelo ya se ha abierto: quien lo recibe está puesto a mano, así que se le baja a mano.
        then(14, () -> server(p -> p.serverLevel().getEntitiesOfClass(AbstractNenNpc.class, p.getBoundingBox().inflate(12)).forEach(e -> e.setPos(e.getX(), e.getY() - 1, e.getZ()))));
        then(6, () -> { photo(mc, "hatsu-roca-revienta"); HatsuRenderer.still(0.55); });
        then(4, () -> { photo(mc, "hatsu-roca-trozos"); HatsuRenderer.still(1.05); });
        then(4, () -> { photo(mc, "hatsu-roca-se-va"); HatsuRenderer.still(Double.NaN); });
        then(40, () -> {
            photo(mc, "hatsu-roca-final");
            if (mc.level.getBlockState(BlockPos.containing(home[0].add(0, -0.5, 4.4))).isSolid()) error("La Roca no ha abierto el suelo");
            mend.run();
        });
        // Por sus ojos.
        then(10, () -> { inside(mc); foe.run(); mc.player.setYRot(0); mc.player.setXRot(0); });
        then(10, () -> load(id));
        then(16, () -> photo(mc, "hatsu-roca-ojos-media"));
        then(34, () -> { photo(mc, "hatsu-roca-ojos-llena"); loose(id, 0.10); });
        then(12, () -> { photo(mc, "hatsu-roca-ojos-vuela"); HatsuRenderer.still(0.2); });
        then(4, () -> { photo(mc, "hatsu-roca-ojos-golpe"); HatsuRenderer.still(0.36); });
        then(4, () -> { photo(mc, "hatsu-roca-ojos-revienta"); HatsuRenderer.still(Double.NaN); });
        then(40, () -> { photo(mc, "hatsu-roca-ojos-final"); mend.run(); });
        // De noche: lo suyo da luz, la piedra no.
        then(10, () -> { server(p -> p.serverLevel().setDayTime(18_000)); near.run(); foe.run(); load(id); });
        then(50, () -> { photo(mc, "hatsu-roca-noche"); side.run(); loose(id, 0.33); });
        then(20, () -> { photo(mc, "hatsu-roca-noche-revienta"); HatsuRenderer.still(Double.NaN); });
        then(40, () -> { server(p -> p.serverLevel().setDayTime(4_000)); mend.run(); });
        // Sin nadie delante, y dejada a medias.
        then(10, () -> { server(ClientCheck::clear); load(id); });
        then(50, () -> loose(id, 0.24));
        then(12, () -> { photo(mc, "hatsu-roca-aire"); HatsuRenderer.still(0.6); });
        then(4, () -> { photo(mc, "hatsu-roca-aire-trozos"); HatsuRenderer.still(Double.NaN); });
        then(50, () -> { near.run(); load(id); });
        then(30, () -> PacketDistributor.sendToServer(new StopCastPacket()));
        then(16, () -> { if (HatsuRenderer.count() > 0) error("La Roca se queda puesta al dejarla a medias"); });
        // Lo de antes, para quien tenga lo 3D apagado.
        then(1, () -> { cfg.enable3dModels.set(false); foe.run(); load(id); });
        then(40, () -> { side.run(); HatsuRenderer.still(Double.NaN); PacketDistributor.sendToServer(new ChargedHatsuPacket(id, 40)); });
        then(5, () -> photo(mc, "hatsu-roca-sin-3d"));
        then(40, () -> {
            cfg.enable3dModels.set(true);
            cfg.impactBlockDamage.set(breaks[0]);
            MyHunterXH.LOGGER.info("ROCA {}", HatsuRenderer.cost());
            mend.run();
            server(p -> {
                clear(p);
                NenCapabilityProvider.get(p).setNenType(type[0]);
                NenCapabilityProvider.sync(p);
            });
            outside(mc, 0.7, 1.9, 4.8);
        });
        then(10, () -> { });
    }

    /** Un muro de {@code block} pegado al jugador, entre él y la cámara. */
    private static void wall(BlockState block) {
        server(p -> { for (int x = -4; x <= 4; x++) for (int y = 0; y < 6; y++) p.serverLevel().setBlockAndUpdate(p.blockPosition().offset(x, y, 1), block); });
    }

    /** Alguien quieto, de cara al jugador, con el aura encendida. */
    static Mob lit(ServerPlayer p, EntityType<? extends Mob> type, double dx, double dz, NenTechnique t) {
        Mob e = type.create(p.serverLevel());
        e.moveTo(p.getX() + dx, p.getY(), p.getZ() + dz, 180, 0);
        e.setYHeadRot(180);
        e.setYBodyRot(180);
        e.setNoAi(true);
        p.serverLevel().addFreshEntity(e);
        INenCapability cap = NenCapabilityProvider.get(e);
        cap.setNenUnlocked(true);
        cap.setNenType(e instanceof NenMentor ? NenType.ENHANCER : t == NenTechnique.KEN ? NenType.MANIPULATOR : NenType.EMITTER);
        cap.setMaxAura(100);
        cap.setCurrentAura(100);
        Stances.enter(e, cap, t);
        return e;
    }

    private static void clear(ServerPlayer p) { p.serverLevel().getEntitiesOfClass(AbstractNenNpc.class, p.getBoundingBox().inflate(32)).forEach(Entity::discard); }

    /** Lo que sabe hacer un rival, debajo de lo que se le lee con Gyo. Y quien se esconde para curarse: a su lado hay otro a la vista, y de él no se tiene que ver ni el aura. */
    private static void rivals(Minecraft mc) {
        then(4, () -> {
            inside(mc);
            mc.player.setYRot(0);
            mc.player.setXRot(4);
            server(p -> {
                NenCapabilityProvider.get(p).setGyoActiveTicks(0);
                NenCapabilityProvider.sync(p);
                lit(p, ModWorldNpcs.ASESINO_SUELDO.get(), -1.6, 5, NenTechnique.TEN);
                ((AbstractNenNpc) lit(p, ModWorldNpcs.ASESINO_SUELDO.get(), 1.6, 5, NenTechnique.TEN)).hide(true);
            });
        });
        then(50, () -> {
            photo(mc, "rival-escondido");
            List<AbstractNenNpc> both = mc.level.getEntitiesOfClass(AbstractNenNpc.class, mc.player.getBoundingBox().inflate(12), AbstractNenNpc::isNoAi);
            long gone = both.stream().filter(Entity::isInvisible).count(), glow = both.stream().filter(e -> NenCapabilityProvider.get(e).isNenActivated()).count();
            if (both.size() != 2 || gone != 1 || glow != 1) error("De " + both.size() + " rivales se esconde " + gone + " y se les ve el aura a " + glow);
            server(p -> {
                clear(p);
                lit(p, ModWorldNpcs.GUARDIA_REAL.get(), 0, 5, NenTechnique.TEN);
                NenCapabilityProvider.get(p).setGyoActiveTicks(400);
                NenCapabilityProvider.sync(p);
            });
        });
        when(() -> ClientNenData.reading() != null, 200, () -> {
            photo(mc, "rival-gyo");
            int knows = ClientNenData.reading() == null ? -1 : Habit.read(ClientNenData.reading().habits()).size();
            if (knows != Habits.of("guardia_real").size()) error("Con el Gyo se leen " + knows + " costumbres del Guardia Real");
            if (ClientNenData.reading() != null && Tactic.read(ClientNenData.reading().tactics()).isEmpty()) error("Con el Gyo no se lee qué sabe de pelear el Guardia Real");
            server(p -> Speech.tell(p, "§a[Gon] §fMíralo con calma: el Gyo te dice cuánto le queda y qué sabe hacer."));
        });
        then(45, () -> {
            photo(mc, "rival-gyo-llamada"); // el cuadro, a la izquierda: a la derecha está Gon
            ClientSpeech.clear();
            server(p -> {
                clear(p);
                NenCapabilityProvider.get(p).setGyoActiveTicks(0);
                NenCapabilityProvider.sync(p);
            });
        });
        // Parar un golpe, y que se te caiga la guardia: por sus ojos.
        LivingEntity[] foe = {null};
        then(20, () -> server(p -> {
            foe[0] = lit(p, ModEntities.NOBUNAGA.get(), 0, 2.6, NenTechnique.TEN);
            Stances.enter(p, NenCapabilityProvider.get(p), NenTechnique.KEN);
            NenCapabilityProvider.sync(p);
        }));
        then(30, () -> server(p -> Guard.ring(p, foe[0])));
        then(3, () -> photo(mc, "guardia-parada"));
        then(20, () -> server(p -> { if (!Guard.opens(p, foe[0], 60)) error("guardia: no se le abre"); }));
        then(4, () -> photo(mc, "guardia-abierta"));
        then(6, () -> server(p -> {
            clear(p);
            p.removeAllEffects();
            Stances.rest(p, NenCapabilityProvider.get(p));
            NenCapabilityProvider.sync(p);
        }));
        then(6, ClientSpeech::clear);
    }

    /** Las posturas, las pantallas, la túnica y los jefes en su arena. */
    private static void screens(Minecraft mc) {
        // Cada postura: cargada del todo y soltándose, desde fuera y desde los ojos.
        NenType[] types = {NenType.ENHANCER, NenType.EMITTER, NenType.TRANSMUTER, NenType.CONJURER, NenType.MANIPULATOR,
                NenType.SPECIALIST};
        int n = 0;
        for (CastFocus focus : CastFocus.values()) {
            NenType type = types[n++ % types.length];
            if (focus.isQuick()) {
                quick(mc, focus, type);
                continue;
            }
            then(6, () -> { outside(mc, 1.7, 1.5, 2.0); pose(mc, Phase.CHARGE, focus, type, 24); });
            then(45, () -> photo(mc, "fuera-carga-" + focus.id));
            then(1, () -> pose(mc, Phase.RELEASE, focus, type, 0));
            then(3, () -> photo(mc, "fuera-suelta-" + focus.id));
            then(16, () -> { inside(mc); pose(mc, Phase.CHARGE, focus, type, 24); });
            then(45, () -> photo(mc, "ojos-carga-" + focus.id));
            then(1, () -> pose(mc, Phase.RELEASE, focus, type, 0));
            then(3, () -> photo(mc, "ojos-suelta-" + focus.id));
            then(16, () -> { });
        }
        then(5, () -> { inside(mc); pose(mc, Phase.ARM, CastFocus.FIST, NenType.ENHANCER, 0); });
        then(8, () -> photo(mc, "ojos-ko"));
        then(1, () -> outside(mc, 1.7, 1.5, 2.0));
        then(8, () -> photo(mc, "fuera-ko"));
        then(1, () -> pose(mc, Phase.DISARM, CastFocus.FIST, NenType.ENHANCER, 0));

        // Por la red de verdad: el jugador carga un golpe, el servidor lo cuenta y lo suelta.
        then(10, () -> {
            outside(mc, -1.7, 1.5, 2.0);
            PacketDistributor.sendToServer(new StartChargePacket("nen_ball"));
        });
        then(20, () -> {
            CastPoses.Frame f = CastPoses.frame(mc.player, 0.0F);
            if (f == null || f.phase() != Phase.CHARGE || f.focus() != CastFocus.PALMS) error("El servidor no anuncia la carga");
            photo(mc, "red-carga");
            PacketDistributor.sendToServer(new ChargedHatsuPacket("nen_ball", 20));
        });
        then(4, () -> {
            CastPoses.Frame f = CastPoses.frame(mc.player, 0.0F);
            if (f == null || f.phase() != Phase.RELEASE) error("El servidor no anuncia el lanzamiento");
            photo(mc, "red-suelta");
        });
        then(40, () -> {
            if (CastPoses.frame(mc.player, 0.0F) != null) error("La postura no se quita después de lanzar");
        });

        // Pantallas.
        for (NenTechnique stance : new NenTechnique[] {NenTechnique.TEN, NenTechnique.REN, NenTechnique.KEN,
                NenTechnique.RYU, NenTechnique.ZETSU}) {
            then(2, () -> {
                outside(mc, 1.7, 1.5, 2.0);
                server(p -> {
                    INenCapability cap = NenCapabilityProvider.get(p);
                    if (stance == NenTechnique.REN) RenHandler.activate(p, cap);
                    else if (stance == NenTechnique.ZETSU) ZetsuHandler.activate(p, cap);
                    else Stances.enter(p, cap, stance);
                    NenCapabilityProvider.sync(p);
                });
            });
            then(30, () -> photo(mc, "postura-" + stance.getSerialName()));
        }
        then(1, () -> { inside(mc); server(p -> Stances.rest(p, NenCapabilityProvider.get(p))); });
        then(10, () -> photo(mc, "hud"));
        // La vida en una sola fila: 23 corazones, 6 y medio, y muchos con absorción.
        float[][] hearts = {{46, 37, 0}, {46, 13, 0}, {150, 131, 8}};
        for (int k = 0; k < hearts.length; k++) {
            float[] h = hearts[k];
            int shot = k + 1;
            then(1, () -> server(p -> {
                p.setGameMode(GameType.SURVIVAL); // en creativo no se pinta la vida
                var max = p.getAttribute(Attributes.MAX_HEALTH);
                max.removeModifier(MyHunterXH.id("photo"));
                max.addTransientModifier(new AttributeModifier(MyHunterXH.id("photo"), h[0] - max.getValue(), AttributeModifier.Operation.ADD_VALUE));
                p.setHealth(h[1]);
                p.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(h[2]);
                p.setAbsorptionAmount(h[2]);
            }));
            then(25, () -> photo(mc, "hud-corazones-" + shot));
        }
        then(1, () -> server(p -> {
            p.getAttribute(Attributes.MAX_HEALTH).removeModifier(MyHunterXH.id("photo"));
            p.setAbsorptionAmount(0);
            p.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(0);
            p.setHealth(p.getMaxHealth());
            p.setGameMode(GameType.CREATIVE);
        }));
        // Quien te habla en la historia: llamando, la voz del Palacio (por el chat), en 3D, sin cara, una voz, un cuaderno, una acotación y lo que toca.
        String[][] said = {{"corredor", "§8[El más desconocido] §fEs el §cCorazón Carmesí§f. El núcleo viste de rojo; su gente, de púrpura. No roban oro: roban §baura§f."},
                {"nadie", "§f[???] Ladrones, reyes, hormigas. Todos lo usaron para ser más. Tú también. No pasa nada."},
                {"primero", "§f[El Primero] §fRimbanen tenía mala letra. Pero lo contó bien."},
                {"voz", "§7[Voz de la isla] §fHas tardado."}, {"cuaderno", "§e[Cuaderno de Rimbanen] §rDía 1. Somos ciento cuarenta y nueve. Sergon dice que las Puertas ya estaban abiertas."},
                {"acotacion", "§8§o(Se apagan las luces. Cuando vuelven, todos los guardias visten de púrpura.)"},
                {"toca", "§8[Objetivo] §fLlama a Killua Zoldyck para que venga. Pasa su prueba y te enseñará tu primer Hatsu."},
                {"netero", "§6[Netero] §fHola. No nos conocemos, creo. Pero esa mirada sí la he visto antes. Nadie va a acordarse de ti. Es lo más parecido a la libertad que conozco."}};
        for (String[] line : said) {
            then(1, () -> { ClientSpeech.clear(); server(p -> Speech.tell(p, line[1])); });
            if (line[0].equals("netero")) then(14, () -> photo(mc, "habla-llamada"));
            then(line[0].equals("netero") ? 62 : 45, () -> photo(mc, "habla-" + line[0]));
            then(line[0].equals("netero") ? 130 : 0, () -> { if (line[0].equals("netero")) photo(mc, "habla-netero-fin"); });
        }
        then(1, ClientSpeech::clear);
        // El cartel grande con el nombre más largo del Continente: entero, no cortado por los lados.
        then(1, () -> {
            mc.gui.setTimes(0, 14, 0);
            mc.gui.setSubtitle(Component.translatable("site.myhunterxh.guarida_dunas_hueso"));
            mc.gui.setTitle(Component.translatable("site.myhunterxh.sello_dunas_hueso_2"));
        });
        then(8, () -> {
            photo(mc, "hud-cartel");
            if (TitleFit.last() >= 1.0F) error("un cartel largo no se encoge");
        });
        // Lo que pide una Calamidad con alguien hablando: las dos cosas se leen enteras.
        then(1, () -> { ClientSpeech.clear(); server(p -> Speech.tell(p, "§7[Voz de la isla] §fAguanta. Ya casi no le queda aire.")); });
        then(20, () -> {
            mc.gui.setTimes(0, 14, 0);
            mc.gui.setSubtitle(Component.translatable("expedition.myhunterxh.ask"));
            mc.gui.setTitle(Component.translatable(NenTechnique.ZETSU.getTranslationKey()));
        });
        then(8, () -> photo(mc, "hud-cartel-llamada"));
        then(8, ClientSpeech::clear);
        then(10, () -> { });
        then(1, () -> server(p -> { // gastando, con dos cosas a la vez y un mensaje en el chat
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setRenCooldownTicks(0);
            cap.setCurrentAura(cap.getMaxAura() * 0.6F);
            RenHandler.activate(p, cap);
            cap.setGyoActiveTicks(300);
            cap.setKoCooldownTicks(180);
            p.sendSystemMessage(Component.literal("[Gon] ¡Aguanta el Ren un poco más, que ya casi lo tienes!"));
            NenCapabilityProvider.sync(p);
        }));
        then(70, () -> photo(mc, "hud-ren"));
        then(1, () -> server(Pulse::open));
        then(9, () -> photo(mc, "hud-pulso"));
        then(1, () -> server(LivingEntity::removeAllEffects));
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setGyoActiveTicks(0);
            cap.setKoCooldownTicks(0);
            Stances.rest(p, cap);
            cap.setCurrentAura(cap.getMaxAura());
            NenCapabilityProvider.sync(p);
        }));
        then(1, () -> server(p -> {
            p.getInventory().clearContent();
            int slot = 0;
            for (var item : ModItems.ITEMS.getEntries()) {
                String id = item.getId().getPath();
                if (slot < 36 && !id.contains("spawn_egg") && !id.startsWith("essence_") && !id.startsWith("boss_card")
                        && !id.startsWith("talisman_")) {
                    p.getInventory().setItem(slot++, new ItemStack(item.get()));
                }
            }
        }));
        then(10, () -> mc.setScreen(new InventoryScreen(mc.player)));
        then(10, () -> photo(mc, "gui-inventario"));
        then(1, () -> mc.setScreen(null));
        screen(mc, "tarjeta", HunterCardScreen::new);
        List<String> rivals = List.of("mercenario_elite", "kolumflower", "pilardeath");
        then(1, () -> server(p -> {
            NenCapabilityProvider.get(p).getBestiaryDiscovered().addAll(rivals);
            RivalSheets.sendBook(p);
        }));
        then(6, () -> { });
        screen(mc, "comparar", () -> new HunterCardScreen().against("mercenario_elite", false));
        screen(mc, "comparar-sabe", () -> new HunterCardScreen().against("mercenario_elite", false).reading());
        for (String who : rivals) screen(mc, "comparar-falta-" + who, () -> new HunterCardScreen().against(who, true));
        then(1, () -> server(p -> {
            rivals.forEach(NenCapabilityProvider.get(p).getBestiaryDiscovered()::remove);
            RivalSheets.sendBook(p);
        }));
        screen(mc, "personalizacion-inicial", () -> new HunterCardScreen().at(4));
        then(1, () -> new HunterCardScreen().at(0));
        screen(mc, "equipar", HatsuLoadoutScreen::new);
        screen(mc, "creador", HatsuCreatorScreen::new);
        screen(mc, "creador-efectos", () -> creator(HatsuCreatorScreen.Tab.EFFECTS, 53, HatsuCastMode.CHARGE,
                List.of(CustomEffect.PROJECTILE, CustomEffect.IMPACT), List.of(Counterpart.NIGHT_ONLY, Counterpart.LONG_COOLDOWN)));
        screen(mc, "creador-ajustes", () -> creator(HatsuCreatorScreen.Tab.DIALS, 15, HatsuCastMode.CHANNELED,
                List.of(CustomEffect.BEAM, CustomEffect.ZONE, CustomEffect.CHAIN), List.of(Counterpart.LOW_HP_ONLY, Counterpart.NEN_FAST)));
        screen(mc, "creador-contrapartes", () -> creator(HatsuCreatorScreen.Tab.OATHS, 40, HatsuCastMode.CAST_TIME,
                List.of(CustomEffect.PULL, CustomEffect.ENSNARE), List.of(Counterpart.SNIPER, Counterpart.ONCE_PER_FIGHT, Counterpart.IMPRECISE)));
        screen(mc, "creador-atrapa", () -> creator(HatsuCreatorScreen.Tab.OATHS, 52, HatsuCastMode.CAST_TIME,
                List.of(CustomEffect.PULL, CustomEffect.ENSNARE), List.of(Counterpart.SNIPER, Counterpart.ONCE_PER_FIGHT)));
        // Con las cinco Calamidades: la semilla, los tres ajustes nuevos y el pacto de sangre.
        Craft master = new Craft(60, EnumSet.allOf(Teaching.class), Craft.VOW_POINTS);
        screen(mc, "creador-semilla", () -> creator(HatsuCreatorScreen.Tab.EFFECTS, 60, HatsuCastMode.CHARGE,
                List.of(CustomEffect.SEED, CustomEffect.PROJECTILE), List.of(), master));
        screen(mc, "creador-calamidades", () -> creator(HatsuCreatorScreen.Tab.DIALS, 20, HatsuCastMode.CHARGE,
                List.of(CustomEffect.SEED), List.of(), master));
        screen(mc, "creador-sangre", () -> creator(HatsuCreatorScreen.Tab.OATHS, 40, HatsuCastMode.CHARGE,
                List.of(CustomEffect.BEAM), List.of(Counterpart.BLOOD, Counterpart.LONG_CHARGE), master));
        screen(mc, "creador-cadena", () -> creator(HatsuCreatorScreen.Tab.EFFECTS, 17, HatsuCastMode.INSTANT,
                List.of(CustomEffect.CHAIN, CustomEffect.DASH), List.of(Counterpart.NEN_FAST, Counterpart.LOW_HP_ONLY)));
        screen(mc, "logros", AchievementsScreen::new);
        String[] tabs = {"telefono", "telefono-mensajes", "telefono-gps", "telefono-misiones", "telefono-tarjeta", "telefono-jugadores", "telefono-bestiario", "telefono-coliseo"};
        for (int i = 0; i < tabs.length; i++) {
            int tab = i;
            screen(mc, tabs[i], () -> phone().tab(tab));
        }
        screen(mc, "mapa", () -> new IslandMapScreen(new OpenIslandMapPacket(0x7F, 1, 0b10, "palacio", 200)));
        screen(mc, "mapa-lejos", () -> new IslandMapScreen(new OpenIslandMapPacket(0x7F, 1, 0b10, "", 200)));
        screen(mc, "pregunta", () -> new StoryChoiceScreen(new OpenStoryChoicePacket(1, "kurapika", "Kurapika",
                "¿Qué haces con el Ojo de Aura?", List.of(Component.literal("Sellarlo"), Component.literal("Conservarlo")),
                List.of(Component.literal("Más seguro, menos poder."), Component.literal("Más poder, y tú pagas.")))));
        then(1, () -> server(p -> {
            for (var item : List.of(ModItems.GACHA_TOKEN, ModItems.AURA_VIAL, ModItems.AURA_MAX_VIAL, ModItems.RAW_NEN_CRYSTAL, ModItems.NEN_GEM)) {
                p.getInventory().add(new ItemStack(item.get(), 3));
            }
        }));
        then(6, () -> { });
        screen(mc, "gacha", GachaScreen::new);
        beastScreens(mc);
        screen(mc, "gacha-premio", () -> {
            GachaScreen.reveal(new GachaPrize.Won(Component.translatable("item.myhunterxh.card_beast_guardian"), new ItemStack(ModItems.UTILITY_CARDS.get("beast_guardian").get()), 0xFFFFC94A));
            return new GachaScreen();
        });
        // Arco 4: lo que se va, el eco y la elección de qué vuelve.
        RebornPacket lost = new RebornPacket(new int[] {82, 64, 71, 90, 55, 48}, 63, 14, 25_000, "Hatsu propio", 1);
        screen(mc, "cero-antes", () -> new ZeroScreen(lost, 5_500));
        screen(mc, "cero-encoge", () -> new ZeroScreen(lost, 12_200));
        screen(mc, "cero-final", () -> new ZeroScreen(lost, 17_500));
        screen(mc, "cero-eco", () -> new ZeroScreen(lost, 25_000));
        int[] had = {0};
        then(1, () -> server(p -> {
            had[0] = NenCapabilityProvider.get(p).getHunterXP();
            reborn(p, 1);
        }));
        then(10, () -> { });
        screen(mc, "renacer-recordar", () -> new RecallScreen().at("nen_ball"));
        screen(mc, "renacer-dormido", () -> new RecallScreen().at("big_bang_impact"));
        screen(mc, "renacer-abrirse", () -> new RecallScreen().at(Recall.doors(NenCapabilityProvider.get(mc.player)).getFirst().getSerialName()));
        screen(mc, "tarjeta-por-elegir", HunterCardScreen::new);
        then(1, () -> server(p -> {
            reborn(p, 3);
            INenCapability cap = NenCapabilityProvider.get(p);
            Recall.remember(cap, "nen_ball");
            Recall.remember(cap, "big_bang_impact");
            Recall.open(cap, Recall.doors(cap).getFirst());
            NenCapabilityProvider.sync(p);
        }));
        then(10, () -> { });
        screen(mc, "tarjeta-renacido", HunterCardScreen::new);
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setHunterXP(had[0]);
            NenProgression.recalculate(cap);
            cap.innate().setRebirths(1);
            cap.innate().forgetChoices();
            Recall.settle(cap);
            NenCapabilityProvider.sync(p);
        }));
        // El In preparado: el ojo sobre quien lo descubriría, y nada sobre quien no.
        then(1, () -> server(p -> {
            NenMentor guard = ModEntities.NEFERPITOU.get().create(p.serverLevel());
            guard.moveTo(p.getX() - 1.2, p.getY(), p.getZ() + 4.5, 180, 0);
            guard.setNoAi(true);
            p.serverLevel().addFreshEntity(guard);
            npc(p, ModWorldNpcs.MATON.get(), 1.2, 4.5, 180.0F, AbstractNenNpc.Posture.NONE);
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.getHatsuCooldowns().clear();
            if (!InHandler.toggle(p, cap)) error("El In no se prepara");
            NenCapabilityProvider.sync(p);
        }));
        then(24, () -> photo(mc, "in-preparado"));
        then(1, () -> server(p -> {
            InHandler.toggle(p, NenCapabilityProvider.get(p));
            NenCapabilityProvider.sync(p);
            nobody(p);
        }));
        // Los cinco que salen sueltos y crecen a su ritmo, de frente y de espaldas. Después, uno encendiendo el aura y otro con el escudo en alto.
        for (boolean back : new boolean[] {false, true}) {
            then(1, () -> server(p -> {
                nobody(p);
                double x = 3.0;
                for (var type : List.of(ModWorldNpcs.DESPIERTA_CONTIGO, ModWorldNpcs.VETERANO_MAFIA, ModWorldNpcs.ESCUDO_NEN, ModWorldNpcs.PERSEGUIDOR_NEN, ModWorldNpcs.TIRADOR_NEN)) {
                    npc(p, type.get(), x, 4.5, back ? 0.0F : 180.0F, AbstractNenNpc.Posture.NONE);
                    x -= 1.5;
                }
            }));
            then(24, () -> mc.options.hideGui = true);
            then(4, () -> photo(mc, back ? "enemigos-sueltos-espalda" : "enemigos-sueltos"));
            then(1, () -> mc.options.hideGui = false);
        }
        then(1, () -> server(p -> {
            nobody(p);
            WorldNpcEntity wakes = npc(p, ModWorldNpcs.DESPIERTA_CONTIGO.get(), 1.2, 3.5, 180.0F, AbstractNenNpc.Posture.NONE);
            WorldNpcEntity shield = npc(p, ModWorldNpcs.ESCUDO_NEN.get(), -1.2, 3.5, 180.0F, AbstractNenNpc.Posture.NONE);
            wakes.setTarget(p);
            for (WorldNpcEntity e : List.of(wakes, shield)) {
                INenCapability cap = NenCapabilityProvider.get(e);
                cap.setNenUnlocked(true);
                cap.setNenActivated(e == shield);
                cap.setActiveTechnique(e == shield ? NenTechnique.TEN : NenTechnique.NONE);
                cap.setNenType(e == shield ? NenType.CONJURER : NenType.ENHANCER);
            }
            ((Bulwark) shield.knack()).raise(400);
        }));
        for (int i = 0; i < 16; i++) { // están quietos para la foto, y quien está quieto no piensa: se les da cuerda a mano
            then(1, () -> server(p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(12), e -> e.knack() != null).forEach(e -> e.knack().tick())));
        }
        then(0, () -> mc.options.hideGui = true); // los consejos y el chat los taparían
        then(1, () -> photo(mc, "enemigos-lo-suyo"));
        then(1, () -> mc.options.hideGui = false);
        then(1, () -> server(ClientCheck::nobody));
        // Lo de cada furtivo que se ve: el cepo, la línea del tiro, el hilo de la cura, la guardia y la red.
        for (var type : List.of(ModWorldNpcs.FURTIVO_TRAMPERO, ModWorldNpcs.FURTIVO_TIRADOR, ModWorldNpcs.FURTIVO_MEDICO, ModWorldNpcs.FURTIVO_DUELISTA, ModWorldNpcs.FURTIVO_MANDO)) {
            boolean medic = type == ModWorldNpcs.FURTIVO_MEDICO;
            then(1, () -> server(p -> {
                nobody(p);
                NenCapabilityProvider.get(p).setGyoActiveTicks(200); // si no, el cepo se lo esconderían
                WorldNpcEntity foe = npc(p, type.get(), medic ? 2.0 : 0.0, 6.0, 180.0F, AbstractNenNpc.Posture.NONE);
                INenCapability cap = NenCapabilityProvider.get(foe);
                cap.setNenUnlocked(true);
                cap.setNenActivated(true);
                cap.setNenType(type == ModWorldNpcs.FURTIVO_TIRADOR ? NenType.EMITTER : type == ModWorldNpcs.FURTIVO_DUELISTA ? NenType.TRANSMUTER : NenType.CONJURER);
                foe.setTarget(p);
                if (medic) npc(p, ModWorldNpcs.FURTIVO_RASTREADOR.get(), -2.0, 6.0, 180.0F, AbstractNenNpc.Posture.NONE).setHealth(4);
                foe.knack().hurry();
                foe.knack().cast(0);
            }));
            for (int i = 0; i < 22; i++) then(1, () -> server(p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(12), e -> e.knack() != null).forEach(e -> e.knack().tick())));
            then(1, () -> photo(mc, "furtivo-" + BuiltInRegistries.ENTITY_TYPE.getKey(type.get()).getPath().substring("furtivo_".length())));
            then(1, () -> server(ClientCheck::nobody));
        }
        then(1, () -> server(p -> NenCapabilityProvider.get(p).setGyoActiveTicks(0)));
        // El Primero sentado y dos Guardianes de rodillas, de frente y de lado.
        then(1, () -> server(p -> {
            npc(p, ModWorldNpcs.EL_PRIMERO.get(), 0.0, 4.0, 180.0F, AbstractNenNpc.Posture.SIT);
            npc(p, ModWorldNpcs.PORPORA_CENTINELA.get(), -2.0, 4.0, 180.0F, AbstractNenNpc.Posture.KNEEL);
            npc(p, ModWorldNpcs.PORPORA_VIDENTE.get(), 2.0, 4.0, 90.0F, AbstractNenNpc.Posture.KNEEL);
        }));
        then(30, () -> mc.options.hideGui = true);
        then(10, () -> photo(mc, "posturas-palacio"));
        then(1, () -> mc.options.hideGui = false);
        screen(mc, "contratos", MissionBoardScreen::new);
        screen(mc, "ordenador", HunterComputerScreen::new);
        screen(mc, "mafia", MafiaMissionScreen::new);
        screen(mc, "sitio-peaje", () -> new GroundScreen(new OpenGroundPacket(-1, Place.BRIDGE, Faction.ASSOCIATION, Stance.STRANGER, 120, 450, 12, false)));
        screen(mc, "sitio-amigo", () -> new GroundScreen(new OpenGroundPacket(-1, Place.FORTRESS, Faction.FAMILY, Stance.FRIEND, 120, 450, 64, false)));
        then(1, () -> server(p -> HunterContracts.accept(p, HunterContracts.Category.MASS)));
        then(6, () -> { });
        screen(mc, "contrato-en-curso", MissionBoardScreen::new);
        screen(mc, "telefono-misiones-encargo", () -> phone().tab(3));
        screen(mc, "roles", RoleSelectScreen::new);
        screen(mc, "personaje", CharacterCreationScreen::new);
        for (Race r : Race.values()) screen(mc, "personaje-raza-" + r.id, () -> new CharacterCreationScreen().step(1, r, 0));
        screen(mc, "personaje-clan", () -> new CharacterCreationScreen().step(2, Race.HUMANA, 1));
        screen(mc, "personaje-resumen", () -> new CharacterCreationScreen().step(3, Race.HUMANA, 1));
        screen(mc, "personaje-resumen-raza", () -> new CharacterCreationScreen().step(3, Race.LOBO, 0));
        screen(mc, "personaje-camino", () -> new CharacterCreationScreen().step(4, Race.HUMANA, 1));
        for (Race r : Race.values()) {
            then(1, () -> server(p -> {
                Races.become(p, r, HunterClan.values()[1]);
                RaceState state = NenCapabilityProvider.get(p).race();
                long now = p.level().getGameTime();
                if (r == Race.AGUA) {
                    state.setWet(64);
                    for (int x : new int[] {12, 96}) state.addPuddle(GlobalPos.of(p.level().dimension(), p.blockPosition().offset(x, 0, 30)));
                }
                if (r == Race.CANIBAL) {
                    Flesh.all().keySet().stream().limit(9).forEach(state::taste);
                    Taste.eat(p, "minecraft:creeper", Flesh.MONSTER, Grade.A);
                }
                if (r == Race.VAMPIRO) for (String who : List.of("husk", "zombie_villager", "villager"))
                    state.owe(new Debt(UUID.randomUUID(), "entity.minecraft." + who, false, p.level().dimension(), p.blockPosition(), now + 9_000L + 200 * who.length()), 5);
                p.setHealth(p.getMaxHealth() * (r == Race.AUTOMATA ? 0.6F : 1.0F));
                Races.showCard(p);
            }));
            then(20, () -> {
                if (!(mc.screen instanceof RaceScreen)) error("El carnet de " + r.id + " no se abre");
                mc.getToasts().clear();
            });
            then(1, () -> photo(mc, "gui-carnet-" + r.id));
            then(1, () -> mc.setScreen(null));
        }
        then(1, () -> server(p -> { Races.become(p, Race.HUMANA, HunterClan.NONE); p.setHealth(p.getMaxHealth()); }));
        screen(mc, "objetos", () -> new IconWall(0));
        screen(mc, "libro", () -> new CardBookScreen(0, "mirror"));
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setHatsuCooldown(CardUse.rechargeKey("mirror"), 7000);
            cap.setHatsuCooldown(CardUse.rechargeKey("swiftness"), 700);
            NenCapabilityProvider.sync(p);
        }));
        then(6, () -> { });
        screen(mc, "libro-recarga", () -> new CardBookScreen(0, "mirror"));
        screen(mc, "libro-jefe", () -> new CardBookScreen(1, "boss_hisoka"));
        screen(mc, "libro-falta", () -> new CardBookScreen(3, "beast_guardian"));
        for (String page : List.of("you", "types", "techniques", "keys", "elements", "living", "race", "pieces", "birth", "clan", "bosses", "hunt", "minerals", "nen_ball")) {
            screen(mc, "guia-" + page, () -> new NenGuideScreen(NenType.ENHANCER).page(page));
        }
        screen(mc, "guia-buscar", () -> new NenGuideScreen(NenType.ENHANCER).find("talism"));
        screen(mc, "guia-buscar-hatsu", () -> new NenGuideScreen(NenType.ENHANCER).find("cadena"));
        screen(mc, "revelacion", () -> new NenRevealScreen(NenType.TRANSMUTER));
        screen(mc, "banco", BankScreen::new);
        then(1, () -> ShopScreen.unexplained().forEach(id -> error("Se vende sin decir para qué sirve: " + id)));
        screen(mc, "tienda", () -> new ShopScreen("mercado_negro"));
        screen(mc, "tienda-tematica", () -> new ShopScreen("tematico").at(ModItems.ESSENCE_STATUE_EMITTER_MASTER.get()));
        screen(mc, "tienda-cartas", () -> new ShopScreen("naipe"));
        screen(mc, "forma-oro", () -> new ShapeScreen(HatsuRegistry.get("spider_gold")));
        screen(mc, "forma-maqueta", () -> new ShapeScreen(HatsuRegistry.get("scale_model")));
        screen(mc, "forma-elemento", () -> new ShapeScreen(HatsuRegistry.get(Lord.ID)));
        for (String trick : List.of(Ink.ID, Paper.ID, Mirages.ID, Hearts.ID)) screen(mc, "elegir-" + trick.replace('_', '-'), () -> new TrickScreen(new OpenTrickPacket(trick, chosen())));
        screen(mc, "elegir-sin-corazones", () -> new TrickScreen(new OpenTrickPacket(Hearts.ID, new CompoundTag())));
        screen(mc, "shu", ShuSelectScreen::new);
        screen(mc, "alquimia", AlchemyTableScreen::new);
        then(1, () -> server(p -> {
            for (Item basic : List.of(ModItems.BASE_RICE.get(), ModItems.AURA_WHEAT.get(), ModItems.JASMINE_CRYSTAL.get(), ModItems.SILVER_DISC.get())) {
                p.getInventory().add(new ItemStack(basic, 4));
            }
            p.getInventory().add(new ItemStack(ModItems.AURA_VIAL.get(), 2));
            Preps.take(p, Prep.LENTE);
        }));
        screen(mc, "alquimia-preparados", () -> new AlchemyTableScreen().at(Prep.PAN.id));
        screen(mc, "alquimia-vendas", () -> new AlchemyTableScreen().at(Prep.VENDA_TRANSMUTADOR.id));
        screen(mc, "alquimia-cebo", () -> new AlchemyTableScreen().at("beast_bait"));
        screen(mc, "alquimia-venenos", () -> new AlchemyTableScreen().at("venom_slow"));
        then(1, () -> inside(mc));
        then(20, () -> photo(mc, "hud-preparado"));
        screen(mc, "paraguas", UmbrellaTreeScreen::new);
        screen(mc, "paraguas-abierto", () -> new UmbrellaTreeScreen().open("killua"));
        mentors(mc);
        missions(mc);
        screen(mc, "examen", () -> new ExamQuizScreen(List.of(0, 1), List.of(QuestionBank.get(0), QuestionBank.get(1))));
        hunt(mc);
        prestige(mc);
        mirror(mc);
        robe(mc);
        races(mc);
        pieces(mc);
        caldera(mc);
        births(mc);
        maus(mc);
        forms(mc);
        letters(mc);
        // Los siete jefes en su arena, cada uno con un ataque a punto de caer.
        String[][] shots = {{"illumi", "needle_fan"}, {"illumi", "shadow_needle"}, {"hisoka", "feint"}, {"razor", "serve"},
                {"pouf", "decoys"}, {"uvogin", "big_bang"}, {"uvogin", "bull_charge"}, {"neferpitou", "doctor_blythe"},
                {"meruem", "aura_beam"}, {"meruem", "gungi"}, {"meruem", "supernova"}};
        for (String[] shot : shots) boss(mc, shot[0], shot[1], BossMode.NORMAL);
        boss(mc, "razor", "ball_rain", BossMode.EMPOWERED);
        for (BossDef def : Bosses.ordered()) deadly(mc, def.id());
        // Lo escondido, primero sin mirar y luego con el Gyo.
        hidden(mc, "illumi", "buried_needles");
        hidden(mc, "pouf", "hidden_pollen");
        clash(mc);
        beaten(mc);
        then(5, () -> server(p -> {
            if (BossArena.isInFight(p.getUUID())) BossArena.forfeit(p);
        }));
        then(40, () -> { });
    }

    /** La caza: las seis alfas ({@link AlphaCheck}), unos cuerpos en el mundo, el despiece con sus cinco minijuegos, el cuaderno y la forja. */
    private static void hunt(Minecraft mc) {
        then(5, () -> server(p -> {
            p.server.setDifficulty(Difficulty.EASY, true); // en Pacífico se van solas
        }));
        AlphaCheck.plan(mc);
        then(5, () -> server(p -> {
            String[] dead = {"minecraft:cow", "minecraft:spider", "myhunterxh:cazador_renegado", "myhunterxh:alpha_tiger", "myhunterxh:alpha_turtle"};
            for (int i = 0; i < dead.length; i++) {
                Prey prey = PreyBook.byId(dead[i]);
                if (prey.type().create(p.serverLevel()) instanceof LivingEntity body) {
                    CarcassEntity.leave(p.serverLevel(), body, prey, 60, p, p.position().add(6 + i % 3 * 3.4, 0.2, 3 + i / 3 * 4), 1);
                }
            }
        }));
        then(30, () -> look(mc, new Vec3(9.4, 3.8, -1), new Vec3(9.4, 0.2, 5)));
        then(20, () -> photo(mc, "caza-cuerpos"));
        // La marca de caza: dos marcadas, una a medio mirar y una sin marcar.
        then(1, () -> server(p -> {
            for (int i = 0; i < 4; i++) {
                net.minecraft.world.entity.animal.Cow cow = net.minecraft.world.entity.EntityType.COW.create(p.serverLevel());
                cow.setNoAi(true);
                cow.moveTo(p.getX() - 3.6 + i * 2.4, p.getY(), p.getZ() - 8 - i % 2, 20, 0);
                cow.yBodyRot = cow.yHeadRot = 20;
                p.serverLevel().addFreshEntity(cow);
                if (i < 2) Marks.mark(p, cow);
                if (i == 2) PacketDistributor.sendToPlayer(p, new PreyMarkPacket(cow.getId(), 80, false));
            }
        }));
        then(20, () -> look(mc, new Vec3(0, 2.2, -2), new Vec3(0, 1.4, -8)));
        then(25, () -> photo(mc, "caza-marca"));
        then(1, () -> {
            inside(mc);
            server(p -> {
                p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, p.getBoundingBox().inflate(40),
                        e -> e instanceof LivingEntity && !(e instanceof ServerPlayer) || e instanceof CarcassEntity).forEach(net.minecraft.world.entity.Entity::discard);
                p.server.setDifficulty(Difficulty.PEACEFUL, true);
                p.getInventory().clearContent();
                p.setGameMode(GameType.SURVIVAL);
                for (PartKind kind : new PartKind[] {PartKind.HIDE, PartKind.CLAW, PartKind.FANG, PartKind.BONE, PartKind.CORE}) {
                    p.getInventory().add(HuntPartItem.create(kind, "myhunterxh:alpha_tiger", Grade.S, 3));
                    p.getInventory().add(HuntPartItem.create(kind, "minecraft:hoglin", Grade.B, 4));
                }
                p.getInventory().add(new ItemStack(ModItems.WHITE_TIGER_CLAWS.get()));
                HuntState hunt = NenCapabilityProvider.get(p).hunt();
                int i = 0;
                for (Prey prey : PreyBook.all()) {
                    for (PartKind part : prey.parts()) {
                        if (i++ % 4 != 3) hunt.record(prey.id(), part, Grade.of(Math.min(5, prey.goal().ordinal() + (i % 7 == 0 ? 1 : 0))));
                    }
                }
                for (PartKind part : PreyBook.byId("myhunterxh:alpha_tiger").parts()) hunt.record("myhunterxh:alpha_tiger", part, Grade.S);
                HuntSyncPacket.send(p);
            });
        });
        ItemStack knife = new ItemStack(ModItems.NEN_KNIFE.get());
        float[] fell = {30, 62, 0, 10, 0, 0};
        int no = CarcassEntity.UNTOUCHED;
        OpenHarvestPacket tiger = new OpenHarvestPacket(-1, "myhunterxh:alpha_tiger", 46, fell, false, new int[] {3, no, no, no, no}, 77L, 0.2, knife, 134, true, 0.6, 0);
        OpenHarvestPacket thug = new OpenHarvestPacket(-1, "myhunterxh:mercenario_elite", 30, new float[] {0, 20, 5, 0, 60, 15}, true,
                new int[] {no, no, no}, 78L, 0, new ItemStack(ModItems.HUNTING_KNIFE.get()), 21, true, 0.6, 0);
        OpenHarvestPacket cow = new OpenHarvestPacket(-1, "minecraft:cow", 5, new float[] {10, 0, 0, 0, 0, 0}, false, new int[] {0, -1, no}, 79L, 0,
                new ItemStack(ModItems.HUNTING_KNIFE.get()), 200, true, 0.6, 0);
        screen(mc, "despiece", () -> new HarvestScreen(tiger));
        screen(mc, "despiece-vaca", () -> new HarvestScreen(cow));
        screen(mc, "despiece-persona", () -> new HarvestScreen(thug));
        screen(mc, "minijuego-corte", () -> new HarvestScreen(thug).demo(2, 2.0));
        screen(mc, "minijuego-palanca", () -> new HarvestScreen(tiger).demo(1, 2.6));
        screen(mc, "minijuego-aguja", () -> new HarvestScreen(tiger).demo(3, 4.0));
        screen(mc, "minijuego-latido", () -> new HarvestScreen(tiger).demo(4, 3.4));
        screen(mc, "minijuego-nodos", () -> new HarvestScreen(thug).demo(0, 3.6));
        screen(mc, "despiece-resultado", () -> {
            HarvestScreen s = new HarvestScreen(tiger).demo(1, 0.5);
            s.result(new HarvestResultPacket(1, 93, Grade.A.ordinal(), 0, true, false));
            return s;
        });
        screen(mc, "cuaderno", () -> new HuntBookScreen().at(2, 2));
        screen(mc, "cuaderno-bestias", () -> new HuntBookScreen().at(0, 4));
        screen(mc, "forja", () -> new ForgeScreen().at(1, 1, Grade.B));
        screen(mc, "forja-armas", () -> new ForgeScreen().at(0, 1, Grade.S));
        then(1, () -> server(p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getInventory().clearContent();
            net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                    net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
            String[] pieces = {"helmet", "chestplate", "leggings", "boots"};
            int n = 0;
            for (HuntSet set : HuntSet.values()) {
                ArmorStand stand = new ArmorStand(p.serverLevel(), p.getX() - 2.25 + n++ * 1.5, p.getY(), p.getZ() + 4);
                for (int i = 0; i < 4; i++) stand.setItemSlot(slots[i], HuntForge.byId(set.id + "_" + pieces[i]).preview(Grade.S));
                stand.setYRot(180);
                p.serverLevel().addFreshEntity(stand);
            }
        }));
        then(10, () -> look(mc, new Vec3(0, 2.0, 0.2), new Vec3(0, 0.9, 4)));
        then(15, () -> photo(mc, "caza-armaduras"));
        then(1, () -> {
            inside(mc);
            server(p -> p.serverLevel().getEntitiesOfClass(ArmorStand.class, p.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard));
        });
    }

    /** Los minerales: la ofrenda, el Equipo del Cazador, el temple, las menas con y sin disfraz y el Ojo rastreador. */
    private static void prestige(Minecraft mc) {
        then(1, () -> server(p -> {
            p.setGameMode(GameType.SURVIVAL);
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.innate().setRebirths(3);
            cap.setHunterXP(Math.max(cap.getHunterXP(), 40_000));
            for (PrestigeTool tool : List.of(PrestigeTool.ZURRON, PrestigeTool.BALIZA, PrestigeTool.FAJA, PrestigeTool.FRAGUA, PrestigeTool.MEMORIA)) cap.prestige().add(tool);
            cap.prestige().flip(PrestigeTool.FRAGUA);
            cap.prestige().setBeacon(0, new PrestigeState.Beacon(p.level().dimension().location(), p.blockPosition(), 0));
            cap.prestige().setBeacon(1, new PrestigeState.Beacon(com.myhunterxh.dimension.Porpora.DIM.location(), new BlockPos(420, 70, -310), 0));
            for (Mineral m : List.of(Mineral.ECOLITA, Mineral.BRASALMA, Mineral.PURPURITA)) p.getInventory().add(new ItemStack(m.item(), 9));
            p.getInventory().add(HuntPartItem.create(PartKind.CLAW, "myhunterxh:alpha_tiger", Grade.S, 1));
            p.getInventory().add(HuntPartItem.create(PartKind.CORE, "myhunterxh:alpha_wolf", Grade.S, 2));
            p.getInventory().add(HuntPartItem.create(PartKind.EYE, "minecraft:spider", Grade.A, 1));
            p.getInventory().add(HuntForge.temperTo(HuntForge.byId("scale_chestplate").preview(Grade.S), 2));
            p.getInventory().add(HuntForge.byId("fang_dagger").preview(Grade.A));
            NenCapabilityProvider.sync(p);
            PrestigeSyncPacket.send(p);
        }));
        then(8, () -> { });
        screen(mc, "equipo", () -> new GearScreen().at(PrestigeTool.FAJA));
        screen(mc, "equipo-baliza", () -> new GearScreen().at(PrestigeTool.BALIZA));
        screen(mc, "equipo-memoria", () -> new GearScreen().at(PrestigeTool.MEMORIA));
        screen(mc, "equipo-fabricar", () -> new GearScreen().at(PrestigeTool.OJO));
        screen(mc, "equipo-sellado", () -> new GearScreen().at(PrestigeTool.BOTAS));
        screen(mc, "ofrenda", OfferingScreen::new);
        screen(mc, "forja-temple", () -> new ForgeScreen().at(HuntSet.values().length + 1, 0, Grade.D));
        screen(mc, "cero-segunda", () -> new ZeroScreen(new RebornPacket(new int[] {82, 64, 71, 90, 55, 48}, 63, 14, 25_000, "", 2), 5_500));
        // Con tres renaceres se ven tres menas; las otras dos son piedra. Debajo, su piedra al lado para comparar.
        then(1, () -> server(p -> {
            for (Mineral m : Mineral.values()) {
                BlockPos at = p.blockPosition().offset(m.ordinal() * 2 - 4, 1, 5);
                p.level().setBlockAndUpdate(at, m.ore().defaultBlockState());
                p.level().setBlockAndUpdate(at.below(), m.base().defaultBlockState());
            }
        }));
        then(20, () -> look(mc, new Vec3(0, 2.6, 0.6), new Vec3(0, 1.2, 5)));
        then(20, () -> photo(mc, "minerales"));
        then(1, () -> server(p -> { // encerrados en roca: solo se ven con Gyo
            for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-4, 0, 6), p.blockPosition().offset(4, 3, 8))) {
                p.level().setBlockAndUpdate(at, net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState());
            }
            for (int i = 0; i < 3; i++) p.level().setBlockAndUpdate(p.blockPosition().offset(-2 + i * 2, 1 + i % 2, 7), Mineral.of(i + 1).ore().defaultBlockState());
            for (Mineral m : Mineral.values()) for (int y = 0; y < 2; y++) p.level().removeBlock(p.blockPosition().offset(m.ordinal() * 2 - 4, y, 5), false);
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.prestige().add(PrestigeTool.OJO);
            cap.setGyoActiveTicks(400);
            NenCapabilityProvider.sync(p);
            PrestigeSyncPacket.send(p);
            if (EntityType.COW.create(p.serverLevel()) instanceof LivingEntity cow) {
                cow.moveTo(p.getX() + 3, p.getY(), p.getZ() + 4, 90, 0);
                ((Mob) cow).setNoAi(true);
                p.serverLevel().addFreshEntity(cow);
                cow.hurt(p.damageSources().playerAttack(p), 3);
                p.setLastHurtMob(cow);
            }
        }));
        then(1, () -> {
            inside(mc);
            mc.player.setYRot(0);
            mc.player.setXRot(4);
        });
        then(40, () -> {
            photo(mc, "minerales-gyo");
            int marked = com.myhunterxh.client.render.NenOreRevealHandler.marked(), seen = pixels(mc, Mineral.BRASALMA.color);
            MyHunterXH.LOGGER.info("CLIENTE: con Gyo se marcan {} menas y se ven {} píxeles de Brasalma", marked, seen);
            if (marked != 3 || seen < 40) error("La mena no se ve a través de la roca: " + marked + " marcadas, " + seen + " píxeles");
        });
        then(1, () -> server(p -> {
            for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-4, 0, 6), p.blockPosition().offset(4, 3, 8))) p.level().removeBlock(at, false);
            p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(40), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard);
            p.getInventory().clearContent();
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setGyoActiveTicks(0);
            cap.innate().setRebirths(1);
            NenCapabilityProvider.sync(p);
            p.setGameMode(GameType.CREATIVE);
        }));
    }

    /** El tercer acto hasta las puertas de un distrito, con todo lo de antes andado y dos de sus tres sellos. */
    static void reach(ServerPlayer p, Realm realm) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.innate().setRebirths(Districts.isOuter(realm) ? Districts.ACT_FOUR : Districts.ACT_THREE);
        ExpeditionState state = cap.expedition();
        state.load(new net.minecraft.nbt.CompoundTag());
        state.beginLap(Districts.ACT_THREE);
        Districts.reach(state, realm);
        Districts.seals(realm).stream().limit(2).forEach(state::light);
        for (ContinentSite s : ContinentSite.all()) {
            if (s == ContinentSite.GATE || Districts.isReached(state, s.realm)) state.explore(s.x, s.z, 5);
        }
        for (int z = IslandShape.CENTER_Z; z < ContinentSite.GATE.z; z += 400) state.explore(IslandShape.CENTER_X, z, 3);
        NenCapabilityProvider.sync(p);
        ExpeditionSyncPacket.send(p);
    }

    /** El árbol del aliento con sus cinco brotes, y el mapa grande de lejos, de cerca y por lo que aún no se ha pisado. */
    private static void expedition(Minecraft mc) {
        then(5, () -> server(p -> {
            if (BossArena.isInFight(p.getUUID())) BossArena.forfeit(p);
        }));
        then(40, () -> server(p -> {
            reach(p, Realm.SELVA);
            BreathTree.grow(p.serverLevel(), p.blockPosition().offset(0, 0, 9));
            for (int i = 0; i < 5; i++) {
                p.level().setBlockAndUpdate(p.blockPosition().offset(i * 2 - 4, 0, 3),
                        ContinentBlocks.BREATH_SAPLING.get().defaultBlockState().setValue(BreathSaplingBlock.FED, i));
            }
        }));
        then(20, () -> {
            Vec3 at = mc.player.position();
            camera = new ArmorStand(mc.level, at.x, at.y, at.z);
            look(mc, new Vec3(-3, 3.4, -4.5), new Vec3(0, 3.6, 9));
        });
        then(20, () -> photo(mc, "arbol-aliento"));
        then(1, () -> inside(mc));
        ContinentMapScreen[] map = {null};
        BooleanSupplier drawn = () -> map[0].isReady();
        then(4, () -> mc.setScreen(map[0] = new ContinentMapScreen(new OpenContinentMapPacket(ContinentSite.CAMP.id))));
        when(drawn, GROUND_WAIT, () -> {
            if (!map[0].isReady()) error("El mapa del Continente no se dibuja");
        });
        then(8, () -> photo(mc, "gui-continente"));
        then(1, () -> map[0].look(Realm.SELVA, 2.6F));
        when(drawn, GROUND_WAIT, () -> { });
        then(4, () -> photo(mc, "gui-continente-distrito"));
        then(1, () -> map[0].look(Realm.FRAGUAS, 2.0F));
        when(drawn, GROUND_WAIT, () -> { });
        then(4, () -> photo(mc, "gui-continente-lejos"));
        then(1, () -> mc.setScreen(null));
    }

    /** La presión junto a un sello, y dos Calamidades a media prueba. */
    private static void trials(Minecraft mc) {
        ContinentSite seal = Districts.seals(Realm.SELVA).get(2);
        then(5, () -> server(p -> {
            reach(p, Realm.SELVA);
            ExpeditionAccess.travel(p, seal);
        }));
        when(() -> isGroundLoaded(mc, seal), GROUND_WAIT, () -> server(p -> {
            NenCapabilityProvider.get(p).expedition().setGuest(false);
            p.setGameMode(GameType.SURVIVAL);
            p.setInvulnerable(true);
            Landing.to(p, p.serverLevel(), seal.x + 0.5, seal.floor, seal.z + 5, 180, -12);
        }));
        // Primero sin Gyo, para que la presión suba un poco; luego, con él, se va encendiendo el sello.
        when(drawn(mc), DRAW_WAIT, () -> server(p -> {
            NenCapabilityProvider.get(p).setGyoActiveTicks(600);
            NenCapabilityProvider.sync(p);
        }));
        then(90, () -> {
            inside(mc);
            photo(mc, "presion");
        });
        trial(mc, Realm.TIERRA_ROJA, 108);
        trial(mc, Realm.SELVA, 60);
    }

    /** El cuarto acto: una puerta que enseña su serie, el mapa del otro lado, las tres guaridas de fuera, un recuerdo y la pregunta de Sergon. */
    private static void wall(Minecraft mc) {
        ContinentSite door = Districts.door(Realm.FRAGUAS);
        then(5, () -> server(p -> {
            reach(p, Realm.FRAGUAS);
            ExpeditionState state = NenCapabilityProvider.get(p).expedition();
            state.load(new net.minecraft.nbt.CompoundTag());
            Districts.reachDoor(state, Realm.FRAGUAS);
            state.see(ExpeditionState.SEEN_WALL | ExpeditionState.SEEN_KNOCK); // sin lo que se habla antes
            ExpeditionAccess.travel(p, door);
        }));
        double back = Math.hypot(IslandShape.CENTER_X - door.x, IslandShape.CENTER_Z - door.z);
        double dx = (IslandShape.CENTER_X - door.x) / back, dz = (IslandShape.CENTER_Z - door.z) / back;
        when(() -> isGroundLoaded(mc, door), GROUND_WAIT, () -> server(p -> {
            NenCapabilityProvider.get(p).expedition().setGuest(false);
            p.setGameMode(GameType.SURVIVAL);
            p.setInvulnerable(true);
            Landing.to(p, p.serverLevel(), door.x + 0.5 + dx * 20, door.floor, door.z + 0.5 + dz * 20, (float) Math.toDegrees(Math.atan2(dx, -dz)), -14);
        }));
        when(drawn(mc), DRAW_WAIT, () -> {
            inside(mc);
            server(p -> {
                StoryDialogue.clear(p);
                WallCall.touch(p, door);
                if (!WallCall.isCalling(p)) error("La puerta de las Fraguas no contesta");
            });
        });
        then(34, () -> photo(mc, "llamada"));
        ContinentMapScreen[] map = {null};
        BooleanSupplier drawn = () -> map[0].isReady();
        then(5, () -> server(p -> reach(p, Realm.MAR_COLGANTE)));
        then(10, () -> mc.setScreen(map[0] = new ContinentMapScreen(new OpenContinentMapPacket(""))));
        when(drawn, GROUND_WAIT, () -> { });
        then(1, () -> map[0].look(Realm.MAR_COLGANTE, 2.0F));
        when(drawn, GROUND_WAIT, () -> { });
        then(4, () -> photo(mc, "gui-continente-muralla"));
        then(1, () -> mc.setScreen(null));
        trial(mc, Realm.FRAGUAS, 90);
        trial(mc, Realm.MAR_COLGANTE, 90);
        trial(mc, Realm.TIERRA_VIVA, 90);
        then(1, () -> see(mc, 10)); // para que quepa el terreno que pide la foto
        place(mc, Districts.seals(Realm.FRAGUAS).getFirst().id, new Vec3(-5, 4, 9), new Vec3(0, 2, 0));
        place(mc, Districts.seals(Realm.MAR_COLGANTE).getFirst().id, new Vec3(-34, -16, 38), new Vec3(4, -8, 0));
        then(1, () -> see(mc, 4));
        screen(mc, "pregunta-beyra", () -> new StoryChoiceScreen(new OpenStoryChoicePacket(1, "", "Sergon", "¿Qué hago con la cuenta?",
                List.of(Component.literal("Dámela. Los cuento yo"), Component.literal("Déjalos descansar"), Component.literal("Sigue tú. Vendré a verte")),
                List.of(Component.literal("Sergon descansa. La cuenta la llevas tú."), Component.literal("Nadie vuelve a contar. Ya se sabe quiénes eran."),
                        Component.literal("Ella sigue contando. Tú sabes dónde encontrarla.")))));
    }

    /** Una guarida {@code at} ticks después de empezar a aguantar, desde los ojos y desde arriba. */
    private static void trial(Minecraft mc, Realm realm, int at) {
        ContinentSite lair = ContinentSite.of(realm, ContinentSite.Kind.LAIR);
        BreathEncounter[] now = {null};
        then(5, () -> server(p -> {
            reach(p, realm);
            Districts.seals(realm).forEach(NenCapabilityProvider.get(p).expedition()::light);
            ExpeditionAccess.travel(p, lair);
        }));
        when(() -> isGroundLoaded(mc, lair), GROUND_WAIT, () -> server(p -> {
            p.setGameMode(GameType.SURVIVAL);
            p.setInvulnerable(true);
            NenCapabilityProvider.get(p).setGyoActiveTicks(1200);
            ExpeditionEvents.challenge(p, lair);
            now[0] = StoryEncounters.current(p) instanceof BreathEncounter b ? b : null;
        }));
        when(() -> now[0] != null && now[0].hasBegun(), 20 * 60, () -> {
            if (now[0] == null || !now[0].hasBegun()) error("La guarida de " + realm.id + " no empieza");
            mc.setScreen(null);
            mc.player.setYRot(180);
            mc.player.setXRot(10);
        });
        then(at, () -> photo(mc, "aliento-" + realm.calamity));
        then(1, () -> {
            Vec3 me = mc.player.position(), middle = new Vec3(lair.x + 0.5, lair.floor, lair.z + 0.5).subtract(me);
            camera = new ArmorStand(mc.level, me.x, me.y, me.z);
            look(mc, middle.add(7, 10, 8), middle);
        });
        then(2, () -> photo(mc, "aliento-" + realm.calamity + "-arriba"));
        then(1, () -> {
            inside(mc);
            server(StoryEncounters::forget);
        });
        then(60, () -> { }); // que se le pase la espera de haber perdido
    }

    /** El Continente Oscuro tal como lo dibuja el juego, desde lejos: hace falta más distancia de visión que en el resto. */
    private static void continent(Minecraft mc) {
        then(5, () -> server(p -> {
            if (BossArena.isInFight(p.getUUID())) BossArena.forfeit(p);
        }));
        then(40, () -> see(mc, 12));
        place(mc, "puertas", new Vec3(-52, 34, -84), new Vec3(4, 34, 40));
        place(mc, "campamento", new Vec3(-30, 26, 44), new Vec3(2, 6, -6));
        place(mc, "maravilla_tierra_roja", new Vec3(-74, 40, 40), new Vec3(0, 40, -70));
        place(mc, "guarida_dunas_hueso", new Vec3(-52, 26, 44), new Vec3(0, 24, -10));
        place(mc, "maravilla_selva_muda", new Vec3(-60, 34, 66), new Vec3(0, 60, -70));
        place(mc, "faro_grieta", new Vec3(-17, 50, 36), new Vec3(0, 6, -10));
        place(mc, "maravilla_blanco_sin_fin", new Vec3(-20, 66, 40), new Vec3(0, 0, -70));
        place(mc, "maravilla_fraguas", new Vec3(-60, 30, 40), new Vec3(0, 30, -70));
        place(mc, "maravilla_mar_colgante", new Vec3(-66, -34, 78), new Vec3(4, -14, 0));
        place(mc, "maravilla_tierra_viva", new Vec3(-60, 50, 30), new Vec3(0, 0, -70));
        then(1, () -> see(mc, 4));
    }

    // ── Lo Olvidado ─────────────────────────────────────────────────────────

    /** El sitio, los ecos y la grieta más cercana, y después sus pantallas con algo ya ganado. */
    private static void nameless(Minecraft mc) {
        then(1, () -> see(mc, 8));
        spot(mc, "llegada", p -> NamelessDebug.go(p, 0), new Vec3(-24, 17, 26), new Vec3(2, 3, -12));
        spot(mc, "honda", p -> NamelessDebug.go(p, 6), new Vec3(-26, 24, 26), new Vec3(20, 0, -30));
        spot(mc, "grieta", p -> NamelessDebug.rift(p, ""), new Vec3(-15, 9, 13), new Vec3(1, 4, -6));
        then(5, () -> server(p -> {
            NamelessDebug.riches(p);
            Echoes.Kind[] kinds = {Echoes.Kind.GUARDIA, Echoes.Kind.MERCENARIO, Echoes.Kind.ALQUIMISTA, Echoes.Kind.CENTINELA, Echoes.Kind.VIDENTE};
            for (int i = 0; i < kinds.length; i++) {
                WorldNpcEntity foe = kinds[i].type().create(p.serverLevel());
                Echoes.make(foe, kinds[i], 6, i == 2);
                foe.setNoAi(true);
                double x = p.getX() - 4 + i * 2, z = p.getZ() + 6 + (i % 2) * 1.5;
                foe.moveTo(x, p.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)), z, 180, 0);
                foe.setYHeadRot(180);
                p.serverLevel().addFreshEntity(foe);
            }
        }));
        then(5, () -> {
            see(mc, 6);
            look(mc, new Vec3(0, 2.4, -1.5), new Vec3(0, 1.2, 7));
        });
        then(30, () -> photo(mc, "sin-nombre-ecos"));
        then(1, () -> {
            inside(mc);
            mc.player.setYRot(150);
            mc.player.setXRot(-6);
        });
        then(30, () -> photo(mc, "sin-nombre-hud"));
        String[] tabs = {"viaje", "fila", "titulos", "ceniza"};
        for (int i = 0; i < tabs.length; i++) {
            int tab = i;
            screen(mc, "sin-nombre-" + tabs[i], () -> new NamelessScreen(tab));
        }
        then(1, () -> {
            CompoundTag data = ClientNenData.nameless().copy(), row = new CompoundTag(), have = new CompoundTag();
            row.putString("mode", Row.Mode.TWISTED.id);
            row.putInt("beaten", 4);
            row.putInt("ticks", 6_340);
            row.putInt("wait", 38 * 20);
            row.putString("next", "neferpitou");
            row.putString("burden", com.myhunterxh.nameless.Burden.SIN_KEN.id);
            net.minecraft.nbt.ListTag offer = new net.minecraft.nbt.ListTag();
            for (Favor f : new Favor[] {Favor.CORAZA, Favor.ALIENTO, Favor.GRIETA}) offer.add(net.minecraft.nbt.StringTag.valueOf(f.id));
            row.put("offer", offer);
            have.putInt(Favor.CORAZA.id, 1);
            have.putInt(Favor.BRASAS.id, 2);
            have.putInt(Favor.SED.id, 1);
            row.put("favors", have);
            data.put("row", row);
            ClientNenData.applyNameless(data);
        });
        screen(mc, "sin-nombre-favor", FavorScreen::new);
        then(4, () -> inside(mc));
        then(10, () -> photo(mc, "sin-nombre-fila-hud"));
        then(1, () -> server(p -> NamelessTrip.handle(p, "leave")));
        then(20, () -> see(mc, 4));
    }

    /** Una vista de allí, contada desde donde se queda el jugador. */
    private static void spot(Minecraft mc, String name, java.util.function.Consumer<ServerPlayer> go, Vec3 from, Vec3 to) {
        then(5, () -> server(p -> {
            p.setGameMode(GameType.CREATIVE);
            go.accept(p);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
        }));
        then(20, () -> { });
        when(() -> com.myhunterxh.dimension.Nameless.isHere(mc.level) && isGroundLoaded(mc), GROUND_WAIT, () -> {
            if (!com.myhunterxh.dimension.Nameless.isHere(mc.level)) error("sin-nombre-" + name + ": no se llega");
            if (mc.player.isInWall()) error("sin-nombre-" + name + ": se aparece dentro de un bloque");
            mc.setScreen(null);
            Vec3 at = mc.player.position();
            camera = new ArmorStand(mc.level, at.x, at.y, at.z);
            look(mc, from, to);
        });
        when(drawn(mc), DRAW_WAIT, () -> photo(mc, "sin-nombre-" + name));
        then(1, () -> inside(mc));
    }

    /**
     * Hasta dónde se ve. Cambiar el ajuste no basta, porque el menú de opciones además avisa: sin eso, el servidor sigue mandando el
     * terreno de antes y lo que falta no llega nunca.
     */
    static void see(Minecraft mc, int chunks) {
        mc.options.renderDistance().set(chunks);
        mc.options.broadcastOptions();
    }

    /** Cuánto se espera a que llegue todo el terreno que se ve. */
    static final int GROUND_WAIT = 20 * 40;

    /** Cuánto se espera, como mucho, al suelo del propio sitio. Una máquina lenta de la CI tarda más que lo de arriba. */
    static final int SITE_WAIT = 20 * 120;

    /** Tiempo que se le da a dibujar todo lo que se ve: aquí no hay tarjeta gráfica. */
    static final int DRAW_WAIT = 20 * 45;

    /**
     * ¿Lleva un segundo sin tener nada pendiente de dibujar? A veces se queda sin trabajo un instante antes de acabar. Y mientras el juego no
     * sabe qué trozos se ven tampoco tiene trabajo: con la máquina ocupada en generar terreno, las fotos salían con el cielo y nada debajo.
     */
    static BooleanSupplier drawn(Minecraft mc) {
        int[] calm = {0};
        return () -> {
            calm[0] = mc.levelRenderer.hasRenderedAllSections() && isGroundDrawn(mc) ? calm[0] + 1 : 0;
            return calm[0] >= 20;
        };
    }

    static boolean isGroundDrawn(Minecraft mc) { return mc.levelRenderer.countRenderedSections() > 0; }

    /** A cuántos bloques de un sitio se puede aparecer. */
    private static final int AWAY = 130;

    static boolean isGroundLoaded(Minecraft mc, ContinentSite site) {
        return site.distance(mc.player.getX(), mc.player.getZ()) <= AWAY && isGroundLoaded(mc);
    }

    /** ¿Ha llegado el terreno que sale en la foto, el de alrededor y el del sitio? Se ve hasta más lejos, pero solo para que la niebla no lo tape. */
    private static boolean hasGround(Minecraft mc, ContinentSite site) {
        return site.distance(mc.player.getX(), mc.player.getZ()) <= AWAY && isGroundLoaded(mc, mc.player.chunkPosition().x, mc.player.chunkPosition().z, 6)
                && isGroundLoaded(mc, site.x >> 4, site.z >> 4, 5);
    }

    private static boolean isGroundLoaded(Minecraft mc, int cx, int cz, int r) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (!mc.level.getChunkSource().hasChunk(cx + x, cz + z)) return false;
        return true;
    }

    /** ¿Ha llegado todo el terreno que se manda alrededor del jugador? Se manda en círculo: aquí se mira el cuadrado que cabe dentro. */
    static boolean isGroundLoaded(Minecraft mc) {
        return isGroundLoaded(mc, mc.player.chunkPosition().x, mc.player.chunkPosition().z, (int) Math.ceil(mc.options.renderDistance().get() / Math.sqrt(2)));
    }

    private static void place(Minecraft mc, String id, Vec3 from, Vec3 to) {
        ContinentSite site = ContinentSite.byId(id);
        then(5, () -> server(p -> {
            p.setGameMode(GameType.CREATIVE);
            if (!ExpeditionAccess.visit(p, site)) error("No se puede ir a " + id);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
        }));
        when(() -> hasGround(mc, site), SITE_WAIT, () -> {
            // Sin esto, la foto de otro sitio pasaba por buena.
            double away = site.distance(mc.player.getX(), mc.player.getZ());
            if (mc.player.isInWall()) error(id + ": se aparece dentro de un bloque");
            if (away > AWAY) error(id + ": la foto no es de ahí (a " + (int) away + " bloques)");
            else if (!hasGround(mc, site)) error(id + ": no llega todo el terreno");
            mc.setScreen(null);
            Vec3 at = mc.player.position();
            camera = new ArmorStand(mc.level, at.x, at.y, at.z);
            look(mc, from, to);
        });
        when(drawn(mc), DRAW_WAIT, () -> photo(mc, "continente-" + id));
        then(1, () -> inside(mc));
    }

    /** La cámara, donde esté el jugador. */
    static void standIn(Minecraft mc) {
        Vec3 at = mc.player.position();
        camera = new ArmorStand(mc.level, at.x, at.y, at.z);
    }

    /** La cámara en un punto y mirando a otro, los dos contados desde el jugador. */
    static void look(Minecraft mc, Vec3 from, Vec3 to) {
        mc.setScreen(null);
        mc.options.hideGui = true;
        mc.getToasts().clear();
        Vec3 at = mc.player.position().add(from).subtract(0, camera.getEyeHeight(), 0), dir = to.subtract(from);
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z)), pitch = (float) -Math.toDegrees(Math.atan2(dir.y, Math.hypot(dir.x, dir.z)));
        camera.absMoveTo(at.x, at.y, at.z, yaw, pitch);
        camera.yHeadRot = camera.yHeadRotO = yaw;
        camera.yBodyRot = camera.yBodyRotO = yaw;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(camera);
    }

    /** Foto desde los ojos del jugador y desde arriba, con el aviso a medio llenar. */
    private static void boss(Minecraft mc, String id, String move, BossMode mode) {
        then(5, () -> {
            inside(mc);
            server(p -> {
                p.setGameMode(GameType.CREATIVE);
                if (BossArena.isInFight(p.getUUID())) BossArena.forfeit(p);
            });
        });
        then(25, () -> server(p -> {
            if (!BossArena.start(p, Bosses.byId(id), mode)) error(id + ": el combate no empieza");
        }));
        then(70, () -> {
            mc.setScreen(null);
            mc.player.setYRot(180.0F);
            mc.player.setXRot(8.0F);
            server(p -> {
                BossBrain b = BossArena.brainOf(p.getUUID());
                if (b == null || !b.force(move)) error(id + ": no se puede forzar " + move);
            });
        });
        then(LATE.getOrDefault(move, 13), () -> photo(mc, "jefe-" + id + "-" + move + (mode == BossMode.EMPOWERED ? "-pot" : "")));
        then(1, () -> { above(mc); });
        then(2, () -> photo(mc, "jefe-" + id + "-" + move + (mode == BossMode.EMPOWERED ? "-pot" : "") + "-arriba"));
        then(1, () -> inside(mc));
    }

    /** El golpe letal de uno en su versión fuerte, con el aviso a punto de llenarse: desde los ojos y desde arriba. */
    private static void deadly(Minecraft mc, String id) {
        then(5, () -> {
            inside(mc);
            server(p -> {
                p.setGameMode(GameType.CREATIVE);
                if (BossArena.isInFight(p.getUUID())) BossArena.forfeit(p);
            });
        });
        then(25, () -> server(p -> {
            if (!BossArena.start(p, Bosses.byId(id), BossMode.EMPOWERED)) error(id + ": el combate no empieza");
        }));
        then(70, () -> {
            mc.setScreen(null);
            mc.player.setYRot(180.0F);
            mc.player.setXRot(8.0F);
            server(p -> {
                BossBrain b = BossArena.brainOf(p.getUUID());
                if (b == null || !b.forceDoom()) error(id + ": no tiene golpe letal");
            });
        });
        then(38, () -> photo(mc, "jefe-" + id + "-letal"));
        then(1, () -> above(mc));
        then(2, () -> photo(mc, "jefe-" + id + "-letal-arriba"));
        then(1, () -> inside(mc));
    }

    /** Un ataque escondido, con el aviso de la punzada, y otra vez el mismo visto con el Gyo desde dentro y desde arriba. */
    private static void hidden(Minecraft mc, String id, String move) {
        boss(mc, id, move, BossMode.NORMAL);
        for (boolean gyo : new boolean[] {false, true}) {
            String name = "in-" + id + (gyo ? "-gyo" : "");
            then(60, () -> server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.setGyoCooldownTicks(0);
                cap.setGyoActiveTicks(gyo ? 600 : 0);
                NenCapabilityProvider.sync(p);
                BossBrain b = BossArena.brainOf(p.getUUID());
                if (b == null || !b.force(move)) error(id + ": no se puede forzar " + move);
            }));
            then(26, () -> photo(mc, name));
            then(1, () -> above(mc));
            then(2, () -> photo(mc, name + "-arriba"));
            then(1, () -> inside(mc));
        }
        then(1, () -> server(p -> NenCapabilityProvider.get(p).setGyoActiveTicks(0)));
    }

    /** Un choque de principio a fin: el aviso de que toca soltar, trabados desde los ojos y desde fuera, y cómo acaba. */
    private static void clash(Minecraft mc) {
        int window = NenConfig.COMMON.clashWindow.get();
        then(5, () -> {
            inside(mc);
            server(p -> { if (BossArena.isInFight(p.getUUID())) BossArena.forfeit(p); });
        });
        then(25, () -> server(p -> {
            p.setGameMode(GameType.CREATIVE);
            NenConfig.COMMON.clashWindow.set(200); // aquí el juego va a tirones: que dé tiempo a la foto
            if (!BossArena.start(p, Bosses.byId("uvogin"), BossMode.NORMAL)) error("choque: el combate no empieza");
        }));
        then(70, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.learnHatsu("nen_ball");
            cap.setHatsuCooldown("nen_ball", 0);
            cap.setCurrentAura(cap.getMaxAura());
            NenCapabilityProvider.sync(p);
            Clashes.rested(p);
            BossBrain b = BossArena.brainOf(p.getUUID());
            if (b != null) b.stagger(80);
            CastAnim.beginCharge(p, HatsuRegistry.get("nen_ball"));
        }));
        then(50, () -> server(p -> {
            BossBrain b = BossArena.brainOf(p.getUUID());
            if (b == null || !b.force("big_bang")) error("choque: no se puede forzar el ataque");
            else p.lookAt(EntityAnchorArgument.Anchor.EYES, b.boss.getEyePosition());
        }));
        when(() -> ClientClash.readyFor() >= 3, 60, () -> {
            if (ClientClash.readyFor() < 0) error("choque: no avisa de que se puede soltar");
            mc.gui.getChat().clearMessages(false);
            photo(mc, "choque-suelta");
            PacketDistributor.sendToServer(new ChargedHatsuPacket("nen_ball", 40));
        }, 0);
        for (int i = 1; i <= 4; i++) beat(mc, i); // y el quinto se deja pasar: las fotos paran un momento el juego
        then(4, () -> photo(mc, "choque"));
        then(1, () -> above(mc));
        then(2, () -> photo(mc, "choque-arriba"));
        then(0, () -> inside(mc));
        when(() -> ClientClash.state() == ClashPacket.State.WON, 60, () -> {
            if (ClientClash.state() != ClashPacket.State.WON) error("choque: acaba en " + ClientClash.state());
        }, 0);
        then(4, () -> {
            mc.gui.getChat().clearMessages(false);
            photo(mc, "choque-gana");
        });
        then(1, () -> NenConfig.COMMON.clashWindow.set(window));
    }

    /** El del choque pierde de verdad: no cae muerto, sino que se queda de rodillas hasta que se sale de la arena. */
    private static void beaten(Minecraft mc) {
        then(30, () -> server(p -> {
            BossBrain b = BossArena.brainOf(p.getUUID());
            if (b == null) {
                error("vencido: ya no hay combate");
                return;
            }
            p.lookAt(EntityAnchorArgument.Anchor.EYES, b.boss.getEyePosition());
            b.boss.kill();
        }));
        then(42, () -> {
            mc.gui.getChat().clearMessages(false);
            photo(mc, "jefe-uvogin-vencido");
            boolean kneels = false;
            for (AbstractNenNpc it : mc.level.getEntitiesOfClass(AbstractNenNpc.class, mc.player.getBoundingBox().inflate(40))) kneels |= it.isDeadOrDying() && it.getPosture() == AbstractNenNpc.Posture.KNEEL && it.deathTime == 0;
            if (!kneels) error("vencido: el jefe no se queda de rodillas");
        });
        then(50, () -> { }); // que salga de la arena
    }

    /** Pulsa en ese compás. */
    private static void beat(Minecraft mc, int beat) { when(() -> ClientClash.isAt(beat), 60, () -> { if (ClientClash.isAt(beat)) ClientClash.press(); }, 0); }

    /** Los que se entienden mejor cuando ya han empezado. */
    private static final Map<String, Integer> LATE = Map.of("shadow_needle", 30, "decoys", 40, "doctor_blythe", 45, "serve", 28,
            "bull_charge", 16, "ball_rain", 34, "supernova", 28, "gungi", 20, "big_bang", 22);

    /** Desde una esquina alta de la arena, mirando al centro. */
    private static void above(Minecraft mc) {
        Vec3 c = mc.player.position().add(0, 0, -8);
        mc.options.hideGui = true;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        camera = new ArmorStand(mc.level, c.x, c.y, c.z);
        Vec3 at = c.add(11.5, 9.0, 11.5), look = c.subtract(at.add(0, camera.getEyeHeight(), 0));
        float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(look.y, Math.hypot(look.x, look.z)));
        camera.absMoveTo(at.x, at.y, at.z, yaw, pitch);
        camera.yHeadRot = camera.yHeadRotO = yaw;
        camera.yBodyRot = camera.yBodyRotO = yaw;
        mc.setCameraEntity(camera);
    }

    /** El Creador con una técnica a medio montar y la animación parada en el tick {@code at}. */
    private static HatsuCreatorScreen creator(HatsuCreatorScreen.Tab tab, float at, HatsuCastMode mode, List<CustomEffect> effects,
                                              List<Counterpart> oaths) {
        return creator(tab, at, mode, effects, oaths, new Craft(40, Set.of(), 0));
    }

    private static HatsuCreatorScreen creator(HatsuCreatorScreen.Tab tab, float at, HatsuCastMode mode, List<CustomEffect> effects,
                                              List<Counterpart> oaths, Craft craft) {
        HatsuDraft d = new HatsuDraft(NenType.EMITTER, craft);
        d.setName("Estrella de Pórpora");
        d.setCastMode(mode);
        for (CustomEffect e : effects) if (!d.effects().contains(e)) d.toggle(e);
        if (!effects.contains(CustomEffect.PROJECTILE)) d.toggle(CustomEffect.PROJECTILE);
        for (Counterpart oath : oaths) d.toggle(oath);
        d.set(HatsuDial.DAMAGE, 9);
        d.set(HatsuDial.MULTISHOT, 2);
        d.set(HatsuDial.HOMING, 1);
        d.set(HatsuDial.CRATER, 1);
        d.set(HatsuDial.JUMPS, 3);
        d.set(HatsuDial.RADIUS, 5);
        d.set(HatsuDial.ECHO, 0.3);
        d.set(HatsuDial.MARK, 0.15);
        d.set(HatsuDial.SHIELD, 2);
        return new HatsuCreatorScreen(d, tab, at);
    }

    private static HunterPhoneScreen phone() {
        return new HunterPhoneScreen("gon,netero", "", "gon,killua,hisoka",
                "FF6FCF6FEl Examen del Cazador\nVe a ver a Killua Zoldyck: te enseñará tu primer Hatsu. Tienes la brújula puesta.", true);
    }

    /** Los instructores: sin prueba, con ella, enseñando, cerrados, y en la agenda conocidos y por conocer. */
    private static void mentors(Minecraft mc) {
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            for (Teacher t : List.of(Teacher.GON, Teacher.KILLUA, Teacher.BISCUIT)) cap.addMentorContact(t.id);
            cap.addMentorLoyalty("gon", 6);
            cap.addMentorLoyalty("killua", 58);
            cap.addCompletedTrust("killua");
            cap.unlockUmbrella(Teacher.KILLUA.umbrella().id());
            cap.learnHatsu(Teacher.KILLUA.umbrella().rootTechniqueId());
            cap.bonds().mark(Teacher.KILLUA, BondState.Daily.LESSON, Bonds.today(p));
            NenCapabilityProvider.sync(p);
        }));
        then(10, () -> { });
        for (Teacher t : List.of(Teacher.GON, Teacher.KILLUA, Teacher.ILLUMI, Teacher.RAZOR)) {
            screen(mc, "mentor-" + t.id, () -> new TrainingScreen(t.entity().create(mc.level)));
        }
        // La cuarta técnica, con la rama abierta y sin abrir, y las mismas dos en el Árbol.
        screen(mc, "mentor-cuarta", () -> new TrainingScreen(Teacher.KILLUA.entity().create(mc.level)).read(3));
        screen(mc, "mentor-leyendo", () -> new TrainingScreen(Teacher.LEORIO.entity().create(mc.level)).read(3));
        screen(mc, "paraguas-cuarta", () -> new UmbrellaTreeScreen().open("killua", "blink_step"));
        screen(mc, "paraguas-cerrado", () -> new UmbrellaTreeScreen().open("gon", "aura_burst"));
        for (Teacher t : List.of(Teacher.GON, Teacher.KILLUA, Teacher.BISCUIT, Teacher.SHIZUKU, Teacher.MERUEM)) {
            screen(mc, "agenda-" + t.id, () -> phone().show(t));
        }
        // Lo que escribe, sin leer y leyéndolo; y el recado que le han pedido, entre las misiones.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            for (int note = 0; note < 3; note++) cap.post().add(Teacher.KILLUA, note);
            cap.post().go(Affair.HERMANOS, 2);
            NenCapabilityProvider.sync(p);
        }));
        then(10, () -> { });
        screen(mc, "agenda-mensaje", () -> phone().show(Teacher.KILLUA));
        screen(mc, "agenda-leyendo", () -> phone().notes(Teacher.KILLUA));
        screen(mc, "misiones-recado", () -> phone().missions(MissionLog.Kind.FAVOUR));
        screen(mc, "misiones-asuntos", () -> phone().missions(MissionLog.Kind.AFFAIRS));
        then(1, () -> server(p -> {
            NenCapabilityProvider.get(p).post().clear();
            NenCapabilityProvider.sync(p);
        }));
        clan(mc);
        trips(mc);
        stars(mc);
        lesson(mc, Teacher.PAIRO, "sombras");
        lesson(mc, Teacher.ILLUMI, "aguante");
        // Las bolas escondidas de Hisoka, que solo se ven con el Gyo.
        then(1, () -> server(p -> NenCapabilityProvider.get(p).setGyoActiveTicks(600)));
        lesson(mc, Teacher.HISOKA, "oculto");
        then(1, () -> server(p -> NenCapabilityProvider.get(p).setGyoActiveTicks(0)));
    }

    /** Un clan ya hecho: sus seis pestañas, colocar un edificio y el pueblo de día. */
    private static void clan(Minecraft mc) {
        then(1, () -> {
            see(mc, 8);
            server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.innate().setRebirths(2);
                cap.addJenny(300_000);
                cap.addMentorLoyalty("gon", 100);
                cap.expedition().light(ContinentSite.all().stream().filter(s -> s.realm == Realm.UMBRAL).findFirst().orElseThrow());
                HunterAttributes.addEffort(cap, com.myhunterxh.nen.HunterAttribute.FUERZA, HunterAttributes.effortFor(40));
                NenCapabilityProvider.sync(p);
                Landing.to(p, p.serverLevel(), p.getX() + 400, p.getY(), p.getZ(), p.getYRot(), p.getXRot());
            });
        });
        // Recién fundado: la hoguera, quien ha venido a ver y lo primero que aconseja la guía.
        then(1, () -> server(p -> {
            p.serverLevel().setDayTime(3_000);
            Clan clan = ClanDebug.found(p, p.blockPosition().offset(3, 0, 0));
            clan.name = "Los del Puente";
            Clans.open(p, "");
        }));
        then(160, () -> photo(mc, "gui-clan-nuevo"));
        then(1, () -> mc.setScreen(null));
        then(1, () -> look(mc, new Vec3(-7, 5, -7), new Vec3(3, 0, 0)));
        then(60, () -> photo(mc, "clan-hoguera"));
        screen(mc, "clan-fundar", () -> new ClanNameScreen(mc.player.blockPosition(), net.minecraft.network.chat.CommonComponents.EMPTY));
        then(60, () -> server(p -> {
            Clan clan = ClanDebug.found(p, p.blockPosition().offset(3, 0, 0));
            clan.name = "Los del Puente";
            ClanDebug.town(p.serverLevel(), clan, 2);
            p.serverLevel().setDayTime(3_000);
            ClanDebug.pass(clan, 4, p.getRandom());
            for (Mission m : List.copyOf(clan.offers)) {
                List<Member> team = clan.members.stream().filter(Member::ready).skip(6).limit(2).toList();
                if (Dispatch.send(clan, m, team) == null) break;
            }
            Clans.open(p, "");
        }));
        for (ClanScreen.Tab tab : ClanScreen.Tab.values()) {
            then(20, () -> {
                if (mc.screen instanceof ClanScreen s) s.show(tab).row(tab == ClanScreen.Tab.OBRAS ? 1 : 0);
                else error("El clan no se abre: " + mc.screen);
            });
            then(20, () -> photo(mc, "gui-clan-" + tab.name().toLowerCase(java.util.Locale.ROOT)));
        }
        then(1, () -> { if (mc.screen instanceof ClanScreen s) s.show(ClanScreen.Tab.GENTE).row(s.rows() - 1); });
        then(20, () -> photo(mc, "gui-clan-candidato"));
        then(1, () -> { if (mc.screen instanceof ClanScreen s) s.show(ClanScreen.Tab.MISIONES).row(s.rows() - 1); });
        then(20, () -> photo(mc, "gui-clan-encargo"));
        then(1, () -> { if (mc.screen instanceof ClanScreen s) s.show(ClanScreen.Tab.OBRAS).row(0); });
        then(20, () -> photo(mc, "gui-clan-obra-sede"));
        then(1, () -> { if (mc.screen instanceof ClanScreen s) s.show(ClanScreen.Tab.OBRAS).row(s.rows() - 1); });
        then(20, () -> photo(mc, "gui-clan-obra-nueva"));
        // Un estandarte propio: elegirlo y verlo por todo el pueblo.
        then(1, () -> server(p -> p.getInventory().setItem(6, designed(p))));
        then(10, () -> {
            if (!(mc.screen instanceof ClanScreen s)) return;
            s.show(ClanScreen.Tab.SEDE);
            PacketDistributor.sendToServer(new ClanActionPacket("flag|6"));
        });
        then(20, () -> photo(mc, "gui-clan-sede-2"));
        then(1, () -> { if (mc.screen instanceof ClanScreen s) mc.setScreen(s.flags()); });
        then(20, () -> photo(mc, "gui-clan-estandarte"));
        then(1, () -> mc.setScreen(null));
        then(120, () -> look(mc, new Vec3(-30, 26, -30), new Vec3(6, 0, 2)));
        then(60, () -> photo(mc, "clan-pueblo"));
        then(1, () -> look(mc, new Vec3(34, 22, 26), new Vec3(-4, 2, -4)));
        then(40, () -> photo(mc, "clan-pueblo-2"));
        then(1, () -> look(mc, new Vec3(1, 3.2, 1), new Vec3(3, 2, -14)));
        then(40, () -> photo(mc, "clan-dojo"));
        then(1, () -> look(mc, new Vec3(-0.5, 2.6, -3.2), new Vec3(3.5, 1.2, 0.5)));
        then(40, () -> photo(mc, "clan-estandarte"));
        // El pabellón de Mauro, de frente y a media altura.
        Vec3[] lodge = new Vec3[2];
        then(1, () -> server(p -> {
            Clan clan = Clans.of(p.server).owned(p);
            Building b = clan == null ? null : clan.first(BuildingKind.PABELLON);
            if (b == null) return;
            lodge[0] = b.at(-5, 13, -11).getCenter();
            lodge[1] = b.at(b.kind.width / 2, 3, b.kind.depth / 2).getCenter();
        }));
        then(20, () -> {
            if (lodge[1] == null) error("El pueblo no tiene pabellón");
            else look(mc, lodge[0].subtract(mc.player.position()), lodge[1].subtract(mc.player.position()));
        });
        then(60, () -> photo(mc, "clan-pabellon"));
        // Los mismos, con la túnica de quien fundó el clan.
        then(1, () -> server(p -> {
            RobeState robe = NenCapabilityProvider.get(p).robe();
            dress(robe, painted(RobeCut.HAIR));
            robe.share(true);
        }));
        then(5, () -> look(mc, new Vec3(2, 2.6, -5), new Vec3(3, 1.4, -14)));
        then(55, () -> photo(mc, "clan-tunica"));
        then(1, () -> server(p -> Clans.open(p, "")));
        then(30, () -> { if (mc.screen instanceof ClanScreen s) s.show(ClanScreen.Tab.GENTE).row(1); });
        then(20, () -> photo(mc, "gui-clan-tunica"));
        then(1, () -> {
            mc.setScreen(null);
            server(p -> {
                RobeState robe = NenCapabilityProvider.get(p).robe();
                robe.share(false);
                robe.wear(false);
            });
        });
        // Alguien se va contigo: a tu lado, en una pelea y su ficha.
        then(1, () -> server(p -> {
            Clan clan = Clans.of(p.server).owned(p);
            if (clan == null) return;
            Landing.to(p, p.serverLevel(), p.getX() + 300, p.getY(), p.getZ(), 180, 0);
            ClanDebug.company(p, clan, NenType.EMITTER);
        }));
        then(120, () -> server(p -> {
            net.minecraft.world.entity.monster.Husk foe = net.minecraft.world.entity.EntityType.HUSK.create(p.serverLevel());
            if (foe == null) return;
            foe.moveTo(p.getX(), p.getY(), p.getZ() - 7, 0, 0);
            foe.setNoAi(true);
            p.serverLevel().addFreshEntity(foe);
            foe.hurt(p.damageSources().playerAttack(p), 1);
        }));
        then(1, () -> look(mc, new Vec3(8, 3.4, -1), new Vec3(0, 1, -3)));
        then(24, () -> photo(mc, "clan-contigo"));
        then(1, () -> server(p -> {
            Escort with = Escort.of(p);
            if (with == null || with.body() == null) return;
            p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, p.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard);
            Clans.open(p, "member:" + with.who().id);
        }));
        then(30, () -> {
            if (mc.screen instanceof ClanScreen) photo(mc, "gui-clan-contigo");
            else error("Nadie del clan ha venido: " + mc.screen);
        });
        // Bilina, cuando sale de la aldea y se queda en el clan: con la cara que ya tenía.
        then(1, () -> {
            mc.setScreen(null);
            server(p -> {
                Clan clan = Clans.of(p.server).owned(p);
                if (clan == null) return;
                Member she = Wanderer.figure(p.getUUID());
                Recruiting.welcome(clan, she);
                Clans.open(p, "member:" + she.id);
            });
        });
        then(30, () -> {
            if (mc.screen instanceof ClanScreen) photo(mc, "gui-clan-bilina");
            else error("El clan no se abre con Bilina: " + mc.screen);
        });
        then(1, () -> mc.setScreen(null));
        // Colocar un edificio: se ve entero antes de pagarlo.
        then(1, () -> server(p -> {
            ClanDebug.forget(p);
            Landing.to(p, p.serverLevel(), p.getX() + 300, p.getY(), p.getZ(), p.getYRot(), p.getXRot());
        }));
        then(60, () -> {
            Clan clan = new Clan(mc.player.getUUID(), "");
            clan.banner = mc.player.blockPosition().offset(-14, 0, 6);
            inside(mc);
            mc.player.setYRot(0);
            mc.player.setXRot(9);
            PlotPlacer.begin(clan, BuildingKind.CASA);
        });
        then(20, () -> photo(mc, "clan-colocar"));
        then(1, PlotPlacer::end);
        then(1, () -> see(mc, 4));
    }

    /** Llegar lejos antes que el terreno, que en la 1.21.1 puede pasar siempre. Se le quita a propósito: por su cuenta solo falta algunas veces. */
    private static void trips(Minecraft mc) {
        // Mirando desde un soporte, el cliente no le dice al servidor dónde está y nadie puede corregirlo. Tiene que bastar con GroundWait.
        then(1, () -> look(mc, new Vec3(0, 3, -6), new Vec3(0, 1, 0)));
        trip(mc, "desde fuera", true);
        // Y como se juega, pero sin GroundWait: ahí es el servidor quien no le deja bajar.
        then(1, () -> {
            inside(mc);
            NeoForge.EVENT_BUS.unregister(GroundWait.class);
        });
        trip(mc, "solo el servidor", false);
        then(1, () -> NeoForge.EVENT_BUS.register(GroundWait.class));
    }

    /** Tres segundos sin el trozo que se pisa, y otro viaje a donde sí llega. Con {@code waits}, ni el cliente baja; sin ella, no baja donde cuenta, que es el servidor. */
    private static void trip(Minecraft mc, String how, boolean waits) {
        Vec3[] from = {Vec3.ZERO};
        double[] seen = {0}, real = {0}; // lo más que baja en el cliente y en el servidor
        int[] ticks = {0};
        then(1, () -> {
            from[0] = mc.player.position();
            server(p -> {
                p.setGameMode(GameType.SURVIVAL);
                Landing.to(p, p.serverLevel(), from[0].x + 300, from[0].y, from[0].z, 0, 0);
            });
        });
        STEPS.add(new Step(0, () -> {
            if (mc.player.getX() < from[0].x + 200) return false;
            mc.level.getChunkSource().drop(mc.player.chunkPosition());
            seen[0] = Math.max(seen[0], from[0].y - mc.player.getY());
            server(p -> real[0] = Math.max(real[0], from[0].y - p.getY()));
            return ++ticks[0] >= 60;
        }, 20 * 30, () -> {
            MyHunterXH.LOGGER.info("VIAJE {} | {} ticks sin suelo | baja {} en el cliente y {} en el servidor", how, ticks[0], seen[0], real[0]);
            if (ticks[0] < 60) error("Viaje " + how + ": no se llega");
            if (waits ? seen[0] > 0.01 : real[0] > 1) error("Viaje " + how + ": se cae " + Math.max(seen[0], real[0]) + " bloques");
            server(p -> Landing.to(p, p.serverLevel(), from[0].x + 600, from[0].y, from[0].z, 0, 0));
        }));
        when(() -> mc.player.getX() > from[0].x + 500 && isGroundLoaded(mc, mc.player.chunkPosition().x, mc.player.chunkPosition().z, 1), SITE_WAIT, () -> {
            if (mc.player.getX() < from[0].x + 500 || Math.abs(mc.player.getY() - from[0].y) > 0.01) error("Viaje " + how + ": acaba en " + mc.player.position() + " y salía de " + from[0]);
            server(p -> p.setGameMode(GameType.CREATIVE));
        });
    }

    /** Pone algo en los datos que ve la pantalla, sin tocar los del servidor, y le hace la foto. */
    private static void pretend(Minecraft mc, String name, Consumer<INenCapability> with, Supplier<Screen> open) {
        Runnable apply = () -> {
            INenCapability cap = ClientNenData.localPlayer();
            if (cap != null) with.accept(cap);
        };
        then(4, () -> {
            apply.run();
            mc.setScreen(open.get());
        });
        then(14, () -> {
            apply.run();
            mc.getToasts().clear();
        });
        then(1, () -> photo(mc, "gui-" + name));
        then(1, () -> mc.setScreen(null));
    }

    /** La prueba de la segunda y la tercera estrella, la de la segunda vida, y Mauro: al llegar, enseñando y comprando. */
    private static void stars(Minecraft mc) {
        Consumer<INenCapability> first = cap -> {
            StarState s = cap.stars();
            s.load(new CompoundTag());
            s.setEnrolled(true);
            s.note(1, Pace.NORMAL);
            for (String id : List.of("cow", "zombie", "wolf")) s.hunted("minecraft:" + id, Grade.C);
            var u = Teacher.KILLUA.umbrella();
            s.practise(u.nodes().get(0).techniqueId(), 46);
            s.practise(u.nodes().get(1).techniqueId(), 17);
            cap.innate().setRebirths(0);
            cap.setArenaFloor(3);
            cap.setHunterXP(2_140);
            cap.setHunterRank(HunterRank.STAR_1);
        };
        Consumer<INenCapability> second = first.andThen(cap -> {
            cap.stars().pass(HunterRank.STAR_2);
            cap.setHunterRank(HunterRank.STAR_2);
            cap.setHunterXP(4_300);
            for (Trick t : List.of(Trick.PULSO, Trick.RASTRO)) cap.hunt().learn(t);
        });
        Consumer<INenCapability> again = second.andThen(cap -> cap.innate().setRebirths(1));
        for (int i = 0; i < 4; i++) {
            int row = i;
            pretend(mc, "prueba-" + List.of("clan", "caza", "instructor", "coliseo").get(i), first.andThen(cap -> { if (mc.screen instanceof StarTrialScreen s) s.row(row); }), () -> new StarTrialScreen(null).row(row));
        }
        pretend(mc, "prueba-tercera", second, () -> new StarTrialScreen(null));
        pretend(mc, "prueba-segunda-vida", again, () -> new StarTrialScreen(null));
        pretend(mc, "tarjeta-prueba", first, () -> new HunterCardScreen().at(2));
        // Con raza, lo que le da y lo que le quita a cada atributo.
        pretend(mc, "tarjeta-raza", first.andThen(cap -> {
            cap.race().setRace(Race.LOBO);
            for (HunterAttribute a : HunterAttribute.values()) cap.setAttributeEffort(a, HunterAttributes.effortFor(20 + 7 * a.ordinal()));
        }), () -> new HunterCardScreen().at(1));
        then(1, () -> server(p -> NenCapabilityProvider.sync(p)));
        pretend(mc, "tarjeta-maestria", first.andThen(cap -> { cap.setHunterLevel(40); for (Mastery m : Mastery.values()) cap.mastery().set(m, m == Mastery.KEN ? 74 : m.needs(1 + m.ordinal() % 3) - m.ordinal() % 2); }), () -> new HunterCardScreen().at(2).reading());
        then(1, () -> new HunterCardScreen().at(0));

        Consumer<INenCapability> hunter = cap -> {
            for (Trick t : List.of(Trick.PULSO, Trick.RASTRO)) cap.hunt().learn(t);
            while (cap.hunt().feat(Trick.Feat.CLEAN) < 3) cap.hunt().did(Trick.Feat.CLEAN);
            if (cap.hunt().feat(Trick.Feat.SURPRISE) < 1) cap.hunt().did(Trick.Feat.SURPRISE);
        };
        Supplier<Clan> clan = () -> {
            Clan c = new Clan(mc.player.getUUID(), "Los del Puente");
            c.banner = mc.player.blockPosition();
            c.hasMauro = true;
            Building b = new Building(c.nextId(), BuildingKind.PABELLON, c.banner, net.minecraft.world.level.block.Rotation.NONE);
            b.begin(1);
            b.finish();
            c.buildings.add(b);
            return c;
        };
        then(1, () -> server(p -> {
            p.getInventory().clearContent();
            p.getInventory().add(HuntPartItem.create(PartKind.HIDE, "minecraft:cow", Grade.C, 12));
            p.getInventory().add(HuntPartItem.create(PartKind.HORN, "minecraft:goat", Grade.D, 5));
            p.getInventory().add(HuntPartItem.create(PartKind.CLAW, "minecraft:wolf", Grade.B, 3));
        }));
        pretend(mc, "mauro-llega", cap -> { }, () -> {
            Clan c = clan.get();
            c.hasMauro = false;
            return new HuntmasterScreen(c);
        });
        pretend(mc, "mauro-trucos", hunter, () -> new HuntmasterScreen(clan.get()).at(false, 3));
        pretend(mc, "mauro-piezas", hunter, () -> new HuntmasterScreen(clan.get()).at(true, 0));
        then(1, () -> server(NenCapabilityProvider::sync));
        then(5, () -> server(HuntSyncPacket::send));
    }

    // ── El Coliseo ────────────────────────────────────────────────────────────

    /** Dónde está, cuando el servidor lo dice. */
    private static volatile BlockPos arena;

    /** La torre por fuera, el vestíbulo con su gente, un combate en la pista y lo que se ve en el mostrador y en el Teléfono. */
    private static void coliseum(Minecraft mc) {
        then(5, () -> server(p -> Coliseum.of(p.server).want()));
        when(() -> {
            server(p -> arena = Coliseum.of(p.server).site());
            return arena != null;
        }, SITE_WAIT, () -> {
            if (arena == null) error("El Coliseo no se levanta");
            see(mc, 9);
            server(p -> {
                p.setGameMode(GameType.CREATIVE);
                ColiseumTravel.bring(p);
            });
        });
        then(40, () -> { });
        when(() -> arena != null && mc.player.blockPosition().closerThan(arena, 40) && isGroundLoaded(mc), GROUND_WAIT, () -> {
            if (arena == null || !mc.player.blockPosition().closerThan(arena, 40)) error("No se llega al Coliseo");
            if (mc.player.isInWall()) error("Al Coliseo se llega dentro de un bloque");
            Vec3 at = mc.player.position();
            camera = new ArmorStand(mc.level, at.x, at.y, at.z);
            look(mc, new Vec3(-68, 30, 62), new Vec3(0, 46, -8));
        });
        when(drawn(mc), DRAW_WAIT, () -> photo(mc, "coliseo-fuera"));
        then(1, () -> look(mc, new Vec3(4.5, 3.4, 3.5), new Vec3(-1, 1.4, -14)));
        when(drawn(mc), DRAW_WAIT, () -> photo(mc, "coliseo-vestibulo"));
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setArenaFloor(11);
            cap.coliseum().setStreak(2);
            cap.coliseum().setBack(net.minecraft.core.GlobalPos.of(p.level().dimension(), p.blockPosition()));
            NenCapabilityProvider.sync(p);
        }));
        then(10, () -> inside(mc));
        screen(mc, "coliseo", ColiseumScreen::new);
        screen(mc, "telefono-coliseo-dentro", () -> phone().tab(7));
        then(5, () -> server(HeavensArena::requestBout));
        then(40, () -> {
            if (mc.player.getY() < arena.getY() + 10) error("En el Coliseo no se sube a la pista");
            look(mc, new Vec3(-2.5, 5.5, 8.5), new Vec3(6.5, 0.6, -1));
        });
        when(drawn(mc), DRAW_WAIT, () -> photo(mc, "coliseo-pista"));
        then(1, () -> {
            inside(mc);
            see(mc, 4);
            server(p -> {
                p.serverLevel().getEntitiesOfClass(com.myhunterxh.entity.MentorEntity.class, p.getBoundingBox().inflate(30)).forEach(net.minecraft.world.entity.Entity::discard);
                com.myhunterxh.nen.system.Sparring.remove(p.getUUID());
            });
        });
    }

    /** Una lección a medias, vista desde los ojos de quien aprende. */
    private static void lesson(Minecraft mc, Teacher t, String name) {
        then(5, () -> server(p -> {
            NenMentor mentor = t.entity().create(p.serverLevel());
            Vec3 at = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(3));
            mentor.moveTo(at.x, p.getY(), at.z, p.getYRot() + 180, 0);
            p.serverLevel().addFreshEntity(mentor);
            if (!Lessons.start(p, mentor, t)) error("La lección de " + t + " no empieza");
        }));
        then(1, () -> inside(mc));
        then(100, () -> photo(mc, "leccion-" + name));
        then(2, () -> server(p -> {
            Lesson lesson = Lessons.of(p);
            Lessons.cancel(p);
            if (lesson != null) lesson.teacher.discard();
        }));
    }

    /** El espejo: sus pantallas, y cómo se ve en el mundo lo que se lleva puesto. */
    private static void mirror(Minecraft mc) {
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.innate().setRebirths(5);
            Recall.settle(cap);
            Keepsakes.tickSecond(p, cap);
            for (Keepsake k : List.of(Keepsake.VOLVIO, Keepsake.BRAZOS, Keepsake.ASCUAS, Keepsake.FIRMA)) PrestigeGear.act(p, PrestigeActionPacket.Kind.WEAR, k.id);
            cap.setShuApp(ShuCategory.PICKAXE.key(), ShuApp.VEIN.id());
            cap.setShuApp(ShuCategory.PICKAXE.secondKey(), ShuApp.FORTUNE_PLUS.id());
            NenCapabilityProvider.sync(p);
        }));
        then(20, () -> { });
        for (Keepsake k : List.of(Keepsake.VOLVIO, Keepsake.AURORA, Keepsake.BRAZOS, Keepsake.SUELO, Keepsake.ASCUAS, Keepsake.RELAMPAGO, Keepsake.FIRMA, Keepsake.DOS_USOS)) {
            screen(mc, "espejo-" + k.name().toLowerCase(java.util.Locale.ROOT), () -> new MirrorScreen().at(k));
        }
        screen(mc, "shu-dos", ShuSelectScreen::new);
        for (Keepsake k : List.of(Keepsake.BRAZOS, Keepsake.ESPALDA, Keepsake.SUELO)) {
            then(1, () -> {
                outside(mc, 1.6, 1.4, 2.4);
                mc.player.setXRot(0);
                if (k != Keepsake.BRAZOS) server(p -> PrestigeGear.act(p, PrestigeActionPacket.Kind.WEAR, k.id));
            });
            then(90, () -> {
                CastPoses.Frame f = CastPoses.frame(mc.player, 0.0F);
                if (f == null || f.weight() < 1.0F) error("No se pone la postura de reposo " + k.id);
                photo(mc, "reposo-" + k.id);
            });
        }
        for (Keepsake k : List.of(Keepsake.ASCUAS, Keepsake.RELAMPAGO)) {
            for (int i = 0; i < 12; i++) then(1, () -> Trails.leave(mc, mc.player, k, 0x8CF0C8));
            then(1, () -> photo(mc, "estela-" + k.id));
            then(30, () -> { });
        }
        then(1, () -> HeraldText.receive(new HeraldPacket(mc.player.getId(), "Puño del alba", 0xFF8A3C)));
        then(10, () -> photo(mc, "firma"));
        then(1, () -> {
            inside(mc);
            server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.innate().setRebirths(1);
                cap.innate().forgetChoices();
                Recall.settle(cap);
                for (Keepsake k : List.of(Keepsake.VOLVIO, Keepsake.SUELO, Keepsake.ASCUAS, Keepsake.FIRMA)) {
                    if (k.isWorn(cap)) PrestigeGear.act(p, PrestigeActionPacket.Kind.WEAR, k.id);
                    cap.prestige().wear(k, false);
                }
                cap.nameless().setTitle("");
                PrestigeSyncPacket.send(p);
                NenCapabilityProvider.sync(p);
            });
        });
        then(10, () -> { });
    }

    /** La ficha de la pareja, la barra, las siluetas y los efectos de pantalla. Todo por la red, como en una partida. */
    private static void fusion(Minecraft mc) {
        then(1, () -> {
            inside(mc);
            if (FusionScreenFx.chain() == null) error("El sombreador de la fusión no se carga");
            server(p -> {
                p.server.setDifficulty(Difficulty.NORMAL, true); // en Pacífico no hay con quién pelear
                for (int i = 0; i < 3; i++) {
                    var foe = EntityType.HUSK.create(p.serverLevel());
                    foe.moveTo(p.getX() + 2.4 - 2.4 * i, p.getY(), p.getZ() + 5.5 + i % 2, 180, 0);
                    foe.setYHeadRot(180);
                    foe.setYBodyRot(180);
                    foe.setNoAi(true);
                    foe.setPersistenceRequired();
                    p.serverLevel().addFreshEntity(foe);
                    foe.setTarget(p);
                }
                pair(p, Pair.DRAGON, 70);
            });
        });
        then(20, () -> photo(mc, "fusion-tecla"));
        screen(mc, "pareja", () -> new FusionScreen(Pair.DRAGON).at(3));
        screen(mc, "pareja-cerrado", () -> new FusionScreen(Pair.DRAGON).at(4));
        then(1, () -> server(p -> pair(p, Pair.PEGASO, 100)));
        then(20, () -> { });
        screen(mc, "pareja-pegaso", () -> new FusionScreen(Pair.PEGASO).at(5));
        then(1, () -> server(p -> pair(p, Pair.DRAGON, 100)));
        then(20, () -> PacketDistributor.sendToServer(new InnateUsePacket()));
        then(12, () -> {
            if (!ClientFusion.isFused()) error("La tecla no funde");
            PacketDistributor.sendToServer(new FusionActionPacket(0, true));
        });
        then(14, () -> photo(mc, "fusion-llamarada"));
        then(1, () -> PacketDistributor.sendToServer(new FusionActionPacket(0, false)));
        then(2, () -> PacketDistributor.sendToServer(new FusionActionPacket(1, true)));
        then(28, () -> photo(mc, "fusion-lluvia"));
        then(10, () -> server(p -> pair(p, Pair.PEGASO, 100)));
        then(10, () -> PacketDistributor.sendToServer(new InnateUsePacket()));
        then(30, () -> PacketDistributor.sendToServer(new FusionActionPacket(0, true)));
        then(14, () -> photo(mc, "fusion-siluetas"));
        then(1, () -> PacketDistributor.sendToServer(new FusionActionPacket(0, true)));
        then(4, () -> server(p -> p.teleportTo(p.getX(), p.getY(), p.getZ() - 4)));
        then(12, () -> photo(mc, "fusion-un-paso-atras"));
        then(50, () -> server(p -> p.teleportTo(p.getX(), p.getY(), p.getZ() + 4)));
        then(4, () -> PacketDistributor.sendToServer(new FusionActionPacket(Pair.FINISH, true)));
        then(29, () -> photo(mc, "fusion-burbuja"));
        then(12, () -> photo(mc, "fusion-parado"));
        then(90, () -> {
            if (ClientFusion.isFused()) error("El remate no acaba con la fusión");
            photo(mc, "fusion-espera");
        });
        then(1, () -> server(p -> {
            pair(p, null, 0);
            for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, p.getBoundingBox().inflate(40))) e.discard();
            p.server.setDifficulty(Difficulty.PEACEFUL, true);
        }));
        then(20, () -> { });
    }

    /** Cada bestia que ya tiene cuerpo: suelta, metiéndose en ti, las piezas con ropa y sin ella, volando, la ráfaga y tus dos brazos. */
    private static void beast(Minecraft mc, Pair pair) {
        String name = "bestia-" + pair.id + "-";
        then(1, () -> {
            if (!BeastBodies.has(pair) || !BeastBodies.has(pair.id + "_fusion")) error("No se carga el modelo de " + pair.id);
            server(p -> {
                p.server.setDifficulty(Difficulty.NORMAL, true);
                pair(p, pair, 100);
                loose(p, 2.4, 0.4, 20).setNoAi(true);
            });
            look(mc, new Vec3(1.4, 2.0, 6.4), new Vec3(1.4, 1.5, 0));
        });
        then(11, () -> photo(mc, name + "aparece"));
        then(8, () -> photo(mc, name + "se-abre"));
        then(34, () -> photo(mc, name + "quieta"));
        then(1, () -> {
            server(p -> {
                loose(p).forEach(NenBeastEntity::discard);
                var foe = EntityType.HUSK.create(p.serverLevel());
                foe.moveTo(p.getX() + 1.6, p.getY(), p.getZ() + 1.5, 90, 0);
                foe.setNoAi(true);
                foe.setPersistenceRequired();
                foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                foe.setHealth(1000);
                p.serverLevel().addFreshEntity(foe);
                loose(p, -7, 1.5, -90).setTarget(foe);
            });
            look(mc, new Vec3(-1.5, 1.8, 8.5), new Vec3(-1.5, 1.0, 1.5));
        });
        then(14, () -> photo(mc, name + "corre"));
        for (int i = 1; i <= 8; i++) {
            int n = i;
            then(4, () -> photo(mc, name + "ataca-" + n));
        }
        then(1, () -> {
            server(p -> {
                loose(p).forEach(NenBeastEntity::discard);
                p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, p.getBoundingBox().inflate(40)).forEach(e -> e.discard());
                p.server.setDifficulty(Difficulty.PEACEFUL, true);
            });
            outside(mc, 3.4, 1.9, 1.4);
        });
        then(4, () -> PacketDistributor.sendToServer(new InnateUsePacket()));
        for (int t : new int[] {8, 6, 5, 4, 4, 6}) then(t, () -> photo(mc, name + "fundirse-" + (ClientFusion.fusedFor() + 100)));
        then(20, () -> { if (!ClientFusion.isFused()) error("No se funde con " + pair.id); });
        then(1, () -> outside(mc, 0.8, 1.6, 3.0));
        then(4, () -> photo(mc, name + "delante"));
        then(1, () -> outside(mc, -1.6, 1.8, -2.8));
        then(4, () -> photo(mc, name + "detras"));
        then(1, () -> {
            server(p -> {
                p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
                p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
                p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
            });
            outside(mc, 1.8, 1.7, 2.6);
        });
        then(10, () -> photo(mc, name + "armadura"));
        then(1, () -> server(p -> {
            for (EquipmentSlot s : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) p.setItemSlot(s, ItemStack.EMPTY);
            RobeState robe = NenCapabilityProvider.get(p).robe();
            dress(robe, painted(RobeCut.HAIR));
            robe.wear(true);
        }));
        then(25, () -> photo(mc, name + "tunica")); // la túnica se manda una vez por segundo
        then(1, () -> server(p -> {
            NenCapabilityProvider.get(p).robe().wear(false);
            p.setNoGravity(true); // colgado en el aire: cayendo, la cámara llega siempre tarde
            p.teleportTo(p.getX(), p.getY() + 8, p.getZ());
        }));
        then(12, () -> outside(mc, 2.4, 1.6, -3.2));
        then(4, () -> photo(mc, name + "aire-1"));
        then(5, () -> photo(mc, name + "aire-2"));
        then(1, () -> server(p -> p.setNoGravity(false)));
        then(40, () -> { outside(mc, 4.2, 1.6, 2.2); PacketDistributor.sendToServer(new FusionActionPacket(Fusions.RUSH, true)); });
        for (int t : new int[] {5, 5, 5, 3, 6, 14}) then(t, () -> photo(mc, name + "rafaga-" + (ClientFusion.fusedFor() + 1000)));
        then(8, () -> photo(mc, name + "vuelve"));
        then(1, () -> inside(mc));
        then(6, () -> photo(mc, name + "manos"));
        then(1, () -> PacketDistributor.sendToServer(new FusionActionPacket(Fusions.STRIKE, true)));
        then(3, () -> photo(mc, name + "manos-golpe-1"));
        then(8, () -> PacketDistributor.sendToServer(new FusionActionPacket(Fusions.STRIKE, true)));
        then(3, () -> photo(mc, name + "manos-golpe-2"));
        then(110, () -> PacketDistributor.sendToServer(new FusionActionPacket(Fusions.RUSH, true)));
        for (int t : new int[] {7, 8, 6}) then(t, () -> photo(mc, name + "ojos-rafaga-" + (ClientFusion.fusedFor() + 1000)));
        then(30, () -> server(p -> pair(p, null, 0)));
        then(10, () -> { if (ClientFusion.isFused()) error("No se separa de " + pair.id); });
    }

    private static NenBeastEntity loose(ServerPlayer p, double dx, double dz, float yaw) {
        NenBeastEntity beast = ModEntities.NEN_BEAST.get().create(p.serverLevel());
        beast.moveTo(p.getX() + dx, p.getY(), p.getZ() + dz, yaw, 0);
        beast.setYHeadRot(yaw);
        beast.setYBodyRot(yaw);
        INenCapability cap = NenCapabilityProvider.get(p);
        beast.initFromOwner(p, cap.getHunterLevel(), cap.getNenType());
        beast.lendFor(Integer.MAX_VALUE); // Figura de la foto, independiente de la compañera del jugador.
        p.serverLevel().addFreshEntity(beast);
        return beast;
    }

    private static List<NenBeastEntity> loose(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(NenBeastEntity.class, p.getBoundingBox().inflate(40)); }

    /** Las siete combinaciones: uno que lleva el elemento, otro al lado, y lo que se ve al llegarle el segundo. */
    private static void elements(Minecraft mc) {
        for (Reaction r : Reaction.values()) {
            then(4, () -> {
                inside(mc);
                server(p -> {
                    p.server.setDifficulty(Difficulty.NORMAL, true);
                    for (int i = 0; i < 2; i++) {
                        var foe = EntityType.VINDICATOR.create(p.serverLevel());
                        foe.moveTo(p.getX() + 1.2 - 2.6 * i, p.getY(), p.getZ() + 5, 180, 0);
                        foe.setYHeadRot(180);
                        foe.setYBodyRot(180);
                        foe.setNoAi(true);
                        foe.setPersistenceRequired();
                        p.serverLevel().addFreshEntity(foe);
                        if (i == 0) Elements.touch(p, foe, r.on);
                    }
                });
            });
            then(14, () -> server(p -> vindicators(p).stream().filter(r.on::isOn).findFirst().ifPresentOrElse(
                    foe -> { if (Elements.touch(p, foe, r.by) != r) error("elementos: no sale " + r.id); }, () -> error("elementos: no se queda " + r.on.id))));
            then(6, () -> photo(mc, "combo-" + r.id));
            then(8, () -> server(p -> vindicators(p).forEach(Vindicator::discard)));
        }
        then(1, () -> server(p -> {
            p.removeAllEffects();
            p.server.setDifficulty(Difficulty.PEACEFUL, true);
        }));
        then(10, () -> { });
    }

    /** Tres personas de mentira en el grupo: una cerca, otra herida y lejos, y la tercera sin conexión. Las de verdad las mira {@link ConnectedCheck}. */
    private static void group(Minecraft mc) {
        then(2, () -> {
            inside(mc);
            ClientParty.receive(new PartyPacket("", true, List.of(
                    new PartyPacket.Member(mc.player.getGameProfile().getName(), true, true, 20, 20, 100, 100, 0xFFFFD700, 0, "overworld"),
                    new PartyPacket.Member("Marea", true, false, 31, 38, 210, 340, 0xFF1E90FF, 6, "overworld"),
                    new PartyPacket.Member("Brasa", true, false, 7, 34, 60, 290, 0xFFFF2020, 41, "overworld"),
                    new PartyPacket.Member("Ceniza", false, false, 0, 1, 0, 1, 0xFF808080, -1, ""))));
        });
        then(10, () -> {
            if (ClientParty.others().size() != 3 || !ClientParty.iLead()) error("el grupo no se cuenta bien");
            photo(mc, "grupo");
        });
        screen(mc, "telefono-grupo", () -> phone().tab(5));
        then(1, () -> ClientParty.receive(new PartyPacket("Marea", false, List.of())));
        screen(mc, "telefono-invitacion", () -> phone().tab(5));
        then(1, () -> ClientParty.receive(new PartyPacket("", false, List.of())));
    }

    /** Los sucesos recién llegados, y cómo se ven en el Teléfono, en la caravana y en el tablón. */
    private static void living(Minecraft mc) {
        for (HappeningKind kind : HappeningKind.values()) {
            then(4, () -> {
                inside(mc);
                server(p -> {
                    p.server.setDifficulty(Difficulty.NORMAL, true);
                    Happenings.open(p, kind, p.blockPosition().south(kind == HappeningKind.CARAVAN ? 6 : 8), true);
                });
            });
            then(6, () -> server(p -> p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24)).forEach(m -> {
                m.setNoAi(true);
                m.moveTo(m.getX(), m.getY(), m.getZ(), 180, 0);
                m.setYHeadRot(180);
                m.setYBodyRot(180);
            })));
            then(20, () -> mc.gui.getChat().clearMessages(false)); // el aviso taparía a quien sale en la foto
            then(2, () -> {
                if (ClientHappening.kind() != kind) error("el cliente no sabe que pasa " + kind.id);
                photo(mc, "suceso-" + kind.id);
            });
            if (kind == HappeningKind.WANTED) {
                then(1, () -> PacketDistributor.sendToServer(new PhoneActionPacket("gps:happening")));
                then(8, () -> { if (ClientNenData.gpsTarget() == null) error("el Teléfono no marca el suceso"); });
                screen(mc, "telefono-suceso", () -> phone().tab(2));
            }
            if (kind == HappeningKind.WANDERER) WandererCheck.plan(mc);
            then(2, () -> server(Happenings::drop));
            then(6, () -> { if (ClientHappening.kind() != null || ClientNenData.gpsTarget() != null) error("el suceso se queda apuntado"); });
        }
        then(1, () -> server(p -> Happenings.say(p, Talk.Word.GOOD)));
        then(6, () -> { });
        screen(mc, "tienda-caravana", () -> new ShopScreen("caravana"));
        then(1, () -> server(p -> Happenings.say(p, Talk.Word.BAD)));
        then(6, () -> { });
        screen(mc, "tienda-mala-fama", () -> new ShopScreen("comerciante"));
        screen(mc, "contratos-mala-fama", MissionBoardScreen::new);
        then(1, () -> server(p -> {
            Happenings.say(p, Talk.Word.NONE);
            p.server.setDifficulty(Difficulty.PEACEFUL, true);
        }));
        then(10, () -> { });
    }

    /** Un campamento montado delante, visto desde arriba. Hay que recogerlo después. */
    private static void camp(Minecraft mc, SquadKind kind, Camp.Guests guests, String name) {
        int far = kind.reach + 12;
        then(10, () -> server(p -> Camps.summon(p, kind, p.blockPosition().south(far).below(), Rotation.NONE, guests)));
        when(() -> !mc.level.getEntitiesOfClass(WorldNpcEntity.class, mc.player.getBoundingBox().inflate(64)).isEmpty(), SITE_WAIT, () -> {
            standIn(mc);
            look(mc, new Vec3(-0.9 * kind.reach, 0.75 * kind.reach + 1, far - 1.15 * kind.reach), new Vec3(0, 0.5, far));
        }, 40);
        when(drawn(mc), DRAW_WAIT, () -> photo(mc, name));
    }

    /** Los tres campamentos, el aura del grupo vista con el Gyo, de día y de noche, y los de los cazadores furtivos. */
    private static void camps(Minecraft mc) {
        then(4, () -> {
            see(mc, 7);
            server(p -> {
                p.server.setDifficulty(Difficulty.NORMAL, true);
                p.setGameMode(GameType.CREATIVE); // que nadie se mueva por él
                p.serverLevel().setDayTime(3_000);
                // Solo ellos: en un mundo plano sale gente por todas partes, y tres juntos ya son un grupo.
                p.server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
                p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(200)).forEach(Entity::discard);
            });
        });
        for (SquadKind kind : SquadKind.values()) {
            int far = kind.reach + 12;
            camp(mc, kind, Camp.Guests.ANYONE, "campamento-" + kind.id);
            if (kind == SquadKind.COMPANY) {
                then(1, () -> server(p -> {
                    NenCapabilityProvider.get(p).setGyoActiveTicks(4000);
                    NenCapabilityProvider.sync(p);
                }));
                when(() -> GroupAuraRenderer.seen().size() == 1, 400, () -> {
                    if (GroupAuraRenderer.seen().size() != 1) error("con el Gyo se ven " + GroupAuraRenderer.seen().size() + " grupos y hay uno");
                    look(mc, new Vec3(-7, 6, -16), new Vec3(0, 4, far));
                });
                then(40, () -> photo(mc, "aura-grupo"));
                then(1, () -> server(p -> p.serverLevel().setDayTime(15_000)));
                then(40, () -> photo(mc, "aura-grupo-noche"));
                then(1, () -> server(p -> {
                    NenCapabilityProvider.get(p).setGyoActiveTicks(0);
                    NenCapabilityProvider.sync(p);
                    p.serverLevel().setDayTime(3_000);
                }));
            }
            then(4, () -> server(Camps::drop));
            then(20, () -> { if (!mc.level.getEntitiesOfClass(WorldNpcEntity.class, mc.player.getBoundingBox().inflate(64)).isEmpty()) error("al recoger " + kind.id + " queda gente"); });
        }
        // Los de los cazadores furtivos: el pequeño, y el grande con la jefa y su jaula de cerca.
        for (SquadKind kind : new SquadKind[] {SquadKind.DETAIL, SquadKind.COMPANY}) {
            boolean big = kind == SquadKind.COMPANY;
            int far = kind.reach + 12;
            camp(mc, kind, big ? Camp.Guests.BOSS : Camp.Guests.POACHERS, "campamento-furtivos-" + kind.id);
            if (big) {
                then(1, () -> look(mc, new Vec3(-1.5, 3.2, far - 13.5), new Vec3(4, 0.8, far - 9)));
                then(20, () -> photo(mc, "campamento-furtivos-jaula"));
            }
            then(4, () -> server(Camps::drop));
            then(20, () -> { });
        }
        then(1, () -> {
            see(mc, 4);
            inside(mc);
            server(p -> {
                p.setGameMode(GameType.SURVIVAL);
                p.server.setDifficulty(Difficulty.PEACEFUL, true);
                p.server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true, p.server);
            });
        });
        then(10, () -> { });
    }

    private static List<Vindicator> vindicators(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(Vindicator.class, p.getBoundingBox().inflate(24)); }

    /** Recién renacido por vez {@code times}, a nivel 1, con cuatro Hatsus que recordar y sin haber elegido nada. */
    private static void reborn(ServerPlayer p, int times) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.innate().setRebirths(times);
        cap.innate().forgetChoices();
        Map.of("nen_ball", 320, "jajanken_rock", 140, "cookie_heal", 45, "big_bang_impact", 30).forEach((id, uses) -> {
            cap.learnHatsu(id);
            cap.getAbilityUsage().put(id, uses);
        });
        cap.setHunterXP(0);
        NenProgression.recalculate(cap);
        NenCapabilityProvider.sync(p);
    }

    private static void pair(ServerPlayer p, Pair pair, int harmony) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Fusions.separate(p);
        cap.fusion().setPair(pair);
        if (pair != null) cap.fusion().setHarmony(pair, harmony);
        cap.fusion().setWait(0);
        Fusions.sync(p);
    }

    /** Una túnica con de todo: motivo, filo, un dibujo a mano y tres pegatinas. */
    private static RobeDraft painted(RobeCut cut) {
        RobeDraft d = new RobeDraft(RobeDesign.BLANK);
        byte red = RobePalette.pixel(1, 2), gold = RobePalette.pixel(3, 2);
        d.apply(RobeMotif.NUBES, (byte) 0, red);
        for (int x = 0; x < RobeZone.BODY.w; x++) d.dab(RobeZone.BODY, x, RobeZone.BODY.h - 1, 1, gold, false, false);
        d.stroke(RobeZone.BODY, 8, 0, 15, 14, 1, gold, true, false);
        for (int x = 0; x < RobeZone.RIGHT_SLEEVE.w; x++) d.dab(RobeZone.RIGHT_SLEEVE, x, 20, 1, gold, false, true);
        d.setCut(cut);
        d.stick(Sticker.HISOKA, 10, 16);
        d.stick(Sticker.PAP, 34, 4);
        d.stick(Sticker.CLAN, 34, 24);
        return d;
    }

    /** Le pone una capa de Minecraft, que en la CI nadie tiene. El dibujo da igual: es para ver si sigue a la espalda. */
    private static void cape(AbstractClientPlayer p) {
        try {
            PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(p.getUUID());
            PlayerSkin was = info.getSkin();
            PlayerSkin with = new PlayerSkin(was.texture(), was.textureUrl(), ResourceLocation.withDefaultNamespace("textures/block/red_wool.png"), was.elytraTexture(), was.model(), was.secure());
            Field skin = PlayerInfo.class.getDeclaredField("skinLookup");
            skin.setAccessible(true);
            skin.set(info, (Supplier<PlayerSkin>) () -> with);
        } catch (ReflectiveOperationException e) {
            error("No se le puede poner una capa: " + e);
        }
    }

    /** La guarda para siempre con ese dibujo, aunque ya tuviera otra. */
    private static void dress(RobeState robe, RobeDraft d) {
        robe.reopen();
        robe.setDraft(d.design());
        robe.seal();
    }

    /** El vestuario, y la túnica puesta en el mundo haciendo de todo: si algo atraviesa la tela, se ve aquí. */
    private static void robe(Minecraft mc) {
        then(1, () -> { inside(mc); mc.setScreen(new RobeScreen().at(RobeScreen.Tab.WARDROBE, RobeZone.BODY, null, 0).without()); });
        then(8, () -> photo(mc, "gui-tunica-sin"));
        then(1, () -> mc.setScreen(null));
        then(1, () -> server(p -> {
            RobeState robe = NenCapabilityProvider.get(p).robe();
            for (Sticker s : Sticker.values()) if (s != Sticker.MERUEM && s != Sticker.HONDURA) robe.earn(s);
            dress(robe, painted(RobeCut.FACE));
            p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
            p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        }));
        then(30, () -> { mc.setScreen(null); });
        screen(mc, "tunica-pintar", () -> new RobeScreen().at(RobeScreen.Tab.PAINT, RobeZone.BODY, painted(RobeCut.FACE), -25));
        screen(mc, "tunica-capucha", () -> new RobeScreen().at(RobeScreen.Tab.PAINT, RobeZone.HOOD, painted(RobeCut.EYES), 0));
        screen(mc, "tunica-manga", () -> new RobeScreen().at(RobeScreen.Tab.MOTIF, RobeZone.RIGHT_SLEEVE, painted(RobeCut.HAIR), 90));
        screen(mc, "tunica-pegatinas", () -> new RobeScreen().at(RobeScreen.Tab.STICKERS, RobeZone.BODY, painted(RobeCut.FACE), 180));
        screen(mc, "tunica-ver", () -> new RobeScreen().at(RobeScreen.Tab.WARDROBE, RobeZone.BODY, painted(RobeCut.FACE), 20));
        screen(mc, "tunica-preguntar", () -> new RobeScreen().at(RobeScreen.Tab.PAINT, RobeZone.BODY, painted(RobeCut.FACE), 0).asking());
        screen(mc, "tunica-guardada", () -> new RobeScreen().at(RobeScreen.Tab.STICKERS, RobeZone.BODY, painted(RobeCut.FACE), 150).sealed());
        // En el mundo, con la armadura encima y sin ella. Con el aura apagada, que taparía la tela.
        then(4, () -> { outside(mc, 0.9, 1.3, 2.2); server(p -> { Stances.off(p, NenCapabilityProvider.get(p)); NenCapabilityProvider.sync(p); }); });
        then(6, () -> photo(mc, "tunica-con-armadura"));
        then(1, () -> server(p -> NenCapabilityProvider.get(p).robe().hide(EnumSet.of(RobeExtra.HELMET, RobeExtra.CHEST))));
        then(25, () -> photo(mc, "tunica-delante"));
        then(1, () -> outside(mc, -0.9, 1.3, -2.2));
        then(4, () -> photo(mc, "tunica-detras"));
        then(1, () -> { outside(mc, 2.2, 1.2, 0.8); mc.options.keyShift.setDown(true); });
        then(8, () -> photo(mc, "tunica-agachado"));
        then(1, () -> { mc.options.keyShift.setDown(false); stroll(mc, 2.2, 1.2, 0.8); });
        then(14, () -> strolling(mc, "tunica-andando"));
        then(6, () -> strolling(mc, "tunica-andando-2")); // media zancada después: la otra pierna
        then(1, () -> eachTick = null);
        // El cuello, con la cabeza girada: es donde antes asomaban las esquinas. Y la capa de Minecraft, que va aparte.
        then(12, () -> { outside(mc, 1.0, 1.9, 1.5); mc.player.yBodyRot = mc.player.yBodyRotO = mc.player.getYRot() - 48; });
        then(1, () -> { mc.player.yBodyRot = mc.player.yBodyRotO = mc.player.getYRot() - 48; photo(mc, "tunica-cuello"); });
        then(1, () -> { cape(mc.player); stroll(mc, -1.6, 1.3, -1.9); });
        then(14, () -> strolling(mc, "tunica-capa-andando"));
        then(1, () -> eachTick = null);
        for (CastFocus focus : List.of(CastFocus.PALMS, CastFocus.GROUND, CastFocus.SKY)) {
            then(12, () -> { outside(mc, 1.3, 1.3, 2.0); pose(mc, Phase.CHARGE, focus, NenType.TRANSMUTER, 60); });
            then(24, () -> photo(mc, "tunica-carga-" + focus.name().toLowerCase(java.util.Locale.ROOT)));
            then(1, () -> outside(mc, -1.9, 1.3, -1.6));
            then(3, () -> photo(mc, "tunica-carga-detras-" + focus.name().toLowerCase(java.util.Locale.ROOT)));
            then(1, () -> pose(mc, Phase.STOP, focus, NenType.TRANSMUTER, 0));
        }
        then(12, () -> server(p -> dress(NenCapabilityProvider.get(p).robe(), painted(RobeCut.EYES))));
        then(25, () -> { outside(mc, 0.5, 1.7, 1.4); photo(mc, "tunica-ojos"); });
        // En primera persona, la manga.
        then(1, () -> { inside(mc); mc.player.getInventory().selected = 8; });
        then(12, () -> photo(mc, "tunica-manga-yo"));
        then(1, () -> server(p -> {
            RobeState robe = NenCapabilityProvider.get(p).robe();
            robe.wear(false);
            robe.hide(Set.of());
            Stances.rest(p, NenCapabilityProvider.get(p));
            p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        }));
        then(25, () -> {
            if (NenCapabilityProvider.get(mc.player).robe().isWorn()) error("El cliente no se entera de que se ha quitado la túnica");
        });
    }

    /** Las cinco razas que se notan, de frente, de espaldas y en el propio brazo; y sin rastro cuando se esconden. */
    private static void races(Minecraft mc) {
        for (Race r : Race.values()) {
            if (r == Race.HUMANA) continue;
            then(1, () -> { server(p -> Races.become(p, r, HunterClan.NONE)); outside(mc, 0.9, 1.4, 1.9); });
            then(16, () -> photo(mc, "raza-" + r.id + "-delante"));
            if (r == Race.LOBO || r == Race.VAMPIRO) {
                for (int dy : new int[]{-1, 1, 0}) {
                    then(1, () -> PacketDistributor.sendToServer(new EyeRowPacket(dy)));
                    then(12, () -> {
                        if (NenCapabilityProvider.get(mc.player).race().eyeOffset() != dy) error("No llega la altura de los ojos");
                        photo(mc, "raza-" + r.id + "-ojos-" + (5 + dy));
                    });
                }
                screen(mc, "carnet-ojos-" + r.id, RaceScreen::new);
            }
            then(1, () -> outside(mc, -0.9, 1.4, -1.9));
            then(3, () -> photo(mc, "raza-" + r.id + "-detras"));
            then(1, () -> { inside(mc); mc.player.getInventory().selected = 8; });
            then(12, () -> photo(mc, "raza-" + r.id + "-yo"));
        }
        then(1, () -> server(p -> {
            Races.become(p, Race.LOBO, HunterClan.NONE);
            NenCapabilityProvider.get(p).robe().hide(EnumSet.of(RobeExtra.RACE));
        }));
        then(25, () -> outside(mc, 0.9, 1.4, 1.9));
        then(3, () -> photo(mc, "raza-escondida"));
        then(1, () -> server(p -> {
            NenCapabilityProvider.get(p).robe().hide(Set.of());
            Races.become(p, Race.HUMANA, HunterClan.NONE);
        }));
        then(1, () -> inside(mc));
        then(12, () -> { if (!NenCapabilityProvider.get(mc.player).race().is(Race.HUMANA)) error("El cliente no se entera de que ha vuelto a ser humano"); });
        gifts(mc);
    }

    /** Lo que solo hace una raza y se ve: quién le debe sangre a un vampiro, al otro lado de una pared, y la gente del agua de pie encima de ella y marcando un charco. */
    private static void gifts(Minecraft mc) {
        Vec3[] home = new Vec3[1];
        then(1, () -> server(p -> {
            home[0] = p.position();
            clearStage(p);
            Races.become(p, Race.VAMPIRO, HunterClan.NONE);
            for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-3, 0, 5), p.blockPosition().offset(3, 2, 5))) p.level().setBlockAndUpdate(at, Blocks.STONE_BRICKS.defaultBlockState());
            for (int side = -1; side <= 1; side += 2) {
                var v = Objects.requireNonNull(EntityType.VILLAGER.create(p.serverLevel()));
                v.moveTo(p.getX() + side * 1.5, p.getY(), p.getZ() + 8, 180, 0);
                v.setNoAi(true);
                p.serverLevel().addFreshEntity(v);
                if (side < 0) BloodDebt.wound(p, v); // solo ese
            }
        }));
        then(20, () -> { inside(mc); mc.player.setXRot(0); mc.player.getInventory().selected = 8; mc.options.keyShift.setDown(true); });
        then(24, () -> {
            if (NenCapabilityProvider.get(mc.player).race().debts().size() != 1) error("A la pantalla del vampiro no le llega quién le debe sangre");
            photo(mc, "raza-vampiro-deuda");
        });
        then(1, () -> { mc.options.keyShift.setDown(false); server(p -> {
            clearStage(p);
            for (var v : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, p.getBoundingBox().inflate(16))) v.discard();
            Races.become(p, Race.AGUA, HunterClan.NONE);
            for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-3, -1, -3), p.blockPosition().offset(3, -1, 3))) p.level().setBlock(at, Blocks.WATER.defaultBlockState(), 2);
        }); });
        then(25, () -> {
            double under = mc.player.getY() - home[0].y;
            if (under > -0.05 || under < -0.2 || mc.player.isInWater()) error("La gente del agua no se queda encima del agua en su pantalla: está a " + under);
            outside(mc, 2.0, 1.0, 2.6);
        });
        then(4, () -> photo(mc, "raza-agua-encima"));
        // Agachada se hunde, y con un clic mirando al agua la marca.
        then(1, () -> { inside(mc); mc.player.setXRot(55); mc.options.keyShift.setDown(true); });
        then(4, () -> mc.options.keyUse.setDown(true));
        then(2, () -> mc.options.keyUse.setDown(false));
        then(18, () -> {
            if (!mc.player.isInWater()) error("Agachada, la gente del agua no se hunde en su pantalla");
            if (NenCapabilityProvider.get(mc.player).race().puddles().size() != 1) error("Marcar un charco con el clic no llega al servidor");
            photo(mc, "raza-agua-charco");
        });
        then(1, () -> { mc.options.keyShift.setDown(false); mc.player.setXRot(0); server(p -> {
            p.connection.teleport(home[0].x, home[0].y, home[0].z, 0, 0);
            level(p);
            Races.become(p, Race.HUMANA, HunterClan.NONE);
        }); });
        then(20, () -> inside(mc));
    }

    /** Las piezas del cuerpo: las seis mesas, la pantalla de cada raza con cosas para hacerse alguna, cómo se ven puestas y los latidos. */
    private static void pieces(Minecraft mc) {
        ListTag[] had = new ListTag[1];
        then(1, () -> server(p -> {
            had[0] = p.getInventory().save(new ListTag());
            p.setGameMode(GameType.SURVIVAL); // en creativo todo se puede hacer con la mejor nota
            clearStage(p);
            for (Race r : Race.values()) p.level().setBlockAndUpdate(p.blockPosition().offset(r.ordinal() * 2 - 5, 0, 6), ModBlocks.RACE_TABLES.get(r).get().defaultBlockState());
        }));
        then(20, () -> look(mc, new Vec3(0, 2.4, 0.6), new Vec3(0, 0.5, 6)));
        then(20, () -> photo(mc, "raza-mesas"));
        for (Race r : Race.values()) {
            then(1, () -> { inside(mc); server(p -> {
                p.getInventory().clearContent();
                Races.become(p, r, HunterClan.NONE);
                RaceState state = NenCapabilityProvider.get(p).race();
                int n = 0;
                for (Piece piece : Piece.of(r)) {
                    // De cada dos se pone la primera. Con lo que lleva encima puede hacerse mejor la de la cabeza y la de las piernas.
                    if (state.worn(piece.slot) == null) state.wear(new Worn(piece, Grade.values()[1 + n++ % 4]));
                    else if (r == Race.AUTOMATA) state.keep(new Worn(piece, Grade.B));
                    if (piece.slot == Slot.CABEZA || piece.slot == Slot.PIERNAS) p.getInventory().add(Pieces.sample(piece, Grade.S));
                }
                p.getInventory().add(new ItemStack(Items.IRON_INGOT, 12));
                Races.refresh(p);
                Robes.choose(p, Appearance.GRAFTS);
            }); });
            then(20, () -> {
                int on = NenCapabilityProvider.get(mc.player).race().worn().size();
                if (on != 5) error("El cliente cree que " + r.id + " lleva " + on + " piezas y son 5");
            });
            screen(mc, "piezas-" + r.id, () -> new PieceScreen(null, r != Race.AUTOMATA).at(r == Race.AUTOMATA ? Slot.PECHO : r.ordinal() % 2 == 0 ? Slot.CABEZA : Slot.PIERNAS));
            if (r == Race.HUMANA) personalization(mc);
            then(1, () -> outside(mc, 0.9, 1.4, 1.9));
            then(6, () -> photo(mc, "raza-" + r.id + "-piezas-delante"));
            then(1, () -> outside(mc, -0.9, 1.4, -1.9));
            then(3, () -> photo(mc, "raza-" + r.id + "-piezas-detras"));
            then(1, () -> { inside(mc); mc.player.getInventory().selected = 8; });
            then(12, () -> photo(mc, "raza-" + r.id + "-piezas-yo"));
            List<Piece> options = Piece.of(r);
            then(1, () -> server(p -> {
                RaceState state = NenCapabilityProvider.get(p).race();
                for (int i = 1; i < options.size(); i += 2) state.wear(new Worn(options.get(i), Grade.S));
                Races.refresh(p);
            }));
            then(15, () -> {
                RaceState state = NenCapabilityProvider.get(mc.player).race();
                for (int i = 1; i < options.size(); i += 2) {
                    Piece part = options.get(i);
                    if (state.worn(part.slot) == null || state.worn(part.slot).piece() != part) error("No llega " + part.id);
                }
                outside(mc, -.9, 1.4, 1.9);
            });
            then(5, () -> photo(mc, "raza-" + r.id + "-piezas-dos"));
            then(1, () -> outside(mc, .9, 1.4, -1.9));
            then(3, () -> photo(mc, "raza-" + r.id + "-piezas-dos-detras"));
            then(1, () -> inside(mc));
            then(12, () -> photo(mc, "raza-" + r.id + "-piezas-dos-yo"));
        }
        // Dos aldeanos detrás de una pared, uno herido: solo del herido se nota el corazón.
        then(1, () -> server(p -> {
            clearStage(p);
            Races.become(p, Race.VAMPIRO, HunterClan.NONE);
            NenCapabilityProvider.get(p).race().wear(new Worn(Piece.LATIDO_AJENO, Grade.SS));
            Races.refresh(p);
            for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-3, 0, 5), p.blockPosition().offset(3, 2, 5))) p.level().setBlockAndUpdate(at, Blocks.STONE_BRICKS.defaultBlockState());
            for (int side = -1; side <= 1; side += 2) {
                var v = EntityType.VILLAGER.create(p.serverLevel());
                v.moveTo(p.getX() + side * 1.5, p.getY(), p.getZ() + 7, 180, 0);
                v.setNoAi(true);
                if (side < 0) v.setHealth(4);
                p.serverLevel().addFreshEntity(v);
            }
        }));
        then(20, () -> look(mc, new Vec3(0, 1.9, 0.6), new Vec3(0, 1.1, 6)));
        then(12, () -> photo(mc, "raza-latido"));
        then(1, () -> server(p -> {
            clearStage(p);
            for (var v : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, p.getBoundingBox().inflate(16))) v.discard();
            Races.become(p, Race.HUMANA, HunterClan.NONE);
            p.getInventory().load(had[0]);
            p.setGameMode(GameType.CREATIVE);
        }));
        then(1, () -> { inside(mc); mc.player.getInventory().selected = 0; });
        then(12, () -> { if (!NenCapabilityProvider.get(mc.player).race().worn().isEmpty()) error("Al volver a ser humano se queda las piezas de otra raza"); });
    }

    /** La gente de La Caldera de cerca, y la Prensa: sin nada, con qué prensar, a media prensada y sin más veces por hoy. */
    private static void caldera(Minecraft mc) {
        ListTag[] had = new ListTag[1];
        then(1, () -> server(p -> {
            had[0] = p.getInventory().save(new ListTag());
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            clearStage(p);
        }));
        // Todos los de la encendida, cada uno con la cara que lleva allí: ocho por fila, y cada fila un escalón más arriba que la de delante.
        then(1, () -> server(p -> {
            List<SiteDrawing.Person> plan = SiteDrawing.of(Calderas.Kind.LIT.site(), 0, 0).people.stream().filter(who -> who.name().isEmpty() && Folk.byId(who.who()) != null).toList();
            for (int i = 0; i < plan.size(); i++) {
                BlockPos at = p.blockPosition().offset(4 - i % 8, i / 8, 4 + i / 8 * 2);
                if (i >= 8) p.level().setBlockAndUpdate(at.below(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                WorldNpcEntity one = Towns.place(p.serverLevel(), Folk.byId(plan.get(i).who()), at, 180, Folk.face(plan, i));
                one.setNoAi(true);
            }
        }));
        then(20, () -> look(mc, new Vec3(0, 3.2, -1.2), new Vec3(0, 1.5, 5)));
        then(12, () -> photo(mc, "caldera-gente"));
        then(1, () -> server(p -> {
            clearStage(p);
            for (var e : p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(16))) e.discard();
            p.level().setBlockAndUpdate(p.blockPosition().offset(0, 0, 3), ModBlocks.CALDERA_PRESS.get().defaultBlockState());
        }));
        screen(mc, "prensa-vacia", () -> new PressScreen(new OpenPressPacket(5, 2, 16, false)));
        then(1, () -> { inside(mc); server(Press::stock); });
        then(12, () -> server(Press::open));
        then(14, () -> { if (!(mc.screen instanceof PressScreen)) error("La Prensa no se abre"); });
        then(1, () -> photo(mc, "gui-prensa"));
        then(1, () -> PacketDistributor.sendToServer(new PressActionPacket(Press.piles(mc.player).getFirst().id())));
        then(9, () -> photo(mc, "gui-prensa-golpe"));
        then(20, () -> server(p -> { p.getInventory().add(HuntPartItem.create(PartKind.FANG, "minecraft:wolf", Grade.A, 64)); while (Press.press(p, Press.piles(p).getFirst().id()) || Press.coal(p)) { } Press.open(p); }));
        then(16, () -> photo(mc, "gui-prensa-cansada"));
        then(1, () -> mc.setScreen(null));
        screen(mc, "tienda-caldera", () -> new ShopScreen("caldera"));
        then(1, () -> server(p -> {
            clearStage(p);
            for (var e : p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(16))) e.discard();
            p.getInventory().load(had[0]);
            p.setGameMode(GameType.CREATIVE);
        }));
        then(1, () -> { inside(mc); mc.player.getInventory().selected = 0; });
    }

    /** El mismo personaje con armadura, piezas y túnica disponibles. Cambia solo lo visible. */
    private static void personalization(Minecraft mc) {
        then(1, () -> server(p -> {
            // Una pantalla anterior puede dejar abierto otro contenedor en el servidor.
            // El inventario del jugador es el que sincroniza las cuatro ranuras de armadura.
            if (p.containerMenu != p.inventoryMenu) p.closeContainer();
            RobeState robe = NenCapabilityProvider.get(p).robe();
            dress(robe, painted(RobeCut.FACE));
            robe.hide(Set.of());
            p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
            p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            p.inventoryMenu.broadcastFullState();
            Robes.choose(p, Appearance.GRAFTS);
        }));
        for (Appearance mode : List.of(Appearance.ARMOR, Appearance.ROBE, Appearance.GRAFTS)) {
            then(12, () -> PacketDistributor.sendToServer(new AppearancePacket(mode)));
            then(15, () -> {
                var cap = NenCapabilityProvider.get(mc.player);
                if (RobeLooks.appearance(mc.player) != mode) error("No llega el modo " + mode);
                if ((RobeLooks.worn(mc.player) != null) != (mode == Appearance.ROBE)) error("Túnica incorrecta en " + mode);
                if (cap.race().worn().size() != 5) error("Faltan piezas en " + mode);
                if (!mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE)) error("No llega el peto en " + mode);
                server(p -> {
                    if (!p.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE)) error("El servidor perdió el peto en " + mode);
                });
            });
            String id = "personalizacion-" + mode.name().toLowerCase(java.util.Locale.ROOT);
            screen(mc, id, () -> new HunterCardScreen().at(4));
            then(1, () -> outside(mc, .9, 1.4, 1.9));
            then(6, () -> photo(mc, id));
            then(1, () -> { inside(mc); mc.player.getInventory().selected = 8; });
            then(12, () -> photo(mc, id + "-yo"));
        }
        then(1, () -> {
            new HunterCardScreen().at(0);
            server(p -> {
                for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET))
                    p.setItemSlot(slot, ItemStack.EMPTY);
                p.inventoryMenu.broadcastFullState();
            });
        });
    }

    /** «¿De dónde vengo?»: la visión en cuatro momentos, la marca a medio salir y entera, la hoja con lo escrito y con lo que no, y lo que sale en Misiones. */
    private static void origin(Minecraft mc) {
        String home = Hollow.HUMANA.id();
        float[] moments = {1.4F, 3, 6.6F, 10.5F}; // despertar, la plaza, quien se vuelve y la voz
        for (int i = 0; i < moments.length; i++) {
            float at = moments[i];
            screen(mc, "origen-vision-" + i, () -> new TaleVisionScreen(home, at));
        }
        screen(mc, "origen-marca-saliendo", () -> new TaleMarkScreen(home, 1.4F));
        screen(mc, "origen-marca", () -> new TaleMarkScreen(home, 4));
        screen(mc, "origen-hoja", () -> new TalePageScreen(home, false));
        screen(mc, "origen-hoja-gyo", () -> new TalePageScreen(home, true));
        for (Beat b : List.of(Beat.MARK, Beat.PAGE, Beat.TRAIL, Beat.DOOR, Beat.STONE, Beat.CHIEF)) {
            then(1, () -> server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.innate().setRebirths(1);
                cap.setHunterRank(HunterRank.STAR_1);
                CompoundTag all = new CompoundTag(), mine = new CompoundTag(), tale = new CompoundTag();
                tale.putString("beat", b.id());
                mine.put("tale", tale);
                mine.putInt("wins", b == Beat.CHIEF ? Round.values().length : 0);
                all.put(home, mine);
                cap.village().load(all);
                NenCapabilityProvider.sync(p);
                Races.share(p); // por dónde va con los suyos viaja con la raza
            }));
            then(12, () -> { if (!NenCapabilityProvider.get(mc.player).village().tale(Hollow.HUMANA).is(b)) error("El cliente no se entera de que la misión va por " + b); });
            screen(mc, "origen-mision-" + b.id(), () -> phone().missions(b == Beat.CHIEF ? MissionLog.Kind.PEOPLE : MissionLog.Kind.ORIGIN));
        }
        then(1, () -> server(p -> {
            p.getInventory().add(new ItemStack(ModItems.RAVEN_FEATHER.get()));
            p.getInventory().add(new ItemStack(ModItems.RAVEN_MEDALLION.get()));
            p.inventoryMenu.broadcastChanges();
            NenCapabilityProvider.get(p).innate().setRebirths(0);
        }));
    }

    /** Los seis Hatsus de nacimiento: su pestaña, dormido y despierto, la barra con lo que cuesta cada uno, y los seis en marcha. Y el de la aldea, sin aprender y aprendido. */
    private static void births(Minecraft mc) {
        List<String> had = new ArrayList<>();
        then(1, () -> server(p -> {
            clearStage(p);
            p.setGameMode(GameType.SURVIVAL);
            INenCapability cap = NenCapabilityProvider.get(p);
            had.addAll(cap.getEquippedHatsus());
            cap.setHunterXP(NenProgression.xpForLevel(12));
            NenProgression.recalculate(cap);
            Races.become(p, Race.LOBO, HunterClan.NONE);
            NenCapabilityProvider.sync(p);
        }));
        then(20, () -> { if (NenCapabilityProvider.get(mc.player).race().isAwake()) error("Un Hatsu de nacimiento se despierta a nivel 12"); });
        screen(mc, "nacimiento-dormido", () -> new BirthScreen(null));
        screen(mc, "aldea-sin-aprender", () -> new BirthScreen(null, true));
        for (Race r : Race.values()) {
            String id = Births.of(r).id();
            then(1, () -> { inside(mc); server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.setHunterXP(NenProgression.xpForLevel(60));
                NenProgression.recalculate(cap);
                cap.setCurrentAura(cap.getMaxAura());
                p.removeAllEffects();
                p.setHealth(p.getMaxHealth());
                p.getFoodData().setFoodLevel(20);
                Races.become(p, r, HunterClan.NONE);
                cap.setEquippedHatsus(List.of("", "nen_ball", "", "", "", "", "", ""));
                NenCapabilityProvider.sync(p);
                // Gente de las familias y no monstruos: el mundo de las fotos está en pacífico.
                for (int side = -1; side <= 1; side++) npc(p, ModWorldNpcs.MATON.get(), side * 1.8, 4 - Math.abs(side) * 0.7, 180, AbstractNenNpc.Posture.NONE);
                p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(8)).forEach(foe -> {
                    foe.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
                    foe.setHealth(500); // heridos, para el Control de sangre
                });
            }); });
            then(45, () -> {
                INenCapability cap = NenCapabilityProvider.get(mc.player);
                if (!cap.race().isAwake() || !cap.hasLearnedHatsu(id) || !cap.getEquippedHatsus().contains(id)) error("El cliente no se entera de que se ha despertado " + id);
                if (mc.level.getEntitiesOfClass(WorldNpcEntity.class, mc.player.getBoundingBox().inflate(8)).size() < 3) error("No hay a quién lanzarle " + id);
                mc.getToasts().clear();
                ClientSpeech.clear(); // el aviso de que se ha despertado taparía la foto
                mc.player.setYRot(0);
                mc.player.setXRot(6);
                NenCombatBar.setActive(true);
            });
            then(6, () -> photo(mc, "nacimiento-" + id + "-barra"));
            boolean held = Births.of(r).castMode() == HatsuCastMode.CHANNELED;
            then(1, () -> PacketDistributor.sendToServer(held ? new StartCastPacket(id) : new ActivateHatsuPacket(id)));
            then(held ? 50 : r == Race.CANIBAL ? 24 : 5, () -> photo(mc, "nacimiento-" + id + "-yo"));
            if (r == Race.VAMPIRO) {
                then(6, () -> PacketDistributor.sendToServer(new ActivateHatsuPacket(id)));
                then(3, () -> photo(mc, "nacimiento-" + id + "-lanza"));
            }
            if (r == Race.CANIBAL) {
                then(1, () -> outside(mc, 1.7, 1.9, 3.0));
                for (int i = 0; i < 3; i++) {
                    int n = i;
                    then(6, () -> photo(mc, "nacimiento-" + id + "-delante-" + n));
                }
                then(1, () -> outside(mc, -1.9, 2.0, -2.6));
                for (int i = 0; i < 3; i++) {
                    int n = i;
                    then(6, () -> photo(mc, "nacimiento-" + id + "-detras-" + n));
                }
                then(1, () -> { if (NenCapabilityProvider.get(mc.player).race().limbsLeft(mc.level.getGameTime()) <= 0) error("El cliente no ve los mollogones"); });
            }
            if (held) then(1, () -> PacketDistributor.sendToServer(new StopCastPacket()));
            then(20, () -> {
                NenCombatBar.setActive(false);
                inside(mc);
                server(p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(24)).forEach(net.minecraft.world.entity.Entity::discard));
            });
            screen(mc, "nacimiento-" + id, () -> new BirthScreen(null));
            if (r == Race.VAMPIRO) {
                then(1, () -> server(p -> NenCapabilityProvider.get(p).race().setBlood(0)));
                then(5, () -> {});
                screen(mc, "nacimiento-" + id + "-sin-viales", () -> new BirthScreen(null));
            }
            String learned = Births.villageOf(r).id();
            then(1, () -> server(Births::teach));
            then(12, () -> {
                INenCapability cap = NenCapabilityProvider.get(mc.player);
                if (!cap.race().isTaught() || !cap.getEquippedHatsus().contains(learned)) error("El cliente no se entera de que le han enseñado " + learned);
                mc.getToasts().clear();
                ClientSpeech.clear();
            });
            screen(mc, "aldea-" + learned, () -> new BirthScreen(null, true));
        }
        screen(mc, "guia-nacimiento", () -> new NenGuideScreen(NenType.ENHANCER).page("mollogones"));
        screen(mc, "guia-aldea", () -> new NenGuideScreen(NenType.ENHANCER).page("dentellada"));
        screen(mc, "equipar-nacimiento", HatsuLoadoutScreen::new);
        // Los suyos: de una raza sin aldea todavía, de la humana sin encontrarla, y a mitad del torneo.
        screen(mc, "gente-otra-raza", () -> new PeopleScreen(null));
        then(1, () -> server(p -> Races.become(p, Race.HUMANA, HunterClan.NONE)));
        then(12, () -> mc.getToasts().clear());
        screen(mc, "gente-sin-encontrar", () -> new PeopleScreen(null));
        then(1, () -> server(p -> {
            VillageState mine = NenCapabilityProvider.get(p).village();
            mine.find(Hollow.HUMANA);
            mine.set(Hollow.HUMANA, Round.TWINS.ordinal());
            Races.share(p);
        }));
        then(12, () -> { if (NenCapabilityProvider.get(mc.player).village().wins(Hollow.HUMANA) != Round.TWINS.ordinal()) error("El cliente no se entera de cómo lleva el torneo"); });
        screen(mc, "gente-torneo", () -> new PeopleScreen(null));
        cannibals(mc);
        origin(mc);
        then(1, () -> server(p -> {
            NenCapabilityProvider.get(p).village().load(new CompoundTag());
            Races.become(p, Race.HUMANA, HunterClan.NONE);
            NenCapabilityProvider.get(p).setEquippedHatsus(had);
            NenCapabilityProvider.sync(p);
            p.setHealth(p.getMaxHealth());
            p.setGameMode(GameType.CREATIVE);
        }));
        then(12, () -> {
            INenCapability cap = NenCapabilityProvider.get(mc.player);
            if (cap.hasLearnedHatsu("mollogones") || cap.hasLearnedHatsu("dentellada")) error("Al cambiar de raza se quedan los Hatsus de la otra");
        });
    }

    /**
     * La novena ranura de la barra y la pantalla de las cuatro con cada tipo, lo que se ve mientras recarga y lo que se ve cuando faltan. Y el Ojo suelto, que tiene
     * que devolver la cámara.
     */
    private static void maus(Minecraft mc) {
        CompoundTag had = new CompoundTag();
        List<NenType> types = Arrays.stream(NenType.values()).filter(t -> t != NenType.UNKNOWN).toList();
        then(1, () -> { inside(mc); server(p -> {
            clearStage(p);
            had.merge(((NenCapability) NenCapabilityProvider.get(p)).serializeNBT(p.registryAccess()));
        }); });
        for (NenType type : types) {
            String name = type.name().toLowerCase(Locale.ROOT);
            MauTechnique next = MauRegistry.of(type).get(1 + types.indexOf(type) % 3);
            then(1, () -> server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.setNenType(type);
                cap.getUnlockedMaus().clear();
                // Del primero le falta una: la barra enseña también la que no tiene.
                MauRegistry.of(type).stream().filter(m -> type != types.getFirst() || m != MauUnlocks.fromTable(type)).forEach(m -> cap.unlockMau(m.id()));
                MauUnlocks.choose(cap, MauRegistry.first(type));
                cap.setEquippedHatsus(List.of("nen_ball", "", "", "", "", "", "", ""));
                cap.getHatsuCooldowns().clear();
                NenProgression.recalculate(cap);
                cap.setCurrentAura(cap.getMaxAura());
                NenCapabilityProvider.sync(p);
            }));
            then(12, () -> {
                INenCapability cap = NenCapabilityProvider.get(mc.player);
                if (MauUnlocks.chosen(cap) != MauRegistry.first(type)) error("El cliente no se entera de las Maus de " + name);
                mc.getToasts().clear();
                ClientSpeech.clear();
                mc.player.setYRot(0);
                mc.player.setXRot(6);
                NenCombatBar.setActive(true);
                MauWheel.choose(cap, next); // como girar la rueda: sale su nombre
            });
            then(8, () -> {
                photo(mc, "mau-" + name + "-barra");
                server(p -> { if (MauUnlocks.chosen(NenCapabilityProvider.get(p)) != next) error("El servidor no se entera de que se ha elegido " + next.id()); });
            });
            if (type == types.getFirst()) {
                then(1, () -> MauWheel.fire(NenCapabilityProvider.get(mc.player)));
                then(40, () -> {
                    if (MauInput.isReady()) error("Lanzada una Mau, el cliente no ve la recarga");
                    photo(mc, "mau-recarga");
                });
            }
            then(1, () -> NenCombatBar.setActive(false));
            screen(mc, "mau-" + name, MauSelectScreen::new);
        }
        nine(mc);
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setNenType(NenType.SPECIALIST);
            MauRegistry.of(NenType.SPECIALIST).forEach(m -> cap.unlockMau(m.id()));
            cap.getHatsuCooldowns().clear();
            NenCapabilityProvider.sync(p);
        }));
        then(12, () -> {
            inside(mc);
            mc.player.setXRot(-8);
            PacketDistributor.sendToServer(new ActivateMauPacket("loose_eye", false));
        });
        then(16, () -> {
            if (!EyeCamera.isOut() || mc.getCameraEntity() == mc.player) error("El Ojo suelto no se lleva la cámara");
            photo(mc, "mau-ojo");
        });
        then(1, () -> PacketDistributor.sendToServer(new ActivateMauPacket("loose_eye", false)));
        then(12, () -> { if (EyeCamera.isOut() || mc.getCameraEntity() != mc.player) error("El Ojo suelto no devuelve la cámara"); });
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            ((NenCapability) cap).deserializeNBT(p.registryAccess(), had);
            NenProgression.recalculate(cap);
            NenCapabilityProvider.sync(p);
        }));
        then(12, () -> {
            inside(mc);
            mc.player.setXRot(0);
        });
    }

    /** La barra de un autómata: nueve Hatsus y la Mau más pequeña, con su gesto, que es lo único que la lanza. Y cómo se ve con el gesto apagado. */
    private static void nine(Minecraft mc) {
        List<String> nine = List.of("jajanken_rock", "aura_burst", "big_bang_impact", "lightning_palm", "nen_ball", "star_rain", "frost_nova", "chain_lightning", "blink_step");
        MauTechnique first = MauRegistry.first(NenType.ENHANCER), other = MauRegistry.of(NenType.ENHANCER).get(1);
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setNenType(NenType.ENHANCER);
            MauRegistry.of(NenType.ENHANCER).forEach(m -> cap.unlockMau(m.id()));
            MauUnlocks.choose(cap, first);
            QuickUse.MAU.set(cap, false);
            Races.become(p, Race.AUTOMATA, HunterClan.NONE);
            cap.setEquippedHatsus(nine);
            cap.getHatsuCooldowns().clear();
            NenProgression.recalculate(cap);
            cap.setCurrentAura(cap.getMaxAura());
            NenCapabilityProvider.sync(p);
        }));
        then(12, () -> {
            INenCapability cap = NenCapabilityProvider.get(mc.player);
            if (!cap.getEquippedHatsus().equals(nine)) error("En la pantalla de un autómata no hay nueve Hatsus: " + cap.getEquippedHatsus());
            mc.getToasts().clear();
            ClientSpeech.clear();
            mc.player.setYRot(0);
            mc.player.setXRot(6);
            mc.player.getInventory().selected = 8;
            NenCombatBar.setActive(true);
            MauWheel.choose(cap, other); // como girar la rueda: sale su nombre
        });
        then(8, () -> {
            photo(mc, "raza-automata-barra");
            MauWheel.choose(NenCapabilityProvider.get(mc.player), first);
            mc.options.keyShift.setDown(true);
        });
        then(6, () -> mc.options.keyUse.setDown(true));
        then(2, () -> mc.options.keyUse.setDown(false));
        then(20, () -> {
            mc.options.keyShift.setDown(false);
            if (MauInput.isReady()) error("A un autómata no le sale la Mau con el gesto y la barra abierta");
            photo(mc, "raza-automata-gesto");
            server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.getHatsuCooldowns().clear();
                QuickUse.MAU.set(cap, true);
                NenCapabilityProvider.sync(p);
            });
        });
        then(25, () -> photo(mc, "raza-automata-gesto-apagado"));
        then(1, () -> server(p -> {
            QuickUse.MAU.set(NenCapabilityProvider.get(p), false);
            NenCapabilityProvider.sync(p);
        }));
        then(12, () -> NenCombatBar.setActive(false));
        screen(mc, "hatsus-automata", HatsuLoadoutScreen::new);
        screen(mc, "mau-automata", MauSelectScreen::new);
        screen(mc, "guia-automata", () -> new NenGuideScreen(NenType.ENHANCER).page("mau_shu"));
        then(1, () -> server(p -> Races.become(p, Race.HUMANA, HunterClan.NONE)));
        then(12, () -> { if (NenCapabilityProvider.get(mc.player).getEquippedHatsus().size() != Loadout.USUAL) error("Quien deja de ser un autómata sigue viendo nueve ranuras"); });
    }

    /** Los dos caníbales de cerca, y la más larga de sus frases, a medias y entera: tiene que caber en el cuadro. */
    private static void cannibals(Minecraft mc) {
        then(1, () -> { inside(mc); server(p -> {
            clearStage(p);
            p.setYRot(0); // salen delante de donde mira
            if (!Passers.call(p, Race.CANIBAL)) error("No hay caníbales que enseñar");
        }); });
        then(20, () -> look(mc, new Vec3(0, 1.75, 0.4), new Vec3(0, 1.0, 3.5)));
        then(12, () -> photo(mc, "gente-canibales"));
        then(1, () -> { inside(mc); ClientSpeech.clear(); server(p -> Sayings.tell(p, Cast.BOCA_VECINA, Saying.ANGEL)); });
        then(62, () -> photo(mc, "gente-canibal-habla"));
        then(110, () -> photo(mc, "gente-canibal-habla-fin"));
        then(1, () -> { ClientSpeech.clear(); server(Passers::forget); });
    }

    /** La forma de cada raza: el botón del menú, los segundos de cambiar, las cuatro de viaje por delante, por detrás y desde los ojos, y la barra de las de pelea. */
    private static void forms(Minecraft mc) {
        Vec3[] home = new Vec3[1];
        then(1, () -> server(p -> {
            clearStage(p);
            level(p);
            home[0] = p.position();
            p.setGameMode(GameType.SURVIVAL); // en creativo se vuela de otra manera
            Races.become(p, Race.LOBO, HunterClan.NONE);
            Forms.grant(p, Form.LOBO);
        }));
        then(20, () -> {
            if (ClientForm.offered() != Form.LOBO) error("El cliente no se entera de que tiene una forma");
            mc.getToasts().clear();
            ClientSpeech.clear();
        });
        screen(mc, "evolucion", HatsuLoadoutScreen::new);
        then(1, () -> { inside(mc); FormInput.button(); });
        then(60, () -> photo(mc, "forma-cambiando"));
        then(75, () -> { if (ClientForm.worn() != Form.LOBO) error("El botón no transforma"); });
        for (Form form : Form.values()) {
            if (!form.travels) continue;
            boolean swims = form == Form.ORCA;
            double far = form.flies() ? 1.0 : 2.1;
            then(1, () -> server(p -> {
                p.teleportTo(home[0].x, home[0].y, home[0].z);
                if (swims) pool(p, home[0], true);
                Races.become(p, form.race, HunterClan.NONE);
                Forms.become(p, form);
            }));
            then(20, () -> { if (ClientForm.worn() != form) error("El cliente no se entera de que es " + form.id); });
            // Yendo hacia un lado: se le empuja a mano, que con otra cámara puesta el juego no hace caso a las teclas.
            for (int k = 0; k < (swims ? 3 : 10); k++) {
                then(0, () -> {
                    mc.player.setYRot(90);
                    mc.player.setDeltaMovement(-0.3, form.flies() ? 0.3 : swims ? 0 : mc.player.getDeltaMovement().y, 0);
                    Vec3 at = mc.player.position();
                    view(mc, at.add(-0.9 * far, swims ? 4.4 : 1.0 * far, 1.9 * far), at.add(0, form.size().height() / 2, 0));
                });
            }
            then(0, () -> photo(mc, "forma-" + form.id + "-delante"));
            then(1, () -> {
                Vec3 at = mc.player.position();
                view(mc, at.add(1.3 * far, swims ? 4.4 : 0.9 * far, -1.7 * far), at.add(0, form.size().height() / 2, 0));
            });
            then(2, () -> photo(mc, "forma-" + form.id + "-detras"));
            then(1, () -> {
                inside(mc);
                mc.player.setYRot(0);
                mc.player.setXRot(form == Form.CUERVO ? 25 : 5);
                if (form == Form.CUERVO) PacketDistributor.sendToServer(new FormActionPacket(Forms.USE, true)); // la señal, en el suelo
                if (form == Form.MURCIELAGO) server(p -> npc(p, ModWorldNpcs.MATON.get(), 1.5, 6, 180, AbstractNenNpc.Posture.NONE)); // a quien le llega el eco
            });
            then(form == Form.MURCIELAGO ? 70 : 20, () -> photo(mc, "forma-" + form.id + "-yo"));
            if (form == Form.ORCA) { // la que más tiene que contar: quien habla se sube para no taparlo
                then(1, () -> server(p -> Speech.tell(p, "§a[Gon] §f¡Qué grande eres! ¿Puedo subirme? Iré agarrado a la aleta.")));
                then(22, () -> photo(mc, "forma-orca-llamada"));
                then(1, ClientSpeech::clear);
            }
            // Quieto: posado, flotando o, el lobo, oliendo el suelo.
            then(1, () -> {
                mc.player.setYRot(20);
                mc.player.setXRot(0);
                mc.player.input.shiftKeyDown = form == Form.LOBO;
            });
            then(45, () -> { // ya posado: el cuervo viene de arriba
                Vec3 at = mc.player.position();
                view(mc, at.add(-1.0 * far, swims ? 4.4 : 0.9 * far, 1.8 * far), at.add(0, form.size().height() / 2, 0));
            });
            then(5, () -> {
                photo(mc, "forma-" + form.id + "-quieto");
                mc.player.input.shiftKeyDown = false;
            });
            then(1, () -> server(p -> {
                Forms.leave(p, null);
                if (swims) pool(p, home[0], false);
                p.removeAllEffects();
                clear(p);
            }));
        }
        fighters(mc, home);
        for (Form form : List.of(Form.ARMAZON, Form.RAMPAGE)) {
            then(1, () -> server(p -> {
                p.teleportTo(home[0].x, home[0].y, home[0].z);
                Races.become(p, form.race, HunterClan.NONE);
                Forms.become(p, form);
            }));
            then(20, () -> { mc.player.setXRot(0); PacketDistributor.sendToServer(new FormActionPacket(form == Form.ARMAZON ? 0 : 2, true)); });
            then(20, () -> { if (form == Form.ARMAZON) PacketDistributor.sendToServer(new FormActionPacket(2, true)); });
            then(25, () -> photo(mc, "forma-" + form.id + "-barra"));
        }
        then(1, () -> server(p -> {
            Forms.leave(p, null);
            Forms.revoke(p, Form.LOBO);
            Forms.rested(p);
            Races.become(p, Race.HUMANA, HunterClan.NONE);
            NenCapabilityProvider.sync(p);
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            p.getFoodData().setFoodLevel(20);
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(home[0].x, home[0].y, home[0].z);
        }));
        then(20, () -> { if (ClientForm.isWorn()) error("El cliente sigue con otra forma"); });
    }

    /** Las letras de Nen: la pantalla eligiendo, a medias, acabada y copiando; los objetos en la mochila; un talismán que salta; y una trampa escondida, con Gyo. */
    private static void letters(Minecraft mc) {
        List<String> had = new ArrayList<>();
        then(1, () -> server(p -> {
            clearStage(p);
            level(p);
            nobody(p);
            p.setGameMode(GameType.SURVIVAL);
            INenCapability cap = NenCapabilityProvider.get(p);
            had.addAll(cap.getLearnedHatsu());
            Map.of(Glyph.BURST, 97, Glyph.SLOW, 82, Glyph.STORE, 74, Glyph.ART, 88).forEach(cap.letters()::record);
            for (String id : List.of("nen_ball", "big_bang_impact", "rose_bomb", "frost_nova", "chain_lightning", "smoky_jail", "star_rain", "nen_roar")) cap.learnHatsu(id);
            cap.getHatsuCooldowns().clear();
            cap.setCurrentAura(cap.getMaxAura());
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NEN_BRUSH.get()));
            p.getInventory().add(new ItemStack(Items.PAPER, 24));
            Letters.samples().forEach(p.getInventory()::add);
            p.getInventory().add(new com.myhunterxh.letter.Ink(Glyph.CUT, 91, 3).write(new ItemStack(Items.DIAMOND_SWORD)));
            NenCapabilityProvider.sync(p);
        }));
        then(20, () -> { if (!NenCapabilityProvider.get(mc.player).letters().knows(Glyph.STORE)) error("El cliente no se entera de las letras que sabe"); });
        OpenLetterPacket ground = new OpenLetterPacket(true, false);
        screen(mc, "letras", () -> new LetterScreen(ground).at(Glyph.BURST, ""));
        screen(mc, "letras-a-medias", () -> new LetterScreen(ground).at(Glyph.CUT, "").traced(0.62, 3));
        screen(mc, "letras-acabada", () -> new LetterScreen(ground).at(Glyph.CUT, "").traced(1, 2).ended(new LetterResultPacket(Glyph.CUT.id, 91, 91, true, true, true, "")));
        screen(mc, "letras-mal", () -> new LetterScreen(ground).at(Glyph.MARK, "").traced(1, 9).ended(new LetterResultPacket(Glyph.MARK.id, 47, 0, false, false, false, "")));
        screen(mc, "letras-copiando", () -> new LetterScreen(ground).at(Glyph.STORE, "").copying(0.6F));
        screen(mc, "letras-tecnica", () -> new LetterScreen(ground).at(Glyph.ART, "nen_ball"));
        then(1, () -> { inside(mc); mc.setScreen(new InventoryScreen(mc.player)); });
        then(15, () -> photo(mc, "gui-letras-mochila"));
        // Un arma con su talismán: la letra, delante de a quien le ha dado.
        then(1, () -> {
            mc.setScreen(null);
            server(p -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, new com.myhunterxh.letter.Ink(Glyph.CUT, 91, 2).write(new ItemStack(Items.DIAMOND_SWORD)));
                npc(p, ModWorldNpcs.MATON.get(), 0, 3, 180, AbstractNenNpc.Posture.NONE);
            });
            mc.player.setYRot(0);
            mc.player.setXRot(8);
        });
        then(20, () -> server(p -> p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(8)).forEach(foe -> LetterStrike.blow(p, Glyph.CUT, 91, foe))));
        then(4, () -> photo(mc, "letras-talisman"));
        // Una trampa escondida con In, tal como la ve quien lleva Gyo.
        then(1, () -> server(p -> {
            nobody(p);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NEN_BRUSH.get()));
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setCurrentAura(cap.getMaxAura());
            cap.setGyoCooldownTicks(0);
            cap.setGyoActiveTicks(600);
            NenCapabilityProvider.sync(p);
            BlockPos at = BlockPos.containing(p.position().add(0, 0.1, 3));
            if (!Letters.write(p, Glyph.SLOW, Glyph.Surface.GROUND, "", 90, true, at, true).written()) error("No se puede escribir la trampa");
        }));
        then(1, () -> mc.player.setXRot(32));
        then(40, () -> photo(mc, "letras-trampa-gyo"));
        then(1, () -> view(mc, mc.player.position().add(0, 3.4, 1.0), mc.player.position().add(0, 0, 3.1)));
        then(20, () -> photo(mc, "letras-trampa"));
        then(1, () -> {
            inside(mc);
            mc.player.setXRot(0);
            server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                Letters.demo(p, "olvidar");
                cap.getLearnedHatsu().retainAll(had);
                cap.setGyoActiveTicks(0);
                cap.getHatsuCooldowns().clear();
                NenCapabilityProvider.sync(p);
                p.getInventory().clearContent();
                p.setGameMode(GameType.CREATIVE);
            });
        });
        then(20, () -> { });
    }

    /** El Armazón y Rampage desde fuera, con cada ataque en el momento de dar. */
    private static void fighters(Minecraft mc, Vec3[] home) {
        fighter(mc, home, Form.ARMAZON);
        skill(mc, Forms.STRIKE, 5, "armazon-pega", 20);
        skill(mc, Armazon.FIST, 12, "armazon-puno", 40);
        skill(mc, Armazon.SHUT, 14, "armazon-cerrado", 20);
        skill(mc, Armazon.CHEST, 22, "armazon-pecho", 30);
        skill(mc, Armazon.LEAP, 14, "armazon-salta", 50);
        fighter(mc, home, Form.RAMPAGE);
        skill(mc, Forms.STRIKE, 5, "rampage-zarpas", 20);
        skill(mc, Rampage.FAN, 9, "rampage-abanico", 30);
        then(1, () -> server(p -> npc(p, ModWorldNpcs.MATON.get(), 0, 3.5, 180, AbstractNenNpc.Posture.NONE)));
        then(10, () -> { });
        skill(mc, Rampage.GRAB, 14, "rampage-agarra", 30);
        then(1, () -> server(ClientCheck::clear));
    }

    private static void fighter(Minecraft mc, Vec3[] home, Form form) {
        then(1, () -> { inside(mc); server(p -> {
            p.teleportTo(home[0].x, home[0].y, home[0].z);
            Races.become(p, form.race, HunterClan.NONE);
            Forms.become(p, form);
        }); });
        then(20, () -> aside(mc));
        then(20, () -> photo(mc, "forma-" + form.id + "-quieto"));
    }

    /** Lo pulsa, le hace la foto a los {@code at} ticks y espera a que acabe. */
    private static void skill(Minecraft mc, int what, int at, String name, int after) {
        then(1, () -> {
            aside(mc);
            PacketDistributor.sendToServer(new FormActionPacket(what, true));
        });
        then(at, () -> {
            aside(mc);
            photo(mc, "forma-" + name);
        });
        then(4, () -> PacketDistributor.sendToServer(new FormActionPacket(what, false)));
        then(after, () -> { });
    }

    /** De lado y un poco por delante, mirando hacia el sur: se ve lo que hace y hasta dónde llega. */
    private static void aside(Minecraft mc) {
        mc.player.setYRot(0);
        mc.player.setXRot(0);
        Vec3 at = mc.player.position();
        view(mc, at.add(-5.5, 2.6, 5.5), at.add(0, 1.3, 1.5));
    }

    /** Una pecera alrededor de ese sitio, o fuera. Solo ocupa el aire que hubiera. */
    private static void pool(ServerPlayer p, Vec3 middle, boolean on) {
        int far = 5;
        BlockPos center = BlockPos.containing(middle);
        for (BlockPos at : BlockPos.betweenClosed(center.offset(-far, 0, -far), center.offset(far, 2, far))) {
            BlockState was = p.level().getBlockState(at);
            boolean edge = Math.abs(at.getX() - center.getX()) == far || Math.abs(at.getZ() - center.getZ()) == far;
            if (on ? was.isAir() : was.is(Blocks.GLASS) || was.is(Blocks.WATER)) p.level().setBlock(at.immutable(), (on ? edge ? Blocks.GLASS : Blocks.WATER : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Deja libre el sitio de delante. */
    private static void clearStage(ServerPlayer p) {
        for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-6, 0, 3), p.blockPosition().offset(6, 4, 9))) p.level().removeBlock(at, false);
    }

    /** El suelo liso otra vez: lo que han cavado las técnicas de antes, relleno, y sin el agua que se haya colado. */
    private static void level(ServerPlayer p) {
        for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-10, -3, -10), p.blockPosition().offset(10, -1, 10))) {
            BlockState was = p.level().getBlockState(at);
            if (at.getY() == p.getBlockY() - 1 ? !was.is(Blocks.GRASS_BLOCK) : !was.is(Blocks.DIRT)) p.level().setBlock(at, (at.getY() == p.getBlockY() - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
        }
        for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-10, 0, -10), p.blockPosition().offset(10, 1, 10))) if (p.level().getBlockState(at).is(Blocks.WATER)) p.level().setBlock(at, Blocks.AIR.defaultBlockState(), 2);
        p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(16)).forEach(Entity::discard);
    }

    /** Un estandarte hecho en el telar. */
    private static ItemStack designed(ServerPlayer p) {
        var patterns = p.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
        ItemStack stack = new ItemStack(Items.BLACK_BANNER);
        stack.set(DataComponents.BANNER_PATTERNS, new BannerPatternLayers.Builder()
                .add(patterns.getOrThrow(BannerPatterns.GRADIENT_UP), DyeColor.RED)
                .add(patterns.getOrThrow(BannerPatterns.STRIPE_DOWNRIGHT), DyeColor.WHITE)
                .add(patterns.getOrThrow(BannerPatterns.CIRCLE_MIDDLE), DyeColor.WHITE)
                .add(patterns.getOrThrow(BannerPatterns.CREEPER), DyeColor.BLACK)
                .add(patterns.getOrThrow(BannerPatterns.TRIANGLES_BOTTOM), DyeColor.ORANGE).build());
        return stack;
    }

    /** Como estaba antes de hacerse pasar por quien acaba de llegar. */
    private static CompoundTag before;

    /** Quien empieza: el panel con la brújula dentro y con algo a la vista, para ver que no choca con los mods que dicen qué miras. */
    private static void missions(Minecraft mc) {
        NenConfig cfg = NenConfig.COMMON;
        then(1, () -> server(p -> {
            NenCapability cap = (NenCapability) NenCapabilityProvider.get(p);
            before = cap.serializeNBT(p.registryAccess());
            before.put("bolsa", p.getInventory().save(new ListTag()));
            cap.deserializeNBT(p.registryAccess(), new NenCapability().serializeNBT(p.registryAccess()));
            cap.setCharacterCreated(true);
            cap.setStoryStage(1);
            p.getInventory().clearContent();
            p.getInventory().add(new ItemStack(ModItems.EXAM_SHEET.get()));
            p.getInventory().add(new ItemStack(Items.IRON_SWORD));
            p.getInventory().add(new ItemStack(Items.BREAD, 3));
            p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            NenCapabilityProvider.sync(p);
            Compass.point(p, p.blockPosition().offset(-180, 0, 240), IntroSequence.EXAMINER);
        }));
        then(4, () -> { inside(mc); mc.player.setXRot(60); }); // al suelo: un mod que diga qué miras lo dirá
        then(20, () -> {
            photo(mc, "misiones-panel");
            if (MissionOverlay.bottom() == 0) error("El panel de misiones no sale");
        });
        then(1, () -> { ClientSpeech.clear(); server(p -> Speech.tell(p, "§6[Gon] §fEl Examinador está en una torre de guardia. ¡Suerte!")); });
        then(40, () -> photo(mc, "misiones-panel-hablando"));
        then(1, () -> { ClientSpeech.clear(); cfg.missionPanel.set(MissionSide.IZQUIERDA); });
        then(6, () -> photo(mc, "misiones-panel-izquierda"));
        then(1, () -> { cfg.missionPanel.set(MissionSide.DERECHA); cfg.missionPanelOn.set(false); });
        then(6, () -> photo(mc, "misiones-solo-brujula"));
        then(1, () -> cfg.missionPanelOn.set(true));
        screen(mc, "solicitud", MissionsScreen::new);
        screen(mc, "solicitud-examen", () -> new MissionsScreen().at(FirstStep.EXAMEN));
        screen(mc, "solicitud-despues", () -> new MissionsScreen().at(FirstStep.NIVEL));
        screen(mc, "examinador", ExamBriefScreen::new);
        then(1, () -> server(p -> {
            Item[] worn = {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS};
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < worn.length; i++) p.setItemSlot(slots[i], new ItemStack(worn[i]));
            p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            p.getInventory().add(new ItemStack(Items.BREAD, 20));
            p.getInventory().add(new ItemStack(Items.GOLDEN_APPLE, NenConfig.COMMON.examKitGolden.get()));
        }));
        then(6, () -> { });
        screen(mc, "examinador-listo", ExamBriefScreen::new);
        // Recién aprobado: la llamada de Gon, a quién ir a ver y lo que le ha pedido.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            Compass.forget(p);
            cap.setExamCompleted(true);
            cap.setNenUnlocked(true);
            cap.setNenType(NenType.EMITTER);
            NenCapabilityProvider.sync(p);
        }));
        then(30, ClientSpeech::clear);
        then(6, () -> photo(mc, "misiones-panel-llamada"));
        screen(mc, "misiones-llamada", () -> phone().tab(3));
        then(1, () -> server(p -> Meetings.hear(p, NenCapabilityProvider.get(p), Teacher.LEORIO, Teacher.GON.id)));
        then(1, () -> server(p -> Meetings.go(p, Teacher.LEORIO)));
        then(30, ClientSpeech::clear);
        then(6, () -> { mc.gui.getChat().clearMessages(false); photo(mc, "misiones-panel-ir"); });
        then(1, () -> server(p -> {
            MeetState s = NenCapabilityProvider.get(p).meet();
            s.step(MeetState.Step.ASKED);
            s.aim("ask", 4);
            s.setHave(2);
            NenCapabilityProvider.sync(p);
        }));
        then(12, () -> photo(mc, "misiones-panel-pedido"));
        screen(mc, "misiones-pedido", () -> phone().tab(3));
        screen(mc, "mentor-conocer", () -> new TrainingScreen(Teacher.LEORIO.entity().create(mc.level)));
        then(1, () -> server(p -> NenCapabilityProvider.get(p).meet().clear()));
        // Con su primer Hatsu recién aprendido: las teclas con las que sale.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            Compass.forget(p);
            cap.setExamCompleted(true);
            cap.setNenUnlocked(true);
            cap.setNenType(NenType.EMITTER);
            Loadout.learn(cap, "nen_ball");
            NenCapabilityProvider.sync(p);
        }));
        then(30, ClientSpeech::clear);
        then(6, () -> photo(mc, "misiones-panel-hatsu"));
        screen(mc, "misiones-hatsu", () -> phone().tab(3));
        // Con una estrella y sin Gyo: la lección de Hisoka sale apagada, y dice qué pide.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setHunterXP(HunterRank.STAR_1.getXpThreshold());
            NenProgression.recalculate(cap);
            NenCapabilityProvider.sync(p);
        }));
        then(6, () -> { });
        screen(mc, "mentor-hisoka", () -> new TrainingScreen(Teacher.HISOKA.entity().create(mc.level)));
        then(1, () -> server(p -> NenCapabilityProvider.get(p).setHunterXP(0)));
        // Ya con un encargo a medias, y después en los arcos siguientes, donde la línea es más larga.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.incrementAbilityUsage("nen_ball");
            cap.setMissionsCompleted(1);
            NenProgression.recalculate(cap);
            HunterContracts.accept(p, HunterContracts.Category.MASS);
            NenCapabilityProvider.sync(p);
        }));
        then(12, () -> photo(mc, "misiones-panel-encargo"));
        screen(mc, "telefono-misiones-primeras", () -> phone().tab(3));
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.setStoryStage(UnderworldStory.START_STAGE);
            cap.setStoryChapter(UnderworldChapter.ENCARGO.id());
            NenCapabilityProvider.sync(p);
            Compass.point(p, p.blockPosition().offset(300, 0, 40), "screen.myhunterxh.phone.gps.village");
        }));
        then(30, ClientSpeech::clear); // lo que toca ya lo ha dicho: sin quien habla se ve el panel entero
        then(6, () -> photo(mc, "misiones-panel-historia"));
        screen(mc, "misiones-netero", () -> phone().missions(MissionLog.Kind.TECHNIQUE)); // como al renacer: sin nadie que enseñe
        // La lista entera, con algo de cada apartado, y una elegida para la pantalla.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            Compass.forget(p);
            cap.stars().setEnrolled(true);
            cap.setStoryChapter(UnderworldChapter.VENA.id());
            cap.setHunterXP(HunterRank.STAR_1.getXpThreshold() + 900);
            NenProgression.recalculate(cap);
            cap.setAttributePointsEarned(6);
            cap.setArenaFloor(12);
            Bonds.meet(p, cap, Teacher.LEORIO);
            Meetings.hear(p, cap, Teacher.BISCUIT, Teacher.GON.id); // le han hablado de alguien, y debe dinero
            cap.meet().owe(Bonds.price());
            NenCapabilityProvider.sync(p);
        }));
        then(30, ClientSpeech::clear);
        screen(mc, "misiones-todo", () -> phone().tab(3));
        for (MissionLog.Kind kind : List.of(MissionLog.Kind.TECHNIQUE, MissionLog.Kind.MEET, MissionLog.Kind.DEBT, MissionLog.Kind.STAR, MissionLog.Kind.LESSONS, MissionLog.Kind.HUNT, MissionLog.Kind.FOUND, MissionLog.Kind.PAST)) {
            screen(mc, "misiones-" + kind.id(), () -> phone().missions(kind));
        }
        then(1, () -> { cfg.missionPanelOn.set(false); server(p -> PhoneLogic.handle(p, "follow:star")); });
        then(6, () -> { });
        screen(mc, "misiones-apagado", () -> phone().missions(MissionLog.Kind.STAR));
        then(6, () -> { ClientSpeech.clear(); photo(mc, "misiones-panel-apagado"); });
        then(1, () -> cfg.missionPanelOn.set(true));
        then(6, () -> photo(mc, "misiones-panel-seguida"));
        // Con la rama de Leorio abierta: los usos y el vínculo de la próxima, en el Teléfono y en el panel.
        then(1, () -> server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            cap.addCompletedTrust(Teacher.LEORIO.id);
            cap.unlockUmbrella(Teacher.LEORIO.umbrella().id());
            Loadout.learn(cap, Teacher.LEORIO.umbrella().rootTechniqueId());
            for (int i = 0; i < 12; i++) cap.incrementAbilityUsage(Teacher.LEORIO.umbrella().rootTechniqueId());
            cap.addMentorLoyalty(Teacher.LEORIO.id, 14);
            NenCapabilityProvider.sync(p);
            PhoneLogic.handle(p, "follow:technique");
        }));
        then(6, ClientSpeech::clear);
        screen(mc, "misiones-proxima", () -> phone().missions(MissionLog.Kind.TECHNIQUE));
        then(6, () -> photo(mc, "misiones-panel-proxima"));
        then(1, () -> server(p -> {
            Compass.forget(p);
            p.getInventory().load(before.getList("bolsa", Tag.TAG_COMPOUND));
            before.remove("bolsa");
            ((NenCapability) NenCapabilityProvider.get(p)).deserializeNBT(p.registryAccess(), before);
            NenCapabilityProvider.sync(p);
        }));
        then(6, () -> mc.player.setXRot(0));
    }

    static void screen(Minecraft mc, String name, Supplier<Screen> open) {
        then(4, () -> mc.setScreen(open.get()));
        then(15, () -> photo(mc, "gui-" + name));
        then(1, () -> mc.setScreen(null));
    }

    /** Quita a todos los de alrededor. */
    private static void nobody(ServerPlayer p) { p.serverLevel().getEntitiesOfClass(AbstractNenNpc.class, p.getBoundingBox().inflate(12)).forEach(net.minecraft.world.entity.Entity::discard); }

    private static WorldNpcEntity npc(ServerPlayer p, EntityType<WorldNpcEntity> type, double dx, double dz, float yaw, AbstractNenNpc.Posture posture) {
        WorldNpcEntity e = type.create(p.serverLevel());
        e.moveTo(p.getX() + dx, p.getY(), p.getZ() + dz, yaw, 0.0F);
        e.setYHeadRot(yaw);
        e.setYBodyRot(yaw);
        e.setNoAi(true);
        e.setPosture(posture);
        p.serverLevel().addFreshEntity(e);
        return e;
    }

    /** Un gesto rápido: cogiendo impulso y en su momento fuerte, desde fuera y desde los ojos. El del Shu lleva una espada. */
    private static void quick(Minecraft mc, CastFocus focus, NenType type) {
        boolean edge = focus == CastFocus.EDGE;
        int first = edge ? 5 : 2, second = focus.peak + 1 - first, rest = switch (focus) { case HOWL -> 40; case FLUTE -> 62; case CATCH -> 32; case REVIVE -> 58; case WHIRL -> 78; default -> 26; }; // hasta que acaba solo
        if (edge) then(1, () -> {
            mc.player.getInventory().selected = 7;
            server(p -> p.getInventory().setItem(7, new ItemStack(Items.DIAMOND_SWORD)));
        });
        then(edge ? 30 : 6, () -> { outside(mc, edge ? 0.9 : 1.7, 1.5, 2.0); pose(mc, Phase.RELEASE, focus, type, 0); });
        then(first, () -> photo(mc, "fuera-impulso-" + focus.id));
        then(second, () -> photo(mc, "fuera-suelta-" + focus.id));
        then(rest, () -> { inside(mc); pose(mc, Phase.RELEASE, focus, type, 0); });
        then(first, () -> photo(mc, "ojos-impulso-" + focus.id));
        then(second, () -> photo(mc, "ojos-suelta-" + focus.id));
        then(rest, () -> {
            if (CastPoses.frame(mc.player, 0.0F) != null) error("El gesto " + focus.id + " no se quita solo");
            if (edge) server(p -> p.getInventory().setItem(7, ItemStack.EMPTY));
            mc.player.getInventory().selected = 0;
        });
    }

    private static void pose(Minecraft mc, Phase phase, CastFocus focus, NenType type, int ticks) {
        CastPoses.receive(new CastPosePacket(mc.player.getId(), phase, focus, type, type.getColor(), ticks, ""));
    }

    static void inside(Minecraft mc) {
        mc.options.hideGui = false; // con la interfaz oculta no se dibujan las manos
        mc.getToasts().clear();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(mc.player);
    }

    /** Mira al jugador desde un punto a su alrededor, con una cámara puesta en un soporte que no existe en el mundo. */
    private static void outside(Minecraft mc, double dx, double dy, double dz) { view(mc, mc.player.position().add(dx, dy, dz), mc.player.position().add(0, 1.0, 0)); }

    /** Lo mismo, de un punto a otro cualquiera. */
    static void view(Minecraft mc, Vec3 eye, Vec3 to) {
        mc.options.hideGui = true;
        mc.getToasts().clear();
        Vec3 at = eye.subtract(0, camera.getEyeHeight(), 0), look = to.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(look.y, Math.hypot(look.x, look.z)));
        camera.absMoveTo(at.x, at.y, at.z, yaw, pitch);
        camera.yHeadRot = camera.yHeadRotO = yaw;
        camera.yBodyRot = camera.yBodyRotO = yaw;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(camera);
    }

    /** Echa a andar hacia delante con la cámara a su lado. Las teclas no sirven: con la cámara fuera, el juego no las escucha. */
    private static void stroll(Minecraft mc, double dx, double dy, double dz) {
        eachTick = () -> {
            Vec3 ahead = Vec3.directionFromRotation(0, mc.player.getYRot()).scale(0.2);
            mc.player.setDeltaMovement(ahead.x, mc.player.getDeltaMovement().y, ahead.z);
            outside(mc, dx, dy, dz);
        };
    }

    private static void strolling(Minecraft mc, String name) {
        if (mc.player.walkAnimation.speed() < 0.3F) error("En " + name + " no se anda");
        photo(mc, name);
    }

    // ── Fotos ─────────────────────────────────────────────────────────────────

    static void photo(Minecraft mc, String name) {
        File file = new File(mc.gameDirectory, "foto.png");
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(file);
            BufferedImage png = ImageIO.read(file);
            BufferedImage rgb = new BufferedImage(png.getWidth(), png.getHeight(), BufferedImage.TYPE_INT_RGB);
            rgb.createGraphics().drawImage(png, 0, 0, Color.BLACK, null);
            if (isBlank(rgb)) error("La foto " + name + " sale de un solo color");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(rgb, "jpg", bytes);
            String text = Base64.getEncoder().encodeToString(bytes.toByteArray());
            for (int i = 0; i < text.length(); i += 4000) {
                MyHunterXH.LOGGER.info("CLIENTE_JPG:{}:{}", name, text.substring(i, Math.min(text.length(), i + 4000)));
            }
        } catch (Exception e) {
            error("Sin foto de " + name + ": " + e);
        }
    }

    /** Una pantalla negra o de un color liso es un fallo, no una foto. */
    private static boolean isBlank(BufferedImage image) {
        int min = 255, max = 0;
        for (int y = 8; y < image.getHeight(); y += 16) {
            for (int x = 8; x < image.getWidth(); x += 16) {
                int c = image.getRGB(x, y), l = ((c >> 16 & 255) + (c >> 8 & 255) + (c & 255)) / 3;
                min = Math.min(min, l);
                max = Math.max(max, l);
            }
        }
        return max - min < 12;
    }

    /** Píxeles de un color, más o menos, en el centro de la imagen: donde no llega la interfaz. */
    private static int pixels(Minecraft mc, int color) {
        int found = 0;
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            for (int y = image.getHeight() / 7; y < image.getHeight() * 3 / 5; y++) {
                for (int x = image.getWidth() / 5; x < image.getWidth() * 7 / 10; x++) {
                    int c = Pixels.get(image, x, y);
                    if (Math.abs((c >> 16 & 255) - (color >> 16 & 255)) < 45 && Math.abs((c >> 8 & 255) - (color >> 8 & 255)) < 30
                            && Math.abs((c & 255) - (color & 255)) < 30) found++;
                }
            }
        }
        return found;
    }

    /** Sale de un servidor y se queda en el título. */
    static void quit(Minecraft mc) {
        leaving = true;
        mc.level.disconnect();
        mc.disconnect();
        mc.setScreen(new TitleScreen());
        leaving = false;
    }

    static void finish(Minecraft mc) {
        Wire.problems().forEach(ClientCheck::error);
        MyHunterXH.LOGGER.info("RED en {}: {}", PART, Wire.summary());
        leaving = true; // lo que quede de este tick ya no cuenta
        if (ERRORS.isEmpty()) MyHunterXH.LOGGER.info("CLIENTE OK");
        else MyHunterXH.LOGGER.error("CLIENTE con {} fallos", ERRORS.size());
        STEPS.clear();
        if (mc.getSingleplayerServer() != null) ClosingWatch.start(mc.getSingleplayerServer(), "CLIENTE");
        mc.stop();
    }
}
