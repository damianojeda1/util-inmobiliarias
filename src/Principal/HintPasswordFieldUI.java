package Principal;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.text.JTextComponent;

public class HintPasswordFieldUI extends BasicPasswordFieldUI
        implements FocusListener {

    private String hint;
    private boolean hideOnFocus;
    private Color color;

    public HintPasswordFieldUI(String hint) {
        this(hint, false);
    }

    public HintPasswordFieldUI(String hint, boolean hideOnFocus) {
        this(hint, hideOnFocus, null);
    }

    public HintPasswordFieldUI(String hint, boolean hideOnFocus, Color color) {
        this.hint = hint;
        this.hideOnFocus = hideOnFocus;
        this.color = color != null ? color : new Color(115, 130, 123);
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color != null ? color : new Color(115, 130, 123);
        repaint();
    }

    public boolean isHideOnFocus() {
        return hideOnFocus;
    }

    public void setHideOnFocus(boolean hideOnFocus) {
        this.hideOnFocus = hideOnFocus;
        repaint();
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
        repaint();
    }

    private void repaint() {
        if (getComponent() != null) {
            getComponent().repaint();
        }
    }

    @Override
    protected void paintSafely(Graphics g) {
        super.paintSafely(g);

        JTextComponent comp = getComponent();

        if (hint == null
                || comp.getDocument().getLength() != 0
                || (hideOnFocus && comp.hasFocus())) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        try {
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(color);
            g2.setFont(comp.getFont());

            Insets insets = comp.getInsets();
            FontMetrics fm = g2.getFontMetrics();

            int x = insets.left;
            int y = insets.top
                    + (comp.getHeight() - insets.top
                    - insets.bottom - fm.getHeight()) / 2
                    + fm.getAscent();

            g2.drawString(hint, x, y);

        } finally {
            g2.dispose();
        }
    }

    @Override
    protected void installListeners() {
        super.installListeners();
        getComponent().addFocusListener(this);
    }

    @Override
    protected void uninstallListeners() {
        getComponent().removeFocusListener(this);
        super.uninstallListeners();
    }

    @Override
    public void focusGained(FocusEvent e) {
        repaint();
    }

    @Override
    public void focusLost(FocusEvent e) {
        repaint();
    }
}