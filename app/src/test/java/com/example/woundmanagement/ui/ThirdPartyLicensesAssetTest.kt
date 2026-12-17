package com.example.woundmanagement.ui

import com.example.woundmanagement.ui.screens.THIRD_PARTY_LICENSES_ASSET
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Gli avvisi di terzi devono viaggiare dentro l'APK: la BSD di SQLCipher e di
 * ThreeTen chiede il testo nella distribuzione binaria, la Apache 2.0 chiede la
 * licenza e i NOTICE. La prova legge l'asset dal sorgente, allo stesso percorso
 * che apre l'app (le prove girano nella cartella del modulo app).
 */
class ThirdPartyLicensesAssetTest {

    private val text: String by lazy {
        File("src/main/assets/$THIRD_PARTY_LICENSES_ASSET").readText()
    }

    @Test
    fun containsFullApacheLicense() {
        assertTrue(text.contains("TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION"))
        assertTrue(text.contains("END OF TERMS AND CONDITIONS"))
    }

    @Test
    fun containsBsdNoticesRequiredInBinaries() {
        assertTrue(text.contains("ZETETIC LLC"))
        assertTrue(text.contains("Stephen Colebourne & Michael Nascimento Santos"))
        assertTrue(text.contains("Protocol Buffers (in Tink)") && text.contains("Copyright 2008 Google Inc."))
        assertTrue(text.contains("Redistributions in binary form must reproduce"))
    }

    @Test
    fun containsApacheNoticeFiles() {
        assertTrue(text.contains("in this case for the Kotlin Compiler distribution"))
        assertTrue(text.contains("in this case for the kotlinx.coroutines library"))
    }

    @Test
    fun namesEveryLibraryFamilyInTheApk() {
        listOf("AndroidX", "Kotlin Standard Library", "kotlinx.coroutines", "Gson", "Tink",
            "Guava ListenableFuture", "JSpecify", "JetBrains Java Annotations", "SQLCipher", "LibTomCrypt")
            .forEach { assertTrue("manca $it", text.contains(it)) }
    }

    @Test
    fun statesTheTermsOfTheBarthelIndexAndOfItsItalianVersion() {
        // Condizioni del titolare (uso non commerciale con citazione) e attribuzione della
        // versione italiana (autori, fonte, licenza, modifiche), come chiede la CC BY.
        listOf("Mahoney FI, Barthel D.", "Used with permission",
            "The Maryland State Medical Society holds the copyright for the Barthel Index",
            "non-commercial purposes", "Galeoto G", "https://doi.org/10.23937/2378-3001/2/2/1028",
            "Creative Commons Attribution", "Changes: capitalisation and spacing of the item titles only",
            "Permission is required\n  to modify the Barthel Index or to use it for commercial purposes",
            "Serve un permesso per modificarlo o per usarlo a scopi commerciali",
            "Lauta A, Palumbo A, Castiglia SF, Mollica R, Santilli V, Sacchetti ML",
            "provided the original author and source are credited",
            "Modifiche: solo maiuscole e spaziature dei titoli delle voci")
            .forEach { assertTrue("manca $it", text.contains(it)) }
    }
}
