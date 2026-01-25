package io.github.stuff_stuffs.tbcexv6core.impl.battle.state;

import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.state.attachment.BattleAttachmentType;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.BattleTransactionContext;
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

    public <T extends BattleAttachment> void set(final T value, final BattleAttachmentType<T> type, final BattleTransactionContext transaction, BattleTimeline.Node node) {
        //TODO NODE
        final BattleAttachment old = attachments.put(type, value);
        delta(new Delta(type, old), transaction);
    }

    public void remove(BattleAttachmentType<?> type, final BattleTransactionContext transaction, BattleTimeline.Node node) {
        //TODO NODE
        final BattleAttachment value = attachments.remove(type);
        if (value != null) {
            delta(new Delta(type, value), transaction);
        }
    }

    public <T extends BattleAttachment> @Nullable T get(BattleAttachmentType<T> type) {
        //noinspection unchecked
        return (T) attachments.get(type);
    }

    public record Delta(BattleAttachmentType<?> type, @Nullable BattleAttachment value) {
    }
}
