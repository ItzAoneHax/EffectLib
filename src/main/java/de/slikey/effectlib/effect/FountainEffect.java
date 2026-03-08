// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.util.Vector;
import org.bukkit.Location;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class FountainEffect extends Effect
{
    public ParticleEffect particle;
    public int strands;
    public int particlesStrand;
    public int particlesSpout;
    public float radius;
    public float radiusSpout;
    public float height;
    public float heightSpout;
    public double rotation;
    
    public FountainEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.WATER_SPLASH;
        this.strands = 10;
        this.particlesStrand = 150;
        this.particlesSpout = 200;
        this.radius = 5.0f;
        this.radiusSpout = 0.1f;
        this.height = 3.0f;
        this.heightSpout = 7.0f;
        this.rotation = 0.7853981633974483;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 100;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int i = 1; i <= this.strands; ++i) {
            final double angle = 2 * i * 3.141592653589793 / this.strands + this.rotation;
            for (int j = 1; j <= this.particlesStrand; ++j) {
                final float ratio = j / (float)this.particlesStrand;
                final double x = Math.cos(angle) * this.radius * ratio;
                final double y = Math.sin(3.141592653589793 * j / this.particlesStrand) * this.height;
                final double z = Math.sin(angle) * this.radius * ratio;
                location.add(x, y, z);
                this.display(this.particle, location);
                location.subtract(x, y, z);
            }
        }
        for (int i = 0; i < this.particlesSpout; ++i) {
            final Vector v = RandomUtils.getRandomCircleVector().multiply(RandomUtils.random.nextFloat() * this.radius * this.radiusSpout);
            v.setY(RandomUtils.random.nextFloat() * this.heightSpout);
            location.add(v);
            this.display(this.particle, location);
            location.subtract(v);
        }
    }
}
