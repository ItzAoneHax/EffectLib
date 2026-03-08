// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class WarpEffect extends Effect
{
    public float radius;
    public int particles;
    public ParticleEffect particle;
    public float grow;
    public int rings;
    protected int step;
    
    public WarpEffect(final EffectManager effectManager) {
        super(effectManager);
        this.radius = 1.0f;
        this.particles = 20;
        this.particle = ParticleEffect.FIREWORKS_SPARK;
        this.grow = 0.2f;
        this.rings = 12;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = this.rings;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        if (this.step > this.rings) {
            this.step = 0;
        }
        final double y = this.step * this.grow;
        location.add(0.0, y, 0.0);
        for (int i = 0; i < this.particles; ++i) {
            final double angle = 6.283185307179586 * i / this.particles;
            final double x = Math.cos(angle) * this.radius;
            final double z = Math.sin(angle) * this.radius;
            location.add(x, 0.0, z);
            this.display(this.particle, location);
            location.subtract(x, 0.0, z);
        }
        location.subtract(0.0, y, 0.0);
        ++this.step;
    }
}
