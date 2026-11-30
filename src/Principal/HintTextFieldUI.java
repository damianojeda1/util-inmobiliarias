package Principal;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.text.JTextComponent;

public class HintTextFieldUI extends BasicTextFieldUI
        implements FocusListener {

    private final String hint;
    private final boolean hideOnFocus;
    private final Color color;

    public HintTextFieldUI(String hint) {
        this(hint, false);
    }

    public HintTextFieldUI(String hint, boolean hideOnFocus) {
        this(hint, hideOnFocus, null);
    }

    public HintTextFieldUI(String hint, boolean hideOnFocus, Color color) {
        this.hint = hint;
        this.hideOnFocus = hideOnFocus;
        this.color = color != null ? color : new Color(115, 130, 123);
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
        getComponent().repaint();
    }

    @Override
    public void focusLost(FocusEvent e) {
        getComponent().repaint();
    }
}