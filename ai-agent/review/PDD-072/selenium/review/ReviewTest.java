package com.liftsafe.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.openqa.selenium.*;
import static org.mockito.Mockito.*;
class ReviewTest {
    @Test void seleniumBoundary() throws Exception {
        WebDriver driver = mock(WebDriver.class);
        WebElement field = mock(WebElement.class);
        when(driver.findElement(By.cssSelector("input[type=file]"))).thenReturn(field);
        when(field.getDomAttribute("accept")).thenReturn(System.getProperty("fixture.accept"));
        verifyUpload(driver);
    }

    static void verifyUpload(WebDriver driver) {
        var input = driver.findElement(By.cssSelector("input[type=file]"));
        assertEquals(".jpg,.jpeg,.png,.pdf", input.getDomAttribute("accept"));
    }
}
