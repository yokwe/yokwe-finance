package yokwe.finance.report.etf;

import java.math.BigDecimal;
import java.time.LocalDate;

import yokwe.util.ToString;

import yokwe.util.libreoffice.Sheet;
import yokwe.util.libreoffice.SpreadSheet;

@Sheet.SheetName("etf")
@Sheet.HeaderRow(0)
@Sheet.DataRow(1)
public class ReportForm extends Sheet implements Comparable<ReportForm> {
	// static values
	@ColumnName("証券")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     stockCode;
	@ColumnName("ISIN")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     isinCode;
	@ColumnName("ファンド")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     fundCode;
	@ColumnName("名前")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     name;
	@ColumnName("管理会社")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     management;

	@ColumnName("設定日")
	@NumberFormat(SpreadSheet.FORMAT_DATE)
	public LocalDate  inception;

	@ColumnName("期間")
	@NumberFormat(SpreadSheet.FORMAT_NUMBER2)
	public BigDecimal age; // yy.mm

	@ColumnName("インデックス")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     index;

	@ColumnName("地域")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     area;
	@ColumnName("対象")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     asset;
	@ColumnName("外国税")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     foreignTax;

	@ColumnName("経費率")
	@NumberFormat(SpreadSheet.FORMAT_PERCENT4)
	public BigDecimal expenseRatio;

	@ColumnName("決算日")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     settlementDate;

	// daily values
	@ColumnName("最小金額")
	@NumberFormat(SpreadSheet.FORMAT_JPY)
	public BigDecimal minInvest; // price * tradeUnits

	@ColumnName("純資産")
	@NumberFormat(SpreadSheet.FORMAT_JPYM)
	public BigDecimal nav;

	@ColumnName("流動性")
	@NumberFormat(SpreadSheet.FORMAT_PERCENT0)
	public BigDecimal liquidity;

	@ColumnName("MM")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String     mm;

	@ColumnName("INAV")
	@NumberFormat(SpreadSheet.FORMAT_STRING)
	public String    inav;

	// dividend
	@ColumnName("配当回数")
	@NumberFormat(SpreadSheet.FORMAT_NUMBER0)
	public int        divc;
	@ColumnName("配当数")
	@NumberFormat(SpreadSheet.FORMAT_NUMBER0)
	public int        divList;
	@ColumnName("配当率")
	@NumberFormat(SpreadSheet.FORMAT_PERCENT1)
	public BigDecimal divYield;     // unit is percent
	@ColumnName("最終配当率")
	@NumberFormat(SpreadSheet.FORMAT_PERCENT1)
	public BigDecimal divYieldLast; // unit is percent

//	// yield
//	public BigDecimal yield1m;  // 1m    4w
//	public BigDecimal yield3m;  // 3m   13w
//	public BigDecimal yield6m;  // 6m   26w
//	public BigDecimal yield1y;  // 1y   52w
//	public BigDecimal yield3y;  // 3y  156w
//	public BigDecimal yield5y;  // 5y  260w
//
//	// rate of return = yield + dividend with no re-investment
//	public BigDecimal ror1m;  // 1m    4w
//	public BigDecimal ror3m;  // 3m   13w
//	public BigDecimal ror6m;  // 6m   26w
//	public BigDecimal ror1y;  // 1y   52w
//	public BigDecimal ror3y;  // 3y  156w
//	public BigDecimal ror5y;  // 5y  260w
//
//	// yield of nav
//	public BigDecimal nav1m;  // 1m    4w
//	public BigDecimal nav3m;  // 3m   13w
//	public BigDecimal nav6m;  // 6m   26w
//	public BigDecimal nav1y;  // 1y   52w
//	public BigDecimal nav3y;  // 3y  156w
//	public BigDecimal nav5y;  // 5y  260w
//
//
//	// static values
//	public BigDecimal rsi14;
//	public BigDecimal rsi7 ;
//	public BigDecimal hv ;
//	public BigDecimal sd ;


	@Override
	public int compareTo(ReportForm that) {
		return this.stockCode.compareTo(that.stockCode);
	}

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
