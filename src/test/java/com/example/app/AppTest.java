package com.example.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class AppTest {

    @Test
    public void testGreetWithName() {
        assertEquals("Hello, Alice!", App.greet("Alice"));
    }

    @Test
    public void testGreetEmpty() {
        assertEquals("Hello, World!", App.greet(""));
    }

    @Test
    public void testGreetNull() {
        assertEquals("Hello, World!", App.greet(null));
    }
}
