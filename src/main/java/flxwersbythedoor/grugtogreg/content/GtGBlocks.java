package flxwersbythedoor.grugtogreg.content;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.tterrag.registrate.util.entry.BlockEntry;
import flxwersbythedoor.grugtogreg.batteries.LeadAcidBattery;
import flxwersbythedoor.grugtogreg.content.crop.mushroom.GtGMushrooms;
import flxwersbythedoor.grugtogreg.content.crop.mushroom.MushroomBlock;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.registry.RegistrationHelpers;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.patryk3211.powergrid.collections.ModdedDisplaySources;
import org.patryk3211.powergrid.electricity.battery.SimpleBatterySpec;

import java.lang.Enum;
import java.util.Map;
import java.util.function.Supplier;

import static flxwersbythedoor.grugtogreg.GrugToGreg.MODID;
import static flxwersbythedoor.grugtogreg.GrugToGreg.REGISTRATE;

public class GtGBlocks {
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);

	public static final BlockEntry<LeadAcidBattery> LEAD_ACID_BATTERY = REGISTRATE
			.block("lead-acid_battery", LeadAcidBattery::new)
			.lang("Lead-Acid Battery")
			.initialProperties(() -> Blocks.DAMAGED_ANVIL)
			.transform(LeadAcidBattery.setSpec(SimpleBatterySpec.ACID_BATTERY))
			//.transform(CThermal.maxPower(100, 0.75f))
			.transform(DisplaySource.displaySource(ModdedDisplaySources.BATTERY))
			.simpleItem()
			.register();

	// I'd prefer if the button mushroom item placed the mushroom at age 0, rather than 1.
	// I could also maybe just make it so all mushrooms by default place an age 0 block
	// and the portobello item can place an age 1 mushroom.
	public static final Map<GtGMushrooms, RegistryObject<Block>> MUSHROOM = Helpers.mapOfKeys(GtGMushrooms.class, type ->
		register("mushroom/" + type.name(), type.mushroom::build)
	);

	public static void init() {};


	private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> supp) {
		return RegistrationHelpers.registerBlock(GtGBlocks.BLOCKS, GtGItems.ITEMS, name, supp, block -> new BlockItem(block, new Item.Properties()));
	}


	private static ExtendedProperties dead() {
		return ExtendedProperties.of(MapColor.PLANT).noCollission().randomTicks().strength(0.4F).sound(SoundType.CROP).flammable(60, 30);
	}
}
