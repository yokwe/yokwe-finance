package yokwe.finance.data.jita;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.hc.core5.http.HttpStatus;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.FundInfoJP;
import yokwe.finance.data.type.FundPrice;
import yokwe.util.CSVUtil;
import yokwe.util.Makefile;
import yokwe.util.Storage;
import yokwe.util.ThreadUtil;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;
import yokwe.util.http.HttpUtil;
import yokwe.util.update.UpdateBase;

public class UpdateFundDivPrice extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJITA.FundInfoJITA).
		output(StorageJITA.FundDiv, StorageJITA.FundPrice).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	private static final int      MAX_RETRY = 5;
	private static final Duration SLEEP_BETWEEN_RETRY   = Duration.ofMillis(2000);
	private static final Duration SLEEP_BETWEEN_DOWNLOAD = Duration.ofMillis(100);

	@Override
	public void update() {
		Storage.initialize();

		var list = StorageJITA.FundInfoJITA.getList();
		logger.info("list     {}", list.size());
		list.removeIf(o -> LocalDate.now().isBefore(o.inceptionDate));
		logger.info("list     {}", list.size());

		// delete unknown file
		{
			var dryRun = false;

			var validSet = list.stream().map(o -> o.isinCode).collect(Collectors.toSet());
			StorageJITA.FundDivPrice.deleteUnknownFile(validSet, dryRun);
			StorageJITA.FundPrice.   deleteUnknownFile(validSet, dryRun);
			StorageJITA.FundDiv.     deleteUnknownFile(validSet, dryRun);
		}

		download(list);
		update(list);
	}

	void download(List<FundInfoJP> fundInfoList) {
		var http = HttpUtil.getInstance();

		int countRetry = 0;

		for(;;) {
			var list = fundInfoList.stream().filter(o -> !needsUpdate(StorageJITA.FundDivPrice.getFile(o.isinCode))).collect(Collectors.toList());
			logger.info("download {}", list.size());
			if (list.isEmpty()) {
				break;
			}

			Collections.shuffle(list);

			int count = 0;
			for(var e: list) {
				var isinCode = e.isinCode;

				if ((++count % 100) == 1) {
					logger.info("{}  /  {}  {}", count, list.size(), isinCode);
				} else {
//					logger.info("{}  /  {}  {}", count, fundInfoList.size(), isinCode);
				}

				var referer = String.format("https://toushin-lib.fwg.ne.jp/FdsWeb/FDST030000?isinCd=%s", isinCode);
				http.withReferer(referer);

				// get rawData because http request returns bogus character set.
				var result = http.withRawData(true).downloadOrNull(getURL(e));
				if (result != null && result.code == HttpStatus.SC_OK && result.rawData.length != 0) {
					var string = new String(result.rawData, CHARSET);
					// save for debug
					StorageJITA.FundDivPrice.save(isinCode, string);
				}

				ThreadUtil.sleep(SLEEP_BETWEEN_DOWNLOAD);
			}

			countRetry++;
			if (countRetry == MAX_RETRY) {
				logger.error("countRetry exceeds limit");
				logger.error("list  {}", list.size());
				throw new UnexpectedException("countRetry exceeds limit");
			}
			ThreadUtil.sleep(SLEEP_BETWEEN_RETRY);
		}
	}
	private static final Charset CHARSET = Charset.forName("SHIFT_JIS");
	private static String URL_FORMAT = "https://toushin-lib.fwg.ne.jp/FdsWeb/FDST030000/csv-file-download?isinCd=%s&associFundCd=%s";
	private String getURL(FundInfoJP fundInfo) {
		return String.format(URL_FORMAT, fundInfo.isinCode, fundInfo.fundCode);
	}



	void update(List<FundInfoJP> fundInfoList) {
		var list = fundInfoList.stream().filter(o -> needsUpdate(StorageJITA.FundPrice.getFile(o.isinCode)) || needsUpdate(StorageJITA.FundDiv.getFile(o.isinCode))).collect(Collectors.toList());
		logger.info("update   {}", list.size());
		int count = 0;
		for(var e: list) {
			var isinCode = e.isinCode;
			var name     = e.name;

			if ((++count % 500) == 1) {
				logger.info("{}  /  {}  {}", count, fundInfoList.size(), isinCode);
			} else {
//				logger.info("{}  /  {}  {}", count, fundInfoList.size(), isinCode);
			}

			var dataList = CSVUtil.read(CSV.class).file(StorageJITA.FundDivPrice.getFile(isinCode));
			if (dataList == null) {
				dataList = new ArrayList<CSV>(0);
				logger.info("no data  {}  {}", isinCode, name);
			}
			// save fund price
			if (needsUpdate(StorageJITA.FundPrice.getFile(isinCode))) {
				var fundPriceList = new ArrayList<FundPrice>(fundInfoList.size());

				for(var data: dataList) {
					var date = toLocalDate(data.date);
					var price = new BigDecimal(data.price);
					var nav   = new BigDecimal(data.nav).movePointRight(6); // convert million to number

					fundPriceList.add(new FundPrice(date, price, nav));
				}

				StorageJITA.FundPrice.save(isinCode, fundPriceList);
			}

			// save dist
			if (needsUpdate(StorageJITA.FundDiv.getFile(isinCode))) {
				var divList = new ArrayList<DailyValue>();

				for(var data: dataList) {
					if (!data.div.isEmpty()) {
						var date = toLocalDate(data.date);
						var nav  = new BigDecimal(data.nav);

						divList.add(new DailyValue(date, nav));
					}
				}

				StorageJITA.FundDiv.save(isinCode, divList);
			}
		}

		StorageJITA.FundPrice.touch();
		StorageJITA.FundDiv.touch();
	}


	public static class CSV implements Comparable<CSV> {
		// 年月日	        基準価額(円)	純資産総額（百万円）	分配金	決算期
		// 2022年04月25日	19239	        1178200	                0       4
		// 2022年04月26日	19167	        1174580
		@CSVUtil.ColumnName("年月日")
		public String date;
		@CSVUtil.ColumnName("基準価額(円)")
		public String price;
		@CSVUtil.ColumnName("純資産総額（百万円）")
		public String nav;
		@CSVUtil.ColumnName("分配金")
		public String div;
		@CSVUtil.ColumnName("決算期")
		public String period;

		@Override
		public int compareTo(CSV that) {
			return this.date.compareTo(that.date);
		}
		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}
	private static LocalDate toLocalDate(String string) {
		if (DATE_PAT.matcher(string).matches()) {
			return LocalDate.parse(string, DATE_FORMAT);
		}

		logger.error("Unexpeced string");
		logger.error("  string  {}!", string);
		throw new UnexpectedException("Unexpeced string");
	}
	private static final Pattern           DATE_PAT    = Pattern.compile("2[0-9]{3}年[0-9]{1,2}月[0-9]{1,2}日");
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy年M月d日");
}
