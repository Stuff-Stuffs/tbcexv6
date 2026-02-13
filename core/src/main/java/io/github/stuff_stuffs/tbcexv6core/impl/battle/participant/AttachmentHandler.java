package io.github.stuff_stuffs.tbcexv6core.impl.battle.participant;

import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.BattleParticipantState;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachment;
import io.github.stuff_stuffs.tbcexv6core.api.battle.participant.attachment.BattleParticipantAttachmentType;
import io.github.stuff_stuffs.tbcexv6core.api.battle.timeline.BattleTimeline;
import io.github.stuff_stuffs.tbcexv6util.api.transaction.DeltaSnapshotParticipant;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import org.jspecify.annotations.Nullable;

import java.util.Map;

final class AttachmentHandler extends DeltaSnapshotParticipant<AttachmentHandler.Delta> {
    private final BattleParticipantState state;
    private final Map<BattleParticipantAttachmentType<?>, BattleParticipantAttachment> attachments;

    public AttachmentHandler(final BattleParticipantState state) {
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

    public <T extends BattleParticipantAttachment> void set(final T value, final BattleParticipantAttachmentType<T> type, final BattleTimeline.CursorContext cursor) {
        //TODO NODE
        final BattleParticipantAttachment old = attachments.put(type, value);
        delta(new Delta(type, old), cursor.transaction());
        if(old!=null) {
            old.deinit(state, cursor);
        }
        value.init(state, cursor);
    }

    public void remove(final BattleParticipantAttachmentType<?> type, final BattleTimeline.CursorContext cursor) {
        //TODO NODE
        final BattleParticipantAttachment value = attachments.remove(type);
        if (value != null) {
            delta(new AttachmentHandler.Delta(type, value), cursor.transaction());
            value.deinit(state, cursor);
        }
    }

    public <T extends BattleParticipantAttachment> @Nullable T get(final BattleParticipantAttachmentType<T> type) {
        //noinspection unchecked
        return (T) attachments.get(type);
    }

    public record Delta(BattleParticipantAttachmentType<?> type, @Nullable BattleParticipantAttachment value) {
    }
}
