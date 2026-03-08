// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.util;

import org.bukkit.configuration.MemoryConfiguration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.configuration.ConfigurationSection;

public class ConfigUtils
{
    public static Collection<ConfigurationSection> getNodeList(final ConfigurationSection node, final String path) {
        final Collection<ConfigurationSection> results = new ArrayList<ConfigurationSection>();
        final List<Map<?, ?>> mapList = node.getMapList(path);
        for (final Map<?, ?> map : mapList) {
            results.add(toNodeList(map));
        }
        return results;
    }
    
    public static ConfigurationSection toNodeList(final Map<?, ?> nodeMap) {
        final ConfigurationSection newSection = (ConfigurationSection)new MemoryConfiguration();
        for (final Map.Entry<?, ?> entry : nodeMap.entrySet()) {
            set(newSection, entry.getKey().toString(), entry.getValue());
        }
        return newSection;
    }
    
    public static void set(final ConfigurationSection node, final String path, final Object value) {
        if (value == null) {
            node.set(path, value);
            return;
        }
        final boolean isTrue = value.equals("true");
        final boolean isFalse = value.equals("false");
        if (isTrue || isFalse) {
            node.set(path, (Object)isTrue);
        }
        else {
            try {
                final Double d = (Double)((value instanceof Double) ? value : ((value instanceof Float) ? ((double)(float)value) : Double.parseDouble(value.toString())));
                node.set(path, (Object)d);
            }
            catch (final Exception ex) {
                try {
                    final Integer i = (Integer)((value instanceof Integer) ? value : Integer.parseInt(value.toString()));
                    node.set(path, (Object)i);
                }
                catch (final Exception ex2) {
                    node.set(path, value);
                }
            }
        }
    }
    
    public static ConfigurationSection getConfigurationSection(final ConfigurationSection base, final String key) {
        final Object value = base.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof ConfigurationSection) {
            return (ConfigurationSection)value;
        }
        if (value instanceof Map) {
            final ConfigurationSection newChild = base.createSection(key);
            final Map<String, Object> map = (Map<String, Object>)value;
            for (final Map.Entry<String, Object> entry : map.entrySet()) {
                newChild.set((String)entry.getKey(), entry.getValue());
            }
            base.set(key, (Object)newChild);
            return newChild;
        }
        return null;
    }
}
