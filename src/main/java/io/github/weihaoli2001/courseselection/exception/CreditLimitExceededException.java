package io.github.weihaoli2001.courseselection.exception;

public class CreditLimitExceededException extends BusinessException {
    public CreditLimitExceededException(String studentId, int totalCredits, int maxCredits) {
        super("Student " + studentId + " would have " + totalCredits
        + " credits, exceeding the limit of " + maxCredits);
    }
}
