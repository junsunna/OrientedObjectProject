package project.scene;

import java.awt.Color;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import project.sound.SoundPlayer;

public class StartPanel extends JPanel {
    private JLabel backgroundLabel, back_cake;
    private JButton b_gameStart, b_sound, b_guideline;
    private ImageIcon i_startB, i_cake;
    private SoundPlayer startSound, buttonSound;
    private boolean soundToggle = true;

    public StartPanel() {
        setLayout(null);
        initSound();
        initUI();
        playStartBGM();
    }

    private void initSound() {
        startSound = new SoundPlayer();
        startSound.loadSound("audios/startBGM.wav");
        buttonSound = new SoundPlayer();
        buttonSound.loadSound("audios/button.wav");
    }

    private void initUI() {
        // 배경
        i_startB = new ImageIcon("images/background/b_start.png");
        backgroundLabel = new JLabel(i_startB);
        backgroundLabel.setBounds(0, 0, i_startB.getIconWidth(), i_startB.getIconHeight());
        backgroundLabel.setLayout(null);
        add(backgroundLabel);

        // 케이크 이미지
        i_cake = new ImageIcon("images/background/b_cake.png");
        back_cake = new JLabel(i_cake);
        back_cake.setBounds(20, 20, i_cake.getIconWidth(), i_cake.getIconHeight());
        backgroundLabel.add(back_cake);

        // 게임 시작 버튼
        ImageIcon i_play = new ImageIcon("images/button/playButton.png");
        b_gameStart = new JButton(i_play);
        b_gameStart.setBounds(260, 300, i_play.getIconWidth(), i_play.getIconHeight());
        b_gameStart.setBorderPainted(false);
        b_gameStart.setContentAreaFilled(false);
        backgroundLabel.add(b_gameStart);

        // 사운드 버튼
        ImageIcon i_sound = new ImageIcon("images/button/soundButton.png");
        b_sound = new JButton(i_sound);
        b_sound.setBounds(520, 20, i_play.getIconWidth(), 100);
        b_sound.setBorderPainted(false);
        b_sound.setContentAreaFilled(false);
        b_sound.setFocusPainted(false);
        backgroundLabel.add(b_sound);

        // 가이드라인 버튼
        ImageIcon i_guideline = new ImageIcon("images/button/guideline.png");
        b_guideline = new JButton(i_guideline);
        b_guideline.setBounds(260, 380, i_guideline.getIconWidth(), i_guideline.getIconHeight());
        b_guideline.setBorderPainted(false);
        b_guideline.setContentAreaFilled(false);
        b_guideline.setFocusPainted(false);
        backgroundLabel.add(b_guideline);

        // 가이드라인 버튼 리스너
        b_guideline.addActionListener(e -> {
            new Thread(() -> buttonSound.playSound()).start();
            showGuidePopup();
        });

        // 사운드 토글 버튼 리스너
        b_sound.addActionListener(e -> {
            new Thread(() -> buttonSound.playSound()).start();
            if (soundToggle) {
                startSound.stopSound();
            } else {
                new Thread(() -> {
                    startSound.playSound();
                    startSound.loopSound();
                }).start();
            }
            soundToggle = !soundToggle;
        });
    }

    private void showGuidePopup() {
        // 어두운 배경 패널
        JPanel darkBackground = new JPanel();
        darkBackground.setBounds(0, 0, getWidth(), getHeight());
        darkBackground.setBackground(new Color(0, 0, 0, 150));
        darkBackground.setLayout(null);

        // 가이드 이미지
        ImageIcon i_guide = new ImageIcon("images/button/guide.png");
        JLabel guideLabel = new JLabel(i_guide);
        int guideX = (getWidth() - i_guide.getIconWidth()) / 2;
        int guideY = (getHeight() - i_guide.getIconHeight()) / 2;
        guideLabel.setBounds(guideX, guideY, i_guide.getIconWidth(), i_guide.getIconHeight());
        darkBackground.add(guideLabel);

        // 클릭하면 닫기
        darkBackground.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new Thread(() -> buttonSound.playSound()).start();
                backgroundLabel.remove(darkBackground);
                backgroundLabel.repaint();
            }
        });

        backgroundLabel.add(darkBackground, 0);
        backgroundLabel.repaint();
    }

    private void playStartBGM() {
        new Thread(() -> {
            startSound.playSound();
            startSound.loopSound();
        }).start();
    }

    public void stopStartBGM() {
        startSound.stopSound();
    }

    public void setGameStartListener(ActionListener listener) {
        b_gameStart.addActionListener(e -> {
            new Thread(() -> buttonSound.playSound()).start();
            listener.actionPerformed(e);
        });
    }
}
