package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.EncounterEntry
import com.example.data.model.Monster
import com.example.data.model.PartyConfig
import com.example.data.model.Srd52EncounterEngine
import com.example.ui.export.CompactEncounterPdfGenerator
import com.example.ui.export.EncounterPdfContext
import com.example.ui.export.PdfContentMode
import com.example.ui.export.PdfExportFormat
import com.example.ui.export.PdfExportRequest
import com.example.ui.theme.BestiaryPalettes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EncounterPdfExportTest {

    @Test
    fun encounterPdfContext_formatsUniformAndMixedPartiesAndQuantities() {
        val goblin = Monster(id = "goblin", name = "Goblin", cr = "1/4", xp = 50, hp = 10, ac = 15)
        val uniformParty = PartyConfig.uniform(4, 5)
        val eval = Srd52EncounterEngine.evaluate(
            uniformParty,
            listOf(EncounterEntry("goblin", quantity = 4)),
            mapOf("goblin" to goblin),
            inLair = false
        )
        val ctx = EncounterPdfContext(
            title = "Emboscada",
            party = uniformParty,
            evaluation = eval,
            inLair = false,
            quantitiesByMonsterId = mapOf("goblin" to 4)
        )
        assertEquals(4, ctx.quantityFor("goblin"))
        assertEquals(1, ctx.quantityFor("unknown-id"))
        assertEquals("4 heróis • Nível 5", ctx.partySummary())

        val mixedParty = PartyConfig(listOf(5, 3, 4), mixedMode = true)
        val mixedCtx = ctx.copy(party = mixedParty)
        assertEquals("3 heróis • Níveis mistos (3, 4, 5)", mixedCtx.partySummary())
    }

    @Test
    fun pdfExportModes_andCompactGeneratorEmptyGuard() {
        assertEquals(2, PdfContentMode.entries.size)
        val req = PdfExportRequest(
            monsters = emptyList(),
            title = "Teste",
            suggestedFileName = "teste_combate_simplificado.pdf",
            format = PdfExportFormat.A4_SHEET,
            contentMode = PdfContentMode.COMPACT_COMBAT,
            palette = BestiaryPalettes.all.first(),
            includeArt = false,
            includeLore = false,
            includeHpBoxes = true
        )
        assertEquals(PdfContentMode.COMPACT_COMBAT, req.contentMode)
        assertTrue(req.includeHpBoxes)

        var threw = false
        try {
            CompactEncounterPdfGenerator.generate(
                context = ApplicationProvider.getApplicationContext<Context>(),
                monsters = emptyList(),
                encounterContext = null,
                includeHpBoxes = true,
                output = ByteArrayOutputStream()
            )
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue("Empty monster list should throw IllegalArgumentException", threw)
    }
}
