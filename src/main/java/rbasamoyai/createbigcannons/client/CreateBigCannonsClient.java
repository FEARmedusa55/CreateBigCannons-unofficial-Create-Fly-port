package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.AllModels;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShifter;
import com.zurrtum.create.client.foundation.block.connected.CTType;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCBlocks;

public class CreateBigCannonsClient implements ClientModInitializer {
    /** Four tiles: which of the sections above and below are joined on. */
    private static final CTType CANNON = new CTType(CreateBigCannons.resource("cannon"), 4, CTType.VERTICAL) {
        @Override
        public int getTextureIndex(int context) {
            boolean up = (context & CTType.UP_FLAG) != 0;
            boolean down = (context & CTType.DOWN_FLAG) != 0;
            return (up == down ? 1 : 0) + (up ? 0 : 2);
        }

        @Override
        public boolean replaceOriginal() {
            return true;
        }
    };

    private static void connected(Block block, String texture) {
        AllModels.register(block, CTModel.of(new CannonCTBehaviour(CTSpriteShifter.getCT(CANNON,
                CreateBigCannons.resource("block/" + texture + "_side"),
                CreateBigCannons.resource("block/" + texture + "_side_connected")))));
    }

    @Override
    public void onInitializeClient() {
        connected(CBCBlocks.STEEL_CANNON_BARREL, "cannon_barrel/steel_cannon_barrel");
        connected(CBCBlocks.BUILT_UP_STEEL_CANNON_BARREL, "cannon_barrel/built_up_steel_cannon_barrel");
        connected(CBCBlocks.STEEL_CANNON_CHAMBER, "cannon_chamber/steel_cannon_chamber");
        connected(CBCBlocks.BUILT_UP_STEEL_CANNON_CHAMBER, "cannon_chamber/built_up_steel_cannon_chamber");
        connected(CBCBlocks.THICK_STEEL_CANNON_CHAMBER, "cannon_chamber/thick_steel_cannon_chamber");
        connected(CBCBlocks.NETHERSTEEL_CANNON_BARREL, "cannon_barrel/nethersteel_cannon_barrel");
        connected(CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_BARREL, "cannon_barrel/built_up_nethersteel_cannon_barrel");
        connected(CBCBlocks.NETHERSTEEL_CANNON_CHAMBER, "cannon_chamber/nethersteel_cannon_chamber");
        connected(CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_CHAMBER, "cannon_chamber/built_up_nethersteel_cannon_chamber");
        connected(CBCBlocks.THICK_NETHERSTEEL_CANNON_CHAMBER, "cannon_chamber/thick_nethersteel_cannon_chamber");
    }
}
