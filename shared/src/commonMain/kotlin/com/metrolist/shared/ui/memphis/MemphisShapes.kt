/*
 * Piwsic, a fork of Metrolist (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:Suppress("FunctionName", "UNUSED_PARAMETER")

package com.metrolist.shared.ui.memphis

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape as FoundationRoundedCornerShape

// Stand-ins for the foundation functions of the same name: importing these instead gives a screen sharp corners
// without touching its layout code, which keeps merges from Metrolist small.

typealias RoundedCornerShape = FoundationRoundedCornerShape

private val Sharp = FoundationRoundedCornerShape(0.dp)

/** For pills and round buttons. Avatars keep the foundation shape of this name. */
val CircleShape: RoundedCornerShape = Sharp

fun RoundedCornerShape(corner: CornerSize): RoundedCornerShape = Sharp

fun RoundedCornerShape(size: Dp): RoundedCornerShape = Sharp

fun RoundedCornerShape(size: Float): RoundedCornerShape = Sharp

fun RoundedCornerShape(percent: Int): RoundedCornerShape = Sharp

fun RoundedCornerShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): RoundedCornerShape = Sharp

fun RoundedCornerShape(
    topStart: Float = 0f,
    topEnd: Float = 0f,
    bottomEnd: Float = 0f,
    bottomStart: Float = 0f,
): RoundedCornerShape = Sharp

fun RoundedCornerShape(
    topStartPercent: Int = 0,
    topEndPercent: Int = 0,
    bottomEndPercent: Int = 0,
    bottomStartPercent: Int = 0,
): RoundedCornerShape = Sharp

/** Squares off rounded shapes and pills. Shapes with a character of their own, such as Material's cookies, stay. */
internal fun Shape.sharp(): Shape = if (this is CornerBasedShape) RectangleShape else this
