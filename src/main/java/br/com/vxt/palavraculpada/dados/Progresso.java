package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Modo;

import java.time.Instant;

/**
 * Uma vitória registrada.
 *
 * <p>Há no máximo uma linha por usuário, fase e modo. {@code concluidoEm} é a
 * primeira vitória; {@code tentativasUsadas} guarda o melhor resultado.</p>
 */
public record Progresso(long usuarioId, int faseNumero, Modo modo, int tentativasUsadas, Instant concluidoEm) {
}
