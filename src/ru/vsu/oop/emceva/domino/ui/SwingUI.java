package ru.vsu.oop.emceva.domino.ui;

import ru.vsu.oop.emceva.domino.config.GameConfig;
import ru.vsu.oop.emceva.domino.game.GameSession;
import ru.vsu.oop.emceva.domino.game.TurnResult;
import ru.vsu.oop.emceva.domino.logic.Move;
import ru.vsu.oop.emceva.domino.model.DominoTile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing-интерфейс игры домино.
 * Игрок выбирает костяшку и нажимает "Слева" или "Справа".
 */
public class SwingUI {

    /** Сессия игры (логика и состояние). */
    private final GameSession session;

    /** Конфигурация приложения. */
    private final GameConfig config;

    /** Главное окно. */
    private JFrame frame;

    /** Панель отображения поля. */
    private BoardPanel boardPanel;

    /** Панель руки игрока. */
    private JPanel handPanel;

    /** Строка статуса/подсказок. */
    private JLabel statusLabel;

    /** Индикатор времени. */
    private JLabel timeLabel;

    /** Индикатор количества костяшек у бота. */
    private JLabel botLabel;

    /** Индикатор количества костяшек в базаре. */
    private JLabel stockLabel;

    /** Выбранная костяшка (из руки). */
    private DominoTile selectedTile;

    /** Таймер для обновления времени и задержки хода бота. */
    private Timer uiTimer;

    /** Кнопки управления ходом. */
    private JButton leftBtn;
    private JButton rightBtn;
    private JButton drawBtn;
    private JButton passBtn;

    /**
     * Создаёт UI.
     *
     * @param session игровая сессия
     * @param config  конфигурация
     */
    public SwingUI(GameSession session, GameConfig config) {
        this.session = session;
        this.config = config;
        init();
    }

    /**
     * Показывает окно.
     */
    public void show() {
        frame.setVisible(true);
        // На старте партии может ходить бот (например, first=bot или случайный выбор).
        // В этом случае нужно сразу запустить ход бота, иначе интерфейс будет "стоять"
        // на пустом поле и пользователь не сможет сделать ход.

        String startMessage = session.isHumanTurn()
                ? "Ваш ход: выберите костяшку и сторону."
                : "Сейчас ход бота...";
        refreshAll(startMessage);
        startClock();

        if (!session.isFinished() && !session.isHumanTurn()) {
            scheduleBotStep();
        }
    }

    /**
     * Инициализирует компоненты окна.
     */
    private void init() {
        frame = new JFrame("Domino");
        frame.setSize(config.getUiWidth(), config.getUiHeight());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(8, 8));

        frame.add(buildTopPanel(), BorderLayout.NORTH);
        frame.add(buildCenterPanel(), BorderLayout.CENTER);
        frame.add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    /**
     * Верхняя панель: статус + время + инфо о боте.
     */
    private JComponent buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout());

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        top.add(statusLabel, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botLabel = new JLabel();
        stockLabel = new JLabel();
        timeLabel = new JLabel();
        right.add(botLabel);
        right.add(new JLabel(" | "));
        right.add(stockLabel);
        right.add(new JLabel(" | "));
        right.add(timeLabel);
        top.add(right, BorderLayout.EAST);

        return top;
    }

    /**
     * Центральная панель: поле (в скролле).
     */
    private JComponent buildCenterPanel() {
        boardPanel = new BoardPanel();
        JScrollPane scroll = new JScrollPane(boardPanel);
        scroll.setBorder(BorderFactory.createTitledBorder("Поле"));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /**
     * Нижняя панель: рука игрока + кнопки.
     */
    private JComponent buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout());

        handPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JScrollPane handScroll = new JScrollPane(handPanel);
        handScroll.setBorder(BorderFactory.createTitledBorder("Ваша рука"));
        handScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        handScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        bottom.add(handScroll, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        leftBtn = new JButton("Слева");
        rightBtn = new JButton("Справа");
        drawBtn = new JButton("Взять из базара");
        passBtn = new JButton("PASS");

        leftBtn.addActionListener(e -> doHumanMove(Move.Side.LEFT));
        rightBtn.addActionListener(e -> doHumanMove(Move.Side.RIGHT));
        drawBtn.addActionListener(e -> doDraw());
        passBtn.addActionListener(e -> doPass());

        controls.add(leftBtn);
        controls.add(rightBtn);
        controls.add(drawBtn);
        controls.add(passBtn);
        bottom.add(controls, BorderLayout.SOUTH);

        return bottom;
    }

    /**
     * Обрабатывает "Взять из базара".
     */
    private void doDraw() {
        if (session.isFinished()) {
            refreshAll(session.getResultMessage());
            return;
        }
        if (!session.isHumanTurn()) {
            refreshAll("Сейчас ход бота...");
            return;
        }

        TurnResult r = session.tryApplyHumanDraw();
        selectedTile = null;
        refreshAll(r.getMessage());

        if (!session.isFinished() && r.isSuccess()) {
            scheduleBotStep();
        } else if (session.isFinished()) {
            refreshAll(session.getResultMessage());
        }
    }

    /**
     * Применяет ход игрока: выбранная костяшка + сторона.
     *
     * @param side сторона поля
     */
    private void doHumanMove(Move.Side side) {
        if (session.isFinished()) {
            refreshAll(session.getResultMessage());
            return;
        }

        if (!session.isHumanTurn()) {
            refreshAll("Сейчас ход бота...");
            return;
        }

        if (selectedTile == null) {
            refreshAll("Сначала выберите костяшку.");
            return;
        }

        TurnResult r = session.tryApplyHumanMove(new Move(selectedTile, side));
        if (!r.isSuccess()) {
            refreshAll(r.getMessage());
            return;
        }

        selectedTile = null;
        refreshAll(r.getMessage());

        if (!session.isFinished()) {
            scheduleBotStep();
        } else {
            refreshAll(session.getResultMessage());
        }
    }

    /**
     * Обрабатывает PASS.
     */
    private void doPass() {
        if (session.isFinished()) {
            refreshAll(session.getResultMessage());
            return;
        }
        if (!session.isHumanTurn()) {
            refreshAll("Сейчас ход бота...");
            return;
        }

        TurnResult r = session.tryApplyHumanPass();
        selectedTile = null;
        refreshAll(r.getMessage());

        if (!session.isFinished()) {
            scheduleBotStep();
        } else {
            refreshAll(session.getResultMessage());
        }
    }

    /**
     * Планирует ход бота с небольшой задержкой (чтобы было видно, что происходит).
     */
    private void scheduleBotStep() {
        setControlsEnabled(false);

        Timer botTimer = new Timer(Math.max(0, config.getBotDelayMs()), (ActionEvent e) -> {
            ((Timer) e.getSource()).stop();
            TurnResult step = session.stepBot();
            refreshAll(step.getMessage());

            if (session.isFinished()) {
                refreshAll(session.getResultMessage());
                setControlsEnabled(false);
            } else {
                updateControlsState();
            }
        });
        botTimer.setRepeats(false);
        botTimer.start();
    }

    /**
     * Запускает таймер обновления времени.
     */
    private void startClock() {
        uiTimer = new Timer(1000, e -> {
            if (session.isFinished()) {
                ((Timer) e.getSource()).stop();
            }
            updateHeader();
            if (session.isFinished()) {
                refreshAll(session.getResultMessage());
                setControlsEnabled(false);
            }
        });
        uiTimer.start();
    }

    /**
     * Обновляет все видимые элементы интерфейса.
     *
     * @param message сообщение в статус
     */
    private void refreshAll(String message) {
        statusLabel.setText(message);
        updateHeader();
        rebuildHand();
        boardPanel.setTiles(session.getBoardTiles());
        boardPanel.revalidate();
        boardPanel.repaint();

        updateControlsState();
    }

    /**
     * Обновляет строку времени и информацию о боте.
     */
    private void updateHeader() {
        botLabel.setText("У бота: " + session.getBotTilesCount() + " шт.");
        stockLabel.setText("Базар: " + session.getStockSize());
        timeLabel.setText("Осталось: " + session.getRemainingSeconds() + "с");
    }

    /**
     * Пересобирает панель руки игрока.
     */
    private void rebuildHand() {
        handPanel.removeAll();
        List<DominoTile> hand = session.getHumanHand();
        for (DominoTile tile : hand) {
            TileToggleButton btn = new TileToggleButton(tile);
            btn.setSelected(tile.equals(selectedTile));
            btn.addActionListener(e -> {
                // Снимаем выделение у других кнопок вручную.
                selectedTile = tile;
                refreshAll("Выбрана " + tile + ". Теперь выберите сторону.");
            });
            handPanel.add(btn);
        }
        handPanel.revalidate();
        handPanel.repaint();
    }

    /**
     * Включает/выключает кнопки управления.
     *
     * @param enabled true — включить
     */
    private void setControlsEnabled(boolean enabled) {
        leftBtn.setEnabled(enabled);
        rightBtn.setEnabled(enabled);
        drawBtn.setEnabled(enabled);
        passBtn.setEnabled(enabled);
    }

    /**
     * Обновляет доступность кнопок в зависимости от состояния игры.
     */
    private void updateControlsState() {
        if (session.isFinished()) {
            setControlsEnabled(false);
            return;
        }

        // Пока ход бота — игрок не должен нажимать кнопки.
        if (!session.isHumanTurn()) {
            setControlsEnabled(false);
            return;
        }

        // Ход человека.
        leftBtn.setEnabled(true);
        rightBtn.setEnabled(true);
        drawBtn.setEnabled(session.canHumanDraw());
        passBtn.setEnabled(session.canHumanPass());
    }

    /**
     * Кнопка-костяшка.
     */
    private static class TileToggleButton extends JToggleButton {

        /** Отображаемая костяшка. */
        private final DominoTile tile;

        TileToggleButton(DominoTile tile) {
            this.tile = tile;
            setPreferredSize(new Dimension(62, 38));
            setFocusPainted(false);
            setToolTipText(tile.toString());
        }

        @Override
        /**
         * Рисует панель (поле или рука).
         * @param g графика
         */
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Рамка костяшки.
                g2.drawRoundRect(6, 6, w - 12, h - 12, 10, 10);
                // Разделитель.
                g2.drawLine(w / 2, 8, w / 2, h - 8);

                String left = String.valueOf(tile.getLeft());
                String right = String.valueOf(tile.getRight());

                Font f = getFont().deriveFont(Font.BOLD, 14f);
                g2.setFont(f);
                FontMetrics fm = g2.getFontMetrics();

                int lx = w / 4 - fm.stringWidth(left) / 2;
                int rx = 3 * w / 4 - fm.stringWidth(right) / 2;
                int y = h / 2 + fm.getAscent() / 2 - 2;

                g2.drawString(left, lx, y);
                g2.drawString(right, rx, y);
            } finally {
                g2.dispose();
            }
        }
    }

    /**
     * Панель поля: рисует цепочку костяшек.
     */
    private static class BoardPanel extends JPanel {

        /** Костяшки, лежащие на поле. */
        private List<DominoTile> tiles = new ArrayList<>();

        BoardPanel() {
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        }

        /**
         * Обновляет список костяшек.
         *
         * @param tiles костяшки на поле
         */
        public void setTiles(List<DominoTile> tiles) {
            this.tiles = tiles == null ? List.of() : new ArrayList<>(tiles);
        }

        @Override
        public Dimension getPreferredSize() {
            int tileW = 62;
            int gap = 8;
            int width = 24 + tiles.size() * (tileW + gap);
            return new Dimension(Math.max(400, width), 110);
        }

        @Override
        /**
         * Рисует панель (поле или рука).
         * @param g графика
         */
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int x = 10;
                int y = 25;
                int tileW = 62;
                int tileH = 38;
                int gap = 8;

                if (tiles.isEmpty()) {
                    g2.drawString("Поле пустое. Сделайте первый ход.", x, y + 20);
                    return;
                }

                for (DominoTile t : tiles) {
                    paintTile(g2, t, x, y, tileW, tileH);
                    x += tileW + gap;
                }
            } finally {
                g2.dispose();
            }
        }

        /**
         * Рисует одну костяшку.
         */
        private void paintTile(Graphics2D g2, DominoTile t, int x, int y, int w, int h) {
            g2.drawRoundRect(x, y, w, h, 10, 10);
            g2.drawLine(x + w / 2, y + 3, x + w / 2, y + h - 3);

            Font f = getFont().deriveFont(Font.BOLD, 14f);
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics();

            String left = String.valueOf(t.getLeft());
            String right = String.valueOf(t.getRight());

            int lx = x + w / 4 - fm.stringWidth(left) / 2;
            int rx = x + 3 * w / 4 - fm.stringWidth(right) / 2;
            int yy = y + h / 2 + fm.getAscent() / 2 - 2;

            g2.drawString(left, lx, yy);
            g2.drawString(right, rx, yy);
        }
    }
}