package com.example.rendering

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GlMesh(
    private val vertices: FloatArray,
    private val indices: ShortArray,
    private val drawMode: Int = GLES30.GL_TRIANGLES
) {
    private var vaoId = 0
    private var vboId = 0
    private var iboId = 0
    private val indexCount = indices.size

    fun upload() {
        val vao = IntArray(1)
        val bufs = IntArray(2)
        GLES30.glGenVertexArrays(1, vao, 0)
        GLES30.glGenBuffers(2, bufs, 0)
        vaoId = vao[0]
        vboId = bufs[0]
        iboId = bufs[1]

        val vb: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        vb.position(0)

        val ib: ShortBuffer = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .put(indices)
        ib.position(0)

        GLES30.glBindVertexArray(vaoId)

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboId)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, vertices.size * 4, vb, GLES30.GL_STATIC_DRAW)

        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, iboId)
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, indices.size * 2, ib, GLES30.GL_STATIC_DRAW)

        val stride = 8 * 4 // pos(3) + normal(3) + uv(2)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)

        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)

        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, stride, 6 * 4)

        GLES30.glBindVertexArray(0)
    }

    fun draw() {
        GLES30.glBindVertexArray(vaoId)
        GLES30.glDrawElements(drawMode, indexCount, GLES30.GL_UNSIGNED_SHORT, 0)
        GLES30.glBindVertexArray(0)
    }

    fun release() {
        if (vaoId != 0) {
            GLES30.glDeleteVertexArrays(1, intArrayOf(vaoId), 0)
            GLES30.glDeleteBuffers(2, intArrayOf(vboId, iboId), 0)
            vaoId = 0
        }
    }
}

object MeshFactory {

    fun createFullscreenQuad(): GlMesh {
        val v = floatArrayOf(
            -1f, -1f, 0f, 0f, 0f, 1f, 0f, 0f,
            1f, -1f, 0f, 0f, 0f, 1f, 1f, 0f,
            1f, 1f, 0f, 0f, 0f, 1f, 1f, 1f,
            -1f, 1f, 0f, 0f, 0f, 1f, 0f, 1f
        )
        val idx = shortArrayOf(0, 1, 2, 0, 2, 3)
        return GlMesh(v, idx)
    }

    fun createHorizontalQuad(halfX: Float, halfZ: Float): GlMesh {
        val v = floatArrayOf(
            -halfX, 0f, -halfZ, 0f, 1f, 0f, 0f, 0f,
            halfX, 0f, -halfZ, 0f, 1f, 0f, 1f, 0f,
            halfX, 0f, halfZ, 0f, 1f, 0f, 1f, 1f,
            -halfX, 0f, halfZ, 0f, 1f, 0f, 0f, 1f
        )
        val idx = shortArrayOf(0, 2, 1, 0, 3, 2)
        return GlMesh(v, idx)
    }

    fun createBox(hx: Float = 0.5f, hy: Float = 0.5f, hz: Float = 0.5f): GlMesh {
        val v = floatArrayOf(
            // Top (+Y)
            -hx, hy, -hz, 0f, 1f, 0f, 0f, 0f,
            hx, hy, -hz, 0f, 1f, 0f, 1f, 0f,
            hx, hy, hz, 0f, 1f, 0f, 1f, 1f,
            -hx, hy, hz, 0f, 1f, 0f, 0f, 1f,
            // Bottom (-Y)
            -hx, -hy, hz, 0f, -1f, 0f, 0f, 0f,
            hx, -hy, hz, 0f, -1f, 0f, 1f, 0f,
            hx, -hy, -hz, 0f, -1f, 0f, 1f, 1f,
            -hx, -hy, -hz, 0f, -1f, 0f, 0f, 1f,
            // Front (+Z)
            -hx, -hy, hz, 0f, 0f, 1f, 0f, 0f,
            hx, -hy, hz, 0f, 0f, 1f, 1f, 0f,
            hx, hy, hz, 0f, 0f, 1f, 1f, 1f,
            -hx, hy, hz, 0f, 0f, 1f, 0f, 1f,
            // Back (-Z)
            hx, -hy, -hz, 0f, 0f, -1f, 0f, 0f,
            -hx, -hy, -hz, 0f, 0f, -1f, 1f, 0f,
            -hx, hy, -hz, 0f, 0f, -1f, 1f, 1f,
            hx, hy, -hz, 0f, 0f, -1f, 0f, 1f,
            // Right (+X)
            hx, -hy, hz, 1f, 0f, 0f, 0f, 0f,
            hx, -hy, -hz, 1f, 0f, 0f, 1f, 0f,
            hx, hy, -hz, 1f, 0f, 0f, 1f, 1f,
            hx, hy, hz, 1f, 0f, 0f, 0f, 1f,
            // Left (-X)
            -hx, -hy, -hz, -1f, 0f, 0f, 0f, 0f,
            -hx, -hy, hz, -1f, 0f, 0f, 1f, 0f,
            -hx, hy, hz, -1f, 0f, 0f, 1f, 1f,
            -hx, hy, -hz, -1f, 0f, 0f, 0f, 1f
        )
        val idx = shortArrayOf(
            0, 2, 1, 0, 3, 2,
            4, 6, 5, 4, 7, 6,
            8, 9, 10, 8, 10, 11,
            12, 13, 14, 12, 14, 15,
            16, 17, 18, 16, 18, 19,
            20, 21, 22, 20, 22, 23
        )
        return GlMesh(v, idx)
    }

    /**
     * Beveled 3D soccer disc with chamfered upper & lower rim and raised center cap.
     */
    fun createBeveledDisc(radius: Float = 0.56f, height: Float = 0.28f, segments: Int = 40): GlMesh {
        val verts = mutableListOf<Float>()
        val indices = mutableListOf<Short>()

        fun addVert(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, u: Float, v: Float) {
            verts.add(x); verts.add(y); verts.add(z)
            verts.add(nx); verts.add(ny); verts.add(nz)
            verts.add(u); verts.add(v)
        }

        val halfH = height * 0.5f
        val bevelR = radius * 0.88f
        val topBevelY = halfH * 0.85f

        // Profile rings from bottom center -> bottom rim -> side -> top bevel -> top face -> center dome
        // Center top vertex = 0, center bottom = 1
        addVert(0f, halfH + 0.035f, 0f, 0f, 1f, 0f, 0.5f, 0.5f)
        addVert(0f, -halfH, 0f, 0f, -1f, 0f, 0.5f, 0.5f)

        val ringSize = segments + 1
        // Ring A (index base 2): top inner face
        // Ring B (base 2 + ringSize): top bevel outer
        // Ring C (base 2 + 2*ringSize): side top
        // Ring D (base 2 + 3*ringSize): side bottom
        // Ring E (base 2 + 4*ringSize): bottom rim
        val profiles = listOf(
            Triple(bevelR * 0.58f, halfH + 0.015f, Pair(0.12f, 0.99f)),
            Triple(bevelR, halfH, Pair(0.35f, 0.93f)),
            Triple(radius, topBevelY, Pair(0.86f, 0.50f)),
            Triple(radius, -halfH * 0.82f, Pair(0.98f, -0.15f)),
            Triple(bevelR, -halfH, Pair(0.35f, -0.93f))
        )

        for ((pr, py, norm) in profiles) {
            for (s in 0..segments) {
                val theta = (s.toFloat() / segments) * (2f * PI.toFloat())
                val cx = cos(theta)
                val cz = sin(theta)
                addVert(
                    pr * cx, py, pr * cz,
                    norm.first * cx, norm.second, norm.first * cz,
                    0.5f + 0.5f * cx, 0.5f + 0.5f * cz
                )
            }
        }

        val ringA = 2
        // Top cap fan
        for (s in 0 until segments) {
            indices.add(0)
            indices.add((ringA + s + 1).toShort())
            indices.add((ringA + s).toShort())
        }
        // Connect rings A->B->C->D->E
        for (r in 0 until 4) {
            val r0 = ringA + r * ringSize
            val r1 = ringA + (r + 1) * ringSize
            for (s in 0 until segments) {
                val a = (r0 + s).toShort()
                val b = (r0 + s + 1).toShort()
                val c = (r1 + s).toShort()
                val d = (r1 + s + 1).toShort()
                indices.add(a); indices.add(b); indices.add(d)
                indices.add(a); indices.add(d); indices.add(c)
            }
        }
        // Bottom cap fan
        val ringE = ringA + 4 * ringSize
        for (s in 0 until segments) {
            indices.add(1)
            indices.add((ringE + s).toShort())
            indices.add((ringE + s + 1).toShort())
        }

        return GlMesh(verts.toFloatArray(), indices.toShortArray())
    }

    fun createCylinder(radius: Float = 0.5f, height: Float = 1.0f, segments: Int = 18): GlMesh {
        val verts = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        val halfH = height * 0.5f
        for (ySign in listOf(1f, -1f)) {
            for (s in 0..segments) {
                val t = (s.toFloat() / segments) * 2f * PI.toFloat()
                val cx = cos(t)
                val cz = sin(t)
                verts.add(radius * cx); verts.add(ySign * halfH); verts.add(radius * cz)
                verts.add(cx); verts.add(0f); verts.add(cz)
                verts.add(s.toFloat() / segments); verts.add(if (ySign > 0) 1f else 0f)
            }
        }
        val ring = segments + 1
        for (s in 0 until segments) {
            val a = s.toShort()
            val b = (s + 1).toShort()
            val c = (ring + s).toShort()
            val d = (ring + s + 1).toShort()
            indices.add(a); indices.add(b); indices.add(d)
            indices.add(a); indices.add(d); indices.add(c)
        }
        return GlMesh(verts.toFloatArray(), indices.toShortArray())
    }

    fun createSphere(radius: Float = 0.36f, stacks: Int = 24, slices: Int = 36): GlMesh {
        val verts = mutableListOf<Float>()
        val indices = mutableListOf<Short>()

        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = v * PI.toFloat()
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val nx = cos(theta) * sinPhi
                val ny = cosPhi
                val nz = sin(theta) * sinPhi
                verts.add(radius * nx); verts.add(radius * ny); verts.add(radius * nz)
                verts.add(nx); verts.add(ny); verts.add(nz)
                verts.add(u); verts.add(v)
            }
        }

        val stride = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * stride + j).toShort()
                val b = ((i + 1) * stride + j).toShort()
                val c = ((i + 1) * stride + j + 1).toShort()
                val d = (i * stride + j + 1).toShort()
                indices.add(a); indices.add(b); indices.add(d)
                indices.add(b); indices.add(c); indices.add(d)
            }
        }
        return GlMesh(verts.toFloatArray(), indices.toShortArray())
    }

    fun createGoalNetMesh(halfW: Float, depth: Float, height: Float): GlMesh {
        // Wireframe net lattice on +X goal (mirror with scaleX = -1 for -X goal)
        val verts = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        var idx = 0

        fun addLine(x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float) {
            verts.addAll(listOf(x0, y0, z0, 0f, 1f, 0f, 0f, 0f))
            verts.addAll(listOf(x1, y1, z1, 0f, 1f, 0f, 1f, 1f))
            indices.add(idx.toShort())
            indices.add((idx + 1).toShort())
            idx += 2
        }

        val stepsZ = 10
        val stepsY = 5
        val stepsX = 4

        // Back net (x = depth)
        for (iz in 0..stepsZ) {
            val z = -halfW + (2f * halfW) * (iz.toFloat() / stepsZ)
            addLine(depth, 0f, z, depth, height, z)
        }
        for (iy in 0..stepsY) {
            val y = height * (iy.toFloat() / stepsY)
            addLine(depth, y, -halfW, depth, y, halfW)
        }

        // Side nets (z = -halfW and z = +halfW)
        for (zSign in listOf(-1f, 1f)) {
            val z = zSign * halfW
            for (ix in 0..stepsX) {
                val x = depth * (ix.toFloat() / stepsX)
                addLine(x, 0f, z, x, height, z)
            }
            for (iy in 0..stepsY) {
                val y = height * (iy.toFloat() / stepsY)
                addLine(0f, y, z, depth, y, z)
            }
        }

        // Roof net (y = height)
        for (ix in 0..stepsX) {
            val x = depth * (ix.toFloat() / stepsX)
            addLine(x, height, -halfW, x, height, halfW)
        }
        for (iz in 0..stepsZ) {
            val z = -halfW + (2f * halfW) * (iz.toFloat() / stepsZ)
            addLine(0f, height, z, depth, height, z)
        }

        return GlMesh(verts.toFloatArray(), indices.toShortArray(), GLES30.GL_LINES)
    }

    fun createAimArrowMesh(): GlMesh {
        // Unit arrow along +X from 0 to 1
        val v = floatArrayOf(
            // Shaft
            0.0f, 0f, -0.09f, 0f, 1f, 0f, 0f, 0f,
            0.72f, 0f, -0.09f, 0f, 1f, 0f, 0.7f, 0f,
            0.72f, 0f, 0.09f, 0f, 1f, 0f, 0.7f, 1f,
            0.0f, 0f, 0.09f, 0f, 1f, 0f, 0f, 1f,
            // Arrow head
            0.70f, 0f, -0.24f, 0f, 1f, 0f, 0.7f, 0f,
            1.0f, 0f, 0.0f, 0f, 1f, 0f, 1f, 0.5f,
            0.70f, 0f, 0.24f, 0f, 1f, 0f, 0.7f, 1f
        )
        val idx = shortArrayOf(0, 2, 1, 0, 3, 2, 4, 6, 5)
        return GlMesh(v, idx)
    }
}
