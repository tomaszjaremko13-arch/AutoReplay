package pl.autoreplay;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AutoReplayScreen extends Screen {
    public AutoReplayScreen() {
        super(Text.literal("AutoReplay"));
    }

    @Override
    protected void init() {
        button(0, AutoReplay.isRecording() ? "Zakończ nagrywanie" : "Nagrywaj (kasuje stare)",
                () -> { AutoReplay.toggleRecording(); close(); });
        button(1, "Odtwórz", () -> { AutoReplay.play(); close(); });
        button(2, "Stop", () -> { AutoReplay.stop(); clearAndInit(); });
        button(3, "Pętla: " + (AutoReplay.isLoop() ? "WŁ." : "WYŁ."),
                () -> { AutoReplay.toggleLoop(); clearAndInit(); });
        button(4, "Usuń nagranie", () -> { AutoReplay.clear(); clearAndInit(); });
        button(5, "Zamknij", this::close);
    }

    private void button(int row, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(width / 2 - 100, height / 2 - 60 + row * 24, 200, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        String state = AutoReplay.isRecording() ? "nagrywanie" : AutoReplay.isPlaying() ? "odtwarzanie" : "stop";
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 90, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Stan: " + state + " | długość: " + AutoReplay.size() / 20 + " s"),
                width / 2, height / 2 - 76, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
