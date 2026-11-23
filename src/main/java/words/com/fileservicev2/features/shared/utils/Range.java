package words.com.fileservicev2.features.shared.utils;

import org.springframework.lang.Nullable;

public record Range<T>(
        @Nullable T from,
        @Nullable T to
) {

    @Nullable
    public static <T> T from(@Nullable Range<T> range) {
        return range == null ? null : range.from;
    }

    public static boolean hasFrom(@Nullable Range<?> range) {
        return range != null && range.from != null;
    }

    public static <T> Range<T> ofFrom(T from) {
        return new Range<>(from, null);
    }

    @Nullable
    public static <T> T to(@Nullable Range<T> range) {
        return range == null ? null : range.to;
    }

    public static boolean hasTo(@Nullable Range<?> range) {
        return range != null && range.to != null;
    }

    public static <T> Range<T> ofTo(T to) {
        return new Range<>(null, to);
    }
}
