package mall.service;

/** 可向用户直接显示的业务错误。 */
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public BusinessException(String message) { super(message); }
}
