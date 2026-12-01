package use_case.settle_up;

public class SuggestTransfersInputData {

    private final String groupId;

    public SuggestTransfersInputData(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupId() {
        return groupId;
    }
}
