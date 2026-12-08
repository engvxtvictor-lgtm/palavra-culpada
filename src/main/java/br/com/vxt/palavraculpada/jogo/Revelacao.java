package br.com.vxt.palavraculpada.jogo;

/**
 * Par pista/resposta exibido depois do fim da partida.
 */
public record Revelacao(String pista, String resposta) {

    /** Leitura amigável para o template. */
    public String getPista() {
        return pista;
    }

    /** Leitura amigável para o template. */
    public String getResposta() {
        return resposta;
    }
}
