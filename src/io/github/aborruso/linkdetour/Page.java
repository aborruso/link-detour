package io.github.aborruso.linkdetour;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Reads a page only as far as the code that a rule looks for. */
final class Page {
    private static final int MAX_CHARS = 5000000;
    private static final long MAX_MS = 8000;

    private Page() {}

    /** The link for the app, or null if the page has no code or does not come in time. */
    static String find(Rule rule, String url) {
        HttpURLConnection http = null;
        try {
            long end = System.currentTimeMillis() + MAX_MS;
            http = (HttpURLConnection) new URL(url).openConnection();
            http.setConnectTimeout(4000);
            http.setReadTimeout(4000);
            http.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) LinkDetour/1.6");
            http.setRequestProperty("Accept", "text/html");
            if (http.getResponseCode() != 200) return null;
            Reader in = new InputStreamReader(http.getInputStream(), "UTF-8");
            try {
                return search(rule, in, end);
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return null;
        } finally {
            if (http != null) http.disconnect();
        }
    }

    static String search(Rule rule, Reader in, long end) throws IOException {
        char[] buffer = new char[32768];
        StringBuilder tail = new StringBuilder();
        int total = 0, n;
        while ((n = in.read(buffer)) > 0) {
            tail.append(buffer, 0, n);
            String link = rule.fromPage(tail);
            if (link != null) return link;
            total += n;
            if (total > MAX_CHARS || System.currentTimeMillis() > end) return null;
            if (tail.length() > 200) tail.delete(0, tail.length() - 200); // a code cut in two is still found
        }
        return null;
    }
}
