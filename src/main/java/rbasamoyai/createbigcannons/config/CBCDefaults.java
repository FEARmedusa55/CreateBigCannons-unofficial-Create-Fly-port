package rbasamoyai.createbigcannons.config;

/**
 * The original mod's default settings and data pack values for what has been ported so far.
 * Neither a config file nor data packs can change them yet.
 */
public final class CBCDefaults {
    // loading tools
    public static final int RAM_ROD_REACH = 5;
    public static final int RAM_ROD_STRENGTH = 3;
    public static final float LOADING_TOOL_EXHAUSTION = 2.5f;
    public static final int LOADING_TOOL_COOLDOWN = 20;

    // cannon failure
    public static final float SQUIB_CHANCE = 0.25f;
    public static final float BARREL_CHARGE_BURST_CHANCE = 0.2f;
    public static final float FAILURE_EXPLOSION_POWER = 2f;
    public static final float OVERLOAD_BURST_CHANCE = 0.5f;
    public static final float INTERRUPTED_IGNITION_CHANCE = 0.33f;

    public static final float BIG_CANNON_BLAST_DISTANCE_MULTIPLIER = 8f;

    // projectiles
    public static final boolean PROJECTILES_CAN_BOUNCE = true;
    public static final float PROJECTILE_BOUNCE_CHANCE = 0.33f;
    public static final float MIN_VELOCITY_FOR_PENETRATION_BONUS = 1f;
    public static final float PENETRATION_BONUS_SCALE = 0.1f;

    // powder charge (munition_properties/block_propellant/powder_charge.json)
    public static final float CHARGE_STRENGTH = 2;
    public static final float CHARGE_STRESS = 1;
    public static final float CHARGE_RECOIL = 2;
    public static final float CHARGE_SPREAD = 2;
    public static final float DAMP_STRENGTH_DEBUFF = 0.5f;
    public static final float CHARGE_EXPLOSION_POWER = 6;

    // big cartridge, per level of power (munition_properties/block_propellant/big_cartridge.json)
    public static final float BIG_CARTRIDGE_STRENGTH = 2;
    public static final float BIG_CARTRIDGE_STRESS = 0.5f;
    public static final float BIG_CARTRIDGE_RECOIL = 2;
    public static final float BIG_CARTRIDGE_SPREAD = 2;
    public static final float BIG_CARTRIDGE_EXPLOSION_POWER = 1.5f;

    // quick-firing breech
    public static final int QUICKFIRING_BREECH_OPENING_TIME = 5;
    public static final int QUICKFIRING_BREECH_ITEM_PICKUP_DELAY = 20;
    public static final boolean QUICKFIRING_BREECH_ITEM_TO_INVENTORY = false;

    // fuzes
    public static final float IMPACT_FUZE_DETONATION_CHANCE = 0.67f;
    public static final int IMPACT_FUZE_DURABILITY = 3;
    public static final float INERTIA_FUZE_DETONATION_CHANCE = 0.9f;
    public static final int INERTIA_FUZE_DURABILITY = 3;
    public static final int PROXIMITY_FUZE_ARMING_TIME = 5;
    public static final int PROXIMITY_FUZE_SCALE = 5;
    public static final double PROXIMITY_FUZE_SPACING = 1.5;

    public static final int MAX_LOADER_LENGTH = 64;
    public static final int MAX_DRILL_LENGTH = 64;

    private CBCDefaults() {
    }
}
