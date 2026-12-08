package mall.util;

import java.util.Locale;

/** 界面和业务提示的中韩文文本。 */
public enum Text {
    LOGIN_TITLE("商城 · 登录", "쇼핑몰 · 로그인"),
    WELCOME("欢迎登录商城", "쇼핑몰에 오신 것을 환영합니다"),
    LOGIN_ROLE("登录角色", "로그인 역할"),
    BUYER("买家", "구매자"),
    ADMIN("管理员", "관리자"),
    USERNAME("用户名", "사용자 이름"),
    PASSWORD("密码", "비밀번호"),
    LOGIN("登录", "로그인"),
    REGISTER_ACCOUNT("注册买家账号", "구매자 회원 가입"),
    CHANGE_PASSWORD("修改密码", "비밀번호 변경"),
    REGISTER_BUYER("注册买家", "구매자 회원 가입"),
    USERNAME_LIMIT("用户名（最多10个字符）", "사용자 이름 (최대 10자)"),
    PASSWORD_LIMIT("密码（最多20个字符）", "비밀번호 (최대 20자)"),
    CONFIRM_PASSWORD("确认密码", "비밀번호 확인"),
    PASSWORD_MISMATCH("两次密码不一致", "입력한 비밀번호가 서로 다릅니다."),
    REGISTERED("注册成功，请登录", "가입이 완료되었습니다. 로그인해 주세요."),
    CHANGE_ADMIN_PASSWORD("修改管理员密码", "관리자 비밀번호 변경"),
    CHANGE_BUYER_PASSWORD("修改买家密码", "구매자 비밀번호 변경"),
    OLD_PASSWORD("原密码", "현재 비밀번호"),
    NEW_PASSWORD_LIMIT("新密码（最多20个字符）", "새 비밀번호 (최대 20자)"),
    CONFIRM_NEW_PASSWORD("确认新密码", "새 비밀번호 확인"),
    NEW_PASSWORD_MISMATCH("两次新密码不一致", "새 비밀번호와 확인 값이 서로 다릅니다."),
    PASSWORD_CHANGED("密码已修改，请使用新密码登录。", "비밀번호를 변경했습니다. 새 비밀번호로 로그인해 주세요."),
    BUYER_TITLE("商城 · 买家端", "쇼핑몰 · 구매자"),
    ADMIN_TITLE("商城 · 管理员后台", "쇼핑몰 · 관리자"),
    BUYER_INFO("买家：%s    余额：￥%s", "구매자: %s    잔액: ¥%s"),
    ADMIN_INFO("管理员：%s", "관리자: %s"),
    RECHARGE("充值", "잔액 충전"),
    REFRESH_ALL("刷新全部", "전체 새로 고침"),
    LOGOUT("退出登录", "로그아웃"),
    BROWSE("商品浏览", "상품 둘러보기"),
    CART("购物车", "장바구니"),
    SHIPPING_ADDRESS("收货地址", "배송지"),
    MY_ORDERS("我的订单", "내 주문"),
    LATEST_ORDER_VALUES("下单按最新价格和库存结算", "주문할 때 최신 가격과 재고를 기준으로 계산합니다."),
    PRODUCTS_AND_STOCK("商品与库存", "상품 및 재고"),
    MANAGE_ORDERS("订单管理", "주문 관리"),
    BUYER_BALANCES("用户余额", "구매자 잔액"),
    BUYER_CAN_REFRESH("修改商品或余额后，买家可点击刷新查看", "상품이나 잔액을 변경하면 구매자가 새로 고침으로 확인할 수 있습니다."),
    ID("编号", "번호"),
    PRODUCT_ID("商品编号", "상품 번호"),
    PRODUCT_NAME("商品名称", "상품명"),
    NAME("名称", "이름"),
    DESCRIPTION("介绍", "상품 설명"),
    UNIT_PRICE("单价（元）", "단가 (위안)"),
    PRICE("价格（元）", "가격 (위안)"),
    STOCK("库存", "재고"),
    AVAILABLE_STOCK("可用库存", "가용 재고"),
    CURRENT_PRICE("当前单价（元）", "현재 단가 (위안)"),
    QUANTITY("数量", "수량"),
    SUBTOTAL("小计（元）", "소계 (위안)"),
    STATUS("状态", "상태"),
    RECEIVER("收货人", "수령인"),
    PHONE("手机号", "휴대전화 번호"),
    ADDRESS_DETAIL("详细地址", "상세 주소"),
    USER_ID("用户编号", "사용자 번호"),
    BALANCE("余额（元）", "잔액 (위안)"),
    SEARCH_BY_NAME("名称 / 介绍", "상품명 / 설명"),
    SEARCH("搜索", "검색"),
    FIND("查询", "조회"),
    DETAIL("查看详情", "상세 보기"),
    ADD_TO_CART("加入购物车", "장바구니에 담기"),
    REFRESH_CART("刷新购物车", "장바구니 새로 고침"),
    CHANGE_QUANTITY("修改数量", "수량 변경"),
    REMOVE_PRODUCT("移除商品", "상품 빼기"),
    ADDRESS_EXAMPLE("收货人 / 13800000000 / 请选择已保存的收货地址", "수령인 / 010-0000-0000 / 저장된 배송지를 선택하세요"),
    CHECKOUT("提交订单", "주문하기"),
    ADD_ADDRESS("新增地址", "배송지 추가"),
    EDIT_ADDRESS("修改地址", "배송지 수정"),
    DELETE_ADDRESS("删除地址", "배송지 삭제"),
    IMAGE_UNAVAILABLE("图片暂不可用", "사진을 잠시 표시할 수 없습니다"),
    OFF_SALE("已下架", "판매 중지"),
    OUT_OF_STOCK("库存不足", "재고 부족"),
    AVAILABLE("可购买", "구매 가능"),
    CART_TOTAL("参考合计：￥%s", "예상 합계: ¥%s"),
    ADDRESS_CHANGED("地址已变化，请刷新", "배송지가 변경되었습니다. 새로 고침해 주세요."),
    ADD_SHIPPING_ADDRESS("新增收货地址", "새 배송지 추가"),
    EDIT_SHIPPING_ADDRESS("修改收货地址", "배송지 수정"),
    ENTER_RECHARGE("请输入充值金额（元）：", "충전할 금액을 입력하세요 (위안)."),
    CONFIRM_RECHARGE("确认充值￥%s？", "충전할 금액은 ¥%s입니다. 계속하시겠습니까?"),
    RECHARGE_DONE("充值成功，当前余额￥%s", "충전했습니다. 현재 잔액: ¥%s"),
    PRODUCT_DETAIL("商品详情", "상품 상세 정보"),
    PRODUCT_DETAIL_TEXT("%s\n单价：￥%s\n库存：%s\n\n%s", "%s\n단가: ¥%s\n재고: %s\n\n%s"),
    ENTER_QUANTITY("请输入正整数数量：", "수량을 양의 정수로 입력하세요."),
    CONFIRM_DELETE_ADDRESS("确认删除该地址？历史订单地址快照会保留。", "이 배송지를 삭제하시겠습니까? 기존 주문의 배송지는 그대로 유지됩니다."),
    ADD_ADDRESS_FIRST("请先新增收货地址", "먼저 배송지를 추가해 주세요."),
    CONFIRM_CHECKOUT("提交购物车全部商品？\n参考合计、库存和价格将重新核对。\n收货地址：%s\n下单成功后需在我的订单中支付。", "장바구니의 모든 상품을 주문하시겠습니까?\n예상 합계, 재고 및 가격을 다시 확인합니다.\n배송지: %s\n주문 후 내 주문에서 결제해 주세요."),
    ORDER_CREATED("订单 #%s 已创建，请核对订单详情后支付。", "주문을 접수했습니다. 주문 번호는 #%s입니다. 상세 내역을 확인한 후 결제해 주세요."),
    ADD_PRODUCT("新增商品", "상품 등록"),
    EDIT_PRODUCT("修改商品", "상품 수정"),
    DELETE_PRODUCT("删除商品", "상품 삭제"),
    LIST_PRODUCT("上架", "판매 시작"),
    UNLIST_PRODUCT("下架", "판매 중지"),
    ON_SALE("上架", "판매 중"),
    NOT_LISTED("下架", "판매 중지"),
    SET_STOCK("设置库存", "재고 설정"),
    SET_BALANCE("设置余额", "잔액 설정"),
    BALANCE_IS_TOTAL("输入的是设置后的总余额", "변경 후의 전체 잔액을 입력하세요."),
    EDIT_PRODUCT_TITLE("修改商品（库存为修改后的可用数量）", "상품 수정 (변경 후 가용 재고 입력)"),
    STOCK_INTEGER("可用库存（整数）", "가용 재고 (정수)"),
    SALE_STATUS("销售状态", "판매 상태"),
    OPTIONAL_PHOTO("商品照片（可选）", "상품 사진 (선택)"),
    CONFIRM_DELETE_PRODUCT("确认删除商品“%s”？\n删除后商品不再显示，已有订单仍保留。", "‘%s’ 상품을 삭제하시겠습니까?\n상품 목록에서 사라지며 기존 주문은 유지됩니다."),
    ENTER_STOCK("设置商品“%s”的可用库存：", "‘%s’ 상품의 가용 재고를 입력하세요."),
    ENTER_BALANCE("设置“%s”的新余额（元）：", "‘%s’의 새 잔액을 입력하세요 (위안)."),
    CONFIRM_BALANCE("确认将余额设置为￥%s？", "새 잔액이 ¥%s입니다. 이 금액으로 설정하시겠습니까?"),
    PICK_PHOTO("选择照片", "사진 선택"),
    REMOVE_PHOTO("移除照片", "사진 제거"),
    PHOTO_SAVED("已保存照片（不选择则保留）", "저장된 사진 (새 사진을 선택하지 않으면 유지)"),
    PHOTO_NOT_SELECTED("未选择照片（可选）", "선택한 사진 없음 (선택 사항)"),
    REMOVE_PHOTO_ON_SAVE("保存后移除照片", "저장하면 사진이 제거됩니다."),
    PICK_PRODUCT_PHOTO("选择商品照片", "상품 사진 선택"),
    PHOTO_FILTER("照片 JPG / PNG / GIF", "이미지 JPG / PNG / GIF"),
    PRODUCT_IMAGE("商品图片", "상품 사진"),
    SELECT_PRODUCT("请选择左侧商品", "왼쪽 목록에서 상품을 선택하세요."),
    NO_PRODUCT_IMAGE("该商品暂无图片", "등록된 상품 사진이 없습니다."),
    INVALID_IMAGE("图片无效", "올바른 이미지 파일이 아닙니다."),
    IMAGE_DISPLAY_FAILED("照片无法显示，请联系管理员更换", "사진을 표시할 수 없습니다. 관리자에게 문의하세요."),
    ORDER_ID("订单号", "주문 번호"),
    PURCHASED_PRODUCTS("购买的商品", "주문 상품"),
    ORDER_TOTAL("总额（元）", "총액 (위안)"),
    CREATED_AT("创建时间", "주문 일시"),
    TRACKING_NUMBER("运单号", "송장 번호"),
    ADMIN_ORDER_SEARCH("订单号 / 用户名 / 商品 / 状态", "주문 번호 / 사용자 이름 / 상품 / 상태"),
    BUYER_ORDER_SEARCH("订单号 / 商品 / 状态", "주문 번호 / 상품 / 상태"),
    FIND_REFRESH("查询 / 刷新", "조회 / 새로 고침"),
    ORDER_DETAIL("订单详情", "주문 상세 보기"),
    ORDER_SNAPSHOT("订单快照", "주문 당시 정보"),
    SHIP("发货", "발송"),
    PAY_FROM_BALANCE("余额支付", "잔액 결제"),
    CANCEL_UNPAID_ORDER("取消未支付订单", "미결제 주문 취소"),
    CONFIRM_RECEIPT("确认收货", "수령 확인"),
    CONFIRM_PAYMENT("确认从余额中扣款？", "잔액으로 결제하시겠습니까?"),
    CONFIRM_CANCEL("确认取消订单 #%s 并恢复库存？", "#%s번 주문을 취소하고 재고를 복구하시겠습니까?"),
    CONFIRM_RECEIVED("确认订单 #%s 已收到？", "주문 #%s의 상품을 받으셨습니까?"),
    ENTER_TRACKING("请输入运单号：", "송장 번호를 입력하세요."),
    DONE("操作成功", "처리했습니다."),
    ORDER_DETAIL_HEADER("订单 #%s  %s\n买家：%s\n创建：%s\n收货人：%s  %s\n地址快照：%s\n运单：%s\n\n", "주문 #%s  %s\n구매자: %s\n주문 일시: %s\n수령인: %s  %s\n주문 당시 배송지: %s\n송장 번호: %s\n\n"),
    ORDER_DETAIL_TOTAL("\n合计：￥%s\n", "\n합계: ¥%s\n"),
    PENDING_PAYMENT("待支付", "결제 대기"),
    PENDING_SHIPMENT("待发货", "발송 대기"),
    SHIPPED("已发货", "발송 완료"),
    COMPLETED("已完成", "완료"),
    CANCELLED("已取消", "취소됨"),
    SELECT_ROW("请先选择一行", "먼저 목록에서 항목을 선택하세요."),
    CONFIRM_TITLE("请确认", "확인"),
    INPUT_TITLE("输入", "입력"),
    NOTICE_TITLE("提示", "알림"),
    OPERATION_FAILED("操作未完成", "처리 실패"),
    FILE_OPERATION_FAILED("文件操作失败，请检查文件和目录权限。", "파일을 처리하지 못했습니다. 파일과 폴더 권한을 확인하세요."),
    ENTER_INTEGER("请输入范围内的整数", "허용 범위 안의 정수를 입력하세요."),
    OK("确定", "확인"),
    CANCEL("取消", "취소"),
    YES("是", "예"),
    NO("否", "아니요"),
    OPEN("打开", "열기"),
    FILE_LOCATION("查找范围：", "찾는 위치:"),
    FILE_NAME("文件名：", "파일 이름:"),
    FILE_TYPE("文件类型：", "파일 형식:"),
    FILE_UP("返回上一级", "상위 폴더로 이동"),
    FILE_HOME("主目录", "홈 폴더"),
    FILE_NEW_FOLDER("新建文件夹", "새 폴더 만들기"),
    FILE_LIST("列表", "목록"),
    FILE_DETAILS("详细信息", "자세히"),
    FILE_COLUMN_NAME("名称", "이름"),
    FILE_COLUMN_SIZE("大小", "크기"),
    FILE_COLUMN_TYPE("类型", "유형"),
    FILE_COLUMN_MODIFIED("修改日期", "수정한 날짜"),
    FILE_COLUMN_ATTRIBUTES("属性", "특성"),
    FIELD_LENGTH("%s不能为空，且长度不能超过%s", "%s 항목은 비워 둘 수 없으며 최대 %s자까지 입력할 수 있습니다."),
    LOGIN_FIRST("请先登录", "먼저 로그인해 주세요."),
    USER_NOT_FOUND("用户不存在，请重新登录", "사용자를 찾을 수 없습니다. 다시 로그인해 주세요."),
    FORBIDDEN("没有该操作权限", "이 작업을 수행할 권한이 없습니다."),
    USERNAME_REQUIRED("用户名不能为空", "사용자 이름을 입력하세요."),
    PASSWORD_LENGTH("密码须为1到20个字符", "비밀번호는 1~20자로 입력하세요."),
    QUANTITY_RANGE("购买数量必须是1到1000000的正整数", "구매 수량은 1~1,000,000 사이의 정수여야 합니다."),
    STOCK_RANGE("库存必须在0到1000000之间", "재고는 0~1,000,000 사이여야 합니다."),
    RESERVED_STOCK_LIMIT("请为未支付订单保留退库空间。库存加待支付数量不能超过1000000", "재고와 미결제 주문의 수량을 합쳐 1,000,000개를 넘을 수 없습니다."),
    PRODUCT_NOT_FOUND("商品不存在", "상품을 찾을 수 없습니다."),
    ORDER_NOT_FOUND("订单不存在", "주문을 찾을 수 없습니다."),
    ORDER_FORBIDDEN("不能访问其他用户的订单", "다른 사용자의 주문을 볼 수 없습니다."),
    PASSWORD_REQUIRED("请输入密码", "비밀번호를 입력하세요."),
    LOGIN_INVALID("用户名、密码或登录角色错误", "사용자 이름, 비밀번호 또는 로그인 역할이 올바르지 않습니다."),
    USERNAME_LENGTH("用户名须为1到10个字符", "사용자 이름은 1~10자로 입력하세요."),
    USERNAME_EXISTS("用户名已存在", "이미 사용 중인 사용자 이름입니다."),
    OLD_PASSWORD_REQUIRED("请输入原密码", "현재 비밀번호를 입력하세요."),
    PASSWORD_CHANGE_INVALID("用户名、原密码或登录角色错误", "사용자 이름, 현재 비밀번호 또는 로그인 역할이 올바르지 않습니다."),
    OLD_PASSWORD_INVALID("原密码不正确", "현재 비밀번호가 올바르지 않습니다."),
    RECHARGE_RANGE("充值金额必须大于0且不超过100亿元", "충전 금액은 0위안보다 크고 100억 위안 이하여야 합니다."),
    RECHARGE_OVERFLOW("充值后余额超出100亿元上限", "충전 후 잔액이 한도인 100억 위안을 초과합니다."),
    PRODUCT_UNLISTED("商品已经下架", "판매가 중지된 상품입니다."),
    PRICE_RANGE("单价必须在0.01元到1000万元之间", "단가는 0.01위안에서 1,000만 위안 사이여야 합니다."),
    BALANCE_RANGE("余额必须在0到100亿元之间", "잔액은 0위안에서 100억 위안 사이여야 합니다."),
    BUYER_NOT_FOUND("买家不存在", "구매자를 찾을 수 없습니다."),
    PHONE_REQUIRED("手机号不能为空", "휴대전화 번호를 입력하세요."),
    ADDRESS_NOT_FOUND("地址不存在或不属于当前用户", "배송지를 찾을 수 없거나 현재 사용자의 배송지가 아닙니다."),
    LOW_STOCK_NUMBER("库存不足，当前库存%s", "재고가 부족합니다. 현재 재고: %s개"),
    SELECT_OWN_ADDRESS("请选择自己的有效收货地址", "본인의 유효한 배송지를 선택하세요."),
    CART_EMPTY("购物车为空", "장바구니가 비어 있습니다."),
    NAMED_PRODUCT_UNLISTED("%s已下架", "‘%s’ 상품은 판매가 중지되었습니다."),
    NAMED_PRODUCT_LOW_STOCK("%s库存不足", "‘%s’ 상품의 재고가 부족합니다."),
    ORDER_LIMIT("订单金额超出100亿元上限", "주문 금액이 한도인 100억 위안을 초과합니다."),
    STOCK_CHANGED("库存变化，请重新下单", "재고가 변경되었습니다. 다시 주문해 주세요."),
    CANNOT_PAY("只有待支付订单可以支付", "결제 대기 중인 주문만 결제할 수 있습니다."),
    INSUFFICIENT_BALANCE("余额不足，请先充值", "잔액이 부족합니다. 먼저 충전해 주세요."),
    ORDER_STATUS_CHANGED("订单状态已变化", "주문 상태가 변경되었습니다."),
    CANNOT_CANCEL("只有待支付订单可以取消", "결제 대기 중인 주문만 취소할 수 있습니다."),
    NOT_READY_TO_SHIP("订单当前为“%s”，只有待发货订单可以发货", "현재 주문 상태는 ‘%s’입니다. 발송 대기 중인 주문만 발송할 수 있습니다."),
    CANNOT_SHIP("只有待发货订单可以发货", "발송 대기 중인 주문만 발송할 수 있습니다."),
    CANNOT_RECEIVE("只有已发货订单可以确认收货", "발송 완료된 주문만 수령을 확인할 수 있습니다."),
    NEEDS_ADMIN("需要管理员身份", "관리자 권한이 필요합니다."),
    PHOTO_NOT_FOUND("所选照片不存在", "선택한 사진을 찾을 수 없습니다."),
    PHOTO_SIZE("照片不能超过10MB", "사진 파일은 10MB 이하여야 합니다."),
    PHOTO_UNREADABLE("无法读取照片", "사진을 읽을 수 없습니다."),
    PHOTO_SELECT_FORMAT("请选择有效的 JPG、PNG 或 GIF 照片", "올바른 JPG, PNG 또는 GIF 사진을 선택하세요."),
    PHOTO_FORMAT("只支持 JPG、PNG、GIF 照片", "JPG, PNG, GIF 사진만 사용할 수 있습니다."),
    PHOTO_DIMENSIONS("照片尺寸不能超过4000×4000", "사진 크기는 4,000×4,000픽셀 이하여야 합니다."),
    PHOTO_FOLDER_FAILED("不能创建商品图片目录", "상품 사진 폴더를 만들 수 없습니다."),
    PHOTO_PATH_INVALID("商品图片路径无效", "상품 사진 경로가 올바르지 않습니다."),
    MONEY_FORMAT("金额请输入非负数字，最多两位小数", "금액은 0 이상이며 소수점 아래 두 자리까지 입력할 수 있습니다."),
    MONEY_LIMIT("金额超出上限100亿元", "금액이 한도인 100억 위안을 초과합니다."),
    DATA_PATH_REQUIRED("请选择数据文件路径", "데이터 파일의 경로를 지정하세요."),
    DATA_LOCK_REQUIRED("保存前必须持有数据文件锁", "데이터 파일을 잠근 뒤에 저장할 수 있습니다."),
    DATA_HEADER_INVALID("文件头或版本不正确", "파일 헤더 또는 버전이 올바르지 않습니다."),
    DATA_MISSING_IDS("缺少编号记录", "번호 기록이 없습니다."),
    DATA_AFTER_END("文件结束标记后还有数据", "파일 끝 표시 뒤에 데이터가 남아 있습니다."),
    DATA_MISSING_END("缺少文件结束标记", "파일 끝 표시가 없습니다."),
    DATA_FORMAT_ERROR("数据文件第 %s 行格式错误（%s）：\n%s", "데이터 파일 %s번째 줄의 형식 오류 (%s):\n%s"),
    DATA_ROLE_INVALID("用户角色无效", "사용자 역할이 올바르지 않습니다."),
    DATA_USERNAME_DUPLICATE("用户名重复", "중복된 사용자 이름이 있습니다."),
    DATA_ADDRESS_OWNER_MISSING("地址对应的用户不存在", "배송지에 연결된 사용자가 없습니다."),
    DATA_CART_REFERENCE_MISSING("购物车对应的用户或商品不存在", "장바구니에 연결된 사용자나 상품이 없습니다."),
    DATA_ORDER_OWNER_MISSING("订单对应的用户不存在", "주문에 연결된 사용자가 없습니다."),
    DATA_STATUS_INVALID("订单状态无效", "주문 상태가 올바르지 않습니다."),
    DATA_ITEM_REFERENCE_MISSING("明细对应的订单或商品不存在", "상세 항목에 연결된 주문이나 상품이 없습니다."),
    DATA_RECORD_UNKNOWN("未知的记录类型", "알 수 없는 레코드 유형입니다."),
    DATA_ESCAPE_INCOMPLETE("转义符缺少后续字符", "이스케이프 문자 뒤에 문자가 없습니다."),
    DATA_ESCAPE_UNKNOWN("未知的转义符", "알 수 없는 이스케이프 문자입니다."),
    DATA_FIELD_COUNT("字段数不正确", "필드 수가 올바르지 않습니다."),
    DATA_NEGATIVE_USER_ID("用户编号不能为负数", "사용자 번호에 음수를 사용할 수 없습니다."),
    DATA_RANGE("数字超出允许范围", "숫자가 허용 범위를 벗어났습니다."),
    DATA_NUMBER_INVALID("无法读取数字字段", "숫자 필드를 읽을 수 없습니다."),
    DATA_INVALID_FLAG("标记只能为 0 或 1", "표시 값은 0 또는 1이어야 합니다."),
    DATA_DUPLICATE_ID("记录编号重复", "중복된 레코드 번호가 있습니다."),
    DATA_SEQUENCE_INVALID("最近使用的编号小于已有记录编号", "최근 사용한 번호가 기존 레코드의 번호보다 작습니다."),
    DEMO_NOTEBOOK("Java学习笔记本", "Java 학습 노트"),
    DEMO_NOTEBOOK_DESCRIPTION("A5方格笔记本，适合记录课堂重点。", "수업 내용을 정리하기 좋은 A5 모눈 노트입니다."),
    DEMO_MOUSE("无线鼠标", "무선 마우스"),
    DEMO_MOUSE_DESCRIPTION("办公学习使用的基础款无线鼠标。", "공부나 사무용으로 쓰기 좋은 기본형 무선 마우스입니다."),
    DEMO_PENS("中性笔套装", "젤펜 세트"),
    DEMO_PENS_DESCRIPTION("黑色中性笔，10支装。", "검은색 젤펜 10자루가 들어 있습니다.");

    public enum Language {
        CHINESE(Locale.SIMPLIFIED_CHINESE), KOREA(Locale.KOREA);

        public final Locale locale;

        Language(Locale locale) {
            this.locale = locale;
        }
    }

    private static volatile Language current = Language.KOREA;
    private final String chinese;
    private final String korean;

    Text(String chinese, String korean) {
        this.chinese = chinese;
        this.korean = korean;
    }

    public static Language language() {
        return current;
    }

    public static void select(Language language) {
        current = language;
    }

    public String in(Language language) {
        return language == Language.CHINESE ? chinese : korean;
    }

    public String text(Object... args) {
        Language language = current;
        String pattern = in(language);
        return args.length == 0 ? pattern : String.format(language.locale, pattern, args);
    }

    public static String status(String storedStatus) {
        Text label = statusLabel(storedStatus);
        return label == null ? storedStatus : label.text();
    }

    public static boolean statusMatches(String storedStatus, String keyword) {
        Text label = statusLabel(storedStatus);
        return storedStatus.contains(keyword) || (label != null && label.in(Language.KOREA).contains(keyword));
    }

    private static Text statusLabel(String storedStatus) {
        switch (storedStatus) {
            case "待支付": return PENDING_PAYMENT;
            case "待发货": return PENDING_SHIPMENT;
            case "已发货": return SHIPPED;
            case "已完成": return COMPLETED;
            case "已取消": return CANCELLED;
            default: return null;
        }
    }
}

