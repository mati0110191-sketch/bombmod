package pl.bombamod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BombaModClient implements ClientModInitializer {
	public static final int SECONDS = 60;
	private static final Map<UUID, Integer> TIMERS = new ConcurrentHashMap<>();
	private static KeyBinding openKey;

	public static void start(PlayerEntity p) {
		TIMERS.put(p.getUuid(), SECONDS * 20);
	}

	@Override
	public void onInitializeClient() {
		openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.bombamod.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.bombamod"));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.wasPressed()) {
				if (client.player != null && client.currentScreen == null) {
					client.setScreen(new BombaScreen());
				}
			}
			if (client.player == null || client.world == null) {
				TIMERS.clear();
				return;
			}
			Iterator<Map.Entry<UUID, Integer>> it = TIMERS.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<UUID, Integer> e = it.next();
				int left = e.getValue() - 1;
				PlayerEntity target = client.world.getPlayerByUuid(e.getKey());
				if (left <= 0) {
					String name = target != null ? target.getGameProfile().getName() : null;
					if (name == null && client.getNetworkHandler() != null
							&& client.getNetworkHandler().getPlayerListEntry(e.getKey()) != null) {
						name = client.getNetworkHandler().getPlayerListEntry(e.getKey()).getProfile().getName();
					}
					if (name != null) {
						client.player.networkHandler.sendChatCommand("kick " + name);
					}
					it.remove();
				} else {
					e.setValue(left);
				}
			}
		});

		WorldRenderEvents.AFTER_ENTITIES.register(BombaModClient::renderTimers);
	}

	private static void renderTimers(WorldRenderContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || TIMERS.isEmpty()) return;
		MatrixStack m = ctx.matrixStack();
		if (m == null) return;
		Vec3d cam = ctx.camera().getPos();
		float delta = ctx.tickCounter().getTickDelta(false);
		TextRenderer tr = mc.textRenderer;

		for (Map.Entry<UUID, Integer> e : TIMERS.entrySet()) {
			PlayerEntity p = mc.world.getPlayerByUuid(e.getKey());
			if (p == null) continue;
			Vec3d pos = p.getLerpedPos(delta);
			String s = "BOMBA: " + (int) Math.ceil(e.getValue() / 20.0) + "s";

			m.push();
			m.translate(pos.x - cam.x, pos.y + p.getHeight() + 0.9 - cam.y, pos.z - cam.z);
			m.multiply(ctx.camera().getRotation());
			m.scale(-0.04f, -0.04f, 0.04f);
			tr.draw(s, -tr.getWidth(s) / 2f, 0, 0xFFFF3030, true,
					m.peek().getPositionMatrix(), ctx.consumers(),
					TextRenderer.TextLayerType.SEE_THROUGH, 0, 15728880);
			m.pop();
		}
	}
}
