package ly.ssc_furniture.client.renderer;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

public class NoopEntityRenderer<T extends Entity> extends EntityRenderer<T> {

    private static final Identifier EMPTY = new Identifier("minecraft", "textures/misc/white.png");

    public NoopEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(T entity) {
        return EMPTY;
    }

    @Override
    public boolean shouldRender(T entity, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
        return false;
    }
}
