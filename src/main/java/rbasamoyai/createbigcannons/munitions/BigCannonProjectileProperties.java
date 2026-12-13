package rbasamoyai.createbigcannons.munitions;

/** A projectile's numbers, as the original keeps them in munition_properties data. */
public record BigCannonProjectileProperties(float entityDamage, float durabilityMass, boolean ignoresEntityArmor,
                                            double gravity, double drag, float knockback, float addedChargePower,
                                            float minimumChargePower, boolean canSquib, float addedRecoil,
                                            double penetration, double toughness, double deflection) {
    /** munition_properties/projectiles/shot.json */
    public static final BigCannonProjectileProperties SOLID_SHOT = new BigCannonProjectileProperties(
            30, 3, true, -0.05, 0.01, 2, 0, 1, true, 1, 1.1, 2, 0.86);
    public static final BigCannonProjectileProperties AP_SHOT = new BigCannonProjectileProperties(
            50, 8, true, -0.05, 0.01, 2, 0, 1, true, 1, 2, 1, 0.70);
    public static final BigCannonProjectileProperties AP_SHELL = new BigCannonProjectileProperties(
            50, 6, true, -0.05, 0.01, 2, 0, 1, true, 1, 2, 0.5, 0.70);
    public static final BigCannonProjectileProperties HE_SHELL = new BigCannonProjectileProperties(
            30, 2, true, -0.05, 0.01, 2, 0, 1, true, 1, 1, 1, 0.70);
    public static final BigCannonProjectileProperties SHRAPNEL_SHELL = new BigCannonProjectileProperties(
            30, 2, true, -0.05, 0.01, 2, 0, 1, true, 1, 1, 1, 0.70);
    public static final BigCannonProjectileProperties MORTAR_STONE = new BigCannonProjectileProperties(
            50, 4, true, -0.025, 0.01, 2, 0, 1, true, 1, 0, 0, 0.86);
    public static final BigCannonProjectileProperties BAG_OF_GRAPESHOT = new BigCannonProjectileProperties(
            0, 0, true, -0.05, 0.01, 0, 0, 1, true, 1, 0, 0, 0);
    public static final BigCannonProjectileProperties SMOKE_SHELL = new BigCannonProjectileProperties(
            30, 2, true, -0.05, 0.01, 2, 0, 1, true, 1, 1, 1, 0.70);
    public static final BigCannonProjectileProperties DROP_MORTAR_SHELL = new BigCannonProjectileProperties(
            20, 2, true, -0.05, 0.01, 2, 2, 1, true, 1, 1, 1, 0.70);
    public static final BigCannonProjectileProperties AP_AUTOCANNON = new BigCannonProjectileProperties(
            14, 2, false, -0.025, 0.01, 0.5f, 0, 0, true, 1, 2, 1, 0.70);
    public static final BigCannonProjectileProperties FLAK_AUTOCANNON = new BigCannonProjectileProperties(
            10, 1, false, -0.025, 0.01, 0.5f, 0, 0, true, 1, 1, 0.5, 0.70);
    public static final BigCannonProjectileProperties MACHINE_GUN_AUTOCANNON = new BigCannonProjectileProperties(
            8, 0.5f, false, -0.025, 0.01, 0.025f, 0, 0, true, 0.5f, 1, 1, 0.70);
}
