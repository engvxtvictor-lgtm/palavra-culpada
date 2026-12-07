package br.com.vxt.palavraculpada;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinThymeleaf;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Ponto de entrada e configuracao do Javalin.
 *
 * <p>Na etapa 1 a aplicação tem uma única rota ({@code GET /}) e serve os
 * arquivos de {@code src/main/resources/public}. As regras do jogo ainda não
 * existem: o objetivo é provar que Maven, Javalin e Thymeleaf conversam.</p>
 */
public final class App {

    /** Porta usada quando a variável de ambiente PORT não está definida. */
    public static final int PORTA_PADRAO = 7070;

    private App() {
        // classe utilitária: não deve ser instanciada
    }

    public static void main(String[] args) {
        createApp().start();
    }

    /**
     * Monta a aplicação sem iniciá-la. O {@code main} chama {@code start()};
     * os testes chamam {@code start(0)} para usar uma porta livre.
     */
    public static Javalin createApp() {
        return Javalin.create(config -> {
            config.jetty.port = porta();

            config.fileRenderer(thymeleaf());

            // /public na classpath é servido a partir da raiz: /css/estilo.css
            config.staticFiles.add("/public", Location.CLASSPATH);

            config.routes.get("/", ctx -> {
                Map<String, Object> modelo = Map.of(
                        "titulo", "Palavra Culpada",
                        "subtitulo", "Um caso em cinco letras",
                        "mensagem", "O esqueleto está no ar. O Javalin subiu, o Maven resolveu as "
                                + "dependências e o Thymeleaf renderizou esta página no servidor.",
                        "versao", "0.1.0",
                        "modos", modos()
                );
                ctx.render("inicio", modelo);
                // O render() do Javalin define "text/html" sem charset; o HTML é UTF-8.
                ctx.contentType("text/html; charset=UTF-8");
            });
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

    private static List<Map<String, Object>> modos() {
        return List.of(
                Map.<String, Object>of(
                        "nome", "Fácil",
                        "variante", "Clássico",
                        "palavras", 1,
                        "tentativas", 6,
                        "pistas", "1"
                ),
                Map.<String, Object>of(
                        "nome", "Médio",
                        "variante", "Dueto",
                        "palavras", 2,
                        "tentativas", 7,
                        "pistas", "1 e 2"
                ),
                Map.<String, Object>of(
                        "nome", "Difícil",
                        "variante", "Quarteto",
                        "palavras", 4,
                        "tentativas", 9,
                        "pistas", "1 a 4"
                )
        );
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
