package flxwersbythedoor.grugtogreg.world.biome;

import flxwersbythedoor.grugtogreg.world.noise.ErosionNoise;
import net.dries007.tfc.world.biome.BiomeNoise;
import net.dries007.tfc.world.noise.Noise2D;
import net.dries007.tfc.world.noise.OpenSimplex2D;

import static net.dries007.tfc.world.TFCChunkGenerator.SEA_LEVEL_Y;


public final class GtGBiomeNoise {
	/**
	 *
	 * @param minHeight Relative to the level.
	 * @param maxHeight Relative to sea level.
	 * @return
	 */
	public static Noise2D mountains(long seed, int minHeight, int maxHeight) {
		final Noise2D a = new OpenSimplex2D(seed)
				.octaves(2)
				.spread(0.004d)
				.scaled(-1, 1);
		/*		.ridged();
		final Noise2D b = new OpenSimplex2D(seed + 1)
				.octaves(3)
				.spread(0.002d)
				.scaled(-1, 1);
		*///	.ridged();

	//	final Noise2D ridges = a.lazyProduct(b);
		final Noise2D eroded = ErosionNoise.erodedNoise(seed,
				a.scaled(
						minHeight + SEA_LEVEL_Y,
						maxHeight + SEA_LEVEL_Y),
				minHeight-maxHeight);

		final Noise2D baseNoise = eroded.add(a);

		return (x, y) -> {
			return Math.max(baseNoise.noise(x, y), BiomeNoise.ocean(seed, -26, -12).noise(x, y));
		};
	}
}
