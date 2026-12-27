package com.college.loans.api;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.college.loans.config.DemoData;
import com.college.loans.entity.Loan;
import com.college.loans.repository.ItemRepository;
import com.college.loans.repository.LoanRepository;
import com.college.loans.repository.StudentRepository;
import jakarta.servlet.http.Cookie;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** The whole server with the demo data: status codes and permissions. Every test is rolled back at its end. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"demo", "test"})
@Transactional
class ApiTest {

    private static final String MANAGER = "warehouse@college.ac.il";
    private static final String ADMIN = "admin@college.ac.il";
    private static final String ROI = "roi.gabay@student.college.ac.il";
    private static final String ORI = "ori.azulay@student.college.ac.il";
    private static final String TAMAR = "tamar.friedman@student.college.ac.il";
    private static final String ITAY = "itay.levi@student.college.ac.il";

    @Autowired private MockMvc mvc;
    @Autowired private ItemRepository items;
    @Autowired private LoanRepository loans;
    @Autowired private StudentRepository students;
    @Autowired private Clock clock;

    // ---------- status codes from the teacher's table ----------

    @Test
    @DisplayName("Reading lists: 200")
    void lists() throws Exception {
        mvc.perform(as(ROI, get("/api/categories"))).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(9)));
        mvc.perform(as(MANAGER, get("/api/notifications/due"))).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].type", hasItem("REMINDER")))
                .andExpect(jsonPath("$[*].type", hasItem("OVERDUE")));
    }

    @Test
    @DisplayName("S1.1: free items leave out loaned, late, damaged and retired ones")
    void availableItems() throws Exception {
        mvc.perform(as(ROI, get("/api/items/available").param("from", day(0)).param("to", day(2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].barcode", hasItem("LAP-004")))
                .andExpect(jsonPath("$[*].barcode", not(hasItem("LAP-003"))))   // on loan until tomorrow
                .andExpect(jsonPath("$[*].barcode", not(hasItem("CAM-002"))))   // late and still outside
                .andExpect(jsonPath("$[*].barcode", not(hasItem("PRJ-001"))))   // in inspection
                .andExpect(jsonPath("$[*].barcode", not(hasItem("OTH-002"))));  // retired
    }

    @Test
    @DisplayName("Filter by category; missing or broken dates: 400")
    void availableItemsParameters() throws Exception {
        Long laptops = items.findByBarcode("LAP-001").orElseThrow().getCategory().getId();
        mvc.perform(as(ROI, get("/api/items/available").param("from", day(0)).param("to", day(2))
                        .param("categoryId", laptops.toString())))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].category", everyItem(is("מחשב נייד"))));
        mvc.perform(as(ROI, get("/api/items/available"))).andExpect(status().isBadRequest());
        mvc.perform(as(ROI, get("/api/items/available").param("from", "tomorrow").param("to", day(2))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Catalog: new item 201, same barcode 409, empty name 400")
    void addItem() throws Exception {
        Long category = items.findByBarcode("LAP-001").orElseThrow().getCategory().getId();
        String body = "{\"barcode\":\"%s\",\"name\":\"%s\",\"categoryId\":" + category + "}";

        mvc.perform(json(MANAGER, post("/api/items"), body.formatted("LAP-900", "Test laptop")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status", is("OK")));
        mvc.perform(json(MANAGER, post("/api/items"), body.formatted("LAP-900", "Test laptop")))
                .andExpect(status().isConflict());
        mvc.perform(json(MANAGER, post("/api/items"), body.formatted("LAP-901", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Item status: valid 200, unknown value 400, unknown item 404")
    void changeItemStatus() throws Exception {
        mvc.perform(json(MANAGER, patch("/api/items/" + itemId("LAP-001") + "/status"), "{\"status\":\"RETIRED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status", is("RETIRED")));
        mvc.perform(json(MANAGER, patch("/api/items/" + itemId("LAP-001") + "/status"), "{\"status\":\"BROKEN\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").isNotEmpty());
        mvc.perform(json(MANAGER, patch("/api/items/999999/status"), "{\"status\":\"OK\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Booking: valid 201, too long 400, overlap 409")
    void book() throws Exception {
        mvc.perform(json(ROI, post("/api/loans"), booking("LAP-004", 1, 3)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status", is("AWAITING_PICKUP")));
        mvc.perform(json(ROI, post("/api/loans"), booking("LAP-005", 1, 9))).andExpect(status().isBadRequest());
        mvc.perform(json(ROI, post("/api/loans"), booking("LAP-004", 3, 5))).andExpect(status().isConflict());
        mvc.perform(json(ROI, post("/api/loans"), booking("LAP-004", 4, 5))).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Booking: fourth item, blocked student and late student are 409")
    void bookNotAllowed() throws Exception {
        for (String student : new String[] {ORI, TAMAR, ITAY}) {
            mvc.perform(json(student, post("/api/loans"), booking("LAP-004", 1, 3)))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.error").isNotEmpty());
        }
    }

    @Test
    @DisplayName("Pickup 200, no matching booking 404, damaged without text 400, return 200, second return 409")
    void pickupAndReturn() throws Exception {
        mvc.perform(json(MANAGER, post("/api/loans/pickup"), "{\"barcode\":\"TAB-001\",\"nationalId\":\"200000058\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status", is("ON_LOAN")))
                .andExpect(jsonPath("$.pickedUpBy").isNotEmpty());
        mvc.perform(json(MANAGER, post("/api/loans/pickup"), "{\"barcode\":\"TAB-001\",\"nationalId\":\"200000058\"}"))
                .andExpect(status().isNotFound());

        Long loanId = loans.findAll().stream()
                .filter(loan -> loan.getItem().getBarcode().equals("TAB-001")).map(Loan::getId).findFirst().orElseThrow();
        mvc.perform(json(MANAGER, post("/api/loans/" + loanId + "/return"), "{\"condition\":\"DAMAGED\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(json(MANAGER, post("/api/loans/" + loanId + "/return"), "{\"condition\":\"OK\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status", is("RETURNED")));
        mvc.perform(json(MANAGER, post("/api/loans/" + loanId + "/return"), "{\"condition\":\"OK\"}"))
                .andExpect(status().isConflict());
    }

    // ---------- login and permissions ----------

    @Test
    @DisplayName("Without login: 401, and a wrong password: 401")
    void notLoggedIn() throws Exception {
        mvc.perform(get("/api/loans")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").isNotEmpty());
        mvc.perform(get("/api/loans").with(httpBasic(ROI, "wrong-password"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me")).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("N3: a student gets 403 on warehouse actions and on other students' data")
    void studentPermissions() throws Exception {
        for (String url : new String[] {"/api/items", "/api/students", "/api/notifications/due", "/api/audit-log"}) {
            mvc.perform(as(ROI, get(url))).andExpect(status().isForbidden());
        }
        mvc.perform(json(ROI, post("/api/loans/pickup"), "{\"barcode\":\"TAB-001\",\"nationalId\":\"200000058\"}"))
                .andExpect(status().isForbidden());

        Long roi = studentId("200000108");
        Long noa = studentId("200000017");
        mvc.perform(as(ROI, get("/api/loans").param("studentId", noa.toString()))).andExpect(status().isForbidden());
        mvc.perform(as(ROI, get("/api/loans").param("studentId", roi.toString()))).andExpect(status().isOk());
        mvc.perform(as(ORI, get("/api/loans"))).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].nationalId", everyItem(is("200000082"))));
    }

    @Test
    @DisplayName("A manager cannot book for a student, and only the admin reads the audit log")
    void managerPermissions() throws Exception {
        mvc.perform(json(MANAGER, post("/api/loans"), booking("LAP-004", 1, 3))).andExpect(status().isForbidden());
        mvc.perform(as(MANAGER, get("/api/audit-log"))).andExpect(status().isForbidden());

        mvc.perform(json(MANAGER, patch("/api/students/" + studentId("200000108") + "/blocked"), "{\"blocked\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.blocked", is(true)));
        mvc.perform(as(ADMIN, get("/api/audit-log"))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].performedBy", is(MANAGER)))
                .andExpect(jsonPath("$[0].details", is("blocked=true")));
    }

    @Test
    @DisplayName("Browser login: needs the CSRF token, then the session remembers the user until logout")
    void browserLogin() throws Exception {
        mvc.perform(post("/api/auth/login").param("email", ROI).param("password", DemoData.PASSWORD))
                .andExpect(status().isForbidden());

        Cookie token = mvc.perform(get("/api/auth/me")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/api/auth/login").session(session).cookie(token).header("X-XSRF-TOKEN", token.getValue())
                        .param("email", ROI).param("password", DemoData.PASSWORD))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("STUDENT")))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mvc.perform(post("/api/auth/logout").session(session).cookie(token).header("X-XSRF-TOKEN", token.getValue()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Registration: 201 as a student only, same e-mail 409, bad input 400")
    void register() throws Exception {
        String body = """
                {"fullName":"סטודנט חדש","nationalId":"%s","email":"%s","password":"new-student-1","role":"ADMIN"}""";
        Cookie token = mvc.perform(get("/api/auth/me")).andReturn().getResponse().getCookie("XSRF-TOKEN");

        mvc.perform(register(token, body.formatted("300000007", "new@student.college.ac.il")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role", is("STUDENT")));
        mvc.perform(register(token, body.formatted("300000015", "NEW@student.college.ac.il")))
                .andExpect(status().isConflict());
        mvc.perform(register(token, body.formatted("12", "new2@student.college.ac.il")))
                .andExpect(status().isBadRequest());
        mvc.perform(register(token, body.formatted("300000023", "new@gmail.com")))
                .andExpect(status().isBadRequest());
    }

    // ---------- helpers ----------

    private static MockHttpServletRequestBuilder as(String email, MockHttpServletRequestBuilder request) {
        return request.with(httpBasic(email, DemoData.PASSWORD));
    }

    private static MockHttpServletRequestBuilder json(String email, MockHttpServletRequestBuilder request, String body) {
        return as(email, request).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static MockHttpServletRequestBuilder register(Cookie token, String body) {
        return post("/api/auth/register").cookie(token).header("X-XSRF-TOKEN", token.getValue())
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private String booking(String barcode, int pickupInDays, int returnInDays) {
        return "{\"itemId\":%d,\"pickupDate\":\"%s\",\"returnDate\":\"%s\"}"
                .formatted(itemId(barcode), day(pickupInDays), day(returnInDays));
    }

    private String day(int fromToday) {
        return LocalDate.now(clock).plusDays(fromToday).toString();
    }

    private Long itemId(String barcode) {
        return items.findByBarcode(barcode).orElseThrow().getId();
    }

    private Long studentId(String nationalId) {
        return students.findAll().stream()
                .filter(student -> student.getNationalId().equals(nationalId)).findFirst().orElseThrow().getId();
    }
}
