package yokwe.finance.data.jpx;

import java.util.ArrayList;

import yokwe.finance.data.jpx.JSONType.StockList;
import yokwe.finance.data.type.CodeName;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.StringUtil;
import yokwe.util.http.HttpUtil;
import yokwe.util.json.JSON;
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

		var fileList = FileUtil.listFile(StorageJPX.StockListJSON.getDir());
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
}
