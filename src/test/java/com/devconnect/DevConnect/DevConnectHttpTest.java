package com.devconnect.DevConnect;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:directory;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class DevConnectHttpTest {
    private static final String PEOPLE = "/api/v1/developers";
    private static final String WORK = "/api/v1/projects";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final JsonMapper json = new JsonMapper();

    @Value("${local.server.port}")
    int port;

    private JsonNode send(String method, String path, String body, int expected) throws Exception {
        var content = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .method(method, content).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), () -> method + " " + path + " " + response.body());
        if (path.equals("/health") || expected == 204) return json.valueToTree(response.body());
        return json.readTree(response.body());
    }

    private JsonNode get(String path) throws Exception {
        return send("GET", path, null, 200);
    }

    private long person(String name, String phone) throws Exception {
        String body = json.writeValueAsString(Map.of("name", name, "email", name + "@example.org",
                "phoneNumber", phone, "city", "Pune", "skills", List.of("Kotlin", "SQL")));
        return send("POST", PEOPLE, body, 201).get("id").asLong();
    }

    @Test
    void serverIdentifiesItself() throws Exception {
        assertEquals("OK", get("/health").asString());
        assertEquals("UP", get("/api/v1/status").get("status").asString());
    }

    @Test
    void aFailedEditRollsBackTheWholeRequest() throws Exception {
        person("Ali", "110");
        String url = PEOPLE + "/" + person("Pia", "111");
        var before = get(url);
        send("PATCH", url, """
                {"email":"ALI@EXAMPLE.ORG","city":"Delhi","skills":["Scala"]}
                """, 409);
        send("PATCH", url, "{\"phoneNumber\":\"110\"}", 409);
        assertEquals(before, get(url));
    }

    @Test
    void missingAndNullHaveDifferentMeanings() throws Exception {
        String url = PEOPLE + "/" + person("Anu", "120");
        var before = get(url);
        var changed = send("PATCH", url, "{\"city\":null}", 200);
        assertTrue(changed.get("city").isNull());
        assertEquals(before.get("skills"), changed.get("skills"));
        send("PATCH", url, "{\"name\":null}", 400);
        send("PATCH", url, "{\"phoneNumber\":\"  \"}", 400);
        send("PATCH", url, "{\"email\":null}", 400);
        var replaced = send("PUT", url, """
                {"name":"Anu V","phoneNumber":"120","email":"anu@example.org"}
                """, 200);
        assertEquals(before.get("createdAt"), replaced.get("createdAt"));
        assertTrue(replaced.get("skills").isEmpty());
    }

    @Test
    void skillMatchingDependsOnTheResource() throws Exception {
        long id = person("Tanvi", "130");
        send("PATCH", PEOPLE + "/" + id, "{\"skills\":[\"Clojure\",\"Clojure\"]}", 200);
        assertTrue(get(PEOPLE + "/search?skill=clojure").isEmpty());
        var match = get(PEOPLE + "/search?skill=Clojure").get(0);
        assertEquals(id, match.get("id").asLong());
        assertEquals(1, match.get("skills").size());
        send("POST", WORK, """
                {"name":"Station map","ownerId":%d,"techStack":["Clojure","SQL"]}
                """.formatted(id), 201);
        var url = WORK + "/search?ownerId=" + id + "&status=open&name=MAP";
        assertEquals(1, get(url + "&tech=clojure").size());
        assertEquals(1, get(url + "&skill=CLOJURE").size());
        assertTrue(get(url + "&tech=Go").isEmpty());
    }

    @Test
    void ownershipAndMembershipProduceOneResultPerProject() throws Exception {
        long owner = person("Jay", "140");
        long member = person("Ari", "141");
        var created = send("POST", WORK, """
                {"name":"Practice room","ownerId":%d,"memberIds":[%d,%d,%d]}
                """.formatted(owner, member, owner, member), 201);
        assertEquals(2, created.get("members").size());
        assertEquals("Ari", created.at("/members/0/developerName").asString());
        var byOwner = get(PEOPLE + "/" + owner + "/projects");
        assertEquals(1, byOwner.size());
        assertEquals(byOwner, get(WORK + "/developer/" + member));
        assertEquals(created, byOwner.get(0));
    }

    @Test
    void projectTitleIsUniqueWithinOneAccount() throws Exception {
        String template = "{\"name\":\"Attendance\",\"ownerId\":%d}";
        String first = template.formatted(person("Ira", "150"));
        String second = template.formatted(person("Max", "151"));
        send("POST", WORK, first, 201);
        send("POST", WORK, first, 409);
        var other = send("POST", WORK, second, 201);
        send("PUT", WORK + "/" + other.get("id").asLong(), first, 409);
    }

    @Test
    void editingMembersDoesNotChangeOtherProjectFields() throws Exception {
        long member = person("Veer", "160");
        var project = send("POST", WORK, """
                {"name":"Replay","techStack":["Rust"],"memberIds":[%d],"status":"PAUSED"}
                """.formatted(member), 201);
        String url = WORK + "/" + project.get("id").asLong();
        send("PATCH", url, "{\"memberIds\":[999999]}", 404);
        assertEquals(project, get(url));
        var edit = send("PATCH", url, "{\"memberIds\":null,\"techStack\":[]}", 200);
        assertTrue(edit.get("members").isEmpty());
        assertTrue(edit.get("techStack").isEmpty());
        assertEquals("PAUSED", edit.get("status").asString());
        var replacement = send("PUT", url, "{\"name\":\"Replay v2\"}", 200);
        assertEquals("OPEN", replacement.get("status").asString());
        assertEquals(project.get("createdAt"), replacement.get("createdAt"));
    }

    @Test
    void deleteKeepsPeopleAndSharedSkills() throws Exception {
        long id = person("Nina", "170");
        var project = send("POST", WORK, """
                {"name":"Planner","ownerId":%d,"techStack":["SQL"]}
                """.formatted(id), 201);
        String url = WORK + "/" + project.get("id").asLong();
        assertTrue(send("DELETE", url, null, 204).asString().isEmpty());
        send("GET", url, null, 404);
        send("DELETE", url, null, 404);
        assertEquals("SQL", get(PEOPLE + "/" + id).at("/skills/1").asString());
    }

    @Test
    void invalidProjectsAreRejected() throws Exception {
        send("POST", WORK, "{\"name\":\"Example\",\"status\":null}", 400);
        send("POST", WORK, "{\"name\":\"Example\",\"ownerId\":999999}", 404);
        send("GET", WORK + "/developer/999999", null, 404);
        send("GET", PEOPLE + "/999999/projects", null, 404);
    }
}
