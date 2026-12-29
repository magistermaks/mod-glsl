package net.darktree.glslmc.render.impl;

import net.darktree.glslmc.PanoramaClient;
import net.darktree.glslmc.render.PanoramaRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

@NullMarked
public final class PanoramaWrappedRenderer extends PanoramaRenderer {

	private @Nullable PanoramaRenderer main;
	private @Nullable PanoramaRenderer fallback;

	public PanoramaWrappedRenderer(Supplier<PanoramaRenderer> main, Supplier<PanoramaRenderer> fallback) {
		this.main = createInstance(main);
		this.fallback = createInstance(fallback);
	}

	@Nullable
	private PanoramaRenderer createInstance(Supplier<PanoramaRenderer> supplier) {
		try {
			return supplier.get();
		} catch (Exception e) {
			PanoramaClient.LOGGER.error("Failed to create renderer!", e);
		}

		return null;
	}

	@Nullable
	private PanoramaRenderer invokeWrapped(@Nullable PanoramaRenderer renderer, Consumer<PanoramaRenderer> invoker) {
		if (renderer == null) {
			return renderer;
		}

		try {
			invoker.accept(renderer);
			return renderer;
		} catch (Exception e) {
			PanoramaClient.LOGGER.error("Error invoking the panorama!", e);
			return null;
		}
	}

	private void invokeActive(Consumer<PanoramaRenderer> invoker) {
		if (main != null) {
			main = invokeWrapped(main, invoker);
			return;
		}

		if (fallback != null) {
			fallback = invokeWrapped(fallback, invoker);
			return;
		}
	}

	@Override
	public void extract(int width, int height, GuiGraphicsExtractor context) {
		invokeActive(renderer -> renderer.extract(width, height, context));
	}

	@Override
	public void render(Minecraft client, double time, long frame, float mouseX, float mouseY, int width, int height) {
		invokeActive(renderer -> renderer.render(client, time, frame, mouseX, mouseY, width, height));
	}

	@Override
	public void close() {
		invokeWrapped(main, PanoramaRenderer::close);
		invokeWrapped(fallback, PanoramaRenderer::close);
	}

	@Override
	public void feedDebugData(String info) {
		invokeWrapped(main, renderer -> renderer.feedDebugData(info));
		invokeWrapped(fallback, renderer -> renderer.feedDebugData(info));
	}

}
