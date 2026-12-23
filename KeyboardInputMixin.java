package pl.autoreplay.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.autoreplay.AutoReplay;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void autoreplay$play(CallbackInfo ci) {
        AutoReplay.Frame f = AutoReplay.nextFrame();
        if (f == null) return;

        Input input = (Input) (Object) this;
        input.playerInput = f.input();
        input.movementForward = (f.input().forward() ? 1 : 0) - (f.input().backward() ? 1 : 0);
        input.movementSideways = (f.input().left() ? 1 : 0) - (f.input().right() ? 1 : 0);

        var player = MinecraftClient.getInstance().player;
        if (player != null) {
            player.setYaw(f.yaw());
            player.setPitch(f.pitch());
        }
    }
}
