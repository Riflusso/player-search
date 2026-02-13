package io.github.kgriff0n.util.dummy;

import com.mojang.serialization.Lifecycle;
import io.github.kgriff0n.PlayerSearch;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.ClientConnectionState;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientChunkLoadProgress;
import net.minecraft.entity.damage.DamageScaling;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TimelineTags;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.attribute.*;
import net.minecraft.world.attribute.timeline.Timeline;
import net.minecraft.world.biome.*;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Stream;

//Credits: https://github.com/enjarai/cicada-lib
public class DummyClientPlayNetworkHandler extends ClientPlayNetworkHandler {
    public static final Registry<DimensionType> CURSED_DIMENSION_TYPE_REGISTRY = new SimpleRegistry<>(RegistryKeys.DIMENSION_TYPE, Lifecycle.stable());
    public static final Registry<Biome> CURSED_BIOME_REGISTRY = new SimpleRegistry<>(RegistryKeys.BIOME, Lifecycle.stable());

    static {
        Biome dummyPlains = new Biome.Builder()
                .precipitation(true)
                .temperature(0.8F)
                .downfall(0.4F)
                .effects(new BiomeEffects.Builder()
                        .waterColor(4159204)
                        .build())
                .spawnSettings(new SpawnSettings.Builder().build())
                .generationSettings(new GenerationSettings.Builder().build())
                .build();

        Registry.register(CURSED_BIOME_REGISTRY, BiomeKeys.PLAINS, dummyPlains);
        EnvironmentAttributeMap environmentAttributeMap = EnvironmentAttributeMap.builder()
                .with(EnvironmentAttributes.FOG_COLOR_VISUAL, -4138753)
                .with(EnvironmentAttributes.SKY_COLOR_VISUAL, OverworldBiomeCreator.getSkyColor(0.8F))
                .with(EnvironmentAttributes.CLOUD_COLOR_VISUAL, ColorHelper.getWhite(0.8F))
                .with(EnvironmentAttributes.CLOUD_HEIGHT_VISUAL, 192.33F)
                .with(EnvironmentAttributes.BACKGROUND_MUSIC_AUDIO, BackgroundMusic.DEFAULT)
                .with(EnvironmentAttributes.BED_RULE_GAMEPLAY, BedRule.OVERWORLD)
                .with(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, false)
                .with(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLIN_GAMEPLAY, true)
                .with(EnvironmentAttributes.AMBIENT_SOUNDS_AUDIO, AmbientSounds.CAVE)
                .build();
        Registry.register(CURSED_DIMENSION_TYPE_REGISTRY, PlayerSearch.id("dummy"), new DimensionType(
                false,
                true,
                false,
                1.0,
                -64,
                384,
                384,
                BlockTags.INFINIBURN_OVERWORLD,
                0.0F,
                new DimensionType.MonsterSettings(UniformIntProvider.create(0, 7), 0),
                DimensionType.Skybox.OVERWORLD,
                DimensionType.CardinalLightType.DEFAULT,
                environmentAttributeMap,
                RegistryEntryList.empty()
        ));
    }

    private static DummyClientPlayNetworkHandler instance;

    public static DummyClientPlayNetworkHandler getInstance() {
        if (instance == null) instance = new DummyClientPlayNetworkHandler();
        return instance;
    }

    private static final DynamicRegistryManager.Immutable cursedRegistryManager = new DynamicRegistryManager.Immutable() {
        private final CursedRegistry<DamageType> damageTypes = new CursedRegistry<>(RegistryKeys.DAMAGE_TYPE, PlayerSearch.id("fake_damage"),
                new DamageType("", DamageScaling.NEVER, 0));

        @SuppressWarnings({"unchecked", "rawtypes"})
        @Override
        public Optional<Registry> getOptional(RegistryKey key) {
            var x = Registries.REGISTRIES.get(key);
            if (x != null) {
                return Optional.of(x);
            } else if (RegistryKeys.DAMAGE_TYPE.equals(key)) {
                return Optional.of(damageTypes);
            } else if (RegistryKeys.BIOME.equals(key)) {
                return Optional.of(CURSED_BIOME_REGISTRY);
            }

            return Optional.empty();
        }

        @Override
        public Stream<Entry<?>> streamAllRegistries() {
            return Stream.empty();
        }
    };

    private DummyClientPlayNetworkHandler() {
        super(
                MinecraftClient.getInstance(),
                new ClientConnection(NetworkSide.CLIENTBOUND),
                new ClientConnectionState(
                        new ClientChunkLoadProgress(),
                        MinecraftClient.getInstance().getGameProfile(),
                        MinecraftClient.getInstance().getTelemetryManager().createWorldSession(true, Duration.ZERO, null),
                        cursedRegistryManager,
                        FeatureSet.empty(),
                        "",
                        new ServerInfo("", "", ServerInfo.ServerType.OTHER),
                        null,
                        Map.of(),
                        new ChatHud.ChatState(List.of(), List.of(), List.of()),
                        Map.of(),
                        net.minecraft.server.ServerLinks.EMPTY,
                        Map.of(),
                        false
                )
        );
    }

    @Override
    public DynamicRegistryManager.Immutable getRegistryManager() {
        return cursedRegistryManager;
    }
}