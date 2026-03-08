// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.effect;

import de.slikey.effectlib.util.VectorUtils;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import de.slikey.effectlib.EffectType;
import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.ParticleEffect;
import de.slikey.effectlib.Effect;

public class GridEffect extends Effect
{
    public ParticleEffect particle;
    public int rows;
    public int columns;
    public float widthCell;
    public float heightCell;
    public int particlesWidth;
    public int particlesHeight;
    public double rotation;
    
    public GridEffect(final EffectManager effectManager) {
        super(effectManager);
        this.particle = ParticleEffect.FLAME;
        this.rows = 5;
        this.columns = 10;
        this.widthCell = 1.0f;
        this.heightCell = 1.0f;
        this.particlesWidth = 4;
        this.particlesHeight = 3;
        this.rotation = 0.0;
        this.type = EffectType.INSTANT;
        this.period = 5;
        this.iterations = 50;
    }
    
    @Override
    public void onRun() {
        final Location location = this.getLocation();
        final Vector v = new Vector();
        for (int i = 0; i <= this.rows + 1; ++i) {
            for (int j = 0; j < this.particlesWidth * (this.columns + 1); ++j) {
                v.setY(i * this.heightCell);
                v.setX(j * this.widthCell / this.particlesWidth);
                this.addParticle(location, v);
            }
        }
        for (int i = 0; i <= this.columns + 1; ++i) {
            for (int j = 0; j < this.particlesHeight * (this.rows + 1); ++j) {
                v.setX(i * this.widthCell);
                v.setY(j * this.heightCell / this.particlesHeight);
                this.addParticle(location, v);
            }
        }
    }
    
    protected void addParticle(final Location location, final Vector v) {
        v.setZ(0);
        VectorUtils.rotateAroundAxisY(v, this.rotation);
        location.add(v);
        this.display(this.particle, location);
        location.subtract(v);
    }
}
