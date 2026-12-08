package br.com.vxt.palavraculpada.jogo;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Uma fase do jogo: número, título, trecho de narrativa e quatro pistas.
 *
 * <p>A fase valida o próprio conteúdo ao ser criada: as quatro pistas precisam
 * existir, cada resposta precisa ter 5 letras e não pode haver resposta
 * repetida dentro da mesma fase (RN-01 e RN-06).</p>
 *
 * @param numero    número da fase (0 = tutorial)
 * @param titulo    título curto
 * @param narrativa trecho de história exibido antes do tabuleiro
 * @param pistas    exatamente quatro pistas, da mais direta para a mais oblíqua
 */
public record Fase(int numero, String titulo, String narrativa, List<Pista> pistas) {

    public Fase {
        if (numero < 0) {
            throw new IllegalArgumentException("número da fase não pode ser negativo");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("título da fase não pode ser vazio");
        }
        if (narrativa == null || narrativa.isBlank()) {
            throw new IllegalArgumentException("narrativa da fase não pode ser vazia");
        }
        if (pistas == null || pistas.size() != 4) {
            throw new IllegalArgumentException("cada fase precisa de exatamente 4 pistas");
        }
        pistas = List.copyOf(pistas);

        Set<String> respostas = new HashSet<>();
        for (Pista pista : pistas) {
            String normalizada = Normalizador.normalizar(pista.resposta());
            if (normalizada.length() != Dicionario.TAMANHO_PALAVRA) {
                throw new IllegalArgumentException(
                        "resposta \"" + pista.resposta() + "\" não tem "
                                + Dicionario.TAMANHO_PALAVRA + " letras");
            }
            if (!respostas.add(normalizada)) {
                throw new IllegalArgumentException("resposta repetida na fase: " + pista.resposta());
            }
        }
    }

    /**
     * Pistas usadas por um modo: Fácil = 1, Médio = 1 e 2, Difícil = 1 a 4.
     *
     * @param modo modo de jogo
     * @return as primeiras pistas na ordem
     */
    public List<Pista> pistasDoModo(Modo modo) {
        return pistas.subList(0, modo.getPalavras());
    }
}
