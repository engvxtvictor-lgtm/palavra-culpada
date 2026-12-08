package br.com.vxt.palavraculpada.servico;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Hash e verificação de senhas com BCrypt.
 *
 * <p>O custo padrão da aplicação é 12 (a decisão D15). Os testes usam um custo
 * menor para não deixar a suíte lenta, mas o valor de produção continua sendo
 * verificado por teste. O mínimo aceito é 4, o mínimo do próprio BCrypt; na
 * aplicação, a senha sempre é gerada com {@link #CUSTO_PADRAO}.</p>
 */
public final class SenhaBcrypt {

    /** Custo padrão: 2^12 iterações. */
    public static final int CUSTO_PADRAO = 12;

    private final int custo;

    public SenhaBcrypt(int custo) {
        if (custo < 4 || custo > 16) {
            throw new IllegalArgumentException("custo do BCrypt deve ficar entre 4 e 16: " + custo);
        }
        this.custo = custo;
    }

    /** Gera um hash novo, com salt aleatório. */
    public String gerar(String senha) {
        return BCrypt.withDefaults().hashToString(custo, senha.toCharArray());
    }

    /**
     * Confere a senha contra o hash. Hash corrompido ou em formato desconhecido
     * devolve {@code false}, nunca derruba a requisição.
     */
    public boolean confere(String senha, String hash) {
        if (senha == null || hash == null || hash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.verifyer().verify(senha.toCharArray(), hash).verified;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
