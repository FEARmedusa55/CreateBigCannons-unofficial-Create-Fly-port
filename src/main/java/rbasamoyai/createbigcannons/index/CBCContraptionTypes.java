package rbasamoyai.createbigcannons.index;

import rbasamoyai.createbigcannons.cannon_control.contraption.MountedAutocannonContraption;
import rbasamoyai.createbigcannons.cannon_loading.CannonLoadingContraption;
import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.api.registry.CreateRegistries;
import net.minecraft.core.Registry;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillingContraption;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuildingContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;

public class CBCContraptionTypes {
    public static final ContraptionType MOUNTED_CANNON = Registry.register(CreateRegistries.CONTRAPTION_TYPE,
            CreateBigCannons.resource("mounted_cannon"), new ContraptionType(MountedBigCannonContraption::new));

    public static final ContraptionType CANNON_LOADER = Registry.register(CreateRegistries.CONTRAPTION_TYPE,
            CreateBigCannons.resource("cannon_loader"), new ContraptionType(CannonLoadingContraption::new));

    public static final ContraptionType MOUNTED_AUTOCANNON = Registry.register(CreateRegistries.CONTRAPTION_TYPE,
            CreateBigCannons.resource("mounted_autocannon"), new ContraptionType(MountedAutocannonContraption::new));

    public static final ContraptionType CANNON_DRILL = Registry.register(CreateRegistries.CONTRAPTION_TYPE,
            CreateBigCannons.resource("cannon_drill"), new ContraptionType(CannonDrillingContraption::new));

    public static final ContraptionType CANNON_BUILDER = Registry.register(CreateRegistries.CONTRAPTION_TYPE,
            CreateBigCannons.resource("cannon_builder"), new ContraptionType(CannonBuildingContraption::new));

    public static void load() {
    }
}
