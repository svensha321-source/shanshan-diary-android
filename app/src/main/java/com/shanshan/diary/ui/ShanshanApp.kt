package com.shanshan.diary.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.ui.screens.BabySettingsScreen
import com.shanshan.diary.ui.screens.DateDetailScreen
import com.shanshan.diary.ui.screens.DiaryDetailScreen
import com.shanshan.diary.ui.screens.DiaryEditorScreen
import com.shanshan.diary.ui.screens.DiaryListScreen
import com.shanshan.diary.ui.screens.DailyPlanScreen
import com.shanshan.diary.ui.screens.MainShell
import com.shanshan.diary.ui.screens.ProfileSetupScreen
import com.shanshan.diary.ui.screens.RecordEditorScreen
import com.shanshan.diary.ui.screens.SplashScreen
import com.shanshan.diary.ui.screens.SupplementEditorScreen
import com.shanshan.diary.ui.screens.SupplementListScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

object Routes {
    const val SPLASH = "splash"
    const val SETUP = "setup"
    const val MAIN = "main"
    const val SUPPLEMENTS = "supplements"
    const val SUPPLEMENT_EDIT = "supplement_edit/{id}"
    const val DAILY_PLAN = "daily_plan"
    const val DATE_DETAIL = "date_detail/{epochDay}"
    const val DIARY_LIST = "diary_list"
    const val DIARY_EDIT = "diary_edit/{id}"
    const val DIARY_DETAIL = "diary_detail/{id}"
    const val RECORD_EDIT = "record_edit/{type}/{id}"
}

@Composable
fun ShanshanApp(viewModel: AppViewModel) {
    val nav = rememberNavController()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            LaunchedEffect(Unit) {
                viewModel.profile.filterNotNull().first()
                delay(900)
                nav.navigate(Routes.MAIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            SplashScreen(
                onStart = {
                    val target = if (profile == null) Routes.SETUP else Routes.MAIN
                    nav.navigate(target) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
            )
        }
        composable(Routes.SETUP) {
            ProfileSetupScreen(
                viewModel = viewModel,
                existing = profile,
                onDone = {
                    nav.navigate(Routes.MAIN) { popUpTo(Routes.SETUP) { inclusive = true } }
                },
                onBack = if (profile == null) null else ({ nav.popBackStack() }),
            )
        }
        composable(Routes.MAIN) {
            MainShell(
                viewModel = viewModel,
                onDailyPlan = { nav.navigate(Routes.DAILY_PLAN) },
                onSupplements = { nav.navigate(Routes.SUPPLEMENTS) },
                onDate = { nav.navigate("date_detail/$it") },
                onDiaryList = { nav.navigate(Routes.DIARY_LIST) },
                onDiaryEdit = { nav.navigate("diary_edit/$it") },
                onDiaryDetail = { nav.navigate("diary_detail/$it") },
                onRecordEdit = { type, id -> nav.navigate("record_edit/$type/$id") },
                onEditProfile = { nav.navigate(Routes.SETUP) },
            )
        }
        composable(Routes.SUPPLEMENTS) {
            SupplementListScreen(
                viewModel,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate("supplement_edit/$it") },
            )
        }
        composable(
            Routes.SUPPLEMENT_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) {
            SupplementEditorScreen(
                viewModel,
                id = it.arguments?.getLong("id") ?: 0,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.DAILY_PLAN) {
            DailyPlanScreen(
                viewModel,
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate("supplement_edit/0") },
            )
        }
        composable(
            Routes.DATE_DETAIL,
            arguments = listOf(navArgument("epochDay") { type = NavType.LongType }),
        ) {
            DateDetailScreen(
                viewModel,
                epochDay = it.arguments?.getLong("epochDay") ?: 0,
                onBack = { nav.popBackStack() },
                onRecord = { record ->
                    if (record.type == RecordType.DIARY) nav.navigate("diary_detail/${record.id}")
                    else nav.navigate("record_edit/${record.type}/${record.id}")
                },
                onAdd = { nav.navigate("record_edit/${RecordType.OTHER}/0") },
            )
        }
        composable(Routes.DIARY_LIST) {
            DiaryListScreen(
                viewModel,
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate("diary_edit/0") },
                onOpen = { nav.navigate("diary_detail/$it") },
            )
        }
        composable(
            Routes.DIARY_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) {
            DiaryEditorScreen(
                viewModel,
                id = it.arguments?.getLong("id") ?: 0,
                onBack = { nav.popBackStack() },
                onSaved = { id ->
                    nav.navigate("diary_detail/$id") {
                        popUpTo(Routes.DIARY_EDIT) { inclusive = true }
                    }
                },
            )
        }
        composable(
            Routes.DIARY_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) {
            val id = it.arguments?.getLong("id") ?: 0
            DiaryDetailScreen(
                viewModel,
                id = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate("diary_edit/$id") },
            )
        }
        composable(
            Routes.RECORD_EDIT,
            arguments = listOf(
                navArgument("type") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType },
            ),
        ) {
            RecordEditorScreen(
                viewModel,
                type = it.arguments?.getString("type") ?: RecordType.OTHER,
                id = it.arguments?.getLong("id") ?: 0,
                onBack = { nav.popBackStack() },
            )
        }
    }
}
