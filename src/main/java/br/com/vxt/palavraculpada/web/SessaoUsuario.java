package br.com.vxt.palavraculpada.web;

import br.com.vxt.palavraculpada.dados.Usuario;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

/**
 * Sessão do jogador logado.
 *
 * <p>Guarda apenas id e nome. No login o identificador da sessão é trocado
 * (proteção contra fixação) e o token CSRF é renovado. O destino pedido antes
 * do login é lembrado para voltar à página original.</p>
 */
public final class SessaoUsuario {

    private static final String ID = "usuarioId";
    private static final String NOME = "usuarioNome";
    private static final String DESTINO = "destinoAposLogin";

    private SessaoUsuario() {
        // classe utilitária
    }

    /** Marca o jogador como logado, trocando o id da sessão. */
    public static void entrar(Context ctx, Usuario usuario) {
        ctx.req().getSession(true);
        ctx.req().changeSessionId();
        ctx.sessionAttribute(ID, usuario.id());
        ctx.sessionAttribute(NOME, usuario.nomeUsuario());
        Csrf.renovar(ctx);
    }

    public static boolean estaLogado(Context ctx) {
        return ctx.sessionAttribute(ID) != null;
    }

    public static Long id(Context ctx) {
        return ctx.sessionAttribute(ID);
    }

    public static String nome(Context ctx) {
        return ctx.sessionAttribute(NOME);
    }

    /** Invalida a sessão inteira (partidas em andamento inclusive). */
    public static void sair(Context ctx) {
        var sessao = ctx.req().getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
    }

    /**
     * Se não houver login, guarda o destino e redireciona para /login.
     *
     * @return {@code true} se o jogador está logado e a rota pode continuar
     */
    public static boolean exigirLogin(Context ctx) {
        if (estaLogado(ctx)) {
            return true;
        }
        String destino = ctx.path();
        String consulta = ctx.queryString();
        if (consulta != null && !consulta.isBlank()) {
            destino += "?" + consulta;
        }
        ctx.sessionAttribute(DESTINO, destino);
        ctx.redirect("/login", HttpStatus.SEE_OTHER);
        return false;
    }

    /**
     * Lê e apaga o destino guardado. Só aceita caminho local: começa com uma
     * barra e não com duas, para não virar redirecionamento aberto.
     */
    public static String consumirDestino(Context ctx) {
        String destino = ctx.consumeSessionAttribute(DESTINO);
        if (destino == null || !destino.startsWith("/") || destino.startsWith("//") || destino.contains("\\")) {
            return "/";
        }
        return destino;
    }
}
