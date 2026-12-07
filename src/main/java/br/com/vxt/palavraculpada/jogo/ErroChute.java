package br.com.vxt.palavraculpada.jogo;

/**
 * Motivos pelos quais um chute pode ser recusado antes de consumir tentativa.
 */
public enum ErroChute {

    /** Nada foi digitado. */
    VAZIO("Digite uma palavra."),

    /** A palavra não tem exatamente 5 letras. */
    TAMANHO("A palavra precisa ter exatamente 5 letras."),

    /** A palavra tem número, espaço interno ou símbolo. */
    NAO_ALFABETICO("Use só letras, sem números, espaços ou símbolos."),

    /** A palavra tem 5 letras, mas não existe no dicionário. */
    FORA_DO_DICIONARIO("Essa palavra não está no dicionário.");

    private final String mensagem;

    ErroChute(String mensagem) {
        this.mensagem = mensagem;
    }

    /** Mensagem pronta para exibir ao jogador. */
    public String mensagem() {
        return mensagem;
    }
}
