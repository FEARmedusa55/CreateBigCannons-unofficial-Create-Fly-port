package rbasamoyai.createbigcannons;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;

public class CreateBigCannons implements ModInitializer {
    public static final String MOD_ID = "createbigcannons";
    public static final Logger LOGGER = LoggerFactory.getLogger("Create Big Cannons");

    public static Identifier resource(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        CBCBlocks.load();
        CBCBlockEntities.load();
        CBCEntityTypes.load();
        CBCContraptionTypes.load();
    }
}
