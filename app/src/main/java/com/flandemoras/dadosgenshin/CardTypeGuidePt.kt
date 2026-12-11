package com.flandemoras.dadosgenshin

internal val cardGuidePt = listOf(
    CardGuideSection("reading", "Como ler uma carta", "Identifique o tipo, o momento e a origem.", listOf(
        GuideTopic("Tipo e zona", "Identifique o que é a carta e para qual zona ela vai após ser resolvida."),
        GuideTopic("Momento", "Confira quando a carta pode ser jogada ou qual condição ativa seu efeito. «Ação de Combate» indica que você passa a vez após resolver a carta. É uma regra de turno."),
        GuideTopic("Origem", "Veja se a carta veio no baralho inicial ou se um efeito a criou durante a partida. Nos dois casos, ela mantém seu tipo, como Evento, Suporte ou Equipamento. O texto específico da carta prevalece.")
    )),
    CardGuideSection("character", "Personagem", "Começa na mesa e usa as habilidades da sua ficha.", listOf(
        GuideTopic("Na mesa", "Seus três personagens começam na mesa, separados das trinta cartas de ação. Um é o personagem ativo e os outros ficam na reserva. Você perde se ficar sem personagens."),
        GuideTopic("Vida, Energia e habilidades", "A Vida mede quanto Dano o personagem suporta. A Energia é usada para o Supremo quando a ficha a exige. Ataque Normal, Habilidade Elemental e Supremo são habilidades da ficha. Pague os Dados e a Energia indicados. Cada passiva é ativada quando sua própria condição é atendida."),
        GuideTopic("Recursos especiais e categorias", "O tipo de arma, o elemento e as afiliações servem para Equipamentos, requisitos e efeitos.",
            "A Astúcia Serpentina é um recurso de Skirk com regras próprias, independente da Energia.")
    )),
    CardGuideSection("action", "Cartas de ação", "São jogadas da sua mão durante o seu turno.", listOf(
        GuideTopic("Baralho e condições", "O baralho contém 30 cartas de ação elegíveis. Em geral, você pode incluir até duas cópias de cada carta, com exceções. No seu turno, pague o custo e cumpra os requisitos de condição e alvo antes de resolver a carta."),
        GuideTopic("Dados e custos", "Um custo elemental exige Dados do elemento indicado ou Dados Omni. Se o custo pedir Dados do mesmo elemento, escolha um único elemento e complete com Dados Omni. Se não especificar elemento, você pode misturar Dados. Distinga o custo original impresso do custo atual modificado, conforme o efeito.",
            "Dois Dados do mesmo elemento podem ser pagos com dois Dados Pyro ou com um Dado Pyro e um Omni."),
        GuideTopic("Ação Rápida e Ação de Combate", "Jogar uma carta geralmente é uma Ação Rápida: você continua no seu turno, sem abrir uma janela de reação durante o turno do rival. Usar uma habilidade ou trocar voluntariamente de personagem costuma ser uma Ação de Combate. Algumas cartas e efeitos mudam essas regras. Se a carta indicar «Ação de Combate», resolva seu texto e passe a vez. Se o rival já encerrou a rodada, só você pode continuar agindo.",
            "Uma carta de custo 0 continua sendo uma Ação de Combate se o texto assim indicar."),
        GuideTopic("Sintonia Elemental", "Descarte uma carta para converter um Dado elegível ao elemento do seu personagem ativo. Descartar por Sintonia Elemental não ativa o efeito de jogar a carta.")
    )),
    CardGuideSection("equipment", "Equipamento", "Permanece com o personagem que o equipou.", listOf(
        GuideTopic("Como equipar", "O Equipamento fica no alvo, mesmo que o personagem ativo mude. Confira o alvo e o limite indicados."),
        GuideTopic("Arma", "Equipe uma arma compatível com o tipo do personagem: Espada, Espadão, Lança, Arco ou Catalisador. Cada personagem comporta uma arma. A nova substitui a anterior."),
        GuideTopic("Artefato", "Cada personagem comporta um Artefato. O novo substitui o anterior. O texto pode conceder proteção, aumentar o Dano, fornecer recursos ou modificar custos."),
        GuideTopic("Talento", "Para incluí-lo no baralho, você precisa do personagem indicado. Alguns Talentos executam uma habilidade ao serem equipados e contam como Ação de Combate. Outros podem ser equipados sem passar a vez. Leia os requisitos, como ter o personagem ativo, e o efeito que permanece. Se for um Evento de Talento, resolva-o como Evento, sem equipá-lo."),
        GuideTopic("Técnica Especial", "Ocupa seu próprio espaço, com o máximo de uma por personagem, e concede uma habilidade adicional. Equipar a carta e executar a Técnica são ações diferentes. Ao usá-la, pague o custo próprio da habilidade, acompanhe os Usos e trate-a como Ação de Combate, salvo indicação contrária.",
            "Um personagem pode manter sua arma ao equipar uma Técnica Especial.")
    )),
    CardGuideSection("support", "Suporte", "É colocado em sua própria zona, normalmente com quatro espaços.", listOf(
        GuideTopic("Zona e duração", "Coloque o Suporte em sua zona, separada dos personagens e das invocações. Ele pode ser ativado ao entrar em jogo, em uma fase ou ao cumprir uma condição. Siga os Usos, as rodadas ou a regra impressa. Se os quatro espaços estiverem ocupados, retire um Suporte seu para colocar o novo."),
        GuideTopic("Local", "Representa um efeito ligado a um lugar. A categoria Zona de Aventura identifica certos Locais, que também ficam na zona de Suporte.", "*Vanarana* guarda Dados conforme seu texto."),
        GuideTopic("Companheiro", "Um personagem ou NPC ajuda da zona de Suporte e não recebe turnos de personagem.", "*Liben* troca Dados que sobraram por recursos."),
        GuideTopic("Item", "É uma ferramenta colocada na zona de Suporte.", "O Transformador Paramétrico acumula progresso."),
        GuideTopic("Transmutação Elemental", "É um Suporte de reação com requisitos elementais e efeito próprio. A bênção resultante pode ser outro Suporte e fica fora do baralho inicial se for obtida por efeito.",
            "A Bênção de Supercondutor define condições para os Dados da rolagem. Ao ativar a reação, descarte a carta para escolher uma de suas duas bênçãos. Siga o texto para o momento e o destino.")
    )),
    CardGuideSection("event", "Evento", "Resolva o efeito e retire a carta da mão.", listOf(
        GuideTopic("Resolução", "Jogue o Evento da sua mão e descarte-o ao terminar, salvo se ele indicar outro destino. Se ele criar um Estado ou uma Invocação, o que permanece é o resultado."),
        GuideTopic("Sem subtipo", "Pode criar Dados, comprar cartas, ajustar custos ou aplicar um Estado.",
            "O Treinamento de Armas Recíproco custa 0, aplica Distorção Heptafásica e não encerra o turno. Se um efeito o descartar enquanto estiver na mão, isso não equivale a jogá-lo."),
        GuideTopic("Carta de Evento / Ação de Combate", "O Evento mantém seu tipo e passa a vez ao ser resolvido.",
            "A Fissura do Vazio custa 0 e exige uma carta de custo atual exatamente 3. O jogo descarta ao acaso uma elegível, e Skirk ganha 2 pontos de Astúcia Serpentina. Jogá-la passa a vez. Caos: Extermínio é o Supremo temporário de Skirk enquanto estiver sob o efeito de Distorção Heptafásica. Use-o pela ficha de personagem, sem tirar uma carta adicional."),
        GuideTopic("Comida", "Aplique o efeito aos alvos válidos. Um personagem afetado fica saciado naquela rodada e não recebe outros efeitos de Comida, salvo exceção expressa. Se uma Comida é ativada ao entrar na mão, siga seu texto: o efeito é resolvido sem jogar a carta manualmente nem colocá-la como Suporte."),
        GuideTopic("Ressonância Elemental", "Normalmente exige dois personagens do elemento indicado para incluir a carta no baralho. O requisito é conferido no baralho. As reações conferem os elementos aplicados."),
        GuideTopic("Lenda Arcana", "Também chamada de Técnica Secreta no catálogo em espanhol (Arcane Legend). Você pode incluir uma cópia de cada Lenda Arcana diferente. Se incluir alguma, a mão inicial contém uma delas. Cada jogador só pode jogar uma por partida. Já a Técnica Especial é um Equipamento que concede uma habilidade."),
        GuideTopic("Talento e categorias", "Um Evento de Talento é resolvido como Evento. Categorias de coleção e afiliação servem para requisitos e efeitos.",
            "A categoria Simulanka não altera, por si só, como se resolve um Evento.")
    )),
    CardGuideSection("board-effects", "Invocações e Estados", "Chegam à mesa por um efeito que os cria.", listOf(
        GuideTopic("Invocação", "Invocações ficam fora das trinta cartas de ação e não são jogadas da mão como Eventos. Aparecem em sua zona quando o efeito que as cria é resolvido, com limite normal de quatro por lado. Muitas agem na Fase Final; outras têm seus próprios gatilhos. Marque os Usos ou a duração e retire-as quando indicado. O texto define se renovam, acumulam ou mudam de alvo."),
        GuideTopic("Estado de Personagem e Estado de Combate", "O Estado de Personagem permanece ligado ao mesmo personagem mesmo após uma troca. O Estado de Combate pertence à equipe e se aplica ao alvo indicado, que pode ser o personagem ativo naquele momento."),
        GuideTopic("Usos, rodadas e contadores", "Os Usos diminuem quando o efeito é ativado. As rodadas diminuem conforme a partida avança. «Uma vez por rodada» é um limite que se renova.",
            "Represente Escudos, Infusões, marcas ou Estados de reações com contadores se não precisar de uma carta.")
    )),
    CardGuideSection("table", "Mesa", "Adaptação de Ellie e do catálogo físico para partidas de mesa.", listOf(
        GuideTopic("Extra Deck", "É uma reserva física separada das 30 cartas. Coloque as cartas adicionais onde o efeito indicar: mão, jogo, baralho, Suporte ou Invocação. Compre do baralho durante o turno. As Comidas comuns ficam em seu próprio conjunto, fora do Extra Deck."),
        GuideTopic("Marcadores e Reações", "Se outra carta já explica o efeito, use um marcador. Consulte Reações para ver o efeito de cada reação."),
        GuideTopic("Seletor de efeitos e Mão", "Para efeitos que criam cartas aleatórias sem nomeá-las, use o Seletor de efeitos se houver uma regra correspondente. A Mão só registra o que o seletor adiciona à sua mão. Se o efeito manda o resultado para outra zona, coloque-o lá."),
        GuideTopic("Edição e gatilhos", "Prevalece a ficha impressa da edição usada. O catálogo de mesa pode adaptar os gatilhos da versão digital. «Ao comprar esta carta», «ao entrar na sua mão» e «ao descartá-la» indicam quando o efeito ocorre. Um gatilho que se cumpre na mão ou no descarte não equivale a jogar a carta.")
    ))
)

internal val cardGuideSourcesPt = listOf(
    GuideSource("Regras gerais · HoYoverse", "https://genshin.hoyoverse.com/es/news/detail/26027"),
    GuideSource("Regras avançadas · HoYoverse", "https://genshin.hoyoverse.com/m/en/news/detail/26076"),
    GuideSource("Lenda Arcana · HoYoverse", "https://www.hoyolab.com/article/19815297"),
    GuideSource("Catálogo 7.2 · HoYoverse", "https://genshin.hoyoverse.com/es/news/detail/167187"),
    GuideSource("Caso Skirk · Implementação da comunidade",
        "https://github.com/piovium/genius-invokation/blob/main/packages/data/src/characters/cryo/skirk.gts")
)
