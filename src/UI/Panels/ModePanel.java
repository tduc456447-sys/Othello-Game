package UI.Panels;

import UI.Components.GameButton;
import UI.MainFrame;

import javax.swing.*;
import java.awt.*;

public class ModePanel extends JPanel {

    public ModePanel(MainFrame frame) {
        setOpaque(false);
        setLayout(new BorderLayout());

        // ===== TOP BAR (BACK ICON) =====
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);

        GameButton back = new GameButton("", "/Resources/images/icons/back.png");
        back.setPreferredSize(new Dimension(40,40));
        back.addActionListener(e -> frame.switchScreen("MENU"));

        top.add(back);

        // ===== CENTER =====
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15,0,15,0);

        GameButton pvp = new GameButton("Người vs Người",null);
        GameButton pve = new GameButton("Người vs Máy",null);
        GameButton eve = new GameButton("Máy vs Máy",null);

        pvp.addActionListener(e -> frame.switchScreen("PVP"));
        pve.addActionListener(e -> frame.switchScreen("PVE"));
        eve.addActionListener(e -> frame.switchScreen("EVE"));

        gbc.gridy = 0; center.add(pvp, gbc);
        gbc.gridy = 1; center.add(pve, gbc);
        gbc.gridy = 2; center.add(eve, gbc);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }
}