package it.gov.pagopa.payhub.ionotification.connector.organization.config;

import it.gov.pagopa.payhub.ionotification.config.json.JsonConfig;
import it.gov.pagopa.payhub.ionotification.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKeyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrganizationApisHolderTest extends BaseApiHolderTest {

    private OrganizationApisHolder apisHolder;
    private OrganizationApiClientConfig apiClientConfig;

    @BeforeEach
    void setUp() {
        apiClientConfig = OrganizationApiClientConfig.builder()
                .baseUrl("http://example.com")
                .maxAttempts(3)
                .printBodyWhenError(true)
                .build();
        apisHolder = new OrganizationApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

        verifyApplicationNameConfiguration(apisHolder.getOrganizationApi(null));
    }

    @Test
    void testRetryConfiguration() {
        assertRetry(apiClientConfig,
                accessToken -> apisHolder.getOrganizationApi(accessToken)
                        .getOrganizationApiKey(1L, OrganizationApiKeyType.IO, null)
        );
    }

    @Test
    void testClientErrorHandling() {
        assertClientErrorTranscodedWithoutRetry(
                accessToken -> apisHolder.getOrganizationApi(accessToken)
                        .getOrganizationApiKey(1L, OrganizationApiKeyType.IO, null)
        );
    }

    @Test
    void whenGetOrganizationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
        assertAuthenticationShouldBeSetInThreadSafeMode(
                accessToken -> apisHolder.getOrganizationApi(accessToken)
                        .getOrganizationApiKey(1L, OrganizationApiKeyType.IO, null),
                apisHolder::unload);
    }
}
