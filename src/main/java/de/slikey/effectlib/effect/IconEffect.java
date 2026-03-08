// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class IconEffect extends Effect
{
    public ParticleEffect particle;
    public int yOffset;
    
    public IconEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.VILLAGER_ANGRY;
        this.yOffset = 2;
        this.type = EffectType.REPEATING;
        this.period = 4;
        this.iterations = 25;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        location.add(0.0, (double)this.yOffset, 0.0);
        this.display(this.particle, location);
    }
}
