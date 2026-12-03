package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.util.climate.ClimateRange;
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
import org.joml.Vector2i;

/*
	Another thing for specifically ground mushrooms I'd like to do is adding some way to control
	what blocks they can grow on or prefer to grow on (i.e. they have a higher chance to grow
	on the specified blocks than others). There could also be some universal mushroom-growing
	blocks that all mushrooms spread faster on/to.
*/
public class GroundMushroom extends MushroomBlock {

	public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

	protected GroundMushroom(
			ExtendedProperties pProperties,
			int grow,
			int die,
			boolean prefersDark,
			int maxLight,
			int spreadChance,
			Vector2i spreadArea,
			Vector2i checkOffset,
			TagKey<Block> supportTag,
			ClimateRange climate
	) {
		super(pProperties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, checkOffset, supportTag, climate);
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

	protected static BuildShroom.BuildGroundMushroom create() {
		return new BuildShroom.BuildGroundMushroom();
	}
}
