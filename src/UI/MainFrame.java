package UI;

import javax.swing.*;
import java.awt.*;

import UI.Game.GamePanel;
import Managers.SoundManager;
import UI.Components.BackgroundPanel;
import UI.Panels.*;

public class MainFrame extends JFrame {

    // ===== SYSTEM =====
    private CardLayout cardLayout;
    private JPanel container;

    // ===== BACKGROUND =====
    private BackgroundPanel background;

    // ===== SOUND =====
    public SoundManager sound = new SoundManager();

    // ===== PANELS =====
    private GamePanel gamePanel;
    private ResultPanel resultPanel;

    public MainFrame() {

        setTitle("Game Cờ Lật");
        setSize(900, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== BACKGROUND + CARD =====
        background = new BackgroundPanel();
        background.setLayout(new CardLayout());

        cardLayout = (CardLayout) background.getLayout();
        container = background;

        initPanels();

        setContentPane(background);

        switchScreen("MENU");
    }

    private void initPanels() {

        // ===== MENU =====
        MenuPanel menu = new MenuPanel(this);

        // ===== MODE =====
        ModePanel mode = new ModePanel(this);

        // ===== GAME =====
        gamePanel = new GamePanel(this);

        // ===== RESULT =====
        resultPanel = new ResultPanel(this);

        // ===== SUB MODE =====
        PvPPanel pvp = new PvPPanel(this);
        PvEPanel pve = new PvEPanel(this);
        EvEPanel eve = new EvEPanel(this);

        // ===== ADD ALL =====
        container.add(menu, "MENU");
        container.add(mode, "MODE");
        container.add(gamePanel, "GAME");
        container.add(resultPanel, "RESULT");
        container.add(pvp, "PVP");
        container.add(pve, "PVE");
        container.add(eve, "EVE");
    }

    // ===== SWITCH SCREEN =====
    public void switchScreen(String name) {
        cardLayout.show(container, name);
    }

    // ===== GETTERS =====
    public GamePanel getGamePanel() {
        return gamePanel;
    }

    public ResultPanel getResultPanel() {
        return resultPanel;
    }
}