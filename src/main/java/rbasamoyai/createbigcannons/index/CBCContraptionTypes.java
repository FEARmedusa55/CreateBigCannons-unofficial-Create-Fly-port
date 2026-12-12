package rbasamoyai.createbigcannons.index;

import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.api.registry.CreateRegistries;
import net.minecraft.core.Registry;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;

public class CBCContraptionTypes {
    public static final ContraptionType MOUNTED_CANNON = Registry.register(CreateRegistries.CONTRAPTION_TYPE,
            CreateBigCannons.resource("mounted_cannon"), new ContraptionType(MountedBigCannonContraption::new));

    public static void load() {
    }
}
