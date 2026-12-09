package br.com.vxt.palavraculpada.web;

import br.com.vxt.palavraculpada.dados.RepositorioProgresso;
import br.com.vxt.palavraculpada.jogo.Modo;
import br.com.vxt.palavraculpada.servico.ProgressoDoBanco;
import br.com.vxt.palavraculpada.servico.ProgressoEmMemoria;
import br.com.vxt.palavraculpada.servico.ProgressoJogador;
import io.javalin.http.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * Decide de onde vem o progresso de quem está jogando agora.
 *
 * <p>Jogador logado: progresso no PostgreSQL, recarregado a cada requisição.
 * Visitante: progresso num mapa preso à sessão, perdido ao fechar o navegador
 * ou entrar na conta (RF-12). O jogo e o mapa só veem a interface
 * {@link ProgressoJogador}, sem saber a diferença.</p>
 */
public final class Progressos {

    private static final String VISITANTE = "progressoVisitante";

    private final RepositorioProgresso repositorio;

    public Progressos(RepositorioProgresso repositorio) {
        this.repositorio = repositorio;
    }

    /** Progresso do jogador da requisição atual. */
    public ProgressoJogador de(Context ctx) {
        Long usuarioId = SessaoUsuario.id(ctx);
        if (usuarioId != null) {
            return new ProgressoDoBanco(repositorio, usuarioId);
        }
        return new ProgressoEmMemoria(vitoriasDoVisitante(ctx));
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Map<Modo, Integer>> vitoriasDoVisitante(Context ctx) {
        Map<Integer, Map<Modo, Integer>> vitorias = ctx.sessionAttribute(VISITANTE);
        if (vitorias == null) {
            vitorias = new HashMap<>();
            ctx.sessionAttribute(VISITANTE, vitorias);
        }
        return vitorias;
    }
}
