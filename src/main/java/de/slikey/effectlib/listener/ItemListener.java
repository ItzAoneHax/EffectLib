// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.listener;

import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.Listener;

public class ItemListener implements Listener
{
    public static final String ITEM_IDENTIFIER = "EffectItem";
    
    @EventHandler
    public void onItemPickup(final PlayerPickupItemEvent event) {
        if (event.getItem().hasMetadata("EffectItem")) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onItemDespawn(final ItemDespawnEvent event) {
        if (event.getEntity().hasMetadata("EffectItem")) {
            event.setCancelled(true);
        }
    }
}
