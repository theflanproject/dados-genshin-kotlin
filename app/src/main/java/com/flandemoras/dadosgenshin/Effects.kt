package com.flandemoras.dadosgenshin

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.Serializable
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

internal data class EffectCard(
    val id: Int, val name: String, val english: String, val art: String, val full: String?
)

internal enum class Destination(val title: String) {
    HAND("Mano"), DECK("Mazo"), SUPPORT("Zona de apoyo"),
    RIVAL_SUPPORT("Zona de apoyo rival"), SUMMON("Invocaciones"), ENEMY("Campo rival")
}

internal data class EffectStep(
    val mode: String, val pool: List<Int>, val count: Int, val take: Int,
    val destination: Destination?, val fixed: Boolean, val repeats: Boolean,
    val preferAbsent: Boolean, val additional: List<Int>, val label: String?,
    val condition: String?, val selector: String?, val note: String?
)

internal data class CardEffect(
    val id: Int, val title: String, val steps: List<EffectStep>, val note: String?
)

internal data class EffectCatalog(val cards: Map<Int, EffectCard>, val effects: Map<Int, CardEffect>)

internal fun loadEffects(context: Context): EffectCatalog {
    val root = JSONObject(context.assets.open("selector/selector.json").bufferedReader().use { it.readText() })
    val sourceCards = root.getJSONObject("cards")
    val cards = sourceCards.keys().asSequence().associate { key ->
        val card = sourceCards.getJSONObject(key)
        key.toInt() to EffectCard(key.toInt(), card.getString("nameEs"), card.getString("nameEn"),
            card.getString("art"), card.optional("fullEs"))
    }
    val pools = root.getJSONObject("pools")
    val sourceEffects = root.getJSONObject("effects")
    val language = context.getString(R.string.content_language)
    val localizedEffects = when (language) {
        "en", "pt" -> JSONObject(context.assets.open("selector/effects-$language.json")
            .bufferedReader().use { it.readText() })
        else -> JSONObject()
    }

    val effects = sourceEffects.keys().asSequence().associate { key ->
        val effect = sourceEffects.getJSONObject(key)
        val steps = effect.getJSONArray("steps")
        val translated = localizedEffects.optJSONObject(key)
        val translatedSteps = translated?.optJSONArray("steps")
        val id = key.toInt()
        val card = cards.getValue(id)
        val title = translated?.optional("title")
            ?: if (language == "en") card.english.ifBlank { card.name }
            else effect.optional("nameEs") ?: card.name
        id to CardEffect(id, title,
            List(steps.length()) { index ->
                val step = steps.getJSONObject(index)
                val translation = translatedSteps?.optJSONObject(index)
                fun ui(field: String): String? = translation?.optional(field) ?: step.optional(field)
                EffectStep(step.getString("mode"), step.optional("pool")?.let { pools.getJSONArray(it).ids() }.orEmpty(),
                    step.optInt("show", step.optInt("count")), step.optInt("take"),
                    when (step.optional("destination")) {
                        "hand" -> Destination.HAND
                        "deck" -> Destination.DECK
                        "support", "supportBoth" -> Destination.SUPPORT
                        "summon" -> Destination.SUMMON
                        "enemyField" -> Destination.ENEMY
                        null -> null
                        else -> error("Destino desconocido")
                    },
                    step.optBoolean("fixed"), step.optBoolean("allowsRepeats"), step.optBoolean("preferAbsent"),
                    step.optJSONArray("additionalFixed")?.ids().orEmpty(), ui("label"),
                    ui("condition"), step.optional("selector"), ui("note"))
            }, translated?.optional("note") ?: effect.optional("note"))
    }
    return EffectCatalog(cards, effects)
}

private fun JSONObject.optional(key: String): String? = if (isNull(key)) null else getString(key)
private fun JSONArray.ids() = List(length()) { getInt(it) }

private val marks = Regex("\\p{M}+")
private val words = Regex("[^\\p{L}\\p{N}]+")
private fun searchWords(text: String) = marks.replace(
    Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD), ""
).split(words).filter(String::isNotEmpty)

internal fun matchesTitle(query: String, vararg titles: String): Boolean {
    val prefixes = searchWords(query)
    if (prefixes.isEmpty()) return true
    return titles.any { title ->
        val tokens = searchWords(title)
        tokens.windowed(prefixes.size).any { window ->
            window.zip(prefixes).all { (word, prefix) -> word.startsWith(prefix) }
        }
    }
}

internal data class EffectInputs(
    val criteria: Set<Int> = emptySet(), val present: Set<Int> = emptySet(),
    val primary: Int = 0, val rival: Int = 0
) : Serializable

internal data class EffectOffer(
    val destination: Destination, val cards: List<Int>, val take: Int,
    val label: String?, val additional: List<Int> = emptyList()
) : Serializable

internal data class EffectResult(val destination: Destination, val cards: List<Int>) : Serializable

internal data class EffectRun(
    val token: String, val offers: List<EffectOffer>, val index: Int = 0,
    val results: List<EffectResult> = emptyList(), val selected: Set<Int> = emptySet()
) : Serializable {
    val current get() = offers.getOrNull(index)
    val complete get() = index == offers.size

    fun toggle(position: Int): EffectRun {
        val offer = current ?: return this
        if (offer.take == 0 || position !in offer.cards.indices) return this
        val updated = when {
            position in selected -> selected - position
            offer.take == 1 -> setOf(position)
            selected.size < offer.take -> selected + position
            else -> selected
        }
        return copy(selected = updated)
    }

    fun advance(): EffectRun {
        val offer = current ?: return this
        if (selected.size != offer.take) return this
        val accepted = if (offer.take == 0) offer.cards else selected.sorted().map(offer.cards::get)
        return copy(index = index + 1, selected = emptySet(),
            results = results + EffectResult(offer.destination, accepted + offer.additional))
    }

    fun handCards(): List<HandCard> = if (complete) {
        results.filter { it.destination == Destination.HAND }.flatMap { it.cards }
            .mapIndexed { position, id -> HandCard("$token/$position", id) }
    } else emptyList()
}

internal fun sampleCards(
    pool: List<Int>, count: Int, repeats: Boolean, random: Random,
    preferAbsent: Boolean = false, present: Set<Int> = emptySet()
): List<Int> {
    val available = pool.toMutableList()
    val occupied = present.toMutableSet()
    return List(count) {
        val eligible = if (preferAbsent) available.filter { it !in occupied }.ifEmpty { available } else available
        val id = eligible[random.nextInt(eligible.size)]
        if (!repeats) available.remove(id)
        if (preferAbsent) occupied.add(id)
        id
    }
}

internal fun startEffect(effect: CardEffect, inputs: EffectInputs, random: Random = Random.Default): EffectRun {
    val offers = effect.steps.flatMapIndexed { index, step ->
        val destination = step.destination
        if (destination == null || (step.condition != null && index !in inputs.criteria)) {
            return@flatMapIndexed emptyList()
        }
        fun offer(count: Int, target: Destination = destination): EffectOffer {
            val cards = if (step.fixed) step.pool else sampleCards(step.pool, count, step.repeats, random,
                step.preferAbsent, inputs.present)
            return EffectOffer(target, cards, step.take, step.label, step.additional)
        }
        when (step.selector) {
            "supportSlots" -> listOfNotNull(
                inputs.primary.takeIf { it > 0 }?.let { offer(it) },
                inputs.rival.takeIf { it > 0 }?.let { offer(it, Destination.RIVAL_SUPPORT) }
            )
            "collectibles" -> if (inputs.primary == 0) emptyList() else listOf(offer(inputs.primary))
            "fungusExperience" -> listOf(offer(2 + inputs.primary))
            "oceanidSkill" -> listOf(offer(inputs.primary))
            else -> listOf(offer(step.count))
        }
    }
    return EffectRun(UUID.randomUUID().toString(), offers)
}

internal data class HandCard(val instance: String, val card: Int)

internal fun mergeHand(hand: List<HandCard>, added: List<HandCard>) =
    (hand + added).distinctBy(HandCard::instance)

internal class HandStore(context: Context) {
    private val preferences = context.getSharedPreferences("effect_hand", Context.MODE_PRIVATE)

    fun read(): List<HandCard> {
        val saved = JSONArray(preferences.getString("cards", "[]"))
        return List(saved.length()) { index ->
            val item = saved.getJSONObject(index)
            HandCard(item.getString("instance"), item.getInt("card"))
        }
    }

    fun write(cards: List<HandCard>): Boolean {
        val saved = JSONArray()
        cards.forEach { saved.put(JSONObject().put("instance", it.instance).put("card", it.card)) }
        return preferences.edit().putString("cards", saved.toString()).commit()
    }
}
