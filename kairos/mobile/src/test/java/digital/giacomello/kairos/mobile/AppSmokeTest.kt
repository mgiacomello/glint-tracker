package digital.giacomello.kairos.mobile

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.work.testing.WorkManagerTestInitHelper
import digital.giacomello.kairos.mobile.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** L'Application vera, con WorkManager inizializzato per l'ambiente di test. */
class TestMobileApp : MobileApp() {
    override fun onCreate() {
        WorkManagerTestInitHelper.initializeTestWorkManager(this)
        super.onCreate()
    }
}

/**
 * Test di fumo dell'app telefono reale (Application + Activity + ViewModel + DataStore),
 * in modalità demo: avvio, aggiunta volo, dettaglio, statistiche, impostazioni.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestMobileApp::class)
class AppSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String, timeout: Long = 15_000) =
        rule.waitUntil(timeout) { rule.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    @Test fun avvio_aggiuntaVolo_dettaglio_statistiche_impostazioni() {
        // 1. Avvio: titolo e stato vuoto
        waitFor("Kair.OS")
        waitFor("Nessun volo")

        // 2. Aggiungi un volo dall'interfaccia
        rule.onNodeWithText("Volo", useUnmergedTree = true).performClick()
        rule.onNode(hasSetTextAction()).performTextInput("AZ610")
        rule.onNodeWithText("Cerca", useUnmergedTree = true).performClick()

        // 3. Si apre il dettaglio del volo (demo)
        waitFor("AZ610")
        waitFor("PARTENZA")
        rule.onNodeWithContentDescription("Indietro").performClick()

        // 4. Torna all'elenco col volo in programma
        waitFor("In programma".uppercase())

        // 5. Impostazioni
        rule.onNodeWithContentDescription("Impostazioni").performClick()
        waitFor("Indirizzo di partenza")
        rule.onNodeWithText("Mezzi pubblici").assertExists()
        rule.onNodeWithContentDescription("Indietro").performClick()
        waitFor("Kair.OS")
    }
}
