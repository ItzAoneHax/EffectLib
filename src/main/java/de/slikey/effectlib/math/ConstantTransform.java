// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import org.bukkit.configuration.ConfigurationSection;

public class ConstantTransform implements Transform
{
    private double value;
    
    public ConstantTransform() {
    }
    
    public ConstantTransform(final double value) {
        this.value = value;
    }
    
    @Override
    public void load(final ConfigurationSection parameters) {
        this.value = parameters.getDouble("value");
    }
    
    @Override
    public double get(final double t) {
        return this.value;
    }
}
