package interface_adapter;

/**
 * Model for the View Manager. Its state is the name of the View which
 * is currently active. An initial state of "" is used.
 */
public class ViewManagerModel extends ViewModel<String> {

    /**
     * Creates a new view manager model.
     */
    public ViewManagerModel() {
        super("view manager");
        this.setState("");
    }

}
