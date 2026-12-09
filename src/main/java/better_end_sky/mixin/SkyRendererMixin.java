package better_end_sky.mixin;

import better_end_sky.Mod;
import better_end_sky.render.EndSkyRenderer;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.commands.RenderPass;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {

    /**
     * The renderer owned by each {@code SkyRenderer} instance, keyed by the instance. It has to be
     * per-instance: SeamlessPortals and the resource reload path replace the level's
     * {@code SkyRenderer} while the old one may still be closed afterwards. With one shared static
     * renderer that late close shut down the buffers of the renderer that had just replaced it
     * ("Vertex buffer at slot 0 has been closed").
     */
    private static final Map<SkyRenderer, EndSkyRenderer> RENDERERS = new Object2ObjectOpenHashMap<>();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void reinitRenderer(TextureManager textureManager, AtlasManager atlasManager, RenderTarget renderTarget, CallbackInfo ci) {
        EndSkyRenderer endSkyRenderer = new EndSkyRenderer();
        endSkyRenderer.initTextures(textureManager);
        RENDERERS.put((SkyRenderer) (Object) this, endSkyRenderer);
        Mod.endSkyRenderer = endSkyRenderer;
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SkyRenderer;renderEndSky(Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
    private static boolean renderEndSky(SkyRenderer instance, RenderPass renderPass) {
        EndSkyRenderer endSkyRenderer = RENDERERS.get(instance);
        if (endSkyRenderer == null) {
            return true;
        }
        endSkyRenderer.render(Mod.endSkyRenderState, renderPass);
        return false;
    }

    @Inject(method = "close", at = @At("TAIL"))
    void closeCustom(CallbackInfo ci) {
        EndSkyRenderer endSkyRenderer = RENDERERS.remove((SkyRenderer) (Object) this);
        if (endSkyRenderer != null) {
            endSkyRenderer.close();
        }
    }

}
