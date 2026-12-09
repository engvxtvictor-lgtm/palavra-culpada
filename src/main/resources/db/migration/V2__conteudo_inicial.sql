-- Etapa 8: conteúdo inicial para o progresso persistido.
--
-- O progresso tem chave estrangeira para fases.numero. Enquanto a etapa 9 não
-- carrega as 101 fases, o banco precisa das linhas do tutorial (0) e da fase 1
-- para que um jogador logado consiga registrar vitória. O texto é o mesmo de
-- FasesDemo; a etapa 9 consolida o conteúdo completo no banco.

INSERT INTO fases (numero, ato, titulo, narrativa) VALUES
(0, NULL, 'Caderno de campo',
 'O caderno de Nara abre numa página rabiscada: toda evidência tem cinco letras, e toda palavra esconde uma intenção. Antes de encarar Corvo Alto, ela revisa as cores e a regra das letras repetidas — verde é posição certa, amarelo é letra presente fora de lugar, cinza é ausência.'),
(1, 1, 'A cliente',
 'Sete da manhã. Uma mulher de casaco molhado espera na recepção com um envelope amarelado nas mãos. Ela não diz o nome; diz apenas que o caso tem vinte anos.');

INSERT INTO pistas (fase_numero, ordem, texto, palavra) VALUES
(0, 1, 'A cor da letra que está no lugar certo e encerra a dúvida.', 'VERDE'),
(0, 2, 'O que a letra amarela fez: existe na palavra, mas em outra posição.', 'TROCA'),
(0, 3, 'A cor da letra que não pertence à palavra.', 'CINZA'),
(0, 4, 'O que a mesma letra forma quando aparece duas vezes e precisa ser contada duas vezes.', 'DUPLA'),
(1, 1, 'Chegou sem remetente, com selo de vinte anos e uma palavra datilografada.', 'CARTA'),
(1, 2, 'O que mantém uma cidade pequena calada por duas décadas.', 'PAVOR'),
(1, 3, 'Lugar onde a água não devolve o que recebe.', 'AÇUDE'),
(1, 4, 'O que Damião pagou sem ter feito nada.', 'PREÇO');
