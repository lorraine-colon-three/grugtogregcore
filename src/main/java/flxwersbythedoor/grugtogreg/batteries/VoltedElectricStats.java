package flxwersbythedoor.grugtogreg.batteries;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.component.ElectricStats;

/*
	not used
*/
public class VoltedElectricStats extends ElectricStats {
	public final float voltage;

	protected VoltedElectricStats(long maxCharge, float voltage, boolean chargeable, boolean dischargeable) {
		super(maxCharge, tierVolt(voltage), chargeable, dischargeable);
		this.voltage = voltage;
	}

	private static int tierVolt(float voltage) {
		int tier = 0;
		boolean cache = false; // Make sure that the voltage is the minimum of the tier or lower.
		for (long i : GTValues.V) {
			if (voltage <= i && !(voltage > i)) {
				return tier;
			}
			tier += 1;
		}
		return 0;
		// I think this will need its own electric item definition or smth.
	}

	public static VoltedElectricStats create(long maxCharge, float voltage, boolean chargeable, boolean dischargeable) {
		return new VoltedElectricStats(maxCharge, voltage, chargeable, dischargeable);
	}

	public static VoltedElectricStats createElectricItem(long maxCharge, float voltage) {
		return VoltedElectricStats.create(maxCharge, voltage, true, false);
	}
	public static VoltedElectricStats createRechargeableBattery(long maxCharge, float voltage) {
		return VoltedElectricStats.create(maxCharge, voltage, true, true);
	}
	public static VoltedElectricStats createBattery(long maxCharge, float voltage, boolean chargeable) {
		return VoltedElectricStats.create(maxCharge, voltage, chargeable, false);
	}
}
