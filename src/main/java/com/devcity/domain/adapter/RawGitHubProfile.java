package com.devcity.domain.adapter;

import java.util.List;
import java.util.Map;

/**
 * Representation of raw external data from GitHub REST API / GraphQL API.
 */
public class RawGitHubProfile {
    public String login;
    public String name;
    public String bio;
    public String html_url;
    public int public_repos;
    public int followers;
    public List<Map<String, Object>> repositories;
}
