import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener {
    private static final int TILE_SIZE = 20;
    private static final int GRID_SIZE = 24;
    private static final int PANEL_SIZE = TILE_SIZE * GRID_SIZE;

    private final Deque<Point> snake = new ArrayDeque<>();
    private final Timer timer;
    private final Random random = new Random();

    private Point apple;
    private int dx;
    private int dy;
    private boolean running = true;
    private int score = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e.getKeyCode());
            }
        });

        initializeGame();
        timer = new Timer(120, this);
        timer.start();
    }

    private void initializeGame() {
        snake.clear();
        snake.add(new Point(5, 5));
        snake.add(new Point(4, 5));
        snake.add(new Point(3, 5));

        dx = 1;
        dy = 0;
        score = 0;
        running = true;
        spawnApple();
    }

    private void handleKeyPress(int keyCode) {
        if (!running) {
            if (keyCode == KeyEvent.VK_SPACE) {
                initializeGame();
                requestFocusInWindow();
            }
            return;
        }

        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                if (dy != 1) {
                    dx = 0;
                    dy = -1;
                }
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                if (dy != -1) {
                    dx = 0;
                    dy = 1;
                }
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                if (dx != 1) {
                    dx = -1;
                    dy = 0;
                }
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                if (dx != -1) {
                    dx = 1;
                    dy = 0;
                }
                break;
            default:
                break;
        }
    }

    private void spawnApple() {
        int x;
        int y;

        do {
            x = random.nextInt(GRID_SIZE);
            y = random.nextInt(GRID_SIZE);
        } while (snake.contains(new Point(x, y)));

        apple = new Point(x, y);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!running) {
            return;
        }

        Point head = snake.peekFirst();
        Point nextHead = new Point(head.x + dx, head.y + dy);

        if (nextHead.x < 0 || nextHead.x >= GRID_SIZE || nextHead.y < 0 || nextHead.y >= GRID_SIZE) {
            running = false;
            repaint();
            return;
        }

        if (snake.contains(nextHead)) {
            running = false;
            repaint();
            return;
        }

        snake.addFirst(nextHead);

        if (nextHead.equals(apple)) {
            score++;
            spawnApple();
        } else {
            snake.removeLast();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawGrid(g);
        drawApple(g);
        drawSnake(g);

        if (!running) {
            g.setColor(new Color(255, 255, 255, 200));
            g.fillRect(0, 0, getWidth(), getHeight());

            String gameOverText = "Game Over";
            String scoreText = "Score: " + score;
            String restartText = "Press Space";

            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.BOLD, 28));
            int gameOverWidth = g.getFontMetrics().stringWidth(gameOverText);
            g.drawString(gameOverText, (getWidth() - gameOverWidth) / 2, getHeight() / 2);

            g.setFont(new Font("SansSerif", Font.PLAIN, 18));
            int scoreX = (getWidth() - g.getFontMetrics().stringWidth(scoreText)) / 2;
            int scoreY = getHeight() / 2 + 36;
            g.drawString(scoreText, scoreX, scoreY);

            int restartX = (getWidth() - g.getFontMetrics().stringWidth(restartText)) / 2;
            int restartY = scoreY + 28;
            g.drawString(restartText, restartX, restartY);
        } else {
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.drawString("Score: " + score, 8, 18);
        }
    }

    private void drawGrid(Graphics g) {
        g.setColor(new Color(35, 35, 35));
        for (int i = 0; i <= GRID_SIZE; i++) {
            g.drawLine(i * TILE_SIZE, 0, i * TILE_SIZE, PANEL_SIZE);
            g.drawLine(0, i * TILE_SIZE, PANEL_SIZE, i * TILE_SIZE);
        }
    }

    private void drawSnake(Graphics g) {
        g.setColor(new Color(34, 197, 94));
        for (Point segment : snake) {
            g.fillRect(segment.x * TILE_SIZE + 1, segment.y * TILE_SIZE + 1, TILE_SIZE - 2, TILE_SIZE - 2);
        }
    }

    private void drawApple(Graphics g) {
        g.setColor(new Color(239, 68, 68));
        g.fillOval(apple.x * TILE_SIZE + 3, apple.y * TILE_SIZE + 3, TILE_SIZE - 6, TILE_SIZE - 6);
    }
}
