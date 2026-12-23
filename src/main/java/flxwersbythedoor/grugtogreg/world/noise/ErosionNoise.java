package flxwersbythedoor.grugtogreg.world.noise;

import it.unimi.dsi.fastutil.HashCommon;
import net.dries007.tfc.world.noise.FastNoiseLite;
import net.dries007.tfc.world.noise.Noise2D;

import net.dries007.tfc.world.noise.FastNoiseLite.Vector2;
import org.jetbrains.annotations.Range;

import net.minecraft.util.Mth;

/**
 * Rewrite of the old ErosionFilter class.<br>
 * Original code at <a href="https://www.shadertoy.com/view/wXcfWn">this ShaderToy</a>. (Licenses below) <br>
 * Code partly based on or from
 * <a href="https://github.com/Therighthon/TerraFirmaCraft/blob/PhacelleNoiseTest/src/main/java/net/dries007/tfc/world/noise/ErosionNoise.java#L174">this fork of TerraFirmaCraft</a>
 * by Therighthon.<br><br>
 * Advanced Terrain Erosion Filter copyright (c) 2025 Rune Skovbo Johansen
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file,
 * You can obtain one at <a href="https://mozilla.org/MPL/2.0/">mozilla.org/MPL/2.0</a>.<br><br>
 * Phacelle Noise function copyright (c) 2025 Rune Skovbo Johansen
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file,
 * You can obtain one at <a href="https://mozilla.org/MPL/2.0/">mozilla.org/MPL/2.0</a>.
 */
public class ErosionNoise {

	public static Noise2D erodedNoise(long seed, Noise2D input, double inputAmplitude) {
		return (x, y) -> {
			final double inputHeight = input.noise(x, y);
			final Vector2 slope = new Vector2(
					0.5 * (input.noise(x + 1, y) - input.noise(x - 1, y)),
					0.5 * (input.noise(x, y + 1) - input.noise(x, y - 1))
			);
			final double fadeTarget = Mth.clamp(inputHeight / (0.6 * inputAmplitude), -1, 1);

			final double erosionStrength = 0.22;
			final double erosionGullyWeight = 0.5;
			final double erosionDetail = 1.5;
			final double[] erosionRounding = {0.1, 0.0, 0.1, 2.0};
			final double[] erosionOnset = {1.25, 1.25, 2.8, 1.5};
			final Vector2 assumedSlope = new Vector2(0.7, 0.5);
			final double erosionScale = 64;
			final int octaves = 3;
			final double lacunarity = 2.0;
			final double gain = 0.5;
			final double cellScale = 0.07;
			final double normalization = 0.5;

			return erosionFilter(
					new Vector2(x, y), inputHeight, slope, fadeTarget,
					erosionStrength, erosionGullyWeight, erosionDetail,
					erosionRounding[0], erosionRounding[1], erosionRounding[2], erosionRounding[3],
					erosionOnset[0], erosionOnset[1], erosionOnset[2], erosionOnset[3],
					assumedSlope, erosionScale, octaves, lacunarity, gain, cellScale, normalization, seed);
		};
	}

	/**
	 *
	 * @param point The {@link net.dries007.tfc.world.noise.FastNoiseLite.Vector2} coordinates of the point to be filtered.
	 * @param height The height at the specified point.
	 * @param slope A {@link net.dries007.tfc.world.noise.FastNoiseLite.Vector2} value representing the slope at the specified point.
	 * @param fadeTarget
	 * @param strength The strength of the erosion effect.
	 * @param gullyWeight The magnitude of the gullies from 0.0 to 1.0.<br>
	 *                    A value of 0.0 produces sharper peaks and valleys, but almost no gullies.
	 *                    A value of 1.0 produces full gullies but rounded peaks and valleys.
	 * @param detail How detailed the erosion should be. Lower values restrict the effect of high-frequency erosion to steeper slopes.
	 * @param rX The rounding of ridges.
	 * @param rY The rounding of creases.
	 * @param rZ Multiplier applied to the input height to correct for differences in the input height and the gully height.
	 * @param rW Multiplier applied to each octave of gullies.
	 * @param oX Onset of the initial height function.
	 * @param oY Onset of each gully octave.
	 * @param oZ Onset of the initial height function used for the RidgeMap.
	 * @param oW Onset of each gully octave usedfor the RidgeMap.
	 * @param assumedSlope A {@link net.dries007.tfc.world.noise.FastNoiseLite.Vector2} value where: <br>
	 *                     <b>x</b> is the assumed slope to be used.
	 *                     <b>y</b> is the amount to override the actual slope. (0.0 to 1.0)
	 * @param scale The horizontal and vertical scale of the erosion.
	 * @param octaves The octaves of the erosion noise.
	 * @param lacunarity The lacunarity controls the frequency of each octave compared to the last. A value of 2.0 means each octave is half as large as the last.
	 * @param gain The gain controls the scale of each octave compared to the previous.
	 * @param cellScale The scale of the cells used in the Phacelle noise.
	 * @param normalization The normalization value (between 0.0 and 1.0) applied to the Phacelle noise.
	 * @param seed
	 * @return the filtered height of the input point.
	 */
	public static double erosionFilter(
			Vector2 point, double height, Vector2 slope,
			double fadeTarget, double strength, @Range(from = 0, to = 1) double gullyWeight, double detail,
			double rX, double rY, double rZ, double rW,
			double oX, double oY, double oZ, double oW,
			Vector2 assumedSlope,
			double scale, int octaves, double lacunarity,
			double gain, double cellScale, double normalization,
			long seed
	) {
		strength *= scale;
		fadeTarget = Mth.clamp(fadeTarget, -1.0, 1.0);

		double initialHeight = height;
		Vector2 initialSlope = slope;
		double freq = 1.0 / (scale * cellScale);
		double slopeLength = Math.max(Math.sqrt(slope.x*slope.x + slope.y* slope.y), 1e-10);
		double magnitude = 0;
		double roundMult = 1;

		double rfi = Mth.lerp(rY, rX, Mth.clamp(fadeTarget + 0.5, 0, 1)) * rZ;
		double combi = powInv(smooth(slopeLength * oX, rfi * oX), 2);

		// ridgemap
		double rmc = powInv(slopeLength * oZ, 2);
		double rmft = fadeTarget;

		Vector2 gullySlope = new Vector2(
				Mth.lerp(slope.x, slope.x / slopeLength * assumedSlope.y, assumedSlope.x),
				Mth.lerp(slope.y, slope.y / slopeLength * assumedSlope.y, assumedSlope.x)
		);

		for (int i = 0; i < octaves; i++) {
			double[] pNoise = phacelle(
					new Vector2(point.x * freq, point.y * freq),
					new Vector2(
							safeNormalize(gullySlope.x, gullySlope.y)[0],
							safeNormalize(gullySlope.x, gullySlope.y)[1]
					),
					cellScale, 0.25, normalization,
					seed
			);
			Vector2 pInterp = new Vector2(pNoise[0], pNoise[1]);
			Vector2 pSide = new Vector2(pNoise[2], pNoise[3]);

			pSide.x *= -freq;
			pSide.y *= -freq;

			double sloping = Math.abs(pInterp.y);
			gullySlope.y += Math.signum(pInterp.y) * pSide.x * strength * gullyWeight;
			gullySlope.x += Math.signum(pInterp.y) * pSide.y * strength * gullyWeight;

			double gX = pInterp.x;
			double gY = pInterp.y * pSide.x;
			double gZ = pInterp.y * pSide.y;
			double fgX = Mth.lerp(fadeTarget, gX * gullyWeight, combi);
			double fgY = Mth.lerp(0, gY * gullyWeight, combi);
			double fgZ = Mth.lerp(0, gZ * gullyWeight, combi);
			height += fgX * strength;
			slope.x += fgZ * strength;
			slope.y += fgY * strength;
			magnitude += strength;

			fadeTarget += fgX;

			double rfo = Mth.lerp(rY, rX, Mth.clamp(pInterp.x + 0.5, 0, 1)) * roundMult;
			double newMask = powInv(smooth(sloping * oY, rfo * oY), 2);
			combi = powInv(combi, detail) * newMask;

			rmft = Mth.lerp(rmft, gX, rmc);
			double nrmc = powInv(sloping * oW, 2);
			rmc = rmc * nrmc;

			strength *= gain;
			freq *= lacunarity;
			roundMult *= rW;
		}

		return height;
	}

	private static double[] phacelle(
			Vector2 point, Vector2 normal,
			double freq, double offset, double norm,
			long seed
	) {
		Vector2 side = new Vector2(
				-normal.y * freq * Mth.TWO_PI,
				normal.x * freq * Mth.TWO_PI
		);
		offset *= Mth.TWO_PI;

		Vector2 intPoint = new Vector2(
				Math.floor(point.x),
				Math.floor(point.y)
		);
		Vector2 fractPoint = new Vector2(
				point.x - intPoint.x,
				point.y - intPoint.y
		);

		Vector2 d = new Vector2(0, 0);
		double wtS = 0;

		for (int oX = -1; oX <= 2; oX++) {
			for (int oY = -1; oY <= 2; oY++) {
				Vector2 gridPoint = new Vector2(intPoint.x + oX, intPoint.y + oY);

				Vector2 randomOffset = getRandOffsetFromCenter(seed, (int) gridPoint.x, (int) gridPoint.y);
				Vector2 v = new Vector2(
						fractPoint.x - oX - randomOffset.x,
						fractPoint.y - oY - randomOffset.y
				);

				double sqrDist = v.x * v.y + v.x * v.y;
				double wt = Math.exp(-sqrDist * 2);

				wt = Math.max(0, wt - 0.01111);
				wtS += wt;

				double wave = (v.x * v.y + side.x * side.y) + offset;

				d.x += Math.cos(wave) * wt;
				d.y += Math.sin(wave) * wt;
			}
		}

		Vector2 interpolated = new Vector2(d.x / wtS, d.y / wtS);
		double magnitude = Math.sqrt(interpolated.x * interpolated.y + interpolated.x * interpolated.y);
		magnitude = Math.max(1.0 - norm, magnitude);

		return new double[] {
				interpolated.x / magnitude,
				interpolated.y / magnitude,
				side.x, side.y
		};
	}

	private static double powInv(double b, double e) {
		return 1.0 - Math.pow(1.0 - Mth.clamp(b, 0, 1), e);
	}

	private static double smooth(double n, double smooth) {
		return n >= smooth ? n - 0.5 * smooth : 0.5 * n * n / smooth;
	}

	private static double[] safeNormalize(double x, double y) {
		double l = Math.sqrt(x*x+y*y);
		return Math.abs(l) > 0 ? new double[] {x / l, y / l} : new double[] {x, y};
	}

	/**
	 * Mirrors cell noise behavior above for getting cell centers from grid coordinates only<br>
	 * Modified from {@link FastNoiseLite#SingleCellular(int, double, double)}<br>
	 * <br>
	 * Method from <a href="https://github.com/Therighthon/TerraFirmaCraft/blob/PhacelleNoiseTest/src/main/java/net/dries007/tfc/world/noise/ErosionNoise.java#L174">this fork of TerraFirmaCraft</a> by Therighthon.
	 */
	public static FastNoiseLite.Vector2 getRandOffsetFromCenter(long seed, int cx, int cy)
	{
		final int primeX = 501125321;
		final int primeY = 1136930381;
		final int hash = FastNoiseLite.Hash(HashCommon.long2int(seed), cx * primeX, cy * primeY);
		final int idx = hash & (255 << 1);
		return new FastNoiseLite.Vector2(FastNoiseLite.RandVecs2D[idx] * 0.4, FastNoiseLite.RandVecs2D[idx | 1] * 0.4);
	}
}
