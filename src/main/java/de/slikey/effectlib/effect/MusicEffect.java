// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.Effect;

public class MusicEffect extends Effect
{
    public double radialsPerStep;
    public float radius;
    protected float step;
    
    public MusicEffect(final EffectManager effectManager) {
        super(effectManager);
        this.radialsPerStep = 0.39269908169872414;
        this.radius = 0.4f;
        this.step = 0.0f;
        this.type = EffectType.REPEATING;
        this.iterations = 400;
        this.period = 1;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        location.add(0.0, 1.899999976158142, 0.0);
        location.add(Math.cos(this.radialsPerStep * this.step) * this.radius, 0.0, Math.sin(this.radialsPerStep * this.step) * this.radius);
        ParticleEffect.NOTE.display(location, this.visibleRange, 0.0f, 0.0f, 0.0f, 0.5f, 1);
        ++this.step;
    }
}
