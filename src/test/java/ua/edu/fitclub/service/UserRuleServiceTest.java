package ua.edu.fitclub.service;

import org.junit.jupiter.api.Test;
import ua.edu.fitclub.domain.UserRule;
import ua.edu.fitclub.repository.UserRuleRepository;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserRuleServiceTest {
    private final UserRuleRepository repository = mock(UserRuleRepository.class);
    private final UserRuleService service = new UserRuleService(repository);

    @Test
    void evaluatesRulesAgainstReadOnlyFactMaps() {
        when(repository.findByName("discount")).thenReturn(Optional.of(
                new UserRule("discount", "order.total > 1000 and customer.vip ? 0.1 : 0")));
        Object result = service.evaluate("discount", Map.of(
                "order", Map.of("total", 1500), "customer", Map.of("vip", true)));
        assertEquals(0.1, result);
    }

    @Test
    void evaluatesDifferentStoredRules() {
        when(repository.findByName("eligible")).thenReturn(Optional.of(new UserRule("eligible", "order.total > 1000")));
        when(repository.findByName("vip-discount")).thenReturn(Optional.of(
                new UserRule("vip-discount", "customer.vip ? 0.1 : 0")));
        assertEquals(true, service.evaluate("eligible", Map.of("order", Map.of("total", 1200))));
        assertEquals(0, service.evaluate("vip-discount", Map.of("customer", Map.of("vip", false))));
    }

    @Test
    void rejectsMalformedExpressionBeforeSaving() {
        assertThrows(IllegalArgumentException.class, () -> service.create("bad", "order.total >"));
        verify(repository, never()).save(any());
    }

    @Test
    void evaluationContextDoesNotAllowTypeAccess() {
        when(repository.findByName("unsafe")).thenReturn(Optional.of(new UserRule("unsafe", "T(java.lang.Runtime)")));
        assertThrows(IllegalArgumentException.class, () -> service.evaluate("unsafe", Map.of()));
    }
}
