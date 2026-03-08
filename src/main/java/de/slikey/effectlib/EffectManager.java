// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib;

import java.util.ArrayList;
import java.lang.reflect.Field;
import org.bukkit.util.Vector;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Sound;
import de.slikey.effectlib.util.ParticleEffect;
import org.bukkit.util.NumberConversions;
import java.util.logging.Level;
import java.util.Iterator;
import java.util.Collection;
import java.lang.reflect.Constructor;
import de.slikey.effectlib.util.DynamicLocation;
import org.bukkit.entity.Entity;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.Bukkit;
import java.util.HashMap;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.plugin.Plugin;
import java.util.Map;
import java.util.List;
import de.slikey.effectlib.util.Disposable;

public final class EffectManager implements Disposable
{
    private static List<EffectManager> effectManagers;
    private static Map<String, Class<? extends Effect>> effectClasses;
    private final Plugin owningPlugin;
    private final Map<Effect, BukkitTask> effects;
    private boolean disposed;
    private boolean disposeOnTermination;
    private boolean debug;
    private int visibleRange;
    
    public EffectManager(final Plugin owningPlugin) {
        this.debug = false;
        this.visibleRange = 32;
        this.owningPlugin = owningPlugin;
        this.effects = new HashMap<Effect, BukkitTask>();
        this.disposed = false;
        this.disposeOnTermination = false;
    }
    
    public void start(final Effect effect) {
        if (this.disposed) {
            throw new IllegalStateException("EffectManager is disposed and not able to accept any effects.");
        }
        if (this.disposeOnTermination) {
            throw new IllegalStateException("EffectManager is awaiting termination to dispose and not able to accept any effects.");
        }
        if (this.effects.containsKey(effect)) {
            effect.cancel(false);
        }
        final BukkitScheduler s = Bukkit.getScheduler();
        BukkitTask task = null;
        switch (effect.type) {
            case INSTANT: {
                task = s.runTask(this.owningPlugin, (Runnable)effect);
                break;
            }
            case DELAYED: {
                task = s.runTaskLater(this.owningPlugin, (Runnable)effect, (long)effect.delay);
                break;
            }
            case REPEATING: {
                task = s.runTaskTimer(this.owningPlugin, (Runnable)effect, (long)effect.delay, (long)effect.period);
                break;
            }
        }
        synchronized (this) {
            this.effects.put(effect, task);
        }
    }
    
    public Effect start(final String effectClass, final ConfigurationSection parameters, final Location origin, final Entity originEntity) {
        return this.start(effectClass, parameters, origin, null, originEntity, null, null);
    }
    
    public Effect start(final String effectClass, final ConfigurationSection parameters, final Entity originEntity) {
        return this.start(effectClass, parameters, (originEntity == null) ? null : originEntity.getLocation(), null, originEntity, null, null);
    }
    
    public Effect start(final String effectClass, final ConfigurationSection parameters, final Location origin) {
        return this.start(effectClass, parameters, origin, null, null, null, null);
    }
    
    public Effect start(final String effectClass, final ConfigurationSection parameters, final Location origin, final Location target, final Entity originEntity, final Entity targetEntity, final Map<String, String> parameterMap) {
        return this.start(effectClass, parameters, new DynamicLocation(origin, originEntity), new DynamicLocation(target, targetEntity), parameterMap);
    }
    
    public Effect start(String effectClass, final ConfigurationSection parameters, final DynamicLocation origin, final DynamicLocation target, final Map<String, String> parameterMap) {
        Class<? extends Effect> effectLibClass;
        try {
            if (!effectClass.contains(".")) {
                effectClass = "de.slikey.effectlib.effect." + effectClass;
                if (!effectClass.endsWith("Effect")) {
                    effectClass += "Effect";
                }
            }
            effectLibClass = EffectManager.effectClasses.get(effectClass);
            if (effectLibClass == null) {
                effectLibClass = (Class<? extends Effect>)Class.forName(effectClass);
                EffectManager.effectClasses.put(effectClass, effectLibClass);
            }
        }
        catch (final Throwable ex) {
            this.owningPlugin.getLogger().info("Error loading EffectLib class: " + effectClass + ": " + ex.getMessage());
            return null;
        }
        Effect effect = null;
        try {
            final Constructor<? extends Effect> constructor = effectLibClass.getConstructor(EffectManager.class);
            effect = constructor.newInstance(this);
        }
        catch (final Exception ex2) {
            this.owningPlugin.getLogger().warning("Error creating Effect class: " + effectClass);
        }
        if (effect == null) {
            return null;
        }
        final Collection<String> keys = parameters.getKeys(false);
        for (final String key : keys) {
            if (key.equals("class")) {
                continue;
            }
            if (this.setField(effect, key, parameters, parameterMap) || !this.debug) {
                continue;
            }
            this.owningPlugin.getLogger().warning("Unable to assign EffectLib property " + key + " of class " + effectLibClass.getName());
        }
        effect.setDynamicOrigin(origin);
        effect.setDynamicTarget(target);
        effect.start();
        return effect;
    }
    
    public void cancel(final boolean callback) {
        for (final Map.Entry<Effect, BukkitTask> entry : this.effects.entrySet()) {
            entry.getKey().cancel(callback);
        }
    }
    
    public void done(final Effect effect) {
        synchronized (this) {
            final BukkitTask existingTask = this.effects.get(effect);
            if (existingTask != null) {
                existingTask.cancel();
            }
            this.effects.remove(effect);
        }
        if (effect.callback != null) {
            Bukkit.getScheduler().runTask(this.owningPlugin, effect.callback);
        }
        if (this.disposeOnTermination && this.effects.isEmpty()) {
            this.dispose();
        }
    }
    
    @Override
    public void dispose() {
        if (this.disposed) {
            return;
        }
        this.disposed = true;
        this.cancel(false);
        if (EffectManager.effectManagers != null) {
            EffectManager.effectManagers.remove(this);
        }
    }
    
    public void disposeOnTermination() {
        this.disposeOnTermination = true;
        if (this.effects.isEmpty()) {
            this.dispose();
        }
    }
    
    public void enableDebug(final boolean enable) {
        this.debug = enable;
    }
    
    public boolean isDebugEnabled() {
        return this.debug;
    }
    
    public void onError(final Throwable ex) {
        if (this.debug) {
            this.owningPlugin.getLogger().log(Level.WARNING, "Particle Effect error", ex);
        }
    }
    
    public int getParticleRange() {
        return this.visibleRange;
    }
    
    public void setParticleRange(final int range) {
        this.visibleRange = range;
    }
    
    public Plugin getOwningPlugin() {
        return this.owningPlugin;
    }
    
    protected boolean setField(final Object effect, final String key, final ConfigurationSection section, final Map<String, String> parameterMap) {
        try {
            String value = section.getString(key);
            if (parameterMap != null && !parameterMap.isEmpty() && value.startsWith("$")) {
                final String parameterValue = parameterMap.get(value);
                value = ((parameterValue == null) ? value : parameterValue);
            }
            final Field field = effect.getClass().getField(key);
            if (field.getType().equals(Integer.TYPE) || field.getType().equals(Integer.class)) {
                field.set(effect, NumberConversions.toInt((Object)value));
            }
            else if (field.getType().equals(Float.TYPE) || field.getType().equals(Float.class)) {
                field.set(effect, NumberConversions.toFloat((Object)value));
            }
            else if (field.getType().equals(Double.TYPE) || field.getType().equals(Double.class)) {
                field.set(effect, NumberConversions.toDouble((Object)value));
            }
            else if (field.getType().equals(Boolean.TYPE) || field.getType().equals(Boolean.class)) {
                field.set(effect, value.equalsIgnoreCase("true"));
            }
            else if (field.getType().equals(Long.TYPE) || field.getType().equals(Long.class)) {
                field.set(effect, NumberConversions.toLong((Object)value));
            }
            else if (field.getType().equals(Short.TYPE) || field.getType().equals(Short.class)) {
                field.set(effect, NumberConversions.toShort((Object)value));
            }
            else if (field.getType().equals(Byte.TYPE) || field.getType().equals(Byte.class)) {
                field.set(effect, NumberConversions.toByte((Object)value));
            }
            else if (field.getType().isAssignableFrom(String.class)) {
                field.set(effect, value);
            }
            else if (field.getType().isAssignableFrom(ParticleEffect.class)) {
                final ParticleEffect particleType = ParticleEffect.valueOf(value.toUpperCase());
                field.set(effect, particleType);
            }
            else if (field.getType().isAssignableFrom(EffectType.class)) {
                final EffectType effectType = EffectType.valueOf(value.toUpperCase());
                field.set(effect, effectType);
            }
            else if (field.getType().equals(Sound.class)) {
                try {
                    final Sound sound = Sound.valueOf(value.toUpperCase());
                    field.set(effect, sound);
                }
                catch (final Exception ex) {
                    this.onError(ex);
                }
            }
            else if (field.getType().equals(Material.class)) {
                try {
                    final Material material = Material.valueOf(value.toUpperCase());
                    field.set(effect, material);
                }
                catch (final Exception ex) {
                    this.onError(ex);
                }
            }
            else if (field.getType().equals(Color.class)) {
                try {
                    final Integer rgb = Integer.parseInt(value, 16);
                    final Color color = Color.fromRGB((int)rgb);
                    field.set(effect, color);
                }
                catch (final Exception ex) {
                    this.onError(ex);
                }
            }
            else {
                if (!field.getType().equals(Vector.class)) {
                    return false;
                }
                double x = 0.0;
                double y = 0.0;
                double z = 0.0;
                try {
                    final String[] pieces = value.split(",");
                    x = ((pieces.length > 0) ? Double.parseDouble(pieces[0]) : 0.0);
                    y = ((pieces.length > 1) ? Double.parseDouble(pieces[1]) : 0.0);
                    z = ((pieces.length > 2) ? Double.parseDouble(pieces[2]) : 0.0);
                }
                catch (final Exception ex2) {
                    this.onError(ex2);
                }
                field.set(effect, new Vector(x, y, z));
            }
            return true;
        }
        catch (final Exception ex3) {
            this.onError(ex3);
            return false;
        }
    }
    
    public static void initialize() {
        EffectManager.effectManagers = new ArrayList<EffectManager>();
    }
    
    public static List<EffectManager> getManagers() {
        if (EffectManager.effectManagers == null) {
            initialize();
        }
        return EffectManager.effectManagers;
    }
    
    public static void disposeAll() {
        if (EffectManager.effectManagers != null) {
            final Iterator<EffectManager> i = EffectManager.effectManagers.iterator();
            while (i.hasNext()) {
                final EffectManager em = i.next();
                i.remove();
                em.dispose();
            }
        }
    }
    
    static {
        EffectManager.effectClasses = new HashMap<String, Class<? extends Effect>>();
    }
}
