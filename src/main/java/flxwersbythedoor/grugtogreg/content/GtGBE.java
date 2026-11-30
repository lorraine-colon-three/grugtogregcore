package flxwersbythedoor.grugtogreg.content;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import flxwersbythedoor.grugtogreg.batteries.LeadAcidBatteryEntity;
import org.patryk3211.powergrid.electricity.battery.BatteryBlockEntity;

import static flxwersbythedoor.grugtogreg.GrugToGreg.REGISTRATE;

public class GtGBE {

	public static final BlockEntityEntry<LeadAcidBatteryEntity> PB_BATTERY_BE = REGISTRATE
			.blockEntity("lead-acid_battery", LeadAcidBatteryEntity::new)
			.validBlock(GtGBlocks.LEAD_ACID_BATTERY)
			.register();

	public static void register() {};
}
