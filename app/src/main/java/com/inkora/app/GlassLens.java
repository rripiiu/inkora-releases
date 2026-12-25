package com.inkora.app;

/*
 * Rounded-rectangle signed-distance and circle mapping adapted from Kyant0/backdrop v2.0.0.
 * Copyright 2025 Kyant
 * SPDX-License-Identifier: Apache-2.0
 *
 * INKORA changes: symmetric radius, inward displacement, three color taps,
 * padded tile coordinates, and bounded normalization at the center.
 */
final class GlassLens {
    static final String PROGRAM=String.join("\n",
        "uniform shader content;",
        "uniform float2 extent;",
        "uniform float padding;",
        "uniform float corner;",
        "uniform float band;",
        "uniform float amount;",
        "uniform float spectrum;",
        "float signedDistance(float2 p, float2 halfSize) {",
        "    float2 q = abs(p) - (halfSize - float2(corner));",
        "    return length(max(q, float2(0.0))) - corner + min(max(q.x, q.y), 0.0);",
        "}",
        "half4 main(float2 position) {",
        "    float2 halfSize = extent * 0.5;",
        "    float2 p = position - float2(padding) - halfSize;",
        "    float distance = signedDistance(p, halfSize);",
        // Continue the rim into the padding so upsampling never mixes it with
        // an unwarped pixel just outside the high-resolution capsule clip.
        "    if (distance <= -band) return content.eval(position);",
        "    float k = clamp(1.0 + distance / band, 0.0, 1.0);",
        "    float bend = amount * (1.0 - sqrt(max(0.0, 1.0 - k * k)));",
        "    float2 q = abs(p) - (halfSize - float2(corner));",
        "    float2 outside = max(q, float2(0.0));",
        "    float2 axis = q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0);",
        "    float2 normal = sign(p) * (length(outside) > 0.001 ? normalize(outside) : axis);",
        "    float2 warped = position - bend * normal;",
        "    float2 spread = spectrum * k * k * normal;",
        "    half4 middle = content.eval(warped);",
        "    return half4(content.eval(warped + spread).r, middle.g, content.eval(warped - spread).b, middle.a);",
        "}");
    private GlassLens(){}
}
