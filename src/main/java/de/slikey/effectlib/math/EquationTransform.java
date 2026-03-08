// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import java.util.logging.Level;
import org.bukkit.Bukkit;
import de.slikey.exp4j.ExpressionBuilder;
import java.util.Random;
import org.bukkit.configuration.ConfigurationSection;
import de.slikey.exp4j.function.Function;
import de.slikey.exp4j.Expression;

public class EquationTransform implements Transform
{
    private Expression expression;
    private static Function randFunction;
    
    @Override
    public void load(final ConfigurationSection parameters) {
        this.setEquation(parameters.getString("equation", ""));
    }
    
    public EquationTransform() {
    }
    
    public EquationTransform(final String equation) {
        this.setEquation(equation);
    }
    
    public void setEquation(final String equation) {
        try {
            if (EquationTransform.randFunction == null) {
                EquationTransform.randFunction = new Function("rand", 2) {
                    private Random random = new Random();
                    
                    @Override
                    public double apply(final double... args) {
                        return this.random.nextDouble() * (args[1] - args[0]) + args[0];
                    }
                };
            }
            this.expression = new ExpressionBuilder(equation).function(EquationTransform.randFunction).variables("t").build();
        }
        catch (final Exception ex) {
            this.expression = null;
            Bukkit.getLogger().log(Level.WARNING, "Error parsing equation " + equation, ex);
        }
    }
    
    @Override
    public double get(final double t) {
        if (this.expression == null) {
            return 0.0;
        }
        this.expression.setVariable("t", t);
        return this.expression.evaluate();
    }
}
