package com.facephi.onboarding.utils

import com.facephi.core.data.AssetData

/**
 * Short description of a tokenized asset for the demo logs.
 *
 * [AssetData.data] is what has to be sent to the backend: the fileKey of the asset (MIDAPI in synchronous mode)
 * or the encrypted asset (integrator mode). The SDK does not return the data unencrypted.
 */
fun AssetData?.describe(): String =
    this?.let { "${it.context} (${it.data.length} chars)" } ?: "not received"
