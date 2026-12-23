package com.kejhoma.appindigenas.igu;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Panel con imagen de fondo que se oscurece cuando el tema oscuro está activo.
 */
public class PanelImagen extends LIB.JEImagePanel {

    private static final Color VELO_OSCURO = new Color(10, 11, 13, 185);

    @Override
    protected void paintComponent(Graphics g) {
        if (getImage() != null) {
            super.paintComponent(g);
            if (Tema.isModoOscuro() && getWidth() >= 300 && getHeight() >= 300) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(VELO_OSCURO);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        } else if (isOpaque()) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
