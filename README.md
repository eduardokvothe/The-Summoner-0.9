# The Summoner — Minecraft 26.4 (Fabric)

Mod baseado na saga *The Summoner*, de Taran Matharu. Versão atual: **0.22.2**.

Documentos: [ARQUITETURA.md](ARQUITETURA.md) (como o código é organizado) · [ROADMAP.md](ROADMAP.md) (o que falta) · [CHANGELOG.md](CHANGELOG.md) (histórico).

## O que o mod tem
- **55 espécies de demônio**, cada uma com modelo, pergaminho próprio, classe na escala dos livros, habitat e ataques.
- **Vínculo:** até 6 demônios, limitados pela Plenitude. O pergaminho não é consumido: no primeiro uso vincula o demônio e passa a ser o recipiente dele. O Couro de Invocação no chão funciona como ritual.
- **Recipientes:** o Couro de Invocação Vestível guarda até 3 demônios no peito e pode ser costurado em outro peitoral. A Tinta de Tatuagem grava um demônio de nível 5 ou mais na pele, de forma permanente.
- **Funções de exploração:** batedor, olhos noturnos, montaria, curandeiro, calor, sentidos, nadador, ligeiro e escavador. Cada espécie mostra a sua no Grimório.
- **Combate:** ataques por demônio, marcação de alvo, escudo de mana, montarias, frenesi quando o invocador cai.
- **Vilas:** um pergaminho garantido por vila, Gabinete do Ancião e Guarnição de Hominum.
- **Academia Vocans:** professores, missões, postos (Noviço → Mestre Invocador), biblioteca e arena.
- **Inimigos:** orcs (guerreiro, arqueiro, xamã, albinos) com demônio ligado, goblins, rinocerontes de guerra, Senhor da Guerra Orc.
- **Éter:** dimensão com ar tóxico, Traje de Éter, bandos de demônios e Guardião do Éter.
- **Exploração:** acampamentos, torres orcs, santuários, ruínas e moradias demoníacas.
- **Corcillum:** capital murada de Hominum, com palácio de mármore, cúpula, mercado, bairro anão e arauto.
- **Torneio de Vocans:** três rodadas na arena, abertas a alunos matriculados. Scipio leva o aluno à arena. O vencedor é reconhecido como capitão.
- **Pirâmide orc:** zigurate na selva, com cavernas, ovos, a cela de Lady Cavendish e o Khan no topo.
- **Formas maiores:** no pentáculo, Ácaro Menor vira Escaravelho, Salamandra vira Drake e Drake vira Dragão.
- **Gremlins:** povo da selva, não demônio. Nascem em bandos e revidam se forem atacados.

## Controles (padrão)
| Tecla | Ação |
|---|---|
| F | Grimório |
| B | Roda de runas |
| V | Ataques do demônio |
| X / Z | Próximo / anterior demônio |
| R | Recolher o demônio selecionado |
| G | Mira de alvo (clique direito no inimigo) |
| K | Recipientes (chamar, guardar e tatuar) |

## Receitas novas
- **Couro de Invocação Vestível:** 5 couros em formato de peitoral, Couro de Invocação no centro e Cristal de Mana embaixo.
- **Tinta de Tatuagem:** 2 bolsas de tinta, frasco de vidro, Cristal de Mana e Estilhaço do Éter.

## Comandos
`/summoner status`, `/summoner release`, `/summoner discover_all`, `/summoner help`.
`/locate structure the_summoner:vocans_academy`, `jungle_camp` e `savanna_camp`.
`/summoner locate` acha também Corcillum, pirâmide, torre, santuário, ruína do Éter e moradia. Sem argumento, lista os nomes.

## Compilar
`gradle build` (Java e versões em `gradle.properties`). O jar sai em `build/libs/`.

`tools/` tem scripts antigos de textura. Os que sobrescreviam itens e demônios foram removidos.
