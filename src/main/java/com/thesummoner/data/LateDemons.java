package com.thesummoner.data;

import com.thesummoner.data.DemonSpeciesRegistry.DemonAttack;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;

import java.util.List;
import java.util.Map;

import static com.thesummoner.data.DemonSpeciesRegistry.register;

/** Demônios que os livros descrevem e o catálogo ainda não tinha. */
final class LateDemons {
    private LateDemons() {
    }

    static void load() {
        add("zaratan", 45, "Zaratan", 12, "Água", "Pântanos e mares do Éter",
                "Tartaruga demoníaca de casco largo. No Éter, um Zaratan pode carregar um grupo inteiro.",
                atk("Casco", 1, "Defesa", "Recolhe-se e resiste aos golpes."),
                atk("Investida do Casco", 3, "Investida", "Avança e empurra quem está na frente."),
                atk("Maré", 5, "Área • Água", "O peso do corpo levanta água e derruba os próximos."));
        add("peryton", 46, "Peryton", 10, "Vento", "Céus de Hominum",
                "Cervo alado de galhada e garras. Montaria do Corpo Celeste.",
                atk("Galhada", 1, "Corpo-a-Corpo", "Investe com a galhada."),
                atk("Mergulho", 3, "Corpo-a-Corpo", "Cai do céu com as garras."),
                atk("Voo de Patrulha", 5, "Suporte", "Dá velocidade e queda lenta ao cavaleiro."));
        add("alicorn", 47, "Alicórnio", 11, "Luz", "Planícies",
                "Cavalo branco alado, de chifre longo. Raro no arsenal de Hominum.",
                atk("Chifre", 1, "Corpo-a-Corpo", "Perfura o alvo com o chifre."),
                atk("Luz Curativa", 3, "Suporte", "O chifre fecha parte das feridas do invocador."),
                atk("Carga Alada", 5, "Investida", "Atravessa o ar e atropela a linha inimiga."));
        add("polarion", 48, "Polarion", 12, "Gelo", "Picos frios",
                "Ave de plumagem azul, prima do Caladrius. O toque dela esfria o ar.",
                atk("Pena Gélida", 1, "Distância • Gelo", "Dispara uma pena que atrasa o alvo."),
                atk("Asa de Geada", 3, "Área • Gelo", "O bater das asas congela o chão ao redor."),
                atk("Abrigo Frio", 5, "Suporte", "Protege o invocador e lhe dá regeneração breve."));
        add("halcyon", 49, "Halcyon", 12, "Raio", "Tempestades",
                "Ave de plumagem amarela, prima do Caladrius. Carrega raio nas asas.",
                atk("Pena Elétrica", 1, "Distância • Raio", "Solta uma descarga curta."),
                atk("Mergulho de Tempestade", 3, "Corpo-a-Corpo", "Cai envolta em faíscas."),
                atk("Clarão", 5, "Área • Raio", "Um clarão atrasa e fere quem está perto."));
        add("nandi", 50, "Nandi", 12, "Fera", "Corcillum",
                "Urso demoníaco de presas longas. O príncipe Harold o invocou na revolta de Corcillum.",
                atk("Patada", 1, "Corpo-a-Corpo", "Uma patada pesada derruba o alvo."),
                atk("Rugido", 3, "Controle", "O rugido atrasa quem está perto."),
                atk("Presas", 5, "Corpo-a-Corpo", "Morde e segura a presa."));
        add("catoblepas", 51, "Catoblepas", 9, "Veneno", "Selvas do Éter",
                "Herbívoro tóxico. Come plantas venenosas e o bafo pode matar.",
                atk("Chifrada", 1, "Corpo-a-Corpo", "Gira a cabeça e fura com o chifre."),
                atk("Bafo Tóxico", 3, "Área • Veneno", "Solta um vapor que envenena quem está perto."),
                atk("Pisão", 5, "Área", "O peso do corpo derruba os próximos."));
        add("wendigo", 52, "Wendigo", 13, "Fome", "Campos de Caça",
                "Predador raro, de braços longos e galhada. Só os xamãs orcs mais fortes o usam.",
                atk("Garras Longas", 1, "Corpo-a-Corpo", "Alcança o alvo de longe com as garras."),
                atk("Fome", 3, "Corpo-a-Corpo", "Morde e recupera parte da própria vida."),
                atk("Caçada Noturna", 5, "Mobilidade", "Cruza a escuridão e golpeia pelas costas."));
        add("minotaur", 53, "Minotauro", 11, "Fera", "Campos de Caça",
                "Humanoide de cabeça de touro e chifres longos.",
                atk("Chifrada", 1, "Investida", "Abaixa a cabeça e arremessa o alvo."),
                atk("Pisão", 3, "Área", "Bate o casco e derruba quem está perto."),
                atk("Fúria", 5, "Corpo-a-Corpo", "Dois golpes seguidos com os punhos."));
        add("ifrit", 54, "Ifrit", 12, "Fogo", "Éter",
                "Demônio humanoide de fogo. A carne dele arde.",
                atk("Toque Ardente", 1, "Corpo-a-Corpo • Fogo", "O toque deixa o alvo em chamas."),
                atk("Lança de Fogo", 3, "Distância • Fogo", "Arremessa uma língua de fogo."),
                atk("Corpo em Brasa", 5, "Área • Fogo", "A chama do corpo fere quem se aproxima."));
        add("dragon", 55, "Dragão", 18, "Fogo", "Montanhas e vulcões",
                "Forma seguinte ao Drake. Os orcs dizem que só um albino a controlaria.",
                atk("Bafo de Dragão", 1, "Distância • Fogo", "Uma coluna de fogo atravessa o alvo."),
                atk("Asas", 3, "Área", "O bater das asas derruba quem está perto."),
                atk("Garra Real", 5, "Corpo-a-Corpo", "As garras abrem a guarda do inimigo."));
        add("mara", 56, "Mara", 4, "Fera", "Selvas orcs",
                "Montaria esguia dos gremlins, rápida entre as árvores.",
                atk("Investida", 1, "Investida", "Corre e atropela o alvo."),
                atk("Salto", 3, "Mobilidade", "Salta por cima do inimigo e golpeia."),
                atk("Galope", 5, "Suporte", "Acelera a si e ao cavaleiro."));
    }

    private static DemonAttack atk(String name, int level, String type, String desc) {
        return new DemonAttack(name, level, type, desc);
    }

    private static void add(String path, int number, String name, int demonClass, String element,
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
