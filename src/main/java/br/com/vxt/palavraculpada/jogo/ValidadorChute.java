package br.com.vxt.palavraculpada.jogo;

import java.util.Objects;
import java.util.Optional;

/**
 * Valida um chute antes de ele virar jogada.
 *
 * <p>Diferente do {@link Avaliador}, que lança exceção em entrada inválida, aqui
 * a entrada vem do jogador: o resultado é um {@link Optional} com o motivo da
 * recusa, para a tela mostrar a mensagem sem consumir tentativa (RF-06).</p>
 */
public final class ValidadorChute {

    private ValidadorChute() {
        // classe utilitária: não deve ser instanciada
    }

    /**
     * Valida o chute.
     *
     * <p>Ordem das checagens: vazio, tamanho, caracteres, dicionário. O chute
     * é normalizado antes de qualquer comparação.</p>
     *
     * @param chute      texto digitado pelo jogador
     * @param dicionario dicionário usado na checagem
     * @return {@link Optional#empty()} se o chute é válido; o motivo da recusa
     *         caso contrário
     * @throws NullPointerException se o dicionário for nulo
     */
    public static Optional<ErroChute> validar(String chute, Dicionario dicionario) {
        Objects.requireNonNull(dicionario, "dicionário não pode ser nulo");

        if (chute == null || chute.isBlank()) {
            return Optional.of(ErroChute.VAZIO);
        }

        String normalizado = Normalizador.normalizar(chute);
        if (normalizado.length() != Dicionario.TAMANHO_PALAVRA) {
            return Optional.of(ErroChute.TAMANHO);
        }

        for (int i = 0; i < normalizado.length(); i++) {
            if (!Character.isLetter(normalizado.charAt(i))) {
                return Optional.of(ErroChute.NAO_ALFABETICO);
            }
        }

        if (!dicionario.contem(normalizado)) {
            return Optional.of(ErroChute.FORA_DO_DICIONARIO);
        }

        return Optional.empty();
    }
}
