package ru.vsu.oop.emceva.domino.game;

import ru.vsu.oop.emceva.domino.config.GameConfig;
import ru.vsu.oop.emceva.domino.logic.DominoSetGenerator;
import ru.vsu.oop.emceva.domino.logic.Move;
import ru.vsu.oop.emceva.domino.logic.MoveValidator;
import ru.vsu.oop.emceva.domino.model.Board;
import ru.vsu.oop.emceva.domino.model.DominoTile;
import ru.vsu.oop.emceva.domino.model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Игровая сессия домино.
 *
 * Хранит состояние партии и содержит методы,
 * которые применяют ходы игроков, проверяют правила, фиксируют окончание игры
 * и следят за таймером.
 */
public class GameSession {

    /** Генератор случайных чисел (для перемешивания и выбора первого игрока). */
    private final Random random = new Random();

    /** Валидатор хода по правилам домино. */
    private final MoveValidator moveValidator = new MoveValidator();

    /** Игровое поле (цепочка костяшек). */
    private final Board board = new Board();

    /**
     * Базар (оставшиеся костяшки из полного набора домино).
     *
     * Полный набор домино для значений 0..6 содержит 28 костяшек.
     * В игре 1v1 раздаётся по 7 костяшек, а оставшиеся 14 лежат в базаре.
     * Если игрок не может сделать ход, он берёт костяшку из базара (если он не пуст).
     * Когда базар пуст и оба игрока подряд пропускают ход, объявляется ничья.
     */
    private List<DominoTile> stock = new ArrayList<>();

    /** Игрок-человек (в интерактивном режиме). */
    private Player human;

    /** Игрок-бот (в интерактивном режиме). */
    private Player bot;

    /** Первый бот (в режиме наблюдателя). */
    private Player botA;

    /** Второй бот (в режиме наблюдателя). */
    private Player botB;

    /** Таймер партии. */
    private GameTimer timer;

    /** Признак, что идёт партия бот против бота (наблюдатель). */
    private boolean observerMode;

    /** Чей сейчас ход (true — ход человека / botA, false — ход бота / botB). */
    private boolean firstSideTurn;

    /** Сколько подряд было пропусков хода (для определения блокировки). */
    private int passStreak;

    /** Признак окончания игры. */
    private boolean finished;

    /** Итог партии (корректен только когда {@link #isFinished()} возвращает true). */
    private GameResult result;

    /** Текстовое объяснение результата (для UI/консоли). */
    private String resultMessage;

    /**
     * Инициализирует интерактивную партию: человек против бота.
     *
     * @param human       игрок-человек
     * @param bot         игрок-бот
     * @param config      конфигурация
     * @param startPlayer кто ходит первым
     */
    public void initInteractive(Player human, Player bot, GameConfig config, StartPlayer startPlayer) {
        this.human = human;
        this.bot = bot;
        this.observerMode = false;
        initCommon(config);

        firstSideTurn = chooseFirstTurn(startPlayer, true);
    }

    /**
     * Инициализирует партию наблюдателя: бот против бота.
     *
     * @param botA   первый бот
     * @param botB   второй бот
     * @param config конфигурация
     */
    public void initObserver(Player botA, Player botB, GameConfig config) {
        this.botA = botA;
        this.botB = botB;
        this.observerMode = true;
        initCommon(config);

        firstSideTurn = random.nextBoolean();
    }

    /**
     * Общая инициализация: раздача костяшек и запуск таймера.
     *
     * @param config конфигурация
     */
    private void initCommon(GameConfig config) {
        DominoSetGenerator generator = new DominoSetGenerator();
        List<DominoTile> set = generator.generateSet(config.getMaxDominoValue());
        Collections.shuffle(set, random);

        // Сохраняем полный набор как "базар" и будем уменьшать его при раздаче/доборе.
        stock = set;

        // Раздача.
        int perPlayer = config.getTilesPerPlayer();
        if (!observerMode) {
            deal(human, stock, perPlayer);
            deal(bot, stock, perPlayer);
        } else {
            deal(botA, stock, perPlayer);
            deal(botB, stock, perPlayer);
        }

        timer = new GameTimer(config.getMaxTimeSeconds());
        timer.start();

        passStreak = 0;
        finished = false;
        result = null;
        resultMessage = "";
    }

    /**
     * Раздаёт указанное количество костяшек игроку.
     *
     * @param player игрок
     * @param stock  общий набор (после раздачи уменьшается)
     * @param count  сколько костяшек выдать
     */
    private void deal(Player player, List<DominoTile> stock, int count) {
        for (int i = 0; i < count && !stock.isEmpty(); i++) {
            player.addTile(stock.remove(0));
        }
    }

    /**
     * Проверяет, есть ли у игрока хотя бы один допустимый ход.
     *
     * @param player игрок
     * @return true, если существует костяшка, которую можно поставить слева или справа
     */
    private boolean hasAnyValidMove(Player player) {
        if (player == null) {
            return false;
        }
        if (player.getHand().isEmpty()) {
            return false;
        }
        if (board.isEmpty()) {
            // На пустое поле можно положить любую костяшку.
            return true;
        }
        for (DominoTile tile : player.getHand()) {
            if (board.canPlaceLeft(tile) || board.canPlaceRight(tile)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Берёт одну костяшку из базара и добавляет в руку игрока.
     *
     * @param player игрок
     * @return взятая костяшка или null, если базар пуст
     */
    private DominoTile drawFromStock(Player player) {
        if (stock == null || stock.isEmpty()) {
            return null;
        }
        DominoTile tile = stock.remove(0);
        player.addTile(tile);
        return tile;
    }

    /**
     * Выбирает, кто делает первый ход.
     *
     * @param startPlayer аргумент запуска
     * @param playerIsFirstSide true, если первая сторона — игрок-человек
     * @return true, если первый ход делает первая сторона
     */
    private boolean chooseFirstTurn(StartPlayer startPlayer, boolean playerIsFirstSide) {
        return switch (startPlayer) {
            case PLAYER -> playerIsFirstSide;
            case BOT -> !playerIsFirstSide;
            case RANDOM -> random.nextBoolean();
        };
    }

    /**
     * Возвращает поле.
     *
     * @return игровое поле
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Возвращает список костяшек на поле (копия).
     *
     * @return список костяшек
     */
    public List<DominoTile> getBoardTiles() {
        return board.getTiles();
    }

    /**
     * Возвращает руку человека.
     *
     * @return список костяшек человека
     */
    public List<DominoTile> getHumanHand() {
        return human == null ? List.of() : new ArrayList<>(human.getHand());
    }

    /**
     * Возвращает количество костяшек бота (в интерактивном режиме).
     *
     * @return количество костяшек
     */
    public int getBotTilesCount() {
        return bot == null ? 0 : bot.getHand().size();
    }

    /**
     * Возвращает количество костяшек в базаре.
     *
     * @return количество оставшихся костяшек
     */
    public int getStockSize() {
        return stock == null ? 0 : stock.size();
    }

    /**
     * Возвращает, сколько осталось времени (секунд).
     *
     * @return оставшееся время (сек)
     */
    public long getRemainingSeconds() {
        if (timer == null) {
            return 0;
        }
        return timer.getRemainingMs() / 1000;
    }

    /**
     * Возвращает, завершена ли партия.
     *
     * @return true, если игра окончена
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Возвращает результат партии.
     *
     * @return результат
     */
    public GameResult getResult() {
        return result;
    }

    /**
     * Возвращает текстовое сообщение о результате.
     *
     * @return сообщение
     */
    public String getResultMessage() {
        return resultMessage;
    }

    /**
     * Проверяет, ход ли человека (в интерактивном режиме).
     *
     * @return true, если ход человека
     */
    public boolean isHumanTurn() {
        if (observerMode) {
            return false;
        }
        return firstSideTurn;
    }

    /**
     * Пытается применить ход человека.
     *
     * @param move ход (null означает PASS)
     * @return результат применения хода
     */
    public TurnResult tryApplyHumanMove(Move move) {
        if (observerMode) {
            return TurnResult.fail("Сейчас режим наблюдателя.");
        }
        if (finished) {
            return TurnResult.fail("Игра уже завершена.");
        }
        if (!firstSideTurn) {
            return TurnResult.fail("Сейчас ход бота.");
        }

        TurnResult r = applyMoveInternal(human, move);
        if (r.isSuccess()) {
            firstSideTurn = false;
            checkEndConditions();
        }
        return r;
    }

    /**
     * Выполняет действие "Взять из базара" для человека.
     *
     * Действие разрешено только когда у человека нет допустимых ходов.
     * Если в базаре остались костяшки, игрок берёт одну костяшку и ход заканчивается.
     * Если базар пуст, действие запрещено.
     *
     * @return результат действия
     */
    public TurnResult tryApplyHumanDraw() {
        if (observerMode) {
            return TurnResult.fail("Сейчас режим наблюдателя.");
        }
        if (finished) {
            return TurnResult.fail("Игра уже завершена.");
        }
        if (!firstSideTurn) {
            return TurnResult.fail("Сейчас ход бота.");
        }

        if (hasAnyValidMove(human)) {
            return TurnResult.fail("Нельзя брать из базара: у вас есть допустимый ход.");
        }

        DominoTile drawn = drawFromStock(human);
        if (drawn == null) {
            return TurnResult.fail("Базар пуст.");
        }

        passStreak = 0;
        firstSideTurn = false;
        checkEndConditions();
        return TurnResult.ok(human.getName() + " берёт из базара " + drawn);
    }

    /**
     * Выполняет действие PASS для человека.
     *
     * PASS разрешён только если у человека нет допустимых ходов и базар пуст.
     * Если базар не пуст, вместо PASS нужно брать костяшку из базара.
     *
     * @return результат действия
     */
    public TurnResult tryApplyHumanPass() {
        if (observerMode) {
            return TurnResult.fail("Сейчас режим наблюдателя.");
        }
        if (finished) {
            return TurnResult.fail("Игра уже завершена.");
        }
        if (!firstSideTurn) {
            return TurnResult.fail("Сейчас ход бота.");
        }

        if (hasAnyValidMove(human)) {
            return TurnResult.fail("PASS нельзя: у вас есть допустимый ход.");
        }

        if (stock != null && !stock.isEmpty()) {
            return TurnResult.fail("PASS нельзя: базар не пуст. Нажмите 'Взять из базара'.");
        }

        passStreak++;
        firstSideTurn = false;
        checkEndConditions();
        return TurnResult.ok(human.getName() + " пропускает ход (PASS)");
    }

    /**
     * Проверяет, можно ли человеку взять костяшку из базара.
     *
     * @return true, если сейчас ход человека, у него нет допустимых ходов и базар не пуст
     */
    public boolean canHumanDraw() {
        return !observerMode
                && !finished
                && firstSideTurn
                && !hasAnyValidMove(human)
                && stock != null
                && !stock.isEmpty();
    }

    /**
     * Проверяет, можно ли человеку нажать PASS.
     *
     * @return true, если сейчас ход человека, у него нет допустимых ходов и базар пуст
     */
    public boolean canHumanPass() {
        return !observerMode
                && !finished
                && firstSideTurn
                && !hasAnyValidMove(human)
                && (stock == null || stock.isEmpty());
    }

    /**
     * Делает ход бота в интерактивном режиме.
     *
     * @return результат хода
     */
    public TurnResult stepBot() {
        if (observerMode) {
            return TurnResult.fail("Сейчас режим наблюдателя.");
        }
        if (finished) {
            return TurnResult.fail("Игра уже завершена.");
        }
        if (firstSideTurn) {
            return TurnResult.fail("Сейчас ход игрока.");
        }

        Move move = bot.makeMove(board);
        TurnResult r = applyMoveInternal(bot, move);
        if (r.isSuccess()) {
            firstSideTurn = true;
            checkEndConditions();
        }
        return r;
    }

    /**
     * Делает один шаг партии в режиме наблюдателя.
     *
     * @return результат шага
     */
    public TurnResult stepObserver() {
        if (!observerMode) {
            return TurnResult.fail("Сейчас интерактивный режим.");
        }
        if (finished) {
            return TurnResult.fail("Игра уже завершена.");
        }

        Player current = firstSideTurn ? botA : botB;
        Move move = current.makeMove(board);
        TurnResult r = applyMoveInternal(current, move);
        if (r.isSuccess()) {
            firstSideTurn = !firstSideTurn;
            checkEndConditions();
        }
        return r;
    }

    /**
     * Применяет ход к состоянию.
     *
     * @param player игрок
     * @param move   ход (null означает PASS)
     * @return результат выполнения
     */
    private TurnResult applyMoveInternal(Player player, Move move) {
        if (timer != null && timer.isTimeOver()) {
            finish(GameResult.DRAW, "Время вышло. Ничья.");
            return TurnResult.fail("Время вышло.");
        }

        if (move == null) {
            // По правилам: PASS разрешён только если нет ни одного допустимого хода.
            if (hasAnyValidMove(player)) {
                return TurnResult.fail("PASS нельзя: у игрока есть допустимый ход.");
            }

            // Если ходов нет — берём из базара (если он не пуст).
            DominoTile drawn = drawFromStock(player);
            if (drawn != null) {
                passStreak = 0;
                return TurnResult.ok(player.getName() + " берёт из базара " + drawn);
            }

            // Базар пуст — фиксируем PASS.
            passStreak++;
            return TurnResult.ok(player.getName() + " пропускает ход (PASS)");
        }

        if (!player.getHand().contains(move.getTile())) {
            return TurnResult.fail("Костяшка не принадлежит игроку.");
        }

        boolean valid = moveValidator.isValidMove(board, move);
        if (!valid) {
            return TurnResult.fail("Неверный ход по правилам.");
        }

        try {
            if (move.getSide() == Move.Side.LEFT) {
                board.placeLeft(move.getTile());
            } else {
                board.placeRight(move.getTile());
            }
            player.removeTile(move.getTile());
            passStreak = 0;
            return TurnResult.ok(player.getName() + " кладёт " + move.getTile() + " " + move.getSide());

        } catch (Exception e) {
            // Важное требование: при ошибке игра не должна падать.
            return TurnResult.fail("Ошибка применения хода: " + e.getMessage());
        }
    }

    /**
     * Проверяет условия завершения игры (победа/поражение/ничья).
     */
    private void checkEndConditions() {
        if (finished) {
            return;
        }

        if (timer != null && timer.isTimeOver()) {
            finish(GameResult.DRAW, "Время вышло. Ничья.");
            return;
        }

        if (!observerMode) {
            if (human.hasNoTiles()) {
                finish(GameResult.WIN, "Вы выложили все костяшки. Победа!");
                return;
            }
            if (bot.hasNoTiles()) {
                finish(GameResult.LOSE, "Бот выложил все костяшки. Поражение.");
                return;
            }
        } else {
            if (botA.hasNoTiles() || botB.hasNoTiles()) {
                finish(GameResult.DRAW, "Один из ботов закончил костяшки. Партия завершена.");
                return;
            }
        }

        // Блокировка возможна только если базар пуст и оба подряд не могут ходить.
        if ((stock == null || stock.isEmpty()) && passStreak >= 2) {
            finish(GameResult.DRAW, "Оба игрока не могут ходить. Ничья.");
        }
    }

    /**
     * Завершает игру и фиксирует результат.
     *
     * @param result  результат
     * @param message сообщение
     */
    private void finish(GameResult result, String message) {
        this.finished = true;
        this.result = result;
        this.resultMessage = message;
    }
}
