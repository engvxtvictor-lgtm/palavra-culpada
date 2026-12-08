package br.com.vxt.palavraculpada;

import br.com.vxt.palavraculpada.dados.Banco;
import br.com.vxt.palavraculpada.dados.ConfiguracaoBanco;
import br.com.vxt.palavraculpada.jogo.Dicionario;
import br.com.vxt.palavraculpada.jogo.Modo;
import br.com.vxt.palavraculpada.web.JogoController;
import br.com.vxt.palavraculpada.web.Paginas;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinThymeleaf;
import jakarta.servlet.SessionTrackingMode;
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
 * <p>O {@code main} abre o pool do PostgreSQL e aplica as migrations antes de
 * subir o servidor. As regras ficam no pacote {@code jogo}; as rotas do jogo em
 * {@code web.JogoController}; o acesso ao banco em {@code dados}. O estado da
 * partida ainda vive na sessão até a etapa 7.</p>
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

        Javalin app = createApp();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            banco.close();
        }));
        app.start();
    }

    /**
     * Monta a aplicação sem iniciá-la. O {@code main} chama {@code start()};
     * os testes chamam {@code start(0)} para usar uma porta livre.
     */
    public static Javalin createApp() {
        JogoController jogo = new JogoController(Dicionario.doClasspath());

        return Javalin.create(config -> {
            config.jetty.port = porta();

            // Sessão só por cookie. Sem isso o Jetty reescreve URLs com
            // ";jsessionid=..." na primeira visita, e o link do CSS vira 404.
            config.jetty.modifyServletContextHandler(handler ->
                    handler.getSessionHandler()
                            .setSessionTrackingModes(Set.of(SessionTrackingMode.COOKIE)));

            config.fileRenderer(thymeleaf());

            // /public na classpath é servido a partir da raiz: /css/estilo.css
            config.staticFiles.add("/public", Location.CLASSPATH);

            config.routes.get("/", ctx -> {
                Map<String, Object> modelo = new HashMap<>();
                modelo.put("titulo", "Palavra Culpada");
                modelo.put("subtitulo", "Um caso em cinco letras");
                modelo.put("mensagem", "A primeira tela de jogo está no ar. "
                        + "A fase de demonstração usa conteúdo provisório; a história completa "
                        + "entra na etapa 9.");
                modelo.put("versao", "0.1.0");
                modelo.put("modos", List.of(Modo.values()));
                Paginas.render(ctx, "inicio", modelo);
            });

            jogo.registrar(config.routes);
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
