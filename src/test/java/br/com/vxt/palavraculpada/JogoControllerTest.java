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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            Response resposta = cliente.get("/fase/1/facil");

            assertEquals(200, resposta.code());
            String html = resposta.body().string();
            assertTrue(html.contains("A cliente"), "título da fase ausente");
            assertTrue(html.contains("Chegou sem remetente"), "pista 1 ausente");
            assertTrue(html.contains("Tentativas restantes: 6 de 6"), "contador ausente");
            assertFalse(html.contains("th:text"), "template não processado");
            assertFalse(html.contains("jsessionid"), "URL reescrita com jsessionid");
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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            String html = cliente.get("/fase/1/facil").body().string();

            assertFalse(html.contains("cidade pequena calada"), "pista 2 vazou no Fácil");
            assertFalse(html.contains("Lugar onde a água"), "pista 3 vazou no Fácil");
            assertFalse(html.contains("Damião pagou"), "pista 4 vazou no Fácil");
        });
    }

    @Test
    @DisplayName("GET do Difícil mostra quatro pistas e nove tentativas sem vazar respostas")
    void abreFaseDificilSemVazarRespostas() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            liberarDificilFase1(cliente);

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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            assertEquals(404, cliente.get("/fase/99/facil").code());
            assertEquals(404, cliente.get("/fase/abc/facil").code());
            assertEquals(404, cliente.get("/fase/1/impossivel").code());
            assertEquals(404, cliente.get("/fase/-1/facil").code());
        });
    }

    @Test
    @DisplayName("chute válido errado consome tentativa e aparece com cores")
    void chuteValidoConsomeTentativa() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            cliente.get("/fase/1/facil");
            assertEquals(303, chutar(cliente, "facil", "CARTA").code());
            cliente.get("/fase/1/facil");

            assertEquals(409, chutar(cliente, "facil", "PEDRA").code());
        });
    }

    @Test
    @DisplayName("?nova=1 começa outra partida depois do fim")
    void novaPartidaDepoisDoFim() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            // O tutorial libera os três modos, então serve para isolar o estado.
            cliente.get("/fase/0/facil");
            chutar(cliente, 0, "facil", "PEDRA");

            assertTrue(cliente.get("/fase/0/facil").body().string()
                    .contains("Tentativas restantes: 5 de 6"));
            assertTrue(cliente.get("/fase/0/dificil").body().string()
                    .contains("Tentativas restantes: 9 de 9"));
            assertTrue(cliente.get("/fase/0/medio").body().string()
                    .contains("Tentativas restantes: 7 de 7"));
            assertTrue(cliente.get("/fase/0/facil").body().string()
                    .contains("Tentativas restantes: 5 de 6"));
        });
    }

    @Test
    @DisplayName("derrota revela as respostas")
    void derrotaRevelaRespostas() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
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
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) ->
                assertEquals(404, chutar(cliente, "facil", "PEDRA").code()));
    }

    @Test
    @DisplayName("Médio mostra dois tabuleiros, duas pistas e sete tentativas")
    void medioMostraDoisTabuleiros() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            vencerFacilFase1(cliente);

            Response resposta = cliente.get("/fase/1/medio");
            assertEquals(200, resposta.code());

            String html = resposta.body().string();
            assertTrue(html.contains("Chegou sem remetente"), "pista 1 ausente");
            assertTrue(html.contains("cidade pequena calada"), "pista 2 ausente");
            assertTrue(html.contains("Palavra 1 de 2"), "índice do primeiro tabuleiro ausente");
            assertTrue(html.contains("Palavra 2 de 2"), "índice do segundo tabuleiro ausente");
            assertTrue(html.contains("0 de 2 palavras descobertas"), "progresso ausente");
            assertTrue(html.contains("dois-tabuleiros"), "classe de layout ausente");
            assertTrue(html.contains("Tentativas restantes: 7 de 7"));
            assertEquals(2, ocorrencias(html, "<article class=\"tabuleiro"));
            assertFalse(html.contains("Lugar onde a água"), "pista 3 vazou no Médio");
            assertFalse(html.toUpperCase().contains("CARTA"), "a resposta vazou no HTML");
        });
    }

    @Test
    @DisplayName("Difícil mostra quatro tabuleiros, quatro pistas e nove tentativas")
    void dificilMostraQuatroTabuleiros() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            liberarDificilFase1(cliente);

            String html = cliente.get("/fase/1/dificil").body().string();

            assertTrue(html.contains("Chegou sem remetente"));
            assertTrue(html.contains("cidade pequena calada"));
            assertTrue(html.contains("Lugar onde a água"));
            assertTrue(html.contains("Damião pagou"));
            assertTrue(html.contains("Palavra 4 de 4"), "índice do quarto tabuleiro ausente");
            assertTrue(html.contains("0 de 4 palavras descobertas"), "progresso ausente");
            assertTrue(html.contains("quatro-tabuleiros"), "classe de layout ausente");
            assertTrue(html.contains("Tentativas restantes: 9 de 9"));
            assertEquals(4, ocorrencias(html, "<article class=\"tabuleiro"));
        });
    }

    @Test
    @DisplayName("no Difícil, um chute escreve nos quatro tabuleiros")
    void chuteNoDificilEscreveNosQuatro() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            liberarDificilFase1(cliente);
            cliente.get("/fase/1/dificil");
            assertEquals(303, chutar(cliente, "dificil", "PEDRA").code());

            String html = cliente.get("/fase/1/dificil").body().string();
            assertEquals(4, ocorrencias(html, "data-chute=\"PEDRA\""));
            assertTrue(html.contains("Tentativas restantes: 8 de 9"));
            assertTrue(html.contains("0 de 4 palavras descobertas"));
        });
    }

    @Test
    @DisplayName("palavra descoberta congela o tabuleiro e os outros seguem")
    void tabuleiroResolvidoFicaCongelado() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            liberarDificilFase1(cliente);
            cliente.get("/fase/1/dificil");
            assertEquals(303, chutar(cliente, "dificil", "CARTA").code());

            String html = cliente.get("/fase/1/dificil").body().string();
            // O chute entra nos quatro tabuleiros; só o primeiro é resolvido por ele.
            assertEquals(4, ocorrencias(html, "data-chute=\"CARTA\""));
            assertEquals(1, ocorrencias(html, "selo-resolvida"));
            assertEquals(1, ocorrencias(html, "tabuleiro-resolvido"));
            assertTrue(html.contains("1 de 4 palavras descobertas"));

            assertEquals(303, chutar(cliente, "dificil", "PEDRA").code());

            html = cliente.get("/fase/1/dificil").body().string();
            assertEquals(4, ocorrencias(html, "data-chute=\"CARTA\""), "o tabuleiro resolvido recebeu linha nova");
            assertEquals(3, ocorrencias(html, "data-chute=\"PEDRA\""), "os outros tabuleiros não receberam o chute");
            assertTrue(html.contains("Tentativas restantes: 7 de 9"));
        });
    }

    @Test
    @DisplayName("acertar as duas palavras do Médio encerra a partida")
    void vitoriaNoMedio() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            vencerFacilFase1(cliente);

            cliente.get("/fase/1/medio");
            assertEquals(303, chutar(cliente, "medio", "CARTA").code());
            assertTrue(cliente.get("/fase/1/medio").body().string()
                    .contains("Tentativas restantes: 6 de 7"));

            assertEquals(303, chutar(cliente, "medio", "PAVOR").code());

            String html = cliente.get("/fase/1/medio").body().string();
            assertTrue(html.contains("Caso encerrado"));
            assertTrue(html.contains("2 de 2 palavras descobertas"));
            assertTrue(html.contains("CARTA"));
            assertTrue(html.contains("PAVOR"));
            assertFalse(html.contains("Seu chute"), "formulário ainda aparece depois do fim");
        });
    }

    @Test
    @DisplayName("acertar as quatro palavras do Difícil revela as respostas acentuadas")
    void vitoriaNoDificil() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            liberarDificilFase1(cliente);

            cliente.get("/fase/1/dificil");
            for (String chute : List.of("CARTA", "PAVOR", "ACUDE", "PRECO")) {
                assertEquals(303, chutar(cliente, "dificil", chute).code());
            }

            String html = cliente.get("/fase/1/dificil").body().string();
            assertTrue(html.contains("Caso encerrado"));
            assertTrue(html.contains("4 de 4 palavras descobertas"));
            assertTrue(html.contains("AÇUDE"), "acento original perdido");
            assertTrue(html.contains("PREÇO"), "acento original perdido");
            assertEquals(4, ocorrencias(html, "revelacao-resposta"));
            assertFalse(html.contains("Seu chute"));
        });
    }

    @Test
    @DisplayName("esgotar as nove tentativas no Difícil dá derrota com quatro respostas")
    void derrotaNoDificil() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            liberarDificilFase1(cliente);

            cliente.get("/fase/1/dificil");
            for (String chute : List.of("PEDRA", "LIVRO", "TEMPO", "NOITE", "BANHO",
                    "MUITO", "FESTA", "PORTA", "TERRA")) {
                assertEquals(303, chutar(cliente, "dificil", chute).code());
            }

            String html = cliente.get("/fase/1/dificil").body().string();
            assertTrue(html.contains("Tentativas esgotadas"));
            assertEquals(4, ocorrencias(html, "revelacao-resposta"));
            assertTrue(html.contains("CARTA"));
            assertTrue(html.contains("PAVOR"));
            assertTrue(html.contains("AÇUDE"));
            assertTrue(html.contains("PREÇO"));
            assertFalse(html.contains("Seu chute"));
        });
    }

    @Test
    @DisplayName("?nova=1 reinicia só o modo pedido")
    void novaPartidaNaoAfetaOutroModo() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            cliente.get("/fase/0/medio");
            cliente.get("/fase/0/dificil");
            chutar(cliente, 0, "medio", "PEDRA");
            chutar(cliente, 0, "dificil", "PEDRA");

            assertTrue(cliente.get("/fase/0/medio").body().string()
                    .contains("Tentativas restantes: 6 de 7"));

            String html = cliente.get("/fase/0/medio?nova=1").body().string();
            assertTrue(html.contains("Tentativas restantes: 7 de 7"), "o Médio não reiniciou");
            assertEquals(0, ocorrencias(html, "data-chute=\"PEDRA\""), "chute antigo ainda aparece");

            assertTrue(cliente.get("/fase/0/dificil").body().string()
                    .contains("Tentativas restantes: 8 de 9"), "o Difícil foi reiniciado junto");
        });
    }

    @Test
    @DisplayName("tutorial libera os três modos desde a primeira visita")
    void tutorialLiberaOsTresModos() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            for (String modo : List.of("facil", "medio", "dificil")) {
                assertEquals(200, cliente.get("/fase/0/" + modo).code(), "tutorial bloqueou " + modo);
            }
        });
    }

    @Test
    @DisplayName("Médio e Difícil da fase 1 começam bloqueados")
    void modosBloqueadosSemVitoriaAnterior() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            Response medio = cliente.get("/fase/1/medio");
            assertEquals(403, medio.code());
            String html = medio.body().string();
            assertTrue(html.contains("Médio ainda está bloqueado"), "explicação do Médio ausente");
            assertTrue(html.contains("vencer o Fácil"), "não aponta o modo anterior");
            assertTrue(html.contains("href=\"/fase/1/facil\""), "link para o Fácil ausente");

            Response dificil = cliente.get("/fase/1/dificil");
            assertEquals(403, dificil.code());
            assertTrue(dificil.body().string().contains("Difícil ainda está bloqueado"));
        });
    }

    @Test
    @DisplayName("vencer o Fácil libera o Médio, mas não o Difícil")
    void facilLiberaMedio() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            vencerFacilFase1(cliente);

            assertEquals(200, cliente.get("/fase/1/medio").code(), "o Médio não abriu");
            assertEquals(403, cliente.get("/fase/1/dificil").code(), "o Difícil abriu cedo demais");

            String mapa = cliente.get("/mapa").body().string();
            assertTrue(mapa.contains("1 de 303 modos concluídos"), "o mapa não contou a vitória");
            assertTrue(mapa.contains("melhor: 1"), "o mapa não mostrou a melhor tentativa");
        });
    }

    @Test
    @DisplayName("mapa lista as 101 fases e os cinco blocos da história")
    void mapaListaAsFases() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            Response resposta = cliente.get("/mapa");

            assertEquals(200, resposta.code());
            String html = resposta.body().string();
            assertTrue(html.contains("Fase 0"), "fase 0 ausente");
            assertTrue(html.contains("Fase 100"), "fase 100 ausente");
            assertTrue(html.contains("Tutorial"), "bloco do tutorial ausente");
            assertTrue(html.contains("Ato IV"), "quarto ato ausente");
            assertTrue(html.contains("0 de 303 modos concluídos"), "progresso total ausente");
            assertFalse(html.contains("CARTA"), "resposta de fase vazou no mapa");
        });
    }

    @Test
    @DisplayName("progresso de visitante não vira progresso da conta")
    void visitanteNaoGravaProgresso() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            vencerFacilFase1(cliente);
            assertTrue(cliente.get("/mapa").body().string()
                    .contains("1 de 303 modos concluídos"));

            assertEquals(303, cadastrar(cliente, "nara", "segredo123").code());

            String html = cliente.get("/mapa").body().string();
            assertTrue(html.contains("0 de 303 modos concluídos"), "visitante gravou progresso");
            assertFalse(html.contains("melhor:"), "vitória de visitante apareceu na conta");
        });
    }

    @Test
    @DisplayName("progresso de jogador logado sobrevive a sair e entrar de novo")
    void progressoLogadoPersiste() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            assertEquals(303, cadastrar(cliente, "nara", "segredo123").code());
            vencerFacilFase1(cliente);
            assertTrue(cliente.get("/mapa").body().string()
                    .contains("1 de 303 modos concluídos"));

            sair(cliente);
            assertEquals(303, entrar(cliente, "nara", "segredo123").code());

            String html = cliente.get("/mapa").body().string();
            assertTrue(html.contains("1 de 303 modos concluídos"), "o progresso sumiu no logout");
            assertTrue(html.contains("melhor: 1"), "melhor tentativa perdida");
        });
    }

    private static void vencerFacilFase1(HttpClient cliente) {
        assertEquals(200, cliente.get("/fase/1/facil").code(), "não abriu o Fácil");
        assertEquals(303, chutar(cliente, 1, "facil", "CARTA").code());
    }

    private static void liberarDificilFase1(HttpClient cliente) {
        vencerFacilFase1(cliente);
        assertEquals(200, cliente.get("/fase/1/medio").code(), "não abriu o Médio");
        assertEquals(303, chutar(cliente, 1, "medio", "CARTA").code());
        assertEquals(303, chutar(cliente, 1, "medio", "PAVOR").code());
    }

    private static Response cadastrar(HttpClient cliente, String nome, String senha) {
        FormBody corpo = new FormBody.Builder()
                .add("_csrf", AplicacaoDeTeste.tokenCsrf(cliente))
                .add("nomeUsuario", nome)
                .add("senha", senha)
                .add("confirmacao", senha)
                .build();
        return cliente.request("/cadastro", requisicao -> requisicao.post(corpo));
    }

    private static Response entrar(HttpClient cliente, String nome, String senha) {
        FormBody corpo = new FormBody.Builder()
                .add("_csrf", AplicacaoDeTeste.tokenCsrf(cliente))
                .add("nomeUsuario", nome)
                .add("senha", senha)
                .build();
        return cliente.request("/login", requisicao -> requisicao.post(corpo));
    }

    private static void sair(HttpClient cliente) {
        FormBody corpo = new FormBody.Builder()
                .add("_csrf", AplicacaoDeTeste.tokenCsrf(cliente))
                .build();
        assertEquals(303, cliente.request("/logout", requisicao -> requisicao.post(corpo)).code());
    }

    private static int ocorrencias(String texto, String trecho) {
        int total = 0;
        int posicao = 0;
        while ((posicao = texto.indexOf(trecho, posicao)) >= 0) {
            total++;
            posicao += trecho.length();
        }
        return total;
    }

    private static Response chutar(HttpClient cliente, String modo, String palavra) {
        return chutar(cliente, 1, modo, palavra);
    }

    private static Response chutar(HttpClient cliente, int fase, String modo, String palavra) {
        FormBody corpo = new FormBody.Builder()
                .add("_csrf", AplicacaoDeTeste.tokenCsrf(cliente))
                .add("fase", Integer.toString(fase))
                .add("modo", modo)
                .add("palavra", palavra)
                .build();
        return cliente.request("/partida/chute", requisicao -> requisicao.post(corpo));
    }
}
