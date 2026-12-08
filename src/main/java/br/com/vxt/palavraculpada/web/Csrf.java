package br.com.vxt.palavraculpada.web;

import io.javalin.http.Context;
import io.javalin.http.ForbiddenResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Token anti-CSRF por sessão.
 *
 * <p>Todo POST precisa enviar o campo {@code _csrf} com o valor guardado na
 * sessão. O token é aleatório (32 bytes), comparado em tempo constante, e é
 * renovado no login. Sem token, a requisição recebe 403.</p>
 */
public final class Csrf {

    private static final String CHAVE = "csrf";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Csrf() {
        // classe utilitária
    }

    /** Devolve o token da sessão, criando um na primeira chamada. */
    public static String token(Context ctx) {
        String token = ctx.sessionAttribute(CHAVE);
        if (token == null) {
            token = novoToken();
            ctx.sessionAttribute(CHAVE, token);
        }
        return token;
    }

    /** Renova o token (usado depois do login). */
    public static void renovar(Context ctx) {
        ctx.sessionAttribute(CHAVE, novoToken());
    }

    /** Valida o POST atual; chamado pelo filtro global. */
    public static void validar(Context ctx) {
        if (!"POST".equalsIgnoreCase(ctx.req().getMethod())) {
            return;
        }

        String esperado = ctx.sessionAttribute(CHAVE);
        String recebido = ctx.formParam("_csrf");
        if (esperado == null || recebido == null || !iguais(esperado, recebido)) {
            throw new ForbiddenResponse(
                    "Requisição recusada: formulário expirado ou sem token. Recarregue a página e tente de novo.");
        }
    }

    private static boolean iguais(String esperado, String recebido) {
        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                recebido.getBytes(StandardCharsets.UTF_8));
    }

    private static String novoToken() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
