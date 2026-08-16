package com.pushpendra.expensemanager.infrastructure.config;

import java.io.IOException; import java.io.InputStream; import java.util.Objects; import java.util.Properties; import java.util.regex.Matcher; import java.util.regex.Pattern;

public final class AppConfiguration {
    private final Properties properties = new Properties();
    public AppConfiguration() { try (InputStream input = AppConfiguration.class.getClassLoader().getResourceAsStream("application.properties")) { properties.load(Objects.requireNonNull(input, "application.properties is missing")); } catch (IOException exception) { throw new IllegalStateException("Unable to load application configuration", exception); } }
    public String required(String key) { String value = value(key); if (value.isBlank()) throw new IllegalStateException("Missing required configuration: " + key); return value; }
    public String value(String key) { return resolve(Objects.requireNonNull(properties.getProperty(key), "Unknown configuration: " + key)); }
    public int integer(String key) { return Integer.parseInt(value(key)); }
    private String resolve(String text) {
        Pattern pattern = Pattern.compile("\\$\\{([^}:]+)(?::([^}]*))?}");
        String current = text;
        for (int pass = 0; pass < 5; pass++) {
            Matcher matcher = pattern.matcher(current);
            StringBuffer result = new StringBuffer();
            boolean found = false;
            while (matcher.find()) {
                found = true;
                String key = matcher.group(1);
                String fallback = matcher.group(2) == null ? "" : matcher.group(2);
                String replacement;
                String env = System.getenv(key);
                if (env != null) replacement = env;
                else if (properties.containsKey(key) && !key.equals(text)) replacement = resolve(properties.getProperty(key));
                else replacement = fallback;
                matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
            }
            matcher.appendTail(result);
            String next = result.toString();
            if (!found || next.equals(current)) return next;
            current = next;
        }
        return current;
    }
}
