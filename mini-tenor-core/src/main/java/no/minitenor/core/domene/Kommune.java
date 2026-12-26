package no.minitenor.core.domene;

public record Kommune(String kode, String navn) {

    public static final Kommune OSLO = new Kommune("0301", "Oslo");
    public static final Kommune BERGEN = new Kommune("4601", "Bergen");
    public static final Kommune TRONDHEIM = new Kommune("5001", "Trondheim");
    public static final Kommune STAVANGER = new Kommune("1103", "Stavanger");
    public static final Kommune TROMSOE = new Kommune("5501", "Tromsoe");
    public static final Kommune BAERUM = new Kommune("3201", "Baerum");
    public static final Kommune AALESUND = new Kommune("1508", "Aalesund");
    public static final Kommune KRISTIANSAND = new Kommune("4204", "Kristiansand");
}
