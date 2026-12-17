package com.example.system_erp.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(RoutePolicyTest.StopBeforeController.class)
class RoutePolicyTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping routes;

    // Exercise the real filter chain without executing writes or requiring request fixtures.
    @TestConfiguration
    static class StopBeforeController implements WebMvcConfigurer {
        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(new HandlerInterceptor() {
                @Override
                public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                    response.setStatus(204);
                    return false;
                }
            });
        }
    }

    @TestFactory
    List<DynamicTest> mappedEndpoints() {
        var tests = new ArrayList<DynamicTest>();
        routes.getHandlerMethods().forEach((mapping, handler) -> {
            if (!handler.getBeanType().getPackageName().startsWith("com.example.system_erp.")) {
                return;
            }
            for (var pattern : mapping.getPatternValues()) {
                var path = pattern.replaceAll("\\{[^}]+}", "1");
                for (var method : mapping.getMethodsCondition().getMethods()) {
                    var allowed = roles(path, method.name());
                    for (var role : List.of("ANONYMOUS", "MANAGER", "SALESPERSON", "STOCK", "BUYER", "FINANCIAL")) {
                        tests.add(dynamicTest(role + " " + method + " " + pattern, () -> {
                            var call = request(HttpMethod.valueOf(method.name()), path);
                            boolean anonymous = role.equals("ANONYMOUS");
                            if (!anonymous) {
                                call.with(user("test").roles(role));
                            }
                            var result = mvc.perform(call);
                            if (allowed.contains(role) || path.equals("/auth/login")) {
                                result.andExpect(status().isNoContent());
                            } else if (anonymous) {
                                result.andExpect(status().isUnauthorized())
                                        .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
                            } else {
                                result.andExpect(status().isForbidden())
                                        .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
                            }
                        }));
                    }
                }
            }
        });
        assertThat(tests).hasSizeGreaterThanOrEqualTo(300);
        return tests;
    }

    private Set<String> roles(String path, String method) {
        var managers = Set.of("MANAGER");
        var stock = Set.of("MANAGER", "STOCK");
        var purchasing = Set.of("MANAGER", "STOCK", "BUYER");
        boolean read = method.equals("GET");
        return switch (path.split("/")[1]) {
            case "auth" -> Set.of();
            case "employees" -> managers;
            case "categories" -> read ? stock : managers;
            case "clients", "sales", "payment-methods" -> Set.of("MANAGER", "SALESPERSON");
            case "suppliers" -> purchasing;
            case "products" -> switch (method) {
                case "GET" -> Set.of("MANAGER", "STOCK", "BUYER", "SALESPERSON");
                case "POST" -> managers;
                default -> stock;
            };
            case "stock" -> read ? purchasing : stock;
            case "purchases" -> method.equals("DELETE") ? managers : purchasing;
            default -> throw new AssertionError("Review new route " + path);
        };
    }
}
