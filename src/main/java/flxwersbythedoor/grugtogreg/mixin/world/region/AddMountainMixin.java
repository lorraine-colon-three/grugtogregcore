package flxwersbythedoor.grugtogreg.mixin.world.region;

import net.dries007.tfc.world.region.AddMountains;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = AddMountains.class, remap = false)
public class AddMountainMixin {
	@ModifyConstant(
			method = "placeRange",
			constant = @Constant(
					ordinal = 1
			)
	)
	private int placeRange(int maxSize) {
		return maxSize * 2 + 20;
	}

}
