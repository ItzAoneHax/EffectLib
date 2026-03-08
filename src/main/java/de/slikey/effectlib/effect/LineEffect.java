// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.util.Vector;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class LineEffect extends Effect
{
    public ParticleEffect particle;
    public boolean isZigZag;
    public int zigZags;
    public Vector zigZagOffset;
    public int particles;
    public double length;
    protected boolean zag;
    protected int step;
    
    public LineEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.isZigZag = false;
        this.zigZags = 10;
        this.zigZagOffset = new Vector(0.0, 0.1, 0.0);
        this.particles = 100;
        this.length = 0.0;
        this.zag = false;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 1;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        Location target = null;
        if (this.length > 0.0) {
            target = location.clone().add(location.getDirection().normalize().multiply(this.length));
        }
        else {
            target = this.getTarget();
        }
        final double amount = this.particles / this.zigZags;
        if (target == null) {
            this.cancel();
            return;
        }
        final Vector link = target.toVector().subtract(location.toVector());
        final float length = (float)link.length();
        link.normalize();
        final float ratio = length / this.particles;
        final Vector v = link.multiply(ratio);
        final Location loc = location.clone().subtract(v);
        for (int i = 0; i < this.particles; ++i) {
            if (this.isZigZag) {
                if (this.zag) {
                    loc.add(this.zigZagOffset);
                }
                else {
                    loc.subtract(this.zigZagOffset);
                }
            }
            if (this.step >= amount) {
                if (this.zag) {
                    this.zag = false;
                }
                else {
                    this.zag = true;
                }
                this.step = 0;
            }
            ++this.step;
            loc.add(v);
            this.display(this.particle, loc);
        }
    }
}
