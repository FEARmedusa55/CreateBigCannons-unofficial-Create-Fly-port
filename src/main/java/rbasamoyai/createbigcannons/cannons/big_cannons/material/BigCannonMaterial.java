package rbasamoyai.createbigcannons.cannons.big_cannons.material;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;

public record BigCannonMaterial(Identifier name, BigCannonMaterialProperties properties) {
    private static final Map<Identifier, BigCannonMaterial> CANNON_MATERIALS = new HashMap<>();

    public static BigCannonMaterial register(Identifier name, BigCannonMaterialProperties properties) {
        BigCannonMaterial material = new BigCannonMaterial(name, properties);
        CANNON_MATERIALS.put(name, material);
        return material;
    }

    public static BigCannonMaterial fromNameOrNull(Identifier name) {
        return CANNON_MATERIALS.get(name);
    }
}
