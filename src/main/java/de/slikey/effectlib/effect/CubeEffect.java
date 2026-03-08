// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.util.Vector;
import org.bukkit.Location;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class CubeEffect extends Effect
{
    public ParticleEffect particle;
    public float edgeLength;
    public double angularVelocityX;
    public double angularVelocityY;
    public double angularVelocityZ;
    public int particles;
    public boolean enableRotation;
    public boolean outlineOnly;
    protected int step;
    
    public CubeEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.edgeLength = 3.0f;
        this.angularVelocityX = 0.015707963267948967;
        this.angularVelocityY = 0.018479956785822312;
        this.angularVelocityZ = 0.02026833970057931;
        this.particles = 8;
        this.enableRotation = true;
        this.outlineOnly = true;
        this.step = 0;
        this.type = EffectType.REPEATING;
        this.period = 5;
        this.iterations = 200;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        if (this.outlineOnly) {
            this.drawCubeOutline(location);
        }
        else {
            this.drawCubeWalls(location);
        }
        ++this.step;
    }
    
    private void drawCubeOutline(final Location location) {
        double xRotation = 0.0;
        double yRotation = 0.0;
        double zRotation = 0.0;
        if (this.enableRotation) {
            xRotation = this.step * this.angularVelocityX;
            yRotation = this.step * this.angularVelocityY;
            zRotation = this.step * this.angularVelocityZ;
        }
        final float a = this.edgeLength / 2.0f;
        final Vector v = new Vector();
        for (int i = 0; i < 4; ++i) {
            final double angleY = i * 3.141592653589793 / 2.0;
            for (int j = 0; j < 2; ++j) {
                final double angleX = j * 3.141592653589793;
                for (int p = 0; p <= this.particles; ++p) {
                    v.setX(a).setY(a);
                    v.setZ(this.edgeLength * p / this.particles - a);
                    VectorUtils.rotateAroundAxisX(v, angleX);
                    VectorUtils.rotateAroundAxisY(v, angleY);
                    if (this.enableRotation) {
                        VectorUtils.rotateVector(v, xRotation, yRotation, zRotation);
                    }
                    this.display(this.particle, location.add(v));
                    location.subtract(v);
                }
            }
            for (int p2 = 0; p2 <= this.particles; ++p2) {
                v.setX(a).setZ(a);
                v.setY(this.edgeLength * p2 / this.particles - a);
                VectorUtils.rotateAroundAxisY(v, angleY);
                if (this.enableRotation) {
                    VectorUtils.rotateVector(v, xRotation, yRotation, zRotation);
                }
                this.display(this.particle, location.add(v));
                location.subtract(v);
            }
        }
    }
    
    private void drawCubeWalls(final Location location) {
        double xRotation = 0.0;
        double yRotation = 0.0;
        double zRotation = 0.0;
        if (this.enableRotation) {
            xRotation = this.step * this.angularVelocityX;
            yRotation = this.step * this.angularVelocityY;
            zRotation = this.step * this.angularVelocityZ;
        }
        final float a = this.edgeLength / 2.0f;
        for (int x = 0; x <= this.particles; ++x) {
            final float posX = this.edgeLength * (x / (float)this.particles) - a;
            for (int y = 0; y <= this.particles; ++y) {
                final float posY = this.edgeLength * (y / (float)this.particles) - a;
                for (int z = 0; z <= this.particles; ++z) {
                    if (x == 0 || x == this.particles || y == 0 || y == this.particles || z == 0 || z == this.particles) {
                        final float posZ = this.edgeLength * (z / (float)this.particles) - a;
                        final Vector v = new Vector(posX, posY, posZ);
                        if (this.enableRotation) {
                            VectorUtils.rotateVector(v, xRotation, yRotation, zRotation);
                        }
                        this.display(this.particle, location.add(v));
                        location.subtract(v);
                    }
                }
            }
        }
    }
}
