package flxwersbythedoor.grugtogreg;

import com.tterrag.registrate.Registrate;
import flxwersbythedoor.grugtogreg.content.GtGBE;
import flxwersbythedoor.grugtogreg.content.GtGBlocks;
import flxwersbythedoor.grugtogreg.content.GtGItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static flxwersbythedoor.grugtogreg.GrugToGreg.MODID;
@SuppressWarnings("deprecated")
@Mod(MODID)
public class GrugToGreg {
    public static final String MODID = "grugtogreg";
    public static final Registrate REGISTRATE = Registrate.create(MODID);
    public static final Logger LOGGER = LogManager.getLogger("Grug to Greg");

    public GrugToGreg() {
        GrugToGreg.init();

        GtGItems.register();
        GtGBlocks.init();
        GtGBE.register();
    }


    public static void init() {
        LOGGER.info("Evil lesbian tgirl activities initializing... BEWARE!!!", "Grug to Greg");

        final IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        GtGBlocks.BLOCKS.register(bus);
        GtGItems.ITEMS.register(bus);
    }
}
