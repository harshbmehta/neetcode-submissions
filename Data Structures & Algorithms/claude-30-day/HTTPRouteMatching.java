/*
Segment Trie Example:
    GET /users/{userId}/settings
    GET /users/admin/profile
    GET /static/*filePath

                        (root)
                       /      \
             [static] /        \ [static]
                  "users"     "static"
                  /     \          \
        [static] /       \ [param]  \ [wildcard]
            "admin"    {userId}   *filePath -> {GET: "h3"}
               |           |
      [static] |           | [static]
           "profile"   "settings"
               |           |
          {GET: "h2"}  {GET: "h1"}

  Query: match("GET", "/users/admin/settings")
    1. Match static "users"
    2. Try static "admin" (higher priority than {userId}) -> no child "settings" -> BACKTRACK!
    3. Try param {userId} = "admin" -> match static "settings" -> returns ("h1", {userId: "admin"})






*/

import java.util.HashMap;
import java.util.Map;

public class HTTPRouteMatching {

    public record RouteMatch(String handlerId, Map<String, String> pathParams) {}

    public enum MatchStatus { FOUND, METHOD_NOT_ALLOWED, NOT_FOUND }
    public record DetailedMatch(MatchStatus status, RouteMatch match) {}

    private static final class TrieNode {
        final Map<String, TrieNode> staticChildren = new HashMap<>();
        ParamChild paramChild;
        WildcardChild wildcardChild;
        final Map<String, String> handlersByMethod = new HashMap<>();
    }

    private static final class WildcardChild {
        final String wildcardName;
        final Map<String, String> handlersByMethod = new HashMap<>();

        WildcardChild(String wildcardName) {
            this.wildcardName = wildcardName;
        }
    }

    private static final class ParamChild {
        final String paramName;
        final TrieNode node;

        ParamChild(String paramName, TrieNode node) {
            this.node = node;
            this.paramName = paramName;
        }
    } 

    private final TrieNode root = new TrieNode();

    public void registerRoute(String method, String pattern, String handlerId) {
        
    }

    public RouteMatch match(String method, String path) {
        
    }
}
