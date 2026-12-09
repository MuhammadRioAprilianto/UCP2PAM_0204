package com.ktp.ternakku_204.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ktp.ternakku_204.model.HewanRequest
import com.ktp.ternakku_204.repository.HewanRepository
import com.ktp.ternakku_204.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.regex.Pattern

class HewanFormViewModel(
    private val hewanRepo: HewanRepository,
    private val id: Int?
) : ViewModel() {

    private val _nama = MutableStateFlow("")
    val nama: StateFlow<String> = _nama.asStateFlow()

    private val _jenis = MutableStateFlow("")
    val jenis: StateFlow<String> = _jenis.asStateFlow()

    private val _harga = MutableStateFlow("")
    val harga: StateFlow<String> = _harga.asStateFlow()

    private val _tanggalLahir = MutableStateFlow("")
    val tanggalLahir: StateFlow<String> = _tanggalLahir.asStateFlow()

    private val _status = MutableStateFlow("tersedia")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _namaError = MutableStateFlow<String?>(null)
    val namaError: StateFlow<String?> = _namaError.asStateFlow()

    private val _jenisError = MutableStateFlow<String?>(null)
    val jenisError: StateFlow<String?> = _jenisError.asStateFlow()

    private val _hargaError = MutableStateFlow<String?>(null)
    val hargaError: StateFlow<String?> = _hargaError.asStateFlow()

    private val _tanggalError = MutableStateFlow<String?>(null)
    val tanggalError: StateFlow<String?> = _tanggalError.asStateFlow()

    private val _saveState = MutableStateFlow<Resource<Unit>?>(null)
    val saveState: StateFlow<Resource<Unit>?> = _saveState.asStateFlow()

    init {
        if (id != null && id != -1) {
            loadHewan(id)
        }
    }

    private fun loadHewan(hewanId: Int) {
        viewModelScope.launch {
            _saveState.value = Resource.Loading
            when (val result = hewanRepo.getById(hewanId)) {
                is Resource.Success -> {
                    val hewan = result.data
                    _nama.value = hewan.nama
                    _jenis.value = hewan.jenis
                    _harga.value = hewan.harga.toString()
                    _tanggalLahir.value = hewan.tanggalLahir.orEmpty()
                    _status.value = hewan.status
                    _saveState.value = null
                }
                is Resource.Error -> {
                    _saveState.value = Resource.Error(result.message, result.code)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onNamaChange(value: String) {
        _nama.value = value
        if (_namaError.value != null) _namaError.value = null
    }

    fun onJenisChange(value: String) {
        _jenis.value = value
        if (_jenisError.value != null) _jenisError.value = null
    }

    fun onHargaChange(value: String) {
        _harga.value = value
        if (_hargaError.value != null) _hargaError.value = null
    }

    fun onTanggalLahirChange(value: String) {
        _tanggalLahir.value = value
        if (_tanggalError.value != null) _tanggalError.value = null
    }

    fun onStatusChange(value: String) {
        _status.value = value
    }

    fun save() {
        val n = _nama.value.trim()
        val j = _jenis.value.trim()
        val hStr = _harga.value.trim()
        val t = _tanggalLahir.value.trim()
        val s = _status.value.trim()

        var isValid = true

        if (n.isBlank()) {
            _namaError.value = "Nama tidak boleh kosong"
            isValid = false
        } else {
            _namaError.value = null
        }

        if (j.isBlank()) {
            _jenisError.value = "Jenis tidak boleh kosong"
            isValid = false
        } else {
            _jenisError.value = null
        }

        val hVal = hStr.toIntOrNull()
        if (hVal == null || hVal <= 0) {
            _hargaError.value = "Harga harus angka bulat > 0"
            isValid = false
        } else {
            _hargaError.value = null
        }

        if (t.isNotEmpty()) {
            val regex = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$")
            if (!regex.matcher(t).matches()) {
                _tanggalError.value = "Format tanggal harus YYYY-MM-DD"
                isValid = false
            } else {
                _tanggalError.value = null
            }
        } else {
            _tanggalError.value = null
        }

        if (!isValid) return

        viewModelScope.launch {
            _saveState.value = Resource.Loading
            val request = HewanRequest(
                nama = n,
                jenis = j,
                tanggalLahir = t.ifBlank { null },
                harga = hVal!!,
                status = s
            )
            val result = if (id == null || id == -1) {
                hewanRepo.create(request)
            } else {
                hewanRepo.update(id, request)
            }

            when (result) {
                is Resource.Success -> {
                    _saveState.value = Resource.Success(Unit)
                }
                is Resource.Error -> {
                    _saveState.value = Resource.Error(result.message, result.code)
                }
                is Resource.Loading -> Unit
            }
        }
    }
}
