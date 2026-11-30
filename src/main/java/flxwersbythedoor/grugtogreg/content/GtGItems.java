package flxwersbythedoor.grugtogreg.content;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.ItemMaterialInfo;
import com.gregtechceu.gtceu.api.item.component.ElectricStats;
import com.gregtechceu.gtceu.api.item.component.IItemComponent;
import com.tterrag.registrate.util.entry.ItemEntry;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import flxwersbythedoor.grugtogreg.batteries.VoltedElectricStats;
import flxwersbythedoor.grugtogreg.content.crop.mushroom.GroundMushroom;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import org.patryk3211.powergrid.electricity.battery.SimpleBatterySpec;

import static flxwersbythedoor.grugtogreg.GrugToGreg.MODID;
import static flxwersbythedoor.grugtogreg.GrugToGreg.REGISTRATE;

@SuppressWarnings("unused")
public class GtGItems {
	//public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MODID);
// --------------------- //
/* Electrical Components */
// --------------------- //
	// Batteries
	// EU ~= wattage
	public static ItemEntry<ComponentItem> VOLTAIC_PILE = REGISTRATE
		.item("voltaic_pile", ComponentItem::create)
		.lang("Voltaic Pile")
		.onRegister(attach(VoltedElectricStats.createBattery(8000, 3.8f, false)))
		.register();
	public static ItemEntry<ComponentItem> MEDIUM_ALKALINE_BATTERY = REGISTRATE
		.item("medium_alkaline_battery", ComponentItem::create)
		.lang("Medium Alkaline Battery")
		.onRegister(attach(VoltedElectricStats.createBattery(24000, 1.5f, false)))
		.register();

// --------------------- //
/* Misc					 */
// --------------------- //

	public static final ItemEntry<BlockItem> PORTOBELLO = REGISTRATE
			.item("mushroom/portobello", props -> new BlockItem(GtGBlocks.BUTTON.get(), props))
			.lang("Portobello Mushroom")
			.register();

// ------- //
/* Methods */
	public static <T extends ItemLike> NonNullConsumer<T> info(ItemMaterialInfo info) {
		return item -> ItemMaterialData.registerMaterialInfo(item, info);
	}

	public static <T extends ComponentItem> NonNullConsumer<T> attach(IItemComponent... c) {
		return item -> item.attachComponents(c);
	}

	public static void register() {}

// --------- //
/* Anonymous */

}
