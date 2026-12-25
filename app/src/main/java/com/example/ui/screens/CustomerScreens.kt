package com.example.ui.screens

import com.example.BuildConfig
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.MainViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState

// Primary Brand Color System
val MercuryRed = Color(0xFFC62828)
val LightGrey = Color(0xFFF5F5F5)
val Slate900 = Color(0xFF0F172A)
val Slate600 = Color(0xFF475569)
val Slate200 = Color(0xFFE2E8F0)
val Slate100 = Color(0xFFF1F5F9)
val SoftBG = Color(0xFFF8FAFC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    viewModel: MainViewModel,
    onNavigateToProducts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val content by viewModel.appContent.collectAsState()
    val comments by viewModel.approvedComments.collectAsState()
    val products by viewModel.allProducts.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Hero Section (Premium Editorial Banner)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = com.example.utils.ImageUtils.getCoilModel(content?.heroBannerUrl?.ifEmpty { "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format" }
                        ?: "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format"),
                    contentDescription = "Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Translucent Crimson Red Overlay matching Tailwind's high-fashion red palette
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MercuryRed.copy(alpha = 0.88f), MercuryRed.copy(alpha = 0.75f))
                            )
                        )
                )

                // Overlapping decorative ambient white circle shapes mimicking Design HTML geometry
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 60.dp, y = (-60).dp)
                        .size(170.dp)
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-30).dp, y = 30.dp)
                        .size(110.dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                )

                // Content inside Hero
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PREMIUM GOODS SELECTION",
                        color = Color(0xFFFFEBEE),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val heroTitleText = (content?.heroTitle ?: "PT Kimia Makmur Jaya")
                        .replace("PT Dian Merkuri Sejahtera", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("PT. Dian Merkuri Sejahtera", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("Dian Merkuri Sejahtera", "Kimia Makmur Jaya", ignoreCase = true)
                        .replace("PT Dian Merkuri", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("PT. Dian Merkuri", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("Dian Merkuri", "Kimia Makmur Jaya", ignoreCase = true)
                    Text(
                        text = heroTitleText.uppercase(),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = content?.heroSubtitle ?: "Mitra terpercaya untuk produk berkualitas.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onNavigateToProducts,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MercuryRed),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("hero_belanja_sekarang_button")
                    ) {
                        Text("Belanja Sekarang", color = MercuryRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Featured Products Carousel Header
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PRODUK UNGGULAN",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Slate900,
                        letterSpacing = (-0.5).sp
                    )
                    TextButton(
                        onClick = onNavigateToProducts,
                        colors = ButtonDefaults.textButtonColors(contentColor = MercuryRed)
                    ) {
                        Text("LIHAT SEMUA", fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 0.5.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(products.take(6)) { p ->
                        CompactProductCard(product = p, onProductClick = { onNavigateToProducts() })
                    }
                }
            }
        }

        // About Us Container Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBG),
                border = BorderStroke(1.dp, Slate200),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Business,
                            contentDescription = "Business Logo",
                            tint = MercuryRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TENTANG KAMI",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Slate900,
                            letterSpacing = (-0.5).sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val aboutText = (content?.aboutUsText
                        ?: "PT Kimia Makmur Jaya berkomitmen menyajikan produk berkualitas tinggi dengan integritas profesional, proses kerja yang bersih, serta inovasi yang berani di pasar Indonesia.")
                        .replace("PT Dian Merkuri Sejahtera", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("PT. Dian Merkuri Sejahtera", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("Dian Merkuri Sejahtera", "Kimia Makmur Jaya", ignoreCase = true)
                        .replace("PT Dian Merkuri", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("PT. Dian Merkuri", "PT Kimia Makmur Jaya", ignoreCase = true)
                        .replace("Dian Merkuri", "Kimia Makmur Jaya", ignoreCase = true)
                    Text(
                        text = aboutText,
                        fontSize = 14.sp,
                        color = Slate600,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Testimonials Section
        item {
            Column(modifier = Modifier.padding(all = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.RateReview,
                        contentDescription = "Testimonials",
                        tint = MercuryRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TESTIMONIAL PELANGGAN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Slate900,
                        letterSpacing = (-0.5).sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (comments.isEmpty()) {
                    Text(
                        text = "Belum ada ulasan terverifikasi.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(comments) { comment ->
                            TestimonialCard(comment)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TestimonialCard(comment: Comment) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(150.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(MercuryRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = comment.name.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = comment.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate900
                        )
                    }
                    Row {
                        repeat(comment.rating) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = comment.text,
                    fontSize = 13.sp,
                    color = Slate600,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "Ulasan Terverifikasi",
                fontSize = 10.sp,
                color = Color(0xFF388E3C),
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun CompactProductCard(product: Product, onProductClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onProductClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                AsyncImage(
                    model = com.example.utils.ImageUtils.getCoilModel(product.imageUrl),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (product.stock == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Stok Habis", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = Slate900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rp ${String.format("%,.0f", product.price)}",
                    color = MercuryRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (product.stock > 0) Color(0xFF388E3C) else Color.Gray, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Stok: ${product.stock}",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsCatalogScreen(
    viewModel: MainViewModel,
    onBuyNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.filteredProducts.collectAsState(initial = emptyList())
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val categories = listOf("Semua", "Merkuri")

    var selectedProductForDetail by remember { mutableStateOf<Product?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // High Contrast Editorial Branded Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "KATALOG PRODUK",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Slate900,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pilih dari jajaran produk pilihan kualitas terbaik kami",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }

        // Category Hub with Capsule Pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedCategory.value = category },
                    label = { 
                        Text(
                            text = category.uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ) 
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Slate900,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = Slate600
                    ),
                    border = null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .testTag("filter_chip_$category")
                        .then(
                            if (!isSelected) Modifier.border(1.dp, Slate200, RoundedCornerShape(12.dp))
                            else Modifier
                        )
                )
            }
        }

        // Product Grid List
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Inventory2, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Produk tidak ditemukan", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(products) { p ->
                    ProductCardGrid(product = p, onProductClick = { selectedProductForDetail = p })
                }
            }
        }
    }

    // Product Detail Popup Dialog
    selectedProductForDetail?.let { product ->
        ProductDetailDialog(
            product = product,
            viewModel = viewModel,
            onDismiss = { selectedProductForDetail = null },
            onBuyNow = onBuyNow
        )
    }
}

@Composable
fun ProductCardGrid(product: Product, onProductClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onProductClick)
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                AsyncImage(
                    model = com.example.utils.ImageUtils.getCoilModel(product.imageUrl),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (product.stock == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Stok Habis", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Slate900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rp ${String.format("%,.0f", product.price)}",
                    color = MercuryRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (product.stock > 0) Color(0xFF388E3C) else Color.Gray, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Stok: ${product.stock}",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailDialog(
    product: Product,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onBuyNow: () -> Unit
) {
    val loggedInUser by viewModel.currentUser.collectAsState()
    var purchaseQty by remember { mutableStateOf(1) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(6.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate200),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                val images = listOf(product.imageUrl, product.imageUrl2, product.imageUrl3).filter { it.isNotBlank() }
                val imageUrls = if (images.isEmpty()) listOf(product.imageUrl) else images
                val pagerState = rememberPagerState(pageCount = { imageUrls.size })

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        AsyncImage(
                            model = com.example.utils.ImageUtils.getCoilModel(imageUrls[page]),
                            contentDescription = "Image detail slide ${page + 1}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (imageUrls.size > 1) {
                        Row(
                            Modifier
                                .wrapContentSize()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(imageUrls.size) { iteration ->
                                val color = if (pagerState.currentPage == iteration) Color.White else Color.White.copy(alpha = 0.5f)
                                val size = if (pagerState.currentPage == iteration) 8.dp else 6.dp
                                Box(
                                    modifier = Modifier
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .size(size)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }

                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = product.name,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = Slate900,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kategori: ${product.category}".uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Rp ${String.format("%,.0f", product.price)}",
                        color = MercuryRed,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Tersedia: ${product.stock} unit", fontSize = 13.sp, color = Slate600, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Slate200)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "DESKRIPSI PRODUK",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = Slate900,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = product.description,
                        fontSize = 13.sp,
                        color = Slate600,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (product.stock > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftBG, RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "JUMLAH PEMBELIAN",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = Slate600,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Subtotal: Rp ${String.format("%,.0f", product.price * purchaseQty)}",
                                    color = MercuryRed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (purchaseQty > 1) purchaseQty-- },
                                    modifier = Modifier.size(32.dp).testTag("qty_decrease_btn")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurang", tint = MercuryRed, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = purchaseQty.toString(),
                                    color = Slate900,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp).testTag("qty_display_text")
                                )
                                IconButton(
                                    onClick = { if (purchaseQty < product.stock) purchaseQty++ },
                                    modifier = Modifier.size(32.dp).testTag("qty_increase_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = MercuryRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Buttons
                    if (product.stock == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("Stok Habis", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            
                            val uriHandler = LocalUriHandler.current
                            Button(
                                onClick = {
                                    val message = "Halo Kimia Makmur Jaya, saya mau tanya apakah produk *${product.name}* yang sedang habis akan segera restock?"
                                    val encodedMsg = java.net.URLEncoder.encode(message, "UTF-8")
                                    uriHandler.openUri("https://wa.me/6283835983750?text=$encodedMsg")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Tanya Stok via WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // "Beli Sekarang" (Buy Now)
                            Button(
                                onClick = {
                                    viewModel.addToCart(product, purchaseQty)
                                    onDismiss()
                                    onBuyNow()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("detail_buy_now_button")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Beli Sekarang", color = Color.White, fontWeight = FontWeight.Black)
                            }

                            // Secondary buttons row: Cart & WhatsApp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // "Masukkan Keranjang" (Add to Cart)
                                OutlinedButton(
                                    onClick = {
                                        viewModel.addToCart(product, purchaseQty)
                                        viewModel.uiMessage.value = "Ditambahkan ke keranjang!"
                                    },
                                    border = BorderStroke(1.5.dp, MercuryRed),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MercuryRed),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("detail_add_to_cart_button")
                                ) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Keranjang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                // "Tanya via WhatsApp"
                                val uriHandler = LocalUriHandler.current
                                Button(
                                    onClick = {
                                        val message = "Halo Kimia Makmur Jaya, saya ingin bertanya tentang produk *${product.name}* (" + "Rp ${String.format("%,.0f", product.price)}" + ")"
                                        val encodedMsg = java.net.URLEncoder.encode(message, "UTF-8")
                                        uriHandler.openUri("https://wa.me/6283835983750?text=$encodedMsg")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("detail_whatsapp_button")
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PesananAndCartScreen(
    viewModel: MainViewModel,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loggedInUser by viewModel.currentUser.collectAsState()
    val cartItems by viewModel.cart.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val appContent by viewModel.appContent.collectAsState()
    val focusManager = LocalFocusManager.current

    var activeTabIsCart by remember { mutableStateOf(true) }
    var mockProofUploadedOrderId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeTabIsCart) {
        if (!activeTabIsCart && loggedInUser != null) {
            viewModel.syncOrders()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Branded Pill tab switcher row matching Bold Typography theme
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .background(Slate100, RoundedCornerShape(32.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (activeTabIsCart) Slate900 else Color.Transparent)
                    .clickable { activeTabIsCart = true }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "KERANJANG",
                    color = if (activeTabIsCart) Color.White else Slate600,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (!activeTabIsCart) Slate900 else Color.Transparent)
                    .clickable { activeTabIsCart = false }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PESANAN SAYA",
                    color = if (!activeTabIsCart) Color.White else Slate600,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }

        if (activeTabIsCart) {
            // CART VIEW
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.RemoveShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Keranjang Kosong", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Slate900)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Tambahkan produk premium kami ke keranjangbelanjamu.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                val totalPrice = cartItems.map { it.key.price * it.value }.sum()
                val shippingFee by viewModel.shippingFee.collectAsState()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .imePadding()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        items(cartItems.keys.toList()) { p ->
                            val qty = cartItems[p] ?: 1
                            CartItemRow(product = p, quantity = qty, viewModel = viewModel)
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SoftBG),
                                border = BorderStroke(1.dp, Slate200),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Subtotal Produk
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "SUBTOTAL PRODUK",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate600
                                )
                                Text(
                                    "Rp ${String.format("%,.0f", totalPrice)}",
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Biaya Pengiriman
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "BIAYA PENGIRIMAN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate600
                                )
                                Text(
                                    if (shippingFee > 0) "Rp ${String.format("%,.0f", shippingFee)}" else "Gratis",
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = Slate200)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Total Tagihan
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "TOTAL PEMBAYARAN",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Slate600,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    "Rp ${String.format("%,.0f", totalPrice + shippingFee)}",
                                    color = MercuryRed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            val bankChannels by viewModel.allBankChannels.collectAsState(initial = emptyList())
                            val activeBankChannels = remember(bankChannels) { bankChannels.filter { it.isActive } }
                            var selectedPaymentMethod by remember { mutableStateOf("Transfer Bank") }
                            var selectedBank by remember { mutableStateOf("") }

                            LaunchedEffect(activeBankChannels) {
                                if (selectedBank.isEmpty() && activeBankChannels.isNotEmpty()) {
                                    selectedBank = activeBankChannels.first().bankName
                                }
                            }
                            val isCod = appContent?.isCodEnabled ?: false
                            val isBank = appContent?.isTransferBankEnabled ?: true
                            var checkoutAddress by remember(loggedInUser?.address) { mutableStateOf(loggedInUser?.address ?: "") }

                            Text(
                                "METODE PEMBAYARAN",
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = Slate900,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (isBank) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clickable { selectedPaymentMethod = "Transfer Bank" }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = selectedPaymentMethod == "Transfer Bank",
                                            onClick = { selectedPaymentMethod = "Transfer Bank" },
                                            colors = RadioButtonDefaults.colors(selectedColor = MercuryRed)
                                        )
                                        Text("Transfer Bank", fontSize = 13.sp, color = Slate900, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (isCod) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clickable { selectedPaymentMethod = "COD" }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = selectedPaymentMethod == "COD",
                                            onClick = { selectedPaymentMethod = "COD" },
                                            colors = RadioButtonDefaults.colors(selectedColor = MercuryRed)
                                        )
                                        Text("COD (Bayar di Tempat)", fontSize = 13.sp, color = Slate900, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (selectedPaymentMethod == "Transfer Bank") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    "PILIH BANK TRANSFER",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = Slate600,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                if (activeBankChannels.isEmpty()) {
                                    Text(
                                        "Tidak ada rekening bank aktif saat ini.",
                                        fontSize = 12.sp,
                                        color = Color.Red,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        activeBankChannels.forEach { channel ->
                                            val isSelected = selectedBank == channel.bankName
                                            Box(
                                                modifier = Modifier
                                                    .width(135.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) MercuryRed.copy(alpha = 0.08f) else Color.White)
                                                    .border(
                                                        width = if (isSelected) 2.dp else 1.dp,
                                                        color = if (isSelected) MercuryRed else Slate200,
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { selectedBank = channel.bankName }
                                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    if (!channel.logoUrl.isNullOrEmpty()) {
                                                        AsyncImage(
                                                            model = com.example.utils.ImageUtils.getCoilModel(channel.logoUrl),
                                                            contentDescription = channel.bankName,
                                                            modifier = Modifier
                                                                .height(24.dp)
                                                                .padding(bottom = 2.dp),
                                                            contentScale = ContentScale.Fit
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Default.AccountBalance,
                                                            contentDescription = null,
                                                            tint = if (isSelected) MercuryRed else Color.Gray,
                                                            modifier = Modifier.size(20.dp).padding(bottom = 2.dp)
                                                        )
                                                    }
                                                    
                                                    Text(
                                                        text = channel.bankName,
                                                        color = if (isSelected) MercuryRed else Slate900,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 12.sp
                                                    )
                                                    Text(
                                                        text = "Transfer ${channel.bankName}",
                                                        color = if (isSelected) MercuryRed.copy(alpha = 0.8f) else Color.Gray,
                                                        fontSize = 9.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (loggedInUser != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "ALAMAT PENGIRIMAN",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Slate900,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = checkoutAddress,
                                    onValueChange = { checkoutAddress = it },
                                    placeholder = { Text("Masukkan alamat pengiriman lengkap...", fontSize = 13.sp) },
                                    singleLine = true,
                                    maxLines = 1,
                                    keyboardOptions = KeyboardOptions(
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { focusManager.clearFocus() }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("checkout_address_field"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Slate900,
                                        unfocusedTextColor = Slate900,
                                        focusedBorderColor = MercuryRed,
                                        unfocusedBorderColor = Slate200,
                                        focusedLabelColor = MercuryRed,
                                        unfocusedLabelColor = Slate600,
                                        cursorColor = Slate900
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (loggedInUser == null) {
                                        viewModel.uiMessage.value = "Silakan masuk terlebih dahulu untuk checkout"
                                        onNavigateToLogin()
                                    } else if (checkoutAddress.trim().isEmpty()) {
                                        viewModel.uiMessage.value = "Harap masukkan alamat pengiriman terlebih dahulu!"
                                    } else {
                                        viewModel.checkout(
                                            paymentMethod = selectedPaymentMethod,
                                            selectedBank = if (selectedPaymentMethod == "Transfer Bank") selectedBank else null,
                                            shippingAddress = checkoutAddress
                                        ) {
                                            activeTabIsCart = false
                                            viewModel.uiMessage.value = "Pemesanan Berhasil!"
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("checkout_button")
                            ) {
                                Text(
                                    if (loggedInUser == null) "MASUK SEBELUM BAYAR" else "CHECKOUT SEKARANG",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
} else {
    // ORDERS VIEW
    if (loggedInUser == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Belum Masuk", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Slate900)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Masuk untuk berbelanja & melihat pesanan",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onNavigateToLogin,
                            colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .minimumInteractiveComponentSize()
                                .testTag("login_redirect_button")
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("LOGIN / DAFTAR", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 0.5.sp)
                        }
                    }
                }
            } else {
                val userOrders = allOrders.filter { it.userEmail.lowercase().trim() == loggedInUser?.email?.lowercase()?.trim() }

                var isManualSyncing by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PESANAN SAYA (${userOrders.size})",
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = Slate600,
                        letterSpacing = 0.5.sp
                    )
                    
                    TextButton(
                        onClick = {
                            isManualSyncing = true
                            viewModel.syncOrders {
                                isManualSyncing = false
                                viewModel.uiMessage.value = "Data pesanan berhasil disinkronkan!"
                            }
                        },
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = if (isManualSyncing) MercuryRed else Slate900,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isManualSyncing) "MENYINKRONKAN..." else "SINKRONISASI",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = if (isManualSyncing) MercuryRed else Slate900,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                if (userOrders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Receipt, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Belum Ada Pesanan", fontWeight = FontWeight.Black, color = Slate900, fontSize = 16.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(userOrders) { order ->
                            UserOrderCard(
                                order = order,
                                appContent = appContent,
                                viewModel = viewModel,
                                isUploadedProof = mockProofUploadedOrderId == order.id,
                                onUploadProofMock = {
                                    mockProofUploadedOrderId = order.id
                                    viewModel.uiMessage.value = "Bukti pembayaran berhasil diunggah! Menunggu konfirmasi admin."
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(product: Product, quantity: Int, viewModel: MainViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = com.example.utils.ImageUtils.getCoilModel(product.imageUrl),
                contentDescription = product.name,
                modifier = Modifier
                    .size(65.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Slate900)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Rp ${String.format("%,.0f", product.price)}", color = MercuryRed, fontSize = 13.sp, fontWeight = FontWeight.Black)
            }
            
            // Quantity picker blocks
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.removeFromCart(product) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurang", tint = MercuryRed, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = quantity.toString(),
                    color = Slate900,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                IconButton(
                    onClick = { viewModel.addToCart(product) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = MercuryRed, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = { viewModel.deleteFromCart(product) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Slate600, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun UserOrderCard(
    order: Order,
    appContent: AppContent?,
    viewModel: MainViewModel,
    isUploadedProof: Boolean,
    onUploadProofMock: () -> Unit
) {
    val bankChannels by viewModel.allBankChannels.collectAsState(initial = emptyList())
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                val dataUrl = com.example.utils.ImageUtils.uriToCompressedBase64(context, uri)
                if (dataUrl != null) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        viewModel.uploadPaymentProof(order.id, dataUrl)
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "ID: ${order.id}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Slate900)
                
                // Branded Status Pills
                val statusColor = when (order.status) {
                    "Pending" -> Color(0xFFF57C00)
                    "Dibayar" -> Color(0xFF388E3C)
                    "Dikirim" -> Color(0xFF1976D2)
                    "Dibatalkan" -> Color(0xFFD32F2F)
                    else -> Color.DarkGray
                }
                Box(
                    modifier = Modifier
                        .background(statusColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(order.status.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 9.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = order.itemsJson, fontSize = 13.sp, color = Slate600, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TOTAL", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                Text(
                    "Rp ${String.format("%,.0f", order.totalPrice)}",
                    fontWeight = FontWeight.Black,
                    color = MercuryRed,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Slate100)
            Spacer(modifier = Modifier.height(12.dp))

            // Details for Bank transfer payment options
            if (order.paymentMethod == "Transfer Bank" && order.status == "Pending") {
                Text("DETAIL TRANSAKSI PEMBAYARAN:", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Slate900, letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LightGrey, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        val currentBank = order.selectedBank ?: "BCA"
                        val matchedChannel = bankChannels.find { it.bankName.lowercase() == currentBank.lowercase() }
                        val accNo = matchedChannel?.accountNo ?: if (currentBank == "Mandiri") (appContent?.mandiriAccountNo ?: "1370098765432") else (appContent?.bcaAccountNo ?: "1234567890")
                        val accName = matchedChannel?.accountName ?: if (currentBank == "Mandiri") (appContent?.mandiriAccountName ?: "PT Kimia Makmur Jaya") else (appContent?.bcaAccountName ?: "PT Kimia Makmur Jaya")

                        Text("Jumlah transfer: Rp ${String.format("%,.0f", order.totalPrice)}", fontWeight = FontWeight.Black, color = MercuryRed, fontSize = 13.sp)
                        Text("Bank: Bank $currentBank", fontSize = 12.sp, color = Slate900, fontWeight = FontWeight.Bold)
                        Text("No. Rekening: $accNo", fontSize = 12.sp, color = Slate900, fontWeight = FontWeight.Bold)
                        Text("Atas Nama: $accName", fontSize = 12.sp, color = Slate900, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Harap bayar sesuai jumlah tersebut diatas, lalu konfirmasi dengan cara upload bukti transfer dibawah ini.",
                            fontSize = 11.sp,
                            color = Slate600,
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // QRIS Section
                if (order.qrisImageUrl.isNullOrEmpty()) {
                    if (order.qrisRequested) {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Slate100),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.HourglassEmpty, contentDescription = null, modifier = Modifier.size(16.dp), tint = Slate600)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("MENUNGGU QRIS DARI ADMIN...", fontSize = 11.sp, color = Slate600, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.requestQrisCustomer(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("request_qris_button_${order.id}")
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = null, tint = Slate900)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("REQUEST KODE QRIS", color = Slate900, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 0.5.sp)
                        }
                    }
                } else {
                    Text("PINDAI KODE QRIS UNTUK MEMBAYAR:", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Slate900, letterSpacing = 0.5.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                model = com.example.utils.ImageUtils.getCoilModel(order.qrisImageUrl),
                                contentDescription = "QRIS Code",
                                modifier = Modifier
                                    .size(180.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("QRIS Code Siap Dipindai!", color = Color(0xFF388E3C), fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Upload Proof segment
                Text("BUKTI PEMBAYARAN", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Slate900, letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Sudah melunasi pembayaran? Unggah bukti agar pesanan dikonfirmasi.", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                if (order.paymentProofUrl != null || isUploadedProof) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(16.dp))
                            .border(BorderStroke(1.dp, Color(0xFFC8E6C9)), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF388E3C), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Bukti Bayar Sukses Terunggah! (Pending)", color = Color(0xFF388E3C), fontSize = 13.sp, fontWeight = FontWeight.Black)
                            }
                            if (order.paymentProofUrl != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                AsyncImage(
                                    model = com.example.utils.ImageUtils.getCoilModel(order.paymentProofUrl),
                                    contentDescription = "Bukti Pembayaran",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(LightGrey),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { filePickerLauncher.launch("image/*") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Slate200),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Slate600, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("UBAH BUKTI TRANSFER", color = Slate600, fontWeight = FontWeight.Black, fontSize = 11.sp)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { filePickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("upload_proof_button_${order.id}")
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("UPLOAD BUKTI TRANSFER", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 0.5.sp)
                    }
                }
            } else if (order.paymentMethod == "COD" && order.status == "Pending") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        "METODE COD (BAYAR DI TEMPAT):\nHarap siapkan dana tunai Rp ${String.format("%,.0f", order.totalPrice)} saat kurir melakukan pengantaran barang ke alamat Anda.",
                        fontSize = 12.sp,
                        color = Color(0xFFE65100),
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (order.status == "Dibatalkan") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Pesanan ini telah dibatalkan oleh Admin / Toko.",
                            fontSize = 12.sp,
                            color = Color(0xFFD32F2F),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SuccessCelebrationOverlay(
    message: String,
    subMessage: String,
    modifier: Modifier = Modifier
) {
    var startAnim by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    
    val opacity by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 400)
    )
    
    val blastProgress by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing)
    )

    LaunchedEffect(Unit) {
        startAnim = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.96f))
            .graphicsLayer(alpha = opacity)
            .clickable(enabled = false) {}, // Intercepts clicks
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                // Radial Blast Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2
                    val center = size / 2f
                    
                    // Draw expanding ring
                    if (blastProgress > 0f) {
                        drawCircle(
                            color = MercuryRed.copy(alpha = (1f - blastProgress) * 0.4f),
                            radius = radius * blastProgress,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                        )
                        
                        // Draw sparkling particles radiating outward
                        val numSparkles = 8
                        for (i in 0 until numSparkles) {
                            val angle = (i * (360f / numSparkles)) * (Math.PI / 180f)
                            val distance = radius * blastProgress * 0.9f
                            val x = center.width + (Math.cos(angle) * distance).toFloat()
                            val y = center.height + (Math.sin(angle) * distance).toFloat()
                            
                            drawCircle(
                                color = MercuryRed.copy(alpha = (1f - blastProgress)),
                                radius = 6.dp.toPx() * (1f - blastProgress),
                                center = androidx.compose.ui.geometry.Offset(x, y)
                            )
                        }
                    }
                }
                
                // Animated Checkmark Circle
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                        .background(MercuryRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success Checkmark",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Success Message text with spring fade-in
            AnimatedVisibility(
                visible = startAnim,
                enter = fadeIn() + expandVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = message,
                        color = Slate900,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subMessage,
                        color = Slate600,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LoginRegisterScreen(
    viewModel: MainViewModel,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isLoginMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    var errorMsg by remember { mutableStateOf<String?>(null) }
    
    // Animation success overlay state
    var showSuccessOverlay by remember { mutableStateOf(false) }
    var successOverlayText by remember { mutableStateOf("") }
    var successOverlaySubtext by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val handleAuthAction = {
        errorMsg = null
        if (email.isEmpty() || password.isEmpty() || (!isLoginMode && (name.isEmpty() || phone.isEmpty()))) {
            errorMsg = "Harap lengkapi isi formulir terlebih dahulu!"
        } else {
            if (isLoginMode) {
                viewModel.login(
                    email = email,
                    password = password,
                    onSuccess = {
                        successOverlayText = "Selamat Datang Kembali!"
                        successOverlaySubtext = "Login berhasil, sedang mengalihkan Anda..."
                        showSuccessOverlay = true
                        coroutineScope.launch {
                            kotlinx.coroutines.delay(2200)
                            showSuccessOverlay = false
                            onAuthSuccess()
                        }
                    },
                    onFailure = { errorMsg = it }
                )
            } else {
                viewModel.register(
                    name = name,
                    email = email,
                    phone = phone,
                    address = "",
                    password = password,
                    onSuccess = {
                        successOverlayText = "Registrasi Berhasil!"
                        successOverlaySubtext = "Akun Anda di PT Kimia Makmur Jaya telah terdaftar.\nAnda langsung masuk otomatis..."
                        showSuccessOverlay = true
                        coroutineScope.launch {
                            kotlinx.coroutines.delay(2500)
                            showSuccessOverlay = false
                            onAuthSuccess()
                        }
                    },
                    onFailure = { errorMsg = it }
                )
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Launcher logo box matching Bold head layout
            AsyncImage(
                model = com.example.R.drawable.mercury_logo_image,
                contentDescription = "Logo",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = (if (isLoginMode) "MASUK" else "DAFTAR AKUN").uppercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Slate900,
                letterSpacing = (-1).sp
            )
            Text(
                text = "PT Kimia Makmur Jaya",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 2.dp)
            )
            Text(
                text = if (isLoginMode) "Masuk untuk melanjutkan belanja dan cek order" else "Buat akun baru untuk bertransaksi secara aman",
                fontSize = 13.sp,
                color = Slate600,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(errorMsg!!, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // CUSTOM TEXT FIELDS WITH STRONG LABELS
            if (!isLoginMode) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    maxLines = 1,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Slate900,
                        unfocusedTextColor = Slate900,
                        focusedBorderColor = Slate900,
                        unfocusedBorderColor = Slate200,
                        focusedLabelColor = Slate900,
                        unfocusedLabelColor = Slate600,
                        cursorColor = Slate900
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Slate900,
                    unfocusedTextColor = Slate900,
                    focusedBorderColor = Slate900,
                    unfocusedBorderColor = Slate200,
                    focusedLabelColor = Slate900,
                    unfocusedLabelColor = Slate600,
                    cursorColor = Slate900
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!isLoginMode) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor Telepon") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Slate900,
                        unfocusedTextColor = Slate900,
                        focusedBorderColor = Slate900,
                        unfocusedBorderColor = Slate200,
                        focusedLabelColor = Slate900,
                        unfocusedLabelColor = Slate600,
                        cursorColor = Slate900
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        handleAuthAction()
                    }
                ),
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Slate900,
                    unfocusedTextColor = Slate900,
                    focusedBorderColor = Slate900,
                    unfocusedBorderColor = Slate200,
                    focusedLabelColor = Slate900,
                    unfocusedLabelColor = Slate600,
                    cursorColor = Slate900
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { handleAuthAction() },
                colors = ButtonDefaults.buttonColors(containerColor = Slate900), // Rich brutalist dark primary button
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(if (isLoginMode) "login_submit_button" else "register_submit_button")
            ) {
                Text(
                    text = if (isLoginMode) "MASUK" else "DAFTAR SEKARANG",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextButton(
                onClick = {
                    isLoginMode = !isLoginMode
                    errorMsg = null
                },
                colors = ButtonDefaults.textButtonColors(contentColor = MercuryRed),
                modifier = Modifier.testTag("auth_mode_toggle_button")
            ) {
                Text(
                    text = if (isLoginMode) "Belum punya akun? Registrasi disini" else "Sudah punya akun? Masuk langsung",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
        }

        // Fullscreen celebration overlay overlaying on top of Column
        if (showSuccessOverlay) {
            SuccessCelebrationOverlay(
                message = successOverlayText,
                subMessage = successOverlaySubtext
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AkunProfileScreen(
    viewModel: MainViewModel,
    onNavigateToLogin: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loggedInUser by viewModel.currentUser.collectAsState()
    val allComments by viewModel.allComments.collectAsState()
    val focusManager = LocalFocusManager.current

    val context = LocalContext.current
    val fcmToken = remember {
        val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        prefs.getString("fcm_token", "Mendapatkan fcm token...")
    }

    var showReviewsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        // High Contrast Brand Title Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "PROFIL SAYA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Slate900,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Info keanggotaan dan pengaturan akun personal",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }

        if (loggedInUser == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Outlined.AccountCircle, contentDescription = null, modifier = Modifier.size(72.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Belum Masuk", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Slate900)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Silakan masuk terlebih dahulu untuk mengelola profil.", color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onNavigateToLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .minimumInteractiveComponentSize()
                            .testTag("profile_login_redirect")
                    ) {
                        Text("LOGIN / DAFTAR", fontWeight = FontWeight.Black, color = Color.White, fontSize = 12.sp, letterSpacing = 0.5.sp)
                    }
                }
            }
        } else {
            val user = loggedInUser!!

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Profile Header card with striking design
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SoftBG),
                        border = BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(MercuryRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(user.name, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Slate900)
                                Text(user.email, color = Slate600, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                item {
                    var isEditingAddress by remember { mutableStateOf(false) }
                    var editedAddress by remember(user.address) { mutableStateOf(user.address) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(24.dp))
                            .border(1.dp, Slate200, RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Text("TELEPON", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                        Text(user.phone, color = Slate900, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ALAMAT PENGIRIMAN", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                            if (!isEditingAddress) {
                                Text(
                                    text = if (user.address.isEmpty()) "TAMBAH" else "UBAH",
                                    color = MercuryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .clickable { isEditingAddress = true }
                                        .padding(4.dp)
                                )
                            }
                        }
                        
                        if (isEditingAddress) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = editedAddress,
                                onValueChange = { editedAddress = it },
                                placeholder = { Text("Masukkan alamat pengiriman lengkap...", fontSize = 13.sp) },
                                singleLine = true,
                                maxLines = 1,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        viewModel.updateAddress(editedAddress)
                                        isEditingAddress = false
                                        focusManager.clearFocus()
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_address_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900,
                                    focusedBorderColor = MercuryRed,
                                    unfocusedBorderColor = Slate200,
                                    focusedLabelColor = MercuryRed,
                                    unfocusedLabelColor = Slate600,
                                    cursorColor = Slate900
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.updateAddress(editedAddress)
                                        isEditingAddress = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text("Simpan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        editedAddress = user.address
                                        isEditingAddress = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate600),
                                    border = BorderStroke(1.dp, Slate200),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text("Batal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = if (user.address.isEmpty()) "Alamat belum diatur. Klik TAMBAH untuk mengisi." else user.address,
                                color = if (user.address.isEmpty()) Color.Gray else Slate900,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showReviewsDialog = true }
                            .testTag("ulasan_trigger_card"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.RateReview, contentDescription = null, tint = MercuryRed)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Ulasan Saya", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Slate900)
                                    Text("Tulis ulasan barumu disini", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }

                if (user.isAdmin) {
                    item {
                        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                        val annotatedString = androidx.compose.ui.text.AnnotatedString(fcmToken ?: "Menunggu token...")
                        
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(24.dp))
                                .border(1.dp, Slate200, RoundedCornerShape(24.dp))
                                .padding(20.dp)
                        ) {
                            Text("INFO NOTIFIKASI (FCM DEVICE TOKEN)", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                    text = fcmToken ?: "Mendapatkan fcm token...",
                                    color = Slate600,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    clipboardManager.setText(annotatedString)
                                    viewModel.uiMessage.value = "FCM Token tersalin!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SALIN DEVICE TOKEN", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                item {
                    val appContentVal by viewModel.appContent.collectAsState(initial = null)
                    val hasNewUpdate = (appContentVal?.latestVersionCode ?: 0) > BuildConfig.VERSION_CODE
                    var isCheckingUpdate by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(24.dp))
                            .border(1.dp, Slate200, RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("VERSI APLIKASI", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            if (hasNewUpdate) {
                                Surface(
                                    color = MercuryRed.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "UPDATE TERSEDIA!",
                                        color = MercuryRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                isCheckingUpdate = true
                                viewModel.syncOrders {
                                    isCheckingUpdate = false
                                    val latestCode = appContentVal?.latestVersionCode ?: 0
                                    if (latestCode > BuildConfig.VERSION_CODE) {
                                        viewModel.updateDismissedForSession.value = false
                                        viewModel.uiMessage.value = "Pembaruan versi v${appContentVal?.latestVersionName} tersedia!"
                                    } else {
                                        viewModel.uiMessage.value = "Aplikasi Anda sudah versi paling baru (v${BuildConfig.VERSION_NAME})."
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, if (hasNewUpdate) MercuryRed else Slate600),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (hasNewUpdate) MercuryRed else Slate900),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .testTag("check_app_update_button")
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MercuryRed, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Memeriksa server...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (hasNewUpdate) "PERBARUI APLIKASI SEKARANG" else "PERIKSA PEMBARUAN APLIKASI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MercuryRed),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, tint = MercuryRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("KELUAR AKUN", color = MercuryRed, fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 0.5.sp)
                    }
                }

                // direct shortcut to admin dashboard (only visible if logged in as admin)
                if (user.email == "admin@mercury.shop") {
                    item {
                        Button(
                            onClick = onOpenAdminPanel,
                            colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("go_to_admin_panel_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("MASUK PANEL ADMIN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 0.5.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    // Write & View Reviews Dialog
    if (showReviewsDialog && loggedInUser != null) {
        UlasanDialog(
            viewModel = viewModel,
            user = loggedInUser!!,
            allComments = allComments,
            onDismiss = { showReviewsDialog = false }
        )
    }
}

@Composable
fun UlasanDialog(
    viewModel: MainViewModel,
    user: User,
    allComments: List<Comment>,
    onDismiss: () -> Unit
) {
    var ratingChosen by remember { mutableStateOf(5) }
    var commentText by remember { mutableStateOf("") }
    val userReviews = allComments.filter { it.name == user.name }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(10.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Slate200),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ULASAN SAYA", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Slate900, letterSpacing = 0.5.sp)
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate900)
                        }
                    }
                }

                // Input review form
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftBG, RoundedCornerShape(16.dp))
                            .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text("TULIS ULASAN BARU", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Slate900, letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Star selector component
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Bintang:", fontSize = 12.sp, color = Slate600, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            repeat(5) { i ->
                                val starIndex = i + 1
                                Icon(
                                    imageVector = if (starIndex <= ratingChosen) Icons.Default.Star else Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { ratingChosen = starIndex }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            label = { Text("Tulis komentar anda...") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("write_comment_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Slate900,
                                unfocusedTextColor = Slate900,
                                focusedBorderColor = Slate900,
                                unfocusedBorderColor = Slate200,
                                focusedLabelColor = Slate900,
                                unfocusedLabelColor = Slate600,
                                cursorColor = Slate900
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (commentText.isNotEmpty()) {
                                    viewModel.submitComment(ratingChosen, commentText)
                                    commentText = ""
                                } else {
                                    viewModel.uiMessage.value = "Tulis isi komentar terlebih dahulu!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_review_button")
                        ) {
                            Text("KIRIM ULASAN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 0.5.sp)
                        }
                    }
                }

                item {
                    HorizontalDivider(color = Slate200)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("RIWAYAT ULASAN SAYA:", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Slate900, letterSpacing = 0.5.sp)
                }

                if (userReviews.isEmpty()) {
                    item {
                        Text("Anda belum menulis ulasan apapun.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = TextAlign.Center)
                    }
                } else {
                    items(userReviews) { review ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftBG, RoundedCornerShape(12.dp))
                                .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row {
                                        repeat(review.rating) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(
                                        text = if (review.isApproved) "✓ Disetujui" else "Menunggu Moderasi",
                                        color = if (review.isApproved) Color(0xFF388E3C) else Color(0xFFF57C00),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(review.text, fontSize = 12.sp, color = Slate900, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(review.dateString, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                            }
                        }
                    }
                }
            }
        }
    }
}

// IN-APP UPDATE MODAL DIALOG
@Composable
fun AppUpdateDialog(
    viewModel: MainViewModel,
    appContent: AppContent,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDownloading = viewModel.isDownloadingUpdate.value
    val downloadProgress = viewModel.updateDownloadProgress.value
    val downloadError: String? = viewModel.updateErrorMessage.value

    val isForce = appContent.isForceUpdate

    AlertDialog(
        onDismissRequest = {
            if (!isForce && !isDownloading) {
                onDismiss()
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        icon = {
            Surface(
                shape = CircleShape,
                color = MercuryRed.copy(alpha = 0.12f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = "Pembaruan",
                        tint = MercuryRed,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Pembaruan Tersedia!",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Slate900,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Versi v${appContent.latestVersionName} (Build ${appContent.latestVersionCode})",
                    fontSize = 12.sp,
                    color = MercuryRed,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Versi baru aplikasi Kimia Makmur Jaya telah tersedia dengan peningkatan fitur dan stabilitas.",
                    fontSize = 12.sp,
                    color = Slate600,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Changelog Card
                Surface(
                    color = SoftBG,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Catatan Pembaruan:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = appContent.updateChangelog.ifBlank { "Peningkatan performa dan perbaikan bug." },
                            fontSize = 11.sp,
                            color = Slate600,
                            lineHeight = 16.sp
                        )
                    }
                }

                if (isDownloading) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sedang mengunduh APK...", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate900)
                            val progressPercent = (downloadProgress * 100f).toInt()
                            Text("$progressPercent%", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MercuryRed)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MercuryRed,
                            trackColor = Slate200
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Aplikasi akan otomatis menginstal tanpa perlu copot pasang.",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                downloadError?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "⚠ $err",
                        color = Color.Red,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val apkUrl = appContent.apkDownloadUrl.ifBlank {
                        "https://raw.githubusercontent.com/dianmerkuri/mercury-releases/main/mercury_shop_latest.apk"
                    }
                    viewModel.startInAppUpdate(context, apkUrl, appContent.latestVersionName)
                },
                enabled = !isDownloading,
                colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("inapp_update_confirm_button")
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MENGUNDUH...", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                } else {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PERBARUI SEKARANG", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            if (!isForce && !isDownloading) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("inapp_update_dismiss_button")
                ) {
                    Text("Nanti Saja", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    )
}


