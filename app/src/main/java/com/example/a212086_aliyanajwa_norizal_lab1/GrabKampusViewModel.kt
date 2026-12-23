package com.example.a212086_aliyanajwa_norizal_project1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GrabKampusViewModel(application: Application) : AndroidViewModel(application) {

    private val activityDao = GrabKampusDatabase.getDatabase(application).activityDao()
    private val communityRepo = CommunityRepository()

    // 1. State borang tempahan / gig
    private val _request = MutableStateFlow(RideRequest())
    val request: StateFlow<RideRequest> = _request.asStateFlow()

    // 2. State troli makanan
    private val _cart = MutableStateFlow(Cart())
    val cart: StateFlow<Cart> = _cart.asStateFlow()

    // 3. State profil & baki wallet
    private val _profile = MutableStateFlow(UserProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    // 4. ROOM DATABASE: Senarai aktiviti kekal dalam peranti (Offline)
    val activities: StateFlow<List<ActivityItem>> = activityDao.getAllActivities()
        .map { entities ->
            entities.map { ActivityItem(it.id, it.category, it.title, it.subtitle, it.amount) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 5. WEB API (RETROFIT): Senarai kerja remote dari internet
    private val _remoteJobs = MutableStateFlow<List<RemoteJob>>(emptyList())
    val remoteJobs: StateFlow<List<RemoteJob>> = _remoteJobs.asStateFlow()

    private val _isLoadingJobs = MutableStateFlow(false)
    val isLoadingJobs: StateFlow<Boolean> = _isLoadingJobs.asStateFlow()

    // 6. FIREBASE FIRESTORE: Senarai gig komuniti UKM (Cloud)
    val communityGigs: StateFlow<List<CommunityGig>> = communityRepo.getCommunityGigs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        fetchRemoteJobs()
    }

    fun fetchRemoteJobs() {
        viewModelScope.launch {
            _isLoadingJobs.value = true
            try {
                val response = RetrofitInstance.api.getRemoteJobs(limit = 15)
                _remoteJobs.value = response.jobs
            } catch (e: Exception) {
                _remoteJobs.value = emptyList()
            } finally {
                _isLoadingJobs.value = false
            }
        }
    }

    fun saveRemoteJobToActivity(job: RemoteJob) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                activityDao.insertActivity(
                    ActivityEntity(
                        category = "Remote API Gig",
                        title = job.title,
                        subtitle = "${job.company_name} (${job.category})",
                        amount = if (job.salary.isNullOrBlank()) "Applied" else job.salary
                    )
                )
            }
            _profile.update { it.copy(ordersPlaced = it.ordersPlaced + 1) }
        }
    }

    fun postCommunityGig(posterName: String, title: String, location: String, pay: String) {
        viewModelScope.launch {
            try {
                communityRepo.postCommunityGig(
                    CommunityGig(
                        posterName = posterName,
                        gigTitle = title,
                        campusLocation = location,
                        payRate = pay
                    )
                )
            } catch (_: Exception) {
            }
        }
    }

    fun setServiceType(value: String) = _request.update { it.copy(serviceType = value) }
    fun updateName(value: String) = _request.update { it.copy(passengerName = value) }
    fun updatePickup(value: String) = _request.update { it.copy(pickup = value) }
    fun updateDestination(value: String) = _request.update { it.copy(destination = value) }

    fun confirmBooking() {
        val current = _request.value
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                activityDao.insertActivity(
                    ActivityEntity(
                        category = current.serviceType,
                        title = "${current.serviceType} • ${current.passengerName}",
                        subtitle = "${current.pickup} → ${current.destination}",
                        amount = "Confirmed"
                    )
                )
            }
            _profile.update { it.copy(ordersPlaced = it.ordersPlaced + 1) }
            _request.value = RideRequest()
        }
    }

    fun addItem(restaurantId: Int, itemId: Int) {
        _cart.update { current ->
            val base = if (current.restaurantId == restaurantId) current.quantities else emptyMap()
            Cart(restaurantId, base + (itemId to ((base[itemId] ?: 0) + 1)))
        }
    }

    fun removeItem(itemId: Int) {
        _cart.update { current ->
            val newQty = (current.quantities[itemId] ?: 0) - 1
            val newMap = if (newQty <= 0) {
                current.quantities - itemId
            } else {
                current.quantities + (itemId to newQty)
            }
            current.copy(quantities = newMap)
        }
    }

    fun placeOrder(restaurantName: String, total: Double): Boolean {
        if (total <= 0.0 || total > _profile.value.walletBalance) return false

        val count = _cart.value.itemCount
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                activityDao.insertActivity(
                    ActivityEntity(
                        category = "Food Order",
                        title = restaurantName,
                        subtitle = "$count item(s) ordered",
                        amount = formatRM(total)
                    )
                )
            }
            _profile.update {
                it.copy(
                    walletBalance = it.walletBalance - total,
                    ordersPlaced = it.ordersPlaced + 1
                )
            }
            _cart.value = Cart()
        }
        return true
    }

    fun topUp(amount: Double) {
        _profile.update { it.copy(walletBalance = it.walletBalance + amount) }
    }

    fun updateProfile(
        name: String,
        phone: String,
        email: String,
        college: String
    ) {
        _profile.update {
            it.copy(
                name = name.ifBlank { it.name },
                phone = phone,
                email = email,
                college = college
            )
        }
    }
}