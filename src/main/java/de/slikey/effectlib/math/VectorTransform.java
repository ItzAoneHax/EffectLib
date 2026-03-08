// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class VectorTransform
{
    private Transform xTransform;
    private Transform yTransform;
    private Transform zTransform;
    private boolean orient;
    
    public VectorTransform(final ConfigurationSection configuration) {
        this.xTransform = Transforms.loadTransform(configuration, "x");
        this.yTransform = Transforms.loadTransform(configuration, "y");
        this.zTransform = Transforms.loadTransform(configuration, "z");
        this.orient = configuration.getBoolean("orient", true);
    }
    
    public Vector get(final Location source, final double t) {
        final Double xValue = this.xTransform.get(t);
        final Double yValue = this.yTransform.get(t);
        final Double zValue = this.zTransform.get(t);
        Vector result = new Vector((double)xValue, (double)yValue, (double)zValue);
        if (this.orient && source != null) {
            result = VectorUtils.rotateVector(result, source);
        }
        return result;
    }
}
