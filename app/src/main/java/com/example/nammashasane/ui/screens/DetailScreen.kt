package com.example.nammashasane.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit // NEW: Import Edit icon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.nammashasane.viewmodel.ShasaneViewModel
import com.example.nammashasane.data.entity.Shasane
import com.example.nammashasane.ui.theme.HeritageRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(navController: NavHostController, viewModel: ShasaneViewModel, shasaneId: Int) {

    var item by remember { mutableStateOf<Shasane?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(shasaneId) {
        item = viewModel.getShasaneById(shasaneId)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Inscription", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to permanently delete this record? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        item?.let {
                            viewModel.deleteShasane(it)
                            showDeleteDialog = false
                            navController.popBackStack()
                        }
                    }
                ) {
                    Text("DELETE", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("CANCEL", color = Color.Gray)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inscription Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    item?.let { currentItem ->
                        // --- NEW: EDIT BUTTON ---
                        IconButton(onClick = {
                            // Navigate to AddScreen and pass the ID for editing
                            navController.navigate("add_screen/${currentItem.id}")
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Inscription")
                        }

                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Inscription")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeritageRed,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (item != null) {
            val currentItem = item!!
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                if (!currentItem.imagePath.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(currentItem.imagePath),
                        contentDescription = "Inscription View",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = currentItem.title.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = HeritageRed,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )

                    DetailCard(title = "Description", content = currentItem.description)
                    DetailCard(title = "Translation", content = currentItem.translation)
                    DetailCard(title = "Historical Story", content = currentItem.history)

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HeritageRed)
            }
        }
    }
}

@Composable
fun DetailCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = HeritageRed,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = Color.LightGray)
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 24.sp,
                color = Color.DarkGray
            )
        }
    }
}