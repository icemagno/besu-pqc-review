# Observações metodológicas para avaliação dos autores

Este documento reúne divergências e ambiguidades identificadas na revisão da documentação, em 28/12/2026.
Nenhum valor publicado, evidência, critério de contagem ou estado versionado foi alterado. Cada item indica o
efeito sobre a interpretação e a decisão que cabe aos autores.

## 1. Contagem de código efetivo inclui linhas de Javadoc

**Critério declarado.** A métrica de código efetivo exclui comentários, inclusive Javadoc.

**Comportamento observado.** `tools/contar_codigo_efetivo.py` e `tools/contar_com_slh.py` removem comentários
dos fragmentos produzidos por `git diff -U0`. Quando a alteração atinge apenas linhas internas de um bloco
`/** ... */`, os delimitadores não aparecem no fragmento, e essas linhas são contadas como código. O caso
ocorre em `SignatureAlgorithmFactory.java`, no Javadoc do método que consulta o estado de ativação
(`isMlDsaEnabled`, `isFalconEnabled` e `isSlhDsaEnabled`).

**Efeito.** Uma conferência que identificou os comentários no arquivo completo, antes de selecionar as linhas
alteradas, obteve os valores abaixo.

| Comparação | Valor publicado | Conferência no arquivo completo |
|---|---:|---:|
| B0 → B1.1 | 79 | 79 |
| B0 → B2.1 | 208 | 208 |
| B1.1 → B1.2 | 66 | 62 |
| B2.1 → B2.2 | 40 | 40 |
| B1.2 → B1.3 | 66 | 62 |
| B2.2 → B2.3 | 40 | 40 |

Pelo critério declarado, a redução em cada troca seria de 35,5% (1 − 40/62), e não de 39,4%. O acumulado do B1
seria de 141 linhas após a primeira troca e de 203 após a segunda, em lugar de 145 e 211. Os valores do B2 não
mudam. O desvio favorece o AAAC. As conclusões qualitativas permanecem.

A seção 10.5 do [diário](DIARIO_DE_EXECUCAO.md) registra que o valor 62 foi obtido durante a análise e
substituído por 66, resultado da ferramenta.

**Decisão pendente.** Corrigir a ferramenta e os valores derivados, ou manter os valores e declarar a exceção
no critério.

## 2. Duas definições de arquivo do núcleo reeditado

A [especificação](ESPECIFICACAO_EXPERIMENTO.md) define a métrica como arquivos do núcleo reeditados “fora da
fronteira criptográfica”. A ferramenta de coleta considera todo arquivo Java de produção que já existia no
Besu 23.4.1, inclusive os do módulo `crypto:algorithms`.

`SignatureAlgorithmFactory.java` pertence a esse módulo. Pela definição literal da especificação, cada troca no
B1 reeditou 2 arquivos, e não 3. No B2, o valor é 0 nas duas leituras, e a redução permanece em 100%.

**Decisão pendente.** Uniformizar a definição. Esta revisão usa “arquivos preexistentes do Besu reeditados”
quando se refere ao valor 3.

## 3. Duas definições de chamada direta à liboqs

A especificação prevê a contagem “total e fora dos providers”. A ferramenta conta o total e as chamadas fora do
módulo `crypto:algorithms`. O B1 não possui provedores; pela definição literal, todas as suas chamadas estariam
fora deles.

A contagem também usa expressões regulares ligadas aos nomes de variáveis do código (`oqsSignature.sign`,
`verifier.verify`). O procedimento é adequado aos sete estados, mas não se aplica a outro código sem adaptação.

**Decisão pendente.** Registrar na especificação a definição efetivamente adotada.

## 4. Totais de testes com convenções distintas

Os totais Gradle incluem os testes ignorados; os totais JUnit da extensão contam apenas os executados. Os
valores de `ethereum:core` tornam-se comparáveis quando se acrescentam os 122 testes ignorados.

| Estado | Registrados | Ignorados | Executados |
|---|---:|---:|---:|
| B1.2 (Gradle) | 941 | 122 | 819 |
| B1.3 (JUnit Console) | 941 | 122 | 819 |
| B2.2 (Gradle) | 945 | 122 | 823 |
| B2.3 (JUnit Console) | 949 | 122 | 827 |

No módulo `besu`, a execução Gradle registrou 713 testes, e a execução por JUnit Console, 700. A documentação
atribui a diferença à seleção por classes, mas as evidências não identificam os 13 casos ausentes.

**Decisão pendente.** Identificar esses casos ou declarar a cobertura parcial no artigo.

## 5. Rastreabilidade dos registros da extensão

Os registros Gradle informam o commit testado. Os registros JUnit de B1.3 e B2.3 informam apenas o nome do
estado ou os testes executados. A biblioteca liboqs usada na extensão foi compilada localmente e é identificada
somente por hash, sem receita de compilação versionada.

**Decisão pendente.** Repetir a coleta com registro do commit e versionar a receita de compilação, se a
rastreabilidade completa for exigida.

## 6. Documentos de referência ausentes do repositório

A especificação cita `missão.md`, `implementation_plan.md`, os documentos de intenção de B1 e B2 e
`Orientacao_Coleta_Git_Diff_AAAC.pdf`. O [diário](DIARIO_DE_EXECUCAO.md) cita também `novas/diretivas.txt`, e as
evidências mencionam um “Guia de Coleta”. Nenhum desses documentos integra este repositório. A documentação não
esclarece se o Guia e a Orientação são o mesmo documento.

**Decisão pendente.** Incluir os documentos de protocolo ou indicar endereço permanente para consulta.

## 7. Formulação prévia da hipótese e do cenário de referência

O documento que originou o experimento (`missão.md`) enuncia como finalidade provar que o AAAC reduz o esforço
de evolução criptográfica. Ele também prescreve as características acopladas do B1. Essa origem representa uma
ameaça à validade: o cenário de referência não foi obtido de uma integração independente. Além disso, as
métricas são textuais e não medem esforço.

**Decisão pendente.** Declarar a ameaça no artigo e restringir a conclusão à localização e à extensão das
alterações.

## 8. Assimetria funcional do adaptador ECDSA

O B2 inclui o `ECDSAProvider` (45 linhas efetivas), sem equivalente no B1. A equivalência funcional alcança os
requisitos R1 a R7, mas não esse componente. O adaptador aumenta o custo inicial medido do B2.

**Decisão pendente.** Manter a apresentação dos totais com e sem o adaptador. Para a segunda troca, a
documentação apresenta apenas o total com o adaptador (288).

## 9. Especificação atualizada após os primeiros resultados

O `B0` contém a especificação com cinco estados. Os estados B1.3 e B2.3 foram acrescentados em 27/12/2026,
depois dos resultados da primeira troca. O requisito R7 menciona apenas a troca para Falcon-512 e foi estendido
à segunda por declaração posterior.

**Decisão pendente.** Informar no artigo que a segunda troca não integrava o plano inicial.

## 10. Natureza das tags

As tags B0, B1.1, B1.2, B2.1 e B2.2 são anotadas; B1.3 e B2.3 são leves, sem autor nem data próprios. Os commits
apontados correspondem à tabela de hashes. As tags não foram modificadas.
