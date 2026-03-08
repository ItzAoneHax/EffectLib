// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.util.Vector;
import org.bukkit.Location;
import de.slikey.effectlib.util.RandomUtils;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import org.bukkit.Sound;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import de.slikey.effectlib.Effect;

public class BigBangEffect extends Effect
{
    public FireworkEffect.Type fireworkType;
    public Color color;
    public Color color2;
    public Color color3;
    public Color fadeColor;
    public int intensity;
    public float radius;
    public int explosions;
    public int soundInterval;
    public Sound sound;
    public float soundVolume;
    public float soundPitch;
    protected int step;
    protected FireworkEffect firework;
    
    public BigBangEffect(final EffectManager effectManager) {
        super(effectManager);
        this.fireworkType = FireworkEffect.Type.BURST;
        this.color = Color.RED;
        this.color2 = Color.ORANGE;
        this.color3 = Color.BLACK;
        this.fadeColor = Color.BLACK;
        this.intensity = 2;
        this.radius = 2.0f;
        this.explosions = 10;
        this.soundInterval = 5;
        this.sound = Sound.EXPLODE;
        this.soundVolume = 100.0f;
        this.soundPitch = 1.0f;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 400;
        this.asynchronous = false;
    }
    
    @Override
    public void onRun() {
        if (this.firework == null) {
            final FireworkEffect.Builder b = FireworkEffect.builder().with(this.fireworkType);
            b.withColor(this.color).withColor(this.color2).withColor(this.color3);
            b.withFade(this.fadeColor);
            b.trail(true);
            this.firework = b.build();
        }
        final Location location = this.getLocation();
        for (int i = 0; i < this.explosions; ++i) {
            final Vector v = RandomUtils.getRandomVector().multiply(this.radius);
            this.detonate(location, v);
            if (this.soundInterval != 0 && this.step % this.soundInterval == 0) {
                location.getWorld().playSound(location, this.sound, this.soundVolume, this.soundPitch);
            }
        }
        ++this.step;
    }
    
    protected void detonate(final Location location, final Vector v) {
        final Firework fw = (Firework)location.getWorld().spawnEntity(location.add(v), EntityType.FIREWORK);
        location.subtract(v);
        final FireworkMeta meta = fw.getFireworkMeta();
        meta.setPower(0);
        for (int i = 0; i < this.intensity; ++i) {
            meta.addEffect(this.firework);
        }
        fw.setFireworkMeta(meta);
        fw.detonate();
    }
}
