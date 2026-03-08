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

public class CircleEffect extends Effect
{
    public ParticleEffect particle;
    public double xRotation;
    public double yRotation;
    public double zRotation;
    public double angularVelocityX;
    public double angularVelocityY;
    public double angularVelocityZ;
    public float radius;
    protected float step;
    public double xSubtract;
    public double ySubtract;
    public double zSubtract;
    public boolean enableRotation;
    public int particles;
    
    public CircleEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.VILLAGER_HAPPY;
        this.zRotation = 0.0;
        this.angularVelocityX = 0.015707963267948967;
        this.angularVelocityY = 0.018479956785822312;
        this.angularVelocityZ = 0.02026833970057931;
        this.radius = 0.4f;
        this.step = 0.0f;
        this.enableRotation = true;
        this.particles = 20;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 50;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        location.subtract(this.xSubtract, this.ySubtract, this.zSubtract);
        final double inc = 6.283185307179586 / this.particles;
        final double angle = this.step * inc;
        final Vector v = new Vector();
        v.setX(Math.cos(angle) * this.radius);
        v.setZ(Math.sin(angle) * this.radius);
        VectorUtils.rotateVector(v, this.xRotation, this.yRotation, this.zRotation);
        if (this.enableRotation) {
            VectorUtils.rotateVector(v, this.angularVelocityX * this.step, this.angularVelocityY * this.step, this.angularVelocityZ * this.step);
        }
        this.display(this.particle, location.add(v), 0.0f, 30);
        ++this.step;
    }
}
