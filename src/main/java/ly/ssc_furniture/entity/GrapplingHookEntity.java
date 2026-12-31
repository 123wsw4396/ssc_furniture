package ly.ssc_furniture.entity;

import ly.ssc_furniture.server.HookRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GrapplingHookEntity extends ThrownEntity {

    public static final double STOP_DISTANCE = 1.2;
    public static final double GRAVITY = 0.08;
    public static final double TANGENT_DAMPING = 0.99;
    public static final double MAX_TANGENT_SPEED = 1.5;

    private static final TrackedData<Boolean> DATA_MODE_B =
            DataTracker.registerData(GrapplingHookEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Byte> DATA_HIT_FACE =
            DataTracker.registerData(GrapplingHookEntity.class, TrackedDataHandlerRegistry.BYTE);

    private double maxDistance = 30.0;
    private double pullSpeed = 0.5;
    private double bModeSpeed = 0.01;

    private Vec3d stuckTarget;
    private int stuckEntityId;
    private double currentLength = -1;
    private double initialLength = -1;
    private boolean sneakReleasedOnce = false;
    private byte grappleInput = 0;
    private boolean novice = false;
    private boolean needsNoviceKick = false;

    public GrapplingHookEntity(EntityType<? extends ThrownEntity> type, World level) {
        super(type, level);
        this.ignoreCameraFrustum = true;
    }

    public GrapplingHookEntity(World level, LivingEntity owner) {
        super(ModEntities.GRAPPLING_HOOK, owner, level);
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(DATA_MODE_B, false);
        this.dataTracker.startTracking(DATA_HIT_FACE, (byte) -1);
    }

    public void setMaxDistance(double v) { this.maxDistance = v; }
    public void setPullSpeed(double v) { this.pullSpeed = v; }
    public double getPullSpeed() { return this.pullSpeed; }
    public void setBModeSpeed(double v) { this.bModeSpeed = v; }
    public double getBModeSpeed() { return this.bModeSpeed; }

    public void setModeB(boolean modeB) { this.dataTracker.set(DATA_MODE_B, modeB); }
    public boolean isModeB() { return this.dataTracker.get(DATA_MODE_B); }

    public void setHitFace(Direction dir) {
        this.dataTracker.set(DATA_HIT_FACE, dir == null ? (byte) -1 : (byte) dir.getId());
    }
    public Direction getHitFace() {
        byte b = this.dataTracker.get(DATA_HIT_FACE);
        return b < 0 ? null : Direction.byId(b);
    }

    public void setGrappleInput(byte state) { this.grappleInput = state; }
    public byte getGrappleInput() { return this.grappleInput; }

    public double getCurrentLength() { return this.currentLength; }
    public void setCurrentLength(double v) { this.currentLength = v; }
    public double getInitialLength() { return this.initialLength; }
    public void setInitialLength(double v) { this.initialLength = v; }

    public boolean isStuck() { return hasNoGravity(); }

    public void setNovice(boolean b) { this.novice = b; }
    public boolean isNovice() { return this.novice; }

    public boolean consumeNeedsNoviceKick() {
        if (needsNoviceKick) { needsNoviceKick = false; return true; }
        return false;
    }

    /** 返回当前 pivot: 若钩到实体则跟随实体, 否则用 stuckTarget. null = 无效. */
    public Vec3d getPivot() {
        if (stuckEntityId != 0) {
            Entity e = getWorld().getEntityById(stuckEntityId);
            if (e == null || !e.isAlive()) return null;
            Vec3d p = e.getPos().add(0, e.getHeight() / 2, 0);
            stuckTarget = p;
            return p;
        }
        return stuckTarget;
    }

    public int getStuckEntityId() { return stuckEntityId; }

    @Override
    public void tick() {
        if (isStuck()) {
            // 生命周期检查; 物理由 HookController 统一处理
            if (!getWorld().isClient) {
                handleStuckLifecycle();
            }
            return;
        }
        super.tick();
        if (!getWorld().isClient && distanceToOwner() > maxDistance) {
            discard();
        }
    }

    private void handleStuckLifecycle() {
        if (!(getOwner() instanceof PlayerEntity owner) || !owner.isAlive()) {
            discard();
            return;
        }

        // shift 断线: 命中时按着 shift 不算按下, 必须先松开一次
        if (!owner.isSneaking()) {
            sneakReleasedOnce = true;
        } else if (sneakReleasedOnce) {
            discard();
            return;
        }

        Vec3d pivot = getPivot();
        if (pivot == null) {
            discard();
            return;
        }

        if (owner.getPos().distanceTo(pivot) > maxDistance) {
            discard();
            return;
        }

        // 每 tick 把 hook 视觉位置贴到 pivot (跟随实体)
        setPosition(pivot);
    }

    private double distanceToOwner() {
        Entity owner = getOwner();
        return owner != null ? distanceTo(owner) : Double.MAX_VALUE;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (getWorld().isClient) return;

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            stuckTarget = blockHit.getPos();
            setHitFace(blockHit.getSide());
            setStuck();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        if (getWorld().isClient) return;

        Entity target = entityHitResult.getEntity();
        if (target instanceof LivingEntity && target != getOwner()) {
            stuckEntityId = target.getId();
            stuckTarget = target.getPos().add(0, target.getHeight() / 2, 0);
            setStuck();
        }
    }

    private void setStuck() {
        setNoGravity(true);
        setVelocity(0, 0, 0);
        currentLength = -1;
        initialLength = -1;

        if (getOwner() instanceof PlayerEntity owner) {
            sneakReleasedOnce = !owner.isSneaking();
            if (novice && isModeB()) needsNoviceKick = true;
            HookRegistry.addStuck(owner, this);
        } else {
            sneakReleasedOnce = true;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!getWorld().isClient && getOwner() instanceof PlayerEntity owner) {
            HookRegistry.remove(owner, this.getId());
        }
        super.remove(reason);
    }

    @Override
    public boolean shouldRender(double dist) {
        return dist < 4096.0;
    }
}
