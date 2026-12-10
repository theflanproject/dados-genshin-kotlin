package com.flandemoras.dadosgenshin

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class EffectsTest {
    private val pool = listOf(11, 12, 13, 14, 15)

    @Test fun drawsWithAndWithoutReplacementAndPrefersAbsentCards() {
        val repeating = sampleCards(listOf(11), 3, true, Random(1))
        assertEquals(listOf(11, 11, 11), repeating)
        assertEquals(pool.toSet(), sampleCards(pool, 5, false, Random(1)).toSet())
        assertEquals(listOf(15), sampleCards(pool, 1, true, Random(1), true, (11..14).toSet()))
        val fresh = sampleCards(pool, 2, true, Random(1), true, (11..13).toSet())
        assertEquals(setOf(14, 15), fresh.toSet())
        assertTrue(sampleCards(pool, 1, true, Random(1), true, pool.toSet()).single() in pool)
    }

    @Test fun resolvesTwoApplicableEremiteCriteriaAndRestoresTheSameOffers() {
        val effect = effect(
            step(condition = "Elemento"), step(pool = (21..25).toList(), condition = "Arma"),
            step(pool = (31..35).toList(), condition = "Afiliación")
        )
        val started = startEffect(effect, EffectInputs(criteria = setOf(0, 1)), Random(42))
        assertEquals(2, started.offers.size)
        assertEquals(3, started.current!!.cards.toSet().size)
        assertSame(started, started.advance())
        val selected = started.toggle(1)
        val restored = roundTrip(selected)
        assertEquals(selected, restored)
        val first = restored.current!!.cards[1]
        val secondStep = restored.advance()
        assertTrue(secondStep.handCards().isEmpty())
        val second = secondStep.current!!.cards[2]
        val done = secondStep.toggle(2).advance()
        assertEquals(listOf(first, second), done.handCards().map(HandCard::card))
        assertSame(done, done.advance())
        assertEquals(done.handCards(), mergeHand(done.handCards(), done.handCards()))
    }

    @Test fun presentsFullFixedListAndStoresRepeatedCardsAsSeparateInstances() {
        val fixed = effect(step(pool = pool.take(3), fixed = true))
        assertEquals(pool.take(3), startEffect(fixed, EffectInputs(), Random(1)).current!!.cards)
        assertEquals(pool.take(3), startEffect(fixed, EffectInputs(), Random(2)).current!!.cards)
        val direct = effect(step(pool = listOf(11), take = 0, repeats = true, count = 2))
        val run = startEffect(direct, EffectInputs(), Random(4))
        assertSame(run, run.toggle(0))
        val hand = run.advance().handCards()
        assertEquals(listOf(11, 11), hand.map(HandCard::card))
        assertNotEquals(hand[0].instance, hand[1].instance)
        assertEquals(listOf(hand[1]), hand.filterNot { it.instance == hand[0].instance })
    }

    @Test fun keepsDeckTableStatusAndPhysicalGuidesOutsideHand() {
        for (destination in Destination.entries - Destination.HAND) {
            val run = startEffect(effect(step(destination = destination)), EffectInputs(), Random(3))
                .toggle(0).advance()
            assertEquals(destination, run.results.single().destination)
            assertTrue(run.handCards().isEmpty())
        }
        val physical = step(destination = null, take = 0).copy(mode = "physical", note = "Copia del mazo rival")
        assertTrue(startEffect(effect(physical), EffectInputs()).handCards().isEmpty())
        val supports = step(destination = Destination.SUPPORT, take = 0, selector = "supportSlots")
        val run = startEffect(effect(supports), EffectInputs(primary = 4, rival = 2), Random(3))
        assertEquals(listOf(Destination.SUPPORT, Destination.RIVAL_SUPPORT), run.offers.map { it.destination })
        assertEquals(listOf(4, 2), run.offers.map { it.cards.toSet().size })
        val complete = run.advance().advance()
        assertTrue(complete.handCards().isEmpty())
    }

    @Test fun includesSeparateFixedSummonAndScalesDeckAndCollectionCounts() {
        val tamoto = step(destination = Destination.SUMMON).copy(additional = listOf(16))
        val run = startEffect(effect(tamoto), EffectInputs(), Random(6))
        assertFalse(16 in run.current!!.cards)
        assertEquals(16, run.toggle(0).advance().results.single().cards.last())
        val fungus = step(destination = Destination.DECK, take = 0, selector = "fungusExperience")
        val deck = startEffect(effect(fungus), EffectInputs(primary = 3), Random(1)).advance()
        assertEquals(pool.toSet(), deck.results.single().cards.toSet())
        val collection = step(take = 0, repeats = true, selector = "collectibles")
        assertTrue(startEffect(effect(collection), EffectInputs()).complete)
        assertEquals(2, startEffect(effect(collection), EffectInputs(primary = 2)).advance().handCards().size)
    }

    @Test fun matchesWordPrefixesInEitherLanguageWithoutAccents() {
        assertTrue(matchesTitle("meditacion som", "El arte de la meditación somnolienta"))
        assertTrue(matchesTitle("harv", "Hora de la cosecha", "Harvest Time"))
        assertTrue(matchesTitle("TÉ de los er", "Hora del té de Los Eremitas"))
        assertFalse(matchesTitle("ditacion", "Meditación"))
        assertFalse(matchesTitle("harvest cosecha", "Hora de la cosecha", "Harvest Time"))
    }

    private fun effect(vararg steps: EffectStep) = CardEffect(1, "Efecto", steps.toList(), null)

    private fun step(
        pool: List<Int> = this.pool, count: Int = 3, take: Int = 1,
        destination: Destination? = Destination.HAND, fixed: Boolean = false,
        repeats: Boolean = false, condition: String? = null, selector: String? = null
    ) = EffectStep(if (take > 0) "choose" else "generate", pool, count, take, destination, fixed, repeats,
        false, emptyList(), null, condition, selector, null)

    private fun roundTrip(run: EffectRun): EffectRun {
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(run) }
        return ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use { it.readObject() as EffectRun }
    }
}
