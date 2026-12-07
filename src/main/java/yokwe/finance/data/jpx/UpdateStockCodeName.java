package yokwe.finance.data.jpx;

import java.util.ArrayList;

import yokwe.finance.data.type.CodeName;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.StringUtil;
import yokwe.util.http.HttpUtil;
import yokwe.util.json.JSON;
import yokwe.util.json.JSON.Ignore;
import yokwe.util.update.UpdateBase;

public class UpdateStockCodeName extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input().
		output(StorageJPX.StockCodeName).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		downloadFile();
		updateFile();
	}

	private void downloadFile() {
		// delete files in StorageJPX.StockListJSON
		FileUtil.deleteFile(StorageJPX.StockListJSON.getDir(), o -> o.isFile());

		int pagecount = 99;
		int count = 0;
		for(var page = 1; page <= pagecount; page++) {
			if ((++count % 10) == 1) {
				logger.info("{}  /  {}", page, pagecount);
			}

			var string = downloadFile(page);
			// save
			StorageJPX.StockListJSON.save(String.format("%03d", page), string);

			if (page == 1) {
				// set pagecount from page content
				var result = JSON.unmarshal(StockList.class, string);
				pagecount = result.section1.pagecount;
				logger.info("pagecount  {}", pagecount);
			}
		}
		// touch file
		StorageJPX.StockListJSON.touch();
	}
	private String downloadFile(int page) {
		var urlFormat = "https://quote.jpx.co.jp/jpxhp/jcgi/wrap/qjsonp.aspx?F=ctl/stock_list&page=%d&refindex=%%2BTTCODE&maxdisp=100";
		var referer   = "https://quote.jpx.co.jp/jpxhp/main/index.aspx?f=stock_list&key7=";
		var url       = String.format(urlFormat, page);

		return HttpUtil.getInstance().withReferer(referer).downloadString(url);
	}

	private void updateFile() {
		var list = new ArrayList<CodeName>();

		int countA = 0;
		int countB = 0;
		int countC = 0;

		var fileList = FileUtil.listFile(StorageJPX.StockListJSON.getDir(), o -> o.getName().endsWith(".json"));
		for(var file: fileList) {
			var string = FileUtil.read().file(file);
			var json   = JSON.unmarshal(StockList.class, string);

			for(var e: json.section1.data) {
				// skip if no trade date  -- before inception date
				if (e.ZXD.isEmpty()) {
					countA++;
//					logger.info("no trade  {}  {}", e.BICD, e.FLLN);
					continue;
				}
				// skip Tokyo Pro Markets
				if (e.LISS.equals("TPM")) {
					countB++;
//					logger.info("tpm       {}  {}", e.BICD, e.FLLN);
					continue;
				}

				countC++;
				var code = StockCodeJP.toStockCode5(e.BICD);
				var name = StringUtil.toFullWidth(e.FLLN).replace("　　", "　");
				list.add(new CodeName(code, name));
			}
		}

		logger.info("countA  {}", countA);
		logger.info("countB  {}", countB);
		logger.info("countC  {}", countC);

		save(list, StorageJPX.StockCodeName); // use save for make
	}


	static class StockList {
		public static class Data {
	        public String BICD;      // "1301"
	        public String DPP;       // 現在値 "4,110"
	        public String DPPT;      // 売買時刻 "15:30"
	        public String DV;        // 出来高 1000株 "31.8"
	        @Ignore
	        public String DYRP;      // 前日比パーセント "+0.12"
	        @Ignore
	        public String DYWP;      // 前日比 "+5"
	        @Ignore
	        public String EXDV;      // "0000"
	        public String FLLN;      // 名前 "極洋"
	        @Ignore
	        public String FLLNE;     // 名前英語 "KYOKUYO CO., LTD."
	        @Ignore
	        public String JSEC;      // sector33Code "50"
	        public String LISS;      // "ﾌﾟﾗｲﾑ"
	        @Ignore
	        public String LISSE;     // "Prime"
	        @Ignore
	        public String PSTS;      // ""
	        @Ignore
	        public String TTCODE;    // "1301/T"
	        @Ignore
	        public String TTCODE2;   // "1301"
	        public String ZXD;       // 売買日付 "2025/02/26"
	        @Ignore
	        public int    line_no;   // レコード番号 1
	        @Ignore
	        public String JSEC_CNV;  // sector33 "水産・農林業"
	        @Ignore
	        public String JSECE_CNV; // sector33英語 "Fishery, Agriculture & Forestry"
	        @Ignore
	        public int    DYWP_FLG;  // 1
	        @Ignore
	        public int    DYRP_FLG;  // 1
	        @Ignore
	        public String LISS_CNV;  // 市場 "プライム"
	        @Ignore
	        public String LISSE_CNV; // 市場英語 "Prime"
	        @Ignore
	        public String EXDV_CNV;  // ""
	        @Ignore
	        public String EXDVE_CNV; // ""
	        @Ignore
	        public String PSTSE;     // ""
	        public String ROE;       // "11.1"
	        public String PER;       // "7.48"
	        public String PBR;       // "0.83"
		}

		public static class Section1 {
			public int    currentpage;
			public Data[] data;
			public int    hitcount;
			public int    pagecount;
			public int    recordcount;
			public int    status;
			public String type;
		}

		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;
		@Ignore
		public Object   urlparam;
	}
}
