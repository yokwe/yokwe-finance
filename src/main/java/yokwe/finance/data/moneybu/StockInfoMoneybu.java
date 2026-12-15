package yokwe.finance.data.moneybu;

import java.math.BigDecimal;
import java.time.LocalDate;

import yokwe.util.ToString;


public class StockInfoMoneybu implements Comparable<StockInfoMoneybu> {
	public static final LocalDate  UNKNOWN_DIV_DATE  = LocalDate.of(2099, 1, 1);
	public static final BigDecimal UNKNOWN_DIV_VALUE = BigDecimal.ONE.negate();
	public static final BigDecimal UNKNOWN_DIV_YIELD = BigDecimal.TWO.negate();

	public String     stockCode;
	public LocalDate  inceptionDate;
	public BigDecimal expenseRatio;

	public BigDecimal divYield;

	public String     category;
	public boolean    inav;

	public String     index;
	public String     management;

	public String     name;


	@Override
	public int compareTo(StockInfoMoneybu that) {
		return this.stockCode.compareTo(that.stockCode);
	}

	@Override
	public String toString() {
	    return ToString.withFieldName(this);
	}

	public boolean hasDivYield() {
		return divYield.compareTo(UNKNOWN_DIV_YIELD) != 0;
	}
}
