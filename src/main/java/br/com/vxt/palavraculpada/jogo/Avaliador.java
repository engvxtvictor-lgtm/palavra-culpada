package br.com.vxt.palavraculpada.jogo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Compara um chute com a palavra-resposta e devolve uma cor por letra.
 *
 * <p>A comparação acontece em <strong>duas passadas</strong> (RN-03), que é o
 * que faz a regra de letras repetidas funcionar:</p>
 *
 * <ol>
 *   <li><strong>Verdes:</strong> percorre as posições e marca {@link Cor#CERTA}
 *       onde as letras coincidem. Para as demais posições, conta quantas
 *       ocorrências de cada letra da resposta sobraram.</li>
 *   <li><strong>Amarelos:</strong> percorre de novo as posições não verdes;
 *       se ainda há ocorrência sobrando daquela letra, marca
 *       {@link Cor#PRESENTE} e consome uma unidade. Caso contrário, marca
 *       {@link Cor#AUSENTE}.</li>
 * </ol>
 *
 * <p>Contar primeiro os verdes é essencial: em {@code ABRIR} contra
 * {@code ARARA}, o {@code A} da posição 1 já é verde, então o {@code A} das
 * posições 3 e 5 fica cinza — não sobra ocorrência para amarelo.</p>
 *
 * <p>O avaliador é genérico quanto ao tamanho (as duas palavras precisam ter o
 * mesmo comprimento). A regra de "sempre 5 letras" pertence à partida e ao
 * dicionário, não ao algoritmo.</p>
 */
public final class Avaliador {

    private Avaliador() {
        // classe utilitária: não deve ser instanciada
    }

    /**
     * Avalia um chute contra a palavra-resposta.
     *
     * <p>As duas palavras são normalizadas antes da comparação, então
     * {@code "ação"} e {@code "AÇÃO"} produzem o mesmo resultado.</p>
     *
     * @param chute   palavra digitada pelo jogador
     * @param resposta palavra que o jogador precisa descobrir
     * @return lista imutável de cores, na ordem das letras do chute
     * @throws IllegalArgumentException se alguma palavra for nula, vazia, tiver
     *         caractere não alfabético ou os tamanhos forem diferentes
     */
    public static List<Cor> avaliar(String chute, String resposta) {
        String chuteNormalizado = Normalizador.normalizar(chute);
        String respostaNormalizada = Normalizador.normalizar(resposta);

        exigirLetras(chuteNormalizado, "chute");
        exigirLetras(respostaNormalizada, "resposta");
        if (chuteNormalizado.length() != respostaNormalizada.length()) {
            throw new IllegalArgumentException(
                    "chute e resposta precisam ter o mesmo tamanho: "
                            + chuteNormalizado.length() + " != " + respostaNormalizada.length());
        }

        int tamanho = chuteNormalizado.length();
        Cor[] cores = new Cor[tamanho];

        // Passada 1: verdes e contagem do que sobrou na resposta.
        Map<Character, Integer> sobras = new HashMap<>();
        for (int i = 0; i < tamanho; i++) {
            char letraChute = chuteNormalizado.charAt(i);
            char letraResposta = respostaNormalizada.charAt(i);
            if (letraChute == letraResposta) {
                cores[i] = Cor.CERTA;
            } else {
                sobras.merge(letraResposta, 1, Integer::sum);
            }
        }

        // Passada 2: amarelos consumindo as sobras; o resto é cinza.
        for (int i = 0; i < tamanho; i++) {
            if (cores[i] != null) {
                continue;
            }
            char letra = chuteNormalizado.charAt(i);
            int restante = sobras.getOrDefault(letra, 0);
            if (restante > 0) {
                cores[i] = Cor.PRESENTE;
                sobras.put(letra, restante - 1);
            } else {
                cores[i] = Cor.AUSENTE;
            }
        }

        List<Cor> resultado = new ArrayList<>(tamanho);
        for (Cor cor : cores) {
            resultado.add(cor);
        }
        return List.copyOf(resultado);
    }

    private static void exigirLetras(String palavra, String campo) {
        if (palavra.isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        for (int i = 0; i < palavra.length(); i++) {
            if (!Character.isLetter(palavra.charAt(i))) {
                throw new IllegalArgumentException(
                        campo + " contém caractere não alfabético: '" + palavra.charAt(i) + "'");
            }
        }
    }
}
