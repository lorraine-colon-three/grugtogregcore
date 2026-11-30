package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.minecraft.world.level.block.MushroomBlock;

import static flxwersbythedoor.grugtogreg.content.crop.mushroom.GroundMushroom.defaultProps;

public enum GtGMushrooms {
	// these values are kinda arbitrary so i want to sometime go through and touch them up to be more in-line with reality (as much as they can be)
	// most will probably just have the minimal amount of params as a placeholder
	// mushrooms with an empty comment before them don't have assets, likewise with fully commented-out mushrooms
	BUTTON(new GroundMushroom(defaultProps,true, 1)),
	FLY_AGARIC(new GroundMushroom(defaultProps,false, 4, 3)),
	/**/ MOREL(new GroundMushroom(defaultProps,false, 5, 2, 3)),
	/**/ CHANTERELLE(new GroundMushroom(defaultProps, true)),
	/**/ DESTROYING_ANGEL(new GroundMushroom(defaultProps, true, 1)),
	/**/ SHIITAKE(new GroundMushroom(defaultProps, false)),
	/**/ PUFFBALL(new GroundMushroom(defaultProps, false, 2, 5, 6)),
	/**/ GIANT_PUFFBALL(new GroundMushroom(defaultProps, false, 2, 1, 2)), // will have a 3d model
	/**/ INDIGO_MILKCAP(new GroundMushroom(defaultProps, true)) // honestly only adding this cause of the novelty
	//TRUFFLE(), // truffles should be a new type of mushroom that is a soil block
	//CHICKEN(), // chicken of the woods; also will need its own mushroom class for growing on the side of trees
	//CONK(), // artist's conk; rework of the tfc artist's conk
	//POLYPORE(), // beefsteak polypore
	//OYSTER(),
	;

	public final MushroomBlock mushroom;

	private GtGMushrooms(MushroomBlock mushroom) {
		this.mushroom = mushroom;
	}
}
