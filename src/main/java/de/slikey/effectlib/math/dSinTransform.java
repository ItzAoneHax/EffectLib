// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import org.bukkit.configuration.ConfigurationSection;

public class dSinTransform implements Transform
{
    private Transform a;
    private Transform b;
    private Transform c;
    
    @Override
    public void load(final ConfigurationSection parameters) {
        this.a = Transforms.loadTransform(parameters, "a");
        this.b = Transforms.loadTransform(parameters, "b");
        this.c = Transforms.loadTransform(parameters, "c");
    }
    
    @Override
    public double get(final double t) {
        final double bValue = this.b.get(t);
        return this.a.get(t) * bValue * Math.cos(bValue * (t + this.c.get(t)));
    }
}
