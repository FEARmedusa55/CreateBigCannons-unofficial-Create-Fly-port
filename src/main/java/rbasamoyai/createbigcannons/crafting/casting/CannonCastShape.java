package rbasamoyai.createbigcannons.crafting.casting;


/** The cross sections a cannon part can have. Casting moulds come with the crafting stage. */
public record CannonCastShape(String id, int diameter, boolean texturesCanConnect) {
    public static final CannonCastShape VERY_SMALL = new CannonCastShape("very_small", 12, true);
    public static final CannonCastShape SMALL = new CannonCastShape("small", 14, true);
    public static final CannonCastShape MEDIUM = new CannonCastShape("medium", 16, true);
    public static final CannonCastShape LARGE = new CannonCastShape("large", 18, true);
    public static final CannonCastShape VERY_LARGE = new CannonCastShape("very_large", 20, true);
    public static final CannonCastShape CANNON_END = new CannonCastShape("cannon_end", 16, true);
    public static final CannonCastShape SLIDING_BREECH = new CannonCastShape("sliding_breech", 16, true);
    public static final CannonCastShape SCREW_BREECH = new CannonCastShape("screw_breech", 16, false);
    public static final CannonCastShape DROP_MORTAR_END = new CannonCastShape("drop_mortar_end", 16, true);
}
