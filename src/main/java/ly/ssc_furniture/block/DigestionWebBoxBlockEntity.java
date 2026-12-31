package ly.ssc_furniture.block;

import ly.ssc_furniture.menu.DigestionWebBoxMenu;
import ly.ssc_furniture.sound.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.ViewerCountManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

@SuppressWarnings("removal")
 public class DigestionWebBoxBlockEntity extends LootableContainerBlockEntity implements GeoBlockEntity, SidedInventory {

    public static final int CONTAINER_SIZE = 15;
    public static final int DIGEST_TICKS = 200;

    private static final String CONTROLLER_NAME = "controller";
    private static final String ANIM_OPEN = "open";
    private static final String ANIM_CLOSE = "close";

    private static final RawAnimation OPEN_ANIM = RawAnimation.begin().thenPlayAndHold(ANIM_OPEN);
    private static final RawAnimation CLOSE_ANIM = RawAnimation.begin().thenPlayAndHold(ANIM_CLOSE);

    private static final TagKey<Item> ORIGINS_MEAT_TAG =
            TagKey.of(RegistryKeys.ITEM, new Identifier("origins", "meat"));
    private static final Identifier SPIDER_FLUID_COCOON_ID =
            new Identifier("shape-shifter-curse", "spider_fluid_cocoon");

    private static Item spiderFluidCocoonItem = null;
    private static boolean spiderFluidCocoonResolved = false;

    private DefaultedList<ItemStack> items = DefaultedList.ofSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private final int[] digestProgress = new int[CONTAINER_SIZE];

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private final ViewerCountManager openersCounter = new ViewerCountManager() {
        @Override
        protected void onContainerOpen(World level, BlockPos pos, BlockState state) {
            level.playSound(null, pos, ModSounds.DIGESTION_WEB_BOX_OPEN_CLOSE, SoundCategory.BLOCKS,
                    0.6F, level.getRandom().nextFloat() * 0.1F + 0.95F);
        }

        @Override
        protected void onContainerClose(World level, BlockPos pos, BlockState state) {
            level.playSound(null, pos, ModSounds.DIGESTION_WEB_BOX_OPEN_CLOSE, SoundCategory.BLOCKS,
                    0.6F, level.getRandom().nextFloat() * 0.1F + 0.95F);
        }

        @Override
        protected void onViewerCountUpdate(World level, BlockPos pos, BlockState state, int oldCount, int newCount) {
            level.addSyncedBlockEvent(pos, state.getBlock(), 1, newCount);
        }

        @Override
        protected boolean isPlayerViewing(PlayerEntity player) {
            if (player.currentScreenHandler instanceof DigestionWebBoxMenu menu) {
                return menu.getContainer() == DigestionWebBoxBlockEntity.this;
            }
            return false;
        }
    };

    public DigestionWebBoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DIGESTION_WEB_BOX_BE, pos, state);
    }

    public Inventory getContainer() {
        return this;
    }

    @Override
    public int size() {
        return CONTAINER_SIZE;
    }

    @Override
    protected DefaultedList<ItemStack> getInvStackList() {
        return items;
    }

    @Override
    protected void setInvStackList(DefaultedList<ItemStack> list) {
        this.items = list;
    }

    @Override
    protected Text getContainerName() {
        return Text.translatable("block.ssc_furniture.digestion_web_box");
    }

    @Override
    protected ScreenHandler createScreenHandler(int id, PlayerInventory inv) {
        return new DigestionWebBoxMenu(id, inv, this);
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return isAcceptedInput(stack);
    }

    @Override
    public int[] getAvailableSlots(Direction side) {
        int[] slots = new int[CONTAINER_SIZE];
        for (int i = 0; i < CONTAINER_SIZE; i++) slots[i] = i;
        return slots;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, Direction side) {
        return isAcceptedInput(stack);
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction side) {
        return true;
    }

    public static boolean isAcceptedInput(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (isSpiderFluidCocoon(stack)) return true;
        return isMeat(stack);
    }

    private static boolean isMeat(ItemStack stack) {
        if (stack.isIn(ORIGINS_MEAT_TAG)) return true;
        var food = stack.getItem().getFoodComponent();
        return food != null && food.isMeat();
    }

    private static Item getSpiderFluidCocoonItem() {
        if (!spiderFluidCocoonResolved) {
            spiderFluidCocoonResolved = true;
            spiderFluidCocoonItem = Registries.ITEM.get(SPIDER_FLUID_COCOON_ID);
            if (spiderFluidCocoonItem == Items.AIR) spiderFluidCocoonItem = null;
        }
        return spiderFluidCocoonItem;
    }

    private static boolean isSpiderFluidCocoon(ItemStack stack) {
        Item item = getSpiderFluidCocoonItem();
        return item != null && stack.isOf(item);
    }

    @Override
    public void readNbt(NbtCompound tag) {
        super.readNbt(tag);
        this.items = DefaultedList.ofSize(size(), ItemStack.EMPTY);
        if (!deserializeLootTable(tag)) {
            net.minecraft.inventory.Inventories.readNbt(tag, this.items);
        }
        java.util.Arrays.fill(digestProgress, 0);
        if (tag.contains("DigestProgress", NbtElement.INT_ARRAY_TYPE)) {
            int[] saved = tag.getIntArray("DigestProgress");
            for (int i = 0; i < CONTAINER_SIZE && i < saved.length; i++) {
                digestProgress[i] = saved[i];
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound tag) {
        super.writeNbt(tag);
        if (!serializeLootTable(tag)) {
            net.minecraft.inventory.Inventories.writeNbt(tag, this.items);
        }
        tag.put("DigestProgress", new NbtIntArray(digestProgress.clone()));
    }

    @Override
    public void onOpen(PlayerEntity player) {
        if (!this.removed && !player.isSpectator()) {
            this.openersCounter.openContainer(player, getWorld(), getPos(), getCachedState());
        }
    }

    @Override
    public void onClose(PlayerEntity player) {
        if (!this.removed && !player.isSpectator()) {
            this.openersCounter.closeContainer(player, getWorld(), getPos(), getCachedState());
        }
    }

    public void recheckOpen() {
        if (!this.removed) {
            this.openersCounter.updateViewerCount(getWorld(), getPos(), getCachedState());
        }
    }

    @Override
    public boolean onSyncedBlockEvent(int id, int param) {
        if (id == 1) {
            if (param > 0) {
                triggerAnim(CONTROLLER_NAME, ANIM_OPEN);
            } else {
                triggerAnim(CONTROLLER_NAME, ANIM_CLOSE);
            }
            return true;
        }
        return super.onSyncedBlockEvent(id, param);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, CONTROLLER_NAME, 0, state -> PlayState.STOP)
                .triggerableAnim(ANIM_OPEN, OPEN_ANIM)
                .triggerableAnim(ANIM_CLOSE, CLOSE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static void serverTick(World level, BlockPos pos, BlockState state, DigestionWebBoxBlockEntity be) {
        if (level.isClient) return;
        boolean changed = false;
        for (int i = 0; i < CONTAINER_SIZE; i++) {
            ItemStack stack = be.items.get(i);
            if (stack.isEmpty()) {
                if (be.digestProgress[i] != 0) { be.digestProgress[i] = 0; changed = true; }
                continue;
            }
            Item cocoon = getSpiderFluidCocoonItem();
            if (cocoon != null && stack.isOf(cocoon)) {
                if (be.digestProgress[i] != 0) { be.digestProgress[i] = 0; changed = true; }
                continue;
            }
            boolean isRotten = stack.isOf(Items.ROTTEN_FLESH);
            boolean isMeat = isMeat(stack);
            if (!isMeat && !isRotten) {
                if (be.digestProgress[i] != 0) { be.digestProgress[i] = 0; changed = true; }
                continue;
            }
            be.digestProgress[i]++;
            if (be.digestProgress[i] >= DIGEST_TICKS) {
                int count = stack.getCount();
                if (isRotten) {
                    Item target = cocoon;
                    if (target == null) {
                        // SSC not present; leave as rotten flesh, stop progress
                        be.digestProgress[i] = 0;
                    } else {
                        be.items.set(i, new ItemStack(target, count));
                        be.digestProgress[i] = 0;
                    }
                } else {
                    be.items.set(i, new ItemStack(Items.ROTTEN_FLESH, count));
                    be.digestProgress[i] = 0;
                }
                changed = true;
            }
        }
        if (changed) {
            be.markDirty();
        }
    }
}
