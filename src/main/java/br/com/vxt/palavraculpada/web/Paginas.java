package br.com.vxt.palavraculpada.web;

import io.javalin.http.Context;

import java.util.Map;

/**
 * Ponto único de renderização de páginas.
 *
 * <p>O {@code ctx.render()} do Javalin define {@code text/html} sem charset,
 * embora os templates sejam UTF-8. Centralizar aqui evita repetir a correção em
 * cada rota (D9).</p>
 */
public final class Paginas {

    private Paginas() {
        // classe utilitária: não deve ser instanciada
    }

    /** Renderiza o template e garante o charset no Content-Type. */
    public static void render(Context ctx, String template, Map<String, Object> modelo) {
        ctx.render(template, modelo);
        ctx.contentType("text/html; charset=UTF-8");
    }
}
