# Arquitetura — leia antes de mudar o código

## Mapa
`src/main/java/com/thesummoner/`
- `demon/` — regras dos demônios. `DemonSpecies` (espécies e traços), `AbilityBook` (tabela de ataques), `Cast` (execução de um ataque, sobre `CastCore`, `MeleeCast` e `RangedCast`), `DemonAbilities` (porta de entrada), `DemonBond`, `DemonCapture`, `DemonCombat`.
  - Recipientes: `DemonVessel` invoca e recolhe; `VesselKind` e `WornVessels` cuidam do couro vestível e da tatuagem.
  - Exploração: `DemonExploration` aplica as funções de quem está invocado perto do invocador.
  - Formas maiores: `DemonMetamorphosis`, disparada pela `PentacleStoneBlock`.
- `entity/` — `DemonEntity` é a base dos demônios (a Salamandra usa ela direto; os outros usam `EtherDemonEntity`; o Ácaro Menor tem `LesserMiteEntity`). Cada objetivo de IA fica no seu arquivo `*Goal.java`, inclusive os dos Orcs.
- `data/` — `DemonSpeciesRegistry` (consulta de nomes, classe e ataques; as fichas ficam em `FoundingDemons`, `CatalogDemons` e `LateDemons`), perfil do jogador, catálogo de missões. A classe é o custo de Plenitude da escala dos livros.
- `world/` — estruturas e Éter. Moradias: `DemonHabitats`, `HabitatTable`, `WildPacks` e `HabitatBuilder`. Anexos de vila: `VillageAnnexPlacer`, `AnnexSite`, `AnnexBuilder`, `AnnexResidents` e `AnnexRepair`.
- `world/` também ergue Corcillum (`CorcillumBuilder`) e a pirâmide orc (`OrcPyramidBuilder`) pelo `WorldExpeditionPlacer`.
- `academy/` — missões, arena de treino e `AcademyTournament`.
- `network/`, `registry/`.

`src/client/java/com/thesummoner/client/`
- `model/` — um modelo por demônio; os do catálogo usam `CatalogDemonModel` (animação) e `Catalog*Layers` (geometria). `AttackPose` tem as curvas de ataque.
- `renderer/`.
- `gui/` — o Grimório usa uma classe `*Page` por aba, com `GrimoireStyle` e `DemonPortraits`. `VesselScreen` é a tela de recipientes.

## Regras
1. **Não compare espécies por texto.** Use `DemonSpecies.X.is(id)` ou `DemonSpecies.has(id, Trait.Y)`.
2. **Espécie nova:** adicionar em `DemonSpecies`, `CatalogDemons`, `AbilityBook`, `ModEntities`, modelo + `DemonRenderer`, textura, idiomas (`pt_br` e `en_us`). O log avisa se enum e registro divergirem. A função de exploração é um `Trait`; se criar uma nova, inclua em `DemonExploration.ROLES` e nos idiomas.
3. **Ataque novo ou outra forma de atacar:** avisar o cliente com `AttackAnimation.broadcast`.
4. **Pacote vindo do cliente não é confiável:** conferir no servidor distância, dono, custo e estado.
5. **Gerar no mundo:** nunca acessar blocos dentro de `CHUNK_LOAD`; enfileirar e construir no tick.
6. Ao terminar uma versão, atualizar README, ROADMAP e CHANGELOG.
