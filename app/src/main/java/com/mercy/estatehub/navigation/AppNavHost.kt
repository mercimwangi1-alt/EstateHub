package com.mercy.estatehub.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mercy.estatehub.data.model.AppNotification
import com.mercy.estatehub.data.model.Appointment
import com.mercy.estatehub.data.model.Enquiry
import com.mercy.estatehub.data.model.Property
import com.mercy.estatehub.data.model.Report
import com.mercy.estatehub.data.model.User
import com.mercy.estatehub.data.repositories.AppointmentRepository
import com.mercy.estatehub.data.repositories.AuthRepository
import com.mercy.estatehub.data.repositories.EnquiryRepository
import com.mercy.estatehub.data.repositories.NotificationRepository
import com.mercy.estatehub.data.repositories.PropertyRepository
import com.mercy.estatehub.data.repositories.ReportRepository
import com.mercy.estatehub.ui.Authoration.ForgotPasswordScreen
import com.mercy.estatehub.ui.Authoration.LoginScreen
import com.mercy.estatehub.ui.Authoration.OnboardingScreen
import com.mercy.estatehub.ui.Authoration.RegisterScreen
import com.mercy.estatehub.ui.admin.AdminDashboardScreen
import com.mercy.estatehub.ui.admin.ListingApprovalsScreen
import com.mercy.estatehub.ui.admin.NotificationsScreen
import com.mercy.estatehub.ui.admin.ReportsManagementScreen
import com.mercy.estatehub.ui.admin.UserManagementScreen
import com.mercy.estatehub.ui.agent.AddPropertyScreen
import com.mercy.estatehub.ui.agent.AgentDashboardScreen
import com.mercy.estatehub.ui.agent.EditPropertyScreen
import com.mercy.estatehub.ui.agent.ManageAppointmentsScreen
import com.mercy.estatehub.ui.agent.ManageEnquiriesScreen
import com.mercy.estatehub.ui.agent.MyListingsScreen
import com.mercy.estatehub.ui.seeker.ExploreScreen
import com.mercy.estatehub.ui.seeker.FavouritesScreen
import com.mercy.estatehub.ui.seeker.HomeScreen
import com.mercy.estatehub.ui.seeker.MyEnquiriesScreen
import com.mercy.estatehub.ui.seeker.PropertyDetailsScreen
import com.mercy.estatehub.ui.seeker.SearchScreen
import com.mercy.estatehub.ui.seeker.SeekerProfileScreen
import com.mercy.estatehub.ui.seeker.ViewingAppointmentsScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(navController: NavHostController) {
    val scope = rememberCoroutineScope()

    val authRepository = remember { AuthRepository() }
    val propertyRepository = remember { PropertyRepository() }
    val enquiryRepository = remember { EnquiryRepository() }
    val appointmentRepository = remember { AppointmentRepository() }
    val reportRepository = remember { ReportRepository() }
    val notificationRepository = remember { NotificationRepository() }

    var currentUserProfile by remember { mutableStateOf<User?>(null) }
    var authLoading by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    val properties = remember { mutableStateListOf<Property>() }
    val enquiries = remember { mutableStateListOf<Enquiry>() }
    val appointments = remember { mutableStateListOf<Appointment>() }
    val favouriteIds = remember { mutableStateListOf<String>() }
    var selectedPropertyId by remember { mutableStateOf("") }
    val users = remember { mutableStateListOf<User>() }
    val reports = remember { mutableStateListOf<Report>() }
    val notifications = remember { mutableStateListOf<AppNotification>() }

    // Real-time Firestore Sync
    LaunchedEffect(Unit) {
        scope.launch {
            propertyRepository.getPropertiesFlow().collect { list ->
                properties.clear()
                properties.addAll(list)
            }
        }
        scope.launch {
            enquiryRepository.getEnquiriesFlow().collect { list ->
                enquiries.clear()
                enquiries.addAll(list)
            }
        }
        scope.launch {
            appointmentRepository.getAppointmentsFlow().collect { list ->
                appointments.clear()
                appointments.addAll(list)
            }
        }
        scope.launch {
            reportRepository.getReportsFlow().collect { list ->
                reports.clear()
                reports.addAll(list)
            }
        }
        scope.launch {
            notificationRepository.getNotificationsFlow().collect { list ->
                notifications.clear()
                notifications.addAll(list)
            }
        }
        scope.launch {
            authRepository.getUsersFlow().collect { list ->
                users.clear()
                users.addAll(list)
            }
        }

        // Auto-login existing Firebase User session
        if (authRepository.currentUser != null) {
            try {
                val profile = authRepository.getCurrentUserProfile()
                if (profile != null && profile.isActive) {
                    currentUserProfile = profile
                    val dest = when (profile.role.uppercase()) {
                        "AGENT" -> Routes.AGENT_DASHBOARD
                        "ADMIN" -> Routes.ADMIN_DASHBOARD
                        else -> Routes.HOME
                    }
                    navController.navigate(dest) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    val approvedProperties = properties.filter { it.status == "APPROVED" && it.active }
    val favouriteProperties = properties.filter { favouriteIds.contains(it.propertyId) }
    val selectedProperty = properties.find { it.propertyId == selectedPropertyId }

    NavHost(
        navController = navController,
        startDestination = Routes.ONBOARDING
    ) {

        // ONBOARDING
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onLogin = { navController.navigate(Routes.LOGIN) },
                onRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        // LOGIN
        composable(Routes.LOGIN) {
            LoginScreen(
                loading = authLoading,
                errorMessage = authErrorMessage,
                onLogin = { email, password ->
                    scope.launch {
                        try {
                            authLoading = true
                            authErrorMessage = null
                            val user = authRepository.loginUser(email, password)
                            currentUserProfile = user

                            val destination = when (user.role.uppercase()) {
                                "AGENT" -> Routes.AGENT_DASHBOARD
                                "ADMIN" -> Routes.ADMIN_DASHBOARD
                                else -> Routes.HOME
                            }

                            navController.navigate(destination) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        } catch (e: Exception) {
                            authErrorMessage = e.message ?: "Authentication failed. Check your email and password."
                        } finally {
                            authLoading = false
                        }
                    }
                },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        // REGISTRATION
        composable(Routes.REGISTER) {
            RegisterScreen(
                loading = authLoading,
                errorMessage = authErrorMessage,
                onRegister = { name, email, phone, password, role ->
                    scope.launch {
                        try {
                            authLoading = true
                            authErrorMessage = null
                            val user = authRepository.registerUser(name, email, phone, password, role)
                            currentUserProfile = user

                            val destination = when (user.role.uppercase()) {
                                "AGENT" -> Routes.AGENT_DASHBOARD
                                "ADMIN" -> Routes.ADMIN_DASHBOARD
                                else -> Routes.HOME
                            }

                            navController.navigate(destination) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                                popUpTo(Routes.REGISTER) { inclusive = true }
                            }
                        } catch (e: Exception) {
                            authErrorMessage = e.message ?: "Registration failed. Please try again."
                        } finally {
                            authLoading = false
                        }
                    }
                },
                onLogin = { navController.navigate(Routes.LOGIN) }
            )
        }

        // FORGOT PASSWORD
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                loading = authLoading,
                message = authErrorMessage,
                onSendResetLink = { email ->
                    scope.launch {
                        try {
                            authLoading = true
                            authRepository.resetPassword(email)
                            authErrorMessage = "Reset link sent to $email. Please check your inbox."
                        } catch (e: Exception) {
                            authErrorMessage = e.message ?: "Failed to send reset link."
                        } finally {
                            authLoading = false
                        }
                    }
                },
                onBackToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // 1. HOME DASHBOARD
        composable(Routes.HOME) {
            HomeScreen(
                properties = approvedProperties,
                onSearch = { navController.navigate(Routes.SEARCH) },
                onExplore = { navController.navigate(Routes.EXPLORE) },
                onPropertyClick = { propertyId ->
                    selectedPropertyId = propertyId
                    navController.navigate(Routes.PROPERTY_DETAILS)
                },
                onFavourites = { navController.navigate(Routes.FAVOURITES) },
                onProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        // 2. EXPLORE PROPERTIES
        composable(Routes.EXPLORE) {
            ExploreScreen(
                properties = approvedProperties,
                onBack = { navController.popBackStack() },
                onPropertyClick = { propertyId ->
                    selectedPropertyId = propertyId
                    navController.navigate(Routes.PROPERTY_DETAILS)
                },
                onFilters = { navController.navigate(Routes.SEARCH) }
            )
        }

        // 3. SEARCH AND FILTERS
        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onApplyFilters = { location, purpose, category, budget, bedrooms ->
                    navController.navigate(Routes.EXPLORE)
                }
            )
        }

        // 4. PROPERTY DETAILS
        composable(Routes.PROPERTY_DETAILS) {
            PropertyDetailsScreen(
                property = selectedProperty,
                onBack = { navController.popBackStack() },
                onFavourite = { propertyId ->
                    if (!favouriteIds.contains(propertyId)) {
                        favouriteIds.add(propertyId)
                    }
                },
                onContactAgent = { propertyId ->
                    scope.launch {
                        val prop = properties.find { it.propertyId == propertyId }
                        val seekerId = currentUserProfile?.uid ?: ""
                        val agentId = prop?.ownerId ?: ""
                        enquiryRepository.addEnquiry(
                            Enquiry(
                                propertyId = propertyId,
                                seekerId = seekerId,
                                agentId = agentId,
                                message = "Hello, I am interested in ${prop?.title ?: "this property"}."
                            )
                        )
                        navController.navigate(Routes.ENQUIRIES)
                    }
                },
                onRequestViewing = { propertyId ->
                    scope.launch {
                        val prop = properties.find { it.propertyId == propertyId }
                        val seekerId = currentUserProfile?.uid ?: ""
                        val agentId = prop?.ownerId ?: ""
                        appointmentRepository.addAppointment(
                            Appointment(
                                propertyId = propertyId,
                                seekerId = seekerId,
                                agentId = agentId,
                                requestedDate = "Tomorrow",
                                requestedTime = "10:00 AM"
                            )
                        )
                        navController.navigate(Routes.APPOINTMENTS)
                    }
                }
            )
        }

        // 5. FAVOURITES
        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                properties = favouriteProperties,
                onBack = { navController.popBackStack() },
                onPropertyClick = { propertyId ->
                    selectedPropertyId = propertyId
                    navController.navigate(Routes.PROPERTY_DETAILS)
                },
                onRemoveFavourite = { propertyId ->
                    favouriteIds.remove(propertyId)
                }
            )
        }

        // 6. MY ENQUIRIES
        composable(Routes.ENQUIRIES) {
            MyEnquiriesScreen(
                enquiries = enquiries.filter { it.seekerId == currentUserProfile?.uid },
                onBack = { navController.popBackStack() }
            )
        }

        // 7. VIEWING APPOINTMENTS
        composable(Routes.APPOINTMENTS) {
            ViewingAppointmentsScreen(
                appointments = appointments.filter { it.seekerId == currentUserProfile?.uid },
                onBack = { navController.popBackStack() }
            )
        }

        // SEEKER PROFILE
        composable(Routes.PROFILE) {
            SeekerProfileScreen(
                user = currentUserProfile,
                onBack = { navController.popBackStack() },
                onSaveProfile = { fullName, email, phone, profileImage ->
                    scope.launch {
                        val uid = currentUserProfile?.uid ?: return@launch
                        authRepository.updateUserProfile(uid, fullName, email, phone, profileImage)
                        currentUserProfile = currentUserProfile?.copy(
                            fullName = fullName,
                            email = email,
                            phone = phone,
                            profileImage = profileImage
                        )
                    }
                },
                onFavourites = { navController.navigate(Routes.FAVOURITES) },
                onEnquiries = { navController.navigate(Routes.ENQUIRIES) },
                onLogout = {
                    authRepository.logout()
                    currentUserProfile = null
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // AGENT SCREENS
        composable(Routes.AGENT_DASHBOARD) {
            val currentAgentId = currentUserProfile?.uid ?: ""
            val myProps = properties.filter { it.ownerId == currentAgentId }
            val myEnquiries = enquiries.filter { it.agentId == currentAgentId }
            val myAppointments = appointments.filter { it.agentId == currentAgentId }

            AgentDashboardScreen(
                agentName = currentUserProfile?.fullName ?: "Agent",
                totalListings = myProps.size,
                pendingListings = myProps.count { it.status == "PENDING" },
                totalEnquiries = myEnquiries.size,
                pendingAppointments = myAppointments.count { it.status == "PENDING" },
                onAddProperty = { navController.navigate(Routes.ADD_PROPERTY) },
                onMyListings = { navController.navigate(Routes.MY_LISTINGS) },
                onManageEnquiries = { navController.navigate(Routes.MANAGE_ENQUIRIES) },
                onManageAppointments = { navController.navigate(Routes.MANAGE_APPOINTMENTS) },
                onProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        // ADD PROPERTY
        composable(Routes.ADD_PROPERTY) {
            AddPropertyScreen(
                agentId = currentUserProfile?.uid ?: "agent",
                onBack = { navController.popBackStack() },
                onSubmit = { property ->
                    scope.launch {
                        try {
                            propertyRepository.addProperty(property)
                            navController.navigate(Routes.MY_LISTINGS) {
                                popUpTo(Routes.ADD_PROPERTY) { inclusive = true }
                            }
                        } catch (_: Exception) {}
                    }
                }
            )
        }

        // MY LISTINGS
        composable(Routes.MY_LISTINGS) {
            val currentAgentId = currentUserProfile?.uid ?: ""
            MyListingsScreen(
                properties = properties.filter { it.ownerId == currentAgentId },
                onBack = { navController.popBackStack() },
                onAddProperty = { navController.navigate(Routes.ADD_PROPERTY) },
                onEditProperty = { propertyId ->
                    selectedPropertyId = propertyId
                    navController.navigate(Routes.EDIT_PROPERTY)
                },
                onDeactivateProperty = { propertyId ->
                    scope.launch {
                        val target = properties.find { it.propertyId == propertyId }
                        if (target != null) {
                            propertyRepository.togglePropertyActive(propertyId, !target.active)
                        }
                    }
                }
            )
        }

        // EDIT PROPERTY
        composable(Routes.EDIT_PROPERTY) {
            EditPropertyScreen(
                property = selectedProperty,
                onBack = { navController.popBackStack() },
                onSave = { updatedProperty ->
                    scope.launch {
                        propertyRepository.updateProperty(updatedProperty)
                        navController.popBackStack()
                    }
                }
            )
        }

        // MANAGE ENQUIRIES
        composable(Routes.MANAGE_ENQUIRIES) {
            val currentAgentId = currentUserProfile?.uid ?: ""
            ManageEnquiriesScreen(
                enquiries = enquiries.filter { it.agentId == currentAgentId },
                onBack = { navController.popBackStack() },
                onUpdateStatus = { enquiryId, newStatus ->
                    scope.launch {
                        enquiryRepository.updateEnquiryStatus(enquiryId, newStatus)
                    }
                }
            )
        }

        // MANAGE APPOINTMENTS
        composable(Routes.MANAGE_APPOINTMENTS) {
            val currentAgentId = currentUserProfile?.uid ?: ""
            ManageAppointmentsScreen(
                appointments = appointments.filter { it.agentId == currentAgentId },
                onBack = { navController.popBackStack() },
                onUpdateStatus = { appointmentId, newStatus ->
                    scope.launch {
                        appointmentRepository.updateAppointmentStatus(appointmentId, newStatus)
                    }
                }
            )
        }

        // ADMIN SCREENS
        composable(Routes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                totalProperties = properties.size,
                pendingProperties = properties.count { it.status == "PENDING" },
                approvedProperties = properties.count { it.status == "APPROVED" },
                rejectedProperties = properties.count { it.status == "REJECTED" },
                onListingApprovals = { navController.navigate(Routes.LISTING_APPROVALS) },
                onUserManagement = { navController.navigate(Routes.USER_MANAGEMENT) },
                onReports = { navController.navigate(Routes.REPORTS) },
                onNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onLogout = {
                    authRepository.logout()
                    currentUserProfile = null
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN_DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LISTING_APPROVALS) {
            ListingApprovalsScreen(
                properties = properties,
                onBack = { navController.popBackStack() },
                onApprove = { propertyId ->
                    scope.launch {
                        propertyRepository.updatePropertyStatus(propertyId, "APPROVED", "")
                    }
                },
                onReject = { propertyId, reason ->
                    scope.launch {
                        propertyRepository.updatePropertyStatus(propertyId, "REJECTED", reason)
                    }
                }
            )
        }

        composable(Routes.USER_MANAGEMENT) {
            UserManagementScreen(
                users = users,
                onBack = { navController.popBackStack() },
                onToggleUserStatus = { uid, isActive ->
                    scope.launch {
                        authRepository.toggleUserStatus(uid, isActive)
                    }
                }
            )
        }

        composable(Routes.REPORTS) {
            ReportsManagementScreen(
                reports = reports,
                onBack = { navController.popBackStack() },
                onUpdateReportStatus = { reportId, status ->
                    scope.launch {
                        reportRepository.updateReportStatus(reportId, status)
                    }
                }
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                notifications = notifications,
                onBack = { navController.popBackStack() },
                onMarkAsRead = { notificationId ->
                    scope.launch {
                        notificationRepository.markAsRead(notificationId)
                    }
                },
                onMarkAllAsRead = {
                    scope.launch {
                        notificationRepository.markAllAsRead(notifications)
                    }
                }
            )
        }
    }
}
