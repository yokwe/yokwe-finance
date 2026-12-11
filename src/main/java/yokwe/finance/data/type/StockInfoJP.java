package yokwe.finance.data.type;

import java.math.BigDecimal;
import java.time.LocalDate;

import yokwe.util.ToString;

public final class StockInfoJP implements Comparable<StockInfoJP> {
	public enum Type {
		STOCK,
		ETF,
		ETN,
		REIT,
		INFRA,
		CERTIFICATE;

		public boolean isStock() {
			return this == STOCK;
		}
		public boolean isETF() {
			return this == ETF;
		}
		public boolean isETN() {
			return this == ETN;
		}
		public boolean isREIT() {
			return this == REIT;
		}
		public boolean isInfra() {
			return this == INFRA;
		}
	}

	public String	  stockCode;
	public String	  isinCode;
	public int		  tradeUnit;
	public Type		  type;
	public String	  sector;
	public String	  industry;

	public LocalDate  date;
	public long       volume;
	public long       issued;
	public BigDecimal previous;

	public BigDecimal liquidity;

	public String	  name;

	public StockInfoJP(
		String     stockCode,
		String     isinCode,
		int        tradeUnit,
		Type       type,
		String     sector,
		String     industry,
		LocalDate  date,
		long       volume,
		long       issued,
		BigDecimal previous,
		BigDecimal liquidity,
		String     name
		) {
		this.stockCode = stockCode;
		this.isinCode  = isinCode;
		this.tradeUnit = tradeUnit;
		this.type      = type;
		this.sector    = sector;
		this.industry  = industry;
		this.date      = date;
		this.volume    = volume;
		this.issued    = issued;
		this.previous  = previous;
		this.liquidity = liquidity;
		this.name      = name;
	}

	@Override
	public int compareTo(StockInfoJP that) {
		return this.stockCode.compareTo(that.stockCode);
	}
	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
