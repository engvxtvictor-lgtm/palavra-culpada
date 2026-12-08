package br.com.vxt.palavraculpada;

import io.javalin.testtools.FormBody;
import io.javalin.testtools.HttpClient;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integração da etapa 4: abrem a fase de demonstração e enviam
 * chutes por HTTP, com cookie de sessão de verdade.
 */
class JogoControllerTest {

    @Test
    @DisplayName("GET da fase Fácil mostra pista, tabuleiro e tentativas")
    void abreFaseFacil() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            Response resposta = cliente.get("/fase/1/facil");

            assertEquals(200, resposta.code());
            String html = resposta.body().string();
            assertTrue(html.contains("A cliente"), "título da fase ausente");
            assertTrue(html.contains("Chegou sem remetente"), "pista 1 ausente");
            assertTrue(html.contains("Tentativas restantes: 6 de 6"), "contador ausente");
            assertFalse(html.contains("th:text"), "template não processado");
            assertFalse(html.toUpperCase().contains("CARTA"), "a resposta vazou no HTML");

            var tipos = resposta.headers().get("Content-Type");
            assertNotNull(tipos, "resposta sem Content-Type");
            assertTrue(tipos.getFirst().toLowerCase().contains("charset=utf-8"),
                    "charset UTF-8 ausente: " + tipos);
        });
    }

    @Test
    @DisplayName("Fácil não recebe as pistas 2 a 4")
    void facilSoMostraPistaUm() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            String html = cliente.get("/fase/1/facil").body().string();

            assertFalse(html.contains("cidade pequena calada"), "pista 2 vazou no Fácil");
            assertFalse(html.contains("Lugar onde a água"), "pista 3 vazou no Fácil");
            assertFalse(html.contains("Damião pagou"), "pista 4 vazou no Fácil");
        });
    }

    @Test
    @DisplayName("GET do Difícil mostra quatro pistas e nove tentativas sem vazar respostas")
    void abreFaseDificilSemVazarRespostas() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            Response resposta = cliente.get("/fase/1/dificil");
            assertEquals(200, resposta.code());

            String html = resposta.body().string();
            String maiusculo = html.toUpperCase();
            assertTrue(html.contains("Chegou sem remetente"));
            assertTrue(html.contains("cidade pequena calada"));
            assertTrue(html.contains("Lugar onde a água"));
            assertTrue(html.contains("Damião pagou"));
            assertTrue(html.contains("Tentativas restantes: 9 de 9"));

            for (String proibida : List.of("CARTA", "PAVOR", "ACUDE", "AÇUDE", "PRECO", "PREÇO")) {
                assertFalse(maiusculo.contains(proibida), "resposta vazou: " + proibida);
            }
        });
    }

    @Test
    @DisplayName("fase ou modo inexistente devolve 404")
    void rotaInvalida() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            assertEquals(404, cliente.get("/fase/99/facil").code());
            assertEquals(404, cliente.get("/fase/abc/facil").code());
            assertEquals(404, cliente.get("/fase/1/impossivel").code());
            assertEquals(404, cliente.get("/fase/-1/facil").code());
        });
    }

    @Test
    @DisplayName("chute válido errado consome tentativa e aparece com cores")
    void chuteValidoConsomeTentativa() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            assertEquals(303, chutar(cliente, "facil", "PEDRA").code());

            String html = cliente.get("/fase/1/facil").body().string();
            assertTrue(html.contains("data-chute=\"PEDRA\""), "chute não apareceu no tabuleiro");
            assertTrue(html.contains("Tentativas restantes: 5 de 6"), "tentativa não foi consumida");
            assertTrue(html.contains("class=\"letra ausente\""), "cinza não apareceu");
            assertTrue(html.contains("class=\"letra certa\""), "verde não apareceu");
            assertFalse(html.toUpperCase().contains("CARTA"), "a resposta vazou antes do fim");
        });
    }

    @Test
    @DisplayName("chute inválido não consome tentativa e mostra o motivo")
    void chuteInvalidoNaoConsome() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            assertEquals(303, chutar(cliente, "facil", "AMIG").code());
            String html = cliente.get("/fase/1/facil").body().string();
            assertTrue(html.contains("exatamente 5 letras"), "mensagem de tamanho ausente");
            assertTrue(html.contains("Tentativas restantes: 6 de 6"), "consumiu tentativa");

            assertEquals(303, chutar(cliente, "facil", "AM1GO").code());
            html = cliente.get("/fase/1/facil").body().string();
            assertTrue(html.contains("só letras"), "mensagem de caractere ausente");
            assertTrue(html.contains("Tentativas restantes: 6 de 6"), "consumiu tentativa");

            assertEquals(303, chutar(cliente, "facil", "XKCDE").code());
            html = cliente.get("/fase/1/facil").body().string();
            assertTrue(html.contains("não está no dicionário"), "mensagem de dicionário ausente");
            assertTrue(html.contains("Tentativas restantes: 6 de 6"), "consumiu tentativa");
        });
    }

    @Test
    @DisplayName("acertar revela a resposta e encerra a partida")
    void vitoriaRevelaResposta() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            assertEquals(303, chutar(cliente, "facil", "CARTA").code());

            String html = cliente.get("/fase/1/facil").body().string();
            assertTrue(html.contains("Caso encerrado"), "resultado de vitória ausente");
            assertTrue(html.contains("CARTA"), "resposta não revelada");
            assertFalse(html.contains("Seu chute"), "formulário ainda aparece depois do fim");
        });
    }

    @Test
    @DisplayName("POST depois do fim devolve 409")
    void postDepoisDoFim() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            assertEquals(303, chutar(cliente, "facil", "CARTA").code());
            cliente.get("/fase/1/facil");

            assertEquals(409, chutar(cliente, "facil", "PEDRA").code());
        });
    }

    @Test
    @DisplayName("?nova=1 começa outra partida depois do fim")
    void novaPartidaDepoisDoFim() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            chutar(cliente, "facil", "CARTA");
            assertTrue(cliente.get("/fase/1/facil").body().string().contains("Caso encerrado"));

            String html = cliente.get("/fase/1/facil?nova=1").body().string();
            assertFalse(html.contains("Caso encerrado"), "resultado antigo ainda aparece");
            assertTrue(html.contains("Tentativas restantes: 6 de 6"), "nova partida não começou");
            assertTrue(html.contains("Seu chute"), "formulário não voltou");
        });
    }

    @Test
    @DisplayName("partidas de modos diferentes não compartilham tentativas")
    void modosTemEstadoIndependente() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            chutar(cliente, "facil", "PEDRA");

            assertTrue(cliente.get("/fase/1/facil").body().string()
                    .contains("Tentativas restantes: 5 de 6"));
            assertTrue(cliente.get("/fase/1/dificil").body().string()
                    .contains("Tentativas restantes: 9 de 9"));
            assertTrue(cliente.get("/fase/1/facil").body().string()
                    .contains("Tentativas restantes: 5 de 6"));
        });
    }

    @Test
    @DisplayName("derrota revela as respostas")
    void derrotaRevelaRespostas() {
        JavalinTest.test(App.createApp(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            for (String chute : List.of("PEDRA", "LIVRO", "TEMPO", "NOITE", "BANHO", "MUITO")) {
                assertEquals(303, chutar(cliente, "facil", chute).code());
            }

            String html = cliente.get("/fase/1/facil").body().string();
            assertTrue(html.contains("Tentativas esgotadas"), "resultado de derrota ausente");
            assertTrue(html.contains("CARTA"), "resposta não revelada");
        });
    }

    @Test
    @DisplayName("POST sem partida aberta devolve 404")
    void postSemPartida() {
        JavalinTest.test(App.createApp(), (servidor, cliente) ->
                assertEquals(404, chutar(cliente, "facil", "PEDRA").code()));
    }

    private static Response chutar(HttpClient cliente, String modo, String palavra) {
        FormBody corpo = new FormBody.Builder()
                .add("fase", "1")
                .add("modo", modo)
                .add("palavra", palavra)
                .build();
        return cliente.request("/partida/chute", requisicao -> requisicao.post(corpo));
    }
}
