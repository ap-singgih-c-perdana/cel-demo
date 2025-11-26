package org.example.celdemo.service;

import dev.cel.common.CelValidationException;
import dev.cel.compiler.CelCompiler;
import dev.cel.runtime.CelEvaluationException;
import dev.cel.runtime.CelRuntime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleEngineService {

    private final CelCompiler celCompiler;
    private final CelRuntime celRuntime;
    private final Map<String, CachedProgram> CACHE = new ConcurrentHashMap<>();
    private static final Long TTL_IN_MS = 10 * 60 * 1000L;

    public boolean evalBoolean(String expr, Map<String, Object> payload) {
        Object result = this.eval(expr, payload);
        return result instanceof Boolean ? (Boolean) result : false;
    }

    public Object eval(String expr, Map<String, Object> payload) {
        try {
            this.ensureRootVars(payload);
            CelRuntime.Program prog = this.compile(expr);
            Map<String, Object> normalized = (Map<String, Object>) normalize(payload);
            return prog.eval(normalized);
        } catch (IllegalArgumentException compileError) {
            throw compileError;
        } catch (Exception e) {
            return false;
        }
    }

    private void ensureRootVars(Map<String, Object> payload) {
        payload.putIfAbsent("order", Map.of());
        payload.putIfAbsent("event", Map.of());
        payload.putIfAbsent("customer", Map.of());
        payload.putIfAbsent("additionalInfo", Map.of());
    }

    private CelRuntime.Program compile(String expr) throws CelValidationException, CelEvaluationException {
        CachedProgram cached = CACHE.get(expr);
        long now = Instant.now().toEpochMilli();

        if (cached != null && now - cached.createdAt <= TTL_IN_MS) {
            return cached.program;
        }

        var result = celCompiler.compile(expr);

        if (result.hasError()) {
            throw new IllegalArgumentException("CEL compile error: " + result.getErrors());
        }

        CelRuntime.Program program = celRuntime.createProgram(result.getAst());
        CACHE.put(expr, new CachedProgram(program, now));

        log.info("[CEL] Compiled expr: {}", expr);
        return program;
    }


    // Normalize numbers in JSON
    private Object normalize(Object value) {
        if (value instanceof Integer i) {
            return Long.valueOf(i);
        }

        if (value instanceof Map<?, ?> m) {
            return m.entrySet().stream()
                    .collect(Collectors.toMap(e -> String.valueOf(e.getKey()),
                            e -> normalize(e.getValue()))
            );
        }

        if (value instanceof Iterable<?> it) {
            return StreamSupport.stream(it.spliterator(), false)
                    .map(this::normalize)
                    .toList();
        }
        return value;
    }

    public void clearCache() {
        CACHE.clear();
    }

    private record CachedProgram(CelRuntime.Program program, long createdAt) {}
}
