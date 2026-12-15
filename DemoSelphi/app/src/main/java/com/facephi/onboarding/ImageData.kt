package com.facephi.onboarding

import android.graphics.Bitmap
import com.facephi.core.data.AssetData

object ImageData {
    fun clear() {
        selphiBestImage = null
        selphiBestImageTokenized = null
    }

    var selphiBestImage: Bitmap? = null
    var selphiBestImageTokenized: AssetData? = null
}