package com.ml.mobilepos.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ml.mobilepos.ui.theme.MobilePOSTheme

data class DashboardItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToPOS: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToQRScanner: () -> Unit
) {
    val dashboardItems = listOf(
        DashboardItem(
            title = "Point of Sale",
            description = "Process sales and manage cart",
            icon = Icons.Default.ShoppingCart,
            onClick = onNavigateToPOS
        ),
        DashboardItem(
            title = "Inventory",
            description = "Manage items and stock levels",
            icon = Icons.Default.List,
            onClick = onNavigateToInventory
        ),
        DashboardItem(
            title = "Services",
            description = "Schedule and manage appointments",
            icon = Icons.Default.Build,
            onClick = onNavigateToServices
        ),
        DashboardItem(
            title = "QR Scanner",
            description = "Scan QR codes for quick item lookup",
            icon = Icons.Default.Search,
            onClick = onNavigateToQRScanner
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Jetzl Motorparts POS",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "Select a function to get started",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Dashboard Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(dashboardItems) { item ->
                DashboardCard(
                    item = item,
                    modifier = Modifier.aspectRatio(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardCard(
    item: DashboardItem,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = item.onClick,
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    MobilePOSTheme {
        DashboardScreen(
            onNavigateToPOS = {},
            onNavigateToInventory = {},
            onNavigateToServices = {},
            onNavigateToQRScanner = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardCardPreview() {
    MobilePOSTheme {
        DashboardCard(
            item = DashboardItem(
                title = "Point of Sale",
                description = "Process sales and manage cart",
                icon = Icons.Default.ShoppingCart,
                onClick = {}
            ),
            modifier = Modifier.size(200.dp)
        )
    }
}