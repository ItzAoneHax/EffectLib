// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.math;

import java.util.HashMap;
import org.bukkit.Bukkit;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import de.slikey.effectlib.util.ConfigUtils;
import org.bukkit.configuration.ConfigurationSection;
import java.util.Map;

public class Transforms
{
    private static final String TRANSFORM_BUILTIN_CLASSPATH = "com.elmakers.mine.bukkit.math";
    private static Map<String, Class<?>> transformClasses;
    
    public static Transform loadTransform(final ConfigurationSection base, final String value) {
        if (base.isConfigurationSection(value)) {
            return loadTransform(ConfigUtils.getConfigurationSection(base, value));
        }
        if (base.isDouble(value) || base.isInt(value)) {
            return new ConstantTransform(base.getDouble(value));
        }
        if (!base.isString(value)) {
            return new ConstantTransform(0.0);
        }
        final String equation = base.getString(value);
        if (equation.equalsIgnoreCase("t") || equation.equalsIgnoreCase("time")) {
            return new EchoTransform();
        }
        return new EquationTransform(equation);
    }
    
    public static Collection<Transform> loadTransformList(final ConfigurationSection base, final String value) {
        final Collection<ConfigurationSection> transformConfigs = ConfigUtils.getNodeList(base, value);
        final List<Transform> transforms = new ArrayList<Transform>();
        if (transformConfigs != null) {
            for (final ConfigurationSection transformConfig : transformConfigs) {
                transforms.add(loadTransform(transformConfig));
            }
        }
        return transforms;
    }
    
    public static Transform loadTransform(final ConfigurationSection parameters) {
        Transform transform = null;
        if (parameters != null && parameters.contains("class")) {
            String className = parameters.getString("class");
            try {
                if (!className.contains(".")) {
                    className = "com.elmakers.mine.bukkit.math." + className;
                }
                Class<?> genericClass = Transforms.transformClasses.get(className);
                if (genericClass == null) {
                    try {
                        genericClass = Class.forName(className + "Transform");
                    }
                    catch (final Exception ex) {
                        genericClass = Class.forName(className);
                    }
                    if (!Transform.class.isAssignableFrom(genericClass)) {
                        throw new Exception("Must extend Transform");
                    }
                    Transforms.transformClasses.put(className, genericClass);
                }
                final Class<? extends Transform> transformClass = (Class<? extends Transform>)genericClass;
                transform = (Transform)transformClass.newInstance();
                parameters.set("class", (Object)null);
                transform.load(parameters);
            }
            catch (final Exception ex2) {
                Bukkit.getLogger().warning("Error loading class " + className + ": " + ex2.getMessage());
            }
        }
        return (transform == null) ? new ConstantTransform(0.0) : transform;
    }
    
    static {
        Transforms.transformClasses = new HashMap<String, Class<?>>();
    }
}
