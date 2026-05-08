package pages;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class LoginPage {

    private final SelenideElement usernameInput = $("#username");
    private final SelenideElement passwordInput = $("#password");
    private final SelenideElement loginButton = $("#loginBtn");
    private final SelenideElement errorMessage = $(".loginError");

    @Step("Открыть страницу авторизации")
    public LoginPage open() {
        Selenide.open("/");
        return this;
    }

    @Step("Открыть страницу авторизации с базовым URL")
    public LoginPage open(String url) {
        Selenide.open(url);
        return this;
    }

    @Step("Авторизоваться с именем {username} и паролем {password}")
    public LobbyPage login(String username, String password) {
        usernameInput.shouldBe(visible).setValue(username);
        passwordInput.setValue(password);
        loginButton.click();
        return new LobbyPage();
    }

    @Step("Проверить наличие ошибки авторизации")
    public LoginPage verifyAuthError() {
        errorMessage.shouldBe(visible);
        return this;
    }
}