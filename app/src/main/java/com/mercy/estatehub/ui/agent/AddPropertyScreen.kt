package com.mercy.estatehub.ui.agent

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mercy.estatehub.data.model.Property
import com.mercy.estatehub.data.repositories.CloudinaryConfig
import com.mercy.estatehub.data.repositories.CloudinaryRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPropertyScreen(
    agentId: String,
    onBack: () -> Unit,
    onSubmit: (Property) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cloudinaryRepo = remember { CloudinaryRepository() }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var bedrooms by remember { mutableStateOf("1") }
    var bathrooms by remember { mutableStateOf("1") }
    var amenities by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("RENT") }
    var category by remember { mutableStateOf("APARTMENT") }

    var cloudNameInput by remember { mutableStateOf(CloudinaryConfig.cloudName) }
    var uploadPresetInput by remember { mutableStateOf(CloudinaryConfig.uploadPreset) }
    var showCloudinarySettings by remember { mutableStateOf(false) }

    val imageUrls = remember { mutableStateListOf<String>() }
    var isUploadingImage by remember { mutableStateOf(false) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    isUploadingImage = true
                    cloudinaryRepo.configure(cloudNameInput, uploadPresetInput)
                    val url = cloudinaryRepo.uploadImage(context, uri)
                    imageUrls.add(url)
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Failed to upload image to Cloudinary."
                } finally {
                    isUploadingImage = false
                }
            }
        }
    }

    val categories = listOf(
        "APARTMENT", "HOUSE", "BEDSITTER", "STUDIO",
        "LAND", "COMMERCIAL", "TOWNHOUSE"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Property Listing", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "Property Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Property Title") },
                placeholder = { Text("e.g. Modern 2 Bedroom Apartment in Kilimani") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Highlight key features, floor plan, accessibility...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text("Purpose & Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = purpose == "RENT",
                    onClick = { purpose = "RENT" },
                    label = { Text("For Rent") }
                )
                FilterChip(
                    selected = purpose == "SALE",
                    onClick = { purpose = "SALE" },
                    label = { Text("For Sale") }
                )
            }

            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                category = item
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (KSh)") },
                placeholder = { Text("e.g. 45000") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                placeholder = { Text("e.g. Kilimani, Nairobi") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = bedrooms,
                    onValueChange = { bedrooms = it },
                    label = { Text("Bedrooms") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = bathrooms,
                    onValueChange = { bathrooms = it },
                    label = { Text("Bathrooms") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = amenities,
                onValueChange = { amenities = it },
                label = { Text("Amenities (comma separated)") },
                placeholder = { Text("e.g. Parking, Wi-Fi, Swimming Pool, Gym") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Property Images (Cloudinary)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = { showCloudinarySettings = !showCloudinarySettings }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCloudinarySettings) "Hide Config" else "Cloudinary Config")
                }
            }

            AnimatedVisibility(visible = showCloudinarySettings) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Configure Custom Cloudinary Account", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(
                            value = cloudNameInput,
                            onValueChange = { cloudNameInput = it },
                            label = { Text("Cloud Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uploadPresetInput,
                            onValueChange = { uploadPresetInput = it },
                            label = { Text("Upload Preset") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            if (imageUrls.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(count = imageUrls.size) { index ->
                        val url = imageUrls[index]
                        Card(
                            modifier = Modifier.size(110.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = "Uploaded Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUploadingImage
            ) {
                if (isUploadingImage) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Uploading to Cloudinary...")
                } else {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (imageUrls.isEmpty()) "Upload Property Photo" else "Add Another Photo")
                }
            }

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val parsedPrice = price.toDoubleOrNull()
                    val parsedBedrooms = bedrooms.toIntOrNull()
                    val parsedBathrooms = bathrooms.toIntOrNull()

                    errorMessage = when {
                        title.isBlank() -> "Please enter a property title."
                        description.isBlank() -> "Please enter a description."
                        parsedPrice == null || parsedPrice <= 0 -> "Enter a valid price."
                        location.isBlank() -> "Please enter the location."
                        parsedBedrooms == null || parsedBedrooms < 0 -> "Enter valid bedrooms."
                        parsedBathrooms == null || parsedBathrooms < 0 -> "Enter valid bathrooms."
                        else -> ""
                    }

                    if (errorMessage.isEmpty()) {
                        val property = Property(
                            propertyId = "",
                            ownerId = agentId,
                            title = title.trim(),
                            description = description.trim(),
                            price = parsedPrice!!,
                            purpose = purpose,
                            category = category,
                            location = location.trim(),
                            bedrooms = parsedBedrooms!!,
                            bathrooms = parsedBathrooms!!,
                            amenities = amenities.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            imageUrls = imageUrls.toList(),
                            status = "PENDING",
                            active = true
                        )

                        onSubmit(property)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !isUploadingImage
            ) {
                Text("Submit Listing for Review", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
