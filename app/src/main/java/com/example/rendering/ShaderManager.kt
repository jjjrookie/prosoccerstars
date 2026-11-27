package com.example.rendering

import android.opengl.GLES30
import android.util.Log

class ShaderProgram(
    val programId: Int
) {
    private val uniformCache = HashMap<String, Int>()

    fun use() {
        GLES30.glUseProgram(programId)
    }

    fun getUniform(name: String): Int =
        uniformCache.getOrPut(name) { GLES30.glGetUniformLocation(programId, name) }

    fun setMat4(name: String, mat: FloatArray) {
        val loc = getUniform(name)
        if (loc >= 0) GLES30.glUniformMatrix4fv(loc, 1, false, mat, 0)
    }

    fun setVec3(name: String, x: Float, y: Float, z: Float) {
        val loc = getUniform(name)
        if (loc >= 0) GLES30.glUniform3f(loc, x, y, z)
    }

    fun setVec3(name: String, arr: FloatArray) {
        val loc = getUniform(name)
        if (loc >= 0 && arr.size >= 3) GLES30.glUniform3f(loc, arr[0], arr[1], arr[2])
    }

    fun setVec4(name: String, x: Float, y: Float, z: Float, w: Float) {
        val loc = getUniform(name)
        if (loc >= 0) GLES30.glUniform4f(loc, x, y, z, w)
    }

    fun setFloat(name: String, v: Float) {
        val loc = getUniform(name)
        if (loc >= 0) GLES30.glUniform1f(loc, v)
    }

    fun setInt(name: String, v: Int) {
        val loc = getUniform(name)
        if (loc >= 0) GLES30.glUniform1i(loc, v)
    }
}

class ShaderManager {
    lateinit var meshShader: ShaderProgram
        private set
    lateinit var pitchShader: ShaderProgram
        private set
    lateinit var unlitShader: ShaderProgram
        private set
    lateinit var skyShader: ShaderProgram
        private set

    fun init() {
        meshShader = ShaderProgram(linkProgram(MESH_VERTEX, MESH_FRAGMENT))
        pitchShader = ShaderProgram(linkProgram(PITCH_VERTEX, PITCH_FRAGMENT))
        unlitShader = ShaderProgram(linkProgram(UNLIT_VERTEX, UNLIT_FRAGMENT))
        skyShader = ShaderProgram(linkProgram(SKY_VERTEX, SKY_FRAGMENT))
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            Log.e("ShaderManager", "Shader compile error: $log")
            GLES30.glDeleteShader(shader)
            return 0
        }
        return shader
    }

    private fun linkProgram(vertSrc: String, fragSrc: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertSrc)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragSrc)
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, vs)
        GLES30.glAttachShader(prog, fs)
        GLES30.glLinkProgram(prog)
        val status = IntArray(1)
        GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("ShaderManager", "Program link error: ${GLES30.glGetProgramInfoLog(prog)}")
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        return prog
    }

    companion object {
        private const val MESH_VERTEX = """#version 300 es
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aUv;

uniform mat4 uMVP;
uniform mat4 uModel;

out vec3 vWorldPos;
out vec3 vNormal;
out vec3 vLocalPos;
out vec2 vUv;

void main() {
    vec4 world = uModel * vec4(aPos, 1.0);
    vWorldPos = world.xyz;
    vNormal = normalize(mat3(uModel) * aNormal);
    vLocalPos = aPos;
    vUv = aUv;
    gl_Position = uMVP * vec4(aPos, 1.0);
}
"""

        private const val MESH_FRAGMENT = """#version 300 es
precision highp float;

in vec3 vWorldPos;
in vec3 vNormal;
in vec3 vLocalPos;
in vec2 vUv;

uniform vec3 uBaseColor;
uniform vec3 uAccentColor;
uniform vec3 uLightDir;
uniform vec3 uLightColor;
uniform vec3 uCameraPos;
uniform float uShininess;
uniform float uHitFlash;
uniform float uSelectedGlow;
uniform int uPatternMode; // 0=solid, 1=ring, 2=star, 3=stripes, 4=chevron, 5=crown, 10=soccerball
uniform float uAlpha;

out vec4 FragColor;

void main() {
    vec3 N = normalize(vNormal);
    vec3 L = normalize(uLightDir);
    vec3 V = normalize(uCameraPos - vWorldPos);
    vec3 H = normalize(L + V);

    vec3 albedo = uBaseColor;

    // Disc top patterns (uPatternMode 1..5)
    if (uPatternMode >= 1 && uPatternMode <= 5 && vLocalPos.y > 0.08) {
        vec2 p = vLocalPos.xz;
        float r = length(p);
        float ang = atan(p.y, p.x);
        if (uPatternMode == 1) {
            // Pro Ring
            if (r > 0.24 && r < 0.38) albedo = uAccentColor;
            if (r < 0.14) albedo = mix(uAccentColor, vec3(1.0), 0.55);
        } else if (uPatternMode == 2) {
            // Starburst
            float star = cos(ang * 5.0);
            if (r < 0.36 && (r < 0.14 || star > 0.35)) albedo = uAccentColor;
        } else if (uPatternMode == 3) {
            // Racing Stripes
            if (abs(p.y) < 0.10 || (abs(p.y) > 0.20 && abs(p.y) < 0.28)) albedo = uAccentColor;
        } else if (uPatternMode == 4) {
            // Chevron
            float chev = abs(p.y) * 0.8 + p.x;
            if ((chev > -0.05 && chev < 0.11) || (chev > 0.20 && chev < 0.32)) albedo = uAccentColor;
        } else if (uPatternMode == 5) {
            // Royal Core
            if (r > 0.30 && r < 0.42) albedo = uAccentColor;
            if (r < 0.20 && (abs(p.x) < 0.06 || abs(p.y) < 0.06)) albedo = vec3(1.0);
        }
        // Subtle outer bevel white rim
        if (r > 0.46 && r < 0.52) {
            albedo = mix(albedo, vec3(1.0), 0.65);
        }
    } else if (uPatternMode == 10) {
        // 3D Soccer Ball Pentagon/Hexagon geodesic panels via icosahedral directions
        vec3 n = normalize(vLocalPos);
        float d1 = abs(n.y);
        float d2 = abs(dot(n, normalize(vec3(0.8944, 0.4472, 0.0))));
        float d3 = abs(dot(n, normalize(vec3(0.2764, 0.4472, 0.8507))));
        float d4 = abs(dot(n, normalize(vec3(-0.7236, 0.4472, 0.5257))));
        float d5 = abs(dot(n, normalize(vec3(-0.7236, 0.4472, -0.5257))));
        float d6 = abs(dot(n, normalize(vec3(0.2764, 0.4472, -0.8507))));
        float maxDot = max(max(d1, d2), max(max(d3, d4), max(d5, d6)));
        if (maxDot > 0.905) {
            albedo = uAccentColor; // Pentagon patch
        } else if (maxDot > 0.890) {
            albedo = mix(uBaseColor, uAccentColor, 0.35); // Seam groove
        }
    }

    float diff = max(dot(N, L), 0.0);
    float hemi = 0.5 + 0.5 * N.y;
    vec3 ambient = mix(vec3(0.18, 0.22, 0.32), vec3(0.45, 0.50, 0.58), hemi) * albedo;
    vec3 diffuse = diff * uLightColor * albedo * 0.78;
    float spec = pow(max(dot(N, H), 0.0), max(uShininess, 8.0));
    vec3 specular = spec * uLightColor * 0.45;
    float rim = pow(1.0 - max(dot(N, V), 0.0), 3.0) * 0.24;

    vec3 color = ambient + diffuse + specular + rim * uAccentColor;
    color = mix(color, vec3(1.0, 0.98, 0.88), clamp(uHitFlash * 0.65, 0.0, 0.7));
    color += uAccentColor * (uSelectedGlow * 0.28);

    FragColor = vec4(color, uAlpha);
}
"""

        private const val PITCH_VERTEX = """#version 300 es
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aUv;

uniform mat4 uMVP;
uniform mat4 uModel;

out vec3 vWorldPos;

void main() {
    vec4 world = uModel * vec4(aPos, 1.0);
    vWorldPos = world.xyz;
    gl_Position = uMVP * vec4(aPos, 1.0);
}
"""

        private const val PITCH_FRAGMENT = """#version 300 es
precision highp float;

in vec3 vWorldPos;

uniform vec3 uPitchColorA;
uniform vec3 uPitchColorB;
uniform vec3 uApronColor;
uniform vec3 uLineColor;
uniform vec3 uLightColor;
uniform float uPitchHalfL;
uniform float uPitchHalfW;
uniform float uGoalHalfW;
uniform float uGoalDepth;
uniform float uTime;

out vec4 FragColor;

float lineMask(float dist, float halfWidth) {
    return 1.0 - smoothstep(halfWidth - 0.025, halfWidth + 0.025, dist);
}

void main() {
    float x = vWorldPos.x;
    float z = vWorldPos.z;

    bool inField = (abs(x) <= uPitchHalfL + 0.04) && (abs(z) <= uPitchHalfW + 0.04);
    bool inGoalBox = (abs(x) <= uPitchHalfL + uGoalDepth) && (abs(z) <= uGoalHalfW + 0.04);

    // Alternating mowed grass stripes
    float stripe = mod(floor((x + uPitchHalfL) / 1.5), 2.0);
    vec3 turf = mix(uPitchColorA, uPitchColorB, stripe);

    vec3 base = (inField || inGoalBox) ? turf : uApronColor;

    // Subtle micro-grain for turf richness
    float grain = fract(sin(dot(floor(vWorldPos.xz * 22.0), vec2(12.9898, 78.233))) * 43758.5453);
    base *= (0.97 + 0.05 * grain);

    // Crisp white pitch markings
    float lw = 0.055;
    float lines = 0.0;

    // Outer boundary rectangle
    float dEnd = abs(abs(x) - uPitchHalfL);
    float dSide = abs(abs(z) - uPitchHalfW);
    if (abs(z) <= uPitchHalfW + lw) lines = max(lines, lineMask(dEnd, lw));
    if (abs(x) <= uPitchHalfL + lw) lines = max(lines, lineMask(dSide, lw));

    // Halfway line
    if (abs(z) <= uPitchHalfW) lines = max(lines, lineMask(abs(x), lw));

    // Center circle & center spot
    float rCenter = length(vec2(x, z));
    lines = max(lines, lineMask(abs(rCenter - 1.75), lw));
    lines = max(lines, lineMask(rCenter, 0.14));

    // Penalty areas (both ends)
    float ax = abs(x);
    float az = abs(z);
    float penInnerX = uPitchHalfL - 2.65;
    float penHalfZ = 3.25;
    if (ax >= penInnerX - lw && ax <= uPitchHalfL && az <= penHalfZ + lw) {
        lines = max(lines, lineMask(abs(ax - penInnerX), lw));
    }
    if (ax >= penInnerX && ax <= uPitchHalfL) {
        lines = max(lines, lineMask(abs(az - penHalfZ), lw));
    }

    // Goal areas (6-yard boxes)
    float goalBoxX = uPitchHalfL - 1.15;
    float goalBoxZ = 2.15;
    if (ax >= goalBoxX - lw && ax <= uPitchHalfL && az <= goalBoxZ + lw) {
        lines = max(lines, lineMask(abs(ax - goalBoxX), lw));
    }
    if (ax >= goalBoxX && ax <= uPitchHalfL) {
        lines = max(lines, lineMask(abs(az - goalBoxZ), lw));
    }

    // Penalty spots & arcs
    float penSpotDist = length(vec2(ax - (uPitchHalfL - 1.85), z));
    lines = max(lines, lineMask(penSpotDist, 0.11));
    if (ax < penInnerX) {
        lines = max(lines, lineMask(abs(penSpotDist - 1.35), lw));
    }

    // Corner arcs
    vec2 cornerVec = vec2(uPitchHalfL - ax, uPitchHalfW - az);
    if (cornerVec.x >= 0.0 && cornerVec.y >= 0.0) {
        lines = max(lines, lineMask(abs(length(cornerVec) - 0.65), lw));
    }

    vec3 color = mix(base, uLineColor, clamp(lines, 0.0, 1.0));

    // Stadium spotlight vignette & lighting
    float centerGlow = 1.0 - smoothstep(4.0, 14.5, length(vec2(x * 0.72, z)));
    color *= (0.78 + 0.30 * centerGlow) * uLightColor;

    FragColor = vec4(color, 1.0);
}
"""

        private const val UNLIT_VERTEX = """#version 300 es
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aUv;

uniform mat4 uMVP;

out vec2 vUv;

void main() {
    vUv = aUv;
    gl_Position = uMVP * vec4(aPos, 1.0);
}
"""

        private const val UNLIT_FRAGMENT = """#version 300 es
precision mediump float;

in vec2 vUv;

uniform vec4 uColor;
uniform int uShapeMode; // 0=solid, 1=softShadow, 2=ringGlow

out vec4 FragColor;

void main() {
    float alpha = uColor.a;
    if (uShapeMode == 1) {
        // Soft radial shadow
        float d = length(vUv - vec2(0.5)) * 2.0;
        alpha *= smoothstep(1.0, 0.15, d);
    } else if (uShapeMode == 2) {
        // Glowing pulsing ring
        float d = length(vUv - vec2(0.5)) * 2.0;
        float ring = smoothstep(0.55, 0.76, d) * (1.0 - smoothstep(0.84, 1.0, d));
        alpha *= ring;
    }
    if (alpha < 0.01) discard;
    FragColor = vec4(uColor.rgb, alpha);
}
"""

        private const val SKY_VERTEX = """#version 300 es
layout(location = 0) in vec3 aPos;
out vec2 vScreenUv;
void main() {
    vScreenUv = aPos.xy * 0.5 + 0.5;
    gl_Position = vec4(aPos.xy, 0.999, 1.0);
}
"""

        private const val SKY_FRAGMENT = """#version 300 es
precision mediump float;
in vec2 vScreenUv;
uniform vec3 uTopColor;
uniform vec3 uBottomColor;
out vec4 FragColor;
void main() {
    vec3 col = mix(uBottomColor, uTopColor, smoothstep(0.0, 1.0, vScreenUv.y));
    FragColor = vec4(col, 1.0);
}
"""
    }
}
