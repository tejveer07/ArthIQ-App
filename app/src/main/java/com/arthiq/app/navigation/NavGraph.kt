package com.arthiq.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.arthiq.app.ui.screens.auth.LoginScreen
import com.arthiq.app.ui.screens.auth.RegisterScreen
import com.arthiq.app.ui.screens.auth.OtpVerificationScreen
import com.arthiq.app.ui.screens.home.HomeScreen
import com.arthiq.app.ui.screens.expense.AddExpenseScreen
import com.arthiq.app.ui.screens.expense.ExpenseListScreen
import com.arthiq.app.ui.screens.expense.EditExpenseScreen
import com.arthiq.app.ui.screens.budget.BudgetScreen
import com.arthiq.app.ui.screens.chat.ChatScreen
import com.arthiq.app.ui.screens.template.TemplateScreen
import com.arthiq.app.ui.screens.report.ReportScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object OtpVerification : Screen("otp_verification/{email}") {
        fun createRoute(email: String) = "otp_verification/$email"
    }
    object Home : Screen("home")
    object AddExpense : Screen("add_expense")
    object ExpenseList : Screen("expense_list")
    object EditExpense : Screen("edit_expense/{expenseId}") {
        fun createRoute(expenseId: Long) = "edit_expense/$expenseId"
    }
    object Budget : Screen("budget")
    object Template : Screen("template")
    object Report : Screen("report")
    object Chat : Screen("chat")

}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth Screens
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }

        composable(Screen.OtpVerification.route) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            OtpVerificationScreen(navController = navController, email = email)
        }

        // Main Screens
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.AddExpense.route) {
            AddExpenseScreen(navController = navController)
        }

        composable(Screen.ExpenseList.route) {
            ExpenseListScreen(navController = navController)
        }

        composable(
            route = Screen.EditExpense.route,
            arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong("expenseId") ?: 0L
            EditExpenseScreen(navController = navController, expenseId = expenseId)
        }

        composable(Screen.Budget.route) {
            BudgetScreen(navController = navController)
        }

        composable(Screen.Template.route) {
            TemplateScreen(navController = navController)
        }

        composable(Screen.Report.route) {
            ReportScreen(navController = navController)
        }

        composable(Screen.Chat.route) {
            ChatScreen(navController = navController)
        }
    }
}
