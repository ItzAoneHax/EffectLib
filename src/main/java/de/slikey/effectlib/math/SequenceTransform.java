// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import java.util.Iterator;
import java.util.Collection;
import java.util.Collections;
import de.slikey.effectlib.util.ConfigUtils;
import java.util.ArrayList;
import org.bukkit.configuration.ConfigurationSection;
import java.util.List;

public class SequenceTransform implements Transform
{
    private List<Sequence> steps;
    
    @Override
    public void load(final ConfigurationSection parameters) {
        this.steps = new ArrayList<Sequence>();
        final Collection<ConfigurationSection> stepConfigurations = ConfigUtils.getNodeList(parameters, "steps");
        if (stepConfigurations != null) {
            for (final ConfigurationSection stepConfig : stepConfigurations) {
                this.steps.add(new Sequence(stepConfig));
            }
        }
        Collections.reverse(this.steps);
    }
    
    @Override
    public double get(final double t) {
        final double value = 0.0;
        for (final Sequence step : this.steps) {
            if (step.getStart() <= t) {
                return step.get(t);
            }
        }
        return value;
    }
    
    private class Sequence
    {
        private final Transform transform;
        private final double start;
        
        public Sequence(final ConfigurationSection configuration) {
            this.transform = Transforms.loadTransform(configuration, "transform");
            this.start = configuration.getDouble("start", 0.0);
        }
        
        public double getStart() {
            return this.start;
        }
        
        public double get(final double t) {
            return this.transform.get(t);
        }
    }
}
