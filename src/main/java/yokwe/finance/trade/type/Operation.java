package yokwe.finance.trade.type;

public enum Operation {
	BUY,            // 現物買
	SELL,           // 現物売
	//
	BUY_TO_OPEN,    // 買建
	BUY_TO_CLOSE,   // 買埋
	TAKE_DELIVERY,  // 現引
	//
	SELL_TO_OPEN,   // 売建
	SELL_TO_CLOSE,  // 売埋
	DELIVER_SHARES, // 現渡
	//
	TRANSFER_IN,    // 入庫
	TRANSFER_OUT,   // 出庫
	//
	DIVIDEND,       // 分配金
	FEE,            // 費用
	//
	SPLIT           // 分割
}