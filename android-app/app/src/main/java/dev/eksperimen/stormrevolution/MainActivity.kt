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

class MainActivity : Activity() {
    private lateinit var output: TextView
    private val pickFolderRequest = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
        }
        val title = TextView(this).apply {
            text = "Storm Revolution — Compatibility Check"
            textSize = 22f
        }
        val description = TextView(this).apply {
            text = "Pemeriksa folder dan arsitektur executable. Aplikasi ini belum menjalankan game."
            textSize = 14f
            setPadding(0, 12, 0, 20)
        }
        val choose = Button(this).apply {
            text = "Pilih folder game"
            setOnClickListener { chooseGameFolder() }
        }
        output = TextView(this).apply {
            textSize = 14f
            setTextIsSelectable(true)
            text = "Pilih folder instalasi game untuk memulai pemeriksaan."
        }
        root.addView(title)
        root.addView(description)
        root.addView(choose)
        val scroll = ScrollView(this).apply {
            addView(output)
        }
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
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
            output.text = inspectTree(tree, rootDocument)
        } catch (e: Exception) {
            output.text = "Tidak dapat membaca folder yang dipilih: ${e.message ?: "izin atau provider tidak mendukung"}"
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
                val uri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
                result += Entry(name, uri, mime == DocumentsContract.Document.MIME_TYPE_DIR)
            }
        }
        return result
    }

    private fun inspectTree(tree: Uri, rootDocument: Uri): String {
        val found = linkedMapOf<String, Entry>()
        val queue = ArrayDeque<Pair<Uri, Int>>()
        queue.add(rootDocument to 0)
        var visited = 0
        val maxEntries = 20_000
        val maxDepth = 12
        while (queue.isNotEmpty() && visited < maxEntries) {
            val (folder, depth) = queue.removeFirst()
            if (depth > maxDepth) continue
            val entries = try { children(tree, folder) } catch (e: Exception) { emptyList() }
            for (entry in entries) {
                visited++
                if (visited > maxEntries) break
                if (entry.name.equals("NSUNSR.exe", ignoreCase = true)) {
                    found["NSUNSR.exe"] = entry
                }
                if (!entry.isDirectory) found[entry.name.lowercase()] = entry
                else if (depth < maxDepth) queue.add(entry.uri to depth + 1)
            }
        }

        val exe = found["NSUNSR.exe"]
        if (exe == null) {
            return "NSUNSR.exe tidak ditemukan.\n\nItem yang diperiksa: $visited\nPeriksa apakah folder yang dipilih adalah folder instalasi game."
        }

        val bytes = contentResolver.openInputStream(exe.uri)?.use { input ->
            val buffer = ByteArray(4096)
            val count = input.read(buffer)
            if (count <= 0) ByteArray(0) else buffer.copyOf(count)
        } ?: ByteArray(0)
        val pe = parsePeHeader(bytes)
        val dlls = listOf(
            "d3d9.dll", "d3dx9_43.dll", "nusound2_win.dll", "steam_api.dll",
            "dinput8.dll", "xinput1_3.dll", "msvcp100.dll", "msvcr100.dll"
        )
        val report = StringBuilder()
        report.append("Folder diperiksa: ").append(visited).append(" item\n")
        report.append("Executable: ").append(exe.name).append("\n")
        report.append("SHA-256 (header yang dibaca tidak cukup untuk hash file penuh): ")
            .append("tidak dihitung\n\n")
        if (pe == null) {
            report.append("PE HEADER: tidak valid atau terpotong.\n")
        } else {
            report.append("PE machine: 0x%04X".format(pe.first)).append("\n")
            report.append("Optional header: 0x%04X".format(pe.second)).append("\n")
            report.append("Arsitektur: ")
                .append(if (pe.first == 0x014c && pe.second == 0x010b) "x86 32-bit" else "bukan x86 PE32")
                .append("\n")
        }
        report.append("\nDLL pendamping yang ditemukan pada folder terpilih dan subfolder:\n")
        for (dll in dlls) {
            report.append(if (found.containsKey(dll)) "[OK] " else "[--] ")
                .append(dll).append("\n")
        }
        report.append("\nSTATUS: pemeriksaan berkas saja. Game belum dapat dijalankan oleh aplikasi ini.\n")
        report.append("Masih diperlukan runtime Windows x86 32-bit, Win32 API, D3D9, audio, dan input yang kompatibel.")
        return report.toString()
    }

    private fun parsePeHeader(data: ByteArray): Pair<Int, Int>? {
        if (data.size < 0x40 || data[0] != 'M'.code.toByte() || data[1] != 'Z'.code.toByte()) return null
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
