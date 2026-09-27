package com.example.pdfviewer.ui.reader

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdfviewer.core.TextParagraph
import com.example.pdfviewer.core.TxtReaderEngine
import com.example.pdfviewer.model.Book
import com.example.pdfviewer.repository.BookRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ReaderUiState(
    val isLoading: Boolean = true,
    val book: Book? = null,
    val paragraphs: List<TextParagraph> = emptyList(),
    val fontSizeSp: Float = 18f,
    val isControlsVisible: Boolean = false,
    val currentProgress: Float = 0f,
    val errorMessage: String? = null
)

class ReaderViewModel(
    private val repository: BookRepository,
    private val engine: TxtReaderEngine = TxtReaderEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    fun loadBook(context: Context, book: Book) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            book = book,
            currentProgress = book.progressPercent,
            errorMessage = null
        )

        viewModelScope.launch {
            try {
                val paragraphs = withContext(Dispatchers.IO) {
                    val uri = Uri.parse(book.uriString)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        engine.loadFromStream(stream)
                    } ?: emptyList()
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    paragraphs = paragraphs,
                    currentProgress = if (paragraphs.isNotEmpty()) {
                        engine.calculateProgress(book.currentParagraphIndex, paragraphs.size)
                    } else 0f
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "加载失败: ${e.localizedMessage ?: "无法读取文件"}"
                )
            }
        }
    }

    fun toggleControls() {
        _uiState.value = _uiState.value.copy(
            isControlsVisible = !_uiState.value.isControlsVisible
        )
    }

    fun hideControls() {
        if (_uiState.value.isControlsVisible) {
            _uiState.value = _uiState.value.copy(isControlsVisible = false)
        }
    }

    fun increaseFontSize() {
        val newSize = (_uiState.value.fontSizeSp + 2f).coerceAtMost(32f)
        _uiState.value = _uiState.value.copy(fontSizeSp = newSize)
    }

    fun decreaseFontSize() {
        val newSize = (_uiState.value.fontSizeSp - 2f).coerceAtLeast(13f)
        _uiState.value = _uiState.value.copy(fontSizeSp = newSize)
    }

    fun onScrolled(firstVisibleItemIndex: Int, firstVisibleItemScrollOffset: Int) {
        val book = _uiState.value.book ?: return
        val total = _uiState.value.paragraphs.size
        if (total == 0) return

        val progress = engine.calculateProgress(firstVisibleItemIndex, total)
        _uiState.value = _uiState.value.copy(currentProgress = progress)

        viewModelScope.launch {
            repository.updateProgress(
                book.id,
                firstVisibleItemIndex,
                firstVisibleItemScrollOffset,
                total
            )
        }
    }

    fun seekToProgress(progress: Float): Int {
        val total = _uiState.value.paragraphs.size
        val targetIndex = engine.calculateIndexFromProgress(progress, total)
        _uiState.value = _uiState.value.copy(currentProgress = progress)
        return targetIndex
    }
}
