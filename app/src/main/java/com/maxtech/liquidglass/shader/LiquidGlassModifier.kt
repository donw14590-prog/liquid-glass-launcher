package com.maxtech.liquidglass.shader

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.intellij.lang.annotations.Language

@Language("AGSL")
private const val LIQUID_GLASS_SHADER = """
    uniform shader content;
    uniform float2 resolution;
    uniform float4 tintColor;
    uniform float cornerRadius;
    uniform float specularIntensity;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
    }

    half4 main(float2 fragCoord) {
        float2 center = resolution * 0.5;
        float2 p = fragCoord - center;
        float dist = sdRoundedBox(p, center, cornerRadius);

        float edgeMask = smoothstep(-18.0, 0.0, dist);
        float2 normal = normalize(p + 0.0001);

        float2 refractedCoord = fragCoord - normal * (edgeMask * 6.5);
        half4 baseSample = content.eval(clamp(refractedCoord, float2(0.0), resolution));

        float lightAngle = dot(normal, normalize(float2(-0.6, -0.8)));
        float specular = pow(max(lightAngle, 0.0), 3.0) * edgeMask * specularIntensity;

        half3 glassRGB = mix(baseSample.rgb, tintColor.rgb, tintColor.a);
        glassRGB += half3(specular);

        return half4(glassRGB, 1.0);
    }
"""

fun Modifier.liquidGlass(
    cornerRadius: Dp = 28.dp,
    blurRadius: Float = 42f,
    tintColor: Color = Color.White.copy(alpha = 0.16f),
    accentGlow: Color = Color(0xFF007AFF),
    specularIntensity: Float = 0.45f,
    performanceMode: Boolean = false
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)

    val glassEffect = remember(blurRadius, tintColor, specularIntensity, performanceMode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !performanceMode) {
            val blur = RenderEffect.createBlurEffect(
                blurRadius, blurRadius, Shader.TileMode.CLAMP
            )
            val runtimeShader = RuntimeShader(LIQUID_GLASS_SHADER).apply {
                setFloatUniform(
                    "tintColor",
                    tintColor.red, tintColor.green, tintColor.blue, tintColor.alpha
                )
                setFloatUniform("specularIntensity", specularIntensity)
            }
            val shaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
            RenderEffect.createChainEffect(shaderEffect, blur).asComposeRenderEffect()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            RenderEffect.createBlurEffect(
                blurRadius, blurRadius, Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        } else {
            null
        }
    }

    this
        .clip(shape)
        .graphicsLayer {
            if (glassEffect != null) {
                renderEffect = glassEffect
            }
        }
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    tintColor.copy(alpha = (tintColor.alpha + 0.08f).coerceAtMost(0.4f)),
                    tintColor,
                    accentGlow.copy(alpha = 0.05f)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.12f),
                    accentGlow.copy(alpha = 0.25f)
                )
            ),
            shape = shape
        )
}
