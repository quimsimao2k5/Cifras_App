# Sobre a Aplicação

A aplicação **Cifras** foi desenvolvida para tornar a elaboração de mensagens cifradas mais rápida, simples e menos propensa a erros.
Oferece também funcionalidades de decifração como, por exemplo, decifração automática de mensagens com os algoritmos capacitados na *app*.

#### Guia Rápido
- [Descrição das Funcionalidades](#descricao-do-funcionamento)
- [Descrição dos Algoritmos](#descricao-dos-algoritmos)
- [Autor](#autor)

<a id="descricao-do-funcionamento"></a>
## Descrição do Funcionamento

### Conceitos importantes

#### Cifras
Atualmente a aplicação disponibiliza **13** algoritmos de cifração, sendo que todos oferecem funcionalidade de cifrar e de decifrar mensagens.

Algoritmos simples (sem chave):
- Alfabeto Invertido
- Anagrama
- Caracol
- Caranguejo
- Metades
- Numeral
- Romano Árabe

Algoritmos com Chave:
- Alfabeto Transposto
- Data
- Horizontal
- Numeral com Chave
- Palavra Chave
- Passa Melros
- Vertical

#### Reconhecimento de Palavras
De modo a reconhecer palavras do alfabeto português, a app contém um reconhecedor de palavras, isto é um conjunto de palavras.
Este conjunto contém inicialmente cerca de 20 000 das palavras mais comuns do português europeu.
Para avaliar um texto, o reconhecedor procura a combinação de palavras do conjunto que explica mais letras, mesmo que o texto não tenha espaços ou acentos. Por exemplo, em "SEMPREALERTA" reconhece "sempre" e "alerta".
É possível modificar este conjunto na aba **Definições**, dando para acrescentar novas palavras, ou remover outras.

#### Definições
Nas **Definições** também é possível:
- escolher o tema claro, escuro ou igual ao do telemóvel;
- desligar a animação das letras, para o resultado aparecer logo completo;
- mostrar sempre o resultado em maiúsculas;
- abrir a app com o último algoritmo e modo usados;
- escolher quantas soluções aparecem, no máximo, nos anagramas;
- ver as palavras que adicionou ou removeu e desfazer essas alterações.

### Funcionalidades

#### Ler texto de uma imagem
O ícone da câmara, na caixa da mensagem, permite tirar uma fotografia ou escolher uma imagem da galeria e transcrever o texto para a caixa.
A leitura é feita no telemóvel, com o *ML Kit* da Google. Convém rever o resultado antes de decifrar, sobretudo com letra manuscrita.

#### Decifrar
Logo na abertura a aplicação abre no menu principal na opção de decifrar (cadeado aberto).
Dependendo das necessidades do algoritmo, caixas de texto e botões aparecem para o utilizador colocar as chaves do algoritmo.

##### Botão Mágico
Ainda na opção de decifração existe um botão ao lado do botão decifrar, o **Botão Mágico**.
Esta funcionalidade calcula a melhor mensagem possível e devolve a mensagem decifrada com o algoritmo utilizado.
Para este cálculo é utilizado o reconhecimento de palavras, portanto o desempenho desta funcionalidade pode variar conforme o estado do reconhecedor da *app*.

#### Cifrar
Ao mudar o estado da aplicação para o modo Cifrar (clicar no cadeado no canto superior direito), é possível cifrar mensagens. O funcionamento das chaves é igual ao do modo de Decifrar.


<a id="descricao-dos-algoritmos"></a>
## Descrição dos Algoritmos

### Alfabeto Invertido

Como o nome indica, a cifra `Alfabeto Invertido` consiste no espelhamento do alfabeto.
Tanto para cifrar como para decifrar faz-se associar cada letra à sua correspondente na tabela seguinte.

| A | B | C | ... | X | Y | Z |
|---|---|---|-----|---|---|---|
| Z | Y | X | ... | C | B | A |

### Alfabeto Transposto

A cifra `Alfabeto Transposto`, tal como o nome indica, corresponde a uma transposição do alfabeto por uma chave alfabética.
O novo alfabeto começa na letra dada como chave.
Tendo a mensagem cifrada, o modo de decifrar passa por fazer associar cada letra da mensagem à letra correspondente do alfabeto normal.
Exemplo para chave `C`:

| A | B | C | ... | Y | Z |
|---|---|---|-----|---|---|
| C | D | E | ... | A | B |

Assim, para **cifrar**, lê-se da linha de cima para a de baixo; para **decifrar**, faz-se precisamente o inverso.
Esta cifra é uma variante de outra bastante conhecida, a `Cifra de César`. A diferença é que aqui a chave é dada por uma letra, enquanto na `Cifra de César` a chave é numérica e representa o deslocamento.

### Anagrama

Na cifra `Anagrama`, a mensagem cifrada resulta apenas de uma reorganização das letras da mensagem original.
Ao cifrar, a app embaralha as letras da palavra ou expressão, produzindo uma nova ordem.

Para decifrar, o processo já não é direto: a aplicação procura no reconhecedor combinações de palavras que usem exatamente as letras da mensagem.
Mostra até 8 soluções (número que pode mudar nas Definições), separadas por `--`, começando pelas que têm palavras mais comuns. A ordem das palavras dentro de cada solução não é conhecida.
Se a mensagem tiver espaços, eles indicam o número de palavras. Se não houver solução exata, mostra a melhor aproximação e as letras que sobram.

A pesquisa está limitada a 30 letras. Quanto mais longa for a mensagem, mais soluções possíveis existem e mais difícil é a certa aparecer.
Na prática, esta cifra é especialmente útil quando se pretende esconder uma palavra sem recorrer a tabelas ou chaves adicionais.

### Caracol

A `Cifra Caracol` recebeu este nome devido ao método de decifrar, o qual forma uma espiral à medida que vai percorrendo a mensagem, lembrando assim um caracol.
Apesar de no *Mini-Manual* surgir frequentemente associada a uma chave, nesta implementação essa chave pode ser omitida, já que apenas mensagens com comprimento quadrado perfeito podem ser decifradas diretamente.

Para decifrar, dispõe-se a mensagem cifrada numa tabela quadrada com lado `√comprimento_da_mensagem`, preenchida da esquerda para a direita e de cima para baixo.
Depois, começando na primeira célula da primeira coluna, percorre-se a grelha em espiral até consumir todas as posições.
Exemplo:

Mensagem cifrada: `CRFIOAFCDSREIGOS`

| C | R | F | I |
|---|---|---|---|
| O | A | F | C |
| D | S | R | E |
| I | G | O | S |

Seguindo o percurso em espiral, obtém-se a mensagem original `CODIGOSECIFRASRF`.
As letras finais `RF` servem apenas de enchimento para fazer cumprir o requisito de quadrado perfeito.

No processo de cifrar, faz-se o inverso: a mensagem é colocada em espiral e, no fim, a leitura é feita linha a linha.
Se o comprimento não formar um quadrado perfeito, a app completa automaticamente a mensagem com letras aleatórias até ao quadrado perfeito seguinte.

### Caranguejo

A cifra `Caranguejo` consiste simplesmente em inverter a ordem dos caracteres da mensagem.
O nome faz lembrar o movimento de um caranguejo, como se o texto fosse lido “para trás”.

Para decifrar, basta voltar a inverter a mensagem cifrada.
Por exemplo, a palavra `CODIGO` passa a `OGIDOC`.
### Data

A cifra `Data` utiliza um ano de quatro algarismos como chave para construir uma tabela de substituição.
A tabela é formada linha a linha a partir dos quatro dígitos da chave, e em cada linha associam-se letras ou algarismos a pares numéricos compostos por esse dígito seguido de `1` até `9`, terminando em `0`.

Exemplo para a chave `1857`:

|   | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 0 |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | A | B | C | D | E | F | G | H | I | J |
| 8 | K | L | M | N | O | P | Q | R | S | T |
| 5 | U | V | W | X | Y | Z | 0 | 1 | 2 | 3 |
| 7 | 4 | 5 | 6 | 7 | 8 | 9 |   |   |   |   |

Deste modo, por exemplo, `A ↔ 11`, `J ↔ 10`, `K ↔ 81`, `Z ↔ 56` e `4 ↔ 71`.

Para decifrar, a mensagem cifrada é dividida em pares de dígitos e cada par é convertido no símbolo correspondente da tabela.
Para cifrar, faz-se o inverso: cada letra ou algarismo da mensagem é substituído pelo respetivo par numérico.
Os espaços são preservados.

### Horizontal

A cifra `Horizontal` utiliza uma chave numérica `n` e uma direção.
Na prática, cada palavra é dividida em blocos consecutivos de comprimento `n`.
Quando a direção é `Direita`, esses blocos mantêm-se como estão; quando a direção é `Esquerda`, cada bloco é invertido.

Por exemplo, com chave `3` e direção `Esquerda`, a palavra `CETEROE` pode ser vista assim:

| C | E | T |
|---|---|---|
| E | R | O |
| E |   |   |

Lendo cada linha da direita para a esquerda obtém-se `TECOREE`.

Para decifrar, repete-se o mesmo princípio sobre a mensagem cifrada: dividem-se novamente os blocos com o mesmo tamanho e inverte-se cada bloco caso a direção seja `Esquerda`.
Como inverter um bloco duas vezes devolve o original, o processo fica simétrico para essa direção.
Já com direção `Direita`, a palavra permanece inalterada.

### Metades

Na cifra `Metades`, a mensagem é separada em duas partes implícitas através das posições dos caracteres.
Ao cifrar, juntam-se primeiro os caracteres das posições ímpares da leitura normal (1.ª, 3.ª, 5.ª, ...), e só depois os das posições pares.

Exemplo com a palavra `CODIGO`:

Mensagem original: `CODIGO`  
Mensagem cifrada: `CDGOIO`

| C | - | D | - | G |   |
|---|---|---|---|---|---|
| - | O | - | I | - | O |

Para decifrar, faz-se o inverso: divide-se a mensagem cifrada em duas metades e depois intercalam-se os caracteres da primeira metade com os da segunda.
Se o comprimento for ímpar, a primeira metade fica com mais um caractere do que a segunda.

### Numeral

A cifra `Numeral` substitui cada letra por um número de dois dígitos.
Se for dada uma chave numérica, essa chave representa o valor associado à letra `A`; as letras seguintes recebem os números imediatamente a seguir.
Se nenhuma chave for fornecida, a app considera por defeito a chave `1`.

Exemplo para chave `30`:

| A | B | C | D | ... | Z |
|---|---|---|---|-----|---|
| 30 | 31 | 32 | 33 | ... | 55 |

Para decifrar, a mensagem numérica é separada em pares de dígitos e cada par é associado à letra correspondente.
Para cifrar, faz-se o inverso, substituindo cada letra pelo seu valor numérico de duas casas.
Sendo a tabela bijetiva, a chave tem sempre de ser conhecida ou assumida para que a mensagem possa ser lida corretamente.

### Palavra Chave

A cifra `Palavra Chave` constrói uma tabela `2 × 13` a partir de uma palavra ou expressão dada como chave.
Começa-se por escrever as letras da chave, retirando espaços e eliminando repetições.
Se ainda não houver 13 posições preenchidas, completam-se os lugares em falta com as primeiras letras do alfabeto que ainda não tenham sido usadas.
As restantes letras do alfabeto ocupam a segunda linha.

Exemplo para a chave `SEMPRE ALERTA`:

| S | E | M | P | R | A | L | T | B | C | D | F | G |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| H | I | J | K | N | O | Q | U | V | W | X | Y | Z |

Para cifrar e para decifrar, o procedimento é o mesmo: basta localizar a letra numa das linhas e substituí-la pela letra que está na mesma coluna da outra linha.

### Passa Melros

A cifra `Passa Melros` utiliza uma chave numérica que indica quantos caracteres “de enchimento” são inseridos depois de cada caractere verdadeiro da mensagem.
Esses caracteres adicionais não transportam informação; servem apenas para disfarçar o texto original.

Se, por exemplo, a chave for `2`, então depois de cada letra da mensagem são colocados dois caracteres aleatórios.
Assim, cada bloco útil da mensagem passa a ter comprimento `3`.

Para decifrar, lê-se a mensagem e conserva-se apenas o primeiro caractere de cada bloco, saltando os restantes caracteres introduzidos como enchimento.
Em termos práticos, a app vai buscar o primeiro caractere e depois um em cada `n + 1`, onde `n` é a chave.

### Romano Árabe

A cifra `Romano Árabe` representa as vogais com numerais romanos e as consoantes com numerais árabes.
As correspondências para as vogais são:

| Vogal | Código |
|---|---|
| A | I |
| E | II |
| I | III |
| O | IV |
| U | V |

As consoantes seguem a ordem alfabética, ignorando as vogais:

| Letra | B | C | D | F | G | H | J | K | L | M | N | P | Q | R | S | T | V | W | X | Y | Z |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Código | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 | 19 | 20 | 21 |

Assim, uma mensagem cifrada pode ter o aspeto `I 9 II 14 16 I`.
Para decifrar, basta separar a mensagem pelos espaços e substituir cada símbolo pelo respetivo valor alfabético.
Para cifrar, faz-se o processo inverso, convertendo cada letra no seu código romano ou árabe correspondente.

### Vertical

A cifra `Vertical` utiliza uma chave numérica `n`, correspondente ao número de linhas, e uma direção vertical.
A mensagem é organizada por palavras e cada palavra é distribuída numa grelha com `n` linhas.
Depois, a leitura deixa de ser feita linha a linha e passa a ser feita coluna a coluna.

Se a direção escolhida for `Baixo`, cada coluna é lida de cima para baixo.
Se a direção for `Cima`, cada coluna é lida de baixo para cima.
Quando a palavra não preenche a grelha por completo, a última coluna fica apenas parcialmente ocupada.

Para decifrar, faz-se o processo inverso: reconstrói-se primeiro a distribuição da palavra pelas colunas, respeitando a direção escolhida e o número de linhas, e só depois se volta à leitura linha a linha.
Isto permite recuperar a ordem original dos caracteres.

## Créditos

O conjunto de palavras foi criado a partir de:

- [FrequencyWords](https://github.com/hermitdave/FrequencyWords), de Hermit Dave (CC BY-SA 4.0)
- [Dicionário pt_PT do LibreOffice](https://github.com/LibreOffice/dictionaries), do Projeto Natura, Universidade do Minho (GPL/LGPL/MPL)

<a id="autor"></a>
## Autor

[Quim](https://github.com/quimsimao2k5)
