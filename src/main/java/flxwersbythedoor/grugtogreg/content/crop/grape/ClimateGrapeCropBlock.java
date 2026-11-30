package flxwersbythedoor.grugtogreg.content.crop.grape;

import com.github.ysbbbbbb.kaleidoscopetavern.block.plant.GrapeCropBlock;
import com.github.ysbbbbbb.kaleidoscopetavern.block.plant.GrowPerTickProbability;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.util.climate.ClimateRange;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ToolActions;

import java.util.function.Supplier;

public class ClimateGrapeCropBlock extends GrapeCropBlock {
	private final Supplier<ClimateRange> climate;
	private final Supplier<ItemStack> shearResult;

	public ClimateGrapeCropBlock(GrowPerTickProbability probability, Supplier<ItemStack> shearResult, Supplier<ClimateRange> climate) {
		super(probability, shearResult);
		this.shearResult = shearResult;
		this.climate = climate;
	}

	public ClimateGrapeCropBlock(BlockBehaviour.Properties properties, GrowPerTickProbability probability, Supplier<ClimateRange> climate, Supplier<ItemStack> shearResult) {
		super(properties, probability, shearResult);
		this.registerDefaultState((BlockState) ((BlockState) this.stateDefinition.any()).setValue(AGE, 0));
		this.shearResult = shearResult;
		this.climate = climate;
	}

	public ClimateRange getClimateRange() {
		return climate.get();
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (checkClimate(state, level, pos, this.climate.get())) {
			super.randomTick(state, level, pos, random);
		}
	}

	public boolean checkClimate(BlockState state, ServerLevel level, BlockPos pos, ClimateRange range) {
		float temp = Climate.getTemperature(level, pos);
		float rainfall = Climate.getRainfall(level, pos);

		if (range.checkBoth((int) Math.floor(rainfall), temp, false)) {
			return true;
		}
		return false;
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
		return false;
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
		return false;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		ItemStack heldItem = player.getItemInHand(hand);
		if (heldItem.canPerformAction(ToolActions.SHEARS_HARVEST) && this.isMaxAge(state)) {
			level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
			Block.popResource(level, pos, (ItemStack)this.shearResult.get());

			heldItem.hurtAndBreak(1, player, (p) -> {
				p.broadcastBreakEvent(hand);
			});
			player.playSound(SoundEvents.BEEHIVE_SHEAR);
			return InteractionResult.SUCCESS;
		} else {
			return super.use(state, level, pos, player, hand, hitResult);
		}
	}
}
