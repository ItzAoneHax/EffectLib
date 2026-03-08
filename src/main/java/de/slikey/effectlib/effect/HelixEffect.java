// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class HelixEffect extends Effect
{
    public ParticleEffect particle;
    public int strands;
    public int particles;
    public float radius;
    public float curve;
    public double rotation;
    
    public HelixEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.strands = 8;
        this.particles = 80;
        this.radius = 10.0f;
        this.curve = 10.0f;
        this.rotation = 0.7853981633974483;
        this.type = EffectType.REPEATING;
        this.period = 10;
        this.iterations = 8;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int i = 1; i <= this.strands; ++i) {
            for (int j = 1; j <= this.particles; ++j) {
                final float ratio = j / (float)this.particles;
                final double angle = this.curve * ratio * 2.0f * 3.141592653589793 / this.strands + 6.283185307179586 * i / this.strands + this.rotation;
                final double x = Math.cos(angle) * ratio * this.radius;
                final double z = Math.sin(angle) * ratio * this.radius;
                location.add(x, 0.0, z);
                this.display(this.particle, location);
                location.subtract(x, 0.0, z);
            }
        }
    }
}
