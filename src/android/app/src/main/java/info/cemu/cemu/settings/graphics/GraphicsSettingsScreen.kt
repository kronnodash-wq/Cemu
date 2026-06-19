package info.cemu.cemu.settings.graphics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import info.cemu.cemu.common.ui.components.Button
import info.cemu.cemu.common.ui.components.ScreenContent
import info.cemu.cemu.common.ui.components.SingleSelection
import info.cemu.cemu.common.ui.components.Slider
import info.cemu.cemu.common.ui.components.Toggle
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.nativeinterface.NativeEmulation
import info.cemu.cemu.nativeinterface.NativeSettings

private val ScalingFilterChoices = listOf(
    NativeSettings.ScalingFilter.BILINEAR_FILTER,
    NativeSettings.ScalingFilter.BICUBIC_FILTER,
    NativeSettings.ScalingFilter.BICUBIC_HERMITE_FILTER,
    NativeSettings.ScalingFilter.NEAREST_NEIGHBOR_FILTER
)

@Composable
fun GraphicsSettingsScreen(navigateBack: () -> Unit, goToCustomDriversSettings: () -> Unit) {
    val supportsLoadingCustomDrivers = remember { NativeEmulation.supportsLoadingCustomDriver() }

    ScreenContent(
        appBarText = tr("Configuración gráfica"),
        navigateBack = navigateBack,
    ) {
        if (supportsLoadingCustomDrivers) {
            Button(
                label = tr("Controladores personalizados"),
                onClick = goToCustomDriversSettings
            )
        }

        // ── API de renderizado ──────────────────────────────────────────────
        SingleSelection(
            label = tr("API gráfica"),
            description = tr("Vulkan es recomendado para dispositivos Exynos y ARM. OpenGL puede usarse como alternativa"),
            initialChoice = NativeSettings::getGraphicsAPI,
            onChoiceChanged = NativeSettings::setGraphicsAPI,
            choiceToString = { graphicsAPIToString(it) },
            choices = listOf(
                NativeSettings.GraphicsAPI.VULKAN,
                NativeSettings.GraphicsAPI.OPENGL,
            ),
        )

        // ── Resolución de renderizado ───────────────────────────────────────
        SingleSelection(
            label = tr("Resolución de renderizado"),
            description = tr("Controla la resolución interna. Resoluciones más bajas mejoran el rendimiento en dispositivos con pocos recursos"),
            initialChoice = NativeSettings::getRenderResolution,
            onChoiceChanged = NativeSettings::setRenderResolution,
            choiceToString = { renderResolutionToString(it) },
            choices = listOf(
                NativeSettings.RenderResolution.R144P,
                NativeSettings.RenderResolution.R240P,
                NativeSettings.RenderResolution.R360P,
                NativeSettings.RenderResolution.R480P,
                NativeSettings.RenderResolution.R720P,
                NativeSettings.RenderResolution.R1080P,
            ),
        )

        // ── Calidad de sombras ──────────────────────────────────────────────
        SingleSelection(
            label = tr("Calidad de sombras"),
            description = tr("Desactivar o reducir las sombras puede mejorar significativamente el rendimiento"),
            initialChoice = NativeSettings::getShadowQuality,
            onChoiceChanged = NativeSettings::setShadowQuality,
            choiceToString = { shadowQualityToString(it) },
            choices = listOf(
                NativeSettings.ShadowQuality.OFF,
                NativeSettings.ShadowQuality.REDUCED,
                NativeSettings.ShadowQuality.FULL,
            ),
        )

        // ── Distancia de dibujado ───────────────────────────────────────────
        Slider(
            label = tr("Distancia de dibujado"),
            initialValue = NativeSettings::getDrawDistancePercentage,
            valueFrom = NativeSettings.DRAW_DISTANCE_MIN,
            valueTo = NativeSettings.DRAW_DISTANCE_MAX,
            labelFormatter = { "$it%" },
            onValueChange = NativeSettings::setDrawDistancePercentage,
        )

        // ── Compilación de shaders ──────────────────────────────────────────
        Toggle(
            label = tr("Compilación asíncrona de shaders"),
            description = tr("Activa la compilación asíncrona de shaders y pipelines. Reduce el tartamudeo a costa de objetos que no se renderizan por un corto tiempo.\nSolo Vulkan"),
            initialCheckedState = NativeSettings::getAsyncShaderCompile,
            onCheckedChanged = NativeSettings::setAsyncShaderCompile,
        )
        Toggle(
            label = tr("Barreras precisas"),
            description = tr("Desactivar las barreras precisas puede causar parpadeos gráficos pero puede mejorar el rendimiento. Se recomienda mantenerlas activadas"),
            initialCheckedState = NativeSettings::getAccurateBarriers,
            onCheckedChanged = NativeSettings::setAccurateBarriers,
        )

        // ── VSync ───────────────────────────────────────────────────────────
        SingleSelection(
            label = tr("VSync"),
            initialChoice = NativeSettings::getVsyncMode,
            onChoiceChanged = NativeSettings::setVsyncMode,
            choiceToString = { vsyncModeToString(it) },
            choices = listOf(
                NativeSettings.VSyncMode.OFF,
                NativeSettings.VSyncMode.DOUBLE_BUFFERING,
                NativeSettings.VSyncMode.TRIPLE_BUFFERING
            ),
        )

        // ── Escalado ────────────────────────────────────────────────────────
        SingleSelection(
            label = tr("Escalado en pantalla completa"),
            initialChoice = NativeSettings::getFullscreenScaling,
            onChoiceChanged = NativeSettings::setFullscreenScaling,
            choiceToString = { fullscreenScalingModeToString(it) },
            choices = listOf(
                NativeSettings.FullscreenScaling.KEEP_ASPECT_RATIO,
                NativeSettings.FullscreenScaling.STRETCH
            ),
        )
        SingleSelection(
            label = tr("Filtro de escalado superior"),
            initialChoice = NativeSettings::getUpscalingFilter,
            onChoiceChanged = NativeSettings::setUpscalingFilter,
            choiceToString = { scalingFilterToString(it) },
            choices = ScalingFilterChoices,
        )
        SingleSelection(
            label = tr("Filtro de escalado inferior"),
            initialChoice = NativeSettings::getDownscalingFilter,
            onChoiceChanged = NativeSettings::setDownscalingFilter,
            choiceToString = { scalingFilterToString(it) },
            choices = ScalingFilterChoices,
        )
    }
}

private fun graphicsAPIToString(api: Int) = when (api) {
    NativeSettings.GraphicsAPI.VULKAN -> tr("Vulkan (recomendado)")
    NativeSettings.GraphicsAPI.OPENGL -> tr("OpenGL")
    else -> throw IllegalArgumentException("API gráfica inválida: $api")
}

private fun renderResolutionToString(resolution: Int) = when (resolution) {
    NativeSettings.RenderResolution.R144P  -> tr("144p (muy bajo)")
    NativeSettings.RenderResolution.R240P  -> tr("240p (bajo)")
    NativeSettings.RenderResolution.R360P  -> tr("360p (medio-bajo)")
    NativeSettings.RenderResolution.R480P  -> tr("480p (medio)")
    NativeSettings.RenderResolution.R720P  -> tr("720p (nativo)")
    NativeSettings.RenderResolution.R1080P -> tr("1080p (alto)")
    else -> throw IllegalArgumentException("Resolución de renderizado inválida: $resolution")
}

private fun shadowQualityToString(quality: Int) = when (quality) {
    NativeSettings.ShadowQuality.OFF     -> tr("Desactivadas")
    NativeSettings.ShadowQuality.REDUCED -> tr("Reducidas")
    NativeSettings.ShadowQuality.FULL    -> tr("Completas")
    else -> throw IllegalArgumentException("Calidad de sombras inválida: $quality")
}

private fun scalingFilterToString(scalingFilter: Int) = when (scalingFilter) {
    NativeSettings.ScalingFilter.BILINEAR_FILTER        -> tr("Bilineal")
    NativeSettings.ScalingFilter.BICUBIC_FILTER         -> tr("Bicúbico")
    NativeSettings.ScalingFilter.BICUBIC_HERMITE_FILTER -> tr("Hermite")
    NativeSettings.ScalingFilter.NEAREST_NEIGHBOR_FILTER -> tr("Vecino más cercano")
    else -> throw IllegalArgumentException("Filtro de escalado inválido: $scalingFilter")
}

private fun vsyncModeToString(vsyncMode: Int) = when (vsyncMode) {
    NativeSettings.VSyncMode.OFF              -> tr("Desactivado")
    NativeSettings.VSyncMode.DOUBLE_BUFFERING -> tr("Doble búfer")
    NativeSettings.VSyncMode.TRIPLE_BUFFERING -> tr("Triple búfer")
    else -> throw IllegalArgumentException("Modo VSync inválido: $vsyncMode")
}

private fun fullscreenScalingModeToString(fullscreenScaling: Int) = when (fullscreenScaling) {
    NativeSettings.FullscreenScaling.KEEP_ASPECT_RATIO -> tr("Mantener relación de aspecto")
    NativeSettings.FullscreenScaling.STRETCH           -> tr("Estirar")
    else -> throw IllegalArgumentException("Modo de escalado en pantalla completa inválido: $fullscreenScaling")
}
