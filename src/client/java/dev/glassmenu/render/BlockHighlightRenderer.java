package dev.glassmenu.render;

import java.util.List;
import java.util.Optional;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import dev.glassmenu.module.BlockHighlight;
import dev.glassmenu.module.Modules;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;

/**
 * Draws translucent boxes through walls using a custom render pipeline.
 * Structure follows the official Fabric docs ("Rendering in the World"): extract -> prepare -> draw.
 */
public final class BlockHighlightRenderer {
	private static final float ALPHA = 0.38F;
	/** Slightly larger than a block so the box does not z-fight with the ore's own faces. */
	private static final float PAD = 0.002F;

	private static final RenderPipeline FILLED_THROUGH_WALLS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(Identifier.fromNamespaceAndPath("glassmenu", "pipeline/block_highlight"))
			.withDepthStencilState(Optional.empty()) // no depth test => visible through walls
			.build());

	private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
	private static final Vector3f MODEL_OFFSET = new Vector3f();
	private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
	private static final StagedVertexBuffer STAGED_BUFFER = new StagedVertexBuffer(() -> "Glass Menu Highlight Buffer", RenderType.SMALL_BUFFER_SIZE);

	/** Immutable snapshot taken during extraction, read during drawing. */
	private static volatile List<BlockHighlight.Hit> snapshot = List.of();
	private static StagedVertexBuffer.Draw draw;

	private BlockHighlightRenderer() {}

	public static void init() {
		LevelExtractionEvents.END_EXTRACTION.register(BlockHighlightRenderer::extract);
		LevelRenderEvents.BEFORE_RENDER_PASS.register(BlockHighlightRenderer::prepare);
		// The actual draw call is made from LevelRendererMixin, right after translucent terrain is drawn.
		LevelRenderEvents.END_MAIN.register(_ -> STAGED_BUFFER.endFrame());
	}

	private static void extract(LevelExtractionContext context) {
		snapshot = Modules.BLOCK_HIGHLIGHT.getHits();
	}

	private static void prepare(LevelTerrainRenderContext context) {
		List<BlockHighlight.Hit> hits = snapshot;
		if (hits.isEmpty()) {
			draw = null;
			return;
		}

		VertexFormat formatBinding = FILLED_THROUGH_WALLS.getVertexFormatBinding(0);
		assert formatBinding != null;

		PrimitiveTopology primitive = FILLED_THROUGH_WALLS.getPrimitiveTopology();
		StagedVertexBuffer.Draw newDraw = STAGED_BUFFER.appendDraw(formatBinding, primitive,
				primitive == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);

		Vec3 camera = context.levelState().cameraRenderState.pos;
		Matrix4f matrix = new Matrix4f().translate((float) -camera.x, (float) -camera.y, (float) -camera.z);
		VertexConsumer builder = STAGED_BUFFER.getVertexBuilder(newDraw);

		for (BlockHighlight.Hit hit : hits) {
			float r = ((hit.rgb() >> 16) & 0xFF) / 255.0F;
			float g = ((hit.rgb() >> 8) & 0xFF) / 255.0F;
			float b = (hit.rgb() & 0xFF) / 255.0F;
			box(matrix, builder,
					hit.x() - PAD, hit.y() - PAD, hit.z() - PAD,
					hit.x() + 1 + PAD, hit.y() + 1 + PAD, hit.z() + 1 + PAD,
					r, g, b, ALPHA);
		}

		STAGED_BUFFER.upload();
		draw = newDraw;
	}

	/** Called by LevelRendererMixin with the render pass that translucent terrain was just drawn into. */
	public static void draw(RenderPass renderPass) {
		if (draw == null) return;

		StagedVertexBuffer.ExecuteInfo info = STAGED_BUFFER.getExecuteInfo(draw);
		if (info == null) return;

		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
				.writeTransform(RenderSystem.getModelViewMatrixCopy(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);

		renderPass.pushDebugGroup(() -> "Glass Menu Block Highlight");
		renderPass.setPipeline(RenderSystem.getCompiledPipeline(FILLED_THROUGH_WALLS));

		RenderSystem.bindDefaultUniforms(renderPass);
		renderPass.setUniform("DynamicTransforms", dynamicTransforms);

		renderPass.setVertexBuffer(0, info.vertexBuffer().slice());
		renderPass.setIndexBuffer(info.indexBuffer(), info.indexType());
		renderPass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
		renderPass.popDebugGroup();
	}

	public static void close() {
		STAGED_BUFFER.close();
	}

	private static void box(Matrix4fc m, VertexConsumer buf,
			float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
			float r, float g, float b, float a) {
		// South (+Z)
		buf.addVertex(m, minX, minY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, minY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, maxY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, maxY, maxZ).setColor(r, g, b, a);
		// North (-Z)
		buf.addVertex(m, maxX, minY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, minY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, maxY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, maxY, minZ).setColor(r, g, b, a);
		// West (-X)
		buf.addVertex(m, minX, minY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, minY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, maxY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, maxY, minZ).setColor(r, g, b, a);
		// East (+X)
		buf.addVertex(m, maxX, minY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, minY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, maxY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, maxY, maxZ).setColor(r, g, b, a);
		// Top (+Y)
		buf.addVertex(m, minX, maxY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, maxY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, maxY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, maxY, minZ).setColor(r, g, b, a);
		// Bottom (-Y)
		buf.addVertex(m, minX, minY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, minY, minZ).setColor(r, g, b, a);
		buf.addVertex(m, maxX, minY, maxZ).setColor(r, g, b, a);
		buf.addVertex(m, minX, minY, maxZ).setColor(r, g, b, a);
	}
}
