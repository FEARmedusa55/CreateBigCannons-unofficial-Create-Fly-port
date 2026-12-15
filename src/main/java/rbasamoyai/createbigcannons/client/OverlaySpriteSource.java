package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ExtraCodecs;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Optional;

/**
 * An atlas sprite source that builds a texture at load time: the {@code base} texture (one of Create Fly's, so none of
 * Create's art is shipped in this mod) with the {@code overlay} texture's non-transparent pixels drawn over it. The
 * result is added to the atlas as {@code id}. Overlays hold only the pixels this add-on's author drew.
 *
 * <p>Atlas file entry: {@code {"type": "createtransmission:overlay", "base": "create:block/belt",
 * "overlay": "createtransmission:overlay/block/chain", "id": "createtransmission:block/chain"}}
 */
public record OverlaySpriteSource(Identifier base, Identifier overlay, Identifier id) implements SpriteSource
{
	private static final Logger LOGGER = LogUtils.getLogger();

	public static final MapCodec<OverlaySpriteSource> CODEC = RecordCodecBuilder.mapCodec(
		instance -> instance.group(
			Identifier.CODEC.fieldOf("base").forGetter(OverlaySpriteSource::base),
			Identifier.CODEC.fieldOf("overlay").forGetter(OverlaySpriteSource::overlay),
			Identifier.CODEC.fieldOf("id").forGetter(OverlaySpriteSource::id)
		).apply(instance, OverlaySpriteSource::new)
	);

	/** Makes {@code type} usable in atlas files. Vanilla keeps its source types in a private static map. */
	@SuppressWarnings("unchecked")
	public static void register(Identifier type)
	{
		try
		{
			Field field = SpriteSources.class.getDeclaredField("ID_MAPPER");
			field.setAccessible(true);
			((ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpriteSource>>) field.get(null)).put(type, CODEC);
		}
		catch (ReflectiveOperationException | RuntimeException e)
		{
			LOGGER.error("Could not register the overlay atlas source {}; the chain textures will be missing", type, e);
		}
	}

	@Override
	public void run(ResourceManager resources, Output output)
	{
		Optional<Resource> baseResource = resources.getResource(TEXTURE_ID_CONVERTER.idToFile(this.base));
		Optional<Resource> overlayResource = resources.getResource(TEXTURE_ID_CONVERTER.idToFile(this.overlay));

		if (baseResource.isEmpty() || overlayResource.isEmpty())
		{
			LOGGER.warn("Skipping {}: missing {} {}", this.id,
				baseResource.isEmpty() ? "base texture " + this.base : "",
				overlayResource.isEmpty() ? "overlay " + this.overlay : "");
			return;
		}

		Resource baseRes = baseResource.get();
		Resource overlayRes = overlayResource.get();
		output.add(this.id, (DiscardableLoader) loader -> this.compose(baseRes, overlayRes));
	}

	private SpriteContents compose(Resource baseRes, Resource overlayRes)
	{
		try (NativeImage base = read(baseRes); NativeImage overlay = read(overlayRes))
		{
			int width = base.getWidth();
			int height = base.getHeight();
			NativeImage result = new NativeImage(width, height, false);

			boolean sameSize = overlay.getWidth() == width && overlay.getHeight() == height;
			if (!sameSize)
				LOGGER.warn("{}: overlay {} is {}x{} but the base is {}x{}; using the base alone", this.id, this.overlay, overlay.getWidth(), overlay.getHeight(), width, height);

			for (int y = 0; y < height; y++)
			{
				for (int x = 0; x < width; x++)
				{
					int pixel = base.getPixel(x, y);
					if (sameSize)
					{
						int over = overlay.getPixel(x, y);
						if ((over >>> 24) != 0)
							pixel = over;
					}
					result.setPixel(x, y, pixel);
				}
			}

			return new SpriteContents(this.id, new FrameSize(width, height), result);
		}
		catch (IOException e)
		{
			LOGGER.error("Could not build {} from {} and {}", this.id, this.base, this.overlay, e);
			NativeImage missing = new NativeImage(16, 16, false);
			for (int y = 0; y < 16; y++)
				for (int x = 0; x < 16; x++)
					missing.setPixel(x, y, ((x / 8 + y / 8) & 1) == 0 ? 0xFFFF00FF : 0xFF000000);
			return new SpriteContents(this.id, new FrameSize(16, 16), missing);
		}
	}

	private static NativeImage read(Resource resource) throws IOException
	{
		try (InputStream in = resource.open())
		{
			return NativeImage.read(in);
		}
	}

	@Override
	public MapCodec<? extends SpriteSource> codec()
	{
		return CODEC;
	}
}
