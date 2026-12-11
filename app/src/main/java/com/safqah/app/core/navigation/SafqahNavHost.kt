package com.safqah.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.feature.addlisting.AddListingScreen
import com.safqah.app.feature.assetdetails.AssetDetailsScreen
import com.safqah.app.feature.category.CategoryScreen
import com.safqah.app.feature.cards.AddCardScreen
import com.safqah.app.feature.cards.CardsScreen
import com.safqah.app.feature.home.HomeScreen
import com.safqah.app.feature.liveauction.LiveAuctionScreen
import com.safqah.app.feature.mylistings.MyListingsScreen
import com.safqah.app.feature.mybids.MyBidsScreen
import com.safqah.app.feature.notifications.NotificationsScreen
import com.safqah.app.feature.settings.SettingsScreen
import com.safqah.app.feature.wallet.WalletScreen

@Composable
fun SafqahNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Route.Home.path,
        modifier = modifier,
    ) {
        composable(Route.Home.path) {
            HomeScreen(
                onOpenAuction = { navController.navigate(Route.LiveAuction.create(it)) },
                onOpenAsset = { navController.navigate(Route.AssetDetails.create(it)) },
                onOpenCategory = { navController.navigate(Route.Category.create(it)) },
                onAddListing = { navController.navigate(Route.AddListing.create(AuctionCategory.REAL_ESTATE)) { launchSingleTop = true } },
                onScanTarget = { target ->
                    when (target) {
                        is com.safqah.app.core.qr.QrLinks.Target.LiveAuction -> navController.navigate(Route.LiveAuction.create(target.id))
                        is com.safqah.app.core.qr.QrLinks.Target.Asset -> navController.navigate(Route.AssetDetails.create(target.id))
                    }
                },
            )
        }
        composable(
            route = Route.Category.path,
            arguments = listOf(navArgument(Route.Category.ARG) { type = NavType.StringType }),
        ) { entry ->
            val category = runCatching {
                AuctionCategory.valueOf(entry.arguments?.getString(Route.Category.ARG).orEmpty())
            }.getOrDefault(AuctionCategory.ALL)
            CategoryScreen(
                category = category,
                onBack = { navController.popBackStack() },
                onOpenAuction = { navController.navigate(Route.LiveAuction.create(it)) },
                onOpenAsset = { navController.navigate(Route.AssetDetails.create(it)) },
                onAddListing = { navController.navigate(Route.AddListing.create(it)) { launchSingleTop = true } },
            )
        }
        composable(
            route = Route.LiveAuction.path,
            arguments = listOf(navArgument(Route.LiveAuction.ARG) { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "safqah://auction/{${Route.LiveAuction.ARG}}" }),
        ) { entry ->
            LiveAuctionScreen(
                auctionId = entry.arguments?.getString(Route.LiveAuction.ARG).orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Route.AssetDetails.path,
            arguments = listOf(navArgument(Route.AssetDetails.ARG) { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "safqah://asset/{${Route.AssetDetails.ARG}}" }),
        ) { entry ->
            AssetDetailsScreen(
                assetId = entry.arguments?.getString(Route.AssetDetails.ARG).orEmpty(),
                onBack = { navController.popBackStack() },
                onJoinAuction = { navController.navigate(Route.LiveAuction.create(it)) },
            )
        }
        composable(Route.MyBids.path) {
            MyBidsScreen(
                onOpenAuction = { navController.navigate(Route.LiveAuction.create(it)) },
                onAddCard = { navController.navigate(Route.AddCard.path) },
                onOpenWallet = { navController.navigate(Route.Wallet.path) { launchSingleTop = true } },
            )
        }
        composable(Route.Wallet.path) {
            WalletScreen(
                onAddCard = { navController.navigate(Route.AddCard.path) },
                onOpenCards = { navController.navigate(Route.Cards.path) },
            )
        }
        composable(Route.Settings.path) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenCards = { navController.navigate(Route.Cards.path) },
            )
        }
        composable(Route.Notifications.path) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable(Route.Cards.path) {
            CardsScreen(
                onBack = { navController.popBackStack() },
                onAddCard = { navController.navigate(Route.AddCard.path) },
            )
        }
        composable(Route.AddCard.path) {
            AddCardScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Route.AddListing.path,
            arguments = listOf(
                navArgument(Route.AddListing.ARG) {
                    type = NavType.StringType
                    defaultValue = AuctionCategory.REAL_ESTATE.name
                }
            ),
        ) { entry ->
            val initial = runCatching {
                AuctionCategory.valueOf(entry.arguments?.getString(Route.AddListing.ARG).orEmpty())
            }.getOrDefault(AuctionCategory.REAL_ESTATE).let { if (it == AuctionCategory.ALL) AuctionCategory.REAL_ESTATE else it }
            AddListingScreen(
                initialCategory = initial,
                onBack = { navController.popBackStack() },
                onPublished = { id, category ->
                    val dest = if (category == AuctionCategory.REAL_ESTATE) Route.AssetDetails.create(id)
                    else Route.LiveAuction.create(id)
                    navController.navigate(dest) {
                        popUpTo(Route.AddListing.path) { inclusive = true }
                    }
                },
            )
        }
        composable(Route.MyListings.path) {
            MyListingsScreen(
                onBack = { navController.popBackStack() },
                onOpen = { id, category ->
                    navController.navigate(
                        if (category == AuctionCategory.REAL_ESTATE) Route.AssetDetails.create(id) else Route.LiveAuction.create(id)
                    )
                },
                onAdd = { navController.navigate(Route.AddListing.create(AuctionCategory.REAL_ESTATE)) { launchSingleTop = true } },
            )
        }
    }
}
