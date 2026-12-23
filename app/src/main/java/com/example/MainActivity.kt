package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ChamakTab
import com.example.ui.ChamakViewModel
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateVideoScreen
import com.example.ui.screens.EditProfileSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ChamakTheme
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SaffronCoral
import com.example.ui.theme.SaffronCoralContainer
import com.example.ui.theme.WarmWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ChamakTheme {
                ChamakApp()
            }
        }
    }
}

@Composable
fun ChamakApp(
    viewModel: ChamakViewModel = viewModel()
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val activeChatThreadId by viewModel.activeChatThreadId.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val myReels by viewModel.myReels.collectAsStateWithLifecycle()
    val threads by viewModel.threads.collectAsStateWithLifecycle()
    val unreadCount by viewModel.totalUnreadMessages.collectAsStateWithLifecycle()
    val milestones by viewModel.milestones.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val isPublishing by viewModel.isPublishing.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var onboardingDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back from secondary tabs returns to Reels
    BackHandler(enabled = activeTab != ChamakTab.REELS && activeChatThreadId == null) {
        viewModel.selectTab(ChamakTab.REELS)
    }

    val navItems = listOf(
        NavSpec(ChamakTab.REELS, "Reels", Icons.Filled.PlayArrow, Icons.Outlined.PlayArrow, "nav_reels"),
        NavSpec(ChamakTab.CHAT, "Chat", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
        NavSpec(ChamakTab.CREATE, "Create", Icons.Filled.Add, Icons.Filled.Add, "nav_create"),
        NavSpec(ChamakTab.WALLET, "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
        NavSpec(ChamakTab.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = CharcoalSurface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    navItems.forEach { item ->
                        val selected = activeTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                NavTabIcon(
                                    item = item,
                                    selected = selected,
                                    unreadCount = unreadCount
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = WarmWhite,
                                selectedTextColor = SaffronCoral,
                                indicatorColor = SaffronCoralContainer,
                                unselectedIconColor = MutedSlate,
                                unselectedTextColor = MutedSlate
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { ChamakSnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        ChamakTabContent(
                            activeTab = activeTab,
                            viewModel = viewModel,
                            profile = profile,
                            reels = reels,
                            myReels = myReels,
                            threads = threads,
                            activeChatThreadId = activeChatThreadId,
                            milestones = milestones,
                            transactions = transactions,
                            isPublishing = isPublishing
                        )
                    }
                }
            }
        } else {
            val showBottomBar = activeChatThreadId == null
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { ChamakSnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar(
                            containerColor = CharcoalSurface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = activeTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        NavTabIcon(
                                            item = item,
                                            selected = selected,
                                            unreadCount = unreadCount
                                        )
                                    },
                                    label = {
                                        if (item.tab != ChamakTab.CREATE) {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    },
                                    alwaysShowLabel = item.tab != ChamakTab.CREATE,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = WarmWhite,
                                        selectedTextColor = SaffronCoral,
                                        indicatorColor = if (item.tab == ChamakTab.CREATE) androidx.compose.ui.graphics.Color.Transparent else SaffronCoralContainer,
                                        unselectedIconColor = MutedSlate,
                                        unselectedTextColor = MutedSlate
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ChamakTabContent(
                        activeTab = activeTab,
                        viewModel = viewModel,
                        profile = profile,
                        reels = reels,
                        myReels = myReels,
                        threads = threads,
                        activeChatThreadId = activeChatThreadId,
                        milestones = milestones,
                        transactions = transactions,
                        isPublishing = isPublishing
                    )
                }
            }
        }
    }

    // Gentle onboarding profile setup sheet on very first launch
    val currentProfile = profile
    if (currentProfile != null && !currentProfile.isOnboarded && !onboardingDismissed) {
        EditProfileSheet(
            initialProfile = currentProfile,
            isOnboarding = true,
            onDismiss = { onboardingDismissed = true },
            onSave = { name, handle, bio, city, category, pickedUri, presetIdx ->
                viewModel.saveProfile(
                    displayName = name,
                    handle = handle,
                    bio = bio,
                    city = city,
                    category = category,
                    pickedAvatarUri = pickedUri,
                    avatarPresetIndex = presetIdx
                )
                onboardingDismissed = true
            }
        )
    }
}

private data class NavSpec(
    val tab: ChamakTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)

@Composable
private fun NavTabIcon(
    item: NavSpec,
    selected: Boolean,
    unreadCount: Int
) {
    when {
        item.tab == ChamakTab.CREATE -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SaffronCoral,
                modifier = Modifier.size(width = 48.dp, height = 34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Create video",
                        tint = WarmWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        item.tab == ChamakTab.CHAT && unreadCount > 0 -> {
            BadgedBox(
                badge = {
                    Badge(containerColor = SaffronCoral, contentColor = WarmWhite) {
                        Text(unreadCount.coerceAtMost(9).toString())
                    }
                }
            ) {
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label
                )
            }
        }
        else -> {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label
            )
        }
    }
}

@Composable
private fun ChamakTabContent(
    activeTab: ChamakTab,
    viewModel: ChamakViewModel,
    profile: com.example.data.UserProfile?,
    reels: List<com.example.data.VideoReel>,
    myReels: List<com.example.data.VideoReel>,
    threads: List<com.example.data.FriendThread>,
    activeChatThreadId: Long?,
    milestones: List<com.example.ui.CreatorMilestone>,
    transactions: List<com.example.data.WalletTransaction>,
    isPublishing: Boolean
) {
    when (activeTab) {
        ChamakTab.REELS -> ReelsScreen(
            viewModel = viewModel,
            profile = profile,
            reels = reels,
            threads = threads,
            onOpenWallet = { viewModel.selectTab(ChamakTab.WALLET) },
            onOpenCreate = { viewModel.selectTab(ChamakTab.CREATE) }
        )
        ChamakTab.CHAT -> ChatScreen(
            viewModel = viewModel,
            profile = profile,
            threads = threads,
            activeThreadId = activeChatThreadId
        )
        ChamakTab.CREATE -> CreateVideoScreen(
            viewModel = viewModel,
            isPublishing = isPublishing
        )
        ChamakTab.WALLET -> WalletScreen(
            viewModel = viewModel,
            profile = profile,
            milestones = milestones,
            transactions = transactions
        )
        ChamakTab.PROFILE -> ProfileScreen(
            viewModel = viewModel,
            profile = profile,
            myReels = myReels,
            allReels = reels,
            onOpenCreate = { viewModel.selectTab(ChamakTab.CREATE) },
            onOpenWallet = { viewModel.selectTab(ChamakTab.WALLET) }
        )
    }
}

@Composable
private fun ChamakSnackbarHost(snackbarHostState: SnackbarHostState) {
    SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = CharcoalSurface,
            contentColor = WarmWhite,
            shape = RoundedCornerShape(14.dp)
        )
    }
}
