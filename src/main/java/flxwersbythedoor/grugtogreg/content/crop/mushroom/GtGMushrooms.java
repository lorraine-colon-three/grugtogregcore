package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.minecraft.tags.BlockTags;
import org.joml.Vector2i;

import java.lang.Enum;

import static flxwersbythedoor.grugtogreg.content.crop.mushroom.GroundMushroom.defaultProps;

public enum GtGMushrooms {
	// these values are kinda arbitrary so i want to sometime go through and touch them up to be more in-line with reality (as much as they can be)
	// most will probably just have the minimal amount of params as a placeholder
	// chanterelle, morel, destroying angel, shiitake, giant puffball, conk, oyster, chicken of the woods, enoki (uses the vriesea model)
	BUTTON(BuildShroom.createGround().rule(3, 4).spread(1).scotophilic(15)),
	FLY_AGARIC(BuildShroom.createGround().rule(4, 4).spread(3, 2, 1)),
	INDIGO_MILKCAP(BuildShroom.createGround().rule(2, 3).spread(2, 1, 1)),
	POLYPORE(BuildShroom.createWall().rule(3, 3).spread(1, 1, 2))

		//	new WallMushroom(3, 4, false, -1, 1, new Vector2i(1, 2), BlockTags.LOGS)),
	;

	public final BuildShroom mushroom;

	GtGMushrooms(BuildShroom mushroom) {
		this.mushroom = mushroom;
	}
}
