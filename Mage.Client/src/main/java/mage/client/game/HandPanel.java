/*
 * Decompiled with CFR.
 */
package mage.client.game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import mage.client.cards.BigCard;
import mage.client.cards.Cards;
import mage.client.util.GUISizeHelper;
import mage.constants.Zone;
import mage.view.CardsView;

public class HandPanel
extends JPanel {

    private JPanel jPanel;
    private JScrollPane jScrollPane1;
    private static final Border EMPTY_BORDER = new EmptyBorder(0, 0, 0, 0);
    private Cards hand;
    private final AtomicLong loadSequence = new AtomicLong();
    private Dimension fittedDimension;



    public HandPanel() {
        this.initComponents();
        this.changeGUISize();
    }

    public void initComponents() {
        this.jPanel = new JPanel();
        this.jScrollPane1 = new JScrollPane(this.jPanel);
        this.jScrollPane1.getViewport().setBackground(new Color(0, 0, 0, 0));
        this.hand = new Cards(true, this.jScrollPane1);
        this.hand.setCardDimension(GUISizeHelper.handCardDimension);
        this.jPanel.setLayout(new GridBagLayout());
        this.jPanel.setBackground(new Color(0, 0, 0, 0));
        this.jPanel.add(this.hand);
        this.setOpaque(false);
        this.jPanel.setOpaque(false);
        this.jScrollPane1.setOpaque(false);
        this.jPanel.setBorder(EMPTY_BORDER);
        this.jScrollPane1.setBorder(EMPTY_BORDER);
        this.jScrollPane1.setVerticalScrollBarPolicy(21);
        this.jScrollPane1.getHorizontalScrollBar().setUnitIncrement(8);
        this.jScrollPane1.setViewportBorder(EMPTY_BORDER);
        this.setLayout(new BorderLayout());
        this.add((Component)this.jScrollPane1, "Center");
        this.hand.setHScrollSpeed(8);
        this.hand.setBackgroundColor(new Color(0, 0, 0, 0));
        this.hand.setVisibleIfEmpty(false);
        this.hand.setBorder(EMPTY_BORDER);
        this.hand.setZone(Zone.HAND);
    }

    public void cleanUp() {
        this.loadSequence.incrementAndGet();
        this.hand.cleanUp();
    }

    public void changeGUISize() {
        this.setGUISize();
    }

    private void setGUISize() {
        this.jScrollPane1.getVerticalScrollBar().setPreferredSize(new Dimension(GUISizeHelper.scrollBarSize, 0));
        this.jScrollPane1.getHorizontalScrollBar().setPreferredSize(new Dimension(0, GUISizeHelper.scrollBarSize));
        this.jScrollPane1.getHorizontalScrollBar().setUnitIncrement(GUISizeHelper.getCardsScrollbarUnitInc(GUISizeHelper.handCardDimension.width));
        this.fittedDimension = null;
        this.hand.setCardDimension(GUISizeHelper.handCardDimension);
        this.hand.changeGUISize();
    }

    /**
     * v40: ajusta el tamano de las cartas al espacio real de la mano (ancho y alto).
     * El tamano configurado en Preferencias sigue siendo el maximo: si la mano no
     * cabe, se reduce en proporcion y desaparecen las barras de scroll.
     */
    public void fitToArea(int width, int height) {
        if (width < 200 || height < 110) {
            return;
        }
        Dimension base = GUISizeHelper.handCardDimension;
        if (base == null || base.width <= 0 || base.height <= 0) {
            return;
        }
        float scale = GUISizeHelper.dialogGuiScale > 0.1f ? GUISizeHelper.dialogGuiScale : 1f;
        int count = Math.max(1, this.hand.getNumberOfCards());
        int margins = Math.max(10, Math.round(20f * scale));
        int gap = Math.max(4, Math.round(6f * scale));
        int maxWidth = Math.max(40, (width - margins) / count - gap);
        int maxHeight = Math.max(56, height - Math.max(8, Math.round(12f * scale)));
        float fit = 1f;
        if (base.width > maxWidth) {
            fit = Math.min(fit, maxWidth / (float) base.width);
        }
        if (base.height > maxHeight) {
            fit = Math.min(fit, maxHeight / (float) base.height);
        }
        int cardWidth = Math.max(40, Math.round(base.width * fit));
        int cardHeight = Math.max(56, Math.round(base.height * fit));
        Dimension target = new Dimension(cardWidth, cardHeight);
        if (target.equals(this.fittedDimension)) {
            return;
        }
        this.fittedDimension = target;
        this.hand.setCardDimension(target);
        this.hand.changeGUISize();
    }

    public void loadCards(CardsView cards, BigCard bigCard, UUID gameId) {
        // Game updates arrive from the network thread, while card dragging and
        // painting run on Swing's EDT.  Never mutate the hand component tree
        // from both threads, and discard an older queued update if a newer
        // game snapshot has already arrived.
        CardsView snapshot = new CardsView(new ArrayList<>(cards.values()));
        long sequence = this.loadSequence.incrementAndGet();
        Runnable update = () -> {
            if (sequence != this.loadSequence.get()) {
                return;
            }
            this.hand.loadCards(snapshot, bigCard, gameId, false);
            this.fitToArea(this.getWidth(), this.getHeight());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }
}
