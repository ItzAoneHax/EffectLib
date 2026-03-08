// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.util.Vector;
import org.bukkit.Location;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.Color;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class CloudEffect extends Effect
{
    public ParticleEffect cloudParticle;
    public Color cloudColor;
    public ParticleEffect mainParticle;
    public float cloudSize;
    public float particleRadius;
    public double yOffset;
    
    public CloudEffect(final EffectManager manager) {
        super(manager);
        this.cloudParticle = ParticleEffect.CLOUD;
        this.cloudColor = null;
        this.mainParticle = ParticleEffect.DRIP_WATER;
        this.cloudSize = 0.7f;
        this.particleRadius = this.cloudSize - 0.1f;
        this.yOffset = 0.8;
        this.type = EffectType.REPEATING;
        this.period = 5;
        this.iterations = 50;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        location.add(0.0, this.yOffset, 0.0);
        for (int i = 0; i < 50; ++i) {
            final Vector v = RandomUtils.getRandomCircleVector().multiply(RandomUtils.random.nextDouble() * this.cloudSize);
            this.display(this.cloudParticle, location.add(v), this.cloudColor, 0.0f, 7);
            location.subtract(v);
        }
        final Location l = location.add(0.0, 0.2, 0.0);
        for (int j = 0; j < 15; ++j) {
            final int r = RandomUtils.random.nextInt(2);
            final double x = RandomUtils.random.nextDouble() * this.particleRadius;
            final double z = RandomUtils.random.nextDouble() * this.particleRadius;
            l.add(x, 0.0, z);
            if (r != 1) {
                this.display(this.mainParticle, l);
            }
            l.subtract(x, 0.0, z);
            l.subtract(x, 0.0, z);
            if (r != 1) {
                this.display(this.mainParticle, l);
            }
            l.add(x, 0.0, z);
        }
    }
}
