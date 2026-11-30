package flxwersbythedoor.grugtogreg.batteries;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.electricity.battery.BatteryBlockEntity;

import javax.annotation.Nullable;

public class LeadAcidBatteryEntity extends BatteryBlockEntity {
	public LeadAcidBatteryEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public @Nullable ThermalBehaviour specifyThermalBehaviour() {
		return ThermalBehaviour.simple(this, 50, 0.75f);
	}
}
