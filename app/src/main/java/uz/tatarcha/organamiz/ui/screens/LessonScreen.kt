package uz.tatarcha.organamiz.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uz.tatarcha.organamiz.R
import uz.tatarcha.organamiz.data.Lesson
import uz.tatarcha.organamiz.data.PdfDocument

private const val MAX_ZOOM = 4f
private const val MAX_PAGE_WIDTH_PX = 1600

private sealed interface DocumentState {
    data object Loading : DocumentState
    data object Failed : DocumentState
    data class Ready(val document: PdfDocument) : DocumentState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(lesson: Lesson, onBack: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val path = "lessons/${lesson.file}"
    val listState = rememberLazyListState()

    val state by produceState<DocumentState>(DocumentState.Loading, path) {
        val document = try {
            PdfDocument.openAsset(context, path)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            value = DocumentState.Failed
            return@produceState
        }
        value = DocumentState.Ready(document)
        // The producer's own scope is cancelled on dispose, so closing needs a separate one.
        awaitDispose { MainScope().launch { document.close() } }
    }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = context.copyAsset(path, uri)
                val message = resources.getString(if (saved) R.string.saved else R.string.save_failed)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { saver.launch(lesson.file) }) {
                        Icon(painterResource(R.drawable.ic_save), stringResource(R.string.save_pdf))
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (val current = state) {
                DocumentState.Loading -> CircularProgressIndicator()
                DocumentState.Failed -> Text(stringResource(R.string.open_failed))
                is DocumentState.Ready -> Pages(current.document, listState)
            }
        }
    }
}

@Composable
private fun Pages(document: PdfDocument, listState: LazyListState) {
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    val horizontal = rememberScrollState()
    val pageNumber by remember { derivedStateOf { listState.firstVisibleItemIndex + 1 } }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = maxWidth
        val viewportPx = constraints.maxWidth
        // Render above screen resolution so that zoomed text stays readable.
        val renderWidth = minOf(viewportPx * 2, MAX_PAGE_WIDTH_PX)

        // Keep the centre of the screen in place while zooming.
        var previousZoom by remember { mutableFloatStateOf(zoom) }
        LaunchedEffect(zoom) {
            val center = horizontal.value + viewportPx / 2f
            val target = center * (zoom / previousZoom) - viewportPx / 2f
            previousZoom = zoom
            withFrameNanos { }
            horizontal.scrollTo(target.toInt())
        }

        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { zoom = if (zoom > 1f) 1f else 2f })
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.count { it.pressed } > 1) {
                                zoom = (zoom * event.calculateZoom()).coerceIn(1f, MAX_ZOOM)
                                event.changes.forEach { it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
                .horizontalScroll(horizontal),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.width(viewport * zoom).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(document.pageSizes.size) { index ->
                    Page(document, index, renderWidth)
                }
            }
        }

        Text(
            stringResource(R.string.page_of, pageNumber, document.pageSizes.size),
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun Page(document: PdfDocument, index: Int, renderWidth: Int) {
    val bitmap by produceState<Bitmap?>(null, document, index, renderWidth) {
        value = document.render(index, renderWidth)
    }
    val size = document.pageSizes[index]
    Box(
        Modifier.fillMaxWidth().aspectRatio(size.width.toFloat() / size.height).background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        val page = bitmap
        if (page == null) {
            CircularProgressIndicator()
        } else {
            Image(
                page.asImageBitmap(),
                contentDescription = stringResource(R.string.page_of, index + 1, document.pageSizes.size),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private suspend fun Context.copyAsset(path: String, target: Uri): Boolean = withContext(Dispatchers.IO) {
    try {
        contentResolver.openOutputStream(target)?.use { output ->
            assets.open(path).use { it.copyTo(output) }
            true
        } ?: false
    } catch (_: Exception) {
        false
    }
}
