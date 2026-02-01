package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetAllRepos;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;

public final class GetRepoList extends BaseCommandAccount implements Command {

    private GetAllRepos getAllRepos = new GetAllRepos();

    @Override public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap =
            checkAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? getAllRepos.execute(credentials)
            : Map.of(AppConfig.ERROR_KEY,
                     authorizationMap.get(AppConfig.ERROR_KEY));
    }
}
