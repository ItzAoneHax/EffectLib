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

public class ShieldEffect extends Effect
{
    public ParticleEffect particle;
    public int radius;
    public int particles;
    public boolean sphere;
    
    public ShieldEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.radius = 3;
        this.particles = 50;
        this.sphere = false;
        this.type = EffectType.REPEATING;
        this.iterations = 500;
        this.period = 1;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int i = 0; i < this.particles; ++i) {
            final Vector vector = RandomUtils.getRandomVector().multiply(this.radius);
            if (!this.sphere) {
                vector.setY(Math.abs(vector.getY()));
            }
            location.add(vector);
            this.display(this.particle, location);
            location.subtract(vector);
        }
    }
}
