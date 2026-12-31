package org.polyfrost.compose.text

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.polyfrost.compose.backend.PolyFontSource
import java.io.File

public fun Font(resource: String, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    PolyFontSource("res:$resource", { readFontResource(resource) }, weight, style)

public fun Font(file: File, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    PolyFontSource("file:${file.absolutePath}", { file.readBytes() }, weight, style)

public fun Font(identity: String, data: ByteArray, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    PolyFontSource("bytes:${FontKeys.of(identity, data)}", { data }, weight, style)

public fun Font(identity: String, getData: () -> ByteArray, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    PolyFontSource("bytes:${FontKeys.of(identity, getData)}", getData, weight, style)
