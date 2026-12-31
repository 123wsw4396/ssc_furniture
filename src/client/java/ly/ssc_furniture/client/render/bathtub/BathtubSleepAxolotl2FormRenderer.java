package ly.ssc_furniture.client.render.bathtub;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import ly.ssc_furniture.block.BathtubBedBlock;
import ly.ssc_furniture.block.WaterbedBlock;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.util.FormTextureUtils;
import net.onixary.shapeShifterCurseFabric.util.FormTextureUtils.ColorSetting;

public class BathtubSleepAxolotl2FormRenderer {

    private static final Identifier BASE_TEXTURE =
            new Identifier("ssc_furniture", "textures/entity/form_axolotl_2_bathtub_sleep.png");
    private static final Identifier COLORMASK =
            new Identifier("shape-shifter-curse",
                    "textures/form/form_axolotl_2/form_axolotl_2_colormask.png");

    private static final Map<ColorSetting, Identifier> BAKED_CACHE = new HashMap<>();

    private static GeoObjectRenderer<BathtubSleepAxolotl2FormAnimatable> renderer;

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(BathtubSleepAxolotl2FormRenderer::onRender);
    }

    private static GeoObjectRenderer<BathtubSleepAxolotl2FormAnimatable> getRenderer() {
        if (renderer == null) {
            renderer = new GeoObjectRenderer<>(new BathtubSleepAxolotl2FormGeoModel());
        }
        return renderer;
    }

    private static Identifier getTextureFor(PlayerEntity player) {
        if (!FormCheck.isFormColorEnabled(player)) {
            return BASE_TEXTURE;
        }
        ColorSetting cs;
        try {
            cs = FormTextureUtils.getPlayerColorSetting(player);
        } catch (Throwable t) {
            return BASE_TEXTURE;
        }
        if (cs == null) return BASE_TEXTURE;
        Identifier cached = BAKED_CACHE.get(cs);
        if (cached != null) return cached;
        try {
            Identifier baked = FormTextureUtils.BakeTexture(BASE_TEXTURE, COLORMASK, cs, false);
            if (baked != null) {
                BAKED_CACHE.put(cs, baked);
                return baked;
            }
        } catch (Throwable t) {
            // fall through
        }
        return BASE_TEXTURE;
    }

    private static void onRender(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld level = mc.world;
        if (level == null) return;

        Camera cam = ctx.camera();
        Vec3d camPos = cam.getPos();
        MatrixStack poseStack = ctx.matrixStack();
        VertexConsumerProvider.Immediate bufferSource = mc.getBufferBuilders().getEntityVertexConsumers();

        for (PlayerEntity p : level.getPlayers()) {
            if (!p.isSleeping()) continue;
            if (!FormCheck.isAxolotl2SleepPoseEnabled(p)) continue;
            Optional<BlockPos> sleepPosOpt = p.getSleepingPosition();
            if (sleepPosOpt.isEmpty()) continue;
            BlockPos sleepPos = sleepPosOpt.get();
            BlockState bs = level.getBlockState(sleepPos);
            if (!(bs.getBlock() instanceof BathtubBedBlock) && !(bs.getBlock() instanceof WaterbedBlock)) continue;

            Direction facing = bs.get(BedBlock.FACING);
            BlockPos footPos;
            if (bs.get(BedBlock.PART) == BedPart.FOOT) {
                footPos = sleepPos;
            } else {
                footPos = sleepPos.offset(facing.getOpposite());
            }
            BlockState footState = level.getBlockState(footPos);
            if (!(footState.getBlock() instanceof BathtubBedBlock) && !(footState.getBlock() instanceof WaterbedBlock)) continue;
            if (footState.get(BedBlock.PART) != BedPart.FOOT) continue;

            // 缁曞簥涓績鏃嬭浆 180掳 鐩稿 tier 4: anchor 鐢?headDir + leftDir, yaw 鍔?180
            // 棰濆娌?facing (搴婂ご鏂瑰悜) 鍐嶇Щ涓€鏍?
                        Direction headDir = facing;
            Direction leftDir = facing.rotateYCounterclockwise();
            double worldDx = headDir.getOffsetX() * 2 + leftDir.getOffsetX();
            double worldDz = headDir.getOffsetZ() * 2 + leftDir.getOffsetZ();

            double bx = (footPos.getX() + 0.5 + worldDx) - camPos.x;
            double by = footPos.getY() - camPos.y - 0.51;
            double bz = (footPos.getZ() + 0.5 + worldDz) - camPos.z;

            poseStack.push();
            poseStack.translate(bx, by, bz);
            poseStack.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation() + 180.0f));
            poseStack.translate(0.5, 0.0, 0.5);

            int light = WorldRenderer.getLightmapCoordinates(level, footPos);

            Identifier tex = getTextureFor(p);
            RenderLayer rt = RenderLayer.getEntityTranslucent(tex);
            getRenderer().render(poseStack, BathtubSleepAxolotl2FormAnimatable.INSTANCE, bufferSource, rt, null, light);

            poseStack.pop();
        }

        bufferSource.draw();
    }
}
