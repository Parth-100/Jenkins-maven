package com.ltfs;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppTest {
    @Test
    public void testgetMessage() {
        assertEquals("LTFS Jenkins Pipeline - Build Successful!", 
                     App.getMessage());
    }
}
