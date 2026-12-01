package com.gnesny.tripsplit.android.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.model.sum
import com.gnesny.tripsplit.feature.expenses.add.AddExpenseScreen
import com.gnesny.tripsplit.feature.expenses.add.AddExpenseState
import com.gnesny.tripsplit.feature.expenses.detail.ExpenseRow
import com.gnesny.tripsplit.feature.expenses.detail.MemberSpending
import com.gnesny.tripsplit.feature.expenses.detail.TripDetailScreen
import com.gnesny.tripsplit.feature.expenses.detail.TripDetailState
import com.gnesny.tripsplit.feature.settleup.MemberBalance
import com.gnesny.tripsplit.feature.settleup.RatesStatus
import com.gnesny.tripsplit.feature.settleup.SettleUpScreen
import com.gnesny.tripsplit.feature.settleup.SettleUpState
import com.gnesny.tripsplit.feature.settleup.Transfer
import com.gnesny.tripsplit.feature.trips.list.TripCard
import com.gnesny.tripsplit.feature.trips.list.TripsScreen
import com.gnesny.tripsplit.feature.trips.list.TripsState
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.PreviewContextConfigurationEffect
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders every main screen with demo data, in light and dark theme. `./gradlew :androidApp:recordRoborazziDebug`
 * refreshes the golden images in `androidApp/screenshots`, `verifyRoborazziDebug` fails on visual regressions.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7, application = Application::class)
class ScreenshotTest {

    @Test
    fun trips() = capture("trips") { TripsScreen(state = demoTrips, onIntent = {}) }

    @Test
    fun tripsDark() = capture("trips_dark", darkTheme = true) { TripsScreen(state = demoTrips, onIntent = {}) }

    @Test
    fun tripsEmpty() = capture("trips_empty") { TripsScreen(state = TripsState(isLoading = false), onIntent = {}) }

    @Test
    fun tripDetail() = capture("trip_detail") { TripDetailScreen(state = demoTripDetail, onIntent = {}) }

    @Test
    fun tripDetailDark() = capture("trip_detail_dark", darkTheme = true) {
        TripDetailScreen(state = demoTripDetail, onIntent = {})
    }

    @Test
    fun addExpense() = capture("add_expense") {
        AddExpenseScreen(
            state = AddExpenseState(
                isLoading = false,
                title = "Sunset sailing on the Tagus",
                amountInput = "136",
                members = DemoTrip.trip.members,
                paidBy = DemoTrip.ben.id,
                splitAmong = DemoTrip.trip.members.map { it.id }.toSet(),
            ),
            onIntent = {},
        )
    }

    @Test
    fun settleUp() = capture("settle_up") { SettleUpScreen(state = demoSettleUp, onIntent = {}) }

    @Test
    fun settleUpDark() = capture("settle_up_dark", darkTheme = true) {
        SettleUpScreen(state = demoSettleUp, onIntent = {})
    }

    @Test
    fun settleUpAllSettled() = capture("settle_up_all_settled") {
        SettleUpScreen(
            state = demoSettleUp.copy(
                balances = demoSettleUp.balances.map { it.copy(net = DemoTrip.eur(0)) },
                transfers = emptyList(),
            ),
            onIntent = {},
        )
    }

    @OptIn(ExperimentalResourceApi::class)
    private fun capture(name: String, darkTheme: Boolean = false, content: @Composable () -> Unit) {
        captureRoboImage(filePath = "$SCREENSHOT_DIR/$name.png") {
            // Robolectric does not start the content provider that hands compose resources a Context.
            PreviewContextConfigurationEffect()
            TripSplitTheme(darkTheme = darkTheme, content = content)
        }
    }

    private companion object {
        const val SCREENSHOT_DIR = "screenshots"

        val demoTrips = TripsState(
            isLoading = false,
            trips = listOf(
                TripCard(
                    id = DemoTrip.trip.id,
                    name = DemoTrip.trip.name,
                    memberNames = DemoTrip.trip.members.map { it.name },
                    expenseCount = DemoTrip.expenses.size,
                    totalSpent = DemoTrip.sheet.totalSpent,
                ),
                TripCard(
                    id = TripId(2),
                    name = "Tokyo",
                    memberNames = listOf("Anna", "Mika"),
                    expenseCount = 12,
                    totalSpent = Money(186_400, CurrencyCode.of("JPY")),
                ),
                TripCard(
                    id = TripId(3),
                    name = "Alps ski week",
                    memberNames = listOf("Ben", "Dan", "Eva", "Leo", "Max"),
                    expenseCount = 7,
                    totalSpent = DemoTrip.eur(214_380),
                ),
            ),
        )

        val demoTripDetail = TripDetailState(
            tripId = DemoTrip.trip.id,
            isLoading = false,
            tripName = DemoTrip.trip.name,
            memberNames = DemoTrip.trip.members.map { it.name },
            totalSpent = DemoTrip.sheet.totalSpent,
            expenses = DemoTrip.expenses.map { expense ->
                ExpenseRow(
                    id = expense.id,
                    title = expense.title,
                    amount = expense.amount,
                    amountInBaseCurrency = expense.amount
                        .takeIf { it.currency != CurrencyCode.EUR }
                        ?.let { DemoTrip.converter.convert(it, CurrencyCode.EUR) },
                    paidByName = checkNotNull(DemoTrip.trip.member(expense.paidBy)).name,
                    participantCount = expense.splitAmong.size,
                    createdAt = expense.createdAt,
                )
            },
            spending = DemoTrip.trip.members
                .mapNotNull { member ->
                    DemoTrip.expenses
                        .filter { it.paidBy == member.id }
                        .map { checkNotNull(DemoTrip.converter.convert(it.amount, CurrencyCode.EUR)) }
                        .takeIf { it.isNotEmpty() }
                        ?.sum(CurrencyCode.EUR)
                        ?.let { MemberSpending(member.name, it) }
                }
                .sortedByDescending { it.paid.minorUnits },
        )

        val demoSettleUp = SettleUpState(
            isLoading = false,
            totalSpent = DemoTrip.sheet.totalSpent,
            balances = DemoTrip.sheet.balances
                .map { MemberBalance(it.member.name, it.net) }
                .sortedByDescending { it.net.minorUnits },
            transfers = DemoTrip.settlements.map { Transfer(it.from.name, it.to.name, it.amount) },
            ratesStatus = RatesStatus.Cached(DemoTrip.rates.updatedAt),
        )
    }
}
