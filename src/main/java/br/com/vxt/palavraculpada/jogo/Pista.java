package br.com.vxt.palavraculpada.jogo;

/**
 * Uma pista da fase e a palavra-resposta correspondente.
 *
 * @param texto    pista exibida ao jogador, em pt-BR
 * @param resposta forma acentuada da resposta, usada na revelação final
 */
public record Pista(String texto, String resposta) {

    public Pista {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("texto da pista não pode ser vazio");
        }
        if (resposta == null || resposta.isBlank()) {
            throw new IllegalArgumentException("resposta da pista não pode ser vazia");
        }
    }
}
