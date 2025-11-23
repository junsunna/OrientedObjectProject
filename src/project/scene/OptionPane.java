package project.scene;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

import project.sound.SoundPlayer;

public class OptionPane {
	private static final String dBasePath = "images/tile/dynamic/";
	private static final String bBasePath = "images/button/";
	private JLayeredPane layeredPane;
    private JLabel[] heartLabels;
    private JLabel[] coinLabels;
    protected JButton b_setting, b_continue, b_exit, b_sound, b_guide;
    private JFrame mainFrame;
    private SoundPlayer mainSound, buttonSound;
    private GamePanel gamePanel;
    private ImageIcon coinIcon, coinFilledIcon;
    
    public void setMainFrame(JFrame frame) {
        this.mainFrame = frame;
    }
    
	public OptionPane(SoundPlayer mainSound, GamePanel gamePanel) {
		this.mainSound = mainSound;
		this.gamePanel = gamePanel;
		
		layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);
        
        // 하트 라벨 생성
        heartLabels = new JLabel[3];
        for (int i = 0; i < heartLabels.length; i++) {
            heartLabels[i] = new JLabel(new ImageIcon(dBasePath + "23.png"));
            heartLabels[i].setBounds(10 + i * 50, 10, 40, 35);
            layeredPane.add(heartLabels[i], Integer.valueOf(2));
        }
        
        // 코인 아이콘 로드
        coinIcon = createTransparentIcon(dBasePath + "04.png", 0.3f);
        coinFilledIcon = new ImageIcon(dBasePath + "04.png");
        
        // 코인 라벨 생성 (하트 오른쪽에 배치)
        coinLabels = new JLabel[5];
        for (int i = 0; i < coinLabels.length; i++) {
            coinLabels[i] = new JLabel(coinIcon);
            coinLabels[i].setBounds(170 + i * 40, 8, 38, 38);
            layeredPane.add(coinLabels[i], Integer.valueOf(2));
        }
        
		buttonSound = new SoundPlayer();
		buttonSound.loadSound("audios/button.wav");
		
        JButton b_setting = new JButton(new ImageIcon(bBasePath + "setting.png"));
        b_setting.setBorderPainted(false);
        b_setting.setContentAreaFilled(false);
        b_setting.setBounds(970, 20, 80, 80);
        b_setting.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gamePanel.isMuted()) {
                    new Thread(() -> buttonSound.playSound()).start();
                }
                showSettingMenu();
            }
        });
        layeredPane.add(b_setting, Integer.valueOf(2));
	}
	
	/**
	 * 투명도 적용된 아이콘 생성
	 */
	private ImageIcon createTransparentIcon(String path, float alpha) {
	    ImageIcon originalIcon = new ImageIcon(path);
	    int width = originalIcon.getIconWidth();
	    int height = originalIcon.getIconHeight();
	    
	    BufferedImage transparentImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
	    Graphics2D g2d = transparentImage.createGraphics();
	    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
	    g2d.drawImage(originalIcon.getImage(), 0, 0, null);
	    g2d.dispose();
	    
	    return new ImageIcon(transparentImage);
	}
	
	private void showSettingMenu() {
	    JPanel darkBackground = new JPanel();
	    darkBackground.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
	    darkBackground.setBackground(new Color(0, 0, 0, 150));
	    darkBackground.setLayout(null);
	    
	    b_continue = new JButton(new ImageIcon(bBasePath + "continue.png"));
	    b_sound = new JButton(new ImageIcon(bBasePath + "sound.png"));
	    b_guide = new JButton(new ImageIcon(bBasePath + "guideline.png"));
	    b_exit = new JButton(new ImageIcon(bBasePath + "exit.png"));
	    
	    int centerX = layeredPane.getWidth() / 2 - 100;
	    int centerY = layeredPane.getHeight() / 2 - 120;

	    b_continue.setBounds(centerX, centerY - 60, 200, 50);
	    b_sound.setBounds(centerX, centerY, 200, 50);
	    b_guide.setBounds(centerX, centerY + 60, 200, 50);
	    b_exit.setBounds(centerX, centerY + 120, 200, 50);

	    b_continue.setBorderPainted(false);
	    b_continue.setContentAreaFilled(false);
	    b_sound.setBorderPainted(false);
	    b_sound.setContentAreaFilled(false);
	    b_guide.setBorderPainted(false);
	    b_guide.setContentAreaFilled(false);
	    b_exit.setBorderPainted(false);
	    b_exit.setContentAreaFilled(false);
	    
	    // Continue 버튼
	    b_continue.addActionListener(ev -> {
	        if (!gamePanel.isMuted()) {
	            new Thread(() -> buttonSound.playSound()).start();
	        }
	        layeredPane.remove(darkBackground);
	        if (mainFrame != null) {
	            mainFrame.requestFocusInWindow();
	        }
	        layeredPane.repaint();
	    });

	    // Exit 버튼
	    b_exit.addActionListener(ev -> {
	        if (!gamePanel.isMuted()) {
	            new Thread(() -> buttonSound.playSound()).start();
	        }
	        System.exit(0);
	    });

	    // Sound 버튼
	    b_sound.addActionListener(ev -> {
	        gamePanel.toggleMute();
	    });
	    
	    // Guide 버튼
	    b_guide.addActionListener(ev -> {
	        if (!gamePanel.isMuted()) {
	            new Thread(() -> buttonSound.playSound()).start();
	        }
	        showGuidePopup(darkBackground);
	    });

	    darkBackground.add(b_continue);
	    darkBackground.add(b_sound);
	    darkBackground.add(b_guide);
	    darkBackground.add(b_exit);

	    layeredPane.add(darkBackground, Integer.valueOf(3));
	    layeredPane.repaint();
	}
	
	private void showGuidePopup(JPanel settingPanel) {
	    JPanel guideBackground = new JPanel();
	    guideBackground.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
	    guideBackground.setBackground(new Color(0, 0, 0, 200));
	    guideBackground.setLayout(null);
	    
	    ImageIcon i_guide = new ImageIcon("images/button/guide.png");
	    JLabel guideLabel = new JLabel(i_guide);
	    int guideX = (layeredPane.getWidth() - i_guide.getIconWidth()) / 2;
	    int guideY = (layeredPane.getHeight() - i_guide.getIconHeight()) / 2;
	    guideLabel.setBounds(guideX, guideY, i_guide.getIconWidth(), i_guide.getIconHeight());
	    guideBackground.add(guideLabel);
	    
	    guideBackground.addMouseListener(new java.awt.event.MouseAdapter() {
	        @Override
	        public void mouseClicked(java.awt.event.MouseEvent e) {
	            if (!gamePanel.isMuted()) {
	                new Thread(() -> buttonSound.playSound()).start();
	            }
	            layeredPane.remove(guideBackground);
	            layeredPane.repaint();
	        }
	    });
	    
	    layeredPane.add(guideBackground, Integer.valueOf(4));
	    layeredPane.repaint();
	}
	
	public JLayeredPane getPane() {
		return layeredPane;
	}
	
    // 하트 이미지를 동적으로 변경하는 메서드 (빈 하트로)
    public void updateHeart(int index) {
        if (index >= 0 && index < heartLabels.length) {
            heartLabels[index].setIcon(new ImageIcon(dBasePath + "24.png"));
            layeredPane.repaint();
        }
    }
    
    // 하트 복구 메서드 (코인 5개 모았을 때)
    public void restoreHeart(int lifeCount) {
        if (lifeCount > 0 && lifeCount <= heartLabels.length) {
            heartLabels[lifeCount - 1].setIcon(new ImageIcon(dBasePath + "23.png"));
            layeredPane.repaint();
        }
    }
    
    // 하트 초기화 메서드
    public void resetHearts() {
        for (int i = 0; i < heartLabels.length; i++) {
            heartLabels[i].setIcon(new ImageIcon(dBasePath + "23.png"));
        }
        layeredPane.repaint();
    }
    
    // 코인 획득 시 UI 업데이트
    public void updateCoin(int coinCount) {
        if (coinCount > 0 && coinCount <= coinLabels.length) {
            coinLabels[coinCount - 1].setIcon(coinFilledIcon);
            layeredPane.repaint();
        }
    }
    
    // 코인 UI 초기화
    public void resetCoins() {
        for (int i = 0; i < coinLabels.length; i++) {
            coinLabels[i].setIcon(coinIcon);
        }
        layeredPane.repaint();
    }
}
