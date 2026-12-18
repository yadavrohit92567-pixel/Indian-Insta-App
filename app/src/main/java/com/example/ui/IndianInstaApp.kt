package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronOrange
import com.example.viewmodel.IndianInstaViewModel

const val ROUTE_HOME = "home"
const val ROUTE_CREATE = "create"
const val ROUTE_PROFILE = "profile"

private data class MainTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val MainTabs =
  listOf(
    MainTab(
      route = ROUTE_HOME,
      labelRes = R.string.nav_home,
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_home_item",
    ),
    MainTab(
      route = ROUTE_CREATE,
      labelRes = R.string.nav_create,
      selectedIcon = Icons.Rounded.AddBox,
      unselectedIcon = Icons.Outlined.AddBox,
      testTag = "nav_create_item",
    ),
    MainTab(
      route = ROUTE_PROFILE,
      labelRes = R.string.nav_profile,
      selectedIcon = Icons.Rounded.Person,
      unselectedIcon = Icons.Outlined.Person,
      testTag = "nav_profile_item",
    ),
  )

@Composable
fun IndianInstaApp(viewModel: IndianInstaViewModel) {
  val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
  val authState by viewModel.authState.collectAsStateWithLifecycle()
  val feedPosts by viewModel.feedPosts.collectAsStateWithLifecycle()
  val creators by viewModel.creators.collectAsStateWithLifecycle()
  val selectedCreatorFilter by viewModel.selectedCreatorFilter.collectAsStateWithLifecycle()

  val currentUser = activeUser
  if (currentUser == null) {
    LoginScreen(
      state = authState,
      onModeChange = viewModel::setAuthMode,
      onHandleChange = viewModel::updateHandle,
      onDisplayNameChange = viewModel::updateDisplayName,
      onCityChange = viewModel::updateCity,
      onPasswordChange = viewModel::updatePassword,
      onSubmit = viewModel::submitAuth,
      onQuickDemoSignIn = viewModel::quickDemoSignIn,
    )
    return
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  var activeCommentPostId by remember { mutableStateOf<Long?>(null) }

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(
            containerColor = PureWhite,
            tonalElevation = 2.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            MainTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = SaffronOrange,
                    selectedTextColor = IndiaGreen,
                    indicatorColor = SaffronContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = PureWhite,
          ) {
            MainTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = SaffronOrange,
                    selectedTextColor = IndiaGreen,
                    indicatorColor = SaffronContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier.fillMaxSize(),
          ) {
            composable(ROUTE_HOME) {
              HomeFeedScreen(
                posts = feedPosts,
                creators = creators,
                selectedCreatorFilter = selectedCreatorFilter,
                onSelectCreatorFilter = viewModel::selectCreatorFilter,
                onToggleLike = viewModel::toggleLike,
                onDoubleTapLike = viewModel::doubleTapLike,
                onToggleBookmark = viewModel::toggleBookmark,
                onOpenComments = { postId -> activeCommentPostId = postId },
                onNavigateCreatePost = { navigateToTab(ROUTE_CREATE) },
              )
            }
            composable(ROUTE_CREATE) {
              CreatePostScreen(
                defaultLocation = currentUser.location,
                onPublish = { imageUri, caption, location ->
                  viewModel.publishPost(imageUri, caption, location)
                  navigateToTab(ROUTE_HOME)
                },
              )
            }
            composable(ROUTE_PROFILE) {
              ProfileScreen(
                user = currentUser,
                allPosts = feedPosts,
                onEditProfile = viewModel::updateProfile,
                onSignOut = viewModel::signOut,
                onOpenComments = { postId -> activeCommentPostId = postId },
              )
            }
          }
        }
      }
    }

    val commentPost = feedPosts.firstOrNull { it.id == activeCommentPostId }
    if (commentPost != null) {
      CommentsBottomSheet(
        post = commentPost,
        onDismiss = { activeCommentPostId = null },
        onAddComment = { text -> viewModel.addComment(commentPost.id, text) },
      )
    }
  }
}
