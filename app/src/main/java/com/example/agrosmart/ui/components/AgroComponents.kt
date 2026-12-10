package com.example.agrosmart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.agrosmart.ui.navigation.AgroRoutes
import com.example.ui.theme.AgroColors

enum class NivelVisual {
    ALTO_ROJO,
    MEDIO_AMARILLO,
    BAJO_VERDE,
    NEUTRO,
    CACAO,
}

@Composable
fun BotonPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = AgroColors.Primary,
    testTag: String? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .minimumInteractiveComponentSize()
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = AgroColors.Line,
            disabledContentColor = AgroColors.Muted,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icono != null) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = AgroColors.Surface,
    borderColor: Color = AgroColors.Primary,
    contentColor: Color = AgroColors.Primary,
    testTag: String? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .minimumInteractiveComponentSize()
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (enabled) borderColor else AgroColors.Line),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = AgroColors.Surface,
            disabledContentColor = AgroColors.Muted,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icono != null) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Pill-shaped filter/selection chip matching prototype specs:
 * border-radius 50.dp; active = #2E7D32 bg + white text; inactive = #FFFFFF bg + gray border + #1F2933 text.
 */
@Composable
fun AgroPillChip(
    texto: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingDotColor: Color? = null,
    testTag: String? = null,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(50.dp),
        color = if (selected) AgroColors.Primary else AgroColors.Surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AgroColors.Primary else AgroColors.Muted.copy(alpha = 0.45f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (selected) Color.White else leadingDotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else AgroColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ChipNivel(
    texto: String,
    nivel: NivelVisual,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
) {
    val (bg, fg, border) = when (nivel) {
        NivelVisual.ALTO_ROJO -> Triple(AgroColors.DangerSoft, AgroColors.Danger, AgroColors.Danger.copy(alpha = 0.28f))
        NivelVisual.MEDIO_AMARILLO -> Triple(AgroColors.WarnSoft, Color(0xFF92400E), AgroColors.Warn.copy(alpha = 0.35f))
        NivelVisual.BAJO_VERDE -> Triple(AgroColors.PrimarySoft, AgroColors.PrimaryDark, AgroColors.Primary.copy(alpha = 0.25f))
        NivelVisual.CACAO -> Triple(AgroColors.CacaoSoft, AgroColors.Cacao, AgroColors.Cacao.copy(alpha = 0.25f))
        NivelVisual.NEUTRO -> Triple(AgroColors.Surface, AgroColors.Ink, AgroColors.Line)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icono != null) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun TarjetaBase(
    modifier: Modifier = Modifier,
    containerColor: Color = AgroColors.Surface,
    borderColor: Color = AgroColors.Line,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp), clip = false)
        .let {
            if (onClick != null) {
                it.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
            } else {
                it
            }
        }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun CampoTexto(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorTexto: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: @Composable (() -> Unit)? = null,
    testTag: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            label = { Text(etiqueta) },
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, color = AgroColors.Muted) }
            } else null,
            isError = errorTexto != null,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AgroColors.Primary,
                unfocusedBorderColor = AgroColors.Line,
                focusedContainerColor = AgroColors.Surface,
                unfocusedContainerColor = AgroColors.Surface,
                focusedLabelColor = AgroColors.PrimaryDark,
                unfocusedLabelColor = AgroColors.Muted,
                cursorColor = AgroColors.Primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .let { if (testTag != null) it.testTag(testTag) else it },
        )
        if (errorTexto != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorTexto,
                style = MaterialTheme.typography.bodySmall,
                color = AgroColors.Danger,
            )
        }
    }
}

@Composable
fun InterruptorConTexto(
    titulo: String,
    subtitulo: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(AgroColors.Surface)
            .border(1.dp, AgroColors.Line, RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {}
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = AgroColors.Ink,
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = AgroColors.Muted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AgroColors.Primary,
                uncheckedThumbColor = AgroColors.Muted,
                uncheckedTrackColor = AgroColors.Bg,
            ),
        )
    }
}

@Composable
fun AvisoPiePantalla(
    texto: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodySmall,
        color = AgroColors.Muted,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

@Composable
fun BannerEstadoConexion(
    online: Boolean,
    pendientesSync: Int,
    onClickSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (online && pendientesSync == 0) return

    val bg = if (!online) AgroColors.WarnSoft else AgroColors.PrimarySoft
    val fg = if (!online) Color(0xFF92400E) else AgroColors.PrimaryDark
    val icon = if (!online) Icons.Filled.CloudOff else Icons.Filled.Sync
    val text = when {
        !online && pendientesSync > 0 ->
            "Sin conexión · $pendientesSync cambio(s) en cola local"
        !online ->
            "Sin conexión · Diagnóstico e inventario disponibles offline"
        else ->
            "$pendientesSync operación(es) lista(s) para sincronizar"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClickSync),
        color = bg,
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = fg,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Ver cola",
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

data class BottomTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

val AGRO_BOTTOM_TABS = listOf(
    BottomTabItem(
        route = AgroRoutes.INICIO,
        label = "Inicio",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "tab_inicio",
    ),
    BottomTabItem(
        route = AgroRoutes.DIAGNOSTICAR,
        label = "Diagnóstico",
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt,
        testTag = "tab_diagnosticar",
    ),
    BottomTabItem(
        route = AgroRoutes.CLIMA_MAPA,
        label = "Mapa",
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map,
        testTag = "tab_clima_mapa",
    ),
    BottomTabItem(
        route = AgroRoutes.INVENTARIO,
        label = "Inventario",
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "tab_inventario",
    ),
    BottomTabItem(
        route = AgroRoutes.PERFIL,
        label = "Más",
        selectedIcon = Icons.Filled.MoreHoriz,
        unselectedIcon = Icons.Outlined.MoreHoriz,
        testTag = "tab_mas",
    ),
)

@Composable
fun BarraNavegacionInferior(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    NavigationBar(
        containerColor = AgroColors.Surface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        AGRO_BOTTOM_TABS.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AgroColors.Primary,
                    selectedTextColor = AgroColors.Primary,
                    indicatorColor = AgroColors.PrimarySoft,
                    unselectedIconColor = AgroColors.Muted,
                    unselectedTextColor = AgroColors.Muted,
                ),
            )
        }
    }
}

@Composable
fun BarraNavegacionLateral(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    NavigationRail(
        containerColor = AgroColors.Surface,
    ) {
        AGRO_BOTTOM_TABS.forEach { item ->
            val selected = currentRoute == item.route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = AgroColors.Primary,
                    selectedTextColor = AgroColors.Primary,
                    indicatorColor = AgroColors.PrimarySoft,
                    unselectedIconColor = AgroColors.Muted,
                    unselectedTextColor = AgroColors.Muted,
                ),
            )
        }
    }
}
