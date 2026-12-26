# The Summoner (Minecraft 26.4 — Fabric)

Adaptação da saga literária **The Summoner** (Taran Matharu) para Minecraft 26.4 (v0.9.0).

## Recursos Implementados
- **Ritual com o Couro de Invocação no Chão:**
  - Estenda o **Couro de Invocação** como um tapete físico com pentáculo gravado (1/16 de altura).
  - Clique direito com o **Pergaminho de Invocação Orc** sobre o tapete para vincular demônios diretamente no centro do pentáculo (+35 XP Arcano).
  - Clique direito com a mão livre sobre o tapete para materializar todos os demônios infusos (5 Mana por conjuração) ou recolhê-los de volta à consciência.
  - `Shift` + clique direito no tapete alterna entre *Aguardar* e *Seguir* para todas as conjurações materializadas.
- **Economia e Limite de Plenitude (Fulfilment):**
  - Suporte a até **6 demônios vinculados simultaneamente**, limitados pelo orçamento de Plenitude (`Ocupado / Máximo`).
  - **Ácaro Menor** (Classe 1) e **Salamandra** (Classe 2).
- **Pergaminho Garantido em Vilas:**
  - O primeiro baú aberto ou quebrado em cada vila gerada no mundo garante 1 **Pergaminho de Invocação Orc** (1 por vila, registrado em `world/the_summoner/claimed_villages.json`).
- **Novo Demônio — Ácaro Menor (Lesser Mite — Classe 1):**
  - Pacifista, foge de jogadores e predadores quando selvagem em Florestas e Selvas; concede **+1 Mana/s extra** enquanto infuso (*Sifão Etéreo*).
  - Invocável via `Shift` + clique direito com o Pergaminho ou capturável diretamente ao clicar sobre um Ácaro Menor selvagem.

## Novidades da v0.9.0 (estruturas)
- **19 Pergaminhos de Invocação**, um por demônio. Baús de vila dão um deles (1 por vila). Raridade por classe: 1 = 40%, 2 = 30%, 3 = 18%, 4 = 9%, 5 = 3%.
- **Orcs** podem largar o pergaminho do demônio que usavam (classe 1 = 50%, 2 = 40%, 3 = 33%, 4 = 20%, 5 = 10%; Xamãs x1,5). O demônio do Orc some quando ele morre.
- **Academia Vocans** (planícies, florestas, savana): `/locate structure the_summoner:vocans_academy`
- **Acampamentos**: `/locate structure the_summoner:savanna_camp` e `/locate structure the_summoner:jungle_camp`
- **Goblins** e **Rinocerontes de Guerra** (qualquer Orc pode montar).
- Estruturas só aparecem em **terrenos novos** (mundo novo ou áreas ainda não exploradas).
