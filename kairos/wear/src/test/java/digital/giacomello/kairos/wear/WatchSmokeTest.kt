package digital.giacomello.kairos.wear

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.work.testing.WorkManagerTestInitHelper
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import digital.giacomello.kairos.KairosApp
import digital.giacomello.kairos.complication.CountdownComplicationService
import digital.giacomello.kairos.ui.MainActivity
import androidx.wear.watchface.complications.data.ComplicationType
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** L'Application vera dell'orologio, con WorkManager inizializzato per i test. */
class TestKairosApp : KairosApp() {
    override fun onCreate() {
        WorkManagerTestInitHelper.initializeTestWorkManager(this)
        super.onCreate()
    }
}

/** Test di fumo dell'app Wear reale: avvio, elenco, complicazione. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestKairosApp::class, qualifiers = RobolectricDeviceQualifiers.WearOSLargeRound)
class WatchSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun avvio_mostraElencoVuoto() {
        rule.waitUntil(15_000) { rule.onAllNodes(hasText("Kair.OS", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        rule.waitUntil(15_000) { rule.onAllNodes(hasText("Nessun volo", substring = true)).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun complicazione_anteprima() {
        val svc = Robolectric.setupService(CountdownComplicationService::class.java)
        assertNotNull(svc.getPreviewData(ComplicationType.SHORT_TEXT))
        assertNotNull(svc.getPreviewData(ComplicationType.LONG_TEXT))
    }
}
