package com.ikano.ikanotest.client;

import com.ikano.ikanotest.domain.IndividualInformation;

public interface PepSanctionsClient {

    PepSanctionsVerificationResult verify(IndividualInformation individualInformation);
}
