package yokwe.finance.trade.rakuten;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.trade.ConverterBase;
import yokwe.finance.trade.type.Brokerage;
import yokwe.finance.trade.type.Currency;
import yokwe.finance.trade.type.Product;
import yokwe.finance.trade.type.Trade;
import yokwe.util.CSVUtil;
import yokwe.util.FileUtil;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

public class DividendList extends ConverterBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final String REGEX ="dividendlist_2[0-9]{7}.csv";

	protected DividendList() {
		super(REGEX);
	}

	@Override
	public List<Trade> process(Path path) {
		logger.info("path  {}", path);

		var string = FileUtil.read().withCharset(CSV.CHARSET).file(path.toFile());
		try (var reader = new BufferedReader(new StringReader(string))) {
			var title = reader.readLine();
			if (!title.equals(CSV.TITLE)) {
				logger.error("Unexpected title");
				logger.error("  title {}!", title);
				throw new UnexpectedException("Unexpected title");
			}

			var list = CSVUtil.read(CSV.class).file(reader);
			logger.info("list  {}", list.size());

			var ret = new ArrayList<Trade>(list.size());

			for(var e: list) {
				var product   = toProduct(e.product);

				// process FUND and STOCK only
				switch(product) {
				case FUND:
				case STOCK:
					break;
				default:
					continue;
				}

				var date      = toLocalDate(e.settlementDate);
				var brokerage = Brokerage.RAKUTEN;
				var currency  = toCurrency(e.currency);
				var code      = (product == Product.FUND) ? toFundCode(e.name) : e.code;
				var units     = toBigDecimal(e.units);
				var value     = toBigDecimal(e.dividend);

				// special for STOCK JP
				if (product == Product.STOCK && currency == Currency.JPY) {
					code = StockCodeJP.toStockCode5(e.code);
				}

				var name = toName(code);

				ret.add(Trade.getInstanceDiv(date, brokerage, currency, product, code, units, value, name));
			}

//			for(var e: ret) {
//				logger.info("XX  {}", e);
//			}

			logger.info("ret   {}", ret.size());

			return ret;
		} catch (IOException e) {
			String exceptionName = e.getClass().getSimpleName();
			logger.error("{} {}", exceptionName, e);
			throw new UnexpectedException(exceptionName, e);
		}
	}


	public static class CSV {
		public static final Charset CHARSET = Charset.forName("SHIFT_JIS");

		public static final String TITLE = "配当金・分配金・利金一覧";

//		配当金・分配金・利金一覧
//		入金日(受渡日),商品,口座,銘柄コード,銘柄,受取通貨,単価[円/現地通貨],数量[株/口/額面],配当金・分配金・利金合計(税引前)[円/現地通貨],外国税額[円],為替レート,申告レート,国内税額合計[円],受取金額(税引後)[円/現地通貨]
//		"2023/08/07","外貨建MMF","特定・一般","","GS米ドルファンド","USドル","-","372,004","1.48","-","-","141.88","42","1.19"

		@CSVUtil.ColumnName("入金日(受渡日)")                                public String settlementDate;
		@CSVUtil.ColumnName("商品")                                          public String product;
		@CSVUtil.ColumnName("口座")                                          public String accout;
		@CSVUtil.ColumnName("銘柄コード")                                    public String code;
		@CSVUtil.ColumnName("銘柄")                                          public String name;
		@CSVUtil.ColumnName("受取通貨")                                      public String currency;
		@CSVUtil.ColumnName("単価[円/現地通貨]")                             public String unitPrice;
		@CSVUtil.ColumnName("数量[株/口/額面]")                              public String units;
		@CSVUtil.ColumnName("配当金・分配金・利金合計(税引前)[円/現地通貨]") public String dividendBeforeTax;
		@CSVUtil.ColumnName("外国税額[円]")                                  public String taxForeignJPY;
		@CSVUtil.ColumnName("為替レート")                                    public String fxrateTrade;
		@CSVUtil.ColumnName("申告レート")                                    public String fxrateTax;
		@CSVUtil.ColumnName("国内税額合計[円]")                              public String taxDomesticJPY;
		@CSVUtil.ColumnName("受取金額(税引後)[円/現地通貨]")                 public String dividend;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}

	static Product toProduct(String string) {
		var ret = PRODUCT_MAP.get(string);
		if (ret != null) {
			return ret;
		}
		logger.error("Unexpected string");
		logger.error("  string {}!", string);
		throw new UnexpectedException("Unexpected string");
	}
	private static final Map<String, Product> PRODUCT_MAP = Map.ofEntries(
		Map.entry("米国株式",             Product.STOCK),
		Map.entry("国内株式",             Product.STOCK),
		Map.entry("投資信託",             Product.FUND),
		Map.entry("外貨建MMF",            Product.MMF),
		Map.entry("楽天・マネーファンド", Product.MRF)
	);
}