package com.kbrown.RecipeVault.domain;

import java.util.UUID;

public class RemoveStepRequest {
    private UUID stepId;

    public RemoveStepRequest() {
    }

    public RemoveStepRequest(UUID stepId) {
        this.stepId = stepId;
    }

    public UUID getStepId() {
        return stepId;
    }

    public void setStepId(UUID stepId) {
        this.stepId = stepId;
    }

}
