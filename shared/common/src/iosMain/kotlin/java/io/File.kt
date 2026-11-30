@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package java.io

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile

// iOS version of the wasm shim (wasmJsMain/kotlin/java/io/File.kt). Same API surface;
// FileImpl uses the iOS sandbox file system through NSFileManager / NSData.

interface Serializable

interface File {
    val path: String
    val absolutePath: String
    val isAbsolute: Boolean
    val name: String
    fun exists(): Boolean
    fun mkdir(): Boolean
    fun mkdirs(): Boolean
    fun delete(): Boolean
    fun readText(): String
    fun writeText(text: String)
    fun readBytes(): ByteArray

    fun bufferedReader(): BufferedReader
    fun bufferedWriter(): BufferedWriter
    fun copyTo(target: File, overwrite: Boolean = false): File
    fun forEachLine(action: (String) -> Unit)
    fun printWriter(): PrintWriter
}

class FileImpl(override val path: String) : File {
    override val absolutePath: String get() = path
    override val isAbsolute: Boolean get() = path.startsWith("/")
    override val name: String get() = path.substringAfterLast('/')

    override fun exists(): Boolean = NSFileManager.defaultManager.fileExistsAtPath(path)

    override fun mkdir(): Boolean =
        NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = false, attributes = null, error = null)

    override fun mkdirs(): Boolean =
        NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = true, attributes = null, error = null)

    override fun delete(): Boolean = NSFileManager.defaultManager.removeItemAtPath(path, error = null)

    override fun readText(): String {
        val data = NSData.dataWithContentsOfFile(path) ?: return ""
        return NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString() ?: ""
    }

    override fun writeText(text: String) {
        @Suppress("CAST_NEVER_SUCCEEDS")
        val nsStr = NSString.create(string = text)
        nsStr.writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    }

    // Binary-safe: does not go through readText() (that would corrupt images and other binary files).
    override fun readBytes(): ByteArray {
        val data = NSData.dataWithContentsOfFile(path) ?: return ByteArray(0)
        val size = data.length.toInt()
        if (size == 0) return ByteArray(0)
        return ByteArray(size).apply {
            usePinned { pinned -> platform.posix.memcpy(pinned.addressOf(0), data.bytes, data.length) }
        }
    }

    override fun bufferedReader(): BufferedReader = BufferedReader(this)
    override fun bufferedWriter(): BufferedWriter = BufferedWriter(this)

    // Binary-safe copy through NSFileManager.
    override fun copyTo(target: File, overwrite: Boolean): File {
        val fm = NSFileManager.defaultManager
        if (fm.fileExistsAtPath(target.path)) {
            if (!overwrite) return target
            fm.removeItemAtPath(target.path, error = null)
        }
        fm.copyItemAtPath(path, toPath = target.path, error = null)
        return target
    }

    override fun forEachLine(action: (String) -> Unit) {
        val text = readText()
        if (text.isNotEmpty()) {
            text.lines().forEach(action)
        }
    }

    override fun printWriter(): PrintWriter = PrintWriter(this)
}

fun File(path: String): File = FileImpl(path)
fun File(parent: String?, child: String): File = FileImpl(if (parent != null) "$parent/$child" else child)
fun File(parent: File?, child: String): File = FileImpl(if (parent != null) "${parent.path}/$child" else child)

class FileReader(val file: File)
class FileWriter(val file: File)

class IOException : Exception {
    constructor() : super()
    constructor(message: String) : super(message)
    constructor(message: String, cause: Throwable) : super(message, cause)
    constructor(cause: Throwable) : super(cause)
}

class BufferedReader(val source: Any) : AutoCloseable {
    private val content: String = when (source) {
        is FileReader -> source.file.readText()
        is File -> source.readText()
        else -> ""
    }
    private val lines = content.lines()
    private var index = 0
    private var charIndex = 0

    fun readLine(): String? {
        if (index < lines.size) {
            return lines[index++]
        }
        return null
    }

    fun read(): Int {
        if (charIndex < content.length) {
            return content[charIndex++].code
        }
        return -1
    }

    override fun close() {}
}

class BufferedWriter(val source: Any?) : AutoCloseable {
    private val file: File? = when (source) {
        is FileWriter -> source.file
        is File -> source
        else -> null
    }
    private val sb = StringBuilder()

    fun write(str: String) {
        sb.append(str)
    }
    fun newLine() {
        sb.append("\n")
    }
    override fun close() {
        file?.writeText(sb.toString())
    }
    fun flush() {
        file?.writeText(sb.toString())
    }
}

class PrintWriter(val source: Any?) : AutoCloseable {
    private val file: File? = when (source) {
        is File -> source
        else -> null
    }
    private val sb = StringBuilder()

    fun println(x: Any?) {
        sb.append(x.toString()).append("\n")
    }
    fun println(x: String?) {
        sb.append(x ?: "null").append("\n")
    }
    fun println(x: Int) {
        sb.append(x).append("\n")
    }
    fun println(x: Long) {
        sb.append(x).append("\n")
    }
    fun println(x: Double) {
        sb.append(x).append("\n")
    }
    fun println(x: Float) {
        sb.append(x).append("\n")
    }
    fun println(x: Char) {
        sb.append(x).append("\n")
    }
    fun println(x: Boolean) {
        sb.append(x).append("\n")
    }
    override fun close() {
        file?.writeText(sb.toString())
    }
}

// Used by AdventureKotlin.quickIO() (import java.io.*). Copied from the wasm shim.
class StreamTokenizer(val reader: BufferedReader) {
    private var tokens: List<String> = emptyList()
    private var tokenIndex = 0

    var sval: String = "0"
    var tval: Int = 0
    var nval: Double = 0.0

    fun resetSyntax() {}
    fun whitespaceChars(low: Int, hi: Int) {}
    fun wordChars(low: Int, hi: Int) {}

    fun nextToken(): Int {
        if (tokens.isEmpty()) {
            val builder = StringBuilder()
            var c = reader.read()
            while (c != -1) {
                builder.append(c.toChar())
                c = reader.read()
            }
            tokens = builder.toString().split(Regex("\\s+")).filter { it.isNotEmpty() }
        }
        if (tokenIndex < tokens.size) {
            sval = tokens[tokenIndex++]
            return 0
        }
        sval = "0"
        return -1
    }
}
