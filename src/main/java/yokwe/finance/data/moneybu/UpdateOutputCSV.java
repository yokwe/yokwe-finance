package yokwe.finance.data.moneybu;

import java.io.StringReader;
import java.time.Duration;

import yokwe.util.CSVUtil;
import yokwe.util.CSVUtil.ColumnName;
import yokwe.util.ToString;
import yokwe.util.http.HttpUtil;
import yokwe.util.update.UpdateBase;

public class UpdateOutputCSV extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

//	public static Makefile MAKEFILE = Makefile.builder().
//		input().
//		output(StorageMoneybu.StockInfoMoneybu).
//		build();


	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		gracePeriod = Duration.ofHours(20);

		downloadFile();
	}

	void downloadFile() {
		if (needsUpdate(StorageMoneybu.OutputCSV.getFile())) {
			var string = HttpUtil.getInstance().downloadString(URL);
			string = string.substring(string.indexOf('\n') + 1);
			StorageMoneybu.OutputCSV.save(string);
			save(string, StorageMoneybu.OutputCSV);

			// sanity check
			{
				var reader = new StringReader(string);
				var list = CSVUtil.read(CSV.class).file(reader);
				logger.info("list  {}", list.size());
			}
		}
	}
	private static final String URL = "https://jpx.cloud.qri.jp/tosyo-moneybu/api/top/output";


	static final class CSV {
		@ColumnName("コード")				public String code;
		@ColumnName("銘柄名")				public String name;
		@ColumnName("種類")				public String category;
		@ColumnName("指数名/ベンチマーク")	public String indexName;
		@ColumnName("管理会社/発行会社")	public String managementCompany;
		@ColumnName("新NISA対象")			public String nisaFlag; // 〇 or blank
		@ColumnName("MM対象")			public String mmFlag;   // 〇 or blank
		@ColumnName("売買単位")			public String tradeUnit;
		@ColumnName("上場日")				public String inceptionDate;
		@ColumnName("ETF/ETN別")			public String typeFlag; // ETF or ETN
		@ColumnName("最低買付金額日付")	public String minTradeDate; // 20071023
		@ColumnName("最低買付金額(円)")	public String minTrade;
		@ColumnName("純資産総額/残存償還価額総額(億円)")
										public String nav;
		@ColumnName("信託報酬等（％）")	public String expenceRatio;
		@ColumnName("総経費率（％）")		public String expenceRatioTotal;
		@ColumnName("分配金利回り日付")	public String divYieldDate;
		@ColumnName("分配金利回り（分配金利回り日付が空欄の銘柄は表示されません。）")
										public String divYield;
		@ColumnName("概要留意事項")		public String note;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}
}
