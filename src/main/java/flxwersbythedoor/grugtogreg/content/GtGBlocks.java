package flxwersbythedoor.grugtogreg.content;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.tterrag.registrate.util.entry.BlockEntry;
import flxwersbythedoor.grugtogreg.batteries.LeadAcidBattery;
import flxwersbythedoor.grugtogreg.content.crop.grape.DeadGrapeBlock;
import flxwersbythedoor.grugtogreg.content.crop.mushroom.GroundMushroom;
import flxwersbythedoor.grugtogreg.content.crop.mushroom.GtGMushrooms;
import flxwersbythedoor.grugtogreg.content.crop.mushroom.MushroomBlock;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import org.patryk3211.powergrid.collections.ModdedDisplaySources;
import org.patryk3211.powergrid.electricity.battery.SimpleBatterySpec;

import static flxwersbythedoor.grugtogreg.GrugToGreg.REGISTRATE;

public class GtGBlocks {
	//public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);

	public static final BlockEntry<LeadAcidBattery> LEAD_ACID_BATTERY = REGISTRATE
			.block("lead-acid_battery", LeadAcidBattery::new)
			.lang("Lead-Acid Battery")
			.initialProperties(() -> Blocks.DAMAGED_ANVIL)
			.transform(LeadAcidBattery.setSpec(SimpleBatterySpec.ACID_BATTERY))
			//.transform(CThermal.maxPower(100, 0.75f))
			.transform(DisplaySource.displaySource(ModdedDisplaySources.BATTERY))
			.simpleItem()
			.register();

	public static final BlockEntry<DeadGrapeBlock> ROTTEN_GRAPE = REGISTRATE
			.block("grape/rotten", prop -> new DeadGrapeBlock(dead()))
			.lang("Rotten Grapes")
			.register();
	/* public static final BlockEntry<ClimateGrapeCropBlock> TEST_GRAPE = REGISTRATE
			.block("grape/test", () -> new ClimateGrapeCropBlock(
					(state, level, pos, random) ->
							level.getBiome(pos).get().getBaseTemperature() > 1.0F ? 0.8F : 0.25F,
					() -> new ItemStack(ModItems.GOLD_GRAPE.get(), 3),
					new ClimateRange()
			))
			.register();*/
	// yeah i dont have a clue what im doing anymore

	// I'd prefer if the button mushroom item placed the mushroom at age 0, rather than 1.
	// I could also maybe just make it so all mushrooms by default place an age 0 block
	// and the portobello item can place an age 1 mushroom.
	public static final BlockEntry<MushroomBlock> BUTTON = REGISTRATE
			.block("mushroom/button", p -> GtGMushrooms.BUTTON.mushroom)
			.lang("Button Mushroom")
			.simpleItem()
			.register();
	public static final BlockEntry<MushroomBlock> FLY_AGARIC = REGISTRATE
			.block("mushroom/fly_agaric", p -> GtGMushrooms.FLY_AGARIC.mushroom)
			.lang("Fly Agaric Mushroom")
			.simpleItem()
			.register();
	public static final BlockEntry<MushroomBlock> INDIGO_MILKCAP = REGISTRATE
			.block("mushroom/indigo_milkcap", p -> GtGMushrooms.INDIGO_MILKCAP.mushroom)
			.lang("Indigo Milkcap Mushroom")
			.simpleItem()
			.register();
	public static final BlockEntry<MushroomBlock> POLYPORE = REGISTRATE
			.block("mushroom/polypore", p -> GtGMushrooms.POLYPORE.mushroom)
			.simpleItem()
			.register();

	public static void init() {};

	/*
	private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> supp) {
		return RegistrationHelpers.registerBlock(GtGBlocks.BLOCKS, GtGItems.ITEMS, name, supp, block -> new BlockItem(block, new Item.Properties()));
	}
	 */

	private static ExtendedProperties dead() {
		return ExtendedProperties.of(MapColor.PLANT).noCollission().randomTicks().strength(0.4F).sound(SoundType.CROP).flammable(60, 30);
	}
}
