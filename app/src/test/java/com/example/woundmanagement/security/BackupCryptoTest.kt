package com.example.woundmanagement.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import javax.crypto.AEADBadTagException
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Cifratura del backup (formato v3): andata e ritorno, e intestazione autenticata per
 * intero. Intestazione = 4 byte di firma + 4 di versione + 16 di sale + 12 di IV.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class BackupCryptoTest {

    private val password = "frase di prova lunga"
    private val HEADER_SIZE = 4 + 4 + 16 + 12
    private val data = "dati di prova con accenti àèìòù".toByteArray()

    @Test
    fun `cifra e decifra restituiscono i dati di partenza`() {
        assertArrayEquals(data, BackupManager.decrypt(BackupManager.encrypt(data, password), password))
    }

    @Test
    fun `ognuno dei 36 byte dell'intestazione, se toccato, fa fallire la decifratura`() {
        val file = BackupManager.encrypt(data, password)
        for (i in 0 until HEADER_SIZE) {
            val tampered = file.copyOf()
            tampered[i] = (tampered[i].toInt() xor 1).toByte()
            try {
                BackupManager.decrypt(tampered, password)
                throw AssertionError("la decifratura doveva fallire: byte $i")
            } catch (e: Exception) {
                if (i < 4) {
                    // firma «WBAK» rovinata: il file viene rifiutato prima di decifrare
                    assertTrue("byte $i: ${e.javaClass.simpleName}", e is IllegalArgumentException)
                } else {
                    // versione, riempimento, sale, IV: il tag GCM non torna
                    assertTrue("byte $i: ${e.javaClass.simpleName}", e is AEADBadTagException)
                }
            }
        }
    }

    @Test
    fun `un byte toccato nei dati cifrati o una password sbagliata fanno fallire la decifratura`() {
        val file = BackupManager.encrypt(data, password)
        val tampered = file.copyOf().also { it[it.size - 1] = (it[it.size - 1].toInt() xor 1).toByte() }
        assertFails("ultimo byte") { BackupManager.decrypt(tampered, password) }
        assertFails("password sbagliata") { BackupManager.decrypt(file, "un'altra frase lunga") }
    }

    private fun assertFails(what: String, block: () -> Unit) {
        try {
            block()
        } catch (_: Exception) {
            return
        }
        throw AssertionError("la decifratura doveva fallire: $what")
    }
}
