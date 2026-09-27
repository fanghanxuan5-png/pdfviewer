package com.example.pdfviewer.ui.shelf

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdfviewer.model.Book
import com.example.pdfviewer.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ShelfViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _books = MutableStateFlow<List<Book>>(repository.books)
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    fun refreshBooks() {
        _books.value = repository.books
    }

    fun importBook(context: Context, uri: Uri) {
        viewModelScope.launch {
            var fileName = "未知小说.txt"
            var fileSize = 0L

            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) fileName = cursor.getString(nameIndex) ?: fileName
                    if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
                }
            }

            // Clean up title (remove .txt extension for display)
            val title = fileName.replace(Regex("\\.txt$", RegexOption.IGNORE_CASE), "")

            val newBook = Book(
                UUID.randomUUID().toString(),
                title,
                uri.toString(),
                fileSize
            )
            repository.addOrUpdateBook(newBook)
            refreshBooks()
        }
    }

    fun removeBook(bookId: String) {
        viewModelScope.launch {
            repository.deleteBook(bookId)
            refreshBooks()
        }
    }
}
