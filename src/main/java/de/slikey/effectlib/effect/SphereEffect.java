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

public class SphereEffect extends Effect
{
    public ParticleEffect particle;
    public double radius;
    public double yOffset;
    public int particles;
    
    public SphereEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.SPELL_MOB;
        this.radius = 0.6;
        this.yOffset = 0.0;
        this.particles = 50;
        this.type = EffectType.REPEATING;
        this.iterations = 500;
        this.period = 1;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        location.add(0.0, this.yOffset, 0.0);
        for (int i = 0; i < this.particles; ++i) {
            final Vector vector = RandomUtils.getRandomVector().multiply(this.radius);
            location.add(vector);
            this.display(this.particle, location);
            location.subtract(vector);
        }
    }
}
