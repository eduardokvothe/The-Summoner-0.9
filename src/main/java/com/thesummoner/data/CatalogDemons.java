package com.thesummoner.data;

import com.thesummoner.data.DemonSpeciesRegistry.DemonAttack;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;

import java.util.List;
import java.util.Map;

import static com.thesummoner.data.DemonSpeciesRegistry.register;

/** Especies acrescentadas ao catalogo. */
final class CatalogDemons {
    private CatalogDemons() {
    }

    static void load() {
        catalog("barkling", 20, "Barkling", 3, "Terra", "Florestas",
                "Quadrúpede de couro marrom com lâminas nas costas. Camufla-se entre troncos.",
                "Lâminas Dorsais", "Corpo-a-Corpo", "Corta quem se aproxima pelas costas.");
        catalog("arach", 21, "Arach", 3, "Veneno", "Cavernas e selvas",
                "Aracnídeo gigante de carapaça escura. O vínculo protege o invocador contra veneno.",
                "Presas Venenosas", "Veneno", "Injeta veneno e dispara teias.");
        catalog("kamaitachi", 22, "Kamaitachi", 3, "Vento", "Selvas",
                "Doninha demoníaca com lâminas ósseas no lugar das patas.",
                "Corte das Lâminas", "Corpo-a-Corpo", "Avança em túneis e abre cortes profundos.");
        catalog("raiju", 23, "Raiju", 3, "Raio", "Florestas",
                "Mustelídeo de pelo azul elétrico. Dispara descargas pela cauda.",
                "Descarga da Cauda", "Distância • Raio", "Solta um raio curto contra o alvo.");
        catalog("felid", 24, "Felídeo", 4, "Sombra", "Selvas",
                "Pantera demoníaca musculosa, furtiva e capaz de saltos longos.",
                "Salto Dilacerante", "Corpo-a-Corpo", "Cai sobre o alvo com garras retráteis.");
        catalog("anubid", 25, "Anúbis", 4, "Areia", "Desertos",
                "Humanoide de cabeça de chacal, disciplinado no corpo a corpo.",
                "Golpe do Deserto", "Corpo-a-Corpo", "Luta com postura de guarda e mordida.");
        catalog("lycan", 26, "Licano", 4, "Fera", "Florestas e taigas",
                "Humanoide lupino de pelagem cinza, forte e feito para caçar em matilha.",
                "Uivo de Caça", "Controle", "Intimida inimigos próximos e avança.");
        catalog("caladrius", 27, "Caladrius", 4, "Cura", "Florestas altas",
                "Ave branca rara. Suas penas fecham ferimentos graves.",
                "Penas Curativas", "Suporte", "Pousa e restaura parte da vida do invocador.");
        catalog("gryphowl", 28, "Grifocoruja", 4, "Noite", "Copas das florestas",
                "Híbrido de coruja e felino, com visão noturna e voo silencioso.",
                "Mergulho Noturno", "Corpo-a-Corpo", "Cai das copas com garras afiadas.");
        catalog("chamrosh", 29, "Chamrosh", 4, "Vento", "Montanhas e planaltos",
                "Grifo em miniatura, rápido o bastante para reconhecimento aéreo.",
                "Rasante", "Distância", "Passa em voo baixo e golpeia o alvo.");
        catalog("shrike", 30, "Picanço", 3, "Vento", "Selvas e savanas",
                "Ave predadora negra de garras longas, comum em bandos migratórios.",
                "Empalar", "Corpo-a-Corpo", "Fura o alvo com o bico curvo.");
        catalog("vesp", 31, "Vesp", 2, "Veneno", "Selvas orcs",
                "Híbrido de abelha e vespa do tamanho de um pombo. Ataca em enxame.",
                "Ferrão", "Veneno", "Ferroa e deixa o alvo lento.");
        catalog("strix", 32, "Strix", 4, "Noite", "Selvas orcs",
                "Coruja quadrúpede de pontas vermelhas, usada no suporte aéreo orc.",
                "Bote Noturno", "Corpo-a-Corpo", "Ataca de cima com o bico.");
        catalog("hydra", 33, "Hidra", 4, "Água", "Pântanos",
                "Lagarto montável de três cabeças e garras negras.",
                "Três Mordidas", "Corpo-a-Corpo", "As três cabeças golpeiam juntas.");
        catalog("sobek", 34, "Sobek", 4, "Água", "Pântanos e rios",
                "Crocodilo bípede de focinho serrado e cauda pesada.",
                "Giro de Cauda", "Área", "Derruba quem está perto da margem.");
        catalog("nanaue", 35, "Nanaue", 5, "Fera", "Selvas",
                "Híbrido de tubarão e macaco, brutal na vanguarda orc.",
                "Mordida Serrilhada", "Corpo-a-Corpo", "Salta e dilacera com várias fileiras de dentes.");
        catalog("oni", 36, "Oni", 5, "Fera", "Território orc",
                "Humanoide colossal de pele vermelha e chifres, maior que um orc.",
                "Pancada", "Corpo-a-Corpo", "Esmaga a formação inimiga.");
        catalog("hippogriff", 37, "Hipogrifo", 5, "Vento", "Planícies",
                "Montaria aérea de cabeça de águia e corpo de cavalo.",
                "Investida Aérea", "Corpo-a-Corpo", "Mergulha com garras e bico.");
        catalog("sleipnir", 38, "Sleipnir", 5, "Terra", "Planícies e savanas",
                "Cavalo de seis patas, uma das montarias terrestres mais velozes.",
                "Carga", "Corpo-a-Corpo", "Atropela a linha inimiga.");
        catalog("ahool", 39, "Ahool", 5, "Noite", "Montanhas orcs",
                "Morcego gigante de musculatura símia e presas longas.",
                "Guincho", "Área", "Localiza presas no escuro e cai sobre elas.");
        catalog("wraith", 40, "Espectro", 3, "Éter", "Terras Mortas",
                "Sombra alta de manto rasgado. Caça nas Terras Mortas, onde o ar já é veneno.",
                "Toque Gélido", "Corpo-a-Corpo", "Atravessa a névoa e golpeia com as mãos frias.");
        catalog("gremlin", 41, "Gremlin", 2, "Éter", "Campos de Caça",
                "Diabrete ágil dos Campos de Caça, ladrão de metal e de fôlego.",
                "Mordida Rápida", "Corpo-a-Corpo", "Avança em saltos curtos e some na relva cinzenta.");
        catalog("manticore", 42, "Mantícora", 4, "Éter", "Campos de Caça",
                "Leão alado de cauda de escorpião. Os cadetes de Vocans a temem nos Campos de Caça.",
                "Ferrão da Cauda", "Veneno", "Crava o ferrão e bate as asas para derrubar o alvo.");
        catalog("barghest", 43, "Barghest", 4, "Éter", "Terras Mortas",
                "Cão negro de chifres e olhos de brasa, senhor das matilhas das Terras Mortas.",
                "Uivo das Cinzas", "Controle", "O uivo prende o medo e a matilha avança.");
        catalog("drake", 44, "Drake", 5, "Fogo", "Montanhas e desertos",
                "Dragão menor de asas curtas. Os livros o tratam como forma maior, rara e territorial.",
                "Bafo de Brasa", "Distância • Fogo", "Cospe uma língua de fogo contra o alvo.");
    }

    private static void catalog(String path, int number, String name, int demonClass, String element,
                                String habitat, String description, String attack, String type, String attackDesc) {
        register(new DemonEntry(
                "the_summoner:" + path,
                number,
                name,
                demonClass,
                element,
                habitat,
                description,
                List.of(new DemonAttack(attack, 1, type, attackDesc)),
                Map.of('B', 0xFF64748B),
                new String[]{
                        "................", "................", "................", "................",
                        "................", "................", "................", "................",
                        "................", "................", "................", "................",
                        "................", "................", "................", "................"
                }
        ));
    }
}
