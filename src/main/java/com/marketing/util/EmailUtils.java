package com.marketing.util;

import com.marketing.model.Contact;

import java.util.ArrayList;
import java.util.List;

/** Small helpers for emails and CSV text. */
public final class EmailUtils {

    private EmailUtils() {
    }

    private static String nv(String s) {
        return s == null ? "" : s;
    }

    /** Replaces {{firstName}}, {{lastName}}, {{company}}, {{email}} with the contact's data. */
    public static String personalize(String text, Contact c) {
        if (text == null) {
            return "";
        }
        return text.replace("{{firstName}}", nv(c.getFirstName()))
                .replace("{{lastName}}", nv(c.getLastName()))
                .replace("{{company}}", nv(c.getCompany()))
                .replace("{{email}}", nv(c.getEmail()));
    }

    /** Wraps the body with a click link, unsubscribe link and an invisible open-tracking pixel. */
    public static String buildHtml(String body, Contact c, String baseUrl, Long campaignId, String variant) {
        String open = baseUrl + "/track/open/" + campaignId + "/" + c.getId() + "?v=" + variant;
        String click = baseUrl + "/track/click/" + campaignId + "/" + c.getId() + "?v=" + variant;
        String unsub = baseUrl + "/unsubscribe/" + c.getId();
        return "<div style=\"font-family:Arial,sans-serif;max-width:600px\">"
                + personalize(body, c)
                + "<p><a href=\"" + click + "\" style=\"background:#0f766e;color:#fff;padding:10px 18px;"
                + "border-radius:6px;text-decoration:none\">Read more</a></p>"
                + "<p style=\"font-size:11px;color:#888\">Do not want these emails? "
                + "<a href=\"" + unsub + "\">Unsubscribe</a></p>"
                + "<img src=\"" + open + "\" width=\"1\" height=\"1\" alt=\"\"></div>";
    }

    /** Splits one CSV line, supports "quoted, values". */
    public static List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                out.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString().trim());
        return out;
    }

    /** Makes a value safe for a CSV cell. */
    public static String csv(String v) {
        if (v == null) {
            return "";
        }
        String s = v.replace("\"", "\"\"");
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s + "\"";
        }
        return s;
    }
}
