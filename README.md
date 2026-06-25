# vmsim

alunos: Nikolas Trapp e Paulo Ricardo Machado

trabalho de SO, simulador de memoria virtual (paginação) em java + swing

## como rodar

precisa ter java 21 e maven instalado

```
cd vmsim
mvn clean package -DskipTests
java -jar vmsim-ui/target/vmsim.jar
```

Escolher um cenario no menu la em cima e vai clicando em "passo" (ou play)

## cenarios

são umas opções de cenários manuais já montados (prontos pra carregar no menu), cada um mostra uma coisa:

- belady - roda com 3 frames e depois 4. com FIFO dá pra ver a anomalia (mais frames = mais faltas, doido né)
- thrashing - working set não cabe na memoria, ai quase todo acesso vira falta e fica só trocando pagina
- localidade - working set pequeno cabe certinho, poucas faltas, as paginas usadas ficam residentes

## manual

informar uma string com numeros separados por espaços.

os numeros representam as páginas a serem executadas. Se a página não tiver na memória, vai carregar a página na memória. Se estiver cheia, vai fazer swap, senão vai carregar e executar.

## como calcula o endereço

o endereço virtual é quebrado em **numero da pagina** + **deslocamento**. como o tamanho da pagina é potencia de 2, isso é só shift e mascara de bit:

```
pagina       = endereço >> deslocamento_em_bits
deslocamento = endereço & (tamanhoPagina - 1)
```

ai a pagina indexa a tabela de paginas e devolve o **frame** (se tiver válido). o endereço fisico final é só:

```
fisico = frame * tamanhoPagina + deslocamento
```
