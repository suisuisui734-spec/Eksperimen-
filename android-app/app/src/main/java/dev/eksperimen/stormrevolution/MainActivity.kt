package dev.eksperimen.stormrevolution

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

private enum class GameProfile(
    val title: String,
    val executableNames: List<String>,
    val graphicsApi: String,
    val expectedArchitecture: String,
    val companionFiles: List<String>
) {
    STORM_4(
        title = "Naruto Shippuden: Ultimate Ninja Storm 4 (PC)",
        executableNames = listOf("NSUNS4.exe", "NSUNS4e.exe"),
        graphicsApi = "Direct3D 11 (profil target; perlu verifikasi executable)",
        expectedArchitecture = "PE x64 diharapkan untuk edisi PC",
        companionFiles = listOf("steam_api64.dll", "d3d11.dll", "dxgi.dll", "xinput1_3.dll")
    ),
    REVOLUTION(
        title = "Naruto Shippuden: Ultimate Ninja Storm Revolution",
        executableNames = listOf("NSUNSR.exe"),
        graphicsApi = "Direct3D 9",
        expectedArchitecture = "PE32 / x86 32-bit",
        companionFiles = listOf(
            "d3d9.dll", "d3dx9_43.dll", "nuSound2_win.dll",
            "steam_api.dll", "dinput8.dll", "xinput1_3.dll",
            "msvcp100.dll", "msvcr100.dll"
        )
    )
}

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var selectedGameLabel: TextView
    private lateinit var storm4Button: Button
    private lateinit var revolutionButton: Button
    private var selectedProfile = GameProfile.REVOLUTION
    private val pickFolderRequest = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        updateSelection()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
        }
        val title = TextView(this).apply {
            text = "NARUTO STORM — ANDROID PROJECT"
            textSize = 22f
        }
        val description = TextView(this).apply {
            text = "Pilih edisi game terlebih dahulu, lalu pilih folder instalasinya. Pemeriksaan ini belum menjalankan game."
            textSize = 14f
            setPadding(0, 12, 0, 18)
        }
        selectedGameLabel = TextView(this).apply {
            textSize = 16f
            setPadding(0, 8, 0, 8)
        }
        storm4Button = Button(this).apply {
            text = "Naruto Storm 4 (PC)"
            setOnClickListener {
                selectedProfile = GameProfile.STORM_4
                updateSelection()
                output.text = "Profil Storm 4 dipilih. Sekarang pilih folder instalasi Storm 4 PC."
            }
        }
        revolutionButton = Button(this).apply {
            text = "Naruto Storm Revolution"
            setOnClickListener {
                selectedProfile = GameProfile.REVOLUTION
                updateSelection()
                output.text = "Profil Revolution dipilih. Aplikasi akan mencari NSUNSR.exe."
            }
        }
        val choose = Button(this).apply {
            text = "PILIH FOLDER GAME"
            setOnClickListener { chooseGameFolder() }
        }
        output = TextView(this).apply {
            textSize = 14f
            setTextIsSelectable(true)
            text = "Pilih salah satu game di atas."
            setPadding(0, 16, 0, 0)
        }

        root.addView(title)
        root.addView(description)
        root.addView(selectedGameLabel)
        root.addView(storm4Button)
        root.addView(revolutionButton)
        root.addView(choose)
        val scroll = ScrollView(this).apply { addView(output) }
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun updateSelection() {
        selectedGameLabel.text = "Game aktif: ${selectedProfile.title}"
        storm4Button.isEnabled = selectedProfile != GameProfile.STORM_4
        revolutionButton.isEnabled = selectedProfile != GameProfile.REVOLUTION
    }

    private fun chooseGameFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, pickFolderRequest)
    }

    @Deprecated("Use Activity Result APIs in a future UI refactor")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickFolderRequest || resultCode != RESULT_OK) return
        val tree = data?.data ?: return
        val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try {
            contentResolver.takePersistableUriPermission(tree, flags)
            val rootDocument = DocumentsContract.buildDocumentUriUsingTree(
                tree, DocumentsContract.getTreeDocumentId(tree)
            )
            output.text = inspectTree(tree, rootDocument, selectedProfile)
        } catch (e: Exception) {
            output.text = "Tidak dapat membaca folder: ${e.message ?: "izin/provider tidak mendukung"}"
        }
    }

    private data class Entry(val name: String, val uri: Uri, val isDirectory: Boolean)

    private fun children(tree: Uri, directory: Uri): List<Entry> {
        val documentId = DocumentsContract.getDocumentId(directory)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, documentId)
        val result = mutableListOf<Entry>()
        contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            ),
            null, null, null
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            while (cursor.moveToNext()) {
                val id = cursor.getString(idColumn)
                val name = cursor.getString(nameColumn) ?: continue
                val mime = cursor.getString(mimeColumn)
                result += Entry(
                    name,
                    DocumentsContract.buildDocumentUriUsingTree(tree, id),
                    mime == DocumentsContract.Document.MIME_TYPE_DIR
                )
            }
        }
        return result
    }

    private fun inspectTree(tree: Uri, rootDocument: Uri, profile: GameProfile): String {
        val files = linkedMapOf<String, Entry>()
        val queue = ArrayDeque<Pair<Uri, Int>>()
        queue.add(rootDocument to 0)
        var visited = 0
        val maxEntries = 20_000
        val maxDepth = 12

        while (queue.isNotEmpty() && visited < maxEntries) {
            val (folder, depth) = queue.removeFirst()
            if (depth > maxDepth) continue
            val entries = try {
                children(tree, folder)
            } catch (_: Exception) {
                emptyList()
            }
            for (entry in entries) {
                visited++
                if (visited > maxEntries) break
                if (!entry.isDirectory) files[entry.name.lowercase()] = entry
                else if (depth < maxDepth) queue.add(entry.uri to depth + 1)
            }
        }

        val executable = profile.executableNames.firstNotNullOfOrNull { files[it.lowercase()] }
        if (executable == null) {
            return buildString {
                appendLine("GAME TIDAK DITEMUKAN")
                appendLine("Profil: ${profile.title}")
                appendLine("Executable yang dicari: ${profile.executableNames.joinToString()}")
                appendLine("Item diperiksa: $visited")
                appendLine()
                append("Pastikan folder yang dipilih adalah folder instalasi game yang benar.")
            }
        }

        val header = readHeader(executable.uri)
        val report = StringBuilder()
        report.appendLine("GAME TERDETEKSI")
        report.appendLine("Profil: ${profile.title}")
        report.appendLine("Executable: ${executable.name}")
        report.appendLine("Item diperiksa: $visited")
        report.appendLine("Grafis target: ${profile.graphicsApi}")
        report.appendLine("Arsitektur target: ${profile.expectedArchitecture}")
        if (header == null) {
            report.appendLine("PE header: tidak valid, tidak terbaca, atau terpotong.")
        } else {
            report.appendLine("PE machine: 0x%04X".format(header.first))
            report.appendLine("Optional header: 0x%04X".format(header.second))
            report.appendLine("Arsitektur terdeteksi: ${describeArchitecture(header.first, header.second)}")
        }

        report.appendLine()
        report.appendLine("Berkas pendamping (indikator saja, bukan syarat mutlak):")
        for (file in profile.companionFiles) {
            report.append(if (files.containsKey(file.lowercase())) "[ADA] " else "[TIDAK ADA] ")
                .appendLine(file)
        }
        report.appendLine()
        report.appendLine("STATUS: folder dan executable terdeteksi; game belum dijalankan.")
        report.append("Runtime Windows, translasi CPU, backend grafis, audio, dan input masih perlu diintegrasikan serta diuji.")
        return report.toString()
    }

    private fun readHeader(uri: Uri): Pair<Int, Int>? {
        val data = contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(4096)
            val count = input.read(buffer)
            if (count <= 0) ByteArray(0) else buffer.copyOf(count)
        } ?: return null
        return parsePeHeader(data)
    }

    private fun describeArchitecture(machine: Int, magic: Int): String = when {
        machine == 0x014c && magic == 0x010b -> "x86 32-bit (PE32)"
        machine == 0x8664 && magic == 0x020b -> "x86-64 64-bit (PE32+)"
        machine == 0xaa64 && magic == 0x020b -> "ARM64 (PE32+)"
        else -> "tidak dikenal / tidak sesuai pasangan header umum"
    }

    private fun parsePeHeader(data: ByteArray): Pair<Int, Int>? {
        if (data.size < 0x40 || data[0] != 'M'.code.toByte() ||
            data[1] != 'Z'.code.toByte()) return null
        val peOffset = readU32(data, 0x3c) ?: return null
        if (peOffset < 0 || peOffset > data.size - 26) return null
        val p = peOffset.toInt()
        if (data[p] != 'P'.code.toByte() || data[p + 1] != 'E'.code.toByte() ||
            data[p + 2] != 0.toByte() || data[p + 3] != 0.toByte()) return null
        val machine = readU16(data, p + 4) ?: return null
        val optionalMagic = readU16(data, p + 24) ?: return null
        return machine to optionalMagic
    }

    private fun readU16(data: ByteArray, offset: Int): Int? {
        if (offset < 0 || offset + 2 > data.size) return null
        return (data[offset].toInt() and 0xff) or
            ((data[offset + 1].toInt() and 0xff) shl 8)
    }

    private fun readU32(data: ByteArray, offset: Int): Long? {
        if (offset < 0 || offset + 4 > data.size) return null
        return (data[offset].toLong() and 0xff) or
            ((data[offset + 1].toLong() and 0xff) shl 8) or
            ((data[offset + 2].toLong() and 0xff) shl 16) or
            ((data[offset + 3].toLong() and 0xff) shl 24)
    }
}
