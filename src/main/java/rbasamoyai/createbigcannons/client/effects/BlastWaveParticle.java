package rbasamoyai.createbigcannons.client.effects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import rbasamoyai.createbigcannons.effects.CBCEffectOptions;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.RPLScreenShakeHandlerClient;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;

/**
 * The bang travels: it is heard, and shakes the screen, when it gets to you, at 320 blocks a second as
 * in the original. Size is how far the sound carries, power how hard it shakes, ticks the pitch in percent.
 */
class BlastWaveParticle extends NoRenderParticle {
    private static final double SPEED = 16;
    private final CBCEffectOptions options;
    private final SoundEvent sound;
    private double radius;

    BlastWaveParticle(ClientLevel level, double x, double y, double z, CBCEffectOptions options, SoundEvent sound) {
        super(level, x, y, z);
        this.options = options;
        this.sound = sound;
        this.lifetime = 200;
    }

    @Override
    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || this.age++ > this.lifetime) {
            this.remove();
            return;
        }
        this.radius += SPEED;
        double distance = Math.sqrt(minecraft.player.distanceToSqr(this.x, this.y, this.z));
        if (distance > this.radius) return;
        this.remove();
        float reach = this.options.size();
        if (distance >= reach) return;
        minecraft.getSoundManager().play(new SimpleSoundInstance(this.sound, SoundSource.BLOCKS, reach / 16,
                this.options.ticks() / 100f, RandomSource.create(), this.x, this.y, this.z));
        double shakeReach = reach / 2;
        if (distance >= shakeReach || this.options.power() <= 0) return;
        double falloff = 1 - distance / shakeReach;
        float shake = (float) Math.min(45, this.options.power() * falloff * falloff);
        RPLScreenShakeHandlerClient.addShakeEffect(
                new ScreenShakeEffect(0, shake, shake * 0.5f, shake * 0.5f, 1, 1, 1, this.x, this.y, this.z));
    }
}
