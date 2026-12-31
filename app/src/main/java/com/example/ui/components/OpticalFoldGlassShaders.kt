// Optical Fold AGSL shaders adapted from the Apache-2.0 measured optical model
// (GlassShaderSource, GlassSourceMapSource, GlassRestMapTable, GlassNormalSource,
// GlassOklabSource, GlassMaterial, GlassStyle).
package com.example.ui.components

/**
 * Pure Kotlin AGSL shader source for the Optical Fold Liquid Glass engine.
 *
 * Implements the 12-knot measured resting-corner source map, straight-run edge-folding
 * refraction, smooth wide-pill dome normals, inward-only dispersion with rim clamping,
 * sharp-rim 19-tap interior scatter, local-contrast legibility tinting, fixed dark
 * luminance lift, bead bevel specular lighting, inward shadow, optional light-mode
 * dark edge contour, fingertip illumination + micro-swell, and liquid neck fusion (`smin`).
 *
 * Adapted to `drawBackdrop`'s `(uSize, uOffset)` coordinate space where `uOffset` is
 * `(-padding, -padding)` in pixels.
 */
internal const val OPTICAL_FOLD_SHADER_SOURCE: String = """
uniform shader content;
uniform float2 uSize;
uniform float2 uOffset;
uniform float4 uRadii;
uniform float uRefractBand;
uniform float uFormation;
uniform float uEdgeFold;
uniform float uAberration;
uniform float uBlur;
uniform float uRimSoft;
uniform float4 uTint;
uniform float uLift;
uniform float uLegibility;
uniform float uBevel;
uniform float uBevelPeak;
uniform float2 uLight;
uniform float uSpecular;
uniform float uSpecularPow;
uniform float uCounterLight;
uniform float uEdgeLight;
uniform float uHiChroma;
uniform float uEdgeShadow;
uniform float uInnerShadow;
uniform float2 uTouch;
uniform float uTouchAmt;
uniform float4 uFuse;
uniform float2 uFuseShape;
uniform float3 uHighlightColor;

float smin(float a, float b, float k) {
    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
    return mix(b, a, h) - k * h * (1.0 - h);
}

float pickCornerRadius(float2 p, float4 r) {
    if (p.x < 0.0) {
        return p.y < 0.0 ? r.x : r.w;
    }
    return p.y < 0.0 ? r.y : r.z;
}

float sdRoundRect(float2 p, float2 halfSize, float4 r) {
    float maxR = min(halfSize.x, halfSize.y);
    float radius = clamp(pickCornerRadius(p, r), 0.0, maxR);
    float2 q = abs(p) - halfSize + radius;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
}

float sdShape(float2 p, float2 halfSize, float4 r) {
    float d = sdRoundRect(p, halfSize, r);
    if (uFuseShape.y > 0.0) {
        float dNeighbor = sdRoundRect(p - uFuse.xy, uFuse.zw, float4(uFuseShape.x));
        return smin(d, dNeighbor, uFuseShape.y);
    }
    return d;
}

float3 gradRoundRect(float2 p, float2 halfSize, float4 r) {
    float inradius = min(halfSize.x, halfSize.y);
    float radius = clamp(pickCornerRadius(p, r), 0.0, inradius);
    float2 q = abs(p) - halfSize + radius;
    float2 s = float2(p.x < 0.0 ? -1.0 : 1.0, p.y < 0.0 ? -1.0 : 1.0);
    float2 nClosed;
    if (q.x > 0.0 && q.y > 0.0) {
        float qLen = length(q);
        nClosed = (qLen > 0.0001) ? (q / qLen) * s : normalize(s);
    } else if (q.x > q.y) {
        nClosed = float2(s.x, 0.0);
    } else {
        nClosed = float2(0.0, s.y);
    }

    if (uFuseShape.y <= 0.0 && uRefractBand < inradius * 0.75) {
        return float3(nClosed, 1.0);
    }

    float eps = clamp(max(uRefractBand, 3.0) * 0.3, 1.0, 16.0);
    float dx = sdShape(p + float2(eps, 0.0), halfSize, r)
             - sdShape(p - float2(eps, 0.0), halfSize, r);
    float dy = sdShape(p + float2(0.0, eps), halfSize, r)
             - sdShape(p - float2(0.0, eps), halfSize, r);
    float2 g = float2(dx, dy);
    float gLen = length(g);
    float axisFade = smoothstep(0.15, 0.80, gLen / max(2.0 * eps, 0.0001));
    float2 nDiff = (gLen > 0.0001) ? (g / gLen) : nClosed;

    if (uFuseShape.y > 0.0) {
        return float3(nDiff, axisFade);
    }

    float aspect = max(halfSize.x, halfSize.y) / max(inradius, 0.0001);
    float domeWeight = smoothstep(1.5, 3.0, aspect)
                     * smoothstep(0.75, 1.0, uRefractBand / max(inradius, 0.0001));
    float2 domeDir = float2(p.x / max(halfSize.x, 0.0001), p.y / max(halfSize.y, 0.0001));
    float domeLen = length(domeDir);
    float2 nDome = (domeLen > 0.0001) ? (domeDir / domeLen) : nDiff;
    float2 blended = mix(nDiff, nDome, domeWeight);
    float bLen = length(blended);
    float2 nOut = (bLen > 0.0001) ? (blended / bLen) : nClosed;
    return float3(nOut, axisFade);
}

float cornerWeight(float2 p, float2 halfSize, float4 r) {
    float maxR = min(halfSize.x, halfSize.y);
    float radius = min(clamp(pickCornerRadius(p, r), 0.0, maxR), maxR);
    float2 q = abs(p) - halfSize + radius;
    float soft = max(radius * 0.2, 1.0);
    return smoothstep(-soft, 0.0, min(q.x, q.y));
}

float restSourceMeasured(float u) {
    const float u0  = 0.138889; const float v0  = 0.875903;
    const float u1  = 0.162037; const float v1  = 0.823079;
    const float u2  = 0.185185; const float v2  = 0.784259;
    const float u3  = 0.219907; const float v3  = 0.741898;
    const float u4  = 0.254630; const float v4  = 0.711296;
    const float u5  = 0.300926; const float v5  = 0.681921;
    const float u6  = 0.347222; const float v6  = 0.661713;
    const float u7  = 0.439815; const float v7  = 0.642755;
    const float u8  = 0.532407; const float v8  = 0.649884;
    const float u9  = 0.625000; const float v9  = 0.681898;
    const float u10 = 0.729167; const float v10 = 0.745278;
    const float u11 = 0.833333; const float v11 = 0.833333;

    if (u <= u0) return v0;
    if (u < u1)  return mix(v0, v1, (u - u0) / (u1 - u0));
    if (u < u2)  return mix(v1, v2, (u - u1) / (u2 - u1));
    if (u < u3)  return mix(v2, v3, (u - u2) / (u3 - u2));
    if (u < u4)  return mix(v3, v4, (u - u3) / (u4 - u3));
    if (u < u5)  return mix(v4, v5, (u - u4) / (u5 - u4));
    if (u < u6)  return mix(v5, v6, (u - u5) / (u6 - u5));
    if (u < u7)  return mix(v6, v7, (u - u6) / (u7 - u6));
    if (u < u8)  return mix(v7, v8, (u - u7) / (u8 - u7));
    if (u < u9)  return mix(v8, v9, (u - u8) / (u9 - u8));
    if (u < u10) return mix(v9, v10, (u - u9) / (u10 - u9));
    if (u < u11) {
        float h = u11 - u10;
        float t = (u - u10) / h;
        float t2 = t * t;
        float t3 = t2 * t;
        float m0 = (v10 - v9) / (u10 - u9);
        float m1 = 1.0;
        return (2.0 * t3 - 3.0 * t2 + 1.0) * v10
             + (t3 - 2.0 * t2 + t) * h * m0
             + (-2.0 * t3 + 3.0 * t2) * v11
             + (t3 - t2) * h * m1;
    }
    return u;
}

float foldSource(float u, float formation, float corner) {
    float full;
    if (u >= 0.9) {
        full = u;
    } else if (u >= 0.52) {
        full = 0.71 + 0.5 * (u - 0.52);
    } else if (u >= 0.28) {
        full = 0.70;
    } else {
        full = 0.71 + 1.2857 * (0.28 - u);
    }
    float v = 1.0 - u;
    float straight = (uEdgeFold > 0.0) ? (u + uEdgeFold * v * v * v) : (u + 0.06 * v * v);
    float rest = mix(straight, restSourceMeasured(u), clamp(corner, 0.0, 1.0));
    return mix(rest, full, clamp(formation, 0.0, 1.0));
}

half3 backdropAt(float2 p, float2 halfSize, float2 minBound, float2 maxBound) {
    float2 sampleCoord = clamp(p + halfSize - uOffset, minBound, maxBound);
    half4 c = content.eval(sampleCoord);
    if (c.a > half(0.004)) {
        return c.rgb / c.a;
    }
    return c.rgb;
}

float2 tapRotation(float2 coord) {
    float angle = 6.2831853 * fract(52.9829189 * fract(dot(coord, float2(0.06711056, 0.00583715))));
    return float2(cos(angle), sin(angle));
}

float2 rotateTap(float2 v, float2 cs) {
    return float2(v.x * cs.x - v.y * cs.y, v.x * cs.y + v.y * cs.x);
}

half3 blurredAt(float2 p, float radius, float2 rot, float2 halfSize, float2 minBound, float2 maxBound) {
    if (radius < 0.5) {
        return backdropAt(p, halfSize, minBound, maxBound);
    }
    if (radius < 4.0) {
        half3 acc = backdropAt(p, halfSize, minBound, maxBound) * half(2.0);
        acc += backdropAt(p + rotateTap(float2( 0.7071,  0.7071) * radius, rot), halfSize, minBound, maxBound);
        acc += backdropAt(p + rotateTap(float2(-0.7071,  0.7071) * radius, rot), halfSize, minBound, maxBound);
        acc += backdropAt(p + rotateTap(float2( 0.7071, -0.7071) * radius, rot), halfSize, minBound, maxBound);
        acc += backdropAt(p + rotateTap(float2(-0.7071, -0.7071) * radius, rot), halfSize, minBound, maxBound);
        return acc / half(6.0);
    }
    half3 acc = backdropAt(p, halfSize, minBound, maxBound);
    float r1 = radius * 0.38;
    float r2 = radius * 0.70;
    float r3 = radius;
    // Inner ring (6 taps)
    acc += backdropAt(p + rotateTap(float2( 1.0000,  0.0000) * r1, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.5000,  0.8660) * r1, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.5000,  0.8660) * r1, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-1.0000,  0.0000) * r1, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.5000, -0.8660) * r1, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.5000, -0.8660) * r1, rot), halfSize, minBound, maxBound);
    // Mid ring (6 taps, rotated 30 deg)
    acc += backdropAt(p + rotateTap(float2( 0.8660,  0.5000) * r2, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.0000,  1.0000) * r2, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.8660,  0.5000) * r2, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.8660, -0.5000) * r2, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.0000, -1.0000) * r2, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.8660, -0.5000) * r2, rot), halfSize, minBound, maxBound);
    // Outer ring (6 taps)
    acc += backdropAt(p + rotateTap(float2( 0.9659, -0.2588) * r3, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.7071,  0.7071) * r3, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.2588,  0.9659) * r3, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.9659,  0.2588) * r3, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2(-0.7071, -0.7071) * r3, rot), halfSize, minBound, maxBound);
    acc += backdropAt(p + rotateTap(float2( 0.2588, -0.9659) * r3, rot), halfSize, minBound, maxBound);
    return acc / half(19.0);
}

float luma(half3 c) {
    return dot(float3(c), float3(0.2126, 0.7152, 0.0722));
}

float3 srgbToLinear(float3 c) {
    float3 lo = c / 12.92;
    float3 hi = pow(max((c + 0.055) / 1.055, float3(0.0)), float3(2.4));
    return float3(
        c.r <= 0.04045 ? lo.r : hi.r,
        c.g <= 0.04045 ? lo.g : hi.g,
        c.b <= 0.04045 ? lo.b : hi.b
    );
}

float3 linearToSrgb(float3 c) {
    float3 clamped = max(c, float3(0.0));
    float3 lo = clamped * 12.92;
    float3 hi = 1.055 * pow(clamped, float3(1.0 / 2.4)) - 0.055;
    return float3(
        clamped.r <= 0.0031308 ? lo.r : hi.r,
        clamped.g <= 0.0031308 ? lo.g : hi.g,
        clamped.b <= 0.0031308 ? lo.b : hi.b
    );
}

float3 linearToOklab(float3 c) {
    float l = 0.4122214708 * c.r + 0.5363325363 * c.g + 0.0514459929 * c.b;
    float m = 0.2119034982 * c.r + 0.6806995451 * c.g + 0.1073969566 * c.b;
    float s = 0.0883024619 * c.r + 0.2817188376 * c.g + 0.6299787005 * c.b;
    float l_ = pow(max(l, 0.0), 1.0 / 3.0);
    float m_ = pow(max(m, 0.0), 1.0 / 3.0);
    float s_ = pow(max(s, 0.0), 1.0 / 3.0);
    return float3(
        0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_,
        1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_,
        0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_
    );
}

float3 oklabToLinear(float3 lab) {
    float l_ = lab.x + 0.3963377774 * lab.y + 0.2158037573 * lab.z;
    float m_ = lab.x - 0.1055613458 * lab.y - 0.0638541728 * lab.z;
    float s_ = lab.x - 0.0894841775 * lab.y - 1.2914855480 * lab.z;
    float l = l_ * l_ * l_;
    float m = m_ * m_ * m_;
    float s = s_ * s_ * s_;
    return float3(
        +4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
        -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
        -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
    );
}

half3 applyHighlight(half3 col, float h, float hiChroma, half3 hiColor) {
    float3 hc = float3(hiColor);
    float3 additive = float3(col) + hc * h;
    if (hiChroma <= 0.001) {
        return half3(additive);
    }
    float3 lab = linearToOklab(srgbToLinear(float3(col)));
    lab.x = clamp(lab.x + h * 0.90, 0.0, 1.0);
    lab.yz *= (1.0 + h * 1.20);
    float3 whiteLift = linearToSrgb(clamp(oklabToLinear(lab), float3(0.0), float3(1.0)));
    float colorAmt = clamp(1.0 - min(hc.r, min(hc.g, hc.b)), 0.0, 1.0);
    float3 tintedLift = mix(whiteLift, additive, colorAmt);
    return half3(mix(additive, tintedLift, hiChroma));
}

half4 main(float2 coord) {
    float2 halfSize = uSize * 0.5;
    float2 p = (coord + uOffset) - halfSize;
    float2 minBound = -uOffset + float2(0.5);
    float2 maxBound = (uSize - uOffset) - float2(0.5);

    float2 local = p + halfSize;
    float2 touchDelta = local - uTouch;
    float touchSigma = clamp(min(uSize.x, uSize.y) * 0.85, 42.0, 125.0);
    float touchAmt = clamp(uTouchAmt, 0.0, 1.15);
    float touchDist2 = dot(touchDelta, touchDelta);
    float touchGauss = exp(-touchDist2 / (touchSigma * touchSigma));
    float touchFall = touchGauss * touchAmt;
    float2 pSample = p - touchDelta * (touchFall * 0.28);

    float d = sdShape(p, halfSize, uRadii);
    float depth = max(-d, 0.0);
    float3 ga = gradRoundRect(p, halfSize, uRadii);
    float2 n = ga.xy;
    float axisFade = ga.z;
    float corner = cornerWeight(p, halfSize, uRadii);

    float2 push = float2(0.0);
    float2 pushR = float2(0.0);
    float2 pushB = float2(0.0);
    float bend = 0.0;
    if (uRefractBand > 0.5) {
        float W = uRefractBand;
        float u = clamp(depth / W, 0.0, 1.0);
        float src = foldSource(u, uFormation, corner);
        float shift = (depth < W) ? max(src * W - depth, 0.0) : 0.0;
        shift *= axisFade * smoothstep(0.0, 1.5, depth);
        float mirrorZone = (1.0 - smoothstep(0.24, 0.32, u)) * max(uFormation, max(corner * 0.65, clamp(uEdgeFold * 0.55, 0.0, 0.65)));
        float delta = uAberration * W * 0.5 * mirrorZone;
        push = -n * shift;
        pushR = -n * (shift + delta);
        pushB = -n * max(shift - delta, 0.0);
        bend = clamp(abs(shift) / W, 0.0, 1.0);
    }

    float rimSoftPx = max(uRimSoft, 0.0);
    float2 softOff = n * rimSoftPx;
    half3 baseR = (rimSoftPx > 0.05)
        ? (backdropAt(pSample + pushR, halfSize, minBound, maxBound) * half(0.5)
           + backdropAt(pSample + pushR + softOff, halfSize, minBound, maxBound) * half(0.25)
           + backdropAt(pSample + pushR - softOff, halfSize, minBound, maxBound) * half(0.25))
        : backdropAt(pSample + pushR, halfSize, minBound, maxBound);
    half3 baseG = (rimSoftPx > 0.05)
        ? (backdropAt(pSample + push, halfSize, minBound, maxBound) * half(0.5)
           + backdropAt(pSample + push + softOff, halfSize, minBound, maxBound) * half(0.25)
           + backdropAt(pSample + push - softOff, halfSize, minBound, maxBound) * half(0.25))
        : backdropAt(pSample + push, halfSize, minBound, maxBound);
    half3 baseB = (rimSoftPx > 0.05)
        ? (backdropAt(pSample + pushB, halfSize, minBound, maxBound) * half(0.5)
           + backdropAt(pSample + pushB + softOff, halfSize, minBound, maxBound) * half(0.25)
           + backdropAt(pSample + pushB - softOff, halfSize, minBound, maxBound) * half(0.25))
        : backdropAt(pSample + pushB, halfSize, minBound, maxBound);
    half3 sharp = half3(baseR.r, baseG.g, baseB.b);

    float e = (uRefractBand > 0.5)
        ? clamp(depth / max(uRefractBand, 1.0), 0.0, 1.0)
        : 1.0;
    float2 rot = tapRotation(coord);
    half3 soft = blurredAt(pSample + push, uBlur * e, rot, halfSize, minBound, maxBound);
    float rimSharp = (1.0 - e) * (1.0 - e);
    half3 bg = mix(soft, sharp, half(clamp(rimSharp, 0.0, 1.0)));

    float contrast = clamp(abs(luma(sharp) - luma(soft)) * 4.0, 0.0, 1.0);
    float strength = clamp(uTint.a + contrast * uLegibility * 0.25, 0.0, 0.92);
    half3 col = mix(bg, half3(uTint.rgb), half(strength)) + half3(half(uLift));

    float peakAt = clamp(uBevelPeak, 0.0, 0.9) * uBevel;
    float bevelBand = (peakAt < 0.5)
        ? smoothstep(uBevel, 0.0, depth)
        : smoothstep(0.0, peakAt, depth) * smoothstep(uBevel, peakAt, depth);
    float innerLine = max(smoothstep(uBevel * 2.2, 0.0, depth) - bevelBand, 0.0);
    col -= half3(half(innerLine * uInnerShadow));

    float facing = dot(n, uLight);
    float key = pow(max(facing, 0.0), uSpecularPow) * bevelBand;
    float counter = pow(max(-facing, 0.0), uSpecularPow) * bevelBand * uCounterLight;
    float edgeLine = smoothstep(2.0, 0.0, depth) * 0.5
                   * (max(facing, 0.0) + uCounterLight * max(-facing, 0.0));
    float heldGlow = 0.05
                   * exp(-max(depth - 0.67 * uBevel, 0.0) / max(uBevel, 1.0))
                   * (max(facing, 0.0) + uCounterLight * max(-facing, 0.0));
    float highlight = (key + counter) * uSpecular + edgeLine * uSpecular * uEdgeLight + heldGlow;
    col = applyHighlight(col, highlight, uHiChroma, half3(uHighlightColor));

    float rimDark = clamp(1.0 - abs(depth - 1.5) / 1.5, 0.0, 1.0);
    col -= half3(half(rimDark * uEdgeShadow));

    float bulgeRing = touchGauss * (1.0 - touchGauss) * 4.0 * touchAmt;
    col += half3(half(touchFall * 0.09 + bulgeRing * 0.06));

    return half4(clamp(col, half3(0.0), half3(1.0)), 1.0);
}
"""

/**
 * Pure Kotlin AGSL shader source for held/sliding clear magnifying lenses
 * (bottom nav selection pill, toggle thumb, and slider drag thumb).
 *
 * Uses a continuous held-lens source map, gentle interior magnification,
 * chromatic separation (blue outermost, red deeper), and a directional specular
 * rim with zero tint, dimming, or blur so underlying icons and text stay sharp.
 */
internal const val OPTICAL_HELD_LENS_SHADER_SOURCE: String = """
uniform shader content;
uniform float2 uSize;
uniform float2 uOffset;
uniform float4 uRadii;
uniform float uRefractBand;
uniform float uHeldLens;
uniform float uMagnification;
uniform float uAberration;
uniform float2 uLight;
uniform float uSpecular;
uniform float3 uHighlightColor;

float pickCornerRadius(float2 p, float4 r) {
    if (p.x < 0.0) {
        return p.y < 0.0 ? r.x : r.w;
    }
    return p.y < 0.0 ? r.y : r.z;
}

float sdRoundRect(float2 p, float2 halfSize, float4 r) {
    float maxR = min(halfSize.x, halfSize.y);
    float radius = clamp(pickCornerRadius(p, r), 0.0, maxR);
    float2 q = abs(p) - halfSize + radius;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
}

float2 lensNormal(float2 p, float2 halfSize, float4 r) {
    float maxR = min(halfSize.x, halfSize.y);
    float radius = clamp(pickCornerRadius(p, r), 0.0, maxR);
    float2 q = abs(p) - halfSize + radius;
    float2 s = float2(p.x < 0.0 ? -1.0 : 1.0, p.y < 0.0 ? -1.0 : 1.0);
    if (q.x > 0.0 && q.y > 0.0) {
        float qLen = length(q);
        return (qLen > 0.0001) ? (q / qLen) * s : normalize(s);
    }
    if (q.x > q.y) {
        return float2(s.x, 0.0);
    }
    return float2(0.0, s.y);
}

float2 clearLensDelta(float2 p, float2 halfSize, float mag) {
    float2 q = p / max(halfSize, float2(0.001));
    float r2 = clamp(dot(q, q), 0.0, 1.0);
    float shoulder = 1.0 - r2;
    return -p * (clamp(mag, 0.0, 0.6) * shoulder * shoulder);
}

float heldSourceContinuous(float u) {
    float w = 1.0 - smoothstep(0.45, 0.55, u);
    return u + w * (0.3 * u - 0.29);
}

half4 sampleClamped(float2 p, float2 halfSize, float2 minBound, float2 maxBound) {
    return content.eval(clamp(p + halfSize - uOffset, minBound, maxBound));
}

half4 main(float2 coord) {
    float2 halfSize = uSize * 0.5;
    float2 p = (coord + uOffset) - halfSize;
    float2 minBound = -uOffset + float2(0.5);
    float2 maxBound = (uSize - uOffset) - float2(0.5);

    float d = sdRoundRect(p, halfSize, uRadii);
    float depth = max(-d, 0.0);
    float2 n = lensNormal(p, halfSize, uRadii);

    float W = max(uRefractBand, 1.0);
    float held = clamp(uHeldLens, 0.0, 1.0);
    float u = clamp(depth / W, 0.0, 1.0);
    float src = mix(u, heldSourceContinuous(u), held);
    float shift = (depth < W) ? (src * W - depth) * smoothstep(0.0, 1.5, depth) : 0.0;

    float outerZone = (1.0 - smoothstep(0.45, 0.55, u)) * held;
    float delta = uAberration * W * 0.5 * outerZone;
    float2 base = p + clearLensDelta(p, halfSize, uMagnification * held);

    float2 pR = base - n * (shift - delta);
    float2 pG = base - n * shift;
    float2 pB = base - n * (shift + delta);

    half4 cR = sampleClamped(pR, halfSize, minBound, maxBound);
    half4 cG = sampleClamped(pG, halfSize, minBound, maxBound);
    half4 cB = sampleClamped(pB, halfSize, minBound, maxBound);

    half alpha = (cR.a + cG.a + cB.a) / half(3.0);
    half3 rgb = half3(cR.r, cG.g, cB.b);

    float bevel = clamp(W * 0.25, 1.5, 4.0);
    float spec = pow(max(dot(n, uLight), 0.0), 6.0) * smoothstep(bevel, 0.0, depth) * uSpecular * held;
    rgb = clamp(rgb + half3(uHighlightColor) * half(spec) * alpha, half3(0.0), max(half3(alpha), half3(0.001)));

    return half4(rgb, alpha);
}
"""
