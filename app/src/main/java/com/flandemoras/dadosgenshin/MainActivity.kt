package com.flandemoras.dadosgenshin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xfff6ce81), onPrimary = Color(0xff3f2d0c),
                background = Color(0xff1d1724), surface = Color(0xff282030),
                surfaceVariant = Color(0xff3a3043), onSurface = Color(0xfff7edfa),
                onSurfaceVariant = Color(0xffdfcfe7)
            )) {
                DiceApp()
            }
        }
    }
}

private enum class Section(val title: String) {
    DICE("Dados"), HARVEST("Hora de la cosecha"), REACTIONS("Reacciones")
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

@OptIn(ExperimentalMaterial3Api::class)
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
    val audio = remember(context) { DiceAudio(context) }
    DisposableEffect(audio) { onDispose { audio.close() } }
    BackHandler(drawer.isOpen || section != Section.DICE) {
        if (drawer.isOpen) scope.launch { drawer.close() } else section = Section.DICE
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        gesturesEnabled = false,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                for (item in Section.entries) {
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        selected = item == section,
                        onClick = {
                            section = item
                            scope.launch { drawer.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(section.title) },
                    navigationIcon = {
                        TextButton(onClick = { scope.launch { drawer.open() } }) { Text("Menú") }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (section) {
                    Section.DICE -> DiceScreen(board, { board = it }, audio)
                    Section.HARVEST -> HarvestScreen(
                        options.map { id -> foodCatalog.first { it.id == id } }, selected,
                        onDraw = {
                            options = drawFoods(foodCatalog).map(Food::id).toIntArray()
                            selected = 0
                        },
                        onSelect = { selected = it }
                    )
                    Section.REACTIONS -> ReactionsScreen()
                }
            }
        }
    }
}
