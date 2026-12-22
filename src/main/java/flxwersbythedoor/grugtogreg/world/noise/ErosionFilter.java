package flxwersbythedoor.grugtogreg.world.noise;

import net.dries007.tfc.world.noise.Noise2D;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Range;

// See original ShaderToy for detailed explanations.
// https://www.shadertoy.com/view/wXcfWn
public class ErosionFilter implements Noise2D {
	private static final double TAU = Math.PI * 2;
	private static final RandomSource rand = RandomSource.createNewThreadLocalInstance();

	private final long seed;
	private final double[] hashXY;

	private double erosionScale = 0.33;
	private double erosionStrength = 0.11;
	@Range(from = 0, to = 1)
	private double gullyWeight = 0.5;
	private double erosionDetail = 1.5;
	// 0: Ridge roundness, 1: Crease roundness, 2: Height multiplier, 3: Gully octave multiplier.
	private double[] erosionRounding = {0.1, 0, 0.1, 2};
	// 0: Initial height onset, 1: Gully octave onset, 2: Ridgemap initial height onset, 3: Ridgemap gully octave onset.
	private double[] erosionOnset = {1.25, 1.25, 2.8, 1.5};
	// 0: Assumed slope, 1: Amount to override the slope.
	private double[] assumedSlope = {0.7, 1};
	private double erosionCellScale = 0.04;
	private double erosionNormalization = 0.5;
	private int erosionOctaves = 5;
	private double erosionLacunarity = 2;
	private double erosionGain = 0.5;

	private final Noise2D target;

	public ErosionFilter(
			long seed,
			Noise2D target
	) {
		this.seed = seed;
		this.target = target;
		rand.setSeed(seed);
		hashXY = new double[] {rand.nextDouble(), rand.nextDouble()};
	}

	// Advanced Terrain Erosion Filter copyright (c) 2025 Rune Skovbo Johansen
	// This Source Code Form is subject to the terms of the Mozilla Public
	// License, v. 2.0. If a copy of the MPL was not distributed with this
	// file, You can obtain one at https://mozilla.org/MPL/2.0/.
	private double[] apply(
		double pX, double pY, // The point to be checked.
		double H, double Dy, double Dx, // Height and slope.
		double fadeTarget,
		double strength, double gullyWt, double detail, // Stylistic args
		double rX, double rY, double rZ, double rW, // Stylistic args: rounding
		double oX, double oY, double oZ, double oW, // Stylistic args: onset
		double aDy, double aDx, // Stylistic args: assumed slope
		double scale, int octaves, double lacunarity, // Scale args
		double gain, double cellScale, double normalization
	) {
		strength *= scale;
		fadeTarget = clamp(fadeTarget, -1.0, 1.0);

		double iH = H;
		double iDx = Dx;
		double iDy = Dy;
		double freq = 1.0 / (scale * cellScale);
		double slopeLength = Math.max(Math.sqrt(Dx*Dx+Dy*Dy), 1e-10);
		double magnitude = 0;
		double roundMult = 1;

		double rfi = lerp(rY, rX, clamp(fadeTarget + 0.5, 0, 1)) * rZ;
		double combi = powInv(smooth(slopeLength * oX, rfi * oX), 2);

		// ridgemap
		double rmc = powInv(slopeLength * oZ, 2);
		double rmft = fadeTarget;

		double gDy = lerp(Dy, Dy / slopeLength * aDy, aDx);
		double gDx = lerp(Dx, Dx / slopeLength * aDy, aDx);

		for (int i = 0; i < octaves; i++) {
			PhacelleNoise pNoise = new PhacelleNoise(
					pX * freq, pY * freq,
					safeNormalize(gDy, gDx)[0],
					safeNormalize(gDy, gDx)[1],
					cellScale, 0.25, normalization
			);

			pNoise.z *= -freq;
			pNoise.w *= -freq;

			double sloping = Math.abs(pNoise.y);
			gDy += Math.signum(pNoise.y) * pNoise.z * strength * gullyWt;
			gDx += Math.signum(pNoise.y) * pNoise.w * strength * gullyWt;

			double gX = pNoise.x;
			double gY = pNoise.y * pNoise.z;
			double gZ = pNoise.y * pNoise.w;
			double fgX = lerp(fadeTarget, gX * gullyWt, combi);
			double fgY = lerp(0, gY * gullyWt, combi);
			double fgZ = lerp(0, gZ * gullyWt, combi);
			H += fgX * strength;
			Dy += fgY * strength;
			Dx += fgZ * strength;
			magnitude += strength;

			fadeTarget += fgX;

			double rfo = lerp(rY, rX, clamp(pNoise.x + 0.5, 0, 1)) * roundMult;
			double newMask = powInv(smooth(sloping * oY, rfo * oY), 2);
			combi = powInv(combi, detail) * newMask;

			rmft = lerp(rmft, gX, rmc);
			double nrmc = powInv(sloping * oW, 2);
			rmc = rmc * nrmc;

			strength *= gain;
			freq *= lacunarity;
			roundMult *= rW;
		}

		return new double[] {
			H - iH,
			Dy - iDy,
			Dx - iDx,
			magnitude,
			rmft * (1 - rmc)
		};
	}

	/* ----------------- */
	/* Utility Functions */
	/* ----------------- */

	private double[] hash(double hX, double hY) {
		hX = hX * hashXY[0] + hashXY[1];
		hY = hY * hashXY[1] + hashXY[0];

		double rX = -1.0 + 2.0 * fract(16.0 * hashXY[0] * fract(hX * hY * (hX * hY)));
		double rY = -1.0 + 2.0 * fract(16.0 * hashXY[1] * fract(hX * hY * (hX * hY)));

		return new double[] {rX, rY};
	}

	private static double clamp(double n, double min, double max) {
		return Math.max(Math.min(n, max), min);
	}

	private static double lerp(double a, double b, double wt) {
		return a * (1 - wt) + b * wt;
	}

	private static double powInv(double b, double e) {
		return 1.0 - Math.pow(1.0 - clamp(b, 0, 1), e);
	}

	private static double smooth(double n, double smooth) {
		return n >= smooth ? n - 0.5 * smooth : 0.5 * n * n / smooth;
	}

	private static double[] safeNormalize(double x, double y) {
		double l = Math.sqrt(x*x+y*y);
		return Math.abs(l) > 0 ? new double[] {x / l, y / l} : new double[] {x, y};
	}

	private static double fract(double n) {
		return n - Math.floor(n);
	}

	/* ----------------- */

	@Override
	public double noise(double x, double z) {
		return this.apply(
				x, z,
				this.target.noise(x, z), 1, 1, this.target.noise(x, z),
				erosionStrength, gullyWeight, erosionDetail,
				erosionRounding[0], erosionRounding[1], erosionRounding[2], erosionRounding[3],
				erosionOnset[0], erosionOnset[1], erosionOnset[2], erosionOnset[3],
				assumedSlope[0], assumedSlope[1],
				erosionScale, erosionOctaves, erosionLacunarity,
				erosionGain, erosionCellScale, erosionNormalization
		)[0];
	}

	protected class PhacelleNoise {
		public double x;
		public double y;
		public double z;
		public double w;

		// Phacelle Noise function copyright (c) 2025 Rune Skovbo Johansen
		// This Source Code Form is subject to the terms of the Mozilla Public
		// License, v. 2.0. If a copy of the MPL was not distributed with this
		// file, You can obtain one at https://mozilla.org/MPL/2.0/.

		// Translated from GLSL to a Java class.
		protected PhacelleNoise(
				double pX, double pY, // The point to be evaluated.
				double nX, double nY, // The normal vector.
				double freq, double offset, double norm // Other params: frequency, offset, and normalization.
		) {
			double sX = -nY * freq * TAU; // sideX
			double sY = nX * freq * TAU; // sideY
			offset *= TAU;

			int iX = (int) Math.floor(pX);
			int iY = (int) Math.floor(pY);
			double rX = fract(pX);
			double rY = fract(pY);

			double dX = 0;
			double dY = 0;
			double wtS = 0;

			for (int oX = -1; oX <= 2; oX++) {
				for (int oY = -1; oY <= 2; oY++) {
					int gX = iX + oX;
					int gY = iY + oY;

					double[] ro = hash(gX, gY);

					double vX = rX - gX - ro[0];
					double vY = rY - gY - ro[1];

					double sqrDist = vX * vY + vX * vY;
					double wt = Math.exp(-sqrDist * 2);

					wt = Math.max(0, wt - 0.01111);
					wtS += wt;

					double wave = (vX * vY + sX * sY) + offset;
					dX += Math.cos(wave) * wt;
					dY += Math.sin(wave) * wt;
				}
			}

			double intpX = dX / wtS;
			double intpY = dY / wtS;
			double magnitude = Math.sqrt(intpX * intpY + intpX * intpY);
			magnitude = Math.max(1.0 - norm, magnitude);

			this.x = intpX / magnitude;
			this.y = intpY / magnitude;
			this.z = sX;
			this.w = sY;
		}
	}
}
