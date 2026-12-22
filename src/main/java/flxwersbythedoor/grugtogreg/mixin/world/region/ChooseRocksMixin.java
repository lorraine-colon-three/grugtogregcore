package flxwersbythedoor.grugtogreg.mixin.world.region;

import net.dries007.tfc.world.layer.TFCLayers;
import net.dries007.tfc.world.region.Region;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = net.dries007.tfc.world.region.ChooseRocks.class, remap = false)
public class ChooseRocksMixin {
	public static final int OCEAN = 0;
	public static final int VOLCANIC = 1;
	public static final int LAND = 2;
	public static final int UPLIFT = 3;

	@Inject(
			method = "findClosestType",
			at = @At("RETURN")
	)
	private void findClosestType(Region region, Region.Point center, int index, CallbackInfoReturnable<Integer> cir)
	{
		int type = center.land() ? LAND : OCEAN, minDist = Integer.MAX_VALUE;
		for (int dx = -2; dx <= 2; dx++)
		{
			for (int dz = 0; dz <= 2; dz++)
			{
				final int offset = region.offset(index, dx, dz);
				final int dist = Math.abs(dx) + Math.abs(dz);
				if (offset != -1 && dist < minDist)
				{
					final Region.Point point = region.data()[offset];
					if (point != null)
					{
						if (point.island() && dist < 4)
						{
							type = VOLCANIC;
							minDist = dist;
						}
						else if ((point.mountain() || point.coastalMountain()) && dist < 3)
						{
							if (
									point.biome == TFCLayers.VOLCANIC_MOUNTAIN_LAKE ||
									point.biome == TFCLayers.VOLCANIC_MOUNTAINS ||
									point.biome == TFCLayers.VOLCANIC_OCEANIC_MOUNTAINS ||
									point.biome == TFCLayers.VOLCANIC_OCEANIC_MOUNTAIN_LAKE
							) {
								type = VOLCANIC;
							} else {
								type = UPLIFT;
							}
							minDist = dist;
						}
					}
				}
			}
		}
		cir.setReturnValue(type);
	}
}
