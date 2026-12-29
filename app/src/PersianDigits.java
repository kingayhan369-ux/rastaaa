package ir.purity.app;

public class PersianDigits {

    private static final char[] FA = {'۰','۱','۲','۳','۴','۵','۶','۷','۸','۹'};

    public static String toFa(long n) {
        return toFa(String.valueOf(n));
    }

    public static String toFa(int n) {
        return toFa(String.valueOf(n));
    }

    public static String toFa(String ascii) {
        if (ascii == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ascii.length(); i++) {
            char c = ascii.charAt(i);
            if (c >= '0' && c <= '9') sb.append(FA[c - '0']);
            else sb.append(c);
        }
        return sb.toString();
    }

    public static String withCommas(long n) {
        String s = String.valueOf(n);
        StringBuilder sb = new StringBuilder();
        int len = s.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) sb.append(',');
            sb.append(s.charAt(i));
        }
        return toFa(sb.toString());
    }
}