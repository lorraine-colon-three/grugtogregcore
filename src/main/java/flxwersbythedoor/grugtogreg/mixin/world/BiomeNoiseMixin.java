package flxwersbythedoor.grugtogreg.mixin.world;

import net.dries007.tfc.world.biome.BiomeNoise;
import net.dries007.tfc.world.noise.Cellular2D;
import net.dries007.tfc.world.noise.Noise2D;
import net.dries007.tfc.world.noise.OpenSimplex2D;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.dries007.tfc.world.TFCChunkGenerator.SEA_LEVEL_Y;

@Mixin(value = BiomeNoise.class, remap = false)
public abstract class BiomeNoiseMixin {
	@Inject(
			method = "mountains(JII)Lnet/dries007/tfc/world/noise/Noise2D;",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void replaceMountains (
			long seed,
			int baseHeight,
			int scaleHeight,
			CallbackInfoReturnable<Noise2D> callback
	) {

		final Noise2D ridged = new OpenSimplex2D(seed + 1) // Second part of the nicer ridges.
				.octaves(4)
				.spread(0.004f)
				.scaled(0, 1)
				.ridged();
		final Noise2D voronoi = new Cellular2D(seed)
				.spread(0.002f)
				.lazyProduct(ridged);
		final Noise2D detail = new OpenSimplex2D(seed + 3)
				.octaves(6)
				.spread(0.08f)
				.scaled(-0.3f, 0.3f)
				.abs();
		final Noise2D hills = new OpenSimplex2D(seed + 15)
				.octaves(3)
				.spread(0.0012f)
				.ridged()
				.add(detail)
				//.terraces(4)
				.scaled(0f, 0.2f);
		final Noise2D baseNoise = ridged // Add extra detail to the noise.
				.scaled(-0.5f, 0.5f)
				.add(detail)
				.add(hills)
				.map(x -> {
					final double x0 = 0.125f * Math.pow((x - 1), 3) + (3*x)/5;
					return SEA_LEVEL_Y + baseHeight + (scaleHeight * x) * 8;
				});



		// Old Noise
		/*final Noise2D baseNoise = new OpenSimplex2D(seed) // A simplex noise forms the majority of the base
				.octaves(8) // High octaves to create highly fractal terrain
				.spread(0.14f / 4)
				.add(new OpenSimplex2D(seed + 1) // Ridge noise is added to mimic real mountain ridges. It is scaled smaller than the base noise to not be overpowering
						.octaves(3)
						.spread(0.02f)
						.scaled(-0.7f, 0.7f)
						.ridged() // Ridges are applied after octaves as it creates less directional artifacts this way
				)
				.map(x -> {
					final double x0 = 0.125f * ((x + 1)) * (x + 1) * (x + 1); // Power scaled, flattens most areas but maximizes peaks
					return SEA_LEVEL_Y + baseHeight + scaleHeight * x0 * 3; // Scale the entire thing to mountain ranges
				});*/

		// Cliff noise consists of noise that's been artificially clamped over half the domain, which is then selectively added above a base height level
		// This matches up with the distinction between dirt and stone
		final Noise2D cliffNoise = new OpenSimplex2D(seed + 2).octaves(2).spread(0.01f).scaled(-25, 25).map(x -> x > 0 ? x : 0);
		final Noise2D cliffHeightNoise = new OpenSimplex2D(seed + 3).octaves(2).spread(0.01f).scaled(140 - 20, 140 + 20);

		callback.setReturnValue((x, z) -> {
			double height = baseNoise.noise(x, z);
			if (height > 120) // Only sample each cliff noise layer if the base noise could be influenced by it
			{
				final double cliffHeight = cliffHeightNoise.noise(x, z) - height;
				if (cliffHeight < 0)
				{
					final double mappedCliffHeight = Mth.clampedMap(cliffHeight, 0, -1, 0, 1);
					height += mappedCliffHeight * cliffNoise.noise(x, z);
				}
			}
			return height;
		});
	}

	private static Noise2D max(Noise2D first, Noise2D second) {
		return (x, y) -> {
			return Math.max(first.noise(x, y), second.noise(x,y));
		};
	}
}
