import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 30;

    static final int COLS = SCREEN_WIDTH / UNIT_SIZE;
    static final int ROWS = SCREEN_HEIGHT / UNIT_SIZE;

    static final int GAME_UNITS = COLS * ROWS;

    static final int INITIAL_DELAY = 100;
    static final int MIN_DELAY = 50;


    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];

    int bodyParts;
    int applesEaten;

    int appleX;
    int appleY;


    char direction;
    char nextDirection;

    boolean running;
    boolean paused;

    int highScore = 0;

    Timer timer;
    Random random;


    boolean canChangeDirection;


    final Color BACKGROUND = new Color(15, 15, 15);
    final Color GRID_COLOR = new Color(30, 30, 30);

    final Color HEAD_COLOR = new Color(80, 230, 80);
    final Color BODY_COLOR = new Color(40, 180, 50);

    final Color APPLE_COLOR = new Color(240, 50, 50);

    GamePanel() {

        random = new Random();

        setPreferredSize(
                new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT)
        );

        setBackground(BACKGROUND);

        setFocusable(true);

        addKeyListener(new MyKeyAdapter());

        startGame();
    }


    public void startGame() {

        bodyParts = 6;
        applesEaten = 0;

        direction = 'R';
        nextDirection = 'R';

        running = true;
        paused = false;

        canChangeDirection = true;

        // Reset snake position
        for (int i = 0; i < bodyParts; i++) {

            x[i] = (bodyParts - i - 1) * UNIT_SIZE;
            y[i] = 0;
        }

        newApple();

        if (timer != null) {
            timer.stop();
        }

        timer = new Timer(INITIAL_DELAY, this);

        timer.start();

        requestFocusInWindow();
    }

    @Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();


        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        draw(g2);

        g2.dispose();
    }

    public void draw(Graphics2D g) {

        drawGrid(g);

        if (running) {

            drawApple(g);

            drawSnake(g);

            drawScore(g);

            if (paused) {
                drawPauseScreen(g);
            }

        } else {

            drawSnake(g);

            gameOver(g);
        }
    }


    private void drawGrid(Graphics2D g) {

        g.setColor(GRID_COLOR);

        for (int i = 0; i <= SCREEN_WIDTH; i += UNIT_SIZE) {

            g.drawLine(
                    i,
                    0,
                    i,
                    SCREEN_HEIGHT
            );
        }

        for (int i = 0; i <= SCREEN_HEIGHT; i += UNIT_SIZE) {

            g.drawLine(
                    0,
                    i,
                    SCREEN_WIDTH,
                    i
            );
        }
    }



    private void drawApple(Graphics2D g) {

        // Shadow
        g.setColor(new Color(120, 0, 0));

        g.fillOval(
                appleX + 4,
                appleY + 5,
                UNIT_SIZE - 8,
                UNIT_SIZE - 8
        );


        g.setColor(APPLE_COLOR);

        g.fillOval(
                appleX + 2,
                appleY + 2,
                UNIT_SIZE - 6,
                UNIT_SIZE - 6
        );


        g.setColor(Color.WHITE);

        g.fillOval(
                appleX + 8,
                appleY + 7,
                5,
                5
        );


        g.setColor(new Color(100, 60, 20));

        g.fillRect(
                appleX + UNIT_SIZE / 2,
                appleY,
                3,
                7
        );
    }


    private void drawSnake(Graphics2D g) {

        for (int i = 0; i < bodyParts; i++) {

            if (i == 0) {


                g.setColor(HEAD_COLOR);

                g.fillRoundRect(
                        x[i],
                        y[i],
                        UNIT_SIZE - 2,
                        UNIT_SIZE - 2,
                        10,
                        10
                );

                drawEyes(g);

            } else {


                int greenValue =
                        Math.max(70, 190 - i * 3);

                g.setColor(
                        new Color(
                                30,
                                greenValue,
                                40
                        )
                );

                g.fillRoundRect(
                        x[i],
                        y[i],
                        UNIT_SIZE - 2,
                        UNIT_SIZE - 2,
                        8,
                        8
                );
            }
        }
    }



    private void drawEyes(Graphics2D g) {

        g.setColor(Color.BLACK);

        int eyeSize = 4;

        if (direction == 'R') {

            g.fillOval(
                    x[0] + 18,
                    y[0] + 6,
                    eyeSize,
                    eyeSize
            );

            g.fillOval(
                    x[0] + 18,
                    y[0] + 17,
                    eyeSize,
                    eyeSize
            );

        } else if (direction == 'L') {

            g.fillOval(
                    x[0] + 5,
                    y[0] + 6,
                    eyeSize,
                    eyeSize
            );

            g.fillOval(
                    x[0] + 5,
                    y[0] + 17,
                    eyeSize,
                    eyeSize
            );

        } else if (direction == 'U') {

            g.fillOval(
                    x[0] + 6,
                    y[0] + 5,
                    eyeSize,
                    eyeSize
            );

            g.fillOval(
                    x[0] + 17,
                    y[0] + 5,
                    eyeSize,
                    eyeSize
            );

        } else {

            g.fillOval(
                    x[0] + 6,
                    y[0] + 18,
                    eyeSize,
                    eyeSize
            );

            g.fillOval(
                    x[0] + 17,
                    y[0] + 18,
                    eyeSize,
                    eyeSize
            );
        }
    }



    private void drawScore(Graphics2D g) {

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        22
                )
        );

        String score =
                "Score: " + applesEaten;

        g.drawString(
                score,
                20,
                30
        );

        String best =
                "Best: " + highScore;

        FontMetrics metrics =
                g.getFontMetrics();

        g.drawString(
                best,
                SCREEN_WIDTH
                        - metrics.stringWidth(best)
                        - 20,
                30
        );
    }



    private void drawPauseScreen(Graphics2D g) {

        g.setColor(
                new Color(0, 0, 0, 150)
        );

        g.fillRect(
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
        );

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        50
                )
        );

        String text = "PAUSED";

        FontMetrics metrics =
                g.getFontMetrics();

        g.drawString(
                text,
                (SCREEN_WIDTH
                        - metrics.stringWidth(text))
                        / 2,
                SCREEN_HEIGHT / 2
        );

        g.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        18
                )
        );

        text = "Press P to continue";

        metrics = g.getFontMetrics();

        g.drawString(
                text,
                (SCREEN_WIDTH
                        - metrics.stringWidth(text))
                        / 2,
                SCREEN_HEIGHT / 2 + 40
        );
    }


    public void newApple() {

        boolean onSnake;

        do {

            onSnake = false;

            appleX =
                    random.nextInt(COLS)
                            * UNIT_SIZE;

            appleY =
                    random.nextInt(ROWS)
                            * UNIT_SIZE;

            // O(n)
            for (int i = 0; i < bodyParts; i++) {

                if (x[i] == appleX
                        && y[i] == appleY) {

                    onSnake = true;
                    break;
                }
            }

        } while (onSnake);
    }



    public void move() {


        direction = nextDirection;


        for (int i = bodyParts - 1; i > 0; i--) {

            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }


        switch (direction) {

            case 'U':
                y[0] -= UNIT_SIZE;
                break;

            case 'D':
                y[0] += UNIT_SIZE;
                break;

            case 'L':
                x[0] -= UNIT_SIZE;
                break;

            case 'R':
                x[0] += UNIT_SIZE;
                break;
        }


        canChangeDirection = true;
    }



    public void checkApple() {

        if (x[0] == appleX
                && y[0] == appleY) {

            bodyParts++;
            applesEaten++;

            if (applesEaten > highScore) {
                highScore = applesEaten;
            }

            newApple();

            increaseDifficulty();
        }
    }



    private void increaseDifficulty() {

        int newDelay =
                Math.max(
                        MIN_DELAY,
                        INITIAL_DELAY
                                - applesEaten * 2
                );

        timer.setDelay(newDelay);
    }


    public void checkCollisions() {



        if (x[0] < 0
                || x[0] >= SCREEN_WIDTH
                || y[0] < 0
                || y[0] >= SCREEN_HEIGHT) {

            gameOver();
            return;
        }


        for (int i = 1; i < bodyParts; i++) {

            if (x[0] == x[i]
                    && y[0] == y[i]) {

                gameOver();
                return;
            }
        }
    }



    private void gameOver() {

        running = false;

        if (timer != null) {
            timer.stop();
        }
    }



    public void gameOver(Graphics2D g) {


        g.setColor(
                new Color(0, 0, 0, 170)
        );

        g.fillRect(
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
        );


        g.setColor(Color.RED);

        g.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        55
                )
        );

        String text = "GAME OVER";

        FontMetrics metrics =
                g.getFontMetrics();

        g.drawString(
                text,
                (SCREEN_WIDTH
                        - metrics.stringWidth(text))
                        / 2,
                SCREEN_HEIGHT / 2 - 50
        );


        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28
                )
        );

        text =
                "Score: " + applesEaten;

        metrics =
                g.getFontMetrics();

        g.drawString(
                text,
                (SCREEN_WIDTH
                        - metrics.stringWidth(text))
                        / 2,
                SCREEN_HEIGHT / 2 + 5
        );


        g.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        20
                )
        );

        text =
                "Best: " + highScore;

        metrics =
                g.getFontMetrics();

        g.drawString(
                text,
                (SCREEN_WIDTH
                        - metrics.stringWidth(text))
                        / 2,
                SCREEN_HEIGHT / 2 + 40
        );


        g.setColor(Color.GRAY);

        text =
                "Press SPACE to restart";

        metrics =
                g.getFontMetrics();

        g.drawString(
                text,
                (SCREEN_WIDTH
                        - metrics.stringWidth(text))
                        / 2,
                SCREEN_HEIGHT / 2 + 100
        );
    }



    @Override
    public void actionPerformed(ActionEvent e) {

        if (running && !paused) {

            move();

            checkApple();

            checkCollisions();
        }

        repaint();
    }



    public class MyKeyAdapter extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {

            int key = e.getKeyCode();



            if (!running
                    && key == KeyEvent.VK_SPACE) {

                startGame();
                return;
            }



            if (running
                    && key == KeyEvent.VK_P) {

                paused = !paused;
                return;
            }



            if (!running
                    || paused
                    || !canChangeDirection) {

                return;
            }

            switch (key) {

                case KeyEvent.VK_LEFT:

                    if (direction != 'R') {

                        nextDirection = 'L';

                        canChangeDirection = false;
                    }

                    break;

                case KeyEvent.VK_RIGHT:

                    if (direction != 'L') {

                        nextDirection = 'R';

                        canChangeDirection = false;
                    }

                    break;

                case KeyEvent.VK_UP:

                    if (direction != 'D') {

                        nextDirection = 'U';

                        canChangeDirection = false;
                    }

                    break;

                case KeyEvent.VK_DOWN:

                    if (direction != 'U') {

                        nextDirection = 'D';

                        canChangeDirection = false;
                    }

                    break;
            }
        }
    }
}
