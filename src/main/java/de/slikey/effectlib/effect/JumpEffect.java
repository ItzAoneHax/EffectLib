// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.Effect;

public class JumpEffect extends Effect
{
    public float power;
    
    public JumpEffect(final EffectManager effectManager) {
        super(effectManager);
        this.power = 0.5f;
        this.type = EffectType.INSTANT;
        this.period = 20;
        this.iterations = 1;
        this.asynchronous = false;
    }
    
    @Override
    public void onRun() {
        final Entity entity = this.getEntity();
        if (entity == null) {
            this.cancel();
            return;
        }
        final Vector v = entity.getVelocity();
        v.setY(v.getY() + this.power);
        entity.setVelocity(v);
    }
}
