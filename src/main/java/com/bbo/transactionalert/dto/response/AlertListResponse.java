package com.bbo.transactionalert.dto.response;

import java.util.List;

public record AlertListResponse(
        List<AlertResponse> alerts,
        long totalCount
) {
}
