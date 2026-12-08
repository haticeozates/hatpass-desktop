package com.cen302.eticket.ui;

import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Window layout after sign-in: a sidebar with section navigation and the section content. */
public class AppShellPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final Color SIDEBAR_MUTED = new Color(160, 174, 192);

  private final CardLayout cards = new CardLayout();
  private final JPanel content = new JPanel(cards);
  private final JLabel title = UiComponents.label("", 26, Font.BOLD, UiTheme.INK);
  private final JLabel subtitle = UiComponents.label("", 14, Font.PLAIN, UiTheme.MUTED);
  private final Map<String, Section> sections = new LinkedHashMap<>();
  private final Map<String, ModernButton> navButtons = new LinkedHashMap<>();

  /** Creates the shell; the first section is shown first. */
  public AppShellPanel(
      String workspace, JLabel userLabel, List<Section> sectionList, ShellActions actions) {
    super(new BorderLayout());
    setBackground(UiTheme.PAGE);
    content.setOpaque(false);
    for (Section section : sectionList) {
      sections.put(section.id(), section);
      content.add(section.component(), section.id());
    }
    add(sidebar(workspace, userLabel, actions), BorderLayout.WEST);
    add(main(), BorderLayout.CENTER);
    if (!sectionList.isEmpty()) {
      showSection(sectionList.get(0).id());
    }
  }

  /** Shows a section by id. */
  public void showSection(String id) {
    Section section = sections.get(id);
    if (section == null) {
      return;
    }
    cards.show(content, id);
    title.setText(section.title());
    subtitle.setText(section.subtitle());
    navButtons.forEach(
        (key, button) -> {
          boolean active = key.equals(id);
          button.setBackground(active ? UiTheme.NAV_ACTIVE : UiTheme.SIDEBAR);
          button.setForeground(active ? Color.WHITE : SIDEBAR_MUTED);
        });
  }

  private JPanel sidebar(String workspace, JLabel userLabel, ShellActions actions) {
    JPanel sidebar = new JPanel(new BorderLayout());
    sidebar.setBackground(UiTheme.SIDEBAR);
    sidebar.setPreferredSize(new Dimension(216, 0));
    sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));
    JPanel top = new JPanel(new BorderLayout(0, 24));
    top.setOpaque(false);
    top.add(brand(workspace, userLabel), BorderLayout.NORTH);
    top.add(navigation(), BorderLayout.CENTER);
    sidebar.add(top, BorderLayout.NORTH);
    sidebar.add(footer(actions), BorderLayout.SOUTH);
    return sidebar;
  }

  private JPanel brand(String workspace, JLabel userLabel) {
    JPanel brand = new JPanel(new GridBagLayout());
    brand.setOpaque(false);
    brand.setBorder(new EmptyBorder(0, 8, 0, 0));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;
    brand.add(UiComponents.label(Messages.get("brand_name"), 22, Font.BOLD, Color.WHITE), gbc);
    gbc.gridy = 1;
    gbc.insets = new Insets(4, 0, 0, 0);
    brand.add(UiComponents.label(Messages.get("brand_sub"), 12, Font.PLAIN, SIDEBAR_MUTED), gbc);
    gbc.gridy = 2;
    gbc.insets = new Insets(22, 0, 0, 0);
    brand.add(UiComponents.label(workspace, 11, Font.BOLD, UiTheme.BLUE), gbc);
    gbc.gridy = 3;
    gbc.insets = new Insets(4, 0, 0, 0);
    userLabel.setForeground(SIDEBAR_MUTED);
    userLabel.setFont(UiTheme.font(12, Font.PLAIN));
    brand.add(userLabel, gbc);
    return brand;
  }

  private JPanel navigation() {
    JPanel nav = new JPanel(new GridLayout(0, 1, 0, 6));
    nav.setOpaque(false);
    for (Section section : sections.values()) {
      ModernButton button =
          new ModernButton(section.title(), UiTheme.SIDEBAR, SIDEBAR_MUTED, false);
      button.setHorizontalAlignment(ModernButton.LEFT);
      button.setFont(UiTheme.font(14, Font.BOLD));
      button.setName("nav-" + section.id());
      button.addActionListener(event -> showSection(section.id()));
      navButtons.put(section.id(), button);
      nav.add(button);
    }
    return nav;
  }

  private JPanel footer(ShellActions actions) {
    JPanel footer = new JPanel(new GridLayout(2, 1, 0, 8));
    footer.setOpaque(false);
    ModernButton language = UiComponents.ghostButton(languageButtonText());
    language.setBackground(UiTheme.SIDEBAR);
    ModernButton logout = UiComponents.ghostButton(Messages.get("logout"));
    logout.setBackground(UiTheme.SIDEBAR);
    language.addActionListener(event -> actions.toggleLanguage());
    logout.addActionListener(event -> actions.logout());
    footer.add(language);
    footer.add(logout);
    return footer;
  }

  private JPanel main() {
    JPanel main = new JPanel(new BorderLayout());
    main.setOpaque(false);
    JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
    header.setOpaque(false);
    header.setBorder(new EmptyBorder(20, 24, 4, 24));
    header.add(title);
    header.add(subtitle);
    main.add(header, BorderLayout.NORTH);
    main.add(content, BorderLayout.CENTER);
    return main;
  }

  static String languageButtonText() {
    return Messages.isTurkish()
        ? Messages.get("switch_to_english")
        : Messages.get("switch_to_turkish");
  }

  /** One navigable section. */
  public record Section(String id, String title, String subtitle, JComponent component) {}

  /** Actions offered by the shell and the account pages. */
  public interface ShellActions {
    void toggleLanguage();

    void changePassword();

    void deleteAccount();

    void logout();
  }
}
