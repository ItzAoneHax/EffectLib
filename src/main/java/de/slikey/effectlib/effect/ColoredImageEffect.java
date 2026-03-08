// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import javax.imageio.stream.ImageInputStream;
import javax.imageio.ImageReader;
import java.util.ArrayList;
import org.bukkit.Location;
import java.awt.Color;
import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import javax.imageio.ImageIO;
import java.io.IOException;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import java.io.File;
import java.awt.image.BufferedImage;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class ColoredImageEffect extends Effect
{
    public ParticleEffect particle;
    public String fileName;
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
    protected int rotationStep;
    protected int delay;
    
    public ColoredImageEffect(final EffectManager effectManager) throws IOException {
        super(effectManager);
        this.particle = ParticleEffect.REDSTONE;
        this.fileName = null;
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
        this.rotationStep = 0;
        this.delay = 0;
        this.type = EffectType.REPEATING;
        this.period = 2;
        this.iterations = 200;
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
            File file;
            if (!this.fileName.startsWith(File.pathSeparator)) {
                file = new File(this.effectManager.getOwningPlugin().getDataFolder(), this.fileName);
            }
            else {
                file = new File(this.fileName);
            }
            this.loadFile(file);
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
            if (this.delay == 5) {
                ++this.step;
                this.delay = 0;
            }
            ++this.delay;
        }
        final Location location = this.getLocation();
        for (int y = 0; y < this.image.getHeight(); y += this.stepY) {
            for (int x = 0; x < this.image.getWidth(); x += this.stepX) {
                final Vector v = new Vector(this.image.getWidth() / 2.0f - x, this.image.getHeight() / 2.0f - y, 0.0f).multiply(this.size);
                VectorUtils.rotateAroundAxisY(v, -location.getYaw() * 0.017453292f);
                if (this.enableRotation) {
                    double rotX = 0.0;
                    double rotY = 0.0;
                    double rotZ = 0.0;
                    switch (this.plane) {
                        case X: {
                            rotX = this.angularVelocityX * this.rotationStep;
                            break;
                        }
                        case Y: {
                            rotY = this.angularVelocityY * this.rotationStep;
                            break;
                        }
                        case Z: {
                            rotZ = this.angularVelocityZ * this.rotationStep;
                            break;
                        }
                        case XY: {
                            rotX = this.angularVelocityX * this.rotationStep;
                            rotY = this.angularVelocityY * this.rotationStep;
                            break;
                        }
                        case XZ: {
                            rotX = this.angularVelocityX * this.rotationStep;
                            rotZ = this.angularVelocityZ * this.rotationStep;
                            break;
                        }
                        case XYZ: {
                            rotX = this.angularVelocityX * this.rotationStep;
                            rotY = this.angularVelocityY * this.rotationStep;
                            rotZ = this.angularVelocityZ * this.rotationStep;
                            break;
                        }
                        case YZ: {
                            rotY = this.angularVelocityY * this.rotationStep;
                            rotZ = this.angularVelocityZ * this.step;
                            break;
                        }
                    }
                    VectorUtils.rotateVector(v, rotX, rotY, rotZ);
                }
                final int r = new Color(this.image.getRGB(x, y)).getRed();
                final int g = new Color(this.image.getRGB(x, y)).getGreen();
                final int b = new Color(this.image.getRGB(x, y)).getBlue();
                this.display(this.particle, location.add(v), org.bukkit.Color.fromRGB(r, g, b));
                location.subtract(v);
            }
        }
        ++this.rotationStep;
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
