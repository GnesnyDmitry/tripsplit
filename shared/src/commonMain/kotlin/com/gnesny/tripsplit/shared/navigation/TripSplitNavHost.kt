package com.gnesny.tripsplit.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.feature.expenses.add.AddExpenseRoute
import com.gnesny.tripsplit.feature.expenses.detail.TripDetailRoute
import com.gnesny.tripsplit.feature.settleup.SettleUpRoute
import com.gnesny.tripsplit.feature.trips.create.CreateTripRoute
import com.gnesny.tripsplit.feature.trips.list.TripsRoute

@Composable
internal fun TripSplitNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = TripsDestination, modifier = modifier) {
        composable<TripsDestination> {
            TripsRoute(
                onOpenTrip = { navController.navigate(TripDetailDestination(it.value)) },
                onCreateTrip = { navController.navigate(CreateTripDestination) },
            )
        }
        composable<CreateTripDestination> {
            CreateTripRoute(
                onTripCreate = { tripId ->
                    navController.navigate(TripDetailDestination(tripId.value)) {
                        popUpTo(TripsDestination)
                    }
                },
                onBack = navController::navigateUp,
            )
        }
        composable<TripDetailDestination> { entry ->
            TripDetailRoute(
                tripId = TripId(entry.toRoute<TripDetailDestination>().tripId),
                onAddExpense = { navController.navigate(AddExpenseDestination(it.value)) },
                onSettleUp = { navController.navigate(SettleUpDestination(it.value)) },
                onBack = navController::navigateUp,
            )
        }
        composable<AddExpenseDestination> { entry ->
            AddExpenseRoute(
                tripId = TripId(entry.toRoute<AddExpenseDestination>().tripId),
                onFinish = navController::navigateUp,
            )
        }
        composable<SettleUpDestination> { entry ->
            SettleUpRoute(
                tripId = TripId(entry.toRoute<SettleUpDestination>().tripId),
                onBack = navController::navigateUp,
            )
        }
    }
}
