// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib;

import org.bukkit.event.Listener;
import de.slikey.effectlib.listener.ItemListener;
import java.util.List;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.HandlerList;
import de.slikey.effectlib.entity.EntityManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class EffectLib extends JavaPlugin
{
    private static EffectLib instance;
    private EntityManager entityManager;
    
    public EffectLib() {
        EffectLib.instance = this;
    }
    
    public void onEnable() {
        this.entityManager = new EntityManager(this);
        EffectManager.initialize();
        this.loadListeners();
    }
    
    public void onDisable() {
        this.entityManager.dispose();
        EffectManager.disposeAll();
        HandlerList.unregisterAll((Plugin)this);
    }
    
    public EntityManager getEntityManager() {
        return this.entityManager;
    }
    
    public List<EffectManager> getEffectManagers() {
        return EffectManager.getManagers();
    }
    
    private void loadListeners() {
        this.getServer().getPluginManager().registerEvents((Listener)new ItemListener(), (Plugin)this);
    }
    
    public static EffectLib instance() {
        return EffectLib.instance;
    }
}
