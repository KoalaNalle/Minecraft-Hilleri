package fi.koalanalle.hilleri.entity.goal;

import fi.koalanalle.hilleri.entity.Hilleri;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Keep the owner between the animal and its current threat, without attacking. */
public final class ShelterBehindOwnerGoal extends Goal {
    private final Hilleri hilleri;
    private @Nullable LivingEntity threat;
    private @Nullable LivingEntity owner;
    private int repathTicks;

    public ShelterBehindOwnerGoal(Hilleri hilleri) {
        this.hilleri = hilleri;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        owner = hilleri.getOwner();
        threat = hilleri.getNearbyThreat();
        return hilleri.isTame() && owner != null && owner.level() == hilleri.level() && owner.isAlive() && !owner.isSpectator()
                && threat != null && hilleri.distanceToSqr(owner) < 576.0 && !hilleri.isPassenger();
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner.level() == hilleri.level() && owner.isAlive() && !owner.isSpectator() && threat != null && threat.isAlive()
                && hilleri.distanceToSqr(threat) < 324.0 && hilleri.distanceToSqr(owner) < 900.0;
    }

    @Override
    public void start() {
        repathTicks = 0;
        hilleri.setInSittingPose(false);
        hilleri.setEatingTicks(0);
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        if (owner == null || threat == null) return;
        hilleri.getLookControl().setLookAt(threat, 12, 25);
        if (--repathTicks > 0) return;
        repathTicks = 20;

        Vec3 away = owner.position().subtract(threat.position()).multiply(1, 0, 1).normalize();
        if (away.lengthSqr() < 0.01) away = owner.getLookAngle().multiply(-1, 0, -1).normalize();
        Vec3 target = owner.position().add(away.scale(2.5));
        if (hilleri.distanceToSqr(target) < 1.0) {
            hilleri.getNavigation().stop();
            return;
        }
        // Prefer the center of cover, then nearby sideways positions on safe ground.
        Vec3 side = new Vec3(-away.z, 0, away.x);
        for (double sideways : new double[]{0, 1.25, -1.25, 2.0, -2.0}) {
            for (int dy : new int[]{0, 1, -1}) {
                BlockPos pos = BlockPos.containing(target.add(side.scale(sideways)).add(0, dy, 0));
                if (WalkNodeEvaluator.getPathTypeStatic(hilleri, pos) != PathType.WALKABLE) continue;
                Path path = hilleri.getNavigation().createPath(pos, 0);
                if (path != null && path.canReach()) {
                    hilleri.getNavigation().moveTo(path, 1.5);
                    return;
                }
            }
        }
        Vec3 escape = DefaultRandomPos.getPosAway(hilleri, 10, 4, threat.position());
        if (escape != null) hilleri.getNavigation().moveTo(escape.x, escape.y, escape.z, 1.5);
    }

    @Override
    public void stop() {
        owner = null;
        threat = null;
        hilleri.getNavigation().stop();
    }
}
