// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class StarEffect extends Effect
{
    public ParticleEffect particle;
    public int particles;
    public float spikeHeight;
    public int spikesHalf;
    public float innerRadius;
    
    public StarEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.particles = 50;
        this.spikeHeight = 3.5f;
        this.spikesHalf = 3;
        this.innerRadius = 0.5f;
        this.type = EffectType.REPEATING;
        this.period = 4;
        this.iterations = 50;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        final float radius = 3.0f * this.innerRadius / 1.73205f;
        for (int i = 0; i < this.spikesHalf * 2; ++i) {
            final double xRotation = i * 3.141592653589793 / this.spikesHalf;
            for (int x = 0; x < this.particles; ++x) {
                final double angle = 6.283185307179586 * x / this.particles;
                final float height = RandomUtils.random.nextFloat() * this.spikeHeight;
                final Vector v = new Vector(Math.cos(angle), 0.0, Math.sin(angle));
                v.multiply((this.spikeHeight - height) * radius / this.spikeHeight);
                v.setY(this.innerRadius + height);
                VectorUtils.rotateAroundAxisX(v, xRotation);
                location.add(v);
                this.display(this.particle, location);
                location.subtract(v);
                VectorUtils.rotateAroundAxisX(v, 3.141592653589793);
                VectorUtils.rotateAroundAxisY(v, 1.5707963267948966);
                location.add(v);
                this.display(this.particle, location);
                location.subtract(v);
            }
        }
    }
}
