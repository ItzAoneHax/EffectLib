// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import de.slikey.effectlib.util.RandomUtils;
import java.util.ArrayList;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import java.util.List;
import de.slikey.effectlib.Effect;

public class DragonEffect extends Effect
{
    protected final List<Float> rndF;
    protected final List<Double> rndAngle;
    public ParticleEffect particle;
    public float pitch;
    public int arcs;
    public int particles;
    public int stepsPerIteration;
    public float length;
    protected int step;
    
    public DragonEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.pitch = 0.1f;
        this.arcs = 20;
        this.particles = 30;
        this.stepsPerIteration = 2;
        this.length = 4.0f;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 200;
        this.rndF = new ArrayList<Float>(this.arcs);
        this.rndAngle = new ArrayList<Double>(this.arcs);
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int j = 0; j < this.stepsPerIteration; ++j) {
            if (this.step % this.particles == 0) {
                this.rndF.clear();
                this.rndAngle.clear();
            }
            while (this.rndF.size() < this.arcs) {
                this.rndF.add(RandomUtils.random.nextFloat());
            }
            while (this.rndAngle.size() < this.arcs) {
                this.rndAngle.add(RandomUtils.getRandomAngle());
            }
            for (int i = 0; i < this.arcs; ++i) {
                final float pitch = this.rndF.get(i) * 2.0f * this.pitch - this.pitch;
                final float x = this.step % this.particles * this.length / this.particles;
                final float y = (float)(pitch * Math.pow(x, 2.0));
                final Vector v = new Vector(x, y, 0.0f);
                VectorUtils.rotateAroundAxisX(v, this.rndAngle.get(i));
                VectorUtils.rotateAroundAxisZ(v, -location.getPitch() * 0.017453292f);
                VectorUtils.rotateAroundAxisY(v, -(location.getYaw() + 90.0f) * 0.017453292f);
                this.display(this.particle, location.add(v));
                location.subtract(v);
            }
            ++this.step;
        }
    }
}
