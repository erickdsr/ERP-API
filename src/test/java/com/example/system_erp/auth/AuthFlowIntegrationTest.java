package com.example.system_erp.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.role.RoleNameNormalizer;
import com.example.system_erp.role.entity.Role;
import com.example.system_erp.role.repository.RoleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    private static final String OWNER_EMAIL = "owner@erp.test";
    private static final String TEST_PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        roleRepository.deleteAll();

        Role managerRole = roleRepository.save(new Role(null, RoleNameNormalizer.MANAGER, "Gerente", null));
        saveEmployee(OWNER_EMAIL, "00000000000", managerRole, true);
    }

    @Test
    void shouldLoginReturnCleanAccessTokenAndAllowAuthenticatedRequest() throws Exception {
        String responseBody = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"owner@erp.test","password":"123456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isString())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.employeeId").isNumber())
                .andExpect(jsonPath("$.role").value("ROLE_MANAGER"))
                .andExpect(jsonPath("$.name").value(OWNER_EMAIL))
                .andExpect(jsonPath("$.owner").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(responseBody);
        String accessToken = json.get("access_token").asText();

        assertThat(accessToken).isNotBlank();
        assertThat(accessToken).doesNotStartWith("Bearer ");

        mockMvc.perform(get("/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectWrongPasswordWithUnauthorizedJsonWithoutToken() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"owner@erp.test","password":"senha-errada"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.AUTHORIZATION))
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("E-mail ou senha invalidos."));
    }

    @Test
    void shouldAllowOnlyOwnerToManageManagerAccounts() throws Exception {
        Employee owner = employeeRepository.findByEmail(OWNER_EMAIL).orElseThrow();
        String ownerToken = login(OWNER_EMAIL);
        String managerRequest = """
                {
                    "name":"Gerente",
                    "cpf":"11111111111",
                    "email":"manager@erp.test",
                    "password":"%s",
                    "roleName":"MANAGER",
                    "status":true
                }
                """.formatted(TEST_PASSWORD);
        mockMvc.perform(post("/employees")
                        .header(HttpHeaders.AUTHORIZATION, ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(managerRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.owner").value(false));

        Employee manager = employeeRepository.findByEmail("manager@erp.test").orElseThrow();
        String managerToken = login(manager.getEmail());
        String ownerUpdate = employeeUpdate(owner, true);

        mockMvc.perform(post("/employees")
                        .header(HttpHeaders.AUTHORIZATION, managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(managerRequest))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/employees/{id}", owner.getId())
                        .header(HttpHeaders.AUTHORIZATION, managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ownerUpdate))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/employees/{id}", owner.getId())
                        .header(HttpHeaders.AUTHORIZATION, managerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/employees/{id}", owner.getId())
                        .header(HttpHeaders.AUTHORIZATION, ownerToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/employees/{id}", owner.getId())
                        .header(HttpHeaders.AUTHORIZATION, ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeUpdate(owner, false)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/employees/{id}", owner.getId())
                        .header(HttpHeaders.AUTHORIZATION, ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ownerUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value(true));
        ownerToken = login(OWNER_EMAIL);
        mockMvc.perform(put("/employees/{id}", manager.getId())
                        .header(HttpHeaders.AUTHORIZATION, ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeUpdate(manager, false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false))
                .andExpect(jsonPath("$.owner").value(false));
        mockMvc.perform(get("/employees").header(HttpHeaders.AUTHORIZATION, managerToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        mockMvc.perform(delete("/employees/{id}", manager.getId())
                        .header(HttpHeaders.AUTHORIZATION, ownerToken))
                .andExpect(status().isOk());
        assertThat(employeeRepository.findById(manager.getId())).isEmpty();
        assertThat(employeeRepository.findById(owner.getId())).get().satisfies(employee -> {
            assertThat(employee.isOwner()).isTrue();
            assertThat(employee.getStatus()).isTrue();
        });
    }

    @Test
    void rejectsLoginAndAssignmentForLegacyFinancialRole() throws Exception {
        Role legacy = roleRepository.save(new Role(null, "FINANCIAL", "Legacy", null));
        Employee employee = saveEmployee("legacy@erp.test", "22222222222", legacy, false);
        roleRepository.save(new Role(null, "STOCK", "Stock", null));
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(employee.getEmail(), TEST_PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));

        String managerToken = login(OWNER_EMAIL);
        String newEmployee = """
                {"name":"New","cpf":"33333333333","email":"new@erp.test",
                 "password":"%s","roleName":"FINANCIAL","status":true}
                """.formatted(TEST_PASSWORD);
        mockMvc.perform(post("/employees").header(HttpHeaders.AUTHORIZATION, managerToken)
                        .contentType(MediaType.APPLICATION_JSON).content(newEmployee))
                .andExpect(status().isNotFound());

        String roleUpdate = employeeUpdate(employee, true).replace("MANAGER", "FINANCIAL");
        mockMvc.perform(put("/employees/{id}", employee.getId()).header(HttpHeaders.AUTHORIZATION, managerToken)
                        .contentType(MediaType.APPLICATION_JSON).content(roleUpdate))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/employees/{id}", employee.getId()).header(HttpHeaders.AUTHORIZATION, managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleUpdate.replace("FINANCIAL", "STOCK")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleName").value("STOCK"));
        mockMvc.perform(get("/stock").header(HttpHeaders.AUTHORIZATION, login(employee.getEmail())))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsOldTokenAfterRoleChange() throws Exception {
        var role = roleRepository.save(new Role(null, "STOCK", "Stock", null));
        var employee = saveEmployee("stock@erp.test", "55555555555", role, false);
        var token = login(employee.getEmail());
        employee.setRole(roleRepository.save(new Role(null, "BUYER", "Buyer", null)));
        employeeRepository.saveAndFlush(employee);
        mockMvc.perform(get("/products").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/categories").header(HttpHeaders.AUTHORIZATION, login(employee.getEmail())))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void allowsAngularPreflight() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options("/products")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
    }

    private String login(String email) throws Exception {
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(response).get("access_token").asText();
    }

    private String employeeUpdate(Employee employee, boolean active) {
        return """
                {"name":"Updated name","cpf":"%s","email":"%s","roleName":"MANAGER","status":%s}
                """.formatted(employee.getCpf(), employee.getEmail(), active);
    }

    private Employee saveEmployee(String email, String cpf, Role role, boolean owner) {
        Employee employee = new Employee();
        employee.setName(email);
        employee.setCpf(cpf);
        employee.setEmail(email);
        employee.setPassword(passwordEncoder.encode(TEST_PASSWORD));
        employee.setRole(role);
        employee.setOwner(owner);
        return employeeRepository.save(employee);
    }
}
