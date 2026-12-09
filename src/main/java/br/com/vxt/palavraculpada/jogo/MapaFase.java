package br.com.vxt.palavraculpada.jogo;

import java.util.List;

/**
 * Uma fase como aparece no mapa: cabeçalho, estado de liberação e os três modos.
 *
 * @param fase        número, título e ato
 * @param liberada    {@code true} quando a fase já pode ser aberta
 * @param temConteudo {@code true} quando narrativa e pistas já estão carregadas
 * @param modos       estado de Fácil, Médio e Difícil, nessa ordem
 */
public record MapaFase(FaseResumo fase, boolean liberada, boolean temConteudo, List<MapaModo> modos) {

    public MapaFase {
        if (fase == null) {
            throw new IllegalArgumentException("fase não pode ser nula");
        }
        if (modos == null || modos.size() != Modo.values().length) {
            throw new IllegalArgumentException("a fase do mapa precisa dos três modos");
        }
        modos = List.copyOf(modos);
    }

    public boolean isBloqueada() {
        return !liberada;
    }

    public boolean isConcluida() {
        return modos.stream().allMatch(MapaModo::isConcluido);
    }

    /** Quantos modos já foram vencidos. */
    public long getConcluidos() {
        return modos.stream().filter(MapaModo::isConcluido).count();
    }
}
