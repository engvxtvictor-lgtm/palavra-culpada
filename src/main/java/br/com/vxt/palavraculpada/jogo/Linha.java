package br.com.vxt.palavraculpada.jogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma tentativa já enviada: o chute normalizado e uma cor por letra.
 */
public record Linha(String chute, List<Cor> cores) {

    public Linha {
        if (chute == null || chute.isBlank()) {
            throw new IllegalArgumentException("chute da linha não pode ser vazio");
        }
        if (cores == null || cores.size() != chute.length()) {
            throw new IllegalArgumentException("a linha precisa de uma cor por letra do chute");
        }
        cores = List.copyOf(cores);
    }

    /** Leitura amigável para o template. */
    public String getChute() {
        return chute;
    }

    /** Leitura amigável para o template. */
    public List<Cor> getCores() {
        return cores;
    }

    /**
     * Junta letra e cor, uma célula por posição, para o template não precisar
     * indexar duas listas ao mesmo tempo.
     */
    public List<Celula> getCelulas() {
        List<Celula> celulas = new ArrayList<>(chute.length());
        for (int i = 0; i < chute.length(); i++) {
            celulas.add(new Celula(String.valueOf(chute.charAt(i)), cores.get(i).getClasse()));
        }
        return List.copyOf(celulas);
    }
}
