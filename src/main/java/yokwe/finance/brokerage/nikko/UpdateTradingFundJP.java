package yokwe.finance.brokerage.nikko;

import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.type.FundInfoJP;
import yokwe.finance.data.type.TradingFund;
import yokwe.util.CSVUtil;
import yokwe.util.Makefile;
import yokwe.util.ToString;
import yokwe.util.http.HttpUtil;
import yokwe.util.update.UpdateBase;

public class UpdateTradingFundJP extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageNikko.FundInfoNikko, StorageJITA.FundInfoJITA).
		output(StorageNikko.TradingFundJPNikko).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		downloadFile();
		updateFile();
	}

	static final String CHARSET = "UTF-8";
	static final BigDecimal NOT_TRADABLE = new BigDecimal("-0.99");


	void downloadFile() {
		var url    = "https://www.smbcnikko.co.jp/products/inv/direct_fee/csv/coursedata.csv";
		var string = HttpUtil.getInstance().withCharset(CHARSET).downloadString(url);
		StorageNikko.CourseData.save(string);
		logger.info("courdata.csv  {}", string.length());
	}

	void updateFile() {
		var fundInfoMap = StorageJITA.FundInfoJITA.getList().stream().collect(Collectors.toMap(o -> o.fundCode, Function.identity()));
		var nikkoMap    = StorageNikko.FundInfoNikko.load().stream().collect(Collectors.toMap(o -> o.fundCode, Function.identity()));

		var noLoad  = "ノーロード";
		var pat     = Pattern.compile("(?<percent>[0-9]+\\.[0-9]+)％");
		var patFund = Pattern.compile("銘柄コード：(?<nikkoCode>.{4})　投信協会コード：(?<fundCode>.{8})");

		var dataList = CSVUtil.read(CourseData.class).withHeader(false).withSeparator('|').file(new StringReader(StorageNikko.CourseData.load()));
		logger.info("dataList  {}", dataList.size());

		int countA = 0;
		int countB = 0;
		int countC = 0;
		int countD = 0;
		int countE = 0;
		int countF = 0;
		int countG = 0;
		int countH = 0;
		int countI = 0;

		var list = new ArrayList<TradingFund>();
		for(var data: dataList) {
			String     isinCode;
			String     fundCode;
			BigDecimal salesFee;
			String     fundName;

			FundInfoJP fundInfo = fundInfoMap.get(data.fundCode);

			if (fundInfo != null) {
				countA++;
			} else {
				// find correct fundCode from fund page
				String url = "https://fund2.smbcnikko.co.jp/smbc_nikko_fund/qsearch.exe?F=detail_kokunai1&KEY1=" + data.fundCode;
				var string = HttpUtil.getInstance().withCharset(CHARSET).downloadString(url);
				Matcher m = patFund.matcher(string);
				if (m.find()) {
					String newFundCode  = m.group("fundCode");

					if (fundInfoMap.containsKey(newFundCode)) {
						fundInfo = fundInfoMap.get(newFundCode);
						countB++;
					} else {
						logger.info("bogus new fundCode  {}  {}  {}  {}", newFundCode, data.fundCode, data.nikkoCode, data.name);
						countC++;
						continue;
					}
				} else {
					logger.info("no fund page {}  {}  {}", data.fundCode, data.nikkoCode, data.name);
					countD++;
					continue;
				}
			}

			isinCode = fundInfo.isinCode;
			fundCode = fundInfo.fundCode;
			fundName = fundInfo.name;

			if (data.salesFee.startsWith(noLoad)) {
				salesFee = BigDecimal.ZERO;
				countE++;
			} else {
				Matcher m = pat.matcher(data.salesFee);
				if (m.find()) {
					String string = m.group("percent");
					salesFee = new BigDecimal(string).movePointLeft(2); // change to percent
					countF++;
				} else {
					salesFee = TradingFund.SALES_FEE_UNKNOWN;
					logger.info("bogus salesFee  {}  {}  {}  !{}!", data.fundCode, data.nikkoCode, data.salesFee);
					countG++;
				}
			}

			var nikko = nikkoMap.get(fundCode);
			if (nikko.directCourse) {
				countH++;
			} else {
				countI++;
				// not tradable in direct course
				salesFee = NOT_TRADABLE;
			}

			list.add(new TradingFund(isinCode, salesFee, fundName));
		}

		logger.info("countA  {}", countA);
		logger.info("countB  {}", countB);
		logger.info("countC  {}", countC);
		logger.info("countD  {}", countD);
		logger.info("countE  {}", countE);
		logger.info("countF  {}", countF);
		logger.info("countG  {}", countG);
		logger.info("countH  {}", countH);
		logger.info("countI  {}", countI);

		save(list, StorageNikko.TradingFundJPNikko); // use save for make
	}

	public static class CourseData {
		public String nikkoCode;
		public String name;
		public String company;
		public String type;
		public String salesFee;
		public String fundCode; // Do not use this fundCode.
		public String flag;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}
}