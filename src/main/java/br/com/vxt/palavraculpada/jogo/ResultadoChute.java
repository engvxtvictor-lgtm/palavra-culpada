package br.com.vxt.palavraculpada.jogo;

import java.util.List;

/**
 * Resultado de uma tentativa de chute.
 *
 * <p>Um chute inválido não consome tentativa; um chute aceito é avaliado contra
 * todos os tabuleiros ainda não resolvidos e consome exatamente uma tentativa.</p>
 */
public sealed interface ResultadoChute {

    /** O chute foi recusado antes de virar jogada. */
    record Invalido(ErroChute motivo) implements ResultadoChute {

        public Invalido {
            if (motivo == null) {
                throw new IllegalArgumentException("motivo da recusa não pode ser nulo");
            }
        }
    }

    /**
     * O chute foi aceito.
     *
     * @param resolvidasAgora pistas descobertas nesta tentativa (pode ser vazio)
     * @param vitoria         todas as palavras da partida foram descobertas
     * @param derrota         as tentativas acabaram com palavra pendente
     */
    record Aceito(List<Pista> resolvidasAgora, boolean vitoria, boolean derrota) implements ResultadoChute {

        public Aceito {
            resolvidasAgora = List.copyOf(resolvidasAgora);
        }
    }
}
