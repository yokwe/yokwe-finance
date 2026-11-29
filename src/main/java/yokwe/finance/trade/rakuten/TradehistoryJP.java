package yokwe.finance.trade.rakuten;

import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.trade.ConverterBase;
import yokwe.finance.trade.type.Brokerage;
import yokwe.finance.trade.type.Currency;
import yokwe.finance.trade.type.Operation;
import yokwe.finance.trade.type.Trade;
import yokwe.util.CSVUtil;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

class TradehistoryJP extends ConverterBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final String REGEX = "tradehistory\\(JP\\)_2[0-9]{7}.csv";

	protected TradehistoryJP() {
		super(REGEX);
	}

	@Override
	public List<Trade> process(Path path) {
		logger.info("path  {}", path);
		var list = CSVUtil.read(CSV.class).withCharset(CSV.CHARSET).file(path.toFile());
		logger.info("list  {}", list.size());

		var ret = new ArrayList<Trade>(list.size());

		for(var e: list) {
			var tradeDate      = toLocalDate(e.tradeDate);
			var settlementDate = toLocalDate(e.settlementDate);
			var brokerage      = Brokerage.RAKUTEN;
			var currency       = Currency.JPY;
			var operation      = toOperation(e.tradeA + e.tradeB);
			var code           = StockCodeJP.toStockCode5(e.stockCode);
			var units          = toBigDecimal(e.units);
			var value          = toBigDecimal(e.amount);
			var name           = toName(code);

			ret.add(Trade.getInstanceStock(tradeDate, settlementDate, brokerage, currency, operation, code, units, value, name));
		}

		logger.info("ret   {}", ret.size());
		return ret;
	}


	public static class CSV {
		public static final Charset CHARSET = Charset.forName("SHIFT_JIS");

		@CSVUtil.ColumnName("約定日")                              public String tradeDate;
		@CSVUtil.ColumnName("受渡日")                              public String settlementDate;
		@CSVUtil.ColumnName("銘柄コード")                          public String stockCode;
		@CSVUtil.ColumnName("銘柄名")                              public String stockName;
		@CSVUtil.ColumnName("市場名称")                            public String market;
		@CSVUtil.ColumnName("口座区分")                            public String account;
		@CSVUtil.ColumnName("取引区分")                            public String tradeA;
		@CSVUtil.ColumnName("売買区分")                            public String tradeB;
		@CSVUtil.ColumnName("信用区分")                            public String marginType;
		@CSVUtil.ColumnName("弁済期限")                            public String marginPeriod;
		@CSVUtil.ColumnName("数量［株］")                          public String units;
		@CSVUtil.ColumnName("単価［円］")                          public String unitPrice;
		@CSVUtil.ColumnName("手数料［円］")                        public String feeA;
		@CSVUtil.ColumnName("税金等［円］")                        public String tax;
		@CSVUtil.ColumnName("諸費用［円］")                        public String feeB;
		@CSVUtil.ColumnName("税区分")                              public String taxType;
		@CSVUtil.ColumnName("受渡金額［円］")                      public String amount;
		@CSVUtil.ColumnName("建約定日")                            public String marginDate;
		@CSVUtil.ColumnName("建単価［円］")                        public String marginPrice;
		@CSVUtil.ColumnName("建手数料［円］")                      public String marginFeeA;
		@CSVUtil.ColumnName("建手数料消費税［円］")                public String marginFeeB;
		@CSVUtil.ColumnName("金利（支払）〔円〕")                  public String marginFeeC;
		@CSVUtil.ColumnName("金利（受取）〔円〕")                  public String marginFeeD;
		@CSVUtil.ColumnName("逆日歩／特別空売り料（支払）〔円〕")  public String marginFeeE;
		@CSVUtil.ColumnName("逆日歩（受取）〔円〕")                public String marginFeeF;
		@CSVUtil.ColumnName("貸株料")                              public String marginFeeG;
		@CSVUtil.ColumnName("事務管理費〔円〕（税抜）")            public String marginFeeH;
		@CSVUtil.ColumnName("名義書換料〔円〕（税抜）")            public String marginFeeI;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}

	public static Operation toOperation(String string) {
		var ret = OPERATION_MAP.get(string);

		if (ret == null) {
			logger.error("Unexpeced string");
			logger.error("  string  {}!", string);
			throw new UnexpectedException("Unexpeced string");
		}

		return ret;
	}
	private static Map<String, Operation> OPERATION_MAP = Map.ofEntries(
		// 現物
		Map.entry("現物(単元未満)買付", Operation.BUY),
		Map.entry("現物(単元未満)売付", Operation.SELL),
		Map.entry("現物買付", Operation.BUY),
		Map.entry("現物売付", Operation.SELL),
		// 信用
		Map.entry("信用新規買建", Operation.BUY_TO_OPEN),
		Map.entry("信用返済売埋", Operation.SELL_TO_CLOSE),
		Map.entry("現引",         Operation.TAKE_DELIVERY),
		Map.entry("現渡",         Operation.DELIVER_SHARES),
		// 移管
		Map.entry("出庫", Operation.TRANSFER_OUT),
		Map.entry("入庫", Operation.TRANSFER_IN)

	);

}