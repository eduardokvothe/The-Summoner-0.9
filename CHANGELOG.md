# Histórico de versões

Registro do que mudou em cada versão. O estado atual do mod está no README.md.

## v0.22.2
- O mundo volta a abrir. `/summoner locate` usa o argumento de texto e as sugestões que o Minecraft 26.4 consegue gravar ao carregar os comandos.

## v0.22.1
- O torneio aceita qualquer aluno matriculado. Scipio leva o aluno até a arena, e a luta não é anulada quando outro mundo é atualizado.
- Corcillum ganhou palácio de mármore com telhado e cúpula, casas afastadas e um bairro anão sob a praça.
- A pirâmide orc nasce só na selva. A escada até os ovos tem apoio, e a cela guarda Lady Cavendish.
- `/summoner locate` encontra as estruturas do mod. `/locate structure` passa a sugerir os dois acampamentos orcs. `/summoner help` lista os comandos.

## v0.22.0
- A classe do demônio passa a ser a dos livros: o custo de Plenitude. O Ácaro continua 1, a Salamandra é 5, o Canídeo 7, o Grifo 10, o Wyvern 15. Saves antigos atualizam a classe ao carregar.
- Entram Zaratan, Peryton, Alicórnio, Polarion, Halcyon, Nandi, Catoblepas, Wendigo, Minotauro, Ifrit, Dragão e Mara, com modelo, pergaminho e três ataques.
- As espécies do catálogo ganharam mais dois ataques cada.
- O Drake pode virar Dragão no pentáculo, no nível 28.
- O Gremlin deixa de ser demônio. Vínculos antigos com Gremlin são desfeitos. Gremlins nascem na selva como povo.

## v0.21.1
- Todas as texturas de itens foram redesenhadas: armas, armaduras, materiais, páginas, Diário e os pergaminhos, agora com o retrato de cada demônio e um selo com a classe.
- Novas texturas dos blocos (Âncora, Cristal, Portal, Lanterna, Pedra do Pentáculo) e das armaduras vestidas.
- Todos os itens ganharam descrição e modo de uso em português e inglês. O Diário de Baker mantém a dica própria.
- Removidos `paint_v015.ps1`, `paint_v016.ps1` e `generate_catalog_assets.ps1`, que sobrescreveriam as texturas novas.

## v0.21.0
- Corcillum, capital de Hominum, surge em terrenos novos fora de selva e água. Tem muralha, praça, palácio, mercado, guardas e um arauto.
- Torneio de Vocans: o Provost Scipio abre três rodadas na arena para Magos de Guerra. Cada rodada tem um cadete e o demônio dele. A vitória dá o título de capitão, Plenitude e equipamento.
- Pirâmide orc em selva, savana ou terras áridas: escadaria, câmara, fosso de ovos com goblins e o Khan albino no topo.
- Formas maiores no pentáculo, com o demônio materializado por perto: Ácaro Menor no nível 8, Chamrosh no 16 e Salamandra no 20. A Salamandra precisa de Plenitude livre para a classe do Drake.
- Os batedores também apontam Corcillum e a pirâmide.

## v0.20.0
- Couro de Invocação Vestível: guarda até 3 demônios, que podem ser chamados pela tela de recipientes (K). Pode ser costurado em outro peitoral, inclusive o Traje de Éter.
- Tatuagem: um demônio guardado no couro, de nível 5 ou mais, passa a viver na pele do invocador. Custa uma Tinta de Tatuagem e mana, é permanente e barateia a invocação. Nova conquista.
- Funções de exploração revisadas: batedor (aponta construções e descobre espécies de mais longe), olhos noturnos, montaria de viagem, curandeiro de campo, calor (protege do frio e assa comida), sentidos (revela ameaças e minérios), nadador, ligeiro e escavador.
- As montarias agora respondem aos comandos de quem as conduz. Enfield e Barghest passaram a ser montáveis.
- O Grimório e o painel de demônios mostram as funções de exploração.
- Manutenção: Grimório, moradias, anexos de vila, Orcs, ataques e catálogo de espécies foram divididos em arquivos menores.

## v0.19.0
- Torre orc reconstruída: 9x9, três andares, terraço com ameias, escada, chefe no último andar e baú principal em outro ponto. Só vale para torres novas.
- Demônios ganharam animação de golpe e de conjuração.
- Ações das missões só valem perto do professor correspondente (8 blocos).
- Código reorganizado: `SalamanderEntity` virou `DemonEntity`, espécies em `DemonSpecies`, arquivos grandes divididos.
- Documentação reescrita.

## Novidades da v0.18.1 (modelos dos demônios)
- Os 24 modelos do `CatalogDemonModel` foram refeitos, com texturas novas: mandíbulas, presas, chifres, patas articuladas, caudas em segmentos e asas em duas partes.
- As asas recolhidas ficam mais junto do corpo.
- `tools/paint_catalog_models.ps1` foi removido, porque sobrescreveria as texturas novas. Não rode `tools/generate_catalog_assets.ps1` sobre os demônios pelo mesmo motivo.

## Novidades da v0.9.0 (estruturas)
- **19 Pergaminhos de Invocação**, um por demônio. Baús de vila dão um deles (1 por vila). Raridade por classe: 1 = 40%, 2 = 30%, 3 = 18%, 4 = 9%, 5 = 3%.
- **Orcs** podem largar o pergaminho do demônio que usavam (classe 1 = 50%, 2 = 40%, 3 = 33%, 4 = 20%, 5 = 10%; Xamãs x1,5). O demônio do Orc some quando ele morre.
- **Academia Vocans** (planícies, florestas, savana): `/locate structure the_summoner:vocans_academy`
- **Acampamentos**: `/locate structure the_summoner:savanna_camp` e `/locate structure the_summoner:jungle_camp`
- **Goblins** e **Rinocerontes de Guerra** (qualquer Orc pode montar).
- Estruturas só aparecem em **terrenos novos** (mundo novo ou áreas ainda não exploradas).

## Novidades da v0.9.1 (vilas e exploração)
- Cada vila ganha um **Gabinete do Ancião**: estantes, atril, mesa de cartografia e um ancião bibliotecário que fala dos demônios e da Academia Vocans.
- O baú do gabinete guarda livros e, às vezes, Couro de Invocação, o Diário de James Baker ou um pergaminho.
- Quando o terreno ao redor permite, a vila também recebe uma **Guarnição de Hominum**, com dois guardas que atacam Orcs, Goblins e rinocerontes de guerra.
- Em cerca de **40% das vilas**, o baú do ancião traz um **Mapa da Academia Vocans** até a academia mais próxima.
- Os anexos surgem quando a vila é carregada, inclusive em mundos já existentes, desde que haja espaço livre ao redor.

## Novidades da v0.10.0 (HUD e pergaminhos)
- **Barra de mana** no canto superior esquerdo.
- **Painel do demônio** só aparece quando há conjuração no mundo: nome, nível, vida e ícone. **X** avança e **Z** volta.
- **V** abre os ataques já desbloqueados do demônio selecionado. O golpe vai no alvo atual dele; se ele não estiver lutando, segue em frente.
- **R** recolhe o demônio selecionado. Clique direito no próprio demônio também o devolve ao pergaminho.
- O **pergaminho** deixa de ser consumido: no primeiro uso ele vincula o demônio e vira a casa dele. Usar de novo materializa ou recolhe. O Couro de Invocação continua no chão como ritual.
- Saves antigos continuam válidos. Demônios vinculados antes desta versão ainda saem pelo couro; um pergaminho novo passa a ser o recipiente depois do vínculo.

## Novidades da v0.11.0 (vinte demônios e catálogo 3D)
- Entram **20 demônios** da lista dos livros: Barkling, Arach, Kamaitachi, Raiju, Felídeo, Anúbis, Licano, Caladrius, Grifocoruja, Chamrosh, Picanço, Vesp, Strix, Hidra, Sobek, Nanaue, Oni, Hipogrifo, Sleipnir e Ahool.
- Cada um tem modelo 3D, textura, pergaminho, classe, elemento, habitat e habilidade.
- **Orcs guerreiros** passam a trazer Barkling, Felídeo, Anúbis, Licano, Hidra, Sobek, Nanaue, Oni e Sleipnir, além dos anteriores.
- **Orcs arqueiros** passam a trazer Kamaitachi, Grifocoruja, Chamrosh e Picanço.
- **Xamãs orcs** passam a trazer Arach, Raiju, Caladrius, Vesp, Strix, Hipogrifo e Ahool.
- O spawn selvagem segue o habitat: selva, floresta, pântano, deserto, montanha ou planície. Classes altas continuam mais raras nos baús e nos drops de Orc.
- O **Demonólogo** mostra o modelo 3D da espécie descoberta, no lugar dos desenhos em pixel.

## Novidades da v0.12.0 (combate de mago de guerra)
- **G** liga a mira de alvo. Clique direito no inimigo e o demônio selecionado ataca na hora.
- O **escudo de mana** fica erguido e drena 1 de mana por segundo. Golpe de demônio rasga o escudo.
- Vínculo com Salamandra, Fênix, Wyvern ou Pyrausta dá resistência a fogo. Ácaro, Arach, Vesp e outros venenosos dão imunidade a veneno.
- Canid, Sleipnir, Hidra, Grifo, Wyvern, Hipogrifo e Ahool podem ser montados. Shift + clique direito recolhe.
- Se o conjurador cair, o demônio entra em frenesi por alguns segundos e pode ser capturado.
- Vida zerada dissipa o demônio no Éter e impede nova invocação por 90 segundos. Infundir antes disso ainda cura.

## Novidades da v0.12.1
- Corrigido o crash ao abrir a aba **Conjurações** e o **Demonólogo** no Grimório. O retrato 3D agora recebe um ID antes de ser desenhado.

## Novidades da v0.12.2
- Os **20 demônios do catálogo** ganharam modelos 3D próprios, em cubos, no mesmo estilo dos quinze primeiros: silhueta, articulações e animação de cada espécie.
- Cada um tem textura alinhada ao UV do modelo, com cores e marcas da descrição dos livros (lâminas do Barkling, raias do Raiju, três cabeças da Hidra, seis patas do Sleipnir, asas do Hipogrifo e do Ahool, etc.).

## Novidades da v0.13.0 (Vocans jogável)
- A **Academia Vocans** vira um hub: os cinco professores ficam nos postos e abrem um livro de missões.
- **Provost Scipio** matricula o aluno e promove **Noviço → Aprendiz → Mago de Guerra → Mestre Invocador**, com Plenitude e recompensas.
- **Capitã Lovett** pede vínculos e o ciclo de chamar/recolher. **Major Goodwin** cuida da biblioteca e revela espécies. **Capitão Arcturus** manda patrulhas de campo. **Sir Caulder** abre combates na arena ao sul.
- O Grimório ganha a aba **Vocans**, com posto e missões ativas. O HUD mostra a missão em curso.
- A mira no **G** marca o alvo **à distância** (até 48 blocos): olhe para o inimigo e clique direito, sem precisar chegar perto.

## Novidades da v0.14.0 (primeira porta do Éter)
- Clique direito no próprio demônio **não** o recolhe mais. Segure o **pergaminho de invocação** e clique nele para devolvê-lo ao recipiente. A tecla **R** continua recolhendo o demônio selecionado.
- **Âncora do Éter**: fabrique, coloque e clique direito (25 de mana) para abrir a porta. Do outro lado ficam as **Terras Mortas** e os **Campos de Caça**.
- O ar do Éter é tóxico. O **Traje de Éter** completo protege. O **traje de Mago de Guerra** é o uniforme de combate de Hominum, sem selar o ar.
- Quatro demônios quase só nascem no Éter: Espectro, Gremlin, Mantícora e Barghest.
- O gabinete do ancião nas vilas foi redesenhado: casa de madeira escura, pentáculo, estantes e lanternas de alma. O loot permanece o mesmo. Vilas antigas recebem a casa nova quando o terreno carrega.

## Novidades da v0.15.0
- A **Salamandra** ganhou o próprio pergaminho. O Pergaminho de Invocação Orc saiu do jogo.
- Cada um dos 43 pergaminhos mostra uma silhueta em pixel da espécie.
- Guarnições de vila viraram postos fortificados, com torre, ameias e estandarte. Os guardas usam elmo, tabardo e capa.
- Trajes de Mago de Guerra e de Éter foram redesenhados.
- O Grimório e o livro de missões passaram ao visual de pergaminho envelhecido.
- Professores falam a apresentação só na primeira conversa. Depois abrem direto o livro de missões.
- Textos de jogo existem em português e inglês.
- Conquistas: Primeira Conjuração, Primeiro Demônio Nível 5, Você é um Mago de Batalha, e outras.
- Cinco **Páginas do Diário de Baker** anexam feitiços ao diário: fornalha, velocidade, cura, salto e pele de pedra. O diário registra quem o usou primeiro.

## Novidades da v0.16.0
- Correções: frenesi não caça aldeões nem aliados; o Ácaro aceita alvo; o dano do demônio sobe com o nível; Orcs guerreiros trazem demônios mais fracos no começo.
- Fênix renasce uma vez por invocação. Caladrius cura o invocador. Salamandra e Drake reforçam a resistência a fogo.
- O Éter deixa de gerar animais e monstros do Overworld.
- Entram o **Drake**, o **Cajado do Mago de Guerra**, a **Lâmina de Hominum**, a **Glaive do Éter**, cristais, unguento, giz, lanternas e pedras de pentáculo.
- Novos NPCs: Intendente de Vocans, Invocador Errante e Batedor do Éter. Anciãos e esses NPCs dão **contratos aleatórios**.
- Estruturas novas: torre orc com **Senhor da Guerra**, santuário de invocação e ruína do Éter com **Guardião do Éter**.

## Novidades da v0.17.0
- Orcs e demônios selvagens mostram o nível acima da cabeça, no estilo dos encontros de Pixelmon.
- O nível sobe com a distância do spawn, com o Éter e com o poder do invocador mais próximo. Orcs de nível alto trazem demônios de classe e nível maiores.
- Capturar um demônio selvagem preserva o nível dele.
- **Orcs Albinos** usam a mesma pele, em tom pálido, e são um pouco mais resistentes.
- Senhor da Guerra Orc e Guardião do Éter entram em fúria abaixo de metade da vida.

## Correção da v0.17.1
- Torres orcs, santuários e ruínas do Éter agora são construídos depois que o chunk termina de carregar, evitando o travamento ao gerar o mundo.

## Compatibilidade da v0.17.2 (Villages Beyond e Underground Villages)
- Acampamentos Orcs e a Academia Vocans agora também mantêm distância de vilas de superfície de outros mods, como as do Villages Beyond.
- Torres orcs, santuários e ruínas do Éter deixam de ser construídos dentro de vilas ou sobre outras estruturas.
- As vilas de cerejeira, selva e cogumelo do Villages Beyond recebem Gabinete do Ancião e Guarnição, com madeira e ancião combinando com o bioma.
- Os anexos das vilas não são erguidos sobre pedaços de outras estruturas.
- As vilas do Underground Villages têm o seu próprio pergaminho garantido, separado de qualquer vila de superfície acima delas.

## Novidades da v0.18.0
- A entrada do gabinete do ancião ganhou um degrau livre, e a guarnição agora tem telhado sólido, ameias apoiadas e escada que dá acesso ao teto. Anexos antigos são corrigidos ao carregar a vila.
- Os Guardas de Hominum ganharam elmo aberto, rosto, espada e escudo. O Guardião do Éter recebeu uma aparência própria.
- O escudo de mana consome 5 de mana por segundo e suspende a regeneração enquanto está erguido.
- Cada ataque dos demônios executa o que a descrição promete, com partículas, projéteis e movimentos próprios. Em combate, os demônios também usam essas habilidades por conta própria.
- Lâmina de Hominum: nova receita com ferro, pepitas de ouro e uma Insígnia Orc, e um pouco mais de força.
- A Lanterna de Mana recarrega uma vez por minuto para cada jogador.
- O Unguento de Campo cura o demônio selecionado no painel. Agachado, ele cura o próprio invocador.
- No Éter, os demônios surgem sempre em bandos de 3 a 5. Os predadores atacam quem se aproxima e o bando defende os seus.
- Moradias demoníacas aparecem no Overworld e no Éter: tocas, ninhos, ossadas, colmeias, teias, crateras de brasa, poças, círculos de pedra, pastos, covis e abrigos sob troncos.

## Versão inicial (histórico, já não descreve o mod atual)
- **Ritual com o Couro de Invocação no Chão:**
  - Estenda o **Couro de Invocação** como um tapete físico com pentáculo gravado (1/16 de altura).
  - Clique direito com um **Pergaminho de Invocação** da espécie sobre o tapete para vincular aquele demônio no centro do pentáculo (+35 XP Arcano).
  - Clique direito com a mão livre sobre o tapete para materializar todos os demônios infusos (5 Mana por conjuração) ou recolhê-los de volta à consciência.
  - `Shift` + clique direito no tapete alterna entre *Aguardar* e *Seguir* para todas as conjurações materializadas.
- **Economia e Limite de Plenitude (Fulfilment):**
  - Suporte a até **6 demônios vinculados simultaneamente**, limitados pelo orçamento de Plenitude (`Ocupado / Máximo`).
  - **Ácaro Menor** (Classe 1) e **Salamandra** (Classe 2).
- **Pergaminho Garantido em Vilas:**
  - O primeiro baú aberto ou quebrado em cada vila gerada no mundo garante 1 **Pergaminho de Invocação** (1 por vila, registrado em `world/the_summoner/claimed_villages.json`).
- **Novo Demônio — Ácaro Menor (Lesser Mite — Classe 1):**
  - Pacifista, foge de jogadores e predadores quando selvagem em Florestas e Selvas; concede **+1 Mana/s extra** enquanto infuso (*Sifão Etéreo*).
  - Invocável via `Shift` + clique direito com o Pergaminho ou capturável diretamente ao clicar sobre um Ácaro Menor selvagem.
