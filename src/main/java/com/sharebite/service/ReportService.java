package com.sharebite.service;

import com.sharebite.dto.ReportRequest;

public interface ReportService {
    void fileReport(Long reporterId, ReportRequest request);
}
