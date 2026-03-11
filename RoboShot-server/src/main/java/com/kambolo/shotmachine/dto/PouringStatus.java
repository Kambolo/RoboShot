package com.kambolo.shotmachine.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PouringStatus {
    private boolean active;
    private Integer amount;
    private boolean espStatus;

    public PouringStatus() {
        this.active = false;
        this.amount = 30;
        this.espStatus = false;
    }
}
