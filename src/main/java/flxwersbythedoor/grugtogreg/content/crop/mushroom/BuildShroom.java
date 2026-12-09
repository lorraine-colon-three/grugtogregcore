package flxwersbythedoor.grugtogreg.content.crop.mushroom;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.util.climate.ClimateRange;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.joml.Vector2i;

import javax.annotation.Nullable;

public class BuildShroom<T extends MushroomBlock> {
	private final Class<T> c;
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

	private BuildShroom(Class<T> c) {
		this.c = c;
	}

	public static BuildShroom<MushroomBlock> create() {
		return new BuildShroom<>(MushroomBlock.class);
	}
	public static BuildShroom<GroundMushroom> createGround() {
		return new BuildShroom<>(GroundMushroom.class);
	}
	public static BuildShroom<WallMushroom> createWall() {
		return new BuildShroom<>(WallMushroom.class);
	}

	public BuildShroom<T> spread(int spreadChance, Vector2i spreadArea, Vector2i checkOffset) {
		this.spreadChance = spreadChance;
		this.spreadArea = spreadArea;
		this.checkOffset = checkOffset;
		return this;
	}
	public BuildShroom<T> spread(int sc, int sax, int say, int cox, int coy) {
		return this.spread(sc, new Vector2i(sax, say), new Vector2i(cox, coy));
	}
	public BuildShroom<T> spread(int sc, int sax, int say) {
		return this.spread(sc, sax, say, this.checkOffset.x, this.checkOffset.y);
	}
	public BuildShroom<T> spread(int sc, Vector2i v) {
		return this.spread(sc, v, this.checkOffset);
	}
	public BuildShroom<T> spread(int sc) {
		return this.spread(sc, this.spreadArea, this.checkOffset);
	}

	public BuildShroom<T> rule(int grow, int die) {
		this.grow = grow;
		this.die = die;
		return this;
	}

	public BuildShroom<T> scotophilic(int maxLight) {
		this.prefersDark = true;
		this.maxLight = maxLight;
		return this;
	}
	public BuildShroom<T> scotophilic() {
		return this.scotophilic(13);
	}

	public BuildShroom<T> supportTag(TagKey<Block> tag) {
		this.supportTag = tag;
		return this;
	}

	public BuildShroom<T> climate(ClimateRange climate) {
		this.climate = climate;
		return this;
	}

	public BuildShroom<T> properties(ExtendedProperties props) {
		this.properties = props;
		return this;
	}

	public GroundMushroom buildGround() {
		return new GroundMushroom(properties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, checkOffset, supportTag, climate);
	}

	public WallMushroom buildWall() {
		return new WallMushroom(properties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, checkOffset, supportTag, climate);
	}

	public MushroomBlock build() {
		if (c == WallMushroom.class) {
			return this.buildWall();
		}
		if (c == GroundMushroom.class) {
			return this.buildGround();
		}
		return new MushroomBlock(properties, grow, die, prefersDark, maxLight, spreadChance, spreadArea, checkOffset, supportTag, climate) {};
	}
}
