package flxwersbythedoor.content.crop.mushroom;

// fill in the appropriate imports

/*
This class shouldnt extend the vanilla MushroomBlock because the second param of the constructor is
ResourceKey<ConfiguredFeature<?, ?>> pFeature, which would always be null.
*/
public abstract class MushroomBlock() extends /* something */ {
  protected final int spreadChance;
  protected final Vector3d spreadArea; // Centered on the mushroom.
  
  protected final int grow; // Mushrooms may grow if there are this many or fewer mushrooms in the area.
  protected final int die; // Mushrooms die if there are this many or more mushrooms in the area.
  protected final boolean prefersDark; // Whether or not light levels affect mushroom spreading.
  protected final int maxLight; // The max light level allowed for a mushroom to survive/propagate.

  public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

  protected static final Properties defaultProps = Properties.copy()

  // I'm tempted to make a MushroomBehavior class that uses builders or whatever instead of everything going straight to the constructor.
  protected MushroomBlock(Properties pProperties, int grow, int die, boolean prefersDark, int maxLight, int spreadChance, Vector3d spreadArea) {
    super(pProperties);
    this.grow = grow;
    this.die = die;
    this.prefersDark = prefersDark;
    this.maxLight = maxLight;
    this.spreadChance = spreadChance;
    this.spreadArea = spreadArea;
  }
  
  public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
    
  }

  public boolean isValidBonemealTarget() {
    return false;
  }

  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> state) {
    super.createBlockStateDefinition(state);
    state.add(AGE);
  }
}
