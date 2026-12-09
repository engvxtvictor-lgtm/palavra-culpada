package br.com.vxt.palavraculpada.jogo;

/** Estado de um modo de uma fase para o mapa. */
public enum StatusModo {

    /** Ainda não é possível jogar: falta vencer o modo anterior ou a fase anterior. */
    BLOQUEADO("bloqueado"),

    /** Pode jogar, mas ainda não há vitória registrada. */
    LIBERADO("liberado"),

    /** Já vencido; continua jogável e mostra a melhor tentativa. */
    CONCLUIDO("concluído");

    private final String rotulo;

    StatusModo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
