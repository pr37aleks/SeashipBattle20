package tests;

import com.codeborne.selenide.WebDriverRunner;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import config.TestConfig;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import pages.*;
import java.io.*;
import java.nio.file.*;
import static org.assertj.core.api.Assertions.*;

@Epic("Морской бой 2.0")
@Feature("Игровой процесс")
public class SeaBattleTests extends TestConfig {

    private LoginPage loginPage1;
    private LoginPage loginPage2;
    private LobbyPage lobbyPage1;
    private LobbyPage lobbyPage2;
    private JoinGamePage joinGamePage;
    private GamePage gamePage1;
    private GamePage gamePage2;

    private ChromeDriver driver1;
    private ChromeDriver driver2;

    private static final String PLAYER1 = "PavelPirato";
    private static final String PLAYER2 = "PavelPirato2";
    private static final String PASSWORD = "123";
    private static final String SHIP_PLACEMENT_PATH = "src/test/resources/ship-placement-template.json";

    private int[][] player1FieldMatrix;

    @BeforeEach
    void setUpTest() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.addArguments("--charset=UTF-8");

        driver1 = new ChromeDriver(options);
        driver2 = new ChromeDriver(options);

        loginPage1 = new LoginPage();
        loginPage2 = new LoginPage();

        loadShipPlacementTemplate();
    }

    @AfterEach
    void tearDownTest() {
        if (driver1 != null) {
            driver1.quit();
        }
        if (driver2 != null) {
            driver2.quit();
        }
    }

    private void loadShipPlacementTemplate() {
        try {
            String content = new String(Files.readAllBytes(Paths.get(SHIP_PLACEMENT_PATH)));
            JsonObject json = JsonParser.parseString(content).getAsJsonObject();
            JsonObject field5x5 = json.getAsJsonObject("5x5");
            String matrixStr = field5x5.get("fieldMatrix").toString();
            Gson gson = new Gson();
            player1FieldMatrix = gson.fromJson(matrixStr, int[][].class);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить шаблон расстановки кораблей", e);
        }
    }

    // ==================== TC-12: Досрочный выход игрока ====================

    @Test
    @DisplayName("TC-12: Досрочный выход одного игрока приводит к победе соперника")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка автоматического завершения игры при выходе одного из участников")
    public void testPlayerLeave_OpponentWins() throws InterruptedException {
        Allure.getLifecycle().updateTestCase(testCase ->
                testCase.setName("TC-12: Досрочный выход игрока -> победа соперника"));

        // Шаг 1: Игрок 1 авторизуется и создаёт игру
        String gameId = player1CreatesGame(true);

        // Шаг 2: Игрок 2 авторизуется, видит игру в списке и присоединяется
        player2JoinsGame(gameId);

        // Шаг 3: Проверяем, что игра началась у обоих игроков
        verifyGameStarted();

        // Шаг 4: Игрок 2 выходит из игры (досрочно)
        player2LeavesGame();

        // Шаг 5: Игрок 1 видит победу
        player1VerifiesVictoryAfterOpponentLeave();

        // Шаг 6: Возвращаемся в лобби и проверяем, что игры нет в списке
        lobbyPage1 = gamePage1.leaveGameGracefully();
        lobbyPage1.verifyGameNotInList(gameId);

        Allure.addAttachment("Результат теста",
                "Игрок " + PLAYER1 + " одержал победу после выхода игрока " + PLAYER2);
    }

    @Step("Игрок 1 создаёт игру")
    private String player1CreatesGame(Boolean autoPlaceShips) throws InterruptedException {
        Allure.addAttachment("Расстановка кораблей игрока 1",
                new Gson().toJson(player1FieldMatrix)); // Подготовим шаблон для расстановки кораблей вручную

        WebDriverRunner.setWebDriver(driver1);

        // Авторизация игрока 1
        lobbyPage1 = loginPage1.open()
                .login(PLAYER1, PASSWORD);

        lobbyPage1.waitForField();

        if (autoPlaceShips) {
            // Выбор поля "Неизведанные глубины", "Прибрежные воды" - не работает авто-расстановка кораблей
            lobbyPage1.selectGameConfig("Неизведанные глубины")
                    .autoPlaceShips();
        } else {
            lobbyPage1.selectGameConfig("Прибрежные воды");

            // соберем координаты вертикальных и горизонтальных кораблей
            int[][][] ships = lobbyPage1.findShipsCoordinates(player1FieldMatrix);

            // Расставим корабли на поле
            for (int[][] ship : ships) {
                lobbyPage1.placeShip(ship, driver1);
            }
        }

        lobbyPage1.waitForCreateButtonEnabled();

        // Создание игры
        String gameId = lobbyPage1.createGame();
        System.out.println("player1CreatesGame found gameId=" + gameId);
        assertThat(gameId).isNotEmpty();

        Allure.addAttachment("ID созданной игры", gameId);

        return gameId;
    }

    @Step("Игрок 2 присоединяется к игре {gameId}")
    private void player2JoinsGame(String gameId) throws InterruptedException {
        WebDriverRunner.setWebDriver(driver2);

        // Авторизация игрока 2
        lobbyPage2 = loginPage2.open()
                .login(PLAYER2, PASSWORD);

        // Ожидаем появления игры в списке
        Thread.sleep(2000);

        // Проверяем, что игра отображается в списке
        lobbyPage2.verifyGameExistsInList(gameId);
        lobbyPage2.verifyGameHasJoinButton(gameId);

        Allure.addAttachment("Действие", "Игрок " + PLAYER2 + " нашёл игру " + gameId + " в списке");

        // Нажимаем кнопку "Присоединиться"
        joinGamePage = lobbyPage2.joinGame(gameId);

        // Ожидаем загрузки страницы присоединения
        joinGamePage.waitForPageLoad();

        // Проверяем, что видим имя создателя игры
        String creatorName = joinGamePage.getGameCreatorName();
        assertThat(creatorName).isEqualTo(PLAYER1);

        Allure.addAttachment("Присоединение", "Игрок " + PLAYER2 + " присоединяется к игре с " + creatorName);

        // Выполняем автоматическую расстановку кораблей
        joinGamePage.waitForField()
                .autoPlaceShips();  // при присоединении к игре вторым игроком, авто расстановка работает всегда

        Allure.addAttachment("Расстановка", "Игрок " + PLAYER2 + " расставил корабли");

        // Нажимаем кнопку "На абордаж!" для старта игры
        gamePage2 = joinGamePage.clickJoinAndStartGame();

        Thread.sleep(2000);
    }

    @Step("Проверка, что игра началась")
    private void verifyGameStarted() {
        // Проверяем у игрока 1
        WebDriverRunner.setWebDriver(driver1);
        gamePage1 = new GamePage();
        gamePage1.verifyGameStarted();

        // Проверяем у игрока 2
        WebDriverRunner.setWebDriver(driver2);
        gamePage2 = new GamePage();
        gamePage2.verifyGameStarted();

        Allure.addAttachment("Статус игры", "Игра успешно началась у обоих игроков");
    }

    @Step("Игрок 2 выходит из игры (досрочно)")
    private void player2LeavesGame() throws InterruptedException {
        // Выходим в главное меню
        gamePage2.leaveGameGracefully()
                .waitForField();

        // Закрываем браузер игрока 2 (эмулируем выход из игры)
        driver2.quit();
        driver2 = null;

        Thread.sleep(3000);

        Allure.addAttachment("Действие", "Игрок " + PLAYER2 + " покинул игру (закрыл браузер)");
    }

    @Step("Игрок 1 видит победу после выхода соперника")
    private void player1VerifiesVictoryAfterOpponentLeave() {
        WebDriverRunner.setWebDriver(driver1);
        gamePage1 = new GamePage();

        // Проверка сообщения о победе для победителя
        gamePage1.verifyVictoryMessageForWinner();

        // Получаем и сохраняем текст сообщения о победе для отчёта
        String victoryText = gamePage1.getVictoryOrDefeatMessageText();
        Allure.addAttachment("Сообщение о победе", victoryText);

        Allure.addAttachment("Результат", "Игрок " + PLAYER1 + " одержал победу");
    }


    // ==================== TC-16: Сквозной сценарий игры ====================

    @Test
    @DisplayName("TC-16: Сквозной сценарий игры от входа до первого хода")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Проверка основного пользовательского сценария: вход, выбор поля, расстановка, создание игры, присоединение, первый ход")
    public void testFullGameFlowFromLoginToFirstShot() throws InterruptedException {
        Allure.getLifecycle().updateTestCase(testCase ->
                testCase.setName("TC-16: Сквозной сценарий игры от входа до первого хода"));

        // Игрок 1 создаёт игру
        String gameId = player1CreatesGame(false);

        // Игрок 2 присоединяется
        player2JoinsGame(gameId);

        // Проверка старта игры у игрока 1
        WebDriverRunner.setWebDriver(driver1);
        gamePage1 = new GamePage();
        gamePage1.waitForGameStart();

        String currentTurn = gamePage1.getCurrentTurnPlayer();
        assertThat(currentTurn).isIn(PLAYER1, PLAYER2);

        Allure.addAttachment("Первый ход", currentTurn);

        // Первый выстрел
        if (currentTurn.equals(PLAYER1)) {
            gamePage1.shoot(0, 0);
            gamePage1.verifyShot(PLAYER1, "А:1");
            gamePage1.verifyShotResult("");
        }

        gamePage1.verifyTimerStarted();
        gamePage1.verifyGameStarted();

        // Игрок 1 выходит
        gamePage1.leaveGameGracefully();

        // Проверим, что противник тоже видит события в чате
        WebDriverRunner.setWebDriver(driver2);
        gamePage2.verifyShot(PLAYER1, "А:1");
        gamePage2.verifyShotResult("");

        // Игрок 2 выходит
        gamePage2.leaveGameGracefully();

        Allure.addAttachment("Результат", "Сквозной сценарий успешно выполнен");
    }
}