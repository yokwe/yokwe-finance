package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.jpx.UpdateStockInfoJPX.StockDetail;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockPrice;
import yokwe.util.Makefile;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON;
import yokwe.util.update.UpdateBase;

public class UpdateStockPriceOHLCV  extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockDetailJSON).
		output(StorageJPX.StockPriceOHLCV).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var stockCodeList = UpdateStockDetailJSON.getJSONFileList().stream().map(o -> o.getName().replace(".json", "")).toList();
		StorageJPX.StockDiv.deleteUnknownFile(stockCodeList, false);

		int count = 0;
		for(var stockCode: stockCodeList) {
			if ((++count % 1000) == 1) {
				logger.info("{}  /  {}", count, stockCodeList.size());
			}

			var string = StorageJPX.StockDetailJSON.load(stockCode);
			var result = JSON.unmarshal(StockDetail.class, string);

			if (result.section1.data == null) {
				logger.warn("data is null  {}", stockCode);
			} else {
				updatePrice(result);
			}
		}

		// touch file
		StorageJPX.StockPriceOHLCV.touch();
	}

	private void updatePrice(StockDetail result) {
		for(var data: result.section1.data.values()) {
			var stockCode = StockCodeJP.toStockCode5(data.TTCODE.replace("/T", ""));

			var oldList   = StorageJPX.StockPriceOHLCV.getList(stockCode);
			var oldMap    = oldList.stream().collect(Collectors.toMap(o -> o.date, Function.identity()));

			var newList   = getPriceList(data);

			// build oldList
			for(var newValue: newList) {
				var date = newValue.date;
				if (oldMap.containsKey(date)) {
					var oldValue = oldMap.get(date);
					if (oldValue.compareTo(newValue) == 0) {
						// expected
					} else {
						// stock split
						//   return newList
						logger.info("stock split  {}  {}  {}", stockCode, oldValue, newValue);
						StorageJPX.StockPriceOHLCV.save(stockCode, newList);
						return;
					}
				} else {
					// add new entry to oldList
					oldList.add(newValue);
				}
			}
			StorageJPX.StockPriceOHLCV.save(stockCode, oldList);
		}
	}
	private List<StockPrice> getPriceList(StockDetail.Data data) {
		List<StockPrice> priceList = new ArrayList<>();
		if (data.A_HISTDAYL.isEmpty()) {
			return priceList;
		}
		{
			var stockCode = StockCodeJP.toStockCode5(data.TTCODE.replace("/T", ""));
//			logger.info("stock  {}  {}", stockCode, data.FLLN);

			BigDecimal o = null;
			BigDecimal h = null;
			BigDecimal l = null;
			BigDecimal c = null;

			for(var ohlcvString: data.A_HISTDAYL.split(",?\\\\n")) {
				String[] valueString = ohlcvString.split(",");

				switch(valueString.length) {
				case 6:
				case 7:
				case 9:
				case 11:
					// expected
					break;
				default:
					logger.error("Unexpected ohlcvString");
					logger.error("  stockCode    {}", stockCode);
					logger.error("  valueString  {}", valueString.length);
					logger.error("  ohlcvString  {}", ohlcvString);
					throw new UnexpectedException("Unexpected ohlcvString");
				}

				var dateString = valueString[0].replace("//", "/"); // special for error date in 9903
				var oString    = valueString[1];
				var hString    = valueString[2];
				var lString    = valueString[3];
				var cString    = valueString[4];
				var vString    = valueString[5];

				var v = Long.parseLong(vString);
				if (v == 0) {
					if (o == null) {
						continue;
						// use last value
					}
				} else {
					o = new BigDecimal(oString);
					h = new BigDecimal(hString);
					l = new BigDecimal(lString);
					c = new BigDecimal(cString);
				}

				var date = LocalDate.parse(dateString.replace('/', '-'));

				priceList.add(new StockPrice(date, o, h, l, c, v));
			}

			// FIXME add latest price
		}
		Collections.sort(priceList);
		return priceList;
	}
}
