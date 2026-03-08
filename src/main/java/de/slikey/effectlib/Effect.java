// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib;

import de.slikey.effectlib.util.ParticleEffect;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.Bukkit;
import de.slikey.effectlib.util.DynamicLocation;
import org.bukkit.Material;
import org.bukkit.util.Vector;
import org.bukkit.Color;

public abstract class Effect implements Runnable
{
    public EffectType type;
    public Color color;
    public float speed;
    public int delay;
    public int period;
    public int iterations;
    public Integer duration;
    public Runnable callback;
    public float visibleRange;
    public boolean autoOrient;
    public Vector offset;
    public Vector relativeOffset;
    public Vector targetOffset;
    public float yawOffset;
    public float pitchOffset;
    public boolean updateLocations;
    public boolean updateDirections;
    public Material material;
    public Byte materialData;
    public int particleCount;
    public int particleOffsetX;
    public int particleOffsetY;
    public int particleOffsetZ;
    public boolean asynchronous;
    protected final EffectManager effectManager;
    protected Runnable asyncRunnableTask;
    private DynamicLocation origin;
    private DynamicLocation target;
    private boolean done;
    
    public Effect(final EffectManager effectManager) {
        this.type = EffectType.INSTANT;
        this.color = null;
        this.speed = 0.0f;
        this.delay = 0;
        this.period = 1;
        this.iterations = 0;
        this.duration = null;
        this.callback = null;
        this.visibleRange = 32.0f;
        this.autoOrient = false;
        this.offset = null;
        this.relativeOffset = null;
        this.targetOffset = null;
        this.yawOffset = 0.0f;
        this.pitchOffset = 0.0f;
        this.updateLocations = true;
        this.updateDirections = true;
        this.particleCount = 1;
        this.particleOffsetX = 0;
        this.particleOffsetY = 0;
        this.particleOffsetZ = 0;
        this.asynchronous = true;
        this.origin = null;
        this.target = null;
        this.done = false;
        if (effectManager == null) {
            throw new IllegalArgumentException("EffectManager cannot be null!");
        }
        this.effectManager = effectManager;
        this.visibleRange = (float)effectManager.getParticleRange();
    }
    
    public final void cancel() {
        this.cancel(true);
    }
    
    public final void cancel(final boolean callback) {
        if (callback) {
            this.done();
        }
        else {
            this.done = true;
        }
    }
    
    public final boolean isDone() {
        return this.done;
    }
    
    public abstract void onRun();
    
    public void onDone() {
    }
    
    @Override
    public final void run() {
        if (!this.validate()) {
            this.cancel();
            return;
        }
        if (this.done) {
            return;
        }
        if (this.asynchronous) {
            if (this.asyncRunnableTask == null) {
                final Effect effect = this;
                this.asyncRunnableTask = new Runnable() {
                    @Override
                    public void run() {
                        try {
                            effect.onRun();
                        }
                        catch (final Exception ex) {
                            Effect.this.effectManager.onError(ex);
                            Bukkit.getScheduler().runTask(Effect.this.effectManager.getOwningPlugin(), (Runnable)new Runnable() {
                                @Override
                                public void run() {
                                    Effect.this.done();
                                }
                            });
                        }
                    }
                };
            }
            Bukkit.getScheduler().runTaskAsynchronously(this.effectManager.getOwningPlugin(), this.asyncRunnableTask);
        }
        else {
            try {
                this.onRun();
            }
            catch (final Exception ex) {
                this.done();
                this.effectManager.onError(ex);
            }
        }
        if (this.type == EffectType.REPEATING) {
            if (this.iterations == -1) {
                return;
            }
            --this.iterations;
            if (this.iterations < 1) {
                this.done();
            }
        }
        else {
            this.done();
        }
    }
    
    public final void start() {
        this.updateDuration();
        this.effectManager.start(this);
    }
    
    public final void infinite() {
        this.type = EffectType.REPEATING;
        this.iterations = -1;
    }
    
    public Entity getEntity() {
        return (this.origin == null) ? null : this.origin.getEntity();
    }
    
    public Entity getTargetEntity() {
        return (this.target == null) ? null : this.target.getEntity();
    }
    
    public final Location getLocation() {
        return (this.origin == null) ? null : this.origin.getLocation();
    }
    
    public final Location getTarget() {
        return (this.target == null) ? null : this.target.getLocation();
    }
    
    public void setDynamicOrigin(final DynamicLocation location) {
        if (location == null) {
            throw new IllegalArgumentException("Origin Location cannot be null!");
        }
        this.origin = location;
        if (this.origin == null) {
            return;
        }
        if (this.offset != null) {
            this.origin.addOffset(this.offset);
        }
        if (this.relativeOffset != null) {
            this.origin.addRelativeOffset(this.relativeOffset);
        }
        this.origin.setDirectionOffset(this.yawOffset, this.pitchOffset);
        this.origin.setUpdateLocation(this.updateLocations);
        this.origin.setUpdateDirection(this.updateDirections);
    }
    
    public void setDynamicTarget(final DynamicLocation location) {
        this.target = location;
        if (this.target != null && this.targetOffset != null) {
            this.target.addOffset(this.targetOffset);
        }
        if (this.target != null) {
            this.target.setUpdateLocation(this.updateLocations);
            this.target.setUpdateDirection(this.updateDirections);
        }
    }
    
    protected final boolean validate() {
        this.updateLocation();
        this.updateTarget();
        final Location location = this.getLocation();
        if (location == null) {
            return false;
        }
        if (this.autoOrient) {
            final Location targetLocation = (this.target == null) ? null : this.target.getLocation();
            if (targetLocation != null) {
                final Vector direction = targetLocation.toVector().subtract(location.toVector());
                location.setDirection(direction);
                targetLocation.setDirection(direction.multiply(-1));
            }
        }
        return true;
    }
    
    protected void updateDuration() {
        if (this.duration != null) {
            if (this.period < 1) {
                this.period = 1;
            }
            this.iterations = this.duration / this.period / 50;
        }
    }
    
    protected void updateLocation() {
        if (this.origin != null) {
            this.origin.update();
        }
    }
    
    protected void updateTarget() {
        if (this.target != null) {
            this.target.update();
        }
    }
    
    protected void display(final ParticleEffect effect, final Location location) {
        this.display(effect, location, this.color);
    }
    
    protected void display(final ParticleEffect particle, final Location location, final Color color) {
        this.display(particle, location, color, this.speed, this.particleCount);
    }
    
    protected void display(final ParticleEffect particle, final Location location, final float speed, final int amount) {
        this.display(particle, location, this.color, speed, amount);
    }
    
    protected void display(final ParticleEffect particle, final Location location, final Color color, final float speed, final int amount) {
        particle.display(particle.getData(this.material, this.materialData), location, color, this.visibleRange, (float)this.particleOffsetX, (float)this.particleOffsetY, (float)this.particleOffsetZ, speed, amount);
    }
    
    private void done() {
        this.done = true;
        this.effectManager.done(this);
        this.onDone();
    }
}
