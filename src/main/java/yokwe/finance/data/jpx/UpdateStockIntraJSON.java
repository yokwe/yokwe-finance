package yokwe.finance.data.jpx;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.hc.core5.http2.HttpVersionPolicy;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.util.Makefile;
import yokwe.util.http.Download;
import yokwe.util.http.DownloadSync;
import yokwe.util.http.FileTask;
import yokwe.util.http.HttpUtil;
import yokwe.util.http.RequesterBuilder;
import yokwe.util.http.Task;
import yokwe.util.update.UpdateComplexTask;

public class UpdateStockIntraJSON extends UpdateComplexTask<String> {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName).
		output(StorageJPX.StockIntraJSON).
		build();

	public static void main(String[] args) {
		callUpdate();
	}


	@Override
	protected List<String> getList() {
		return StorageJPX.StockCodeName.getList().stream().map(o -> o.code).collect(Collectors.toList());
	}

	@Override
	protected void deleteUnknownFile(List<String> codeList) {
		StorageJPX.StockIntraJSON.deleteUnknownFile(codeList, false);
	}

	@Override
	protected List<Task> getTaskList(List<String> codeList) {
		StorageJPX.StockIntraJSON.deleteNotJSONFile(codeList, false);

		var list = new ArrayList<Task>();

		for(var code: codeList) {
			var file = StorageJPX.StockIntraJSON.getFile(code);
			if (file.length() == 0 || needsUpdate(file)) {
				var url = getURL(code);
				list.add(FileTask.get(url, file));
			}
		}

		return list;
	}

	private static final String URL_FORMAT = "https://quote.jpx.co.jp/jpxhp/chartapi/jcgi/qjsonp.cgi?F=json/ja_stk_hist_i&quote=%s/T";
	private String getURL(String stockCode) {
		var stockCode4 = StockCodeJP.toStockCode4(stockCode);
		return String.format(URL_FORMAT, stockCode4);
	}

	private static final String REFERER = "https://quote.jpx.co.jp/jpxhp/main/index.aspx";

	@Override
	protected void downloadFile(List<Task> taskList) {
		if (taskList.isEmpty()) {
			return;
		}

		Download download = new DownloadSync();
		initialize(download);
		download.setReferer(REFERER);

		for(var task: taskList) {
			download.addTask(task);
		}

		logger.info("BEFORE RUN");
		download.startAndWait();
		logger.info("AFTER  RUN");
	}
	private static void initialize(Download download) {
		int threadCount       = 10;
		int maxPerRoute       = 50;
		int maxTotal          = 100;
		int soTimeout         = 30;
		int connectionTimeout = 30;
		int progressInterval  = 500;
		logger.info("threadCount       {}", threadCount);
		logger.info("maxPerRoute       {}", maxPerRoute);
		logger.info("maxTotal          {}", maxTotal);
		logger.info("soTimeout         {}", soTimeout);
		logger.info("connectionTimeout {}", connectionTimeout);
		logger.info("progressInterval  {}", progressInterval);

		RequesterBuilder requesterBuilder = RequesterBuilder.custom()
				.setVersionPolicy(HttpVersionPolicy.NEGOTIATE)
				.setSoTimeout(soTimeout)
				.setMaxTotal(maxTotal)
				.setDefaultMaxPerRoute(maxPerRoute);

		download.setRequesterBuilder(requesterBuilder);

		// Configure custom header
		download.setUserAgent(HttpUtil.DEFAULT_USER_AGENT);

		// Configure thread count
		download.setThreadCount(threadCount);

		// connection timeout in second
		download.setConnectionTimeout(connectionTimeout);

		// progress interval
		download.setProgressInterval(progressInterval);
	}

	@Override
	protected void updateFile(List<String> codeList) {
		// touch file
		StorageJPX.StockIntraJSON.touch();
	}
}
