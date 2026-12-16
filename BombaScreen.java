package pl.bombamod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.Comparator;
import java.util.List;

public class BombaScreen extends Screen {
	private static final double RANGE = 64.0;

	public BombaScreen() {
		super(Text.literal("BombaMod - wybierz gracza"));
	}

	@Override
	protected void init() {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.player == null) return;

		List<PlayerEntity> players = mc.world.getPlayers().stream()
				.filter(p -> p != mc.player)
				.filter(p -> p.distanceTo(mc.player) <= RANGE)
				.sorted(Comparator.comparingDouble(p -> p.distanceTo(mc.player)))
				.limit(10)
				.map(p -> (PlayerEntity) p)
				.toList();

		int w = 200, y = 50;
		for (PlayerEntity p : players) {
			String name = p.getGameProfile().getName();
			int dist = (int) p.distanceTo(mc.player);
			addDrawableChild(ButtonWidget.builder(
					Text.literal("💣 " + name + " (" + dist + "m)"),
					b -> {
						BombaModClient.start(p);
						close();
					}).dimensions(width / 2 - w / 2, y, w, 20).build());
			y += 24;
		}
		addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close())
				.dimensions(width / 2 - 50, Math.max(y + 10, 80), 100, 20).build());
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		super.render(ctx, mx, my, delta);
		ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
		if (children().size() <= 1) {
			ctx.drawCenteredTextWithShadow(textRenderer,
					Text.literal("Nikogo w poblizu (64 bloki)"), width / 2, 60, 0xAAAAAA);
		}
	}
}
