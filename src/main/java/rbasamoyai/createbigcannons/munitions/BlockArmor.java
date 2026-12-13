package rbasamoyai.createbigcannons.munitions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.CreateBigCannons;

/**
 * How hard a block is to get through: toughness is the momentum needed, hardness what a shot's
 * penetration is measured against. Read from block_armor/&lt;block&gt;.json and block_armor/tags/&lt;tag&gt;.json
 * in data packs; anything not listed uses its blast resistance.
 */
public record BlockArmor(double toughness, double hardness) {
    private static final Map<Block, BlockArmor> BLOCKS = new HashMap<>();
    private static final Map<TagKey<Block>, BlockArmor> TAGS = new LinkedHashMap<>();

    public static BlockArmor of(BlockState state) {
        BlockArmor armor = BLOCKS.get(state.getBlock());
        if (armor != null) return armor;
        for (Map.Entry<TagKey<Block>, BlockArmor> entry : TAGS.entrySet()) {
            if (state.is(entry.getKey())) return entry.getValue();
        }
        return new BlockArmor(state.getBlock().getExplosionResistance(), 1);
    }

    /** As above, but a copycat is as strong as half of what it is covered in. */
    public static BlockArmor of(BlockGetter level, BlockPos pos, BlockState state) {
        if (!BLOCKS.containsKey(state.getBlock()) && level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat
                && !copycat.getMaterial().isAir()) {
            BlockArmor material = of(copycat.getMaterial());
            return new BlockArmor(material.toughness * 0.5, material.hardness);
        }
        return of(state);
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> load(server.getResourceManager()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> load(server.getResourceManager()));
    }

    private static void load(ResourceManager resources) {
        BLOCKS.clear();
        TAGS.clear();
        for (Map.Entry<Identifier, Resource> entry : resources.listResources("block_armor", id -> id.getPath().endsWith(".json"))
                .entrySet()) {
            String path = entry.getKey().getPath();
            path = path.substring("block_armor/".length(), path.length() - ".json".length());
            String namespace = entry.getKey().getNamespace();
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                JsonObject object = json.getAsJsonObject();
                BlockArmor armor = new BlockArmor(number(object, "toughness"), number(object, "hardness"));
                if (path.startsWith("tags/")) {
                    TAGS.put(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, path.substring(5))), armor);
                } else {
                    Identifier id = Identifier.fromNamespaceAndPath(namespace, path);
                    if (BuiltInRegistries.BLOCK.containsKey(id)) BLOCKS.put(BuiltInRegistries.BLOCK.getValue(id), armor);
                }
            } catch (Exception e) {
                CreateBigCannons.LOGGER.warn("Could not read block armour {}: {}", entry.getKey(), e.getMessage());
            }
        }
        CreateBigCannons.LOGGER.info("Block armour: {} blocks and {} tags", BLOCKS.size(), TAGS.size());
    }

    private static double number(JsonObject object, String key) {
        return object.has(key) ? Math.max(object.get(key).getAsDouble(), 0) : 1;
    }
}
