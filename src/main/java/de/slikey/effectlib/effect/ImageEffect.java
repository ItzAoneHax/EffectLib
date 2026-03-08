// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import javax.imageio.stream.ImageInputStream;
import javax.imageio.ImageReader;
import java.util.ArrayList;
import org.bukkit.Location;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import java.awt.Color;
import javax.imageio.ImageIO;
import java.io.IOException;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import java.io.File;
import java.awt.image.BufferedImage;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class ImageEffect extends Effect
{
    public ParticleEffect particle;
    public String fileName;
    public boolean invert;
    public int stepX;
    public int stepY;
    public float size;
    public boolean enableRotation;
    public Plane plane;
    public double angularVelocityX;
    public double angularVelocityY;
    public double angularVelocityZ;
    protected BufferedImage image;
    protected boolean isGif;
    protected File gifFile;
    protected int step;
    
    public ImageEffect(final EffectManager effectManager) throws IOException {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.fileName = null;
        this.invert = false;
        this.stepX = 10;
        this.stepY = 10;
        this.size = 0.025f;
        this.enableRotation = true;
        this.plane = Plane.XYZ;
        this.angularVelocityX = 0.015707963267948967;
        this.angularVelocityY = 0.018479956785822312;
        this.angularVelocityZ = 0.02026833970057931;
        this.image = null;
        this.isGif = false;
        this.gifFile = null;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 10;
        this.iterations = 60;
    }
    
    public void loadFile(final File file) {
        try {
            this.image = ImageIO.read(file);
            this.isGif = file.getName().endsWith(".gif");
            this.gifFile = file;
        }
        catch (final Exception ex) {
            ex.printStackTrace();
            this.image = null;
        }
    }
    
    @Override
    public void onRun() {
        if (this.image == null && this.fileName != null) {
            this.loadFile(new File(this.fileName));
        }
        if (this.image == null) {
            this.cancel();
            return;
        }
        if (this.isGif) {
            try {
                this.image = this.getImg(this.step);
            }
            catch (final IOException e) {
                e.printStackTrace();
            }
            ++this.step;
        }
        final Location location = this.getLocation();
        for (int y = 0; y < this.image.getHeight(); y += this.stepY) {
            for (int x = 0; x < this.image.getWidth(); x += this.stepX) {
                final int clr = this.image.getRGB(x, y);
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
    
    private BufferedImage getImg(final int s) throws IOException {
        final ArrayList<BufferedImage> images = new ArrayList<BufferedImage>();
        final ImageReader reader = ImageIO.getImageReadersBySuffix("GIF").next();
        final ImageInputStream in = ImageIO.createImageInputStream(this.gifFile);
        reader.setInput(in);
        for (int i = 0, count = reader.getNumImages(true); i < count; ++i) {
            final BufferedImage image = reader.read(i);
            images.add(image);
        }
        if (this.step >= reader.getNumImages(true)) {
            this.step = 0;
            return images.get(s - 1);
        }
        return images.get(s);
    }
    
    public enum Plane
    {
        X, 
        Y, 
        Z, 
        XY, 
        XZ, 
        XYZ, 
        YZ;
    }
}
