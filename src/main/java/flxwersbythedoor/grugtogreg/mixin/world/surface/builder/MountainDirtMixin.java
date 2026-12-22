package flxwersbythedoor.grugtogreg.mixin.world.surface.builder;

import net.dries007.tfc.world.surface.builder.MountainSurfaceBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MountainSurfaceBuilder.class)
public class MountainDirtMixin {
	@ModifyVariable(
			method = "buildSurface",
			remap = false,
			at = @At("STORE")
	)
	public double raiseDirt(double h) {
		return h - 90;
	}
}
