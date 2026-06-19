package info.cemu.cemu.settings.general

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import info.cemu.cemu.common.settings.GamePadPosition
import info.cemu.cemu.common.ui.components.Button
import info.cemu.cemu.common.ui.components.ScreenContent
import info.cemu.cemu.common.ui.components.SingleSelection
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.nativeinterface.NativeSettings

@Composable
fun GeneralSettingsScreen(
    navigateBack: () -> Unit,
    goToGamePathsSettings: () -> Unit,
    viewModel: GeneralSettingsViewModel = viewModel(),
) {
    val context = LocalContext.current

    val emulationSettings by viewModel.emulationSettings.collectAsState()
    val guiSettings by viewModel.guiSettings.collectAsState()

    ScreenContent(
        appBarText = tr("Ajustes generales"),
        navigateBack = navigateBack,
    ) {
        Button(
            label = tr("Agregar ruta de juegos"),
            description = tr("Agrega el directorio raíz de tus juegos. Explorará todos los subdirectorios en busca de juegos"),
            onClick = dropUnlessResumed { goToGamePathsSettings() },
        )
        SingleSelection(
            label = tr("Idioma"),
            choice = guiSettings.language,
            onChoiceChanged = { viewModel.setLanguage(language = it, context) },
            choiceToString = { viewModel.languageToDisplayNameMap[it] ?: it },
            choices = viewModel.languages,
        )
        SingleSelection(
            label = tr("Idioma de la consola"),
            initialChoice = NativeSettings::getConsoleLanguage,
            onChoiceChanged = NativeSettings::setConsoleLanguage,
            choiceToString = { consoleLanguageToString(it) },
            choices = listOf(
                NativeSettings.ConsoleLanguage.JAPANESE,
                NativeSettings.ConsoleLanguage.ENGLISH,
                NativeSettings.ConsoleLanguage.FRENCH,
                NativeSettings.ConsoleLanguage.GERMAN,
                NativeSettings.ConsoleLanguage.ITALIAN,
                NativeSettings.ConsoleLanguage.SPANISH,
                NativeSettings.ConsoleLanguage.CHINESE,
                NativeSettings.ConsoleLanguage.KOREAN,
                NativeSettings.ConsoleLanguage.DUTCH,
                NativeSettings.ConsoleLanguage.PORTUGUESE,
                NativeSettings.ConsoleLanguage.RUSSIAN,
                NativeSettings.ConsoleLanguage.TAIWANESE,
            ),
        )

        SingleSelection(
            label = tr("Posición del GamePad"),
            choice = emulationSettings.gamePadPosition,
            onChoiceChanged = { viewModel.setGamePadPosition(it) },
            choiceToString = { gamePadPositionToString(it) },
            choices = GamePadPosition.entries,
        )
    }
}

private fun gamePadPositionToString(position: GamePadPosition) = when (position) {
    GamePadPosition.ABOVE -> tr("Arriba")
    GamePadPosition.BELOW -> tr("Abajo")
    GamePadPosition.LEFT  -> tr("Izquierda")
    GamePadPosition.RIGHT -> tr("Derecha")
}

private fun consoleLanguageToString(channels: Int): String = when (channels) {
    NativeSettings.ConsoleLanguage.JAPANESE   -> tr("Japonés")
    NativeSettings.ConsoleLanguage.ENGLISH    -> tr("Inglés")
    NativeSettings.ConsoleLanguage.FRENCH     -> tr("Francés")
    NativeSettings.ConsoleLanguage.GERMAN     -> tr("Alemán")
    NativeSettings.ConsoleLanguage.ITALIAN    -> tr("Italiano")
    NativeSettings.ConsoleLanguage.SPANISH    -> tr("Español")
    NativeSettings.ConsoleLanguage.CHINESE    -> tr("Chino")
    NativeSettings.ConsoleLanguage.KOREAN     -> tr("Coreano")
    NativeSettings.ConsoleLanguage.DUTCH      -> tr("Holandés")
    NativeSettings.ConsoleLanguage.PORTUGUESE -> tr("Portugués")
    NativeSettings.ConsoleLanguage.RUSSIAN    -> tr("Ruso")
    NativeSettings.ConsoleLanguage.TAIWANESE  -> tr("Taiwanés")
    else -> throw IllegalArgumentException("Idioma de consola inválido: $channels")
}