package uk.gov.hmcts.payment.processors;

import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.patchRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TelephonyCallbackCheckProcessorTest extends BaseIntegrationTest {

    @Test
    void processCallsPaymentApiWithServiceAuthorization() {
        payWiremock.stubFor(patch(urlEqualTo("/jobs/telephony-callback-check"))
                .withHeader(S2S_AUTHORIZATION_HEADER, equalTo("Bearer service-token"))
                .willReturn(aResponse().withStatus(200)));

        TelephonyCallbackCheckProcessor processor = new TelephonyCallbackCheckProcessor();

        assertDoesNotThrow(() ->
                processor.process("Bearer service-token", "http://localhost:" + payWiremock.port()));

        payWiremock.verify(1, patchRequestedFor(urlEqualTo("/jobs/telephony-callback-check"))
                .withHeader(S2S_AUTHORIZATION_HEADER, equalTo("Bearer service-token")));
    }

    @Test
    void processFailsWhenPaymentApiDoesNotReturnOk() {
        payWiremock.stubFor(patch(urlEqualTo("/jobs/telephony-callback-check"))
                .willReturn(aResponse().withStatus(500)));

        TelephonyCallbackCheckProcessor processor = new TelephonyCallbackCheckProcessor();

        assertThrows(AssertionError.class, () ->
                processor.process("Bearer service-token", "http://localhost:" + payWiremock.port()));
    }
}
