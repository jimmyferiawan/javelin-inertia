package io.github.jimmyferiawan.javelin.inertia.thymeleaf;

/**
 * Makes a JSON document safe to embed as a text node inside {@code <script>}.
 *
 * <p>Jackson already escapes quotes, but it leaves {@code <}, {@code >} and {@code &} alone. A prop
 * containing {@code </script>} would close the script element early and the rest of the value would
 * be parsed as markup. U+2028 and U+2029 are escaped because they are line terminators in
 * JavaScript sources.</p>
 */
final class InertiaPayload {

    private InertiaPayload() {
    }

    /**
     * @param json JSON produced by the response handler
     * @return the same JSON with every character that could end or break the script element escaped
     */
    static String escape(String json) {
        StringBuilder out = new StringBuilder(json.length() + 16);
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            switch (c) {
                case '<' -> out.append("\\u003C");
                case '>' -> out.append("\\u003E");
                case '&' -> out.append("\\u0026");
                case '\u2028' -> out.append("\\u2028");
                case '\u2029' -> out.append("\\u2029");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
