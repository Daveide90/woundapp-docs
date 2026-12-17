package com.example.woundmanagement.domain.scoring

/**
 * Indice di Barthel: 10 attività, totale 0-100.
 *
 * Testo inglese: quello del modulo originale, parola per parola.
 *   Mahoney FI, Barthel D. "Functional evaluation: the Barthel Index."
 *   Maryland State Med Journal 1965;14:56-61. Used with permission.
 *   Nota del titolare (Maryland State Medical Society): uso libero per scopi non
 *   commerciali con la citazione qui sopra; serve un permesso per modificare l'indice
 *   o per usarlo a scopi commerciali.
 *
 * Testo italiano: la versione italiana validata, appendice 2a di
 *   Galeoto G, Lauta A, Palumbo A, Castiglia SF, Mollica R, Santilli V, Sacchetti ML.
 *   "The Barthel Index: Italian Translation, Adaptation and Validation."
 *   Int J Neurol Neurother 2015;2:028. doi:10.23937/2378-3001/2/2/1028.
 *   Articolo ad accesso aperto con licenza Creative Commons Attribution; traduzione,
 *   adattamento e validazione fatti col permesso della Maryland State Medical Society.
 *   Rispetto alla stampa sono cambiate solo maiuscole e spaziature dei titoli.
 *
 * NON riformulare, accorciare o riordinare le voci, in nessuna delle due lingue: per
 * l'inglese lo vieta la licenza, per l'italiano non sarebbe più la versione validata.
 * Le due versioni non sono una la traduzione letterale dell'altra (l'italiana è adattata:
 * per esempio 50 metri al posto di 50 iarde): è voluto.
 *
 * L'app registra i punti scelti dall'operatore e li somma. Nessuna fascia di dipendenza.
 */
object BarthelScale {

    const val MIN_TOTAL = 0
    const val MAX_TOTAL = 100

    /** Citazione chiesta dal titolare: va mostrata in schermata, in ogni lingua. */
    const val CITATION = "Mahoney FI, Barthel D. \"Functional evaluation: the Barthel Index.\" " +
        "Maryland State Med Journal 1965;14:56-61. Used with permission."

    /** Fonte della versione italiana: va mostrata quando le voci sono in italiano. */
    const val CITATION_IT = "Versione italiana: Galeoto G, Lauta A, Palumbo A, Castiglia SF, Mollica R, " +
        "Santilli V, Sacchetti ML. The Barthel Index: Italian Translation, Adaptation and Validation. " +
        "Int J Neurol Neurother 2015;2:028. https://doi.org/10.23937/2378-3001/2/2/1028. " +
        "© 2015 Galeoto G., articolo ad accesso aperto con licenza Creative Commons Attribution. " +
        "Modifiche rispetto all'articolo: solo maiuscole e spaziature dei titoli delle voci."

    /** Punti ammessi per ognuna delle 10 voci, nell'ordine del modulo. */
    val ALLOWED_POINTS: List<Set<Int>> = listOf(
        setOf(0, 5, 10),      // alimentazione
        setOf(0, 5),          // bagno
        setOf(0, 5),          // cura della persona
        setOf(0, 5, 10),      // vestirsi
        setOf(0, 5, 10),      // intestino
        setOf(0, 5, 10),      // vescica
        setOf(0, 5, 10),      // wc
        setOf(0, 5, 10, 15),  // trasferimenti
        setOf(0, 5, 10, 15),  // mobilità
        setOf(0, 5, 10)       // scale
    )

    data class BarthelScore(
        val alimentazione: Int,         // 0, 5, 10
        val bagno: Int,                 // 0, 5
        val igienePersonale: Int,       // 0, 5
        val vestirsi: Int,              // 0, 5, 10
        val continenzaIntestinale: Int, // 0, 5, 10
        val continenzaUrinaria: Int,    // 0, 5, 10
        val toilette: Int,              // 0, 5, 10
        val trasferimenti: Int,         // 0, 5, 10, 15
        val deambulazione: Int,         // 0, 5, 10, 15
        val scale: Int                  // 0, 5, 10
    ) {
        val total: Int get() = alimentazione + bagno + igienePersonale + vestirsi +
            continenzaIntestinale + continenzaUrinaria + toilette + trasferimenti +
            deambulazione + scale
    }

    /** Una voce dell'indice: titolo e opzioni (punti, descrizione) nell'ordine del modulo. */
    data class Item(val title: String, val options: List<Pair<Int, String>>)

    /**
     * Le 10 voci nell'ordine del modulo. [english] = true dà il testo originale inglese;
     * false dà la versione italiana validata.
     */
    fun items(english: Boolean): List<Item> = if (english) listOf(
        Item("Feeding", listOf(
            0 to "unable",
            5 to "needs help cutting, spreading butter, etc., or requires modified diet",
            10 to "independent")),
        Item("Bathing", listOf(
            0 to "dependent",
            5 to "independent (or in shower)")),
        Item("Grooming", listOf(
            0 to "needs to help with personal care",
            5 to "independent face/hair/teeth/shaving (implements provided)")),
        Item("Dressing", listOf(
            0 to "dependent",
            5 to "needs help but can do about half unaided",
            10 to "independent (including buttons, zips, laces, etc.)")),
        Item("Bowels", listOf(
            0 to "incontinent (or needs to be given enemas)",
            5 to "occasional accident",
            10 to "continent")),
        Item("Bladder", listOf(
            0 to "incontinent, or catheterized and unable to manage alone",
            5 to "occasional accident",
            10 to "continent")),
        Item("Toilet use", listOf(
            0 to "dependent",
            5 to "needs some help, but can do something alone",
            10 to "independent (on and off, dressing, wiping)")),
        Item("Transfers (bed to chair and back)", listOf(
            0 to "unable, no sitting balance",
            5 to "major help (one or two people, physical), can sit",
            10 to "minor help (verbal or physical)",
            15 to "independent")),
        Item("Mobility (on level surfaces)", listOf(
            0 to "immobile or < 50 yards",
            5 to "wheelchair independent, including corners, > 50 yards",
            10 to "walks with help of one person (verbal or physical) > 50 yards",
            15 to "independent (but may use any aid; for example, stick) > 50 yards")),
        Item("Stairs", listOf(
            0 to "unable",
            5 to "needs help (verbal, physical, carrying aid)",
            10 to "independent"))
    ) else listOf(
        Item("Alimentazione", listOf(
            0 to "non in grado di alimentarsi",
            5 to "ha bisogno di assistenza (tagliare la carne, ecc.) oppure necessita di una dieta modificata (dieta semisolida – liquida) o alimentazione artificiale (PEG, ecc.)",
            10 to "in grado di alimentarsi")),
        Item("Capacità di farsi il bagno o la doccia", listOf(
            0 to "non in grado di lavarsi autonomamente",
            5 to "in grado di lavarsi autonomamente")),
        Item("Cura dell'aspetto esteriore", listOf(
            0 to "ha bisogno di assistenza nella cura personale",
            5 to "in grado di lavarsi la faccia, pettinarsi, lavarsi i denti, radersi")),
        Item("Capacità di vestirsi", listOf(
            0 to "non in grado di vestirsi autonomamente",
            5 to "ha bisogno di assistenza, ma è in grado di vestirsi parzialmente in autonomia",
            10 to "in grado di vestirsi autonomamente (bottoni, cerniere lampo, lacci, ecc.)")),
        Item("Transito intestinale", listOf(
            0 to "non in grado di controllare l'alvo",
            5 to "occasionalmente non in grado di controllare l'alvo",
            10 to "in grado di controllare l'alvo")),
        Item("Vescica", listOf(
            0 to "non in grado di controllare la minzione",
            5 to "occasionalmente non in grado di controllare la minzione",
            10 to "in grado di controllare la minzione")),
        Item("Utilizzo del wc (sedersi e alzarsi, pulirsi, rivestirsi)", listOf(
            0 to "non in grado di utilizzare il wc",
            5 to "in grado di utilizzare il wc con assistenza",
            10 to "in grado di utilizzare il wc autonomamente")),
        Item("Trasferimenti (dalla posizione seduta sul letto alla sedia e viceversa)", listOf(
            0 to "non in grado di effettuare i trasferimenti",
            5 to "è in grado di stare seduto, ma necessita di massima assistenza nei trasferimenti",
            10 to "è in grado di stare seduto, ma necessita di minima assistenza (verbale o fisico)",
            15 to "è in grado di effettuare trasferimenti")),
        Item("Mobilità (su superfici piane)", listOf(
            0 to "non in grado di spostarsi per più di 50 metri",
            5 to "in grado di spostarsi su sedia a rotelle, anche su percorsi non rettilinei, per più di 50 metri",
            10 to "in grado di deambulare per più di 50 metri con l'assistenza (verbale o fisica) di una persona",
            15 to "in grado di deambulare (anche con ausili) per più di 50 metri")),
        Item("Scale", listOf(
            0 to "non in grado di salire e scendere le scale",
            5 to "in grado di salire e scendere le scale con assistenza",
            10 to "in grado di salire e scendere le scale autonomamente"))
    )

    /**
     * Costruisce il punteggio dai 10 valori scelti, nell'ordine di [items]. Rifiuta una
     * voce non scelta o un valore che il modulo non prevede: un totale sbagliato non
     * deve poter arrivare al salvataggio.
     */
    fun scoreOf(values: List<Int>): BarthelScore {
        require(values.size == 10) { "L'indice di Barthel ha 10 voci" }
        values.forEachIndexed { i, v ->
            require(v in ALLOWED_POINTS[i]) { "Voce ${i + 1}: $v non è un punteggio previsto dal modulo" }
        }
        return BarthelScore(
            values[0], values[1], values[2], values[3], values[4],
            values[5], values[6], values[7], values[8], values[9]
        )
    }
}
