// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import de.slikey.effectlib.util.MathUtils;
import org.bukkit.util.Vector;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class AnimatedBallEffect extends Effect
{
    public ParticleEffect particle;
    public int particles;
    public int particlesPerIteration;
    public float size;
    public float xFactor;
    public float yFactor;
    public float zFactor;
    public float xOffset;
    public float yOffset;
    public float zOffset;
    public double xRotation;
    public double yRotation;
    public double zRotation;
    protected int step;
    
    public AnimatedBallEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.SPELL_WITCH;
        this.particles = 150;
        this.particlesPerIteration = 10;
        this.size = 1.0f;
        this.xFactor = 1.0f;
        this.yFactor = 2.0f;
        this.zFactor = 1.0f;
        this.yOffset = 0.8f;
        this.zRotation = 0.0;
        this.type = EffectType.REPEATING;
        this.iterations = 500;
        this.period = 1;
    }
    
    @Override
    public void onRun() {
        final Vector vector = new Vector();
        final Location location = this.getLocation();
        for (int i = 0; i < this.particlesPerIteration; ++i) {
            ++this.step;
            final float t = 3.1415927f / this.particles * this.step;
            final float r = MathUtils.sin(t) * this.size;
            final float s = 6.2831855f * t;
            vector.setX(this.xFactor * r * MathUtils.cos(s) + this.xOffset);
            vector.setZ(this.zFactor * r * MathUtils.sin(s) + this.zOffset);
            vector.setY(this.yFactor * this.size * MathUtils.cos(t) + this.yOffset);
            VectorUtils.rotateVector(vector, this.xRotation, this.yRotation, this.zRotation);
            this.display(this.particle, location.add(vector));
            location.subtract(vector);
        }
    }
}
