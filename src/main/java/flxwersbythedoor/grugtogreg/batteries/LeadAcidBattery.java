package flxwersbythedoor.grugtogreg.batteries;

import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import flxwersbythedoor.grugtogreg.content.GtGBE;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.patryk3211.powergrid.electricity.base.HorizontalElectricBlock;
import org.patryk3211.powergrid.electricity.base.IDecoratedTerminal;
import org.patryk3211.powergrid.electricity.base.TerminalBoundingBox;
import org.patryk3211.powergrid.electricity.battery.AbstractBatteryBlock;
import org.patryk3211.powergrid.electricity.battery.BatteryBlockEntity;
import org.patryk3211.powergrid.electricity.battery.BatterySpec;

public class LeadAcidBattery extends AbstractBatteryBlock {
	protected BatterySpec spec;

	public static final DirectionProperty HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;

	private static final TerminalBoundingBox[] NORTH_TERMINALS = new TerminalBoundingBox[] {
			new TerminalBoundingBox(IDecoratedTerminal.POSITIVE, 9.5, 5, 7, 10.5, 6, 9)
					.withColor(IDecoratedTerminal.RED),
			new TerminalBoundingBox(IDecoratedTerminal.NEGATIVE, 5.5, 5, 7, 6.5, 6, 9)
					.withColor(IDecoratedTerminal.BLUE)
	};

	private static final VoxelShape NORTH_BOX = box(5, 0, 6, 11, 5, 10);

	public LeadAcidBattery(Properties settings) {
		super(settings);
		setTerminalCollection(HorizontalElectricBlock.horizontalNorthTerminals(this, NORTH_TERMINALS, NORTH_BOX));
	}

	public static <T extends LeadAcidBattery, P> NonNullUnaryOperator<BlockBuilder<T, P>> setSpec(BatterySpec spec) {
		return b -> b.onRegister(block -> block.spec = spec);
	}

	@Override
	public BatterySpec getSpec() {
		return spec;
	}

	@Override
	public Class getBlockEntityClass() {
		return LeadAcidBatteryEntity.class;
	}

	@Override
	public BlockEntityType getBlockEntityType() {
		return GtGBE.PB_BATTERY_BE.get();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(HORIZONTAL_FACING);
	}
}
