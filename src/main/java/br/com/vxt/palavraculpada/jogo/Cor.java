package br.com.vxt.palavraculpada.jogo;

/**
 * Resultado da comparação de uma letra do chute com a palavra-resposta.
 */
public enum Cor {

    /** Letra existe na resposta e está na posição do chute (verde). */
    CERTA("certa"),

    /** Letra existe na resposta, mas em outra posição, e ainda havia ocorrência sobrando (amarelo). */
    PRESENTE("presente"),

    /** Letra não existe na resposta, ou todas as ocorrências já foram consumidas (cinza). */
    AUSENTE("ausente");

    private final String classe;

    Cor(String classe) {
        this.classe = classe;
    }

    /** Classe CSS usada pelo tabuleiro. */
    public String getClasse() {
        return classe;
    }
}
