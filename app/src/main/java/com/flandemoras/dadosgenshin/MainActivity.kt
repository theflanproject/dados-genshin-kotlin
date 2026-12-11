package com.flandemoras.dadosgenshin

import androidx.compose.ui.res.stringResource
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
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

private enum class Section(val title: Int, val destination: Int, val icon: Int) {
    DICE(R.string.section_dice, R.string.destination_dice, R.drawable.control_dice),
    EFFECTS(R.string.section_effects, R.string.destination_effects, R.drawable.control_book),
    HAND(R.string.section_hand, R.string.section_hand, R.drawable.control_reserve),
    REACTIONS(R.string.section_reactions, R.string.section_reactions, R.drawable.control_book),
    RIVAL(R.string.section_rival, R.string.section_rival, R.drawable.control_dice),
    CARD_TYPES(R.string.section_card_types, R.string.section_card_types, R.drawable.control_book),
    INFO(R.string.section_info, R.string.section_info, R.drawable.control_info)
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
    val destinationState = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    var section by rememberSaveable { mutableStateOf(Section.DICE) }
    var board by rememberSaveable(stateSaver = boardSaver) { mutableStateOf(Board()) }
    val profiles = remember(context) { PlayerProfileStore(context) }
    var profile by remember { mutableStateOf(profiles.read()) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }
    val rival = remember(scope) { RivalConnection(scope, RivalSnapshot(board.rivalCounts(), profile)) }
    DisposableEffect(rival) { onDispose { rival.cancel() } }
    val catalog = remember(context) { loadEffects(context) }
    val store = remember(context) { HandStore(context) }
    var hand by remember { mutableStateOf(store.read()) }
    var effectId by rememberSaveable { mutableIntStateOf(0) }
    var inputs by rememberSaveable { mutableStateOf(EffectInputs()) }
    var run by rememberSaveable { mutableStateOf<EffectRun?>(null) }
    var openCard by rememberSaveable { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val audio = remember(context) { DiceAudio(context) }
    DisposableEffect(audio) { onDispose { audio.close() } }

    fun closeEffect() {
        effectId = 0
        run = null
    }

    fun openEffect(id: Int) {
        val effect = catalog.effects.getValue(id)
        effectId = id
        inputs = EffectInputs(primary = if (effect.steps.first().selector in
            listOf("oceanidSkill", "collectibles")) 1 else 0)
        run = if (effect.needsSetup()) null else startEffect(effect, inputs)
    }

    fun saveHand(updated: List<HandCard>): Boolean {
        if (store.write(updated)) {
            hand = updated
            return true
        }
        scope.launch { snackbar.showSnackbar(context.getString(R.string.hand_save_error)) }
        return false
    }

    fun confirmEffect(shown: EffectRun) {
        if (run !== shown) return
        if (shown.complete) {
            closeEffect()
            return
        }
        var next = shown.advance()
        if (next === shown) return
        while (next.current?.take == 0) next = next.advance()
        val added = next.handCards()
        when {
            added.isNotEmpty() -> if (saveHand(mergeHand(hand, added))) {
                closeEffect()
                section = Section.HAND
            }
            shown.current?.take == 0 && next.complete -> closeEffect()
            else -> run = next
        }
    }

    fun closeDrawer() { scope.launch { drawer.close() } }
    BackHandler(openCard != 0 || drawer.isOpen || effectId != 0 || section != Section.DICE) {
        when {
            openCard != 0 -> openCard = 0
            drawer.isOpen -> closeDrawer()
            effectId != 0 -> closeEffect()
            else -> {
                if (section == Section.RIVAL) rival.cancelSetup()
                section = Section.DICE
            }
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
                            Control(R.drawable.control_close, stringResource(R.string.close_menu), ::closeDrawer,
                                Modifier.align(Alignment.End))
                            Spacer(Modifier.height(14.dp))
                            Dial(Modifier.size(132.dp).background(
                                androidx.compose.ui.graphics.Brush.radialGradient(
                                    listOf(Lavender.copy(alpha = .19f), androidx.compose.ui.graphics.Color.Transparent)
                                )
                            ), emblem = true)
                            Text("Dice for Invokations", fontSize = 29.sp)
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
                                                closeEffect()
                                                if (section == Section.RIVAL && item != Section.RIVAL) rival.cancelSetup()
                                                section = item
                                                closeDrawer()
                                            }).padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Glyph(item.icon, Modifier.size(26.dp), if (active) Gold else Lavender)
                                        Text(stringResource(item.destination), Modifier.weight(1f), fontWeight = FontWeight.Bold,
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
                    val effect = catalog.effects[effectId]
                    val activeRun = run
                    if (effect != null) {
                        if (activeRun == null) {
                            EffectSetup(effect, catalog, inputs, { inputs = it },
                                { if (run == null) run = startEffect(effect, inputs) }, ::closeEffect)
                        } else {
                            EffectResolution(effect, activeRun, catalog,
                                { run = run?.toggle(it) }, { openCard = it },
                                { confirmEffect(activeRun) }, ::closeEffect)
                        }
                    } else {
                        ObservatoryHeader(stringResource(section.title), trailing = if (section == Section.HAND) {
                            { Control(R.drawable.control_book, stringResource(R.string.open_effects), { section = Section.EFFECTS }) }
                        } else null) { scope.launch { drawer.open() } }
                        when (section) {
                            Section.DICE -> {
                                RivalHeader(rival.state) { section = Section.RIVAL }
                                DiceScreen(board, { updated ->
                                    board = updated
                                    rival.updateCounts(updated.rivalCounts())
                                }, audio)
                            }
                            Section.RIVAL -> RivalScreen(rival, { editingProfile = true }) { section = Section.DICE }
                            Section.EFFECTS -> EffectList(catalog) {
                                if (effectId == 0) openEffect(it)
                            }
                            Section.HAND -> HandScreen(hand, catalog, { openCard = it }) { item ->
                                item in hand && saveHand(hand.filterNot { it.instance == item.instance })
                            }
                            Section.REACTIONS -> ReactionsScreen()
                            Section.CARD_TYPES -> destinationState.SaveableStateProvider(section.name) { CardTypeScreen() }
                            Section.INFO -> InformationScreen()
                        }
                    }
                }
                if (editingProfile) {
                    PlayerProfileDialog(profile, { editingProfile = false }) { updated ->
                        profiles.save(updated)
                        profile = updated
                        rival.updateProfile(updated)
                        editingProfile = false
                    }
                }
                SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
                catalog.cards[openCard]?.let { HandCardDialog(it) { openCard = 0 } }
            }
        }
    }
}
