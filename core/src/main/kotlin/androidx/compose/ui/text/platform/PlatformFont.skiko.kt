@file:OptIn(InternalComposeUiApi::class)

package androidx.compose.ui.text.platform

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import org.polyfrost.compose.text.FontKeys

public fun Font(identity: String, getData: () -> ByteArray, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    LoadedFont(FontKeys.of(identity, getData), getData, weight, style, FontVariation.Settings())

public fun Font(
    identity: String,
    getData: () -> ByteArray,
    weight: FontWeight = FontWeight.Normal,
    style: FontStyle = FontStyle.Normal,
    variationSettings: FontVariation.Settings = FontVariation.Settings(weight, style),
): Font = LoadedFont(FontKeys.of(identity, getData), getData, weight, style, variationSettings)

public fun Font(identity: String, data: ByteArray, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    LoadedFont(FontKeys.of(identity, data), { data }, weight, style, FontVariation.Settings())

public fun Font(
    identity: String,
    data: ByteArray,
    weight: FontWeight = FontWeight.Normal,
    style: FontStyle = FontStyle.Normal,
    variationSettings: FontVariation.Settings = FontVariation.Settings(weight, style),
): Font = LoadedFont(FontKeys.of(identity, data), { data }, weight, style, variationSettings)
