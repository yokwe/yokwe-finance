package yokwe.finance.data.provider.jpx;

import yokwe.util.ToString;
import yokwe.util.libreoffice.Sheet;

@Sheet.SheetName("ST-2 銘柄一覧")
@Sheet.HeaderRow(1)
@Sheet.DataRow(2)
@Sheet.KeyColumn(3) // stockCode
public class MarketMaker extends Sheet implements Comparable<MarketMaker> {
	public enum Type {
		A, // market maker must offer more then 30,000,000 and spread less than 20 bps
		B, // market maker must offer more then 10,000,000 and spread less than 50 bps
		C, // market maker must offer more then  5,000,000 and spread less than 50 bps
		D  // market maker must offer more then  5,000,000 and spread less than 80 bps
	}


	@Sheet.ColumnName("コード")
	public String stockCode;

	@Sheet.ColumnName("大分類")
	public String category;
	@Sheet.ColumnName("Type")
	public Type type;
	@Sheet.ColumnName("対象指標")
	public String indexName;
	@Sheet.ColumnName("名称")
	public String name;
	@Sheet.ColumnName("管理会社")
	public String managementCompany;
	//
	@Sheet.ColumnName("Spread")
	public String spread;
	@Sheet.ColumnName("最低気配提示数量(円)")
	public String minimumOffer;

	@Sheet.ColumnName("Liquidity Tier")
	public String liquidityTier;

	@Sheet.ColumnName("Incentive(bps)")
	public String incentiveBPS;

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}

	@Override
	public int compareTo(MarketMaker that) {
		return this.stockCode.compareTo(that.stockCode);
	}
}

