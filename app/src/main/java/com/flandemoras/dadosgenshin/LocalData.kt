package com.flandemoras.dadosgenshin

import android.content.Context

fun loadFoods(context: Context): List<Food> =
    context.assets.open("foods.tsv").bufferedReader().useLines { lines ->
        lines.map { line ->
            val (id, name) = line.split('\t', limit = 2)
            Food(id.toInt(), name)
        }.toList()
    }

data class Reaction(
    val name: String,
    val elements: List<Face>,
    val bonus: Int,
    val nameRes: Int,
    val effectRes: Int,
    val appliedTo: List<Face> = emptyList()
)

private val dispersibleElements = listOf(Face.CRYO, Face.HYDRO, Face.PYRO, Face.ELECTRO)


val basicReactions = listOf(
    Reaction("melt", listOf(Face.PYRO, Face.CRYO), 2, R.string.reaction_melt_name, R.string.reaction_melt_effect),
    Reaction("vaporize", listOf(Face.PYRO, Face.HYDRO), 2, R.string.reaction_vaporize_name, R.string.reaction_vaporize_effect),
    Reaction("overloaded", listOf(Face.PYRO, Face.ELECTRO), 2, R.string.reaction_overloaded_name, R.string.reaction_overloaded_effect),
    Reaction("frozen", listOf(Face.CRYO, Face.HYDRO), 1, R.string.reaction_frozen_name, R.string.reaction_frozen_effect),
    Reaction("swirl", listOf(Face.ANEMO), 0, R.string.reaction_swirl_name, R.string.reaction_swirl_effect, dispersibleElements),
    Reaction("crystallize", listOf(Face.GEO), 1, R.string.reaction_crystallize_name, R.string.reaction_crystallize_effect, dispersibleElements),
    Reaction("superconduct", listOf(Face.ELECTRO, Face.CRYO), 1, R.string.reaction_superconduct_name, R.string.reaction_superconduct_effect),
    Reaction("electrocharged", listOf(Face.ELECTRO, Face.HYDRO), 1, R.string.reaction_electrocharged_name, R.string.reaction_electrocharged_effect),
    Reaction("burning", listOf(Face.DENDRO, Face.PYRO), 1, R.string.reaction_burning_name, R.string.reaction_burning_effect),
    Reaction("bloom", listOf(Face.DENDRO, Face.HYDRO), 1, R.string.reaction_bloom_name, R.string.reaction_bloom_effect),
    Reaction("quicken", listOf(Face.DENDRO, Face.ELECTRO), 1, R.string.reaction_quicken_name, R.string.reaction_quicken_effect),
)
