package br.com.vxt.palavraculpada.servico;

import br.com.vxt.palavraculpada.jogo.Modo;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Progresso guardado na sessão do visitante (ou em memória, nos testes).
 *
 * <p>Não é persistido: reiniciar o servidor, sair da conta ou perder a sessão
 * apaga o progresso do visitante. Quem quer guardar precisa entrar (RF-12).</p>
 */
public final class ProgressoEmMemoria implements ProgressoJogador {

    private final Map<Integer, Map<Modo, Integer>> vitorias;

    public ProgressoEmMemoria() {
        this(new HashMap<>());
    }

    /**
     * Usa um mapa já existente — é assim que a sessão do Javalin continua vendo
     * o que o visitante venceu entre uma requisição e outra.
     */
    public ProgressoEmMemoria(Map<Integer, Map<Modo, Integer>> vitorias) {
        this.vitorias = Objects.requireNonNull(vitorias, "mapa de vitórias não pode ser nulo");
    }

    @Override
    public synchronized boolean concluiu(int fase, Modo modo) {
        return tentativas(fase, modo) > 0;
    }

    @Override
    public synchronized int tentativas(int fase, Modo modo) {
        Map<Modo, Integer> daFase = vitorias.get(fase);
        return daFase == null ? 0 : daFase.getOrDefault(modo, 0);
    }

    @Override
    public synchronized void registrarVitoria(int fase, Modo modo, int usadas) {
        if (fase < 0) {
            throw new IllegalArgumentException("fase não pode ser negativa");
        }
        if (modo == null) {
            throw new IllegalArgumentException("modo não pode ser nulo");
        }
        if (usadas < 1) {
            throw new IllegalArgumentException("tentativas usadas precisa ser pelo menos 1");
        }
        vitorias.computeIfAbsent(fase, chave -> new EnumMap<>(Modo.class))
                .merge(modo, usadas, Math::min);
    }

    @Override
    public synchronized long totalVitorias() {
        return vitorias.values().stream().mapToInt(Map::size).sum();
    }
}
