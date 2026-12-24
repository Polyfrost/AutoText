// SettingRowDecorator and the design-ui components are only offered as experimental API
@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package org.polyfrost.autotext.client

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.DefaultContextMenuRepresentation
import androidx.compose.foundation.LocalContextMenuRepresentation
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import net.kyori.adventure.text.Component
import org.polyfrost.autotext.core.MacroDelivery
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TooltipBox
import org.polyfrost.design.ui.components.control
import org.polyfrost.design.ui.components.rememberInteractionSource
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.design.ui.theme.concentric
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.SettingRowDecorator
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind
import org.polyfrost.oneconfig.internal.ui.components.localizedString
import kotlin.math.roundToInt

internal class MacroRow(
    val id: String,
    val enabledState: MutableState<Boolean>,
    val enabled: Property<Boolean>,
    val text: Property<String>,
    val delivery: Property<MacroDelivery>,
    val keybind: Property<OneConfigKeybind>,
)

internal object MacroList : SettingRowDecorator() {
    const val ROWS = "autotext_macro_rows"
    private val ROW_HEIGHT = 52.dp
    private val ROW_GAP = 6.dp
    private val DELETE = Color(0xFFDD5B62)
    private val DELETE_HOVER = Color(0xFFFF6B73)

    val visualizer = Visualizer { prop -> prop.rows()?.let { Content(it) } }

    @Composable
    override fun Decorate(property: Property<*>, content: @Composable () -> Unit) {
        val rows = property.rows() ?: return content()
        val theme = PolyTheme.current
        val shape = theme.modCardShape
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(theme.modCardBackground, shape)
                .border(1.dp, Brush.verticalGradient(listOf(theme.borderColor, theme.borderColor.copy(0f))), shape)
                .padding(16.dp)
        ) {
            Content(rows)
        }
    }

    private fun Property<*>.rows(): List<MacroRow>? = getMetadata(ROWS)

    @Composable
    private fun Content(rows: List<MacroRow>) {
        val theme = PolyTheme.current
        val canAdd = rows.size < AutoTextConfig.MAX_MACROS
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(Component.translatable("autotext.macros"), Modifier, theme.textColor, macroText(15.sp, FontWeight.Medium))
                    Text(
                        Component.translatable("autotext.macros.description"),
                        Modifier,
                        theme.textColorSecondary,
                        macroText(13.sp),
                    )
                }
                Text("${rows.size} / ${AutoTextConfig.MAX_MACROS}", Modifier, theme.textColorSecondary, macroText(13.sp))
                AddButton(canAdd)
            }
            if (rows.isEmpty()) EmptyState() else ReorderableRows(rows, canAdd)
        }
    }

    @Composable
    private fun AddButton(enabled: Boolean) {
        val theme = PolyTheme.current
        val accent = PolyTheme.accent
        val interaction = rememberInteractionSource()
        val hovered by interaction.collectIsHoveredAsState()
        val background by animateColorAsState(
            when {
                !enabled -> theme.componentBackground
                hovered -> accent.copy(alpha = 0.85f)
                else -> accent
            }
        )
        val foreground = if (enabled) theme.accentTextColor else theme.textColorSecondary
        val button = @Composable {
            Row(
                Modifier
                    .height(32.dp)
                    .clip(theme.buttonShape)
                    .background(background, theme.buttonShape)
                    .hoverable(interaction)
                    .control(
                        null,
                        { if (AutoTextConfig.addMacro() != null) MacroEditorTree.syncRegistry() },
                        enabled = enabled,
                        indication = false,
                        interactionSource = interaction,
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon("plus", null, Modifier.size(14.dp), foreground)
                Text(Component.translatable("autotext.macros.new"), Modifier, foreground, macroText(13.sp, FontWeight.Medium))
            }
        }
        if (enabled) {
            button()
        } else {
            TooltipBox(
                tooltip = { Text(Component.translatable("autotext.macros.limit"), Modifier.widthIn(max = 200.dp), theme.textColor, macroText(12.sp)) },
                content = button,
            )
        }
    }

    @Composable
    private fun EmptyState() {
        val theme = PolyTheme.current
        val shape = theme.modCardShape.concentric(16.dp, 8.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(1.dp, theme.borderColor, shape)
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(Component.translatable("autotext.macros.empty"), Modifier, theme.textColor, macroText(14.sp, FontWeight.Medium))
            Text(
                Component.translatable("autotext.macros.empty.description"),
                Modifier,
                theme.textColorSecondary,
                macroText(13.sp),
            )
        }
    }

    @Composable
    private fun ReorderableRows(rows: List<MacroRow>, canDuplicate: Boolean) {
        val stride = ROW_HEIGHT + ROW_GAP
        val stridePx = with(LocalDensity.current) { stride.toPx() }
        var draggingIndex by remember(rows) { mutableIntStateOf(-1) }
        var dragAccum by remember(rows) { mutableFloatStateOf(0f) }
        val dragState = rememberDraggableState { dragAccum += it }
        fun dropIndex() = (draggingIndex + (dragAccum / stridePx).roundToInt()).coerceIn(0, rows.lastIndex)
        val targetIndex = if (draggingIndex < 0) -1 else dropIndex()

        Box(Modifier.fillMaxWidth().height(stride * rows.size - ROW_GAP)) {
            rows.forEachIndexed { index, row ->
                key(row.id) {
                    val dragging = index == draggingIndex
                    val base = index * stridePx
                    val target = when {
                        dragging -> base + dragAccum
                        draggingIndex < 0 -> base
                        targetIndex > draggingIndex && index in draggingIndex + 1..targetIndex -> base - stridePx
                        targetIndex < draggingIndex && index in targetIndex until draggingIndex -> base + stridePx
                        else -> base
                    }
                    val animated by animateFloatAsState(target)
                    val offset = if (dragging) target else animated
                    MacroRowView(
                        row,
                        dragging,
                        canDuplicate,
                        Modifier
                            .offset { IntOffset(0, offset.roundToInt()) }
                            .zIndex(if (dragging) 1f else 0f),
                        Modifier.draggable(
                            dragState,
                            Orientation.Vertical,
                            onDragStarted = {
                                draggingIndex = index
                                dragAccum = 0f
                            },
                            onDragStopped = {
                                val to = dropIndex()
                                draggingIndex = -1
                                dragAccum = 0f
                                if (to != index) {
                                    AutoTextConfig.moveMacro(row.id, to - index)
                                    MacroEditorTree.syncRegistry()
                                }
                            },
                        ),
                    )
                }
            }
        }
    }

    @Composable
    private fun MacroRowView(
        row: MacroRow,
        dragging: Boolean,
        canDuplicate: Boolean,
        modifier: Modifier = Modifier,
        handleModifier: Modifier = Modifier,
    ) {
        val theme = PolyTheme.current
        val shape = theme.modCardShape.concentric(16.dp, 8.dp)
        val interaction = rememberInteractionSource()
        val hovered by interaction.collectIsHoveredAsState()
        val background by animateColorAsState(
            when {
                dragging -> theme.popupBackground
                hovered -> theme.textColor.copy(alpha = 0.05f)
                else -> theme.textColor.copy(alpha = 0.02f)
            }
        )
        val border by animateColorAsState(if (dragging) PolyTheme.accent else theme.borderColor)
        val fieldsAlpha by animateFloatAsState(if (row.enabledState.value) 1f else 0.55f)

        Row(
            modifier
                .fillMaxWidth()
                .height(ROW_HEIGHT)
                .clip(shape)
                .background(background, shape)
                .border(1.dp, border, shape)
                .hoverable(interaction)
                .padding(start = 6.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(28.dp).pointerHoverIcon(PointerIcon.Hand).then(handleModifier),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    "dots-grid",
                    null,
                    Modifier.size(16.dp),
                    if (dragging || hovered) theme.textColor else theme.textColorSecondary,
                )
            }
            Embedded(row.enabled)
            Row(
                Modifier.weight(1f).alpha(fieldsAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Embedded(row.text, Modifier.weight(1f))
                Embedded(row.delivery, Modifier.width(170.dp))
                Embedded(row.keybind, Modifier.width(150.dp))
            }
            RowAction("copy", "autotext.macro.duplicate", canDuplicate) {
                if (AutoTextConfig.duplicateMacro(row.id) != null) MacroEditorTree.syncRegistry()
            }
            RowAction("trash", "autotext.macro.delete", true, DELETE, DELETE_HOVER) {
                if (AutoTextConfig.deleteMacro(row.id)) MacroEditorTree.syncRegistry()
            }
        }
    }

    @Composable
    private fun Embedded(prop: Property<*>, modifier: Modifier = Modifier) {
        val visualizer = remember(prop) {
            (prop.getMetadata<Any?>("visualizer") as? Class<*>)
                ?.let { Visualizer[it.asSubclass(Visualizer::class.java)] }
        }
        val theme = PolyTheme.current
        val menu = remember(theme) {
            DefaultContextMenuRepresentation(
                backgroundColor = theme.popupBackground,
                textColor = theme.textColor,
                itemHoverColor = theme.textColor.copy(alpha = 0.10f),
                disabledTextColor = theme.textColorSecondary,
            )
        }
        CompositionLocalProvider(LocalContextMenuRepresentation provides menu) {
            Box(modifier, contentAlignment = Alignment.CenterStart, propagateMinConstraints = true) {
                visualizer?.visualize(prop)
            }
        }
    }

    @Composable
    private fun RowAction(
        icon: String,
        label: String,
        enabled: Boolean,
        foreground: Color = PolyTheme.current.textColor.copy(alpha = 0.7f),
        hoveredForeground: Color = PolyTheme.current.textColor,
        onClick: () -> Unit,
    ) {
        TooltipBox(
            tooltip = { Text(Component.translatable(label), Modifier.widthIn(max = 160.dp), PolyTheme.current.textColor, macroText(12.sp)) },
        ) {
            val source = remember { MutableInteractionSource() }
            val hovered by source.collectIsHoveredAsState()
            IconButton(
                icon = icon,
                contentDescription = localizedString(label, label),
                onClick = onClick,
                enabled = enabled,
                tooltip = null,
                tint = if (hovered) hoveredForeground else foreground,
                interactionSource = source,
                frameSize = 18.dp,
                iconSize = 18.dp,
                glass = false,
            )
        }
    }
}

@Composable
private fun macroText(size: TextUnit, weight: FontWeight = FontWeight.Normal): TextStyle =
    PolyTheme.typography.body.copy(fontSize = size, fontWeight = weight)
