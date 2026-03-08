// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import java.awt.Color;
import de.slikey.effectlib.util.StringParser;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import java.awt.image.BufferedImage;
import java.awt.Font;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class TextEffect extends Effect
{
    public ParticleEffect particle;
    public String text;
    public boolean invert;
    public int stepX;
    public int stepY;
    public float size;
    public boolean realtime;
    public Font font;
    protected BufferedImage image;
    
    public TextEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FIREWORKS_SPARK;
        this.text = "Text";
        this.invert = false;
        this.stepX = 1;
        this.stepY = 1;
        this.size = 0.2f;
        this.realtime = false;
        this.image = null;
        this.font = new Font("Tahoma", 0, 16);
        this.type = EffectType.REPEATING;
        this.period = 40;
        this.iterations = 20;
    }
    
    public void setFont(final Font font) {
        this.font = font;
    }
    
    @Override
    public void onRun() {
        if (this.font == null) {
            this.cancel();
            return;
        }
        final Location location = this.getLocation();
        int clr = 0;
        try {
            if (this.image == null || this.realtime) {
                this.image = StringParser.stringToBufferedImage(this.font, this.text);
            }
            for (int y = 0; y < this.image.getHeight(); y += this.stepY) {
                for (int x = 0; x < this.image.getWidth(); x += this.stepX) {
                    clr = this.image.getRGB(x, y);
                    if (this.invert || Color.black.getRGB() == clr) {
                        if (!this.invert || Color.black.getRGB() != clr) {
                            final Vector v = new Vector(this.image.getWidth() / 2.0f - x, this.image.getHeight() / 2.0f - y, 0.0f).multiply(this.size);
                            VectorUtils.rotateAroundAxisY(v, -location.getYaw() * 0.017453292f);
                            this.display(this.particle, location.add(v));
                            location.subtract(v);
                        }
                    }
                }
            }
        }
        catch (final Exception ex) {
            this.cancel(true);
        }
    }
}
