// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.Effect;

public class TurnEffect extends Effect
{
    public float step;
    
    public TurnEffect(final EffectManager effectManager) {
        super(effectManager);
        this.step = 11.25f;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = (int)(1800.0f / this.step);
        this.asynchronous = false;
    }
    
    @Override
    public void onRun() {
        final Entity entity = this.getEntity();
        if (entity == null) {
            this.cancel();
            return;
        }
        final Location loc = entity.getLocation();
        loc.setYaw(loc.getYaw() + this.step);
        entity.teleport(loc);
    }
}
