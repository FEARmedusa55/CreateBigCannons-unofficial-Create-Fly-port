package rbasamoyai.createbigcannons.cannons;

import net.minecraft.world.level.block.Block;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;




public abstract class CannonBehavior extends BlockEntityBehaviour<SmartBlockEntity> {

	protected final Set<Direction> connectedTowards = EnumSet.noneOf(Direction.class);
	protected final Set<Direction> weldedTowards = EnumSet.noneOf(Direction.class);
	protected Direction currentFacing;
    protected boolean protectedFromSurroundingRemovals = false;

	protected CannonBehavior(SmartBlockEntity te) {
		super(te);
	}

	@Override
	public void tick() {
		super.tick();
        this.protectedFromSurroundingRemovals = false;

		BlockState state = this.blockEntity.getBlockState();
		if (state.hasProperty(BlockStateProperties.FACING)) {
			Direction previousFacing = this.currentFacing;
			this.currentFacing = state.getValue(BlockStateProperties.FACING);
			if (previousFacing != null && previousFacing != this.currentFacing) {
				Direction.Axis rotationAxis = getRotationAxis(previousFacing, this.currentFacing);
				Rotation rotation = getRotationBetween(previousFacing, this.currentFacing, rotationAxis);
				this.onRotate(rotationAxis, rotation);
			}
		}
	}

	protected void onRotate(Direction.Axis rotationAxis, Rotation rotation) {
		EnumSet<Direction> copyFrom = EnumSet.noneOf(Direction.class);
		this.connectedTowards.forEach(d -> {
			Direction dc = d;
			for (int i = 0; i < rotation.ordinal(); ++i) {
				dc = dc.getClockWise(rotationAxis);
			}
			copyFrom.add(dc);
		});
		this.connectedTowards.clear();
		this.connectedTowards.addAll(copyFrom);
		this.blockEntity.setChanged();
	}

	public boolean isConnectedTo(Direction face) {
		return this.connectedTowards.contains(face);
	}

	public void setConnectedFace(Direction face, boolean isConnected) {
		if (isConnected) {
			if (this.connectedTowards.add(face)) this.blockEntity.setChanged();
		} else {
			if (this.connectedTowards.remove(face)) this.blockEntity.setChanged();
		}
	}

	protected static Direction.Axis getRotationAxis(Direction prev, Direction current) {
		Set<Direction.Axis> axes = EnumSet.allOf(Direction.Axis.class);
		axes.remove(prev.getAxis());
		axes.remove(current.getAxis());
		return axes.stream().findFirst().orElseThrow(() -> new IllegalStateException("Failed to find the rotation axes of two different axes"));
	}

	protected static Rotation getRotationBetween(Direction prev, Direction current, Direction.Axis axis) {
		if (prev == current) return Rotation.NONE;
		if (prev == current.getOpposite()) return Rotation.CLOCKWISE_180;
		return prev.getClockWise(axis) == current ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90;
	}

	@Override
	public boolean isSafeNBT() {
		return true;
	}

	@Override
	public void write(ValueOutput view, boolean clientPacket) {
		if (this.currentFacing != null) {
			view.putString("Facing", this.currentFacing.getSerializedName());
		}
		view.store("Connections", Direction.CODEC.listOf(), List.copyOf(this.connectedTowards));
		view.store("Welds", Direction.CODEC.listOf(), List.copyOf(this.weldedTowards));
		super.write(view, clientPacket);
	}

	@Override
	public void read(ValueInput view, boolean clientPacket) {
		this.protectedFromSurroundingRemovals = true;
		this.currentFacing = view.getString("Facing").map(Direction::byName).orElse(null);
		Set<Direction> before = EnumSet.noneOf(Direction.class);
		before.addAll(this.connectedTowards);
		before.addAll(this.weldedTowards);
		this.connectedTowards.clear();
		view.read("Connections", Direction.CODEC.listOf()).ifPresent(this.connectedTowards::addAll);
		this.weldedTowards.clear();
		view.read("Welds", Direction.CODEC.listOf()).ifPresent(this.weldedTowards::addAll);
		Set<Direction> after = EnumSet.noneOf(Direction.class);
		after.addAll(this.connectedTowards);
		after.addAll(this.weldedTowards);
		// Connected textures are part of the chunk mesh, so redraw when connections change. Not as an urgent
		// redraw (flag 8): that can overtake an older one still being built, which then leaves the blocks undrawn.
		if (clientPacket && !before.equals(after) && this.getLevel() != null) {
			BlockState blockState = this.blockEntity.getBlockState();
			this.getLevel().sendBlockUpdated(this.getPos(), blockState, blockState, Block.UPDATE_CLIENTS);
		}
		super.read(view, clientPacket);
	}

	public void setWelded(Direction face, boolean welded) {
		if (welded) {
			if (this.weldedTowards.add(face)) this.blockEntity.setChanged();
		} else {
			if (this.weldedTowards.remove(face)) this.blockEntity.setChanged();
		}
	}

	public boolean isWelded() { return !this.weldedTowards.isEmpty(); }
	public boolean isWeldedOn(Direction dir) { return this.weldedTowards.contains(dir); }


    public boolean isProtectedFromSurroundingRemovals() { return this.protectedFromSurroundingRemovals; }

}
