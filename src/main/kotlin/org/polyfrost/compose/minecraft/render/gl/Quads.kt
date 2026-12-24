package org.polyfrost.compose.minecraft.render.gl

//? if < 1.21.4 && > 1.8.9 {
/*import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import org.joml.Matrix4f

internal object Quads {
    fun begin(format: VertexFormat): BufferBuilder {
        //? if >= 1.21 {
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, format)
        //?} else
        //return Tesselator.getInstance().builder.also { it.begin(VertexFormat.Mode.QUADS, format) }
    }

    fun textured(buffer: BufferBuilder, matrix: Matrix4f, x: Float, y: Float, u: Float, v: Float) {
        //? if >= 1.21 {
        buffer.addVertex(matrix, x, y, 0f).setUv(u, v)
        //?} else
        //buffer.vertex(matrix, x, y, 0f).uv(u, v).endVertex()
    }

    fun colored(buffer: BufferBuilder, x: Float, y: Float, u: Float, v: Float, color: Int) {
        //? if >= 1.21 {
        buffer.addVertex(x, y, 0f).setUv(u, v).setColor(color)
        //?} else
        //buffer.vertex(x.toDouble(), y.toDouble(), 0.0).uv(u, v).color(color).endVertex()
    }

    fun draw(buffer: BufferBuilder) {
        //? if >= 1.21 {
        BufferUploader.drawWithShader(buffer.buildOrThrow())
        //?} else
        //BufferUploader.drawWithShader(buffer.end())
    }
}
*///?}
