package wise;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class Game extends JPanel implements KeyListener, ActionListener {

    int WIDTH = 600, HEIGHT = 600;

    // Player
    int playerSize = 30;
    double playerX = 50, playerY = 50;
    double playerSpeed = 5;

    // Enemy
    class Enemy {
        double x, y;
        double speed;
        Enemy(double x, double y, double speed) {
            this.x = x;
            this.y = y;
            this.speed = speed;
        }
    }

    ArrayList<Enemy> enemies = new ArrayList<>();
    int enemySize = 30;

    // Movement flags
    boolean up, down, left, right;

    int score = 0;
    boolean gameOver = false;
    boolean gameStarted = false;

    Timer timer;
    Random rand = new Random();

    int lastEnemySpawnScore = 0; // Track last spawn milestone

    public Game() {
        JFrame frame = new JFrame("In & Out Game");
        frame.setSize(WIDTH, HEIGHT);
        frame.add(this);
        frame.addKeyListener(this);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        timer = new Timer(20, this); // ~50 FPS
        timer.start();
    }

    public void startGame() {
        playerX = WIDTH / 2 - playerSize / 2;
        playerY = HEIGHT / 2 - playerSize / 2;
        score = 0;
        lastEnemySpawnScore = 0;
        enemies.clear();

        // Initial enemies
        enemies.add(new Enemy(100, 100, 2));
        enemies.add(new Enemy(500, 100, 2));
        enemies.add(new Enemy(300, 400, 2));

        gameOver = false;
        gameStarted = true;
    }

    public void paint(Graphics g) {
        super.paint(g);

        // Background
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        if (!gameStarted) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 32));
            g.drawString("IN & OUT GAME", 140, 250);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press SPACE to Start", 180, 300);
            return;
        }

        // Player
        g.setColor(Color.BLUE);
        g.fillOval((int) playerX, (int) playerY, playerSize, playerSize);

        // Enemies
        g.setColor(Color.RED);
        for (Enemy e : enemies) {
            g.fillOval((int) e.x, (int) e.y, enemySize, enemySize);
        }

        // Score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.drawString("Score: " + score, 20, 30);

        // Game Over
        if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 32));
            g.drawString("GAME OVER", 180, 300);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press R to Restart", 180, 340);
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (gameStarted && !gameOver) {

            // Player movement
            if (up) playerY -= playerSpeed;
            if (down) playerY += playerSpeed;
            if (left) playerX -= playerSpeed;
            if (right) playerX += playerSpeed;

            // Boundary check
            if (playerX < 0) playerX = 0;
            if (playerY < 0) playerY = 0;
            if (playerX > WIDTH - playerSize) playerX = WIDTH - playerSize;
            if (playerY > HEIGHT - playerSize) playerY = HEIGHT - playerSize;

            // Move enemies towards player
            for (Enemy enemy : enemies) {
                double dx = playerX - enemy.x;
                double dy = playerY - enemy.y;
                double dist = Math.sqrt(dx * dx + dy * dy);
                if (dist != 0) {
                    enemy.x += (dx / dist) * enemy.speed;
                    enemy.y += (dy / dist) * enemy.speed;
                }

                // Collision detection
                if (playerX < enemy.x + enemySize &&
                    playerX + playerSize > enemy.x &&
                    playerY < enemy.y + enemySize &&
                    playerY + playerSize > enemy.y) {
                    gameOver = true;
                }
            }

            // Score increase
            score++;

            // Spawn new enemies every 200 points
            if (score - lastEnemySpawnScore >= 200) {
                lastEnemySpawnScore = score;

                // Increase enemy speed
                for (Enemy enemy : enemies) enemy.speed += 0.5;

                // Add new enemy at random position
                enemies.add(new Enemy(rand.nextInt(WIDTH - enemySize),
                                      rand.nextInt(HEIGHT - enemySize),
                                      2 + score / 2000.0));
            }
        }

        repaint();
    }

    // Key controls
    public void keyPressed(KeyEvent e) {
        if (!gameStarted && e.getKeyCode() == KeyEvent.VK_SPACE) startGame();
        if (gameOver && e.getKeyCode() == KeyEvent.VK_R) startGame();

        if (!gameOver && gameStarted) {
            up = e.getKeyCode() == KeyEvent.VK_UP;
            down = e.getKeyCode() == KeyEvent.VK_DOWN;
            left = e.getKeyCode() == KeyEvent.VK_LEFT;
            right = e.getKeyCode() == KeyEvent.VK_RIGHT;
        }
    }

    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP) up = false;
        if (e.getKeyCode() == KeyEvent.VK_DOWN) down = false;
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = false;
    }

    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        new Game();
    }
}