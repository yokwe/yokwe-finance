package yokwe.finance.report.stats.array;

import java.util.Objects;

public interface DoubleArrayBiConsumer {
	void accept(double a, double b);
	
    default DoubleArrayBiConsumer andThen(DoubleArrayBiConsumer after) {
        Objects.requireNonNull(after);
        return (double a, double b) -> { accept(a, b); after.accept(a, b); };
    }
}
