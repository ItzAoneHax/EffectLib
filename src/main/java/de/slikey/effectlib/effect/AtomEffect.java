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
import org.bukkit.Color;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class AtomEffect extends Effect
{
    public ParticleEffect particleNucleus;
    public Color colorNucleus;
    public ParticleEffect particleOrbital;
    public Color colorOrbital;
    public double radius;
    public float radiusNucleus;
    public int particlesNucleus;
    public int particlesOrbital;
    public int orbitals;
    public double rotation;
    public double angularVelocity;
    protected int step;
    
    public AtomEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particleNucleus = ParticleEffect.DRIP_WATER;
        this.colorNucleus = null;
        this.particleOrbital = ParticleEffect.DRIP_LAVA;
        this.colorOrbital = null;
        this.radius = 3.0;
        this.radiusNucleus = 0.2f;
        this.particlesNucleus = 10;
        this.particlesOrbital = 10;
        this.orbitals = 3;
        this.rotation = 0.0;
        this.angularVelocity = 0.039269908169872414;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 200;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int i = 0; i < this.particlesNucleus; ++i) {
            final Vector v = RandomUtils.getRandomVector().multiply(this.radius * this.radiusNucleus);
            location.add(v);
            this.display(this.particleNucleus, location, this.colorNucleus);
            location.subtract(v);
        }
        for (int i = 0; i < this.particlesOrbital; ++i) {
            final double angle = this.step * this.angularVelocity;
            for (int j = 0; j < this.orbitals; ++j) {
                final double xRotation = 3.141592653589793 / this.orbitals * j;
                final Vector v2 = new Vector(Math.cos(angle), Math.sin(angle), 0.0).multiply(this.radius);
                VectorUtils.rotateAroundAxisX(v2, xRotation);
                VectorUtils.rotateAroundAxisY(v2, this.rotation);
                location.add(v2);
                this.display(this.particleOrbital, location, this.colorOrbital);
                location.subtract(v2);
            }
            ++this.step;
        }
    }
}
