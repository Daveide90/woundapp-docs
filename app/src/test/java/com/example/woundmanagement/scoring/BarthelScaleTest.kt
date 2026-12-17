package com.example.woundmanagement.scoring

import com.example.woundmanagement.domain.scoring.BarthelScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * L'indice di Barthel deve restare uguale alle due fonti: il modulo originale inglese
 * (Mahoney e Barthel 1965) e la versione italiana validata (Galeoto et al. 2015).
 * Se uno di questi test fallisce, qualcuno ha cambiato una voce o un punteggio: per
 * l'inglese lo vieta la licenza, per l'italiano non sarebbe più la versione validata.
 */
class BarthelScaleTest {

    private val points = listOf(
        listOf(0, 5, 10),      // Feeding
        listOf(0, 5),          // Bathing
        listOf(0, 5),          // Grooming
        listOf(0, 5, 10),      // Dressing
        listOf(0, 5, 10),      // Bowels
        listOf(0, 5, 10),      // Bladder
        listOf(0, 5, 10),      // Toilet use
        listOf(0, 5, 10, 15),  // Transfers
        listOf(0, 5, 10, 15),  // Mobility
        listOf(0, 5, 10)       // Stairs
    )

    @Test
    fun `le 10 voci hanno i punti del modulo, in inglese e in italiano`() {
        for (english in listOf(true, false)) {
            val items = BarthelScale.items(english)
            assertEquals(points, items.map { item -> item.options.map { it.first } })
            assertTrue(items.all { item -> item.title.isNotBlank() && item.options.all { it.second.isNotBlank() } })
        }
    }

    @Test
    fun `l'inglese usa le parole del modulo originale`() {
        val items = BarthelScale.items(english = true)
        assertEquals(
            listOf("Feeding", "Bathing", "Grooming", "Dressing", "Bowels", "Bladder", "Toilet use",
                "Transfers (bed to chair and back)", "Mobility (on level surfaces)", "Stairs"),
            items.map { it.title }
        )
        assertEquals("needs help cutting, spreading butter, etc., or requires modified diet", items[0].options[1].second)
        assertEquals("independent (but may use any aid; for example, stick) > 50 yards", items[8].options[3].second)
    }

    @Test
    fun `l'italiano usa le parole della versione validata`() {
        val items = BarthelScale.items(english = false)
        assertEquals(
            listOf("Alimentazione", "Capacità di farsi il bagno o la doccia", "Cura dell'aspetto esteriore",
                "Capacità di vestirsi", "Transito intestinale", "Vescica",
                "Utilizzo del wc (sedersi e alzarsi, pulirsi, rivestirsi)",
                "Trasferimenti (dalla posizione seduta sul letto alla sedia e viceversa)",
                "Mobilità (su superfici piane)", "Scale"),
            items.map { it.title }
        )
        assertEquals("non in grado di controllare l'alvo", items[4].options[0].second)
        assertEquals("in grado di deambulare (anche con ausili) per più di 50 metri", items[8].options[3].second)
        assertEquals("in grado di salire e scendere le scale autonomamente", items[9].options[2].second)
    }

    @Test
    fun `le due fonti sono citate per intero`() {
        assertEquals(
            "Mahoney FI, Barthel D. \"Functional evaluation: the Barthel Index.\" " +
                "Maryland State Med Journal 1965;14:56-61. Used with permission.",
            BarthelScale.CITATION
        )
        // Attribuzione della versione italiana: tutti gli autori, la fonte, la licenza, le modifiche
        assertEquals(
            "Versione italiana: Galeoto G, Lauta A, Palumbo A, Castiglia SF, Mollica R, " +
                "Santilli V, Sacchetti ML. The Barthel Index: Italian Translation, Adaptation and Validation. " +
                "Int J Neurol Neurother 2015;2:028. https://doi.org/10.23937/2378-3001/2/2/1028. " +
                "© 2015 Galeoto G., articolo ad accesso aperto con licenza Creative Commons Attribution. " +
                "Modifiche rispetto all'articolo: solo maiuscole e spaziature dei titoli delle voci.",
            BarthelScale.CITATION_IT
        )
    }

    /**
     * Confronto parola per parola con i due testi di riferimento, trascritti dalle fonti
     * in `src/test/resources/barthel/` (una riga per titolo, poi «punti|descrizione»).
     * Chi cambia una voce nel codice deve cambiare anche il riferimento: cioè deve
     * tornare alla fonte e accorgersi di cosa sta facendo.
     */
    @Test
    fun `tutte le voci in inglese sono quelle del modulo originale`() {
        assertEquals(reference("barthel_en.txt"), asText(BarthelScale.items(english = true)))
    }

    @Test
    fun `tutte le voci in italiano sono quelle della versione validata`() {
        assertEquals(reference("barthel_it.txt"), asText(BarthelScale.items(english = false)))
    }

    private fun reference(name: String) = File("src/test/resources/barthel/$name").readText()

    private fun asText(items: List<BarthelScale.Item>) = buildString {
        for (item in items) {
            append(item.title).append('\n')
            for ((points, text) in item.options) append(points).append('|').append(text).append('\n')
        }
    }

    @Test
    fun `il totale va da 0 a 100`() {
        val items = BarthelScale.items(english = true)
        assertEquals(0, BarthelScale.scoreOf(items.map { item -> item.options.minOf { it.first } }).total)
        assertEquals(100, BarthelScale.scoreOf(items.map { item -> item.options.maxOf { it.first } }).total)
        assertEquals(100, BarthelScale.MAX_TOTAL)
    }

    @Test
    fun `il totale è la somma dei valori scelti, senza altro`() {
        assertEquals(65, BarthelScale.scoreOf(listOf(5, 0, 5, 10, 5, 10, 5, 15, 10, 0)).total)
    }

    @Test
    fun `i punti ammessi sono quelli delle voci, in tutte e due le lingue`() {
        for (english in listOf(true, false)) {
            assertEquals(
                BarthelScale.ALLOWED_POINTS,
                BarthelScale.items(english).map { item -> item.options.map { it.first }.toSet() }
            )
        }
    }

    @Test
    fun `una voce non scelta o un valore non previsto vengono rifiutati`() {
        val valid = listOf(5, 0, 5, 10, 5, 10, 5, 15, 10, 0)
        // -1 è il segnaposto «non scelto» della schermata: non deve arrivare al totale
        assertRejected(List(10) { -1 })
        assertRejected(valid.toMutableList().also { it[3] = -1 })
        // 15 esiste solo per trasferimenti e mobilità; 10 non esiste per il bagno
        assertRejected(valid.toMutableList().also { it[0] = 15 })
        assertRejected(valid.toMutableList().also { it[1] = 10 })
        assertRejected(valid.toMutableList().also { it[9] = 7 })
        assertRejected(valid.dropLast(1))
    }

    private fun assertRejected(values: List<Int>) {
        try {
            BarthelScale.scoreOf(values)
        } catch (_: IllegalArgumentException) {
            return
        }
        throw AssertionError("scoreOf doveva rifiutare $values")
    }
}
