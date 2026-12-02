package id.farview.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.UnloadChunkS2CPacket;
import net.minecraft.util.math.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onUnloadChunk", at = @At("HEAD"), cancellable = true)
    private void farview$keepChunk(UnloadChunkS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.isOnThread() || mc.player == null) return;

        ChunkPos target = packet.pos();
        ChunkPos me = mc.player.getChunkPos();
        int dist = mc.options.getClampedViewDistance();

        if (Math.max(Math.abs(target.x - me.x), Math.abs(target.z - me.z)) <= dist) {
            ci.cancel();
        }
    }
}
