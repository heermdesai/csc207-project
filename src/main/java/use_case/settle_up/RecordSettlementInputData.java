package use_case.settle_up;

public class RecordSettlementInputData {

    private final String groupId;
    private final String fromEmail;
    private final String toEmail;
    private final String amount;

    public RecordSettlementInputData(String groupId, String fromEmail, String toEmail, String amount) {
        this.groupId = groupId;
        this.fromEmail = fromEmail;
        this.toEmail = toEmail;
        this.amount = amount;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getFromEmail() {
        return fromEmail;
    }

    public String getToEmail() {
        return toEmail;
    }

    public String getAmount() {
        return amount;
    }
}
