package com.eterate.common.dto.request;

import com.eterate.common.dto.Change;
import com.eterate.common.validation.EvidenceText;
import com.eterate.common.validation.NonBlankText;
import com.eterate.common.validation.ObservedDate;
import com.eterate.common.validation.ReferenceUrl;
import jakarta.validation.constraints.NotNull;

public record UpdateEvidenceRequest(
        Change<@NotNull @NonBlankText String> title,
        Change<@NotNull @EvidenceText String> text,
        Change<@NonBlankText String> contribution,
        Change<@NonBlankText String> sourceRef,
        Change<@ReferenceUrl String> referenceUrl,
        Change<@ObservedDate String> observedAt) {

    public boolean changesNothing() {
        return !title.present() && !text.present() && !contribution.present() && !sourceRef.present()
                && !referenceUrl.present() && !observedAt.present();
    }
}
