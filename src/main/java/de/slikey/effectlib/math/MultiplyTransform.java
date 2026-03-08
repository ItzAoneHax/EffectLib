// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import java.util.Iterator;
import org.bukkit.configuration.ConfigurationSection;
import java.util.Collection;

public class MultiplyTransform implements Transform
{
    private Collection<Transform> inputs;
    
    @Override
    public void load(final ConfigurationSection parameters) {
        this.inputs = Transforms.loadTransformList(parameters, "inputs");
    }
    
    @Override
    public double get(final double t) {
        double value = 1.0;
        for (final Transform transform : this.inputs) {
            value *= transform.get(t);
        }
        return value;
    }
}
