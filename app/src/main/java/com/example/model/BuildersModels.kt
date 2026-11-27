package com.example.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import com.example.R

enum class AppTab {
    Portal,
    Showcase,
    PwaKit
}

enum class PortalConnectionState {
    Loading,
    Live,
    OfflineError,
    LocalOfflineShell
}

enum class PwaFileTab(val fileName: String, val label: String) {
    Manifest("manifest.json", "manifest.json"),
    ServiceWorker("sw.js", "sw.js"),
    HtmlEntry("index.html", "index.html")
}

enum class ProjectCategory(val label: String) {
    All("All"),
    CustomHomes("Custom Homes"),
    Commercial("Commercial"),
    Renovations("Renovations")
}

data class ProjectShowcase(
    val id: String,
    val title: String,
    val location: String,
    val category: ProjectCategory,
    val areaSqFt: String,
    val duration: String,
    val structuralSystem: String,
    val summary: String,
    val highlights: List<String>,
    @DrawableRes val imageRes: Int
)

data class PwaManifestSummary(
    val appName: String,
    val shortName: String,
    val themeColor: String,
    val backgroundColor: String,
    val display: String,
    val startUrl: String,
    val iconSpecs: List<String>,
    val hasServiceWorkerHooks: Boolean
)

data class PwaAssetBundle(
    val manifestJson: String = "",
    val serviceWorkerJs: String = "",
    val indexHtml: String = "",
    val offlineHtml: String = "",
    val iconPreview: Bitmap? = null,
    val summary: PwaManifestSummary? = null
)

object BuildersShowcaseData {
    val projects: List<ProjectShowcase> = listOf(
        ProjectShowcase(
            id = "crestview-villa",
            title = "Crestview Cantilever Villa",
            location = "Marin Ridge",
            category = ProjectCategory.CustomHomes,
            areaSqFt = "4,850 sq ft",
            duration = "14 Months",
            structuralSystem = "Post-tensioned slab & structural steel",
            summary = "Bespoke limestone and cedar residence anchored by a 16-foot cantilevered steel roof canopy and zero-edge reflecting terrace.",
            highlights = listOf(
                "Custom architectural millwork and thermally broken glazing",
                "Radiant hydronic limestone flooring throughout",
                "Integrated rainwater harvesting & solar roof array"
            ),
            imageRes = R.drawable.img_project_villa
        ),
        ProjectShowcase(
            id = "foundry-studio",
            title = "Foundry Timber & Steel Studio",
            location = "Arts District",
            category = ProjectCategory.Commercial,
            areaSqFt = "7,200 sq ft",
            duration = "9 Months",
            structuralSystem = "Exposed wide-flange steel trusses",
            summary = "Adaptive commercial fit-out transforming an industrial bay into a sunlit multi-team headquarters with acoustic oak baffles.",
            highlights = listOf(
                "Mezzanine structural steel insertion with glass balustrade",
                "Poured terrazzo floor with brass expansion strips",
                "Modular acoustic conference suites for field and design teams"
            ),
            imageRes = R.drawable.img_project_loft
        ),
        ProjectShowcase(
            id = "courtyard-pavilion",
            title = "Walnut Courtyard Pavilion",
            location = "Oakwood",
            category = ProjectCategory.Renovations,
            areaSqFt = "2,350 sq ft",
            duration = "6 Months",
            structuralSystem = "Glulam ridge beam & steel portal frame",
            summary = "Full rear elevation extension uniting a honed travertine kitchen with a cedar-clad garden studio through steel-framed doors.",
            highlights = listOf(
                "Seamless indoor-outdoor limestone threshold",
                "Fluted American walnut custom cabinetry",
                "Skylit Douglas fir ceiling coffers"
            ),
            imageRes = R.drawable.img_project_renovation
        )
    )
}
