// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import java.util.Iterator;
import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import java.util.ArrayList;
import de.slikey.effectlib.EffectManager;
import org.bukkit.World;
import org.bukkit.util.Vector;
import java.util.List;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class TraceEffect extends Effect
{
    public ParticleEffect particle;
    public int refresh;
    public int maxWayPoints;
    protected final List<Vector> wayPoints;
    protected int step;
    protected World world;
    
    public TraceEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.refresh = 5;
        this.maxWayPoints = 30;
        this.wayPoints = new ArrayList<Vector>();
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 600;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        if (this.world == null) {
            this.world = location.getWorld();
        }
        else if (!location.getWorld().equals(this.world)) {
            this.cancel(true);
            return;
        }
        synchronized (this.wayPoints) {
            if (this.wayPoints.size() >= this.maxWayPoints) {
                this.wayPoints.remove(0);
            }
        }
        this.wayPoints.add(location.toVector());
        ++this.step;
        if (this.step % this.refresh != 0) {
            return;
        }
        synchronized (this.wayPoints) {
            for (final Vector position : this.wayPoints) {
                final Location particleLocation = new Location(this.world, position.getX(), position.getY(), position.getZ());
                this.display(this.particle, particleLocation);
            }
        }
    }
}
