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

public class DonutEffect extends Effect
{
    public ParticleEffect particle;
    public int particlesCircle;
    public int circles;
    public float radiusDonut;
    public float radiusTube;
    public double xRotation;
    public double yRotation;
    public double zRotation;
    
    public DonutEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.particlesCircle = 10;
        this.circles = 36;
        this.radiusDonut = 2.0f;
        this.radiusTube = 0.5f;
        this.zRotation = 0.0;
        this.type = EffectType.REPEATING;
        this.period = 10;
        this.iterations = 20;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        final Vector v = new Vector();
        for (int i = 0; i < this.circles; ++i) {
            final double theta = 6.283185307179586 * i / this.circles;
            for (int j = 0; j < this.particlesCircle; ++j) {
                final double phi = 6.283185307179586 * j / this.particlesCircle;
                final double cosPhi = Math.cos(phi);
                v.setX((this.radiusDonut + this.radiusTube * cosPhi) * Math.cos(theta));
                v.setY((this.radiusDonut + this.radiusTube * cosPhi) * Math.sin(theta));
                v.setZ(this.radiusTube * Math.sin(phi));
                VectorUtils.rotateVector(v, this.xRotation, this.yRotation, this.zRotation);
                this.display(this.particle, location.add(v));
                location.subtract(v);
            }
        }
    }
}
