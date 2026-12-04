package yokwe.finance.stock.jp;

import java.math.BigDecimal;

import yokwe.util.ToString;

public class FundFactor implements Comparable<FundFactor> {
	public String     stockCode;
	public String     isinCode;
	public BigDecimal factor;

	public FundFactor(String stockCode, String isinCode, BigDecimal factor) {
		this.stockCode = stockCode;
		this.isinCode  = isinCode;
		this.factor    = factor;
	}

	@Override
	public int compareTo(FundFactor that) {
		return this.stockCode.compareTo(that.stockCode);
	}

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
