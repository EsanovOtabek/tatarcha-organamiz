package uz.tatarcha.organamiz.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Size
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** [PdfRenderer] wrapper. It allows one open page at a time, so all access is serialized. */
class PdfDocument private constructor(private val renderer: PdfRenderer, val pageSizes: List<Size>) {
    private val mutex = Mutex()
    private var closed = false

    /** Returns null if the document has already been closed. */
    suspend fun render(page: Int, width: Int): Bitmap? = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (closed) return@withLock null
            val size = pageSizes[page]
            val height = (width.toLong() * size.height / size.width).toInt()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            renderer.openPage(page).use { it.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
            bitmap
        }
    }

    suspend fun close() {
        mutex.withLock {
            if (!closed) renderer.close()
            closed = true
        }
    }

    companion object {
        /** PdfRenderer needs a seekable file, so the asset is copied to the cache first. */
        suspend fun openAsset(context: Context, path: String): PdfDocument = withContext(Dispatchers.IO) {
            val file = File(context.cacheDir, path.substringAfterLast('/'))
            context.assets.open(path).use { input -> file.outputStream().use(input::copyTo) }
            val renderer = PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY))
            val sizes = List(renderer.pageCount) { index ->
                renderer.openPage(index).use { Size(it.width, it.height) }
            }
            PdfDocument(renderer, sizes)
        }
    }
}
