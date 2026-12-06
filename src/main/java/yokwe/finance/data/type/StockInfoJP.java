package yokwe.finance.data.type;

import yokwe.util.ToString;

public final class StockInfoJP implements Comparable<StockInfoJP> {
	public enum SimpleType {
		STOCK,
		ETF,
		ETN,
		REIT,
		INFRA,
		OTHER,
		NEW,
	}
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
	public String	  name;

	public StockInfoJP(
		String     stockCode,
		String     isinCode,
		int        tradeUnit,
		Type       type,
		String     sector,
		String     industry,
		String     name
		) {
		this.stockCode = stockCode;
		this.isinCode  = isinCode;
		this.tradeUnit = tradeUnit;
		this.type      = type;
		this.sector    = sector;
		this.industry  = industry;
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
