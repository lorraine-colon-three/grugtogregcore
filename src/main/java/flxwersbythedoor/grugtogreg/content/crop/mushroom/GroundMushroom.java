package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Iterator;

/*
	I would like to rework the mushroom block classes to use my own abstract MushroomBlock.
	Another thing for specifically ground mushrooms I'd like to do is adding some way to control
	what blocks they can grow on or prefer to grow on (i.e. they have a higher chance to grow
	on the specified blocks than others). There could also be some universal mushroom-growing
	blocks that all mushrooms spread faster on/to.
*/
public class GroundMushroom extends MushroomBlock {
	protected final boolean prefersDark;
	final int spreadChance;
	final int grow;
	final int die;

	public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
	public static final int MAX_AGE = BlockStateProperties.MAX_AGE_2;

	protected static final Properties defaultProps = Properties.copy(Blocks.BROWN_MUSHROOM).sound(SoundType.FUNGUS);

	public GroundMushroom(Properties pProperties, ResourceKey<ConfiguredFeature<?, ?>> pFeature, boolean prefersDark, int spreadChance, int grow, int die) {
		super(pProperties, pFeature);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 1));
		this.prefersDark = prefersDark;
		this.spreadChance = spreadChance;
		this.grow = grow;
		this.die = die;
	}
	public GroundMushroom(Properties pProperties, boolean prefersDark, int spreadChance) {
		this(pProperties, null, prefersDark, spreadChance, 3, 4);
	}
	public GroundMushroom(Properties pProperties, boolean prefersDark, int spreadChance, int grow, int die) {
		this(pProperties, null, prefersDark, spreadChance, grow, die);
	}
	public GroundMushroom(Properties pProperties, boolean prefersDark) {
		this(pProperties, prefersDark, prefersDark ? 1 : 3);
	}
	public GroundMushroom(Properties pProperties, int spreadChance) {
		this(pProperties, false, spreadChance);
	}
	public GroundMushroom(Properties pProperties, boolean prefersDark, int grow, int die) {
		this(pProperties, prefersDark, prefersDark ? 1 : 3, grow, die);
	}
	public GroundMushroom(Properties pProperties, int spreadChance, int grow, int die) {
		this(pProperties, false, spreadChance, grow, die);
	}

	@Override
	public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {

		final int lightInfluence = this.prefersDark ? pLevel.getRawBrightness(pPos, 0) + 1 : 1;
		final int rand = pRandom.nextInt(lightInfluence * spreadChance);
		if (pState.getValue(AGE) == 0) {
			if (rand == 0) {
				pLevel.setBlock(pPos, this.stateDefinition.any().setValue(AGE, 1), 2);
			}
			return;
		}
		Iterator iterator = BlockPos.betweenClosed(
				pPos.offset(-1, -1, -1),
				pPos.offset(1,1,1)
		).iterator();
		int neighbors = 0;

		while (iterator.hasNext()) {
			BlockPos pos = (BlockPos) iterator.next();
			if (pLevel.getBlockState(pos).is(this)) {
				++neighbors;
			}
		}

		if (pState.getValue(AGE) == 2) {
			pLevel.destroyBlock(pPos, false);
		} else if (neighbors >= die) {
			pLevel.setBlock(pPos, this.stateDefinition.any().setValue(AGE, 2), 2);
		} else if (rand == 0) {
			if (neighbors <= grow && pState.getValue(AGE) != 0) {
				BlockPos pos1 = pPos.offset(
						pRandom.nextInt(3) - 1,
						pRandom.nextInt(3) - 1,
						pRandom.nextInt(3) - 1
				);

				if (pLevel.isEmptyBlock(pos1) && pState.canSurvive(pLevel, pos1)) {
					pLevel.setBlock(pos1, this.stateDefinition.any().setValue(AGE, 0), 2);
				}
			} else if (pState.getValue(AGE) == 0) {
				pLevel.setBlock(pPos, this.stateDefinition.any().setValue(AGE, 1), 2);
			}
		}
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader pLevel, BlockPos pPos, BlockState pState, boolean pIsClient) {
		return false;
	}

	@Override
	public boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos) {
		BlockPos blockpos = pPos.below();
		BlockState blockstate = pLevel.getBlockState(blockpos);
		if (blockstate.is(BlockTags.MUSHROOM_GROW_BLOCK) || (!prefersDark && blockstate.canSustainPlant(pLevel, blockpos, Direction.UP, this))) {
			return true;
		} else {
			return pLevel.getRawBrightness(pPos, 0) < 13 && blockstate.canSustainPlant(pLevel, blockpos, Direction.UP, this);
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		super.createBlockStateDefinition(b);
		b.add(AGE);
	}
}
