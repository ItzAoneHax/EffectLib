// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.util;

import org.bukkit.Bukkit;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import org.bukkit.Color;
import org.bukkit.util.Vector;
import java.util.Arrays;
import org.bukkit.entity.Player;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.Location;
import java.util.Iterator;
import java.util.Map;

public enum ParticleEffect
{
    EXPLOSION_NORMAL("explode", 0, -1), 
    EXPLOSION_LARGE("largeexplode", 1, -1), 
    EXPLOSION_HUGE("hugeexplosion", 2, -1), 
    FIREWORKS_SPARK("fireworksSpark", 3, -1), 
    WATER_BUBBLE("bubble", 4, -1, false, true), 
    WATER_SPLASH("splash", 5, -1), 
    WATER_WAKE("wake", 6, 7), 
    SUSPENDED("suspended", 7, -1, false, true), 
    SUSPENDED_DEPTH("depthSuspend", 8, -1), 
    CRIT("crit", 9, -1), 
    CRIT_MAGIC("magicCrit", 10, -1), 
    SMOKE_NORMAL("smoke", 11, -1), 
    SMOKE_LARGE("largesmoke", 12, -1), 
    SPELL("spell", 13, -1), 
    SPELL_INSTANT("instantSpell", 14, -1), 
    SPELL_MOB("mobSpell", 15, -1), 
    SPELL_MOB_AMBIENT("mobSpellAmbient", 16, -1), 
    SPELL_WITCH("witchMagic", 17, -1), 
    DRIP_WATER("dripWater", 18, -1), 
    DRIP_LAVA("dripLava", 19, -1), 
    VILLAGER_ANGRY("angryVillager", 20, -1), 
    VILLAGER_HAPPY("happyVillager", 21, -1), 
    TOWN_AURA("townaura", 22, -1), 
    NOTE("note", 23, -1), 
    PORTAL("portal", 24, -1), 
    ENCHANTMENT_TABLE("enchantmenttable", 25, -1), 
    FLAME("flame", 26, -1), 
    LAVA("lava", 27, -1), 
    FOOTSTEP("footstep", 28, -1), 
    CLOUD("cloud", 29, -1), 
    REDSTONE("reddust", 30, -1), 
    SNOWBALL("snowballpoof", 31, -1), 
    SNOW_SHOVEL("snowshovel", 32, -1), 
    SLIME("slime", 33, -1), 
    HEART("heart", 34, -1), 
    BARRIER("barrier", 35, 8), 
    ITEM_CRACK("iconcrack", 36, -1, true), 
    BLOCK_CRACK("blockcrack", 37, -1, true), 
    BLOCK_DUST("blockdust", 38, 7, true), 
    WATER_DROP("droplet", 39, 8), 
    ITEM_TAKE("take", 40, 8), 
    MOB_APPEARANCE("mobappearance", 41, 8);
    
    private static final int LONG_DISTANCE = 16;
    private static final int LONG_DISTANCE_SQUARED = 256;
    private static final Map<String, ParticleEffect> NAME_MAP;
    private static final Map<Integer, ParticleEffect> ID_MAP;
    private final String name;
    private final int id;
    private final int requiredVersion;
    private final boolean requiresData;
    private final boolean requiresWater;
    
    private ParticleEffect(final String name, final int id, final int requiredVersion, final boolean requiresData, final boolean requiresWater) {
        this.name = name;
        this.id = id;
        this.requiredVersion = requiredVersion;
        this.requiresData = requiresData;
        this.requiresWater = requiresWater;
    }
    
    private ParticleEffect(final String name, final int id, final int requiredVersion, final boolean requiresData) {
        this(name, id, requiredVersion, requiresData, false);
    }
    
    private ParticleEffect(final String name, final int id, final int requiredVersion) {
        this(name, id, requiredVersion, false);
    }
    
    public String getName() {
        return this.name;
    }
    
    public int getId() {
        return this.id;
    }
    
    public int getRequiredVersion() {
        return this.requiredVersion;
    }
    
    public boolean getRequiresData() {
        return this.requiresData;
    }
    
    public boolean getRequiresWater() {
        return this.requiresWater;
    }
    
    public boolean isSupported() {
        return this.requiredVersion == -1 || ParticlePacket.getVersion() >= this.requiredVersion;
    }
    
    public static ParticleEffect fromName(final String name) {
        for (final Map.Entry<String, ParticleEffect> entry : ParticleEffect.NAME_MAP.entrySet()) {
            if (!entry.getKey().equalsIgnoreCase(name)) {
                continue;
            }
            return entry.getValue();
        }
        return null;
    }
    
    public static ParticleEffect fromId(final int id) {
        for (final Map.Entry<Integer, ParticleEffect> entry : ParticleEffect.ID_MAP.entrySet()) {
            if (entry.getKey() != id) {
                continue;
            }
            return entry.getValue();
        }
        return null;
    }
    
    private static boolean isWater(final Location location) {
        final Material material = location.getBlock().getType();
        return material == Material.WATER || material == Material.STATIONARY_WATER;
    }
    
    private static boolean isLongDistance(final Location location, final List<Player> players) {
        for (final Player player : players) {
            if (player.getLocation().distanceSquared(location) > 256.0) {
                return true;
            }
        }
        return false;
    }
    
    private static boolean isDataCorrect(final ParticleEffect effect, final ParticleData data) {
        return ((effect == ParticleEffect.BLOCK_CRACK || effect == ParticleEffect.BLOCK_DUST) && data instanceof BlockData) || (effect == ParticleEffect.ITEM_CRACK && data instanceof ItemData);
    }
    
    public void display(final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final Location center, final double range) throws ParticleVersionException, ParticleDataException, IllegalArgumentException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect requires additional data");
        }
        if (this.requiresWater && !isWater(center)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        new ParticlePacket(this, offsetX, offsetY, offsetZ, speed, amount, range > 16.0, null).sendTo(center, range);
    }
    
    public void display(final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final Location center, final List<Player> players) throws ParticleVersionException, ParticleDataException, IllegalArgumentException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect requires additional data");
        }
        if (this.requiresWater && !isWater(center)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        new ParticlePacket(this, offsetX, offsetY, offsetZ, speed, amount, isLongDistance(center, players), null).sendTo(center, players);
    }
    
    public void display(final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final Location center, final Player... players) throws ParticleVersionException, ParticleDataException, IllegalArgumentException {
        this.display(offsetX, offsetY, offsetZ, speed, amount, center, Arrays.asList(players));
    }
    
    public void display(final Vector direction, final float speed, final Location center, final double range) throws ParticleVersionException, ParticleDataException, IllegalArgumentException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect requires additional data");
        }
        if (this.requiresWater && !isWater(center)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        new ParticlePacket(this, direction, speed, range > 16.0, null).sendTo(center, range);
    }
    
    public void display(final Vector direction, final float speed, final Location center, final List<Player> players) throws ParticleVersionException, ParticleDataException, IllegalArgumentException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect requires additional data");
        }
        if (this.requiresWater && !isWater(center)) {
            throw new IllegalArgumentException("There is no water at the center location");
        }
        new ParticlePacket(this, direction, speed, isLongDistance(center, players), null).sendTo(center, players);
    }
    
    public void display(final Vector direction, final float speed, final Location center, final Player... players) throws ParticleVersionException, ParticleDataException, IllegalArgumentException {
        this.display(direction, speed, center, Arrays.asList(players));
    }
    
    public void display(final ParticleData data, final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final Location center, final double range) throws ParticleVersionException, ParticleDataException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (!this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect does not require additional data");
        }
        if (data == null) {
            return;
        }
        if (!isDataCorrect(this, data)) {
            throw new ParticleDataException("The particle data type is incorrect: " + data + " for " + this);
        }
        new ParticlePacket(this, offsetX, offsetY, offsetZ, speed, amount, range > 16.0, data).sendTo(center, range);
    }
    
    public void display(final ParticleData data, final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final Location center, final List<Player> players) throws ParticleVersionException, ParticleDataException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (!this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect does not require additional data");
        }
        if (!isDataCorrect(this, data)) {
            throw new ParticleDataException("The particle data type is incorrect: " + data + " for " + this);
        }
        new ParticlePacket(this, offsetX, offsetY, offsetZ, speed, amount, isLongDistance(center, players), data).sendTo(center, players);
    }
    
    public void display(final ParticleData data, final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final Location center, final Player... players) throws ParticleVersionException, ParticleDataException {
        this.display(data, offsetX, offsetY, offsetZ, speed, amount, center, Arrays.asList(players));
    }
    
    public void display(final ParticleData data, final Vector direction, final float speed, final Location center, final double range) throws ParticleVersionException, ParticleDataException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (!this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect does not require additional data");
        }
        if (!isDataCorrect(this, data)) {
            throw new ParticleDataException("The particle data type is incorrect: " + data + " for " + this);
        }
        new ParticlePacket(this, direction, speed, range > 16.0, data).sendTo(center, range);
    }
    
    public void display(final ParticleData data, final Vector direction, final float speed, final Location center, final List<Player> players) throws ParticleVersionException, ParticleDataException {
        if (!this.isSupported()) {
            throw new ParticleVersionException("The " + this + " particle effect is not supported by your server version");
        }
        if (!this.requiresData) {
            throw new ParticleDataException("The " + this + " particle effect does not require additional data");
        }
        if (!isDataCorrect(this, data)) {
            throw new ParticleDataException("The particle data type is incorrect: " + data + " for " + this);
        }
        new ParticlePacket(this, direction, speed, isLongDistance(center, players), data).sendTo(center, players);
    }
    
    public void display(final ParticleData data, final Vector direction, final float speed, final Location center, final Player... players) throws ParticleVersionException, ParticleDataException {
        this.display(data, direction, speed, center, Arrays.asList(players));
    }
    
    @Deprecated
    public void display(final Location center, final double range, final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount) {
        this.display(offsetX, offsetY, offsetZ, speed, amount, center, range);
    }
    
    @Deprecated
    public void display(final Location center, final double range) {
        this.display(0.0f, 0.0f, 0.0f, 0.0f, 1, center, range);
    }
    
    @Deprecated
    public void display(final ParticleData data, final Location center, final double range, final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount) {
        if (this.requiresData) {
            this.display(data, offsetX, offsetY, offsetZ, speed, amount, center, range);
        }
        else {
            this.display(offsetX, offsetY, offsetZ, speed, amount, center, range);
        }
    }
    
    public void display(final ParticleData data, final Location center, final Color color, final double range, float offsetX, float offsetY, float offsetZ, float speed, int amount) {
        if (color != null && (this == ParticleEffect.REDSTONE || this == ParticleEffect.SPELL_MOB || this == ParticleEffect.SPELL_MOB_AMBIENT)) {
            amount = 0;
            if (speed == 0.0f) {
                speed = 1.0f;
            }
            offsetX = color.getRed() / 255.0f;
            offsetY = color.getGreen() / 255.0f;
            offsetZ = color.getBlue() / 255.0f;
            if (offsetX < Float.MIN_NORMAL) {
                offsetX = Float.MIN_NORMAL;
            }
        }
        if (this.requiresData) {
            this.display(data, offsetX, offsetY, offsetZ, speed, amount, center, range);
        }
        else {
            this.display(offsetX, offsetY, offsetZ, speed, amount, center, range);
        }
    }
    
    public boolean requiresData() {
        return this.requiresData;
    }
    
    public boolean requiresWater() {
        return this.requiresWater;
    }
    
    public ParticleData getData(final Material material, Byte blockData) {
        ParticleData data = null;
        if (blockData == null) {
            blockData = 0;
        }
        if ((this == ParticleEffect.BLOCK_CRACK || this == ParticleEffect.ITEM_CRACK || this == ParticleEffect.BLOCK_DUST) && material != null && material != Material.AIR) {
            if (this == ParticleEffect.ITEM_CRACK) {
                data = new ItemData(material, blockData);
            }
            else {
                data = new BlockData(material, blockData);
            }
        }
        return data;
    }
    
    static {
        NAME_MAP = new HashMap<String, ParticleEffect>();
        ID_MAP = new HashMap<Integer, ParticleEffect>();
        for (final ParticleEffect effect : values()) {
            ParticleEffect.NAME_MAP.put(effect.name, effect);
            ParticleEffect.ID_MAP.put(effect.id, effect);
        }
    }
    
    public abstract static class ParticleData
    {
        private final Material material;
        private final byte data;
        private final int[] packetData;
        
        public ParticleData(final Material material, final byte data) {
            this.material = material;
            this.data = data;
            this.packetData = new int[] { data << 12 | (material.getId() & 0xFFF) };
        }
        
        public Material getMaterial() {
            return this.material;
        }
        
        public byte getData() {
            return this.data;
        }
        
        public int[] getPacketData() {
            return this.packetData;
        }
        
        public String getPacketDataString() {
            return "_" + this.packetData[0] + "_" + this.packetData[1];
        }
    }
    
    public static final class ItemData extends ParticleData
    {
        public ItemData(final Material material, final byte data) {
            super(material, data);
        }
    }
    
    public static final class BlockData extends ParticleData
    {
        public BlockData(final Material material, final byte data) throws IllegalArgumentException {
            super(material, data);
            if (!material.isBlock()) {
                throw new IllegalArgumentException("The material is not a block");
            }
        }
    }
    
    private static final class ParticleDataException extends RuntimeException
    {
        private static final long serialVersionUID = 3203085387160737484L;
        
        public ParticleDataException(final String message) {
            super(message);
        }
    }
    
    private static final class ParticleVersionException extends RuntimeException
    {
        private static final long serialVersionUID = 3203085387160737484L;
        
        public ParticleVersionException(final String message) {
            super(message);
        }
    }
    
    public static final class ParticlePacket
    {
        private static int version;
        private static boolean isKcauldron;
        private static Class<?> enumParticle;
        private static Constructor<?> packetConstructor;
        private static Method getHandle;
        private static Field playerConnection;
        private static Method sendPacket;
        private static boolean initialized;
        private final ParticleEffect effect;
        private final float offsetX;
        private final float offsetY;
        private final float offsetZ;
        private final float speed;
        private final int amount;
        private final boolean longDistance;
        private final ParticleData data;
        private Object packet;
        
        public ParticlePacket(final ParticleEffect effect, final float offsetX, final float offsetY, final float offsetZ, final float speed, final int amount, final boolean longDistance, final ParticleData data) throws IllegalArgumentException {
            initialize();
            if (speed < 0.0f) {
                throw new IllegalArgumentException("The speed is lower than 0");
            }
            if (amount < 0) {
                throw new IllegalArgumentException("The amount is lower than 0");
            }
            this.effect = effect;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
            this.speed = speed;
            this.amount = amount;
            this.longDistance = longDistance;
            this.data = data;
        }
        
        public ParticlePacket(final ParticleEffect effect, final Vector direction, final float speed, final boolean longDistance, final ParticleData data) throws IllegalArgumentException {
            initialize();
            if (speed < 0.0f) {
                throw new IllegalArgumentException("The speed is lower than 0");
            }
            this.effect = effect;
            this.offsetX = (float)direction.getX();
            this.offsetY = (float)direction.getY();
            this.offsetZ = (float)direction.getZ();
            this.speed = speed;
            this.amount = 0;
            this.longDistance = longDistance;
            this.data = data;
        }
        
        public static void initialize() throws VersionIncompatibleException {
            if (ParticlePacket.initialized) {
                return;
            }
            try {
                ParticlePacket.isKcauldron = false;
                ParticlePacket.version = Integer.parseInt(Character.toString(ReflectionUtils.PackageType.getServerVersion().charAt(3)));
                if (ParticlePacket.version > 7) {
                    ParticlePacket.enumParticle = ReflectionUtils.PackageType.MINECRAFT_SERVER.getClass("EnumParticle");
                }
                final Class<?> packetClass = ReflectionUtils.PackageType.MINECRAFT_SERVER.getClass((ParticlePacket.version < 7) ? "Packet63WorldParticles" : "PacketPlayOutWorldParticles");
                ParticlePacket.packetConstructor = ReflectionUtils.getConstructor(packetClass, (Class<?>[])new Class[0]);
                ParticlePacket.getHandle = ReflectionUtils.getMethod("CraftPlayer", ReflectionUtils.PackageType.CRAFTBUKKIT_ENTITY, "getHandle", (Class<?>[])new Class[0]);
                ParticlePacket.playerConnection = ReflectionUtils.getField("EntityPlayer", ReflectionUtils.PackageType.MINECRAFT_SERVER, false, "playerConnection");
                ParticlePacket.sendPacket = ReflectionUtils.getMethod(ParticlePacket.playerConnection.getType(), "sendPacket", ReflectionUtils.PackageType.MINECRAFT_SERVER.getClass("Packet"));
            }
            catch (final Exception exception) {
                try {
                    ParticlePacket.isKcauldron = true;
                    ParticlePacket.version = Integer.parseInt(Character.toString(ReflectionUtils.PackageType.getServerVersion().charAt(3)));
                    final Class<?> packetClass2 = Class.forName("net.minecraft.network.play.server.S2APacketParticles");
                    ParticlePacket.packetConstructor = ReflectionUtils.getConstructor(packetClass2, (Class<?>[])new Class[0]);
                    ParticlePacket.getHandle = ReflectionUtils.getMethod("CraftPlayer", ReflectionUtils.PackageType.CRAFTBUKKIT_ENTITY, "getHandle", (Class<?>[])new Class[0]);
                    ParticlePacket.playerConnection = Class.forName("net.minecraft.entity.player.EntityPlayerMP").getDeclaredField("field_71135_a");
                    ParticlePacket.sendPacket = ParticlePacket.playerConnection.getType().getDeclaredMethod("func_147359_a", Class.forName("net.minecraft.network.Packet"));
                }
                catch (final Exception e) {
                    throw new VersionIncompatibleException("Your current bukkit version seems to be incompatible with this library", exception);
                }
            }
            ParticlePacket.initialized = true;
        }
        
        public static int getVersion() {
            return ParticlePacket.version;
        }
        
        public static boolean isInitialized() {
            return ParticlePacket.initialized;
        }
        
        public void sendTo(final Location center, final Player player) throws PacketInstantiationException, PacketSendingException {
            if (ParticlePacket.isKcauldron) {
                this.sendToWithKCauldron(center, player);
            }
            else {
                this.sendToWithBukkit(center, player);
            }
        }
        
        private void sendToWithKCauldron(final Location center, final Player player) {
            if (this.packet == null) {
                try {
                    ReflectionUtils.setValue(this.packet = ParticlePacket.packetConstructor.newInstance(new Object[0]), true, "field_149236_a", this.effect.getName());
                    ReflectionUtils.setValue(this.packet, true, "field_149234_b", (float)center.getX());
                    ReflectionUtils.setValue(this.packet, true, "field_149235_c", (float)center.getY());
                    ReflectionUtils.setValue(this.packet, true, "field_149232_d", (float)center.getZ());
                    ReflectionUtils.setValue(this.packet, true, "field_149233_e", this.offsetX);
                    ReflectionUtils.setValue(this.packet, true, "field_149230_f", this.offsetY);
                    ReflectionUtils.setValue(this.packet, true, "field_149231_g", this.offsetZ);
                    ReflectionUtils.setValue(this.packet, true, "field_149237_h", this.speed);
                    ReflectionUtils.setValue(this.packet, true, "field_149238_i", this.amount);
                }
                catch (final Exception exception) {
                    throw new PacketInstantiationException("Packet instantiation failed", exception);
                }
            }
            try {
                ParticlePacket.sendPacket.invoke(ParticlePacket.playerConnection.get(ParticlePacket.getHandle.invoke(player, new Object[0])), this.packet);
            }
            catch (final Exception exception) {
                throw new PacketSendingException("Failed to send the packet to player '" + player.getName() + "'", exception);
            }
        }
        
        private void sendToWithBukkit(final Location center, final Player player) {
            if (this.packet == null) {
                try {
                    this.packet = ParticlePacket.packetConstructor.newInstance(new Object[0]);
                    Object id;
                    if (ParticlePacket.version < 8) {
                        id = this.effect.getName() + ((this.data == null) ? "" : this.data.getPacketDataString());
                    }
                    else {
                        id = ParticlePacket.enumParticle.getEnumConstants()[this.effect.getId()];
                    }
                    ReflectionUtils.setValue(this.packet, true, "a", id);
                    ReflectionUtils.setValue(this.packet, true, "b", (float)center.getX());
                    ReflectionUtils.setValue(this.packet, true, "c", (float)center.getY());
                    ReflectionUtils.setValue(this.packet, true, "d", (float)center.getZ());
                    ReflectionUtils.setValue(this.packet, true, "e", this.offsetX);
                    ReflectionUtils.setValue(this.packet, true, "f", this.offsetY);
                    ReflectionUtils.setValue(this.packet, true, "g", this.offsetZ);
                    ReflectionUtils.setValue(this.packet, true, "h", this.speed);
                    ReflectionUtils.setValue(this.packet, true, "i", this.amount);
                    if (ParticlePacket.version > 7) {
                        ReflectionUtils.setValue(this.packet, true, "j", this.longDistance);
                        ReflectionUtils.setValue(this.packet, true, "k", (this.data == null) ? new int[0] : this.data.getPacketData());
                    }
                }
                catch (final Exception exception) {
                    throw new PacketInstantiationException("Packet instantiation failed", exception);
                }
            }
            try {
                ParticlePacket.sendPacket.invoke(ParticlePacket.playerConnection.get(ParticlePacket.getHandle.invoke(player, new Object[0])), this.packet);
            }
            catch (final Exception exception) {
                throw new PacketSendingException("Failed to send the packet to player '" + player.getName() + "'", exception);
            }
        }
        
        public void sendTo(final Location center, final List<Player> players) throws IllegalArgumentException {
            if (players.isEmpty()) {
                throw new IllegalArgumentException("The player list is empty");
            }
            for (final Player player : players) {
                this.sendTo(center, player);
            }
        }
        
        public void sendTo(final Location center, final double range) throws IllegalArgumentException {
            if (range < 1.0) {
                throw new IllegalArgumentException("The range is lower than 1");
            }
            final String worldName = center.getWorld().getName();
            final double squared = range * range;
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (player.getWorld().getName().equals(worldName)) {
                    if (player.getLocation().distanceSquared(center) > squared) {
                        continue;
                    }
                    this.sendTo(center, player);
                }
            }
        }
        
        private static final class VersionIncompatibleException extends RuntimeException
        {
            private static final long serialVersionUID = 3203085387160737484L;
            
            public VersionIncompatibleException(final String message, final Throwable cause) {
                super(message, cause);
            }
        }
        
        private static final class PacketInstantiationException extends RuntimeException
        {
            private static final long serialVersionUID = 3203085387160737484L;
            
            public PacketInstantiationException(final String message, final Throwable cause) {
                super(message, cause);
            }
        }
        
        private static final class PacketSendingException extends RuntimeException
        {
            private static final long serialVersionUID = 3203085387160737484L;
            
            public PacketSendingException(final String message, final Throwable cause) {
                super(message, cause);
            }
        }
    }
}
