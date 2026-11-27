package yokwe.finance.report.etf;

import java.math.BigDecimal;
import java.time.LocalDate;

import yokwe.util.ToString;


public class ReportForm implements Comparable<ReportForm> {
	// static values
	public String     stockCode;
	public String     isinCode;
	public String     fundCode;
	public String     name;
	public String     management;

	public LocalDate  inception;
	public String     age; // yy.mm

	public String     index;

	public String     area;
	public String     asset;
	public String     foreignTax;

	public BigDecimal expenseRatio;
	public String     settlementDate;

	// daily values
	public BigDecimal minInvest; // price * tradeUnits
	public BigDecimal nav;
	public BigDecimal liquidity;
	public String     mm;
	public boolean    inav;

	// dividend
	public int        divc;
	public int        divList;
	public BigDecimal divYield;     // unit is percent
	public BigDecimal divYieldLast; // unit is percent

	// yield
	public BigDecimal yield1m;  // 1m    4w
	public BigDecimal yield3m;  // 3m   13w
	public BigDecimal yield6m;  // 6m   26w
	public BigDecimal yield1y;  // 1y   52w
	public BigDecimal yield3y;  // 3y  156w
	public BigDecimal yield5y;  // 5y  260w

	// rate of return = yield + dividend with no re-investment
	public BigDecimal ror1m;  // 1m    4w
	public BigDecimal ror3m;  // 3m   13w
	public BigDecimal ror6m;  // 6m   26w
	public BigDecimal ror1y;  // 1y   52w
	public BigDecimal ror3y;  // 3y  156w
	public BigDecimal ror5y;  // 5y  260w

	// yield of nav
	public BigDecimal nav1m;  // 1m    4w
	public BigDecimal nav3m;  // 3m   13w
	public BigDecimal nav6m;  // 6m   26w
	public BigDecimal nav1y;  // 1y   52w
	public BigDecimal nav3y;  // 3y  156w
	public BigDecimal nav5y;  // 5y  260w


	// static values
	public BigDecimal rsi14;
	public BigDecimal rsi7 ;
	public BigDecimal hv ;
	public BigDecimal sd ;


	@Override
	public int compareTo(ReportForm that) {
		return this.stockCode.compareTo(that.stockCode);
	}

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
