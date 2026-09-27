package com.example.pdfviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pdfviewer.model.Book
import com.example.pdfviewer.repository.BookRepository
import com.example.pdfviewer.ui.reader.ReaderScreen
import com.example.pdfviewer.ui.reader.ReaderViewModel
import com.example.pdfviewer.ui.shelf.ShelfScreen
import com.example.pdfviewer.ui.shelf.ShelfViewModel
import com.example.pdfviewer.ui.theme.PaperBackground
import com.example.pdfviewer.ui.theme.PdfViewerTheme

class MainActivity : ComponentActivity() {

    // Single repository instance for the app session
    private val bookRepository by lazy { BookRepository() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PdfViewerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PaperBackground
                ) {
                    AppNavigation(repository = bookRepository)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(repository: BookRepository) {
    val context = LocalContext.current
    var currentBook by remember { mutableStateOf<Book?>(null) }

    val shelfViewModel = remember { ShelfViewModel(repository) }
    val readerViewModel = remember { ReaderViewModel(repository) }

    // SAF Document Picker launcher for .txt files
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            // Take persistable permission if available
            try {
                val takeFlags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(it, takeFlags)
            } catch (_: SecurityException) {
                // Ignore if not supported
            }
            shelfViewModel.importBook(context, it)
        }
    }

    if (currentBook == null) {
        ShelfScreen(
            viewModel = shelfViewModel,
            onOpenBook = { book ->
                currentBook = book
                readerViewModel.loadBook(context, book)
            },
            onImportClick = {
                filePickerLauncher.launch(arrayOf("text/plain", "*/*"))
            }
        )
    } else {
        BackHandler {
            currentBook = null
        }

        ReaderScreen(
            viewModel = readerViewModel,
            onBack = {
                currentBook = null
            }
        )
    }
}
