package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.plant.TFCBushBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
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
import net.minecraftforge.registries.tags.ITag;
import org.jetbrains.annotations.Range;
import org.joml.Vector2i;

import javax.annotation.Nullable;
import java.util.Iterator;

public abstract class MushroomBlock extends TFCBushBlock {
  protected static final float AABB_OFFSET = 3.0F;
  protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

  protected final int spreadChance;
  /**
  * A {@link org.joml.Vector2i} that defines the horizontal and vertical radii of the mushroom's spread area.
  * Unless {@link flxwersbythedoor.grugtogreg.content.crop.mushroom.MushroomBlock.checkOffset} is specified, this is used when both checking and placing.
  */
  protected final Vector2i spreadArea;
  /**
  * This {@link org.joml.Vector2i}, if specified, is added to {@link flxwersbythedoor.grugtogreg.content.crop.mushroom.MushroomBlock.spreadArea} while checking nearby mushrooms.
  */
  protected final Vector2i checkOffset;
  
  /**
  * Mushrooms may grow if there are this many or fewer mushrooms in the area.
  */
  protected final int grow;
  /**
  * Mushrooms die if there are this many or more mushrooms in the area.
  */
  protected final int die;
  /**
  * Whether or not light levels affect mushroom spreading.
  */
  protected final boolean prefersDark;
  /**
  * The max light level allowed for a mushroom to survive/propagate.
  */
  protected final int maxLight;

  /**
  * If a support tag is specified, then the mushroom can only survive on entries of that tag.
  */
  @Nullable
  protected final TagKey<Block> supportTag;
  /**
  * Mushrooms with a climate range will only spread if in the given range.
  */
  @Nullable
  protected final ClimateRange climate;

  public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

  protected static final ExtendedProperties defaultProps = ExtendedProperties.of(Properties.copy(Blocks.BROWN_MUSHROOM)).sound(SoundType.FUNGUS);

  /**
  * The default constructor for {@Link}
  */
  @Deprecated
  protected MushroomBlock(
    ExtendedProperties pProperties,
    int grow,
    int die,
    boolean prefersDark,
    int maxLight,
    int spreadChance,
    Vector2i spreadArea,
    TagKey<Block> supportTag
  ) {
    super(pProperties);
    this.grow = grow;
    this.die = die;
    this.prefersDark = prefersDark;
    this.maxLight = prefersDark ? maxLight : -1;
    this.spreadChance = spreadChance;
    this.spreadArea = spreadArea;
    this.supportTag = supportTag;
  }
  @Deprecated
  protected MushroomBlock(ExtendedProperties pProperties, int grow, int die, int spreadChance, Vector2i spreadArea) {
    this(pProperties, grow, die, false, -1, spreadChance, spreadArea, null);
  }

  protected MushroomBlock(Builder builder) {
    this();
  }

  @Override
  public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
    pState = getStateForGrowth(0, pState, pLevel, pPos);
    final int lightInfluence = this.prefersDark ? pLevel.getRawBrightness(pPos, 0) + 1 : 1;
    final int rand = pRandom.nextInt(lightInfluence * spreadChance);
    if (pState.getValue(AGE) == 0) {
      if (rand == 0) {
        pLevel.setBlock(pPos, getStateForGrowth(0, pState, pLevel, pPos), 2);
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
      pLevel.setBlock(pPos, getStateForGrowth(2, pState, pLevel, pPos), 2);
    } else if (rand == 0) {
      if (neighbors <= grow && pState.getValue(AGE) != 0) {
        BlockPos pos1 = randPos(pPos, pRandom);

        if (pLevel.isEmptyBlock(pos1) && pState.canSurvive(pLevel, pos1)) {
          pLevel.setBlock(pos1, getStateForGrowth(0, pState, pLevel, pPos), 2);
        }
      } else if (pState.getValue(AGE) == 0) {
        pLevel.setBlock(pPos, getStateForGrowth(1, pState, pLevel, pPos), 2);
      }
    }
  }

  protected BlockState getStateForGrowth(@Range(from=0, to=2) int age, BlockState currentState, ServerLevel level, BlockPos pos) {
    return this.withPropertiesOf(currentState).setValue(AGE, age);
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

  @Override
  public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return SHAPE;
  }

  @Override
  protected boolean mayPlaceOn(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
    return pState.isSolidRender(pLevel, pPos) && ((supportTag != null) ? pState.is(supportTag) : true);
  }

  protected static class Builder {
    
  }
}
