package com.example.lab52_contactapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.lab52_contactapp.data.entity.Contact
import com.example.lab52_contactapp.data.repository.ContactRepository
import com.example.lab52_contactapp.utils.ContactInput
import com.example.lab52_contactapp.utils.ContactValidator
import com.example.lab52_contactapp.utils.FormErrors
import kotlinx.coroutines.launch

/** Chức năng mở rộng: các kiểu sắp xếp danh sách. */
enum class SortOrder(val label: String) {
    NAME_ASC("Tên A → Z"),
    NAME_DESC("Tên Z → A"),
    FAVORITES_FIRST("Yêu thích trước");

    fun next(): SortOrder = entries[(ordinal + 1) % entries.size]
}

/** Trạng thái của thao tác ghi (thêm / sửa / xóa) để UI biết khi nào được chuyển màn hình. */
sealed interface OperationState {
    data object Idle : OperationState
    data object Running : OperationState
    data class Success(val kind: Kind, val contactId: Int) : OperationState
    data class Error(val message: String) : OperationState

    enum class Kind { ADDED, UPDATED, DELETED }
}

class ContactViewModel(private val repository: ContactRepository) : ViewModel() {

    // ---------- Danh sách, tìm kiếm, lọc, sắp xếp ----------

    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _sortOrder = MutableLiveData(SortOrder.NAME_ASC)
    val sortOrder: LiveData<SortOrder> = _sortOrder

    private val _favoritesOnly = MutableLiveData(false)
    val favoritesOnly: LiveData<Boolean> = _favoritesOnly

    /** Tổng số liên hệ trong database (không phụ thuộc bộ lọc). */
    val totalCount: LiveData<Int> = repository.allContacts.map { it.size }

    /** Kết quả từ Room: toàn bộ danh sách, hoặc truy vấn tìm kiếm có tham số khi ô Search có chữ. */
    private val searched: LiveData<List<Contact>> = _searchQuery.switchMap { query ->
        if (query.isBlank()) repository.allContacts else repository.search(query)
    }

    /** Danh sách hiển thị ở màn Main: kết quả Room + lọc yêu thích + sắp xếp. */
    val contacts: LiveData<List<Contact>> = MediatorLiveData<List<Contact>>().apply {
        fun rebuild() {
            val source = searched.value ?: return
            val filtered = if (_favoritesOnly.value == true) source.filter { it.isFavorite } else source
            value = sortContacts(filtered, _sortOrder.value ?: SortOrder.NAME_ASC)
        }
        addSource(searched) { rebuild() }
        addSource(_sortOrder) { rebuild() }
        addSource(_favoritesOnly) { rebuild() }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun cycleSortOrder() {
        _sortOrder.value = (_sortOrder.value ?: SortOrder.NAME_ASC).next()
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = _favoritesOnly.value != true
    }

    fun contact(id: Int): LiveData<Contact?> = repository.getById(id)

    // ---------- Thêm / sửa / xóa ----------

    private val _operation = MutableLiveData<OperationState>(OperationState.Idle)
    val operation: LiveData<OperationState> = _operation

    /** UI gọi sau khi đã xử lý Success / Error, để không xử lý lại khi xoay màn hình. */
    fun consumeOperation() {
        _operation.value = OperationState.Idle
    }

    private val isBusy get() = _operation.value == OperationState.Running

    /**
     * Kiểm tra rồi thêm liên hệ. Trả về lỗi của form (nếu có).
     * Chỉ ghi vào database khi hợp lệ, chặn bấm Lưu nhiều lần khi đang ghi.
     */
    fun addContact(input: ContactInput, avatarPath: String?): FormErrors {
        val errors = ContactValidator.validate(input)
        if (!errors.isValid || isBusy) return errors
        val data = input.trimmed()
        _operation.value = OperationState.Running
        viewModelScope.launch {
            _operation.value = try {
                val newId = repository.insert(
                    Contact(
                        fullName = data.fullName,
                        phoneNumber = data.phoneNumber,
                        email = data.email,
                        address = data.address,
                        notes = data.notes,
                        avatarPath = avatarPath
                    )
                )
                OperationState.Success(OperationState.Kind.ADDED, newId.toInt())
            } catch (e: Exception) {
                OperationState.Error("Không lưu được liên hệ: ${e.message}")
            }
        }
        return errors
    }

    /**
     * Cập nhật liên hệ [original] (giữ nguyên id và trạng thái yêu thích).
     * [newAvatarPath] khác null nghĩa là vừa chụp ảnh mới; ảnh cũ chỉ bị xóa sau khi lưu thành công.
     */
    fun updateContact(original: Contact, input: ContactInput, newAvatarPath: String?): FormErrors {
        val errors = ContactValidator.validate(input)
        if (!errors.isValid || isBusy) return errors
        val data = input.trimmed()
        val updated = original.copy(
            fullName = data.fullName,
            phoneNumber = data.phoneNumber,
            email = data.email,
            address = data.address,
            notes = data.notes,
            avatarPath = newAvatarPath ?: original.avatarPath
        )
        _operation.value = OperationState.Running
        viewModelScope.launch {
            _operation.value = try {
                val rows = repository.update(updated)
                if (rows == 0) {
                    OperationState.Error("Liên hệ không còn tồn tại")
                } else {
                    if (newAvatarPath != null && original.avatarPath != newAvatarPath) {
                        repository.deleteAvatarFile(original.avatarPath)
                    }
                    OperationState.Success(OperationState.Kind.UPDATED, original.id)
                }
            } catch (e: Exception) {
                OperationState.Error("Không cập nhật được: ${e.message}")
            }
        }
        return errors
    }

    fun deleteContact(contact: Contact) {
        if (isBusy) return
        _operation.value = OperationState.Running
        viewModelScope.launch {
            _operation.value = try {
                repository.delete(contact)
                repository.deleteAvatarFile(contact.avatarPath)
                OperationState.Success(OperationState.Kind.DELETED, contact.id)
            } catch (e: Exception) {
                OperationState.Error("Không xóa được: ${e.message}")
            }
        }
    }

    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch { repository.setFavorite(contact.id, !contact.isFavorite) }
    }

    /** Xóa ảnh vừa chụp nhưng không lưu (bấm Back / Hủy ở form). */
    fun discardPendingAvatar(path: String?) {
        if (path == null) return
        viewModelScope.launch { repository.deleteAvatarFile(path) }
    }

    init {
        viewModelScope.launch { runCatching { repository.cleanUpUnusedAvatars() } }
    }

    class Factory(private val repository: ContactRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ContactViewModel::class.java)) {
                "Unknown ViewModel class ${modelClass.name}"
            }
            return ContactViewModel(repository) as T
        }
    }

    companion object {
        fun sortContacts(list: List<Contact>, order: SortOrder): List<Contact> {
            val byName = compareBy<Contact, String>(String.CASE_INSENSITIVE_ORDER) { it.fullName }
            return when (order) {
                SortOrder.NAME_ASC -> list.sortedWith(byName)
                SortOrder.NAME_DESC -> list.sortedWith(byName.reversed())
                SortOrder.FAVORITES_FIRST -> list.sortedWith(compareByDescending<Contact> { it.isFavorite }.then(byName))
            }
        }
    }
}
