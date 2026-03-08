// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.util.Vector;
import org.bukkit.Location;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.Color;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class DiscoBallEffect extends Effect
{
    public float sphereRadius;
    public int max;
    public ParticleEffect sphereParticle;
    public ParticleEffect lineParticle;
    public Color sphereColor;
    public Color lineColor;
    public int maxLines;
    public int lineParticles;
    public int sphereParticles;
    public Direction direction;
    
    public DiscoBallEffect(final EffectManager manager) {
        super(manager);
        this.sphereRadius = 0.6f;
        this.max = 15;
        this.sphereParticle = ParticleEffect.FLAME;
        this.lineParticle = ParticleEffect.REDSTONE;
        this.sphereColor = null;
        this.lineColor = null;
        this.maxLines = 7;
        this.lineParticles = 100;
        this.sphereParticles = 50;
        this.direction = Direction.DOWN;
        this.type = EffectType.REPEATING;
        this.period = 7;
        this.iterations = 500;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int mL = RandomUtils.random.nextInt(this.maxLines - 2) + 2, m = 0; m < mL * 2; ++m) {
            final double x = RandomUtils.random.nextInt(this.max - this.max * -1) + this.max * -1;
            double y = RandomUtils.random.nextInt(this.max - this.max * -1) + this.max * -1;
            final double z = RandomUtils.random.nextInt(this.max - this.max * -1) + this.max * -1;
            if (this.direction == Direction.DOWN) {
                y = RandomUtils.random.nextInt(this.max * 2 - this.max) + this.max;
            }
            else if (this.direction == Direction.UP) {
                y = RandomUtils.random.nextInt(this.max * -1 - this.max * -2) + this.max * -2;
            }
            final Location target = location.clone().subtract(x, y, z);
            if (target == null) {
                this.cancel();
                return;
            }
            final Vector link = target.toVector().subtract(location.toVector());
            final float length = (float)link.length();
            link.normalize();
            final float ratio = length / this.lineParticles;
            final Vector v = link.multiply(ratio);
            final Location loc = location.clone().subtract(v);
            for (int i = 0; i < this.lineParticles; ++i) {
                loc.add(v);
                this.display(this.lineParticle, loc, this.lineColor);
            }
        }
        for (int j = 0; j < this.sphereParticles; ++j) {
            final Vector vector = RandomUtils.getRandomVector().multiply(this.sphereRadius);
            location.add(vector);
            this.display(this.sphereParticle, location, this.sphereColor);
            location.subtract(vector);
        }
    }
    
    public enum Direction
    {
        UP, 
        DOWN, 
        BOTH;
    }
}
