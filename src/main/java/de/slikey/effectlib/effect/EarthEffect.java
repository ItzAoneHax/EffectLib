// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.ParticleEffect;
import java.util.Iterator;
import de.slikey.effectlib.util.VectorUtils;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.util.MathUtils;
import java.util.HashSet;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.util.Vector;
import java.util.Set;
import de.slikey.effectlib.Effect;

public class EarthEffect extends Effect
{
    public int precision;
    public int particles;
    public float radius;
    public float mountainHeight;
    protected int step;
    protected boolean firstStep;
    protected final Set<Vector> cacheGreen;
    protected final Set<Vector> cacheBlue;
    
    public EarthEffect(final EffectManager effectManager) {
        super(effectManager);
        this.precision = 100;
        this.particles = 500;
        this.radius = 1.0f;
        this.mountainHeight = 0.5f;
        this.step = 0;
        this.firstStep = true;
        this.type = EffectType.REPEATING;
        this.period = 5;
        this.iterations = 200;
        this.cacheGreen = new HashSet<Vector>();
        this.cacheBlue = new HashSet<Vector>();
    }
    
    public void invalidate() {
        this.firstStep = false;
        this.cacheGreen.clear();
        this.cacheBlue.clear();
        final Set<Vector> cache = new HashSet<Vector>();
        final int sqrtParticles = (int)Math.sqrt(this.particles);
        float theta = 0.0f;
        final float thetaStep = 3.1415927f / sqrtParticles;
        final float phiStep = 6.2831855f / sqrtParticles;
        for (int i = 0; i < sqrtParticles; ++i) {
            theta += thetaStep;
            float phi = 0.0f;
            for (int j = 0; j < sqrtParticles; ++j) {
                phi += phiStep;
                final float x = this.radius * MathUtils.sin(theta) * MathUtils.cos(phi);
                final float y = this.radius * MathUtils.sin(theta) * MathUtils.sin(phi);
                final float z = this.radius * MathUtils.cos(theta);
                cache.add(new Vector(x, y, z));
            }
        }
        final float increase = this.mountainHeight / this.precision;
        for (int k = 0; k < this.precision; ++k) {
            final double r1 = RandomUtils.getRandomAngle();
            final double r2 = RandomUtils.getRandomAngle();
            final double r3 = RandomUtils.getRandomAngle();
            for (final Vector v : cache) {
                if (v.getY() > 0.0) {
                    v.setY(v.getY() + increase);
                }
                else {
                    v.setY(v.getY() - increase);
                }
                if (k != this.precision - 1) {
                    VectorUtils.rotateVector(v, r1, r2, r3);
                }
            }
        }
        float minSquared = Float.POSITIVE_INFINITY;
        float maxSquared = Float.NEGATIVE_INFINITY;
        for (final Vector current : cache) {
            final float lengthSquared = (float)current.lengthSquared();
            if (minSquared > lengthSquared) {
                minSquared = lengthSquared;
            }
            if (maxSquared < lengthSquared) {
                maxSquared = lengthSquared;
            }
        }
        final float average = (minSquared + maxSquared) / 2.0f;
        for (final Vector v2 : cache) {
            final float lengthSquared2 = (float)v2.lengthSquared();
            if (lengthSquared2 >= average) {
                this.cacheGreen.add(v2);
            }
            else {
                this.cacheBlue.add(v2);
            }
        }
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        if (this.firstStep) {
            this.invalidate();
        }
        for (final Vector v : this.cacheGreen) {
            ParticleEffect.VILLAGER_HAPPY.display(location.add(v), this.visibleRange, 0.0f, 0.0f, 0.0f, 0.0f, 3);
            location.subtract(v);
        }
        for (final Vector v : this.cacheBlue) {
            ParticleEffect.DRIP_WATER.display(location.add(v), this.visibleRange, 0.0f, 0.0f, 0.0f, 0.0f, 1);
            location.subtract(v);
        }
    }
}
