package com.gnesny.tripsplit.shared.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gnesny.tripsplit.core.designsystem.motion.LocalNavAnimatedVisibilityScope
import com.gnesny.tripsplit.core.designsystem.motion.LocalSharedTransitionScope
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.feature.expenses.add.AddExpenseRoute
import com.gnesny.tripsplit.feature.expenses.detail.TripDetailRoute
import com.gnesny.tripsplit.feature.settleup.SettleUpRoute
import com.gnesny.tripsplit.feature.trips.create.CreateTripRoute
import com.gnesny.tripsplit.feature.trips.list.TripsRoute

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun TripSplitNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavHost(
                navController = navController,
                startDestination = TripsDestination,
                enterTransition = { slideIn(towardsStart = true) },
                exitTransition = { slideOut(towardsStart = true) },
                popEnterTransition = { slideIn(towardsStart = false) },
                popExitTransition = { slideOut(towardsStart = false) },
            ) {
                destinations(navController)
            }
        }
    }
}

private fun NavGraphBuilder.destinations(navController: NavHostController) {
    animatedComposable<TripsDestination> {
        TripsRoute(
            onOpenTrip = { navController.navigate(TripDetailDestination(it.value)) },
            onCreateTrip = { navController.navigate(CreateTripDestination) },
        )
    }
    animatedComposable<CreateTripDestination> {
        CreateTripRoute(
            onTripCreate = { tripId ->
                navController.navigate(TripDetailDestination(tripId.value)) {
                    popUpTo(TripsDestination)
                }
            },
            onBack = navController::navigateUp,
        )
    }
    animatedComposable<TripDetailDestination> { entry ->
        TripDetailRoute(
            tripId = TripId(entry.toRoute<TripDetailDestination>().tripId),
            onAddExpense = { navController.navigate(AddExpenseDestination(it.value)) },
            onSettleUp = { navController.navigate(SettleUpDestination(it.value)) },
            onBack = navController::navigateUp,
        )
    }
    animatedComposable<AddExpenseDestination> { entry ->
        AddExpenseRoute(
            tripId = TripId(entry.toRoute<AddExpenseDestination>().tripId),
            onFinish = navController::navigateUp,
        )
    }
    animatedComposable<SettleUpDestination> { entry ->
        SettleUpRoute(
            tripId = TripId(entry.toRoute<SettleUpDestination>().tripId),
            onBack = navController::navigateUp,
        )
    }
}

/** A destination that exposes its transition scope to shared-element modifiers in the screens. */
private inline fun <reified T : Any> NavGraphBuilder.animatedComposable(
    crossinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { entry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) { content(entry) }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideIn(towardsStart: Boolean): EnterTransition =
    slideIntoContainer(
        towards = if (towardsStart) {
            AnimatedContentTransitionScope.SlideDirection.Start
        } else {
            AnimatedContentTransitionScope.SlideDirection.End
        },
        animationSpec = tween(TRANSITION_MILLIS, easing = FastOutSlowInEasing),
        initialOffset = { it / SLIDE_FRACTION },
    ) + fadeIn(tween(TRANSITION_MILLIS))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideOut(towardsStart: Boolean): ExitTransition =
    slideOutOfContainer(
        towards = if (towardsStart) {
            AnimatedContentTransitionScope.SlideDirection.Start
        } else {
            AnimatedContentTransitionScope.SlideDirection.End
        },
        animationSpec = tween(TRANSITION_MILLIS, easing = FastOutSlowInEasing),
        targetOffset = { it / SLIDE_FRACTION },
    ) + fadeOut(tween(TRANSITION_MILLIS))

private const val TRANSITION_MILLIS = 400
private const val SLIDE_FRACTION = 4
