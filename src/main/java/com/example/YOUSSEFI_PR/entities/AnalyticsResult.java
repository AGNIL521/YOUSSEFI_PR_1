package com.example.YOUSSEFI_PR.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResult {
    private String type;
    private long windowStart;
    private long windowEnd;
    private long count;
}

