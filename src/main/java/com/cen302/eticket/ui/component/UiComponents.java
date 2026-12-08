package com.cen302.eticket.ui.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

public final class UiComponents {
  private UiComponents() {}

  public static ModernButton button(String text, Color color) {
    return new ModernButton(text, color, Color.WHITE, false);
  }

  public static ModernButton ghostButton(String text) {
    return new ModernButton(text, UiTheme.PAGE, UiTheme.INK, true);
  }

  public static JLabel label(String text, int size, int style, Color color) {
    JLabel label =
        new JLabel(text) {
          @Override
          protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) graphics.create();
            UiTheme.applyTextRenderingHints(g2);
            super.paintComponent(g2);
            g2.dispose();
          }
        };
    label.setFont(UiTheme.font(size, style));
    label.setForeground(color);
    return label;
  }

  public static JLabel metricValue(String text) {
    return label(text, 25, Font.BOLD, UiTheme.INK);
  }

  public static RoundedPanel metricCard(String title, JLabel value, String subtitle, Color accent) {
    RoundedPanel card = new RoundedPanel(18, UiTheme.CARD);
    card.setHoverBorderColor(accent);
    card.addMouseListener(
        new java.awt.event.MouseAdapter() {
          @Override
          public void mouseEntered(java.awt.event.MouseEvent event) {
            card.setHovered(true);
          }

          @Override
          public void mouseExited(java.awt.event.MouseEvent event) {
            card.setHovered(false);
          }
        });
    card.setLayout(new GridBagLayout());
    card.setBorder(new EmptyBorder(18, 18, 18, 18));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    card.add(label(title, 13, Font.BOLD, UiTheme.MUTED), gbc);
    gbc.gridy++;
    gbc.insets = new Insets(8, 0, 0, 0);
    value.setForeground(accent);
    card.add(value, gbc);
    gbc.gridy++;
    gbc.insets = new Insets(8, 0, 0, 0);
    JLabel note = label(subtitle, 12, Font.PLAIN, UiTheme.MUTED);
    note.setToolTipText(subtitle);
    card.add(note, gbc);
    return card;
  }

  public static JTextField textField(String text) {
    JTextField field = new JTextField(text, 18);
    styleTextField(field);
    return field;
  }

  public static JPasswordField passwordField(String text) {
    JPasswordField field = new JPasswordField(text, 18);
    styleTextField(field);
    return field;
  }

  public static JSpinner spinner(int value, int min, int max) {
    JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
    spinner.setPreferredSize(new java.awt.Dimension(96, 38));
    spinner.setFont(UiTheme.font(14, Font.PLAIN));
    JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
    editor.getTextField().setBackground(UiTheme.FIELD);
    editor.getTextField().setForeground(UiTheme.INK);
    editor.getTextField().setCaretColor(UiTheme.INK);
    return spinner;
  }

  public static JPanel dialogForm() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(UiTheme.CARD);
    panel.setBorder(new EmptyBorder(12, 12, 12, 12));
    return panel;
  }

  public static RoundedPanel sectionPanel(String title, String subtitle, Component body) {
    RoundedPanel card = new RoundedPanel(18, UiTheme.CARD);
    card.setLayout(new BorderLayout(0, 12));
    card.setBorder(new EmptyBorder(16, 18, 16, 18));
    JPanel copy = new JPanel(new GridLayout(2, 1, 0, 2));
    copy.setOpaque(false);
    copy.add(label(title, 16, Font.BOLD, UiTheme.INK));
    copy.add(label(subtitle, 12, Font.PLAIN, UiTheme.MUTED));
    card.add(copy, BorderLayout.NORTH);
    card.add(body, BorderLayout.CENTER);
    return card;
  }

  public static RoundedPanel tableCard(String title, String subtitle, JTable table) {
    RoundedPanel card = new RoundedPanel(18, UiTheme.CARD);
    card.setLayout(new BorderLayout(0, 12));
    card.setBorder(new EmptyBorder(18, 18, 18, 18));
    JPanel copy = new JPanel(new GridLayout(2, 1, 0, 2));
    copy.setOpaque(false);
    copy.add(label(title, 17, Font.BOLD, UiTheme.INK));
    copy.add(label(subtitle, 12, Font.PLAIN, UiTheme.MUTED));
    JScrollPane scroll = new JScrollPane(table);
    scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
    scroll.setBackground(UiTheme.CARD);
    scroll.getViewport().setBackground(UiTheme.TABLE_ALT_ROW);
    scroll.getVerticalScrollBar().setBackground(UiTheme.CARD);
    scroll.getHorizontalScrollBar().setBackground(UiTheme.CARD);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    card.add(copy, BorderLayout.NORTH);
    card.add(scroll, BorderLayout.CENTER);
    return card;
  }

  /**
   * Vertical scroll container whose content always gets the visible width, so wide content
   * wraps or shrinks instead of being cut off at the right edge.
   */
  public static JScrollPane scrollableCard(Component component) {
    WidthTrackingPanel holder = new WidthTrackingPanel();
    holder.add(component, BorderLayout.NORTH);
    JScrollPane scroll = new JScrollPane(holder);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    return scroll;
  }

  /** Two labelled fields side by side in equal-width columns. */
  public static JPanel twoColumnFieldPanel(
      String leftLabel, Component leftField, String rightLabel, Component rightField) {
    JPanel panel = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
    panel.setOpaque(false);
    panel.add(labelledColumn(leftLabel, leftField));
    panel.add(labelledColumn(rightLabel, rightField));
    return panel;
  }

  private static JPanel labelledColumn(String text, Component field) {
    JPanel column = new JPanel(new java.awt.BorderLayout(0, 5));
    column.setOpaque(false);
    JLabel label = label(text, 11, Font.BOLD, UiTheme.MUTED);
    label.setLabelFor(field);
    column.add(label, java.awt.BorderLayout.NORTH);
    column.add(field, java.awt.BorderLayout.CENTER);
    return column;
  }

  public static void addLabeledField(JPanel panel, String labelText, Component field, int row) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = row * 2;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(row == 0 ? 0 : 10, 0, 5, 0);
    panel.add(label(labelText, 12, Font.BOLD, UiTheme.MUTED), gbc);
    gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = row * 2 + 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.insets = new Insets(0, 0, 2, 0);
    panel.add(field, gbc);
  }

  public static void addFull(JPanel panel, Component component, int x, int y) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = x;
    gbc.gridy = y;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.insets = new Insets(y == 0 ? 0 : 12, 0, 0, 0);
    panel.add(component, gbc);
  }

  private static void styleTextField(javax.swing.text.JTextComponent field) {
    field.setFont(UiTheme.font(14, Font.PLAIN));
    field.setForeground(UiTheme.INK);
    field.setBackground(UiTheme.FIELD);
    field.setCaretColor(UiTheme.INK);
    field.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.LINE), new EmptyBorder(9, 12, 9, 12)));
    field.addFocusListener(
        new java.awt.event.FocusAdapter() {
          @Override
          public void focusGained(java.awt.event.FocusEvent event) {
            field.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.BLUE, 2),
                    new EmptyBorder(8, 11, 8, 11)));
          }

          @Override
          public void focusLost(java.awt.event.FocusEvent event) {
            field.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.LINE), new EmptyBorder(9, 12, 9, 12)));
          }
        });
  }
}
