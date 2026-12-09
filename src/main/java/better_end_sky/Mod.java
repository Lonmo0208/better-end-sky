package better_end_sky;

import better_end_sky.render.EndSkyRenderState;
import better_end_sky.render.EndSkyRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.dimension.DimensionType;

public class Mod {

    /**
     * The renderer of the most recently constructed {@code SkyRenderer}, used only to extract the render
     * state. Drawing goes through the per-{@code SkyRenderer} instance, so closing a disposed renderer can
     * never close the buffers of the one that replaced it.
     */
    public static EndSkyRenderer endSkyRenderer;
    public static final EndSkyRenderState endSkyRenderState = new EndSkyRenderState();

    public static boolean hasBetterSky(ClientLevel level) {
        return level.dimensionType().skybox() == DimensionType.Skybox.END;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("better_end_sky", path);
    }
}
