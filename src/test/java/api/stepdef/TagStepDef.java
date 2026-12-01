package api.stepdef;

import api.client.TagApiClient;
import api.context.ApiContext;
import io.cucumber.java.en.When;

/**
 * Step definition untuk resource {@code /tag} DummyAPI.
 */
public class TagStepDef {

    private final ApiContext context;
    private final TagApiClient tagApi = new TagApiClient();

    public TagStepDef(ApiContext context) {
        this.context = context;
    }

    @When("the user requests the tag list")
    public void theUserRequestsTheTagList() {
        context.setResponse(tagApi.getTags());
    }

    @When("the user requests the tag list without an app-id")
    public void theUserRequestsTheTagListWithoutAnAppId() {
        context.setResponse(tagApi.getTagsWithoutAppId());
    }
}
