package com.spider.backend.model;

public class AgentCommand {

    private String action;
    private String target;
    private String query;

    public AgentCommand() {
    }

    public AgentCommand(String action, String target, String query) {
        this.action = action;
        this.target = target;
        this.query = query;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
