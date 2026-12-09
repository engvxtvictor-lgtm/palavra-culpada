package br.com.vxt.palavraculpada.jogo;

import java.util.List;
import java.util.Optional;

/**
 * Fonte das fases do jogo.
 *
 * <p>O mapa precisa dos cabeçalhos de todas as fases, mesmo antes de o conteúdo
 * estar carregado. Já a partida só abre uma fase que existe de verdade
 * ({@link #buscar(int)}). Na etapa 9 a implementação passa a ler do PostgreSQL;
 * até lá, {@link FasesDemo} fornece o tutorial e a fase 1.</p>
 */
public interface CatalogoFases {

    /** Fase completa, com narrativa e quatro pistas. */
    Optional<Fase> buscar(int numero);

    /** Cabeçalhos de todas as fases, em ordem crescente de número. */
    List<FaseResumo> listar();

    /** {@code true} quando a fase já tem narrativa e pistas carregadas. */
    default boolean temConteudo(int numero) {
        return buscar(numero).isPresent();
    }
}
