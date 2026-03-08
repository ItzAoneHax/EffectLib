// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.Color;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class DnaEffect extends Effect
{
    public ParticleEffect particleHelix;
    public Color colorHelix;
    public ParticleEffect particleBase1;
    public Color colorBase1;
    public ParticleEffect particleBase2;
    public Color colorBase2;
    public double radials;
    public float radius;
    public int particlesHelix;
    public int particlesBase;
    public float length;
    public float grow;
    public float baseInterval;
    protected int step;
    
    public DnaEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particleHelix = ParticleEffect.FLAME;
        this.colorHelix = null;
        this.particleBase1 = ParticleEffect.WATER_WAKE;
        this.colorBase1 = null;
        this.particleBase2 = ParticleEffect.REDSTONE;
        this.colorBase2 = null;
        this.radials = 0.10471975511965977;
        this.radius = 1.5f;
        this.particlesHelix = 3;
        this.particlesBase = 15;
        this.length = 15.0f;
        this.grow = 0.2f;
        this.baseInterval = 10.0f;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 500;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int j = 0; j < this.particlesHelix; ++j) {
            if (this.step * this.grow > this.length) {
                this.step = 0;
            }
            for (int i = 0; i < 2; ++i) {
                final double angle = this.step * this.radials + 3.141592653589793 * i;
                final Vector v = new Vector(Math.cos(angle) * this.radius, (double)(this.step * this.grow), Math.sin(angle) * this.radius);
                this.drawParticle(location, v, this.particleHelix, this.colorHelix);
            }
            if (this.step % this.baseInterval == 0.0f) {
                for (int i = -this.particlesBase; i <= this.particlesBase; ++i) {
                    if (i != 0) {
                        ParticleEffect particle = this.particleBase1;
                        Color color = this.colorBase1;
                        if (i < 0) {
                            particle = this.particleBase2;
                            color = this.colorBase2;
                        }
                        final double angle2 = this.step * this.radials;
                        final Vector v2 = new Vector(Math.cos(angle2), 0.0, Math.sin(angle2)).multiply(this.radius * i / this.particlesBase).setY(this.step * this.grow);
                        this.drawParticle(location, v2, particle, color);
                    }
                }
            }
            ++this.step;
        }
    }
    
    protected void drawParticle(final Location location, final Vector v, final ParticleEffect particle, final Color color) {
        VectorUtils.rotateAroundAxisX(v, (location.getPitch() + 90.0f) * 0.017453292f);
        VectorUtils.rotateAroundAxisY(v, -location.getYaw() * 0.017453292f);
        location.add(v);
        this.display(particle, location, color);
        location.subtract(v);
    }
}
