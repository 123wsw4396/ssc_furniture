package ly.ssc_furniture;

import ly.ssc_furniture.block.BathtubBedBlock;
import ly.ssc_furniture.block.BatClimbingScaffoldBlock;
import ly.ssc_furniture.block.ModBlocks;
import ly.ssc_furniture.compat.FormOffsetDataLoader;
import ly.ssc_furniture.compat.FormOffsetRegistry;
import ly.ssc_furniture.compat.LegTypeDataLoader;
import ly.ssc_furniture.compat.SscFormCompat;
import ly.ssc_furniture.entity.ModEntities;
import ly.ssc_furniture.item.GustClothEffects;
import ly.ssc_furniture.item.ModItems;
import ly.ssc_furniture.itemgroup.ModItemGroup;
import ly.ssc_furniture.menu.ModMenus;
import ly.ssc_furniture.net.GrappleInputPacket;
import ly.ssc_furniture.net.TrinketFirePacket;
import ly.ssc_furniture.server.HookController;
import ly.ssc_furniture.server.HookRegistry;
import ly.ssc_furniture.sound.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.block.cauldron.CauldronBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SSCFurniture implements ModInitializer {
	public static final String MOD_ID = "ssc_furniture";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** 缠布 / 类似跨形态适配装备的启用条件: 委派给 SscFormCompat, 支持第三方附属 & 数据包扩展. */
	public static boolean isGustClothActive(PlayerEntity player) {
		return SscFormCompat.isBeastLeg(player);
	}

	@Override
	public void onInitialize() {
		SscFormCompat.init();
		FormOffsetRegistry.init();
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new LegTypeDataLoader());
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new FormOffsetDataLoader());
		ModSounds.register();
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();
		ModEntities.register();
		ModItemGroup.register();
		ModMenus.register();
		registerBathtubSleepHooks();
		GrappleInputPacket.registerServer();
		TrinketFirePacket.registerServer();
		ServerTickEvents.END_SERVER_TICK.register(HookController::onServerTick);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (net.minecraft.server.network.ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
				GustClothEffects.tick(p);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HookRegistry.clearPlayer(handler.getPlayer()));
		CauldronBehavior.WATER_CAULDRON_BEHAVIOR.put(ModItems.GUST_CLOTH_FOR_FOOT_BINDING, CauldronBehavior.CLEAN_DYEABLE_ITEM);
		LOGGER.info("Hello Fabric world!");
	}

	private static void registerBathtubSleepHooks() {
		EntitySleepEvents.ALLOW_SLEEP_TIME.register((player, sleepingPos, vanillaResult) -> {
			if (player.getWorld().getBlockState(sleepingPos).getBlock() instanceof BathtubBedBlock) {
				return ActionResult.SUCCESS;
			}
			if (player.getWorld().getBlockState(sleepingPos).getBlock() instanceof BatClimbingScaffoldBlock) {
				return ActionResult.SUCCESS;
			}
			return ActionResult.PASS;
		});

		EntitySleepEvents.MODIFY_SLEEPING_DIRECTION.register((entity, sleepingPos, sleepingDirection) -> {
			if (entity.getWorld().getBlockState(sleepingPos).getBlock() instanceof BatClimbingScaffoldBlock) {
				return Direction.NORTH;
			}
			return sleepingDirection;
		});

		EntitySleepEvents.MODIFY_WAKE_UP_POSITION.register((entity, sleepingPos, bedState, wakeUpPos) -> {
			if (bedState.getBlock() instanceof BatClimbingScaffoldBlock) {
				return Vec3d.ofBottomCenter(sleepingPos);
			}
			return wakeUpPos;
		});

		EntitySleepEvents.ALLOW_NEARBY_MONSTERS.register((player, sleepingPos, vanillaResult) -> {
			if (player.getWorld().getBlockState(sleepingPos).getBlock() instanceof BatClimbingScaffoldBlock) {
				return ActionResult.SUCCESS;
			}
			return ActionResult.PASS;
		});
	}
}
