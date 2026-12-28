package app.splitr.ui

import androidx.activity.compose.ReportDrawn

import app.splitr.str
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.systemBarsPadding
import app.splitr.ui.theme.Gutter
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Radius
import androidx.compose.material3.minimumInteractiveComponentSize
import app.splitr.ui.components.Dur

import app.splitr.ui.components.Notices
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import app.splitr.ui.components.LocalNavBarSpace
import app.splitr.ui.components.LocalPageScope
import app.splitr.ui.components.LocalSharedScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.splitr.AppViewModel
import app.splitr.data.isSample
import app.splitr.data.Repository
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.rememberLoop
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.Ic
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.SplitrNavBar
import app.splitr.ui.components.ListPanel
import app.splitr.pluralStr
import app.splitr.ui.components.SheetOption
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.screens.AddExpenseChooser
import app.splitr.ui.components.Tab
import app.splitr.ui.screens.AboutScreen
import app.splitr.ui.screens.AddExpenseScreen
import app.splitr.ui.screens.IntroScreen
import app.splitr.ui.screens.BackupScreen
import app.splitr.ui.screens.GroupFileScreen
import app.splitr.ui.screens.GroupScreen
import app.splitr.ui.screens.GroupsScreen
import app.splitr.ui.screens.HistoryScreen
import app.splitr.ui.screens.HomeScreen
import app.splitr.ui.screens.InsightsScreen
import app.splitr.ui.screens.JoinScreen
import app.splitr.ui.screens.MembersScreen
import app.splitr.ui.screens.NewGroupScreen
import app.splitr.ui.screens.ProfileScreen
import app.splitr.ui.screens.RemindScreen
import app.splitr.ui.screens.ScanScreen
import app.splitr.ui.screens.SearchScreen
import app.splitr.ui.screens.SettleUpScreen
import app.splitr.ui.screens.TripWrapUp
import app.splitr.ui.screens.ShareReportScreen
import app.splitr.ui.screens.SyncScreen
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.util.Sharing
import kotlinx.coroutines.launch

class Actions(private val nav: NavHostController, val importGroup: () -> Unit, val scanToJoin: () -> Unit) {
    /**
     * Back from the current screen. Ignored while a screen change is still running (a quick double tap
     * used to pop two screens) and on the first screen (popping it left a blank page).
     */
    fun back() {
        val current = nav.currentBackStackEntry ?: return
        if (nav.previousBackStackEntry == null) return
        if (current.lifecycle.currentState != androidx.lifecycle.Lifecycle.State.RESUMED) return
        nav.popBackStack()
    }
    fun home() = nav.navigate("home") { popUpTo(0) { inclusive = true } }
    fun profileSetup() = nav.navigate("profile/setup")
    fun editProfile() = tabProfile()
    fun groupFileInfo() = nav.navigate("groupfile")
    fun restoreInfo() = nav.navigate("restore")
    /** [kind]: a group type to start on (from the empty Groups tab's chips). */
    fun newGroup(kind: String? = null) = nav.navigate(if (kind == null) "newgroup" else "newgroup?kind=$kind")
    fun group(id: Long) = nav.navigate("group/${id}")
    fun members(id: Long) = nav.navigate("members/${id}")
    fun addExpense(id: Long) = nav.navigate("add/${id}")

    /** Add expense with the title and category filled in (from a hint such as "Add tolls"). */
    fun addExpense(id: Long, title: String, category: String) =
        nav.navigate("add/${id}?title=${android.net.Uri.encode(title)}&cat=${android.net.Uri.encode(category)}")
    fun settle(id: Long) = nav.navigate("settle/${id}")
    fun wrapUp(id: Long) = nav.navigate("wrap/${id}")
    fun remind(id: Long, from: Long, to: Long, amount: Long) = nav.navigate("remind/${id}/${from}/${to}/${amount}")
    fun insights(groupId: Long = -1L) = nav.navigate("insights/${groupId}")
    fun share(id: Long) = nav.navigate("share/${id}")
    fun about() = nav.navigate("about")
    fun editExpense(groupId: Long, expenseId: Long) = nav.navigate("edit/${groupId}/${expenseId}")
    fun editRepeating(groupId: Long, ruleId: Long) = nav.navigate("repeat/${groupId}/${ruleId}")
    fun sync(groupId: Long) = nav.navigate("sync/${groupId}")
    fun history(groupId: Long) = nav.navigate("history/${groupId}")
    fun search(groupId: Long = -1L) = nav.navigate("search/${groupId}")
    fun backup() = nav.navigate("backup")
    fun join(code: String) = nav.navigate("join/${code}")
    /** From the scanner straight to joining, without leaving the camera in the back stack. */
    fun joinFromScan(code: String) = nav.navigate("join/${code}") { popUpTo("scan") { inclusive = true } }

    // Bottom-bar tabs: switch without stacking copies of the same screen, keeping each tab's scroll position.
    fun tabHome() { if (!nav.popBackStack("home", inclusive = false)) nav.navigate("home") { launchSingleTop = true } }
    private fun tab(route: String) = nav.navigate(route) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun tabGroups() = tab("groups")
    fun tabInsights() = tab("insights/-1")
    fun tabProfile() = tab("me")
    fun tab(t: Tab) = when (t) {
        Tab.Home -> tabHome()
        Tab.Groups -> tabGroups()
        Tab.Insights -> tabInsights()
        Tab.Profile -> tabProfile()
    }
}

/** Which bottom-bar tab a destination belongs to, or null for full-screen pages without the bar. */
private fun tabOf(entry: NavBackStackEntry?): Tab? = when (entry?.destination?.route) {
    "home" -> Tab.Home
    "groups" -> Tab.Groups
    "me" -> Tab.Profile
    "insights/{gid}" -> if ((entry?.arguments?.getLong("gid") ?: -1L) == -1L) Tab.Insights else null
    else -> null
}

private fun isSharedGroupTransition(from: NavBackStackEntry, to: NavBackStackEntry): Boolean {
    val fromRoute = from.destination.route
    val toRoute = to.destination.route
    return (fromRoute in groupListRoutes && toRoute == "group/{id}") ||
        (toRoute in groupListRoutes && fromRoute == "group/{id}")
}

private val groupListRoutes = setOf("home", "groups")

// A push zooms (G6, the default screen transition): the new page grows from 85% while it
// fades in over the back half of 200ms; the page underneath grows to 115% and dims to 40%. A pop
// runs it backwards, with the fades starting after 50ms. Modal pages (add, edit, settle, remind,
// share, new group) rise 8% over 350ms instead, a "fade from bottom", with a
// shorter 150ms fade, and leave by sinking back down.
private const val PushScale = 0.85f
private const val UnderScale = 1.15f
private const val UnderAlpha = 0.4f
private const val RiseShift = 0.08f
private val Emph = app.splitr.ui.components.EaseEmphasized
private val StdIO = app.splitr.ui.components.EaseStandardIO
private val SoftDecel = app.splitr.ui.components.EaseDecel
private val SoftAccel = app.splitr.ui.components.EaseAccel

private val modalRoutes = setOf("add/{id}?title={title}&cat={cat}", "edit/{gid}/{eid}", "settle/{id}", "remind/{id}/{from}/{to}/{amount}", "share/{id}", "newgroup?kind={kind}")
private fun isModal(entry: NavBackStackEntry): Boolean = entry.destination.route in modalRoutes

private fun axisIn(forward: Boolean): EnterTransition =
    if (forward) scaleIn(tween(Dur.Lead, easing = Emph), initialScale = PushScale) + fadeIn(tween(Dur.Quick, delayMillis = Dur.Quick, easing = StdIO))
    else scaleIn(tween(Dur.Lead, easing = Emph), initialScale = UnderScale) + fadeIn(tween(Dur.Lead - Dur.Quick / 2, delayMillis = Dur.Quick / 2, easing = StdIO), initialAlpha = UnderAlpha)

private fun axisOut(forward: Boolean): ExitTransition =
    if (forward) scaleOut(tween(Dur.Lead, easing = Emph), targetScale = UnderScale) + fadeOut(tween(Dur.Lead, easing = StdIO), targetAlpha = UnderAlpha)
    else scaleOut(tween(Dur.Lead, easing = Emph), targetScale = PushScale) + fadeOut(tween(Dur.Quick, delayMillis = Dur.Quick / 2, easing = StdIO))

// The modal's fade is kept short (was 210ms): the page under it stays put, so a long fade let the
// two pages' text show through each other
private val riseIn: EnterTransition =
    slideInVertically(tween(Dur.Long, easing = StdIO)) { (it * RiseShift).toInt() } + fadeIn(tween(Dur.Short, easing = StdIO))
private val sinkOut: ExitTransition =
    slideOutVertically(tween(Dur.Medium, easing = StdIO)) { (it * RiseShift).toInt() } + fadeOut(tween(Dur.Short, easing = StdIO))
// The page underneath gives way to paper in the first 100ms, on a curve that drops fast, so the
// keypad's numbers never read over the expense list (F1). It used to hold for 150ms, then fade
private val holdOut: ExitTransition = fadeOut(tween(Dur.Quick, easing = SoftDecel))
// Coming back from a modal: the page is drawn under the one leaving (NavHost puts a pop's target a
// layer down), so it's simply there as the modal sinks away, not fading up through it
private val holdIn: EnterTransition = EnterTransition.None

// Fade through between bottom tabs: a quick crossfade, no movement
private val throughIn: EnterTransition = fadeIn(tween(Dur.Medium, delayMillis = Dur.Quick / 2, easing = SoftDecel))
private val throughOut: ExitTransition = fadeOut(tween(Dur.Quick, easing = SoftAccel))

// The card animates its own bounds over the page. The page only fades along this route: a fade
// through, held back like [throughIn] so the outgoing list is mostly gone before the page shows
// (from frame 0 the two pages ghosted over each other, both legible)
private val groupFadeIn: EnterTransition = fadeIn(tween(Dur.Long, delayMillis = Dur.Quick / 2, easing = SoftDecel))
// The list leaves faster than a tab change: 100ms on a curve that drops at once (the tab fade's
// accelerating curve kept it nearly opaque for its first frames, readable under the card) (F2)
private val groupFadeOut: ExitTransition = fadeOut(tween(Dur.Quick, easing = SoftDecel))

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.animation.ExperimentalSharedTransitionApi::class)
@Composable
fun SplitrNav(vm: AppViewModel = viewModel(), deepLink: String? = null, onDeepLinkHandled: () -> Unit = {}) {
    val nav = rememberNavController()
    val reduceMotion = app.splitr.ui.components.rememberReduceMotion()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val data by vm.data.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    // Every avatar of "you" follows the profile's (initials and colour, or pixel art)
    androidx.compose.runtime.SideEffect {
        app.splitr.ui.components.MyLook.name = profile.name
        app.splitr.ui.components.MyLook.colorIndex = profile.colorIndex
        app.splitr.ui.components.MyLook.seed = profile.avatarSeed
    }
    val undo by vm.undo.collectAsStateWithLifecycle()
    // Repeating expenses that came due while Splitr was away are added as it comes to the front (v1.31)
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        vm.runRecurring()
        onPauseOrDispose { }
    }
    val joinPreview by vm.joinPreview.collectAsStateWithLifecycle()
    val mergedJoinGroup by vm.mergedJoinGroup.collectAsStateWithLifecycle()

    var filePreview by remember { mutableStateOf<Repository.ImportPreview?>(null) }
    var deletionPreview by remember { mutableStateOf<Repository.ImportPreview?>(null) }
    var externalInvite by rememberSaveable { mutableStateOf<String?>(null) }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val text = runCatching { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } }.getOrNull()
            val preview = text?.let { vm.repo.previewImport(it) }
            when {
                preview == null -> Notices.error(str(R.string.this_isnt_a_splitr_group_file))
                preview.isDeletion -> deletionPreview = preview
                preview.alreadyHere -> vm.importGroup(preview, null) { id ->
                    Notices.success(str(R.string.merged_into_x, preview.groupName))
                    nav.navigate("group/${id}")
                }
                else -> filePreview = preview
            }
        }
    }
    val actions = remember(nav) {
        Actions(
            nav,
            importGroup = { openFile.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*")) },
            scanToJoin = { nav.navigate("scan") { launchSingleTop = true } },
        )
    }
    LaunchedEffect(mergedJoinGroup) {
        val id = mergedJoinGroup ?: return@LaunchedEffect
        vm.clearMergedJoinGroup()
        actions.home()
        actions.group(id)
    }

    // A group joined before the profile exists: open it once the profile is confirmed.
    var pendingGroup by rememberSaveable { mutableStateOf<Long?>(null) }
    // The centre "+" of the navigation bar opens "Add Expense To".
    var addChooser by rememberSaveable { mutableStateOf(false) }
    val backStack by nav.currentBackStackEntryAsState()
    val currentTab = tabOf(backStack)
    // A 1:1 space opened by Split 1:1 and left empty goes again once you leave its add page
    LaunchedEffect(backStack) { backStack?.let { vm.onPage(it.destination.route, it.arguments?.getLong("id")) } }

    // Decided once, so finishing onboarding doesn't rebuild the navigation graph.
    // New users start on the three intro slides (their last slide carries the old Welcome actions).
    val start = rememberSaveable { if (profile.onboarded) "home" else "intro" }
    val idArg = listOf(navArgument("id") { type = NavType.LongType })

    // Notifications open a screen directly, once data has loaded
    val ready = data != null && profile.onboarded
    LaunchedEffect(deepLink, ready, data != null) {
        val link = deepLink ?: return@LaunchedEffect
        // Opening a link from another app only offers to join.
        if (link.startsWith("invite/")) {
            if (data == null) return@LaunchedEffect
            val code = link.substringAfter('/')
            if (code.isBlank()) Notices.error(str(R.string.invite_link_not_valid)) else externalInvite = code
            onDeepLinkHandled()
            return@LaunchedEffect
        }
        if (!ready) return@LaunchedEffect
        // A nightly backup that didn't run: straight to the fix
        if (link == "backup") {
            nav.navigate("backup") { launchSingleTop = true }
            onDeepLinkHandled()
            return@LaunchedEffect
        }
        // Launcher shortcuts
        if (link.startsWith("shortcut/")) {
            val dd = data ?: return@LaunchedEffect
            when (link.substringAfter('/')) {
                "add" -> addChooser = true
                "scan" -> nav.navigate("scan") { launchSingleTop = true }
                "settle" -> {
                    // The group where the most is waiting on you, or owed to you
                    val target = (dd.listedGroups + dd.friends).filter { !dd.isSettled(it.id) }.maxByOrNull { kotlin.math.abs(dd.myNet(it.id)) }
                    if (target == null) Notices.success(str(R.string.all_settled_up)) else nav.navigate("settle/${target.id}") { launchSingleTop = true }
                }
            }
            onDeepLinkHandled()
            return@LaunchedEffect
        }
        val groupId = link.substringAfter("/", "").toLongOrNull()
        when {
            groupId == null -> {}
            data?.group(groupId) == null -> Notices.error(str(R.string.that_group_is_no_longer_on))
            link.startsWith("settle/") || link.startsWith("group/") -> nav.navigate(link) { launchSingleTop = true }
        }
        onDeepLinkHandled()
    }

    // A restored destination may reference a group or expense before Room has emitted its first snapshot.
    val d = data
    if (d == null) {
        Box(Modifier.fillMaxSize().background(C.Porcelain))
        return
    }
    ReportDrawn()

    // The bottom bar floats over the pages (slightly see-through), so tabs scroll softly under it;
    // each tab adds LocalNavBarSpace at the end of its content to clear it.
    // Tablets and unfolded foldables get a side rail instead (pages then leave its width on the left)
    val rail = app.splitr.ui.theme.ScreenState.expanded && currentTab != null
    // Screens laid out in two panes on wide screens get the full width
    val route = backStack?.destination?.route.orEmpty()
    val twoPane = app.splitr.ui.theme.ScreenState.expanded &&
        (currentTab == Tab.Groups || route.startsWith("insights/") || route.startsWith("settle/"))
    val barSpace = if (currentTab != null && !rail) 84.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() else 0.dp
    Box(Modifier.fillMaxSize().background(C.Porcelain)) {
        Box(
            Modifier.fillMaxSize()
                .padding(start = if (rail) app.splitr.ui.components.RailWidth else 0.dp)
                .then(if (currentTab != null && !rail) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier),
        ) {
          // Group cards grow into the group's header when opened (shared bounds across pages)
          androidx.compose.animation.SharedTransitionLayout(
              Modifier.fillMaxHeight().widthIn(max = if (twoPane) 1280.dp else app.splitr.ui.theme.MaxContentWidth).fillMaxWidth().align(Alignment.TopCenter),
          ) {
          CompositionLocalProvider(LocalSharedScope provides this, LocalNavBarSpace provides barSpace) {
            NavHost(
                navController = nav,
                startDestination = start,
                // Capped at 600dp and centred: on tablets and in landscape, cards don't stretch edge to edge
                modifier = Modifier.fillMaxSize().background(C.Porcelain),
                enterTransition = {
                    when {
                        reduceMotion -> EnterTransition.None
                        isSharedGroupTransition(initialState, targetState) -> groupFadeIn
                        tabOf(initialState) != null && tabOf(targetState) != null -> throughIn
                        isModal(targetState) -> riseIn
                        else -> axisIn(forward = true)
                    }
                },
                exitTransition = {
                    when {
                        reduceMotion -> ExitTransition.None
                        isSharedGroupTransition(initialState, targetState) -> groupFadeOut
                        tabOf(initialState) != null && tabOf(targetState) != null -> throughOut
                        isModal(targetState) -> holdOut
                        else -> axisOut(forward = true)
                    }
                },
                popEnterTransition = {
                    when {
                        reduceMotion -> EnterTransition.None
                        isSharedGroupTransition(initialState, targetState) -> groupFadeIn
                        tabOf(initialState) != null && tabOf(targetState) != null -> throughIn
                        isModal(initialState) -> holdIn
                        else -> axisIn(forward = false)
                    }
                },
                popExitTransition = {
                    when {
                        reduceMotion -> ExitTransition.None
                        isSharedGroupTransition(initialState, targetState) -> groupFadeOut
                        tabOf(initialState) != null && tabOf(targetState) != null -> throughOut
                        isModal(initialState) -> sinkOut
                        else -> axisOut(forward = false)
                    }
                },
            ) {
                composable("intro") {
                    IntroScreen(onStart = actions::profileSetup, onJoin = actions.scanToJoin, onJoinFile = actions::groupFileInfo, onRestore = actions::restoreInfo)
                }
                composable("groupfile") { GroupFileScreen(actions) }
                composable("restore") { BackupScreen(vm, actions, restoreOnly = true) }
                composable("profile/{mode}") {
                    ProfileScreen(
                        profile = profile, setup = true, asTab = false, onBack = actions::back,
                        onTheme = { vm.saveProfile(vm.profile.value.copy(theme = it)) },
                        onBackup = actions::restoreInfo, onInvite = { Sharing.shareApp(context, profile.name) },
                        onDisplaySize = { vm.saveProfile(vm.profile.value.copy(scale = it)) },
                    ) { p ->
                        vm.saveProfile(p.copy(onboarded = true))
                        actions.home()
                        pendingGroup?.let { actions.group(it) }
                        pendingGroup = null
                    }
                }
                composable("me") {
                    var pickingSync by rememberSaveable { mutableStateOf(false) }
                    // Groups synced with another phone, from the log (synced or joined)
                    val log by remember { vm.activity(-1L) }.collectAsStateWithLifecycle(emptyList())
                    val sharedGroups = remember(log, d) {
                        log.filter { it.kind == "synced" || it.kind == "joined" }.map { it.groupId }.distinct()
                            .filter { id -> d.listedGroups.any { it.id == id } || d.friends.any { it.id == id } }
                    }
                    ProfileScreen(
                        profile = profile, setup = false, asTab = true, onBack = actions::tabHome,
                        onTheme = { vm.saveProfile(vm.profile.value.copy(theme = it)) },
                        onBackup = actions::backup, onInvite = { Sharing.shareApp(context, profile.name) },
                        onDisplaySize = { vm.saveProfile(vm.profile.value.copy(scale = it)) },
                        onPrivacy = { lock, noShots -> vm.saveProfile(vm.profile.value.copy(lock = lock, noShots = noShots)) },
                        onRepeatAlerts = { vm.saveProfile(vm.profile.value.copy(repeatAlerts = it)) },
                        hasSample = d.groups.any { it.isSample },
                        onSampleData = { add -> if (add) vm.loadSampleData() else vm.removeSampleData() },
                        onAbout = actions::about,
                        sharedGroups = sharedGroups.size,
                        // One group: straight to its Sync. More: a sheet to pick which (it used to drop you on Groups)
                        onSync = {
                            val all = d.listedGroups + d.friends
                            when {
                                all.size == 1 -> actions.sync(all.first().id)
                                all.isEmpty() -> actions.tabGroups()
                                else -> pickingSync = true
                            }
                        },
                        // The hero's stats card: your spaces, what you've settled with people, and since when
                        stats = remember(d) {
                            app.splitr.ui.screens.ProfileStats(
                                groups = d.listedGroups.size,
                                friends = d.friends.size,
                                settled = d.settlements.filter { st -> d.member(st.fromMember)?.isMe == true || d.member(st.toMember)?.isMe == true }.sumOf { it.amount },
                                since = d.groups.filter { it.kind != app.splitr.data.GroupKind.PERSONAL }.minOfOrNull { it.createdAt },
                            )
                        },
                    ) { p ->
                        vm.saveProfile(p.copy(onboarded = true))
                        Notices.success(str(R.string.profile_saved))
                    }
                    if (pickingSync) SplitrSheet(
                        onDismiss = { pickingSync = false },
                        title = str(R.string.sync_which_group), subtitle = str(R.string.sync_which_group_note), icon = Ic.SyncPhones,
                    ) {
                        // Groups already shared with another phone first
                        val spaces = (d.listedGroups + d.friends).sortedByDescending { it.id in sharedGroups }
                        ListPanel(spaces, inset = 70.dp) { g, _ ->
                            SheetOption(
                                title = d.titleOf(g),
                                subtitle = if (g.id in sharedGroups) str(R.string.synced_before) else pluralStr(R.plurals.n_people, d.membersOf(g.id).size),
                                leading = { app.splitr.ui.screens.GroupTile(d, g, 40) }, inPanel = true,
                            ) { pickingSync = false; actions.sync(g.id) }
                        }
                    }
                }
                composable("home") {
                  CompositionLocalProvider(LocalPageScope provides this) {
                    HomeScreen(
                        d, profile, actions,
                        onFriendSplit = { name -> vm.openDirect(name) { id -> actions.addExpense(id) } },
                        onJustMe = { vm.openPersonal { id -> actions.addExpense(id) } },
                        onPersonal = { vm.openPersonal { id -> actions.group(id) } },
                        onSample = vm::loadSampleData,
                        onScan = { nav.navigate("scan") { launchSingleTop = true } },
                    )
                  }
                }
                composable("groups") {
                  CompositionLocalProvider(LocalPageScope provides this) {
                    if (app.splitr.ui.theme.ScreenState.expanded) {
                        // Tablets and unfolded foldables: the list on the left, the open group on the right
                        var paneGroup by rememberSaveable { mutableStateOf<Long?>(null) }
                        val shown = paneGroup?.takeIf { d.group(it) != null } ?: (d.listedGroups.firstOrNull() ?: d.friends.firstOrNull())?.id
                        // No card-to-header growth here: both are on screen at once
                        CompositionLocalProvider(app.splitr.ui.components.LocalSharedScope provides null) {
                        androidx.compose.foundation.layout.Row(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(0.42f).fillMaxHeight()) {
                                GroupsScreen(
                                    d, actions,
                                    onFriendSplit = { name -> vm.openDirect(name) { id -> paneGroup = id; actions.addExpense(id) } },
                                    onJustMe = { vm.openPersonal { id -> paneGroup = id } },
                                    onUnhide = { id -> vm.setHidden(id, false) },
                                    onOpenGroup = { id -> paneGroup = id }, selectedGroup = shown,
                                )
                            }
                            Box(Modifier.width(1.dp).fillMaxHeight().background(C.Line2))
                            Box(Modifier.weight(0.58f).fillMaxHeight()) {
                                if (shown != null) androidx.compose.animation.Crossfade(shown, animationSpec = tween(Dur.Medium), label = "pane") { id ->
                                    GroupScreen(d, id, actions, vm, profile, onClose = { paneGroup = null })
                                } else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(str(R.string.pick_a_group_to_see_it_here), style = T.meta)
                                }
                            }
                        }
                        }
                    } else GroupsScreen(
                        d, actions,
                        onFriendSplit = { name -> vm.openDirect(name) { id -> actions.addExpense(id) } },
                        onJustMe = { vm.openPersonal { id -> actions.group(id) } },
                        onUnhide = { id -> vm.setHidden(id, false) },
                    )
                  }
                }
                composable(
                    "newgroup?kind={kind}",
                    arguments = listOf(androidx.navigation.navArgument("kind") { type = androidx.navigation.NavType.StringType; nullable = true; defaultValue = null }),
                ) { entry ->
                    NewGroupScreen(onBack = actions::back, initialKind = entry.arguments?.getString("kind")) { name, icon, others, tripStart, tripEnd ->
                        vm.createGroup(name, icon, others, tripStart, tripEnd) { id -> actions.back(); actions.group(id) }
                    }
                }
                composable("group/{id}", arguments = idArg) { entry ->
                    CompositionLocalProvider(LocalPageScope provides this) {
                        GroupScreen(d, entry.arguments?.getLong("id") ?: 0L, actions, vm, profile)
                    }
                }
                composable("members/{id}", arguments = idArg) { entry ->
                    MembersScreen(d, entry.arguments?.getLong("id") ?: 0L, vm, actions)
                }
                composable(
                    "add/{id}?title={title}&cat={cat}",
                    arguments = idArg + listOf(
                        navArgument("title") { type = NavType.StringType; defaultValue = "" },
                        navArgument("cat") { type = NavType.StringType; defaultValue = "" },
                    ),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    AddExpenseScreen(
                        d, id, editing = null, onClose = actions::back, onDelete = {},
                        prefillTitle = entry.arguments?.getString("title").orEmpty(),
                        prefillCategory = entry.arguments?.getString("cat").orEmpty(),
                        onSave = { expense, shares ->
                            if (expense.currency != "INR") vm.rememberRate(id, expense.currency, expense.rate)
                            vm.addExpense(expense, shares) { actions.back() }
                        },
                        onSaveDefault = { vm.setDefaultSplit(id, it) },
                        onSaveRepeating = { expense, shares, spec ->
                            if (expense.currency != "INR") vm.rememberRate(id, expense.currency, expense.rate)
                            vm.addRepeating(expense, shares, spec) { actions.back() }
                        },
                    )
                }
                // Edit a repeating expense's rule (v1.31): the Add expense form, for the times to come
                composable(
                    "repeat/{gid}/{rid}",
                    arguments = listOf(navArgument("gid") { type = NavType.LongType }, navArgument("rid") { type = NavType.LongType }),
                ) { entry ->
                    val gid = entry.arguments?.getLong("gid") ?: 0L
                    val rid = entry.arguments?.getLong("rid") ?: 0L
                    val live = d.recurringAll.firstOrNull { it.id == rid && !it.deleted }
                    var kept by remember(rid) { mutableStateOf(live) }
                    if (live != null) kept = live
                    val rule = kept
                    val members = d.membersOf(gid)
                    if (rule == null || members.isEmpty()) {
                        LaunchedEffect(rid) { actions.back() }
                        return@composable
                    }
                    val byUuid = members.associateBy { it.uuid }
                    val shares = remember(rule.id) {
                        runCatching { org.json.JSONObject(rule.shares) }.getOrNull()?.let { o ->
                            o.keys().asSequence().mapNotNull { u -> byUuid[u]?.let { it.id to o.optLong(u) } }.toList()
                        }.orEmpty()
                    }
                    val expense = remember(rule.id) {
                        app.splitr.data.ExpenseEntity(
                            id = -rule.id, groupId = gid, title = rule.title, amount = rule.amount,
                            paidBy = byUuid[rule.paidBy]?.id ?: d.me(gid)?.id ?: members.first().id,
                            category = rule.category, splitMode = rule.splitMode, createdAt = rule.nextAt, currency = rule.currency,
                            origAmount = rule.origAmount, rate = rule.rate, splitMeta = rule.splitMeta, note = rule.note, place = rule.place,
                        )
                    }
                    AddExpenseScreen(
                        d, gid, editing = expense, onClose = actions::back,
                        onDelete = { vm.stopRepeating(rule.id); actions.back() },
                        // Set to Never: it stops repeating
                        onSave = { _, _ -> vm.stopRepeating(rule.id); actions.back() },
                        onSaveRepeating = { e, s, spec -> vm.updateRepeating(rule.id, e, s, spec) { actions.back() } },
                        ruleSpec = app.splitr.data.RepeatSpec.of(rule), ruleShares = shares,
                    )
                }
                composable(
                    "edit/{gid}/{eid}",
                    arguments = listOf(navArgument("gid") { type = NavType.LongType }, navArgument("eid") { type = NavType.LongType }),
                ) { entry ->
                    val gid = entry.arguments?.getLong("gid") ?: 0L
                    val eid = entry.arguments?.getLong("eid") ?: 0L
                    // Keep the expense being edited even after it's deleted (here or by a sync), so the
                    // screen doesn't turn into "Add expense" while it closes, and a save can't create
                    // a new expense in its place
                    val live = d.expenses.firstOrNull { it.id == eid }
                    var kept by remember(eid) { mutableStateOf(live) }
                    if (live != null) kept = live
                    val original = kept
                    if (original == null) {
                        LaunchedEffect(eid) { actions.back() }
                        return@composable
                    }
                    AddExpenseScreen(
                        d, gid, editing = original, onClose = actions::back,
                        onDelete = { original?.let { vm.deleteExpense(it) }; actions.back() },
                        onSave = { expense, shares ->
                            if (expense.currency != "INR") vm.rememberRate(gid, expense.currency, expense.rate)
                            vm.updateExpense(expense, shares) { actions.back() }
                        },
                        onSaveDefault = { vm.setDefaultSplit(gid, it) },
                    )
                }
                composable("wrap/{id}", arguments = idArg) { entry ->
                    TripWrapUp(d, entry.arguments?.getLong("id") ?: 0L, onDismiss = actions::back, onSettle = { actions.settle(entry.arguments?.getLong("id") ?: 0L) })
                }
                composable("settle/{id}", arguments = idArg) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    SettleUpScreen(
                        d, profile, id, actions,
                        onRecord = { t, method -> vm.recordPayment(id, t.from, t.to, t.amount, method) },
                        onDeleteSettlement = { s -> vm.deleteSettlement(s) },
                        onSaveUpi = { memberId, upi -> vm.setMemberUpi(memberId, upi) },
                    )
                }
                composable(
                    "remind/{id}/{from}/{to}/{amount}",
                    arguments = listOf(
                        navArgument("id") { type = NavType.LongType },
                        navArgument("from") { type = NavType.LongType },
                        navArgument("to") { type = NavType.LongType },
                        navArgument("amount") { type = NavType.LongType },
                    ),
                ) { entry ->
                    val a = entry.arguments
                    val gid = a?.getLong("id") ?: 0L
                    val from = a?.getLong("from") ?: 0L
                    val to = a?.getLong("to") ?: 0L
                    RemindScreen(d, profile, gid, from, to, a?.getLong("amount") ?: 0L, onClose = actions::back,
                        onRemindLater = { vm.scheduleReminder(gid, from, to) })
                }
                composable("insights/{gid}", arguments = listOf(navArgument("gid") { type = NavType.LongType })) { entry ->
                    InsightsScreen(d, entry.arguments?.getLong("gid") ?: -1L, actions, onJustMe = { vm.openPersonal { id -> actions.group(id) } })
                }
                composable("share/{id}", arguments = idArg) { entry ->
                    ShareReportScreen(d, entry.arguments?.getLong("id") ?: 0L, onClose = actions::back)
                }
                composable("sync/{id}", arguments = idArg) { entry -> SyncScreen(d, entry.arguments?.getLong("id") ?: 0L, vm, actions) }
                composable("history/{id}", arguments = idArg) { entry -> HistoryScreen(d, entry.arguments?.getLong("id") ?: 0L, vm, actions) }
                composable("search/{id}", arguments = idArg) { entry -> SearchScreen(d, entry.arguments?.getLong("id") ?: -1L, actions) }
                composable("join/{code}") { entry -> JoinScreen(entry.arguments?.getString("code").orEmpty(), vm, actions) }
                composable("backup") { BackupScreen(vm, actions) }
                composable("about") { AboutScreen(onClose = actions::back) }
                composable(
                    "scan",
                    enterTransition = { fadeIn(tween(Dur.Medium)) + scaleIn(tween(Dur.Medium), initialScale = 1.04f) },
                    exitTransition = { fadeOut(tween(Dur.Short)) },
                    popExitTransition = { fadeOut(tween(Dur.Short)) + scaleOut(tween(Dur.Medium), targetScale = 1.04f) },
                ) { ScanScreen(onClose = actions::back, onCode = actions::joinFromScan, onFile = actions::groupFileInfo) }
            }
          }
          }

            // Undo bar: floats above everything for a few seconds after an edit or delete
            androidx.compose.animation.AnimatedVisibility(
                visible = undo != null,
                enter = slideInVertically(tween(Dur.Long, easing = SoftDecel)) { it / 2 } + fadeIn(tween(Dur.Medium, easing = SoftDecel)),
                exit = slideOutVertically(tween(Dur.Medium, easing = SoftAccel)) { it / 2 } + fadeOut(tween(Dur.Medium, easing = SoftAccel)),
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = if (currentTab != null) barSpace + 12.dp else 92.dp),
            ) {
                val bar = undo
                // A brass line runs down over the 6 seconds the undo stays available
                val left = remember { androidx.compose.animation.core.Animatable(1f) }
                LaunchedEffect(bar?.id) {
                    if (bar == null) return@LaunchedEffect
                    left.snapTo(1f)
                    left.animateTo(0f, tween(Dur.UndoCountdown, easing = androidx.compose.animation.core.LinearEasing))
                }
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(C.HeroGradient).border(1.dp, C.HeroBorder, RoundedCornerShape(Radius.lg))) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(C.InkGlass), contentAlignment = Alignment.Center) {
                            Icon(if (bar?.repeat == true) Ic.Replay else Ic.Check, null, tint = C.BrassOnInk, modifier = Modifier.size(15.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(bar?.message.orEmpty(), style = T.label.copy(color = C.OnInk), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Box(
                            // 40dp tall in a 48dp touch target: Undo is the only way back after a delete
                            Modifier.minimumInteractiveComponentSize().height(40.dp).clip(RoundedCornerShape(Radius.sm)).background(C.BrassOnInk)
                                .clickable(role = Role.Button, onClickLabel = str(R.string.undo), onClick = vm::performUndo).padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(stringResource(R.string.undo), style = T.label.copy(color = C.OnBrass)) }
                        Spacer(Modifier.width(Space.xxs))
                        Box(Modifier.minimumInteractiveComponentSize().size(40.dp).clip(RoundedCornerShape(Radius.sm)).clickable(role = Role.Button, onClickLabel = str(R.string.dismiss)) { vm.dismissUndo() }, contentAlignment = Alignment.Center) {
                            Icon(Ic.Close, str(R.string.dismiss), tint = C.OnInkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                    Box(
                        Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp).fillMaxWidth(left.value).height(2.dp)
                            .clip(RoundedCornerShape(1.dp)).background(C.BrassOnInk.copy(alpha = 0.7f)),
                    )
                }
            }
        }

        // Tabs scroll under the status bar: a paper strip behind the clock keeps text from showing through (v1.28)
        // Not while an edge-to-edge hero is under the clock: the hero itself shows there (v1.29.2)
        // with a short fade under it, so scrolled cards soften into it instead of being sliced (Insights draws its own)
        if (currentTab != null && app.splitr.ui.components.StatusTone.forest == 0) Column(Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(C.Porcelain))
            if (currentTab != Tab.Insights) Box(
                Modifier.fillMaxWidth().height(12.dp)
                    .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(C.Porcelain, C.Porcelain.copy(alpha = 0f)))),
            )
        }
        // The navigation bar sits outside the page container, so it never moves while pages change.
        androidx.compose.animation.AnimatedVisibility(
            visible = currentTab != null && !rail,
            modifier = Modifier.align(Alignment.BottomCenter),
            // Slides away under the screen edge, quickly: it floats above the pages, so a slow exit
            // left the tabs drawn over the incoming screen (Add expense's keypad)
            enter = slideInVertically(tween(Dur.Long, easing = SoftDecel)) { it } + fadeIn(tween(Dur.Medium, easing = SoftDecel)),
            exit = slideOutVertically(tween(Dur.Short, easing = SoftAccel)) { it } + fadeOut(tween(Dur.Quick, easing = SoftAccel)),
        ) {
            SplitrNavBar(selected = currentTab, onSelect = actions::tab, onAdd = { addChooser = true })
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = rail,
            modifier = Modifier.align(Alignment.CenterStart),
            enter = fadeIn(tween(Dur.Medium, easing = SoftDecel)),
            exit = fadeOut(tween(Dur.Short, easing = SoftAccel)),
        ) {
            app.splitr.ui.components.SplitrNavRail(selected = currentTab, onSelect = actions::tab, onAdd = { addChooser = true })
        }
    }

    if (addChooser) {
        AddExpenseChooser(
            d, actions,
            onFriendSplit = { name -> vm.openDirect(name) { id -> actions.addExpense(id) } },
            onJustMe = { vm.openPersonal { id -> actions.addExpense(id) } },
            onDismiss = { addChooser = false },
        )
    }

    // First launch of the session: a calm branded screen while the database loads, instead of a
    // flash of empty states ("No groups yet") before the real data arrives
    androidx.compose.animation.AnimatedVisibility(data == null, enter = fadeIn(tween(0)), exit = fadeOut(tween(Dur.Medium))) {
        val breathe by rememberLoop(1600, "loadingBreathe")
        Box(Modifier.fillMaxSize().background(C.Porcelain), contentAlignment = Alignment.Center) {
            ArrowSLogo(
                Modifier.size(72.dp).graphicsLayer {
                    val s = 0.96f + 0.04f * kotlin.math.sin(breathe * 2 * kotlin.math.PI).toFloat()
                    scaleX = s; scaleY = s
                },
            )
        }
    }

    externalInvite?.let { code ->
        SplitrDialog(
            onDismiss = { externalInvite = null },
            title = str(R.string.join_a_group_q),
            message = str(R.string.confirm_external_invite),
            icon = Ic.QrIcon,
            confirm = str(R.string.continue_label),
            onConfirm = {
                externalInvite = null
                actions.join(code)
            },
        )
    }

    // A friend deleted a group and sent the notice: ask before removing it here
    deletionPreview?.let { p ->
        SplitrDialog(
            onDismiss = { deletionPreview = null },
            title = str(R.string.remove_x, p.groupName),
            message = str(R.string.x_deleted_this_group_remove_it, p.deletedBy.ifBlank { str(R.string.vm_a_friend) }),
            icon = Ic.Trash, tone = DialogTone.Danger,
            confirm = str(R.string.remove), dismiss = str(R.string.keep_it),
            onConfirm = {
                deletionPreview = null
                vm.applyDeletion(p) { found ->
                    if (found) Notices.success(str(R.string.x_removed, p.groupName)) else Notices.error(str(R.string.that_group_isnt_on_this_phone))
                    if (found) actions.home()
                }
            },
        )
    }

    // "Which one are you?" for a group file, or a group received by scanning a QR code
    val preview = filePreview ?: joinPreview
    preview?.let { p ->
        ChooseYourselfDialog(
            preview = p,
            onDismiss = { filePreview = null; vm.clearJoinPreview() },
            onChoose = { meUuid ->
                filePreview = null
                vm.clearJoinPreview()
                if (!profile.onboarded) {
                    val myName = p.memberNames.firstOrNull { it.first == meUuid }?.second.orEmpty().trim()
                    vm.saveProfile(profile.copy(name = myName, first = myName.substringBefore(" "), last = myName.substringAfter(" ", "")))
                    vm.importGroup(p, meUuid) { id -> pendingGroup = id; actions.profileSetup() }
                } else {
                    vm.importGroup(p, meUuid) { id -> actions.home(); actions.group(id) }
                }
            },
        )
    }
}

@Composable
private fun ChooseYourselfDialog(preview: Repository.ImportPreview, onDismiss: () -> Unit, onChoose: (String) -> Unit) {
    SplitrSheet(
        onDismiss = onDismiss,
        title = str(R.string.join_x, preview.groupName),
        subtitle = str(R.string.which_one_is_you_this_links),
        icon = Ic.UsersPlus,
    ) {
        // Faces as the group shows them once joined: their own colour, initials from the short name
        val faces = remember(preview) {
            val list = preview.json.getJSONArray("members")
            val colors = (0 until list.length()).map { list.getJSONObject(it) }.associate { it.optString("uuid") to it.optInt("color", 0) }
            val people = preview.memberNames.mapIndexed { i, (uuid, name) -> app.splitr.data.MemberEntity(id = i + 1L, groupId = 0, name = name, colorIndex = colors[uuid] ?: i, isMe = false) }
            val short = app.splitr.data.shortNames(people)
            people.associate { preview.memberNames[(it.id - 1).toInt()].first to ((short[it.id] ?: it.name) to it.colorIndex) }
        }
        ListPanel(preview.memberNames, inset = 70.dp) { (uuid, name), i ->
            SheetOption(
                title = name,
                leading = { faces[uuid].let { f -> Avatar(f?.first ?: name, f?.second ?: i, size = 40.dp) } },
                inPanel = true,
            ) { onChoose(uuid) }
        }
        Text(
            stringResource(R.string.not_on_the_list_ask_your),
            style = T.meta, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 8.dp, end = 8.dp),
        )
    }
}

@Composable
fun LockedScreen(onUnlock: () -> Unit, authenticationUnavailable: Boolean = false) {
    // The Profile footer's seal around the logo, the button at the thumb (v1.30, canvas board 24)
    Column(
        Modifier.fillMaxSize().background(C.Porcelain).systemBarsPadding().padding(horizontal = Gutter, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            app.splitr.ui.components.SealRosette(148.dp) { ArrowSLogo(Modifier.size(72.dp)) }
            Text(
                stringResource(R.string.splitr_is_locked), style = T.title, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 24.dp).semantics { heading() },
            )
            Text(
                stringResource(if (authenticationUnavailable) R.string.app_lock_needs_screen_lock else R.string.unlock_with_your_fingerprint_or_screen),
                style = T.body.copy(color = C.Muted), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp),
            )
        }
        app.splitr.ui.components.StarRule()
        Text(
            stringResource(R.string.lock_small_print), style = T.small.copy(color = C.Muted), textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
        )
        PrimaryButton(stringResource(R.string.unlock_splitr), onUnlock, Modifier.fillMaxWidth(), icon = Ic.Fingerprint)
    }
}

@SplitrPreviews
@Composable
private fun LockedPreview() = app.splitr.ui.theme.SplitrTheme { LockedScreen(onUnlock = {}) }
