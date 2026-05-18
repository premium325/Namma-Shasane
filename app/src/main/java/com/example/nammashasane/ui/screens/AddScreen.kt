package com.example.nammashasane.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.nammashasane.viewmodel.ShasaneViewModel
import com.example.nammashasane.ui.theme.HeritageRed
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

// --- HELPER FUNCTION ---
fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val fileName = "shasane_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    navController: NavHostController,
    viewModel: ShasaneViewModel,
    shasaneId: Int = -1 // Default to -1 means "Add Mode"
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Identify Mode
    val isEditMode = shasaneId != -1

    // Form States
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var history by remember { mutableStateOf("") }

    // Image States
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var savedInternalPath by remember { mutableStateOf<String?>(null) }

    var showSuccessDialog by remember { mutableStateOf(false) }

    // --- NEW: Load existing data if in Edit Mode ---
    LaunchedEffect(shasaneId) {
        if (isEditMode) {
            val existingShasane = viewModel.getShasaneById(shasaneId)
            existingShasane?.let {
                title = it.title
                description = it.description
                translation = it.translation
                history = it.history
                savedInternalPath = it.imagePath
                // Note: selectedImageUri stays null because we are using the path from DB
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            val localPath = saveImageToInternalStorage(context, uri)
            if (localPath != null) {
                savedInternalPath = localPath
                scope.launch {
                    snackbarHostState.showSnackbar("Image updated successfully!")
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            icon = {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
            },
            title = {
                Text(
                    text = if (isEditMode) "Record Updated!" else "Inscription Saved!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (isEditMode) "The historical data has been successfully modified."
                    else "The shasane record has been successfully added to the digital archive."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HeritageRed)
                ) {
                    Text("OK", color = Color.White)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Inscription" else "Add New Shasane",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeritageRed,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Image Preview Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, HeritageRed, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Show selected gallery image OR the saved path from DB
                val imageToDisplay = selectedImageUri ?: savedInternalPath

                if (imageToDisplay != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = rememberAsyncImagePainter(imageToDisplay),
                            contentDescription = "Selected Inscription",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        if (savedInternalPath != null) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Saved",
                                tint = Color.Green,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(32.dp)
                                    .background(Color.White, CircleShape)
                            )
                        }
                    }
                } else {
                    Text("No Image Selected", color = MaterialTheme.colorScheme.outline)
                }
            }

            Button(
                onClick = { photoPickerLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text(if (savedInternalPath == null) "Select Photo" else "Change Photo")
            }

            // --- INPUT FIELDS ---
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = translation,
                onValueChange = { translation = it },
                label = { Text("Translation") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = history,
                onValueChange = { history = it },
                label = { Text("Historical Story") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    if (title.isNotBlank() && description.isNotBlank() &&
                        translation.isNotBlank() && history.isNotBlank() &&
                        savedInternalPath != null) {

                        if (isEditMode) {
                            // Logic for Updating
                            viewModel.updateShasane(shasaneId, title, description, savedInternalPath, translation, history)
                        } else {
                            // Logic for Adding
                            viewModel.addShasane(title, description, savedInternalPath, translation, history)
                        }
                        showSuccessDialog = true
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please fill all fields")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HeritageRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isEditMode) "UPDATE INSCRIPTION" else "SAVE INSCRIPTION",
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}