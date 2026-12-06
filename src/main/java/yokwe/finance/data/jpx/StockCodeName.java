package yokwe.finance.data.jpx;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockInfoJP.Type;
import yokwe.util.ToString;

public final class StockCodeName implements Comparable<StockCodeName>{
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public String stockCode;
	public String isinCode;
	public Type   type;
	public String name;

	public StockCodeName(String stockCode, String isinCode, Type type, String name) {
		this.stockCode = stockCode;
		this.isinCode  = isinCode;
		this.type      = type;
		this.name      = name;
	}

	public boolean isPreferredStock() {
		return StockCodeJP.isPreferredStock(stockCode);
	}

	@Override
	public int compareTo(StockCodeName that) {
		return this.stockCode.compareTo(that.stockCode);
	}
	@Override
	public boolean equals(Object o) {
		if (o == null) {
			return false;
		}
		if (o instanceof StockCodeName) {
			StockCodeName that = (StockCodeName)o;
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
