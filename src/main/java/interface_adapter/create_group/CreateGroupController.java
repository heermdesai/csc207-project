package interface_adapter.create_group;

import use_case.create_group.CreateGroupInputBoundary;
import use_case.create_group.CreateGroupInputData;

/**
 * Takes what the view collected and starts the Create Group use case.
 */
public class CreateGroupController {
    private final CreateGroupInputBoundary createGroupInteractor;

    /**
     * Creates a new create group controller.
     * @param createGroupInteractor the create group interactor
     */
    public CreateGroupController(CreateGroupInputBoundary createGroupInteractor) {
        this.createGroupInteractor = createGroupInteractor;
    }

    /**
     * Starts the Create Group use case with what the user entered.
     * @param groupName the group name
     * @param creatorEmail the creator email
     * @param baseCurrency the base currency
     */
    public void execute(String groupName, String creatorEmail, String baseCurrency) {
        final CreateGroupInputData inputData = new CreateGroupInputData(groupName, creatorEmail, baseCurrency);
        this.createGroupInteractor.execute(inputData);
    }
}
