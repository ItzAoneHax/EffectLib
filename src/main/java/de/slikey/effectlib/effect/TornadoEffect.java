// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import java.util.ArrayList;
import java.util.Iterator;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.Color;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class TornadoEffect extends Effect
{
    public ParticleEffect tornadoParticle;
    public Color tornadoColor;
    public ParticleEffect cloudParticle;
    public Color cloudColor;
    public float cloudSize;
    public double yOffset;
    public float tornadoHeight;
    public float maxTornadoRadius;
    public boolean showCloud;
    public boolean showTornado;
    public double distance;
    protected int step;
    
    public TornadoEffect(final EffectManager manager) {
        super(manager);
        this.tornadoParticle = ParticleEffect.FLAME;
        this.tornadoColor = null;
        this.cloudParticle = ParticleEffect.CLOUD;
        this.cloudColor = null;
        this.cloudSize = 2.5f;
        this.yOffset = 0.8;
        this.tornadoHeight = 5.0f;
        this.maxTornadoRadius = 5.0f;
        this.showCloud = true;
        this.showTornado = true;
        this.distance = 0.375;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 5;
        this.iterations = 20;
    }
    
    @Override
    public void onRun() {
        final Location l = this.getLocation().add(0.0, this.yOffset, 0.0);
        for (int i = 0; i < 100.0f * this.cloudSize; ++i) {
            final Vector v = RandomUtils.getRandomCircleVector().multiply(RandomUtils.random.nextDouble() * this.cloudSize);
            if (this.showCloud) {
                this.display(this.cloudParticle, l.add(v), this.cloudColor, 0.0f, 7);
                l.subtract(v);
            }
        }
        final Location t = l.clone().add(0.0, 0.2, 0.0);
        final double r = 0.45 * (this.maxTornadoRadius * (2.35 / this.tornadoHeight));
        for (double y = 0.0; y < this.tornadoHeight; y += this.distance) {
            double fr = r * y;
            if (fr > this.maxTornadoRadius) {
                fr = this.maxTornadoRadius;
            }
            for (final Vector v2 : this.createCircle(y, fr)) {
                if (this.showTornado) {
                    this.display(this.tornadoParticle, t.add(v2), this.tornadoColor);
                    t.subtract(v2);
                    ++this.step;
                }
            }
        }
        l.subtract(0.0, this.yOffset, 0.0);
    }
    
    public ArrayList<Vector> createCircle(final double y, final double radius) {
        final double amount = radius * 64.0;
        final double inc = 6.283185307179586 / amount;
        final ArrayList<Vector> vecs = new ArrayList<Vector>();
        for (int i = 0; i < amount; ++i) {
            final double angle = i * inc;
            final double x = radius * Math.cos(angle);
            final double z = radius * Math.sin(angle);
            final Vector v = new Vector(x, y, z);
            vecs.add(v);
        }
        return vecs;
    }
}
