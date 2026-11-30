package flxwersbythedoor.grugtogreg;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.forge.GTCapability;
import com.tterrag.registrate.Registrate;
import flxwersbythedoor.grugtogreg.content.GtGBE;
import flxwersbythedoor.grugtogreg.content.GtGBlocks;
import flxwersbythedoor.grugtogreg.content.GtGItems;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.Mod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static flxwersbythedoor.grugtogreg.GrugToGreg.MODID;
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
    }
}
