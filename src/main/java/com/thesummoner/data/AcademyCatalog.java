package com.thesummoner.data;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Postos, professores e missões da Academia Vocans. */
public final class AcademyCatalog {

    public static final int RANK_NONE = 0;
    public static final int RANK_NOVICE = 1;
    public static final int RANK_APPRENTICE = 2;
    public static final int RANK_BATTLEMAGE = 3;
    public static final int RANK_MASTER = 4;

    public record Mission(
            String id,
            String professor,
            String title,
            String brief,
            String hint,
            int xp,
            int goal,
            boolean repeatable
    ) {
    }

    private static final Map<String, Mission> MISSIONS = new LinkedHashMap<>();

    static {
        add("lovett_bind", "captain_lovett", "O primeiro vínculo",
                "Vincule um demônio com pergaminho ou no pentáculo da sala oeste.",
                "A Capitã Lovett quer ver um vínculo estável.", 25, 1, false);
        add("lovett_call", "captain_lovett", "Chamar e recolher",
                "Materialize um demônio e depois o recolha ao pergaminho.",
                "O recipiente só serve se você souber abrir e fechar o vínculo.", 20, 2, false);
        add("lovett_three", "captain_lovett", "Três casas no peito",
                "Mantenha três demônios vinculados ao mesmo tempo.",
                "Plenitude e disciplina. Três vínculos, nenhum a mais do que você aguenta.", 40, 3, false);

        add("goodwin_three", "major_goodwin", "Três nomes no catálogo",
                "Descubra três espécies no Demonólogo.",
                "Aproxime-se de demônios selvagens ou estude na biblioteca.", 25, 3, false);
        add("goodwin_study", "major_goodwin", "Aula na biblioteca",
                "Na biblioteca leste, peça ao Major Goodwin para revelar uma espécie.",
                "Os livros de Vocans sabem o que o campo ainda não mostrou.", 20, 1, false);
        add("goodwin_eight", "major_goodwin", "Oito fichas",
                "Descubra oito espécies.",
                "Um mago de guerra não luta contra o que não sabe nomear.", 45, 8, false);
        add("goodwin_repeat", "major_goodwin", "Nova leitura",
                "Descubra mais duas espécies ainda ocultas.",
                "A biblioteca continua aberta a quem já provou estudo.", 18, 2, true);

        add("arcturus_blood", "captain_arcturus", "Primeiro sangue",
                "Derrote três inimigos com você ou com o seu demônio.",
                "Na linha de frente o demônio é a sua vida. Prove que sabe usá-lo.", 30, 3, false);
        add("arcturus_orcs", "captain_arcturus", "Patrulha contra Orcs",
                "Derrote dois Orcs, Goblins ou um rinoceronte de guerra.",
                "Os acampamentos do sul não esperam o fim das aulas.", 40, 2, false);
        add("arcturus_capture", "captain_arcturus", "Captura de campo",
                "Capture um demônio selvagem ou em frenesi.",
                "Um pergaminho vazio e nervos firmes.", 45, 1, false);
        add("arcturus_repeat", "captain_arcturus", "Ronda de guerra",
                "Derrote mais quatro inimigos.",
                "Arcturus não forma soldados de gabinete.", 22, 4, true);

        add("caulder_bout1", "sir_caulder", "Areia e Goblins",
                "Vença o primeiro combate da arena contra dois Goblins.",
                "Sir Caulder aponta a arena ao sul. Materialize o demônio antes de entrar.", 30, 1, false);
        add("caulder_bout2", "sir_caulder", "O Orc da arena",
                "Vença o segundo combate: um Orc guerreiro na areia.",
                "Ele virá com o próprio demônio. Não lute sozinho.", 45, 1, false);
        add("caulder_bout3", "sir_caulder", "Xamã e escolta",
                "Vença o terceiro combate: um Xamã Orc e um Goblin.",
                "A última prova de Caulder antes do posto de mago de guerra.", 60, 1, false);
        add("caulder_repeat", "sir_caulder", "Mais uma volta na arena",
                "Vença mais um combate de treino.",
                "A areia não mente. Volte quando quiser suar de novo.", 28, 1, true);

        add("scipio_rounds", "provost_scipio", "A volta pelos postos",
                "Conclua ao menos uma missão de Lovett, Goodwin, Arcturus e Caulder.",
                "O Provost não promove quem só bajula um professor.", 50, 4, false);
    }

    private AcademyCatalog() {
    }

    private static void add(String id, String professor, String title, String brief, String hint,
                            int xp, int goal, boolean repeatable) {
        MISSIONS.put(id, new Mission(
                id,
                professor,
                "mission.the_summoner." + id + ".title",
                "mission.the_summoner." + id + ".brief",
                "mission.the_summoner." + id + ".hint",
                xp, goal, repeatable));
    }

    @Nullable
    public static Mission get(String id) {
        return MISSIONS.get(id);
    }

    public static List<Mission> all() {
        return List.copyOf(MISSIONS.values());
    }

    public static List<Mission> forProfessor(String professor) {
        List<Mission> list = new ArrayList<>();
        for (Mission mission : MISSIONS.values()) {
            if (mission.professor().equals(professor)) {
                list.add(mission);
            }
        }
        return list;
    }

    public static String rankName(int rank) {
        return "rank.the_summoner." + rank;
    }

    public static String professorName(String id) {
        return "entity.the_summoner." + id;
    }

    public static String professorRole(String id) {
        return "role.the_summoner." + id;
    }
}
