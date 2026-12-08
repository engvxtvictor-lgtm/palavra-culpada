package br.com.vxt.palavraculpada;

import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integração da etapa 1: sobem o Javalin em uma porta livre e fazem
 * requisições HTTP reais.
 */
class AppTest {

    @Test
    @DisplayName("GET / devolve a página inicial renderizada pelo Thymeleaf")
    void raizRenderizaTemplate() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            var resposta = cliente.get("/");

            assertEquals(200, resposta.code(), "status inesperado para GET /");
            String html = resposta.body().string();
            assertTrue(html.contains("Palavra Culpada"), "título da página ausente");
            assertTrue(html.contains("O caso começou"), "texto vindo do model ausente");
            assertTrue(html.contains("/fase/1/facil"), "link da fase de demonstração ausente");
            assertFalse(html.contains("th:text"), "template não foi processado pelo Thymeleaf");

            var tipos = resposta.headers().get("Content-Type");
            assertNotNull(tipos, "resposta sem Content-Type");
            assertTrue(tipos.getFirst().toLowerCase().contains("charset=utf-8"),
                    "charset UTF-8 ausente no Content-Type: " + tipos);
        });
    }

    @Test
    @DisplayName("GET / não reescreve o link do CSS com jsessionid")
    void linksSemJsessionid() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            String html = cliente.get("/").body().string();

            assertFalse(html.contains("jsessionid"),
                    "o Jetty reescreveu a URL e o CSS vira 404 na primeira visita");
            assertTrue(html.contains("href=\"/css/estilo.css\""), "link do CSS inesperado");
        });
    }

    @Test
    @DisplayName("GET /css/estilo.css serve o arquivo estático")
    void cssEstatico() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            var resposta = cliente.get("/css/estilo.css");

            assertEquals(200, resposta.code(), "status inesperado para o CSS");
            assertTrue(resposta.body().string().contains("--fundo"), "conteúdo do CSS não veio");
        });
    }

    @Test
    @DisplayName("Rota inexistente devolve 404")
    void rotaInexistente() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) ->
                assertEquals(404, cliente.get("/rota-inexistente").code())
        );
    }
}
