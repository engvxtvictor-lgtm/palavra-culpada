package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Modo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Progresso em memória, usado pelos testes de HTTP e pelo app sem banco.
 *
 * <p>Mesma semântica do {@link ProgressoRepositorio}: uma linha por usuário,
 * fase e modo; a data da primeira vitória é mantida e o menor número de
 * tentativas prevalece. Nada é persistido entre reinícios.</p>
 */
public final class RepositorioProgressoMemoria implements RepositorioProgresso {

    private final Map<Chave, Progresso> registros = new HashMap<>();

    @Override
    public synchronized void registrarVitoria(long usuarioId, int faseNumero, Modo modo, int tentativasUsadas) {
        if (tentativasUsadas < 1) {
            throw new IllegalArgumentException("tentativas usadas precisa ser pelo menos 1");
        }
        Chave chave = new Chave(usuarioId, faseNumero, modo);
        Progresso atual = registros.get(chave);
        if (atual == null) {
            registros.put(chave, new Progresso(usuarioId, faseNumero, modo, tentativasUsadas, Instant.now()));
        } else {
            registros.put(chave, new Progresso(
                    usuarioId, faseNumero, modo,
                    Math.min(atual.tentativasUsadas(), tentativasUsadas),
                    atual.concluidoEm()));
        }
    }

    @Override
    public synchronized boolean concluiu(long usuarioId, int faseNumero, Modo modo) {
        return registros.containsKey(new Chave(usuarioId, faseNumero, modo));
    }

    @Override
    public synchronized List<Progresso> listarDoUsuario(long usuarioId) {
        List<Progresso> lista = new ArrayList<>();
        for (Progresso progresso : registros.values()) {
            if (progresso.usuarioId() == usuarioId) {
                lista.add(progresso);
            }
        }
        lista.sort(Comparator.comparingInt(Progresso::faseNumero)
                .thenComparing(progresso -> progresso.modo().ordinal()));
        return List.copyOf(lista);
    }

    @Override
    public synchronized long contarVitorias(long usuarioId) {
        return registros.values().stream()
                .filter(progresso -> progresso.usuarioId() == usuarioId)
                .count();
    }

    private record Chave(long usuarioId, int faseNumero, Modo modo) {
    }
}
