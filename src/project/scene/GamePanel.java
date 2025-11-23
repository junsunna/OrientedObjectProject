package project.scene;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import project.map.MainMap;
import project.player.Bear;
import project.player.Rabbit;
import project.sound.SoundPlayer;

public class GamePanel {
    private Bear bear;
    private Rabbit rabbit;
    private MainMap mainMap;
    private JPanel m_map;
    private OptionPane oPane;
    private SoundPlayer mainSound, buttonSound;
    private JFrame parentFrame;
    private KeyListener keyListener;
    private JPanel gameOverPanel;
    
    // 공유 생명 시스템
    private int sharedLife = 3;
    private boolean isGameOver = false;
    
    // 코인 시스템
    private int collectedCoins = 0;
    
    // 사운드 뮤트 상태
    private boolean isMuted = false;
    
    // 카메라 추적 대상 (true: Bear, false: Rabbit)
    private boolean followBear = true;

    public GamePanel(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        initSound();
        initComponents();
    }

    private void initSound() {
        mainSound = new SoundPlayer();
        mainSound.loadSound("audios/mainBGM.wav");
        buttonSound = new SoundPlayer();
        buttonSound.loadSound("audios/button.wav");
    }

    private void initComponents() {
        // 맵 초기화
        mainMap = new MainMap();
        m_map = mainMap.getMainMap();
        
        // 코인 콜백 설정
        mainMap.setCoinCallback(() -> onCoinCollected());

        // 옵션 패널 초기화
        oPane = new OptionPane(mainSound, this);
        oPane.setMainFrame(parentFrame);

        // 캐릭터 초기화
        rabbit = new Rabbit(mainMap, oPane, this);
        bear = new Bear(mainMap, oPane, this);
    }

    public void start() {
        // GlassPane 설정
        JComponent glassPane = (JComponent) parentFrame.getGlassPane();
        glassPane.setLayout(null);
        glassPane.setBounds(0, 0, 1100, 738);
        oPane.getPane().setBounds(0, 0, 1100, 738);
        glassPane.add(oPane.getPane());
        glassPane.setVisible(true);
        parentFrame.add(oPane.getPane());

        // 플레이어 설정
        bear.setPlayer(true);
        rabbit.setPlayer(true);

        // 캐릭터를 맵에 추가
        m_map.add(bear.getCharacter());
        m_map.add(rabbit.getCharacter());
        parentFrame.add(m_map);

        // 창 크기 조정
        parentFrame.setSize(1100, 738);
        parentFrame.revalidate();
        parentFrame.repaint();

        // BGM 재생
        if (!isMuted) {
            new Thread(() -> {
                mainSound.playSound();
                mainSound.loopSound();
            }).start();
        }

        // 키 핸들러 설정
        setupKeyHandler();
        parentFrame.requestFocusInWindow();
    }

    /**
     * 캐릭터 사망 시 호출 - 공유 생명 감소
     */
    public void onCharacterDeath() {
        if (isGameOver) return;
        
        sharedLife--;
        oPane.updateHeart(sharedLife);
        
        if (sharedLife <= 0) {
            isGameOver = true;
            // 생명이 0이 되면 둘 다 죽음 모션
            if (!bear.isDead) {
                bear.deadByPartner();
            }
            if (!rabbit.isDead) {
                rabbit.deadByPartner();
            }
            // 약간의 딜레이 후 게임오버 화면 표시
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {}
                showGameOver();
            }).start();
        }
    }
    
    /**
     * 코인 획득 시 호출
     */
    public void onCoinCollected() {
        collectedCoins++;
        oPane.updateCoin(collectedCoins);
        
        // 코인 5개 모으면 생명 추가
        if (collectedCoins >= 5) {
            collectedCoins = 0;
            oPane.resetCoins();
            
            if (sharedLife < 3) {
                sharedLife++;
                oPane.restoreHeart(sharedLife);
            }
        }
    }
    
    /**
     * 현재 남은 생명 반환
     */
    public int getSharedLife() {
        return sharedLife;
    }
    
    /**
     * 게임오버 여부 반환
     */
    public boolean isGameOver() {
        return isGameOver;
    }
    
    /**
     * 사운드 뮤트 토글
     */
    public void toggleMute() {
        isMuted = !isMuted;
        if (isMuted) {
            mainSound.stopSound();
            bear.setMuted(true);
            rabbit.setMuted(true);
            mainMap.setMuted(true);
        } else {
            new Thread(() -> {
                mainSound.playSound();
                mainSound.loopSound();
            }).start();
            bear.setMuted(false);
            rabbit.setMuted(false);
            mainMap.setMuted(false);
        }
    }
    
    /**
     * 뮤트 상태 반환
     */
    public boolean isMuted() {
        return isMuted;
    }
    
    /**
     * 카메라 추적 대상 전환
     */
    private void toggleCameraFocus() {
        followBear = !followBear;
        requestMapUpdate();
    }

    /**
     * 게임오버 화면 표시
     */
    private void showGameOver() {
        mainSound.stopSound();
        
        // 어두운 배경 패널
        gameOverPanel = new JPanel();
        gameOverPanel.setBounds(0, 0, 1100, 738);
        gameOverPanel.setBackground(new Color(0, 0, 0, 180));
        gameOverPanel.setLayout(null);

        // 게임오버 이미지
        ImageIcon i_gameover = new ImageIcon("images/gameover/gameover.png");
        JLabel gameoverLabel = new JLabel(i_gameover);
        int goX = (1100 - i_gameover.getIconWidth()) / 2;
        int goY = 150;
        gameoverLabel.setBounds(goX, goY, i_gameover.getIconWidth(), i_gameover.getIconHeight());
        gameOverPanel.add(gameoverLabel);

        // New Game 버튼
        ImageIcon i_newgame = new ImageIcon("images/gameover/newgame.png");
        JButton b_newgame = new JButton(i_newgame);
        int ngX = (1100 - i_newgame.getIconWidth()) / 2;
        int ngY = goY + i_gameover.getIconHeight() + 50;
        b_newgame.setBounds(ngX, ngY, i_newgame.getIconWidth(), i_newgame.getIconHeight());
        b_newgame.setBorderPainted(false);
        b_newgame.setContentAreaFilled(false);
        b_newgame.setFocusPainted(false);
        gameOverPanel.add(b_newgame);

        // Exit 버튼
        ImageIcon i_exit = new ImageIcon("images/gameover/exit.png");
        JButton b_exit = new JButton(i_exit);
        int exX = (1100 - i_exit.getIconWidth()) / 2;
        int exY = ngY + i_newgame.getIconHeight() + 20;
        b_exit.setBounds(exX, exY, i_exit.getIconWidth(), i_exit.getIconHeight());
        b_exit.setBorderPainted(false);
        b_exit.setContentAreaFilled(false);
        b_exit.setFocusPainted(false);
        gameOverPanel.add(b_exit);

        // New Game 버튼 리스너
        b_newgame.addActionListener(e -> {
            if (!isMuted) {
                new Thread(() -> buttonSound.playSound()).start();
            }
            restartGame();
        });

        // Exit 버튼 리스너
        b_exit.addActionListener(e -> {
            if (!isMuted) {
                new Thread(() -> buttonSound.playSound()).start();
            }
            goToMainMenu();
        });

        oPane.getPane().add(gameOverPanel, Integer.valueOf(10));
        oPane.getPane().repaint();
    }
    
    /**
     * 게임 재시작 - 완전 초기화 (새 게임)
     */
    private void restartGame() {
        // 게임오버 패널 제거
        oPane.getPane().remove(gameOverPanel);
        oPane.getPane().repaint();
        
        // 생명 초기화
        sharedLife = 3;
        isGameOver = false;
        
        // 코인 초기화
        collectedCoins = 0;
        
        // 카메라 초기화
        followBear = true;
        
        // UI 초기화
        oPane.resetHearts();
        oPane.resetCoins();
        
        // 맵 위치 초기화
        m_map.setLocation(0, 0);
        
        // 맵 타일 완전 초기화
        mainMap.resetMap();
        
        // 캐릭터 위치 초기화
        bear.resetPosition();
        rabbit.resetPosition();
        
        // BGM 재생
        if (!isMuted) {
            new Thread(() -> {
                mainSound.playSound();
                mainSound.loopSound();
            }).start();
        }
        
        parentFrame.requestFocusInWindow();
    }
    
    /**
     * 메인 메뉴로 돌아가기
     */
    private void goToMainMenu() {
        mainSound.stopSound();
        parentFrame.getContentPane().removeAll();
        parentFrame.getGlassPane().setVisible(false);
        parentFrame.dispose();
        new ClientGUI();
    }

    /**
     * 맵 업데이트 요청 처리 (Mediator 역할) - 카메라 추적 대상에 따라 변경
     */
    public void requestMapUpdate() {
        if (bear == null || rabbit == null) return;

        int targetX;
        if (followBear) {
            targetX = bear.getPosition().x;
        } else {
            targetX = rabbit.getPosition().x;
        }

        mainMap.updateCamera(targetX);
    }

    private void setupKeyHandler() {
        keyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (isGameOver) return;
                
                int keyCode = e.getKeyCode();
                
                // 카메라 전환 (Space 키)
                if (keyCode == KeyEvent.VK_SPACE) {
                    e.consume(); // 기본 Space 동작 방지
                    toggleCameraFocus();
                    return;
                }

                // Bear (WASD)
                if (!bear.isDead) {
                    bear.idle = false;
                    switch (keyCode) {
                        case KeyEvent.VK_A: bear.left(); break;
                        case KeyEvent.VK_D: bear.right(); break;
                        case KeyEvent.VK_W: bear.up(); break;
                        case KeyEvent.VK_F:
                            bear.active(10);
                            bear.active(-10);
                            bear.idle();
                            break;
                    }
                }

                // Rabbit (Arrows)
                if (!rabbit.isDead) {
                    rabbit.idle = false;
                    switch (keyCode) {
                        case KeyEvent.VK_LEFT: rabbit.left(); break;
                        case KeyEvent.VK_RIGHT: rabbit.right(); break;
                        case KeyEvent.VK_UP: rabbit.up(); break;
                        case KeyEvent.VK_SLASH:  // / 키
                            rabbit.active(90);
                            rabbit.active(-10);
                            break;
                        case KeyEvent.VK_DOWN: rabbit.push(); break;
                    }
                }
                m_map.repaint();
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (isGameOver) return;
                
                int keyCode = e.getKeyCode();
                
                // Space 키는 keyReleased에서도 consume
                if (keyCode == KeyEvent.VK_SPACE) {
                    e.consume();
                    return;
                }

                // Bear Stop
                bear.initIndex();
                if (keyCode == KeyEvent.VK_A) {
                    bear.left_released();
                    bear.idle();
                } else if (keyCode == KeyEvent.VK_D) {
                    bear.right_released();
                    bear.idle();
                }

                // Rabbit Stop
                rabbit.initIndex();
                if (keyCode == KeyEvent.VK_LEFT) {
                    rabbit.left_released();
                    rabbit.idle();
                } else if (keyCode == KeyEvent.VK_RIGHT) {
                    rabbit.right_released();
                    rabbit.idle();
                }
                m_map.repaint();
            }
        };
        parentFrame.addKeyListener(keyListener);
    }

    public JPanel getMapPanel() {
        return m_map;
    }
}