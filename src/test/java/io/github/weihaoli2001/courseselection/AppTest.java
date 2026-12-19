package io.github.weihaoli2001.courseselection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class AppTest {
    
    @Test
    void addReturnsSumOfTwoNumbers() {
        App app = new App();

        int result = app.add(2,3);

        assertEquals(6, result);
    }
}
