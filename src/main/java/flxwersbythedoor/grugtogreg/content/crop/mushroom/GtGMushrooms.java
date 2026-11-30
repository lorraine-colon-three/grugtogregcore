package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

import static flxwersbythedoor.grugtogreg.content.crop.mushroom.GroundMushroom.defaultProps;

public enum GtGMushrooms {
	BUTTON(new GroundMushroom(defaultProps,true, 1)),
	FLY_AGARIC(new GroundMushroom(defaultProps,false, 4, 4, 3))
	;

	public final MushroomBlock mushroom;

	private GtGMushrooms(MushroomBlock mushroom) {
		this.mushroom = mushroom;
	}
}
