package app.dutchkaro.ledger

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.time.LocalDate
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Only committed bills enter the vault. In-progress forms stay in memory.
class Vault(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "bills.v1"))
    private val alias = "DutchKaro.preview.v1"
    private val aad = alias.toByteArray()
    private val provider = "AndroidKeyStore"
    private fun key(create: Boolean): SecretKey {
        val keys = KeyStore.getInstance(provider).apply { load(null) }
        (keys.getKey(alias, null) as? SecretKey)?.let { return it }
        check(create)
        val spec = KeyGenParameterSpec.Builder(alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()
        return KeyGenerator.getInstance("AES", provider).run { init(spec); generateKey() }
    }

    fun save(bills: List<Bill>) {
        val data = JSONArray()
        for (b in bills) {
            val items = JSONArray()
            b.lines.forEach {
                items.put(JSONArray().put(it.name).put(it.mode.name).put(it.price).put(JSONArray(it.units)))
            }
            data.put(JSONObject().put("title", b.title).put("date", b.date.toString())
                .put("total", b.total).put("names", JSONArray(b.people)).put("payer", b.payer)
                .put("items", items).put("note", b.note))
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(true))
        check(cipher.iv.size == 12)
        cipher.updateAAD(aad)
        val bytes = cipher.iv + cipher.doFinal(data.toString().toByteArray())
        val stream = file.startWrite()
        try {
            stream.write(bytes)
            file.finishWrite(stream)
        } catch (e: Exception) {
            file.failWrite(stream)
            throw e
        }
    }

    fun load(): List<Bill>? {
        val bytes = try { file.readFully() } catch (e: java.io.FileNotFoundException) {
            if (file.baseFile.exists()) throw e
            return null
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(false), GCMParameterSpec(128, bytes, 0, 12))
        cipher.updateAAD(aad)
        val data = JSONArray(String(cipher.doFinal(bytes, 12, bytes.size - 12), Charsets.UTF_8))
        return List(data.length()) { i ->
            val b = data.getJSONObject(i)
            val names = b.getJSONArray("names")
            val rows = b.getJSONArray("items")
            val lines = List(rows.length()) { j ->
                val r = rows.getJSONArray(j)
                val units = r.getJSONArray(3)
                Line(r.getString(0), Mode.valueOf(r.getString(1)), r.getLong(2),
                    List(units.length()) { units.getLong(it) })
            }
            Bill(b.getString("title"), LocalDate.parse(b.getString("date")), b.getLong("total"),
                List(names.length()) { names.getString(it) }, b.getInt("payer"), lines, b.getString("note"))
        }
    }
}
