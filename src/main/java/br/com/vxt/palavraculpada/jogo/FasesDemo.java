package br.com.vxt.palavraculpada.jogo;

import java.util.List;
import java.util.Optional;

/**
 * Fases disponíveis antes da etapa 9.
 *
 * <p>É conteúdo provisório: a fase 1 da bíblia da história, usada para provar o
 * fluxo de jogo. Na etapa 9 o conteúdo passa a vir do banco e esta classe sai.
 * Lembrando: cenário e conteúdo contêm spoilers — ver {@code docs/historia.md}.</p>
 */
public final class FasesDemo {

    private static final Fase FASE_1 = new Fase(
            1,
            "A cliente",
            "Sete da manhã. Uma mulher de casaco molhado espera na recepção com um envelope "
                    + "amarelado nas mãos. Ela não diz o nome; diz apenas que o caso tem vinte anos.",
            List.of(
                    new Pista("Chegou sem remetente, com selo de vinte anos e uma palavra datilografada.", "CARTA"),
                    new Pista("O que mantém uma cidade pequena calada por duas décadas.", "PAVOR"),
                    new Pista("Lugar onde a água não devolve o que recebe.", "AÇUDE"),
                    new Pista("O que Damião pagou sem ter feito nada.", "PREÇO")
            )
    );

    private FasesDemo() {
        // classe utilitária: não deve ser instanciada
    }

    /**
     * Busca uma fase pelo número.
     *
     * @param numero número da fase
     * @return a fase, se existir no conteúdo provisório
     */
    public static Optional<Fase> buscar(int numero) {
        return numero == FASE_1.numero() ? Optional.of(FASE_1) : Optional.empty();
    }
}
