package vn.mapha.entity;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

/** Đăng ký quái, thuộc tính và vùng xuất hiện (spawn). */
public final class MaphaEntities {
	public static final EntityType<GoblinEntity> GOBLIN = Registry.register(Registries.ENTITY_TYPE, id("goblin"),
		FabricEntityTypeBuilder.<GoblinEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(GoblinEntity::new)
			.dimensions(EntityDimensions.fixed(0.5f, 1.3f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<MaphaSlimeEntity> SLIME = Registry.register(Registries.ENTITY_TYPE, id("slime"),
		FabricEntityTypeBuilder.<MaphaSlimeEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(MaphaSlimeEntity::new)
			.dimensions(EntityDimensions.fixed(0.52f, 0.52f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<MagicWolfEntity> WOLF = Registry.register(Registries.ENTITY_TYPE, id("wolf"),
		FabricEntityTypeBuilder.<MagicWolfEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(MagicWolfEntity::new)
			.dimensions(EntityDimensions.fixed(0.6f, 0.85f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<OrcEntity> ORC = Registry.register(Registries.ENTITY_TYPE, id("orc"),
		FabricEntityTypeBuilder.<OrcEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(OrcEntity::new)
			.dimensions(EntityDimensions.fixed(0.8f, 2.3f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<WolfKingEntity> WOLF_KING = Registry.register(Registries.ENTITY_TYPE, id("wolf_king"),
		FabricEntityTypeBuilder.<WolfKingEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(WolfKingEntity::new)
			.dimensions(EntityDimensions.fixed(1.5f, 1.9f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(96)
			.build());

	private MaphaEntities() {}

	private static Identifier id(String name) {
		return Identifier.of("mapha", name);
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(GOBLIN, GoblinEntity.attributes());
		FabricDefaultAttributeRegistry.register(SLIME, MaphaSlimeEntity.attributes());
		FabricDefaultAttributeRegistry.register(WOLF, MagicWolfEntity.attributes());
		FabricDefaultAttributeRegistry.register(ORC, OrcEntity.attributes());
		FabricDefaultAttributeRegistry.register(WOLF_KING, WolfKingEntity.attributes());

		// goblin + slime: spam khắp nơi (mọi biome Overworld)
		BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, GOBLIN, 28, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, SLIME, 30, 2, 4);
		// sói lôi: đồng bằng, sa mạc, savanna
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.DESERT,
			BiomeKeys.SAVANNA, BiomeKeys.SAVANNA_PLATEAU, BiomeKeys.WINDSWEPT_SAVANNA), SpawnGroup.MONSTER, WOLF, 14, 1, 3);
		// orc: mọi khu rừng, mỗi lần 1 con
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.FOREST, BiomeKeys.FLOWER_FOREST, BiomeKeys.BIRCH_FOREST,
			BiomeKeys.OLD_GROWTH_BIRCH_FOREST, BiomeKeys.DARK_FOREST, BiomeKeys.TAIGA, BiomeKeys.SNOWY_TAIGA,
			BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA, BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE,
			BiomeKeys.BAMBOO_JUNGLE), SpawnGroup.MONSTER, ORC, 8, 1, 1);
	}
}
