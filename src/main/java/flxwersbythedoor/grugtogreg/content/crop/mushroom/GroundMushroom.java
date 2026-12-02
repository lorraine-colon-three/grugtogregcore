package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.tags.ITag;
import org.joml.Vector2i;

/*
	making my own abstract broke it :/
	Another thing for specifically ground mushrooms I'd like to do is adding some way to control
	what blocks they can grow on or prefer to grow on (i.e. they have a higher chance to grow
	on the specified blocks than others). There could also be some universal mushroom-growing
	blocks that all mushrooms spread faster on/to.
*/
public class GroundMushroom extends MushroomBlock {

	public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

	public GroundMushroom(ExtendedProperties pProperties, boolean prefersDark, int maxLight, int spreadChance, int grow, int die, Vector2i spreadArea, TagKey<Block> supportTag) {
		super(
				pProperties,
				grow,
				die,
				prefersDark,
				maxLight,
				spreadChance,
				spreadArea,
				supportTag
		);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	public GroundMushroom(ExtendedProperties ep, boolean pd, int ml, int sc, int g, int d, Vector2i sa) {
		this(ep, pd, ml, sc, g, d, sa, null);
	}
	public GroundMushroom(boolean pd, int ml, int sc, int g, int d, Vector2i sa) {
		this(defaultProps, pd, ml, sc, g, d, sa);
	}
	public GroundMushroom(ExtendedProperties p, int sc, int g, int d, Vector2i sa) {
		this(p, false, -1, sc, g, d, sa);
	}
	public GroundMushroom(int sc, int g, int d, Vector2i sa) {
		this(defaultProps, sc, g, d, sa);
	}

	@Override
	public boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos) {
		BlockPos blockpos = pPos.below();
		BlockState blockstate = pLevel.getBlockState(blockpos);
		if (blockstate.is(BlockTags.MUSHROOM_GROW_BLOCK) || (
			!prefersDark &&
			blockstate.canSustainPlant(pLevel, blockpos, Direction.UP, this)
		)) {
			return true;
		} else {
			return super.canSurvive(pState, pLevel, pPos) && blockstate.canSustainPlant(pLevel, blockpos, Direction.UP, this);
		}
	}

	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		return super.getShape(pState, pLevel, pPos, pContext);
	}
}
