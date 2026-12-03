package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.minecraft.tags.BlockTags;
import org.joml.Vector2i;

import static flxwersbythedoor.grugtogreg.content.crop.mushroom.GroundMushroom.defaultProps;

public enum GtGMushrooms {
	// these values are kinda arbitrary so i want to sometime go through and touch them up to be more in-line with reality (as much as they can be)
	// most will probably just have the minimal amount of params as a placeholder
	//BUTTON(new GroundMushroom(true, 15, 1, 3, 4, new Vector2i(1,1))),
	BUTTON(GroundMushroom.create()
			.rule(3, 4)
			.scotophilic(15)
			.build()),
	FLY_AGARIC(new GroundMushroom(3, 4, 4, new Vector2i(2, 1))),
	// MOREL(new GroundMushroom(5, 9, 7, new Vector2i(3, 1))),
	// CHANTERELLE(new GroundMushroom()),
	// DESTROYING_ANGEL(new GroundMushroom(true, 13, 1, 3, 4, new Vector2i(1, 1))),
	// SHIITAKE(new GroundMushroom()),
	// GIANT_PUFFBALL(new GroundMushroom(4, 16, 12, new Vector2i(2, 1))), // will have a 3d model
	INDIGO_MILKCAP(new GroundMushroom(3, 2, 3, new Vector2i(1, 1))), // honestly only adding this cause of the novelty
	//TRUFFLE(), // truffles should be a new type of mushroom that is a soil block
	//CHICKEN(), // chicken of the woods; also will need its own mushroom class for growing on the side of trees
	POLYPORE(new WallMushroom(3, 4, false, -1, 1, new Vector2i(1, 2), BlockTags.LOGS)), // beefsteak polypore
	//CONK(), // artist's conk; rework of the tfc artist's conk
	//OYSTER(),
	;

	public final MushroomBlock mushroom;

	GtGMushrooms(MushroomBlock mushroom) {
		this.mushroom = mushroom;
	}
}
