package com.cen302.eticket.ui.component;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Lays out equally sized cards in as many columns as fit the available width, so cards
 * keep a readable size in small and large windows.
 */
public class CardGrid extends JPanel implements Scrollable {
  private static final long serialVersionUID = 1L;

  private final int minCellWidth;
  private final int cellHeight;
  private final int gap;

  /** Creates a grid; each cell is at least {@code minCellWidth} wide. */
  public CardGrid(int minCellWidth, int cellHeight, int gap) {
    super(null);
    this.minCellWidth = minCellWidth;
    this.cellHeight = cellHeight;
    this.gap = gap;
    setOpaque(false);
  }

  private int columns(int width) {
    return Math.max(1, (width + gap) / (minCellWidth + gap));
  }

  private int availableWidth() {
    int width = getParent() == null ? 0 : getParent().getWidth();
    return width > 0 ? width : minCellWidth * 3 + gap * 2;
  }

  @Override
  public void doLayout() {
    int width = getWidth();
    int columns = columns(width);
    int cellWidth = (width - gap * (columns - 1)) / columns;
    Component[] children = getComponents();
    for (int i = 0; i < children.length; i++) {
      int row = i / columns;
      int column = i % columns;
      children[i].setBounds(
          column * (cellWidth + gap), row * (cellHeight + gap), cellWidth, cellHeight);
    }
    if (!(getParent() instanceof javax.swing.JViewport)
        && getPreferredSize().height != getHeight()) {
      javax.swing.SwingUtilities.invokeLater(
          () -> {
            if (getParent() != null) {
              getParent().revalidate();
            }
          });
    }
  }

  @Override
  public Dimension getPreferredSize() {
    int width = availableWidth();
    int columns = columns(width);
    int rows = (getComponentCount() + columns - 1) / columns;
    int height = rows == 0 ? 0 : rows * cellHeight + (rows - 1) * gap;
    return new Dimension(width, height);
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return getPreferredSize();
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
    return 24;
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
    return Math.max(24, visible.height - 48);
  }

  @Override
  public boolean getScrollableTracksViewportWidth() {
    return true;
  }

  @Override
  public boolean getScrollableTracksViewportHeight() {
    return false;
  }
}
