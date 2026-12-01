package use_case.delete_group;

/**
 * What the controller calls. The interactor implements this.
 */
public interface DeleteGroupInputBoundary {
    void execute(DeleteGroupInputData inputData);
}
