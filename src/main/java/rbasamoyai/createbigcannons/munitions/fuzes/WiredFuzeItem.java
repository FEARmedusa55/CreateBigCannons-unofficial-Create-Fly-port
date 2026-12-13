package rbasamoyai.createbigcannons.munitions.fuzes;

/** Sets off a placed shell when it gets a redstone signal. It does nothing in flight. */
public class WiredFuzeItem extends FuzeItem {
    public WiredFuzeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean detonatesOnRedstone() {
        return true;
    }
}
