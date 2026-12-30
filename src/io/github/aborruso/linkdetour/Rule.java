package io.github.aborruso.linkdetour;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A detour: links of a site, rewritten and opened in an app.
 * To add one: an entry in ALL, plus its host and its package in AndroidManifest.xml.
 */
final class Rule {
    static final Rule[] ALL = {
        // "Watch" links start the video at once: open the title page instead.
        new Rule("Netflix", "com.netflix.mediaclient",
                "(?:www\\.)?netflix\\.com",
                "^https?://(?:www\\.)?netflix\\.com/(?:[a-z-]+/)?watch/(\\d+)(?:[/?#].*)?$",
                "https://www.netflix.com/title/$1",
                null,
                "https://www.netflix.com/watch/81392163?source=35"),
        // Links for the app, with the code (GTI) inside: those of the icon in Google Search start the video.
        new Rule("Prime Video", "com.amazon.avod.thirdpartyclient",
                "(?:app\\.primevideo\\.com|watch\\.amazon\\.com)",
                "^https?://[^/?#]+/[^?#]*\\?(?:[^#]*&)?gti=(amzn1\\.dv\\.gti\\.[0-9a-f-]{36})(?:[&#].*)?$",
                "https://app.primevideo.com/detail?gti=$1",
                null,
                "https://app.primevideo.com/watch?gti=amzn1.dv.gti.05a4b489-b151-49b2-8ce1-a6d109e02bf9&autoplay=1",
                "https://watch.amazon.com/watch?gti=amzn1.dv.gti.05a4b489-b151-49b2-8ce1-a6d109e02bf9"),
        // The app does not take the links of its own site, and it wants another code (GTI), written in
        // the page. There are other GTIs too (the actors): only the one of the sign-up link is the title.
        new Rule("Prime Video (web)", "com.amazon.avod.thirdpartyclient",
                "(?:www\\.)?primevideo\\.com",
                "^https?://(?:www\\.)?primevideo\\.com(/(?:[^?#]+/)?detail/[^?#]+)(?:[?#].*)?$",
                "https://www.primevideo.com$1",
                new String[] {"cGTI=(amzn1\\.dv\\.gti\\.[0-9a-f-]{36})", "https://app.primevideo.com/detail?gti="},
                "https://www.primevideo.com/-/it/detail/0MONG4YRJDK54UB3LA01OHV79J"),
    };

    final String name;
    final String app;
    /** One link for each host in the manifest. The first one is for the test button. */
    final String[] examples;
    private final Pattern site;
    private final Pattern from;
    private final String to;
    /** Null if the link can be rewritten without reading the page. */
    private final Pattern code;
    private final String codeTo;

    private Rule(String name, String app, String host, String from, String to, String[] page, String... examples) {
        this.name = name;
        this.app = app;
        this.site = Pattern.compile("^https?://" + host + "(?:[/?#].*)?$", Pattern.CASE_INSENSITIVE);
        this.from = Pattern.compile(from, Pattern.CASE_INSENSITIVE);
        this.to = to;
        this.code = page == null ? null : Pattern.compile(page[0]);
        this.codeTo = page == null ? null : page[1];
        this.examples = examples;
    }

    /** The rule for the site of this link, or null. */
    static Rule of(String url) {
        for (Rule rule : ALL) if (rule.site.matcher(url).matches()) return rule;
        return null;
    }

    /** The link to open: rewritten if it matches, unchanged otherwise. */
    String apply(String url) {
        Matcher m = from.matcher(url);
        return m.matches() ? m.replaceFirst(to) : url;
    }

    /** True if the app opens only links with a code to read in the page. */
    boolean readsPage() {
        return code != null;
    }

    /** True if this link is one of those to rewrite. */
    boolean matches(String url) {
        return from.matcher(url).matches();
    }

    /** The link for the app, from the text of the page. Null if the code is not there. */
    String fromPage(CharSequence html) {
        Matcher m = code.matcher(html);
        return m.find() ? codeTo + m.group(1) : null;
    }
}
