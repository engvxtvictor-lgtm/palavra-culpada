package br.com.vxt.palavraculpada.web;

import io.javalin.http.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * Ponto único de renderização de páginas.
 *
 * <p>Além do charset (D9), todo template recebe o token CSRF e o nome do
 * jogador logado. Assim nenhum formulário esquece o campo oculto e o cabeçalho
 * sabe se mostra "Entrar" ou "Minha conta".</p>
 */
public final class Paginas {

    private Paginas() {
        // classe utilitária: não deve ser instanciada
    }

    /** Renderiza o template e garante o charset no Content-Type. */
    public static void render(Context ctx, String template, Map<String, Object> modelo) {
        Map<String, Object> dados = new HashMap<>(modelo);
        dados.put("csrf", Csrf.token(ctx));
        dados.put("usuario", SessaoUsuario.nome(ctx));
        dados.put("logado", SessaoUsuario.estaLogado(ctx));

        ctx.render(template, dados);
        ctx.contentType("text/html; charset=UTF-8");
    }
}
