package yokwe.finance.data.type;

import static yokwe.util.BigDecimalUtil.normalize;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StockPriceIntra implements Comparable<StockPriceIntra> {
	public LocalDateTime date;
	public BigDecimal    open;
	public BigDecimal    high;
	public BigDecimal    low;
	public BigDecimal    close;
	public long          volume;

	public StockPriceIntra(LocalDateTime date, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close, long volume) {
		this.date   = date;
		this.open   = normalize(open);
		this.high   = normalize(high);
		this.low    = normalize(low);
		this.close  = normalize(close);
		this.volume = volume;
	}
	public StockPriceIntra() {}

	public boolean isEmpty() {
		return
			open.compareTo(BigDecimal.ZERO) == 0 &&
			high.compareTo(BigDecimal.ZERO) == 0 &&
			low.compareTo(BigDecimal.ZERO) == 0 &&
			close.compareTo(BigDecimal.ZERO) == 0 &&
			volume == 0;
	}

	public LocalDateTime getKey() {
		return date;
	}

	@Override
	public String toString() {
		return String.format("{%s %s %s %s %s %d}",
			date.toString(), open.toPlainString(), high.toPlainString(), low.toPlainString(), close.toPlainString(), volume);
	}
	@Override
	public int compareTo(StockPriceIntra that) {
		return this.date.compareTo(that.date);
	}
	@Override
	public boolean equals(Object o) {
		if (o instanceof StockPriceIntra) {
			StockPriceIntra that = (StockPriceIntra)o;
			return
				this.date.equals(that.date) &&
				this.open.equals(that.open) &&
				this.high.equals(that.high) &&
				this.low.equals(that.low) &&
				this.close.equals(that.close) &&
				this.volume == that.volume;
		} else {
			return false;
		}
	}
}
