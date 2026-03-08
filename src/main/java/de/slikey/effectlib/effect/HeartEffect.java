// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import de.slikey.effectlib.util.MathUtils;
import org.bukkit.util.Vector;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class HeartEffect extends Effect
{
    public ParticleEffect particle;
    public int particles;
    public double xRotation;
    public double yRotation;
    public double zRotation;
    public double yFactor;
    public double xFactor;
    public double factorInnerSpike;
    public double compressYFactorTotal;
    public float compilaction;
    
    public HeartEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.CRIT_MAGIC;
        this.particles = 50;
        this.zRotation = 0.0;
        this.yFactor = 1.0;
        this.xFactor = 1.0;
        this.factorInnerSpike = 0.8;
        this.compressYFactorTotal = 2.0;
        this.compilaction = 2.0f;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        final Vector vector = new Vector();
        for (int i = 0; i < this.particles; ++i) {
            final float alpha = 3.1415927f / this.compilaction / this.particles * i;
            final double phi = Math.pow(Math.abs(MathUtils.sin(2.0f * this.compilaction * alpha)) + this.factorInnerSpike * Math.abs(MathUtils.sin(this.compilaction * alpha)), 1.0 / this.compressYFactorTotal);
            vector.setY(phi * (MathUtils.sin(alpha) + MathUtils.cos(alpha)) * this.yFactor);
            vector.setZ(phi * (MathUtils.cos(alpha) - MathUtils.sin(alpha)) * this.xFactor);
            VectorUtils.rotateVector(vector, this.xRotation, this.yRotation, this.zRotation);
            this.display(this.particle, location.add(vector));
            location.subtract(vector);
        }
    }
}
