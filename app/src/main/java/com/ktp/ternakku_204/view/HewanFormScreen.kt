package com.ktp.ternakku_204.view

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ktp.ternakku_204.util.Resource
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    isEdit: Boolean,
    nama: String,
    jenis: String,
    harga: String,
    tanggalLahir: String,
    status: String,
    namaError: String?,
    jenisError: String?,
    hargaError: String?,
    tanggalError: String?,
    saveState: Resource<Unit>?,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onTanggalLahirChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isLoading = saveState is Resource.Loading
    val isInitialLoading = isLoading && nama.isBlank() && jenis.isBlank() && harga.isBlank()

    LaunchedEffect(saveState) {
        if (saveState is Resource.Success) {
            onSaveSuccess()
        }
    }

    var expandedStatus by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan Ternak" else "Tambah Hewan Ternak") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isInitialLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Nama field
                OutlinedTextField(
                    value = nama,
                    onValueChange = onNamaChange,
                    label = { Text("Nama Hewan *") },
                    placeholder = { Text("Contoh: Sapi Brahman") },
                    singleLine = true,
                    isError = namaError != null,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                if (namaError != null) {
                    Text(
                        text = namaError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Jenis field
                OutlinedTextField(
                    value = jenis,
                    onValueChange = onJenisChange,
                    label = { Text("Jenis Hewan *") },
                    placeholder = { Text("Contoh: Sapi Potong") },
                    singleLine = true,
                    isError = jenisError != null,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                if (jenisError != null) {
                    Text(
                        text = jenisError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Harga field
                OutlinedTextField(
                    value = harga,
                    onValueChange = onHargaChange,
                    label = { Text("Harga (Rp) *") },
                    placeholder = { Text("Contoh: 15000000") },
                    singleLine = true,
                    isError = hargaError != null,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (hargaError != null) {
                    Text(
                        text = hargaError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Tanggal Lahir field with DatePickerDialog
                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = onTanggalLahirChange,
                    label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                    placeholder = { Text("2023-05-10") },
                    singleLine = true,
                    isError = tanggalError != null,
                    enabled = !isLoading,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val calendar = Calendar.getInstance()
                                val year = calendar.get(Calendar.YEAR)
                                val month = calendar.get(Calendar.MONTH)
                                val day = calendar.get(Calendar.DAY_OF_MONTH)
                                DatePickerDialog(
                                    context,
                                    { _, selectedYear, selectedMonth, selectedDay ->
                                        val formattedMonth = String.format(java.util.Locale.getDefault(), "%02d", selectedMonth + 1)
                                        val formattedDay = String.format(java.util.Locale.getDefault(), "%02d", selectedDay)
                                        onTanggalLahirChange("$selectedYear-$formattedMonth-$formattedDay")
                                    },
                                    year,
                                    month,
                                    day
                                ).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pilih Tanggal"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (tanggalError != null) {
                    Text(
                        text = tanggalError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Status Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedStatus,
                    onExpandedChange = { if (!isLoading) expandedStatus = it }
                ) {
                    OutlinedTextField(
                        value = status.replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedStatus,
                        onDismissRequest = { expandedStatus = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Tersedia") },
                            onClick = {
                                onStatusChange("tersedia")
                                expandedStatus = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Terjual") },
                            onClick = {
                                onStatusChange("terjual")
                                expandedStatus = false
                            }
                        )
                    }
                }

                if (saveState is Resource.Error) {
                    Text(
                        text = saveState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onSaveClick,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Simpan",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
