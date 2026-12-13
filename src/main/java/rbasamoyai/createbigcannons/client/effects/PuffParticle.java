package rbasamoyai.createbigcannons.client.effects;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;

/** A textured puff of smoke, or a chip of something, that plays through its sprites and fades. */
class PuffParticle extends SingleQuadParticle {
    /** How one kind of particle behaves. */
    record Style(float startSize, float growth, float friction, float gravity, float alpha, float animationSpeed,
                 int startColor, int endColor, boolean glows, boolean spins) {
    }

    private final SpriteSet sprites;
    private final Style style;
    private final float baseSize;
    private final boolean animated;

    PuffParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites,
                 Style style, float size, int ticks, boolean animated) {
        super(level, x, y, z, sprites.first());
        this.sprites = sprites;
        this.style = style;
        this.animated = animated;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.baseSize = style.startSize * size * (0.85f + this.random.nextFloat() * 0.3f);
        this.quadSize = this.baseSize;
        this.lifetime = Math.max(1, (int) (ticks * (0.8f + this.random.nextFloat() * 0.4f)));
        this.friction = style.friction;
        this.gravity = style.gravity;
        this.hasPhysics = style.gravity > 0.1f;
        this.setSprite(animated ? sprites.get(0, this.lifetime) : sprites.get(this.random));
        this.colour(0);
        if (style.spins) this.roll = this.oRoll = this.random.nextFloat() * Mth.TWO_PI;
    }

    private void colour(float progress) {
        float t = Mth.clamp(progress * 4, 0, 1);
        this.rCol = Mth.lerp(t, (style.startColor >> 16 & 255) / 255f, (style.endColor >> 16 & 255) / 255f);
        this.gCol = Mth.lerp(t, (style.startColor >> 8 & 255) / 255f, (style.endColor >> 8 & 255) / 255f);
        this.bCol = Mth.lerp(t, (style.startColor & 255) / 255f, (style.endColor & 255) / 255f);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) return;
        float progress = (float) this.age / this.lifetime;
        if (this.animated) {
            float eased = 1 - (float) Math.pow(1 - Mth.clamp(progress * this.style.animationSpeed, 0, 1), 4);
            this.setSprite(this.sprites.get((int) (eased * this.lifetime), this.lifetime));
        }
        this.quadSize = this.baseSize * (1 + this.style.growth * Mth.sqrt(progress));
        this.alpha = this.style.alpha * (1 - progress * progress * progress);
        this.colour(progress);
        this.oRoll = this.roll;
        if (this.style.spins && !this.onGround) this.roll += 0.3f;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return this.style.glows && this.age < this.lifetime / 6 + 1 ? 0xF000F0 : super.getLightCoords(partialTick);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }
}
