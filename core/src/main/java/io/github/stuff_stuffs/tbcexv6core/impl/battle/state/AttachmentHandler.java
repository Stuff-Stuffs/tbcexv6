package io.github.stuff_stuffs.tbcexv6core.impl.battle.state;

import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Map;

final class AttachmentHandler extends DeltaSnapshotParticipant<AttachmentHandler.Delta> {
    private final BattleStateImpl state;
    private final Map<BattleAttachmentType<?>, BattleAttachment> attachments;

    public AttachmentHandler(final BattleStateImpl state) {
        this.state = state;
        attachments = new Object2ReferenceOpenHashMap<>();
    }

    @Override
    protected void revertDelta(final Delta delta) {
        if (delta.value == null) {
            attachments.remove(delta.type);
        } else {
            attachments.put(delta.type, delta.value);
        }
    }

    public <T extends BattleAttachment> void set(final T value, final BattleAttachmentType<T> type, final BattleTimeline.CursorContext cursor) {
        if(state.finished()) {
            return;
        }
        //TODO NODE
        final BattleAttachment old = attachments.put(type, value);
        delta(new Delta(type, old), cursor.transaction());
        if (old != null) {
            old.deinit(state, cursor);
        }
        value.init(state, cursor);
    }

    public void remove(final BattleAttachmentType<?> type, final BattleTimeline.CursorContext cursor) {
        if(state.finished()) {
            return;
        }
        //TODO NODE
        final BattleAttachment value = attachments.remove(type);
        if (value != null) {
            delta(new Delta(type, value), cursor.transaction());
            value.deinit(state, cursor);
        }
    }

    public <T extends BattleAttachment> @Nullable T get(final BattleAttachmentType<T> type) {
        //noinspection unchecked
        return (T) attachments.get(type);
    }

    public record Delta(BattleAttachmentType<?> type, @Nullable BattleAttachment value) {
    }
}
