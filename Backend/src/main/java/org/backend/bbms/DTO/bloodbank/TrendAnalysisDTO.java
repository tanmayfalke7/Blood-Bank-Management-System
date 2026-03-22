package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendAnalysisDTO {
    private String period; // DAILY, WEEKLY, MONTHLY, YEARLY
    private List<TrendDataPointDTO> collectionTrend;
    private List<TrendDataPointDTO> issueTrend;
    private List<TrendDataPointDTO> wastageTrend;
    private List<TrendDataPointDTO> stockTrend;
}
