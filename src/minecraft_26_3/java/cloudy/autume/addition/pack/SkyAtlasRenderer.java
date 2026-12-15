package cloudy.autume.addition.pack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.List;

/** Renders inside the normal sky pass, below the sun, moon, weather and terrain. */
public final class SkyAtlasRenderer implements AutoCloseable {
    private final GpuBuffer translucent = cube(false);
    private final GpuBuffer additive = cube(true);
    private List<ExternalSky.Layer> layers = List.of();
    private List<AbstractTexture> textures = List.of();

    public void prepare(List<ExternalSky.Layer> selected) {
        if (selected == layers) return;
        // Let Minecraft own and reload the textures. Resolve them before opening a render pass.
        var manager = Minecraft.getInstance().getTextureManager();
        textures = selected.stream().map(layer -> manager.getTexture(layer.texture())).toList();
        layers = selected;
    }

    public void draw(RenderPass pass) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        long ticks = level.getOverworldClockTime();
        float clear = 1 - level.getRainLevel(1);
        var indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        for (int i = 0; i < layers.size(); ++i) {
            var layer = layers.get(i);
            float alpha = clear * layer.opacity(ticks);
            if (alpha <= 0) continue;
            float angle = Math.floorMod(ticks, 24000) * (float) (2 * Math.PI / 24000) * layer.rotation();
            var transform = RenderSystem.getDynamicUniforms().writeTransform(
                    RenderSystem.getModelViewMatrixCopy().rotateY(angle), new Vector4f(1, 1, 1, alpha));
            var texture = textures.get(i);
            pass.setPipeline(RenderSystem.getCompiledPipeline(layer.additive() ? RenderPipelines.CELESTIAL : RenderPipelines.END_SKY));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transform);
            pass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
            pass.setVertexBuffer(0, (layer.additive() ? additive : translucent).slice());
            pass.setIndexBuffer(indices.getBuffer(36), indices.type());
            pass.drawIndexed(36, 1, 0, 0, 0);
        }
    }

    private static GpuBuffer cube(boolean add) {
        var format = add ? DefaultVertexFormat.POSITION_TEX : DefaultVertexFormat.POSITION_TEX_COLOR;
        try (var memory = ByteBufferBuilder.exactlySized(24 * format.getVertexSize())) {
            var builder = new BufferBuilder(memory, PrimitiveTopology.QUADS, format);
            // First two tiles are the poles. The other four form a horizontal strip.
            for (int face = 0; face < 6; ++face) {
                var matrix = new Matrix4f();
                // The top edge of the upper pole joins tile 2, its bottom joins tile 4.
                if (face < 2) matrix.rotateX((face == 0 ? -1 : 1) * (float) Math.PI / 2).rotateZ((float) Math.PI);
                else matrix.rotateY((2 - face) * (float) Math.PI / 2);
                for (int corner = 0; corner < 4; ++corner) {
                    int x = corner == 1 || corner == 2 ? 1 : 0;
                    int y = corner < 2 ? 1 : 0;
                    float u = (face % 3 + (x == 0 ? .001f : .999f)) / 3;
                    float v = (face / 3 + (y == 0 ? .001f : .999f)) / 2;
                    var vertex = builder.addVertex(matrix, x * 100 - 50, 50 - y * 100, -50).setUv(u, v);
                    if (!add) vertex.setColor(-1);
                }
            }
            try (var mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "QCA external sky",
                        GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, mesh.vertexBuffer());
            }
        }
    }

    @Override public void close() {
        translucent.close();
        additive.close();
    }
}
