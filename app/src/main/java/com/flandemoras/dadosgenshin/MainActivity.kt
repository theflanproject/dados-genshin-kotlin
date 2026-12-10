package com.flandemoras.dadosgenshin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent { ObservatoryTheme { DiceApp() } }
    }
}

private enum class Section(val title: String, val destination: String, val icon: Int) {
    DICE("Dados", "Mesa de dados", R.drawable.control_dice),
    HARVEST("Cosecha", "Hora de la cosecha", R.drawable.control_food),
    REACTIONS("Reacciones", "Reacciones", R.drawable.control_book)
}

private val boardSaver = listSaver<Board, Int>(
    save = { board ->
        listOf(board.nextId) + board.dice.flatMap { listOf(it.id, it.face.ordinal, it.zone.ordinal, it.angle) }
    },
    restore = { values ->
        Board(values.drop(1).chunked(4).map { (id, face, zone, angle) ->
            Die(id, Face.entries[face], Zone.entries[zone], angle)
        }, values.first())
    }
)

@Composable
private fun DiceApp() {
    val context = LocalContext.current
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var section by rememberSaveable { mutableStateOf(Section.DICE) }
    var board by rememberSaveable(stateSaver = boardSaver) { mutableStateOf(Board()) }
    val foodCatalog = remember(context) { loadFoods(context) }
    var options by rememberSaveable { mutableStateOf(intArrayOf()) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var confirmed by rememberSaveable { mutableIntStateOf(0) }
    var openCard by rememberSaveable { mutableIntStateOf(0) }
    val audio = remember(context) { DiceAudio(context) }
    DisposableEffect(audio) { onDispose { audio.close() } }
    fun draw() {
        options = drawFoods(foodCatalog).map(Food::id).toIntArray()
        selected = 0
        confirmed = 0
    }
    fun closeDrawer() { scope.launch { drawer.close() } }
    BackHandler(openCard != 0 || drawer.isOpen || section != Section.DICE) {
        when {
            openCard != 0 -> openCard = 0
            drawer.isOpen -> closeDrawer()
            else -> section = Section.DICE
        }
    }

    val drawerWidth = (LocalConfiguration.current.screenWidthDp * .79f).dp.coerceAtMost(360.dp)
    CompositionLocalProvider(LocalContentColor provides Cream) {
        ModalNavigationDrawer(
            drawerState = drawer,
            gesturesEnabled = false,
            drawerContent = {
                ModalDrawerSheet(
                    Modifier.width(drawerWidth),
                    drawerContainerColor = Ink,
                    drawerShape = androidx.compose.ui.graphics.RectangleShape,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Starfield()
                        Column(
                            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
                                .padding(horizontal = 22.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Control(R.drawable.control_close, "Cerrar menú", ::closeDrawer,
                                Modifier.align(Alignment.End))
                            Spacer(Modifier.height(14.dp))
                            Dial(Modifier.size(132.dp).background(
                                androidx.compose.ui.graphics.Brush.radialGradient(
                                    listOf(Lavender.copy(alpha = .19f), androidx.compose.ui.graphics.Color.Transparent)
                                )
                            ), emblem = true)
                            Text("Dados Genshin", fontFamily = Serif, fontSize = 29.sp)
                            Spacer(Modifier.height(28.dp))
                            HorizontalDivider(color = Rim)
                            Spacer(Modifier.height(22.dp))
                            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                for (item in Section.entries) {
                                    val active = item == section
                                    Row(
                                        Modifier.fillMaxWidth().heightIn(min = 72.dp)
                                            .framed(if (active) androidx.compose.ui.graphics.SolidColor(
                                                androidx.compose.ui.graphics.Color(0xff383b66)
                                            ) else Panel, if (active) Lavender.copy(alpha = .65f) else Rim, 16)
                                            .selectable(active, role = Role.RadioButton, onClick = {
                                                section = item
                                                if (item == Section.HARVEST && options.isEmpty()) draw()
                                                closeDrawer()
                                            }).padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Glyph(item.icon, Modifier.size(26.dp), if (active) Gold else Lavender)
                                        Text(item.destination, Modifier.weight(1f), fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge)
                                        Glyph(R.drawable.control_chevron, Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                        Star(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                            .padding(bottom = 24.dp).size(10.dp))
                    }
                }
            }
        ) {
            Box(Modifier.fillMaxSize()) {
                Starfield()
                Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                    val food = foodCatalog.firstOrNull { it.id == openCard }
                    if (food != null) {
                        ObservatoryHeader("Carta", close = true) { openCard = 0 }
                        CardViewer(food)
                    } else {
                        ObservatoryHeader(section.title) { scope.launch { drawer.open() } }
                        when (section) {
                            Section.DICE -> DiceScreen(board, { board = it }, audio)
                            Section.HARVEST -> HarvestScreen(
                                options.asSequence().mapNotNull { id -> foodCatalog.firstOrNull { it.id == id } }.toList(),
                                selected, confirmed, ::draw,
                                onSelect = { selected = it; confirmed = 0 },
                                onConfirm = { confirmed = selected },
                                onOpen = { openCard = it }
                            )
                            Section.REACTIONS -> ReactionsScreen()
                        }
                    }
                }
            }
        }
    }
}
