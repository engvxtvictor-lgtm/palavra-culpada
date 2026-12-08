package br.com.vxt.palavraculpada.jogo;

/**
 * Uma letra já avaliada, pronta para o template: o caractere e a classe CSS da
 * cor correspondente.
 *
 * @param letra  letra em maiúsculas, sem acento
 * @param classe {@code certa}, {@code presente} ou {@code ausente}
 */
public record Celula(String letra, String classe) {

    /** Leitura amigável para o template. */
    public String getLetra() {
        return letra;
    }

    /** Leitura amigável para o template. */
    public String getClasse() {
        return classe;
    }
}
