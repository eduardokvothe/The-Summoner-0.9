$ErrorActionPreference = "Stop"
$utf8 = New-Object System.Text.UTF8Encoding $false

$en = @{
  "item.the_summoner.bakers_page_furnace" = "Baker's Journal Page: Furnace Spark"
  "item.the_summoner.bakers_page_haste" = "Baker's Journal Page: Light Step"
  "item.the_summoner.bakers_page_mend" = "Baker's Journal Page: Lesser Mend"
  "item.the_summoner.bakers_page_leap" = "Baker's Journal Page: Bound"
  "item.the_summoner.bakers_page_ward" = "Baker's Journal Page: Stone Skin"
  "spell.the_summoner.wyrdlight" = "Wyrdlight"
  "spell.the_summoner.shield" = "Mana Shield"
  "spell.the_summoner.furnace" = "Furnace Spark"
  "spell.the_summoner.haste" = "Light Step"
  "spell.the_summoner.mend" = "Lesser Mend"
  "spell.the_summoner.leap" = "Bound"
  "spell.the_summoner.ward" = "Stone Skin"
  "tooltip.the_summoner.baker.owner" = "First used by %s"
  "tooltip.the_summoner.baker.unclaimed" = "No summoner has opened this journal yet."
  "tooltip.the_summoner.baker.spells" = "Spells:"
  "tooltip.the_summoner.baker.spell_line" = "- %s"
  "tooltip.the_summoner.baker.hint" = "Use to cast. Sneak-use to change spell."
  "msg.the_summoner.baker.need_demon" = "You need a bound demon to channel mana."
  "msg.the_summoner.baker.mana" = "Not enough mana (%s)."
  "msg.the_summoner.baker.selected" = "Journal spell: %s"
  "msg.the_summoner.baker.already" = "This page is already bound into the journal."
  "msg.the_summoner.baker.attached" = "The page settles into the journal: %s"
  "msg.the_summoner.baker.wyrdlight" = "A turquoise Wyrdlight rises from your fingertip."
  "msg.the_summoner.baker.shield" = "A translucent Mana Shield wraps around you."
  "msg.the_summoner.baker.furnace" = "The nearby furnace catches with a spark."
  "msg.the_summoner.baker.no_furnace" = "No furnace is close enough to light."
  "msg.the_summoner.baker.haste" = "Your steps lighten for ten seconds."
  "msg.the_summoner.baker.mend" = "A warm thread of mana closes your wounds."
  "msg.the_summoner.baker.leap" = "Your legs coil with a short bound."
  "msg.the_summoner.baker.ward" = "Your skin hardens like packed earth."
  "gui.the_summoner.grimoire" = "Summoner's Grimoire"
  "gui.the_summoner.grimoire.tab.invoker" = "Invoker"
  "gui.the_summoner.grimoire.tab.summons" = "Summons"
  "gui.the_summoner.grimoire.tab.dex" = "Demonologist"
  "gui.the_summoner.grimoire.tab.vocans" = "Vocans"
  "gui.the_summoner.grimoire.no_summons" = "You have no bound summons yet."
  "gui.the_summoner.grimoire.use_scroll" = "Use a Summoning Scroll to bind your demon."
  "gui.the_summoner.academy" = "Vocans Academy"
  "gui.the_summoner.academy.promote" = "Request promotion"
  "gui.the_summoner.academy.arena" = "Enter the arena"
  "gui.the_summoner.academy.study" = "Study in the library"
  "gui.the_summoner.academy.done" = "Done"
  "gui.the_summoner.academy.turnin" = "Turn in"
  "gui.the_summoner.academy.accept" = "Accept"
  "gui.the_summoner.academy.rank_line" = "Rank: %s   Arena: %s"
  "gui.the_summoner.academy.next_rank" = "Next rank: %s"
  "gui.the_summoner.academy.scipio_path" = "Scipio promotes Novice, Apprentice, Battlemage, Master."
  "gui.the_summoner.academy.mission_help" = "Missions of this post. Accept, finish, then return."
  "gui.the_summoner.academy.no_missions" = "No pending missions at this post."
  "gui.the_summoner.hud.mana" = "Mana %s/%s"
  "gui.the_summoner.hud.shield" = "Shield up"
  "gui.the_summoner.hud.ether_wait" = "%s in the Ether: %ss"
  "gui.the_summoner.hud.aim" = "G: aim at range and right-click"
  "gui.the_summoner.hud.target" = "Target: %s  (right-click)"
  "gui.the_summoner.hud.mission" = "Vocans: %s %s/%s"
  "rank.the_summoner.0" = "Outsider"
  "rank.the_summoner.1" = "Vocans Novice"
  "rank.the_summoner.2" = "Apprentice"
  "rank.the_summoner.3" = "Battlemage"
  "rank.the_summoner.4" = "Master Summoner"
  "role.the_summoner.provost_scipio" = "Enrollment and promotion"
  "role.the_summoner.captain_lovett" = "Summoning and bonds"
  "role.the_summoner.captain_arcturus" = "Field work and demon care"
  "role.the_summoner.major_goodwin" = "Library and Demonologist"
  "role.the_summoner.sir_caulder" = "Training arena"
  "advancements.the_summoner.root.title" = "The Summoner"
  "advancements.the_summoner.root.description" = "Bind a demon and walk the path of Vocans."
  "advancements.the_summoner.first_summon.title" = "First Summoning"
  "advancements.the_summoner.first_summon.description" = "Bind your first demon."
  "advancements.the_summoner.first_capture.title" = "Field Capture"
  "advancements.the_summoner.first_capture.description" = "Capture a wild or frenzied demon."
  "advancements.the_summoner.demon_five.title" = "First Demon Level 5"
  "advancements.the_summoner.demon_five.description" = "Raise a bound demon to level 5."
  "advancements.the_summoner.vocans_novice.title" = "Novice of Vocans"
  "advancements.the_summoner.vocans_novice.description" = "Enroll with Provost Scipio."
  "advancements.the_summoner.battlemage.title" = "You Are a Battlemage!"
  "advancements.the_summoner.battlemage.description" = "Earn the rank of Battlemage."
  "advancements.the_summoner.master_summoner.title" = "Master Summoner"
  "advancements.the_summoner.master_summoner.description" = "Reach the highest Vocans rank."
  "advancements.the_summoner.ether_door.title" = "Through the Ether Door"
  "advancements.the_summoner.ether_door.description" = "Step into the Ether."
  "advancements.the_summoner.demonologist.title" = "Ten Names"
  "advancements.the_summoner.demonologist.description" = "Discover ten demon species."
  "advancements.the_summoner.baker_page.title" = "A Page for Baker"
  "advancements.the_summoner.baker_page.description" = "Bind a lost page into Baker's Journal."
}

$pt = @{
  "item.the_summoner.bakers_page_furnace" = "Página do Diário de Baker: Faísca da Fornalha"
  "item.the_summoner.bakers_page_haste" = "Página do Diário de Baker: Passo Leve"
  "item.the_summoner.bakers_page_mend" = "Página do Diário de Baker: Cura Menor"
  "item.the_summoner.bakers_page_leap" = "Página do Diário de Baker: Salto"
  "item.the_summoner.bakers_page_ward" = "Página do Diário de Baker: Pele de Pedra"
  "spell.the_summoner.wyrdlight" = "Wyrdlight"
  "spell.the_summoner.shield" = "Escudo de Mana"
  "spell.the_summoner.furnace" = "Faísca da Fornalha"
  "spell.the_summoner.haste" = "Passo Leve"
  "spell.the_summoner.mend" = "Cura Menor"
  "spell.the_summoner.leap" = "Salto"
  "spell.the_summoner.ward" = "Pele de Pedra"
  "tooltip.the_summoner.baker.owner" = "Usado pela primeira vez por %s"
  "tooltip.the_summoner.baker.unclaimed" = "Nenhum invocador abriu este diário ainda."
  "tooltip.the_summoner.baker.spells" = "Feitiços:"
  "tooltip.the_summoner.baker.spell_line" = "- %s"
  "tooltip.the_summoner.baker.hint" = "Use para conjurar. Agache e use para trocar o feitiço."
  "msg.the_summoner.baker.need_demon" = "Você precisa de um demônio vinculado para canalizar mana."
  "msg.the_summoner.baker.mana" = "Mana insuficiente (%s)."
  "msg.the_summoner.baker.selected" = "Feitiço do diário: %s"
  "msg.the_summoner.baker.already" = "Esta página já está anexada ao diário."
  "msg.the_summoner.baker.attached" = "A página se prende ao diário: %s"
  "msg.the_summoner.baker.wyrdlight" = "Uma Wyrdlight turquesa sobe da ponta do seu dedo."
  "msg.the_summoner.baker.shield" = "Um Escudo de Mana translúcido envolve você."
  "msg.the_summoner.baker.furnace" = "A fornalha próxima pega fogo com uma faísca."
  "msg.the_summoner.baker.no_furnace" = "Nenhuma fornalha está perto o bastante para acender."
  "msg.the_summoner.baker.haste" = "Seus passos ficam leves por dez segundos."
  "msg.the_summoner.baker.mend" = "Um fio quente de mana fecha seus ferimentos."
  "msg.the_summoner.baker.leap" = "Suas pernas se armam para um salto curto."
  "msg.the_summoner.baker.ward" = "Sua pele endurece como terra batida."
  "gui.the_summoner.grimoire" = "Grimório do Invocador"
  "gui.the_summoner.grimoire.tab.invoker" = "Invocador"
  "gui.the_summoner.grimoire.tab.summons" = "Conjurações"
  "gui.the_summoner.grimoire.tab.dex" = "Demonólogo"
  "gui.the_summoner.grimoire.tab.vocans" = "Vocans"
  "gui.the_summoner.grimoire.no_summons" = "Você ainda não possui nenhuma conjuração vinculada."
  "gui.the_summoner.grimoire.use_scroll" = "Use um Pergaminho de Invocação para vincular o seu demônio."
  "gui.the_summoner.academy" = "Academia Vocans"
  "gui.the_summoner.academy.promote" = "Pedir promoção"
  "gui.the_summoner.academy.arena" = "Entrar na arena"
  "gui.the_summoner.academy.study" = "Estudar na biblioteca"
  "gui.the_summoner.academy.done" = "Feita"
  "gui.the_summoner.academy.turnin" = "Entregar"
  "gui.the_summoner.academy.accept" = "Aceitar"
  "gui.the_summoner.academy.rank_line" = "Posto: %s   Arena: %s"
  "gui.the_summoner.academy.next_rank" = "Próximo posto: %s"
  "gui.the_summoner.academy.scipio_path" = "Scipio promove Noviço, Aprendiz, Mago de Guerra e Mestre."
  "gui.the_summoner.academy.mission_help" = "Missões deste posto. Aceite, cumpra e volte para entregar."
  "gui.the_summoner.academy.no_missions" = "Nenhuma missão pendente neste posto."
  "gui.the_summoner.hud.mana" = "Mana %s/%s"
  "gui.the_summoner.hud.shield" = "Escudo ativo"
  "gui.the_summoner.hud.ether_wait" = "%s no Éter: %ss"
  "gui.the_summoner.hud.aim" = "G: mire à distância e clique direito"
  "gui.the_summoner.hud.target" = "Alvo: %s  (clique direito)"
  "gui.the_summoner.hud.mission" = "Vocans: %s %s/%s"
  "rank.the_summoner.0" = "Forasteiro"
  "rank.the_summoner.1" = "Noviço de Vocans"
  "rank.the_summoner.2" = "Aprendiz"
  "rank.the_summoner.3" = "Mago de Guerra"
  "rank.the_summoner.4" = "Mestre Invocador"
  "role.the_summoner.provost_scipio" = "Matrícula e promoção de posto"
  "role.the_summoner.captain_lovett" = "Invocação e vínculos"
  "role.the_summoner.captain_arcturus" = "Campo e cuidado com o demônio"
  "role.the_summoner.major_goodwin" = "Biblioteca e Demonólogo"
  "role.the_summoner.sir_caulder" = "Arena de treino"
  "advancements.the_summoner.root.title" = "The Summoner"
  "advancements.the_summoner.root.description" = "Vincule um demônio e siga o caminho de Vocans."
  "advancements.the_summoner.first_summon.title" = "Primeira Conjuração"
  "advancements.the_summoner.first_summon.description" = "Vincule o seu primeiro demônio."
  "advancements.the_summoner.first_capture.title" = "Captura de Campo"
  "advancements.the_summoner.first_capture.description" = "Capture um demônio selvagem ou em frenesi."
  "advancements.the_summoner.demon_five.title" = "Primeiro Demônio Nível 5"
  "advancements.the_summoner.demon_five.description" = "Eleve um demônio vinculado ao nível 5."
  "advancements.the_summoner.vocans_novice.title" = "Noviço de Vocans"
  "advancements.the_summoner.vocans_novice.description" = "Matricule-se com o Provost Scipio."
  "advancements.the_summoner.battlemage.title" = "Você é um Mago de Batalha!"
  "advancements.the_summoner.battlemage.description" = "Conquiste o posto de Mago de Guerra."
  "advancements.the_summoner.master_summoner.title" = "Mestre Invocador"
  "advancements.the_summoner.master_summoner.description" = "Alcance o posto mais alto de Vocans."
  "advancements.the_summoner.ether_door.title" = "Pela Porta do Éter"
  "advancements.the_summoner.ether_door.description" = "Atravesse para o Éter."
  "advancements.the_summoner.demonologist.title" = "Dez Nomes"
  "advancements.the_summoner.demonologist.description" = "Descubra dez espécies de demônio."
  "advancements.the_summoner.baker_page.title" = "Uma Página para Baker"
  "advancements.the_summoner.baker_page.description" = "Anexe uma página perdida ao Diário de Baker."
}

function Add-Common($map, [bool]$english) {
  $pairs = if ($english) {
    @{
      "msg.the_summoner.bind.limit" = "Maximum of %s bound demons reached."
      "msg.the_summoner.bind.fulfilment" = "Not enough fulfilment to bind %s. Need %s, available %s/%s."
      "msg.the_summoner.bind.success" = "%s (%s, Class %s) binds to your soul."
      "msg.the_summoner.bind.scroll_home" = "The scroll is now the home of %s. Use it again to call or recall."
      "msg.the_summoner.capture.already_bound" = "This demon is already bound to a summoner."
      "msg.the_summoner.capture.orc_bound" = "This demon is bound to an Orc. Break that bond first."
      "msg.the_summoner.capture.wrong_species" = "This scroll only captures the species written on it."
      "msg.the_summoner.capture.fulfilment" = "Not enough fulfilment to capture %s. Need %s, available %s/%s."
      "msg.the_summoner.capture.resist" = "The demon resisted the bond. Current chance: %s%%. Weaken it first."
      "msg.the_summoner.capture.stolen" = "%s was captured by another summoner."
      "msg.the_summoner.capture.success" = "Capture complete. %s (%s) is bound to you."
      "msg.the_summoner.capture.reclaim" = "You restored the bond with %s."
      "msg.the_summoner.vessel.unbound" = "This scroll answers to no demon bound to you."
      "msg.the_summoner.vessel.cooldown" = "%s is still in the Ether. New summon in %ss."
      "msg.the_summoner.vessel.mana" = "Not enough mana to materialize %s (need %s)."
      "msg.the_summoner.vessel.summoned" = "%s steps out of the scroll."
      "msg.the_summoner.vessel.already" = "%s is already in the scroll."
      "msg.the_summoner.vessel.recalled" = "%s returned to the scroll."
      "msg.the_summoner.leather.need_scroll" = "You have no bound demons yet. Use a Summoning Scroll on the laid leather."
      "msg.the_summoner.leather.none_out" = "No summon is materialized to change stance."
      "msg.the_summoner.leather.stay" = "All materialized summons (%s) are now holding position."
      "msg.the_summoner.leather.follow" = "All materialized summons (%s) are following you again."
      "msg.the_summoner.leather.mana" = "Not enough mana to open the pentacle (5 mana per summon)."
      "msg.the_summoner.leather.summon_partial" = "The pentacle materializes %s summon(s), but mana ran out."
      "msg.the_summoner.leather.summon_all" = "The pentacle materializes %s summon(s) on the leather."
      "msg.the_summoner.leather.infuse" = "Infusion complete: %s summon(s) returned to rest and heal."
      "msg.the_summoner.leather.emergency" = "Emergency recall: %s summon(s) infused back into your mind."
      "msg.the_summoner.leather.place" = "Lay the Summoning Leather on the ground to open the pentacle."
      "msg.the_summoner.ether.need_mana" = "The Ether door asks for %s mana."
      "msg.the_summoner.ether.opened" = "The Ether door opens. The air beyond is poison without the Ether Suit."
      "msg.the_summoner.ether.return" = "You cross back into Hominum."
      "msg.the_summoner.ether.missing" = "The Ether did not answer. Create a new world if the dimension is missing."
      "msg.the_summoner.ether.enter" = "You enter the Ether. Deadlands and Hunting Fields stretch under a strange sky."
      "msg.the_summoner.ether.toxic" = "The toxic air already burns your lungs. Wear the full Ether Suit."
      "msg.the_summoner.ether.toxic_overlay" = "Toxic Ether air. Wear the Ether Suit."
      "msg.the_summoner.ether.anchor_fail" = "The anchor did not answer."
      "msg.the_summoner.arena.busy" = "You are already in the arena. Finish the current bout."
      "msg.the_summoner.arena.need_demon" = "Materialize a demon before stepping onto the sand."
      "msg.the_summoner.arena.need_academy" = "The arena only opens inside Vocans Academy."
      "msg.the_summoner.arena.go_south" = "Go to the southern arena, where Sir Caulder waits."
      "msg.the_summoner.arena.failed" = "The arena could not prepare the bout."
      "msg.the_summoner.arena.start" = "Arena: bout %s has begun. Do not leave the sand."
      "msg.the_summoner.arena.left" = "You left the arena. The bout was cancelled."
      "msg.the_summoner.academy.arena_won" = "Sir Caulder: The sand accepted your bout. Return to the post to report."
      "msg.the_summoner.academy.enrolled" = "Provost Scipio: Say it properly. You are now a Vocans Novice. Yes, Provost Scipio, sir."
      "msg.the_summoner.academy.need_enroll" = "Provost Scipio must enroll you before missions."
      "msg.the_summoner.academy.too_many" = "You already carry %s missions. Turn one in first."
      "msg.the_summoner.academy.locked" = "That mission is not unlocked yet."
      "msg.the_summoner.academy.accepted" = "Mission accepted: %s — %s"
      "msg.the_summoner.academy.not_done" = "The mission is not finished: %s"
      "msg.the_summoner.academy.completed" = "Mission complete: %s (+%s Arcane XP)"
      "msg.the_summoner.academy.only_scipio" = "Only Provost Scipio grants ranks."
      "msg.the_summoner.academy.missing_header" = "Still needed for the next rank:"
      "msg.the_summoner.academy.need_bind" = "Bind at least one demon."
      "msg.the_summoner.academy.need_missions_2" = "Complete 2 academy missions."
      "msg.the_summoner.academy.need_missions_6" = "Complete 6 academy missions."
      "msg.the_summoner.academy.need_missions_12" = "Complete 12 academy missions."
      "msg.the_summoner.academy.need_arena_1" = "Win one arena bout."
      "msg.the_summoner.academy.need_arena_3" = "Win 3 arena bouts."
      "msg.the_summoner.academy.need_species_4" = "Discover 4 species."
      "msg.the_summoner.academy.need_fulfilment_20" = "Reach Fulfilment 20."
      "msg.the_summoner.academy.promoted" = "Provost Scipio promotes you to %s. Fulfilment +%s."
      "msg.the_summoner.academy.need_library" = "The lesson only counts inside the eastern library."
      "msg.the_summoner.academy.library_done" = "Major Goodwin: You have already catalogued what these books hold."
      "msg.the_summoner.academy.library_reveal" = "Goodwin opens a folio: %s enters the Demonologist."
      "msg.the_summoner.demon.level_up" = "%s rose to level %s."
      "msg.the_summoner.dex.new" = "New species catalogued: %s. Open the Grimoire with F."
      "msg.the_summoner.shield.torn" = "A demonic blow tore the mana shield."
      "msg.the_summoner.shield.empty" = "The mana shield fell: your mana ran out."
      "msg.the_summoner.shield.down" = "Mana shield dismissed."
      "msg.the_summoner.shield.up" = "Mana shield raised. It drains 1 mana per second."
      "msg.the_summoner.spell.mana" = "Not enough mana (%s). Bind a demon to hold mana."
      "msg.the_summoner.target.need_demon" = "Materialize the demon before marking a target."
      "msg.the_summoner.target.invalid" = "Aim at a valid enemy."
      "msg.the_summoner.target.ally" = "That demon is your ally."
      "msg.the_summoner.target.not_enemy" = "That target is not an enemy."
      "msg.the_summoner.target.far" = "The target is too far for the mark."
      "msg.the_summoner.target.marked" = "%s will attack %s."
      "msg.the_summoner.attack.need_demon" = "Materialize the demon before ordering an attack."
      "msg.the_summoner.attack.cooldown" = "%s is still recovering."
      "msg.the_summoner.attack.mana" = "Not enough mana to order the attack (%s)."
      "msg.the_summoner.attack.used" = "%s used %s."
      "msg.the_summoner.frenzy.start" = "Your demons lost the bond and entered frenzy."
      "msg.the_summoner.frenzy.returned" = "%s returned to the Ether. It can be called again in 90 seconds."
      "msg.the_summoner.frenzy.dissipated" = "%s dissipated into the Ether. Infuse it next time before its life runs out. New summon in 90s."
      "msg.the_summoner.orc.scroll_drop" = "The Orc dropped a Summoning Scroll: %s."
      "msg.the_summoner.command.header" = "=== Summoner's Grimoire ==="
      "msg.the_summoner.command.status" = "Fulfilment: %s / %s | Mana: %s/%s"
      "msg.the_summoner.command.none" = "Bound demons: none"
      "msg.the_summoner.command.demon_line" = "[%s] %s (Lv.%s, Class %s) HP %s | %s"
      "msg.the_summoner.command.released_all" = "You dissolved your bonds and released %s demon(s) back to the Ether."
      "msg.the_summoner.command.bad_slot" = "Invalid or empty slot."
      "msg.the_summoner.command.released" = "You released %s back to the Ether."
      "msg.the_summoner.command.discover_all" = "Every Demonologist species has been catalogued."
      "msg.the_summoner.state.infused" = "Infused"
      "msg.the_summoner.state.materialized" = "Materialized"
    }
  } else {
    @{
      "msg.the_summoner.bind.limit" = "Limite máximo de %s demônios vinculados atingido."
      "msg.the_summoner.bind.fulfilment" = "Plenitude insuficiente para vincular %s. Necessário: %s | Disponível: %s/%s."
      "msg.the_summoner.bind.success" = "%s (%s, Classe %s) vincula-se à sua alma."
      "msg.the_summoner.bind.scroll_home" = "O pergaminho agora é a casa de %s. Use-o de novo para chamá-lo ou recolhê-lo."
      "msg.the_summoner.capture.already_bound" = "Este demônio já está vinculado a um Invocador."
      "msg.the_summoner.capture.orc_bound" = "Este demônio está ligado a um Orc. O vínculo precisa ser rompido primeiro."
      "msg.the_summoner.capture.wrong_species" = "Este pergaminho só captura a espécie inscrita nele."
      "msg.the_summoner.capture.fulfilment" = "Plenitude insuficiente para capturar %s. Necessário: %s | Disponível: %s/%s."
      "msg.the_summoner.capture.resist" = "O demônio resistiu ao vínculo. Chance atual: %s%%. Enfraqueça-o primeiro."
      "msg.the_summoner.capture.stolen" = "%s foi capturado por outro Invocador."
      "msg.the_summoner.capture.success" = "Captura concluída. %s (%s) foi vinculado a você."
      "msg.the_summoner.capture.reclaim" = "Você restabeleceu o vínculo com %s."
      "msg.the_summoner.vessel.unbound" = "Este pergaminho não responde a nenhum demônio vinculado a você."
      "msg.the_summoner.vessel.cooldown" = "%s ainda está no Éter. Nova invocação em %ss."
      "msg.the_summoner.vessel.mana" = "Mana insuficiente para materializar %s (necessário: %s)."
      "msg.the_summoner.vessel.summoned" = "%s sai do pergaminho."
      "msg.the_summoner.vessel.already" = "%s já está no pergaminho."
      "msg.the_summoner.vessel.recalled" = "%s voltou ao pergaminho."
      "msg.the_summoner.leather.need_scroll" = "Você ainda não possui demônios vinculados. Use um Pergaminho de Invocação sobre o couro estendido."
      "msg.the_summoner.leather.none_out" = "Nenhuma conjuração está materializada para alterar postura."
      "msg.the_summoner.leather.stay" = "Todas as conjurações materializadas (%s) agora estão aguardando posição."
      "msg.the_summoner.leather.follow" = "Todas as conjurações materializadas (%s) voltaram a seguir você."
      "msg.the_summoner.leather.mana" = "Mana insuficiente para abrir o pentáculo (5 de mana por conjuração)."
      "msg.the_summoner.leather.summon_partial" = "O pentáculo materializa %s conjuração(ões), mas a mana acabou."
      "msg.the_summoner.leather.summon_all" = "O pentáculo materializa %s conjuração(ões) sobre o couro."
      "msg.the_summoner.leather.infuse" = "Infusão concluída: %s conjuração(ões) voltaram a descansar e regenerar."
      "msg.the_summoner.leather.emergency" = "Recolhimento de emergência: %s conjuração(ões) foram infundidas de volta."
      "msg.the_summoner.leather.place" = "Estenda o Couro de Invocação no chão para abrir o pentáculo."
      "msg.the_summoner.ether.need_mana" = "A porta do Éter pede %s de mana."
      "msg.the_summoner.ether.opened" = "A porta do Éter se abre. O ar do outro lado é veneno sem o Traje de Éter."
      "msg.the_summoner.ether.return" = "Você atravessa de volta para Hominum."
      "msg.the_summoner.ether.missing" = "O Éter não respondeu. Crie um mundo novo se a dimensão ainda não existir."
      "msg.the_summoner.ether.enter" = "Você entra no Éter. Terras Mortas e Campos de Caça se estendem sob um céu estranho."
      "msg.the_summoner.ether.toxic" = "O ar tóxico já queima os pulmões. Vista o Traje de Éter completo."
      "msg.the_summoner.ether.toxic_overlay" = "Ar tóxico do Éter. Vista o Traje de Éter."
      "msg.the_summoner.ether.anchor_fail" = "A âncora não respondeu."
      "msg.the_summoner.arena.busy" = "Você já está na arena. Termine o combate atual."
      "msg.the_summoner.arena.need_demon" = "Materialize um demônio antes de entrar na areia."
      "msg.the_summoner.arena.need_academy" = "A arena só abre dentro da Academia Vocans."
      "msg.the_summoner.arena.go_south" = "Vá até a arena ao sul, onde Sir Caulder espera."
      "msg.the_summoner.arena.failed" = "A arena não conseguiu preparar o combate."
      "msg.the_summoner.arena.start" = "Arena: o combate %s começou. Não saia da areia."
      "msg.the_summoner.arena.left" = "Você deixou a arena. O combate foi anulado."
      "msg.the_summoner.academy.arena_won" = "Sir Caulder: A areia aceitou o seu combate. Volte ao posto para a baixa."
      "msg.the_summoner.academy.enrolled" = "Provost Scipio: Diga direito. Você agora é Noviço de Vocans. Sim, Provost Scipio, senhor."
      "msg.the_summoner.academy.need_enroll" = "O Provost Scipio precisa matriculá-lo antes das missões."
      "msg.the_summoner.academy.too_many" = "Você já carrega %s missões. Entregue uma antes de pegar outra."
      "msg.the_summoner.academy.locked" = "Essa missão ainda não foi liberada."
      "msg.the_summoner.academy.accepted" = "Missão aceita: %s — %s"
      "msg.the_summoner.academy.not_done" = "A missão ainda não está cumprida: %s"
      "msg.the_summoner.academy.completed" = "Missão concluída: %s (+%s XP Arcano)"
      "msg.the_summoner.academy.only_scipio" = "Só o Provost Scipio concede postos."
      "msg.the_summoner.academy.missing_header" = "Ainda falta para o próximo posto:"
      "msg.the_summoner.academy.need_bind" = "Vincule ao menos um demônio."
      "msg.the_summoner.academy.need_missions_2" = "Conclua 2 missões da academia."
      "msg.the_summoner.academy.need_missions_6" = "Conclua 6 missões da academia."
      "msg.the_summoner.academy.need_missions_12" = "Conclua 12 missões da academia."
      "msg.the_summoner.academy.need_arena_1" = "Vença um combate na arena."
      "msg.the_summoner.academy.need_arena_3" = "Vença 3 combates na arena."
      "msg.the_summoner.academy.need_species_4" = "Descubra 4 espécies."
      "msg.the_summoner.academy.need_fulfilment_20" = "Alcance Plenitude 20."
      "msg.the_summoner.academy.promoted" = "O Provost Scipio o promove a %s. Plenitude +%s."
      "msg.the_summoner.academy.need_library" = "A aula só vale dentro da biblioteca, a leste."
      "msg.the_summoner.academy.library_done" = "Major Goodwin: Você já catalogou o que estes livros guardam."
      "msg.the_summoner.academy.library_reveal" = "Goodwin abre um fólio: %s entra no Demonólogo."
      "msg.the_summoner.demon.level_up" = "%s subiu para o nível %s."
      "msg.the_summoner.dex.new" = "Nova espécie catalogada: %s. Abra o Grimório com F."
      "msg.the_summoner.shield.torn" = "O golpe demoníaco rasgou o escudo de mana."
      "msg.the_summoner.shield.empty" = "O escudo de mana caiu: sua mana acabou."
      "msg.the_summoner.shield.down" = "Escudo de mana desfeito."
      "msg.the_summoner.shield.up" = "Escudo de mana erguido. Ele drena 1 de mana por segundo."
      "msg.the_summoner.spell.mana" = "Mana insuficiente (%s). Vincule um demônio para ter mana."
      "msg.the_summoner.target.need_demon" = "Materialize o demônio antes de marcar um alvo."
      "msg.the_summoner.target.invalid" = "Mire em um inimigo válido."
      "msg.the_summoner.target.ally" = "Esse demônio é seu aliado."
      "msg.the_summoner.target.not_enemy" = "Esse alvo não é um inimigo."
      "msg.the_summoner.target.far" = "O alvo está longe demais para a mira."
      "msg.the_summoner.target.marked" = "%s vai atacar %s."
      "msg.the_summoner.attack.need_demon" = "Materialize o demônio antes de ordenar um ataque."
      "msg.the_summoner.attack.cooldown" = "%s ainda está se recompondo."
      "msg.the_summoner.attack.mana" = "Mana insuficiente para ordenar o ataque (%s)."
      "msg.the_summoner.attack.used" = "%s usou %s."
      "msg.the_summoner.frenzy.start" = "Seus demônios perderam o vínculo e entraram em frenesi."
      "msg.the_summoner.frenzy.returned" = "%s voltou ao Éter. Ele só poderá ser chamado de novo em 90 segundos."
      "msg.the_summoner.frenzy.dissipated" = "%s se dissipou no Éter. Infunda-o da próxima vez antes que a vida acabe. Nova invocação em 90s."
      "msg.the_summoner.orc.scroll_drop" = "O Orc deixou cair um Pergaminho de Invocação: %s."
      "msg.the_summoner.command.header" = "=== Grimório do Invocador ==="
      "msg.the_summoner.command.status" = "Plenitude: %s / %s | Mana: %s/%s"
      "msg.the_summoner.command.none" = "Demônios vinculados: nenhum"
      "msg.the_summoner.command.demon_line" = "[%s] %s (Nv.%s, Classe %s) HP %s | %s"
      "msg.the_summoner.command.released_all" = "Você dissolveu seus vínculos e libertou %s demônio(s) de volta ao Éter."
      "msg.the_summoner.command.bad_slot" = "Slot inválido ou vazio."
      "msg.the_summoner.command.released" = "Você libertou %s de volta ao Éter."
      "msg.the_summoner.command.discover_all" = "Todas as espécies do Demonólogo foram catalogadas."
      "msg.the_summoner.state.infused" = "Infuso"
      "msg.the_summoner.state.materialized" = "Materializado"
    }
  }
  foreach ($k in $pairs.Keys) { $map[$k] = $pairs[$k] }
}

Add-Common $en $true
Add-Common $pt $false

$missionsEn = @{
  lovett_bind = @("The first bond","Bind a demon with a scroll or on the western pentacle.","Captain Lovett wants to see a steady bond.")
  lovett_call = @("Call and recall","Materialize a demon, then recall it to the scroll.","A vessel only serves if you can open and close the bond.")
  lovett_three = @("Three houses","Keep three demons bound at once.","Fulfilment and discipline. Three bonds, no more than you can hold.")
  goodwin_three = @("Three names","Discover three species in the Demonologist.","Approach wild demons or study in the library.")
  goodwin_study = @("Library lesson","In the eastern library, ask Major Goodwin to reveal a species.","Vocans books know what the field has not shown.")
  goodwin_eight = @("Eight cards","Discover eight species.","A battlemage does not fight what they cannot name.")
  goodwin_repeat = @("Another reading","Discover two more hidden species.","The library stays open to those who have proven study.")
  arcturus_blood = @("First blood","Defeat three enemies yourself or with your demon.","On the front line the demon is your life. Prove you can use it.")
  arcturus_orcs = @("Orc patrol","Defeat two Orcs, Goblins, or a war rhino.","The southern camps do not wait for lessons to end.")
  arcturus_capture = @("Field capture","Capture a wild or frenzied demon.","An empty scroll and steady nerves.")
  arcturus_repeat = @("War round","Defeat four more enemies.","Arcturus does not train desk soldiers.")
  caulder_bout1 = @("Sand and Goblins","Win the first arena bout against two Goblins.","Sir Caulder points to the southern arena. Materialize the demon first.")
  caulder_bout2 = @("The arena Orc","Win the second bout: an Orc warrior on the sand.","He will come with his own demon. Do not fight alone.")
  caulder_bout3 = @("Shaman and escort","Win the third bout: an Orc shaman and a Goblin.","Caulder's last trial before the battlemage rank.")
  caulder_repeat = @("Another lap","Win another training bout.","The sand does not lie. Come back when you want to sweat again.")
  scipio_rounds = @("The round of posts","Complete at least one mission from Lovett, Goodwin, Arcturus and Caulder.","The Provost does not promote those who flatter only one teacher.")
}
$missionsPt = @{
  lovett_bind = @("O primeiro vínculo","Vincule um demônio com pergaminho ou no pentáculo da sala oeste.","A Capitã Lovett quer ver um vínculo estável.")
  lovett_call = @("Chamar e recolher","Materialize um demônio e depois o recolha ao pergaminho.","O recipiente só serve se você souber abrir e fechar o vínculo.")
  lovett_three = @("Três casas no peito","Mantenha três demônios vinculados ao mesmo tempo.","Plenitude e disciplina. Três vínculos, nenhum a mais do que você aguenta.")
  goodwin_three = @("Três nomes no catálogo","Descubra três espécies no Demonólogo.","Aproxime-se de demônios selvagens ou estude na biblioteca.")
  goodwin_study = @("Aula na biblioteca","Na biblioteca leste, peça ao Major Goodwin para revelar uma espécie.","Os livros de Vocans sabem o que o campo ainda não mostrou.")
  goodwin_eight = @("Oito fichas","Descubra oito espécies.","Um mago de guerra não luta contra o que não sabe nomear.")
  goodwin_repeat = @("Nova leitura","Descubra mais duas espécies ainda ocultas.","A biblioteca continua aberta a quem já provou estudo.")
  arcturus_blood = @("Primeiro sangue","Derrote três inimigos com você ou com o seu demônio.","Na linha de frente o demônio é a sua vida. Prove que sabe usá-lo.")
  arcturus_orcs = @("Patrulha contra Orcs","Derrote dois Orcs, Goblins ou um rinoceronte de guerra.","Os acampamentos do sul não esperam o fim das aulas.")
  arcturus_capture = @("Captura de campo","Capture um demônio selvagem ou em frenesi.","Um pergaminho vazio e nervos firmes.")
  arcturus_repeat = @("Ronda de guerra","Derrote mais quatro inimigos.","Arcturus não forma soldados de gabinete.")
  caulder_bout1 = @("Areia e Goblins","Vença o primeiro combate da arena contra dois Goblins.","Sir Caulder aponta a arena ao sul. Materialize o demônio antes de entrar.")
  caulder_bout2 = @("O Orc da arena","Vença o segundo combate: um Orc guerreiro na areia.","Ele virá com o próprio demônio. Não lute sozinho.")
  caulder_bout3 = @("Xamã e escolta","Vença o terceiro combate: um Xamã Orc e um Goblin.","A última prova de Caulder antes do posto de mago de guerra.")
  caulder_repeat = @("Mais uma volta na arena","Vença mais um combate de treino.","A areia não mente. Volte quando quiser suar de novo.")
  scipio_rounds = @("A volta pelos postos","Conclua ao menos uma missão de Lovett, Goodwin, Arcturus e Caulder.","O Provost não promove quem só bajula um professor.")
}

foreach ($id in $missionsEn.Keys) {
  $en["mission.the_summoner.$id.title"] = $missionsEn[$id][0]
  $en["mission.the_summoner.$id.brief"] = $missionsEn[$id][1]
  $en["mission.the_summoner.$id.hint"] = $missionsEn[$id][2]
  $pt["mission.the_summoner.$id.title"] = $missionsPt[$id][0]
  $pt["mission.the_summoner.$id.brief"] = $missionsPt[$id][1]
  $pt["mission.the_summoner.$id.hint"] = $missionsPt[$id][2]
}

$speciesEn = @{
  lesser_mite="Lesser Mite"; scarab_mite="Scarab Mite"; damsel="Damsel"; pyrausta="Pyrausta"; will_o_the_wisp="Will O The Wisp"
  lavellan="Lavellan"; jackalope="Jackalope"; kappa="Kappa"; baku="Baku"; coatl="Coatl"; enfield="Enfield"; canid="Canid"
  vulpid="Vulpid"; salamander="Salamander"; golem="Golem"; gorgon="Gorgon"; gryphon="Gryphon"; wyvern="Wyvern"; phoenix="Phoenix"
  barkling="Barkling"; arach="Arach"; kamaitachi="Kamaitachi"; raiju="Raiju"; felid="Felid"; anubid="Anubid"; lycan="Lycan"
  caladrius="Caladrius"; gryphowl="Gryphowl"; chamrosh="Chamrosh"; shrike="Shrike"; vesp="Vesp"; strix="Strix"; hydra="Hydra"
  sobek="Sobek"; nanaue="Nanaue"; oni="Oni"; hippogriff="Hippogriff"; sleipnir="Sleipnir"; ahool="Ahool"; wraith="Wraith"
  gremlin="Gremlin"; manticore="Manticore"; barghest="Barghest"
}
$speciesPt = @{
  lesser_mite="Ácaro Menor"; scarab_mite="Ácaro Escaravelho"; damsel="Donzela"; pyrausta="Pyrausta"; will_o_the_wisp="Fogo-Fátuo"
  lavellan="Lavellan"; jackalope="Lebre-Galhada"; kappa="Kappa"; baku="Baku"; coatl="Coatl"; enfield="Enfield"; canid="Canídeo"
  vulpid="Vulpídeo"; salamander="Salamandra"; golem="Golem"; gorgon="Górgona"; gryphon="Grifo"; wyvern="Wyvern"; phoenix="Fênix"
  barkling="Barkling"; arach="Arach"; kamaitachi="Kamaitachi"; raiju="Raiju"; felid="Felídeo"; anubid="Anúbis"; lycan="Licano"
  caladrius="Caladrius"; gryphowl="Grifocoruja"; chamrosh="Chamrosh"; shrike="Picanço"; vesp="Vesp"; strix="Strix"; hydra="Hidra"
  sobek="Sobek"; nanaue="Nanaue"; oni="Oni"; hippogriff="Hipogrifo"; sleipnir="Sleipnir"; ahool="Ahool"; wraith="Espectro"
  gremlin="Gremlin"; manticore="Mantícora"; barghest="Barghest"
}
foreach ($id in $speciesEn.Keys) {
  $en["species.the_summoner.$id"] = $speciesEn[$id]
  $pt["species.the_summoner.$id"] = $speciesPt[$id]
}

function Merge-Lang([string]$path, $extra) {
  $json = Get-Content -Raw -Encoding UTF8 $path | ConvertFrom-Json
  $map = [ordered]@{}
  foreach ($p in $json.PSObject.Properties) { $map[$p.Name] = $p.Value }
  foreach ($k in $extra.Keys) { $map[$k] = $extra[$k] }
  $lines = New-Object System.Collections.Generic.List[string]
  $lines.Add("{")
  $keys = @($map.Keys)
  for ($i = 0; $i -lt $keys.Count; $i++) {
    $comma = if ($i -lt $keys.Count - 1) { "," } else { "" }
    $val = [string]$map[$keys[$i]]
    $val = $val.Replace('\','\\').Replace('"','\"')
    $lines.Add(('  "{0}": "{1}"{2}' -f $keys[$i], $val, $comma))
  }
  $lines.Add("}")
  [System.IO.File]::WriteAllLines($path, $lines, $utf8)
}

$root = "C:\Users\eduar\IdeaProjects\The-Summoner-0.9\src\main\resources\assets\the_summoner\lang"
Merge-Lang (Join-Path $root "en_us.json") $en
Merge-Lang (Join-Path $root "pt_br.json") $pt
Write-Output "lang merged"
