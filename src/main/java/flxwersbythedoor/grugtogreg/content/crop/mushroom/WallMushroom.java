package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.tags.ITag;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.joml.Vector2i;

import java.util.Map;

public class WallMushroom extends MushroomBlock {
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
	public static final Map<Direction, VoxelShape> SHAPES = Map.of(
			Direction.NORTH, Block.box(4.0, 4.0, 8.0, 12.0, 12.0, 16.0),
			Direction.WEST, Block.box(8.0, 4.0, 4.0, 16.0, 12.0, 12.0),
			Direction.EAST, Block.box(0.0, 4.0, 4.0, 8.0, 12.0, 12.0),
			Direction.SOUTH, Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 8.0)
	);

	protected WallMushroom(ExtendedProperties pProperties, int grow, int die, boolean prefersDark, int maxLight, int spreadChance, Vector2i spreadArea, TagKey<Block> supportTag) {
		super(pProperties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, supportTag);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}
	protected WallMushroom(int grow, int die, boolean prefersDark, int maxLight, int spreadChance, Vector2i spreadArea, TagKey<Block> supportTag) {
		super(defaultProps, grow, die, prefersDark, maxLight, spreadChance, spreadArea, supportTag);
	}
	protected WallMushroom(ExtendedProperties pProperties, int grow, int die, boolean prefersDark, int maxLight, int spreadChance, Vector2i spreadArea) {
		this(pProperties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, null);
	}
	protected WallMushroom(int grow, int die, boolean prefersDark, int maxLight, int spreadChance, Vector2i spreadArea) {
		this(defaultProps, grow, die, prefersDark, maxLight, spreadChance, spreadArea, null);
	}

	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		return SHAPES.get(pState.getValue(FACING));
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction d = state.getValue(FACING);
		BlockPos b = pos.relative(d.getOpposite());
		BlockState s = level.getBlockState(b);
		return (supportTag == null || s.is(supportTag)) && s.isFaceSturdy(level, b, d);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		BlockState state = this.defaultBlockState();
		LevelReader level = pContext.getLevel();
		BlockPos pos = pContext.getClickedPos();
		Direction[] ds = pContext.getNearestLookingDirections();
		for (Direction d : ds) {
			if (d.getAxis().isHorizontal()) {
				state = state.setValue(FACING, d.getOpposite());
				if (!level.getBlockState(pos.relative(d)).canBeReplaced(pContext) && state.canSurvive(level, pos)) {
					return state;
				}
			}
		}
		return null;
	}

	@Override
	protected BlockState getStateForGrowth(@Range(from = 0, to = 2) int age, BlockState currentState, ServerLevel level, BlockPos pos) {
		if (currentState.canSurvive(level, pos)) return currentState;
		BlockState state = this.defaultBlockState();
		for (Direction dir : FACING.getPossibleValues()) {
			if (state.setValue(FACING, dir).canSurvive(level, pos)) {
				return state.setValue(AGE, age);
			}
		}
		return null;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> state) {
		super.createBlockStateDefinition(state);
		state.add(FACING);
	}
}
