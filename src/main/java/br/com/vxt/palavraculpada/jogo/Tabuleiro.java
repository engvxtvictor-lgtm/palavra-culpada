package br.com.vxt.palavraculpada.jogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tabuleiro de uma palavra dentro da partida.
 *
 * <p>Ele conhece a pista e a resposta, mas o template só recebe pista e linhas
 * jogadas. A resposta só sai daqui pela revelação final, controlada pela
 * {@link Partida}.</p>
 */
public final class Tabuleiro {

    private final String pista;
    private final String respostaOriginal;
    private final String respostaNormalizada;
    private final List<Linha> linhas = new ArrayList<>();
    private boolean resolvida;

    Tabuleiro(String pista, String resposta) {
        this.pista = pista;
        this.respostaOriginal = resposta;
        this.respostaNormalizada = Normalizador.normalizar(resposta);
    }

    void adicionar(Linha linha) {
        if (resolvida) {
            throw new IllegalStateException("tabuleiro já resolvido não aceita novas linhas");
        }
        linhas.add(linha);
    }

    void resolver() {
        resolvida = true;
    }

    boolean corresponde(String chuteNormalizado) {
        return respostaNormalizada.equals(chuteNormalizado);
    }

    /** Texto da pista exibido ao jogador. */
    public String getPista() {
        return pista;
    }

    /** Linhas já jogadas, na ordem. */
    public List<Linha> getLinhas() {
        return Collections.unmodifiableList(linhas);
    }

    /** {@code true} quando a palavra foi descoberta. */
    public boolean isResolvida() {
        return resolvida;
    }

    String respostaOriginal() {
        return respostaOriginal;
    }
}
