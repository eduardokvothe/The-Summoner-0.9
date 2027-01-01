package com.thesummoner.data;

import com.thesummoner.data.DemonSpeciesRegistry.DemonAttack;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;

import java.util.List;
import java.util.Map;

import static com.thesummoner.data.DemonSpeciesRegistry.register;

/** Especies acrescentadas ao catalogo. Classes seguem a escala dos livros. */
final class CatalogDemons {
    private CatalogDemons() {
    }

    static void load() {
        catalog("barkling", 20, "Barkling", 5, "Terra", "Florestas",
                "Quadrúpede de couro marrom com lâminas nas costas. Camufla-se entre troncos.",
                atk("Lâminas Dorsais", 1, "Corpo-a-Corpo", "Corta quem se aproxima pelas costas."),
                atk("Casca Fechada", 3, "Defesa", "Endurece o couro e reduz o dano recebido."),
                atk("Investida de Tronco", 5, "Investida", "Avança e empurra o alvo contra o chão."));
        catalog("arach", 21, "Arach", 6, "Veneno", "Cavernas e selvas",
                "Aracnídeo gigante de carapaça escura. O vínculo protege o invocador contra veneno.",
                atk("Presas Venenosas", 1, "Veneno", "Injeta veneno e dispara teias."),
                atk("Teia Pegajosa", 3, "Controle", "Prende o alvo e o deixa lento."),
                atk("Salto da Toca", 5, "Corpo-a-Corpo", "Salta da escuridão sobre a presa."));
        catalog("kamaitachi", 22, "Kamaitachi", 5, "Vento", "Selvas",
                "Doninha demoníaca com lâminas ósseas no lugar das patas.",
                atk("Corte das Lâminas", 1, "Corpo-a-Corpo", "Avança em túneis e abre cortes profundos."),
                atk("Rajada Cortante", 3, "Distância • Vento", "Lança um corte de ar contra o alvo."),
                atk("Passo Invisível", 5, "Mobilidade", "Some por um instante e reaparece ao lado do inimigo."));
        catalog("raiju", 23, "Raiju", 5, "Raio", "Florestas",
                "Mustelídeo de pelo azul elétrico. Dispara descargas pela cauda.",
                atk("Descarga da Cauda", 1, "Distância • Raio", "Solta um raio curto contra o alvo."),
                atk("Salto Elétrico", 3, "Corpo-a-Corpo", "Avança envolto em faíscas e deixa o alvo lento."),
                atk("Tempestade Curta", 5, "Área • Raio", "Descarrega raios ao redor do próprio corpo."));
        catalog("felid", 24, "Felídeo", 7, "Sombra", "Selvas",
                "Pantera demoníaca musculosa, furtiva e capaz de saltos longos.",
                atk("Salto Dilacerante", 1, "Corpo-a-Corpo", "Cai sobre o alvo com garras retráteis."),
                atk("Passo nas Sombras", 3, "Mobilidade", "Cruza a sombra e golpeia pelas costas."),
                atk("Rugido da Caçada", 5, "Controle", "Intimida inimigos próximos e ganha velocidade."));
        catalog("anubid", 25, "Anúbis", 7, "Areia", "Desertos",
                "Humanoide de cabeça de chacal, disciplinado no corpo a corpo.",
                atk("Golpe do Deserto", 1, "Corpo-a-Corpo", "Luta com postura de guarda e mordida."),
                atk("Guarda de Areia", 3, "Defesa", "Ergue a guarda e resiste ao próximo golpe."),
                atk("Sentença do Chacal", 5, "Corpo-a-Corpo", "Dois golpes seguidos que enfraquecem o alvo."));
        catalog("lycan", 26, "Licano", 7, "Fera", "Florestas e taigas",
                "Humanoide lupino de pelagem cinza, forte e feito para caçar em matilha.",
                atk("Uivo de Caça", 1, "Controle", "Intimida inimigos próximos e avança."),
                atk("Mordida de Matilha", 3, "Corpo-a-Corpo", "Morde e segura o alvo no lugar."),
                atk("Chamado da Alcateia", 5, "Suporte", "O uivo fortalece o próprio Licano e assusta quem está perto."));
        catalog("caladrius", 27, "Caladrius", 7, "Cura", "Florestas altas",
                "Ave branca rara. Suas penas fecham ferimentos graves.",
                atk("Penas Curativas", 1, "Suporte", "Pousa e restaura parte da vida do invocador."),
                atk("Voo Purificador", 3, "Suporte", "Limpa veneno e fraqueza do invocador."),
                atk("Asa Protetora", 5, "Defesa", "Cobre o invocador e lhe dá regeneração breve."));
        catalog("gryphowl", 28, "Grifocoruja", 4, "Noite", "Copas das florestas",
                "Híbrido de coruja e felino, com visão noturna e voo silencioso.",
                atk("Mergulho Noturno", 1, "Corpo-a-Corpo", "Cai das copas com garras afiadas."),
                atk("Olhos da Noite", 3, "Suporte", "Dá visão noturna ao invocador."),
                atk("Grito das Copas", 5, "Controle", "O grito revela e atrasa quem está perto."));
        catalog("chamrosh", 29, "Chamrosh", 4, "Vento", "Montanhas e planaltos",
                "Grifo em miniatura, rápido o bastante para reconhecimento aéreo. Pequeno demais para montaria.",
                atk("Rasante", 1, "Distância", "Passa em voo baixo e golpeia o alvo."),
                atk("Batedor Aéreo", 3, "Suporte", "Marca ameaças próximas para o invocador."),
                atk("Bico de Falcão", 5, "Corpo-a-Corpo", "Mergulha e fere com o bico."));
        catalog("shrike", 30, "Picanço", 4, "Vento", "Selvas e savanas",
                "Ave predadora negra de garras longas, comum em bandos migratórios.",
                atk("Empalar", 1, "Corpo-a-Corpo", "Fura o alvo com o bico curvo."),
                atk("Bando Negro", 3, "Área", "O voo em bando fere quem está ao redor."),
                atk("Presa no Galho", 5, "Controle", "Deixa o alvo lento, como a presa espetada no espinho."));
        catalog("vesp", 31, "Vesp", 3, "Veneno", "Selvas orcs",
                "Híbrido de abelha e vespa do tamanho de um pombo. Ataca em enxame.",
                atk("Ferrão", 1, "Veneno", "Ferroa e deixa o alvo lento."),
                atk("Enxame", 3, "Área • Veneno", "Várias ferroadas atingem quem está perto."),
                atk("Zumbido", 5, "Controle", "O zumbido atrasa e enfraquece o alvo."));
        catalog("strix", 32, "Strix", 6, "Noite", "Selvas orcs",
                "Coruja quadrúpede de pontas vermelhas, usada no suporte aéreo orc.",
                atk("Bote Noturno", 1, "Corpo-a-Corpo", "Ataca de cima com o bico."),
                atk("Voo Sem Ruído", 3, "Mobilidade", "Aproxima-se sem ser vista e golpeia."),
                atk("Olhar Vermelho", 5, "Suporte", "Revela inimigos no escuro."));
        catalog("hydra", 33, "Hidra", 8, "Água", "Pântanos",
                "Lagarto montável de três cabeças e garras negras.",
                atk("Três Mordidas", 1, "Corpo-a-Corpo", "As três cabeças golpeiam juntas."),
                atk("Bafo do Pântano", 3, "Área • Água", "As cabeças cospem água e derrubam quem está perto."),
                atk("Cauda de Lago", 5, "Área", "A cauda varre a margem e empurra os inimigos."));
        catalog("sobek", 34, "Sobek", 9, "Água", "Pântanos e rios",
                "Crocodilo bípede de focinho serrado e cauda pesada.",
                atk("Giro de Cauda", 1, "Área", "Derruba quem está perto da margem."),
                atk("Mordida Serrilhada", 3, "Corpo-a-Corpo", "Prende o alvo nas mandíbulas."),
                atk("Mergulho", 5, "Mobilidade", "Some na água e reaparece junto do inimigo."));
        catalog("nanaue", 35, "Nanaue", 9, "Fera", "Selvas",
                "Híbrido de tubarão e macaco, brutal na vanguarda orc.",
                atk("Mordida Serrilhada", 1, "Corpo-a-Corpo", "Salta e dilacera com várias fileiras de dentes."),
                atk("Investida da Selva", 3, "Investida", "Atravessa a linha inimiga com o ombro."),
                atk("Frenesi", 5, "Corpo-a-Corpo", "Três golpes rápidos enquanto o cheiro de sangue o agita."));
        catalog("oni", 36, "Oni", 10, "Fera", "Território orc",
                "Humanoide colossal de pele vermelha e chifres, maior que um orc.",
                atk("Pancada", 1, "Corpo-a-Corpo", "Esmaga a formação inimiga."),
                atk("Chifrada", 3, "Investida", "Abaixa os chifres e arremessa o alvo."),
                atk("Pisão", 5, "Área", "O golpe no chão derruba quem está perto."));
        catalog("hippogriff", 37, "Hipogrifo", 10, "Vento", "Planícies",
                "Montaria aérea de cabeça de águia e corpo de cavalo.",
                atk("Investida Aérea", 1, "Corpo-a-Corpo", "Mergulha com garras e bico."),
                atk("Vento das Asas", 3, "Distância • Vento", "O bater das asas empurra o alvo."),
                atk("Grito do Céu", 5, "Suporte", "Dá velocidade e queda lenta ao invocador."));
        catalog("sleipnir", 38, "Sleipnir", 10, "Terra", "Planícies e savanas",
                "Cavalo de seis patas, uma das montarias terrestres mais velozes.",
                atk("Carga", 1, "Corpo-a-Corpo", "Atropela a linha inimiga."),
                atk("Galope", 3, "Suporte", "Acelera a si e ao cavaleiro."),
                atk("Coice Duplo", 5, "Corpo-a-Corpo", "As patas traseiras golpeiam quem se aproxima."));
        catalog("ahool", 39, "Ahool", 11, "Noite", "Montanhas orcs",
                "Morcego gigante de musculatura símia e presas longas.",
                atk("Guincho", 1, "Área", "Localiza presas no escuro e cai sobre elas."),
                atk("Mergulho das Asas", 3, "Corpo-a-Corpo", "Cai do alto com as garras."),
                atk("Eco da Caverna", 5, "Suporte", "Revela criaturas próximas no escuro."));
        catalog("wraith", 40, "Espectro", 8, "Éter", "Terras Mortas",
                "Sombra alta de manto rasgado. Caça nas Terras Mortas, onde o ar já é veneno.",
                atk("Toque Gélido", 1, "Corpo-a-Corpo", "Atravessa a névoa e golpeia com as mãos frias."),
                atk("Passo da Névoa", 3, "Mobilidade", "Cruza a névoa e reaparece junto do alvo."),
                atk("Manto", 5, "Defesa", "O manto o torna difícil de acertar por alguns segundos."));
        catalog("manticore", 42, "Mantícora", 10, "Éter", "Campos de Caça",
                "Leão alado de cauda de escorpião. Os cadetes de Vocans a temem nos Campos de Caça.",
                atk("Ferrão da Cauda", 1, "Veneno", "Crava o ferrão e bate as asas para derrubar o alvo."),
                atk("Salto Alado", 3, "Corpo-a-Corpo", "Salta com as asas e cai sobre a presa."),
                atk("Rugido", 5, "Controle", "O rugido atrasa quem está perto."));
        catalog("barghest", 43, "Barghest", 9, "Éter", "Terras Mortas",
                "Cão negro de chifres e olhos de brasa, senhor das matilhas das Terras Mortas.",
                atk("Uivo das Cinzas", 1, "Controle", "O uivo prende o medo e a matilha avança."),
                atk("Mordida de Brasa", 3, "Corpo-a-Corpo • Fogo", "Morde e deixa o alvo em chamas."),
                atk("Caçada", 5, "Investida", "Corre atrás do alvo e não o larga."));
        catalog("drake", 44, "Drake", 12, "Fogo", "Montanhas e desertos",
                "Primeira forma maior da Salamandra. Dragão menor, raro e territorial.",
                atk("Bafo de Brasa", 1, "Distância • Fogo", "Cospe uma língua de fogo contra o alvo."),
                atk("Garras Ígneas", 3, "Corpo-a-Corpo", "As garras queimam quem chega perto."),
                atk("Saliva Curativa", 5, "Suporte", "A saliva fecha feridas do invocador."));
    }

    private static DemonAttack atk(String name, int level, String type, String desc) {
        return new DemonAttack(name, level, type, desc);
    }

    private static void catalog(String path, int number, String name, int demonClass, String element,
                                String habitat, String description, DemonAttack... attacks) {
        register(new DemonEntry(
                "the_summoner:" + path,
                number,
                name,
                demonClass,
                element,
                habitat,
                description,
                List.of(attacks),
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
