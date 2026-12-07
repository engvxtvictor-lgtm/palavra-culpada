package br.com.vxt.palavraculpada.jogo;

/**
 * Resultado da comparação de uma letra do chute com a palavra-resposta.
 */
public enum Cor {

    /** Letra existe na resposta e está na posição do chute (verde). */
    CERTA,

    /** Letra existe na resposta, mas em outra posição, e ainda havia ocorrência sobrando (amarelo). */
    PRESENTE,

    /** Letra não existe na resposta, ou todas as ocorrências já foram consumidas (cinza). */
    AUSENTE
}
