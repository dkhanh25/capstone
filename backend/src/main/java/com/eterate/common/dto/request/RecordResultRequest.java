package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record RecordResultRequest(
        Change<@NotNull @NonBlankText String> note,
        Change<@NotNull UUID> evidenceRevisionId) {

    public boolean isEmpty() {
        return !note.present() && !evidenceRevisionId.present();
    }
}
