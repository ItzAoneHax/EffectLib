// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import org.bukkit.configuration.ConfigurationSection;

public class EchoTransform implements Transform
{
    @Override
    public void load(final ConfigurationSection parameters) {
    }
    
    @Override
    public double get(final double t) {
        return t;
    }
}
