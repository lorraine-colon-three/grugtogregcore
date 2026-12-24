package flxwersbythedoor.grugtogreg.mixin.world.biome;

import flxwersbythedoor.grugtogreg.world.noise.ErosionNoise;
import net.dries007.tfc.world.biome.BiomeNoise;
import net.dries007.tfc.world.noise.Noise2D;
import net.dries007.tfc.world.noise.OpenSimplex2D;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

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
		final boolean sign = baseHeight < 0;

		final Noise2D ridged = new OpenSimplex2D(seed + 1) // base noise
				.octaves(4)
				.spread(0.004f)  //0.004f)
				.scaled(0, 1)
				.ridged();
		final Noise2D detail = new OpenSimplex2D(seed + 3) // adds some detail
				.octaves(6)
				.spread(0.05f)
				.abs()
				.map(Math::sqrt)
				.scaled(-0.25f, 0.15f)
				.add(new OpenSimplex2D(seed + 4)
						.spread(0.04f)
						.octaves(8)
						.ridged()
						.abs()
						.map(Math::sqrt)
						.scaled(-0.15f, 0.05));
		final Noise2D hills = new OpenSimplex2D(seed + 15) // smaller version of the mountain noise
				.octaves(3)
				.spread(0.0024f)
				.ridged()
				.add(detail.scaled(-0.1f, 0.2f))
				.clamped(-0.3f, 0.6f)
				.terraces(4)
				.scaled(0f, 0.2f)
				.spread(0.0012f);

		final Noise2D premapped = ridged // all of the noise assembled
				.add(hills)
				.scaled(-0.25f, 1.0f)
				.add(detail)
				.add(detail.clamped(-0.4f, -0.3f).scaled(sign?-0.25f:-0.1f, 0f));

		if (sign) premapped.map(x -> (x*Math.abs(x))/2);

		final Noise2D noneroded = new OpenSimplex2D(seed + 4)
				.spread(0.008)
				.octaves(2)
				.scaled(SEA_LEVEL_Y, SEA_LEVEL_Y + 240);
		final Noise2D eroded = ErosionNoise.erodedNoise(
				seed,
				noneroded,
				240);
		/*
		final Noise2D baseNoise = eroded.map(x -> {
			// final double x0 = 0.125f * Math.pow((3*x - 1), 3) + (3*x)/5; // unused powerscaling
			final double multi = sign ? 4.5 : 6.5;
			final double x0 = sign ? x * 0.9 - x * 0.1 : x;
			final double scaled = scaleHeight * x0 * multi;
			final double sea_level = sign ? SEA_LEVEL_Y * 0.875 : SEA_LEVEL_Y;

			return sea_level + baseHeight + scaled;
		});
		*/
		final Noise2D baseNoise = eroded;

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

	@Inject(
			at = @At("RETURN"),
			method = "sharpHills",
			locals = LocalCapture.PRINT
	)
	private static void sharpHills (
			long seed,
			CallbackInfoReturnable<Noise2D> cir,
			Noise2D base,
			Noise2D lerp,
			Noise2D lerpMapped,
			OpenSimplex2D variance
	) {
		cir.setReturnValue(
				lerpMapped
						.add(variance)
						.scaled(-0.75f, 0.7f, SEA_LEVEL_Y - 3 + 20, SEA_LEVEL_Y + 28 + 30)
		);
	}

	@Shadow
	private static Noise2D ocean(long seed, int min, int max) {return null;}
}
