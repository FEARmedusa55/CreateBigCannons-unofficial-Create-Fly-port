package rbasamoyai.createbigcannons.cannons.autocannon;

import rbasamoyai.createbigcannons.CreateBigCannons;
import net.minecraft.resources.Identifier;

/** The original's autocannon material values. Data packs cannot change them yet. */
public record AutocannonMaterial(Identifier name, int maxBarrelLength, float weight, float baseSpread,
                                 float spreadReductionPerBarrel, float baseSpeed, float speedIncreasePerBarrel,
                                 int maxSpeedIncreases, int projectileLifetime, float baseRecoil) {
    public static final AutocannonMaterial CAST_IRON = of("cast_iron", 3, 1.5f, 2, 1.5f, 5, 2, 2, 11, 1);
    public static final AutocannonMaterial BRONZE = of("bronze", 5, 1, 2.5f, 2, 3, 1.5f, 3, 25, 2);
    public static final AutocannonMaterial STEEL = of("steel", 7, 2.5f, 3, 1.5f, 3, 1.5f, 4, 60, 3);

    private static AutocannonMaterial of(String name, int length, float weight, float spread, float spreadReduction,
                                         float speed, float speedIncrease, int increases, int lifetime, float recoil) {
        return new AutocannonMaterial(CreateBigCannons.resource(name), length, weight, spread, spreadReduction, speed,
                speedIncrease, increases, lifetime, recoil);
    }

    public static AutocannonMaterial byName(Identifier name) {
        return BRONZE.name.equals(name) ? BRONZE : STEEL.name.equals(name) ? STEEL : CAST_IRON;
    }
}
