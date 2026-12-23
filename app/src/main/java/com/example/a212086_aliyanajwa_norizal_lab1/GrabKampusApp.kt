package com.example.a212086_aliyanajwa_norizal_project1

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val HOME = "home"
    const val BOOKING = "booking/{serviceType}"
    const val SUMMARY = "summary"
    const val FOOD_LIST = "food"
    const val MENU = "menu/{restaurantId}"
    const val CART = "cart"
    const val ORDER_SUCCESS = "order_success"
    const val ACCOUNT = "account"
    const val ACTIVITY = "activity"
    const val REMOTE_JOBS = "remote_jobs"
    const val COMMUNITY_BOARD = "community_board"
    const val POST_GIG = "post_gig"

    fun booking(serviceType: String) = "booking/$serviceType"
    fun menu(restaurantId: Int) = "menu/$restaurantId"
}

@Composable
fun GrabKampusApp(
    navController: NavHostController = rememberNavController(),
    viewModel: GrabKampusViewModel = viewModel()
) {
    val request by viewModel.request.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val activities by viewModel.activities.collectAsState()
    val remoteJobs by viewModel.remoteJobs.collectAsState()
    val isLoadingJobs by viewModel.isLoadingJobs.collectAsState()
    val communityGigs by viewModel.communityGigs.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        // 1. HOME
        composable(Routes.HOME) {
            GrabKampusHome(
                activityCount = activities.size,
                onServiceClick = { serviceType ->
                    when (serviceType) {
                        "Food" -> navController.navigate(Routes.FOOD_LIST)
                        "Remote" -> navController.navigate(Routes.REMOTE_JOBS)
                        else -> navController.navigate(Routes.booking(serviceType))
                    }
                },
                onDestinationSelected = { destination ->
                    viewModel.updateDestination(destination)
                    navController.navigate(Routes.booking("Rides"))
                },
                onOpenMenu = { restaurantId ->
                    navController.navigate(Routes.menu(restaurantId))
                },
                onMomentsClick = { navController.navigate(Routes.COMMUNITY_BOARD) },
                onActivityClick = { navController.navigate(Routes.ACTIVITY) },
                onAccountClick = { navController.navigate(Routes.ACCOUNT) }
            )
        }

        // 2. BOOKING / GIG FORM (Dengan Sensor GPS)
        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("serviceType") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceType = backStackEntry.arguments?.getString("serviceType") ?: "Rides"

            BookingScreen(
                serviceType = serviceType,
                request = request,
                onNameChange = viewModel::updateName,
                onPickupChange = viewModel::updatePickup,
                onDestinationChange = viewModel::updateDestination,
                onNext = {
                    viewModel.setServiceType(serviceType)
                    navController.navigate(Routes.SUMMARY)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 3. BOOKING SUMMARY
        composable(Routes.SUMMARY) {
            SummaryScreen(
                request = request,
                onEdit = { navController.popBackStack() },
                onConfirm = {
                    viewModel.confirmBooking()
                    navController.navigate(Routes.ACTIVITY) {
                        popUpTo(Routes.HOME)
                    }
                }
            )
        }

        // 4. FOOD LIST
        composable(Routes.FOOD_LIST) {
            FoodListScreen(
                onOpenMenu = { restaurantId ->
                    navController.navigate(Routes.menu(restaurantId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 5. MENU
        composable(
            route = Routes.MENU,
            arguments = listOf(navArgument("restaurantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val restaurantId = backStackEntry.arguments?.getInt("restaurantId") ?: 1

            MenuScreen(
                restaurant = findRestaurant(restaurantId),
                cart = cart,
                onAdd = { itemId -> viewModel.addItem(restaurantId, itemId) },
                onRemove = viewModel::removeItem,
                onViewCart = { navController.navigate(Routes.CART) },
                onBack = { navController.popBackStack() }
            )
        }

        // 6. CART
        composable(Routes.CART) {
            val restaurant = findRestaurant(cart.restaurantId)
            val total = cart.totalPrice(restaurant)

            CartScreen(
                restaurant = restaurant,
                cart = cart,
                walletBalance = profile.walletBalance,
                onAdd = { itemId -> viewModel.addItem(cart.restaurantId, itemId) },
                onRemove = viewModel::removeItem,
                onPlaceOrder = {
                    if (viewModel.placeOrder(restaurant?.name ?: "Campus Food", total)) {
                        navController.navigate(Routes.ORDER_SUCCESS) {
                            popUpTo(Routes.HOME)
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 7. ORDER SUCCESS
        composable(Routes.ORDER_SUCCESS) {
            OrderSuccessScreen(
                walletBalance = profile.walletBalance,
                onBackHome = { navController.popBackStack(Routes.HOME, inclusive = false) }
            )
        }

        // 8. ACCOUNT (Dengan Edit Profile)
        composable(Routes.ACCOUNT) {
            AccountScreen(
                profile = profile,
                onTopUp = viewModel::topUp,
                onUpdateProfile = viewModel::updateProfile,
                onBack = { navController.popBackStack() }
            )
        }

        // 9. ACTIVITY LIST (Room Database Persistence)
        composable(Routes.ACTIVITY) {
            ActivityScreen(
                activities = activities,
                onBack = { navController.popBackStack() }
            )
        }

        // 10. REMOTE JOBS (Web API - Retrofit)
        composable(Routes.REMOTE_JOBS) {
            RemoteJobsScreen(
                jobs = remoteJobs,
                isLoading = isLoadingJobs,
                onRefresh = viewModel::fetchRemoteJobs,
                onApplyJob = { job ->
                    viewModel.saveRemoteJobToActivity(job)
                    navController.navigate(Routes.ACTIVITY)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 11. COMMUNITY GIG BOARD (Cloud - Firebase Firestore)
        composable(Routes.COMMUNITY_BOARD) {
            CommunityBoardScreen(
                gigs = communityGigs,
                onPostNewClick = { navController.navigate(Routes.POST_GIG) },
                onBack = { navController.popBackStack() }
            )
        }

        // 12. POST GIG TO CLOUD (Cloud Write - Firebase Firestore)
        composable(Routes.POST_GIG) {
            PostGigScreen(
                defaultName = profile.name,
                onSubmitGig = viewModel::postCommunityGig,
                onBack = { navController.popBackStack() }
            )
        }
    }
}