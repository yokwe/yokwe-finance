package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockInfoJP.Type;
import yokwe.util.ToString;

public final class StockInfoJPX implements Comparable<StockInfoJPX>{
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public String     stockCode;
	public String     isinCode;
	public Type       type;
	public int        tradeUnit;

	public LocalDate  date;
	public long       volume;
	public long       issued;
	public BigDecimal previous;

	public BigDecimal liquidiy;

	public String     name;

	public StockInfoJPX(String stockCode, String isinCode, Type type, int tradeUnit,
			LocalDate date, long volume, long issued, BigDecimal previous,
			BigDecimal liquidity,
			String name) {
		this.stockCode = stockCode;
		this.isinCode  = isinCode;
		this.type      = type;
		this.tradeUnit = tradeUnit;

		this.date      = date;
		this.volume    = volume;
		this.issued    = issued;
		this.previous  = previous;

		this.liquidiy  = liquidity;

		this.name      = name;
	}

	public boolean isPreferredStock() {
		return StockCodeJP.isPreferredStock(stockCode);
	}

	@Override
	public int compareTo(StockInfoJPX that) {
		return this.stockCode.compareTo(that.stockCode);
	}
	@Override
	public boolean equals(Object o) {
		if (o == null) {
			return false;
		}
		if (o instanceof StockInfoJPX) {
			StockInfoJPX that = (StockInfoJPX)o;
			return this.stockCode.equals(that.stockCode) && this.isinCode.equals(that.isinCode) && this.type == that.type && this.name.equals(that.name);
		} else {
			return false;
		}
	}
	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
