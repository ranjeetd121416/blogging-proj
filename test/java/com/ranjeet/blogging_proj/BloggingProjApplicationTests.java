package com.ranjeet.blogging_proj;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ranjeet.blogging_proj.repository.BlogRepository;
import com.ranjeet.blogging_proj.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BloggingProjApplicationTests {
    private static final String PASSWORD = "TestPassword!2026";
    private static final String ALICE = "alice@example.com";
    private static final String BOB = "bob@example.com";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private BlogRepository blogs;
    @Autowired private UserRepository users;
    @Autowired private JdbcTemplate jdbc;
    @Value("${jwt.secret}") private String secret;

    @BeforeEach
    void resetDatabase() {
        blogs.deleteAll();
        users.deleteAll();
    }

    @Test
    void registersAndLogsInWithHashedPasswordAndRejectsBadCredentials() throws Exception {
        register("Alice", ALICE);
        assertNotEquals(PASSWORD, users.findByEmail(ALICE).orElseThrow().getPasswordHash());
        assertFalse(login(ALICE).isBlank());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("email", ALICE, "password", "wrong"))))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("name", "Alice", "email", ALICE,
                                "password", PASSWORD))))
                .andExpect(status().isConflict());
    }

    @Test
    void publicReadsAndProtectedWritesRejectMissingInvalidExpiredAndForgedTokens() throws Exception {
        register("Alice", ALICE);
        mvc.perform(get("/api/blogs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(post("/api/blogs").contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody("Hello")))
                .andExpect(status().isUnauthorized());

        byte[] key = Decoders.BASE64.decode(secret);
        String expired = Jwts.builder().subject(ALICE)
                .expiration(new Date(System.currentTimeMillis() - 10000))
                .signWith(Keys.hmacShaKeyFor(key)).compact();
        String forged = Jwts.builder().subject(ALICE)
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Jwts.SIG.HS256.key().build()).compact();
        String missingExpiry = Jwts.builder().subject(ALICE)
                .signWith(Keys.hmacShaKeyFor(key)).compact();

        for (String token : new String[]{"not-a-token", expired, forged, missingExpiry}) {
            mvc.perform(post("/api/blogs").header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON).content(blogBody("Hello")))
                    .andExpect(status().isUnauthorized());
        }
        assertEquals(0, blogs.count());
    }

    @Test
    void onlyAuthenticatedAuthorCanCreateUpdateAndDeleteTheirBlog() throws Exception {
        long aliceId = register("Alice", ALICE);
        long bobId = register("Bob", BOB);
        String aliceToken = login(ALICE);
        String bobToken = login(BOB);

        mvc.perform(post("/api/blogs").header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("title", "Fake", "content", "Text",
                                "category", "Java", "authorId", bobId))))
                .andExpect(status().isForbidden());

        long id = createBlog(aliceToken, "Original", aliceId);
        mvc.perform(get("/api/blogs/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.authorId").value(aliceId))
                .andExpect(jsonPath("$.authorName").value("Alice"));

        mvc.perform(put("/api/blogs/{id}", id).header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON).content(blogBody("Wrong owner")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/blogs/{id}", id).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/blogs/{id}", id)).andExpect(status().isUnauthorized());

        mvc.perform(put("/api/blogs/{id}", id).header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON).content(blogBody("Updated")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Updated"));
        mvc.perform(delete("/api/blogs/{id}", id).header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/blogs/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void paginatesActiveBlogsAndAuthorSearchInNewestFirstOrder() throws Exception {
        long aliceId = register("Alice", ALICE);
        long bobId = register("Bob", BOB);
        String aliceToken = login(ALICE);
        String bobToken = login(BOB);

        createBlog(aliceToken, "Old", aliceId);
        long expiredId = createBlog(aliceToken, "Expired", aliceId);
        long middleId = createBlog(bobToken, "Middle", bobId);
        long newestId = createBlog(aliceToken, "Newest", aliceId);
        jdbc.update("update blogs set expires_at = ? where id = ?",
                Timestamp.valueOf(LocalDateTime.now().minusDays(1)), expiredId);

        mvc.perform(get("/api/blogs").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(newestId))
                .andExpect(jsonPath("$.content[1].id").value(middleId))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mvc.perform(get("/api/blogs").param("page", "1").param("size", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].title").value("Old"))
                .andExpect(jsonPath("$.page").value(1)).andExpect(jsonPath("$.last").value(true));

        mvc.perform(get("/api/blogs/search").param("author", "aLi").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(newestId))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        mvc.perform(get("/api/blogs").param("page", "8").param("size", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(0));
        mvc.perform(get("/api/blogs/{id}", expiredId)).andExpect(status().isNotFound());
    }

    @Test
    void validatesPaginationBoundsAndAuthorSearch() throws Exception {
        mvc.perform(get("/api/blogs").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/blogs").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/blogs").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/blogs").param("page", "2147483647").param("size", "100"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/blogs").param("page", "abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/blogs/search").param("author", " "))
                .andExpect(status().isBadRequest());
    }

    private long register(String name, String email) throws Exception {
        return json(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("name", name, "email", email,
                                "password", PASSWORD))))
                .andExpect(status().isCreated()).andReturn()).get("id").asLong();
    }

    private String login(String email) throws Exception {
        return json(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("email", email, "password", PASSWORD))))
                .andExpect(status().isOk()).andReturn()).get("accessToken").asText();
    }

    private long createBlog(String token, String title, long expectedAuthorId) throws Exception {
        return json(mvc.perform(post("/api/blogs").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(blogBody(title)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorId").value(expectedAuthorId))
                .andReturn()).get("id").asLong();
    }

    private String blogBody(String title) throws Exception {
        return mapper.writeValueAsString(Map.of("title", title, "content", "Example content",
                "category", "Java"));
    }

    private JsonNode json(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString());
    }
}
