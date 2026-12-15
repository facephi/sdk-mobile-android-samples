package com.facephi.onboarding

import android.graphics.Bitmap
import com.facephi.core.data.AssetData

object ImageData {
    fun clear() {
        selphiBestImage = null
        selphiBestImageTokenized = null
        documentFace = null
        documentFront = null
        documentBack = null
        documentTokenFaceImage = null
    }

    var selphiBestImage: Bitmap? = null
    var selphiBestImageTokenized: AssetData? = null
    var documentFace: Bitmap? = null
    var documentFront: Bitmap? = null
    var documentBack: Bitmap? = null
    var documentTokenFaceImage: AssetData? = null
}