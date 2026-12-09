package br.com.vxt.palavraculpada.jogo;

/**
 * Estado de um modo dentro de uma fase do mapa.
 *
 * @param modo       modo de jogo
 * @param status     bloqueado, liberado ou concluído
 * @param tentativas melhor número de tentativas; {@code 0} quando não concluído
 */
public record MapaModo(Modo modo, StatusModo status, int tentativas) {

    public MapaModo {
        if (modo == null) {
            throw new IllegalArgumentException("modo não pode ser nulo");
        }
        if (status == null) {
            throw new IllegalArgumentException("status não pode ser nulo");
        }
        if (tentativas < 0) {
            throw new IllegalArgumentException("tentativas não pode ser negativo");
        }
        if (status != StatusModo.CONCLUIDO && tentativas != 0) {
            throw new IllegalArgumentException("tentativas só existe para modo concluído");
        }
    }

    public boolean isBloqueado() {
        return status == StatusModo.BLOQUEADO;
    }

    public boolean isConcluido() {
        return status == StatusModo.CONCLUIDO;
    }
}
