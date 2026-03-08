// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.entity.Entity;
import org.bukkit.Location;
import org.bukkit.EntityEffect;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.Effect;

public class BleedEffect extends Effect
{
    public boolean hurt;
    @Deprecated
    public int duration;
    public int color;
    
    public BleedEffect(final EffectManager effectManager) {
        super(effectManager);
        this.hurt = true;
        this.duration = 10;
        this.color = 152;
        this.type = EffectType.REPEATING;
        this.period = 4;
        this.iterations = 25;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        location.add(0.0, (double)(RandomUtils.random.nextFloat() * 1.75f), 0.0);
        location.getWorld().playEffect(location, org.bukkit.Effect.STEP_SOUND, this.color);
        final Entity entity = this.getEntity();
        if (this.hurt && entity != null) {
            entity.playEffect(EntityEffect.HURT);
        }
    }
}
