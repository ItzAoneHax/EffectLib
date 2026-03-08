// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import java.util.Iterator;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.Location;
import java.util.HashSet;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import java.util.Collection;
import org.bukkit.util.Vector;
import org.bukkit.Color;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class WaveEffect extends Effect
{
    public ParticleEffect particle;
    public ParticleEffect cloudParticle;
    public Color cloudColor;
    public Vector velocity;
    protected final Collection<Vector> waterCache;
    protected final Collection<Vector> cloudCache;
    public int particlesFront;
    public int particlesBack;
    public int rows;
    public float lengthFront;
    public float lengthBack;
    public float depthFront;
    public float heightBack;
    public float height;
    public float width;
    protected boolean firstStep;
    
    public WaveEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.DRIP_WATER;
        this.cloudParticle = ParticleEffect.CLOUD;
        this.cloudColor = null;
        this.velocity = new Vector();
        this.particlesFront = 10;
        this.particlesBack = 10;
        this.rows = 20;
        this.lengthFront = 1.5f;
        this.lengthBack = 3.0f;
        this.depthFront = 1.0f;
        this.heightBack = 0.5f;
        this.height = 2.0f;
        this.width = 5.0f;
        this.firstStep = true;
        this.type = EffectType.REPEATING;
        this.period = 5;
        this.iterations = 50;
        this.waterCache = new HashSet<Vector>();
        this.cloudCache = new HashSet<Vector>();
    }
    
    public void invalidate(final Location location) {
        this.firstStep = false;
        this.waterCache.clear();
        this.cloudCache.clear();
        final Vector s1 = new Vector(-this.lengthFront, 0.0f, 0.0f);
        final Vector s2 = new Vector(this.lengthBack, 0.0f, 0.0f);
        final Vector h = new Vector(-0.5 * this.lengthFront, (double)this.height, 0.0);
        final Vector s1ToH = h.clone().subtract(s1);
        final Vector c1 = s1.clone().add(s1ToH.clone().multiply(0.5));
        final float len_s1ToH = (float)s1ToH.length();
        final Vector n_s1ToH = s1ToH.clone().multiply(1.0f / len_s1ToH);
        final Vector n1 = new Vector(s1ToH.getY(), -s1ToH.getX(), 0.0).normalize();
        if (n1.getX() < 0.0) {
            n1.multiply(-1);
        }
        final Vector s2ToH = h.clone().subtract(s2);
        final Vector c2 = s2.clone().add(s2ToH.clone().multiply(0.5));
        final float len_s2ToH = (float)s2ToH.length();
        final Vector n_s2ToH = s2ToH.clone().multiply(1.0f / len_s2ToH);
        final Vector n2 = new Vector(s2ToH.getY(), -s2ToH.getX(), 0.0).normalize();
        if (n2.getX() < 0.0) {
            n2.multiply(-1);
        }
        final float yaw = (-location.getYaw() + 90.0f) * 0.017453292f;
        for (int i = 0; i < this.particlesFront; ++i) {
            final float ratio = i / (float)this.particlesFront;
            final float x = (ratio - 0.5f) * len_s1ToH;
            final float y = (float)(-this.depthFront / Math.pow(len_s1ToH / 2.0f, 2.0) * Math.pow(x, 2.0) + this.depthFront);
            final Vector v = c1.clone();
            v.add(n_s1ToH.clone().multiply(x));
            v.add(n1.clone().multiply(y));
            for (int j = 0; j < this.rows; ++j) {
                final float z = (j / (float)this.rows - 0.5f) * this.width;
                final Vector vec = v.clone().setZ(v.getZ() + z);
                VectorUtils.rotateAroundAxisY(vec, yaw);
                if (i == 0 || i == this.particlesFront - 1) {
                    this.cloudCache.add(vec);
                }
                else {
                    this.waterCache.add(vec);
                }
            }
        }
        for (int i = 0; i < this.particlesBack; ++i) {
            final float ratio = i / (float)this.particlesBack;
            final float x = (ratio - 0.5f) * len_s2ToH;
            final float y = (float)(-this.heightBack / Math.pow(len_s2ToH / 2.0f, 2.0) * Math.pow(x, 2.0) + this.heightBack);
            final Vector v = c2.clone();
            v.add(n_s2ToH.clone().multiply(x));
            v.add(n2.clone().multiply(y));
            for (int j = 0; j < this.rows; ++j) {
                final float z = (j / (float)this.rows - 0.5f) * this.width;
                final Vector vec = v.clone().setZ(v.getZ() + z);
                VectorUtils.rotateAroundAxisY(vec, yaw);
                if (i == this.particlesFront - 1) {
                    this.cloudCache.add(vec);
                }
                else {
                    this.waterCache.add(vec);
                }
            }
        }
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        if (this.firstStep) {
            this.velocity.copy(location.getDirection().setY(0).normalize().multiply(0.2));
            this.invalidate(location);
        }
        location.add(this.velocity);
        for (final Vector v : this.cloudCache) {
            location.add(v);
            this.display(this.cloudParticle, location, this.cloudColor, 0.0f, 1);
            location.subtract(v);
        }
        for (final Vector v : this.waterCache) {
            location.add(v);
            this.display(this.particle, location);
            location.subtract(v);
        }
    }
}
