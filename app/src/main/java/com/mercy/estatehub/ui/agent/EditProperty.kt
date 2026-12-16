package com.mercy.estatehub.ui.agent

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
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
fun EditPropertyScreen(
    property: Property?,
    onBack: () -> Unit,
    onSave: (Property) -> Unit
) {
    if (property == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Edit Property") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Property not found.")
            }
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cloudinaryRepo = remember { CloudinaryRepository() }

    var title by remember(property.propertyId) { mutableStateOf(property.title) }
    var description by remember(property.propertyId) { mutableStateOf(property.description) }
    var price by remember(property.propertyId) { mutableStateOf(property.price.toString()) }
    var location by remember(property.propertyId) { mutableStateOf(property.location) }
    var bedrooms by remember(property.propertyId) { mutableStateOf(property.bedrooms.toString()) }
    var bathrooms by remember(property.propertyId) { mutableStateOf(property.bathrooms.toString()) }
    var amenities by remember(property.propertyId) { mutableStateOf(property.amenities.joinToString(", ")) }
    var purpose by remember(property.propertyId) { mutableStateOf(property.purpose) }
    var category by remember(property.propertyId) { mutableStateOf(property.category) }

    val imageUrls = remember(property.propertyId) { mutableStateListOf<String>().apply { addAll(property.imageUrls) } }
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
                    val url = cloudinaryRepo.uploadImage(context, uri)
                    imageUrls.add(url)
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Cloudinary upload failed."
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
                title = { Text("Edit Property", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Update Property Information", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Property Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text("Listing Purpose", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = bedrooms,
                    onValueChange = { bedrooms = it },
                    label = { Text("Bedrooms") },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = bathrooms,
                    onValueChange = { bathrooms = it },
                    label = { Text("Bathrooms") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = amenities,
                onValueChange = { amenities = it },
                label = { Text("Amenities (comma separated)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Text("Property Photos (Cloudinary)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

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

            if (errorMessage.isNotBlank()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val parsedPrice = price.toDoubleOrNull()
                    val parsedBedrooms = bedrooms.toIntOrNull()
                    val parsedBathrooms = bathrooms.toIntOrNull()

                    errorMessage = when {
                        title.isBlank() -> "Enter a property title."
                        description.isBlank() -> "Enter a description."
                        parsedPrice == null || parsedPrice <= 0 -> "Enter a valid price."
                        location.isBlank() -> "Enter a location."
                        parsedBedrooms == null || parsedBedrooms < 0 -> "Enter valid bedrooms."
                        parsedBathrooms == null || parsedBathrooms < 0 -> "Enter valid bathrooms."
                        else -> ""
                    }

                    if (errorMessage.isEmpty()) {
                        onSave(
                            property.copy(
                                title = title.trim(),
                                description = description.trim(),
                                price = parsedPrice!!,
                                purpose = purpose,
                                category = category,
                                location = location.trim(),
                                bedrooms = parsedBedrooms!!,
                                bathrooms = parsedBathrooms!!,
                                amenities = amenities.split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() },
                                imageUrls = imageUrls.toList(),
                                status = "PENDING"
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !isUploadingImage
            ) {
                Text("Save Changes", style = MaterialTheme.typography.titleMedium)
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    }
}
