// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.util.Vector;
import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class ArcEffect extends Effect
{
    public ParticleEffect particle;
    public float height;
    public int particles;
    protected int step;
    
    public ArcEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.height = 2.0f;
        this.particles = 100;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 200;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        final Location target = this.getTarget();
        if (target == null) {
            this.cancel();
            return;
        }
        final Vector link = target.toVector().subtract(location.toVector());
        final float length = (float)link.length();
        final float pitch = (float)(4.0f * this.height / Math.pow(length, 2.0));
        for (int i = 0; i < this.particles; ++i) {
            final Vector v = link.clone().normalize().multiply(length * i / this.particles);
            final float x = i / (float)this.particles * length - length / 2.0f;
            final float y = (float)(-pitch * Math.pow(x, 2.0) + this.height);
            location.add(v).add(0.0, (double)y, 0.0);
            this.display(this.particle, location);
            location.subtract(0.0, (double)y, 0.0).subtract(v);
            ++this.step;
        }
    }
}
