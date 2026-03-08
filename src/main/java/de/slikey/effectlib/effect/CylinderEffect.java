// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.util.Vector;
import java.util.Random;
import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class CylinderEffect extends Effect
{
    public ParticleEffect particle;
    public float radius;
    public float height;
    public double angularVelocityX;
    public double angularVelocityY;
    public double angularVelocityZ;
    public double rotationX;
    public double rotationY;
    public double rotationZ;
    public int particles;
    public boolean enableRotation;
    public boolean solid;
    protected int step;
    protected float sideRatio;
    
    public CylinderEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.radius = 1.0f;
        this.height = 3.0f;
        this.angularVelocityX = 0.015707963267948967;
        this.angularVelocityY = 0.018479956785822312;
        this.angularVelocityZ = 0.02026833970057931;
        this.particles = 100;
        this.enableRotation = true;
        this.solid = false;
        this.step = 0;
        this.sideRatio = 0.0f;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 200;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        if (this.sideRatio == 0.0f) {
            this.calculateSideRatio();
        }
        final Random r = RandomUtils.random;
        double xRotation = this.rotationX;
        double yRotation = this.rotationY;
        double zRotation = this.rotationZ;
        if (this.enableRotation) {
            xRotation += this.step * this.angularVelocityX;
            yRotation += this.step * this.angularVelocityY;
            zRotation += this.step * this.angularVelocityZ;
        }
        for (int i = 0; i < this.particles; ++i) {
            final float multi = this.solid ? r.nextFloat() : 1.0f;
            final Vector v = RandomUtils.getRandomCircleVector().multiply(this.radius);
            if (r.nextFloat() <= this.sideRatio) {
                v.multiply(multi);
                v.setY((r.nextFloat() * 2.0f - 1.0f) * (this.height / 2.0f));
            }
            else {
                v.multiply(r.nextFloat());
                if (r.nextFloat() < 0.5) {
                    v.setY(multi * (this.height / 2.0f));
                }
                else {
                    v.setY(-multi * (this.height / 2.0f));
                }
            }
            if (this.enableRotation) {
                VectorUtils.rotateVector(v, xRotation, yRotation, zRotation);
            }
            this.particle.display(location.add(v), this.visibleRange);
            location.subtract(v);
        }
        this.display(this.particle, location);
        ++this.step;
    }
    
    protected void calculateSideRatio() {
        final float grounds = 9.869605f * this.radius * 2.0f;
        final float side = 6.2831855f * this.radius * this.height;
        this.sideRatio = side / (side + grounds);
    }
}
