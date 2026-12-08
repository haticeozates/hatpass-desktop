package com.cen302.eticket.ui.admin;

import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.RoundedPanel;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import com.cen302.eticket.ui.table.TableFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Coupons section: list of codes and a form to create or switch them on and off. */
public class AdminPromoPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final JTable promoTable = TableFactory.modernTable();
  private final JTextField promoCode = UiComponents.textField("");
  private final JSpinner promoPercent = UiComponents.spinner(10, 1, 100);
  private final ModernButton createPromoButton =
      UiComponents.button(Messages.get("create_promo_btn"), UiTheme.BLUE_DARK);
  private final ModernButton activatePromoButton =
      UiComponents.ghostButton(Messages.get("activate_promo_btn"));
  private final ModernButton deactivatePromoButton =
      UiComponents.button(Messages.get("deactivate_promo_btn"), UiTheme.RED);

  /** Creates the section. */
  public AdminPromoPanel() {
    super(new BorderLayout(16, 0));
    setOpaque(false);
    setBorder(new EmptyBorder(12, 24, 22, 24));
    createPromoButton.setName("create-promo");
    add(
        UiComponents.tableCard(
            Messages.get("promo_codes_panel"), Messages.get("coupons_sub"), promoTable),
        BorderLayout.CENTER);
    add(form(), BorderLayout.EAST);
  }

  public JTable table() {
    return promoTable;
  }

  public String promoCode() {
    return promoCode.getText();
  }

  public BigDecimal discountPercentage() {
    return BigDecimal.valueOf((Integer) promoPercent.getValue());
  }

  /** Fills the form (used by demo tooling). */
  public void setForm(String code, int percent) {
    promoCode.setText(code);
    promoPercent.setValue(percent);
  }

  /** Empties the form. */
  public void resetForm() {
    promoCode.setText("");
    promoPercent.setValue(10);
  }

  /** Code of the selected row, or an empty string. */
  public String selectedPromoCode() {
    int selected = promoTable.getSelectedRow();
    if (selected < 0) {
      return "";
    }
    Object value = promoTable.getModel().getValueAt(promoTable.convertRowIndexToModel(selected), 0);
    String code = value == null ? "" : value.toString();
    return Messages.get("no_records").equals(code) ? "" : code;
  }

  public void onCreate(Runnable action) {
    createPromoButton.addActionListener(event -> action.run());
  }

  public void onActivate(Runnable action) {
    activatePromoButton.addActionListener(event -> action.run());
  }

  public void onDeactivate(Runnable action) {
    deactivatePromoButton.addActionListener(event -> action.run());
  }

  private JPanel form() {
    RoundedPanel card = new RoundedPanel(18, UiTheme.CARD);
    card.setLayout(new GridBagLayout());
    card.setBorder(new EmptyBorder(18, 18, 18, 18));
    card.setPreferredSize(new Dimension(320, 0));
    UiComponents.addFull(
        card, UiComponents.label(Messages.get("create_promo_btn"), 17, Font.BOLD, UiTheme.INK), 0, 0);
    UiComponents.addLabeledField(card, Messages.get("promo_code"), promoCode, 1);
    UiComponents.addLabeledField(card, Messages.get("promo_percent"), promoPercent, 2);
    UiComponents.addFull(card, createPromoButton, 0, 6);
    JPanel toggles = new JPanel(new GridLayout(2, 1, 0, 8));
    toggles.setOpaque(false);
    toggles.add(activatePromoButton);
    toggles.add(deactivatePromoButton);
    UiComponents.addFull(card, toggles, 0, 7);
    JPanel spacer = new JPanel();
    spacer.setOpaque(false);
    java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
    gbc.gridy = 8;
    gbc.weighty = 1.0;
    card.add(spacer, gbc);
    return card;
  }
}
