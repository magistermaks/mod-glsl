package net.darktree.glslmc.render;

import net.darktree.glslmc.PanoramaClient;
import net.darktree.glslmc.render.impl.PanoramaFallbackRenderer;
import net.darktree.glslmc.render.impl.PanoramaShaderRenderer;
import net.darktree.glslmc.render.impl.PanoramaWrappedRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public abstract class PanoramaRenderer {

	public static final Identifier VERTEX_SHADER_ID = PanoramaClient.id("panorama/shader.vert");
	public static final Identifier FRAGMENT_SHADER_ID = PanoramaClient.id("panorama/shader.frag");
	public static final Identifier TEXTURE_ID = PanoramaClient.id("panorama/texture.png");

	private static PanoramaRenderer INSTANCE = null;

	private static PanoramaRenderer instantiate() {
		return new PanoramaWrappedRenderer(PanoramaShaderRenderer::new,

				// this will draw a basic error screen and direct the user to read the logs
				() -> new PanoramaFallbackRenderer(0xFFEF323D, 0xFFFFFFFF)
		);
	}

	public static void reload() {
		if (INSTANCE != null) {
			INSTANCE.close();
			INSTANCE = null;
		}
	}

	public static PanoramaRenderer getInstance() {
		if (INSTANCE == null) {
			INSTANCE = instantiate();
		}

		return INSTANCE;
	}

	public static void addDebugInfo(String info) {
		PanoramaRenderer renderer = INSTANCE;

		if (renderer == null) {
			return;
		}

		for (String s : info.split("\n")) {
			renderer.feedDebugData(s);
		}
	}

	/**
	 * Feed additional error data to the panorama to show
	 */
	public void feedDebugData(String info) {
		// do nothing
	}

	/**
	 * Called every frame by from the CubeMap Mixin
	 */
	public void render(Minecraft client, double time, long frame, float mouseX, float mouseY, int width, int height) {
		// do nothing
	}

	/**
	 * Can be used to draw a GUI overlay over the screen
	 */
	public void extract(int width, int height, GuiGraphicsExtractor context) {
		// do nothing
	}

	/**
	 * Called when the renderer is removed, to dispose of all the used resources
	 */
	public void close() {
		// do nothing
	}

}
