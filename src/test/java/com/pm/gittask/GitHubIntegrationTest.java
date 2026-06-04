package com.pm.gittask;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "github.api.url=http://localhost:8089")
@WireMockTest(httpPort = 8089)
class GitHubIntegrationTest {

    @LocalServerPort
    private int port;

    private RestClient localRestClient;

    @BeforeEach
    void setUp() {
        this.localRestClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void shouldReturnRepositoriesSuccessfully() {
        WireMock.stubFor(WireMock.get("/users/testuser/repos")
                .willReturn(WireMock.okJson("""
                    [
                      { "name": "cool-repo", "owner": { "login": "testuser" }, "fork": false },
                      { "name": "fork-repo", "owner": { "login": "testuser" }, "fork": true }
                    ]
                    """)));

        WireMock.stubFor(WireMock.get("/repos/testuser/cool-repo/branches")
                .willReturn(WireMock.okJson("[{ \"name\": \"main\", \"commit\": { \"sha\": \"abc1234\" } }]")));

        ResponseEntity<String> response = localRestClient.get()
                .uri("/api/users/testuser")
                .retrieve()
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        org.springframework.boot.test.json.BasicJsonTester json = new org.springframework.boot.test.json.BasicJsonTester(getClass());

        assertThat(json.from(response.getBody()))
                .hasJsonPathArrayValue("$")
                .hasJsonPathStringValue("$[0].repositoryName", "cool-repo")
                .hasJsonPathStringValue("$[0].ownerLogin", "testuser")
                .hasJsonPathArrayValue("$[0].branches")
                .hasJsonPathStringValue("$[0].branches[0].branchName", "main")
                .hasJsonPathStringValue("$[0].branches[0].lastCommitSha", "abc1234");
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() {
        WireMock.stubFor(WireMock.get("/users/nonexistent/repos")
                .willReturn(WireMock.notFound()));

        HttpClientErrorException.NotFound exception = org.junit.jupiter.api.Assertions.assertThrows(
                HttpClientErrorException.NotFound.class,
                () -> localRestClient.get().uri("/api/users/nonexistent").retrieve().toBodilessEntity()
        );

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        Map<?, ?> errorBody = exception.getResponseBodyAs(Map.class);
        assertThat(errorBody).isNotNull();
        assertThat(errorBody.get("status")).isEqualTo(404);
        assertThat(errorBody.get("message")).toString().contains("User not found on GitHub");
    }
}