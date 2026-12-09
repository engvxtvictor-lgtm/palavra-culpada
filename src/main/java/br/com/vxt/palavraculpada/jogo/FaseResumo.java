package br.com.vxt.palavraculpada.jogo;

/**
 * Cabeçalho de uma fase para o mapa: número, título e ato.
 *
 * <p>É o que dá para mostrar sem carregar narrativa e pistas. O ato {@code 0}
 * identifica o tutorial; as fases 1–100 se dividem em quatro atos de 25 (D1).</p>
 *
 * @param numero número da fase (0 a 100)
 * @param titulo título curto exibido no mapa
 * @param ato    ato da história (1 a 4) ou 0 para o tutorial
 */
public record FaseResumo(int numero, String titulo, int ato) {

    public FaseResumo {
        if (numero < 0 || numero > 100) {
            throw new IllegalArgumentException("fase fora de 0–100: " + numero);
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("título da fase não pode ser vazio");
        }
        int atoEsperado = numero == 0 ? 0 : (numero - 1) / 25 + 1;
        if (ato != atoEsperado) {
            throw new IllegalArgumentException(
                    "ato incoerente para a fase " + numero + ": " + ato + " (esperado " + atoEsperado + ")");
        }
    }
}
