package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChatHistory
import com.example.data.MovieRecap
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieRecapApp(viewModel: MovieViewModel) {
    val recaps by viewModel.filteredRecaps.collectAsState()
    val selectedRecap by viewModel.selectedRecap.collectAsState()
    
    var activeMainTab by remember { mutableStateOf("Explore") } // "Explore", "Watchlist", "Favorites"
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalBg,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeMainTab == "Explore",
                    onClick = { activeMainTab = "Explore" },
                    icon = { Icon(Icons.Default.Movie, contentDescription = "Explore") },
                    label = { Text("အလည်အပတ်") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CinemaRed,
                        indicatorColor = CinemaRed,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
                NavigationBarItem(
                    selected = activeMainTab == "Watchlist",
                    onClick = { activeMainTab = "Watchlist" },
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Watchlist") },
                    label = { Text("စာရင်း") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CinemaRed,
                        indicatorColor = CinemaRed,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
                NavigationBarItem(
                    selected = activeMainTab == "Favorites",
                    onClick = { activeMainTab = "Favorites" },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    label = { Text("အကြိုက်ဆုံး") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CinemaRed,
                        indicatorColor = CinemaRed,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
            }
        },
        containerColor = CharcoalBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen content switcher
            Column(modifier = Modifier.fillMaxSize()) {
                if (activeMainTab == "Explore") {
                    ExploreScreen(
                        viewModel = viewModel,
                        recaps = recaps,
                        onMovieClick = { id -> viewModel.selectRecap(id) }
                    )
                } else {
                    val filteredList = if (activeMainTab == "Watchlist") {
                        recaps.filter { it.isInWatchlist }
                    } else {
                        recaps.filter { it.isFavorite }
                    }
                    LibraryScreen(
                        title = if (activeMainTab == "Watchlist") "Watchlist (ကြည့်ရန် စာရင်း)" else "Favorites (အကြိုက်ဆုံး ရုပ်ရှင်များ)",
                        emptyText = if (activeMainTab == "Watchlist") "ကြည့်ရှုရန် စာရင်းသွင်းထားသော ရုပ်ရှင် မရှိသေးပါ။" else "အကြိုက်ဆုံးအဖြစ် သတ်မှတ်ထားသော ရုပ်ရှင် မရှိသေးပါ။",
                        movies = filteredList,
                        onMovieClick = { id -> viewModel.selectRecap(id) },
                        viewModel = viewModel
                    )
                }
            }

            // Slide-up immersive detail view
            AnimatedVisibility(
                visible = selectedRecap != null,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(350)) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut()
            ) {
                selectedRecap?.let { recap ->
                    MovieDetailSheet(
                        recap = recap,
                        viewModel = viewModel,
                        onClose = { viewModel.selectRecap(null) }
                    )
                }
            }
        }
    }
}

@Composable
fun ExploreScreen(
    viewModel: MovieViewModel,
    recaps: List<MovieRecap>,
    onMovieClick: (String) -> Unit
) {
    val genres = listOf("All", "Action", "Sci-Fi", "Horror", "Drama", "Fantasy")
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedGenre by viewModel.selectedGenre.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // Hero Banner Item
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.movie_hero_banner),
                    contentDescription = "Hero Cinema Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CharcoalBg),
                                startY = 100f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Burmese Movie Recap",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "ရုပ်ရှင်တိုများ၏ အကောင်းဆုံး ဇာတ်လမ်းအနှစ်ချုပ် သုံးသပ်ချက်များ",
                        fontSize = 14.sp,
                        color = TextGray
                    )
                }
            }
        }

        // Search and Filter Sticky Area
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Search Input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("ရုပ်ရှင် သို့မဟုတ် အမျိုးအစား ရှာဖွေပါ...", color = TextGray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon", tint = CinemaRed) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CinemaRed,
                        unfocusedBorderColor = BorderGray,
                        focusedContainerColor = CardCharcoal,
                        unfocusedContainerColor = CardCharcoal,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("movie_search_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category scroll Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(genres) { genre ->
                        val isSelected = selectedGenre == genre
                        val btnBgColor = if (isSelected) CinemaRed else CardCharcoal
                        val btnTextColor = if (isSelected) Color.White else TextGray
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(btnBgColor)
                                .clickable { viewModel.setSelectedGenre(genre) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (genre == "All") "အားလုံး" else genre,
                                color = btnTextColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Movie List Section
        if (recaps.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Movie,
                        contentDescription = "No Movies",
                        tint = TextGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "ရှာဖွေမှုနှင့် ကိုက်ညီသော ရုပ်ရှင်မရှိသေးပါ။",
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(recaps) { recap ->
                MovieRecapCard(
                    recap = recap,
                    onClick = { onMovieClick(recap.id) },
                    onFavoriteToggle = { viewModel.toggleFavorite(recap) },
                    onWatchlistToggle = { viewModel.toggleWatchlist(recap) }
                )
            }
        }
        
        // Bottom Spacer
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MovieRecapCard(
    recap: MovieRecap,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onWatchlistToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardCharcoal),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() }
            .testTag("movie_card_${recap.id}"),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Poster thumbnail
            AsyncImage(
                model = recap.thumbnailUrl,
                contentDescription = "${recap.title} Poster",
                modifier = Modifier
                    .size(90.dp, 130.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Text Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = recap.title,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = recap.originalTitle,
                        color = TextGray,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Badges row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Genre Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CinemaRed.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(recap.genre, color = CinemaRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        // Rating Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Rating Star", tint = CinemaGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(recap.rating.toString(), color = CinemaGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Length Badge
                        Text("•  ${recap.duration}", color = TextGray, fontSize = 11.sp)
                    }
                }

                Text(
                    text = recap.summary,
                    color = TextGray,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onWatchlistToggle,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (recap.isInWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Watchlist toggle",
                            tint = if (recap.isInWatchlist) CinemaRed else TextGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onFavoriteToggle,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (recap.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite toggle",
                            tint = if (recap.isFavorite) CinemaRed else TextGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(
    title: String,
    emptyText: String,
    movies: List<MovieRecap>,
    onMovieClick: (String) -> Unit,
    viewModel: MovieViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (movies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = "No Saved Items",
                        tint = TextGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = emptyText,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(movies) { movie ->
                    MovieRecapCard(
                        recap = movie,
                        onClick = { onMovieClick(movie.id) },
                        onFavoriteToggle = { viewModel.toggleFavorite(movie) },
                        onWatchlistToggle = { viewModel.toggleWatchlist(movie) }
                    )
                }
            }
        }
    }
}

@Composable
fun MovieDetailSheet(
    recap: MovieRecap,
    viewModel: MovieViewModel,
    onClose: () -> Unit
) {
    var activeSubTab by remember { mutableStateOf("Read") } // "Read", "Analyze", "Chat", "Notes"
    
    // Auto trigger analysis if switching to analyze tab
    LaunchedEffect(activeSubTab) {
        if (activeSubTab == "Analyze") {
            viewModel.analyzeRecap(recap)
        }
    }

    Surface(
        color = CharcoalBg,
        modifier = Modifier
            .fillMaxSize()
            .testTag("movie_detail_pane")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Immersive Header Poster Image View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = recap.thumbnailUrl,
                    contentDescription = "${recap.title} Backdrop",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CharcoalBg),
                                startY = 150f
                            )
                        )
                )

                // Toolbar overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 8.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back arrow button",
                            tint = Color.White
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { viewModel.toggleWatchlist(recap) },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (recap.isInWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Watchlist details toggle",
                                tint = if (recap.isInWatchlist) CinemaRed else Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { viewModel.toggleFavorite(recap) },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (recap.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite details toggle",
                                tint = if (recap.isFavorite) CinemaRed else Color.White
                            )
                        }
                    }
                }

                // Play recap button center overlays
                SimulatedVideoPlayer(
                    recap = recap,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 40.dp)
                )
            }

            // Info Details Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = recap.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "${recap.originalTitle}  •  ${recap.year}  •  ${recap.duration}",
                    color = TextGray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Custom Tab Row
                ScrollableTabRow(
                    selectedTabIndex = when(activeSubTab) {
                        "Read" -> 0
                        "Analyze" -> 1
                        "Chat" -> 2
                        else -> 3
                    },
                    containerColor = CharcoalBg,
                    contentColor = CinemaRed,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            color = CinemaRed,
                            modifier = Modifier.tabIndicatorOffset(tabPositions[when(activeSubTab) {
                                "Read" -> 0
                                "Analyze" -> 1
                                "Chat" -> 2
                                else -> 3
                            }])
                        )
                    }
                ) {
                    Tab(
                        selected = activeSubTab == "Read",
                        onClick = { activeSubTab = "Read" },
                        text = { Text("ဇာတ်လမ်းဖတ်ရန်", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeSubTab == "Analyze",
                        onClick = { activeSubTab = "Analyze" },
                        text = { Text("Gemini သုံးသပ်ချက်", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeSubTab == "Chat",
                        onClick = { activeSubTab = "Chat" },
                        text = { Text("AI ရုပ်ရှင်ဆွေးနွေးခန်း", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeSubTab == "Notes",
                        onClick = { activeSubTab = "Notes" },
                        text = { Text("မှတ်စုများ", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub Tab Screen Layout switcher
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                when(activeSubTab) {
                    "Read" -> ReadingTab(recap)
                    "Analyze" -> AnalysisTab(viewModel, recap)
                    "Chat" -> ChatTab(viewModel, recap)
                    "Notes" -> NotesTab(viewModel, recap)
                }
            }
        }
    }
}

@Composable
fun SimulatedVideoPlayer(recap: MovieRecap, modifier: Modifier = Modifier) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentProgress by remember { mutableFloatStateOf(0f) }
    var isMuted by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Control ticking loop
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isPlaying && currentProgress < 1f) {
                delay(300)
                currentProgress += 0.01f
                if (currentProgress >= 1f) {
                    currentProgress = 0f
                    isPlaying = false
                }
            }
        }
    }

    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(8.dp)
            .width(220.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { isPlaying = !isPlaying }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause Button",
                    tint = CinemaRed,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = if (isPlaying) "ဗီဒီယို Recap ဖွင့်နေသည်..." else "Recap ဖွင့်မည်",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { isMuted = !isMuted }) {
                Icon(
                    imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                    contentDescription = "Mute Volume Button",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Progress Slider
        Slider(
            value = currentProgress,
            onValueChange = { currentProgress = it },
            colors = SliderDefaults.colors(
                thumbColor = CinemaRed,
                activeTrackColor = CinemaRed,
                inactiveTrackColor = Color.DarkGray
            ),
            modifier = Modifier
                .height(16.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        )
    }
}

@Composable
fun ReadingTab(recap: MovieRecap) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        // Burmese synopsis badge card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardCharcoal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Synopsis Icon",
                    tint = CinemaRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = recap.summary,
                    color = TextWhite,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Plot heading
        Text(
            text = "🎬 အပြည့်အစုံ ဖတ်ရှုရန် (Full Plot Recap)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = CinemaGold
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        // Recap paragraphs
        Text(
            text = recap.fullRecap,
            color = TextWhite,
            fontSize = 15.sp,
            lineHeight = 26.sp,
            textAlign = TextAlign.Justify,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AnalysisTab(viewModel: MovieViewModel, recap: MovieRecap) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        if (viewModel.isAnalyzing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = CinemaRed)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Gemini AI က ဇာတ်လမ်းကို အသေးစိတ် သုံးသပ်ပေးနေပါတယ်...", color = TextGray, fontSize = 13.sp)
            }
        } else {
            if (viewModel.analysisText.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Feature icon",
                        tint = CinemaGold,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Gemini AI ကို အသုံးပြုပြီး ဇာတ်လမ်းအနှစ်ချုပ်၊ ဇာတ်ကောင်နောက်ခံနဲ့ ဇာတ်သိမ်းပိုင်း လျှို့ဝှက်ချက်တွေကို အသေးစိတ် သုံးသပ်ချက် ရယူပါ!",
                        color = TextWhite,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.analyzeRecap(recap) },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AutoAwesome icon")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini ဖြင့် ဇာတ်လမ်းဆန်းစစ်မည်", color = Color.White)
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardCharcoal),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI icon", tint = CinemaGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gemini AI ဇာတ်လမ်းသုံးသပ်ချက်", color = CinemaGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            IconButton(onClick = { viewModel.analyzeRecap(recap) }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh analysis", tint = TextGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = BorderGray)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Render markdown or paragraphs
                        Text(
                            text = viewModel.analysisText,
                            color = TextWhite,
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatTab(viewModel: MovieViewModel, recap: MovieRecap) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to latest message
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Chat List Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (chatHistory.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Empty chat",
                        tint = TextGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${recap.title} နဲ့ ပတ်သက်ပြီး သိချင်တာတွေကို Gemini AI ကို တိုက်ရိုက် မေးမြန်းဆွေးနွေးနိုင်ပါတယ်။",
                        color = TextGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chatHistory) { chat ->
                        val isUser = chat.sender == "user"
                        val bubbleBgColor = if (isUser) CinemaRed else CardCharcoal
                        val align = if (isUser) Alignment.End else Alignment.Start
                        
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = align
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .background(bubbleBgColor)
                                    .border(
                                        1.dp, 
                                        if (isUser) Color.Transparent else BorderGray, 
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .padding(12.dp)
                                    .widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = chat.message,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            Text(
                                text = if (isUser) "ကျွန်ုပ်" else "ရုပ်ရှင်သုံးသပ်သူ AI",
                                color = TextGray,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                            )
                        }
                    }

                    if (viewModel.isChatLoading) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CinemaRed, strokeWidth = 2.dp)
                                Text("AI စာစီနေပါသည်...", color = TextGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Action controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.clearChat(recap.id) },
                colors = IconButtonDefaults.iconButtonColors(containerColor = CardCharcoal),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .size(48.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Clear conversation history", tint = TextGray)
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("AI ကို တစ်ခုခု မေးကြည့်ပါ...", color = TextGray, fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinemaRed,
                    unfocusedBorderColor = BorderGray,
                    focusedContainerColor = CardCharcoal,
                    unfocusedContainerColor = CardCharcoal,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        viewModel.sendChatMessage(recap.id, recap.title, messageText)
                        messageText = ""
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(containerColor = CinemaRed),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .size(48.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send message Button", tint = Color.White)
            }
        }
    }
}

@Composable
fun NotesTab(viewModel: MovieViewModel, recap: MovieRecap) {
    var noteInput by remember { mutableStateOf(recap.userNote) }
    var ratingInput by remember { mutableFloatStateOf(recap.userRating) }
    val scope = rememberCoroutineScope()
    var savedSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        Text(
            text = "✍️ ကိုယ်ပိုင် ဇာတ်လမ်းမှတ်စုနှင့် အဆင့်သတ်မှတ်ချက်",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = CinemaGold
        )
        
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CardCharcoal),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Interactive rating stars
                Text("သင့်အဆင့်သတ်မှတ်ချက် (Your Rating):", color = TextWhite, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..5) {
                        val isStarred = ratingInput >= i
                        IconButton(
                            onClick = { ratingInput = i.toFloat() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Star $i",
                                tint = if (isStarred) CinemaGold else TextGray,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(${ratingInput.toInt()}/5 Stars)",
                        color = CinemaGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom written review
                Text("ကိုယ်ပိုင်သုံးသပ်ချက် မှတ်စု (Review Note):", color = TextWhite, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("ဒီဇာတ်လမ်းနဲ့ ပတ်သက်ပြီး သင်ထင်မြင်ယူဆတာတွေကို အမှတ်တရ ရေးသားထားလိုက်ပါ...", color = TextGray, fontSize = 13.sp) },
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("movie_review_note_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CinemaRed,
                        unfocusedBorderColor = BorderGray,
                        focusedContainerColor = CharcoalBg,
                        unfocusedContainerColor = CharcoalBg,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Save button
                Button(
                    onClick = {
                        viewModel.saveUserNoteAndRating(recap, noteInput, ratingInput)
                        scope.launch {
                            savedSuccess = true
                            delay(2000)
                            savedSuccess = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = "Edit note Icon")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("မှတ်စု သိမ်းဆည်းမည်", color = Color.White)
                }

                AnimatedVisibility(visible = savedSuccess) {
                    Text(
                        text = "မှတ်စု သိမ်းဆည်းပြီးပါပြီ! (Saved Successfully)",
                        color = Color.Green,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
