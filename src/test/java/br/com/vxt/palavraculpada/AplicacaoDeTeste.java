package br.com.vxt.palavraculpada;

import br.com.vxt.palavraculpada.servico.SenhaBcrypt;
import br.com.vxt.palavraculpada.servico.UsuarioServico;
import io.javalin.Javalin;
import io.javalin.testtools.HttpClient;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Monta o app para os testes de HTTP com um serviço de usuários em memória.
 *
 * <p>Custo 4 no BCrypt deixa a suíte rápida; o custo de produção (12) é testado
 * separadamente em {@code SenhaBcryptTest}.</p>
 */
final class AplicacaoDeTeste {

    private static final Pattern CAMPO_CSRF =
            Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    private AplicacaoDeTeste() {
    }

    static UsuarioServico servico() {
        return new UsuarioServico(new RepositorioUsuariosMemoria(), new SenhaBcrypt(4));
    }

    static Javalin criar() {
        return App.createApp(servico());
    }

    /**
     * Lê o token CSRF de um formulário aberto. Visitantes sem conta não têm
     * formulário na página inicial, então usamos /login; quem já entrou usa
     * /conta, cujo botão de sair também carrega o token.
     */
    static String tokenCsrf(HttpClient cliente) {
        var pagina = cliente.get("/login");
        if (pagina.code() != 200) {
            pagina = cliente.get("/conta");
        }
        String html = pagina.body().string();
        var encontrado = CAMPO_CSRF.matcher(html);
        assertTrue(encontrado.find(), "token CSRF ausente no HTML");
        return encontrado.group(1);
    }
}
