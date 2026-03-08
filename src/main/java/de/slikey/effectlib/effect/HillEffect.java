// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class HillEffect extends Effect
{
    public ParticleEffect particle;
    public float height;
    public float particles;
    public float edgeLength;
    public double yRotation;
    
    public HillEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.height = 2.5f;
        this.particles = 30.0f;
        this.edgeLength = 6.5f;
        this.yRotation = 0.4487989505128276;
        this.type = EffectType.REPEATING;
        this.period = 10;
        this.iterations = 20;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        final Vector v = new Vector();
        for (int x = 0; x <= this.particles; ++x) {
            final double y1 = Math.sin(3.141592653589793 * x / this.particles);
            for (int z = 0; z <= this.particles; ++z) {
                final double y2 = Math.sin(3.141592653589793 * z / this.particles);
                v.setX(this.edgeLength * x / this.particles).setZ(this.edgeLength * z / this.particles);
                v.setY(this.height * y1 * y2);
                VectorUtils.rotateAroundAxisY(v, this.yRotation);
                this.display(this.particle, location.add(v));
                location.subtract(v);
            }
        }
    }
}
