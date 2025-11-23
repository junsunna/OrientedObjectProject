package project.scene;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class ClientGUI extends JFrame {
    private StartPanel startPanel;
    private GamePanel gamePanel;

    public ClientGUI() {
        super("BunnyBear Local");
        
        setLayout(null);
        setSize(715, 738);
        setLocation(500, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        showStartPanel();

        setVisible(true);
    }

    private void showStartPanel() {
        startPanel = new StartPanel();
        startPanel.setBounds(0, 0, 715, 738);
        add(startPanel);

        // 게임 시작 버튼 클릭 시 게임 화면으로 전환
        startPanel.setGameStartListener(e -> startGame());
    }

    private void startGame() {
        // 시작 BGM 정지 및 시작 패널 제거
        startPanel.stopStartBGM();
        remove(startPanel);

        // 게임 패널 생성 및 시작
        SwingUtilities.invokeLater(() -> {
            gamePanel = new GamePanel(this);
            gamePanel.start();
        });
    }

    /**
     * 맵 업데이트 요청 (GamePanel로 위임)
     */
    public void requestMapUpdate() {
        if (gamePanel != null) {
            gamePanel.requestMapUpdate();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientGUI());
    }
}
