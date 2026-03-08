// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class ConeEffect extends Effect
{
    public ParticleEffect particle;
    public float lengthGrow;
    public double angularVelocity;
    public int particles;
    public float radiusGrow;
    public int particlesCone;
    public double rotation;
    public boolean randomize;
    protected int step;
    
    public ConeEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.lengthGrow = 0.05f;
        this.angularVelocity = 0.19634954084936207;
        this.particles = 10;
        this.radiusGrow = 0.006f;
        this.particlesCone = 180;
        this.rotation = 0.0;
        this.randomize = false;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 200;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int x = 0; x < this.particles; ++x) {
            if (this.step > this.particlesCone) {
                this.step = 0;
            }
            if (this.randomize && this.step == 0) {
                this.rotation = RandomUtils.getRandomAngle();
            }
            final double angle = this.step * this.angularVelocity + this.rotation;
            final float radius = this.step * this.radiusGrow;
            final float length = this.step * this.lengthGrow;
            final Vector v = new Vector(Math.cos(angle) * radius, (double)length, Math.sin(angle) * radius);
            VectorUtils.rotateAroundAxisX(v, (location.getPitch() + 90.0f) * 0.017453292f);
            VectorUtils.rotateAroundAxisY(v, -location.getYaw() * 0.017453292f);
            location.add(v);
            this.display(this.particle, location);
            location.subtract(v);
            ++this.step;
        }
    }
}
