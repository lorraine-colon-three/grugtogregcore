package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.plant.TFCBushBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector2i;

import java.util.Iterator;

public abstract class MushroomBlock extends TFCBushBlock {
  protected static final float AABB_OFFSET = 3.0F;
  protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

  protected final int spreadChance;
  protected final Vector2i spreadArea; // Horizontal and vertical radii of the spread area, NOT the exact size.
  
  protected final int grow; // Mushrooms may grow if there are this many or fewer mushrooms in the area.
  protected final int die; // Mushrooms die if there are this many or more mushrooms in the area.
  protected final boolean prefersDark; // Whether or not light levels affect mushroom spreading.
  protected final int maxLight; // The max light level allowed for a mushroom to survive/propagate.

  public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

  protected static final ExtendedProperties defaultProps = ExtendedProperties.of(Properties.copy(Blocks.BROWN_MUSHROOM)).sound(SoundType.FUNGUS);

  // I'm tempted to make a MushroomBehavior class that uses builders or whatever instead of everything going straight to the constructor.
  protected MushroomBlock(ExtendedProperties pProperties, int grow, int die, boolean prefersDark, int maxLight, int spreadChance, Vector2i spreadArea) {
    super(pProperties);
    this.grow = grow;
    this.die = die;
    this.prefersDark = prefersDark;
    this.maxLight = prefersDark ? maxLight : -1;
    this.spreadChance = spreadChance;
    this.spreadArea = spreadArea;
  }
  protected MushroomBlock(ExtendedProperties pProperties, int grow, int die, int spreadChance, Vector2i spreadArea) {
    this(pProperties, grow, die, false, -1, spreadChance, spreadArea);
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
    Iterator<BlockPos> iterator = iterator(pPos);
    int neighbors = 0;

    while (iterator.hasNext()) {
      BlockPos pos = iterator.next();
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
        BlockPos pos1 = randPos(pPos, pRandom);

        if (pLevel.isEmptyBlock(pos1) && pState.canSurvive(pLevel, pos1)) {
          pLevel.setBlock(pos1, this.stateDefinition.any().setValue(AGE, 0), 2);
        }
      } else if (pState.getValue(AGE) == 0) {
        pLevel.setBlock(pPos, this.stateDefinition.any().setValue(AGE, 1), 2);
      }
    }
  }

  private Iterator<BlockPos> iterator(BlockPos pos) {
    int h = spreadArea.x;
    int v = spreadArea.y;
    return BlockPos.betweenClosed(pos.offset(-h, -v, -h), pos.offset(h, v, h)).iterator();
  }

  private BlockPos randPos(BlockPos pos, RandomSource rand) {
    int h = spreadArea.x;
    int v = spreadArea.y;
    return pos.offset(
            rand.nextInt(h*2+1) - h,
            rand.nextInt(v*2+1) - v,
            rand.nextInt(h*2+1) - h
    );
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> state) {
    super.createBlockStateDefinition(state);
    state.add(AGE);
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    return level.getRawBrightness(pos, 0) < maxLight;
  }

  public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return SHAPE;
  }

  protected boolean mayPlaceOn(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
    return pState.isSolidRender(pLevel, pPos);
  }
}
