package com.flandemoras.dadosgenshin

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalizedGuideTest {
    @Test
    fun translatedGuidesPreserveEverySectionTopicExampleAndSource() {
        fun structure(sections: List<CardGuideSection>) =
            sections.map { section -> section.id to section.topics.map { it.example != null } }

        assertEquals(structure(cardGuide), structure(cardGuideEn))
        assertEquals(structure(cardGuide), structure(cardGuidePt))
        assertEquals(cardGuideSources.map { it.url }, cardGuideSourcesEn.map { it.url })
        assertEquals(cardGuideSources.map { it.url }, cardGuideSourcesPt.map { it.url })
    }
}
