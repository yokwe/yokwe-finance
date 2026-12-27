package yokwe.finance.data.type;

import static yokwe.util.BigDecimalUtil.normalize;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StockPrice implements Comparable<StockPrice> {
	public LocalDate  date;
	public BigDecimal price;
	public long       volume;

	public StockPrice(LocalDate date, BigDecimal price, long volume) {
		this.date   = date;
		this.price  = normalize(price);
		this.volume = volume;
	}
	public StockPrice() {}

	public boolean isEmpt() {
		return
			price.compareTo(BigDecimal.ZERO) == 0 &&
			volume == 0;
	}

	public LocalDate getKey() {
		return date;
	}

	@Override
	public String toString() {
		return String.format("{%s %s %d}",
			date.toString(), price.toPlainString(), volume);
	}
	@Override
	public int compareTo(StockPrice that) {
		return this.date.compareTo(that.date);
	}
	@Override
	public boolean equals(Object o) {
		if (o instanceof StockPrice) {
			StockPrice that = (StockPrice)o;
			return
				this.date.equals(that.date) &&
				this.price.compareTo(that.price) == 0 &&
				this.volume == that.volume;
		} else {
			return false;
		}
	}
}
