package io.github.aborruso.linkdetour;

public class RuleTest {
    static void eq(String in, String out) {
        Rule r = Rule.of(in);
        String got = r == null ? null : r.apply(in);
        if (out == null ? got != null : !out.equals(got)) throw new AssertionError(in + " -> " + got);
    }
    public static void main(String[] a) throws Exception {
        String t = "https://www.netflix.com/title/81392163";
        eq("https://www.netflix.com/watch/81392163?source=35", t);
        eq("http://netflix.com/watch/81392163", t);
        eq("https://www.netflix.com/it-en/watch/81392163#x", t);
        eq(t, t);
        eq("https://www.netflix.com/browse", "https://www.netflix.com/browse");
        eq("https://netflix.com", "https://netflix.com");
        eq("https://netflix.com.evil.com/watch/1", null);
        String d = "https://www.primevideo.com/-/it/detail/0MONG4YRJDK54UB3LA01OHV79J";
        eq(d, d);
        eq("http://primevideo.com/-/it/detail/The-Boys/0KK?ref_=x#y", "https://www.primevideo.com/-/it/detail/The-Boys/0KK");
        Rule prime = Rule.of(d);
        if (prime.matches("https://www.primevideo.com/-/it/storefront")) throw new AssertionError("storefront");
        String gti = "amzn1.dv.gti.05a4b489-b151-49b2-8ce1-a6d109e02bf9", app = "https://app.primevideo.com/detail?gti=" + gti;
        eq("https://app.primevideo.com/watch?gti=" + gti + "&autoplay=1", app);
        eq("https://app.primevideo.com/detail?autoplay=1&gti=" + gti + "&ref_=x", app);
        eq("https://watch.amazon.com/watch?gti=" + gti, app);
        eq("https://watch.amazon.com/watch?xgti=" + gti, "https://watch.amazon.com/watch?xgti=" + gti);
        eq("https://www.amazon.com/dp/B01", null);
        String actor = "<a href=\"/name?gti=amzn1.dv.gti.ae1a9a24-4516-4c16-8659-a177a010efe7\">";
        String link = "<a href=\"/-/it/signup?force_return_url=1&amp;cGTI=" + gti + "&amp;return_url=x\">";
        if (!app.equals(prime.fromPage(actor + link))) throw new AssertionError("gti");
        if (prime.fromPage(actor) != null) throw new AssertionError("actor");
        for (int i = 32640; i < 32800; i++) { // the code across two reads
            String page = new String(new char[i]).replace('\0', 'x') + link + new String(new char[40000]);
            if (!app.equals(Page.search(prime, new java.io.StringReader(page), Long.MAX_VALUE))) throw new AssertionError("cut " + i);
        }
        eq("https://evil.com/?u=https://www.netflix.com/watch/1", null);
        for (Rule r : Rule.ALL) { // every example must be detoured by its own rule
            for (String x : r.examples) if (Rule.of(x) != r || !r.matches(x)) throw new AssertionError(r.name);
        }
        System.out.println("test ok");
    }
}
