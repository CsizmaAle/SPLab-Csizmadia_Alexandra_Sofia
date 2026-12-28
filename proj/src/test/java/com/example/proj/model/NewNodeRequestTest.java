package com.example.proj.model;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

import static com.example.proj.model.NodeType.NOTE;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@Tag("unit")
class NewNodeRequestTest {
    @Test void acceptsLongestValues() {
        assertThatCode(() -> new NewNodeRequest(NOTE, "n".repeat(255), "t".repeat(20_000), "u".repeat(255), null)).doesNotThrowAnyException();
    }

    @Test void stripsName() { assertThat(new NewNodeRequest(NOTE, "  nota ", null, null, null).name()).isEqualTo("nota"); }

    static Stream<Arguments> invalid() {
        String required = "type si name sunt obligatorii", tooLong = "text prea lung", badChar = "caracter invalid";
        return Stream.of(
            arguments(null, "n", null, null, required),
            arguments(NOTE, null, null, null, required),
            arguments(NOTE, " ", null, null, required),
            arguments(NOTE, "n".repeat(256), null, null, tooLong),
            arguments(NOTE, "n", "t".repeat(20_001), null, tooLong),
            arguments(NOTE, "n", null, "u".repeat(256), tooLong),
            arguments(NOTE, "a\0b", null, null, badChar),
            arguments(NOTE, "n", "a\0b", null, badChar),
            arguments(NOTE, "n", null, "a\0b", badChar));
    }

    @ParameterizedTest(name = "[{index}] {4}") @MethodSource("invalid")
    void rejectsInvalid(NodeType type, String name, String text, String url, String message) {
        assertThatIllegalArgumentException().isThrownBy(() -> new NewNodeRequest(type, name, text, url, null)).withMessage(message);
    }
}
