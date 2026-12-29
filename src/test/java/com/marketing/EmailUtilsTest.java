package com.marketing;

import com.marketing.model.Contact;
import com.marketing.util.EmailUtils;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmailUtilsTest {

    @Test
    void personalizesPlaceholders() {
        Contact c = new Contact();
        c.setFirstName("Priya");
        c.setCompany("TCS");
        assertEquals("Hi Priya from TCS", EmailUtils.personalize("Hi {{firstName}} from {{company}}", c));
    }

    @Test
    void parsesQuotedCsvLine() {
        List<String> p = EmailUtils.parseCsvLine("a@b.com,\"Doe, John\",Acme");
        assertEquals(3, p.size());
        assertEquals("Doe, John", p.get(1));
    }
}
