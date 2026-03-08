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

public class VortexEffect extends Effect
{
    public ParticleEffect particle;
    public float radius;
    public float grow;
    public double radials;
    public int circles;
    public int helixes;
    protected int step;
    
    public VortexEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.radius = 2.0f;
        this.grow = 0.05f;
        this.radials = 0.19634954084936207;
        this.circles = 3;
        this.helixes = 4;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 200;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int x = 0; x < this.circles; ++x) {
            for (int i = 0; i < this.helixes; ++i) {
                final double angle = this.step * this.radials + 6.283185307179586 * i / this.helixes;
                final Vector v = new Vector(Math.cos(angle) * this.radius, (double)(this.step * this.grow), Math.sin(angle) * this.radius);
                VectorUtils.rotateAroundAxisX(v, (location.getPitch() + 90.0f) * 0.017453292f);
                VectorUtils.rotateAroundAxisY(v, -location.getYaw() * 0.017453292f);
                location.add(v);
                this.display(this.particle, location);
                location.subtract(v);
            }
            ++this.step;
        }
    }
}
