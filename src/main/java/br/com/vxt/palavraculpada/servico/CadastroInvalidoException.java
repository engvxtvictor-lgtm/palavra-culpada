package br.com.vxt.palavraculpada.servico;

import java.util.List;

/**
 * Erros de formulário do cadastro, já em pt-BR.
 *
 * <p>O controlador mostra a lista na tela e devolve 422; nada vira HTTP 500.</p>
 */
public final class CadastroInvalidoException extends RuntimeException {

    private final List<String> erros;

    public CadastroInvalidoException(List<String> erros) {
        super(String.join(" ", erros));
        this.erros = List.copyOf(erros);
    }

    public List<String> erros() {
        return erros;
    }
}
