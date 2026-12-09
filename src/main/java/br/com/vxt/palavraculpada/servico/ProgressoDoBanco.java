package br.com.vxt.palavraculpada.servico;

import br.com.vxt.palavraculpada.dados.Progresso;
import br.com.vxt.palavraculpada.dados.RepositorioProgresso;
import br.com.vxt.palavraculpada.jogo.Modo;

import java.util.HashMap;
import java.util.Map;

/**
 * Progresso de um jogador autenticado, carregado do PostgreSQL.
 *
 * <p>A lista é lida uma vez por requisição — no máximo 303 linhas — e mantida
 * em memória durante a montagem do mapa ou da partida. Registrar uma vitória
 * também atualiza essa cópia, para o desbloqueio seguinte valer na mesma
 * requisição.</p>
 */
public final class ProgressoDoBanco implements ProgressoJogador {

    private final RepositorioProgresso repositorio;
    private final long usuarioId;
    private final Map<Chave, Integer> tentativas = new HashMap<>();

    public ProgressoDoBanco(RepositorioProgresso repositorio, long usuarioId) {
        this.repositorio = repositorio;
        this.usuarioId = usuarioId;
        for (Progresso progresso : repositorio.listarDoUsuario(usuarioId)) {
            tentativas.put(new Chave(progresso.faseNumero(), progresso.modo()), progresso.tentativasUsadas());
        }
    }

    @Override
    public boolean concluiu(int fase, Modo modo) {
        return tentativas.containsKey(new Chave(fase, modo));
    }

    @Override
    public int tentativas(int fase, Modo modo) {
        return tentativas.getOrDefault(new Chave(fase, modo), 0);
    }

    @Override
    public void registrarVitoria(int fase, Modo modo, int usadas) {
        repositorio.registrarVitoria(usuarioId, fase, modo, usadas);
        tentativas.merge(new Chave(fase, modo), usadas, Math::min);
    }

    @Override
    public long totalVitorias() {
        return tentativas.size();
    }

    private record Chave(int fase, Modo modo) {
    }
}
