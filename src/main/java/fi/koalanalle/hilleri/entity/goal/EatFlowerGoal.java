package fi.koalanalle.hilleri.entity.goal;

import fi.koalanalle.hilleri.entity.Hilleri;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.event.EventHooks;

/** A bounded, infrequent flower search using vanilla ground navigation. */
public final class EatFlowerGoal extends MoveToBlockGoal {
    private final Hilleri hilleri;
    private int chewing;

    public EatFlowerGoal(Hilleri hilleri) {
        super(hilleri, 0.9, 8, 2);
        this.hilleri = hilleri;
    }

    @Override
    public boolean canUse() {
        return hilleri.isHungry() && !hilleri.isOrderedToSit() && !hilleri.isScared()
                && EventHooks.canEntityGrief(getServerLevel(hilleri), hilleri) && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return hilleri.isHungry() && !hilleri.isOrderedToSit() && !hilleri.isScared()
                && tryTicks < 200 && super.canContinueToUse();
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        BlockState flower = level.getBlockState(pos);
        return flower.is(BlockTags.FLOWERS) && hilleri.isFood(new ItemStack(flower.getBlock()))
                && flower.getCollisionShape(level, pos).isEmpty()
                && (!flower.hasProperty(DoublePlantBlock.HALF)
                    || flower.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER)
                && level.getBlockState(pos.below()).isSolidRender();
    }

    @Override
    protected BlockPos getMoveToTarget() { return blockPos; }

    @Override
    protected void moveMobToBlock() {
        // The coordinate moveTo overload stops one block short in 26.2.
        // A zero-range path lets this tiny animal reach its actual eating distance.
        hilleri.getNavigation().moveTo(hilleri.getNavigation().createPath(blockPos, 0), speedModifier);
    }

    @Override
    public boolean shouldRecalculatePath() { return false; }

    @Override
    public double acceptedDistance() { return 0.8; }

    @Override
    public void start() {
        chewing = 0;
        super.start();
    }

    @Override
    public void tick() {
        super.tick();
        if (!isReachedTarget()) {
            if (tryTicks % 40 == 0) moveMobToBlock();
            chewing = 0;
            hilleri.setEatingTicks(0);
            return;
        }
        hilleri.getNavigation().stop();
        hilleri.getLookControl().setLookAt(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, 10, 30);
        hilleri.setEatingTicks(40 - chewing);
        if (++chewing >= 40 && hilleri.level() instanceof ServerLevel server) {
            BlockState state = server.getBlockState(blockPos);
            // Recheck the block and griefing permission at the moment of consumption.
            if (isValidTarget(server, blockPos) && EventHooks.canEntityGrief(server, hilleri)) {
                ItemStack flower = new ItemStack(state.getBlock());
                if (server.destroyBlock(blockPos, false, hilleri)) {
                    hilleri.swallowFlower(flower);
                }
            }
            nextStartTick = reducedTickDelay(200);
        }
    }

    @Override
    public void stop() {
        super.stop();
        hilleri.setEatingTicks(0);
        hilleri.getNavigation().stop();
    }
}
