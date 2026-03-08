// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.entity;

import org.bukkit.entity.EntityType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.metadata.FixedMetadataValue;
import de.slikey.effectlib.util.RandomUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Item;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.Bukkit;
import java.util.Iterator;
import java.util.HashMap;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.entity.Entity;
import java.util.Map;
import de.slikey.effectlib.EffectLib;

public final class EntityManager
{
    private final EffectLib effectLib;
    private final Map<Entity, BukkitTask> entities;
    private boolean disposed;
    
    public EntityManager(final EffectLib effectLib) {
        this.disposed = false;
        this.effectLib = effectLib;
        this.entities = new HashMap<Entity, BukkitTask>();
    }
    
    public void removeAll() {
        for (final Map.Entry<Entity, BukkitTask> entry : this.entities.entrySet()) {
            entry.getKey().remove();
            entry.getValue().cancel();
        }
        this.entities.clear();
    }
    
    public void remove(final Entity entity) {
        this.entities.get(entity).cancel();
        this.entities.remove(entity);
        entity.remove();
    }
    
    public void add(final Entity entity, final int duration) {
        if (this.disposed) {
            throw new IllegalStateException("EffectManager is disposed and not able to accept any effects.");
        }
        final BukkitTask task = Bukkit.getScheduler().runTaskLater((Plugin)this.effectLib, (Runnable)new Runnable() {
            @Override
            public void run() {
                EntityManager.this.remove(entity);
            }
        }, (long)duration);
        this.entities.put(entity, task);
    }
    
    public Item spawnItem(final ItemStack is, final Location loc, final int duration) {
        final ItemMeta im = is.getItemMeta();
        im.setDisplayName("EffectItem" + ChatColor.RED + RandomUtils.random.nextInt(10000));
        is.setItemMeta(im);
        final Item i = loc.getWorld().dropItem(loc, is);
        i.setMetadata("EffectItem", (MetadataValue)new FixedMetadataValue((Plugin)EffectLib.instance(), (Object)0));
        this.add((Entity)i, duration);
        return i;
    }
    
    public Entity spawnEntity(final EntityType type, final Location loc, final int duration) {
        final Entity e = loc.getWorld().spawnEntity(loc, type);
        e.setMetadata("EffectItem", (MetadataValue)new FixedMetadataValue((Plugin)EffectLib.instance(), (Object)0));
        this.add(e, duration);
        return e;
    }
    
    public void dispose() {
        this.disposed = true;
        this.removeAll();
    }
}
