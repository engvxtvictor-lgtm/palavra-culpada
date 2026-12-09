package br.com.vxt.palavraculpada;

import br.com.vxt.palavraculpada.dados.Banco;
import br.com.vxt.palavraculpada.dados.CatalogoFasesDoBanco;
import br.com.vxt.palavraculpada.dados.ConfiguracaoBanco;
import br.com.vxt.palavraculpada.dados.FaseRepositorio;
import br.com.vxt.palavraculpada.dados.ProgressoRepositorio;
import br.com.vxt.palavraculpada.dados.RepositorioProgresso;
import br.com.vxt.palavraculpada.dados.RepositorioProgressoMemoria;
import br.com.vxt.palavraculpada.dados.UsuarioRepositorio;
import br.com.vxt.palavraculpada.jogo.CatalogoFases;
import br.com.vxt.palavraculpada.jogo.Dicionario;
import br.com.vxt.palavraculpada.jogo.FasesDemo;
import br.com.vxt.palavraculpada.jogo.Modo;
import br.com.vxt.palavraculpada.servico.SenhaBcrypt;
import br.com.vxt.palavraculpada.servico.UsuarioServico;
import br.com.vxt.palavraculpada.web.AutenticacaoController;
import br.com.vxt.palavraculpada.web.Csrf;
import br.com.vxt.palavraculpada.web.JogoController;
import br.com.vxt.palavraculpada.web.MapaController;
import br.com.vxt.palavraculpada.web.Paginas;
import br.com.vxt.palavraculpada.web.Progressos;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinThymeleaf;
import jakarta.servlet.SessionTrackingMode;
import org.eclipse.jetty.http.HttpCookie;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Ponto de entrada e configuracao do Javalin.
 *
 * <p>O {@code main} abre o pool do PostgreSQL, aplica as migrations e monta o
 * serviço de usuários antes de subir o servidor. As regras ficam no pacote
 * {@code jogo}; as rotas em {@code web}; o acesso ao banco em {@code dados}; o
 * cadastro e o login em {@code servico}. O estado da partida ainda vive na
 * sessão.</p>
 */
public final class App {

    /** Porta usada quando a variável de ambiente PORT não está definida. */
    public static final int PORTA_PADRAO = 7070;

    private App() {
        // classe utilitária: não deve ser instanciada
    }

    public static void main(String[] args) {
        Banco banco = Banco.conectar(ConfiguracaoBanco.doAmbiente());
        banco.migrar();

        UsuarioServico usuarios = new UsuarioServico(
                new UsuarioRepositorio(banco),
                new SenhaBcrypt(SenhaBcrypt.CUSTO_PADRAO));

        CatalogoFases catalogo = new CatalogoFasesDoBanco(
                new FaseRepositorio(banco),
                FasesDemo.instancia());

        Javalin app = createApp(usuarios, catalogo, new ProgressoRepositorio(banco));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            banco.close();
        }));
        app.start();
    }

    /**
     * Monta a aplicação com o catálogo provisório e progresso em memória.
     *
     * <p>Serve para os testes de HTTP e para rodar sem PostgreSQL. O
     * {@code main} usa a versão completa, com progresso no banco.</p>
     */
    public static Javalin createApp(UsuarioServico usuarios) {
        return createApp(usuarios, FasesDemo.instancia(), new RepositorioProgressoMemoria());
    }

    /**
     * Monta a aplicação sem iniciá-la. O {@code main} chama {@code start()};
     * os testes chamam {@code start(0)} para usar uma porta livre.
     *
     * @param usuarios   cadastro e login
     * @param catalogo   fases disponíveis (provisório até a etapa 9)
     * @param progresso  persistência do progresso dos jogadores logados
     */
    public static Javalin createApp(UsuarioServico usuarios, CatalogoFases catalogo, RepositorioProgresso progresso) {
        Progressos progressos = new Progressos(progresso);
        JogoController jogo = new JogoController(Dicionario.doClasspath(), catalogo, progressos);
        MapaController mapa = new MapaController(catalogo, progressos);
        AutenticacaoController autenticacao = new AutenticacaoController(usuarios, progressos);

        return Javalin.create(config -> {
            config.jetty.port = porta();

            // Sessão só por cookie. Sem isso o Jetty reescreve URLs com
            // ";jsessionid=..." na primeira visita, e o link do CSS vira 404.
            // HttpOnly e SameSite=Lax reduzem roubo de sessão e CSRF (D13, D15).
            config.jetty.modifyServletContextHandler(handler -> {
                var sessao = handler.getSessionHandler();
                sessao.setSessionTrackingModes(Set.of(SessionTrackingMode.COOKIE));
                sessao.getSessionCookieConfig().setHttpOnly(true);
                sessao.setSameSite(HttpCookie.SameSite.LAX);
            });

            config.fileRenderer(thymeleaf());

            // /public na classpath é servido a partir da raiz: /css/estilo.css
            config.staticFiles.add("/public", Location.CLASSPATH);

            config.routes.before(Csrf::validar);

            config.routes.get("/", ctx -> {
                Map<String, Object> modelo = new HashMap<>();
                modelo.put("titulo", "Palavra Culpada");
                modelo.put("subtitulo", "Um caso em cinco letras");
                modelo.put("mensagem", "O mapa das 101 fases está aberto. Comece pelo tutorial do caderno de campo "
                        + "ou entre para guardar seu progresso no banco.");
                modelo.put("versao", "0.2.0");
                modelo.put("modos", List.of(Modo.values()));
                Paginas.render(ctx, "inicio", modelo);
            });

            mapa.registrar(config.routes);
            jogo.registrar(config.routes);
            autenticacao.registrar(config.routes);
        });
    }

    /**
     * Templates ficam em {@code src/main/resources/templates}, com extensão
     * {@code .html}. O cache fica desligado para editar o HTML sem reiniciar
     * o servidor; a decisão para produção entra na etapa 10.
     */
    private static JavalinThymeleaf thymeleaf() {
        ClassLoaderTemplateResolver resolvedor = new ClassLoaderTemplateResolver();
        resolvedor.setPrefix("templates/");
        resolvedor.setSuffix(".html");
        resolvedor.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resolvedor.setTemplateMode(TemplateMode.HTML);
        resolvedor.setCacheable(false);

        TemplateEngine motor = new TemplateEngine();
        motor.setTemplateResolver(resolvedor);
        return new JavalinThymeleaf(motor);
    }

    /**
     * Lê a porta de {@code PORT}; sem a variável, usa {@link #PORTA_PADRAO}.
     */
    private static int porta() {
        String valor = System.getenv("PORT");
        if (valor == null || valor.isBlank()) {
            return PORTA_PADRAO;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("PORT inválida: " + valor, e);
        }
    }
}
