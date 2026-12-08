package br.com.vxt.palavraculpada.dados;

import java.time.Instant;

/**
 * Conta de jogador como está no banco.
 *
 * <p>A senha nunca aparece aqui em texto puro: {@code senhaHash} é o BCrypt
 * gerado na etapa 7.</p>
 *
 * @param id          chave primária
 * @param nomeUsuario login em minúsculas
 * @param senhaHash   hash BCrypt da senha
 * @param criadoEm    instante do cadastro
 */
public record Usuario(long id, String nomeUsuario, String senhaHash, Instant criadoEm) {
}
