import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.Random;
import javax.swing.*;

public class AimTrainer {

  // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Aim Trainer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GamePanel gamePanel = new GamePanel();
            frame.add(gamePanel);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

class GamePanel extends JPanel {
    // different game states to handle game, start and end.
    private enum GameState {
        MENU,
        PLAYING,
        GAME_OVER
    }
    // variables
    private final int WIDTH = 900;
    private final int HEIGHT = 600;
    private final int TOP_BAR_HEIGHT = 85;
    private final int TARGET_SIZE = 80;
    private final int GAME_DURATION = 30;

    private int targetX;
    private int targetY;
    private int score;
    private int timeLeft;
    private int totalClicks;
    private int hits;

    private boolean showPointsAnimation;
    private boolean missedAnimation;
    private int animationX;
    private int animationY;
    private int animationPoints;
    private int animationFrame;

    private GameState gameState = GameState.MENU;

    private final Random random = new Random();
    private Timer gameTimer;
    private Timer animationTimer;

    private final Rectangle playButton = new Rectangle();
    private final Rectangle restartButton = new Rectangle();
    private final Rectangle menuButton = new Rectangle();

    private Point mousePoint = new Point(-1000, -1000);

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(12, 15, 22));
        setFocusable(true);
        // to handle mouse input
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePress(e.getX(), e.getY());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mousePoint = e.getPoint();
                repaint();
            }
        });
    }
    // checks if button was clicked
    private void handleMousePress(int mouseX, int mouseY) {
        if (gameState == GameState.MENU) {
            if (getPlayButton().contains(mouseX, mouseY)) {
                startNewGame();
            }
            return;
        }
        // 
        if (gameState == GameState.PLAYING) {
            totalClicks++;
            handleGameClick(mouseX, mouseY);
            repaint();
            return;
        }

        if (gameState == GameState.GAME_OVER) {
            if (getRestartButton().contains(mouseX, mouseY)) {
                startNewGame();
            } else if (getMenuButton().contains(mouseX, mouseY)) {
                returnToMenu();
            }
        }
    }

    private void startNewGame() {
        stopTimers();

        score = 0;
        timeLeft = GAME_DURATION;
        totalClicks = 0;
        hits = 0;

        showPointsAnimation = false;
        missedAnimation = false;
        animationFrame = 0;

        spawnTarget();
        gameState = GameState.PLAYING;

        gameTimer = new Timer(1000, e -> {
            timeLeft--;

            if (timeLeft <= 0) {
                timeLeft = 0;
                endGame();
            }

            repaint();
        });

        gameTimer.start();
        repaint();
    }

    private void endGame() {
        stopTimers();
        showPointsAnimation = false;
        missedAnimation = false;
        gameState = GameState.GAME_OVER;
        repaint();
    }

    private void returnToMenu() {
        stopTimers();
        showPointsAnimation = false;
        missedAnimation = false;
        gameState = GameState.MENU;
        repaint();
    }

    private void stopTimers() {
        if (gameTimer != null) {
            gameTimer.stop();
        }

        if (animationTimer != null) {
            animationTimer.stop();
        }
    }

    private void handleGameClick(int mouseX, int mouseY) {
        int centerX = targetX + TARGET_SIZE / 2;
        int centerY = targetY + TARGET_SIZE / 2;

        int dx = mouseX - centerX;
        int dy = mouseY - centerY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        double radius = TARGET_SIZE / 2.0;

        if (distance <= radius) {
            int points = calculatePoints(distance, radius);

            score += points;
            hits++;

            startPointsAnimation(mouseX, mouseY, points, false);
            spawnTarget();
        } else {
            score -= 10;

            if (score < 0) {
                score = 0;
            }

            startPointsAnimation(mouseX, mouseY, -10, true);
        }
    }

    private int calculatePoints(double distance, double radius) {
        double ringSize = radius / 5.0;

        if (distance <= ringSize) {
            return 100;
        } else if (distance <= ringSize * 2) {
            return 90;
        } else if (distance <= ringSize * 3) {
            return 80;
        } else if (distance <= ringSize * 4) {
            return 70;
        } else {
            return 60;
        }
    }

    private void startPointsAnimation(int x, int y, int points, boolean missed) {
        animationX = x;
        animationY = y;
        animationPoints = points;
        animationFrame = 0;
        showPointsAnimation = true;
        missedAnimation = missed;

        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        animationTimer = new Timer(20, e -> {
            animationFrame++;

            if (animationFrame > 30) {
                showPointsAnimation = false;
                animationTimer.stop();
            }

            repaint();
        });

        animationTimer.start();
    }

    private void spawnTarget() {
        int minY = TOP_BAR_HEIGHT + 30;
        int maxYRange = HEIGHT - minY - TARGET_SIZE - 30;

        targetX = 30 + random.nextInt(WIDTH - TARGET_SIZE - 60);
        targetY = minY + random.nextInt(Math.max(1, maxYRange));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        enableQuality(g2);

        drawBackground(g2);

        if (gameState == GameState.MENU) {
            drawMenuScreen(g2);
        } else if (gameState == GameState.PLAYING) {
            drawHud(g2);
            drawTarget(g2);

            if (showPointsAnimation) {
                drawPointsAnimation(g2);
            }
        } else if (gameState == GameState.GAME_OVER) {
            drawHud(g2);
            drawGameOverScreen(g2);
        }

        g2.dispose();
    }

    private void enableQuality(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private void drawBackground(Graphics2D g2) {
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(25, 30, 45),
                0, HEIGHT, new Color(10, 12, 18)
        );

        g2.setPaint(gradient);
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setColor(new Color(255, 255, 255, 12));

        for (int x = 0; x < WIDTH; x += 40) {
            g2.drawLine(x, 0, x, HEIGHT);
        }

        for (int y = 0; y < HEIGHT; y += 40) {
            g2.drawLine(0, y, WIDTH, y);
        }
    }

    private void drawMenuScreen(Graphics2D g2) {
        drawCenteredGlowTitle(g2, "AIM TRAINER", WIDTH / 2, 135);

        g2.setColor(new Color(220, 225, 235));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 22));
        drawCenteredString(g2, "Test your speed and accuracy", WIDTH / 2, 180);

        drawMenuCard(g2);

        Rectangle button = getPlayButton();
        boolean hovered = button.contains(mousePoint);

        drawButton(
                g2,
                button,
                "PLAY",
                hovered,
                new Color(52, 152, 219),
                new Color(110, 190, 245)
        );
    }

    private void drawMenuCard(Graphics2D g2) {
        int cardWidth = 520;
        int cardHeight = 190;
        int x = WIDTH / 2 - cardWidth / 2;
        int y = 220;

        g2.setColor(new Color(255, 255, 255, 22));
        g2.fillRoundRect(x + 6, y + 6, cardWidth, cardHeight, 28, 28);

        g2.setColor(new Color(20, 25, 38, 220));
        g2.fillRoundRect(x, y, cardWidth, cardHeight, 28, 28);

        g2.setColor(new Color(255, 255, 255, 35));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, cardWidth, cardHeight, 28, 28);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.drawString("How to Play", x + 25, y + 38);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2.setColor(new Color(220, 225, 235));
        g2.drawString("• Click the target as fast as you can", x + 28, y + 78);
        g2.drawString("• Centre hit = 100 points", x + 28, y + 108);
        g2.drawString("• Each outer ring is worth 10 less", x + 28, y + 138);
        g2.drawString("• Missing costs 10 points", x + 28, y + 168);
    }

    private void drawHud(Graphics2D g2) {
        int x = 20;
        int y = 18;
        int w = WIDTH - 40;
        int h = 52;

        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(x + 3, y + 3, w, h, 24, 24);

        g2.setColor(new Color(26, 31, 45, 220));
        g2.fillRoundRect(x, y, w, h, 24, 24);

        g2.setColor(new Color(255, 255, 255, 32));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x, y, w, h, 24, 24);

        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(new Color(160, 175, 200));
        g2.drawString("SCORE", 42, 39);
        g2.drawString("TIME LEFT", WIDTH - 170, 39);

        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        g2.setColor(Color.WHITE);
        g2.drawString(String.valueOf(score), 42, 60);
        g2.drawString(formatTime(timeLeft), WIDTH - 170, 60);
    }

    private void drawTarget(Graphics2D g2) {
        int centerX = targetX + TARGET_SIZE / 2;
        int centerY = targetY + TARGET_SIZE / 2;

        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(targetX + 5, targetY + 6, TARGET_SIZE, TARGET_SIZE);

        drawCenteredCircle(g2, centerX, centerY, 80, new Color(210, 35, 35));
        drawCenteredCircle(g2, centerX, centerY, 64, Color.WHITE);
        drawCenteredCircle(g2, centerX, centerY, 48, new Color(210, 35, 35));
        drawCenteredCircle(g2, centerX, centerY, 32, Color.WHITE);
        drawCenteredCircle(g2, centerX, centerY, 16, new Color(210, 35, 35));

        g2.setColor(new Color(255, 255, 255, 210));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(targetX, targetY, TARGET_SIZE, TARGET_SIZE);
    }

    private void drawCenteredCircle(Graphics2D g2, int centerX, int centerY, int size, Color color) {
        int x = centerX - size / 2;
        int y = centerY - size / 2;

        g2.setColor(color);
        g2.fillOval(x, y, size, size);
    }

    private void drawPointsAnimation(Graphics2D g2) {
        int rise = animationFrame * 2;
        float alpha = Math.max(0f, 1f - (animationFrame / 30f));

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        g2.setFont(new Font("SansSerif", Font.BOLD, 28));

        if (missedAnimation) {
            g2.setColor(new Color(255, 80, 80));
            g2.drawString(String.valueOf(animationPoints), animationX - 22, animationY - rise);
        } else {
            g2.setColor(new Color(255, 244, 140));
            g2.drawString("+" + animationPoints, animationX - 22, animationY - rise);
        }

        g2.setComposite(oldComposite);
    }

    private void drawGameOverScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        int cardWidth = 480;
        int cardHeight = 300;
        int x = WIDTH / 2 - cardWidth / 2;
        int y = HEIGHT / 2 - cardHeight / 2 + 20;

        g2.setColor(new Color(255, 255, 255, 25));
        g2.fillRoundRect(x + 7, y + 7, cardWidth, cardHeight, 32, 32);

        g2.setColor(new Color(18, 24, 36, 235));
        g2.fillRoundRect(x, y, cardWidth, cardHeight, 32, 32);

        g2.setColor(new Color(255, 255, 255, 35));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, cardWidth, cardHeight, 32, 32);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 42));
        drawCenteredString(g2, "Game Over", WIDTH / 2, y + 58);

        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        g2.setColor(new Color(235, 240, 250));
        drawCenteredString(g2, "Final Score: " + score, WIDTH / 2, y + 110);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        g2.setColor(new Color(200, 210, 225));
        drawCenteredString(g2, "Hits: " + hits, WIDTH / 2, y + 150);
        drawCenteredString(g2, "Accuracy: " + formatAccuracy(), WIDTH / 2, y + 180);

        Rectangle restart = getRestartButton();
        Rectangle menu = getMenuButton();

        drawButton(
                g2,
                restart,
                "PLAY AGAIN",
                restart.contains(mousePoint),
                new Color(46, 204, 113),
                new Color(115, 230, 160)
        );

        drawButton(
                g2,
                menu,
                "MAIN MENU",
                menu.contains(mousePoint),
                new Color(52, 152, 219),
                new Color(110, 190, 245)
        );
    }

    private void drawButton(Graphics2D g2, Rectangle rect, String text, boolean hovered, Color baseColor, Color borderColor) {
        Color fillColor = hovered ? brighten(baseColor, 25) : baseColor;

        g2.setColor(new Color(0, 0, 0, 65));
        g2.fillRoundRect(rect.x + 4, rect.y + 4, rect.width, rect.height, 22, 22);

        g2.setColor(fillColor);
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 22, 22);

        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 22, 22);

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(Color.WHITE);

        FontMetrics fm = g2.getFontMetrics();
        int textX = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int textY = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();

        g2.drawString(text, textX, textY);
    }

    private Rectangle getPlayButton() {
        playButton.setBounds(WIDTH / 2 - 110, 445, 220, 58);
        return playButton;
    }

    private Rectangle getRestartButton() {
        restartButton.setBounds(WIDTH / 2 - 170, 410, 160, 52);
        return restartButton;
    }

    private Rectangle getMenuButton() {
        menuButton.setBounds(WIDTH / 2 + 10, 410, 160, 52);
        return menuButton;
    }

    private void drawCenteredGlowTitle(Graphics2D g2, String text, int centerX, int y) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 50));

        g2.setColor(new Color(52, 152, 219, 80));
        drawCenteredString(g2, text, centerX + 2, y + 2);

        g2.setColor(Color.WHITE);
        drawCenteredString(g2, text, centerX, y);
    }

    private void drawCenteredString(Graphics2D g2, String text, int centerX, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int x = centerX - fm.stringWidth(text) / 2;
        g2.drawString(text, x, y);
    }

    private Color brighten(Color color, int amount) {
        int r = Math.min(255, color.getRed() + amount);
        int g = Math.min(255, color.getGreen() + amount);
        int b = Math.min(255, color.getBlue() + amount);

        return new Color(r, g, b);
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int leftoverSeconds = seconds % 60;

        return String.format("%02d:%02d", minutes, leftoverSeconds);
    }

    private String formatAccuracy() {
        if (totalClicks == 0) {
            return "0.0%";
        }

        double accuracy = (hits * 100.0) / totalClicks;
        return String.format("%.1f%%", accuracy);
    }
}