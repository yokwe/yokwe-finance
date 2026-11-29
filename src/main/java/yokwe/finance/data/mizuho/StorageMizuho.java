package yokwe.finance.data.mizuho;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.FXRate;
import yokwe.util.Storage;

public class StorageMizuho {
	public static final Storage storage = StorageData.storage.getStorage("mizuho");

	// quote
	public static final Storage.LoadSaveFileString Quote =
		new Storage.LoadSaveFileString(storage, "quote.csv");

	// quote
	public static final Storage.LoadSaveFileList<FXRate> FXRate =
		new Storage.LoadSaveFileList<FXRate>(FXRate.class, storage, "fx-rate.csv");
}
