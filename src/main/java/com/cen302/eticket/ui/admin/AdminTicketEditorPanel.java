package com.cen302.eticket.ui.admin;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.ui.CategoryOptions;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.RoundedPanel;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;

public class AdminTicketEditorPanel extends RoundedPanel {
  private static final long serialVersionUID = 1L;

  private final JTextField activity = UiComponents.textField("");
  private final JTextField venue = UiComponents.textField("");
  private final JSpinner dateTime = new JSpinner(new SpinnerDateModel());
  private final JComboBox<String> category = new JComboBox<>(CategoryOptions.EDIT_OPTIONS);
  private final JTextField price = UiComponents.textField("");
  private final JSpinner stock = UiComponents.spinner(10, 0, 100000);
  private final JTextField vipPrice = UiComponents.textField("");
  private final JSpinner vipStock = UiComponents.spinner(5, 0, 100000);
  private final JSpinner restockStandard = UiComponents.spinner(0, 0, 1000);
  private final JSpinner restockVip = UiComponents.spinner(0, 0, 1000);
  private final ModernButton saveButton =
      UiComponents.button(Messages.get("save_event"), UiTheme.BLUE_DARK);
  private final ModernButton newButton = UiComponents.ghostButton(Messages.get("new_event_btn"));
  private final ModernButton restockButton =
      new ModernButton(Messages.get("restock_btn"), UiTheme.AMBER, Color.WHITE, false);
  private final javax.swing.JLabel title =
      UiComponents.label(Messages.get("editor_new_title"), 18, Font.BOLD, UiTheme.INK);
  private final javax.swing.JLabel hint =
      UiComponents.label(Messages.get("editor_hint"), 12, Font.PLAIN, UiTheme.MUTED);
  private RoundedPanel restockPanel;
  private boolean editing;

  public AdminTicketEditorPanel() {
    super(18, UiTheme.CARD);
    setLayout(new GridBagLayout());
    setBorder(new EmptyBorder(16, 16, 16, 16));
    configureDateSpinner();
    configureCategoryCombo();
    build();
    saveButton.setName("save-event");
    setEditMode(false, null);
  }

  public TicketFormData formData() {
    return new TicketFormData(
        activity.getText(),
        venue.getText(),
        LocalDateTime.ofInstant(
            ((java.util.Date) dateTime.getValue()).toInstant(), ZoneId.systemDefault()),
        new BigDecimal(price.getText().trim()),
        (Integer) stock.getValue(),
        (String) category.getSelectedItem(),
        new BigDecimal(vipPrice.getText().trim()),
        (Integer) vipStock.getValue());
  }

  public int standardRestockAmount() {
    return (Integer) restockStandard.getValue();
  }

  public int vipRestockAmount() {
    return (Integer) restockVip.getValue();
  }

  public void fill(EventTicket ticket) {
    activity.setText(ticket.getActivityName());
    venue.setText(ticket.getVenue());
    dateTime.setValue(java.util.Date.from(ticket.getEventTime().atZone(ZoneId.systemDefault()).toInstant()));
    category.setSelectedItem(ticket.getCategory());
    price.setText(ticket.getPrice().toPlainString());
    stock.setValue(ticket.getStock());
    vipPrice.setText(ticket.getVipPrice().toPlainString());
    vipStock.setValue(ticket.getVipStock());
  }

  public void clear() {
    activity.setText("");
    venue.setText("");
    dateTime.setValue(
        java.util.Date.from(
            LocalDateTime.now().plusDays(7).withSecond(0).withNano(0)
                .atZone(ZoneId.systemDefault()).toInstant()));
    category.setSelectedIndex(0);
    price.setText("");
    stock.setValue(10);
    vipPrice.setText("");
    vipStock.setValue(5);
    resetRestock();
  }

  public void resetRestock() {
    restockStandard.setValue(0);
    restockVip.setValue(0);
  }

  /** Switches between adding a new event and editing the selected one. */
  public void setEditMode(boolean editMode, String eventName) {
    editing = editMode;
    title.setText(
        editMode
            ? "<html><div style='width:290px'>"
                + Messages.get("editor_edit_title", eventName).replace("<", "&lt;")
                + "</div></html>"
            : Messages.get("editor_new_title"));
    restockPanel.setVisible(editMode);
    hint.setVisible(!editMode);
    revalidate();
  }

  /** True when the form edits an existing event. */
  public boolean isEditing() {
    return editing;
  }

  /** Runs when the user saves the form. */
  public void onSave(Runnable action) {
    saveButton.addActionListener(event -> action.run());
  }

  /** Runs when the user wants an empty form for a new event. */
  public void onNew(Runnable action) {
    newButton.addActionListener(event -> action.run());
  }

  public void onRestock(Runnable action) {
    restockButton.addActionListener(event -> action.run());
  }

  private void build() {
    UiComponents.addFull(this, title, 0, 0);
    UiComponents.addFull(this, hint, 0, 1);
    UiComponents.addLabeledField(this, Messages.get("activity"), activity, 1);
    UiComponents.addLabeledField(this, Messages.get("venue"), venue, 2);
    UiComponents.addLabeledField(this, Messages.get("date_time"), dateTime, 3);
    UiComponents.addLabeledField(this, Messages.get("category"), category, 4);
    UiComponents.addFull(
        this,
        UiComponents.twoColumnFieldPanel(Messages.get("price"), price, Messages.get("stock"), stock),
        0,
        10);
    UiComponents.addFull(
        this,
        UiComponents.twoColumnFieldPanel(
            Messages.get("vip_price"), vipPrice, Messages.get("vip_stock"), vipStock),
        0,
        11);
    UiComponents.addFull(this, buttonRow(), 0, 12);
    restockPanel = restockPanel();
    UiComponents.addFull(this, restockPanel, 0, 13);
  }

  private RoundedPanel restockPanel() {
    RoundedPanel panel = new RoundedPanel(12, UiTheme.PAGE);
    panel.setLayout(new GridBagLayout());
    panel.setBorder(new EmptyBorder(8, 8, 8, 8));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    panel.add(UiComponents.label(Messages.get("restock_title"), 12, Font.BOLD, UiTheme.AMBER), gbc);
    gbc.gridy = 1;
    gbc.insets = new java.awt.Insets(4, 0, 0, 0);
    panel.add(
        UiComponents.twoColumnFieldPanel(
            Messages.get("add_std_stock"), restockStandard, Messages.get("add_vip_stock"), restockVip),
        gbc);
    gbc.gridy = 2;
    gbc.insets = new java.awt.Insets(6, 0, 0, 0);
    panel.add(restockButton, gbc);
    return panel;
  }

  private javax.swing.JPanel buttonRow() {
    javax.swing.JPanel buttons = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 8, 0));
    buttons.setOpaque(false);
    buttons.add(saveButton);
    buttons.add(newButton);
    return buttons;
  }

  private void configureDateSpinner() {
    JSpinner.DateEditor editor = new JSpinner.DateEditor(dateTime, "yyyy-MM-dd HH:mm");
    editor.getTextField().setBackground(UiTheme.PAGE);
    editor.getTextField().setForeground(Color.WHITE);
    editor.getTextField().setCaretColor(Color.WHITE);
    editor.getTextField().setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
    dateTime.setEditor(editor);
    dateTime.setPreferredSize(new java.awt.Dimension(200, 36));
    dateTime.setFont(UiTheme.font(14, Font.PLAIN));
    dateTime.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.LINE),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)));
  }

  private void configureCategoryCombo() {
    category.setFont(UiTheme.font(14, Font.PLAIN));
    category.setBackground(UiTheme.PAGE);
    category.setForeground(UiTheme.INK);
    category.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
    category.setRenderer(
        new javax.swing.DefaultListCellRenderer() {
          @Override
          public Component getListCellRendererComponent(
              javax.swing.JList<?> list,
              Object value,
              int index,
              boolean isSelected,
              boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof String key) {
              setText(Messages.get(key));
            }
            return this;
          }
        });
  }

  public record TicketFormData(
      String activity,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock,
      String category,
      BigDecimal vipPrice,
      int vipStock) {}
}
