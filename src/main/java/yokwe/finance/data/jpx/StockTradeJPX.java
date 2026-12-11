package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;

import yokwe.util.ToString;

class StockTradeJPX implements Comparable<StockTradeJPX> {
	public String     stockCode;

	public LocalDate  dateFirst;
	public LocalDate  dateLast;
	public int        days;

	public BigDecimal liquidity; // 0.00 - 1.00
	public int        tradeUnit;

	// below is average of last 10 days or less
	public long  volume;
	public long  units;
	public long  value;

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}

	@Override
	public int compareTo(StockTradeJPX that) {
		return this.stockCode.compareTo(that.stockCode);
	}
}
