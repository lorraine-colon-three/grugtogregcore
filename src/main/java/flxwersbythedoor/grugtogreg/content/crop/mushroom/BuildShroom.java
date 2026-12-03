package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.util.climate.ClimateRange;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.joml.Vector2i;

import javax.annotation.Nullable;

public class BuildShroom<T extends MushroomBlock> {
	private final BuildShroom<T> BUILDER = this;

	private ExtendedProperties properties = T.defaultProps;

	private int spreadChance = 3;
	private Vector2i spreadArea = new Vector2i(1, 1);
	private Vector2i checkOffset = new Vector2i(0, 0);

	private int grow = 3;
	private int die = 4;

	private boolean prefersDark = false;
	private int maxLight = -1;

	@Nullable
	private TagKey<Block> supportTag = null;
	@Nullable
	private ClimateRange climate = null;

	public BuildShroom<T> spread(int spreadChance, Vector2i spreadArea, Vector2i checkOffset) {
		BUILDER.spreadChance = spreadChance;
		BUILDER.spreadArea = spreadArea;
		BUILDER.checkOffset = checkOffset;
		return BUILDER;
	}
	public BuildShroom<T> spread(int sc, int sax, int say, int cox, int coy) {
		return BUILDER.spread(sc, new Vector2i(sax, say), new Vector2i(cox, coy));
	}
	public BuildShroom<T> spread(int sc, int sax, int say) {
		return BUILDER.spread(sc, sax, say, this.checkOffset.x, this.checkOffset.y);
	}
	public BuildShroom<T> spread(int sc, Vector2i v) {
		return BUILDER.spread(sc, v, this.checkOffset);
	}
	public BuildShroom<T> spread(int sc) {
		return BUILDER.spread(sc, this.spreadArea, this.checkOffset);
	}

	public BuildShroom<T> rule(int grow, int die) {
		BUILDER.grow = grow;
		BUILDER.die = die;
		return BUILDER;
	}

	public BuildShroom<T> scotophilic(int maxLight) {
		BUILDER.prefersDark = true;
		BUILDER.maxLight = maxLight;
		return BUILDER;
	}
	public BuildShroom<T> scotophilic() {
		return BUILDER.scotophilic(13);
	}

	public BuildShroom<T> supportTag(TagKey<Block> tag) {
		BUILDER.supportTag = tag;
		return BUILDER;
	}

	public BuildShroom<T> climate(ClimateRange climate) {
		BUILDER.climate = climate;
		return BUILDER;
	}

	public BuildShroom<T> properties(ExtendedProperties props) {
		BUILDER.properties = props;
		return BUILDER;
	}

	protected static class BuildGroundMushroom extends BuildShroom<GroundMushroom> {
		private final BuildGroundMushroom BUILDER = this;
		private ExtendedProperties properties;
		private int spreadChance;
		private Vector2i spreadArea;
		private Vector2i checkOffset;
		private int grow;
		private int die;
		private boolean prefersDark;
		private int maxLight;
		@Nullable private TagKey<Block> supportTag;
		@Nullable private ClimateRange climate;

		protected BuildShroom<> GroundMushroom build() {
			return new GroundMushroom(properties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, checkOffset, supportTag, climate);
		}
	}

	protected static class BuildWallMushroom extends BuildShroom<WallMushroom> {
		private final BuildWallMushroom BUILDER = this;
		private ExtendedProperties properties;
		private int spreadChance;
		private Vector2i spreadArea;
		private Vector2i checkOffset;
		private int grow;
		private int die;
		private boolean prefersDark;
		private int maxLight;
		@Nullable private TagKey<Block> supportTag;
		@Nullable private ClimateRange climate;

		protected WallMushroom build() {
			return new WallMushroom(properties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, checkOffset, supportTag, climate);
		}
	}
}
