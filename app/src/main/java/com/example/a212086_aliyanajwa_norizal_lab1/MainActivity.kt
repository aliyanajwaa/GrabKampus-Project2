package com.example.a212086_aliyanajwa_norizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a212086_aliyanajwa_norizal_project1.ui.theme.A212086_AliyaNajwa_Norizal_Project1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A212086_AliyaNajwa_Norizal_Project1Theme {
                GrabKampusApp()
            }
        }
    }
}

// Model ringkas untuk item cadangan carian
private data class SearchItem(
    val title: String,
    val category: String,      // "Food", "Ride", atau "Remote"
    val emoji: String,
    val restaurantId: Int? = null
)

@Composable
fun GrabKampusHome(
    activityCount: Int,
    onServiceClick: (String) -> Unit,
    onDestinationSelected: (String) -> Unit,
    onOpenMenu: (Int) -> Unit,
    onMomentsClick: () -> Unit,
    onActivityClick: () -> Unit,
    onAccountClick: () -> Unit
) {
    var searchInput by rememberSaveable { mutableStateOf("") }
    var resultText by rememberSaveable { mutableStateOf("Where to today?") }

    // Senarai cadangan automatik mengikut restoran, lokasi Bangi/UKM & gig
    val allSuggestions = remember {
        listOf(
            // Makanan / Restoran sebenar dalam GrabKampus
            SearchItem("Kafe Siswa UKM - Tomyam & Seafood", "Food", "🍜", restaurantId = 1),
            SearchItem("Burger Bangi - Gateway UKM", "Food", "🍔", restaurantId = 2),
            SearchItem("Warung Nasi Kampus - Bangi", "Food", "🍚", restaurantId = 3),
            SearchItem("Kedai Burger Pelajar", "Food", "🍔", restaurantId = 4),

            // Lokasi Bangi / UKM (Rides)
            SearchItem("Bangi Gateway", "Ride", "🚗"),
            SearchItem("Bangi Sentral", "Ride", "🚗"),
            SearchItem("KTM UKM Bangi", "Ride", "🚆"),
            SearchItem("Kolej Pendeta Za'ba (KPZ)", "Ride", "📍"),
            SearchItem("Kolej Ibrahim Yaakub (KIY)", "Ride", "📍"),
            SearchItem("Pusanika UKM", "Ride", "📍"),
            SearchItem("FTSM UKM", "Ride", "📍"),

            // Kerja / Gig (SDG 8)
            SearchItem("Part-time Barista Bangi", "Ride", "💼"),
            SearchItem("Remote API Jobs (Live)", "Remote", "🌐"),
            SearchItem("Freelance Gig", "Ride", "💻")
        )
    }

    val filteredSuggestions = if (searchInput.isBlank()) {
        emptyList()
    } else {
        allSuggestions.filter {
            it.title.contains(searchInput, ignoreCase = true) ||
                    it.category.contains(searchInput, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.tertiary)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Header(
                searchInput = searchInput,
                onSearchChange = { searchInput = it },
                resultText = resultText,
                suggestions = filteredSuggestions,
                onSuggestionClick = { item ->
                    searchInput = item.title
                    resultText = "Opening: ${item.title}"
                    when {
                        item.restaurantId != null -> onOpenMenu(item.restaurantId)
                        item.category == "Remote" -> onServiceClick("Remote")
                        else -> onDestinationSelected(item.title)
                    }
                },
                onSearchClick = {
                    val firstMatch = filteredSuggestions.firstOrNull()
                    if (searchInput.isBlank()) {
                        resultText = "Please enter a destination or gig"
                    } else if (firstMatch != null) {
                        resultText = "Opening: ${firstMatch.title}"
                        when {
                            firstMatch.restaurantId != null -> onOpenMenu(firstMatch.restaurantId)
                            firstMatch.category == "Remote" -> onServiceClick("Remote")
                            else -> onDestinationSelected(firstMatch.title)
                        }
                    } else {
                        resultText = "No match for: $searchInput"
                    }
                },
                onProfileClick = onAccountClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                ServiceGrid(onServiceClick, onActivityClick)
                PageIndicator()
                InfoCards(activityCount)
                SectionTitle("Popular near UKM")
                FoodCards(onOpenMenu)
            }

            BottomNav(onMomentsClick, onActivityClick, onAccountClick)
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 90.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onServiceClick("Rides") },
            contentAlignment = Alignment.Center
        ) {
            Text("🚌", fontSize = 24.sp)
        }
    }
}

@Composable
private fun Header(
    searchInput: String,
    onSearchChange: (String) -> Unit,
    resultText: String,
    suggestions: List<SearchItem>,
    onSuggestionClick: (SearchItem) -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "A212086_AliyaNajwa_Norizal_Project2",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Logo GrabKampus",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 16.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = searchInput,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search Bangi, burger, gigs...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onSearchClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Search", fontWeight = FontWeight.Bold)
                }
            }

            // Dropdown cadangan carian (muncul bila pengguna mula menaip)
            if (suggestions.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        suggestions.take(5).forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSuggestionClick(item) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.emoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (index < suggestions.take(5).lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = resultText,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
fun ServiceGrid(onServiceClick: (String) -> Unit, onActivityClick: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ServiceItem("💼", "Part-time") { onServiceClick("Part-time Gig") }
            ServiceItem("💻", "Freelance") { onServiceClick("Freelance Gig") }
            ServiceItem("🚗", "Rides") { onServiceClick("Rides") }
            ServiceItem("📦", "Delivery") { onServiceClick("Delivery") }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ServiceItem("🍜", "Food") { onServiceClick("Food") }
            ServiceItem("🛒", "Mart") { onServiceClick("Mart") }
            ServiceItem("💰", "Earnings") { onActivityClick() }
            ServiceItem("🌐", "Remote API") { onServiceClick("Remote") }
        }
    }
}

@Composable
fun ServiceItem(emoji: String, label: String, onClick: (() -> Unit)? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            modifier = Modifier.size(60.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 28.sp)
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun PageIndicator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 22.dp, height = 6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Box(
            modifier = Modifier
                .padding(start = 4.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onTertiary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
fun InfoCards(activityCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InfoCard("SDG 8 Gigs", "Available", "💼", Modifier.weight(1f))
        InfoCard("My Activity", "$activityCount logged", "📋", Modifier.weight(1f))
    }
}

@Composable
fun InfoCard(title: String, value: String, emoji: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(emoji, fontSize = 22.sp)
        }
    }
}

@Composable
fun FoodCards(onOpenMenu: (Int) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FoodCard(
                R.drawable.kafe_siswa,
                "Ordered before", "RM5.00 off",
                "Kafe Siswa UKM - Tomyam & Seafood", "4.4", "1.3km",
                "Open 10am - 11pm\nMust try: Tomyam campur\nEst. delivery: 20-30 min",
                Modifier.weight(1f)
            ) { onOpenMenu(1) }
            FoodCard(
                R.drawable.burger_bangi,
                "Ad", "25% off",
                "Burger Bangi - Gateway UKM", "4.4", "1.3km",
                "Open 5pm - 1am\nMust try: Burger daging special\nEst. delivery: 15-25 min",
                Modifier.weight(1f)
            ) { onOpenMenu(2) }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FoodCard(
                R.drawable.warung_nasi,
                "Popular", "10% off",
                "Warung Nasi Kampus - Bangi", "4.6", "0.8km",
                "Open 7am - 4pm\nMust try: Nasi campur\nEst. delivery: 10-20 min",
                Modifier.weight(1f)
            ) { onOpenMenu(3) }
            FoodCard(
                R.drawable.burger_pelajar,
                "Ad", "RM3.00 off",
                "Kedai Burger Pelajar", "4.3", "1.1km",
                "Open 4pm - 12am\nMust try: Burger ayam crispy\nEst. delivery: 15-25 min",
                Modifier.weight(1f)
            ) { onOpenMenu(4) }
        }
    }
}

@Composable
fun FoodCard(
    imageRes: Int,
    badgeTop: String,
    badgeBottom: String,
    name: String,
    rating: String,
    distance: String,
    details: String,
    modifier: Modifier,
    onViewMenu: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.clickable { expanded = !expanded }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                )
                Text(
                    badgeTop,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    badgeBottom,
                    color = MaterialTheme.colorScheme.onTertiary,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(topEnd = 8.dp))
                        .background(MaterialTheme.colorScheme.tertiary)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "⭐ $rating",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "🍴 $distance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (expanded) {
                    Text(
                        details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Button(
                        onClick = onViewMenu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text("View menu", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Text(
                    text = if (expanded) "Tap to hide ▲" else "Tap for details ▼",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun BottomNav(
    onMomentsClick: () -> Unit,
    onActivityClick: () -> Unit,
    onAccountClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem("🏠", "Home", true)
        NavItem("🧭", "Moments", false, onMomentsClick)

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onMomentsClick() },
            contentAlignment = Alignment.Center
        ) {
            Text("▣", color = MaterialTheme.colorScheme.tertiary, fontSize = 24.sp)
        }

        NavItem("🧾", "Activity", false, onActivityClick)
        NavItem("👤", "Account", false, onAccountClick)
    }
}

@Composable
fun NavItem(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Text(emoji, fontSize = 22.sp)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}