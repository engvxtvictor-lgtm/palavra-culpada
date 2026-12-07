package br.com.vxt.palavraculpada.jogo;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Reduz uma palavra à forma usada na comparação do jogo.
 *
 * <p>Regras (RN-02): remove acentos, transforma {@code ç} em {@code c}, tira
 * espaços das pontas e converte para maiúsculas. A forma original acentuada é
 * preservada em outro lugar para a exibição; aqui só interessa a forma
 * comparável.</p>
 *
 * <p>Exemplos: {@code ação -> ACAO}, {@code Coração -> CORACAO},
 * {@code "  culpa " -> CULPA}.</p>
 */
public final class Normalizador {

    private Normalizador() {
        // classe utilitária: não deve ser instanciada
    }

    /**
     * Normaliza o texto recebido.
     *
     * @param texto palavra digitada ou palavra-resposta
     * @return a forma comparável, em maiúsculas e sem acentos
     * @throws IllegalArgumentException se {@code texto} for {@code null}
     */
    public static String normalizar(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("texto não pode ser nulo");
        }

        // NFD separa a letra do acento; \p{M} remove os acentos (marcas combinantes).
        // A cedilha também é uma marca combinante, então "ç" vira "c" de graça.
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");

        return semAcento.trim().toUpperCase(Locale.ROOT);
    }
}
