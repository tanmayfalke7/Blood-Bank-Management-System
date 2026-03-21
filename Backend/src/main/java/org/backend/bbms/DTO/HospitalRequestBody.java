package org.backend.bbms.DTO;

import lombok.Data;

@Data
public class HospitalRequestBody {
    private Long hospitalId;
    private String bloodGroup;
    private int units;
}

