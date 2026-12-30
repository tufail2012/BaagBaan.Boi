// Optical lens shader and surface presets adapted from teddcmphig (Apache License 2.0).
package com.example.ui.components

/**
 * Pure Kotlin AGSL shader source for the 7-tap spectral Liquid Glass engine.
 *
 * Implements smooth rounded-rectangle SDF lens normals, edge-clamped convex refraction,
 * optional radial depth bias, and 7-tap spectral prism chromatic dispersion on API 33+.
 */
internal const val HIG_LENS_SHADER_SOURCE: String = """
uniform shader content;
uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float3 lens;
uniform float dispersion;

float pickRadius(float2 p, float2 halfSize) {
    float maxR = min(halfSize.x, halfSize.y);
    float r;
    if (p.x < 0.0) {
        r = p.y < 0.0 ? cornerRadii.x : cornerRadii.w;
    } else {
        r = p.y < 0.0 ? cornerRadii.y : cornerRadii.z;
    }
    return clamp(r, 0.0, maxR);
}

float2 lensNormal(float2 p, float r, float2 halfSize) {
    float rho = min(1.5 * r, min(halfSize.x, halfSize.y));
    float2 qn = abs(p) - (halfSize - rho);
    float2 s = float2(p.x < 0.0 ? -1.0 : 1.0, p.y < 0.0 ? -1.0 : 1.0);
    if (qn.x > 0.0 && qn.y > 0.0) {
        float len = length(qn);
        if (len > 0.0001) {
            return (qn / len) * s;
        }
    }
    if (qn.x > qn.y) {
        return float2(s.x, 0.0);
    }
    return float2(0.0, s.y);
}

float2 lensShift(float2 p, float2 halfSize) {
    if (lens.x <= 0.001 || abs(lens.y) <= 0.001) {
        return float2(0.0);
    }
    float r = pickRadius(p, halfSize);
    float2 q = abs(p) - (halfSize - r);
    float f = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    if (-f >= lens.x) {
        return float2(0.0);
    }
    float t = clamp(1.0 + min(f, 0.0) / lens.x, 0.0, 1.0);
    float s = -lens.y * (1.0 - sqrt(max(1.0 - t * t, 0.0)));
    float2 dir = lensNormal(p, r, halfSize);
    float pl = length(p);
    if (lens.z > 0.001 && pl > 0.001) {
        dir = dir + lens.z * (p / pl);
        float dLen = length(dir);
        if (dLen > 0.001) {
            dir = dir / dLen;
        }
    }
    return dir * s;
}

half4 evalClamped(float2 sampleCoord, float2 minBound, float2 maxBound) {
    return content.eval(clamp(sampleCoord, minBound, maxBound));
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = (coord + offset) - halfSize;
    float2 minBound = -offset + float2(0.5);
    float2 maxBound = (size - offset) - float2(0.5);

    float2 shift = lensShift(p, halfSize);
    float2 base = coord + shift;

    if (dispersion <= 0.001 || length(shift) <= 0.001) {
        return evalClamped(base, minBound, maxBound);
    }

    float kappa = clamp((p.x * p.y) / max(halfSize.x * halfSize.y, 1.0), -1.0, 1.0);
    float2 d = shift * mix(0.35, 1.0, abs(kappa)) * dispersion;

    half4 c0 = evalClamped(base + 1.0 * d, minBound, maxBound);
    half4 c1 = evalClamped(base + 0.6666667 * d, minBound, maxBound);
    half4 c2 = evalClamped(base + 0.3333333 * d, minBound, maxBound);
    half4 c3 = evalClamped(base, minBound, maxBound);
    half4 c4 = evalClamped(base - 0.3333333 * d, minBound, maxBound);
    half4 c5 = evalClamped(base - 0.6666667 * d, minBound, maxBound);
    half4 c6 = evalClamped(base - 1.0 * d, minBound, maxBound);

    half r = (2.0 / 7.0) * c0.r + (2.0 / 7.0) * c1.r + (2.0 / 7.0) * c2.r + (1.0 / 7.0) * c6.r;
    half g = (1.0 / 7.0) * c1.g + (2.0 / 7.0) * c2.g + (2.0 / 7.0) * c3.g + (2.0 / 7.0) * c4.g;
    half b = (1.0 / 3.0) * c4.b + (1.0 / 3.0) * c5.b + (1.0 / 3.0) * c6.b;
    half a = (c0.a + c1.a + c2.a + c3.a + c4.a + c5.a + c6.a) / 7.0;
    return half4(r, g, b, a);
}
"""
