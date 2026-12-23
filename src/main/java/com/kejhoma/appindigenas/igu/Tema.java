package com.kejhoma.appindigenas.igu;

import LIB.JPanelRound;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.RootPaneContainer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Tema global claro/oscuro. Mantiene el estado entre ventanas y aplica los
 * colores a todos los componentes de la pantalla que esté visible.
 */
public final class Tema {

    private static final Color FONDO_VENTANA_OSCURO = new Color(30, 31, 34);
    private static final Color FONDO_PANEL_OSCURO = new Color(40, 42, 45);
    private static final Color FONDO_CONTENIDO_OSCURO = new Color(55, 58, 62);
    private static final Color TEXTO_OSCURO = Color.WHITE;
    private static final Color GRILLA_OSCURA = new Color(80, 83, 88);

    private static final String PROP_GUARDADO = "tema.coloresGuardados";
    private static final String PROP_BG = "tema.bgOriginal";
    private static final String PROP_FG = "tema.fgOriginal";
    private static final String PROP_PRIMARIO = "tema.colorPrimarioOriginal";
    private static final String PROP_SECUNDARIO = "tema.colorSecundarioOriginal";
    private static final String PROP_GRILLA = "tema.grillaOriginal";

    private static boolean modoOscuro = false;

    private Tema() {
    }

    public static boolean isModoOscuro() {
        return modoOscuro;
    }

    public static void alternar() {
        setModoOscuro(!modoOscuro);
    }

    public static void setModoOscuro(boolean activo) {
        modoOscuro = activo;
        for (Window ventana : Window.getWindows()) {
            if (ventana.isDisplayable()) {
                aplicar(ventana);
            }
        }
    }

    public static void aplicar(Component raiz) {
        if (raiz == null) {
            return;
        }
        if (raiz instanceof RootPaneContainer contenedorRaiz) {
            aplicarComponente(contenedorRaiz.getContentPane(), true);
        } else {
            aplicarComponente(raiz, false);
        }
        raiz.repaint();
    }

    public static void reaplicar(Component componente) {
        if (componente == null) {
            return;
        }
        guardarOriginales(componente);
        aplicarEstilo(componente, false);
        componente.repaint();
    }

    private static void aplicarComponente(Component componente, boolean esRaiz) {
        if (componente == null) {
            return;
        }
        guardarOriginales(componente);
        aplicarEstilo(componente, esRaiz);

        if (componente instanceof Container contenedor) {
            for (Component hijo : contenedor.getComponents()) {
                aplicarComponente(hijo, false);
            }
        }
        componente.repaint();
    }

    private static void guardarOriginales(Component componente) {
        if (!(componente instanceof JComponent jc)) {
            return;
        }
        if (Boolean.TRUE.equals(jc.getClientProperty(PROP_GUARDADO))) {
            return;
        }

        jc.putClientProperty(PROP_BG, componente.getBackground());
        jc.putClientProperty(PROP_FG, componente.getForeground());

        if (componente instanceof JPanelRound panelRound) {
            jc.putClientProperty(PROP_PRIMARIO, panelRound.getColorPrimario());
            jc.putClientProperty(PROP_SECUNDARIO, panelRound.getColorSecundario());
        }
        if (componente instanceof JTable tabla) {
            jc.putClientProperty(PROP_GRILLA, tabla.getGridColor());
        }

        jc.putClientProperty(PROP_GUARDADO, Boolean.TRUE);
    }

    private static void aplicarEstilo(Component componente, boolean esRaiz) {
        if (!(componente instanceof JComponent jc)) {
            return;
        }

        if (componente instanceof JPanelRound panelRound) {
            if (modoOscuro) {
                panelRound.setColorPrimario(FONDO_PANEL_OSCURO);
                panelRound.setColorSecundario(FONDO_CONTENIDO_OSCURO);
            } else {
                panelRound.setColorPrimario((Color) jc.getClientProperty(PROP_PRIMARIO));
                panelRound.setColorSecundario((Color) jc.getClientProperty(PROP_SECUNDARIO));
            }
        } else if (componente instanceof JTable tabla) {
            if (modoOscuro) {
                tabla.setBackground(FONDO_CONTENIDO_OSCURO);
                tabla.setForeground(TEXTO_OSCURO);
                tabla.setGridColor(GRILLA_OSCURA);
            } else {
                restaurarColorBg(jc, tabla);
                restaurarColorFg(jc, tabla);
                Color grilla = (Color) jc.getClientProperty(PROP_GRILLA);
                if (grilla != null) {
                    tabla.setGridColor(grilla);
                }
            }
        } else if (componente instanceof JTableHeader cabecera) {
            aplicarFondoTexto(jc, cabecera, FONDO_PANEL_OSCURO, TEXTO_OSCURO);
        } else if (componente instanceof JViewport viewport) {
            aplicarFondoTexto(jc, viewport, FONDO_CONTENIDO_OSCURO, null);
        } else if (componente instanceof JScrollPane scroll) {
            aplicarFondoTexto(jc, scroll, FONDO_PANEL_OSCURO, null);
        } else if (componente instanceof JComboBox<?> combo) {
            aplicarFondoTexto(jc, combo, FONDO_CONTENIDO_OSCURO, TEXTO_OSCURO);
        } else if (componente instanceof JTextComponent texto) {
            if (modoOscuro) {
                texto.setForeground(TEXTO_OSCURO);
                if (componente.isOpaque()) {
                    texto.setBackground(FONDO_CONTENIDO_OSCURO);
                }
            } else {
                restaurarColorBg(jc, componente);
                restaurarColorFg(jc, componente);
            }
        } else if (componente instanceof AbstractButton boton) {
            if (modoOscuro) {
                boton.setForeground(TEXTO_OSCURO);
                boton.setBackground(FONDO_PANEL_OSCURO);
            } else {
                restaurarColorBg(jc, boton);
                restaurarColorFg(jc, boton);
            }
        } else if (componente instanceof JLabel etiqueta) {
            if (modoOscuro) {
                etiqueta.setForeground(TEXTO_OSCURO);
            } else {
                restaurarColorFg(jc, etiqueta);
            }
        } else if (componente instanceof JPanel panel) {
            aplicarFondoTexto(jc, panel, esRaiz ? FONDO_VENTANA_OSCURO : FONDO_PANEL_OSCURO, null);
        } else {
            if (modoOscuro) {
                if (componente.getForeground() != null) {
                    componente.setForeground(TEXTO_OSCURO);
                }
            } else {
                restaurarColorFg(jc, componente);
            }
        }
    }

    private static void aplicarFondoTexto(JComponent jc, Component componente, Color fondoOscuro, Color textoOscuro) {
        if (modoOscuro) {
            Color originalBg = (Color) jc.getClientProperty(PROP_BG);
            if (originalBg != null) {
                componente.setBackground(fondoOscuro);
            }
            if (textoOscuro != null && componente.getForeground() != null) {
                componente.setForeground(textoOscuro);
            }
        } else {
            restaurarColorBg(jc, componente);
            restaurarColorFg(jc, componente);
        }
    }

    private static void restaurarColorBg(JComponent jc, Component componente) {
        Color original = (Color) jc.getClientProperty(PROP_BG);
        if (original != null) {
            componente.setBackground(original);
        }
    }

    private static void restaurarColorFg(JComponent jc, Component componente) {
        Color original = (Color) jc.getClientProperty(PROP_FG);
        if (original != null) {
            componente.setForeground(original);
        }
    }
}
