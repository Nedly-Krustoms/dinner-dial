package app.dinnerdial;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Downloads a recipe page and pulls out its ld+json blocks, where recipe sites keep a machine-readable copy. */
final class RecipePage {
    private static final int MAX = 5_000_000;

    private RecipePage() { }

    static String get(String url, String agent) throws IOException {
        URL u = new URL(url);
        if (!"https".equals(u.getProtocol())) throw new IOException("not https");
        HttpURLConnection c = (HttpURLConnection) u.openConnection();
        try {
            c.setConnectTimeout(12000);
            c.setReadTimeout(15000);
            c.setRequestProperty("User-Agent", agent);
            c.setRequestProperty("Accept", "text/html");
            if (c.getResponseCode() != 200) throw new IOException("http " + c.getResponseCode());
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] b = new byte[16384];
                for (int n; (n = in.read(b)) > 0 && out.size() < MAX; ) out.write(b, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            c.disconnect();
        }
    }

    static List<String> blocks(String html) {
        List<String> found = new ArrayList<>();
        String low = html.toLowerCase(Locale.ROOT);
        if (low.length() != html.length()) low = html; // a few letters change length in lower case
        for (int at = low.indexOf("<script"); at >= 0; at = low.indexOf("<script", at + 7)) {
            int open = low.indexOf('>', at);
            if (open < 0) break;
            if (!low.substring(at, open).contains("ld+json")) continue;
            int end = low.indexOf("</script", open);
            if (end < 0) break;
            found.add(html.substring(open + 1, end));
            at = end;
        }
        return found;
    }
}
