package com.ikano.ikanotest.integration;

import com.ikano.ikanotest.api.dto.DocumentInfoDto;

public interface DocumentVerificationClient {

    DocumentVerificationResult verify(DocumentInfoDto document);
}
