package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import org.jspecify.annotations.Nullable;

/** A block that passes on to a cannon mount beside it and shows its angles. */
public interface ExtendsCannonMount {
    @Nullable CannonMountBlockEntity getCannonMount();
}
