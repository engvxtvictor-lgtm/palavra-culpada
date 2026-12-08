package br.com.vxt.palavraculpada;

import br.com.vxt.palavraculpada.servico.UsuarioServico;
import io.javalin.testtools.FormBody;
import io.javalin.testtools.HttpClient;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Fluxo completo de cadastro, login, conta e logout por HTTP. */
class AutenticacaoControllerTest {

    @Test
    @DisplayName("GET /login mostra o formulário com token CSRF")
    void loginMostraFormulario() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            Response resposta = cliente.get("/login");

            assertEquals(200, resposta.code());
            String html = resposta.body().string();
            assertTrue(html.contains("Usuário e senha"), "título do formulário ausente");
            assertTrue(html.contains("name=\"_csrf\""), "campo CSRF ausente");
            assertFalse(html.contains("th:action"), "template não processado");
        });
    }

    @Test
    @DisplayName("POST sem token CSRF é recusado com 403")
    void postSemCsrf() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            FormBody semToken = new FormBody.Builder()
                    .add("nomeUsuario", "nara")
                    .add("senha", "segredo123")
                    .build();

            Response resposta = cliente.request("/login", requisicao -> requisicao.post(semToken));

            assertEquals(403, resposta.code());
        });
    }

    @Test
    @DisplayName("cadastro válido cria a conta, entra e volta para o início")
    void cadastroValido() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            Response resposta = cadastrar(cliente, "Nara", "segredo123", "segredo123");

            assertEquals(303, resposta.code());
            assertEquals("/", local(resposta), "destino do cadastro");

            String html = cliente.get("/conta").body().string();
            assertTrue(html.contains("Logado como nara"), "nome normalizado não apareceu");
            assertTrue(html.contains("Sair da conta"), "área da conta não renderizou");
        });
    }

    @Test
    @DisplayName("cadastro inválido volta com 422 e todas as mensagens")
    void cadastroInvalido() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            Response resposta = cadastrar(cliente, "ab", "curta", "outra");

            assertEquals(422, resposta.code());
            String html = resposta.body().string();
            assertTrue(html.contains("3 a 20 caracteres"), "mensagem do nome ausente");
            assertTrue(html.contains("pelo menos 8 caracteres"), "mensagem da senha ausente");
            assertTrue(html.contains("confirmação da senha não confere"), "mensagem da confirmação ausente");
        });
    }

    @Test
    @DisplayName("nome já usado devolve 422 como erro de formulário")
    void cadastroDuplicado() {
        UsuarioServico servico = AplicacaoDeTeste.servico();
        servico.cadastrar("nara", "segredo123", "segredo123");

        JavalinTest.test(br.com.vxt.palavraculpada.App.createApp(servico), (servidor, cliente) -> {
            Response resposta = cadastrar(cliente, "NARA", "outrasenha", "outrasenha");

            assertEquals(422, resposta.code());
            assertTrue(resposta.body().string().contains("já está em uso"));
        });
    }

    @Test
    @DisplayName("senha errada devolve 401 e não abre a conta")
    void loginComSenhaErrada() {
        UsuarioServico servico = AplicacaoDeTeste.servico();
        servico.cadastrar("nara", "segredo123", "segredo123");

        JavalinTest.test(br.com.vxt.palavraculpada.App.createApp(servico), (servidor, cliente) -> {
            Response resposta = entrar(cliente, "nara", "errada123");

            assertEquals(401, resposta.code());
            assertTrue(resposta.body().string().contains("Usuário ou senha inválidos"));
            assertEquals(303, cliente.get("/conta").code(), "a conta abriu sem login");
        });
    }

    @Test
    @DisplayName("login válido volta para a página que o jogador tentou abrir")
    void loginVoltaAoDestino() {
        UsuarioServico servico = AplicacaoDeTeste.servico();
        servico.cadastrar("nara", "segredo123", "segredo123");

        JavalinTest.test(br.com.vxt.palavraculpada.App.createApp(servico), (servidor, cliente) -> {
            Response bloqueada = cliente.get("/conta");
            assertEquals(303, bloqueada.code());
            assertEquals("/login", local(bloqueada));

            Response resposta = entrar(cliente, "NARA", "segredo123");

            assertEquals(303, resposta.code());
            assertEquals("/conta", local(resposta), "não voltou para a página pedida");
            assertTrue(cliente.get("/conta").body().string().contains("Logado como nara"));
        });
    }

    @Test
    @DisplayName("logout invalida a sessão e fecha a conta")
    void logoutInvalidaSessao() {
        UsuarioServico servico = AplicacaoDeTeste.servico();
        servico.cadastrar("nara", "segredo123", "segredo123");

        JavalinTest.test(br.com.vxt.palavraculpada.App.createApp(servico), (servidor, cliente) -> {
            assertEquals(303, entrar(cliente, "nara", "segredo123").code());

            Response resposta = cliente.request("/logout", requisicao ->
                    requisicao.post(new FormBody.Builder()
                            .add("_csrf", AplicacaoDeTeste.tokenCsrf(cliente))
                            .build()));

            assertEquals(303, resposta.code());
            assertEquals("/login", local(resposta));
            assertEquals(303, cliente.get("/conta").code(), "a conta continuou aberta depois do logout");
        });
    }

    @Test
    @DisplayName("jogador logado não vê o formulário de login de novo")
    void loginDeQuemJaEntrouRedireciona() {
        UsuarioServico servico = AplicacaoDeTeste.servico();
        servico.cadastrar("nara", "segredo123", "segredo123");

        JavalinTest.test(br.com.vxt.palavraculpada.App.createApp(servico), (servidor, cliente) -> {
            assertEquals(303, entrar(cliente, "nara", "segredo123").code());

            Response resposta = cliente.get("/login");

            assertEquals(303, resposta.code());
            assertEquals("/", local(resposta));
        });
    }

    @Test
    @DisplayName("cookie de sessão sai HttpOnly e SameSite=Lax")
    void cookieDaSessao() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            var cookies = cliente.get("/login").headers().get("Set-Cookie");

            assertTrue(cookies != null && !cookies.isEmpty(), "resposta sem Set-Cookie");
            String valor = String.join(";", cookies).toLowerCase();
            assertTrue(valor.contains("httponly"), "cookie sem HttpOnly: " + valor);
            assertTrue(valor.contains("samesite=lax"), "cookie sem SameSite=Lax: " + valor);
        });
    }

    @Test
    @DisplayName("login troca o id da sessão")
    void loginRenovaSessao() {
        UsuarioServico servico = AplicacaoDeTeste.servico();
        servico.cadastrar("nara", "segredo123", "segredo123");

        JavalinTest.test(br.com.vxt.palavraculpada.App.createApp(servico), (servidor, cliente) -> {
            String antes = cookieSessao(cliente.get("/login"));
            assertFalse(antes.isEmpty(), "GET /login não criou sessão");

            String depois = cookieSessao(entrar(cliente, "nara", "segredo123"));

            assertFalse(depois.isEmpty(), "login não enviou cookie novo");
            assertFalse(antes.equals(depois), "o id da sessão não mudou no login");
        });
    }

    @Test
    @DisplayName("GET /logout não existe e não encerra a sessão")
    void getLogoutNaoEncerra() {
        JavalinTest.test(AplicacaoDeTeste.criar(), (servidor, cliente) -> {
            assertEquals(404, cliente.get("/logout").code());
        });
    }

    private static Response cadastrar(HttpClient cliente, String nome, String senha, String confirmacao) {
        FormBody corpo = new FormBody.Builder()
                .add("_csrf", AplicacaoDeTeste.tokenCsrf(cliente))
                .add("nomeUsuario", nome)
                .add("senha", senha)
                .add("confirmacao", confirmacao)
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

    private static String local(Response resposta) {
        var valores = resposta.headers().get("Location");
        return valores == null || valores.isEmpty() ? "" : valores.getFirst();
    }

    private static String cookieSessao(Response resposta) {
        var cookies = resposta.headers().get("Set-Cookie");
        if (cookies == null) {
            return "";
        }
        return cookies.stream()
                .filter(cookie -> cookie.startsWith("JSESSIONID="))
                .findFirst()
                .orElse("");
    }
}
