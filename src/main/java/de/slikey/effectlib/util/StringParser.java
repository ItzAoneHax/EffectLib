// 
// Decompiled by Procyon v0.6.0
// 

package de.slikey.effectlib.util;

import java.awt.FontMetrics;
import java.awt.geom.Rectangle2D;
import java.awt.font.FontRenderContext;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.Font;

public final class StringParser
{
    private StringParser() {
    }
    
    public static BufferedImage stringToBufferedImage(final Font font, final String s) {
        BufferedImage img = new BufferedImage(1, 1, 6);
        Graphics g = img.getGraphics();
        g.setFont(font);
        final FontRenderContext frc = g.getFontMetrics().getFontRenderContext();
        final Rectangle2D rect = font.getStringBounds(s, frc);
        g.dispose();
        img = new BufferedImage((int)Math.ceil(rect.getWidth()), (int)Math.ceil(rect.getHeight()), 6);
        g = img.getGraphics();
        g.setColor(Color.black);
        g.setFont(font);
        final FontMetrics fm = g.getFontMetrics();
        final int x = 0;
        final int y = fm.getAscent();
        g.drawString(s, x, y);
        g.dispose();
        return img;
    }
}
