// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class SmokeEffect extends Effect
{
    public ParticleEffect particle;
    
    public SmokeEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.SMOKE_NORMAL;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 300;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        for (int i = 0; i < 20; ++i) {
            location.add(RandomUtils.getRandomCircleVector().multiply(RandomUtils.random.nextDouble() * 0.6));
            location.add(0.0, (double)(RandomUtils.random.nextFloat() * 2.0f), 0.0);
            this.display(this.particle, location);
        }
    }
}
