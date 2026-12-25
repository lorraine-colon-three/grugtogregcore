package flxwersbythedoor.grugtogreg.mixin.world.biome;

import flxwersbythedoor.grugtogreg.world.biome.GtGBiomeNoise;
import net.dries007.tfc.world.biome.*;
import net.dries007.tfc.world.river.RiverBlendType;
import net.dries007.tfc.world.surface.builder.MountainSurfaceBuilder;
import net.dries007.tfc.world.surface.builder.NormalSurfaceBuilder;
import net.dries007.tfc.world.surface.builder.OceanSurfaceBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import static net.dries007.tfc.world.biome.BiomeBuilder.*;

@Mixin(remap = false, value = TFCBiomes.class)
public final class TFCBiomeMixin {
	@Shadow
	private static BiomeExtension register(String string, BiomeBuilder builder) {return null;}

	@Shadow
	@Final
	public static final BiomeExtension DEEP_OCEAN = register(
			"deep_ocean",
			builder()
					.heightmap(seed -> BiomeNoise
							.ocean(seed, -72, -64))
					.surface(OceanSurfaceBuilder.INSTANCE)
					.aquiferHeightOffset(-24)
					.type(BiomeBlendType.OCEAN)
					.salty()
					.noRivers());
	@Shadow
	@Final
	public static final BiomeExtension DEEP_OCEAN_TRENCH = register(
			"deep_ocean_trench",
			builder()
					.heightmap(seed -> BiomeNoise
							.oceanRidge(seed, -96, -72))
					.surface(OceanSurfaceBuilder.INSTANCE)
					.aquiferHeightOffset(-24)
					.type(BiomeBlendType.OCEAN)
					.salty()
					.noRivers());

	@Shadow
	@Final
	public static final BiomeExtension PLATEAU = register(
			"plateau",
			builder()
					.heightmap(seed -> BiomeNoise
							.hills(seed, 70, 80))
					.surface(MountainSurfaceBuilder.INSTANCE)
					.spawnable()
					.type(RiverBlendType.TALL_CANYON)
					.noSandyRiverShores());

	@Shadow
	@Final
	public static final BiomeExtension ROLLING_HILLS = register(
			"rolling_hills", builder()
					.heightmap(seed -> BiomeNoise
							.hills(seed, -5 + 20, (int) (28 * 1.5 + 20)))
					.surface(NormalSurfaceBuilder.INSTANCE)
					.spawnable()
					.type(RiverBlendType.CANYON));

	@Shadow
	@Final
	public static final BiomeExtension VOLCANIC_MOUNTAINS = register(
			"volcanic_mountains", builder()
					.heightmap(seed -> GtGBiomeNoise
							.mountains(seed, 24 - 80, 128))
					.surface(MountainSurfaceBuilder.INSTANCE)
					.volcanoes(4, 35, 80, 120)
					.type(RiverBlendType.CAVE));
	@Shadow
	@Final
	public static final BiomeExtension VOLCANIC_OCEANIC_MOUNTAINS = register(
			"volcanic_oceanic_mountains", builder()
					.heightmap(seed -> GtGBiomeNoise
							.mountains(seed, -32 - 80, 112))
					.surface(MountainSurfaceBuilder.INSTANCE)
					.aquiferHeightOffset(-8)
					.salty()
					.volcanoes(3, 80, 140, 80)
					//.type(RiverBlendType.CAVE));
					.noRivers());
	@Shadow
	@Final
	public static final BiomeExtension MOUNTAINS = register(
			"mountains",
			builder()
					.heightmap(seed -> GtGBiomeNoise
							.mountains(seed, 32 - 80, 160))
					.surface(MountainSurfaceBuilder.INSTANCE)
					.spawnable()
					.type(RiverBlendType.CAVE));
	@Shadow
	@Final
	public static final BiomeExtension OLD_MOUNTAINS = register(
			"old_mountains",
			builder()
					.heightmap(seed -> GtGBiomeNoise
							.mountains(seed, 24 - 80, 144))
					.surface(MountainSurfaceBuilder.INSTANCE)
					.spawnable()
					.type(RiverBlendType.CAVE));
	@Shadow
	@Final
	public static final BiomeExtension OCEANIC_MOUNTAINS = register(
			"oceanic_mountains",
			builder()
					.heightmap(seed -> GtGBiomeNoise
							.mountains(seed, -48 - 80, 128))
					.surface(MountainSurfaceBuilder.INSTANCE)
					.aquiferHeightOffset(-8)
					.salty()
					.spawnable()
					.type(RiverBlendType.CAVE));
}
