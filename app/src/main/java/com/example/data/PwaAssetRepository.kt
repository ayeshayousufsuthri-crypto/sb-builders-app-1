package com.example.data

import android.content.Context
import android.graphics.BitmapFactory
import com.example.model.PwaAssetBundle
import com.example.model.PwaManifestSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class PwaAssetRepository(private val context: Context) {

    suspend fun loadPwaBundle(): PwaAssetBundle = withContext(Dispatchers.IO) {
        val manifest = readAssetText("manifest.json")
        val sw = readAssetText("sw.js")
        val indexHtml = readAssetText("index.html")
        val offlineHtml = readAssetText("offline.html")
        val iconBitmap = runCatching {
            context.assets.open("icons/icon-192.png").use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()

        val summary = parseSummary(manifest, sw)
        PwaAssetBundle(
            manifestJson = manifest,
            serviceWorkerJs = sw,
            indexHtml = indexHtml,
            offlineHtml = offlineHtml,
            iconPreview = iconBitmap,
            summary = summary
        )
    }

    private fun readAssetText(path: String): String {
        return runCatching {
            context.assets.open(path).bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }

    private fun parseSummary(manifestJson: String, swJs: String): PwaManifestSummary? {
        if (manifestJson.isBlank()) return null
        return runCatching {
            val json = JSONObject(manifestJson)
            val iconsArray = json.optJSONArray("icons")
            val iconSpecs = buildList {
                if (iconsArray != null) {
                    for (i in 0 until iconsArray.length()) {
                        val iconObj = iconsArray.getJSONObject(i)
                        val sizes = iconObj.optString("sizes")
                        val purpose = iconObj.optString("purpose", "any")
                        add("$sizes ($purpose)")
                    }
                }
            }
            val hasHooks = swJs.contains("install") &&
                swJs.contains("activate") &&
                swJs.contains("fetch")

            PwaManifestSummary(
                appName = json.optString("name", "S&B Builders"),
                shortName = json.optString("short_name", "S&B Builders"),
                themeColor = json.optString("theme_color", "#1E3851"),
                backgroundColor = json.optString("background_color", "#F7F5F0"),
                display = json.optString("display", "standalone"),
                startUrl = json.optString("start_url", "/"),
                iconSpecs = iconSpecs,
                hasServiceWorkerHooks = hasHooks
            )
        }.getOrNull()
    }
}
