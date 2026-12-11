package com.flandemoras.dadosgenshin

internal val cardGuideEn = listOf(
    CardGuideSection("reading", "How to read a card", "Identify the type, timing, and origin.", listOf(
        GuideTopic("Type and zone", "Identify what kind of card it is and where it goes after it resolves."),
        GuideTopic("Timing", "Check when you can play it or what triggers its effect. «Combat Action» is a turn rule: pass the turn after it resolves."),
        GuideTopic("Origin", "Distinguish cards in the starting deck from those created by effects during play. Both keep their card type, such as event, support, or equipment. The specific card text takes precedence.")
    )),
    CardGuideSection("character", "Character", "Starts on the table and uses the skills on its card.", listOf(
        GuideTopic("On the table", "Your three characters start on the table, separate from the thirty action cards. One is active and the others are on standby. You lose if you have no characters left."),
        GuideTopic("HP, Energy, and skills", "HP measures how much damage a character can take. Energy pays for the Elemental Burst if required. Normal Attacks, Elemental Skills, and Elemental Bursts are skills on the character card. Pay the dice and Energy each skill specifies. Passive skills trigger under their own conditions."),
        GuideTopic("Special resources and tags", "Weapon type, element, and affiliations affect equipment, requirements, and card effects.",
            "*Serpent’s Subtlety* is a resource for Skirk with its own rules, separate from Energy.")
    )),
    CardGuideSection("action", "Action Cards", "Play them from your hand on your turn.", listOf(
        GuideTopic("Deck and requirements", "Your deck has 30 eligible Action Cards. The general limit is two copies of each card, with exceptions. On your turn, pay the stated cost and meet the conditions and targeting requirements before resolving."),
        GuideTopic("Dice and costs", "For an elemental cost, use the specified element or Omni. For matching dice, choose a single element and use Omni as needed. Unaligned dice may be mixed. Distinguish the original printed cost from the current modified cost according to the effect’s wording.",
            "Two matching dice can be paid with two Pyro dice or one Pyro die and one Omni die."),
        GuideTopic("Fast Action and Combat Action", "Playing a card is usually a Fast Action: you keep your turn, and it does not create a window to act on your opponent’s turn. Using a skill or voluntarily switching characters is usually a Combat Action. Some cards and effects change these rules. For a card marked «Combat Action», resolve the text and pass the turn. If your opponent has already ended their round, you are still the only player who can act.",
            "A 0-cost card is still a Combat Action if its text says so."),
        GuideTopic("Elemental Tuning", "Discard a card to turn an eligible die into your active character’s element. Discarding as part of tuning does not trigger the effect of playing the card.")
    )),
    CardGuideSection("equipment", "Equipment", "Stays with the character who equips it.", listOf(
        GuideTopic("Placement", "The equipment stays with its target even after you switch active characters. Check the card’s targeting rules and limits."),
        GuideTopic("Weapon", "Equip a compatible weapon: sword, claymore, polearm, bow, or catalyst. Each character can equip one weapon. A new weapon replaces the previous one."),
        GuideTopic("Artifact", "Each character can equip one artifact. A new artifact replaces the previous one. Its text may provide protection, damage, resources, or cost changes."),
        GuideTopic("Talent", "Your deck needs the specified character to include a Talent. Some Talents use a skill when equipped and are Combat Actions. Others equip without ending the turn. Check requirements, such as whether the character must be active, and read any ongoing effect. Talent events resolve as events and do not equip."),
        GuideTopic("Technique", "Each character can have one Technique in its own slot, granting an extra skill. Equipping the card and using the Technique are separate actions. When using it, pay the skill’s own cost, track its Usages, and treat it as a Combat Action unless its text says otherwise.",
            "A character keeps their weapon when equipping a Technique.")
    )),
    CardGuideSection("support", "Support", "Goes in its own zone, normally with four slots.", listOf(
        GuideTopic("Zone and duration", "Place it in your Support Zone, separate from characters and summons. It may activate on entry, in a phase, or when a condition is met. Follow its Usages, duration, or printed rule. If all four slots are full, remove one of your own supports to place the new one."),
        GuideTopic("Location", "Represents an effect tied to a place. Adventure Site is a tag for certain locations; they use the same Support Zone.", "*Vanarana* saves dice according to its text."),
        GuideTopic("Companion", "A character or NPC helps from the Support Zone and does not take character turns.", "*Liben* trades spare dice for resources."),
        GuideTopic("Item", "A tool placed in the Support Zone.", "*Parametric Transformer* builds progress."),
        GuideTopic("Elemental Transmutation", "A reaction support with elemental requirements and its own effect. A blessing it produces can also be a support and stays outside the starting deck if obtained through an effect.",
            "*Boon of Superconduct* affects the dice in the Roll Phase. On triggering that reaction, discard it and choose one of its two blessings. Follow the text for timing and placement.")
    )),
    CardGuideSection("event", "Event", "Resolves its effect and leaves your hand.", listOf(
        GuideTopic("Resolving an event", "Play the event from your hand and discard it at the end, unless it specifies a different destination. If it creates a status or summon, that result is what stays in play."),
        GuideTopic("No subtype", "Can create dice, draw cards, change costs, or apply a status.",
            "*Mutual Weapon Training* costs 0, applies *Seven-Phase Flash*, and leaves the turn with you. If its trigger discards it while it is in your hand, that is not the same as playing it."),
        GuideTopic("Event Card / Combat Action", "An event keeps its card type and passes the turn after resolving.",
            "*Void Rift* costs 0 and requires a card with a current cost of exactly 3. Randomly discard an eligible card; Skirk gains 2 *Serpent’s Subtlety*. Playing it passes the turn. *Havoc: Extinction* is Skirk’s temporary Burst while under *Seven-Phase Flash*. Use it from the character card, without playing another card."),
        GuideTopic("Food", "Apply the effect to valid targets. An affected character becomes Satiated for the round and cannot receive another Food effect unless explicitly stated. If a Food triggers when it enters the hand, follow its text: it resolves automatically without being played manually or placed as a support."),
        GuideTopic("Elemental Resonance", "Usually requires two characters of the indicated element to include it in a deck. The requirement checks your deck. Reactions check the elements applied to the target."),
        GuideTopic("Arcane Legend", "You can include one copy of each distinct Arcane Legend. If you include any, your opening hand contains one. Each player can play only one during the entire match. A Technique, by contrast, is equipment granting a skill."),
        GuideTopic("Talent and tags", "Talent events resolve as events. Collection or affiliation tags affect eligibility and effects.",
            "The Simulanka tag does not by itself change how an event resolves.")
    )),
    CardGuideSection("board-effects", "Summons and statuses", "Enter play through the effect that creates them.", listOf(
        GuideTopic("Summon", "Summons are not part of the thirty Action Cards and are not played from the hand as events. Place them in their zone when their creation effect resolves, with a normal limit of four per side. Many act in the End Phase; others have their own triggers. Track Usages or duration and remove them as directed. Their text determines whether they refresh, stack, or change targets."),
        GuideTopic("Character Status and Combat Status", "A Character Status stays with its character when you switch. A Combat Status belongs to the team and applies to the specified target, which may be whichever character is currently active."),
        GuideTopic("Usages, rounds, and counters", "Usages decrease when the effect triggers. Rounds count down as play advances. «Once per round» is a limit that resets.",
            "Use counters for shields, infusions, marks, or reaction statuses when a card is not necessary.")
    )),
    CardGuideSection("table", "Tabletop play", "Ellie’s physical-card adaptation for the table.", listOf(
        GuideTopic("Extra Deck", "A physical reserve separate from the 30 cards. Place extra cards where the effect tells you: hand, play, deck, Support Zone, or Summon Zone. The turn draw comes from the deck. Ordinary Food cards have their own pool outside the Extra Deck."),
        GuideTopic("Counters and Reactions", "If another card already explains the effect, use a counter. Check Reactions for each reaction’s effect."),
        GuideTopic("Effect selector and Hand", "For effects that create random unnamed cards, use the Effect Selector if it has the corresponding rule. Hand tracks only cards the selector adds to your hand. If the result goes to a different zone, place it there."),
        GuideTopic("Edition and triggers", "Use the printed card for your edition as the authority. The tabletop catalog may adapt triggers from the digital client. «When drawn», «when it enters your hand», and «when discarded» specify when an effect occurs. Triggering an effect in hand or on discard is not the same as playing the card.")
    ))
)

internal val cardGuideSourcesEn = listOf(
    GuideSource("General rules · HoYoverse", "https://genshin.hoyoverse.com/es/news/detail/26027"),
    GuideSource("Advanced rules · HoYoverse", "https://genshin.hoyoverse.com/m/en/news/detail/26076"),
    GuideSource("Arcane Legend · HoYoverse", "https://www.hoyolab.com/article/19815297"),
    GuideSource("7.2 catalog · HoYoverse", "https://genshin.hoyoverse.com/es/news/detail/167187"),
    GuideSource("Skirk example · Community implementation", "https://github.com/piovium/genius-invokation/blob/main/packages/data/src/characters/cryo/skirk.gts")
)
